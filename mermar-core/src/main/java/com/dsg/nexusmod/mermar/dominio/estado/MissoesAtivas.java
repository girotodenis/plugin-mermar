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

	public boolean inicializadas() {
		return inicializadas;
	}

	public void inicializar(Collection<Carta> cartas) {
		inicializadas = true;
		for (Carta carta : cartas) {
			missoes.add(new Missao(carta));
		}
	}

	public void adicionar(Missao missao) {
		missoes.add(missao);
	}

	public boolean remover(Missao missao) {
		return missoes.remove(missao);
	}

	public List<Missao> todas() {
		return List.copyOf(missoes);
	}

	public List<Carta> cartasRevelaveisNoTabuleiro() {
		return missoes.stream()
				.filter(missao -> missao.status() == Missao.Status.DISPONIVEL
						|| missao.status() == Missao.Status.REIVINDICADA)
				.map(Missao::carta)
				.toList();
	}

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

	public Missao ativaDoJogador(String jogadorId) {
		for (Missao missao : missoes) {
			if (missao.reivindicadaPor(jogadorId)) {
				return missao;
			}
		}
		return null;
	}

	public String ultimaDisponivelId() {
		for (int i = missoes.size() - 1; i >= 0; i--) {
			Missao missao = missoes.get(i);
			if (missao.status() == Missao.Status.DISPONIVEL) {
				return missao.id();
			}
		}
		return "";
	}

	public int contador(String jogadorId, String missaoId) {
		return contadorMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	public int incrementarContador(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		int novo = contadorMissaoPorChave.getOrDefault(chave, 0) + 1;
		contadorMissaoPorChave.put(chave, novo);
		return novo;
	}

	public Set<String> portos(String jogadorId, String missaoId) {
		return Collections.unmodifiableSet(new LinkedHashSet<>(portosInterno(jogadorId, missaoId)));
	}

	public void adicionarPorto(String jogadorId, String missaoId, String portoId) {
		portosInterno(jogadorId, missaoId).add(portoId);
	}

	private Set<String> portosInterno(String jogadorId, String missaoId) {
		return portosMissaoPorChave.computeIfAbsent(chaveMissao(jogadorId, missaoId),
				chave -> new LinkedHashSet<>());
	}

	public void definirPrazo(String jogadorId, String missaoId, int prazo) {
		prazoMissaoPorChave.put(chaveMissao(jogadorId, missaoId), prazo);
	}

	public int prazo(String jogadorId, String missaoId) {
		return prazoMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	public OptionalInt prazoArmazenado(String jogadorId, String missaoId) {
		Integer prazo = prazoMissaoPorChave.get(chaveMissao(jogadorId, missaoId));
		return prazo == null ? OptionalInt.empty() : OptionalInt.of(prazo);
	}

	public void limparEstado(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		contadorMissaoPorChave.remove(chave);
		prazoMissaoPorChave.remove(chave);
		portosMissaoPorChave.remove(chave);
	}

	public void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
		if (jogadorId != null && !jogadorId.isBlank() && cargaId != null && !cargaId.isBlank()
				&& portoId != null && !portoId.isBlank()) {
			origemCargaPorChave.put(chaveCarga(jogadorId, cargaId), portoId);
		}
	}

	public String origemCarga(String jogadorId, String cargaId) {
		return origemCargaPorChave.getOrDefault(chaveCarga(jogadorId, cargaId), "");
	}

	public void removerOrigemCarga(String jogadorId, String cargaId) {
		origemCargaPorChave.remove(chaveCarga(jogadorId, cargaId));
	}

	public boolean possuiBeneficio(String jogadorId, String codigo) {
		return beneficiosMissao.contains(chaveBeneficio(jogadorId, codigo));
	}

	public void ativarBeneficio(String jogadorId, String codigo) {
		beneficiosMissao.add(chaveBeneficio(jogadorId, codigo));
	}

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
