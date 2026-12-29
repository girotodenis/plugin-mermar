package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaVendaMercadoriaTest {

	private static JsonObject cargaItem(String id, String mercadoria) {
		return JsonObject.builder().put("id", id).put("mercadoria", mercadoria).build();
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas) {
		return payload(jogadorAtivo, ouro, carga, vendasBloqueadas, demandasAtivas, List.of());
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas, List<JsonObject> cartasGloria) {
		return payload(jogadorAtivo, ouro, carga, vendasBloqueadas, demandasAtivas, cartasGloria, List.of());
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas, List<JsonObject> cartasGloria,
			List<JsonObject> especialistas) {
		return payload(jogadorAtivo, ouro, carga, vendasBloqueadas, demandasAtivas, cartasGloria,
				especialistas, null);
	}

	private static JsonObject payloadComMissao(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas, JsonObject missao) {
		return payload(jogadorAtivo, ouro, carga, vendasBloqueadas, demandasAtivas, List.of(), List.of(),
				missao);
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas, List<JsonObject> cartasGloria,
			List<JsonObject> especialistas, JsonObject missao) {
		return payload(jogadorAtivo, ouro, carga, vendasBloqueadas, demandasAtivas, cartasGloria,
				especialistas, missao, "P02");
	}

	private static JsonObject payloadComMissaoNoPorto(String jogadorAtivo, int ouro,
			List<JsonObject> carga, JsonObject missao, String portoId) {
		return payload(jogadorAtivo, ouro, carga, false, List.of(), List.of(), List.of(), missao, portoId);
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, List<JsonObject> carga,
			boolean vendasBloqueadas, List<String> demandasAtivas, List<JsonObject> cartasGloria,
			List<JsonObject> especialistas, JsonObject missao, String portoId) {
		String zonaId = "P03".equals(portoId) ? "Z03" : "Z02";
		JsonObject.Builder porto = JsonObject.builder()
				.put("porto", portoId)
				.put("compraEmAndamento", false)
				.put("vendasBloqueadas", vendasBloqueadas)
				.putStrings("atividadesUtilizadas", demandasAtivas)
				.put("interpretacaoPreco", "OFERTA");
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", jogadorAtivo)
				.put("acoesRestantes", BigDecimal.valueOf(1))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", zonaId).put("porto", portoId).put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", portoId)
								.put("nome", "P03".equals(portoId) ? "Old Providence" : "Havana")
								.put("nacionalidade", "ESPANHA")
								.put("demanda", JsonObject.builder()
										.put("revelada", true)
										.put("mercadoria", "RUM")
										.build())
								.build()))
						.build())
				.build();
		JsonObject.Builder recursos = JsonObject.builder()
				.put("ouro", BigDecimal.valueOf(ouro))
				.put("capitao", JsonObject.builder()
						.put("id", "CAP-01").put("nome", "Edward Taylor")
						.put("nacionalidade", "ESPANHA").build())
				.put("navio", JsonObject.builder()
						.put("id", "NAV-1").put("tipo", "GALEAO").put("tipoRotulo", "Galeão")
						.put("carga", BigDecimal.valueOf(4)).build())
				.put("danos", JsonObject.builder().put("carga", BigDecimal.ZERO).build())
				.put("carga", JsonArray.of(carga.toArray(JsonValue[]::new)))
				.put("cartasGloria", JsonArray.of(cartasGloria.toArray(JsonValue[]::new)))
				.put("especialistas", JsonArray.of(especialistas.toArray(JsonValue[]::new)));
		if (missao != null) {
			recursos.put("missao", missao);
		}
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", recursos.build())
				.put("porto", porto.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static EventoJogo aguardarComando(List<EventoJogo> enviados, Predicate<EventoJogo> condicao) {
		long prazo = System.nanoTime() + 2_000_000_000L;
		while (System.nanoTime() < prazo) {
			for (EventoJogo comando : enviados) {
				if (condicao.test(comando)) {
					return comando;
				}
			}
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError(e);
			}
		}
		throw new AssertionError("Comando não enviado; enviados=" + enviados);
	}

	private static List<String> strings(ListaApresentacao array) {
		return array.values().stream()
				.map(valor -> String.valueOf(valor.toJavaObject()))
				.toList();
	}

	private static TelaVendaMercadoria.GrupoVenda grupo(TelaVendaMercadoria tela, String nome) {
		return tela.grupos().stream().filter(g -> nome.equalsIgnoreCase(g.nome())).findFirst().orElseThrow();
	}

	@Test
	void agrupaCargasMarcaDemandaEEnviaVenda() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<JsonObject> carga = List.of(
				cargaItem("CARGA-1", "RUM"),
				cargaItem("CARGA-2", "RUM"),
				cargaItem("CARGA-3", "TABACO"),
				cargaItem("CARGA-4", "TECIDO"));
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, carga, false, List.of())));

		assertEquals(3, tela.grupos().size());
		assertFalse(tela.contrabandoDisponivel());
		assertTrue(tela.resumoContrabando().isBlank());
		assertFalse(tela.comissarioDisponivel());
		assertTrue(tela.resumoComissario().isBlank());
		TelaVendaMercadoria.GrupoVenda rum = grupo(tela, "Rum");
		TelaVendaMercadoria.GrupoVenda tabaco = grupo(tela, "Tabaco");
		assertTrue(rum.emDemanda());
		assertFalse(tabaco.emDemanda());
		assertEquals(6, tela.precoUnitario(rum));
		assertEquals(3, tela.precoUnitario(tabaco));

		tela.alterarQuantidade(rum, 1);
		tela.alterarQuantidade(tabaco, 1);
		assertEquals(1, tela.quantidadeSelecionada(rum));
		assertEquals(1, tela.quantidadeSelecionada(tabaco));
		assertTrue(tela.resumoItens().contains("1x Rum (+6 Ouro)"));
		assertTrue(tela.resumoItens().contains("1x Tabaco (+3 Ouro)"));
		assertEquals("Bônus de Demanda Incluído", tela.resumoBonus());
		assertTrue(tela.resumoValores().contains("Total a Receber: +9 Ouro"));
		assertTrue(tela.resumoValores().contains("Novo Saldo: 109 Ouro"));

		assertTrue(tela.botaoConfirmar().isEnabled());
		tela.botaoConfirmar().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_VENDER.equals(enviado.getString("atividade").orElse("")));
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
		assertEquals(List.of("CARGA-1", "CARGA-3"), strings(comando.getArray("cargas").orElseThrow()));
	}

	@Test
	void contrabandoDisponivelExplicaTesteBonusEPerdaNoResumoEExibeResultado() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject carta = JsonObject.builder()
				.put("id", "CARTA-GLORIA-04")
				.put("nome", "Contrabando")
				.put("efeitoCodigo", "CONTRABANDO")
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, List.of(cargaItem("CARGA-1", "RUM")), false,
				List.of(), List.of(carta))));

		assertTrue(tela.contrabandoDisponivel());
		String resumo = tela.resumoContrabando();
		assertTrue(resumo.contains("Contrabando"), resumo);
		assertTrue(resumo.contains("Influência"), resumo);
		assertTrue(resumo.contains("+2 Ouros por sucesso"), resumo);
		assertTrue(resumo.contains("falha perde o ouro"), resumo);

		JsonObject venda = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
						.put("detalhe", "Vendeu 2 carga(s) no porto P02 (12 ouros) — Contrabando: teste de "
								+ "Influência aprovado (2 sucesso(s)); +8 ouros")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(
				new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, venda)));

		assertTrue(tela.textoFeedback().contains("Contrabando"), tela.textoFeedback());
		assertTrue(tela.textoFeedback().contains("2 sucesso(s)"), tela.textoFeedback());
		assertTrue(tela.textoFeedback().contains("+8 ouros"), tela.textoFeedback());
	}

	@Test
	void comissarioADisponivelMostraBonusPorVendaESomaNoTotal() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject comissario = JsonObject.builder()
				.put("id", "CARTA-GLORIA-55")
				.put("nome", "Comissário: Luis Moreno")
				.put("tipo", "COMISSARIO_DE_BORDO")
				.put("efeitoCodigo", "COMISSARIO_DE_BORDO")
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100,
				List.of(cargaItem("CARGA-1", "RUM"), cargaItem("CARGA-2", "RUM")), false, List.of(),
				List.of(), List.of(comissario))));

		assertTrue(tela.comissarioDisponivel());
		String resumoComissario = tela.resumoComissario();
		assertTrue(resumoComissario.contains("Comissário de bordo"), resumoComissario);
		assertTrue(resumoComissario.contains("+2 Ouros"), resumoComissario);
		assertEquals(0, tela.bonusComissario(), "sem carga selecionada o bônus ainda não é somado");

		TelaVendaMercadoria.GrupoVenda rum = grupo(tela, "Rum");
		tela.alterarQuantidade(rum, 2);
		assertEquals(2, tela.bonusComissario(), "bônus por venda, não por carga");
		assertTrue(tela.resumoValores().contains("Total a Receber: +14 Ouro"), tela.resumoValores());
		assertTrue(tela.resumoValores().contains("Novo Saldo: 114 Ouro"), tela.resumoValores());

		JsonObject venda = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
						.put("detalhe", "Vendeu 2 carga(s) no porto P02 (14 ouros) — bônus do "
								+ "Comissário de bordo: +2 ouros")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(
				new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, venda)));

		assertTrue(tela.textoFeedback().contains("Comissário de bordo"), tela.textoFeedback());
		assertTrue(tela.textoFeedback().contains("+2 ouros"), tela.textoFeedback());
	}

	@Test
	void vendasBloqueadasDesabilitamConfirmacaoENaoEnviamComando() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<JsonObject> carga = List.of(cargaItem("CARGA-1", "RUM"));
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, carga, true, List.of())));

		assertFalse(tela.botaoConfirmar().isEnabled());
		tela.alterarQuantidade(grupo(tela, "Rum"), 1);
		assertTrue(tela.textoFeedback().contains("bloqueadas"));
		tela.botaoConfirmar().doClick();
		Thread.sleep(60);
		assertTrue(enviados.isEmpty());
	}

	@Test
	void cancelarVoltaAoTabuleiroSemEnviarComando() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Integer> voltas = new ArrayList<>();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, List.of(cargaItem("CARGA-1", "RUM")), false, List.of())));

		tela.botaoVoltar().doClick();

		assertEquals(1, voltas.size());
		assertTrue(enviados.isEmpty());
		assertFalse(tela.operacaoConfirmada());
	}

	@Test
	void resultadoAplicadoConfirmadoVoltaAoTabuleiro() {
		List<Integer> voltas = new ArrayList<>();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, List.of(cargaItem("CARGA-1", "RUM")), false, List.of())));
		JsonObject venda = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
						.put("detalhe", "Vendeu 1 carga(s) no porto P02 (6 ouros)")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, venda)));

		assertEquals(1, voltas.size());
		assertTrue(tela.operacaoConfirmada());
	}

	@Test
	void motimDisponivelExplicaGatilhoECustoNoResumo() {
		JsonObject carta = JsonObject.builder()
				.put("id", "CARTA-GLORIA-05")
				.put("nome", "Motim")
				.put("efeitoCodigo", "MOTIM")
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), evento -> { }, null,
				() -> { });
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, List.of(cargaItem("CARGA-1", "RUM")), false,
				List.of(), List.of(carta))));

		assertTrue(tela.motimDisponivel());
		String resumo = tela.resumoMotim();
		assertTrue(resumo.contains("Motim"), resumo);
		assertTrue(resumo.contains("12+ Ouros de ouro base"), resumo);
		assertTrue(resumo.contains("pagar 5"), resumo);
		assertTrue(resumo.contains("Liderança"), resumo);

		TelaVendaMercadoria sem = new TelaVendaMercadoria(CatalogoXml.carregar(), evento -> { }, null,
				() -> { });
		sem.iniciar(ModelosTeste.visao(payload("J1", 100, List.of(cargaItem("CARGA-1", "RUM")), false,
				List.of())));
		assertFalse(sem.motimDisponivel());
		assertTrue(sem.resumoMotim().isBlank());
	}

	@Test
	void contratadorDeNavioMostraBonusPorCartaEMotivoDeInelegibilidade() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-21")
				.put("nome", "Contratador de navio")
				.put("porto", "P03")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Contratador de navio ativa: cada Madeira comprada em outro porto "
						+ "recebe +3 ouros em Old Providence; madeira comprada em Old Providence não é elegível.")
				.put("bonusVendaPorCarta", BigDecimal.valueOf(3))
				.putStrings("cargasVendaElegiveis", List.of("CARGA-1"))
				.putStrings("cargasVendaInelegiveis", List.of("CARGA-2"))
				.put("motivoVendaInelegivel", "Madeira comprada em Old Providence não é elegível")
				.build();
		List<JsonObject> carga = List.of(
				cargaItem("CARGA-1", "MADEIRA"),
				cargaItem("CARGA-2", "MADEIRA"));
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payloadComMissaoNoPorto("J1", 100, carga, missao, "P03")));

		String resumo = tela.resumoMissao();
		assertTrue(resumo.contains("Contratador de navio"), resumo);
		assertTrue(resumo.contains("+3"), resumo);
		assertTrue(resumo.contains("Old Providence"), resumo);
		assertTrue(resumo.contains("não é elegível"), resumo);
		TelaVendaMercadoria.GrupoVenda madeira = grupo(tela, "Madeira");
		String detalhe = tela.detalhePreco(madeira);
		assertTrue(detalhe.contains("+3"), detalhe);
		assertTrue(detalhe.contains("sem bônus"), detalhe);
		assertEquals(0, tela.bonusMissaoSelecionado());
		tela.alterarQuantidade(madeira, 1);
		assertEquals(3, tela.bonusMissaoSelecionado(), "primeira carta (CARGA-1) é elegível");
		assertTrue(tela.resumoValores().contains("Total a Receber: +6 Ouro"), tela.resumoValores());
		tela.alterarQuantidade(madeira, 1);
		assertEquals(3, tela.bonusMissaoSelecionado(), "apenas 1 das 2 cartas é elegível");
		assertTrue(tela.resumoValores().contains("Total a Receber: +9 Ouro"), tela.resumoValores());
		String labels = textosDeLabels(tela);
		assertTrue(labels.contains("Contratador de navio"), labels);
		assertTrue(labels.contains("não é elegível"), labels);

		JsonObject venda = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
						.put("detalhe", "Vendeu 2 carga(s) no porto P03 (9 ouros) — bônus do Contratador de "
								+ "navio: +3 ouros — Contratador de navio: escolha concluir a missão ou "
								+ "continuar vendendo")
						.put("escolhaPendente", true)
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(
				new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, venda)));

		assertTrue(tela.textoFeedback().contains("Contratador de navio"), tela.textoFeedback());
		assertTrue(tela.textoFeedback().contains("continuar vendendo"), tela.textoFeedback());
	}

	@Test
	void operitoMostraPrecoFixoDe9OurosEOrigemElegivelNoDetalheDaVenda() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-25")
				.put("nome", "O perito")
				.put("porto", "P06")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "O perito ativa: em Basse-Terre (P06), cada carta de Especiarias "
						+ "comprada em Curaçao (P12) vale 9 ouros na venda; a demanda local não altera nem "
						+ "pontua essa venda; a missão conclui automaticamente após a primeira venda "
						+ "elegível.")
				.put("substituiPrecoVenda", true)
				.put("bonusVendaPorCarta", BigDecimal.valueOf(9))
				.putStrings("cargasVendaElegiveis", List.of("CARGA-1"))
				.putStrings("cargasVendaInelegiveis", List.of("CARGA-2"))
				.put("motivoVendaInelegivel", "Especiarias compradas fora de Curaçao não são elegíveis")
				.put("origemVendaElegivel", "Curaçao (P12)")
				.put("localVendaElegivel", "Basse-Terre (P06)")
				.build();
		List<JsonObject> carga = List.of(
				cargaItem("CARGA-1", "ESPECIARIAS"),
				cargaItem("CARGA-2", "ESPECIARIAS"),
				cargaItem("CARGA-3", "TABACO"));
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payloadComMissaoNoPorto("J1", 100, carga, missao, "P06")));

		String resumo = tela.resumoMissao();
		assertTrue(resumo.contains("O perito"), resumo);
		assertTrue(resumo.contains("9 Ouro"), resumo);
		assertTrue(resumo.contains("Curaçao"), resumo);
		assertTrue(resumo.contains("Basse-Terre"), resumo);
		assertFalse(resumo.contains("+9"), resumo);

		TelaVendaMercadoria.GrupoVenda especiarias = grupo(tela, "Especiarias");
		String detalhe = tela.detalhePreco(especiarias);
		assertTrue(detalhe.contains("9 Ouro"), detalhe);
		assertTrue(detalhe.contains("O perito"), detalhe);
		assertTrue(detalhe.contains("Curaçao"), detalhe);
		assertTrue(detalhe.contains("Basse-Terre"), detalhe);
		assertTrue(detalhe.contains("1 ao preço normal"), detalhe);
		TelaVendaMercadoria.GrupoVenda tabaco = grupo(tela, "Tabaco");
		assertTrue(tela.detalhePreco(tabaco).contains("Preço Base: 3"), tela.detalhePreco(tabaco));

		assertEquals(0, tela.bonusMissaoSelecionado());
		tela.alterarQuantidade(especiarias, 1);
		assertEquals(9, tela.totalVenda());
		assertEquals(0, tela.bonusMissaoSelecionado(), "preço fixo não soma bônus");
		assertTrue(tela.resumoItens().contains("1x Especiarias (+9 Ouro)"), tela.resumoItens());
		assertTrue(tela.resumoValores().contains("Total a Receber: +9 Ouro"), tela.resumoValores());
		tela.alterarQuantidade(especiarias, 1);
		assertEquals(12, tela.totalVenda(), "1 elegível a 9 + 1 de outra origem a 3");
		assertTrue(tela.resumoValores().contains("Total a Receber: +12 Ouro"), tela.resumoValores());
		tela.alterarQuantidade(tabaco, 1);
		assertEquals(15, tela.totalVenda());
		assertTrue(tela.resumoItens().contains("1x Tabaco (+3 Ouro)"), tela.resumoItens());

		String labels = textosDeLabels(tela);
		assertTrue(labels.contains("O perito"), labels);
		assertTrue(labels.contains("Curaçao"), labels);
		assertTrue(labels.contains("Basse-Terre"), labels);

		JsonObject venda = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
						.put("detalhe", "Vendeu 1 carga(s) no porto P06 (9 ouros) — O perito: 1 carta(s) "
								+ "elegível(is) a 9 ouros cada; outras cargas ao preço normal — O perito "
								+ "concluída")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(
				new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, venda)));
		assertTrue(tela.textoFeedback().contains("O perito"), tela.textoFeedback());
		assertTrue(tela.textoFeedback().contains("9 ouros cada"), tela.textoFeedback());
	}

	private static String textosDeLabels(Container raiz) {
		StringBuilder textos = new StringBuilder();
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof javax.swing.JLabel label && !label.getText().isBlank()) {
				textos.append(label.getText()).append(" | ");
			}
			if (componente instanceof Container container) {
				textos.append(textosDeLabels(container));
			}
		}
		return textos.toString();
	}

	@Test
	void poraoOcupadoPorArmasDaMissaoAvisaQueNaoHaMercadoriasParaVender() {
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-05")
				.put("nome", "Contrabando de armas")
				.put("cargaEspecialNome", "Armas da missão")
				.put("cargaEspecialTexto", "Armas da missão: ocupa toda a capacidade (4 espaços)")
				.put("cargaEspecialOcupaTodaCapacidade", true)
				.put("capacidadeCargaOcupada", BigDecimal.valueOf(4))
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payloadComMissao("J1", 100, List.of(), false, List.of(), missao)));

		assertEquals(0, tela.capacidade());
		assertTrue(tela.poraoOcupadoPorCargaEspecialMissao());
		String labels = textosDeLabels(tela);
		assertTrue(labels.contains("Armas da missão"), labels);
		assertTrue(labels.contains("Contrabando de armas"), labels);
		assertTrue(labels.contains("não há mercadorias para vender"), labels);
	}

	@Test
	void joiasDaCargaPreciosaNaoSaoOferecidasParaVendaEAvisam() {
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-19")
				.put("nome", "Carga preciosa")
				.put("cargaEspecialId", "CARGA_PRECIOSA_JOIAS")
				.put("cargaEspecialNome", "Joias da missão")
				.put("cargaEspecialTexto",
						"Joias da missão (Carga preciosa): ocupa 1 espaço da capacidade do porão; não podem ser vendidas")
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		JsonObject payload = payloadComMissao("J1", 100,
				List.of(cargaItem("CARGA_PRECIOSA_JOIAS", "Joias")), false, List.of(), missao);
		tela.iniciar(ModelosTeste.visao(payload));

		assertTrue(tela.grupos().isEmpty(), "joias da missão não formam grupo de venda");
		assertFalse(TelaVendaMercadoria.temMercadoriaParaVender(ModelosTeste.objeto(payload)),
				"joias da missão não habilitam a venda");
		String labels = textosDeLabels(tela);
		assertTrue(labels.contains("Joias da missão"), labels);
		assertTrue(labels.contains("Carga preciosa"), labels);
		assertTrue(labels.contains("não pode ser vendida"), labels);
		assertFalse(labels.contains("CARGA_PRECIOSA_JOIAS"), labels);
	}

	@Test
	void joiasDaCargaPreciosaNaoEntramNoGrupoDeVendaComOutrasCargas() {
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-19")
				.put("nome", "Carga preciosa")
				.put("cargaEspecialId", "CARGA_PRECIOSA_JOIAS")
				.put("cargaEspecialNome", "Joias da missão")
				.put("cargaEspecialTexto", "Joias da missão (Carga preciosa): ocupa 1 espaço")
				.build();
		TelaVendaMercadoria tela = new TelaVendaMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		JsonObject payload = payloadComMissao("J1", 100,
				List.of(cargaItem("CARGA_PRECIOSA_JOIAS", "Joias"), cargaItem("CARGA-1", "RUM")),
				false, List.of(), missao);
		tela.iniciar(ModelosTeste.visao(payload));

		assertEquals(1, tela.grupos().size());
		TelaVendaMercadoria.GrupoVenda rum = grupo(tela, "Rum");
		assertEquals(List.of("CARGA-1"), rum.ids());
		assertTrue(TelaVendaMercadoria.temMercadoriaParaVender(ModelosTeste.objeto(payload)));
	}
}
