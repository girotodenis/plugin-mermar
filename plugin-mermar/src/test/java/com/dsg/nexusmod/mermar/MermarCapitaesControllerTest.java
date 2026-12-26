package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import javax.swing.JScrollPane;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MermarCapitaesControllerTest {

	private static MermarEstadoJogo estadoSincrono() {
		return new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
	}

	private static JsonObject sala(String nomeJ1, String nomeJ2) {
		return JsonObject.builder()
				.put("id", "S1")
				.put("nome", "Sala Teste")
				.put("estado", "INICIADA")
				.put("limiteMinimo", java.math.BigDecimal.valueOf(2))
				.put("limiteMaximo", java.math.BigDecimal.valueOf(5))
				.put("intervaloConfirmado", false)
				.put("anfitriao", "J1")
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("nome", nomeJ1).put("anfitriao", true)
								.put("pronto", true).put("conectado", true).build(),
						JsonObject.builder().put("id", "J2").put("nome", nomeJ2).put("anfitriao", false)
								.put("pronto", true).put("conectado", true).build()))
				.build();
	}

	private static JsonObject partida(String capitaoJ1, String capitaoJ2) {
		return JsonObject.builder()
				.put("estado", "INICIADA")
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("visaoPublica", JsonObject.builder()
						.putStrings("jogadores", List.of("J1", "J2"))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", true)
								.put("capitaes", JsonObject.builder()
										.put("J1", JsonObject.builder().put("id", capitaoJ1).build())
										.put("J2", JsonObject.builder().put("id", capitaoJ2).build())
										.build())
								.build())
						.build())
				.build();
	}

	@Test
	void onInitAplicaCacheESincronizaPartidaESalaAteEsconder() {
		MermarEstadoJogo estado = estadoSincrono();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1,
				partida("CAP-05", "CAP-02")));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_SALA, "S1", "J1", 2,
				sala("Ana", "Bruno")));

		MermarCapitaesController controller = new MermarCapitaesController(estado);
		assertNotNull(controller.getPanel().getComponent(0));
		assertTrue(controller.getPanel().getComponent(0) instanceof JScrollPane);

		controller.onInit();
		CapitaesPanel painel = controller.capitaesPanel();
		assertSame(painel, controller.capitaesPanel());
		assertEquals("CAP-05", painel.ordemCartoes().get(0));
		assertEquals("CAP-02", painel.ordemCartoes().get(1));
		assertEquals("Ana", painel.jogadorDoCapitao("CAP-05"));
		assertTrue(painel.estaEsmaecido("CAP-01"));

		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_SALA, "S1", "J1", 3,
				sala("Ana Maria", "Bruno")));
		assertEquals("Ana Maria", painel.jogadorDoCapitao("CAP-05"));

		controller.onChange();
		controller.onHide();
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 4,
				partida("CAP-01", "CAP-02")));
		assertEquals("CAP-05", painel.ordemCartoes().get(0),
				"após onHide o controller não deve mais receber atualizações");

		controller.onInit();
		assertEquals("CAP-01", painel.ordemCartoes().get(0), "nova abertura reaplica o cache atualizado");
		controller.onDispose();
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void semPartidaEmCacheMantemTodosOsCartoesSemEsmaecer() {
		MermarEstadoJogo estado = estadoSincrono();
		MermarCapitaesController controller = new MermarCapitaesController(estado);

		controller.onInit();

		CapitaesPanel painel = controller.capitaesPanel();
		assertEquals(estado.catalogo().capitaes().size(), painel.totalCartoes());
		assertTrue(painel.textoResumo().contains("nenhuma partida ativa"));
		controller.onDispose();
		estado.encerrar();
	}
}
