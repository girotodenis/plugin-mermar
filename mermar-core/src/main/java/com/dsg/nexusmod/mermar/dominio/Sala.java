package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.erro.CodigoErro;
import com.dsg.nexusmod.mermar.dominio.erro.ErroDominio;

/**
 * Sala de espera com identidade dos participantes, prontidão e limites de
 * jogadores. Os limites vêm da configuração do plugin enquanto o intervalo
 * oficial permanece pendente de confirmação (seção 19 das regras).
 */
public final class Sala {

	/** Ciclo de vida da sala. */
	public enum Estado {
		/** Aceitando entradas e alterações de prontidão. */
		AGUARDANDO,
		/** Partida iniciada; sem novas entradas ou mudanças de prontidão. */
		INICIADA,
		/** Sala encerrada. */
		ENCERRADA
	}

	private final String id;
	private final String nome;
	private final String anfitriaoId;
	private final int limiteMinimo;
	private final int limiteMaximo;
	private final boolean intervaloConfirmado;
	private final Map<String, MembroSala> membros = new LinkedHashMap<>();
	private Estado estado = Estado.AGUARDANDO;

	/**
	 * Cria a sala já com o anfitrião cadastrado (marcado pronto, mas inicialmente
	 * desconectado até a primeira conexão).
	 *
	 * @param limiteMinimo mínimo de participantes para iniciar (>= 1)
	 * @param limiteMaximo máximo de participantes (>= mínimo)
	 * @throws IllegalArgumentException quando os limites são inválidos
	 */
	public Sala(String id, String nome, String anfitriaoId, String anfitriaoNome, String anfitriaoToken,
			int limiteMinimo, int limiteMaximo, boolean intervaloConfirmado) {
		this.id = exigirTexto(id, "id da sala");
		this.nome = exigirTexto(nome, "nome da sala");
		this.anfitriaoId = exigirTexto(anfitriaoId, "id do anfitrião");
		String nomeAnfitriao = exigirTexto(anfitriaoNome, "nome do anfitrião");
		String tokenAnfitriao = exigirTexto(anfitriaoToken, "token do anfitrião");
		if (limiteMinimo < 1) {
			throw new IllegalArgumentException("Limite mínimo de jogadores deve ser ao menos 1");
		}
		if (limiteMaximo < limiteMinimo) {
			throw new IllegalArgumentException("Limite máximo de jogadores deve ser maior ou igual ao mínimo");
		}
		this.limiteMinimo = limiteMinimo;
		this.limiteMaximo = limiteMaximo;
		this.intervaloConfirmado = intervaloConfirmado;
		membros.put(this.anfitriaoId,
				new MembroSala(this.anfitriaoId, nomeAnfitriao, true, true, false, tokenAnfitriao));
	}

	/**
	 * Entra um novo participante humano, já conectado e ainda não pronto.
	 *
	 * @throws RegraJogoException quando a partida já iniciou, o id é duplicado ou a sala está cheia
	 */
	public synchronized MembroSala entrarNovo(String nome, String novoId, String tokenReconexao) {
		return adicionarParticipante(nome, novoId, tokenReconexao, false, true);
	}

	/**
	 * Adiciona um participante controlado automaticamente pelo servidor (modo
	 * teste), já conectado e pronto para permitir iniciar a partida sem um
	 * segundo cliente.
	 */
	public synchronized MembroSala entrarAutomatico(String nome, String novoId, String tokenReconexao) {
		return adicionarParticipante(nome, novoId, tokenReconexao, true, true);
	}

