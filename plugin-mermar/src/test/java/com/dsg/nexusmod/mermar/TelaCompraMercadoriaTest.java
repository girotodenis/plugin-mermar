package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.JButton;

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

class TelaCompraMercadoriaTest {

	private static JsonObject ofertaItem(String id, String mercadoria, int quantidadeNaOferta) {
		return JsonObject.builder()
				.put("id", id)
				.put("mercadoria", mercadoria)
				.put("quantidadeNaOferta", BigDecimal.valueOf(quantidadeNaOferta))
				.build();
	}

	private static JsonObject cargaItem(String id, String mercadoria) {
		return JsonObject.builder().put("id", id).put("mercadoria", mercadoria).build();
	}

	private static JsonObject payload(boolean compraEmAndamento, String jogadorAtivo, int ouro,
			List<JsonObject> oferta, List<JsonObject> carga, String interpretacao) {
		return payload(compraEmAndamento, jogadorAtivo, ouro, oferta, carga, interpretacao, null);
	}

	private static JsonObject payload(boolean compraEmAndamento, String jogadorAtivo, int ouro,
			List<JsonObject> oferta, List<JsonObject> carga, String interpretacao, JsonObject missao) {
		JsonObject.Builder porto = JsonObject.builder()
				.put("porto", "P02")
				.put("compraEmAndamento", compraEmAndamento)
				.put("vendasBloqueadas", false)
				.put("interpretacaoPreco", interpretacao)
				.put("atividadesUtilizadas", JsonArray.empty());
		if (compraEmAndamento) {
			porto.put("oferta", JsonArray.of(oferta.toArray(JsonValue[]::new)));
		}
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", jogadorAtivo)
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P02")
								.put("nome", "Havana")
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
				.put("carga", JsonArray.of(carga.toArray(JsonValue[]::new)));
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

	private static TelaCompraMercadoria.GrupoCompra grupo(TelaCompraMercadoria tela, String nome) {
		return tela.grupos().stream().filter(g -> nome.equalsIgnoreCase(g.nome())).findFirst().orElseThrow();
	}

	@SuppressWarnings("unchecked")
	private static <T extends Component> T achar(Container raiz, Class<T> tipo, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente) && componente instanceof JButton botao
					&& nome.equals(botao.getName())) {
				return (T) botao;
			}
			if (componente instanceof Container container) {
				T encontrado = achar(container, tipo, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@Test
	void iniciarConsultaOfertaAutomaticamenteQuandoPodeOperar() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload(false, "J1", 20, List.of(), List.of(), "OFERTA")));

