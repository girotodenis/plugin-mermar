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
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class AtaqueMercanteTrocaCargaCompletoTest {

	private static Partida.ResultadoComando enviar(Partida partida, ObjetoJson comando) {
		return partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1, comando);
	}

	private static Partida.DecisaoPendente resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		assertTrue(enviar(partida, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
		return decisao;
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	@Test
	void cartaDeGloriaRepeteDadosSelecionadosAntesDaConversaoDeArmas() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.DOIS, FaceDado.SUCESSO_1);
		Partida partida = FixtureFase09.partida(dado,
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(2),
				FixtureFase09.CargaTeste.simples(3));
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-29")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.registrarMovimento("J1", "Z01", "");
		enviar(partida, rastrear("MERCADOR-Z01"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_NAVEGACAO_"));
		assertEquals(List.of(0, 1, 2), janela.dadosSelecionaveis());
		ObjetoJson resposta = ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", janela.id()).put("opcao", carta.id())
				.put("dados", ListaJson.of(new NumeroJson(BigDecimal.ZERO))).build();
		assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J2",
				partida.ultimaSequencia("J2") + 1, resposta));
		assertEquals(janela.id(), partida.decisaoPendente().id());
		ObjetoJson indiceInvalido = ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", janela.id()).put("opcao", carta.id())
				.put("dados", ListaJson.of(new NumeroJson(BigDecimal.TEN))).build();
		assertThrows(RegraJogoException.class, () -> enviar(partida, indiceInvalido));
		assertTrue(partida.preparacao().cartasGloria("J1").contains(carta));
		assertEquals(janela.id(), partida.decisaoPendente().id());
		assertTrue(enviar(partida, resposta).aplicado());
		assertFalse(partida.preparacao().cartasGloria("J1").contains(carta));
		TestePericia novo = partida.testesPericia().stream()
				.filter(teste -> Partida.CONTEXTO_ATAQUE_MERCANTE.equals(teste.contexto()))
				.reduce((anterior, atual) -> atual).orElseThrow();
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.DOIS),
				novo.rolagem().dados());
		assertEquals(2, partida.visaoPublicaPara("J1").paraJson().getObject("ataqueMercante").orElseThrow()
				.getNumber("sucessosRestantes").orElseThrow().intValue());
		assertTrue(partida.decisaoPendente().id().startsWith("MERCANTE_CARGA_"));
	}

	@Test
	void recusarCartaMantemMaoETesteOriginal() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(2),
				FixtureFase09.CargaTeste.simples(3));
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-54")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.registrarMovimento("J1", "Z01", "");
		enviar(partida, rastrear("MERCADOR-Z01"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		int testesAntes = partida.testesPericia().size();
		resolver(partida, Partida.OPCAO_NAO_USAR);
		assertTrue(partida.preparacao().cartasGloria("J1").contains(carta));
		assertEquals(testesAntes, partida.testesPericia().size());
		assertTrue(partida.decisaoPendente().id().startsWith("MERCANTE_CARGA_"));
	}

	@Test
	void cartasCancelamImpactoEFugaAntesDaResolucaoDoAtaque() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 4, 0, 0, 2, 0, 0),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
		List<Carta> cartas = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> List.of("CARTA-GLORIA-14", "CARTA-GLORIA-32").contains(carta.id())).toList();
		cartas.forEach(carta -> partida.preparacao().adicionarCartaGloria("J1", carta));
		partida.registrarMovimento("J1", "Z01", "");
		enviar(partida, rastrear("MERCADOR-Z01"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"));
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-14@MASTROS"));
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-32@FUGA"));
		assertFalse(janela.opcoes().contains("CARTA-GLORIA-14@FUGA"));
		assertEquals(0, partida.dano("J1", LocalImpacto.MASTROS));
		ObjetoJson invalido = ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", janela.id()).put("opcao", "CARTA-GLORIA-14@FUGA").build();
		assertThrows(RegraJogoException.class, () -> enviar(partida, invalido));
		assertEquals(janela.id(), partida.decisaoPendente().id());
		resolver(partida, "CARTA-GLORIA-14@MASTROS");
		ObjetoJson ataque = partida.visaoPublicaPara("J1").paraJson().getObject("ataqueMercante").orElseThrow();
		assertEquals(1, ataque.getObject("impactosCancelados").orElseThrow()
				.getNumber("MASTROS").orElseThrow().intValue());
		assertEquals(0, partida.dano("J1", LocalImpacto.MASTROS));
		ObjetoJson confirmarFuga = ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id()).put("opcao", "CARTA-GLORIA-32@FUGA").build();
		long sequencia = partida.ultimaSequencia("J1") + 1;
		assertTrue(partida.aplicarComando("J1", sequencia, confirmarFuga).aplicado());
		assertTrue(partida.aplicarComando("J1", sequencia, confirmarFuga).duplicado());
		assertEquals(1, partida.dano("J1", LocalImpacto.MASTROS));
		assertEquals(19, partida.ouro("J1"), "cancelar fuga permite receber o saque");
		assertTrue(partida.preparacao().cartasGloria("J1").isEmpty());
		assertNull(partida.decisaoPendente());
		assertTrue(partida.eventos().stream().filter(evento -> "ATAQUE_MERCANTE".equals(evento.acao()))
				.anyMatch(evento -> evento.detalhePublico().contains("fuga 3")));
	}

	@Test
	void recusarCancelamentoMantemCartaEAplicaIcones() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(1, 0, 0, 0, 1, 0, 0),
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(1));
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-27")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.registrarMovimento("J1", "Z01", "");
		enviar(partida, rastrear("MERCADOR-Z01"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertTrue(partida.decisaoPendente().opcoes().contains("CARTA-GLORIA-27@MASTROS"));
		resolver(partida, Partida.OPCAO_NAO_USAR);
		assertTrue(partida.preparacao().cartasGloria("J1").contains(carta));
		assertEquals(1, partida.dano("J1", LocalImpacto.MASTROS));
	}

	@Test
	void semIconeElegivelNaoAbreJanelaNemConsomeCarta() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(1),
				FixtureFase09.CargaTeste.simples(1));
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-34")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.registrarMovimento("J1", "Z01", "");
		enviar(partida, rastrear("MERCADOR-Z01"));
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria("J1").contains(carta));
	}

	@Test
	void cartasDeImpactoEFugaOferecemSomenteSeusAlvosLegais() {
		for (String id : List.of("14", "27", "31", "32", "33", "34", "35")) {
			Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
					new FixtureFase09.CargaTeste(1, 1, 0, 0, 1, 0, 0),
					FixtureFase09.CargaTeste.simples(1), FixtureFase09.CargaTeste.simples(1));
			String cartaId = "CARTA-GLORIA-" + id;
			Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
					.filter(item -> item.id().equals(cartaId)).findFirst().orElseThrow();
			partida.preparacao().adicionarCartaGloria("J1", carta);
			partida.registrarMovimento("J1", "Z01", "");
			enviar(partida, rastrear("MERCADOR-Z01"));
			resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
			boolean cancelaFuga = "32".equals(id) || "34".equals(id);
			String alvo = cancelaFuga ? "FUGA" : "MASTROS";
			String outro = cancelaFuga ? "MASTROS" : "FUGA";
			assertTrue(partida.decisaoPendente().opcoes().contains(cartaId + "@" + alvo), cartaId);
			assertFalse(partida.decisaoPendente().opcoes().contains(cartaId + "@" + outro), cartaId);
			resolver(partida, cartaId + "@" + alvo);
			assertEquals(cancelaFuga ? 1 : 0, partida.dano("J1", LocalImpacto.MASTROS), cartaId);
			assertFalse(partida.preparacao().cartasGloria("J1").contains(carta), cartaId);
		}
	}

	@Test
	void trocaTabacoPorCacauAplicaImpactosPermiteEscolherRumESaqueiaDezOurosUmaVez() {
		Dado dado = Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS);
		Partida partida = FixtureFase09.partida(dado,
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 1, 0, 0, "ESPECIARIAS"),
				new FixtureFase09.CargaTeste(3, 1, 0, 0, 0, 0, 0, "RUM"),
				new FixtureFase09.CargaTeste(2, 0, 0, 0, 0, 0, 1, "TABACO"),
				new FixtureFase09.CargaTeste(5, 0, 0, 1, 0, 0, 0, "CACAU"));

		assertEquals(4, partida.preparacao().navio("J1").manobrabilidade());
		assertEquals(10, partida.ouro("J1"));
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente troca = partida.decisaoPendente();
		assertNotNull(troca);
		assertEquals(1, partida.visaoPublicaPara("J1").paraJson()
				.getObject("ataqueMercante").orElseThrow()
				.getNumber("sucessosRestantes").orElseThrow().intValue());
		assertTrue(troca.opcoes().contains(Partida.OPCAO_TROCAR_CARGA + "CARGA-03"));
		resolver(partida, Partida.OPCAO_TROCAR_CARGA + "CARGA-03");

		Partida.DecisaoPendente escolhaCarga = partida.decisaoPendente();
		assertNotNull(escolhaCarga);
		assertTrue(escolhaCarga.id().startsWith("MERCANTE_MANTER_CARGA_"));
		assertEquals(List.of(
				Partida.OPCAO_MANTER_CARGAS + "CARGA-01",
				Partida.OPCAO_MANTER_CARGAS + "CARGA-02",
				Partida.OPCAO_MANTER_CARGAS + "CARGA-04"), escolhaCarga.opcoes());
		ObjetoJson ataqueDuranteEscolha = partida.visaoPublicaPara("J1").paraJson()
				.getObject("ataqueMercante").orElseThrow();
		assertEquals(0, ataqueDuranteEscolha.getNumber("sucessosRestantes").orElseThrow().intValue(),
				"um sucesso habilita exatamente uma operação de carga");
		assertEquals(List.of("CARGA-01", "CARGA-02", "CARGA-04"),
				ataqueDuranteEscolha.getArray("cartas").orElseThrow().values().stream()
						.map(valor -> ((ObjetoJson) valor).getString("id").orElse(""))
						.toList());
		assertEquals(1, partida.capacidadeCarga("J1"), "o impacto em Carga reduz a capacidade imediatamente");
		assertEquals(1, partida.dano("J1", LocalImpacto.MASTROS));
		assertEquals(1, partida.dano("J1", LocalImpacto.CARGA));
		assertEquals(0, partida.dano("J1", LocalImpacto.CANHOES),
				"o ícone de Canhões da carta trocada não é aplicado");

		long sequencia = partida.ultimaSequencia("J1") + 1;
		ObjetoJson confirmarRum = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", escolhaCarga.id())
				.put("opcao", Partida.OPCAO_MANTER_CARGAS + "CARGA-02")
				.build();
		assertTrue(partida.aplicarComando("J1", sequencia, confirmarRum).aplicado());
		assertTrue(partida.aplicarComando("J1", sequencia, confirmarRum).duplicado());

		assertNull(partida.decisaoPendente());
		assertEquals(20, partida.ouro("J1"), "10 iniciais + 10 de saque, sem duplicação no replay");
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.registrosGloriaDe("J1").isEmpty());
		assertTrue(partida.preparacao().cartasGloria("J1").isEmpty());
		assertEquals(List.of(new Carga("CARGA-02", "RUM")),
				partida.carga("J1"), "Rum é a única carga mantida após a redução de capacidade");
		assertEquals(3, partida.preparacao().cargaNoDescarte(),
				"Tabaco trocado, Especiarias e Cacau não mantidos vão ao descarte");
		assertEquals(64, partida.preparacao().cartasCargaRestantes()
				+ partida.preparacao().cargaNoDescarte() + partida.carga("J1").size(),
				"cartas permanecem contabilizadas entre baralho, descarte e porão");

		assertTrue(partida.visaoPublicaPara("J1").paraJson().getObject("ataqueMercante").isEmpty(),
				"buffer das cartas reveladas é limpo ao concluir");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("ataqueMercante").isEmpty());
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
				.reduce((anterior, atual) -> atual)
				.orElseThrow();
		assertTrue(evento.detalhePublico().contains("SAQUE com sucesso, 10 ouros"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("fuga 1 (manobrabilidade 4)"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("MASTROS+1"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("CARGA+1"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains(
				"trocada TABACO (CARGA-03) por CACAU (CARGA-04)"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("cargas mantidas: RUM"), evento.detalhePublico());
		assertFalse(evento.detalhePublico().contains("CANHOES+1"), evento.detalhePublico());
	}
}