	private MembroSala adicionarParticipante(String nome, String novoId, String tokenReconexao, boolean pronto,
			boolean conectado) {
		if (estado != Estado.AGUARDANDO) {
			throw ErroDominio.de(CodigoErro.PARTIDA_JA_INICIADA,
					"A partida já foi iniciada; entrada de novo jogador não é permitida")
					.comContexto("sala", id)
					.paraRegraJogoException();
		}
		String nomeLimpo = exigirTexto(nome, "nome do jogador").trim();
		String idLimpo = exigirTexto(novoId, "id do jogador");
		String tokenLimpo = exigirTexto(tokenReconexao, "token de reconexão");
		if (membros.containsKey(idLimpo)) {
			throw ErroDominio.de(CodigoErro.JOGADOR_DUPLICADO,
					"Já existe um participante com a identificação " + idLimpo)
					.comContexto("jogador", idLimpo)
					.paraRegraJogoException();
		}
		if (membros.size() >= limiteMaximo) {
			throw ErroDominio.de(CodigoErro.SALA_CHEIA,
					"Sala cheia: máximo de " + limiteMaximo
							+ " participantes (intervalo provisório a confirmar)")
					.comContexto("limiteMaximo", String.valueOf(limiteMaximo))
					.paraRegraJogoException();
		}
		MembroSala membro = new MembroSala(idLimpo, nomeLimpo, false, pronto, conectado, tokenLimpo);
		membros.put(idLimpo, membro);
		return membro;
	}

	/**
	 * Revalida a identidade pelo token secreto e marca o participante como
	 * conectado.
	 *
	 * @throws RegraJogoException quando o id ou o token não conferem
	 */
	public synchronized MembroSala reconectar(String jogadorId, String tokenReconexao) {
		MembroSala membro = membros.get(jogadorId);
		if (membro == null || tokenReconexao == null || !membro.tokenReconexao().equals(tokenReconexao)) {
			throw ErroDominio.de(CodigoErro.IDENTIDADE_INVALIDA,
					"Identificação ou token de reconexão inválido")
					.comContexto("jogador", jogadorId)
					.paraRegraJogoException();
		}
		MembroSala atualizado = membro.comConectado(true);
		membros.put(jogadorId, atualizado);
		return atualizado;
	}

	/** Atualiza o estado de conexão de um participante existente. */
	public synchronized void definirConectado(String jogadorId, boolean conectado) {
		MembroSala membro = membroObrigatorio(jogadorId);
		membros.put(jogadorId, membro.comConectado(conectado));
	}

	/**
	 * Atualiza a prontidão do participante; não permitido após o início da
	 * partida.
	 */
	public synchronized void definirPronto(String jogadorId, boolean pronto) {
		if (estado != Estado.AGUARDANDO) {
			throw ErroDominio.de(CodigoErro.PARTIDA_JA_INICIADA,
					"Não é possível alterar a prontidão após o início da partida")
					.comContexto("sala", id)
					.paraRegraJogoException();
		}
		MembroSala membro = membroObrigatorio(jogadorId);
		membros.put(jogadorId, membro.comPronto(pronto));
	}

	/**
	 * Remove o participante se a sala ainda aguarda e ele não é o anfitrião;
	 * caso contrário, apenas o marca como desconectado.
	 */
	public synchronized void removerOuDesconectar(String jogadorId) {
		MembroSala membro = membroObrigatorio(jogadorId);
		if (estado == Estado.AGUARDANDO && !membro.anfitriao()) {
			membros.remove(jogadorId);
		} else {
			membros.put(jogadorId, membro.comConectado(false));
		}
	}

