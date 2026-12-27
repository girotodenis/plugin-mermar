package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

class ProjecaoVisaoValorTest {

	private static Preparacao preparacao() {
		return new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
	}

	private static Partida partidaRevelada() {
		Preparacao preparacao = preparacao();
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-VO-PROJ", List.of("J1", "J2"), preparacao);
	}

	@Test
	void sobrecargasTipadasDasProjecoesDePartidaPreservamOJsonDasFachadas() {
		Partida partida = partidaRevelada();
		String j1 = "J1";
		JogadorId j1Id = JogadorId.de(j1);

		assertEquals(new ProjecaoVisaoPublica().visaoPublica(partida.acessoVisao(), j1).paraJson(),
				new ProjecaoVisaoPublica().visaoPublica(partida.acessoVisao(), j1Id).paraJson());
		assertEquals(partida.visaoPublicaPara(j1).paraJson(),
				Projecoes.atual().visaoPublica(partida.acessoVisao(), j1Id).paraJson());
		assertEquals(new ProjecaoVisaoPrivada().visaoPrivada(partida.acessoVisao(), j1).paraJson(),
				new ProjecaoVisaoPrivada().visaoPrivada(partida.acessoVisao(), j1Id).paraJson());
		assertEquals(Projecoes.atual().visaoPrivada(partida.acessoVisao(), j1).paraJson(),
				Projecoes.atual().visaoPrivada(partida.acessoVisao(), j1Id).paraJson());
		assertEquals(new ProjecaoVisaoJogador().visaoJogador(partida.acessoVisao(), j1).paraDocumento(),
				new ProjecaoVisaoJogador().visaoJogador(partida.acessoVisao(), j1Id).paraDocumento());
		assertEquals(partida.visaoPara(j1).paraDocumento(),
				Projecoes.atual().visaoJogador(partida.acessoVisao(), j1Id).paraDocumento());
	}

	@Test
	void sobrecargasTipadasDasProjecoesDePreparacaoPreservamOJsonDasFachadas() {
		Preparacao preparacao = preparacao();
		String j1 = "J1";
		JogadorId j1Id = JogadorId.de(j1);
		ProjecaoVisaoPreparacao projecao = new ProjecaoVisaoPreparacao();

		assertEquals(projecao.visaoPreparacao(preparacao.acessoVisao(), j1).paraJson(),
				projecao.visaoPreparacao(preparacao.acessoVisao(), j1Id).paraJson());
		assertEquals(projecao.decisaoPendentePreparacao(preparacao.acessoVisao(), j1),
				projecao.decisaoPendentePreparacao(preparacao.acessoVisao(), j1Id));
		assertEquals(projecao.maoDraft(preparacao.acessoVisao(), j1).toString(),
				projecao.maoDraft(preparacao.acessoVisao(), j1Id).toString());
		assertEquals(projecao.reservaDraft(preparacao.acessoVisao(), j1).toString(),
				projecao.reservaDraft(preparacao.acessoVisao(), j1Id).toString());
		assertEquals(projecao.loteCapitaes(preparacao.acessoVisao(), j1).toString(),
				projecao.loteCapitaes(preparacao.acessoVisao(), j1Id).toString());
		assertEquals(projecao.capitaesDisponiveisSucessao(preparacao.acessoVisao(), j1).toString(),
				projecao.capitaesDisponiveisSucessao(preparacao.acessoVisao(), j1Id).toString());
		assertEquals(Projecoes.atual().visaoPreparacao(preparacao.acessoVisao(), j1).paraJson(),
				Projecoes.atual().visaoPreparacao(preparacao.acessoVisao(), j1Id).paraJson());
	}
}
