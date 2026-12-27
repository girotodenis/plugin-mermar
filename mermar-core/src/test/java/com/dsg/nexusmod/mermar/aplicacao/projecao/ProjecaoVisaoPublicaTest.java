package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;

class ProjecaoVisaoPublicaTest {

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-VIS", List.of("J1", "J2"), preparacao);
	}

	@Test
	void projecaoDiretaSpiEFachadaProduzemVisaoPublicaIdentica() {
		Partida partida = partidaRevelada();
		partida.visaoPublicaPara("J1");
		partida.definirGuerra(Nacao.INGLATERRA, Nacao.FRANCA);
		partida.definirDecisaoPendente("D1", "J1", "Escolher rota secreta", List.of("NORTE_SECRETO"));
		partida.definirEstadoPrivado("J1", ObjetoJson.builder().put("segredo", "SEGREDO_PRIVADO").build());

		VisaoPublica fachada = partida.visaoPublicaPara("J1");
		VisaoPublica direta = new ProjecaoVisaoPublica().visaoPublica(partida.acessoVisao(), "J1");
		VisaoPublica viaSpi = Projecoes.atual().visaoPublica(partida.acessoVisao(), "J1");

		assertEquals(fachada, direta);
		assertEquals(fachada.paraJson().toString(), direta.paraJson().toString(),
				"ordem das chaves deve ser preservada");
		assertEquals(fachada, viaSpi);
		assertEquals("J1", fachada.paraJson().getString("aguardandoJogador").orElse(""));
		boolean guerraPublica = false;
		for (ValorJson valor : fachada.paraJson().getArray("guerras").orElseThrow().values()) {
			if (valor instanceof ObjetoJson guerra
					&& "INGLATERRA".equals(guerra.getString("primeira").orElse(""))
					&& "FRANCA".equals(guerra.getString("segunda").orElse(""))) {
				guerraPublica = true;
			}
		}
		assertTrue(guerraPublica, "guerra definida deve aparecer na visão pública");
		assertFalse(fachada.paraJson().toString().contains("SEGREDO_PRIVADO"));
		assertFalse(fachada.paraJson().toString().contains("NORTE_SECRETO"));
	}

	@Test
	void acessoVisaoExpoeColecoesImutaveisSemEstadoMutavelDaPartida() {
		Partida partida = partidaRevelada();
		partida.definirGuerra(Nacao.INGLATERRA, Nacao.FRANCA);
		Partida.AcessoVisao acesso = partida.acessoVisao();

		assertThrows(UnsupportedOperationException.class, () -> acesso.jogadores().add("J3"));
		assertThrows(UnsupportedOperationException.class, () -> acesso.guerras().put(Nacao.ESPANHA, List.of()));
		assertThrows(UnsupportedOperationException.class, () -> acesso.capitaesMortos().add("J1"));
	}
}