	/**
	 * Valida as condições para iniciar a partida: solicitante é o anfitrião,
	 * sala aguardando, quantidade no intervalo [minimo, maximo], todos prontos e
	 * todos conectados.
	 *
	 * @throws RegraJogoException com o código de erro específico da primeira condição violada
	 */
	public synchronized void validarInicio(String solicitanteId) {
		if (!anfitriaoId.equals(solicitanteId)) {
			throw ErroDominio.de(CodigoErro.NAO_ANFITRIAO,
					"Somente o anfitrião pode iniciar a partida")
					.comContexto("solicitante", solicitanteId)
					.paraRegraJogoException();
		}
		if (estado != Estado.AGUARDANDO) {
			throw ErroDominio.de(CodigoErro.INICIO_INVALIDO, "A partida já foi iniciada")
					.comContexto("sala", id)
					.paraRegraJogoException();
		}
		int quantidade = membros.size();
		if (quantidade < limiteMinimo || quantidade > limiteMaximo) {
			throw ErroDominio.de(CodigoErro.INICIO_INVALIDO,
					"Início recusado: quantidade de participantes " + quantidade
							+ " fora do intervalo configurado (" + limiteMinimo + "–" + limiteMaximo
							+ ", provisório a confirmar)")
					.comContexto("quantidade", String.valueOf(quantidade))
					.paraRegraJogoException();
		}
		boolean todosProntos = membros.values().stream().allMatch(MembroSala::pronto);
		if (!todosProntos) {
			throw ErroDominio.de(CodigoErro.INICIO_INVALIDO,
					"Início recusado: todos os participantes precisam estar prontos")
					.comContexto("sala", id)
					.paraRegraJogoException();
		}
		boolean todosConectados = membros.values().stream().allMatch(MembroSala::conectado);
		if (!todosConectados) {
			throw ErroDominio.de(CodigoErro.INICIO_INVALIDO,
					"Início recusado: todos os participantes precisam estar conectados")
					.comContexto("sala", id)
					.paraRegraJogoException();
		}
	}

	/** Valida o início, muda o estado para {@link Estado#INICIADA} e devolve o snapshot público. */
	public synchronized SalaSnapshot iniciar(String solicitanteId) {
		validarInicio(solicitanteId);
		estado = Estado.INICIADA;
		return snapshot();
	}

	/** Retrato imutável e público da sala (sem tokens de reconexão). */
	public synchronized SalaSnapshot snapshot() {
		List<SalaSnapshot.Participante> participantes = new ArrayList<>(membros.size());
		for (MembroSala membro : membros.values()) {
			participantes.add(membro.paraSnapshot());
		}
		return new SalaSnapshot(id, nome, estado, limiteMinimo, limiteMaximo, intervaloConfirmado, anfitriaoId,
				participantes);
	}

	/** Membro pelo id, ou {@code null} quando não pertence à sala. */
	public synchronized MembroSala membro(String jogadorId) {
		return membros.get(jogadorId);
	}

	/** Cópia imutável dos membros (inclui o token secreto; uso interno). */
	public synchronized List<MembroSala> membros() {
		return List.copyOf(membros.values());
	}

	/** Ids dos participantes na ordem de entrada. */
	public synchronized List<String> idsParticipantes() {
		return List.copyOf(membros.keySet());
	}

	/** Indica se a sala já saiu do estado de espera (iniciada ou encerrada). */
	public synchronized boolean estaIniciada() {
		return estado != Estado.AGUARDANDO;
	}

	public String id() {
		return id;
	}

	public String nome() {
		return nome;
	}

	public String anfitriaoId() {
		return anfitriaoId;
	}

	public int limiteMinimo() {
		return limiteMinimo;
	}

	public int limiteMaximo() {
		return limiteMaximo;
	}

	public boolean intervaloConfirmado() {
		return intervaloConfirmado;
	}

	private MembroSala membroObrigatorio(String jogadorId) {
		MembroSala membro = jogadorId == null ? null : membros.get(jogadorId);
		if (membro == null) {
			throw ErroDominio.de(CodigoErro.JOGADOR_DESCONHECIDO,
					"Jogador não pertence à sala: " + jogadorId)
					.comContexto("jogador", jogadorId)
					.paraRegraJogoException();
		}
		return membro;
	}

	private static String exigirTexto(String valor, String campo) {
		if (valor == null || valor.isBlank()) {
			throw ErroDominio.de(CodigoErro.NOME_INVALIDO, campo + " é obrigatório")
					.comContexto("campo", campo)
					.paraRegraJogoException();
		}
		return valor;
	}

	@Override
	public String toString() {
		return "Sala[" + id + ", " + nome + ", " + estado + "]";
	}
}
