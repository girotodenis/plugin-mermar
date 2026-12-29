package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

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

	/**
	 * Navio perdido em combate de tripulação sem reivindicação do adversário,
	 * preservado por {@code NAVIO_COM_UMA_HISTORIA} para o novo capitão iniciar
	 * com ele na mesma zona do combate, mantendo o dano (fora da tripulação) e
	 * recuperando a tripulação.
	 *
	 * @param jogadorId  jogador derrotado que receberá o navio na sucessão
	 * @param cartaId    carta de glória preservada para a oferta
	 * @param tipo       tipo da embarcação preservada
	 * @param danos      danos por local de impacto, exceto tripulação
	 * @param posicao    posição (zona do combate) em que o novo capitão inicia
	 * @param confirmado {@code true} quando o dono já confirmou o uso da carta
	 */
	public record NavioPreservado(String jogadorId, String cartaId, TipoNavio tipo,
			Map<LocalImpacto, Integer> danos, PosicaoNavio posicao, boolean confirmado) {

		public NavioPreservado {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			cartaId = cartaId == null ? "" : cartaId.trim();
			Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
			EnumMap<LocalImpacto, Integer> copia = new EnumMap<>(LocalImpacto.class);
			if (danos != null) {
				for (Map.Entry<LocalImpacto, Integer> entrada : danos.entrySet()) {
					if (entrada.getKey() != null && entrada.getKey() != LocalImpacto.TRIPULACAO
							&& entrada.getValue() != null && entrada.getValue() > 0) {
						copia.put(entrada.getKey(), entrada.getValue());
					}
				}
			}
			danos = Collections.unmodifiableMap(copia);
			Objects.requireNonNull(posicao, "posição do navio é obrigatória");
		}

		/** Devolve cópia do registro já confirmada pelo uso da carta. */
		public NavioPreservado confirmar() {
			return new NavioPreservado(jogadorId, cartaId, tipo, danos, posicao, true);
		}
	}

	/**
	 * NPC dedicado de missão: agendado para surgir no início do próximo turno
	 * do jogador e, depois, marcado como colocado na zona (ou ignorado quando
	 * já havia um NPC pirata na zona).
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável pelo NPC
	 * @param npcId     identificador do NPC criado (vazio quando ignorado)
	 * @param zonaId    zona marítima de colocação (vazia enquanto agendado)
	 * @param colocado  {@code true} após o processamento do início do turno
	 */
	public record NpcMissao(String jogadorId, String missaoId, String npcId, String zonaId,
			boolean colocado) {

		public NpcMissao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			missaoId = missaoId == null ? "" : missaoId.trim();
			npcId = npcId == null ? "" : npcId.trim();
			zonaId = zonaId == null ? "" : zonaId.trim();
		}

		/** Indica que a missão efetivamente criou um NPC (não apenas prioridade). */
		public boolean criado() {
			return colocado && !npcId.isBlank();
		}
	}

	/**
	 * Zonas marítimas em que a missão ativa já executou o teste por zona
	 * (ex.: Magia negra: teste de Liderança em cada zona marítima alcançada).
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param zonas     zonas testadas, na ordem em que foram alcançadas
	 */
	public record ZonasTestadasMissao(String jogadorId, String missaoId, Set<String> zonas) {

		public ZonasTestadasMissao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			missaoId = missaoId == null ? "" : missaoId.trim();
			Set<String> copia = new LinkedHashSet<>();
			if (zonas != null) {
				for (String zona : zonas) {
					if (zona != null && !zona.isBlank()) {
						copia.add(zona.trim());
					}
				}
			}
			zonas = Collections.unmodifiableSet(copia);
		}
	}

	// Cada coleção é indexada pelo id do jogador e preserva a ordem de inserção.
	// Flag true = ativa para o jogador; os conjuntos são usados como marcas.
	private final Set<String> sobreviventesProtegidos = new LinkedHashSet<>();
	private final Map<String, RetornoPortoOrigem> retornosPortoOrigem = new LinkedHashMap<>();
	private final Map<String, NavioPreservado> naviosPreservados = new LinkedHashMap<>();
	private final Set<String> acumularOuroQualquerPorto = new LinkedHashSet<>();
	private final Map<String, NpcMissao> npcsMissao = new LinkedHashMap<>();
	private final Map<String, ZonasTestadasMissao> zonasTestadasMissao = new LinkedHashMap<>();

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
	 * Registra o navio perdido preservado para a sucessão do jogador, pendente
	 * de confirmação do uso de {@code NAVIO_COM_UMA_HISTORIA}.
	 *
	 * @param jogadorId jogador derrotado
	 * @param cartaId   carta preservada para a oferta
	 * @param tipo      tipo da embarcação
	 * @param danos     danos por local de impacto, exceto tripulação
	 * @param posicao   posição (zona do combate)
	 */
	public void registrarNavioPreservado(String jogadorId, String cartaId, TipoNavio tipo,
			Map<LocalImpacto, Integer> danos, PosicaoNavio posicao) {
		naviosPreservados.put(jogadorId,
				new NavioPreservado(jogadorId, cartaId, tipo, danos, posicao, false));
	}

	/**
	 * Navio preservado pendente ou confirmado do jogador, se houver.
	 *
	 * @param jogadorId jogador derrotado
	 * @return navio preservado, ou vazio
	 */
	public Optional<NavioPreservado> navioPreservado(String jogadorId) {
		return Optional.ofNullable(naviosPreservados.get(jogadorId));
	}

	/**
	 * Indica se o jogador tem navio preservado aguardando decisão ou sucessão.
	 *
	 * @param jogadorId jogador derrotado
	 * @return {@code true} quando há registro preservado
	 */
	public boolean possuiNavioPreservado(String jogadorId) {
		return naviosPreservados.containsKey(jogadorId);
	}

	/**
	 * Confirma o uso da carta, marcando o navio preservado para ser consumido na
	 * sucessão do jogador.
	 *
	 * @param jogadorId jogador derrotado
	 * @return {@code true} se havia registro pendente
	 */
	public boolean confirmarNavioPreservado(String jogadorId) {
		NavioPreservado atual = naviosPreservados.get(jogadorId);
		if (atual == null) {
			return false;
		}
		naviosPreservados.put(jogadorId, atual.confirmar());
		return true;
	}

	/**
	 * Remove o navio preservado do jogador, consumindo ou descartando o plano.
	 *
	 * @param jogadorId jogador derrotado
	 * @return {@code true} se havia registro preservado
	 */
	public boolean removerNavioPreservado(String jogadorId) {
		return naviosPreservados.remove(jogadorId) != null;
	}

	/**
	 * Agenda o NPC dedicado da missão para ser colocado no início do próximo
	 * turno do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param npcId     identificador do NPC a criar
	 */
	public void agendarNpcMissao(String jogadorId, String missaoId, String npcId) {
		npcsMissao.put(Objects.requireNonNull(jogadorId, "jogador é obrigatório"),
				new NpcMissao(jogadorId, missaoId, npcId, "", false));
	}

	/**
	 * Estado do NPC de missão do jogador, se houver.
	 *
	 * @param jogadorId jogador dono da missão
	 * @return registro agendado ou colocado, ou vazio
	 */
	public Optional<NpcMissao> npcMissaoDe(String jogadorId) {
		return jogadorId == null ? Optional.empty() : Optional.ofNullable(npcsMissao.get(jogadorId));
	}

	/**
	 * Marca o NPC da missão como colocado (ou ignorado, com {@code npcId}
	 * vazio) na zona informada.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param zonaId    zona de colocação
	 * @param npcId     NPC efetivamente criado, ou vazio se já havia pirata na zona
	 */
	public void marcarNpcMissaoColocada(String jogadorId, String missaoId, String zonaId, String npcId) {
		NpcMissao atual = npcsMissao.get(jogadorId);
		if (atual == null || !atual.missaoId().equals(missaoId == null ? "" : missaoId.trim())) {
			return;
		}
		npcsMissao.put(jogadorId, new NpcMissao(jogadorId, missaoId, npcId, zonaId, true));
	}

	/**
	 * Remove o registro do NPC de missão do jogador, devolvendo o estado
	 * anterior para limpeza do NPC ativo.
	 *
	 * @param jogadorId jogador dono da missão
	 * @return registro removido, ou vazio
	 */
	public Optional<NpcMissao> removerNpcMissao(String jogadorId) {
		return jogadorId == null ? Optional.empty() : Optional.ofNullable(npcsMissao.remove(jogadorId));
	}

	/**
	 * Registra a zona marítima como testada pela missão do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param zonaId    zona marítima alcançada
	 * @return {@code true} quando a zona ainda não havia sido testada
	 */
	public boolean registrarZonaTestadaMissao(String jogadorId, String missaoId, String zonaId) {
		if (jogadorId == null || jogadorId.isBlank() || zonaId == null || zonaId.isBlank()) {
			return false;
		}
		String missaoLimpa = missaoId == null ? "" : missaoId.trim();
		String zonaLimpa = zonaId.trim();
		ZonasTestadasMissao atual = zonasTestadasMissao.get(jogadorId);
		Set<String> zonas = new LinkedHashSet<>();
		if (atual != null && atual.missaoId().equals(missaoLimpa)) {
			zonas.addAll(atual.zonas());
		}
		if (!zonas.add(zonaLimpa)) {
			return false;
		}
		zonasTestadasMissao.put(jogadorId, new ZonasTestadasMissao(jogadorId, missaoLimpa, zonas));
		return true;
	}

	/**
	 * Zonas marítimas já testadas pela missão informada do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @return zonas testadas na ordem de alcance, ou conjunto vazio
	 */
	public Set<String> zonasTestadasMissao(String jogadorId, String missaoId) {
		if (jogadorId == null) {
			return Set.of();
		}
		ZonasTestadasMissao atual = zonasTestadasMissao.get(jogadorId);
		String missaoLimpa = missaoId == null ? "" : missaoId.trim();
		if (atual == null || !atual.missaoId().equals(missaoLimpa)) {
			return Set.of();
		}
		return atual.zonas();
	}

	/**
	 * Limpa as zonas testadas da missão do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável (vazio limpa qualquer missão)
	 */
	public void limparZonasTestadasMissao(String jogadorId, String missaoId) {
		if (jogadorId == null) {
			return;
		}
		ZonasTestadasMissao atual = zonasTestadasMissao.get(jogadorId);
		String missaoLimpa = missaoId == null ? "" : missaoId.trim();
		if (atual != null && (missaoLimpa.isEmpty() || atual.missaoId().equals(missaoLimpa))) {
			zonasTestadasMissao.remove(jogadorId);
		}
	}

}
