package com.dsg.nexusmod.mermar.rede;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Túnel público via processo {@code bore}: executa
 * {@code bore local <porta> --to <servidor> --local-host 127.0.0.1}, lê a
 * saída do processo em busca de {@code listening at host:porta} e devolve o
 * endereço público. O processo e a thread leitora são encerrados por
 * {@link #parar()} sem depender da EDT.
 */
public final class TunelPublico implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(TunelPublico.class);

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

	static final Pattern PADRAO_ENDERECO = Pattern.compile("listening at\\s+(\\S+):(\\d+)");
	private static final int MAX_LINHAS_DIAGNOSTICO = 20;

	private final IniciadorProcesso iniciador;
	private final FornecedorBinario fornecedorBinario;
	private final Object lock = new Object();
	private final Deque<String> ultimasLinhas = new ArrayDeque<>();

	private Estado estado = Estado.PARADO;
	private Process processo;
	private CompletableFuture<EnderecoPublico> futuroAtual;
	private EnderecoPublico enderecoAtual;
	private long geracao;

	public TunelPublico() {
		this(comando -> new ProcessBuilder(comando).redirectErrorStream(true).start(), BinarioBore::resolverExecutavel);
	}

	public TunelPublico(IniciadorProcesso iniciador, FornecedorBinario fornecedorBinario) {
		this.iniciador = Objects.requireNonNull(iniciador, "iniciador de processo é obrigatório");
		this.fornecedorBinario = Objects.requireNonNull(fornecedorBinario, "fornecedor do binário é obrigatório");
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
		Process novoProcesso;
		try {
			Path binario = fornecedorBinario.resolver(configuracao);
			List<String> comando = montarComando(binario, portaLocal, configuracao);
			novoProcesso = iniciador.iniciar(comando);
		} catch (IOException | RuntimeException e) {
			synchronized (lock) {
				if (minhaGeracao == geracao) {
					estado = Estado.ERRO;
					futuroAtual = null;
				}
			}
			IOException falha = e instanceof IOException io ? io
					: new IOException(mensagemErro(e), e);
			futuro.completeExceptionally(falha);
			return futuro;
		}
		boolean interrompido = false;
		synchronized (lock) {
			if (minhaGeracao != geracao) {
				interrompido = true;
			} else {
				processo = novoProcesso;
			}
		}
		if (interrompido) {
			futuro.completeExceptionally(new IOException("Publicação interrompida"));
			destruirProcesso(novoProcesso);
			return futuro;
		}
		iniciarLeitor(novoProcesso, minhaGeracao, futuro);
		iniciarWatchdog(configuracao.timeoutPublicacaoMs(), minhaGeracao, futuro);
		return futuro;
	}

	static List<String> montarComando(Path binario, int portaLocal, ConfiguracaoPublicacao configuracao) {
		List<String> comando = new ArrayList<>();
		comando.add(binario.toString());
		comando.add("local");
		comando.add(String.valueOf(portaLocal));
		comando.add("--to");
		comando.add(configuracao.servidorBore());
		comando.add("--local-host");
		comando.add("127.0.0.1");
		if (configuracao.segredo() != null && !configuracao.segredo().isBlank()) {
			comando.add("--secret");
			comando.add(configuracao.segredo());
		}
		return List.copyOf(comando);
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
	 * Encerra o túnel e o processo, se houver. Idempotente: pode ser chamado
	 * várias vezes e a partir de qualquer estado.
	 */
	public void parar() {
		Process processoAtual;
		CompletableFuture<EnderecoPublico> futuro;
		synchronized (lock) {
			geracao++;
			estado = Estado.PARADO;
			enderecoAtual = null;
			ultimasLinhas.clear();
			processoAtual = processo;
			processo = null;
			futuro = futuroAtual;
			futuroAtual = null;
		}
		if (futuro != null && !futuro.isDone()) {
			futuro.completeExceptionally(new IOException("Publicação interrompida"));
		}
		if (processoAtual != null) {
			destruirProcesso(processoAtual);
		}
	}

	private void iniciarLeitor(Process processoAtual, long minhaGeracao, CompletableFuture<EnderecoPublico> futuro) {
		Thread.ofVirtual().name("mermar-bore-leitor").start(() -> {
			try (BufferedReader leitor = new BufferedReader(
					new InputStreamReader(processoAtual.getInputStream(), StandardCharsets.UTF_8))) {
				String linha;
				while ((linha = leitor.readLine()) != null) {
					registrarLinha(minhaGeracao, linha);
					Matcher matcher = PADRAO_ENDERECO.matcher(linha);
					if (matcher.find()) {
						concluirPublicado(minhaGeracao, futuro, matcher.group(1), matcher.group(2));
					}
				}
			} catch (IOException e) {
				registrarLinha(minhaGeracao, "Falha ao ler saída do bore: " + mensagemErro(e));
			} finally {
				aoEncerrarProcesso(processoAtual, minhaGeracao, futuro);
			}
		});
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
		LOG.debug("bore: {}", linha);
	}

	private void concluirPublicado(long minhaGeracao, CompletableFuture<EnderecoPublico> futuro, String host,
			String portaTexto) {
		EnderecoPublico endereco;
		try {
			endereco = new EnderecoPublico(host, Integer.parseInt(portaTexto));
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
		synchronized (lock) {
			if (minhaGeracao != geracao) {
				return;
			}
			if (processo == processoAtual) {
				processo = null;
			}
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
		if (falhar) {
			IOException falha = new IOException(
					"O túnel público encerrou antes de publicar o endereço." + detalhe);
			futuro.completeExceptionally(falha);
		}
	}

	private void iniciarWatchdog(long timeoutMs, long minhaGeracao, CompletableFuture<EnderecoPublico> futuro) {
		long espera = Math.max(1L, timeoutMs);
		Thread.ofVirtual().name("mermar-bore-timeout").start(() -> {
			try {
				Thread.sleep(espera);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
			Process processoAtual = null;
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
				detalhe = formatarDiagnostico();
				expirou = true;
			}
			if (!expirou) {
				return;
			}
			IOException falha = new IOException("Tempo esgotado (" + timeoutMs
					+ " ms) aguardando o endereço público do bore." + detalhe);
			futuro.completeExceptionally(falha);
			if (processoAtual != null) {
				destruirProcesso(processoAtual);
			}
		});
	}

	private String formatarDiagnostico() {
		if (ultimasLinhas.isEmpty()) {
			return "";
		}
		return " Últimas linhas: " + String.join(" | ", ultimasLinhas);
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
			LOG.debug("Falha ao encerrar processo do bore: {}", e.getMessage());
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
