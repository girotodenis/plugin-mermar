package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RastreioMercanteTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson rastrear(String alvo) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null) {
			builder.put("alvo", alvo);
		}
		return builder.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static RegraJogoException recusarOpcao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return assertThrows(RegraJogoException.class,
				() -> enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisao.id())
						.put("opcao", opcao)
						.build()));
	}

	private static ObjetoJson mercadorPublicoDaZona(ObjetoJson publica, String zonaId) {
		ObjetoJson mesa = publica.getObject("tabuleiro").orElse(publica);
		for (ValorJson valor : mesa.getArray("mercadoresPorZona").orElseThrow().values()) {
			if (valor instanceof ObjetoJson mercador && zonaId.equals(mercador.getString("zona").orElse(""))) {
				return mercador;
			}
		}
		throw new AssertionError("mercador ausente na visão pública da zona " + zonaId);
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	private static ObjetoJson comDanos(Partida partida, String jogador, LocalImpacto local, int pontos) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		if (atual == null) {
			atual = ObjetoJson.empty();
		}
		ObjetoJson.Builder danos = ObjetoJson.builder();
		ObjetoJson danosAtuais = atual.getObject("danos").orElse(ObjetoJson.empty());
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put(local.name().toLowerCase(java.util.Locale.ROOT), java.math.BigDecimal.valueOf(pontos));
		ObjetoJson.Builder estado = ObjetoJson.builder();
		for (String chave : atual.keys()) {
			estado.put(chave, atual.get(chave));
		}
		estado.put("danos", danos.build());
		ObjetoJson estadoFinal = estado.build();
		partida.definirEstadoPrivado(jogador, estadoFinal);
		return estadoFinal;
	}

	@Test
	void rastreioRejeitadoQuandoNavioAtracadoNoPorto() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		assertTrue(partida.posicaoNavio("J1").emPorto(), "J1 inicia atracado no porto");

		RegraJogoException atracado = recusar(partida, "J1", rastrear("MERCADOR-Z01"));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, atracado.codigo());
		assertEquals(3, partida.acoesRestantes(), "recusa atracado não consome ação");
		assertNull(partida.decisaoPendente());

		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado(),
				"no mar da zona o rastreio é aceito");
	}

	@Test
	void rastreioValidaAlvosDaMesmaZonaEFalhaConsomeAcao() {
		FaceDado[] faces = { FaceDado.UM, FaceDado.DOIS, FaceDado.UM, FaceDado.DOIS, FaceDado.UM, FaceDado.DOIS };
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(faces));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z02", "");

		RegraJogoException outraZona = recusar(partida, "J1", rastrear("MERCADOR-Z02"));
		assertEquals(RegraJogoException.ALVO_INVALIDO, outraZona.codigo());
		RegraJogoException jogadorEmPorto = recusar(partida, "J1", rastrear("J2"));
		assertEquals(RegraJogoException.ALVO_INVALIDO, jogadorEmPorto.codigo());
		RegraJogoException proprioNavio = recusar(partida, "J1", rastrear("J1"));
		assertEquals(RegraJogoException.ALVO_INVALIDO, proprioNavio.codigo());
		RegraJogoException desconhecido = recusar(partida, "J1", rastrear("ALVO-X"));
		assertEquals(RegraJogoException.ALVO_INVALIDO, desconhecido.codigo());
		assertEquals(3, partida.acoesRestantes(), "recusa de alvo não consome ação");

		Partida.ResultadoComando falha = enviar(partida, "J1", rastrear("MERCADOR-Z01"));
		assertTrue(falha.aplicado(), "falha no teste consome a ação");
		assertEquals(2, partida.acoesRestantes());
		assertNull(partida.decisaoPendente());
		assertNotNull(partida.tabuleiro().mercadorDaZona("Z01"), "mercador não é revelado na falha");
		assertEquals(0, partida.tabuleiro().fichasNaTrilhaMercadores());
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara("J1");
		assertNotNull(feedback, "falha ao rastrear mercador abre feedback");
		assertEquals("RASTREIO_MERCADOR", feedback.tipo());
		assertEquals("J1", feedback.jogadorAfetado());
		assertEquals("RASTREAR", feedback.pericia());
		assertNotNull(feedback.teste(), "rolagem do teste preservada no feedback");
		assertEquals(2, feedback.teste().quantidadeDados());
		assertTrue(feedback.resultado().contains("FALHA"), "feedback informa a falha");
		assertNull(partida.feedbackPendentePara("J2"), "feedback do rastreio é privado do jogador");
		ObjetoJson privadaJ1 = partida.visaoPrivadaPara("J1").paraJson();
		ObjetoJson fbJson = privadaJ1.getObject("feedbackEvento").orElseThrow();
		assertEquals("RASTREIO_MERCADOR", fbJson.getString("tipo").orElse(""));
		assertEquals(2, fbJson.getObject("teste").orElseThrow().getArray("dados").orElseThrow().size());
		assertTrue(fbJson.getString("resultado").orElse("").contains("FALHA"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().getObject("feedbackEvento").isPresent(),
				"outro jogador não recebe o feedback de rastreio");

		RegraJogoException bloqueado = recusar(partida, "J1", rastrear("MERCADOR-Z01"));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueado.codigo(),
				"jogador precisa confirmar o feedback antes de continuar");
		RegraJogoException confirmacaoAlheia = recusar(partida, "J2",
				ObjetoJson.builder().put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
						.put("feedbackId", feedback.id()).build());
		assertEquals(RegraJogoException.COMANDO_INVALIDO, confirmacaoAlheia.codigo());
		Partida.ResultadoComando confirmou = enviar(partida, "J1",
				ObjetoJson.builder().put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
						.put("feedbackId", feedback.id()).build());
		assertTrue(confirmou.aplicado());
		assertTrue(confirmou.resultado().getBoolean("todosConfirmaram").orElse(false));
		assertNull(partida.feedbackEventoPendente());

		RegraJogoException repetido = recusar(partida, "J1", rastrear("MERCADOR-Z01"));
		assertEquals(RegraJogoException.ALVO_REPETIDO, repetido.codigo());

		partida.registrarMovimento("J2", "Z01", "");
		Partida.ResultadoComando outroAlvo = enviar(partida, "J1", rastrear("J2"));
		assertTrue(outroAlvo.aplicado(), "outro alvo pode ser rastreado no mesmo turno");
		assertEquals(1, partida.acoesRestantes());
		assertEquals("JOGADOR", outroAlvo.resultado().getString("tipoAlvo").orElse(""));
	}

	@Test
	void falhaDeRastreioContraMercadorComExploracaoHabilConverteEAbreEncontro() {
		Catalogo oficial = CatalogoXml.carregar();
		for (String cartaId : List.of("CARTA-GLORIA-06", "CARTA-GLORIA-47")) {
			Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.UM),
					FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
					FixtureFase09.CargaTeste.simples(4));
			partida.registrarMovimento("J1", "Z01", "");
			Carta carta = oficial.cartas(TipoCarta.GLORIA).stream()
					.filter(candidata -> candidata.id().equals(cartaId)).findFirst().orElseThrow();
			partida.preparacao().adicionarCartaGloria("J1", carta);

			Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("MERCADOR-Z01"));

			assertTrue(rastreio.aplicado());
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), decisao.id());
			assertEquals("J1", decisao.jogadorId());
			assertNull(partida.feedbackPendentePara("J1"),
					"a oferta de reação antecede o feedback de falha");
			assertNotNull(partida.tabuleiro().mercadorDaZona("Z01"), "mercador ainda não foi revelado");
			assertEquals(0, partida.tabuleiro().fichasNaTrilhaMercadores());

			resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

			assertNull(partida.feedbackPendentePara("J1"),
					"falha convertida não deve abrir o feedback de falha");
			assertNull(partida.tabuleiro().mercadorDaZona("Z01"));
			assertEquals(1, partida.tabuleiro().fichasNaTrilhaMercadores());
			Partida.DecisaoPendente encontro = partida.decisaoPendente();
			assertNotNull(encontro, "sucesso convertido deve abrir o encontro do mercador");
			assertTrue(encontro.id().startsWith("MERCANTE_"), encontro.id());
			assertFalse(partida.preparacao().cartasGloria("J1").stream()
					.anyMatch(candidata -> candidata.id().equals(cartaId)), "usar descarta a carta");
		}
	}

	@Test
	void rastreioMercadorRevelaFichaEscolheNacionalidadeEPermiteDeixarPartir() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z01", "");
		partida.tabuleiro().definirNacaoPorto("P01", Nacao.FRANCA);
		partida.tabuleiro().definirNacaoZona("Z01", Nacao.FRANCA);

		Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("MERCADOR-Z01"));
		assertTrue(rastreio.aplicado());
		assertTrue(rastreio.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals(2, partida.acoesRestantes());
		assertNull(partida.tabuleiro().mercadorDaZona("Z01"));
		assertEquals(1, partida.tabuleiro().fichasNaTrilhaMercadores());
		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		assertEquals(1, publica.getNumber("fichasNaTrilhaMercadores").orElseThrow().intValue());
		assertTrue(publica.toString().contains("FICHA-MERCADOR-01"));
		assertEquals(1, publica.getObject("tabuleiro").flatMap(t -> t.getNumber("fichasNaTrilhaMercadores"))
				.map(java.math.BigDecimal::intValue).orElse(0));

		Partida.DecisaoPendente nacionalidade = partida.decisaoPendente();
		assertNotNull(nacionalidade);
		assertTrue(nacionalidade.id().startsWith("MERCANTE_NACIONALIDADE_"));
		assertEquals(List.of("INGLATERRA", "FRANCA"), nacionalidade.opcoes());

		resolver(partida, "FRANCA");
		Partida.DecisaoPendente ataque = partida.decisaoPendente();
		assertNotNull(ataque);
		assertTrue(ataque.id().startsWith("MERCANTE_ATAQUE_"));
		assertEquals(List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE),
				ataque.opcoes());

		resolver(partida, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE);
		assertNull(partida.decisaoPendente());
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.FRANCA));
		assertEquals(0, partida.tabuleiro().fichasNaTrilhaMercadores(),
				"ao desistir, a ficha não vai para a trilha de mercadores");
		assertNotNull(partida.tabuleiro().mercadorDaZona("Z01"),
				"ao desistir, a ficha permanece na zona do encontro");
		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson publicaApos = partida.visaoPublicaPara(jogador).paraJson();
			assertEquals(0, publicaApos.getNumber("fichasNaTrilhaMercadores").orElseThrow().intValue());
			ObjetoJson mercador = mercadorPublicoDaZona(publicaApos, "Z01");
			assertTrue(mercador.getBoolean("presente").orElse(false));
			assertTrue(mercador.getBoolean("revelada").orElse(false));
			assertFalse(mercador.getBoolean("viradaParaBaixo").orElse(true));
			assertEquals("FICHA-MERCADOR-01", mercador.getString("id").orElse(""));
			assertEquals("FRANCA", mercador.getString("nacionalidade").orElse(""),
					"ficha revelada na zona mostra a nacionalidade a todos os jogadores");
		}

		Partida unica = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		unica.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(unica, "J1", rastrear("MERCADOR-Z01")).aplicado());
		assertNotNull(unica.decisaoPendente());
		assertTrue(unica.decisaoPendente().id().startsWith("MERCANTE_ATAQUE_"),
				"sem alternativa de zona a nacionalidade da ficha é usada");
	}

	@Test
	void ataqueMercanteAplicaRecompensaSaquesEGloria() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertNull(partida.decisaoPendente());

		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertTrue(partida.ehPirata("J1"));
		assertEquals(22, partida.ouro("J1"), "10 iniciais + 12 de saque");
		assertEquals(1, partida.gloriaPublica("J1"));
		assertTrue(partida.registrosGloriaDe("J1").stream()
				.anyMatch(registro -> registro.motivo() == MotivoGloria.SAQUE_MERCANTE));
		List<Carga> carga = partida.carga("J1");
		assertEquals(2, carga.size(), "escuna guarda até a capacidade de carga (2)");
		assertEquals("CARGA-01", carga.get(0).id());
		assertEquals("CARGA-02", carga.get(1).id());
		assertEquals(1, partida.preparacao().cargaNoDescarte(), "carga excedente vai para o descarte");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("SAQUE com sucesso"));
		ObjetoJson relatorioSucesso = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("relatorioAtaqueMercante").orElseThrow();
		assertTrue(relatorioSucesso.getBoolean("sucesso").orElse(false));
		assertEquals(12, relatorioSucesso.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(2, relatorioSucesso.getArray("cargasMantidas").orElseThrow().size());
		assertEquals(1, relatorioSucesso.getArray("cargasPerdidas").orElseThrow().size());
		assertTrue(relatorioSucesso.getBoolean("gloriaGanha").orElse(false));
	}

	@Test
	void saqueDeOnzeOurosNaoConcedeGloria() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(3));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertEquals(21, partida.ouro("J1"), "10 iniciais + 11 de saque");
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.registrosGloriaDe("J1").isEmpty());
	}

	@Test
	void sucessosDeNavegacaoPermitemAdicionarTrocarEDescartarCarga() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_2);
		Partida partida = FixtureFase09.partida(dado,
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(2),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(10),
				FixtureFase09.CargaTeste.simples(1));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente operacao = partida.decisaoPendente();
		assertNotNull(operacao);
		assertTrue(operacao.id().startsWith("MERCANTE_CARGA_"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_ADICIONAR_CARGA));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_DESCARTAR_CARGA + "CARGA-01"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_TROCAR_CARGA + "CARGA-01"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_PARAR));

		resolver(partida, Partida.OPCAO_ADICIONAR_CARGA);
		assertNotNull(partida.decisaoPendente());
		resolver(partida, Partida.OPCAO_TROCAR_CARGA + "CARGA-01");
		assertNotNull(partida.decisaoPendente());
		resolver(partida, Partida.OPCAO_DESCARTAR_CARGA + "CARGA-02");
		assertNull(partida.decisaoPendente());

		// restantes: CARGA-03 (3) + CARGA-04 (10, adicionada) + CARGA-05 (1, trocada) = 14
		assertEquals(24, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));
		List<Carga> carga = partida.carga("J1");
		assertEquals(List.of("CARGA-05", "CARGA-03"), carga.stream().map(Carga::id).toList());
		assertEquals(3, partida.preparacao().cargaNoDescarte(),
				"CARGA-01 trocada, CARGA-02 descartada e CARGA-05 fora da capacidade");
	}

	@Test
	void armaEspecialConverteFalhaEmSucessoNoAtaqueMercante() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
		Partida partida = FixtureFase09.partida(dado, FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
				.put("operacao", "COMPRAR")
				.put("arma", "ARMA-01")
				.build());
		assertEquals(List.of("ARMA-01"), partida.armasEspeciais("J1"));
		assertEquals(7, partida.ouro("J1"), "10 iniciais − 3 pela arma especial");
		partida.registrarMovimento("J1", "Z01", "");

		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente arma = partida.decisaoPendente();
		assertNotNull(arma);
		assertTrue(arma.id().startsWith("MERCANTE_ARMA_"));
		assertTrue(arma.opcoes().contains("ARMA-01"));
		assertTrue(arma.opcoes().contains(Partida.OPCAO_PARAR));

		resolver(partida, "ARMA-01");
		assertTrue(partida.armasEspeciais("J1").isEmpty(), "arma especial é gasta na conversão");
		Partida.DecisaoPendente operacao = partida.decisaoPendente();
		assertNotNull(operacao);
		assertTrue(operacao.id().startsWith("MERCANTE_CARGA_"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_ADICIONAR_CARGA));

		resolver(partida, Partida.OPCAO_ADICIONAR_CARGA);
		assertNull(partida.decisaoPendente());
		assertEquals(23, partida.ouro("J1"), "7 + 16 de saque (4 cartas x 4 ouros)");
		assertEquals(1, partida.gloriaPublica("J1"));
	}

	@Test
	void fugaAplicaImpactosMesmoQuandoMercadorEscapa() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.comFuga(5, 2, 1, 1, 1),
				FixtureFase09.CargaTeste.comFuga(5, 1, 0, 0, 0),
				FixtureFase09.CargaTeste.comFuga(5, 1, 0, 0, 0));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertNull(partida.decisaoPendente());

		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO));
		assertEquals(1, partida.dano("J1", LocalImpacto.CARGA));
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO));
		assertEquals(10, partida.ouro("J1"), "mercador escapou: sem saque");
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.carga("J1").isEmpty());
		assertEquals(3, partida.preparacao().cargaNoDescarte());
		ObjetoJson privada = partida.visaoPrivadaPara("J1").paraJson();
		assertTrue(privada.toString().contains("mercador escapou"),
				"impactos são anunciados mesmo com fuga");
		ObjetoJson relatorio = privada.getObject("relatorioAtaqueMercante").orElseThrow();
		assertFalse(relatorio.getBoolean("venceu").orElse(true));
		assertEquals("MERCADOR_ESCAPOU", relatorio.getString("motivoCodigo").orElse(""));
		assertEquals("Mercador escapou", relatorio.getString("motivo").orElse(""));
		assertEquals("Ficha de Mercador devolvida virada para baixo à trilha",
				relatorio.getString("estadoFicha").orElse(""));
		ObjetoJson perdas = relatorio.getObject("perdas").orElseThrow();
		assertEquals(3, perdas.getNumber("cargasPerdidas").orElseThrow().intValue());
		assertEquals(15, perdas.getNumber("ouroNaoObtido").orElseThrow().intValue());
		assertEquals(0, perdas.getNumber("ouroRecebido").orElseThrow().intValue());
		assertTrue(perdas.getBoolean("hostilidade").orElse(false));
	}

	@Test
	void ataqueComLocalDestruidoGeraRelatorioDeDerrotaDetalhado() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				new FixtureFase09.CargaTeste(4, 0, 0, 0, 1, 0, 0),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento("J1", "Z01", "");
		comDanos(partida, "J1", LocalImpacto.MASTROS, 1);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		ObjetoJson relatorio = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("relatorioAtaqueMercante").orElseThrow();
		assertFalse(relatorio.getBoolean("venceu").orElse(true));
		assertEquals("LOCAL_DESTRUIDO", relatorio.getString("motivoCodigo").orElse(""));
		String motivo = relatorio.getString("motivo").orElse("");
		assertTrue(motivo.contains("Ataque falhou"), motivo);
		assertTrue(motivo.contains("Mastros"), motivo);
		assertTrue(relatorio.getArray("locaisDestruidos").orElseThrow().toString().contains("MASTROS"));
		ObjetoJson danoMastros = null;
		for (ValorJson valor : relatorio.getArray("danos").orElseThrow().values()) {
			ObjetoJson dano = (ObjetoJson) valor;
			if ("MASTROS".equals(dano.getString("local").orElse(""))) {
				danoMastros = dano;
			}
		}
		assertNotNull(danoMastros);
		assertTrue(danoMastros.getBoolean("destruido").orElse(false));
		assertEquals(2, danoMastros.getNumber("dano").orElseThrow().intValue());
		assertEquals(2, danoMastros.getNumber("valorInicial").orElseThrow().intValue());
		assertEquals(1, danoMastros.getNumber("impactoAtaque").orElseThrow().intValue());
	}

	@Test
	void sucessoExigeMercadorNaoEscaparENenhumLocalDestruido() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				new FixtureFase09.CargaTeste(4, 0, 1, 0, 0, 0, 0),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento("J1", "Z01", "");
		comDanos(partida, "J1", LocalImpacto.CASCO, 1);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertEquals(2, partida.dano("J1", LocalImpacto.CASCO), "casco 1 + impactos 1 = destruído (rigidez 2)");
		assertEquals(10, partida.ouro("J1"), "êxito exige nenhum local destruído");
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.carga("J1").isEmpty());
		ObjetoJson privada = partida.visaoPrivadaPara("J1").paraJson();
		assertTrue(privada.toString().contains("local destruído"));
		ObjetoJson relatorio = privada.getObject("relatorioAtaqueMercante").orElseThrow();
		assertEquals("EMBARCACAO_AFUNDADA", relatorio.getString("motivoCodigo").orElse(""));
		assertEquals("Embarcação afundada", relatorio.getString("motivo").orElse(""));
		assertTrue(relatorio.getObject("perdas").orElseThrow()
				.getBoolean("embarcacaoAfundada").orElse(false));
	}

	@Test
	void ataqueBloqueadoQuandoLocalDoAtacanteEstaDestruido() {
		Partida partida = FixtureFase09.partida();
		partida.registrarMovimento("J1", "Z01", "");
		comDanos(partida, "J1", LocalImpacto.CASCO, 2);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		assertNotNull(partida.decisaoPendente());

		RegraJogoException bloqueio = recusarOpcao(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertEquals(RegraJogoException.LOCAL_DESTRUIDO, bloqueio.codigo());
		assertNotNull(partida.decisaoPendente(), "decisão continua pendente após bloqueio");
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));

		resolver(partida, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE);
		assertNull(partida.decisaoPendente());
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
	}

	@Test
	void reposicaoDeMercadoresOcorreSoNoInicioDaRodadaComOitoFichas() {
		Partida partida = FixtureFase09.partida();
		for (int i = 1; i <= 7; i++) {
			assertNotNull(partida.tabuleiro().removerMercador(String.format("Z%02d", i)));
		}
		assertEquals(7, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertEquals(10, partida.tabuleiro().mercadorPorZona().size());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals(2, partida.rodada());
		assertEquals(7, partida.tabuleiro().fichasNaTrilhaMercadores(),
				"com sete fichas a reposição não ocorre");

		assertNotNull(partida.tabuleiro().removerMercador("Z08"));
		assertEquals(8, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertEquals(9, partida.tabuleiro().mercadorPorZona().size(),
				"a oitava ficha no meio da rodada não dispara reposição imediata");

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals(3, partida.rodada());
		assertEquals(0, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertEquals(17, partida.tabuleiro().mercadorPorZona().size(),
				"início da rodada com oito fichas restabelece uma por zona");
		for (int i = 1; i <= 17; i++) {
			assertNotNull(partida.tabuleiro().mercadorDaZona(String.format("Z%02d", i)));
		}
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		ObjetoJson mesa = publica.getObject("tabuleiro").orElseThrow();
		assertEquals(0, mesa.getNumber("fichasNaTrilhaMercadores").orElseThrow().intValue());
		assertEquals(17, mesa.getArray("trilhaMercadores").orElseThrow().size());
		assertFalse(mesa.getArray("mercadoresNaTrilha").orElseThrow().values().iterator().hasNext());
	}

	@Test
	void rastreioContraJogadorNoMarAcionaGanchoDeCombate() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z01", "");
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public java.util.Optional<JanelaSuspensao> aoRastrear(Partida p, String jogadorId,
					TestePericia teste) {
				return java.util.Optional.of(JanelaSuspensao.de("COMBATE-09", "J2",
						"Combate naval será tratado na fase 11", List.of("ENCERRAR")));
			}
		});
		Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("J2"));
		assertTrue(rastreio.aplicado());
		assertEquals("JOGADOR", rastreio.resultado().getString("tipoAlvo").orElse(""));
		assertNotNull(partida.decisaoPendente());
		assertEquals("COMBATE-09", partida.decisaoPendente().id());
		assertEquals(2, partida.acoesRestantes());
		assertEquals(0, partida.tabuleiro().fichasNaTrilhaMercadores());
	}

	@Test
	void ataqueComCargasEmPlaceholderFicaBloqueadoSemInventarIcones() {
		Partida partida = FixtureFase09.partidaComCargasPlaceholder(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		assertNotNull(partida.decisaoPendente());
		RegraJogoException bloqueio = recusarOpcao(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, bloqueio.codigo());
		assertNotNull(partida.decisaoPendente(), "decisão continua pendente após bloqueio");
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		resolver(partida, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE);
		assertNull(partida.decisaoPendente());
	}

	@Test
	void ataqueMercanteComCartasOficiaisAplicaSaqueFugaEImpactosProvisorios() {
		Partida partida = FixtureFase09.partidaComCargasOficiais(
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		String zona = partida.posicaoNavio("J1").zonaId();
		partida.registrarMovimento("J1", zona, "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-" + zona)).aplicado());

		Partida.DecisaoPendente nacionalidade = partida.decisaoPendente();
		assertNotNull(nacionalidade);
		assertTrue(nacionalidade.id().startsWith("MERCANTE_NACIONALIDADE_"));
		resolver(partida, nacionalidade.opcoes().get(0));

		Partida.DecisaoPendente ataque = partida.decisaoPendente();
		assertNotNull(ataque);
		assertTrue(ataque.id().startsWith("MERCANTE_ATAQUE_"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson ataqueJson = publica.getObject("ataqueMercante").orElseThrow();
		ListaJson reveladas = ataqueJson.getArray("cartas").orElseThrow();
		assertEquals(List.of("CARTA-CARGA-01", "CARTA-CARGA-02", "CARTA-CARGA-03"), idsCartas(reveladas));
		ObjetoJson primeira = (ObjetoJson) reveladas.values().get(0);
		assertEquals(1, primeira.getNumber("saqueOuro").orElseThrow().intValue());
		assertEquals(1, primeira.getNumber("fuga").orElseThrow().intValue());
		ObjetoJson terceira = (ObjetoJson) reveladas.values().get(2);
		assertEquals(3, terceira.getNumber("saqueOuro").orElseThrow().intValue());
		assertEquals(1, terceira.getObject("impactos").orElseThrow()
				.getNumber("mastros").orElseThrow().intValue());
		assertFalse(publica.toString().contains("CARTA-CARGA-04"),
				"cartas ainda não reveladas não vazam na visão pública");
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("CARTA-CARGA-04"));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("CARTA-CARGA-01"));

		Partida.DecisaoPendente operacao = partida.decisaoPendente();
		assertNotNull(operacao);
		assertTrue(operacao.id().startsWith("MERCANTE_CARGA_"));
		assertTrue(operacao.descricao().contains("CARTA-CARGA-01"));
		assertTrue(operacao.descricao().contains("saque 1"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_ADICIONAR_CARGA));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_DESCARTAR_CARGA + "CARTA-CARGA-01"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_TROCAR_CARGA + "CARTA-CARGA-01"));
		assertTrue(operacao.opcoes().contains(Partida.OPCAO_PARAR));

		resolver(partida, Partida.OPCAO_TROCAR_CARGA + "CARTA-CARGA-01");
		ListaJson aposTroca = partida.visaoPublicaPara("J2").paraJson()
				.getObject("ataqueMercante").orElseThrow().getArray("cartas").orElseThrow();
		assertEquals(List.of("CARTA-CARGA-04", "CARTA-CARGA-02", "CARTA-CARGA-03"), idsCartas(aposTroca));
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("CARTA-CARGA-04"));

		resolver(partida, Partida.OPCAO_PARAR);
		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPublicaPara("J2").paraJson().getObject("ataqueMercante").isEmpty(),
				"ataque encerrado não expõe mais cartas");

		assertEquals(18, partida.ouro("J1"), "10 iniciais + 8 de saque (3 + 2 + 3)");
		assertEquals(1, partida.dano("J1", LocalImpacto.MASTROS));
		assertEquals(0, partida.dano("J1", LocalImpacto.CASCO));
		assertEquals(0, partida.gloriaPublica("J1"), "saque de 8 ouros não concede glória");
		assertEquals(List.of("CARTA-CARGA-04", "CARTA-CARGA-02"),
				partida.carga("J1").stream().map(Carga::id).toList());
		assertEquals(2, partida.preparacao().cargaNoDescarte(),
				"CARTA-CARGA-01 trocada e CARTA-CARGA-03 excedente vão para o descarte");
		String privada = partida.visaoPrivadaPara("J1").paraJson().toString();
		assertTrue(privada.contains("saque 8 ouros"));
		assertTrue(privada.contains("fuga 2"));
		assertTrue(privada.contains("MASTROS+1"));
	}

	private static List<String> idsCartas(ListaJson cartas) {
		return cartas.values().stream()
				.map(valor -> ((ObjetoJson) valor).getString("id").orElse(""))
				.toList();
	}

	@Test
	void fichaMercadorProvisoriaDoCatalogoOficialAbreEncontroEAtaquePelaNacionalidadeDaZona() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-09-OFICIAL", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		String zona = partida.posicaoNavio("J1").zonaId();
		assertEquals("Z14", zona);
		assertNotNull(partida.tabuleiro().mercadorDaZona(zona), "esperava ficha de mercador na zona do J1");
		partida.registrarMovimento("J1", zona, "");

		Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("MERCADOR-" + zona));

		assertTrue(rastreio.aplicado());
		assertFalse(rastreio.resultado().getBoolean("fluxoMercadorPendente").orElse(false));
		ObjetoJson mercador = rastreio.resultado().getObject("mercador").orElseThrow();
		assertTrue(mercador.getBoolean("placeholder").orElse(false), "selo provisório preservado");
		assertTrue(mercador.getBoolean("provisoriaAplicavel").orElse(false));
		assertEquals("INGLATERRA", mercador.getString("nacionalidade").orElse(""),
				"nacionalidade revelada pela zona do encontro");
		Partida.DecisaoPendente ataque = partida.decisaoPendente();
		assertNotNull(ataque);
		assertTrue(ataque.id().startsWith("MERCANTE_ATAQUE_"),
				"sem alternativa de nacionalidade impressa não há escolha ficha/zona");
		assertEquals(1, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertNull(partida.tabuleiro().mercadorDaZona(zona));
		assertEquals(2, partida.acoesRestantes());
		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson naTrilha = (ObjetoJson) publica.getObject("tabuleiro").orElseThrow()
				.getArray("mercadoresNaTrilha").orElseThrow().values().get(0);
		assertEquals("INGLATERRA", naTrilha.getString("nacionalidade").orElse(""),
				"ficha revelada na trilha expõe a nacionalidade conhecida");
		assertFalse(naTrilha.getBoolean("placeholder").orElse(false));

		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		ListaJson reveladas = partida.visaoPublicaPara("J2").paraJson()
				.getObject("ataqueMercante").orElseThrow().getArray("cartas").orElseThrow();
		assertEquals(3, reveladas.size(), "ataque revela três cartas de carga do catálogo oficial");
		assertTrue(idsCartas(reveladas).stream().allMatch(id -> id.startsWith("CARTA-CARGA-")));

		resolver(partida, Partida.OPCAO_PARAR);
		assertNull(partida.decisaoPendente());
	}

	@Test
	void fichaMercadorEmZonaSemNacionalidadeAbreEncontroComNacionalidadeProvisoria() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-09-OFICIAL-SEM-ZONA", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z17", "");

		Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("MERCADOR-Z17"));

		assertTrue(rastreio.aplicado());
		assertFalse(rastreio.resultado().getBoolean("fluxoMercadorPendente").orElse(false),
				"Mar do Caribe deve abrir o encontro mercante");
		ObjetoJson mercador = rastreio.resultado().getObject("mercador").orElseThrow();
		assertTrue(mercador.getBoolean("provisoriaAplicavel").orElse(false));
		assertFalse("DESCONHECIDA".equals(mercador.getString("nacionalidade").orElse("")));
		assertEquals("INGLATERRA", mercador.getString("nacionalidade").orElse(""));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("MERCANTE_ATAQUE_"));
		assertEquals(1, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertNull(partida.tabuleiro().mercadorDaZona("Z17"));
		assertEquals(2, partida.acoesRestantes());
		List<Tabuleiro.MercadorTrilha> trilha = partida.tabuleiro().acessoVisao().mercadoresNaTrilha();
		assertEquals("INGLATERRA", trilha.get(0).nacionalidadeRevelada().name());
	}

	@Test
	void fichaMercadorSemDadosMinimosUsaNacionalidadeDaZonaNoEncontro() {
		Partida partida = FixtureFase07.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		String zona = partida.posicaoNavio("J1").zonaId();
		assertEquals(Nacao.INGLATERRA, partida.tabuleiro().nacaoDaZona(zona));
		assertNotNull(partida.tabuleiro().mercadorDaZona(zona));
		partida.registrarMovimento("J1", zona, "");

		Partida.ResultadoComando rastreio = enviar(partida, "J1", rastrear("MERCADOR-" + zona));

		assertTrue(rastreio.aplicado());
		assertFalse(rastreio.resultado().getBoolean("fluxoMercadorPendente").orElse(false));
		ObjetoJson mercador = rastreio.resultado().getObject("mercador").orElseThrow();
		assertTrue(mercador.getBoolean("provisoriaAplicavel").orElse(false));
		assertEquals("INGLATERRA", mercador.getString("nacionalidade").orElse(""));
		assertNotNull(partida.decisaoPendente());
		assertEquals(1, partida.tabuleiro().fichasNaTrilhaMercadores());
		assertEquals(2, partida.acoesRestantes());
	}

	@Test
	void ataqueMercanteComGrandeEscapadaDescartaCartasCompradasEEncerraAtaque() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(c -> c.id().equals("CARTA-GLORIA-43")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		if (partida.decisaoPendente().id().startsWith("MERCANTE_NACIONALIDADE_")) {
			resolver(partida, partida.decisaoPendente().opcoes().get(0));
		}
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		Partida.DecisaoPendente carga = partida.decisaoPendente();
		assertNotNull(carga);
		assertTrue(carga.id().startsWith("MERCANTE_CARGA_"), carga.id());
		resolver(partida, Partida.OPCAO_PARAR);
		Partida.DecisaoPendente fuga = partida.decisaoPendente();
		assertNotNull(fuga);
		assertTrue(fuga.id().startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA), fuga.id());
		int descarteAntes = partida.preparacao().cargaNoDescarte();

		resolver(partida, "CARTA-GLORIA-43");

		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPublicaPara("J1").paraJson().getObject("ataqueMercante").isEmpty());
		assertEquals(descarteAntes + 3, partida.preparacao().cargaNoDescarte());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("ataque mercante encerrado")
						&& evento.detalhePublico().contains("3 carta(s) descartada(s)")),
				"evento público registra descarte e encerramento");
		assertTrue(partida.preparacao().cartasGloria("J1").stream()
				.noneMatch(c -> c.id().equals("CARTA-GLORIA-43")), "usar consome a carta");
	}
}
