package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CatalogoTest {

	private static Catalogo catalogo;

	@BeforeAll
	static void carregarCatalogo() {
		catalogo = CatalogoXml.carregar();
	}

	@Test
	void carregaQuantidadesOficiaisComoPlaceholders() {
		assertEquals(16, catalogo.quantidadeOficialCapitaes());
		assertEquals(16, catalogo.capitaes().size());
		assertEquals(20, catalogo.quantidadeOficialNavios());
		assertEquals(20, catalogo.navios().size());
		assertEquals(246, catalogo.cartas().size());
		assertEquals(61, catalogo.fichas().size());
		assertEquals(343, catalogo.totalItens());
		assertEquals(0, catalogo.totalPlaceholders());
		assertFalse(catalogo.contemPlaceholders());
	}

	@Test
	void distribuiCartasEFichasPorTipoConformeManual() {
		assertEquals(34, catalogo.cartas(TipoCarta.EVENTO).size());
		assertEquals(70, catalogo.cartas(TipoCarta.GLORIA).size());
		assertEquals(25, catalogo.cartas(TipoCarta.MISSAO).size());
		assertEquals(25, catalogo.cartas(TipoCarta.RUMOR).size());
		assertEquals(64, catalogo.cartas(TipoCarta.CARGA).size());
		assertEquals(16, catalogo.cartas(TipoCarta.MODIFICACAO).size());
		assertEquals(12, catalogo.cartas(TipoCarta.ARMA_ESPECIAL).size());

		assertEquals(24, catalogo.fichas(TipoFicha.DEMANDA).size());
		assertEquals(17, catalogo.fichas(TipoFicha.MERCADOR).size());
		assertEquals(20, catalogo.fichas(TipoFicha.RECOMPENSA).size());

		assertEquals(34, catalogo.quantidadesOficiaisCartas().get(TipoCarta.EVENTO));
		assertEquals(70, catalogo.quantidadesOficiaisCartas().get(TipoCarta.GLORIA));
		assertEquals(64, catalogo.quantidadesOficiaisCartas().get(TipoCarta.CARGA));
		assertEquals(24, catalogo.quantidadesOficiaisFichas().get(TipoFicha.DEMANDA));
		assertEquals(17, catalogo.quantidadesOficiaisFichas().get(TipoFicha.MERCADOR));
		assertEquals(20, catalogo.quantidadesOficiaisFichas().get(TipoFicha.RECOMPENSA));
	}

	@Test
	void itensFaltantesSaoGeradosComoPlaceholdersIdentificados() {
		assertEquals("CAP-01", catalogo.capitaes().get(0).id());
		assertEquals("CAP-16", catalogo.capitaes().get(15).id());
		assertEquals("NAV-ESCUNA-01", catalogo.navios().get(0).id());
		assertEquals("NAV-MAN_O_WAR-04", catalogo.navios().get(19).id());
		assertEquals("CARTA-NPC-18", catalogo.cartas(TipoCarta.EVENTO).get(33).id());
		assertEquals("CARTA-CARGA-18", catalogo.cartas(TipoCarta.CARGA).get(17).id());
		assertEquals("CARTA-CARGA-64", catalogo.cartas(TipoCarta.CARGA).get(63).id());
		assertEquals("FICHA-MERCADOR-17", catalogo.fichas(TipoFicha.MERCADOR).get(16).id());

		Set<String> ids = new HashSet<>();
		catalogo.capitaes().forEach(item -> assertTrue(ids.add(item.id())));
		catalogo.navios().forEach(item -> assertTrue(ids.add(item.id())));
		catalogo.cartas().forEach(item -> assertTrue(ids.add(item.id())));
		catalogo.fichas().forEach(item -> assertTrue(ids.add(item.id())));
		assertEquals(catalogo.totalItens(), ids.size());
		assertTrue(catalogo.cartas().stream().filter(carta -> carta.id().contains("PLACEHOLDER"))
				.allMatch(Carta::placeholder));
	}

	@Test
	void placeholdersNaoInventamConteudoNemValoresConferidos() {
		assertFalse(catalogo.capitaes().stream().anyMatch(Capitao::placeholder),
				"capitães do catálogo consolidado não têm selo placeholder");
		assertTrue(catalogo.capitaes().stream().allMatch(c -> c.nacionalidade() != Nacao.DESCONHECIDA),
				"nacionalidade provisória é derivada do porto do mapa");
		assertTrue(catalogo.capitaes().stream().allMatch(c -> !c.pericias().equals(Pericias.desconhecidas())),
				"atributos de capitaes.md ficam no catálogo provisório");
		assertTrue(catalogo.capitaes().stream().allMatch(c -> c.portoOrigem().matches("P\\d{2}")),
				"capitães usam portos P01..P16 do mapa");
		assertTrue(catalogo.capitaes().stream()
				.allMatch(c -> c.habilidade() != null && !c.habilidade().bloqueada()),
				"habilidades consolidadas não ficam bloqueadas");

		assertFalse(catalogo.navios().stream().anyMatch(Navio::placeholder));
		assertTrue(catalogo.navios().stream().allMatch(n -> n.tipo() != TipoNavio.DESCONHECIDO));
		assertTrue(catalogo.navios().stream().allMatch(n -> n.rigidez() > 0 && n.carga() > 0 && n.tripulacao() > 0
				&& n.canhoes() > 0 && n.manobrabilidade() > 0));
		assertTrue(catalogo.navios().stream().allMatch(n -> n.miniaturas() == null),
				"miniaturas não são inferidas da quantidade de cartas");

		assertFalse(catalogo.cartas().stream().anyMatch(Carta::placeholder));
		assertTrue(catalogo.cartas().stream().allMatch(c -> !c.efeitoResolvido()));
		assertTrue(catalogo.cartas(TipoCarta.CARGA).stream().allMatch(c -> !c.detalhes().possuiEfeitoConfirmado()),
				"carga de carga.md segue sem efeito confirmado");
		assertTrue(catalogo.cartas(TipoCarta.CARGA).stream().allMatch(Carta::possuiDadosCargaProvisorios),
				"carga de carga.md tem dados provisórios aplicáveis para ataque mercante");

		assertFalse(catalogo.fichas().stream().anyMatch(Ficha::placeholder));
		assertFalse(catalogo.fichas().isEmpty());
	}

	@Test
	void modificacoesTranscritasMantemPlaceholderEClassificacaoDoTipo() {
		var modificacoes = catalogo.cartas(TipoCarta.MODIFICACAO);
		assertEquals(16, modificacoes.size());
		var contagem = new java.util.EnumMap<TipoModificacao, Integer>(TipoModificacao.class);
		for (int i = 0; i < modificacoes.size(); i++) {
			Carta carta = modificacoes.get(i);
			assertEquals("CARTA-MODIFICACAO-" + String.format("%02d", i + 1), carta.id());
			assertFalse(carta.placeholder(), "carta consolidada não segue placeholder: " + carta.id());
			assertFalse(carta.detalhes().placeholder(), "detalhes consolidados não seguem placeholder: " + carta.id());
			assertFalse(carta.efeitoResolvido());
			assertTrue(carta.detalhes().possuiEfeitoConfirmado());
			TipoModificacao tipo = catalogo.tipoModificacaoDaCarta(carta.id()).orElseThrow();
			assertEquals(tipo.rotulo(), carta.detalhes().nome());
			contagem.merge(tipo, 1, Integer::sum);
			String pendencia = carta.detalhes().metadado("confirmacao-pendente");
			if (tipo == TipoModificacao.CANHOES_GIRATORIOS
					|| tipo == TipoModificacao.ARMAS_DE_LONGO_ALCANCE) {
				assertTrue(pendencia == null || pendencia.isBlank(),
						"pendência resolvida pelo manual: " + carta.id());
			} else {
				assertFalse(pendencia == null || pendencia.isBlank(),
						"pendências individuais preservadas: " + carta.id());
			}
			assertFalse(carta.detalhes().metadado("copia").isBlank(), "cópia registrada: " + carta.id());
		}
		for (TipoModificacao tipo : TipoModificacao.values()) {
			assertEquals(2, contagem.getOrDefault(tipo, 0), "duas cópias provisórias por tipo: " + tipo);
		}
		assertEquals("1", catalogo.parametrosModificacao(TipoModificacao.DORMITORIOS_EXTRAS)
				.get("incremento-tripulacao"));
		assertEquals("3", catalogo.parametrosModificacao(TipoModificacao.CASCO_REFORCADO)
				.get("custo-reativacao"));
	}

	@Test
	void armasEspeciaisTranscritasMantemPlaceholderEClassificacaoDoTipo() {
		var armas = catalogo.cartas(TipoCarta.ARMA_ESPECIAL);
		assertEquals(12, armas.size());
		var contagem = new java.util.EnumMap<ArmasEspeciais.Tipo, Integer>(ArmasEspeciais.Tipo.class);
		for (int i = 0; i < armas.size(); i++) {
			Carta carta = armas.get(i);
			assertEquals("CARTA-ARMA_ESPECIAL-" + String.format("%02d", i + 1), carta.id());
			assertFalse(carta.placeholder(), "carta consolidada não segue placeholder: " + carta.id());
			assertFalse(carta.detalhes().placeholder(), "detalhes consolidados não seguem placeholder: " + carta.id());
			assertFalse(carta.efeitoResolvido());
			assertTrue(carta.detalhes().possuiEfeitoConfirmado());
			ArmasEspeciais.Tipo tipo = ArmasEspeciais.classificarEstruturado(carta).orElseThrow();
			assertEquals(tipo, ArmasEspeciais.classificar(carta).orElseThrow());
			assertTrue(ArmasEspeciais.possuiDadosProvisorios(carta));
			assertEquals(tipo.rotulo(), carta.detalhes().nome());
			assertEquals(tipo.name(), carta.detalhes().tipoArma());
			assertEquals(tipo.name(), carta.detalhes().efeito().codigo());
			contagem.merge(tipo, 1, Integer::sum);
			assertFalse(carta.detalhes().metadado("confirmacao-pendente").isBlank(),
					"pendências individuais preservadas: " + carta.id());
			assertFalse(carta.detalhes().metadado("copia").isBlank(), "cópia registrada: " + carta.id());
			assertFalse(carta.detalhes().metadado("gatilho").isBlank(), "gatilho registrado: " + carta.id());
		}
		for (ArmasEspeciais.Tipo tipo : ArmasEspeciais.Tipo.values()) {
			assertEquals(4, contagem.getOrDefault(tipo, 0),
					"quatro cópias provisórias por tipo (hipótese de transcrição): " + tipo);
		}
	}

	@Test
	void perfilProvisorioMantemPlaceholdersEPericiasJogaveis() {
		Catalogo provisorio = CatalogoXml.carregarProvisorio();
		assertEquals(0, provisorio.totalPlaceholders());
		assertFalse(provisorio.capitaes().stream().anyMatch(Capitao::placeholder));
		assertTrue(provisorio.capitaes().stream().allMatch(capitao -> !capitao.pericias()
				.equals(Pericias.desconhecidas())),
				"perfil provisório mantém os valores provisórios de capitaes.md sem afirmá-los oficiais");
		assertEquals(catalogo.capitaes().get(0).pericias(), provisorio.capitaes().get(0).pericias());
		assertEquals(catalogo.cartas().size(), provisorio.cartas().size());
	}

	@Test
	void listasEMapasDoCatalogoSaoImutaveis() {
		assertThrows(UnsupportedOperationException.class, () -> catalogo.capitaes().clear());
		assertThrows(UnsupportedOperationException.class, () -> catalogo.navios().clear());
		assertThrows(UnsupportedOperationException.class, () -> catalogo.cartas().clear());
		assertThrows(UnsupportedOperationException.class, () -> catalogo.fichas().clear());
		assertThrows(UnsupportedOperationException.class,
				() -> catalogo.quantidadesOficiaisCartas().put(TipoCarta.EVENTO, 1));
		assertThrows(UnsupportedOperationException.class,
				() -> catalogo.quantidadesOficiaisFichas().put(TipoFicha.DEMANDA, 1));
	}
}
