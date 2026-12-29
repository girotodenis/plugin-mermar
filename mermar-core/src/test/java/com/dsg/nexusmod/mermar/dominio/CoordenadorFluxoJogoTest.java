package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.fluxo.AcaoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.CoordenadorFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.ContextoTelasFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EfeitoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EstadoFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EtapaFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.VisaoFluxo;

class CoordenadorFluxoJogoTest {

	private static VisaoFluxo.Builder base() {
		return VisaoFluxo.builder().jogadorId("J1").jogadorAtivo("J1").acoesRestantes(3);
	}

	private static ContextoTelasFluxo.Builder telas() {
		return ContextoTelasFluxo.builder();
	}

	private static VisaoFluxo comDecisao(VisaoFluxo.DecisaoFluxo decisao) {
		return base().decisaoPendente(decisao).build();
	}

	private static VisaoFluxo.DecisaoFluxo decisao(String id, String jogador, String... opcoes) {
		return new VisaoFluxo.DecisaoFluxo(id, jogador, "Descrição", List.of(opcoes), List.of());
	}

	private static VisaoFluxo comCombate(int numero, boolean encerrado, String papel,
			VisaoFluxo.DecisaoFluxo decisao) {
		return base()
				.emCombate(!encerrado)
				.combate(new VisaoFluxo.CombateFluxo(true, numero, encerrado, "J1", "J2", papel,
						encerrado ? "VITORIA" : "", ""))
				.decisaoPendente(decisao)
				.build();
	}

	@Test
	void resumoDeInicioDeTurnoAbreUmaVezEAguardaConfirmacaoOuLeitura() {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		VisaoFluxo visao = base().resumo(new VisaoFluxo.ResumoFluxo(true, "R1-J1-T1", false)).build();

		EstadoFluxoJogo primeiro = fluxo.avaliar(visao, telas().build());
		assertEquals(EtapaFluxo.TABULEIRO, primeiro.origem());
		assertEquals(EtapaFluxo.RESUMO_INICIO_TURNO, primeiro.etapa());
		assertEquals(AcaoFluxo.ABRIR, primeiro.acao());
		assertFalse(primeiro.encerrada());

		EstadoFluxoJogo aberto = fluxo.avaliar(visao, telas().resumoAberto(true).build());
		assertEquals(EtapaFluxo.RESUMO_INICIO_TURNO, aberto.etapa());
		assertEquals(AcaoFluxo.MANTER, aberto.acao());
		assertTrue(aberto.codigosBloqueio().contains("RESUMO_ABERTO"));

		fluxo.marcarResumoMostrado("R1-J1-T1");
		assertFalse(fluxo.deveApresentarResumo(visao));
		EstadoFluxoJogo depois = fluxo.avaliar(visao, telas().build());
		assertEquals(EtapaFluxo.TABULEIRO, depois.etapa());
		assertEquals(AcaoFluxo.MANTER, depois.acao());

		VisaoFluxo lido = base().resumo(new VisaoFluxo.ResumoFluxo(true, "R1-J1-T2", true)).build();
		assertFalse(fluxo.deveApresentarResumo(lido));
		EstadoFluxoJogo lidoEstado = fluxo.avaliar(lido, telas().build());
		assertEquals(EtapaFluxo.TABULEIRO, lidoEstado.etapa());
		assertTrue(lidoEstado.codigosBloqueio().contains("RESUMO_LIDO"));

		assertFalse(fluxo.deveApresentarResumo(base().jogadorAtivo("J2")
				.resumo(new VisaoFluxo.ResumoFluxo(true, "R2", false)).build()));
		assertTrue(fluxo.avaliar(base().jogadorAtivo("J2")
				.resumo(new VisaoFluxo.ResumoFluxo(true, "R2", false)).build(), telas().build())
				.codigosBloqueio().contains("TURNO_ALHEIO"));
	}

