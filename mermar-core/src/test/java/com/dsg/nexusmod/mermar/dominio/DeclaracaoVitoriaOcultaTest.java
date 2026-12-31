package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Cobre a declaração de vitória com glórias públicas + pontos ocultos do ouro
 * enterrado: elegibilidade, recusa fora da vez, continuidade até o fim da
 * rodada, detalhamento estruturado do vencedor e privacidade da visão pública.
 */
class DeclaracaoVitoriaOcultaTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson declarar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_DECLARAR_VITORIA).build();
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static Partida partidaRevelada() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.visaoPublicaPara("J1");
		return partida;
	}

	private static boolean flagPrivada(Partida partida, String jogador) {
		ObjetoJson recursos = partida.visaoPrivadaPara(jogador).paraJson().getObject("recursos")
				.orElseThrow();
		return recursos.getBoolean("podeDeclararVitoria").orElseThrow();
	}

	private static Partida.ResultadoPartida resultadoDe(Partida partida) {
		return partida.resultadoFinal().orElseThrow();
	}

	private static void conferirElegibilidade(int gloriaPublica, int ouroEnterrado, boolean esperado) {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", gloriaPublica);
		if (ouroEnterrado > 0) {
			partida.anunciarEnterroOuro("J1", ouroEnterrado);
		}
		assertEquals(esperado, partida.podeDeclararVitoria("J1"),
				"glória " + gloriaPublica + " + ouro " + ouroEnterrado);
		assertEquals(esperado, flagPrivada(partida, "J1"),
				"flag privada para glória " + gloriaPublica + " + ouro " + ouroEnterrado);
	}

	@Test
	void elegibilidadeSomaGloriaPublicaEPontosSecretosComTetoEMetaConfiguravel() {
		conferirElegibilidade(5, 50, true);
		conferirElegibilidade(6, 40, true);
		conferirElegibilidade(8, 20, true);
		conferirElegibilidade(9, 9, false);
		conferirElegibilidade(10, 0, true);
		conferirElegibilidade(5, 100, true);
		conferirElegibilidade(4, 100, false);
		conferirElegibilidade(5, 49, false);

		Partida quase = partidaRevelada();
		quase.tabuleiro().adicionarGloria("J1", 5);
		quase.anunciarEnterroOuro("J1", 49);
		assertFalse(quase.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(quase, "J1"));
		quase.anunciarEnterroOuro("J1", 1);
		assertTrue(quase.podeDeclararVitoria("J1"));
		assertTrue(flagPrivada(quase, "J1"));

		Partida meta = partidaRevelada();
		meta.tabuleiro().adicionarGloria("J1", 10);
		meta.anunciarEnterroOuro("J1", 10);
		assertTrue(meta.podeDeclararVitoria("J1"));
		meta.definirMetaVitoria(12);
		assertEquals(11, meta.pontuacaoTotal("J1"));
		assertFalse(meta.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(meta, "J1"));
		meta.anunciarEnterroOuro("J1", 10);
		assertEquals(12, meta.pontuacaoTotal("J1"));
		assertTrue(meta.podeDeclararVitoria("J1"));
		assertTrue(flagPrivada(meta, "J1"));

		Partida metaDoze = partidaRevelada();
		metaDoze.definirMetaVitoria(12);
		metaDoze.tabuleiro().adicionarGloria("J1", 10);
		metaDoze.anunciarEnterroOuro("J1", 20);
		assertTrue(metaDoze.podeDeclararVitoria("J1"));
		assertTrue(flagPrivada(metaDoze, "J1"));
	}

	@Test
	void recusaForaDaVezViaComandoEDiretoSemAlterarEstado() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J2", 8);
		partida.anunciarEnterroOuro("J2", 20);
		long versaoAntes = partida.acessoVisao().versao();
		int acoesAntes = partida.acoesRestantes();
		int eventosAntes = partida.acessoVisao().eventos().size();
		assertEquals("J1", partida.jogadorAtivo());
		assertFalse(partida.podeDeclararVitoria("J2"));
		assertFalse(partida.acessoVisao().podeDeclararVitoria("J2"));
		assertFalse(flagPrivada(partida, "J2"));
		assertFalse(partida.podeDeclararVitoria("J1"), "J1 ainda não tem pontos");

		RegraJogoException comando = recusar(partida, "J2", declarar());
		assertEquals(RegraJogoException.FORA_DO_TURNO, comando.codigo());
		assertEquals("Só pode declarar vitória na sua vez", comando.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(acoesAntes, partida.acoesRestantes());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());

		RegraJogoException direto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J2"));
		assertEquals(RegraJogoException.FORA_DO_TURNO, direto.codigo());
		assertEquals("Só pode declarar vitória na sua vez", direto.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(acoesAntes, partida.acoesRestantes());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
	}

	@Test
	void recusaComDecisaoPendenteNaVezDoJogador() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 10);
		partida.definirDecisaoPendente("DEC-DECLARACAO-1", "J1", "Escolha pendente", List.of("A", "B"));
		long versaoAntes = partida.acessoVisao().versao();
		int eventosAntes = partida.acessoVisao().eventos().size();
		assertFalse(partida.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(partida, "J1"));

		RegraJogoException comando = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, comando.codigo());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());

		RegraJogoException direto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, direto.codigo());
		assertTrue(direto.getMessage().contains("decisão pendente"));
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals(3, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
	}

	@Test
	void recusaPreparacaoNaoRevelada() {
		Preparacao preparacao = new Preparacao(FixtureFase12.catalogo(5), List.of("J1", "J2"),
				new FixtureFase12.AleatoriedadeNeutra());
		Partida partida = new Partida("M-OCULTA-PREP", List.of("J1", "J2"), preparacao, dadoSucesso());
		long versaoAntes = partida.acessoVisao().versao();
		int eventosAntes = partida.acessoVisao().eventos().size();
		assertFalse(partida.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(partida, "J1"));

		RegraJogoException comando = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, comando.codigo());
		assertEquals("Declaração de vitória exige preparação revelada", comando.getMessage());
		RegraJogoException direto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, direto.codigo());
		assertEquals("Declaração de vitória exige preparação revelada", direto.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
		assertFalse(partida.acessoVisao().preparacaoRevelada());
	}

	@Test
	void podeDeclararVitoriaEhSomenteLeituraENaoSincronizaPartida() {
		// Preparação revelada, mas rodada ainda não sincronizada: não há turno
		// corrente e a consulta não pode iniciar rodada/turno nem alterar versão.
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J1", 10);
		long versaoAntes = partida.acessoVisao().versao();
		int eventosAntes = partida.acessoVisao().eventos().size();
		assertFalse(partida.podeDeclararVitoria("J1"), "não há turno ativo ainda");
		assertFalse(partida.acessoVisao().podeDeclararVitoria("J1"));
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
		assertEquals(0, partida.acessoVisao().rodadaNumero());
		assertEquals("", partida.acessoVisao().jogadorAtivo());
		assertEquals(0, partida.acessoVisao().acoesRestantes());

		RegraJogoException recusa = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.FORA_DO_TURNO, recusa.codigo());
		assertEquals("Só pode declarar vitória na sua vez", recusa.getMessage());
		assertEquals(versaoAntes, partida.acessoVisao().versao(),
				"recusa não pode sincronizar nem incrementar versão");
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
		assertEquals(0, partida.acessoVisao().rodadaNumero(), "recusa não pode iniciar rodada");
		assertEquals("", partida.acessoVisao().jogadorAtivo(), "recusa não pode iniciar turno");
		assertEquals(0, partida.acessoVisao().acoesRestantes());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertTrue(partida.acessoVisao().registrosOuroEnterrado().isEmpty());
	}

	@Test
	void recusaJaDeclarouAbaixoDaMetaEPartidaEncerrada() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 10);
		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertFalse(partida.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(partida, "J1"));

		RegraJogoException comando = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, comando.codigo());
		assertTrue(comando.getMessage().contains("já declarou vitória"));
		RegraJogoException direto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, direto.codigo());
		assertEquals(comando.getMessage(), direto.getMessage());
		assertEquals(1, partida.declaracoesVitoria().size());

		Partida abaixo = partidaRevelada();
		abaixo.tabuleiro().adicionarGloria("J1", 9);
		abaixo.anunciarEnterroOuro("J1", 9);
		assertFalse(abaixo.podeDeclararVitoria("J1"));
		RegraJogoException abaixoMeta = recusar(abaixo, "J1", declarar());
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, abaixoMeta.codigo());
		assertTrue(abaixoMeta.getMessage().contains("ainda não atingiu a meta 10"));
		RegraJogoException abaixoDireto = assertThrows(RegraJogoException.class,
				() -> abaixo.declararVitoria("J1"));
		assertEquals(RegraJogoException.DECLARACAO_INVALIDA, abaixoDireto.codigo());
		assertTrue(abaixoDireto.getMessage().contains("ainda não atingiu a meta 10"));
		assertTrue(abaixo.declaracoesVitoria().isEmpty());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());
		assertFalse(partida.podeDeclararVitoria("J1"));
		RegraJogoException encerradaComando = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, encerradaComando.codigo());
		RegraJogoException encerradaDireto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, encerradaDireto.codigo());
	}

	@Test
	void declaracaoAceitaNaVezComZeroAcoesNaoConsomeAcaoNemEncerraTurno() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 10);
		partida.acessoEfeitos().reduzirAcoesNoTurno("J1", 3);
		assertEquals(0, partida.acoesRestantes());
		assertTrue(partida.podeDeclararVitoria("J1"));
		assertTrue(flagPrivada(partida, "J1"));

		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertEquals(1, partida.declaracoesVitoria().size());
		assertEquals(1, partida.declaracoesVitoria().get(0).rodada());
		assertEquals(0, partida.acoesRestantes(), "declaração não consome ação");
		assertEquals("J1", partida.jogadorAtivo(), "declaração não encerra o turno");
		assertTrue(partida.turnoAtual().jogadorId().equals("J1"));
		assertFalse(partida.encerrada(), "partida só encerra no fim da rodada");
		assertFalse(partida.podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(partida, "J1"));

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());
	}

	@Test
	void j1DeclaraEPassaEsperaJ2PassarParaEncerrar() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.anunciarEnterroOuro("J1", 20);
		partida.tabuleiro().adicionarGloria("J2", 7);
		partida.anunciarEnterroOuro("J2", 50);
		assertTrue(partida.podeDeclararVitoria("J1"));
		assertFalse(partida.podeDeclararVitoria("J2"), "J2 está fora da vez");

		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());

		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA, resultado.condicaoEncerramento());
		assertEquals("GLORIA_PUBLICA", resultado.desempate());
		assertEquals(List.of("J1"), resultado.vencedores());
		assertEquals(List.of("J1"), resultado.declarantes());
		assertEquals(1, resultado.detalhesVencedores().size());
		assertEquals("J1", resultado.detalhesVencedores().get(0).jogadorId());
		assertEquals(1, resultado.detalhesVencedores().get(0).rodadaDeclaracao());
		assertEquals(2, resultado.pontuacoes().size());
	}

	@Test
	void j2TambemDeclaraEntraNoDesempatePorGloriaEDepoisVencedoresConjuntos() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.anunciarEnterroOuro("J1", 20);
		partida.tabuleiro().adicionarGloria("J2", 7);
		partida.anunciarEnterroOuro("J2", 50);

		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(partida.podeDeclararVitoria("J2"));
		assertTrue(flagPrivada(partida, "J2"));
		assertTrue(enviar(partida, "J2", declarar()).aplicado());
		assertEquals(2, partida.declaracoesVitoria().size());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());

		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals("GLORIA_PUBLICA", resultado.desempate());
		assertEquals(List.of("J1"), resultado.vencedores());
		assertEquals(List.of("J1", "J2"), resultado.declarantes());
		assertEquals(1, resultado.detalhesVencedores().size(), "apenas o vencedor é detalhado");
		assertEquals("J1", resultado.detalhesVencedores().get(0).jogadorId());
		assertEquals(10, resultado.detalhesVencedores().get(0).pontuacao().pontosTotais());
		assertEquals(2, resultado.pontuacoes().size(), "pontuacoes mantém todos os jogadores");

		Partida conjunta = partidaRevelada();
		conjunta.tabuleiro().adicionarGloria("J1", 8);
		conjunta.anunciarEnterroOuro("J1", 20);
		conjunta.tabuleiro().adicionarGloria("J2", 8);
		conjunta.anunciarEnterroOuro("J2", 20);
		assertTrue(enviar(conjunta, "J1", declarar()).aplicado());
		assertTrue(enviar(conjunta, "J1", passar()).aplicado());
		assertTrue(enviar(conjunta, "J2", declarar()).aplicado());
		assertTrue(enviar(conjunta, "J2", passar()).aplicado());
		assertTrue(conjunta.encerrada());
		Partida.ResultadoPartida resultadoConjunto = resultadoDe(conjunta);
		assertEquals("VENCEDORES_CONJUNTOS", resultadoConjunto.desempate());
		assertEquals(List.of("J1", "J2"), resultadoConjunto.vencedores());
		assertEquals(2, resultadoConjunto.detalhesVencedores().size());
		assertEquals(List.of("J1", "J2"), resultadoConjunto.detalhesVencedores().stream()
				.map(Partida.DetalheVencedor::jogadorId).toList());
	}

	@Test
	void resultadoFinalDetalhaApenasVencedoresComGloriasRodadasEOuroConsolidado() {
		Partida partida = partidaRevelada();
		// Rodada 1: duas glórias e um enterro de 20.
		assertTrue(partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO));
		assertTrue(partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO));
		partida.anunciarEnterroOuro("J1", 20);
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals(2, partida.acessoVisao().rodadaNumero());
		assertEquals("J1", partida.jogadorAtivo());

		// Rodada 2: mais uma glória, glória direta para atingir 8, enterro de 32 e gasto de 2.
		assertTrue(partida.concederGloriaPublica("J1", MotivoGloria.SAQUE_MERCANTE));
		partida.tabuleiro().adicionarGloria("J1", 5);
		partida.anunciarEnterroOuro("J1", 32);
		OuroEnterrado.Gasto gasto = partida.gastarOuroNoPortoOrigem("J1", 2, true);
		assertEquals(2, gasto.usadoEnterrado());
		assertEquals(50, partida.ouroEnterrado("J1"));
		partida.tabuleiro().adicionarGloria("J2", 7);
		partida.anunciarEnterroOuro("J2", 50);

		List<Partida.RegistroOuroEnterrado> movimentosJ1 = partida.registrosOuroEnterradoDe("J1");
		assertEquals(3, movimentosJ1.size());
		assertEquals(List.of(1, 2, 2), movimentosJ1.stream()
				.map(Partida.RegistroOuroEnterrado::rodada).toList());
		assertEquals(List.of("ENTERRO", "ENTERRO", "GASTO"), movimentosJ1.stream()
				.map(Partida.RegistroOuroEnterrado::tipo).toList());
		assertEquals(List.of(20, 32, -2), movimentosJ1.stream()
				.map(Partida.RegistroOuroEnterrado::quantidade).toList());
		assertEquals(List.of(20, 52, 50), movimentosJ1.stream()
				.map(Partida.RegistroOuroEnterrado::totalAcumulado).toList());
		assertEquals(4, partida.registrosOuroEnterrado().size());
		assertEquals(4, partida.acessoVisao().registrosOuroEnterrado().size());
		assertEquals(1, partida.acessoVisao().registrosOuroEnterradoDe("J2").size());

		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(partida.podeDeclararVitoria("J2"));
		Partida.DeclaracaoRegistrada declaracaoJ2 = partida.declararVitoria("J2");
		assertEquals(2, declaracaoJ2.rodada());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());

		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA, resultado.condicaoEncerramento());
		assertEquals("GLORIA_PUBLICA", resultado.desempate());
		assertEquals(List.of("J1"), resultado.vencedores());
		assertEquals(List.of("J1", "J2"), resultado.declarantes());
		assertEquals(2, resultado.pontuacoes().size());

		List<Partida.DetalheVencedor> detalhes = resultado.detalhesVencedores();
		assertEquals(1, detalhes.size());
		Partida.DetalheVencedor vencedor = detalhes.get(0);
		assertEquals("J1", vencedor.jogadorId());
		assertEquals(2, vencedor.rodadaDeclaracao());
		assertEquals(3, vencedor.glorias().size());
		assertEquals(List.of(1, 1, 2), vencedor.glorias().stream()
				.map(Partida.RegistroGloria::rodada).toList());
		assertEquals(List.of(MotivoGloria.COMBATE_VENCIDO, MotivoGloria.COMBATE_VENCIDO,
				MotivoGloria.SAQUE_MERCANTE), vencedor.glorias().stream()
						.map(Partida.RegistroGloria::motivo).toList());
		assertEquals(List.of(1, 2, 3), vencedor.glorias().stream()
				.map(Partida.RegistroGloria::gloriaPublica).toList());
		assertEquals(2, vencedor.ouroEnterrado().size());
		assertEquals(1, vencedor.ouroEnterrado().get(0).rodada());
		assertEquals(20, vencedor.ouroEnterrado().get(0).delta());
		assertEquals(20, vencedor.ouroEnterrado().get(0).totalAcumulado());
		assertEquals(2, vencedor.ouroEnterrado().get(1).rodada());
		assertEquals(30, vencedor.ouroEnterrado().get(1).delta());
		assertEquals(50, vencedor.ouroEnterrado().get(1).totalAcumulado());
		assertEquals(8, vencedor.pontuacao().gloriaPublica());
		assertEquals(50, vencedor.pontuacao().ouroEnterrado());
		assertEquals(5, vencedor.pontuacao().pontosSecretos());
		assertEquals(13, vencedor.pontuacao().pontosTotais());
		int somaDeltas = vencedor.ouroEnterrado().stream()
				.mapToInt(Partida.RegistroOuroEnterradoConsolidado::delta).sum();
		assertEquals(50, somaDeltas);
		assertEquals(somaDeltas, vencedor.ouroEnterrado().get(vencedor.ouroEnterrado().size() - 1)
				.totalAcumulado());
		assertEquals(vencedor.pontuacao().ouroEnterrado(), somaDeltas,
				"soma dos deltas reconcilia com o ouro enterrado final");
		assertEquals(partida.ouroEnterrado("J1"), somaDeltas);

		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson resultadoJson = publica.getObject("resultado").orElseThrow();
		List<ValorJson> detalhesJson = resultadoJson.getArray("detalhesVencedores").orElseThrow()
				.values();
		assertEquals(1, detalhesJson.size());
		ObjetoJson detalheJson = (ObjetoJson) detalhesJson.get(0);
		assertEquals("J1", detalheJson.getString("jogador").orElse(""));
		assertEquals(2, detalheJson.getNumber("rodadaDeclaracao").orElseThrow().intValue());
		assertEquals(3, detalheJson.getArray("glorias").orElseThrow().values().size());
		assertEquals(1, ((ObjetoJson) detalheJson.getArray("glorias").orElseThrow().values().get(0))
				.getNumber("rodada").orElseThrow().intValue());
		List<ValorJson> ouroJson = detalheJson.getArray("ouroEnterradoPorRodada").orElseThrow()
				.values();
		assertEquals(2, ouroJson.size());
		ObjetoJson ouroRodada2 = (ObjetoJson) ouroJson.get(1);
		assertEquals(2, ouroRodada2.getNumber("rodada").orElseThrow().intValue());
		assertEquals(30, ouroRodada2.getNumber("delta").orElseThrow().intValue());
		assertEquals(50, ouroRodada2.getNumber("totalAcumulado").orElseThrow().intValue());
		assertEquals(13, detalheJson.getObject("pontuacao").orElseThrow()
				.getNumber("pontosTotais").orElseThrow().intValue());
		assertEquals(2, resultadoJson.getArray("pontuacoes").orElseThrow().values().size());
		assertFalse(publica.toString().contains("podeDeclararVitoria"));

		List<ValorJson> gloriaCausas = publica.getArray("gloriaCausas").orElseThrow().values();
		assertTrue(gloriaCausas.size() >= 3);
		assertEquals(1, ((ObjetoJson) gloriaCausas.get(0)).getNumber("rodada").orElseThrow().intValue());
		assertEquals(2, ((ObjetoJson) gloriaCausas.get(2)).getNumber("rodada").orElseThrow().intValue());
	}

	@Test
	void encerramentoImediatoComVencedorTambemDetalha() {
		Preparacao preparacao = FixtureFase12.preparacaoRevelada(5);
		while (preparacao.comprarCarta(TipoCarta.EVENTO).isPresent()) {
			// esgota o baralho de eventos para forçar o encerramento imediato
		}
		Partida partida = new Partida("M-OCULTA-IMEDIATO", List.of("J1", "J2"), preparacao, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.anunciarEnterroOuro("J1", 50);
		partida.tabuleiro().adicionarGloria("J2", 10);
		partida.anunciarEnterroOuro("J2", 20);
		partida.visaoPublicaPara("J1");
		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_EVENTO, partida.motivoEncerramento());

		Partida.ResultadoPartida resultado = resultadoDe(partida);
		assertEquals("SEM_CARTA_EVENTO", resultado.condicaoEncerramento());
		assertEquals(List.of("J1"), resultado.vencedores());
		assertEquals(1, resultado.detalhesVencedores().size());
		Partida.DetalheVencedor vencedor = resultado.detalhesVencedores().get(0);
		assertEquals("J1", vencedor.jogadorId());
		assertEquals(0, vencedor.rodadaDeclaracao(), "não declarou vitória");
		assertTrue(vencedor.glorias().isEmpty());
		assertEquals(1, vencedor.ouroEnterrado().size());
		assertEquals(50, vencedor.ouroEnterrado().get(0).delta());
		assertEquals(50, vencedor.ouroEnterrado().get(0).totalAcumulado());
		assertEquals(13, vencedor.pontuacao().pontosTotais());
		int somaDeltas = vencedor.ouroEnterrado().stream()
				.mapToInt(Partida.RegistroOuroEnterradoConsolidado::delta).sum();
		assertEquals(50, somaDeltas);
		assertEquals(somaDeltas, vencedor.ouroEnterrado().get(0).totalAcumulado());
		assertEquals(vencedor.pontuacao().ouroEnterrado(), somaDeltas);
		assertEquals(2, resultado.pontuacoes().size());
		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson detalheJson = (ObjetoJson) publica.getObject("resultado").orElseThrow()
				.getArray("detalhesVencedores").orElseThrow().values().get(0);
		assertEquals(1, detalheJson.getArray("ouroEnterradoPorRodada").orElseThrow().values().size());
	}

	@Test
	void privacidadeDaVisaoPublicaEPontosSecretosApenasNoFim() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 9);
		partida.anunciarEnterroOuro("J1", 50); // 9 + 5 = 14, elegível (5 usando 50 enterrados)
		// mesmo total com 40 enterrados: 8 + 4 = 12; usamos 9 públicos + 50 enterrados (14)
		// para garantir que o valor enterrado não vaze antes do fim.

		ObjetoJson publicaJ2 = partida.visaoPublicaPara("J2").paraJson();
		assertEquals("EM_ANDAMENTO", publicaJ2.getString("estado").orElse(""));
		assertTrue(publicaJ2.getObject("resultado").isEmpty());
		assertFalse(publicaJ2.toString().contains("podeDeclararVitoria"));
		assertFalse(publicaJ2.toString().contains("pontosSecretos"));
		assertFalse(publicaJ2.toString().contains("ouroEnterrado"));
		assertTrue(publicaJ2.getObject("declaracaoVitoria").isEmpty());
		assertTrue(publicaJ2.getArray("declaracoesVitoria").isEmpty());

		ObjetoJson recursosJ1 = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow();
		assertTrue(recursosJ1.getBoolean("podeDeclararVitoria").orElseThrow());
		assertEquals(50, recursosJ1.getNumber("ouroEnterrado").orElseThrow().intValue());
		assertEquals(5, recursosJ1.getNumber("pontosSecretos").orElseThrow().intValue());
		assertEquals(14, recursosJ1.getNumber("pontuacaoTotal").orElseThrow().intValue());

		ObjetoJson recursosJ2 = partida.visaoPrivadaPara("J2").paraJson().getObject("recursos")
				.orElseThrow();
		assertTrue(recursosJ2.getBoolean("podeDeclararVitoria").isPresent(),
				"visão privada de J2 traz a própria flag");
		assertFalse(recursosJ2.getBoolean("podeDeclararVitoria").orElseThrow());
		assertEquals(0, recursosJ2.getNumber("ouroEnterrado").orElseThrow().intValue());
		assertEquals(0, recursosJ2.getNumber("pontosSecretos").orElseThrow().intValue());
		assertEquals(0, recursosJ2.getNumber("pontuacaoTotal").orElseThrow().intValue());
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("\"ouroEnterrado\":50"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("\"pontuacaoTotal\":14"));

		assertTrue(enviar(partida, "J1", declarar()).aplicado());
		ObjetoJson publicaAposDeclarar = partida.visaoPublicaPara("J2").paraJson();
		assertFalse(publicaAposDeclarar.toString().contains("podeDeclararVitoria"));
		ObjetoJson declaracao = publicaAposDeclarar.getObject("declaracaoVitoria").orElseThrow();
		assertEquals("J1", declaracao.getString("jogador").orElse(""));
		assertEquals(50, declaracao.getNumber("ouroEnterrado").orElseThrow().intValue());
		assertEquals(5, declaracao.getNumber("pontosSecretos").orElseThrow().intValue());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		ObjetoJson publicaVezJ2 = partida.visaoPublicaPara("J2").paraJson();
		assertFalse(publicaVezJ2.toString().contains("podeDeclararVitoria"));
		assertFalse(flagPrivada(partida, "J2"));
		assertFalse(flagPrivada(partida, "J1"));

		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertTrue(partida.encerrada());
		ObjetoJson publicaFinal = partida.visaoPublicaPara("J2").paraJson();
		assertFalse(publicaFinal.toString().contains("podeDeclararVitoria"));
		ObjetoJson resultadoJson = publicaFinal.getObject("resultado").orElseThrow();
		assertTrue(resultadoJson.getArray("detalhesVencedores").isPresent());
		assertEquals(1, resultadoJson.getArray("detalhesVencedores").orElseThrow().values().size());
		assertEquals("J1", ((ObjetoJson) resultadoJson.getArray("detalhesVencedores").orElseThrow()
				.values().get(0)).getString("jogador").orElse(""));
		ObjetoJson pontoVencedor = resultadoJson.getArray("pontuacoes").orElseThrow().values().stream()
				.filter(ObjetoJson.class::isInstance).map(ObjetoJson.class::cast)
				.filter(p -> "J1".equals(p.getString("jogador").orElse(""))).findFirst().orElseThrow();
		assertEquals(5, pontoVencedor.getNumber("pontosSecretos").orElseThrow().intValue());
	}

	@Test
	void registraDepositoERetiradaNasCavernasCosteiras() {
		Partida partida = partidaRevelada();
		Carta cartaCavernas = CatalogoXml.carregar().cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> EfeitoCarta.CAVERNAS_COSTEIRAS
						.equals(carta.detalhes().efeito().codigo()))
				.findFirst().orElseThrow();
		partida.acessoEfeitos().adicionarRumorVisivel("J1", new Rumor(cartaCavernas));
		partida.registrarMovimento("J1", Partida.ZONA_CARTAGENA, "");
		partida.acessoEfeitos().definirOuro("J1", 20);

		ObjetoJson deposito = ObjetoJson.builder()
				.put("acao", Partida.ACAO_ENTERRAR_OURO)
				.put("operacao", Partida.OPCAO_CAVERNAS_DEPOSITAR)
				.put("quantidade", BigDecimal.valueOf(12))
				.build();
		assertTrue(enviar(partida, "J1", deposito).aplicado());
		assertEquals(12, partida.ouroEnterrado("J1"));
		List<Partida.RegistroOuroEnterrado> aposDeposito = partida.registrosOuroEnterradoDe("J1");
		assertEquals(1, aposDeposito.size());
		assertEquals("DEPOSITO", aposDeposito.get(0).tipo());
		assertEquals(12, aposDeposito.get(0).quantidade());
		assertEquals(12, aposDeposito.get(0).totalAcumulado());
		assertEquals(1, aposDeposito.get(0).rodada());

		ObjetoJson retirada = ObjetoJson.builder()
				.put("acao", Partida.ACAO_ENTERRAR_OURO)
				.put("operacao", Partida.OPCAO_CAVERNAS_RECUPERAR)
				.put("quantidade", BigDecimal.valueOf(5))
				.build();
		assertTrue(enviar(partida, "J1", retirada).aplicado());
		assertEquals(7, partida.ouroEnterrado("J1"));
		List<Partida.RegistroOuroEnterrado> movimentos = partida.registrosOuroEnterradoDe("J1");
		assertEquals(2, movimentos.size());
		assertEquals("RETIRADA", movimentos.get(1).tipo());
		assertEquals(-5, movimentos.get(1).quantidade());
		assertEquals(7, movimentos.get(1).totalAcumulado());
		assertEquals(1, movimentos.get(1).rodada());
	}

	@Test
	void registraEnterroPorComandoEDireto() {
		Partida partida = partidaRevelada();
		partida.acessoEfeitos().definirOuro("J1", 40);
		ObjetoJson enterroPorto = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(10))
				.build();
		assertTrue(enviar(partida, "J1", enterroPorto).aplicado());
		assertEquals(10, partida.ouroEnterrado("J1"));
		assertEquals(1, partida.enterrarOuro("J1", 5));
		assertEquals(15, partida.ouroEnterrado("J1"));
		List<Partida.RegistroOuroEnterrado> movimentos = partida.registrosOuroEnterradoDe("J1");
		assertEquals(List.of("ENTERRO", "ENTERRO"), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::tipo).toList());
		assertEquals(List.of(10, 5), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::quantidade).toList());
		assertEquals(List.of(10, 15), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::totalAcumulado).toList());
		assertEquals(List.of(1, 1), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::rodada).toList());
	}

	@Test
	void registraGastoDeOuroEnterradoEmAtividadeDePorto() {
		Partida partida = partidaRevelada();
		partida.acessoEfeitos().definirOuro("J1", 0);
		partida.anunciarEnterroOuro("J1", 20);
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.build()).aplicado());
		assertEquals(18, partida.ouroEnterrado("J1"));
		List<Partida.RegistroOuroEnterrado> movimentos = partida.registrosOuroEnterradoDe("J1");
		assertEquals(List.of("ENTERRO", "GASTO"), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::tipo).toList());
		assertEquals(List.of(20, -2), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::quantidade).toList());
		assertEquals(List.of(20, 18), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::totalAcumulado).toList());
	}

	@Test
	void registraSucessaoNoOuroEnterrado() {
		Partida partida = partidaRevelada();
		partida.anunciarEnterroOuro("J1", 5);
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_APOSENTAR)
				.build()).aplicado());
		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertFalse(partida.encerrada());
		assertEquals(2, partida.rodada());
		assertEquals(0, partida.ouroEnterrado("J1"));
		List<Partida.RegistroOuroEnterrado> movimentos = partida.registrosOuroEnterradoDe("J1");
		assertEquals(List.of("ENTERRO", "SUCESSAO"), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::tipo).toList());
		assertEquals(List.of(5, -5), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::quantidade).toList());
		assertEquals(List.of(5, 0), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::totalAcumulado).toList());
		assertEquals(List.of(1, 2), movimentos.stream()
				.map(Partida.RegistroOuroEnterrado::rodada).toList());
	}

	@Test
	void comandoDeclararAntesDeSincronizarNaoAlteraEstado() {
		// Regressão: preparação revelada, mas rodada ainda não sincronizada.
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J2", 10);
		partida.tabuleiro().adicionarGloria("J1", 10);
		long versaoAntes = partida.acessoVisao().versao();
		int eventosAntes = partida.acessoVisao().eventos().size();
		assertEquals(0, partida.acessoVisao().rodadaNumero());
		assertEquals("", partida.acessoVisao().jogadorAtivo());
		assertEquals(0, partida.acessoVisao().acoesRestantes());

		RegraJogoException j2 = recusar(partida, "J2", declarar());
		assertEquals(RegraJogoException.FORA_DO_TURNO, j2.codigo());
		assertEquals("Só pode declarar vitória na sua vez", j2.getMessage());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
		assertEquals(0, partida.acessoVisao().rodadaNumero());
		assertEquals("", partida.acessoVisao().jogadorAtivo());
		assertEquals(0, partida.acessoVisao().acoesRestantes());
		assertTrue(partida.declaracoesVitoria().isEmpty());

		RegraJogoException j1 = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.FORA_DO_TURNO, j1.codigo());
		assertEquals("Só pode declarar vitória na sua vez", j1.getMessage());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());
		assertEquals(0, partida.acessoVisao().rodadaNumero());
		assertEquals("", partida.acessoVisao().jogadorAtivo());
		assertEquals(0, partida.acessoVisao().acoesRestantes());
		assertTrue(partida.declaracoesVitoria().isEmpty());

		// Nenhuma rejeição sincronizou a partida: ao sincronizar depois, o estado
		// nasce limpo com J1 ativo, sem declaração registrada.
		partida.visaoPublicaPara("J1");
		assertEquals(1, partida.acessoVisao().rodadaNumero());
		assertEquals("J1", partida.acessoVisao().jogadorAtivo());
		assertTrue(partida.podeDeclararVitoria("J1"));
	}

	@Test
	void feedbackDeEventoPendenteBloqueiaApenasOJogadorQueOVe() {
		FaceDado[] faces = { FaceDado.UM, FaceDado.DOIS, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS };
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(faces));
		partida.visaoPublicaPara("J1");
		partida.tabuleiro().adicionarGloria("J1", 10);
		partida.tabuleiro().adicionarGloria("J2", 10);
		partida.registrarMovimento("J1", "Z01", "");
		partida.acessoEfeitos().reduzirAcoesNoTurno("J1", 2);
		assertEquals(1, partida.acessoVisao().acoesRestantes());
		ObjetoJson rastrear = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build();
		assertTrue(enviar(partida, "J1", rastrear).aplicado());
		Partida.FeedbackEvento feedback = partida.feedbackEventoPendente();
		assertNotNull(feedback, "falha no rastreio abre feedback privado de J1");
		assertEquals("RASTREIO_MERCADOR", feedback.tipo());
		assertTrue(feedback.visivelPara("J1"));
		assertFalse(feedback.visivelPara("J2"));
		assertNotNull(partida.feedbackPendentePara("J1"));
		assertNull(partida.feedbackPendentePara("J2"));
		assertEquals("J1", partida.acessoVisao().jogadorAtivo());
		assertEquals(0, partida.acessoVisao().acoesRestantes());

		assertFalse(partida.podeDeclararVitoria("J1"));
		assertFalse(partida.acessoVisao().podeDeclararVitoria("J1"));
		assertFalse(flagPrivada(partida, "J1"));
		long versaoAntes = partida.acessoVisao().versao();
		int eventosAntes = partida.acessoVisao().eventos().size();
		RegraJogoException comando = recusar(partida, "J1", declarar());
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, comando.codigo());
		assertEquals("Aguardando confirmação do feedback do evento para continuar",
				comando.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals(0, partida.acessoVisao().acoesRestantes());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());

		RegraJogoException direto = assertThrows(RegraJogoException.class,
				() -> partida.declararVitoria("J1"));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, direto.codigo());
		assertEquals("Aguardando confirmação do feedback do evento para continuar",
				direto.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());
		assertEquals(0, partida.acessoVisao().acoesRestantes());
		assertEquals(versaoAntes, partida.acessoVisao().versao());
		assertEquals(eventosAntes, partida.acessoVisao().eventos().size());

		// J2 não vê o feedback pendente: a recusa dele é por não ser a vez, não pelo feedback.
		assertFalse(partida.podeDeclararVitoria("J2"));
		RegraJogoException outro = recusar(partida, "J2", declarar());
		assertEquals(RegraJogoException.FORA_DO_TURNO, outro.codigo());
		assertEquals("Só pode declarar vitória na sua vez", outro.getMessage());
		assertTrue(partida.declaracoesVitoria().isEmpty());

		// Confirmado o feedback por J1, o turno avança e J2 declara normalmente.
		Partida.ResultadoComando confirmou = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK)
				.put("feedbackId", feedback.id())
				.build());
		assertTrue(confirmou.aplicado());
		assertNull(partida.feedbackEventoPendente());
		assertEquals("J2", partida.acessoVisao().jogadorAtivo());
		assertTrue(partida.podeDeclararVitoria("J2"));
		assertTrue(flagPrivada(partida, "J2"));
		assertTrue(enviar(partida, "J2", declarar()).aplicado());
		assertEquals(1, partida.declaracoesVitoria().size());
		assertEquals("J2", partida.declaracoesVitoria().get(0).jogadorId());
	}
}
