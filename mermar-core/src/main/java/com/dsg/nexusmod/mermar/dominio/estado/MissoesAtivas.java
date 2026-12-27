package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Missao;

/**
 * Estado das missões ativas e do progresso por jogador extraído de
 * {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}; consultas retornam cópias imutáveis e as mutações passam
 * por operações de domínio.
 */
public final class MissoesAtivas {

	private final List<Missao> missoes = new ArrayList<>();
	private final Map<String, Integer> contadorMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, Integer> prazoMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, Set<String>> portosMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, String> origemCargaPorChave = new LinkedHashMap<>();
	private final Set<String> beneficiosMissao = new LinkedHashSet<>();
	private boolean inicializadas;

	/**
	 * Indica se as missões já foram inicializadas a partir da mesa/catálogo.
	 *
	 * @return {@code true} após a primeira {@link #inicializar(Collection)}
	 */
	public boolean inicializadas() {
		return inicializadas;
	}

	/**
	 * Inicializa as missões ativas a partir das cartas informadas, criando uma
	 * {@link Missao} por carta. Pode ser chamada novamente sem limpar as
	 * existentes (o agregado controla o ciclo de vida).
	 *
	 * @param cartas cartas de missão iniciais
	 */
	public void inicializar(Collection<Carta> cartas) {
		inicializadas = true;
		for (Carta carta : cartas) {
			missoes.add(new Missao(carta));
		}
	}

	/**
	 * Adiciona uma missão ativa.
	 *
	 * @param missao missão a adicionar
	 */
	public void adicionar(Missao missao) {
		missoes.add(missao);
	}

	/**
	 * Remove uma missão ativa.
	 *
	 * @param missao missão a remover
	 * @return {@code true} se a missão estava ativa
	 */
	public boolean remover(Missao missao) {
		return missoes.remove(missao);
	}

	/**
	 * Cópia imutável de todas as missões ativas.
	 *
	 * @return lista imutável de missões
	 */
	public List<Missao> todas() {
		return List.copyOf(missoes);
	}

	/**
	 * Cartas de missão visíveis no tabuleiro: somente missões {@code DISPONIVEL}
	 * ou {@code REIVINDICADA}.
	 *
	 * @return lista de cartas reveláveis
	 */
	public List<Carta> cartasRevelaveisNoTabuleiro() {
		return missoes.stream()
				.filter(missao -> missao.status() == Missao.Status.DISPONIVEL
						|| missao.status() == Missao.Status.REIVINDICADA)
				.map(Missao::carta)
				.toList();
	}

	/**
	 * Localiza uma missão ativa pelo identificador (comparação com trim).
	 *
	 * @param id identificador da missão
	 * @return missão encontrada, ou {@code null}
	 */
	public Missao localizar(String id) {
		if (id == null) {
			return null;
		}
		for (Missao missao : missoes) {
			if (missao.id().equals(id.trim())) {
				return missao;
			}
		}
		return null;
	}

	/**
	 * Missão atualmente reivindicada pelo jogador, se houver.
	 *
	 * @param jogadorId identificador do jogador
	 * @return missão ativa do jogador, ou {@code null}
	 */
	public Missao ativaDoJogador(String jogadorId) {
		for (Missao missao : missoes) {
			if (missao.reivindicadaPor(jogadorId)) {
				return missao;
			}
		}
		return null;
	}

	/**
	 * Identificador da última missão disponível na ordem da lista, usado para
	 * revelar/repor missões no tabuleiro.
	 *
	 * @return id da última missão {@code DISPONIVEL}, ou string vazia
	 */
	public String ultimaDisponivelId() {
		for (int i = missoes.size() - 1; i >= 0; i--) {
			Missao missao = missoes.get(i);
			if (missao.status() == Missao.Status.DISPONIVEL) {
				return missao.id();
			}
		}
		return "";
	}