	@Test
	void resumoNaoAbreComDecisaoDoProprioJogadorOuTelaDedicadaAberta() {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		VisaoFluxo comDecisaoMinha = base()
				.resumo(new VisaoFluxo.ResumoFluxo(true, "R1", false))
				.decisaoPendente(decisao("D-1", "J1", "A", "B")).build();
		EstadoFluxoJogo decisao = fluxo.avaliar(comDecisaoMinha, telas().build());
		assertEquals(EtapaFluxo.TABULEIRO, decisao.etapa());
		assertTrue(decisao.codigosBloqueio().contains("DECISAO_PENDENTE"));
		assertFalse(fluxo.deveApresentarResumo(comDecisaoMinha));

		VisaoFluxo decisaoAlheia = base()
				.resumo(new VisaoFluxo.ResumoFluxo(true, "R2", false))
				.decisaoPendente(decisao("D-2", "J2", "A")).build();
		assertTrue(fluxo.deveApresentarResumo(decisaoAlheia),
				"decisão de outro jogador não bloqueia o resumo do jogador ativo");

		VisaoFluxo somenteResumo = base()
				.resumo(new VisaoFluxo.ResumoFluxo(true, "R3", false)).build();
		for (ContextoTelasFluxo contexto : List.of(
				telas().comercioAberto(true).build(),
				telas().relatorioAberto(true).build(),
				telas().recrutamentoAberto(true).build(),
				telas().resolucaoRumorAberta(true).build(),
				telas().resolucaoMissaoAberta(true).build(),
				telas().ataqueAberto(true).build())) {
			EstadoFluxoJogo resultado = new CoordenadorFluxoJogo().avaliar(somenteResumo, contexto);
			assertFalse(resultado.etapa() == EtapaFluxo.RESUMO_INICIO_TURNO,
					"tela dedicada deve impedir o resumo: " + contexto);
			assertTrue(resultado.codigosBloqueio().contains("TELA_DEDICADA_ABERTA")
					|| resultado.codigosBloqueio().contains("ATAQUE_MERCANTIL_ABERTO"));
		}
	}

