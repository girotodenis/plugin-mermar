package com.dsg.nexusmod.mermar.aplicacao.caso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

class CasosDeUsoPartidaTest {

	private static Dado dado() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static Preparacao preparacao() {
		return new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
	}

	private static Partida partidaRevelada() {
		return new Partida("P-CASO", List.of("J1", "J2"), FixtureMapaOficial.preparacaoRevelada(), dado());
	}

	private static Partida partidaEmPreparacao() {
		return new Partida("P-CASO-PREP", List.of("J1", "J2"), preparacao(), dado());
	}

	@Test
	void preparacaoEstadoECriacaoPreservamComportamentoDaFachada() {
		Partida preparada = partidaEmPreparacao();
		CasoUsoComandosPartida comandos = new CasoUsoComandosPartida(preparada);
		CasoUsoPreparacaoPartida casoPreparacao = new CasoUsoPreparacaoPartida(comandos);
		Partida parceira = partidaEmPreparacao();
		ServicoPartida fachada = ServicoPartida.de(parceira);

		ResultadoJogo j1 = casoPreparacao.escolherNavio("J1", 1, TipoNavio.ESCUNA);
		ResultadoJogo j1Fachada = fachada.escolherNavio("J1", 1, TipoNavio.ESCUNA);
		assertTrue(j1.aplicado());
		assertEquals(j1Fachada.paraJson(), j1.paraJson());

		ResultadoJogo j2 = casoPreparacao.escolherNavio(JogadorId.de("J2"), 1, TipoNavio.CARAVELA);
		ResultadoJogo j2Fachada = fachada.escolherNavio(JogadorId.de("J2"), 1, TipoNavio.CARAVELA);
		assertTrue(j2.aplicado());
		assertEquals(j2Fachada.paraJson(), j2.paraJson());
		assertTrue(preparada.preparacao().revelada());
		assertEquals(parceira.preparacao().revelada(), preparada.preparacao().revelada());

		ResultadoJogo duplicado = casoPreparacao.escolherNavio("J1", 1, TipoNavio.ESCUNA);
		assertTrue(duplicado.duplicado());
		assertFalse(duplicado.aplicado());

		CasoUsoEstadoPartida estado = new CasoUsoEstadoPartida(preparada);
		assertEquals("P-CASO-PREP", estado.id());
		assertEquals(List.of("J1", "J2"), estado.jogadores());
		assertEquals(preparada, estado.partida());
		assertEquals(fachada.versao(), estado.versao());
		assertFalse(estado.encerrada());

		Partida criada = CasoUsoCriacaoPartida.criar("P-CRIADO", List.of("J1", "J2"),
				FixtureMapaOficial.catalogo(), new FixtureMapaOficial.AleatoriedadeNeutra(),
				ModoCapitaes.SORTEIO_DIRETO, false);
		assertEquals("P-CRIADO", criada.id());
		assertEquals(List.of("J1", "J2"), criada.jogadores());
	}

