package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Partida;

class TelaSelecaoEventoTest {

	private static JsonObject opcao(String id, String texto) {
		return JsonObject.builder().put("id", id).put("texto", texto).build();
	}

	private static JsonObject payload(String responsavel, String jogador, JsonArray opcoes) {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("selecaoEvento", JsonObject.builder()
								.put("pendente", true)
								.put("rodada", BigDecimal.valueOf(2))
								.put("responsavel", responsavel)
								.put("opcoes", opcoes)
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", jogador).build())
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

	private static JButton botao(TelaSelecaoEvento tela, String nome) {
		JButton botao = (JButton) encontrar(tela, nome);
		assertNotNull(botao, nome);
		return botao;
	}

	@Test
	void exibeSomenteEventosNaoUtilizadosEConfirmaEscolha() throws Exception {
		AtomicReference<EventoJogo> enviado = new AtomicReference<>();
		TelaSelecaoEvento tela = new TelaSelecaoEvento(comando -> enviado.set(comando), null);
		SwingUtilities.invokeAndWait(() -> {
			tela.iniciar(ModelosTeste.visao(payload("J1", "J1", JsonArray.of(
					opcao("EVENTO-02", "Segundo evento"),
					opcao("EVENTO-05", "Quinto evento")))));
			assertEquals(java.util.List.of("EVENTO-02", "EVENTO-05"), tela.idsCartoes());
			assertNotNull(encontrar(tela, "evento-EVENTO-02"));
			assertNotNull(encontrar(tela, "evento-EVENTO-05"));
			assertNull(encontrar(tela, "evento-EVENTO-01"));
			JButton confirmar = botao(tela, "confirmarEvento");
			assertFalse(confirmar.isEnabled());
			tela.selecionarEvento("EVENTO-05");
			assertEquals("EVENTO-05", tela.selecionado());
			assertTrue(confirmar.isEnabled());
			tela.setSize(1180, 760);
			BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graficos = imagem.createGraphics();
			try {
				tela.paint(graficos);
			} finally {
				graficos.dispose();
			}
			confirmar.doClick(0);
		});
		assertNotNull(enviado.get());
		assertEquals(Partida.ACAO_ESCOLHER_EVENTO, enviado.get().getString("acao").orElse(""));
		assertEquals("EVENTO-05", enviado.get().getString("evento").orElse(""));
	}

	@Test
	void bloqueiaEscolhaDeQuemNaoEhResponsavel() throws Exception {
		TelaSelecaoEvento tela = new TelaSelecaoEvento(comando -> {
		}, null);
		SwingUtilities.invokeAndWait(() -> {
			tela.iniciar(ModelosTeste.visao(payload("J1", "J2", JsonArray.of(opcao("EVENTO-02", "Segundo evento")))));
			assertNotNull(encontrar(tela, "evento-EVENTO-02"));
			tela.selecionarEvento("EVENTO-02");
			assertEquals("", tela.selecionado());
			assertFalse(botao(tela, "confirmarEvento").isEnabled());
		});
	}

	@Test
	void concluiQuandoSelecaoSome() throws Exception {
		AtomicBoolean concluiu = new AtomicBoolean();
		TelaSelecaoEvento tela = new TelaSelecaoEvento(comando -> {
		}, () -> concluiu.set(true));
		SwingUtilities.invokeAndWait(() -> {
			tela.iniciar(ModelosTeste.visao(payload("J1", "J1", JsonArray.of(opcao("EVENTO-02", "Segundo evento")))));
			assertFalse(concluiu.get());
			tela.atualizar(ModelosTeste.visao(JsonObject.builder()
					.put("visaoPublica", JsonObject.builder().build())
					.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
					.build()));
			assertTrue(concluiu.get());
		});
	}
}