	@Test
	void selecaoDeEventoDraftGloriaESucessaoTemPrioridadeEProduzemEfeitosDeFechamento() {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		VisaoFluxo selecao = base()
				.selecaoEvento(new VisaoFluxo.SelecaoEventoFluxo(true, true, "J1", List.of("EV-1", "EV-2")))
				.preparacao(new VisaoFluxo.PreparacaoFluxo(true, "LOTE_ESCOLHA", false, true, "D", List.of("CAP-1")))
				.build();
		EstadoFluxoJogo evento = fluxo.avaliar(selecao, telas().build());
		assertEquals(EtapaFluxo.SELECAO_EVENTO, evento.etapa());
		assertEquals(AcaoFluxo.ABRIR, evento.acao());
		assertTrue(evento.temOpcaoDisponivel("EV-1"));
		assertTrue(evento.temOpcaoDisponivel("EV-2"));

		EstadoFluxoJogo eventoAtualizado = fluxo.avaliar(selecao, telas().selecaoEventoAberta(true).build());
		assertEquals(AcaoFluxo.ATUALIZAR, eventoAtualizado.acao());

		VisaoFluxo eventoDeOutro = base()
				.selecaoEvento(new VisaoFluxo.SelecaoEventoFluxo(true, true, "J2", List.of("EV-1")))
				.build();
		EstadoFluxoJogo aguardando = fluxo.avaliar(eventoDeOutro, telas().selecaoEventoAberta(true).build());
		assertEquals(EtapaFluxo.TABULEIRO, aguardando.etapa());
		assertTrue(aguardando.contemEfeito(EfeitoFluxo.FECHAR_SELECAO_EVENTO));
		assertEquals(AcaoFluxo.FECHAR, aguardando.acao());
		assertFalse(aguardando.temOpcaoDisponivel("EV-1"));
		assertTrue(aguardando.opcoes().stream()
				.anyMatch(opcao -> "AGUARDANDO_RESPONSAVEL".equals(opcao.motivoIndisponivel())));

		VisaoFluxo draft = base()
				.preparacao(new VisaoFluxo.PreparacaoFluxo(true, "LOTE_ESCOLHA", false, true, "D", List.of("CAP-1")))
				.build();
		EstadoFluxoJogo draftAbrir = new CoordenadorFluxoJogo().avaliar(draft, telas().build());
		assertEquals(EtapaFluxo.DRAFT, draftAbrir.etapa());
		assertEquals(AcaoFluxo.ABRIR, draftAbrir.acao());
		assertTrue(draftAbrir.temOpcaoDisponivel("CAP-1"));

		EstadoFluxoJogo draftFechar = new CoordenadorFluxoJogo().avaliar(base().build(),
				telas().draftAberto(true).build());
		assertTrue(draftFechar.contemEfeito(EfeitoFluxo.FECHAR_DRAFT));
		assertEquals(EtapaFluxo.TABULEIRO, draftFechar.etapa());
		assertEquals(AcaoFluxo.FECHAR, draftFechar.acao());

		VisaoFluxo selecaoInicial = base()
				.preparacao(new VisaoFluxo.PreparacaoFluxo(true, "LOTE_ESCOLHA", false, false,
						Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO, List.of("CAP-1")))
				.build();
		EstadoFluxoJogo capitaes = new CoordenadorFluxoJogo().avaliar(selecaoInicial,
				telas().selecaoCapitaesAberta(true).build());
		assertEquals(EtapaFluxo.SELECAO_CAPITAES, capitaes.etapa());
		assertEquals(AcaoFluxo.ATUALIZAR, capitaes.acao());

		EstadoFluxoJogo sucessao = new CoordenadorFluxoJogo().avaliar(base()
				.sucessaoEscolhaPendente(true).build(), telas().build());
		assertEquals(EtapaFluxo.SELECAO_CAPITAES, sucessao.etapa());
		assertEquals(AcaoFluxo.ABRIR, sucessao.acao());

		EstadoFluxoJogo gloria = new CoordenadorFluxoJogo().avaliar(base().build(),
				telas().gloriaAberta(true).build());
		assertEquals(EtapaFluxo.RESOLUCAO_GLORIA, gloria.etapa());
		assertEquals(AcaoFluxo.ATUALIZAR_GLORIA, gloria.acao());
	}

