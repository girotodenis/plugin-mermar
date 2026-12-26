package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/** Fixtures determinísticas da fase 11 (combate naval e de tripulação). */
final class FixtureFase11 {

	private FixtureFase11() {
	}

	static Partida partida(Dado dado) {
		return FixtureFase10.partida(dado);
	}

	static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return new Navio("NAVIO-TESTE", TipoNavio.ESCUNA, rigidez, carga, tripulacao, canhoes, manobrabilidade,
				false);
	}

	static void definirNavios(Partida partida, Navio j1, Navio j2) {
		partida.preparacao().substituirNavio("J1", Objects.requireNonNull(j1, "navio J1 é obrigatório"));
		partida.preparacao().substituirNavio("J2", Objects.requireNonNull(j2, "navio J2 é obrigatório"));
	}

	static void adicionarEstado(Partida partida, String jogador, ObjetoJson extras) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		if (extras != null) {
			for (String chave : extras.keys()) {
				builder.put(chave, extras.get(chave));
			}
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	static void definirDanos(Partida partida, String jogador, String local, int pontos) {
		ObjetoJson danosAtuais = partida.estadoPrivado(jogador) == null ? ObjetoJson.empty()
				: partida.estadoPrivado(jogador).getObject("danos").orElse(ObjetoJson.empty());
		ObjetoJson.Builder danos = ObjetoJson.builder();
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put(local.toLowerCase(java.util.Locale.ROOT), BigDecimal.valueOf(pontos));
		adicionarEstado(partida, jogador, ObjetoJson.builder().put("danos", danos.build()).build());
	}

	static void definirArmas(Partida partida, String jogador, String... armas) {
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("armasEspeciais", ListaJson.ofStrings(java.util.List.of(armas))).build());
	}

	static void definirModificacoes(Partida partida, String jogador, TipoModificacao... mods) {
		java.util.List<String> nomes = java.util.Arrays.stream(mods).map(Enum::name).toList();
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("modificacoes", ListaJson.ofStrings(nomes)).build());
	}

	static void definirCarga(Partida partida, String jogador, Carga... cargas) {
		java.util.List<ValorJson> valores = java.util.Arrays.stream(cargas)
				.map(carga -> (ValorJson) carga.paraJson()).toList();
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("carga", ListaJson.of(valores.toArray(ValorJson[]::new))).build());
	}

	static Partida.ResultadoComando responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = Objects.requireNonNull(partida.decisaoPendente(),
				"não existe decisão pendente");
		ObjetoJson.Builder comando = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id());
		if (opcao != null) {
			comando.put("opcao", opcao);
		}
		return partida.aplicarComando(decisao.jogadorId(),
				partida.ultimaSequencia(decisao.jogadorId()) + 1, comando.build());
	}

	static Npc npcPirata(String id, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				new Pericias(2, 2, 2, 0), zona, false);
	}
}
