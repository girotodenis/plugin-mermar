package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ApresentacaoPrivacidadeECicloVidaTest {

	private static JsonObject payloadComVisaoPrivada(String dono, int ouro) {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", dono)
						.put("recursos", JsonObject.builder().put("ouro", BigDecimal.valueOf(ouro)).build())
						.build())
				.build();
	}

	private static JsonObject payloadCompra() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("ouro", BigDecimal.valueOf(50))
								.put("navio", JsonObject.builder().put("id", "NAV-1")
										.put("tipo", "GALEAO").put("carga", BigDecimal.valueOf(4)).build())
								.put("carga", JsonArray.empty())
								.build())
						.put("porto", JsonObject.builder().put("porto", "P02").build())
						.build())
				.build();
	}

	private static JsonObject payloadAtaqueMercante() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.putStrings("jogadores", List.of("J1", "J2"))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z01").put("porto", "").put("local", "MAR").build())
								.build())
						.put("tabuleiro", JsonObject.builder()
								.put("zonas", JsonArray.of(JsonObject.builder().put("id", "Z01")
										.put("nome", "Nassau").build()))
								.put("mercadoresNaTrilha", JsonArray.of(JsonObject.builder()
										.put("id", "FICHA-MERCADOR-01").put("nacionalidade", "INGLATERRA").build()))
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("ouro", BigDecimal.valueOf(100))
								.put("tripulacaoAtual", BigDecimal.valueOf(3))
								.put("capitao", JsonObject.builder().put("id", "CAP-01")
										.put("nome", "Edward Taylor").put("nacionalidade", "ESPANHA").build())
								.put("navio", JsonObject.builder().put("id", "NAV-1").put("tipo", "GALEAO")
										.put("tipoRotulo", "Galeão").put("carga", BigDecimal.valueOf(4))
										.put("canhoes", BigDecimal.valueOf(4))
										.put("tripulacao", BigDecimal.valueOf(3)).build())
								.put("danos", JsonObject.builder().put("carga", BigDecimal.ZERO)
										.put("tripulacao", BigDecimal.ZERO)
										.put("canhoes", BigDecimal.ZERO).build())
								.build())
						.put("decisaoPendente", JsonObject.builder()
								.put("id", "MERCANTE_ATAQUE_1").put("jogador", "J1")
								.put("descricao", "Mercador em Z01: atacar ou deixar partir?")
								.putStrings("opcoes", List.of("ATACAR", "DEIXAR_PARTIR"))
								.build())
						.build())
				.build();
	}

	private static JsonObject capitaoDraft(String id) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", "Capitão " + id)
				.put("nacionalidade", "INGLATERRA")
				.put("portoOrigem", "P01")
				.put("pericias", JsonObject.builder()
						.put("navegacao", BigDecimal.valueOf(3))
						.put("rastrear", BigDecimal.valueOf(2))
						.put("lideranca", BigDecimal.valueOf(4))
						.put("influencia", BigDecimal.ONE)
						.build())
				.put("habilidadeEspecial", "Habilidade de " + id)
				.build();
	}

	private static JsonObject payloadDraft() {
		return JsonObject.builder()
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("draft", JsonObject.builder()
										.put("ativo", true).put("sentido", "ESQUERDA").build())
								.build())
						.put("privada", JsonObject.builder()
								.put("draft", JsonObject.builder()
										.put("ativo", true).put("jaConfirmou", false)
										.put("mao", JsonArray.of(capitaoDraft("CAP-01"), capitaoDraft("CAP-02")))
										.put("reserva", JsonArray.empty())
										.build())
								.build())
						.build())
				.build();
	}

	@Test
	void asViewsNaoRecebemVisaoPrivadaDeOutroJogador() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		ControladorPartida controlador = new ControladorPartida(intencao -> 0);
		List<ModeloPartida> recebidas = new CopyOnWriteArrayList<>();
		List<ErroJogo> erros = new CopyOnWriteArrayList<>();
		controlador.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				recebidas.add(modelo);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				erros.add(erro);
			}
		});
		AdaptadorEventosRede adaptador = new AdaptadorEventosRede(barramento, () -> null, controlador);
		try {
			barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
					payloadComVisaoPrivada("J2", 99)));

			assertTrue(recebidas.isEmpty(), "visão de J2 não pode chegar à tela de J1");
			assertNull(controlador.modeloAtual());
			assertTrue(erros.isEmpty(), "descarte de visão alheia não expõe erro com dados privados");

			barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
					payloadComVisaoPrivada("J1", 7)));

			assertEquals(1, recebidas.size());
			ModeloPartida modelo = recebidas.get(0);
			assertEquals("J1", modelo.jogadorId());
			assertEquals(7, modelo.privada().getObject("recursos").orElseThrow()
					.getNumber("ouro").orElseThrow().intValue());
			assertFalse(modelo.publica().getObject("recursos").isPresent());
			assertTrue(modelo.publica().getString("jogador").isEmpty());

			barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 3,
					JsonObject.builder()
							.put("visaoPublica", JsonObject.builder().put("estado", "EM_ANDAMENTO").build())
							.build()));
			assertEquals(1, recebidas.size(), "documento sem visão privada não deve atualizar a view");
			assertEquals(1, erros.size());
			assertEquals("PROTOCOLO", erros.get(0).codigo());
		} finally {
			adaptador.cancelar();
		}
	}

	@Test
	void telasDesativadasCancelamAssinaturaECicloDeVidaEIdempotente() {
		ControladorPartida fonte = new ControladorPartida(intencao -> 0);

		TelaCompraMercadoria compra = new TelaCompraMercadoria(CatalogoXml.carregar(), comando -> {
		}, fonte, () -> {
		});
		compra.iniciar(ModelosTeste.visao(payloadCompra()));
		assertEquals(1, fonte.quantidadeOuvintes());
		compra.desativar();
		assertEquals(0, fonte.quantidadeOuvintes());
		compra.desativar();
		assertEquals(0, fonte.quantidadeOuvintes());

		TelaAtaqueMercante ataque = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, fonte, () -> {
		});
		ataque.iniciar(ModelosTeste.visao(payloadAtaqueMercante()));
		assertEquals(1, fonte.quantidadeOuvintes());
		ataque.desativar();
		assertEquals(0, fonte.quantidadeOuvintes());

		TelaDraft draft = new TelaDraft(CatalogoXml.carregar(), comando -> {
		}, fonte, () -> {
		});
		draft.iniciar(ModelosTeste.visao(payloadDraft()));
		assertEquals(1, fonte.quantidadeOuvintes());
		draft.desativar();
		assertEquals(0, fonte.quantidadeOuvintes());
	}

	@Test
	void fonteDeAtualizacoesEntregaResultadoEErroSemExporHost() {
		ControladorPartida fonte = new ControladorPartida(intencao -> 0);
		List<String> eventos = new ArrayList<>();
		fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoReceberResultado(com.dsg.nexusmod.mermar.apresentacao.ModeloResultado resultado) {
				eventos.add("resultado:" + resultado.detalhe());
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				eventos.add("erro:" + erro.codigo());
			}
		});
		fonte.receberResultado(com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo.de(
				new com.dsg.nexusmod.mermar.dominio.Partida.ResultadoComando(true, false, 1,
						com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
								.put("detalhe", "Aplicado").build())));
		fonte.receberErro(new ErroJogo("FORA_DO_TURNO", "Aguarde sua vez"));
		assertEquals(List.of("resultado:Aplicado", "erro:FORA_DO_TURNO"), eventos);
		assertEquals(1, fonte.quantidadeOuvintes());
	}
	@Test
	void salaDesativadaCancelaAssinaturaDaFonte() {
		SessaoRede sessao = new SessaoRede(new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000),
				Runnable::run);
		try {
			ControladorPartida fonte = new ControladorPartida(intencao -> 0);
			ControladorSala controlador = new ControladorSala(sessao, fonte, () -> {
			});
			SalaPanel painel = new SalaPanel(controlador);
			painel.iniciar();
			assertFalse(fonte.salaAtual().conexao().equals(com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao.CONECTADO));
			int ouvintesComPainel = fonte.quantidadeOuvintes();
			assertTrue(ouvintesComPainel >= 1, "tela de sala deve assinar a fonte de atualizações");
			painel.parar();
			assertEquals(ouvintesComPainel - 1, fonte.quantidadeOuvintes(),
					"parar deve cancelar a assinatura da tela");
		} finally {
			sessao.close();
		}
	}

}
