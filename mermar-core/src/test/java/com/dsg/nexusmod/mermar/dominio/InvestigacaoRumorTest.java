package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class InvestigacaoRumorTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
		enviar(partida, "J2", ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static ObjetoJson investigarNoMar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build();
	}

	private static ObjetoJson extraDoInvestigar(Partida.ResultadoComando comando) {
		return comando.resultado();
	}

	private static ObjetoJson resolucaoRumor(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson()
				.getObject("recursos").orElseThrow()
				.getObject("resolucaoRumor").orElseThrow();
	}

	@Test
	void sucessoComCartaMantidaVisivelRegistraCamposNoExtraEDaResolucao() {
		Partida partida = FixtureFase08.partida();
		for (int i = 0; i < 2; i++) {
			assertTrue(partida.preparacao().comprarCarta(TipoCarta.RUMOR).isPresent());
		}
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		Rumor rumor = partida.rumorDe("J1").orElseThrow();
		assertEquals("RUMOR-03", rumor.id());
		assertTrue(rumor.manterVisivelAposInvestigar());

		Partida.ResultadoComando investigou = enviar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		ObjetoJson extra = extraDoInvestigar(investigou);
		assertTrue(investigou.aplicado());
		assertTrue(extra.getBoolean("sucesso").orElse(false));
		assertTrue(extra.getBoolean("cartaMantida").orElse(false));
		assertFalse(extra.getBoolean("cartaDescartada").orElse(true));
		assertTrue(extra.getBoolean("gloriaGanha").orElse(false));
		assertTrue(extra.getBoolean("cartaGloriaConcedida").orElse(false));
		assertEquals(0, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals("RUMOR-03", extra.getObject("rumor").orElseThrow().getString("id").orElse(""));
		assertTrue(extra.getObject("rumor").orElseThrow().getBoolean("manterVisivel").orElse(false));

		ObjetoJson resolucao = resolucaoRumor(partida, "J1");
		assertEquals("RUMOR-03", resolucao.getString("rumorId").orElse(""));
		assertTrue(resolucao.getBoolean("cartaMantida").orElse(false));
		assertFalse(resolucao.getBoolean("cartaDescartada").orElse(true));
		assertTrue(resolucao.getBoolean("gloriaGanha").orElse(false));
		assertTrue(resolucao.getBoolean("cartaGloriaConcedida").orElse(false));
		assertEquals(0, resolucao.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals("RUMOR-03", resolucao.getObject("rumor").orElseThrow().getString("id").orElse(""));
	}

	@Test
	void sucessoSemManterVisivelDescartaACartaEMantemOuroEGloria() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando investigou = enviar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		ObjetoJson extra = extraDoInvestigar(investigou);
		assertTrue(extra.getBoolean("sucesso").orElse(false));
		assertFalse(extra.getBoolean("cartaMantida").orElse(true));
		assertTrue(extra.getBoolean("cartaDescartada").orElse(false));
		assertTrue(extra.getBoolean("gloriaGanha").orElse(false));
		assertTrue(extra.getBoolean("cartaGloriaConcedida").orElse(false));
		assertEquals(5, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals("RUMOR-01", extra.getObject("rumor").orElseThrow().getString("id").orElse(""));
		assertEquals(ouroAntes + 5, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));

		ObjetoJson resolucao = resolucaoRumor(partida, "J1");
		assertTrue(resolucao.getBoolean("cartaDescartada").orElse(false));
		assertFalse(resolucao.getBoolean("cartaMantida").orElse(true));
		assertEquals(5, resolucao.getNumber("ouroRecebido").orElseThrow().intValue());
	}

	@Test
	void falhaDescartaACartaSemGloriaNemOuro() {
		FaceDado[] faces = new FaceDado[] { FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.DOIS };
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(faces));
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando investigou = enviar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		ObjetoJson extra = extraDoInvestigar(investigou);
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertFalse(extra.getBoolean("cartaMantida").orElse(true));
		assertTrue(extra.getBoolean("cartaDescartada").orElse(false));
		assertFalse(extra.getBoolean("gloriaGanha").orElse(true));
		assertFalse(extra.getBoolean("cartaGloriaConcedida").orElse(true));
		assertEquals(0, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals("RUMOR-01", extra.getObject("rumor").orElseThrow().getString("id").orElse(""));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.rumorDe("J1").isEmpty());

		ObjetoJson resolucao = resolucaoRumor(partida, "J1");
		assertFalse(resolucao.getBoolean("verdadeiro").orElse(true));
		assertTrue(resolucao.getBoolean("cartaDescartada").orElse(false));
		assertFalse(resolucao.getBoolean("gloriaGanha").orElse(true));
		assertEquals(0, resolucao.getNumber("ouroRecebido").orElseThrow().intValue());
	}

	@Test
	void portoErradoRecusaComLocalInvalidoEAcaoErradaNoMarRecusaComAcaoInvalida() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		assertEquals("RUMOR-01", partida.rumorDe("J1").orElseThrow().id());

		RegraJogoException acaoErrada = recusar(partida, "J1", investigarNoMar());
		assertEquals(RegraJogoException.RUMOR_ACAO_INVALIDA, acaoErrada.codigo());

		avancarParaProximoTurnoDeJ1(partida);
		partida.registrarMovimento("J1", "Z02", "P02");
		RegraJogoException localErrado = recusar(partida, "J1",
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		assertEquals(RegraJogoException.RUMOR_LOCAL_INVALIDO, localErrado.codigo());
	}
}