	@Test
	void combateAbreSoParaParticipanteESupressaoRespeitaNumeroDecisaoEResultado() {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		VisaoFluxo emCombate = comCombate(7, false, "AGRESSOR", decisao("COMBATE_DECLARACAO_1", "J1", "ATIRAR"));
		EstadoFluxoJogo abrir = fluxo.avaliar(emCombate, telas().build());
		assertEquals(EtapaFluxo.COMBATE, abrir.etapa());
		assertEquals(AcaoFluxo.ABRIR, abrir.acao());
		assertTrue(abrir.temOpcaoDisponivel("ATIRAR"));
		assertTrue(abrir.codigosBloqueio().contains("COMBATE_EM_ANDAMENTO"));
		assertTrue(abrir.codigosBloqueio().contains("DECISAO_PENDENTE"));

		assertEquals(AcaoFluxo.ATUALIZAR, fluxo.avaliar(emCombate, telas().combateAberto(true).build()).acao());

		VisaoFluxo semPapel = base().emCombate(true)
				.combate(new VisaoFluxo.CombateFluxo(true, 7, false, "J1", "J2", "", "", ""))
				.build();
		assertEquals(EtapaFluxo.COMBATE, new CoordenadorFluxoJogo().avaliar(semPapel, telas().build()).etapa(),
				"papel ausente é inferido pelos ids do combate");
		VisaoFluxo deOutroJogador = base().jogadorId("J3").emCombate(true)
				.combate(new VisaoFluxo.CombateFluxo(true, 7, false, "J1", "J2", "", "", ""))
				.build();
		assertEquals(EtapaFluxo.TABULEIRO, new CoordenadorFluxoJogo().avaliar(deOutroJogador, telas().build()).etapa());
		VisaoFluxo soEspectador = base().emCombate(true)
				.combate(new VisaoFluxo.CombateFluxo(true, 7, false, "J1", "J2", "ESPECTADOR", "", ""))
				.build();
		assertEquals(EtapaFluxo.TABULEIRO, new CoordenadorFluxoJogo().avaliar(soEspectador, telas().build()).etapa());

		fluxo.ocultarCombate(7, "COMBATE_DECLARACAO_1", false, "");
		assertEquals(EtapaFluxo.TABULEIRO, fluxo.avaliar(emCombate, telas().build()).etapa());
		VisaoFluxo novaDecisao = comCombate(7, false, "AGRESSOR", decisao("COMBATE_DECLARACAO_2", "J1", "ATIRAR"));
		assertEquals(EtapaFluxo.COMBATE, fluxo.avaliar(novaDecisao, telas().build()).etapa());

		VisaoFluxo resultado = comCombate(7, true, "AGRESSOR", null);
		EstadoFluxoJogo resultadoAbrir = new CoordenadorFluxoJogo().avaliar(resultado, telas().build());
		assertEquals(EtapaFluxo.COMBATE, resultadoAbrir.etapa());
		String assinatura = CoordenadorFluxoJogo.assinaturaResultadoCombate(7, "J1", "J2", "VITORIA");
		CoordenadorFluxoJogo comResultadoOculto = new CoordenadorFluxoJogo();
		comResultadoOculto.ocultarCombate(7, "", true, assinatura);
		assertEquals(EtapaFluxo.TABULEIRO, comResultadoOculto.avaliar(resultado, telas().build()).etapa());
		VisaoFluxo outroDesfecho = base().emCombate(false)
				.combate(new VisaoFluxo.CombateFluxo(true, 7, true, "J1", "J2", "AGRESSOR", "DERROTA", ""))
				.build();
		assertEquals(EtapaFluxo.COMBATE, comResultadoOculto.avaliar(outroDesfecho, telas().build()).etapa());

		VisaoFluxo derrotaComSucessao = base().emCombate(false)
				.combate(new VisaoFluxo.CombateFluxo(true, 8, true, "J1", "J2", "AGRESSOR", "DERROTA", ""))
				.sucessaoEscolhaPendente(true)
				.build();
		CoordenadorFluxoJogo comMorte = new CoordenadorFluxoJogo();
		EstadoFluxoJogo mostrarDerrota = comMorte.avaliar(derrotaComSucessao, telas().build());
		assertEquals(EtapaFluxo.COMBATE, mostrarDerrota.etapa(),
				"o resultado da batalha deve aparecer antes da seleção de sucessão");
		assertEquals(AcaoFluxo.ABRIR, mostrarDerrota.acao());

		String assinaturaDerrota = CoordenadorFluxoJogo.assinaturaResultadoCombate(
				8, "J1", "J2", "DERROTA");
		comMorte.ocultarCombate(8, "", true, assinaturaDerrota);
		EstadoFluxoJogo escolherSucessor = comMorte.avaliar(derrotaComSucessao, telas().build());
		assertEquals(EtapaFluxo.SELECAO_CAPITAES, escolherSucessor.etapa(),
				"a seleção de capitão e navio só abre após confirmar o resultado");
		assertEquals(AcaoFluxo.ABRIR, escolherSucessor.acao());

		VisaoFluxo novoCombate = comCombate(8, false, "AGRESSOR", null);
		CoordenadorFluxoJogo novoNumero = new CoordenadorFluxoJogo();
		novoNumero.ocultarCombate(7, "COMBATE_1", false, "");
		assertEquals(EtapaFluxo.COMBATE, novoNumero.avaliar(novoCombate, telas().build()).etapa(),
				"novo número de combate reinicia a supressão");
	}

