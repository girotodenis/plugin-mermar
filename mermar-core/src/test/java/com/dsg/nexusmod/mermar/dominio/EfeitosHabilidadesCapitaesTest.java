package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Exercita os efeitos das habilidades especiais usando os capitães do catálogo
 * oficial (CAP-01..CAP-16): as nove habilidades aplicáveis provisoriamente
 * alteram a partida e as sete pendentes permanecem bloqueadas com motivo.
 */
class EfeitosHabilidadesCapitaesTest {

	private static final Map<String, String> HABILIDADE_POR_CAPITAO = Map.ofEntries(
			Map.entry("CAP-01", HabilidadeCapitao.MODIFICACOES_POR_UM_OURO),
			Map.entry("CAP-02", HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS),
			Map.entry("CAP-03", HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES),
			Map.entry("CAP-04", HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL),
			Map.entry("CAP-05", HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS),
			Map.entry("CAP-06", HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA),
			Map.entry("CAP-07", "REPETIR_SUCESSOS_RASTREAR_PIRATAS"),
			Map.entry("CAP-08", "CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL"),
			Map.entry("CAP-09", "DOIS_RUMORES_E_REPETIR_INFLUENCIA"),
			Map.entry("CAP-10", HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA),
			Map.entry("CAP-11", HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO),
			Map.entry("CAP-12", "ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA"),
			Map.entry("CAP-13", "CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR"),
			Map.entry("CAP-14", HabilidadeCapitao.IGNORAR_TEMPESTADES),
			Map.entry("CAP-15", "COMPRAR_CARGA_EXTRA_PORTO_INGLES"),
			Map.entry("CAP-16", "PEGAR_CARTAS_GLORIA_DESCARTADAS"));

	private static final Set<String> CAPITAES_COM_CENARIO_DE_EFEITO = Set.of(
			"CAP-01", "CAP-02", "CAP-03", "CAP-04", "CAP-05", "CAP-06", "CAP-07", "CAP-08",
			"CAP-09", "CAP-10", "CAP-11", "CAP-12", "CAP-13", "CAP-14", "CAP-15", "CAP-16");

	private static Catalogo catalogo;
	private static Map<String, Capitao> capitaes;

	@BeforeAll
	static void carregarCatalogo() {
		catalogo = CatalogoXml.carregar();
		capitaes = new LinkedHashMap<>();
		for (Capitao capitao : catalogo.capitaes()) {
			capitaes.put(capitao.id(), capitao);
		}
	}

	private static Capitao capitao(String id) {
		Capitao capitao = capitaes.get(id);
		assertNotNull(capitao, "capitão ausente do catálogo: " + id);
		return capitao;
	}

	private static void definirCapitao(Partida partida, String id) {
		partida.preparacao().definirCapitao("J1", capitao(id));
	}

