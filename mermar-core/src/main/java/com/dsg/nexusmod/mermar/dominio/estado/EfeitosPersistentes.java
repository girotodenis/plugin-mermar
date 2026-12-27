package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Flags e bônus persistentes por jogador aplicados por efeitos de glória,
 * extraídos de {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}.
 */
public final class EfeitosPersistentes {

	private final Set<String> sobreviventesProtegidos = new LinkedHashSet<>();
	private final Set<String> acumularOuroQualquerPorto = new LinkedHashSet<>();
	private final Map<String, Integer> bonusContrabandoPorJogador = new LinkedHashMap<>();
	private final Set<String> exploracaoHabilAtiva = new LinkedHashSet<>();
	private final Set<String> neblinaCombateAtiva = new LinkedHashSet<>();
	private final Set<String> navioComHistoriaAtivo = new LinkedHashSet<>();

	public void adicionarSobreviventeProtegido(String jogadorId) {
		sobreviventesProtegidos.add(jogadorId);
	}

	public boolean removerSobreviventeProtegido(String jogadorId) {
		return sobreviventesProtegidos.remove(jogadorId);
	}

	public boolean possuiAcumularOuroQualquerPorto(String jogadorId) {
		return acumularOuroQualquerPorto.contains(jogadorId);
	}

	public void permitirAcumularOuroQualquerPorto(String jogadorId) {
		acumularOuroQualquerPorto.add(jogadorId);
	}

	public void removerAcumularOuroQualquerPorto(String jogadorId) {
		acumularOuroQualquerPorto.remove(jogadorId);
	}

	public void definirBonusContrabando(String jogadorId, int sucessos) {
		bonusContrabandoPorJogador.put(jogadorId, sucessos);
	}

	public Integer removerBonusContrabando(String jogadorId) {
		return bonusContrabandoPorJogador.remove(jogadorId);
	}

	public void ativarExploracaoHabil(String jogadorId) {
		exploracaoHabilAtiva.add(jogadorId);
	}

	public void ativarNeblina(String jogadorId) {
		neblinaCombateAtiva.add(jogadorId);
	}

	public void ativarNavioComHistoria(String jogadorId) {
		navioComHistoriaAtivo.add(jogadorId);
	}
}
