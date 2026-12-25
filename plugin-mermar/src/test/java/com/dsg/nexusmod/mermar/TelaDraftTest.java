package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaDraftTest {

	private static JsonObject capitao(String id) {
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

	private static JsonObject estado(boolean confirmou, JsonArray mao, JsonArray reserva) {
		return JsonObject.builder()
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("draft", JsonObject.builder()
										.put("ativo", true)
										.put("sentido", "ESQUERDA")
										.build())
								.build())
						.put("privada", JsonObject.builder()
								.put("draft", JsonObject.builder()
										.put("ativo", true)
										.put("jaConfirmou", confirmou)
										.put("mao", mao)
										.put("reserva", reserva)
										.build())
								.build())
						.build())
				.build();
	}

	private static Component encontrar(Container raiz, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (nome.equals(componente.getName())) {
				return componente;
			}
			if (componente instanceof Container filho) {
				Component encontrado = encontrar(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JButton botao(TelaDraft tela, String nome) {
		JButton botao = (JButton) encontrar(tela, nome);
		assertNotNull(botao, nome);
		return botao;
	}

	private static void organizar(Container container) {
		container.doLayout();
		for (Component componente : container.getComponents()) {
			if (componente instanceof Container filho) {
				organizar(filho);
			}
		}
	}

	@Test
	void exibeCartoesCompactosEmListaVertical() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			TelaDraft tela = new TelaDraft(CatalogoXml.carregar(), comando -> {}, null, null);
			tela.iniciar(ModelosTeste.visao(estado(false, JsonArray.of(capitao("A"), capitao("B"), capitao("C")),
					JsonArray.empty())));
			tela.setSize(1180, 900);
			organizar(tela);
			JButton primeiro = botao(tela, "draftCarta-A");
			JButton segundo = botao(tela, "draftCarta-B");
			JButton terceiro = botao(tela, "draftCarta-C");
			assertEquals(primeiro.getX(), segundo.getX());
			assertTrue(primeiro.getY() + primeiro.getHeight() <= segundo.getY());
			assertTrue(segundo.getY() + segundo.getHeight() <= terceiro.getY());
			assertEquals(124, primeiro.getHeight());
			assertTrue(primeiro.getToolTipText().contains("Habilidade de A"));
			BufferedImage imagem = new BufferedImage(1180, 900, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graficos = imagem.createGraphics();
			try {
				tela.paint(graficos);
			} finally {
				graficos.dispose();
			}
		});
	}

	@Test
	void permiteTrocarEscolhaEBloqueiaAteReceberNovaMao() throws Exception {
		AtomicReference<EventoJogo> enviado = new AtomicReference<>();
		CountDownLatch envio = new CountDownLatch(1);
		AtomicReference<TelaDraft> referencia = new AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			TelaDraft tela = new TelaDraft(CatalogoXml.carregar(), comando -> {
				enviado.set(comando);
				envio.countDown();
			}, null, null);
			referencia.set(tela);
			tela.iniciar(ModelosTeste.visao(estado(false, JsonArray.of(capitao("A"), capitao("B"), capitao("C")),
					JsonArray.empty())));
			JButton confirmar = botao(tela, "confirmarDraftCapitao");
			assertFalse(confirmar.isEnabled());
			botao(tela, "draftCarta-A").doClick(0);
			botao(tela, "draftCarta-B").doClick(0);
			assertTrue(confirmar.isEnabled());
			assertTrue(confirmar.getText().contains("2 RESTANTES"));
			confirmar.doClick(0);
			assertFalse(confirmar.isEnabled());
			assertFalse(botao(tela, "draftCarta-A").isEnabled());
		});
		assertTrue(envio.await(3, TimeUnit.SECONDS));
		assertEquals(Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT, enviado.get().getString("acao").orElse(""));
		assertEquals("B", enviado.get().getString("capitao").orElse(""));
		SwingUtilities.invokeAndWait(() -> {
			TelaDraft tela = referencia.get();
			tela.atualizar(ModelosTeste.visao(estado(false, JsonArray.of(capitao("D"), capitao("E")), JsonArray.of(capitao("B")))));
			JButton confirmar = botao(tela, "confirmarDraftCapitao");
			assertFalse(confirmar.isEnabled());
			assertEquals("CONFIRMAR ESCOLHA", confirmar.getText());
			botao(tela, "draftCarta-D").doClick(0);
			assertTrue(confirmar.isEnabled());
			tela.atualizar(ModelosTeste.visao(estado(true, JsonArray.empty(), JsonArray.of(capitao("B"), capitao("D")))));
			assertFalse(confirmar.isEnabled());
		});
	}
}
