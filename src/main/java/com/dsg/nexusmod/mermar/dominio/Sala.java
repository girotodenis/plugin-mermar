package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sala de espera com identidade dos participantes, prontidão e limites de
 * jogadores. Os limites vêm da configuração do plugin enquanto o intervalo
 * oficial permanece pendente de confirmação (seção 19 das regras).
 */
public final class Sala {

	public enum Estado {
		AGUARDANDO, INICIADA, ENCERRADA
	}

	private final String id;
	private final String nome;
	private final String anfitriaoId;
	private final int limiteMinimo;
	private final int limiteMaximo;
	private final boolean intervaloConfirmado;
	private final Map<String, MembroSala> membros = new LinkedHashMap<>();
	private Estado estado = Estado.AGUARDANDO;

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
			throw new RegraJogoException(RegraJogoException.PARTIDA_JA_INICIADA,
					"A partida já foi iniciada; entrada de novo jogador não é permitida");
		}
		String nomeLimpo = exigirTexto(nome, "nome do jogador").trim();
		String idLimpo = exigirTexto(novoId, "id do jogador");
		String tokenLimpo = exigirTexto(tokenReconexao, "token de reconexão");
		if (membros.containsKey(idLimpo)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DUPLICADO,
					"Já existe um participante com a identificação " + idLimpo);
		}
		if (membros.size() >= limiteMaximo) {
			throw new RegraJogoException(RegraJogoException.SALA_CHEIA,
					"Sala cheia: máximo de " + limiteMaximo
							+ " participantes (intervalo provisório a confirmar)");
		}
		MembroSala membro = new MembroSala(idLimpo, nomeLimpo, false, pronto, conectado, tokenLimpo);
		membros.put(idLimpo, membro);
		return membro;
	}

	public synchronized MembroSala reconectar(String jogadorId, String tokenReconexao) {
		MembroSala membro = membros.get(jogadorId);
		if (membro == null || tokenReconexao == null || !membro.tokenReconexao().equals(tokenReconexao)) {
			throw new RegraJogoException(RegraJogoException.IDENTIDADE_INVALIDA,
					"Identificação ou token de reconexão inválido");
		}
		MembroSala atualizado = membro.comConectado(true);
		membros.put(jogadorId, atualizado);
		return atualizado;
	}

	public synchronized void definirConectado(String jogadorId, boolean conectado) {
		MembroSala membro = membroObrigatorio(jogadorId);
		membros.put(jogadorId, membro.comConectado(conectado));
	}

	public synchronized void definirPronto(String jogadorId, boolean pronto) {
		if (estado != Estado.AGUARDANDO) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_JA_INICIADA,
					"Não é possível alterar a prontidão após o início da partida");
		}
		MembroSala membro = membroObrigatorio(jogadorId);
		membros.put(jogadorId, membro.comPronto(pronto));
	}

	public synchronized void removerOuDesconectar(String jogadorId) {
		MembroSala membro = membroObrigatorio(jogadorId);
		if (estado == Estado.AGUARDANDO && !membro.anfitriao()) {
			membros.remove(jogadorId);
		} else {
			membros.put(jogadorId, membro.comConectado(false));
		}
	}

	public synchronized void validarInicio(String solicitanteId) {
		if (!anfitriaoId.equals(solicitanteId)) {
			throw new RegraJogoException(RegraJogoException.NAO_ANFITRIAO,
					"Somente o anfitrião pode iniciar a partida");
		}
		if (estado != Estado.AGUARDANDO) {
			throw new RegraJogoException(RegraJogoException.INICIO_INVALIDO, "A partida já foi iniciada");
		}
		int quantidade = membros.size();
		if (quantidade < limiteMinimo || quantidade > limiteMaximo) {
			throw new RegraJogoException(RegraJogoException.INICIO_INVALIDO,
					"Início recusado: quantidade de participantes " + quantidade
							+ " fora do intervalo configurado (" + limiteMinimo + "–" + limiteMaximo
							+ ", provisório a confirmar)");
		}
		boolean todosProntos = membros.values().stream().allMatch(MembroSala::pronto);
		if (!todosProntos) {
			throw new RegraJogoException(RegraJogoException.INICIO_INVALIDO,
					"Início recusado: todos os participantes precisam estar prontos");
		}
		boolean todosConectados = membros.values().stream().allMatch(MembroSala::conectado);
		if (!todosConectados) {
			throw new RegraJogoException(RegraJogoException.INICIO_INVALIDO,
					"Início recusado: todos os participantes precisam estar conectados");
		}
	}

	public synchronized SalaSnapshot iniciar(String solicitanteId) {
		validarInicio(solicitanteId);
		estado = Estado.INICIADA;
		return snapshot();
	}

	public synchronized SalaSnapshot snapshot() {
		List<SalaSnapshot.Participante> participantes = new ArrayList<>(membros.size());
		for (MembroSala membro : membros.values()) {
			participantes.add(membro.paraSnapshot());
		}
		return new SalaSnapshot(id, nome, estado, limiteMinimo, limiteMaximo, intervaloConfirmado, anfitriaoId,
				participantes);
	}

	public synchronized MembroSala membro(String jogadorId) {
		return membros.get(jogadorId);
	}

	public synchronized List<MembroSala> membros() {
		return List.copyOf(membros.values());
	}

	public synchronized List<String> idsParticipantes() {
		return List.copyOf(membros.keySet());
	}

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
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence à sala: " + jogadorId);
		}
		return membro;
	}

	private static String exigirTexto(String valor, String campo) {
		if (valor == null || valor.isBlank()) {
			throw new RegraJogoException(RegraJogoException.NOME_INVALIDO, campo + " é obrigatório");
		}
		return valor;
	}

	@Override
	public String toString() {
		return "Sala[" + id + ", " + nome + ", " + estado + "]";
	}
}
