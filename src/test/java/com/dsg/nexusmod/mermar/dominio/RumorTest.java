package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;

class RumorTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, JsonObject comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, JsonObject comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static JsonObject passar() {
		return JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		enviar(partida, "J2", passar());
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static JsonObject atividade(String atividade) {
		return JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	@Test
	void obterRumorPagaDoisTestaInfluenciaEMantemCartaEmSegredo() {
		Partida partida = FixtureFase08.partida();
		Partida.ResultadoComando obteve = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(obteve.aplicado());
		assertTrue(obteve.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(8, partida.ouro("J1"), "10 iniciais − 2 ouros do rumor");
		assertEquals(1, partida.testesPericia().size());
		assertEquals(Pericia.INFLUENCIA, partida.testesPericia().get(0).pericia());
		Rumor rumor = partida.rumorDe("J1").orElseThrow();
		assertEquals("RUMOR-01", rumor.id());
		assertEquals(2, partida.acoesRestantes(), "obter rumor faz parte da ação de porto");

		String publica = partida.visaoPublicaPara("J2").paraJson().toString();
		assertFalse(publica.contains("RUMOR-01"), "visão pública não revela o rumor");
		assertFalse(publica.contains("Rumor verdadeiro de porto"), "visão pública não revela o texto do rumor");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("RUMOR-01"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("RUMOR-01"));

		Partida.ResultadoComando investigou = enviar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		assertTrue(investigou.aplicado());
		assertTrue(investigou.resultado().getBoolean("sucesso").orElse(false));
		assertTrue(investigou.resultado().getBoolean("cartaRevelada").orElse(false));
		assertTrue(partida.rumorDe("J1").isEmpty());
		assertEquals(13, partida.ouro("J1"), "8 restantes + 5 de recompensa do rumor");
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(2, partida.preparacao().cartasGloria("J1").size());
		assertEquals(1, partida.preparacao().rumoresNoDescarte());
		assertTrue(partida.registrosGloriaDe("J1").stream()
				.anyMatch(registro -> registro.motivo() == MotivoGloria.RUMOR_VERDADEIRO));
	}

	@Test
	void rumorFalsoNoTesteDeInvestigacaoEDescartadoSemGloria() {
		FaceDado[] faces = new FaceDado[] { FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS };
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(faces));
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertTrue(partida.rumorDe("J1").isPresent());
		int cartasAntes = partida.preparacao().cartasGloria("J1").size();

		Partida.ResultadoComando investigou = enviar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		assertTrue(investigou.aplicado());
		assertFalse(investigou.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(partida.rumorDe("J1").isEmpty(), "rumor falso é descartado");
		assertEquals(1, partida.preparacao().rumoresNoDescarte());
		assertEquals(0, partida.gloriaPublica("J1"));
		assertEquals(cartasAntes, partida.preparacao().cartasGloria("J1").size());
		assertEquals(8, partida.ouro("J1"));
	}

	@Test
	void limiteDeUmRumorDevolveRejeitadoAoBaralhoECoexisteComTesteDeAcaoDePorto() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("RUMOR-01", partida.rumorDe("J1").orElseThrow().id());
		int restantesAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando segundo = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(segundo.aplicado());
		assertTrue(segundo.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertEquals(java.util.List.of("RUMOR-01", "RUMOR-02"), partida.decisaoPendente().opcoes());
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString().contains("RUMOR-02"));
		assertTrue(partida.visaoPrivadaPara("J2").paraJson().toString().contains("RUMOR-02") == false);

		assertTrue(enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", "RUMOR-02")
				.build()).aplicado());
		assertEquals("RUMOR-02", partida.rumorDe("J1").orElseThrow().id());
		assertEquals(restantesAntes, partida.preparacao().cartasRestantes(TipoCarta.RUMOR),
				"rumor rejeitado (RUMOR-01) volta ao baralho");
	}

