package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaSelecaoCapitaesTest {

	private static JsonObject capitaoJson(String id, String nome, String nacionalidade, String porto) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("nacionalidade", nacionalidade)
				.put("portoOrigem", porto)
				.put("pericias", JsonObject.builder()
						.put("navegacao", BigDecimal.valueOf(3))
						.put("rastrear", BigDecimal.valueOf(2))
						.put("lideranca", BigDecimal.valueOf(4))
						.put("influencia", BigDecimal.valueOf(1))
						.build())
				.put("habilidadeEspecial", "Habilidade de " + id)
				.build();
	}

	private static JsonArray lote() {
		return JsonArray.of(
				capitaoJson("CAP-01", "Anne Bonny", "INGLATERRA", "P01"),
				capitaoJson("CAP-02", "Edward Taylor", "ESPANHA", "P02"),
				capitaoJson("CAP-03", "Henry Morgan", "FRANCA", "P03"));
	}

	private static JsonObject payloadInicial() {
		JsonObject publica = JsonObject.builder()
				.put("fase", "ESCOLHA_NAVIO")
				.put("revelada", false)
				.put("modoCapitaes", "LOTE_ESCOLHA")
				.put("capitaesPorJogador", BigDecimal.valueOf(3))
				.put("capitaesNaReserva", BigDecimal.valueOf(4))
				.put("jogadores", BigDecimal.valueOf(4))
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("modoCapitaes", "LOTE_ESCOLHA")
				.put("loteCapitaes", lote())
				.put("capitaesRestantesNoLote", BigDecimal.valueOf(3))
				.put("decisaoPendente", JsonObject.builder()
						.put("id", Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO)
						.put("jogador", "J1")
						.put("descricao", "Escolher 1 capitão do lote e a embarcação inicial")
						.put("opcoes", JsonArray.ofStrings(List.of("ESCUNA", "CARAVELA")))
						.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2", "J3", "J4")))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", publica)
						.put("privada", privada)
						.build())
				.build();
	}

	private static JsonObject payloadSucessao() {
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("sucessaoPendente", JsonObject.builder()
						.put("motivo", "MORTE")
						.put("escolhaPendente", true)
						.put("capitao", "")
						.put("portoOrigem", "")
						.put("navio", "")
						.put("lote", JsonArray.of(
								capitaoJson("CAP-02", "Edward Taylor", "ESPANHA", "P02")))
						.put("capitaesRestantesNoLote", BigDecimal.ONE)
						.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
						.build())
				.put("visaoPrivada", privada)
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", true)
								.put("modoCapitaes", "LOTE_ESCOLHA")
								.build())
						.build())
				.build();
	}

	private static JsonObject payloadRevelado() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", true)
								.put("modoCapitaes", "LOTE_ESCOLHA")
								.build())
						.build())
				.build();
	}

	private static TelaSelecaoCapitaes tela(List<EventoJogo> enviados, List<Boolean> concluidos) {
		TelaSelecaoCapitaes.Enviador enviador = enviados == null ? null : enviados::add;
		return new TelaSelecaoCapitaes(CatalogoXml.carregar(), enviador, null, () -> {
			if (concluidos != null) {
				concluidos.add(true);
			}
		});
	}

	private static void esperar(BooleanSupplier condicao) throws InterruptedException {
		long limite = System.currentTimeMillis() + 3000;
		while (!condicao.getAsBoolean() && System.currentTimeMillis() < limite) {
			Thread.sleep(10);
		}
		assertTrue(condicao.getAsBoolean(), "tempo esgotado aguardando o envio do comando");
	}

	private static void pintar(TelaSelecaoCapitaes tela) {
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void selecaoInicialExibeLoteEEnviaEscolhaComCapitaoENavio() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		List<Boolean> concluidos = new ArrayList<>();
		TelaSelecaoCapitaes tela = tela(enviados, concluidos);
		tela.iniciar(ModelosTeste.visao(payloadInicial()));

		assertEquals(TelaSelecaoCapitaes.ModoSelecao.INICIAL, tela.modo());
		assertEquals(List.of("CAP-01", "CAP-02", "CAP-03"), tela.capitaesDisponiveis());
		assertTrue(tela.titulo().contains("SELEÇÃO INICIAL"));
		assertFalse(tela.botaoConfirmar().isEnabled());
		assertTrue(tela.textoRestantes().contains("Capitães Restantes no Lote: 3"));
		pintar(tela);

		tela.selecionarCapitao("CAP-02");
		assertEquals("CAP-02", tela.capitaoSelecionado());
		assertTrue(tela.textoRestantes().contains("Capitães Restantes no Lote: 2"));
		assertFalse(tela.botaoConfirmar().isEnabled(), "embarcação ainda não escolhida");
		tela.selecionarNavio(TipoNavio.CARAVELA);
		assertTrue(tela.botaoConfirmar().isEnabled());
		pintar(tela);

		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Preparacao.ACAO_ESCOLHER_NAVIO, comando.getString("acao").orElse(""));
		assertEquals("CAP-02", comando.getString("capitao").orElse(""));
		assertEquals("CARAVELA", comando.getString("navio").orElse(""));

		tela.atualizar(ModelosTeste.visao(payloadRevelado()));
		assertFalse(concluidos.isEmpty(), "ao revelar a preparação a tela conclui e devolve o tabuleiro");
	}

	@Test
	void selecaoDeSucessaoUsaApenasRestantesDoLoteEEnviaEscolherSucessor() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaSelecaoCapitaes tela = tela(enviados, new ArrayList<>());
		tela.iniciar(ModelosTeste.visao(payloadSucessao()));

		assertEquals(TelaSelecaoCapitaes.ModoSelecao.SUCESSAO, tela.modo());
		assertEquals(List.of("CAP-02"), tela.capitaesDisponiveis());
		assertTrue(tela.titulo().contains("SUCESSÃO"));
		assertFalse(tela.botaoConfirmar().isEnabled());
		assertTrue(tela.textoRestantes().contains("Capitães Restantes no Lote: 1"));
		pintar(tela);

		tela.selecionarCapitao("CAP-02");
		tela.selecionarNavio(TipoNavio.ESCUNA);
		assertTrue(tela.botaoConfirmar().isEnabled());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());

		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.ACAO_ESCOLHER_SUCESSOR, comando.getString("acao").orElse(""));
		assertEquals("CAP-02", comando.getString("capitao").orElse(""));
		assertEquals("ESCUNA", comando.getString("navio").orElse(""));
	}
}