	/**
	 * Contador de progresso da missão para o jogador (chave {@code jogador|missão}).
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @return valor do contador, ou zero
	 */
	public int contador(String jogadorId, String missaoId) {
		return contadorMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	/**
	 * Incrementa em um o contador de progresso da missão para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @return novo valor do contador
	 */
	public int incrementarContador(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		int novo = contadorMissaoPorChave.getOrDefault(chave, 0) + 1;
		contadorMissaoPorChave.put(chave, novo);
		return novo;
	}

	/**
	 * Portos visitados/registrados no progresso da missão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @return conjunto imutável de ids de porto
	 */
	public Set<String> portos(String jogadorId, String missaoId) {
		return Collections.unmodifiableSet(new LinkedHashSet<>(portosInterno(jogadorId, missaoId)));
	}

	/**
	 * Registra um porto no progresso da missão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @param portoId identificador do porto
	 */
	public void adicionarPorto(String jogadorId, String missaoId, String portoId) {
		portosInterno(jogadorId, missaoId).add(portoId);
	}

	private Set<String> portosInterno(String jogadorId, String missaoId) {
		return portosMissaoPorChave.computeIfAbsent(chaveMissao(jogadorId, missaoId),
				chave -> new LinkedHashSet<>());
	}

	/**
	 * Define o prazo da missão para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @param prazo prazo em rodadas/turnos conforme a missão
	 */
	public void definirPrazo(String jogadorId, String missaoId, int prazo) {
		prazoMissaoPorChave.put(chaveMissao(jogadorId, missaoId), prazo);
	}

	/**
	 * Prazo da missão do jogador, com zero quando não definido.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @return prazo registrado ou zero
	 */
	public int prazo(String jogadorId, String missaoId) {
		return prazoMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	/**
	 * Prazo armazenado, distinguindo ausência ({@code OptionalInt.empty()}) de
	 * zero.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 * @return prazo armazenado, ou vazio
	 */
	public OptionalInt prazoArmazenado(String jogadorId, String missaoId) {
		Integer prazo = prazoMissaoPorChave.get(chaveMissao(jogadorId, missaoId));
		return prazo == null ? OptionalInt.empty() : OptionalInt.of(prazo);
	}

	/**
	 * Limpa contador, prazo e portos registrados para a missão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param missaoId identificador da missão
	 */
	public void limparEstado(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		contadorMissaoPorChave.remove(chave);
		prazoMissaoPorChave.remove(chave);
		portosMissaoPorChave.remove(chave);
	}

	/**
	 * Registra o porto de origem de uma carga do jogador (ignora campos nulos ou
	 * em branco).
	 *
	 * @param jogadorId identificador do jogador
	 * @param cargaId identificador da carga
	 * @param portoId porto de origem
	 */
	public void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
		if (jogadorId != null && !jogadorId.isBlank() && cargaId != null && !cargaId.isBlank()
				&& portoId != null && !portoId.isBlank()) {
			origemCargaPorChave.put(chaveCarga(jogadorId, cargaId), portoId);
		}
	}

	/**
	 * Porto de origem de uma carga do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param cargaId identificador da carga
	 * @return porto de origem registrado, ou string vazia
	 */
	public String origemCarga(String jogadorId, String cargaId) {
		return origemCargaPorChave.getOrDefault(chaveCarga(jogadorId, cargaId), "");
	}

	/**
	 * Remove a origem registrada de uma carga do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param cargaId identificador da carga
	 */
	public void removerOrigemCarga(String jogadorId, String cargaId) {
		origemCargaPorChave.remove(chaveCarga(jogadorId, cargaId));
	}

	/**
	 * Verifica se o jogador possui o benefício de missão informado.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do benefício
	 * @return {@code true} se o benefício está ativo
	 */
	public boolean possuiBeneficio(String jogadorId, String codigo) {
		return beneficiosMissao.contains(chaveBeneficio(jogadorId, codigo));
	}

	/**
	 * Ativa um benefício de missão para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do benefício
	 */
	public void ativarBeneficio(String jogadorId, String codigo) {
		beneficiosMissao.add(chaveBeneficio(jogadorId, codigo));
	}

	// Chaves compostas com '|' separam jogador e entidade; não colidem com ids
	// usuais e evitam mapas aninhados.
	private static String chaveMissao(String jogadorId, String missaoId) {
		return jogadorId + "|" + missaoId;
	}

	private static String chaveCarga(String jogadorId, String cargaId) {
		return jogadorId + "|" + cargaId;
	}

	private static String chaveBeneficio(String jogadorId, String codigo) {
		return jogadorId + "|" + codigo;
	}
}