	@Test
	void rumorEspecialFicaVisivelECoexisteComORumorSecreto() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("RUMOR-01", partida.rumorDe("J1").orElseThrow().id());
		avancarParaProximoTurnoDeJ1(partida);

		for (int i = 0; i < 3; i++) {
			assertTrue(partida.preparacao().comprarCarta(TipoCarta.RUMOR).isPresent(),
					"descarta RUMOR-02..04 para alcançar o rumor especial de teste");
		}
		Partida.ResultadoComando especial = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(especial.aplicado());
		assertTrue(especial.resultado().getBoolean("rumorEspecial").orElse(false));
		assertFalse(especial.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(partida.decisaoPendente() == null, "rumor especial não abre escolha de limite");
		assertEquals("RUMOR-01", partida.rumorDe("J1").orElseThrow().id(),
				"rumor secreto atual é preservado");
		assertEquals(1, partida.rumoresVisiveisDe("J1").size());
		assertEquals("RUMOR-05", partida.rumoresVisiveisDe("J1").get(0).id());
		assertTrue(partida.visaoPublicaPara("J2").paraJson().toString().contains("RUMOR-05"),
				"rumor especial mantido visível aparece na visão pública");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("RUMOR-05"));
		assertEquals(6, partida.ouro("J1"), "10 iniciais − 2 do primeiro rumor − 2 do especial");
	}

	@Test
	void investigacaoNoMarValidaLocalEAcaoERevelaSomenteQuandoExigido() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertTrue(enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", "RUMOR-02")
				.build()).aplicado());

		RegraJogoException acaoErrada = recusar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		assertEquals(RegraJogoException.RUMOR_ACAO_INVALIDA, acaoErrada.codigo());
		RegraJogoException localErrado = recusar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build());
		assertEquals(RegraJogoException.RUMOR_LOCAL_INVALIDO, localErrado.codigo());

		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01")
				.build()).aplicado());
		assertEquals(2, partida.acoesRestantes());
		Partida.ResultadoComando investigou = enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build());
		assertTrue(investigou.aplicado());
		assertTrue(investigou.resultado().getBoolean("sucesso").orElse(false));
		assertFalse(investigou.resultado().getBoolean("cartaRevelada").orElse(true));
		assertTrue(partida.rumorDe("J1").isEmpty());
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(2, partida.preparacao().cartasGloria("J1").size());
		String publica = partida.visaoPublicaPara("J2").paraJson().toString();
		assertFalse(publica.contains("RUMOR-02"), "rumor sem revelação obrigatória não aparece na visão pública");
		assertFalse(publica.contains("Rumor de mar"), "texto do rumor não vaza na visão pública");
		assertEquals(1, partida.acoesRestantes(), "investigar por Rastrear consome a ação");
	}

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(Catalogo.carregar(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.CARAVELA);
		preparacao.escolherNavio("J2", TipoNavio.ESCUNA);
		return new Partida("M-RUMOR", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static void descartarRumoresAte(Partida partida, int quantidade) {
		for (int i = 0; i < quantidade; i++) {
			assertTrue(partida.preparacao().comprarCarta(TipoCarta.RUMOR).isPresent());
		}
	}

	private static JsonObject investigarNoMar() {
		return JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build();
	}

	private static void resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	@Test
	void rumorOficialPerdidoNoMarAplicaOuroERemoveRecompensaHolandesa() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 7);
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		Rumor rumor = partida.rumorDe("J1").orElseThrow();
		assertEquals("CARTA-RUMOR-08", rumor.id());
		assertFalse(rumor.placeholder(), "catálogo consolidado");
		assertTrue(rumor.efeitoProvisorioAplicavel());
		partida.definirRecompensa("J1", Nacao.HOLANDA, 3);
		partida.registrarMovimento("J1", "Z12", "");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando investigou = enviar(partida, "J1", investigarNoMar());
		assertTrue(investigou.aplicado());
		assertTrue(investigou.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.PERDIDO_NO_MAR, investigou.resultado().getString("efeitoCodigo").orElse(""));
		assertTrue(investigou.resultado().getString("efeitoDetalhe").orElse("").contains("10 ouros"));
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.HOLANDA));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertTrue(partida.rumorDe("J1").isEmpty());
		assertEquals(1, partida.preparacao().rumoresNoDescarte(),
				"R08 não possui manter-visível e vai ao descarte");
		String privada = partida.visaoPrivadaPara("J1").paraJson().toString();
		assertTrue(privada.contains(EfeitoCarta.PERDIDO_NO_MAR));
		assertTrue(privada.contains("10 ouros"));
		String publica = partida.visaoPublicaPara("J2").paraJson().toString();
		assertFalse(publica.contains("CARTA-RUMOR-08"));
		assertFalse(publica.contains(EfeitoCarta.PERDIDO_NO_MAR));
		assertFalse(publica.contains("recompensas HOLANDA removidas"));
	}

	@Test
	void rumorOficialPostoComercialHolandesAplicaOuroCargasERecompensa() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 4);
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		Rumor rumor = partida.rumorDe("J1").orElseThrow();
		assertEquals("CARTA-RUMOR-05", rumor.id());
		partida.registrarMovimento("J1", "Z13", "");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando investigou = enviar(partida, "J1", investigarNoMar());
		assertTrue(investigou.aplicado());
		assertTrue(investigou.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.POSTO_COMERCIAL_HOLANDES,
				investigou.resultado().getString("efeitoCodigo").orElse(""));
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(5, partida.carga("J1").size(), "cinco cartas de carga do metadado recompensa-carga");
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.HOLANDA));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString()
				.contains("Posto comercial holandês"));
	}

	@Test
	void rumorOficialLasTresTorresAbreEscolhaEAplicaOpcaoSelecionada() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 5);
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		Rumor rumor = partida.rumorDe("J1").orElseThrow();
		assertEquals("CARTA-RUMOR-06", rumor.id());
		partida.registrarMovimento("J1", "Z16", "");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando investigou = enviar(partida, "J1", investigarNoMar());
		assertTrue(investigou.aplicado());
		assertTrue(investigou.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.decisaoPendente());
		assertEquals(List.of("15-ouros+recompensa-espanhola", "rumor+5-ouros"),
				partida.decisaoPendente().opcoes());

		resolverDecisao(partida, "15-ouros+recompensa-espanhola");
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString()
				.contains("Las Tres Torres: opção 1"));
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString()
				.contains("Las Tres Torres"));
	}

	@Test
	void rumorOficialComMetadadoAusenteOuEfeitoNaoImplementadoFicaBloqueado() {
		Partida semAcaoLocal = partidaOficial();
		descartarRumoresAte(semAcaoLocal, 19);
		assertTrue(enviar(semAcaoLocal, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("CARTA-RUMOR-20", semAcaoLocal.rumorDe("J1").orElseThrow().id());
		RegraJogoException placeholder = recusar(semAcaoLocal, "J1", investigarNoMar());
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, placeholder.codigo());
		assertTrue(placeholder.getMessage().contains("ação"));

		Partida naoImplementado = partidaOficial();
		descartarRumoresAte(naoImplementado, 1);
		assertTrue(enviar(naoImplementado, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("CARTA-RUMOR-02", naoImplementado.rumorDe("J1").orElseThrow().id());
		naoImplementado.registrarMovimento("J1", "Z09", "");
		RegraJogoException efeito = recusar(naoImplementado, "J1", investigarNoMar());
		assertEquals(RegraJogoException.EFEITO_NAO_IMPLEMENTADO, efeito.codigo());
		assertTrue(efeito.getMessage().contains(EfeitoCarta.ILHA_DO_TESOURO));
	}

	@Test
	void rumorAbandonadoMantidoVisivelDeixaObterRumorGratuitoEmHavana() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 14);
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("CARTA-RUMOR-15", partida.rumorDe("J1").orElseThrow().id());
		partida.registrarMovimento("J1", "Z02", "");
		assertTrue(enviar(partida, "J1", investigarNoMar()).aplicado());
		assertEquals(1, partida.rumoresVisiveisDe("J1").size());
		partida.registrarMovimento("J1", "Z02", "P02");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando obteve = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(obteve.aplicado());
		assertTrue(obteve.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.ABANDONADO, obteve.resultado().getString("efeitoRumor").orElse(""));
		assertEquals(ouroAntes, partida.ouro("J1"), "obtenção gratuita em Havana");
		assertEquals(testesAntes, partida.testesPericia().size(), "dispensa teste de Influência");
		assertTrue(partida.rumorDe("J1").isPresent());
	}

	@Test
	void rumorOficialCasamentoAplicaBonusNaVendaDoTurnoEmNassau() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 10);
		partida.registrarMovimento("J1", "Z01", "P01");
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("CARTA-RUMOR-11", partida.rumorDe("J1").orElseThrow().id());
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)).aplicado());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("Casamento"));

		Partida.ResultadoComando consulta = enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build());
		String idCarga = null;
		for (JsonValue valor : consulta.resultado().getArray("oferta").orElse(JsonArray.empty()).values()) {
			if (valor instanceof JsonObject item
					&& !"MADEIRA".equalsIgnoreCase(item.getString("mercadoria").orElse(""))) {
				idCarga = item.getString("id").orElse("");
				break;
			}
		}
		assertNotNull(idCarga, "precisa de carga não isenta na oferta");
		assertTrue(enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", JsonArray.ofStrings(List.of(idCarga)))
				.build()).aplicado());

		Partida.ResultadoComando venda = enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", JsonArray.ofStrings(List.of(idCarga)))
				.build());
		assertTrue(venda.aplicado());
		assertEquals(2, venda.resultado().getNumber("bonusRumor").orElseThrow().intValue());
	}

	@Test
	void rumorOficialGrandeSuprimentoCobraUmOuroPorCartaNoTurno() {
		Partida partida = partidaOficial();
		descartarRumoresAte(partida, 16);
		partida.registrarMovimento("J1", "Z13", "P13");
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("CARTA-RUMOR-17", partida.rumorDe("J1").orElseThrow().id());
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)).aplicado());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("Grande suprimento"));

		Partida.ResultadoComando consulta = enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build());
		String idCarga = "";
		for (JsonValue valor : consulta.resultado().getArray("oferta").orElse(JsonArray.empty()).values()) {
			if (valor instanceof JsonObject item) {
				idCarga = item.getString("id").orElse("");
				break;
			}
		}
		assertFalse(idCarga.isBlank(), "oferta de compra deve ter uma carta");
		int ouroAntes = partida.ouro("J1");
		assertTrue(enviar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", JsonArray.ofStrings(List.of(idCarga)))
				.build()).aplicado());
		assertEquals(ouroAntes - 1, partida.ouro("J1"), "custo-por-carta do Grande suprimento");
	}

	@Test
	void obterRumorPublicaCustoENovoRumorNaDecisaoDeLimite() {
		Partida partida = FixtureFase08.partida();
		Partida.ResultadoComando primeiro = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertEquals(2, primeiro.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals("RUMOR-01",
				primeiro.resultado().getObject("rumor").orElseThrow().getString("id").orElse(""));

		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando segundo = enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertEquals(2, segundo.resultado().getNumber("custo").orElseThrow().intValue());
		assertTrue(segundo.resultado().getBoolean("escolhaPendente").orElse(false));
		JsonObject rumorNovo = segundo.resultado().getObject("rumorNovo").orElseThrow();
		assertEquals("RUMOR-02", rumorNovo.getString("id").orElse(""));
		assertTrue(rumorNovo.getString("texto").orElse("").contains("Rumor"));
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString().contains("RUMOR-02"),
				"novo rumor não vaza para a visão pública");
	}
}
