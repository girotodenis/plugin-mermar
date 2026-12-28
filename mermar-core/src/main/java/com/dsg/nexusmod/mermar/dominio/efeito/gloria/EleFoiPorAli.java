package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarEncontroNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code ELE_FOI_POR_ALI} (CARTA-GLORIA-52).
 *
 * <p>Depois de encontrar um NPC (movimento, início de turno ou Rastrear), o
 * dono da carta pode evitar a batalha contra o NPC do encontro e, opcionalmente,
 * movê-lo para uma zona marítima adjacente escolhida. Sem zona adjacente válida
 * a carta apenas evita a batalha, mantendo o NPC na zona. O uso direto da carta
 * fora da janela é rejeitado; a oferta, o consumo da carta e o registro de
 * resolução ficam no orquestrador. Estratégia sem estado.</p>
 */
public enum EleFoiPorAli implements EfeitoGloria, EfeitoEvitarEncontroNpc {
	INSTANCIA;

	/**
	 * Rejeita o uso direto da carta fora da janela de encontro com NPC.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada ao encontrar um NPC (movimento, início de turno"
						+ " ou Rastrear); responda à decisão pendente");
	}

	@Override
	public Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId) {
		Npc npc = localizarNpc(contexto, npcId);
		if (npc == null) {
			return Optional.empty();
		}
		String origemId = npc.zonaId();
		ZonaMaritima origem = contexto.zona(origemId).orElse(null);
		String origemNome = origem == null ? origemId : origem.nome();
		List<String> destinos = new ArrayList<>();
		Map<String, String> nomes = new LinkedHashMap<>();
		if (origem != null) {
			for (String adjacente : origem.adjacentes()) {
				if (adjacente == null || adjacente.isBlank() || destinos.contains(adjacente)) {
					continue;
				}
				ZonaMaritima destino = contexto.zona(adjacente).orElse(null);
				if (destino == null) {
					continue;
				}
				destinos.add(adjacente);
				nomes.put(adjacente, destino.nome());
			}
		}
		return Optional.of(new Alvo(npc.id(), npc.capitao(), origemId, origemNome, destinos, nomes));
	}

	@Override
	public Evitacao evitar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId,
			String destino) {
		Npc npc = localizarNpc(contexto, npcId);
		if (npc == null) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					nomeCarta(gloria) + " exige um NPC válido do encontro");
		}
		String origemId = npc.zonaId();
		ZonaMaritima origem = contexto.zona(origemId).orElse(null);
		String origemNome = origem == null ? origemId : origem.nome();
		String destinoId = destino == null ? "" : destino.trim();
		if (destinoId.isEmpty()) {
			String detalhe = nomeCarta(gloria) + ": batalha contra o NPC " + npc.capitao() + " (" + npc.id()
					+ ") evitada; o NPC permaneceu na zona " + origemNome + " e a carta foi descartada";
			return new Evitacao(npc.id(), npc.capitao(), origemId, origemNome, "", "", false, detalhe);
		}
		ZonaMaritima zonaDestino = contexto.zona(destinoId).orElse(null);
		if (origem == null || zonaDestino == null || !origem.adjacenteA(destinoId)) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					nomeCarta(gloria) + ": destino deve ser uma zona marítima adjacente");
		}
		contexto.moverNpc(npc, destinoId);
		String detalhe = nomeCarta(gloria) + ": batalha contra o NPC " + npc.capitao() + " (" + npc.id()
				+ ") evitada; o NPC moveu de " + origemNome + " para " + zonaDestino.nome()
				+ " e a carta foi descartada";
		return new Evitacao(npc.id(), npc.capitao(), origemId, origemNome, destinoId, zonaDestino.nome(),
				true, detalhe);
	}

	private static Npc localizarNpc(ContextoEfeitoGloria contexto, String npcId) {
		if (npcId == null || npcId.isBlank()) {
			return null;
		}
		for (Npc candidato : contexto.npcs()) {
			if (candidato.id().equals(npcId.trim())) {
				return candidato;
			}
		}
		return null;
	}
}
