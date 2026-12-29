package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Partida.ImpactoCombate;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.combate.EtapaCombate;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Projeta a visão pública do combate naval sem expor dados privados: estado do
 * combate, participantes com atributos públicos/atuais, impactos e papel do
 * visualizador ({@code AGRESSOR}, {@code DEFENSOR}, {@code CONTROLADOR_NPC} ou
 * {@code ESPECTADOR}). O número do combate e a fase acompanham a resposta para
 * o coordenador de fluxo correlacionar telas.
 */
final class ProjecaoCombatePublico {

	private ProjecaoCombatePublico() {
	}

	/** Serializa o combate para o visualizador; vazio quando não há combate. */
	static ObjetoJson combatePublicoJson(Partida.AcessoVisao acesso, String visualizadorId) {
		Combate combate = acesso.combateNaval();
		if (combate == null) {
			return ObjetoJson.empty();
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		ObjetoJson base = combate.paraJson();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		builder.put("numero", BigDecimal.valueOf(acesso.numeroCombate(combate)));
		EtapaCombate etapa = acesso.etapaCombateNaval();
		builder.put("fase", combate.encerrado() || etapa == null ? "" : etapa.name());
		String papel = "ESPECTADOR";
		String controlado = "";
		if (visualizadorId != null && visualizadorId.equals(combate.agressorId())) {
			papel = "AGRESSOR";
		} else if (visualizadorId != null && visualizadorId.equals(combate.defensorId())) {
			papel = "DEFENSOR";
		} else if (visualizadorId != null) {
			// Controle de NPC em combate também habilita a tela e identifica o participante controlado.
			for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
				if (visualizadorId.equals(acesso.controladorDeNpc(participante))) {
					papel = "CONTROLADOR_NPC";
					controlado = participante;
					break;
				}
			}
		}
		builder.put("papel", papel);
		if (!controlado.isBlank()) {
			builder.put("participanteControlado", controlado);
		}
		String zonaId = zonaDoParticipanteCombate(acesso, combate.agressorId());
		if (zonaId.isBlank()) {
			zonaId = zonaDoParticipanteCombate(acesso, combate.defensorId());
		}
		String zonaNome = acesso.nomeZona(zonaId);
		builder.put("zonaId", zonaId);
		// Fallback de nome para manter a tela de combate renderizável sem mapa carregado.
		builder.put("zonaNome", zonaNome == null || zonaNome.isBlank() ? "Mar das Antilhas" : zonaNome);
		builder.put("participantes", ListaJson.of(
				participanteCombateJson(acesso, combate.agressorId(), "AGRESSOR"),
				participanteCombateJson(acesso, combate.defensorId(), "DEFENSOR")));
		List<ValorJson> impactos = new ArrayList<>(acesso.impactosCombateAtual().size());
		for (ImpactoCombate impacto : acesso.impactosCombateAtual()) {
			impactos.add(impacto.paraJson());
		}
		builder.put("impactos", ListaJson.of(impactos.toArray(ValorJson[]::new)));
		builder.put("impactosPendentes", BigDecimal.valueOf(acesso.impactosPendentesCombate()));
		List<ValorJson> protecoes = new ArrayList<>();
		for (com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateNaval.ProtecaoInicioCombate protecao
				: acesso.protecoesInicioCombate()) {
			protecoes.add(ObjetoJson.builder()
					.put("jogador", protecao.jogadorId())
					.put("carta", protecao.nomeCarta())
					.put("acao", protecao.acao())
					.build());
		}
		if (!protecoes.isEmpty()) {
			builder.put("protecoesInicioCombate", ListaJson.of(protecoes.toArray(ValorJson[]::new)));
		}
		return builder.build();
	}

	private static String zonaDoParticipanteCombate(Partida.AcessoVisao acesso, String participanteId) {
		if (acesso.jogadores().contains(participanteId)) {
			return acesso.zonaDoJogador(participanteId);
		}
		return acesso.npcPorId(participanteId).map(Npc::zonaId).orElse("");
	}