		EventoJogo comando = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_COMPRAR.equals(enviado.getString("atividade").orElse("")));
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
		assertTrue(comando.getArray("cargas").isEmpty());
	}

	@Test
	void foraDaVezNaoConsultaOfertaNemHabilitaConfirmacao() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload(false, "J2", 20, List.of(), List.of(), "OFERTA")));
		Thread.sleep(80);

		assertTrue(enviados.isEmpty(), "fora da vez não pode enviar consulta automática");
		assertFalse(tela.botaoConfirmar().isEnabled());
		assertTrue(tela.textoFeedback().contains("Confirme") || tela.textoFeedback().contains("Aguarde"));
	}

	@Test
	void agrupaOfertaPorMercadoriaLimitaPoraoEEnviaCompra() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<JsonObject> oferta = List.of(
				ofertaItem("OFERTA-1", "RUM", 3),
				ofertaItem("OFERTA-2", "RUM", 3),
				ofertaItem("OFERTA-3", "RUM", 3),
				ofertaItem("OFERTA-4", "CAFE", 2),
				ofertaItem("OFERTA-5", "CAFE", 2),
				ofertaItem("OFERTA-6", "CACAU", 1));
		List<JsonObject> carga = List.of(cargaItem("CARGA-1", "TABACO"), cargaItem("CARGA-2", "TECIDO"));
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload(true, "J1", 100, oferta, carga, "OFERTA")));

		assertEquals(3, tela.grupos().size());
		TelaCompraMercadoria.GrupoCompra rum = grupo(tela, "Rum");
		TelaCompraMercadoria.GrupoCompra cafe = grupo(tela, "Café");
		TelaCompraMercadoria.GrupoCompra cacau = grupo(tela, "Cacau");
		assertEquals(3, rum.ids().size());
		assertEquals(1, tela.precoUnitario(rum), "3 cartas iguais na oferta custam 1 ouro na interpretação OFERTA");
		assertEquals(2, tela.precoUnitario(cafe));
		assertEquals(3, tela.precoUnitario(cacau));

		JButton mais = achar(tela, JButton.class, "comprarMais");
		assertNotNull(mais);
		mais.doClick();
		assertEquals(1, tela.quantidadeSelecionada(rum));

		tela.alterarQuantidade(rum, 1);
		assertEquals(2, tela.quantidadeSelecionada(rum));
		tela.alterarQuantidade(rum, 1);
		assertEquals(2, tela.quantidadeSelecionada(rum), "não pode exceder o espaço livre do porão");
		assertTrue(tela.textoFeedback().contains("Espaço insuficiente"));
		assertTrue(tela.resumoItens().contains("2x Rum (-2 Ouro)"));
		assertTrue(tela.resumoValores().contains("Ouro Restante: 98"));
		assertTrue(tela.resumoValores().contains("Espaço Final: 4 / 4"));

		assertTrue(tela.botaoConfirmar().isEnabled());
		tela.botaoConfirmar().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_COMPRAR.equals(enviado.getString("atividade").orElse(""))
						&& enviado.getArray("cargas").map(array -> !array.values().isEmpty()).orElse(false));
		assertEquals(List.of("OFERTA-1", "OFERTA-2"), strings(comando.getArray("cargas").orElseThrow()));
	}

	@Test
	void interpretacaoCompraRecalculaPrecoPelaQuantidadeSelecionada() {
		List<JsonObject> oferta = List.of(
				ofertaItem("OFERTA-1", "RUM", 3),
				ofertaItem("OFERTA-2", "RUM", 3),
				ofertaItem("OFERTA-3", "RUM", 3));
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload(true, "J1", 100, oferta, List.of(), "COMPRA")));
		TelaCompraMercadoria.GrupoCompra rum = grupo(tela, "Rum");
		assertEquals(3, tela.precoUnitario(rum));
		tela.alterarQuantidade(rum, 1);
		assertEquals(3, tela.precoUnitario(rum));
		tela.alterarQuantidade(rum, 1);
		assertEquals(2, tela.precoUnitario(rum));
		assertEquals(4, tela.totalCompra());
	}

	@Test
	void cancelarVoltaAoTabuleiroSemEnviarComando() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Integer> voltas = new ArrayList<>();
		List<JsonObject> oferta = List.of(ofertaItem("OFERTA-1", "RUM", 1));
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload(true, "J1", 100, oferta, List.of(), "OFERTA")));

		tela.botaoVoltar().doClick();

		assertEquals(1, voltas.size());
		assertTrue(enviados.isEmpty());
		assertFalse(tela.operacaoConfirmada());
	}

	@Test
	void resultadoDeCompraAplicadoVoltaAoJogadorEnquantoConsultaMantemATela() {
		List<Integer> voltas = new ArrayList<>();
		List<JsonObject> oferta = List.of(ofertaItem("OFERTA-1", "RUM", 1));
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload(true, "J1", 100, oferta, List.of(), "OFERTA")));

		JsonObject consulta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
						.put("consulta", true)
						.put("detalhe", "Consulta de compra secreta no porto P02")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, consulta)));
		assertTrue(voltas.isEmpty(), "consulta não conclui a compra nem volta ao tabuleiro");
		assertFalse(tela.operacaoConfirmada());

		JsonObject compra = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
						.put("consulta", false)
						.put("detalhe", "Comprou 1 carga(s) no porto P02 (3 ouros)")
						.build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 2, compra)));
		assertEquals(1, voltas.size());
		assertTrue(tela.operacaoConfirmada());
	}

	@Test
	void erroDeComandoMantemATelaComFeedback() {
		List<Integer> voltas = new ArrayList<>();
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload(true, "J1", 100, List.of(ofertaItem("OFERTA-1", "RUM", 1)), List.of(),
				"OFERTA")));
		JsonObject erro = JsonObject.builder().put("codigo", "OURO_INSUFICIENTE")
				.put("mensagem", "Ouro insuficiente").build();
		tela.aoReceberErro(ModelosTeste.erro(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1, erro)));

		assertTrue(tela.textoFeedback().contains("OURO_INSUFICIENTE"));
		assertTrue(voltas.isEmpty());
		assertFalse(tela.operacaoConfirmada());
	}

	@Test
	void poraoOcupadoPorArmasDaMissaoBloqueiaCompraEAvisa() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-05")
				.put("nome", "Contrabando de armas")
				.put("cargaEspecialNome", "Armas da missão")
				.put("cargaEspecialTexto", "Armas da missão: ocupa toda a capacidade (4 espaços)")
				.put("cargaEspecialOcupaTodaCapacidade", true)
				.put("capacidadeCargaOcupada", BigDecimal.valueOf(4))
				.build();
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload(false, "J1", 100, List.of(), List.of(), "OFERTA", missao)));
		Thread.sleep(80);

		assertTrue(enviados.isEmpty(), "não deve consultar oferta com o porão ocupado pela missão");
		assertEquals(0, tela.capacidade());
		assertTrue(tela.poraoOcupadoPorCargaEspecialMissao());
		assertTrue(tela.mensagemPoraoOcupadoPorMissao().contains("Armas da missão"));
		assertTrue(tela.mensagemPoraoOcupadoPorMissao().contains("Contrabando de armas"));
		String labels = textosDeLabels(tela);
		assertTrue(labels.contains("Armas da missão") && labels.contains("Contrabando de armas"), labels);
		tela.confirmar();
		assertTrue(tela.textoFeedback().contains("Armas da missão"), tela.textoFeedback());
		assertTrue(enviados.isEmpty());
	}

	@Test
	void joiasDaCargaPreciosaOcupamUmEspacoDaCapacidadeDoPorao() {
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-19")
				.put("nome", "Carga preciosa")
				.put("cargaEspecialId", "CARGA_PRECIOSA_JOIAS")
				.put("cargaEspecialNome", "Joias da missão")
				.put("cargaEspecialTexto",
						"Joias da missão (Carga preciosa): ocupa 1 espaço da capacidade do porão")
				.build();
		TelaCompraMercadoria tela = new TelaCompraMercadoria(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload(false, "J1", 100, List.of(),
				List.of(cargaItem("CARGA_PRECIOSA_JOIAS", "Joias")), "OFERTA", missao)));

		assertEquals(4, tela.capacidade());
		assertEquals(1, tela.carga().size());
		assertEquals("Joias", tela.carga().get(0).nome());
		assertEquals(3, tela.espacoLivreNoPorao(), "as joias ocupam 1 espaço da capacidade");
	}
}
