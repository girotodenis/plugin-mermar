package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class FronteiraDominioTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		assertTrue(preparacao.revelada());
		return new Partida("M-F3", List.of("J1", "J2"), preparacao);
	}

	@Test
	void snapshotAutorizadoIsolaSigiloDecisoesCartasEPreparacaoPorIdentidade() {
		Partida partida = partidaRevelada();
		Preparacao preparacao = partida.preparacao();
		partida.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(47))
				.put("carga", ObjetoJson.builder().put("mercadoria", "CARGA_SECRETA_J1").build())
				.build());
		partida.definirEstadoPrivado("J2", ObjetoJson.builder()
				.put("carta", "SEGREDO_J2")
				.build());
		preparacao.adicionarCartaGloria("J1", preparacao.comprarCarta(TipoCarta.GLORIA).orElseThrow());
		preparacao.adicionarCartaGloria("J2", preparacao.comprarCarta(TipoCarta.GLORIA).orElseThrow());
		partida.registrarMensagemPrivada("J1", "MENSAGEM_J1");
		partida.registrarMensagemPrivada("J2", "MENSAGEM_J2");
		partida.definirDecisaoPendente("D-1", "J1", "Escolher rota", List.of("Norte", "Sul"));

		VisaoJogador j1 = partida.visaoPara("J1");
		VisaoJogador j2 = partida.visaoPara("J2");

		assertEquals(j1.visaoPublica().paraJson(), j2.visaoPublica().paraJson(),
				"visão pública deve ser idêntica para os dois jogadores");
		assertTrue(j1.visaoPublica().paraJson().toString().contains("navios"));
		assertFalse(j1.visaoPublica().paraJson().toString().contains("CARGA_SECRETA_J1"));
		assertFalse(j1.visaoPublica().paraJson().toString().contains("SEGREDO_J2"));
		assertTrue(j1.paraDocumento().toString().contains("CARGA_SECRETA_J1"));
		assertFalse(j1.paraDocumento().toString().contains("SEGREDO_J2"));
		assertTrue(j2.paraDocumento().toString().contains("SEGREDO_J2"));
		assertFalse(j2.paraDocumento().toString().contains("CARGA_SECRETA_J1"));
		assertTrue(j1.decisaoPendente().isPresent());
		assertFalse(j2.decisaoPendente().isPresent());
		assertEquals("J1", j2.aguardandoJogador());
		assertFalse(j2.paraDocumento().toString().contains("Escolher rota"));

		assertEquals("J1", j1.visaoPrivada().jogadorId());
		assertThrows(IllegalArgumentException.class, () -> j1.visaoPrivada().paraJogador("J2"));
		assertEquals(j1.visaoPrivada().paraJson(), j1.visaoPrivada().paraJogador("J1"));
		assertThrows(IllegalArgumentException.class, () -> j1.paraJogador("J2"));
		assertEquals(j1.paraDocumento(), j1.paraJogador("J1"));

		VisaoPreparacao prepJ1 = j1.preparacao().orElseThrow();
		VisaoPreparacao prepJ2 = j2.preparacao().orElseThrow();
		assertEquals("J1", prepJ1.jogadorId());
		assertEquals("J2", prepJ2.jogadorId());
		assertThrows(IllegalArgumentException.class, () -> prepJ1.privadaParaJogador("J2"));
		assertNotNull(prepJ1.privadaParaJogador("J1"));
		assertTrue(preparacao.visaoPara("J1").privada().toString()
				.contains(preparacao.cartasGloria("J1").get(0).id()));
		assertFalse(preparacao.visaoPara("J1").privada().toString()
				.contains(preparacao.cartasGloria("J2").get(0).id()));
	}

	@Test
	void comandosTipadosRegistramRejeicaoDuplicataESequenciaSemReaplicar() {
		Partida partida = partidaRevelada();
		ComandoJogo semAcao = ComandoJogo.de(ObjetoJson.builder().put("acao", "   ").build());

		RegraJogoException rejeitada = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, semAcao));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, rejeitada.codigo());
		assertEquals(1, partida.ultimaSequencia("J1"));
		assertEquals(0, partida.totalEventos());

		Partida.ResultadoComando duplicadoRejeitado = partida.aplicarComando("J1", 1,
				ComandoJogo.deAcao(Partida.ACAO_PASSAR));
		assertFalse(duplicadoRejeitado.aplicado());
		assertTrue(duplicadoRejeitado.duplicado());
		assertTrue(duplicadoRejeitado.resultado().getBoolean("rejeitado").orElse(false));
		assertEquals(RegraJogoException.COMANDO_INVALIDO,
				duplicadoRejeitado.resultado().getString("codigo").orElse(""));
		assertEquals(0, partida.totalEventos());

		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, ComandoJogo.deAcao(Partida.ACAO_PASSAR)));
		assertEquals(RegraJogoException.FORA_DE_ORDEM, foraDeOrdem.codigo());

		ComandoJogo passar = ComandoJogo.deAcao(Partida.ACAO_PASSAR).comTexto("observacao", "extra");
		Partida.ResultadoComando aplicado = partida.aplicarComando("J1", 2, passar);
		assertTrue(aplicado.aplicado());
		assertFalse(aplicado.duplicado());
		assertEquals("J1", aplicado.jogador());
		assertEquals(Partida.ACAO_PASSAR, aplicado.acao());
		assertEquals(1, aplicado.rodada());
		assertEquals(1, partida.totalEventos());
		assertEquals("extra", passar.texto("observacao").orElseThrow());
		assertFalse(passar.comTexto("observacao", "outro").documento().equals(passar.documento()),
				"comando original não é mutado");
		assertEquals("extra", passar.texto("observacao").orElseThrow());

		Partida.ResultadoComando duplicado = partida.aplicarComando("J1", 2, passar);
		assertTrue(duplicado.duplicado());
		assertFalse(duplicado.aplicado());
		assertEquals(aplicado.resultado(), duplicado.resultado());
		assertEquals(1, partida.totalEventos());

		ObjetoJson documento = aplicado.paraDocumento();
		assertEquals(2, documento.getNumber("sequencia").orElseThrow().intValue());
		assertTrue(documento.getBoolean("aplicado").orElse(false));
		assertEquals(aplicado.resultado(), documento.getObject("resultado").orElseThrow());

		RegraJogoException ausente = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, (ComandoJogo) null));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, ausente.codigo());
		assertEquals(3, partida.ultimaSequencia("J1"));
	}
}