	private static void definirEstado(Partida partida, String jogador, ObjetoJson estado) {
		partida.definirEstadoPrivado(jogador, estado);
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static ObjetoJson reparar(String local, int pontos) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local)
				.put("pontos", BigDecimal.valueOf(pontos))
				.build();
	}

	private static ObjetoJson estaleiroModificacao() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO)
				.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static ObjetoJson abrirCompra() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build();
	}

	private static ObjetoJson selecionarCompra(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson atividadeRumor() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", "OBTER")
				.build();
	}

	private static Partida.ResultadoComando responderComDados(Partida partida, String opcao, int... dados) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao);
		if (dados != null && dados.length > 0) {
			builder.put("dados", ListaJson.ofStrings(Arrays.stream(dados)
					.mapToObj(String::valueOf).toList()));
		}
		return enviar(partida, decisao.jogadorId(), builder.build());
	}

	private static List<ValorJson> itensOferta(ObjetoJson resultado) {
		ListaJson oferta = resultado.getArray("oferta").orElseThrow();
		return oferta.values();
	}

	private static List<String> idsOferta(ObjetoJson resultado) {
		List<String> ids = new ArrayList<>();
		for (ValorJson valor : itensOferta(resultado)) {
			if (valor instanceof ObjetoJson item) {
				ids.add(item.getString("id").orElse(""));
			}
		}
		return ids;
	}

	private static Npc navalEspanhol(String id, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, Nacao.ESPANHA, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static boolean possuiCartaGloria(Partida partida, String jogador, String cartaId) {
		return partida.preparacao().cartasGloria(jogador).stream()
				.anyMatch(carta -> carta.id().equals(cartaId));
	}

	@Test
	void inventarioCobreOsDezesseisCapitaesDoCatalogo() {
		Set<String> idsCatalogo = catalogo.capitaes().stream()
				.map(Capitao::id)
				.collect(Collectors.toCollection(LinkedHashSet::new));
		assertEquals(16, idsCatalogo.size());
		assertEquals(idsCatalogo, HABILIDADE_POR_CAPITAO.keySet(),
				"todo capitão do catálogo deve estar mapeado neste teste");
		for (Capitao capitao : catalogo.capitaes()) {
			assertNotNull(capitao.habilidade(), "habilidade estruturada ausente: " + capitao.id());
			assertEquals(HABILIDADE_POR_CAPITAO.get(capitao.id()), capitao.habilidade().codigo(),
					"código de habilidade divergente para " + capitao.id());
			assertFalse(capitao.habilidade().bloqueada(),
					"catálogo oficial consolidado: " + capitao.id());
		}
	}

	@Test
	void todasAsDezesseisHabilidadesSaoAplicaveisETemCenarioDeEfeito() {
		Set<String> aplicaveis = new LinkedHashSet<>();
		for (Capitao capitao : catalogo.capitaes()) {
			HabilidadeCapitao habilidade = capitao.habilidade();
			assertTrue(habilidade.efeitoProvisorioAplicavel(),
					"habilidade deve ter efeito provisório implementado: " + capitao.id());
			assertFalse(habilidade.bloqueada(), "catálogo oficial consolidado: " + capitao.id());
			assertFalse(habilidade.pendenteConfirmacao(), capitao.id());
			assertEquals("PROVISORIA_APLICADA", habilidade.statusProvisorio());
			assertEquals("", habilidade.motivoPlaceholder());
			assertTrue(HabilidadeCapitao.EfeitoProvisorio.de(habilidade.codigo()).isPresent());
			aplicaveis.add(capitao.id());
		}
		assertEquals(CAPITAES_COM_CENARIO_DE_EFEITO, aplicaveis,
				"toda habilidade aplicável deve ter cenário exercitado aqui");
		assertEquals(HABILIDADE_POR_CAPITAO.keySet(), aplicaveis);
	}

	@Test
	void cap01YuQuanCompraModificacaoPorUmOuro() {
		Partida partida = FixtureFase07.partida();
		Capitao capitao = capitao("CAP-01");
		definirCapitao(partida, "CAP-01");
		definirEstado(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		TipoModificacao tipoEsperado = partida.tabuleiro()
				.tipoModificacaoDisponivel(capitao.portoOrigem());
		assertNotNull(tipoEsperado, "porto de origem deve ter modificação no fixture");

		Partida.ResultadoComando compra = enviar(partida, "J1", estaleiroModificacao());

		assertTrue(compra.aplicado());
		assertEquals(19, partida.ouro("J1"), "custo de 1 ouro pela habilidade");
		assertEquals(1, compra.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(HabilidadeCapitao.MODIFICACOES_POR_UM_OURO,
				compra.resultado().getString("habilidade").orElse(""));
		assertEquals(List.of(tipoEsperado), partida.modificacoes("J1"));
	}

	@Test
	void cap02PepijnAplicaCargaAdicionalEMunicoesIniciaisUmaUnicaVez() {
		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "CAP-02");

		partida.rodada();
		assertEquals(3, partida.capacidadeCarga("J1"), "escuna 2 + carga adicional 1");
		assertEquals(List.of(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name(),
				ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name()), partida.armasEspeciais("J1"));

		partida.visaoPrivadaPara("J1");
		partida.visaoPrivadaPara("J1");
		assertEquals(2, partida.armasEspeciais("J1").size(), "reconexão não duplica munições iniciais");
		assertEquals(3, partida.capacidadeCarga("J1"));
	}

	@Test
	void cap03FrancesReparaGratuitamenteSoEmPortoIngles() {
		Partida ingles = FixtureFase07.partida();
		definirCapitao(ingles, "CAP-03");
		definirEstado(ingles, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(2)).build())
				.build());

		Partida.ResultadoComando reparo = enviar(ingles, "J1", reparar("CASCO", 2));
		assertTrue(reparo.aplicado());
		assertEquals(8, ingles.ouro("J1"), "um ponto gratuito e um ponto por 2 ouros");
		assertEquals(0, ingles.dano("J1", LocalImpacto.CASCO));
		assertEquals(1, reparo.resultado().getNumber("pontosGratuitos").orElseThrow().intValue());

		Partida espanhol = FixtureFase07.partida();
		definirCapitao(espanhol, "CAP-03");
		espanhol.registrarMovimento("J1", "Z02", "P02");
		definirEstado(espanhol, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(1)).build())
				.build());

		Partida.ResultadoComando semGratuidade = enviar(espanhol, "J1", reparar("CASCO", 1));
		assertTrue(semGratuidade.aplicado());
		assertEquals(8, espanhol.ouro("J1"), "Havana é espanhola; cobra 2 ouros");
		assertTrue(semGratuidade.resultado().getNumber("pontosGratuitos").isEmpty());

		Partida multiplos = FixtureFase07.partida();
		definirCapitao(multiplos, "CAP-03");
		definirEstado(multiplos, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(1))
						.put("mastros", BigDecimal.valueOf(1))
						.build())
				.build());

		Partida.ResultadoComando primeiro = enviar(multiplos, "J1", reparar("CASCO", 1));
		assertTrue(primeiro.aplicado());
		assertEquals(10, multiplos.ouro("J1"), "ponto gratuito vale na primeira reparação da ação");
		assertEquals(1, primeiro.resultado().getNumber("pontosGratuitos").orElseThrow().intValue());
		Partida.ResultadoComando segundo = enviar(multiplos, "J1", reparar("MASTROS", 1));
		assertTrue(segundo.aplicado());
		assertEquals(8, multiplos.ouro("J1"), "a segunda reparação já cobra 2 ouros");
		assertTrue(segundo.resultado().getNumber("pontosGratuitos").isEmpty());
		assertEquals(0, multiplos.dano("J1", LocalImpacto.CASCO));
		assertEquals(0, multiplos.dano("J1", LocalImpacto.MASTROS));
	}

	@Test
	void cap04CincoDeIrapuatoEnterraERecuperaOuroEmPortosAdicionais() {
		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "CAP-04");
		partida.registrarMovimento("J1", "Z12", "P12");
		definirEstado(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build());

		partida.enterrarOuro("J1", 4);
		assertEquals(4, partida.ouroEnterrado("J1"));
		assertEquals(6, partida.ouro("J1"));
		assertTrue(partida.podeUsarOuroEnterrado("J1"));
		OuroEnterrado.Gasto gasto = partida.gastarOuroNoPortoOrigem("J1", 2, true);
		assertEquals(2, gasto.usadoEnterrado());
		assertEquals(2, partida.ouroEnterrado("J1"));
		assertEquals(6, partida.ouro("J1"));

		Partida outroPorto = FixtureFase07.partida();
		definirCapitao(outroPorto, "CAP-04");
		outroPorto.registrarMovimento("J1", "Z02", "P02");
		definirEstado(outroPorto, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build());
		RegraJogoException recusa = assertThrows(RegraJogoException.class,
				() -> outroPorto.enterrarOuro("J1", 1));
		assertEquals(RegraJogoException.OURO_ENTERRO_INVALIDO, recusa.codigo());
	}

	@Test
	void cap05MeikeRecebeDadoAdicionalDeNavegacaoEmAtaqueMercante() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		Capitao capitao = capitao("CAP-05");
		definirCapitao(partida, "CAP-05");
		partida.registrarMovimento("J1", "Z01", "");

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "MERCADOR-Z01")
				.build()).aplicado());
		responder(partida, Partida.OPCAO_ATACAR_MERCANTE);

		TestePericia teste = partida.testesPericia().stream()
				.filter(t -> Partida.CONTEXTO_ATAQUE_MERCANTE.equals(t.contexto()))
				.findFirst().orElseThrow();
		assertEquals(capitao.valor(Pericia.NAVEGACAO), teste.valorPericia());
		assertEquals(capitao.valor(Pericia.NAVEGACAO) + 1, teste.quantidadeDados(),
				"Navegação do capitão + 1 dado da habilidade");
		assertEquals(1, teste.totalModificadores());
		assertTrue(teste.modificadores().stream()
				.anyMatch(mod -> mod.descricao().contains(
						HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS)));
	}

	@Test
	void cap06FelipeMudaLocalDeUmImpactoRecebidoUmaVezPorBatalha() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 3, 2, 4), FixtureFase11.navio(4, 4, 3, 2, 4));
		definirCapitao(partida, "CAP-06");

		partida.iniciarCombateNaval("J1", "J2");
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("COMBATE_HABILIDADE_"));
		assertEquals("J1", decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(Partida.OPCAO_NAO_USAR));
		assertTrue(decisao.opcoes().contains("CASCO"));

		responder(partida, "CASCO");
		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO), "impacto redirecionado pela habilidade");
		assertEquals(0, partida.dano("J1", LocalImpacto.TRIPULACAO));
		Partida.ImpactoCombate impactoHabilidade = partida.impactosCombateAtual().stream()
				.filter(impacto -> "J1".equals(impacto.alvoId()))
				.findFirst().orElseThrow();
		assertEquals(LocalImpacto.TRIPULACAO, impactoHabilidade.localRolado());
		assertEquals(LocalImpacto.CASCO, impactoHabilidade.localFinal());
		assertEquals(HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
				impactoHabilidade.habilidade());

		// Segunda rodada: a habilidade já foi usada na batalha e não é oferecida novamente.
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO),
				"segundo impacto em tripulação não é redirecionado pela habilidade");
	}

	@Test
	void cap10MachielEvitaImpactoDePirataUmaVezPorBatalhaAntesDosLocais() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES));
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 3, 2, 4), FixtureFase11.navio(4, 4, 3, 2, 4));
		definirCapitao(partida, "CAP-10");
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		partida.iniciarCombateNaval("NPC-PI", "J1");
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("COMBATE_HABILIDADE_"));
		assertEquals("J1", decisao.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_HABILIDADE, Partida.OPCAO_NAO_USAR), decisao.opcoes());

		responder(partida, Partida.OPCAO_USAR_HABILIDADE);
		assertEquals(2, partida.impactosCombateAtual().size(),
				"o impacto do pirata foi evitado antes de rolar os locais");
		assertTrue(partida.impactosCombateAtual().stream()
				.allMatch(impacto -> "NPC-PI".equals(impacto.alvoId())));
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano("J1", local));
		}

		// Segunda rodada contra o mesmo pirata: a habilidade já foi usada na batalha.
		responder(partida, "ATIRAR");
		responder(partida, "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		int danoJ1 = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoJ1 += partida.dano("J1", local);
		}
		assertEquals(1, danoJ1, "o segundo impacto de canhão do pirata é aplicado normalmente");
	}

	@Test
	void cap11DominiqueComecaSemCartasEContinuaSemLimiteDeMao() {
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacao.definirCapitao("J1", capitao("CAP-11"));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);

		assertTrue(preparacao.cartasGloria("J1").isEmpty());
		assertTrue(preparacao.cartasGloria("J2").isEmpty());

		Partida partida = new Partida("M-CAP11", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);
		partida.concederGloriaPublica("J1", MotivoGloria.COMBATE_VENCIDO);

		assertEquals(3, partida.preparacao().cartasGloria("J1").size());
		assertNull(partida.decisaoPendente(), "sem-limite não abre descarte obrigatório");
	}

	@Test
	void cap14ChristianIgnoraReducaoDeAcaoEImpactosDeTempestade() {
		String tempestade = FixtureFase10.evento("EV-TEMP", EfeitoCarta.TEMPESTADE,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("intensidade", "3"));
		Partida partida = FixtureFase10.partida(
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				FixtureFase10.EVENTO_NEUTRO, tempestade);
		Capitao capitao = capitao("CAP-14");
		definirCapitao(partida, "CAP-14");
		String zonaOrigem = partida.tabuleiro().porto(capitao.portoOrigem()).zonaId();

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zonaOrigem)
				.build()).aplicado());
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		assertEquals(2, partida.rodada());
		assertEquals(3, partida.acoesRestantes(), "tempestade não reduz ações do capitão CAP-14");
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano("J1", local);
		}
		assertEquals(0, danoTotal, "tempestade não aplica impactos no fim do turno");
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertTrue(publica.getArray("eventos").orElse(ListaJson.empty()).toString()
				.contains(HabilidadeCapitao.IGNORAR_TEMPESTADES));
	}
	@Test
	void cap07SikumaObrigaPirataNpcARepetirDadosBemSucedidosDoProprioRastrear() {
		Partida partida = FixtureFase10.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM), FixtureFase10.EVENTO_NEUTRO);
		definirCapitao(partida, "CAP-07");
		partida.rodada();
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z12"));

		Partida.ResultadoComando movimento = enviar(partida, "J1", mover("Z12", ""));
		assertTrue(movimento.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("RASTREAR_PIRATA_HABILIDADE_"));
		assertEquals("J1", decisao.jogadorId(), "a decisão é do dono da habilidade");
		assertEquals(List.of(Partida.OPCAO_USAR_HABILIDADE, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertEquals(1, partida.testesPericia().size());
		TestePericia original = partida.testesPericia().get(0);
		assertEquals("NPC:NPC-PI", original.jogadorId(), "quem rola o teste é o pirata");
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.UM), original.rolagem().dados());

		responder(partida, Partida.OPCAO_USAR_HABILIDADE);
		assertNull(partida.decisaoPendente());
		assertEquals(2, partida.testesPericia().size());
		TestePericia repetido = partida.testesPericia().get(1);
		assertEquals("NPC:NPC-PI", repetido.jogadorId(), "o pirata repete o próprio teste");
		assertEquals(List.of(FaceDado.UM, FaceDado.UM), repetido.rolagem().dados(),
				"apenas o dado bem-sucedido do pirata foi repetido uma vez");
		assertEquals(0, repetido.sucessos());
		assertTrue(partida.encontrosNpc().isEmpty(), "sem sucesso o pirata não encontra o jogador");
		assertTrue(partida.visaoPublicaPara("J1").paraJson().toString()
				.contains(HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS));
	}

	@Test
	void cap07SikumaRecusarMantemRastreioBemSucedidoDoPirata() {
		Partida partida = FixtureFase10.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM), FixtureFase10.EVENTO_NEUTRO);
		definirCapitao(partida, "CAP-07");
		partida.rodada();
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z12"));

		enviar(partida, "J1", mover("Z12", ""));
		assertNotNull(partida.decisaoPendente());
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertEquals(1, partida.testesPericia().size(), "o teste original do pirata é mantido");
		assertEquals(1, partida.encontrosNpc().size(),
				"com o sucesso original o pirata encontra o jogador");
	}

	@Test
	void cap07SikumaNaoOfereceQuandoPirataNaoTemSucesso() {
		Partida partida = FixtureFase10.partida(Dado.comResultadosFixos(FaceDado.UM, FaceDado.UM),
				FixtureFase10.EVENTO_NEUTRO);
		definirCapitao(partida, "CAP-07");
		partida.rodada();
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z12"));

		enviar(partida, "J1", mover("Z12", ""));

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.testesPericia().size());
		assertTrue(partida.encontrosNpc().isEmpty());
	}

	@Test
	void cap07SikumaNaoDisparaQuandoProprioJogadorRastreiaPirata() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		definirCapitao(partida, "CAP-07");
		partida.rodada();
		partida.registrarMovimento("J1", "Z01", "");
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		Partida.ResultadoComando rastreio = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "NPC-PI")
				.build());

		assertTrue(rastreio.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertTrue(decisao == null || !decisao.id().startsWith("RASTREAR_PIRATA_HABILIDADE_"),
				"o rastreio do próprio jogador não é mais gatilho da habilidade");
	}

	@Test
	void cap08GasparAlteraDirecaoOuCancelaMovimentoDeNavioEspanhol() {
		String evento = FixtureFase10.evento("EV-ES", EfeitoCarta.FORTE_NO_CRIME, "",
				FixtureFase10.ativacaoNaval(Nacao.ESPANHA, Direcao.LESTE));
		Partida partida = FixtureFase10.partida(evento);
		partida.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(partida, "CAP-08");

		partida.rodada();
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("NPC_ESPANHOL_"));
		assertEquals("J1", decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(Partida.OPCAO_CANCELAR_MOVIMENTO));
		List<String> adjacentes = partida.tabuleiro().zona("Z01").adjacentes();
		assertTrue(decisao.opcoes().containsAll(adjacentes));
		assertFalse(decisao.opcoes().contains("Z01"));

		String destino = adjacentes.stream().filter(zona -> !"Z04".equals(zona))
				.findFirst().orElse(adjacentes.get(0));
		responder(partida, destino);
		assertNull(partida.decisaoPendente());
		assertEquals(destino, partida.npcPorId("NPC-ES").orElseThrow().zonaId());
		assertEquals("J1", partida.jogadorAtivo(), "a rodada inicia após a escolha");
		assertTrue(partida.ultimaResolucaoEvento().orElseThrow().ativacoes()
				.contains("NPC-ES:" + destino));

		Partida cancelada = FixtureFase10.partida(evento);
		cancelada.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(cancelada, "CAP-08");
		cancelada.rodada();
		responder(cancelada, Partida.OPCAO_CANCELAR_MOVIMENTO);
		assertEquals("Z01", cancelada.npcPorId("NPC-ES").orElseThrow().zonaId());
		assertTrue(cancelada.ultimaResolucaoEvento().orElseThrow().ativacoes()
				.contains("NPC-ES:Z01"));
		assertTrue(cancelada.visaoPublicaPara("J1").paraJson().toString()
				.contains(HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL));

		Partida comRecompensa = FixtureFase10.partida(evento);
		comRecompensa.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(comRecompensa, "CAP-08");
		comRecompensa.definirRecompensa("J1", Nacao.ESPANHA, 1);
		comRecompensa.rodada();
		assertNull(comRecompensa.decisaoPendente(),
				"recompensa ativa contra Espanha bloqueia o controle do movimento");
		assertEquals("Z04", comRecompensa.npcPorId("NPC-ES").orElseThrow().zonaId(),
				"movimento programado normal LESTE/Sudeste a partir de Nassau");
	}

	@Test
	void cap08GasparControlaAtivacaoAvulsaDeNpcEspanhol() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(partida, "CAP-08");

		Partida.ResultadoAtivacaoNpc pendente = partida.ativarNpc("NPC-ES", Direcao.LESTE);

		assertNotNull(pendente);
		assertEquals("Z01", partida.npcPorId("NPC-ES").orElseThrow().zonaId(),
				"o movimento aguarda a decisão do dono da habilidade");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("NPC_ESPANHOL_"));
		assertEquals("J1", decisao.jogadorId());
		String destino = partida.tabuleiro().zona("Z01").adjacentes().stream()
				.filter(zona -> partida.tabuleiro().zona(zona) != null)
				.findFirst().orElseThrow();
		assertTrue(decisao.opcoes().contains(destino));
		assertTrue(decisao.opcoes().contains(Partida.OPCAO_CANCELAR_MOVIMENTO));

		responder(partida, destino);
		assertNull(partida.decisaoPendente());
		assertEquals(destino, partida.npcPorId("NPC-ES").orElseThrow().zonaId());
	}

	@Test
	void cap08GasparCancelaAtivacaoAvulsaDeNpcEspanhol() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(partida, "CAP-08");

		partida.ativarNpc("NPC-ES", Direcao.LESTE);
		responder(partida, Partida.OPCAO_CANCELAR_MOVIMENTO);

		assertNull(partida.decisaoPendente());
		assertEquals("Z01", partida.npcPorId("NPC-ES").orElseThrow().zonaId(),
				"movimento cancelado pela habilidade");
		assertTrue(partida.visaoPublicaPara("J1").paraJson().toString()
				.contains(HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL));
	}

	@Test
	void cap08GasparNaoControlaNpcNaoEspanhol() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.inserirNpc(new Npc("NPC-EN", "Capitão NPC-EN", CategoriaNpc.NAVAL, Nacao.INGLATERRA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z01", false));
		definirCapitao(partida, "CAP-08");

		partida.ativarNpc("NPC-EN", Direcao.LESTE);

		assertNull(partida.decisaoPendente(), "somente navios espanhóis são controláveis");
		assertFalse("Z01".equals(partida.npcPorId("NPC-EN").orElseThrow().zonaId()),
				"o navio não espanhol se move sem a habilidade");
	}

	@Test
	void cap08GasparDecidePeloPrimeiroJogadorSemRecompensaNaOrdemDeTurnos() {
		Partida partida = FixtureFase10.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				FixtureFase10.EVENTO_NEUTRO);
		partida.inserirNpc(navalEspanhol("NPC-ES", "Z01"));
		definirCapitao(partida, "CAP-08");
		partida.preparacao().definirCapitao("J2", capitao("CAP-08"));
		partida.definirRecompensa("J1", Nacao.ESPANHA, 1);

		partida.ativarNpc("NPC-ES", Direcao.LESTE);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals("J2", decisao.jogadorId(),
				"J1 tem recompensa contra a Espanha; J2 é o próximo na ordem de turnos");
	}

	@Test
	void cap09FredericoRepeteDadosSelecionadosNoTesteDeInfluenciaParaRumor() {
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM));
		definirCapitao(partida, "CAP-09");

		Partida.ResultadoComando obter = enviar(partida, "J1", atividadeRumor());
		assertTrue(obter.aplicado());
		assertTrue(obter.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("RUMOR_HABILIDADE_"));
		assertEquals(List.of(Partida.OPCAO_USAR_HABILIDADE, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertEquals(List.of(0, 1), decisao.dadosSelecionaveis());
		assertTrue(partida.rumorDe("J1").isEmpty(), "resultado do rumor só fecha após a repetição");
		assertEquals(1, partida.testesPericia().size());

		responderComDados(partida, Partida.OPCAO_USAR_HABILIDADE, 0, 1);
		assertNull(partida.decisaoPendente());
		assertEquals(2, partida.testesPericia().size());
		TestePericia repetido = partida.testesPericia().get(1);
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.UM), repetido.rolagem().dados(),
				"os dados escolhidos foram repetidos uma vez");
		assertEquals(1, repetido.sucessos());
		assertEquals("RUMOR-01", partida.rumorDe("J1").orElseThrow().id());
	}

	@Test
	void cap09FredericoRecusarMantemTesteOriginalDoRumor() {
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM));
		definirCapitao(partida, "CAP-09");

		enviar(partida, "J1", atividadeRumor());
		assertNotNull(partida.decisaoPendente());
		responder(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.testesPericia().size(), "recusar a habilidade não repete dados");
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.UM),
				partida.testesPericia().get(0).rolagem().dados());
	}

	@Test
	void cap09FredericoUsarSemSelecaoDeDadosMantemTesteOriginalDoRumor() {
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM));
		definirCapitao(partida, "CAP-09");

		enviar(partida, "J1", atividadeRumor());
		assertNotNull(partida.decisaoPendente());
		responder(partida, Partida.OPCAO_USAR_HABILIDADE);

		assertEquals(1, partida.testesPericia().size(), "seleção vazia não repete dados");
	}

	@Test
	void cap09FredericoMantemDoisRumoresESoExigeTrocaNoTerceiro() {
		Partida partida = FixtureFase08.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirCapitao(partida, "CAP-09");

		assertTrue(enviar(partida, "J1", atividadeRumor()).aplicado());
		assertTrue(partida.decisaoPendente().id().startsWith("RUMOR_HABILIDADE_"));
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.rumoresSecretosDe("J1").size());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J1", atividadeRumor()).aplicado());
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertNull(partida.decisaoPendente(), "segundo rumor entra sem troca obrigatória");
		assertEquals(List.of("RUMOR-01", "RUMOR-02"),
				partida.rumoresSecretosDe("J1").stream().map(Rumor::id).toList());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		int restantesAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);
		assertTrue(enviar(partida, "J1", atividadeRumor()).aplicado());
		responder(partida, Partida.OPCAO_NAO_USAR);
		Partida.DecisaoPendente troca = partida.decisaoPendente();
		assertNotNull(troca);
		assertTrue(troca.id().startsWith("RUMOR_ESCOLHA_"));
		assertEquals(List.of("RUMOR-01", "RUMOR-02", "RUMOR-03"), troca.opcoes());
		responder(partida, "RUMOR-03");
		assertNull(partida.decisaoPendente());
		assertEquals(List.of("RUMOR-01", "RUMOR-02"),
				partida.rumoresSecretosDe("J1").stream().map(Rumor::id).toList());
		assertEquals(restantesAntes, partida.preparacao().cartasRestantes(TipoCarta.RUMOR),
				"rumor rejeitado volta ao baralho");
	}

	@Test
	void cap12AlexandreTestaInfluenciaParaEntrarEmPortoBloqueado() {
		Partida falha = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.UM, FaceDado.DOIS));
		definirCapitao(falha, "CAP-12");
		falha.registrarMovimento("J1", "Z02", "");
		falha.definirRecompensa("J1", Nacao.ESPANHA, 1);

		Partida.ResultadoComando tentativa = enviar(falha, "J1", mover("Z02", "P02"));
		assertTrue(tentativa.aplicado());
		assertTrue(tentativa.resultado().getBoolean("aporte").orElse(false));
		assertFalse(tentativa.resultado().getBoolean("sucesso").orElse(true));
		assertEquals(HabilidadeCapitao.ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA,
				tentativa.resultado().getString("habilidade").orElse(""));
		assertEquals(2, falha.acoesRestantes(), "custo da ação assumido na tentativa falhada");
		assertEquals(PosicaoNavio.noMar("Z02"), falha.posicaoNavio("J1"));
		assertTrue(falha.turnoAtual().falhaAportar());
		RegraJogoException segundaTentativa = assertThrows(RegraJogoException.class,
				() -> enviar(falha, "J1", mover("Z02", "P02")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, segundaTentativa.codigo());

		Partida sucesso = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM));
		definirCapitao(sucesso, "CAP-12");
		sucesso.registrarMovimento("J1", "Z02", "");
		sucesso.definirRecompensa("J1", Nacao.ESPANHA, 1);
		Partida.ResultadoComando entrada = enviar(sucesso, "J1", mover("Z02", "P02"));
		assertTrue(entrada.aplicado());
		assertTrue(entrada.resultado().getBoolean("aporte").orElse(false));
		assertTrue(entrada.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), sucesso.posicaoNavio("J1"));
		assertEquals(2, sucesso.acoesRestantes());
		assertTrue(sucesso.testesPericia().stream().anyMatch(teste ->
				teste.pericia() == Pericia.INFLUENCIA && Partida.CONTEXTO_APORTAR.equals(teste.contexto())));

		Partida guerra = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM));
		definirCapitao(guerra, "CAP-12");
		guerra.registrarMovimento("J1", "Z02", "");
		guerra.definirGuerra(Nacao.FRANCA, Nacao.ESPANHA);
		Partida.ResultadoComando entradaGuerra = enviar(guerra, "J1", mover("Z02", "P02"));
		assertTrue(entradaGuerra.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(PosicaoNavio.emPorto("Z02", "P02"), guerra.posicaoNavio("J1"));

		Partida livre = FixtureFase07.partida();
		definirCapitao(livre, "CAP-12");
		livre.registrarMovimento("J1", "Z02", "");
		Partida.ResultadoComando semTeste = enviar(livre, "J1", mover("Z02", "P02"));
		assertTrue(semTeste.aplicado());
		assertTrue(livre.testesPericia().isEmpty(), "porto sem restrição não exige teste");
		assertEquals("", semTeste.resultado().getString("habilidade").orElse(""));
	}

	@Test
	void cap12AlexandreNaoContornaPortoBloqueadoPorPraga() {
		String praga = FixtureFase10.evento("EV-PRAGA", EfeitoCarta.PRAGA,
				"momento=\"DURANTE_TURNOS\"", FixtureFase10.parametro("fichas", "4"));
		Partida partida = FixtureFase10.partida(praga);
		definirCapitao(partida, "CAP-12");

		partida.rodada();
		partida.registrarMovimento("J1", "Z01", "");
		RegraJogoException bloqueio = assertThrows(RegraJogoException.class,
				() -> enviar(partida, "J1", mover("Z01", "P01")));

		assertEquals(RegraJogoException.PORTO_BLOQUEADO, bloqueio.codigo());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
		assertTrue(partida.testesPericia().isEmpty(), "Praga não é contornada pela habilidade");
	}

	@Test
	void cap13NicolasVeCartaAdicionalNaOfertaDePortoFrancesEGanhaOuroExtraPorAcucar() {
		Partida baseline = FixtureFase07.partida();
		baseline.registrarMovimento("J1", "Z05", "P05");
		assertTrue(enviar(baseline, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraBase = enviar(baseline, "J1", abrirCompra());
		assertTrue(compraBase.aplicado());
		List<String> ofertaNormal = idsOferta(compraBase.resultado());
		assertEquals(6, ofertaNormal.size());

		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "CAP-13");
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compra = enviar(partida, "J1", abrirCompra());
		assertTrue(compra.aplicado());
		assertTrue(compra.resultado().getBoolean("consulta").orElse(false));
		List<String> oferta = idsOferta(compra.resultado());
		assertEquals(7, oferta.size(), "porto francês mostra uma carta de carga adicional na oferta");
		assertEquals(7, compra.resultado().getNumber("tamanhoOferta").orElseThrow().intValue());
		assertEquals(ofertaNormal, oferta.subList(0, 6),
				"as cartas normais da oferta permanecem as mesmas");
		assertEquals(HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR,
				compra.resultado().getString("habilidade").orElse(""));
		assertTrue(compra.resultado().getObject("cargaExtra").isEmpty(),
				"a carta adicional entra na oferta, não no porão");
		assertTrue(partida.carga("J1").isEmpty(), "nenhuma carga gratuita no porão");

		Partida.ResultadoComando compraExtra = enviar(partida, "J1", selecionarCompra(oferta.get(6)));
		assertTrue(compraExtra.aplicado());
		assertEquals(1, partida.carga("J1").size());
		assertEquals(oferta.get(6), partida.carga("J1").get(0).id(),
				"a sétima carta pode ser comprada pelas regras normais");
		assertTrue(compraExtra.resultado().getNumber("custoExtra").isEmpty(),
				"carta adicional é item normal da oferta, sem custo fixo de habilidade");

		RegraJogoException repetida = assertThrows(RegraJogoException.class,
				() -> enviar(partida, "J1", abrirCompra()));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, repetida.codigo());

		Partida cheia = FixtureFase07.partida();
		definirCapitao(cheia, "CAP-13");
		cheia.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-05", "CARGA-06")))
				.build());
		assertTrue(enviar(cheia, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraCheia = enviar(cheia, "J1", abrirCompra());
		assertEquals(7, idsOferta(compraCheia.resultado()).size(),
				"porão cheio não impede a carta adicional na oferta");
		assertEquals(2, cheia.carga("J1").size(), "nenhuma carga é adicionada ao porão");

		Partida estrangeiro = FixtureFase07.partida();
		definirCapitao(estrangeiro, "CAP-13");
		estrangeiro.registrarMovimento("J1", "Z02", "P02");
		assertTrue(enviar(estrangeiro, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraEstrangeira = enviar(estrangeiro, "J1", abrirCompra());
		assertEquals(6, idsOferta(compraEstrangeira.resultado()).size(),
				"porto não francês não recebe a carta adicional");
		assertTrue(compraEstrangeira.resultado().getString("habilidade").isEmpty());

		Partida baseVenda = FixtureFase07.partida();
		baseVenda.registrarMovimento("J1", "Z05", "P05");
		baseVenda.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-01", "CARGA-05")))
				.build());
		Partida.ResultadoComando vendaBase = enviar(baseVenda, "J1",
				vender("CARGA-01", "CARGA-05"));
		int totalBase = vendaBase.resultado().getNumber("totalOuros").orElseThrow().intValue();

		Partida doce = FixtureFase07.partida();
		definirCapitao(doce, "CAP-13");
		doce.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-01", "CARGA-05")))
				.build());
		Partida.ResultadoComando vendaDoce = enviar(doce, "J1",
				vender("CARGA-01", "CARGA-05"));
		assertEquals(totalBase + 1, vendaDoce.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"uma carta de açúcar vendida rende 1 ouro extra");
		assertEquals(1, vendaDoce.resultado().getNumber("bonusAcucar").orElseThrow().intValue());
	}

	@Test
	void cap15PercivalAmpliaOfertaDeCompraEmPortoInglesComPrecoNormal() {
		Partida baseline = FixtureFase07.partida();
		baseline.registrarMovimento("J1", "Z03", "P03");
		assertTrue(enviar(baseline, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraBase = enviar(baseline, "J1", abrirCompra());
		List<String> ofertaNormal = idsOferta(compraBase.resultado());
		assertEquals(6, ofertaNormal.size());

		Partida partida = FixtureFase07.partida();
		definirCapitao(partida, "CAP-15");
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compra = enviar(partida, "J1", abrirCompra());
		List<String> oferta = idsOferta(compra.resultado());
		assertEquals(7, oferta.size(), "porto inglês mostra uma carta de carga adicional");
		assertEquals(ofertaNormal, oferta.subList(0, 6),
				"as cartas normais da oferta permanecem as mesmas");
		assertEquals(HabilidadeCapitao.COMPRAR_CARGA_EXTRA_PORTO_INGLES,
				compra.resultado().getString("habilidade").orElse(""));
		assertTrue(compra.resultado().getObject("cargaExtra").isEmpty(),
				"a carta adicional entra na oferta, não no porão");
		assertTrue(partida.carga("J1").isEmpty());
		assertTrue(itensOferta(compra.resultado()).stream()
				.allMatch(valor -> valor instanceof ObjetoJson item && item.getNumber("custo").isEmpty()),
				"nenhum item tem custo fixo de habilidade");

		Partida.ResultadoComando compraBaseUma = enviar(baseline, "J1", selecionarCompra(ofertaNormal.get(4)));
		int precoNormal = compraBaseUma.resultado().getNumber("totalOuros").orElseThrow().intValue();
		Partida.ResultadoComando compraExtra = enviar(partida, "J1", selecionarCompra(oferta.get(6)));
		assertTrue(compraExtra.aplicado());
		assertEquals(1, partida.carga("J1").size());
		assertEquals(oferta.get(6), partida.carga("J1").get(0).id(),
				"a sétima carta pode ser comprada pelas regras normais");
		assertTrue(compraExtra.resultado().getNumber("custoExtra").isEmpty(),
				"sem custo fixo de 1 ouro");
		assertTrue(compraExtra.resultado().getNumber("totalOuros").orElseThrow().intValue() > 0,
				"a carta adicional é paga pelo preço normal de mercado");

		Partida cheia = FixtureFase07.partida();
		definirCapitao(cheia, "CAP-15");
		cheia.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-05", "CARGA-06")))
				.build());
		assertTrue(enviar(cheia, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraCheia = enviar(cheia, "J1", abrirCompra());
		String extraCheio = idsOferta(compraCheia.resultado()).get(6);
		RegraJogoException semEspaco = assertThrows(RegraJogoException.class,
				() -> enviar(cheia, "J1", selecionarCompra(extraCheio)));
		assertEquals(RegraJogoException.COMPRA_INVALIDA, semEspaco.codigo());
		assertEquals(2, cheia.carga("J1").size());

		Partida naoIngles = FixtureFase07.partida();
		definirCapitao(naoIngles, "CAP-15");
		naoIngles.registrarMovimento("J1", "Z02", "P02");
		assertTrue(enviar(naoIngles, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO).build()).aplicado());
		Partida.ResultadoComando compraNaoIngles = enviar(naoIngles, "J1", abrirCompra());
		assertEquals(6, itensOferta(compraNaoIngles.resultado()).size(),
				"porto não inglês não recebe a carta adicional");
		assertTrue(compraNaoIngles.resultado().getString("habilidade").isEmpty());
	}

	@Test
	void cap16ThomasRecolheCartaDeGloriaDescartadaNoInicioDoProprioTurno() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirCapitao(partida, "CAP-16");
		partida.rodada();
		assertEquals("J1", partida.jogadorAtivo());

		Carta cartaJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaJ2);
		for (int i = 0; i < 4; i++) {
			partida.concederGloriaPublica("J2", MotivoGloria.COMBATE_VENCIDO);
		}
		Partida.DecisaoPendente descarte = partida.decisaoPendente();
		assertNotNull(descarte);
		assertTrue(descarte.id().startsWith("DESCARTE_GLORIA_"));
		String descartada = descarte.opcoes().get(0);
		responder(partida, descartada);
		assertNull(partida.decisaoPendente());
		assertTrue(partida.cartasGloriaDescartadasParaRecolher("J1").stream()
				.anyMatch(carta -> carta.id().equals(descartada)),
				"descarte de outro jogador entra na fila de recolha");

		int cartasAntes = partida.preparacao().cartasGloria("J1").size();
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		Partida.DecisaoPendente recolha = partida.decisaoPendente();
		assertNotNull(recolha);
		assertTrue(recolha.id().startsWith("GLORIA_RECOLHA_"));
		assertEquals("J1", recolha.jogadorId());
		assertTrue(recolha.opcoes().contains(descartada));
		assertTrue(recolha.opcoes().contains(Partida.OPCAO_NAO_USAR),
				"decisão permite recusar a recolha");
		responder(partida, descartada);
		assertNull(partida.decisaoPendente());
		assertEquals(cartasAntes + 1, partida.preparacao().cartasGloria("J1").size());
		assertTrue(possuiCartaGloria(partida, "J1", descartada));
		assertTrue(partida.cartasGloriaDescartadasParaRecolher("J1").isEmpty());
	}

	@Test
	void cap16ThomasRecolheTodasEnquantoHouverEspacoNoLimite() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirCapitao(partida, "CAP-16");
		partida.rodada();

		Carta cartaJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaJ2);
		List<String> descartadas = new ArrayList<>();
		for (int rodadaDescarte = 0; rodadaDescarte < 2; rodadaDescarte++) {
			int adicoes = rodadaDescarte == 0 ? 4 : 1;
			for (int i = 0; i < adicoes; i++) {
				partida.concederGloriaPublica("J2", MotivoGloria.COMBATE_VENCIDO);
			}
			Partida.DecisaoPendente descarte = partida.decisaoPendente();
			assertNotNull(descarte);
			assertTrue(descarte.id().startsWith("DESCARTE_GLORIA_"));
			String id = descarte.opcoes().get(0);
			descartadas.add(id);
			responder(partida, id);
		}
		assertEquals(2, partida.cartasGloriaDescartadasParaRecolher("J1").size());
		while (partida.preparacao().cartasGloria("J1").size() < Partida.LIMITE_MAO_GLORIA - 1) {
			Carta carta = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
			partida.preparacao().adicionarCartaGloria("J1", carta);
		}

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		Partida.DecisaoPendente primeira = partida.decisaoPendente();
		assertNotNull(primeira);
		assertTrue(primeira.id().startsWith("GLORIA_RECOLHA_"));
		assertTrue(primeira.opcoes().containsAll(descartadas));
		responder(partida, descartadas.get(0));

		assertNull(partida.decisaoPendente(),
				"sem espaço restante no limite, a próxima recolha não é oferecida");
		assertEquals(Partida.LIMITE_MAO_GLORIA, partida.preparacao().cartasGloria("J1").size());
		List<Carta> restantes = partida.cartasGloriaDescartadasParaRecolher("J1");
		assertEquals(1, restantes.size());
		assertEquals(descartadas.get(1), restantes.get(0).id());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertNull(partida.decisaoPendente(), "mão no limite: nenhuma nova oferta");
		assertEquals(1, partida.cartasGloriaDescartadasParaRecolher("J1").size());
	}

	@Test
	void cap16ThomasRecusaRemoveCartasDaFila() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirCapitao(partida, "CAP-16");
		partida.rodada();

		Carta cartaJ2 = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", cartaJ2);
		for (int i = 0; i < 4; i++) {
			partida.concederGloriaPublica("J2", MotivoGloria.COMBATE_VENCIDO);
		}
		Partida.DecisaoPendente descarte = partida.decisaoPendente();
		responder(partida, descarte.opcoes().get(0));
		assertEquals(1, partida.cartasGloriaDescartadasParaRecolher("J1").size());

		int cartasAntes = partida.preparacao().cartasGloria("J1").size();
		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		Partida.DecisaoPendente recolha = partida.decisaoPendente();
		assertNotNull(recolha);
		responder(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(cartasAntes, partida.preparacao().cartasGloria("J1").size());
		assertTrue(partida.cartasGloriaDescartadasParaRecolher("J1").isEmpty(),
				"recusa retira as cartas da fila de recolha");
	}

}
