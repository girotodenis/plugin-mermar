package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;

class ProjecaoVisaoPrivadaTest {

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-PRIV", List.of("J1", "J2"), preparacao);
	}

	@Test
	void projecaoDiretaSpiEFachadaProduzemVisaoPrivadaEJogadorIdenticas() {
		Partida partida = partidaRevelada();
		partida.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(47))
				.put("segredo", "SEGREDO_J1")
				.build());
		partida.definirEstadoPrivado("J2", ObjetoJson.builder()
				.put("segredo", "SEGREDO_J2")
				.build());
		partida.registrarMensagemPrivada("J1", "MENSAGEM_J1");
		partida.registrarMensagemPrivada("J2", "MENSAGEM_J2");
		partida.anunciarEnterroOuro("J1", 12345);
		partida.definirDecisaoPendente("D1", "J1", "Escolher rota secreta",
				List.of("NORTE_SECRETO", "SUL_SECRETO"));

		partida.visaoPrivadaPara("J1");

		VisaoPrivada privadaFachada = partida.visaoPrivadaPara("J1");
		VisaoPrivada privadaDireta = new ProjecaoVisaoPrivada()
				.visaoPrivada(partida.acessoVisao(), "J1");
		VisaoPrivada privadaSpi = Projecoes.atual().visaoPrivada(partida.acessoVisao(), "J1");
		assertEquals(privadaFachada, privadaDireta);
		assertEquals(privadaFachada, privadaSpi);
		assertEquals(privadaFachada.paraJson().toString(), privadaDireta.paraJson().toString(),
				"ordem das chaves deve ser preservada");

		VisaoJogador jogadorFachada = partida.visaoPara("J1");
		VisaoJogador jogadorDireta = new ProjecaoVisaoJogador()
				.visaoJogador(partida.acessoVisao(), "J1");
		VisaoJogador jogadorSpi = Projecoes.atual().visaoJogador(partida.acessoVisao(), "J1");
		assertEquals(jogadorFachada.paraDocumento(), jogadorDireta.paraDocumento());
		assertEquals(jogadorFachada.paraDocumento(), jogadorSpi.paraDocumento());
		assertEquals(jogadorFachada.paraDocumento().toString(),
				jogadorDireta.paraDocumento().toString(), "ordem das chaves deve ser preservada");
		assertEquals(jogadorFachada.visaoPublica(), jogadorDireta.visaoPublica());
		assertEquals(jogadorFachada.visaoPrivada(), jogadorDireta.visaoPrivada());

		String privadaJ1 = privadaFachada.paraJson().toString();
		VisaoPrivada privadaJ2 = partida.visaoPrivadaPara("J2");
		String privadaJ2Texto = privadaJ2.paraJson().toString();
		assertTrue(privadaJ1.contains("SEGREDO_J1"));
		assertTrue(privadaJ1.contains("MENSAGEM_J1"));
		assertTrue(privadaJ1.contains("12345"));
		assertFalse(privadaJ1.contains("SEGREDO_J2"));
		assertFalse(privadaJ1.contains("MENSAGEM_J2"));
		assertTrue(privadaJ2Texto.contains("SEGREDO_J2"));
		assertFalse(privadaJ2Texto.contains("SEGREDO_J1"));
		assertFalse(privadaJ2Texto.contains("MENSAGEM_J1"));
		assertFalse(privadaJ2Texto.contains("12345"));

		ObjetoJson recursosJ1 = privadaFachada.paraJson().getObject("recursos").orElseThrow();
		assertEquals(12345, recursosJ1.getNumber("ouroEnterrado").map(BigDecimal::intValue).orElse(0));
		assertEquals(47, recursosJ1.getNumber("ouro").map(BigDecimal::intValue).orElse(0));
		assertTrue(privadaFachada.paraJson().getObject("decisaoPendente").isPresent());
		assertTrue(privadaJ2.paraJson().getObject("decisaoPendente").isEmpty());

		VisaoJogador jogadorJ2 = partida.visaoPara("J2");
		assertTrue(jogadorJ2.decisaoPendente().isEmpty());
		assertEquals("J1", jogadorJ2.aguardandoJogador());
		assertFalse(jogadorJ2.paraDocumento().toString().contains("NORTE_SECRETO"));
		assertTrue(jogadorFachada.decisaoPendente().isPresent());
		assertEquals(jogadorFachada.visaoPublica().paraJson(),
				jogadorJ2.visaoPublica().paraJson());
	}

	@Test
	void acessoVisaoExpoeSomenteLeituraParaVisaoPrivada() {
		Partida partida = partidaRevelada();
		partida.registrarMensagemPrivada("J1", "MENSAGEM_J1");
		partida.definirEstadoPrivado("J1", ObjetoJson.builder().put("segredo", "SEGREDO_J1").build());
		Partida.AcessoVisao acesso = partida.acessoVisao();

		assertEquals("SEGREDO_J1", acesso.estadoPrivado("J1").getString("segredo").orElse(""));
		assertThrows(UnsupportedOperationException.class, () -> acesso.eventos().add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.mensagensPrivadasDe("J1").add(null));
		assertThrows(UnsupportedOperationException.class,
				() -> acesso.especialistasPorJogador().put("J1", List.of()));
	}
}