	@Test
	void turnoVisaoDecisaoECombateReutilizamOMesmoExecutor() {
		Partida direta = partidaRevelada();
		Partida pelaFachada = partidaRevelada();
		CasoUsoComandosPartida comandos = new CasoUsoComandosPartida(direta);
		CasoUsoTurnoPartida turno = new CasoUsoTurnoPartida(comandos);
		CasoUsoVisaoPartida visoes = new CasoUsoVisaoPartida(direta);
		ServicoPartida fachada = ServicoPartida.de(pelaFachada);
		String ativo = direta.jogadorAtivo();

		ResultadoJogo passar = turno.passar(ativo, 1);
		ResultadoJogo passarFachada = fachada.passar(ativo, 1);
		assertTrue(passar.aplicado());
		assertEquals(passarFachada.paraJson(), passar.paraJson());
		assertEquals(fachada.visaoPara(ativo).paraDocumento(), visoes.visaoPara(ativo).paraDocumento());
		assertEquals(fachada.ultimaSequencia(ativo), visoes.ultimaSequencia(JogadorId.de(ativo)));
		assertEquals(fachada.acoesRestantes(), visoes.acoesRestantes());
		assertEquals(fachada.jogadorAtivo(), visoes.jogadorAtivo());
		assertEquals(fachada.destinosMovimento(ativo), visoes.destinosMovimento(ativo));

		Partida decisaoDireta = partidaRevelada();
		Partida decisaoFachada = partidaRevelada();
		decisaoDireta.definirDecisaoPendente("D-CASO", "J1", "Escolher", List.of("A", "B"));
		decisaoFachada.definirDecisaoPendente("D-CASO", "J1", "Escolher", List.of("A", "B"));
		CasoUsoDecisaoPartida decisoes = new CasoUsoDecisaoPartida(new CasoUsoComandosPartida(decisaoDireta));
		ResultadoJogo resolvida = decisoes.resolverDecisao(JogadorId.de("J1"), 1,
				DecisaoId.de("D-CASO"), "A");
		ResultadoJogo resolvidaFachada = ServicoPartida.de(decisaoFachada)
				.resolverDecisao(JogadorId.de("J1"), 1, DecisaoId.de("D-CASO"), "A");
		assertTrue(resolvida.aplicado());
		assertEquals(resolvidaFachada.paraJson(), resolvida.paraJson());
		assertTrue(decisaoDireta.decisaoPendente() == null);

		Partida combatePartida = partidaRevelada();
		combatePartida.definirDecisaoPendente("D-COMBATE", "J1", "Declarar", List.of("ATIRAR"));
		CasoUsoComandosPartida comandosCombate = new CasoUsoComandosPartida(combatePartida);
		CasoUsoCombatePartida combate = new CasoUsoCombatePartida(comandosCombate,
				new CasoUsoDecisaoPartida(comandosCombate));
		ResultadoJogo declarado = combate.declararCombate("J1", 1, "D-COMBATE", "ATIRAR");
		assertTrue(declarado.aplicado());
		assertTrue(combatePartida.decisaoPendente() == null);

		Partida naval = partidaRevelada();
		CasoUsoComandosPartida comandosNaval = new CasoUsoComandosPartida(naval);
		CasoUsoCombatePartida casoNaval = new CasoUsoCombatePartida(comandosNaval,
				new CasoUsoDecisaoPartida(comandosNaval));
		assertNotNull(casoNaval.iniciarCombateNaval("J1", "J2"));
	}

	@Test
	void portoECartaPreservamMensagensERotaDaFachada() {
		Partida portoDireto = partidaRevelada();
		Partida portoFachada = partidaRevelada();
		String ativo = portoDireto.jogadorAtivo();
		portoDireto.registrarMovimento(ativo, portoDireto.preparacao().zonaDoPorto("P01"), "P01");
		portoFachada.registrarMovimento(ativo, portoFachada.preparacao().zonaDoPorto("P01"), "P01");
		CasoUsoPortoPartida porto = new CasoUsoPortoPartida(new CasoUsoComandosPartida(portoDireto));
		ResultadoJogo abriu = porto.abrirAcaoPorto(ativo, 1);
		ResultadoJogo abriuFachada = ServicoPartida.de(portoFachada).abrirAcaoPorto(ativo, 1);
		assertTrue(abriu.aplicado());
		assertEquals(abriuFachada.paraJson(), abriu.paraJson());

		Partida cartaDireta = partidaRevelada();
		Partida cartaFachada = partidaRevelada();
		CasoUsoCartaPartida cartas = new CasoUsoCartaPartida(new CasoUsoComandosPartida(cartaDireta));
		RegraJogoException direta = assertThrows(RegraJogoException.class,
				() -> cartas.usarCartaGloria(ativo, 1, "CARTA-INEXISTENTE"));
		RegraJogoException viaFachada = assertThrows(RegraJogoException.class,
				() -> ServicoPartida.de(cartaFachada).usarCartaGloria(ativo, 1, "CARTA-INEXISTENTE"));
		assertEquals(viaFachada.codigo(), direta.codigo());
		assertEquals(viaFachada.getMessage(), direta.getMessage());

		NullPointerException semJogador = assertThrows(NullPointerException.class,
				() -> cartas.usarCartaGloria((JogadorId) null, 1, CartaId.de("CARTA-01")));
		assertEquals("jogador é obrigatório", semJogador.getMessage());
	}
}
