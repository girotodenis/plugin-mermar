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

	// Cada coleção é indexada pelo id do jogador e preserva a ordem de inserção.
	// Flag true = ativa para o jogador; os conjuntos são usados como marcas.
	private final Set<String> sobreviventesProtegidos = new LinkedHashSet<>();
	private final Set<String> acumularOuroQualquerPorto = new LinkedHashSet<>();
	private final Map<String, Integer> bonusContrabandoPorJogador = new LinkedHashMap<>();
	private final Set<String> exploracaoHabilAtiva = new LinkedHashSet<>();
	private final Set<String> neblinaCombateAtiva = new LinkedHashSet<>();
	private final Set<String> navioComHistoriaAtivo = new LinkedHashSet<>();

	/**
	 * Ativa a proteção de sobrevivente (efeito de glória Sobrevivente) para o
	 * jogador, impedindo a perda total da tripulação/eliminação.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void adicionarSobreviventeProtegido(String jogadorId) {
		sobreviventesProtegidos.add(jogadorId);
	}

	/**
	 * Remove a proteção de sobrevivente do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return {@code true} se a proteção estava ativa
	 */
	public boolean removerSobreviventeProtegido(String jogadorId) {
		return sobreviventesProtegidos.remove(jogadorId);
	}

	/**
	 * Consulta se o jogador pode acumular ouro em qualquer porto (efeito de
	 * glória AcumularEmQualquerPorto).
	 *
	 * @param jogadorId identificador do jogador
	 * @return {@code true} quando a permissão está ativa
	 */
	public boolean possuiAcumularOuroQualquerPorto(String jogadorId) {
		return acumularOuroQualquerPorto.contains(jogadorId);
	}

	/**
	 * Concede ao jogador a permissão de acumular ouro em qualquer porto.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void permitirAcumularOuroQualquerPorto(String jogadorId) {
		acumularOuroQualquerPorto.add(jogadorId);
	}

	/**
	 * Revoga a permissão de acumular ouro em qualquer porto.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void removerAcumularOuroQualquerPorto(String jogadorId) {
		acumularOuroQualquerPorto.remove(jogadorId);
	}

	/**
	 * Registra bônus de sucessos de contrabando acumulado pelo jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param sucessos quantidade de sucessos bonus
	 */
	public void definirBonusContrabando(String jogadorId, int sucessos) {
		bonusContrabandoPorJogador.put(jogadorId, sucessos);
	}

	/**
	 * Consome o bônus de contrabando do jogador, se houver.
	 *
	 * @param jogadorId identificador do jogador
	 * @return sucessos bonus removidos, ou {@code null} se não havia bônus
	 */
	public Integer removerBonusContrabando(String jogadorId) {
		return bonusContrabandoPorJogador.remove(jogadorId);
	}

	/**
	 * Ativa a exploração hábil do jogador (efeito de glória ExploracaoHabil).
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void ativarExploracaoHabil(String jogadorId) {
		exploracaoHabilAtiva.add(jogadorId);
	}

	/**
	 * Ativa a neblina de combate do jogador (efeito de glória Neblina).
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void ativarNeblina(String jogadorId) {
		neblinaCombateAtiva.add(jogadorId);
	}

	/**
	 * Ativa o efeito Navio com uma História do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void ativarNavioComHistoria(String jogadorId) {
		navioComHistoriaAtivo.add(jogadorId);
	}
}
