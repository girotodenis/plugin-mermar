package com.dsg.nexusmod.mermar.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PartidaId;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

class IntencaoJogoValorTest {

	@Test
	void fabricasTipadasProduzemOMesmoDocumentoDasFabricasString() {
		assertEquals(IntencaoJogo.escolherNavio("CAP-01", TipoNavio.ESCUNA).documento(),
				IntencaoJogo.escolherNavio(CapitaoId.de("CAP-01"), TipoNavio.ESCUNA).documento());
		assertEquals(IntencaoJogo.escolherCapitaoDraft("CAP-02").documento(),
				IntencaoJogo.escolherCapitaoDraft(CapitaoId.de("CAP-02")).documento());
		assertEquals(IntencaoJogo.escolherSucessor("CAP-03", TipoNavio.CARAVELA).documento(),
				IntencaoJogo.escolherSucessor(CapitaoId.de("CAP-03"), TipoNavio.CARAVELA).documento());
		assertEquals(IntencaoJogo.escolherEvento("EV-01").documento(),
				IntencaoJogo.escolherEvento(EventoId.de("EV-01")).documento());
		assertEquals(IntencaoJogo.adicionarCartaTeste(TipoCarta.MISSAO, "CARTA-01").documento(),
				IntencaoJogo.adicionarCartaTeste(TipoCarta.MISSAO, CartaId.de("CARTA-01")).documento());
		assertEquals(IntencaoJogo.adicionarCartaTeste("J2", TipoCarta.MISSAO, "CARTA-01").documento(),
				IntencaoJogo.adicionarCartaTeste(JogadorId.de("J2"), TipoCarta.MISSAO,
						CartaId.de("CARTA-01")).documento());
		assertEquals(IntencaoJogo.adicionarRecursoTeste("OURO", "J1", 15).documento(),
				IntencaoJogo.adicionarRecursoTeste("OURO", CartaId.de("J1"), 15).documento());
		assertEquals(IntencaoJogo.resolverDecisao("DEC-01", "A").documento(),
				IntencaoJogo.resolverDecisao(DecisaoId.de("DEC-01"), "A").documento());
		assertEquals(IntencaoJogo.resolverDecisao("DEC-01", "A", List.of(1, 4)).documento(),
				IntencaoJogo.resolverDecisao(DecisaoId.de("DEC-01"), "A", List.of(1, 4)).documento());
		assertEquals(IntencaoJogo.mover("Z01").documento(),
				IntencaoJogo.mover(ZonaId.de("Z01")).documento());
		assertEquals(IntencaoJogo.mover("Z01", "P01").documento(),
				IntencaoJogo.mover(ZonaId.de("Z01"), PortoId.de("P01")).documento());
		assertEquals(IntencaoJogo.usarCartaGloria("CARTA-GLORIA-01").documento(),
				IntencaoJogo.usarCartaGloria(CartaId.de("CARTA-GLORIA-01")).documento());
		assertEquals(
				IntencaoJogo.aplicarSaque("selecao", 3, List.of("CARGA-01"), List.of("CARTA-01"),
						true, List.of("ARMA-01"), List.of("ESP-01"), true).documento(),
				IntencaoJogo.aplicarSaque("selecao", Ouro.de(3), List.of("CARGA-01"), List.of("CARTA-01"),
						true, List.of("ARMA-01"), List.of("ESP-01"), true).documento());
		assertEquals(IntencaoJogo.pagarPerdao("EV-02", Nacao.INGLATERRA).documento(),
				IntencaoJogo.pagarPerdao(EventoId.de("EV-02"), Nacao.INGLATERRA).documento());
		assertEquals(IntencaoJogo.enterrarOuro(10).documento(),
				IntencaoJogo.enterrarOuro(Ouro.de(10)).documento());
		assertEquals(IntencaoJogo.contratarEspecialista("ESP-01").documento(),
				IntencaoJogo.contratarEspecialista(CartaId.de("ESP-01")).documento());

		ComandoJogo.Mover mover = (ComandoJogo.Mover) IntencaoJogo
				.mover(ZonaId.de("Z01"), PortoId.de("P01")).tipada();
		assertEquals(ZonaId.de("Z01"), mover.zona().orElseThrow());
		assertEquals(PortoId.de("P01"), mover.porto().orElseThrow());
		ComandoJogo.ResolverDecisao decisao = (ComandoJogo.ResolverDecisao) IntencaoJogo
				.resolverDecisao(DecisaoId.de("DEC-01"), "A").tipada();
		assertEquals(DecisaoId.de("DEC-01"), decisao.decisaoId().orElseThrow());
		ComandoJogo.AplicarSaque saque = (ComandoJogo.AplicarSaque) IntencaoJogo
				.aplicarSaque("selecao", Ouro.de(4), List.of(), List.of(), false, List.of(), List.of(), false)
				.tipada();
		assertEquals(Ouro.de(4), saque.ouro().orElseThrow());
	}

	@Test
	void servicoTipadoDelegaParaAsMesmasOperacoesDaFachadaString() {
		ServicoPartida servico = ServicoPartida.novo(PartidaId.de("P-VO-1"), List.of("J1", "J2"),
				FixtureMapaOficial.catalogo(), new FixtureMapaOficial.AleatoriedadeNeutra(),
				ModoCapitaes.SORTEIO_DIRETO, false);
		assertEquals("P-VO-1", servico.id());
		assertEquals(servico.visaoPublicaPara("J1").paraJson(),
				servico.visaoPublicaPara(JogadorId.de("J1")).paraJson());
		assertEquals(servico.ultimaSequencia("J1"),
				servico.ultimaSequencia(JogadorId.de("J1")));
		assertEquals(servico.preparacaoPara("J1").map(v -> v.paraJson()),
				servico.preparacaoPara(JogadorId.de("J1")).map(v -> v.paraJson()));

		ServicoPartida tipado = servicoEmPreparacao();
		ServicoPartida legado = servicoEmPreparacao();
		ResultadoJogo escolhaTipada = tipado.escolherNavio(JogadorId.de("J1"), 1, TipoNavio.ESCUNA);
		ResultadoJogo escolhaLegada = legado.escolherNavio("J1", 1, TipoNavio.ESCUNA);
		assertTrue(escolhaTipada.aplicado());
		assertEquals(escolhaLegada.paraJson(), escolhaTipada.paraJson());
		assertEquals(legado.escolherNavio("J2", 1, TipoNavio.CARAVELA).paraJson(),
				tipado.escolherNavio(JogadorId.de("J2"), 1, TipoNavio.CARAVELA).paraJson());
		assertEquals(legado.visaoPara("J1").paraDocumento(),
				tipado.visaoPara(JogadorId.de("J1")).paraDocumento());

		ServicoPartida segundoTipado = servicoNovo();
		ServicoPartida segundoLegado = servicoNovo();
		com.dsg.nexusmod.mermar.dominio.PosicaoNavio destino = segundoTipado
				.destinosMovimento("J1").get(0);
		assertEquals(segundoLegado.mover("J1", 1, destino.zonaId()).paraJson(),
				segundoTipado.mover(JogadorId.de("J1"), 1, ZonaId.de(destino.zonaId())).paraJson());
	}

	private static ServicoPartida servicoEmPreparacao() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		return ServicoPartida.de(new Partida("P-VO-PREP", List.of("J1", "J2"), preparacao));
	}

	private static ServicoPartida servicoNovo() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("P-VO-2", List.of("J1", "J2"), preparacao);
		partida.rodada();
		return ServicoPartida.de(partida);
	}
}