	private static ObjetoJson participanteCombateJson(Partida.AcessoVisao acesso, String participanteId,
			String papel) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", participanteId)
				.put("papel", papel)
				.put("tipo", acesso.tipoParticipanteCombate(participanteId).name())
				.put("nome", participanteId);
		int casco;
		int cascoMax;
		int velame;
		int velameMax;
		int tripulacao;
		int tripulacaoMax;
		int canhoes;
		int canhoesMax;
		int carga;
		int cargaMax;
		int manobrabilidade;
		int navegacao;
		int lideranca;
		if (acesso.jogadores().contains(participanteId)) {
			Capitao capitao = acesso.capitaoDe(participanteId);
			Navio navio = acesso.navioDe(participanteId);
			String nacionalidade = capitao == null || capitao.nacionalidade() == null
					? "" : capitao.nacionalidade().name();
			builder.put("capitaoId", capitao == null || capitao.id() == null ? "" : capitao.id());
			builder.put("capitaoNome", capitao == null || capitao.nome() == null ? "" : capitao.nome());
			builder.put("nacionalidade", nacionalidade);
			builder.put("categoria", "");
			Npc escolta = acesso.escoltaAtivaDe(participanteId)
					.flatMap(acesso::npcPorId).orElse(null);
			if (escolta != null) {
				// Durante a escolta, o navio naval é quem luta no lugar do jogador.
				Navio navioEscolta = escolta.navioBase();
				builder.put("navioTipo", escolta.embarcacao().name());
				builder.put("navioTipoRotulo", escolta.embarcacao().rotulo());
				int rigidez = navioEscolta.rigidez();
				cascoMax = rigidez;
				casco = Math.max(0, rigidez - escolta.dano(LocalImpacto.CASCO));
				velameMax = rigidez;
				velame = Math.max(0, rigidez - escolta.dano(LocalImpacto.MASTROS));
				tripulacaoMax = navioEscolta.tripulacao();
				tripulacao = escolta.tripulacaoAtual();
				canhoesMax = navioEscolta.canhoes();
				canhoes = escolta.canhoesAtuais();
				cargaMax = navioEscolta.carga();
				carga = Math.max(0, cargaMax - escolta.dano(LocalImpacto.CARGA));
				manobrabilidade = navioEscolta.manobrabilidade();
				navegacao = escolta.pericias().navegacao();
			} else {
				builder.put("navioTipo", navio == null ? "" : navio.tipo().name());
				builder.put("navioTipoRotulo", navio == null ? "" : navio.tipo().rotulo());
				int rigidez = navio == null ? 0 : navio.rigidez();
				cascoMax = rigidez;
				casco = Math.max(0, rigidez - acesso.danoDe(participanteId, LocalImpacto.CASCO));
				velameMax = rigidez;
				velame = Math.max(0, rigidez - acesso.danoDe(participanteId, LocalImpacto.MASTROS));
				tripulacaoMax = navio == null ? 0 : navio.tripulacao();
				tripulacao = acesso.tripulacaoAtualDe(participanteId);
				canhoesMax = navio == null ? 0 : navio.canhoes();
				canhoes = acesso.canhoesAtuaisParticipante(participanteId);
				cargaMax = navio == null ? 0 : navio.carga();
				carga = Math.max(0, cargaMax - acesso.danoDe(participanteId, LocalImpacto.CARGA));
				manobrabilidade = navio == null ? 0 : navio.manobrabilidade();
				navegacao = capitao == null ? 0 : capitao.valor(Pericia.NAVEGACAO);
			}
			lideranca = acesso.liderancaParticipante(participanteId);
		} else {
			Npc npc = acesso.npcPorId(participanteId).orElse(null);
			Navio navio = npc == null ? null : npc.navioBase();
			builder.put("capitaoId", "");
			builder.put("capitaoNome", npc == null || npc.capitao() == null ? "" : npc.capitao());
			builder.put("nacionalidade", npc == null || npc.nacao() == null ? "" : npc.nacao().name());
			builder.put("categoria", npc == null || npc.categoria() == null ? "" : npc.categoria().name());
			builder.put("navioTipo", npc == null || npc.embarcacao() == null ? "" : npc.embarcacao().name());
			builder.put("navioTipoRotulo",
					npc == null || npc.embarcacao() == null ? "" : npc.embarcacao().rotulo());
			cascoMax = navio == null ? 0 : navio.rigidez();
			casco = Math.max(0, cascoMax - (npc == null ? 0 : npc.dano(LocalImpacto.CASCO)));
			velameMax = cascoMax;
			velame = Math.max(0, velameMax - (npc == null ? 0 : npc.dano(LocalImpacto.MASTROS)));
			tripulacaoMax = navio == null ? 0 : navio.tripulacao();
			tripulacao = npc == null ? 0 : npc.tripulacaoAtual();
			canhoesMax = navio == null ? 0 : navio.canhoes();
			canhoes = npc == null ? 0 : npc.canhoesAtuais();
			cargaMax = navio == null ? 0 : navio.carga();
			carga = Math.max(0, cargaMax - (npc == null ? 0 : npc.dano(LocalImpacto.CARGA)));
			manobrabilidade = navio == null ? 0 : navio.manobrabilidade();
			navegacao = npc == null ? 0 : npc.pericias().navegacao();
			lideranca = npc == null ? 0 : npc.pericias().lideranca();
		}
		List<String> destruidos = new ArrayList<>();
		for (LocalImpacto local : LocalImpacto.values()) {
			if (acesso.localDestruidoParticipante(participanteId, local)) {
				destruidos.add(local.name());
			}
		}
		builder.put("casco", BigDecimal.valueOf(casco))
				.put("cascoMax", BigDecimal.valueOf(cascoMax))
				.put("velame", BigDecimal.valueOf(velame))
				.put("velameMax", BigDecimal.valueOf(velameMax))
				.put("tripulacao", BigDecimal.valueOf(tripulacao))
				.put("tripulacaoMax", BigDecimal.valueOf(tripulacaoMax))
				.put("canhoes", BigDecimal.valueOf(canhoes))
				.put("canhoesMax", BigDecimal.valueOf(canhoesMax))
				.put("carga", BigDecimal.valueOf(carga))
				.put("cargaMax", BigDecimal.valueOf(cargaMax))
				.put("manobrabilidade", BigDecimal.valueOf(manobrabilidade))
				.put("navegacao", BigDecimal.valueOf(navegacao))
				.put("lideranca", BigDecimal.valueOf(lideranca))
				.put("afundado", acesso.localDestruidoParticipante(participanteId, LocalImpacto.CASCO))
				.put("destruidos", ListaJson.ofStrings(destruidos));
		return builder.build();
	}
}
