package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Motim;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MotimTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Capitao capitao(String id) {
		return CATALOGO.capitaes().stream()
				.filter(capitao -> capitao.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida partidaVenda(Dado dado, String capitaoId) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		preparacao.definirCapitao(J1, capitao(capitaoId));
		Partida partida = new Partida("M-MOTIM-VENDA", List.of(J1, J2), preparacao, dado);
		partida.rodada();
		posicionar(partida, J1, "P01");
		return partida;
	}

	private static Partida partidaAtaque(Dado dado, List<String> cartasCarga, String cartaMotim) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		preparacao.definirCapitao(J1, capitao("CAP-01"));
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!"CARTA-GLORIA-01".equals(carta.id()) && !"CARTA-GLORIA-02".equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		for (Carta carta : CATALOGO.cartas(TipoCarta.CARGA)) {
			if (!cartasCarga.contains(carta.id())) {
				preparacao.retirarCartaCargaDisponivel(carta.id());
			}
		}
		Partida partida = new Partida("M-MOTIM-ATAQUE", List.of(J1, J2), preparacao, dado);
		partida.rodada();
		if (cartaMotim != null) {
			preparacao.adicionarCartaGloria(J1, cartaOficial(cartaMotim));
		}
		partida.registrarMovimento(J1, "Z01", "");
		return partida;
	}

	private static void posicionar(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void darCartaAoJogador(Partida partida, String cartaId) {
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(cartaId));
	}

	private static void definirCargaEOuro(Partida partida, List<String> cargas, int ouro) {
		partida.definirEstadoPrivado(J1, ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(cargas))
				.put("ouro", BigDecimal.valueOf(ouro))
				.build());
	}

	private static void definirOuro(Partida partida, int ouro) {
		ObjetoJson atual = partida.estadoPrivado(J1);
		ObjetoJson.Builder estado = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				estado.put(chave, atual.get(chave));
			}
		}
		estado.put("ouro", BigDecimal.valueOf(ouro));
		partida.definirEstadoPrivado(J1, estado.build());
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", alvo)
				.build();
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		return resolver(partida, partida.decisaoPendente(), opcao);
	}

	private static Partida.ResultadoComando resolver(Partida partida, Partida.DecisaoPendente decisao,
			String opcao) {
		assertNotNull(decisao, "esperava decisão pendente");
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static boolean cartaNaMao(Partida partida, String cartaId) {
		return partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(cartaId));
	}

	private static List<String> cargasDaMercadoria(String mercadoria, int quantidade) {
		List<String> ids = new ArrayList<>();
		for (Carta carta : CATALOGO.cartas(TipoCarta.CARGA)) {
			if (ids.size() >= quantidade) {
				break;
			}
			if (mercadoria.equalsIgnoreCase(CATALOGO.mercadoriaDaCarta(carta.id()).orElse(""))) {
				ids.add(carta.id());
			}
		}
		assertTrue(ids.size() >= quantidade, "cargas suficientes para " + mercadoria);
		return ids;
	}

	private static String mercadoriaDemanda(Partida partida) {
		return CATALOGO.mercadoriaDaFicha(partida.tabuleiro().demandaDe("P01").id()).orElse("");
	}

	private static String mercadoriaForaDemanda(Partida partida) {
		String demanda = mercadoriaDemanda(partida);
		return CATALOGO.cartas(TipoCarta.CARGA).stream()
				.map(carta -> CATALOGO.mercadoriaDaCarta(carta.id()).orElse(""))
				.filter(mercadoria -> !mercadoria.isBlank() && !mercadoria.equalsIgnoreCase(demanda))
				.findFirst().orElseThrow();
	}

	private static int numero(ObjetoJson objeto, String chave) {
		return objeto.getNumber(chave).orElse(BigDecimal.ZERO).intValue();
	}

	private static void atacarMercador(Partida partida) {
		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		while (true) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			if (decisao == null) {
				return;
			}
			String id = decisao.id();
			if (id.startsWith("MERCANTE_NACIONALIDADE_")) {
				resolver(partida, decisao.opcoes().get(0));
				continue;
			}
			if (id.startsWith("MERCANTE_ATAQUE_")) {
				resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
				continue;
			}
			if (id.startsWith("MERCANTE_CARGA_")) {
				resolver(partida, Partida.OPCAO_PARAR);
				continue;
			}
			return;
		}
	}

	@Test
	void capacidadeRegistradaEEstrategiaRespeitaLimiarDeOuroBase() {
		EfeitoRecebimentoOuro capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.MOTIM, EfeitoRecebimentoOuro.class).orElseThrow();
		assertTrue(capacidade == Motim.INSTANCIA);
		assertEquals(12, Motim.LIMIAR_OURO_BASE);
		assertEquals(5, Motim.CUSTO_PAGAR);
		assertEquals(10, Motim.CUSTO_FALHA);

		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-01");
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(partida);
		Gloria gloria = new Gloria(cartaOficial("CARTA-GLORIA-05"));
		assertFalse(Motim.INSTANCIA.seAplica(contexto, J1, gloria,
				new EfeitoRecebimentoOuro.Recebimento(EfeitoRecebimentoOuro.Origem.VENDA, 11)));
		assertTrue(Motim.INSTANCIA.seAplica(contexto, J1, gloria,
				new EfeitoRecebimentoOuro.Recebimento(EfeitoRecebimentoOuro.Origem.VENDA, 12)));
		assertTrue(Motim.INSTANCIA.seAplica(contexto, J1, gloria,
				new EfeitoRecebimentoOuro.Recebimento(EfeitoRecebimentoOuro.Origem.ATAQUE_MERCANTE, 12)));
	}

	@Test
	void vendaComOuroBaseSuficienteOfereceDecisaoEPagarCincoEncerraNasDuasCopias() {
		for (String cartaId : List.of("CARTA-GLORIA-05", "CARTA-GLORIA-09")) {
			Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-01");
			darCartaAoJogador(partida, cartaId);
			List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
			definirCargaEOuro(partida, cargas, 10);

			Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));

			assertTrue(venda.aplicado(), cartaId);
			assertTrue(venda.resultado().getBoolean("escolhaPendente").orElse(false), cartaId);
			int ouroBase = numero(venda.resultado(), "ouroBase");
			int totalVenda = numero(venda.resultado(), "totalOuros");
			assertTrue(ouroBase >= 12, cartaId + ": ouro base " + ouroBase);
			assertEquals(10 + totalVenda, partida.ouro(J1), cartaId);
			assertTrue(cartaNaMao(partida, cartaId), cartaId + ": carta só é consumida ao confirmar");

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaId);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_MOTIM), decisao.id());
			assertEquals(List.of(EfeitoRecebimentoOuro.OPCAO_PAGAR,
					EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA), decisao.opcoes());
			assertTrue(decisao.descricao().contains("Motim"), decisao.descricao());
			assertTrue(decisao.descricao().contains("venda"), decisao.descricao());
			assertTrue(decisao.descricao().contains(ouroBase + " ouros de ouro base"),
					decisao.descricao());
			assertTrue(decisao.descricao().contains("pagar 5"), decisao.descricao());
			assertTrue(decisao.descricao().contains("Liderança"), decisao.descricao());
			assertTrue(decisao.descricao().contains("10 ouros"), decisao.descricao());
			assertTrue(decisao.descricao().contains("morre"), decisao.descricao());
			assertFalse(decisao.descricao().contains(cartaId), "descrição não mostra código cru");
			assertTrue(partida.testesPericia().isEmpty(), "o teste só ocorre ao escolher testar");

			int ouroAntesPagamento = partida.ouro(J1);
			Partida.ResultadoComando pagou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_PAGAR);

			assertTrue(pagou.aplicado(), cartaId);
			assertNull(partida.decisaoPendente(), cartaId);
			assertEquals(ouroAntesPagamento - 5, partida.ouro(J1), cartaId);
			assertFalse(cartaNaMao(partida, cartaId), cartaId + ": carta consumida ao confirmar");
			assertTrue(partida.testesPericia().isEmpty(), cartaId + ": pagar não executa teste");

			Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
			assertNotNull(resolucao, cartaId);
			assertTrue(resolucao.detalhe().contains("Motim"), resolucao.detalhe());
			assertTrue(resolucao.detalhe().contains("venda"), resolucao.detalhe());
			assertTrue(resolucao.detalhe().contains(ouroBase + " ouros de ouro base"),
					resolucao.detalhe());
			assertTrue(resolucao.detalhe().contains("pagar 5"), resolucao.detalhe());
			assertEquals("VENDA", resolucao.extra().getString("origem").orElse(""));
			assertEquals(ouroBase, numero(resolucao.extra(), "ouroBase"));
			assertEquals(EfeitoRecebimentoOuro.OPCAO_PAGAR,
					resolucao.extra().getString("escolha").orElse(""));
			assertEquals(Motim.RESULTADO_PAGOU_5, resolucao.extra().getString("resultado").orElse(""));
			assertEquals(5, numero(resolucao.extra(), "ouroPago"));
			assertFalse(resolucao.extra().getBoolean("capitaoMorto").orElse(true));
			assertTrue(partida.acessoEfeitos().ultimoUsoGloriaDeOutroJogador(J2).isPresent(),
					"uso registrado para reações");

			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
							&& evento.detalhePublico().contains("Motim")
							&& evento.detalhePublico().contains("pagar 5")),
					"evento público registra o resultado");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Motim")
							&& mensagem.texto().contains("pagar 5")),
					"mensagem privada registra o resultado");

			ObjetoJson privado = partida.visaoPrivadaPara(J1).paraJson();
			ObjetoJson resolucaoProjetada = privado.getObject("recursos").orElseThrow()
					.getObject("resolucaoGloria").orElseThrow();
			assertEquals("VENDA", resolucaoProjetada.getString("origem").orElse(""));
			assertEquals(ouroBase, numero(resolucaoProjetada, "ouroBase"));
			assertEquals(EfeitoRecebimentoOuro.OPCAO_PAGAR,
					resolucaoProjetada.getString("escolha").orElse(""));
			assertEquals(Motim.RESULTADO_PAGOU_5,
					resolucaoProjetada.getString("resultado").orElse(""));
			assertEquals(5, numero(resolucaoProjetada, "ouroPago"));
			assertEquals(partida.visaoPublicaPara(J1).paraJson(),
					partida.visaoPublicaPara(J2).paraJson(),
					"visão pública permanece igual entre jogadores");
		}
	}

	@Test
	void vendaComTesteDeLiderancaVencidoNaoPaga() {
		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-01");
		darCartaAoJogador(partida, "CARTA-GLORIA-05");
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 10);
		Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));
		int totalVenda = numero(venda.resultado(), "totalOuros");
		int ouroAntes = partida.ouro(J1);

		Partida.ResultadoComando testou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA);

		assertTrue(testou.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(ouroAntes, partida.ouro(J1), "sucesso no teste não paga");
		assertEquals(ouroAntes, 10 + totalVenda);
		assertFalse(cartaNaMao(partida, "CARTA-GLORIA-05"));
		assertEquals(1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(J1, teste.jogadorId());
		assertEquals(Pericia.LIDERANCA, teste.pericia());
		assertTrue(teste.sucesso());

		Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
		assertNotNull(resolucao);
		assertTrue(resolucao.detalhe().contains("teste de Liderança aprovado"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("nenhum pagamento"), resolucao.detalhe());
		assertEquals("VENDA", resolucao.extra().getString("origem").orElse(""));
		assertEquals(EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA,
				resolucao.extra().getString("escolha").orElse(""));
		assertEquals(Motim.RESULTADO_TESTE_SUCESSO,
				resolucao.extra().getString("resultado").orElse(""));
		assertEquals(0, numero(resolucao.extra(), "ouroPago"));
		assertFalse(resolucao.extra().getBoolean("capitaoMorto").orElse(true));
		assertNotNull(resolucao.extra().getObject("teste").orElse(null));
	}

	@Test
	void vendaComFalhaNoTestePagaDezOurosNasDuasCopias() {
		for (String cartaId : List.of("CARTA-GLORIA-05", "CARTA-GLORIA-09")) {
			Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.UM), "CAP-01");
			darCartaAoJogador(partida, cartaId);
			List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
			definirCargaEOuro(partida, cargas, 10);
			enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));
			int ouroAntes = partida.ouro(J1);

			Partida.ResultadoComando falhou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA);

			assertTrue(falhou.aplicado(), cartaId);
			assertNull(partida.decisaoPendente(), cartaId);
			assertEquals(ouroAntes - 10, partida.ouro(J1), cartaId);
			assertFalse(partida.capitaoMorto(J1), cartaId);
			assertFalse(cartaNaMao(partida, cartaId), cartaId);
			assertEquals(1, partida.testesPericia().size(), cartaId);
			assertFalse(partida.testesPericia().get(0).sucesso(), cartaId);

			Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
			assertNotNull(resolucao, cartaId);
			assertTrue(resolucao.detalhe().contains("teste de Liderança falhou"), resolucao.detalhe());
			assertTrue(resolucao.detalhe().contains("pagou 10 ouros"), resolucao.detalhe());
			assertEquals(Motim.RESULTADO_PAGOU_10,
					resolucao.extra().getString("resultado").orElse(""));
			assertEquals(10, numero(resolucao.extra(), "ouroPago"));
			assertFalse(resolucao.extra().getBoolean("capitaoMorto").orElse(true));
		}
	}

	@Test
	void vendaComOuroBaseMenorQueDozeNaoOfereceDecisao() {
		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-01");
		darCartaAoJogador(partida, "CARTA-GLORIA-05");
		String demanda = mercadoriaDemanda(partida);
		String foraDemanda = mercadoriaForaDemanda(partida);
		List<String> cargas = new ArrayList<>();
		cargas.addAll(cargasDaMercadoria(demanda, 1));
		cargas.addAll(cargasDaMercadoria(foraDemanda, 1));
		definirCargaEOuro(partida, cargas, 10);

		Partida.ResultadoComando venda = enviar(partida, J1,
				vender(cargas.get(0), cargas.get(1)));

		assertTrue(venda.aplicado());
		int ouroBase = numero(venda.resultado(), "ouroBase");
		assertTrue(ouroBase < 12, "ouro base deveria ficar abaixo de 12: " + ouroBase);
		assertNull(partida.decisaoPendente(), "sem 12 ouros de ouro base nada é oferecido");
		assertFalse(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(cartaNaMao(partida, "CARTA-GLORIA-05"));
		assertEquals(10 + numero(venda.resultado(), "totalOuros"), partida.ouro(J1));
		assertTrue(partida.testesPericia().isEmpty());
	}

	@Test
	void bonusDeCartaNaoContaParaOLimiarDeOuroBase() {
		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-03");
		darCartaAoJogador(partida, "CARTA-GLORIA-05");
		darCartaAoJogador(partida, "CARTA-GLORIA-04");
		String demanda = mercadoriaDemanda(partida);
		String foraDemanda = mercadoriaForaDemanda(partida);
		List<String> cargas = new ArrayList<>();
		cargas.addAll(cargasDaMercadoria(demanda, 1));
		cargas.addAll(cargasDaMercadoria(foraDemanda, 1));
		definirCargaEOuro(partida, cargas, 100);

		Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));

		assertTrue(venda.aplicado());
		int ouroBase = numero(venda.resultado(), "ouroBase");
		assertTrue(ouroBase < 12, "ouro base deveria ficar abaixo de 12: " + ouroBase);
		Partida.DecisaoPendente ofertaContrabando = partida.decisaoPendente();
		assertNotNull(ofertaContrabando);
		assertTrue(ofertaContrabando.id().startsWith(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA));

		resolver(partida, ofertaContrabando, "USAR");

		assertNull(partida.decisaoPendente(), "bônus de Contrabando não dispara Motim");
		assertTrue(partida.ouro(J1) > 100 + numero(venda.resultado(), "totalOuros"),
				"o bônus do Contrabando elevou o ouro recebido acima do ouro base");
		assertFalse(cartaNaMao(partida, "CARTA-GLORIA-04"));
		assertTrue(cartaNaMao(partida, "CARTA-GLORIA-05"), "Motim mantido na mão");
	}

	@Test
	void semOuroParaPagarCincoCapitaoMorre() {
		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.SUCESSO_1), "CAP-01");
		darCartaAoJogador(partida, "CARTA-GLORIA-05");
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 10);
		enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));
		definirOuro(partida, 4);

		Partida.ResultadoComando pagou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_PAGAR);

		assertTrue(pagou.aplicado());
		assertTrue(partida.capitaoMorto(J1));
		assertFalse(cartaNaMao(partida, "CARTA-GLORIA-05"), "carta consumida mesmo na morte");
		Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
		assertNotNull(resolucao);
		assertTrue(resolucao.detalhe().contains("capitão morreu"), resolucao.detalhe());
		assertEquals(Motim.RESULTADO_CAPITAO_MORTO,
				resolucao.extra().getString("resultado").orElse(""));
		assertTrue(resolucao.extra().getBoolean("capitaoMorto").orElse(false));
		assertEquals(0, numero(resolucao.extra(), "ouroPago"));
	}

	@Test
	void falhaSemDezOurosMataCapitao() {
		Partida partida = partidaVenda(Dado.comSorteio(() -> FaceDado.UM), "CAP-01");
		darCartaAoJogador(partida, "CARTA-GLORIA-09");
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 10);
		enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));
		definirOuro(partida, 7);

		Partida.ResultadoComando falhou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA);

		assertTrue(falhou.aplicado());
		assertTrue(partida.capitaoMorto(J1));
		assertFalse(cartaNaMao(partida, "CARTA-GLORIA-09"));
		Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
		assertNotNull(resolucao);
		assertTrue(resolucao.detalhe().contains("teste de Liderança falhou"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("capitão morreu"), resolucao.detalhe());
		assertTrue(resolucao.extra().getBoolean("capitaoMorto").orElse(false));
		assertEquals(Motim.RESULTADO_CAPITAO_MORTO,
				resolucao.extra().getString("resultado").orElse(""));
	}

	@Test
	void ataqueMercanteComOuroBaseSuficienteOfereceDecisaoEPagarCincoEncerra() {
		for (String cartaId : List.of("CARTA-GLORIA-05", "CARTA-GLORIA-09")) {
			Partida partida = partidaAtaque(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
					List.of("CARTA-CARGA-40", "CARTA-CARGA-48", "CARTA-CARGA-56"), cartaId);

			atacarMercador(partida);

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaId);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_MOTIM), decisao.id());
			assertEquals(J1, decisao.jogadorId());
			assertTrue(decisao.descricao().contains("ataque mercante"), decisao.descricao());
			assertTrue(decisao.descricao().contains("15 ouros de ouro base"), decisao.descricao());
			assertTrue(decisao.opcoes().containsAll(List.of(EfeitoRecebimentoOuro.OPCAO_PAGAR,
					EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA)), decisao.opcoes().toString());
			int ouroAntes = partida.ouro(J1);

			Partida.ResultadoComando pagou = resolver(partida, EfeitoRecebimentoOuro.OPCAO_PAGAR);

			assertTrue(pagou.aplicado(), cartaId);
			assertEquals(ouroAntes - 5, partida.ouro(J1), cartaId);
			assertFalse(cartaNaMao(partida, cartaId), cartaId);
			Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
			assertNotNull(resolucao, cartaId);
			assertEquals("ATAQUE_MERCANTE", resolucao.extra().getString("origem").orElse(""));
			assertEquals(15, numero(resolucao.extra(), "ouroBase"));
			assertEquals(EfeitoRecebimentoOuro.OPCAO_PAGAR,
					resolucao.extra().getString("escolha").orElse(""));
			assertEquals(5, numero(resolucao.extra(), "ouroPago"));
			assertFalse(resolucao.extra().getBoolean("capitaoMorto").orElse(true));
			assertTrue(resolucao.detalhe().contains("ataque mercante"), resolucao.detalhe());
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
							&& evento.detalhePublico().contains("Motim")),
					"evento público registra o resultado");
		}
	}

	@Test
	void ataqueMercanteComOuroBaseMenorQueDozeNaoOfereceDecisao() {
		Partida partida = partidaAtaque(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				List.of("CARTA-CARGA-04", "CARTA-CARGA-10", "CARTA-CARGA-17"), "CARTA-GLORIA-05");

		atacarMercador(partida);

		assertNull(partida.decisaoPendente(), "menos de 12 ouros de ouro base não oferece Motim");
		assertTrue(cartaNaMao(partida, "CARTA-GLORIA-05"));
		assertEquals(10 + 6, partida.ouro(J1), "saque 3+2+1 = 6 ouros base");
	}
}
