package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.JButton;
import javax.swing.JComponent;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MermarAcoesControllerTest {

	private static MermarEstadoJogo estadoSincrono() {
		return new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
	}

	private static JsonObject payloadPreparacao(boolean revelada) {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.ZERO)
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", revelada)
								.put("aguardandoEscolha", JsonArray.ofStrings(List.of("J1", "J2")))
								.build())
						.put("privada", JsonObject.builder()
								.put("decisaoPendente", JsonObject.builder()
										.put("descricao", "Escolha embarcação")
										.build())
								.build())
						.build())
				.build();
	}

	@Test
	void onInitAplicaEstadoEmCacheEMantemOuvinteUnico() {
		MermarEstadoJogo estado = estadoSincrono();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				payloadPreparacao(false)));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		MermarAcoesController controller = new MermarAcoesController(estado, acoes);

		controller.onInit();
		assertTrue(estado.painelAcoesVisivel());
		JButton escuna = botao(acoes, "Escuna");
		assertTrue(escuna != null && escuna.isEnabled(), "cache deve habilitar escolha pendente no card");
		assertTrue(acoes.cartasJogador().escolhaNavioVisivel());

		controller.onChange();
		controller.onHide();
		assertFalse(estado.painelAcoesVisivel());
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payloadPreparacao(true)));
		assertTrue(escuna.isEnabled(),
				"após onHide o controller não deve mais receber atualizações");

		controller.onInit();
		assertFalse(escuna.isEnabled(), "estado revelado desabilita escolha");
		assertFalse(acoes.cartasJogador().escolhaNavioVisivel());
		controller.onDispose();
		controller.onDispose();
		assertFalse(estado.painelAcoesVisivel());
		estado.encerrar();
	}

	private static JComponent porNome(Container raiz, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JComponent jc && nome.equals(jc.getName())) {
				return jc;
			}
			if (componente instanceof Container container) {
				JComponent encontrado = porNome(container, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static void clicar(Component componente) {
		componente.dispatchEvent(new MouseEvent(componente, MouseEvent.MOUSE_CLICKED,
				System.currentTimeMillis(), 0, 5, 5, 1, false, MouseEvent.BUTTON1));
	}

	private static JsonObject payloadComZona() {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z02").put("local", "MAR").build())
								.build())
						.put("zonas", JsonArray.of(JsonObject.builder()
								.put("id", "Z02").put("nome", "Havana").build()))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
	}

	private static JButton botao(Container raiz, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JButton botao && texto.equals(botao.getText())) {
				return botao;
			}
			if (componente instanceof Container container) {
				JButton encontrado = botao(container, texto);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@Test
	void controllerEncaminhaCliquesDosAtalhosParaOsAbridoresDeMenu() {
		MermarEstadoJogo estado = estadoSincrono();
		List<String> eventos = new CopyOnWriteArrayList<>();
		estado.definirAbridorMenuAcoes(() -> eventos.add("acoes"));
		estado.definirAbridorMenuZona(zona -> eventos.add("zona:" + zona));
		AcoesPanel acoes = new AcoesPanel(comando -> { });
		MermarAcoesController controller = new MermarAcoesController(estado, acoes);
		controller.onInit();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payloadComZona()));

		JComponent avatar = porNome(acoes, "avatarCapitao");
		assertTrue(avatar != null, "imagem do capitão deve existir no painel");
		clicar(avatar);
		JComponent nomeZona = porNome(acoes, "nomeZona");
		assertTrue(nomeZona != null, "nome da zona atual deve existir no painel");
		clicar(nomeZona);

		assertEquals(List.of("acoes", "zona:Z02"), eventos);
		controller.onDispose();
		estado.encerrar();
	}
}
