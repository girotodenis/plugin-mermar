package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMovimentoNavalGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code DIARIO_DO_CAPITAO} (CARTA-GLORIA-41 e 45).
 *
 * <p>Depois de ataque mercante ou batalha de abordagem, ou ao receber a carta,
 * o jogador pode mover o navio naval mais próximo exatamente uma zona na
 * direção escolhida (zona adjacente). O navio mais próximo é calculado pela
 * menor distância em zonas a partir da posição do jogador, com desempate
 * determinístico pelo identificador do NPC. A janela é aberta pelo orquestrador
 * via {@link EfeitoPosBatalha} e {@link EfeitoMovimentoNavalGloria}; o uso
 * direto fora dessas janelas é rejeitado. Estratégia sem estado.</p>
 */
public enum DiarioDoCapitao implements EfeitoGloria, EfeitoPosBatalha, EfeitoMovimentoNavalGloria {
	INSTANCIA;

	@Override
	public Set<Momento> momentosDisponiveis() {
		return Set.of(Momento.APOS_ATAQUE_MERCANTE, Momento.APOS_COMBATE_TRIPULACAO,
				Momento.AO_RECEBER_CARTA);
	}

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida na janela após ataque
	 * mercante/batalha de abordagem ou ao ser recebida.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada depois de ataque mercante ou batalha de abordagem, "
						+ "ou ao ser recebida");
	}

	@Override
	public Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		if (!contexto.possuiTabuleiro()) {
			return Optional.empty();
		}
		Npc naval = navalMaisProximo(contexto, jogadorId);
		if (naval == null) {
			return Optional.empty();
		}
		ZonaMaritima zona = contexto.zona(naval.zonaId()).orElse(null);
		if (zona == null) {
			return Optional.empty();
		}
		List<String> destinos = new ArrayList<>();
		Map<String, String> nomes = new LinkedHashMap<>();
		for (String adjacente : zona.adjacentes()) {
			ZonaMaritima destino = contexto.zona(adjacente).orElse(null);
			if (destino == null || destinos.contains(adjacente)) {
				continue;
			}
			destinos.add(adjacente);
			nomes.put(adjacente, destino.nome());
		}
		if (destinos.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new Alvo(naval.id(), naval.capitao(), naval.zonaId(), zona.nome(), destinos,
				nomes));
	}

	@Override
	public Movimento mover(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId,
			String destino) {
		Npc npc = null;
		if (npcId != null) {
			for (Npc candidato : contexto.npcs()) {
				if (candidato.id().equals(npcId)) {
					npc = candidato;
					break;
				}
			}
		}
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					nomeCarta(gloria) + " exige um navio naval válido para mover");
		}
		ZonaMaritima origem = contexto.zona(npc.zonaId()).orElse(null);
		if (origem == null) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					nomeCarta(gloria) + ": zona atual do navio naval inválida");
		}
		String zonaDestinoId = destino == null ? "" : destino.trim();
		ZonaMaritima zonaDestino = contexto.zona(zonaDestinoId).orElse(null);
		if (zonaDestino == null || !origem.adjacenteA(zonaDestinoId)) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					nomeCarta(gloria) + ": destino deve ser uma zona adjacente");
		}
		contexto.moverNpc(npc, zonaDestinoId);
		String detalhe = nomeCarta(gloria) + ": o navio naval de " + npc.capitao() + " moveu de "
				+ origem.nome() + " para " + zonaDestino.nome();
		return new Movimento(npc.id(), npc.capitao(), origem.id(), origem.nome(), zonaDestinoId,
				zonaDestino.nome(), detalhe);
	}

	private Npc navalMaisProximo(ContextoEfeitoGloria contexto, String jogadorId) {
		String origem = contexto.posicaoDe(jogadorId).map(PosicaoNavio::zonaId)
				.map(String::trim).filter(zona -> !zona.isBlank()).orElse("");
		Map<String, Integer> distancias = distanciasPorZona(contexto, origem);
		Npc melhor = null;
		int melhorDistancia = Integer.MAX_VALUE;
		for (Npc candidato : contexto.npcs()) {
			if (candidato.categoria() != CategoriaNpc.NAVAL) {
				continue;
			}
			ZonaMaritima zona = contexto.zona(candidato.zonaId()).orElse(null);
			if (zona == null || zona.adjacentes().isEmpty()) {
				continue;
			}
			int distancia = distancias.isEmpty() ? 0
					: distancias.getOrDefault(candidato.zonaId(), Integer.MAX_VALUE);
			if (melhor == null || distancia < melhorDistancia
					|| (distancia == melhorDistancia && candidato.id().compareTo(melhor.id()) < 0)) {
				melhor = candidato;
				melhorDistancia = distancia;
			}
		}
		return melhor;
	}

	private static Map<String, Integer> distanciasPorZona(ContextoEfeitoGloria contexto, String origem) {
		Map<String, Integer> distancias = new HashMap<>();
		if (origem == null || origem.isBlank() || contexto.zona(origem).isEmpty()) {
			return distancias;
		}
		ArrayDeque<String> fila = new ArrayDeque<>();
		distancias.put(origem, 0);
		fila.add(origem);
		while (!fila.isEmpty()) {
			String atual = fila.removeFirst();
			int distancia = distancias.get(atual);
			ZonaMaritima zona = contexto.zona(atual).orElse(null);
			if (zona == null) {
				continue;
			}
			for (String adjacente : zona.adjacentes()) {
				if (distancias.containsKey(adjacente) || contexto.zona(adjacente).isEmpty()) {
					continue;
				}
				distancias.put(adjacente, distancia + 1);
				fila.add(adjacente);
			}
		}
		return distancias;
	}
}