	@Test
	void ataqueMercanteConsideraSupressaoETelasDedicadas() {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		VisaoFluxo ataque = comDecisao(decisao("MERCANTE_1", "J1", "ATACAR", "IGNORAR"));
		EstadoFluxoJogo abrir = fluxo.avaliar(ataque, telas().build());
		assertEquals(EtapaFluxo.ATAQUE_MERCANTE, abrir.etapa());
		assertEquals(AcaoFluxo.ABRIR, abrir.acao());
		assertTrue(abrir.temOpcaoDisponivel("ATACAR"));
		assertTrue(abrir.temOpcaoDisponivel("IGNORAR"));

		EstadoFluxoJogo jaAberto = fluxo.avaliar(ataque, telas().ataqueAberto(true).build());
		assertEquals(EtapaFluxo.ATAQUE_MERCANTE, jaAberto.etapa());
		assertEquals(AcaoFluxo.MANTER, jaAberto.acao());

		EstadoFluxoJogo bloqueado = fluxo.avaliar(ataque, telas().comercioAberto(true).build());
		assertEquals(EtapaFluxo.TABULEIRO, bloqueado.etapa());
		assertTrue(bloqueado.codigosBloqueio().contains("TELA_DEDICADA_ABERTA"));

		fluxo.ocultarAtaqueMercante("MERCANTE_1");
		assertEquals(EtapaFluxo.TABULEIRO, fluxo.avaliar(ataque, telas().build()).etapa());
		assertEquals("MERCANTE_1", fluxo.decisaoMercanteIgnorada());

		fluxo.avaliar(base().build(), telas().build());
		assertEquals("", fluxo.decisaoMercanteIgnorada(),
				"sem decisão mercante a supressão é limpa para o próximo ataque");
		assertEquals(EtapaFluxo.ATAQUE_MERCANTE, fluxo.avaliar(ataque, telas().build()).etapa());

		VisaoFluxo outroAtaque = comDecisao(decisao("MERCANTE_2", "J1", "ATACAR"));
		fluxo.ocultarAtaqueMercante("MERCANTE_1");
		assertEquals(EtapaFluxo.ATAQUE_MERCANTE, fluxo.avaliar(outroAtaque, telas().build()).etapa());
	}

	@Test
	void opcoesIndisponiveisBloqueiosEEncerramentoSaoNeutros() {
		VisaoFluxo decisaoAlheia = base().jogadorAtivo("J2").acoesRestantes(0)
				.aguardandoJogador("J2").aguardandoDecisaoDe("J2")
				.decisaoPendente(decisao("D-9", "J2", "A", "B")).build();
		EstadoFluxoJogo estado = new CoordenadorFluxoJogo().avaliar(decisaoAlheia,
				telas().comercioAberto(true).resumoAberto(true).build());
		assertFalse(estado.temOpcaoDisponivel("A"));
		assertFalse(estado.temOpcaoDisponivel("B"));
		assertTrue(estado.opcoes().stream()
				.allMatch(opcao -> "NAO_E_MINHA_DECISAO".equals(opcao.motivoIndisponivel())));
		assertTrue(estado.codigosBloqueio().containsAll(List.of("AGUARDANDO_DECISAO_DE",
				"AGUARDANDO_JOGADOR", "AGUARDANDO_DECISAO", "TURNO_ALHEIO", "SEM_ACOES",
				"RESUMO_ABERTO", "TELA_DEDICADA_ABERTA")));

		VisaoFluxo encerrada = base().estado("ENCERRADA")
				.decisaoPendente(decisao("D-10", "J1", "A")).build();
		EstadoFluxoJogo fim = new CoordenadorFluxoJogo().avaliar(encerrada, telas().build());
		assertEquals(EtapaFluxo.ENCERRADA, fim.etapa());
		assertTrue(fim.encerrada());
		assertTrue(fim.contemEfeito(EfeitoFluxo.MARCAR_ENCERRADA));
		assertTrue(fim.codigosBloqueio().contains("PARTIDA_ENCERRADA"));
		assertFalse(fim.temOpcaoDisponivel("A"));
		assertTrue(fim.opcoes().stream()
				.anyMatch(opcao -> "PARTIDA_ENCERRADA".equals(opcao.motivoIndisponivel())));
	}
}
