package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Transcrição provisória da Sessão 05 (CM-04, CM-12, IM-17, IM-18, IM-20, IM-21) e bloqueios mantidos. */
class CatalogoSessao05Test {

	private static Catalogo catalogoComFichas(String xml) {
		ClassLoader base = CatalogoSessao05Test.class.getClassLoader();
		ClassLoader custom = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/fichas.xml".equals(name)) {
					return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(custom);
	}

	private static Carta carta(Catalogo catalogo, TipoCarta tipo, String id) {
		return catalogo.cartas(tipo).stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
	}

	private static void exigirConsolidado(Carta carta) {
		assertFalse(carta.placeholder(), "carta oficial consolidada: " + carta.id());
		assertFalse(carta.detalhes().placeholder(), "detalhes consolidados: " + carta.id());
		assertFalse(carta.efeitoResolvido());
		assertTrue(carta.detalhes().possuiEfeitoConfirmado(), "efeito confirmado: " + carta.id());
		assertFalse(carta.detalhes().nome().isBlank(), "título transcrito: " + carta.id());
		assertFalse(carta.detalhes().efeito().codigo().isBlank(), "código de efeito pendente: " + carta.id());
		assertNotNull(carta.detalhes().metadado("confirmacao-pendente"), "pendência registrada: " + carta.id());
		assertFalse(carta.detalhes().metadado("posicao-carta").isBlank(),
				"posição da carta para conferência: " + carta.id());
	}

	private static List<String> chaves(Carta carta) {
		return carta.detalhes().evento().ativacoes().stream()
				.map(ativacao -> ativacao.categoria() == CategoriaNpc.NAVAL
						? "NAVAL:" + ativacao.nacao().name() + ":" + ativacao.direcao().name()
						: "PIRATA:" + ativacao.embarcacao().name() + ":" + ativacao.direcao().name())
				.toList();
	}

	@Test
	void carregaDezesseisEventosE18NpcsComoPlaceholdersComEfeitosProvisorios() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<Carta> cartas = catalogo.cartas(TipoCarta.EVENTO);

		assertEquals(34, cartas.size());
		long eventos = cartas.stream().filter(carta -> carta.detalhes().evento().entradaNpc() == null).count();
		long npcs = cartas.stream().filter(carta -> carta.detalhes().evento().entradaNpc() != null).count();
		assertEquals(16, eventos, "16 cartas de evento E01..E16");
		assertEquals(18, npcs, "18 cartas de capitães NPC N01..N18");

		for (Carta carta : cartas) {
			exigirConsolidado(carta);
			Evento evento = new Evento(carta);
			assertFalse(evento.placeholder());
			assertTrue(evento.confirmado());
			assertTrue(evento.efeitoProvisorioAplicavel(), "dados estruturados permitem aplicar provisoriamente: " + carta.id());
			if (carta.id().startsWith("CARTA-EVENTO-")) {
				assertEquals(3, evento.ativacoes().size(),
						"evento transcreve os três ícones da esquerda para a direita: " + carta.id());
				assertTrue(evento.entradaNpc().isEmpty());
				assertNotNull(evento.momento(), "momento provisório documentado: " + carta.id());
			} else {
				assertTrue(evento.ativacoes().isEmpty(), carta.id());
				assertTrue(evento.entradaNpc().isPresent(), "dados do NPC disponíveis para entrada provisória: " + carta.id());
				assertEquals(MomentoEvento.FIM_DA_RODADA, evento.momento());
			}
		}

		Carta guerra = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-01");
		assertEquals("Guerra e paz", guerra.detalhes().nome());
		assertEquals(EfeitoCarta.GUERRA_E_PAZ, guerra.detalhes().efeito().codigo());
		assertEquals(MomentoEvento.IMEDIATO, guerra.detalhes().evento().momento());

