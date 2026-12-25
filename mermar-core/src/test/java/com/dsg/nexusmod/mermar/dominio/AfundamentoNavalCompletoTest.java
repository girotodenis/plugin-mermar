package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class AfundamentoNavalCompletoTest {

	private static void declarar(Partida partida, String acaoFelipe, String acaoFrances) {
		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(FixtureFase11.responder(partida, acaoFelipe).aplicado());
		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertTrue(FixtureFase11.responder(partida, acaoFrances).aplicado());
	}

	private static void completarMao(Partida partida, String jogador, int quantidade) {
		while (partida.preparacao().cartasGloria(jogador).size() < quantidade) {
			Carta carta = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
			partida.preparacao().adicionarCartaGloria(jogador, carta);
		}
	}

	private static int totalCartasGloria(Partida partida) {
		return partida.preparacao().cartasGloria("J1").size()
				+ partida.preparacao().cartasGloria("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.GLORIA)
				+ partida.preparacao().cartasGloriaNoDescarte();
	}

	private static int totalCargas(Partida partida) {
		return partida.carga("J1").size() + partida.carga("J2").size()
				+ partida.preparacao().cartasRestantes(TipoCarta.CARGA)
				+ partida.preparacao().cargaNoDescarte();
	}

	private static Dado dadosDaBatalha() {
		FaceDado[] faces = new FaceDado[22];
		Arrays.fill(faces, FaceDado.UM);

		// Rodadas 1 e 2: sem sucessos, sem impactos.
		// Rodada 3: Felipe vence e atinge carga, canhões e mastros.
		faces[8] = FaceDado.SUCESSO_1;
		faces[9] = FaceDado.SUCESSO_2;
		faces[10] = FaceDado.UM;
		faces[11] = FaceDado.DOIS;
		faces[12] = FaceDado.UM;
		faces[13] = FaceDado.QUATRO;
		faces[14] = FaceDado.SUCESSO_1;

		// Rodada 4: nova fuga frustrada; canhões destruídos redirecionam ao casco.
		faces[15] = FaceDado.SUCESSO_1;
		faces[16] = FaceDado.SUCESSO_2;
		faces[17] = FaceDado.UM;
		faces[18] = FaceDado.DOIS;
		faces[19] = FaceDado.QUATRO;
		faces[20] = FaceDado.DOIS;
		faces[21] = FaceDado.TRES;
		return Dado.comResultadosFixos(faces);
	}

	@Test
	void felipeAfundaEscunaDeFrancesAposBloquearDuasFugasERedirecionarImpactos() {
		Partida partida = FixtureFase12.partida(5, dadosDaBatalha());
		Navio navioFelipe = new Navio("NAVIO-J1", TipoNavio.FRAGATA, 4, 2, 3, 3, 2, false);
		Navio navioFrances = new Navio("NAVIO-J2", TipoNavio.ESCUNA, 3, 2, 2, 1, 2, false);
		FixtureFase11.definirNavios(partida, navioFelipe, navioFrances);
		FixtureFase11.definirDanos(partida, "J2", "casco", 1);
		FixtureFase11.definirDanos(partida, "J2", "carga", 1);
		FixtureFase11.definirDanos(partida, "J2", "canhoes", 1);
		FixtureFase11.definirDanos(partida, "J2", "mastros", 1);
		FixtureFase11.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"));
		FixtureFase11.definirArmas(partida, "J1", "ARMA-CORRENTE");
		FixtureFase12.definirModificacoes(partida, "J1", TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS);
		FixtureFase12.definirModificacoes(partida, "J2", TipoModificacao.PORAO_ESTENDIDO);
		FixtureFase12.definirOuro(partida, "J2", 5);
		partida.anunciarEnterroOuro("J2", 6);
		partida.tabuleiro().adicionarGloria("J1", 2);
		partida.tabuleiro().adicionarGloria("J2", 4);
		completarMao(partida, "J1", 4);

		int gloriaFelipeAntes = partida.gloriaPublica("J1");
		int gloriaFrancesAntes = partida.gloriaPublica("J2");
		int cartasGloriaAntes = totalCartasGloria(partida);
		int baralhoGloriaAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);
		int cargasAntes = totalCargas(partida);
		PosicaoNavio posicaoFelipeAntes = partida.posicaoNavio("J1");

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ATIRAR", "FUGIR");
		assertEquals(3, combate.rodada());

		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().opcoes().contains("FUGIR"));
		assertTrue(FixtureFase11.responder(partida, "FUGIR").aplicado());

		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_ARMA_"));
		assertTrue(FixtureFase11.responder(partida, "ARMA-CORRENTE").aplicado());
		assertEquals(4, combate.rodada());
		assertEquals(3, combate.rodadas().get(2).impactosAgressor());
		assertEquals("J1", combate.rodadas().get(2).disputa().vencedorId());
		assertEquals(2, partida.dano("J2", LocalImpacto.CARGA));
		assertTrue(partida.carga("J2").isEmpty(), "carga sem capacidade restante é descartada");
		assertEquals(2, partida.dano("J2", LocalImpacto.CASCO),
				"canhões já destruídos redirecionam o impacto ao casco");
		assertEquals(2, partida.dano("J2", LocalImpacto.MASTROS),
				"Tiros de Corrente direciona a caveira aos mastros");
		assertTrue(partida.armasEspeciais("J1").isEmpty(), "Tiro de Corrente foi consumido");
		assertTrue(partida.impactosCombateAtual().stream().anyMatch(impacto ->
				impacto.faceLocalizacao() == FaceDado.SUCESSO_1
						&& impacto.localFinal() == LocalImpacto.MASTROS
						&& "ARMA-CORRENTE".equals(impacto.armaEspecial())));

		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().opcoes().contains("FUGIR"),
				"Frances ainda pode tentar fugir com os mastros avariados");
		assertTrue(FixtureFase11.responder(partida, "FUGIR").aplicado());

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals("J1", combate.vencedorId());
		assertEquals("J2", combate.perdedorId());
		assertEquals(4, combate.rodadas().size());
		assertEquals(Combate.Acao.FUGIR, combate.rodadas().get(2).acaoDefensor());
		assertEquals(Combate.Acao.FUGIR, combate.rodadas().get(3).acaoDefensor());
		assertFalse(combate.rodadas().get(2).fugaBemSucedida());
		assertFalse(combate.rodadas().get(3).fugaBemSucedida());
		assertEquals(3, combate.rodadas().get(3).impactosAgressor());
		assertEquals(4, partida.eventos().stream()
				.filter(evento -> evento.acao().equals("COMBATE_RODADA")).count());
		assertTrue(partida.eventos().stream().anyMatch(evento ->
				evento.acao().equals("COMBATE_ARMA_ESPECIAL")
						&& evento.detalhePublico().contains("MASTROS")));
		assertTrue(partida.eventos().stream().anyMatch(evento ->
				evento.acao().equals("COMBATE_FIM") && evento.detalhePublico().contains("afundou")));
		assertTrue(partida.impactosCombateAtual().stream().anyMatch(impacto ->
				impacto.localRolado() == LocalImpacto.CANHOES
						&& impacto.localFinal() == LocalImpacto.CASCO
						&& impacto.redirecionadoCasco()));
		assertTrue(partida.capitaoMorto("J2"));
		assertTrue(partida.capitaoEmSucessao("J2"));
		assertEquals(6, partida.ouroEnterrado("J2"), "ouro enterrado permanece até a sucessão");
		assertEquals(gloriaFrancesAntes, partida.gloriaPublica("J2"));
		assertTrue(partida.modificacoes("J2").isEmpty());
		assertEquals(List.of(TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS), partida.modificacoes("J1"),
				"modificação do navio perdido não passa para Felipe");
		assertTrue(partida.saquePendente("J1").isEmpty(), "navio afundado não pode ser reivindicado");
		assertFalse(Saque.afundarPermiteSaque());
		assertEquals(gloriaFelipeAntes + 1, partida.gloriaPublica("J1"));
		assertEquals(1, partida.registrosGloriaDe("J1").size());
		assertTrue(partida.registrosGloriaDe("J1").get(0).cartaConcedida());
		assertEquals(baralhoGloriaAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.GLORIA));
		assertEquals(5, partida.preparacao().cartasGloria("J1").size(),
				"o prêmio excede temporariamente o limite e abre descarte obrigatório");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("DESCARTE_GLORIA_"));
		assertEquals(5, partida.decisaoPendente().opcoes().size());
		assertEquals(posicaoFelipeAntes, partida.posicaoNavio("J1"));
		assertFalse(partida.capitaoMorto("J1"));
		for (LocalImpacto local : LocalImpacto.values()) {
			int dano = partida.dano("J1", local);
			assertTrue(dano >= 0);
			assertTrue(Math.max(0, navioFelipe.valorInicial(local) - dano) >= 0);
		}

		assertTrue(FixtureFase11.responder(partida, partida.decisaoPendente().opcoes().get(0)).aplicado());
		assertEquals(4, partida.preparacao().cartasGloria("J1").size());
		assertEquals(cartasGloriaAntes, totalCartasGloria(partida));
		assertEquals(cargasAntes, totalCargas(partida));

		assertTrue(partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1,
				com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build()).aplicado());
		assertFalse(partida.capitaoMorto("J2"));
		assertEquals(10, partida.ouro("J2"), "a sucessão aplica o piso de dez ouros");
		assertEquals(0, partida.ouroEnterrado("J2"), "os seis ouros enterrados completam o piso");
		assertEquals("P03", partida.posicaoNavio("J2").portoId());
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano("J2", local), "navio do novo capitão começa limpo: " + local);
		}
		assertEquals(cartasGloriaAntes, totalCartasGloria(partida));
	}
}
