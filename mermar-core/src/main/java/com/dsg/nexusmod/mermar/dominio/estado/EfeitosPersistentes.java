package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Flags e bônus persistentes por jogador aplicados por efeitos de glória,
 * extraídos de {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}.
 */
public final class EfeitosPersistentes {

	/**
	 * Plano de retorno pendente de {@code SOBREVIVENTE}: o capitão conservado
	 * volta no próprio turno seguinte ao porto de origem do capitão.
	 *
	 * @param jogadorId   jogador que retornará
	 * @param portoOrigem porto de origem do capitão conservado
	 */
	public record RetornoPortoOrigem(String jogadorId, String portoOrigem) {

		public RetornoPortoOrigem {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			portoOrigem = portoOrigem == null ? "" : portoOrigem.trim();
		}
	}

	// Cada coleção é indexada pelo id do jogador e preserva a ordem de inserção.
	// Flag true = ativa para o jogador; os conjuntos são usados como marcas.
	private final Set<String> sobreviventesProtegidos = new LinkedHashSet<>();
	private final Map<String, RetornoPortoOrigem> retornosPortoOrigem = new LinkedHashMap<>();
	private final Set<String> acumularOuroQualquerPorto = new LinkedHashSet<>();
	private final Map<String, Integer> bonusContrabandoPorJogador = new LinkedHashMap<>();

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
	 * Agenda o retorno pendente de {@code SOBREVIVENTE} para o início do próximo
	 * turno do jogador no porto de origem informado.
	 *
	 * @param jogadorId   jogador que retornará
	 * @param portoOrigem porto de origem do capitão conservado
	 */
	public void registrarRetornoPortoOrigem(String jogadorId, String portoOrigem) {
		retornosPortoOrigem.put(jogadorId, new RetornoPortoOrigem(jogadorId, portoOrigem));
	}

	/**
	 * Retorno pendente de {@code SOBREVIVENTE} do jogador, se houver.
	 *
	 * @param jogadorId identificador do jogador
	 * @return retorno agendado, ou vazio
	 */
	public Optional<RetornoPortoOrigem> retornoPortoOrigem(String jogadorId) {
		return Optional.ofNullable(retornosPortoOrigem.get(jogadorId));
	}

	/**
	 * Indica se o jogador tem retorno pendente de {@code SOBREVIVENTE}.
	 *
	 * @param jogadorId identificador do jogador
	 * @return {@code true} quando há retorno agendado
	 */
	public boolean possuiRetornoPortoOrigem(String jogadorId) {
		return retornosPortoOrigem.containsKey(jogadorId);
	}

	/**
	 * Remove o retorno pendente do jogador, consumindo o plano ao aplicar o
	 * retorno ou ao limpá-lo.
	 *
	 * @param jogadorId identificador do jogador
	 * @return {@code true} se havia retorno agendado
	 */
	public boolean removerRetornoPortoOrigem(String jogadorId) {
		return retornosPortoOrigem.remove(jogadorId) != null;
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

}
