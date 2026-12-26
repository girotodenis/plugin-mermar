package com.dsg.nexusmod.network.provedor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.dsg.nexusmod.network.EnderecoPublico;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Túnel público via zrok: sobe um gateway WebSocket local apontando para o
 * servidor TCP da partida e executa
 * {@code zrok2 share public http://127.0.0.1:<gateway> --headless}. A URL
 * pública (HTTPS) devolvida pelo zrok é usada no convite; o convidado conecta
 * por WebSocket sem instalar nada. O ambiente zrok é habilitado uma única vez
 * por usuário ({@code ~/.zrok2/environment.json}); se ainda não estiver
 * habilitado, o token informado na configuração (ou {@code MERMAR_ZROK_TOKEN})
 * é usado em {@code zrok2 enable --headless <token>}.
 */
public final class TunelPublico implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(TunelPublico.class);

	public static final String MENSAGEM_NAO_HABILITADO = "zrok não está habilitado";
	static final Pattern PADRAO_URL = Pattern
			.compile("https?://[A-Za-z0-9._~:/?#\\[\\]@!$&'()*+,;=%-]+");
	static final Pattern PADRAO_ENDPOINT = Pattern
			.compile("(?i)(?<![A-Za-z0-9./_-])([A-Za-z0-9][A-Za-z0-9.-]*\\.[A-Za-z]{2,}(?::\\d{1,5})?)(?![A-Za-z0-9.-])");
	private static final int MAX_LINHAS_DIAGNOSTICO = 20;

	public enum Estado {
		PARADO, PUBLICANDO, PUBLICADO, ERRO
	}

	@FunctionalInterface
	public interface IniciadorProcesso {
		Process iniciar(List<String> comando) throws IOException;
	}

	@FunctionalInterface
	public interface FornecedorBinario {
		Path resolver(ConfiguracaoPublicacao configuracao) throws IOException;
	}

	@FunctionalInterface
	public interface FornecedorGateway {
		GatewayLocal abrir(int portaLocal) throws IOException;
	}

	private final IniciadorProcesso iniciador;
	private final FornecedorBinario fornecedorBinario;
	private final FornecedorGateway fornecedorGateway;
	private final Path diretorioZrok;
	private final Object lock = new Object();
	private final Deque<String> ultimasLinhas = new ArrayDeque<>();

	private Estado estado = Estado.PARADO;
	private Process processo;
	private GatewayLocal gateway;
	private CompletableFuture<EnderecoPublico> futuroAtual;
	private EnderecoPublico enderecoAtual;
	private long geracao;

	public TunelPublico() {
		this(comando -> new ProcessBuilder(comando).redirectErrorStream(true).start(),
				BinarioZrok::resolverExecutavel,
				GatewayWebSocket::new,
				Path.of(System.getProperty("user.home", "."), ".zrok2"));
	}

	public TunelPublico(IniciadorProcesso iniciador, FornecedorBinario fornecedorBinario) {
		this(iniciador, fornecedorBinario, GatewayWebSocket::new,
				Path.of(System.getProperty("user.home", "."), ".zrok2"));
	}

	public TunelPublico(IniciadorProcesso iniciador, FornecedorBinario fornecedorBinario,
			FornecedorGateway fornecedorGateway, Path diretorioZrok) {
		this.iniciador = Objects.requireNonNull(iniciador, "iniciador de processo é obrigatório");
		this.fornecedorBinario = Objects.requireNonNull(fornecedorBinario, "fornecedor do binário é obrigatório");
		this.fornecedorGateway = Objects.requireNonNull(fornecedorGateway, "fornecedor do gateway é obrigatório");
		this.diretorioZrok = Objects.requireNonNull(diretorioZrok, "diretório do zrok é obrigatório");
	}

	public CompletableFuture<EnderecoPublico> publicar(int portaLocal, ConfiguracaoPublicacao configuracao) {
		Objects.requireNonNull(configuracao, "configuração de publicação é obrigatória");
		if (portaLocal < 1 || portaLocal > 65535) {
			throw new IllegalArgumentException("Porta local inválida: " + portaLocal);
		}
		CompletableFuture<EnderecoPublico> futuro = new CompletableFuture<>();
		if (!configuracao.habilitada()) {
			futuro.completeExceptionally(new IOException("Publicação para internet está desabilitada na configuração"));
			return futuro;
		}
		long minhaGeracao;
		synchronized (lock) {
			if (estado == Estado.PUBLICANDO || estado == Estado.PUBLICADO) {
				throw new IllegalStateException("Túnel público já está ativo; pare a publicação antes de publicar novamente");
			}
			geracao++;
			minhaGeracao = geracao;
			estado = Estado.PUBLICANDO;
			futuroAtual = futuro;
			enderecoAtual = null;
			ultimasLinhas.clear();
		}
		GatewayLocal novoGateway = null;
		Process novoProcesso = null;
		try {
			novoGateway = fornecedorGateway.abrir(portaLocal);
			Path binario = fornecedorBinario.resolver(configuracao);
			garantirHabilitado(binario, configuracao);
			List<String> comando = montarComando(binario, novoGateway.porta());
			novoProcesso = iniciador.iniciar(comando);
		} catch (IOException | RuntimeException e) {
			if (novoProcesso != null) {
				destruirProcesso(novoProcesso);
			}
			if (novoGateway != null) {
				pararGateway(novoGateway);
			}
			synchronized (lock) {
				if (minhaGeracao == geracao) {
					estado = Estado.ERRO;
					futuroAtual = null;
					gateway = null;
				}
			}
			IOException falha = e instanceof IOException io ? io : new IOException(mensagemErro(e), e);
			futuro.completeExceptionally(falha);
			return futuro;
		}
		boolean interrompido = false;
		synchronized (lock) {
			if (minhaGeracao != geracao) {
				interrompido = true;
			} else {
				processo = novoProcesso;
				gateway = novoGateway;
			}
		}
		if (interrompido) {
			futuro.completeExceptionally(new IOException("Publicação interrompida"));
			destruirProcesso(novoProcesso);
			pararGateway(novoGateway);
			return futuro;
		}
		iniciarLeitor(novoProcesso, minhaGeracao, futuro);
		iniciarWatchdog(configuracao.timeoutPublicacaoMs(), minhaGeracao, futuro);
		return futuro;
	}

	private void garantirHabilitado(Path binario, ConfiguracaoPublicacao configuracao) throws IOException {
		if (Files.isRegularFile(diretorioZrok.resolve("environment.json"))) {
			return;
		}
		String token = configuracao.token();
		if (token == null || token.isBlank()) {
			throw new IOException(MENSAGEM_NAO_HABILITADO + ". Crie uma conta gratuita em https://zrok.io, "
					+ "gere o token e cole-o no diálogo do plugin ou defina MERMAR_ZROK_TOKEN "
					+ "(o plugin executa 'zrok2 enable --headless <token>' uma única vez).");
		}
		List<String> comando = List.of(binario.toString(), "enable", "--headless", token.trim());
		Process habilitar = iniciador.iniciar(comando);
		String saida = executarAteEncerrar(habilitar, configuracao.timeoutPublicacaoMs());
		int codigo = codigoSaida(habilitar);
		if (codigo != 0) {
			throw new IOException("Falha ao habilitar o zrok2 (código " + codigo + "): " + resumo(saida));
		}
		LOG.info("Ambiente zrok habilitado para publicação pública");
	}

	private static String executarAteEncerrar(Process processo, long timeoutMs) throws IOException {
		StringBuilder saida = new StringBuilder();
		Thread leitor = Thread.ofVirtual().name("nexusmod-network-zrok-enable").start(() -> {
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(processo.getInputStream(), StandardCharsets.UTF_8))) {
				String linha;
				while ((linha = reader.readLine()) != null) {
					synchronized (saida) {
						if (saida.length() < 4096) {
							saida.append(linha).append(" | ");
						}
					}
				}
			} catch (IOException ignored) {
			}
		});
		try {
			if (!processo.waitFor(Math.max(1L, timeoutMs), TimeUnit.MILLISECONDS)) {
				destruirProcesso(processo);
				throw new IOException("Tempo esgotado ao executar zrok2 enable");
			}
			leitor.join(1000);
		} catch (InterruptedException e) {
			destruirProcesso(processo);
			Thread.currentThread().interrupt();
			throw new IOException("Habilitação do zrok2 interrompida", e);
		}
		synchronized (saida) {
			return saida.toString();
		}
	}

	private static int codigoSaida(Process processo) {
		try {
			return processo.exitValue();
		} catch (IllegalThreadStateException e) {
			return -1;
		}
	}

	private static String resumo(String saida) {
		String limpo = saida == null ? "" : saida.trim();
		if (limpo.length() > 500) {
			limpo = limpo.substring(0, 500) + "...";
		}
		return limpo.isEmpty() ? "sem saída" : limpo;
	}

	static List<String> montarComando(Path binario, int portaGateway) {
		return List.of(binario.toString(), "share", "public",
				"http://127.0.0.1:" + portaGateway, "--headless");
	}

	public Estado estado() {
		synchronized (lock) {
			return estado;
		}
	}

	public EnderecoPublico endereco() {
		synchronized (lock) {
			return estado == Estado.PUBLICADO ? enderecoAtual : null;
		}
	}

	public List<String> ultimasLinhas() {
		synchronized (lock) {
			return List.copyOf(ultimasLinhas);
		}
	}

	/**
	 * Encerra o túnel, o processo e o gateway, se houver. Idempotente: pode ser
	 * chamado várias vezes e a partir de qualquer estado.
	 */
	public void parar() {
		Process processoAtual;
		GatewayLocal gatewayAtual;
		CompletableFuture<EnderecoPublico> futuro;
		synchronized (lock) {
			geracao++;
			estado = Estado.PARADO;
			enderecoAtual = null;
			ultimasLinhas.clear();
			processoAtual = processo;
			processo = null;
			gatewayAtual = gateway;
			gateway = null;
			futuro = futuroAtual;
			futuroAtual = null;
		}
		if (futuro != null && !futuro.isDone()) {
			futuro.completeExceptionally(new IOException("Publicação interrompida"));
		}
		if (processoAtual != null) {
			destruirProcesso(processoAtual);
		}
		if (gatewayAtual != null) {
			pararGateway(gatewayAtual);
		}
	}

	private void iniciarLeitor(Process processoAtual, long minhaGeracao, CompletableFuture<EnderecoPublico> futuro) {
		Thread.ofVirtual().name("nexusmod-network-zrok-leitor").start(() -> {
			try (BufferedReader leitor = new BufferedReader(
					new InputStreamReader(processoAtual.getInputStream(), StandardCharsets.UTF_8))) {
				String linha;
				while ((linha = leitor.readLine()) != null) {
					registrarLinha(minhaGeracao, linha);
					String endereco = extrairEndereco(linha);
					if (endereco != null) {
						concluirPublicado(minhaGeracao, futuro, endereco);
					}
				}
			} catch (IOException e) {
				registrarLinha(minhaGeracao, "Falha ao ler saída do zrok: " + mensagemErro(e));
			} finally {
				aoEncerrarProcesso(processoAtual, minhaGeracao, futuro);
			}
		});
	}

	static String extrairEndereco(String linha) {
		if (linha == null || linha.isBlank()) {
			return null;
		}
		Matcher url = PADRAO_URL.matcher(linha);
		if (url.find()) {
			return url.group();
		}
		if (!linha.toLowerCase(java.util.Locale.ROOT).contains("endpoints")) {
			return null;
		}
		Matcher endpoint = PADRAO_ENDPOINT.matcher(linha);
		while (endpoint.find()) {
			String host = endpoint.group(1);
			String normalizado = host.toLowerCase(java.util.Locale.ROOT);
			if (normalizado.endsWith(".go") || normalizado.contains("sharepublic")) {
				continue;
			}
			return "https://" + host;
		}
		return null;
	}

	private void registrarLinha(long minhaGeracao, String linha) {
		synchronized (lock) {
			if (minhaGeracao != geracao) {
				return;
			}
			ultimasLinhas.addLast(linha == null ? "" : linha);
			while (ultimasLinhas.size() > MAX_LINHAS_DIAGNOSTICO) {
				ultimasLinhas.removeFirst();
			}
		}
		LOG.debug("zrok: {}", linha);
	}

	private void concluirPublicado(long minhaGeracao, CompletableFuture<EnderecoPublico> futuro, String url) {
		EnderecoPublico endereco;
		try {
			endereco = EnderecoPublico.deUrl(url);
		} catch (RuntimeException e) {
			return;
		}
		boolean publicado = false;
		synchronized (lock) {
			if (minhaGeracao != geracao || estado != Estado.PUBLICANDO || futuro.isDone()) {
				return;
			}
			estado = Estado.PUBLICADO;
			enderecoAtual = endereco;
			futuroAtual = null;
			publicado = true;
		}
		if (publicado) {
			futuro.complete(endereco);
		}
	}

	private void aoEncerrarProcesso(Process processoAtual, long minhaGeracao,
			CompletableFuture<EnderecoPublico> futuro) {
		boolean falhar = false;
		String detalhe = null;
		GatewayLocal gatewayAtual = null;
		synchronized (lock) {
			if (minhaGeracao != geracao) {
				return;
			}
			if (processo == processoAtual) {
				processo = null;
			}
			gatewayAtual = gateway;
			gateway = null;
			if (estado == Estado.PUBLICANDO && !futuro.isDone()) {
				estado = Estado.ERRO;
				futuroAtual = null;
				detalhe = formatarDiagnostico();
				falhar = true;
			} else if (estado == Estado.PUBLICADO) {
				estado = Estado.ERRO;
				enderecoAtual = null;
			}
		}
		if (gatewayAtual != null) {
			pararGateway(gatewayAtual);
		}
		if (falhar) {
			IOException falha = new IOException(
					"O túnel público encerrou antes de publicar o endereço." + detalhe);
			futuro.completeExceptionally(falha);
		}
	}

	private void iniciarWatchdog(long timeoutMs, long minhaGeracao, CompletableFuture<EnderecoPublico> futuro) {
		long espera = Math.max(1L, timeoutMs);
		Thread.ofVirtual().name("nexusmod-network-zrok-timeout").start(() -> {
			try {
				Thread.sleep(espera);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
			Process processoAtual = null;
			GatewayLocal gatewayAtual = null;
			String detalhe = "";
			boolean expirou = false;
			synchronized (lock) {
				if (minhaGeracao != geracao || estado != Estado.PUBLICANDO || futuro.isDone()) {
					return;
				}
				estado = Estado.ERRO;
				futuroAtual = null;
				processoAtual = processo;
				processo = null;
				gatewayAtual = gateway;
				gateway = null;
				detalhe = formatarDiagnostico();
				expirou = true;
			}
			if (!expirou) {
				return;
			}
			IOException falha = new IOException("Tempo esgotado (" + timeoutMs
					+ " ms) aguardando o endereço público do zrok." + detalhe);
			futuro.completeExceptionally(falha);
			if (processoAtual != null) {
				destruirProcesso(processoAtual);
			}
			if (gatewayAtual != null) {
				pararGateway(gatewayAtual);
			}
		});
	}

	private String formatarDiagnostico() {
		if (ultimasLinhas.isEmpty()) {
			return "";
		}
		return " Últimas linhas: " + String.join(" | ", ultimasLinhas);
	}

	private static void pararGateway(GatewayLocal gateway) {
		try {
			gateway.parar();
		} catch (RuntimeException e) {
			LOG.debug("Falha ao parar gateway WebSocket: {}", e.getMessage());
		}
	}

	private static void destruirProcesso(Process processo) {
		try {
			processo.destroy();
			if (!processo.waitFor(2, TimeUnit.SECONDS)) {
				processo.destroyForcibly();
				processo.waitFor(1, TimeUnit.SECONDS);
			}
		} catch (InterruptedException e) {
			processo.destroyForcibly();
			Thread.currentThread().interrupt();
		} catch (RuntimeException e) {
			LOG.debug("Falha ao encerrar processo do zrok: {}", e.getMessage());
		}
	}

	private static String mensagemErro(Exception e) {
		String mensagem = e.getMessage();
		return mensagem == null || mensagem.isBlank() ? e.getClass().getSimpleName() : mensagem;
	}

	@Override
	public void close() {
		parar();
	}
}
