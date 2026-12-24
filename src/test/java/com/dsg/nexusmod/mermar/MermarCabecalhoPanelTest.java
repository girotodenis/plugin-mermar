package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

class MermarCabecalhoPanelTest {

	private final BarramentoRede barramento = new BarramentoRede(Runnable::run);
	private final MermarEstadoJogo estado = new MermarEstadoJogo(Catalogo.carregar(),
			ConfiguracaoRede.carregar(), barramento);
	private final MermarCabecalhoPanel painel = new MermarCabecalhoPanel(estado);

	@Test
	void semPartidaAtivaNaoExibeNada() {
		assertFalse(painel.isVisible());
	}

	@Test
	void naVezDoJogadorExibeStatusVerdeEAcoesUsadas() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");

		assertTrue(painel.isVisible());
		assertEquals("Sua vez", painel.statusLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_SUA_VEZ, painel.statusLabel().getForeground());
		assertEquals("Ações usadas: 0", painel.acoesLabel().getText());

		publicarPartida("J1", 1, "EM_ANDAMENTO");
		assertEquals("Ações usadas: 2", painel.acoesLabel().getText());
		painel.dispor();
	}

	@Test
	void naVezDeOutroJogadorExibeAvisoAmareloComNomeEAcoesZeradas() {
		publicarSala();
		publicarPartida("J2", 2, "EM_ANDAMENTO");

		assertTrue(painel.isVisible());
		assertEquals("Aguarde a vez do jogador Bruno", painel.statusLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_AGUARDE, painel.statusLabel().getForeground());
		assertEquals("Ações usadas: 0", painel.acoesLabel().getText());
		painel.dispor();
	}

	@Test
	void partidaEncerradaOuDesconexaoOcultaComponente() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");
		assertTrue(painel.isVisible());

		publicarPartida("J1", 0, "ENCERRADA");
		assertFalse(painel.isVisible());

		publicarPartida("J1", 3, "EM_ANDAMENTO");
		assertTrue(painel.isVisible());
		barramento.publicarEstado(BarramentoRede.EstadoConexao.DESCONECTADO, "Sala encerrada");
		assertFalse(painel.isVisible());
		painel.dispor();
	}

	@Test
	void exibeResultadoDoUltimoTesteDePericiaComCorDeSucessoOuFracasso() {
		publicarSala();
		publicarPartidaComTeste("J1", 2, "EM_ANDAMENTO", "RASTREAR", 3, 2, true);

		assertTrue(painel.resultadoLabel().isVisible());
		assertEquals("Perícia RASTREAR: 3 dado(s), 2 sucesso(s), resultado Sucesso",
				painel.resultadoLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_SUCESSO, painel.resultadoLabel().getForeground());

		publicarPartidaComTeste("J1", 1, "EM_ANDAMENTO", "NAVEGACAO", 2, 0, false);
		assertEquals("Perícia NAVEGACAO: 2 dado(s), 0 sucesso(s), resultado Fracasso",
				painel.resultadoLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_FRACASSO, painel.resultadoLabel().getForeground());
		painel.dispor();
	}

	private void publicarSala() {
		JsonObject sala = JsonObject.builder()
				.put("id", "SALA-1")
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("nome", "Ana").build(),
						JsonObject.builder().put("id", "J2").put("nome", "Bruno").build()))
				.build();
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-1", "J1", 1, sala));
	}

	private void publicarPartida(String jogadorAtivo, int acoesRestantes, String estadoPartida) {
		publicarPartida(jogadorAtivo, acoesRestantes, estadoPartida, null);
	}

	private void publicarPartidaComTeste(String jogadorAtivo, int acoesRestantes, String estadoPartida,
			String pericia, int quantidadeDados, int sucessos, boolean sucesso) {
		JsonObject teste = JsonObject.builder()
				.put("jogador", "J1")
				.put("pericia", pericia)
				.put("quantidadeDados", java.math.BigDecimal.valueOf(quantidadeDados))
				.put("sucessos", java.math.BigDecimal.valueOf(sucessos))
				.put("sucesso", sucesso)
				.build();
		publicarPartida(jogadorAtivo, acoesRestantes, estadoPartida, JsonArray.of(teste));
	}

	private void publicarPartida(String jogadorAtivo, int acoesRestantes, String estadoPartida,
			JsonArray testesPericia) {
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", estadoPartida)
				.put("jogadorAtivo", jogadorAtivo)
				.put("acoesRestantes", java.math.BigDecimal.valueOf(acoesRestantes));
		if (testesPericia != null) {
			publica.put("testesPericia", testesPericia);
		}
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, payload));
	}
}