		Carta clemencia = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-03");
		assertEquals("Clemência", clemencia.detalhes().nome());
		assertEquals(EfeitoCarta.CLEMENCIA, clemencia.detalhes().efeito().codigo());
		assertEquals(MomentoEvento.DURANTE_TURNOS, clemencia.detalhes().evento().momento());
		assertTrue(clemencia.detalhes().metadado("confirmacao-pendente").contains("momento-pagamento"));

		Carta sanJuan = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-05");
		assertEquals(EfeitoCarta.ATAQUE_SAN_JUAN, sanJuan.detalhes().efeito().codigo());
		assertEquals("P08", sanJuan.detalhes().local());
		assertEquals("San Juan", catalogo.mapa().portosPorId().get("P08").porto());
		assertTrue(sanJuan.detalhes().metadado("confirmacao-pendente").contains("duracao-controle"));

		Carta muitoQuieto = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-06");
		assertEquals(EfeitoCarta.MUITO_QUIETO, muitoQuieto.detalhes().efeito().codigo());
		assertTrue(muitoQuieto.detalhes().metadado("confirmacao-pendente").contains("eventos-aninhados"));

		Carta praga = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-09");
		assertEquals(EfeitoCarta.PRAGA, praga.detalhes().efeito().codigo());
		assertEquals("4", praga.detalhes().evento().parametro("fichas"));
		assertTrue(praga.detalhes().metadado("confirmacao-pendente").contains("porto-bloqueado-tripulacao-destruida"));
	}

	@Test
	void ordemDosIconesEParametrosDeTodosOsEventosSaoTranscritos() {
		Catalogo catalogo = CatalogoXml.carregar();
		Map<String, List<String>> esperado = new LinkedHashMap<>();
		esperado.put("CARTA-EVENTO-01", List.of("NAVAL:FRANCA:LESTE", "NAVAL:INGLATERRA:OESTE",
				"PIRATA:ESCUNA:NORTE"));
		esperado.put("CARTA-EVENTO-02", List.of("PIRATA:ESCUNA:NORTE", "NAVAL:ESPANHA:SUL",
				"NAVAL:FRANCA:LESTE"));
		esperado.put("CARTA-EVENTO-03", List.of("PIRATA:FRAGATA:NORTE", "NAVAL:HOLANDA:SUL",
				"NAVAL:INGLATERRA:LESTE"));
		esperado.put("CARTA-EVENTO-04", List.of("NAVAL:INGLATERRA:LESTE", "NAVAL:ESPANHA:OESTE",
				"PIRATA:FRAGATA:NORTE"));
		esperado.put("CARTA-EVENTO-05", List.of("PIRATA:ESCUNA:LESTE", "NAVAL:ESPANHA:OESTE",
				"NAVAL:INGLATERRA:NORTE"));
		esperado.put("CARTA-EVENTO-06", List.of("PIRATA:FRAGATA:LESTE", "NAVAL:HOLANDA:OESTE",
				"NAVAL:ESPANHA:NORTE"));
		esperado.put("CARTA-EVENTO-07", List.of("NAVAL:FRANCA:OESTE", "NAVAL:HOLANDA:NORTE",
				"PIRATA:ESCUNA:SUL"));
		esperado.put("CARTA-EVENTO-08", List.of("PIRATA:FRAGATA:SUL", "NAVAL:HOLANDA:LESTE",
				"NAVAL:FRANCA:OESTE"));
		esperado.put("CARTA-EVENTO-09", List.of("PIRATA:ESCUNA:SUL", "NAVAL:ESPANHA:LESTE",
				"NAVAL:HOLANDA:OESTE"));
		esperado.put("CARTA-EVENTO-10", List.of("NAVAL:INGLATERRA:OESTE", "NAVAL:FRANCA:NORTE",
				"PIRATA:FRAGATA:SUL"));
		esperado.put("CARTA-EVENTO-11", List.of("PIRATA:ESCUNA:OESTE", "NAVAL:ESPANHA:NORTE",
				"NAVAL:INGLATERRA:SUL"));
		esperado.put("CARTA-EVENTO-12", List.of("PIRATA:FRAGATA:OESTE", "NAVAL:HOLANDA:NORTE",
				"NAVAL:ESPANHA:SUL"));
		esperado.put("CARTA-EVENTO-13", List.of("NAVAL:FRANCA:NORTE", "NAVAL:HOLANDA:SUL",
				"PIRATA:ESCUNA:LESTE"));
		esperado.put("CARTA-EVENTO-14", List.of("NAVAL:INGLATERRA:NORTE", "NAVAL:FRANCA:SUL",
				"PIRATA:FRAGATA:LESTE"));
		esperado.put("CARTA-EVENTO-15", List.of("NAVAL:INGLATERRA:SUL", "NAVAL:HOLANDA:LESTE",
				"PIRATA:FRAGATA:OESTE"));
		esperado.put("CARTA-EVENTO-16", List.of("NAVAL:FRANCA:SUL", "NAVAL:ESPANHA:LESTE",
				"PIRATA:ESCUNA:OESTE"));

		for (Map.Entry<String, List<String>> entrada : esperado.entrySet()) {
			Carta carta = carta(catalogo, TipoCarta.EVENTO, entrada.getKey());
			assertEquals(entrada.getValue(), chaves(carta),
					"ordem das ativações da esquerda para a direita: " + entrada.getKey());
		}

		Map<String, Integer> intensidades = Map.of("CARTA-EVENTO-11", 1, "CARTA-EVENTO-15", 2,
				"CARTA-EVENTO-12", 3, "CARTA-EVENTO-14", 4, "CARTA-EVENTO-13", 5);
		intensidades.forEach((id, intensidade) -> {
			Carta tempestade = carta(catalogo, TipoCarta.EVENTO, id);
			assertEquals(EfeitoCarta.TEMPESTADE, tempestade.detalhes().efeito().codigo());
			assertEquals(String.valueOf(intensidade), tempestade.detalhes().evento().parametro("intensidade"));
			assertTrue(tempestade.detalhes().metadado("confirmacao-pendente").contains("imunidades-vs-reducao"));
		});

		Carta forteNoCrime = carta(catalogo, TipoCarta.EVENTO, "CARTA-EVENTO-10");
		assertEquals(EfeitoCarta.FORTE_NO_CRIME, forteNoCrime.detalhes().efeito().codigo());
		assertEquals("Forte no crime", forteNoCrime.detalhes().nome());
	}

	@Test
	void cartasDeNpcTrazemCapitaoEmbarcacaoZonaEAtributosPendentes() {
		Catalogo catalogo = CatalogoXml.carregar();
		Map<String, ZonaMapa> zonas = catalogo.mapa().porId();

		for (int numero = 1; numero <= 18; numero++) {
			Carta carta = carta(catalogo, TipoCarta.EVENTO, String.format("CARTA-NPC-%02d", numero));
			exigirConsolidado(carta);
			EntradaNpc entrada = carta.detalhes().evento().entradaNpc();
			assertNotNull(entrada, "entrada de NPC transcrita: " + carta.id());
			assertEquals(EfeitoCarta.NPC_ENTRADA, carta.detalhes().efeito().codigo());
			assertFalse(entrada.placeholder(), "entrada de NPC consolidada: " + carta.id());
			assertEquals(0, entrada.rodada(), "rodada indicada na carta ainda não foi confirmada: " + carta.id());
			assertTrue(zonas.containsKey(entrada.zonaId()), "zona de entrada deve existir no mapa: " + carta.id());
			assertTrue(entrada.pericias().navegacao() > 0 && entrada.pericias().rastrear() > 0
					&& entrada.pericias().lideranca() > 0, "três atributos impressos: " + carta.id());
			assertTrue(carta.detalhes().metadado("confirmacao-pendente").contains("pilha-oficial"),
					"pilha oficial pendente: " + carta.id());
			assertTrue(carta.detalhes().metadado("confirmacao-pendente").contains("momento-retorno-apos-derrota"));
			if (entrada.categoria() == CategoriaNpc.NAVAL) {
				assertEquals(TipoNavio.FRAGATA, entrada.embarcacao());
				assertTrue(entrada.nacao() != Nacao.DESCONHECIDA);
				assertNotNull(carta.detalhes().metadado("regra-especial"),
						"regra especial de rastrear por recompensa documentada: " + carta.id());
			} else {
				assertEquals(Nacao.DESCONHECIDA, entrada.nacao());
				assertTrue(entrada.embarcacao() == TipoNavio.ESCUNA || entrada.embarcacao() == TipoNavio.FRAGATA);
			}
		}

		Carta n01 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-01");
		EntradaNpc almonde = n01.detalhes().evento().entradaNpc();
		assertEquals("N01", almonde.id());
		assertEquals("Philip van Almonde", almonde.capitao());
		assertEquals(CategoriaNpc.NAVAL, almonde.categoria());
		assertEquals(Nacao.HOLANDA, almonde.nacao());
		assertEquals("Z12", almonde.zonaId());
		assertEquals("Curaçao", zonas.get("Z12").nome());
		assertEquals(new Pericias(3, 3, 2, 0), almonde.pericias());

		Carta n04 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-04");
		EntradaNpc barbaNegra = n04.detalhes().evento().entradaNpc();
		assertEquals("Barba Negra", barbaNegra.capitao());
		assertEquals(CategoriaNpc.PIRATA, barbaNegra.categoria());
		assertEquals(TipoNavio.FRAGATA, barbaNegra.embarcacao());
		assertEquals("Z09", barbaNegra.zonaId());
		assertEquals(new Pericias(3, 3, 3, 0), barbaNegra.pericias());

		Carta n12 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-12");
		assertEquals("Blas de Lezo y Olavarrieta", n12.detalhes().evento().entradaNpc().capitao());
		assertEquals(Nacao.ESPANHA, n12.detalhes().evento().entradaNpc().nacao());
		assertEquals("Caracas", zonas.get("Z11").nome());
		assertEquals(new Pericias(2, 3, 4, 0), n12.detalhes().evento().entradaNpc().pericias());

		Carta n16 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-16");
		assertEquals(new Pericias(4, 1, 2, 0), n16.detalhes().evento().entradaNpc().pericias());
		assertEquals("Old Providence", zonas.get("Z03").nome());
	}

	@Test
	void divergenciaLaurensDeGraafPreservadaComIdsEAtributosDistintos() {
		Catalogo catalogo = CatalogoXml.carregar();
		Carta n05 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-05");
		Carta n09 = carta(catalogo, TipoCarta.EVENTO, "CARTA-NPC-09");
		EntradaNpc laurensCuracao = n05.detalhes().evento().entradaNpc();
		EntradaNpc laurensNassau = n09.detalhes().evento().entradaNpc();

		assertEquals("Laurens de Graaf", laurensCuracao.capitao());
		assertEquals("Laurens de Graaf", laurensNassau.capitao());
		assertEquals("N05", laurensCuracao.id());
		assertEquals("N09", laurensNassau.id());
		assertEquals(TipoNavio.ESCUNA, laurensCuracao.embarcacao());
		assertEquals(TipoNavio.ESCUNA, laurensNassau.embarcacao());
		assertEquals("Z12", laurensCuracao.zonaId());
		assertEquals("Z01", laurensNassau.zonaId());
		assertEquals(new Pericias(3, 1, 3, 0), laurensCuracao.pericias());
		assertEquals(new Pericias(3, 2, 2, 0), laurensNassau.pericias());
		assertTrue(n05.detalhes().metadado("confirmacao-pendente").contains("identidade-laurens-de-graaf"));
		assertTrue(n09.detalhes().metadado("confirmacao-pendente").contains("identidade-laurens-de-graaf"));
	}

	@Test
	void eventoDoCatalogoOficialAplicaEfeitoProvisorioENovaRodadaCompraOutroEvento() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-05", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));

		partida.rodada();

		Partida.ResolucaoEvento resolucao = partida.ultimaResolucaoEvento().orElseThrow();
		assertFalse(resolucao.placeholderBloqueado());
		assertTrue(resolucao.confirmado());
		assertTrue(resolucao.aplicado());
		assertEquals("CARTA-EVENTO-01", resolucao.eventoId());
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals("J1", partida.jogadorAtivo());

		assertTrue(partida.aplicarComando("J1", 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build()).aplicado());

		assertEquals(2, partida.rodada());
		assertEquals("CARTA-EVENTO-02", partida.eventoAtual().orElseThrow().id());
		assertEquals(2, partida.resolucoesEvento().size());
		assertFalse(partida.resolucoesEvento().get(1).placeholderBloqueado());
		assertTrue(partida.resolucoesEvento().get(1).aplicado());
		assertEquals("CARTA-EVENTO-02", partida.resolucoesEvento().get(1).eventoId());
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
	}

	@Test
	void cartaNpcDoCatalogoOficialEntraNoFimDaRodadaComEfeitoProvisorio() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		for (int i = 0; i < 16; i++) {
			assertTrue(preparacao.comprarCarta(TipoCarta.EVENTO).isPresent());
		}
		Partida partida = new Partida("M-05B", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));

		partida.rodada();

		assertEquals("CARTA-NPC-01", partida.eventoAtual().orElseThrow().id());
		Partida.ResolucaoEvento resolucao = partida.ultimaResolucaoEvento().orElseThrow();
		assertFalse(resolucao.placeholderBloqueado());
		assertTrue(resolucao.aplicado());
		assertTrue(partida.npcPorId("N01").isEmpty(), "NPC entra apenas ao final da rodada");

		assertTrue(partida.aplicarComando("J1", 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build()).aplicado());
		assertTrue(partida.aplicarComando("J2", 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build()).aplicado());

		assertEquals(2, partida.rodada());
		assertEquals("Z12", partida.npcPorId("N01").orElseThrow().zonaId());
	}

	@Test
	void fichasDeMercadorSeguemDezessetePlaceholdersComRevelacaoPelaZona() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<Ficha> mercadores = catalogo.fichas(TipoFicha.MERCADOR);

		assertEquals(17, mercadores.size());
		for (int i = 0; i < mercadores.size(); i++) {
			Ficha mercador = mercadores.get(i);
			assertEquals("FICHA-MERCADOR-" + String.format("%02d", i + 1), mercador.id());
			assertFalse(mercador.placeholder(), "CM-12 consolidada: " + mercador.id());
			assertFalse(mercador.nacionalidadeConhecida(), "nacionalidade impressa não conferida: " + mercador.id());
			assertFalse(mercador.descricao().contains("[placeholder]"), mercador.id());
			assertTrue(FichaMercador.revelaNacionalidadePelaZona(mercador),
					"revelação provisória pela zona registrada: " + mercador.id());
			assertTrue(FichaMercador.possuiPendencia(mercador, "nacionalidade"),
					"pendência de nacionalidade preservada: " + mercador.id());
			assertNull(mercador.metadado("efeito"), "nenhum efeito inventado: " + mercador.id());
		}
		assertTrue(FichaMercador.efeitoProvisorioAplicavel(mercadores.get(0), Nacao.INGLATERRA),
				"revelação pela zona abre o encontro provisório");
		assertFalse(FichaMercador.efeitoProvisorioAplicavel(mercadores.get(0), Nacao.DESCONHECIDA),
				"zona sem nacionalidade mantém o encontro bloqueado");
		assertFalse(catalogo.contemPlaceholders());
	}

	@Test
	void fichasDeRecompensaSeguemVintePlaceholdersComDadosMinimos() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<Ficha> recompensas = catalogo.fichas(TipoFicha.RECOMPENSA);

		assertEquals(20, recompensas.size());
		Map<String, Integer> porNacao = new LinkedHashMap<>();
		Map<String, Integer> porPosicao = new LinkedHashMap<>();
		for (int i = 0; i < recompensas.size(); i++) {
			Ficha ficha = recompensas.get(i);
			assertEquals("FICHA-RECOMPENSA-" + String.format("%02d", i + 1), ficha.id(),
					"ids estáveis das 20 fichas");
			assertFalse(ficha.placeholder(), "CM-13 consolidada: " + ficha.id());
			assertTrue(FichaRecompensa.dadosMinimos(ficha), "dados mínimos provisórios: " + ficha.id());
			assertTrue(FichaRecompensa.possuiPendencia(ficha, "trilhas"),
					"pendência de trilha preservada: " + ficha.id());
			assertTrue(FichaRecompensa.possuiPendencia(ficha, "valores"),
					"pendência de valores preservada: " + ficha.id());
			assertEquals(Integer.valueOf(5), ficha.valor());
			porNacao.merge(FichaRecompensa.nacao(ficha).orElseThrow().name(), 1, Integer::sum);
			porPosicao.merge(ficha.posicao(), 1, Integer::sum);
		}
		assertEquals(Map.of("ESPANHA", 5, "INGLATERRA", 5, "FRANCA", 5, "HOLANDA", 5), porNacao,
				"cinco fichas por nação");
		for (int nivel = 1; nivel <= 5; nivel++) {
			assertEquals(4, porPosicao.get("TRILHA-" + nivel), "uma ficha por nação na posição TRILHA-" + nivel);
		}
		assertFalse(catalogo.contemPlaceholders());
	}

	@Test
	void recusaFichaDeRecompensaComNacaoInvalidaOuDivergente() {
		String invalida = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-recompensa-invalida">
					<familia tipo="RECOMPENSA" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-RECOMPENSA-X" data-placeholder="true">
							<descricao>Ficha com nação inválida</descricao>
							<posicao>TRILHA-1</posicao>
							<valor>5</valor>
							<meta nome="nacao" valor="ATLANTIDA" />
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroNacao = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(invalida));
		assertTrue(erroNacao.getMessage().contains("Nacionalidade inválida na ficha de recompensa"));

		String divergente = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-recompensa-divergente">
					<familia tipo="RECOMPENSA" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-RECOMPENSA-Y" data-placeholder="true">
							<descricao>Ficha com nações divergentes</descricao>
							<nacionalidade>ESPANHA</nacionalidade>
							<posicao>TRILHA-1</posicao>
							<valor>5</valor>
							<meta nome="nacao" valor="INGLATERRA" />
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroDivergente = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(divergente));
		assertTrue(erroDivergente.getMessage().contains("declara nacionalidades divergentes"));
	}

	@Test
	void recusaFichaDeMercadorComRevelacaoInvalidaOuConflitante() {
		String revelacaoInvalida = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-mercador-invalido">
					<familia tipo="MERCADOR" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-MERCADOR-X" data-placeholder="true">
							<descricao>Ficha com revelação inválida</descricao>
							<meta nome="nacionalidade-revelacao" valor="baralho" />
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroRevelacao = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(revelacaoInvalida));
		assertTrue(erroRevelacao.getMessage().contains("Revelação de nacionalidade inválida"));

		String conflitante = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-mercador-conflitante">
					<familia tipo="MERCADOR" quantidade-oficial="1" data-placeholder="true">
						<item id="FICHA-MERCADOR-Y" data-placeholder="true">
							<descricao>Ficha com nacionalidade e revelação pela zona</descricao>
							<nacionalidade>ESPANHA</nacionalidade>
							<meta nome="nacionalidade-revelacao" valor="zona" />
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erroConflito = assertThrows(IllegalStateException.class,
				() -> catalogoComFichas(conflitante));
		assertTrue(erroConflito.getMessage().contains("ao mesmo tempo"));
	}
}
