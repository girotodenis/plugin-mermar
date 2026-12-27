package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ProjecaoVisaoPreparacaoTest {

	private static Preparacao preparacao() {
		return new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
	}

	private static void assertVisaoIgual(Preparacao preparacao, String jogadorId) {
		VisaoPreparacao fachada = preparacao.visaoPara(jogadorId);
		VisaoPreparacao direta = new ProjecaoVisaoPreparacao()
				.visaoPreparacao(preparacao.acessoVisao(), jogadorId);
		VisaoPreparacao viaSpi = Projecoes.atual().visaoPreparacao(preparacao.acessoVisao(), jogadorId);
		assertEquals(fachada, direta);
		assertEquals(fachada, viaSpi);
		assertEquals(fachada.paraJson().toString(), direta.paraJson().toString(),
				"ordem das chaves deve ser preservada");
	}

	@Test
	void projecaoDiretaSpiEFachadaProduzemVisaoIdenticaNaFaseOcultaERevelada() {
		Preparacao preparacao = preparacao();
		String capitaoJ1 = preparacao.capitao("J1").id();
		String capitaoJ2 = preparacao.capitao("J2").id();

		assertVisaoIgual(preparacao, "J1");
		VisaoPreparacao oculta = preparacao.visaoPara("J1");
		assertFalse(oculta.publica().getBoolean("revelada").orElse(true));
		assertFalse(oculta.publica().contains("capitaes"));
		assertFalse(oculta.publica().contains("navios"));
		assertTrue(oculta.privada().getObject("decisaoPendente").isPresent());
		assertTrue(oculta.privada().toString().contains(capitaoJ1));
		assertFalse(oculta.privada().toString().contains(capitaoJ2));

		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		assertVisaoIgual(preparacao, "J2");
		VisaoPreparacao parcial = preparacao.visaoPara("J2");
		assertEquals(1, parcial.publica().getArray("aguardandoEscolha")
				.map(array -> array.size()).orElse(0));
		assertTrue(parcial.privada().getObject("decisaoPendente").isPresent());
		assertFalse(parcial.privada().toString().contains(capitaoJ1));

		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		assertVisaoIgual(preparacao, "J1");
		VisaoPreparacao revelada = preparacao.visaoPara("J1");
		assertTrue(revelada.publica().getBoolean("revelada").orElse(false));
		assertTrue(revelada.publica().getObject("capitaes").isPresent());
		assertTrue(revelada.publica().getObject("navios").isPresent());
		assertTrue(revelada.publica().getObject("posicoes").isPresent());
		assertTrue(revelada.publica().getString("primeiroJogador").isPresent());
		assertTrue(revelada.publica().getObject("sorteioPrimeiroJogador").isPresent());
		assertTrue(revelada.privada().getObject("locaisImpacto").isPresent());
		assertTrue(revelada.privada().getNumber("ouro").isPresent());
		assertTrue(revelada.privada().getArray("cartasGloria").isPresent());
		assertTrue(revelada.privada().getString("primeiroJogador").isPresent());
		assertFalse(revelada.privada().contains("decisaoPendente"));
	}

	@Test
	void fachadasDeDraftELoteDelegamComJsonIdentico() {
		Preparacao draft = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"), limite -> 0,
				ModoCapitaes.LOTE_ESCOLHA, true);
		ProjecaoVisaoPreparacao projecao = new ProjecaoVisaoPreparacao();
		assertListaDelegada(draft.maoDraftJson("J1"),
				projecao.maoDraft(draft.acessoVisao(), "J1"),
				Projecoes.atual().maoDraft(draft.acessoVisao(), "J1"));
		assertListaDelegada(draft.reservaDraftJson("J1"),
				projecao.reservaDraft(draft.acessoVisao(), "J1"),
				Projecoes.atual().reservaDraft(draft.acessoVisao(), "J1"));
		assertListaDelegada(draft.loteCapitaesJson("J1"),
				projecao.loteCapitaes(draft.acessoVisao(), "J1"),
				Projecoes.atual().loteCapitaes(draft.acessoVisao(), "J1"));
		assertListaDelegada(draft.capitaesDisponiveisSucessaoJson("J1"),
				projecao.capitaesDisponiveisSucessao(draft.acessoVisao(), "J1"),
				Projecoes.atual().capitaesDisponiveisSucessao(draft.acessoVisao(), "J1"));
		Optional<ObjetoJson> decisaoFachada = draft.decisaoPendenteJson("J1");
		Optional<ObjetoJson> decisaoDireta = projecao
				.decisaoPendentePreparacao(draft.acessoVisao(), "J1");
		Optional<ObjetoJson> decisaoSpi = Projecoes.atual()
				.decisaoPendentePreparacao(draft.acessoVisao(), "J1");
		assertEquals(decisaoFachada, decisaoDireta);
		assertEquals(decisaoFachada, decisaoSpi);
		assertEquals(Preparacao.ID_DECISAO_DRAFT_CAPITAO,
				decisaoFachada.orElseThrow().getString("id").orElse(""));

		assertVisaoIgual(draft, "J1");
		ObjetoJson privadaDraft = draft.visaoPara("J1").privada();
		assertTrue(privadaDraft.getObject("draft").flatMap(d -> d.getBoolean("ativo")).orElse(false));
		assertEquals(3, privadaDraft.getObject("draft").flatMap(d -> d.getArray("mao"))
				.map(array -> array.size()).orElse(0));
		assertTrue(draft.visaoPara("J1").publica().getObject("draft")
				.flatMap(d -> d.getBoolean("ativo")).orElse(false));

		Capitao carta = draft.primeiraCartaDraft("J1").orElseThrow();
		assertTrue(draft.escolherCapitaoDraft("J1", carta.id()));
		assertVisaoIgual(draft, "J1");
		ObjetoJson draftConfirmado = draft.visaoPara("J1").privada().getObject("draft").orElseThrow();
		assertTrue(draftConfirmado.getBoolean("jaConfirmou").orElse(false));
		assertEquals(1, draftConfirmado.getArray("reserva").map(array -> array.size()).orElse(0));

		Preparacao lote = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"), limite -> 0,
				ModoCapitaes.LOTE_ESCOLHA, false);
		assertListaDelegada(lote.loteCapitaesJson("J1"),
				projecao.loteCapitaes(lote.acessoVisao(), "J1"),
				Projecoes.atual().loteCapitaes(lote.acessoVisao(), "J1"));
		assertEquals(8, lote.loteCapitaesJson("J1").values().size());
		assertEquals(8, lote.capitaesDisponiveisSucessaoJson("J1").values().size());
		assertEquals(Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO,
				lote.decisaoPendenteJson("J1").orElseThrow().getString("id").orElse(""));
		assertVisaoIgual(lote, "J1");
	}

	private static void assertListaDelegada(ListaJson fachada, ListaJson direta, ListaJson spi) {
		assertEquals(fachada, direta);
		assertEquals(fachada, spi);
		assertEquals(fachada.toString(), direta.toString(), "ordem das chaves deve ser preservada");
	}

	@Test
	void acessoVisaoExpoeSomenteLeituraECatalogo() {
		Preparacao preparacao = preparacao();
		Preparacao.AcessoVisao acesso = preparacao.acessoVisao();

		assertNotNull(acesso.catalogo());
		assertEquals(List.of("J1", "J2"), acesso.jogadores());
		assertThrows(UnsupportedOperationException.class, () -> acesso.jogadores().add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.maoDraft("J1").add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.reservaDraft("J1").add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.loteDe("J1").add(null));
		assertThrows(UnsupportedOperationException.class,
				() -> acesso.disponiveisSucessao("J1").add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.lotes().put("J9", List.of()));
		assertThrows(UnsupportedOperationException.class, () -> acesso.sorteios().add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.missoesReveladas().add(null));
		assertThrows(UnsupportedOperationException.class, () -> acesso.cartasGloriaDe("J1").add(null));
	}

	@Test
	void fachadasPreservamValidacaoDeJogador() {
		Preparacao preparacao = preparacao();
		RegraJogoException visao = assertThrows(RegraJogoException.class,
				() -> preparacao.visaoPara("J9"));
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, visao.codigo());
		assertEquals("Jogador não pertence à preparação: J9", visao.getMessage());
		RegraJogoException draft = assertThrows(RegraJogoException.class,
				() -> preparacao.maoDraftJson("J9"));
		assertEquals("Jogador não pertence à preparação: J9", draft.getMessage());
	}
}
