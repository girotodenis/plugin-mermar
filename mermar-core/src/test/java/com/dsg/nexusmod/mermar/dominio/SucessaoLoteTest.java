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

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class SucessaoLoteTest {

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static Preparacao preparacaoLote(int quantidadeCapitaes, List<String> jogadores) {
		Preparacao preparacao = new Preparacao(FixtureFase12.catalogo(quantidadeCapitaes), jogadores,
				new FixtureFase12.AleatoriedadeNeutra(), ModoCapitaes.LOTE_ESCOLHA);
		for (int i = 0; i < jogadores.size(); i++) {
			String jogador = jogadores.get(i);
			TipoNavio navio = i == 0 ? TipoNavio.ESCUNA : TipoNavio.CARAVELA;
			preparacao.escolherInicial(jogador, preparacao.loteDe(jogador).get(0).id(), navio);
		}
		return preparacao;
	}

	private static Partida partidaLote(int quantidadeCapitaes) {
		return new Partida("M-LOTE", List.of("J1", "J2"),
				preparacaoLote(quantidadeCapitaes, List.of("J1", "J2")), dadoSucesso());
	}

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

	private static ObjetoJson aposentar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_APOSENTAR).build();
	}

	private static ObjetoJson escolherSucessor(String capitao, String navio) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_ESCOLHER_SUCESSOR)
				.put("capitao", capitao)
				.put("navio", navio)
				.build();
	}

	@Test
	void morteEmModoLoteExigeEscolhaDoLoteESemSorteio() {
		Partida partida = partidaLote(5);
		assertEquals(ModoCapitaes.LOTE_ESCOLHA, partida.preparacao().modo());
		assertEquals("CAP-12-01", partida.preparacao().capitao("J1").id());
		assertEquals("CAP-12-03", partida.preparacao().capitao("J2").id());

		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		assertTrue(partida.capitaoMorto("J2"));
		assertTrue(partida.capitaoEmSucessao("J2"));
		assertTrue(partida.capitaoSucessor("J2").isEmpty(), "modo lote não sorteia capitão");
		assertEquals(1, partida.preparacao().capitaesRestantesNoLote("J2"));
		assertEquals("CAP-12-04", partida.preparacao().capitaesDisponiveisSucessao("J2").get(0).id());

		ObjetoJson sucessao = partida.visaoPrivadaPara("J2").paraJson()
				.getObject("sucessaoPendente").orElseThrow();
		assertTrue(sucessao.getBoolean("escolhaPendente").orElse(false));
		assertEquals("MORTE", sucessao.getString("motivo").orElse(""));
		ListaJson lote = sucessao.getArray("lote").orElseThrow();
		assertEquals(1, lote.size());
		assertEquals("CAP-12-04", ((ObjetoJson) lote.get(0)).getString("id").orElse(""));
		assertEquals(1, sucessao.getNumber("capitaesRestantesNoLote")
				.map(BigDecimal::intValue).orElse(0));

		RegraJogoException alheio = recusar(partida, "J2", escolherSucessor("CAP-12-02", "ESCUNA"));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, alheio.codigo());
		RegraJogoException navioInvalido = recusar(partida, "J2", escolherSucessor("CAP-12-04", "FRAGATA"));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, navioInvalido.codigo());

		Partida.ResultadoComando resultado = enviar(partida, "J2", escolherSucessor("CAP-12-04", "CARAVELA"));
		assertTrue(resultado.aplicado());
		assertEquals("CAP-12-04", resultado.resultado().getString("capitao").orElse(""));
		assertEquals("CARAVELA", resultado.resultado().getString("navio").orElse(""));
		assertNull(partida.decisaoPendente());
		assertEquals("CAP-12-04", partida.capitaoSucessor("J2").orElseThrow().id());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertEquals("J2", partida.jogadorAtivo());
		assertFalse(partida.capitaoEmSucessao("J2"));
		assertFalse(partida.capitaoMorto("J2"));
		assertEquals("CAP-12-04", partida.preparacao().capitao("J2").id());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J2").tipo());
		assertEquals(10, partida.ouro("J2"));
		assertEquals("P04", partida.posicaoNavio("J2").portoId());
		assertTrue(partida.preparacao().cartasGloria("J2").size() >= 1);
	}

	@Test
	void turnoComEscolhaPendenteBloqueiaEAceitaEscolherSucessor() {
		Partida partida = partidaLote(5);
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertNotNull(partida.decisaoPendente());
		assertEquals(Partida.ID_DECISAO_SUCESSAO_LOTE, partida.decisaoPendente().id());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertEquals(List.of("CAP-12-04"), partida.decisaoPendente().opcoes());
		assertEquals("", partida.jogadorAtivo(), "turno bloqueado até a escolha do sucessor");

		RegraJogoException bloqueado = recusar(partida, "J2", passar());
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueado.codigo());
		RegraJogoException resolver = recusar(partida, "J2", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", Partida.ID_DECISAO_SUCESSAO_LOTE)
				.put("opcao", "CAP-12-04")
				.build());
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, resolver.codigo());

		Partida.ResultadoComando resultado = enviar(partida, "J2", escolherSucessor("CAP-12-04", "ESCUNA"));
		assertTrue(resultado.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals("CAP-12-04", partida.preparacao().capitao("J2").id());
		assertEquals(TipoNavio.ESCUNA, partida.preparacao().navio("J2").tipo());
		assertNotNull(partida.visaoPrivadaPara("J2").paraJson().getObject("resumoTurno").orElse(null),
				"ao escolher, o turno é retomado com o resumo do início do turno");
	}

	@Test
	void aposentadoriaEmModoLoteAbreEscolhaDoLoteEPreservaRestantes() {
		Partida partida = partidaLote(5);
		Partida.ResultadoComando resultado = enviar(partida, "J1", aposentar());

		assertTrue(resultado.aplicado());
		assertTrue(resultado.resultado().getBoolean("escolhaSucessorPendente").orElse(false));
		assertFalse(resultado.resultado().contains("sucessor"));
		assertTrue(partida.capitaoEmSucessao("J1"));
		assertTrue(partida.capitaoSucessor("J1").isEmpty());
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals(1, partida.preparacao().capitaesRestantesNoLote("J1"));
		ObjetoJson sucessao = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("sucessaoPendente").orElseThrow();
		assertTrue(sucessao.getBoolean("escolhaPendente").orElse(false));
		assertEquals("APOSENTADORIA", sucessao.getString("motivo").orElse(""));

		assertTrue(enviar(partida, "J1", escolherSucessor("CAP-12-02", "CARAVELA")).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		assertEquals("J1", partida.jogadorAtivo());
		assertEquals("CAP-12-02", partida.preparacao().capitao("J1").id());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo());
		assertEquals(10, partida.ouro("J1"));
		assertEquals("P02", partida.posicaoNavio("J1").portoId());
		assertEquals(0, partida.preparacao().capitaesRestantesNoLote("J1"));
	}

	@Test
	void morteComLoteEsgotadoEncerraPartidaSemSubstituto() {
		Partida partida = partidaLote(2);
		assertEquals(0, partida.preparacao().capitaesRestantesNoLote("J2"));
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_CAPITAO_SUBSTITUTO, partida.motivoEncerramento());
		assertFalse(partida.capitaoEmSucessao("J2"));
	}

	@Test
	void aposentadoriaComLoteEsgotadoEncerraPartida() {
		Partida partida = partidaLote(2);
		Partida.ResultadoComando resultado = enviar(partida, "J1", aposentar());
		assertTrue(resultado.aplicado());
		assertTrue(resultado.resultado().getBoolean("partidaEncerrada").orElse(false));
		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_CAPITAO_SUBSTITUTO, partida.motivoEncerramento());
	}

	@Test
	void escolherSucessorSemPendenciaOuNoSorteioDiretoERejeitado() {
		Partida lote = partidaLote(5);
		RegraJogoException semPendencia = recusar(lote, "J1", escolherSucessor("CAP-12-02", "ESCUNA"));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, semPendencia.codigo());

		Partida direto = FixtureFase12.partida(5, dadoSucesso());
		RegraJogoException sorteioDireto = recusar(direto, "J1", escolherSucessor("CAP-12-03", "ESCUNA"));
		assertEquals(RegraJogoException.SUCESSAO_INVALIDA, sorteioDireto.codigo());
	}
}
