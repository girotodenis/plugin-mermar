package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class GloriaEspecialistaTest {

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

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		enviar(partida, "J2", passar());
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static ObjetoJson usarCarta(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", id)
				.build();
	}

	private static ObjetoJson especialista(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
				.put("carta", id)
				.build();
	}

	private static Carta cartaGloria(Catalogo catalogo, String id) {
		return catalogo.cartas(TipoCarta.GLORIA).stream().filter(carta -> carta.id().equals(id)).findFirst()
				.orElseThrow();
	}

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.CARAVELA);
		preparacao.escolherNavio("J2", TipoNavio.ESCUNA);
		return new Partida("M-GLORIA", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Carta cartaOficial(String id) {
		return cartaGloria(CatalogoXml.carregar(), id);
	}

	private static void resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertTrue(decisao != null, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	@Test
	void quintaCartaExigeDescarteAntesDeUsarQualquerCarta() {
		Partida partida = FixtureFase08.partida();
		Carta cartaInicial = partida.preparacao().comprarCarta(TipoCarta.GLORIA).orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", cartaInicial);
		for (int i = 0; i < 3; i++) {
			assertTrue(partida.concederGloriaPublica("J1", MotivoGloria.VENDA_DEMANDA));
		}
		assertEquals(4, partida.preparacao().cartasGloria("J1").size());
		assertNull(partida.decisaoPendente());

		assertTrue(partida.concederGloriaPublica("J1", MotivoGloria.VENDA_DEMANDA));
		assertEquals(5, partida.preparacao().cartasGloria("J1").size());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertTrue(decisao != null);
		assertEquals("J1", decisao.jogadorId());
		assertEquals(5, decisao.opcoes().size());
		String publica = partida.visaoPublicaPara("J2").paraJson().toString();
		for (String opcao : decisao.opcoes()) {
			assertFalse(publica.contains(opcao), "opções de descarte são privadas: " + opcao);
		}
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("decisaoPendente").isPresent());
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("Mão de glória"));

		RegraJogoException bloqueada = recusar(partida, "J1", usarCarta("GLORIA-03"));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueada.codigo());
		assertEquals(5, partida.preparacao().cartasGloria("J1").size(), "carta não foi usada antes do descarte");

		String descartar = decisao.opcoes().get(0);
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", descartar)
				.build()).aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(4, partida.preparacao().cartasGloria("J1").size());
		assertEquals(1, partida.preparacao().cartasGloriaNoDescarte());

		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("GLORIA-03"));
		assertTrue(usou.aplicado());
		assertEquals(2, usou.resultado().getNumber("acoesAdicionais").orElseThrow().intValue());
		assertEquals(5, partida.acoesRestantes(), "sucesso em Navegação concede ações adicionais");
		assertEquals(3, partida.preparacao().cartasGloria("J1").size());
		assertEquals(2, partida.preparacao().cartasGloriaNoDescarte());
	}

	@Test
	void janelasForaEDuranteCombateSaoRespeitadas() {
		Partida partida = FixtureFase08.partida();
		partida.preparacao().adicionarCartaGloria("J1", cartaGloria(partida.preparacao().catalogo(), "GLORIA-01"));
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		RegraJogoException foraDeCombateNoCombate = recusar(partida, "J1", usarCarta("GLORIA-01"));
		assertEquals(RegraJogoException.JANELA_INVALIDA, foraDeCombateNoCombate.codigo());

		partida.definirContextoUso(ContextoUso.FORA_COMBATE);
		Carta combate = cartaGloria(partida.preparacao().catalogo(), "GLORIA-02");
		partida.preparacao().adicionarCartaGloria("J1", combate);
		RegraJogoException combateForaDeCombate = recusar(partida, "J1", usarCarta("GLORIA-02"));
		assertEquals(RegraJogoException.JANELA_INVALIDA, combateForaDeCombate.codigo());
		assertEquals(2, partida.preparacao().cartasGloria("J1").size(), "carta não foi descartada na recusa");

		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("GLORIA-02"));
		assertTrue(usou.aplicado());
		assertEquals("NAVEGAR_PERFEITAMENTE", usou.resultado().getString("efeito").orElse(""));
		assertEquals(1, partida.preparacao().cartasGloria("J1").size());
	}

	@Test
	void efeitoNaoImplementadoFicaBloqueadoEIdentificado() {
		Partida partida = FixtureFase08.partida();
		Carta placeholder = cartaGloria(partida.preparacao().catalogo(), "GLORIA-11");
		partida.preparacao().adicionarCartaGloria("J1", placeholder);
		int acoesAntes = partida.acoesRestantes();
		RegraJogoException bloqueada = recusar(partida, "J1", usarCarta("GLORIA-11"));
		assertEquals(RegraJogoException.EFEITO_NAO_IMPLEMENTADO, bloqueada.codigo());
		assertTrue(bloqueada.getMessage().contains("GLORIA-11"));
		assertTrue(bloqueada.getMessage().contains("EFEITO_NAO_CONFIRMADO"));
		assertEquals(1, partida.preparacao().cartasGloria("J1").size(), "carta não foi consumida");
		assertEquals(acoesAntes, partida.acoesRestantes(), "ação não foi consumida");
		RegraJogoException naoPossuida = recusar(partida, "J1", usarCarta("GLORIA-02"));
		assertEquals(RegraJogoException.CARTA_NAO_POSSIDA, naoPossuida.codigo());

		Carta semMetadados = Carta.placeholder("GLORIA-SEM-METADADOS", TipoCarta.GLORIA);
		partida.preparacao().adicionarCartaGloria("J1", semMetadados);
		RegraJogoException semDados = recusar(partida, "J1", usarCarta("GLORIA-SEM-METADADOS"));
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, semDados.codigo());
		assertTrue(semDados.getMessage().contains("placeholder"));
		assertTrue(semDados.getMessage().contains("efeito não transcrito"));
	}

	@Test
	void cartaOficialProvisoriaNavegarPerfeitamenteFuncionaNaJanelaPermitida() {
		Partida partida = partidaOficial();
		Carta navegar = cartaOficial("CARTA-GLORIA-24");
		assertFalse(navegar.placeholder(), "catálogo oficial consolidado");
		assertTrue(navegar.detalhes().possuiEfeitoConfirmado());
		Gloria gloria = new Gloria(navegar);
		assertTrue(gloria.efeitoProvisorioAplicavel());
		assertTrue(gloria.podeSerUsadaEm(ContextoUso.FORA_COMBATE));
		partida.preparacao().adicionarCartaGloria("J1", navegar);
		int acoesAntes = partida.acoesRestantes();
		int maoAntes = partida.preparacao().cartasGloria("J1").size();

		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("CARTA-GLORIA-24"));
		assertTrue(usou.aplicado());
		assertEquals(EfeitoCarta.NAVEGAR_PERFEITAMENTE, usou.resultado().getString("efeito").orElse(""));
		int adicionais = usou.resultado().getNumber("acoesAdicionais").orElseThrow().intValue();
		assertTrue(adicionais >= 1);
		assertEquals(acoesAntes + adicionais, partida.acoesRestantes());
		assertEquals(maoAntes - 1, partida.preparacao().cartasGloria("J1").size());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().toString().contains("resolucaoGloria"));
		assertFalse(partida.visaoPrivadaPara("J2").paraJson().toString().contains("CARTA-GLORIA-24"));
	}

	@Test
	void efeitoNaoImplementadoNaoConsomeCartaNemAcao() {
		Partida partida = partidaOficial();
		partida.definirContextoUso(ContextoUso.FORA_COMBATE);
		Carta desconhecida = cartaGloria(FixtureFase08.catalogoTeste(), "GLORIA-11");
		partida.preparacao().adicionarCartaGloria("J1", desconhecida);
		int maoAntes = partida.preparacao().cartasGloria("J1").size();
		int acoesAntes = partida.acoesRestantes();

		RegraJogoException erro = recusar(partida, "J1", usarCarta("GLORIA-11"));
		assertEquals(RegraJogoException.EFEITO_NAO_IMPLEMENTADO, erro.codigo());
		assertTrue(erro.getMessage().contains("GLORIA-11"));
		assertTrue(erro.getMessage().contains("EFEITO_NAO_CONFIRMADO"));
		assertEquals(maoAntes, partida.preparacao().cartasGloria("J1").size());
		assertEquals(acoesAntes, partida.acoesRestantes());
	}

	@Test
	void cartaSemJanelaFicaEmPlaceholderAteTranscricao() {
		Partida partida = partidaOficial();
		DetalhesCarta detalhes = new DetalhesCarta("", "", null, null, null, 0,
				EfeitoCarta.naoConfirmado(EfeitoCarta.APRENDIZ_ADEPTO), true, false, false, false,
				java.util.Set.of(), null, java.util.Map.of(), 0, 0, EventoDetalhes.vazio(), "", "", "",
				java.util.Map.of());
		Carta semJanela = new Carta("GLORIA-SEM-JANELA", TipoCarta.GLORIA, "texto", false, true, detalhes);
		partida.preparacao().adicionarCartaGloria("J1", semJanela);
		RegraJogoException erro = recusar(partida, "J1", usarCarta("GLORIA-SEM-JANELA"));
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, erro.codigo());
		assertTrue(erro.getMessage().contains("janelas"));
	}

	@Test
	void especialistaOficialComLocalETipoEstruturadosPodeSerContratado() {
		Partida partida = partidaOficial();
		ZonaMapa caracas = partida.preparacao().catalogo().mapa().portosPorId().get("P11");
		partida.registrarMovimento("J1", caracas.id(), "P11");

		Partida.ResultadoComando contratou = enviar(partida, "J1", especialista("CARTA-GLORIA-55"));
		assertTrue(contratou.aplicado());
		assertTrue(contratou.resultado().getBoolean("contratado").orElse(false));
		List<Especialista> especialistas = partida.especialistasDe("J1");
		assertEquals(1, especialistas.size());
		Especialista contratado = especialistas.get(0);
		assertEquals("CARTA-GLORIA-55", contratado.id());
		assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, contratado.tipo());
		assertEquals("P11", contratado.portoContratacao());
		assertFalse(contratado.placeholder(), "catálogo oficial consolidado");
		assertTrue(contratado.efeitoProvisorioAplicavel());
		assertTrue(contratado.paraJson().getBoolean("dadosProvisorios").orElse(false));
		contratado.exigirEfeitoConfirmado();
	}

	@Test
	void perdoarOficialRemoveRecompensasPeloOuroDisponivelEAbreEscolhaComDuasNacoes() {
		Partida partida = partidaOficial();
		partida.adicionarRecompensa("J1", Nacao.ESPANHA, 2, "TESTE");
		partida.preparacao().adicionarCartaGloria("J1", cartaOficial("CARTA-GLORIA-22"));
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("CARTA-GLORIA-22"));
		assertTrue(usou.aplicado());
		assertEquals(EfeitoCarta.PERDOAR, usou.resultado().getString("efeito").orElse(""));
		assertEquals(2, usou.resultado().getNumber("niveisRemovidos").orElseThrow().intValue());
		assertEquals(ouroAntes - 6, partida.ouro("J1"));
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));

		Partida escolha = partidaOficial();
		escolha.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "TESTE");
		escolha.adicionarRecompensa("J1", Nacao.INGLATERRA, 1, "TESTE");
		escolha.preparacao().adicionarCartaGloria("J1", cartaOficial("CARTA-GLORIA-26"));
		int ouroEscolha = escolha.ouro("J1");
		Partida.ResultadoComando pendente = enviar(escolha, "J1", usarCarta("CARTA-GLORIA-26"));
		assertTrue(pendente.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(escolha.decisaoPendente().opcoes().contains("ESPANHA"));
		assertTrue(escolha.decisaoPendente().opcoes().contains("INGLATERRA"));
		resolverDecisao(escolha, "INGLATERRA");
		assertEquals(0, escolha.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(1, escolha.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertEquals(ouroEscolha - 3, escolha.ouro("J1"));
	}

	@Test
	void malandragemOficialRoubaCincoOurosNoPortoERespeitaComissario() {
		Partida partida = partidaOficial();
		ZonaMapa p01 = partida.preparacao().catalogo().mapa().portosPorId().get("P01");
		partida.registrarMovimento("J1", p01.id(), "P01");
		partida.preparacao().adicionarCartaGloria("J1", cartaOficial("CARTA-GLORIA-23"));
		int ouroJ1 = partida.ouro("J1");
		int ouroJ2 = partida.ouro("J2");
		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("CARTA-GLORIA-23"));
		assertTrue(usou.aplicado());
		assertEquals(EfeitoCarta.MALANDRAGEM, usou.resultado().getString("efeito").orElse(""));
		assertEquals(ouroJ1 + 5, partida.ouro("J1"));
		assertEquals(ouroJ2 - 5, partida.ouro("J2"));

		Partida imunidade = partidaOficial();
		ZonaMapa p11 = imunidade.preparacao().catalogo().mapa().portosPorId().get("P11");
		imunidade.registrarMovimento("J2", p11.id(), "P11");
		enviar(imunidade, "J1", passar());
		assertEquals("J2", imunidade.jogadorAtivo());
		assertTrue(enviar(imunidade, "J2", especialista("CARTA-GLORIA-55")).aplicado());
		enviar(imunidade, "J2", passar());
		assertEquals("J1", imunidade.jogadorAtivo());
		imunidade.registrarMovimento("J1", p01.id(), "P01");
		imunidade.preparacao().adicionarCartaGloria("J1", cartaOficial("CARTA-GLORIA-23"));
		int maoAntes = imunidade.preparacao().cartasGloria("J1").size();
		int ouroAntes = imunidade.ouro("J1");
		RegraJogoException semAlvo = recusar(imunidade, "J1", usarCarta("CARTA-GLORIA-23"));
		assertEquals(RegraJogoException.ALVO_INVALIDO, semAlvo.codigo());
		assertTrue(semAlvo.getMessage().contains("comissário"));
		assertEquals(maoAntes, imunidade.preparacao().cartasGloria("J1").size());
		assertEquals(ouroAntes, imunidade.ouro("J1"));
	}

	@Test
	void atividadeNavalOficialPagaCincoOurosGastaAcaoEMoveNpc() {
		Partida partida = partidaOficial();
		partida.visaoPrivadaPara("J1");
		partida.inserirNpc(new Npc("N-GLORIA", "Capitão Teste", CategoriaNpc.NAVAL, Nacao.INGLATERRA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 2), "Z01", true));
		partida.preparacao().adicionarCartaGloria("J1", cartaOficial("CARTA-GLORIA-50"));
		int ouroAntes = partida.ouro("J1");
		int acoesAntes = partida.acoesRestantes();
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		Partida.ResultadoComando usou = enviar(partida, "J1", usarCarta("CARTA-GLORIA-50"));
		assertTrue(usou.aplicado());
		assertEquals(EfeitoCarta.ATIVIDADE_NAVAL, usou.resultado().getString("efeito").orElse(""));
		if (partida.decisaoPendente() != null) {
			List<String> opcoes = partida.decisaoPendente().opcoes();
			String escolha = opcoes.stream().filter(opcao -> opcao.startsWith("N-GLORIA->"))
					.findFirst().orElseThrow();
			resolverDecisao(partida, escolha);
		}
		Npc movido = partida.npcPorId("N-GLORIA").orElseThrow();
		assertNotEquals("Z01", movido.zonaId());
		assertEquals(ouroAntes - 5, partida.ouro("J1"));
		assertEquals(acoesAntes - 1, partida.acoesRestantes());
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
	}

	@Test
	void carpinteiroProvisorioReparaUmImpactoNoFimDoTurno() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", especialista("GLORIA-08")).aplicado());
		assertEquals(1, partida.especialistasDe("J1").size());
		ObjetoJson dados = partida.visaoPrivadaPara("J1").paraJson().getObject("dados").orElseThrow();
		ObjetoJson.Builder novo = ObjetoJson.builder();
		for (String chave : dados.keys()) {
			if (!"danos".equals(chave)) {
				novo.put(chave, dados.get(chave));
			}
		}
		novo.put("danos", ObjetoJson.builder()
				.put("casco", BigDecimal.ONE)
				.put("carga", BigDecimal.ZERO)
				.put("mastros", BigDecimal.ZERO)
				.put("tripulacao", BigDecimal.ZERO)
				.put("canhoes", BigDecimal.ZERO)
				.build());
		partida.definirEstadoPrivado("J1", novo.build());
		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO));
		enviar(partida, "J1", passar());
		assertEquals(0, partida.dano("J1", LocalImpacto.CASCO));
	}

	@Test
	void especialistaEExpostoPublicamenteENaoDuplicaTipo() {
		Partida partida = FixtureFase08.partida();
		Partida.ResultadoComando contratou = enviar(partida, "J1", especialista("GLORIA-07"));
		assertTrue(contratou.aplicado());
		assertTrue(contratou.resultado().getBoolean("contratado").orElse(false));
		List<Especialista> especialistas = partida.especialistasDe("J1");
		assertEquals(1, especialistas.size());
		assertEquals(TipoEspecialista.MEDICO_DO_NAVIO, especialistas.get(0).tipo());
		assertFalse(especialistas.get(0).efeitoConfirmado(), "efeito não confirmado fica marcado");
		RegraJogoException efeitoBloqueado = assertThrows(RegraJogoException.class,
				() -> especialistas.get(0).exigirEfeitoConfirmado());
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, efeitoBloqueado.codigo());
		assertTrue(efeitoBloqueado.getMessage().contains("GLORIA-07"));
		String publica = partida.visaoPublicaPara("J2").paraJson().toString();
		assertTrue(publica.contains("GLORIA-07"));
		assertTrue(publica.contains("MEDICO_DO_NAVIO"));
		assertTrue(publica.contains("\"jogador\":\"J1\"") || publica.contains("J1"));

		avancarParaProximoTurnoDeJ1(partida);
		RegraJogoException duplicado = recusar(partida, "J1", especialista("GLORIA-09"));
		assertEquals(RegraJogoException.ESPECIALISTA_DUPLICADO, duplicado.codigo());
		assertTrue(enviar(partida, "J1", especialista("GLORIA-08")).aplicado());
		assertEquals(2, partida.especialistasDe("J1").size(), "tipos diferentes podem coexistir");
		RegraJogoException portoErrado = recusar(partida, "J1", especialista("GLORIA-10"));
		assertEquals(RegraJogoException.ESPECIALISTA_PORTO_INVALIDO, portoErrado.codigo());
		RegraJogoException placeholder = recusar(partida, "J1", especialista("GLORIA-99"));
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, placeholder.codigo());
		assertTrue(placeholder.getMessage().contains("GLORIA-99"));
	}

	@Test
	void falhaNoTesteDeEspecialistaPermitePagarDoisOurosOuDesistir() {
		FaceDado[] falha = new FaceDado[] { FaceDado.UM, FaceDado.DOIS };
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(falha));
		Partida.ResultadoComando tentativa = enviar(partida, "J1", especialista("GLORIA-07"));
		assertTrue(tentativa.aplicado());
		assertTrue(tentativa.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(partida.especialistasDe("J1").isEmpty());
		assertEquals(10, partida.ouro("J1"));
		assertEquals(List.of(Partida.OPCAO_PAGAR_DOIS, Partida.OPCAO_DESISTIR),
				partida.decisaoPendente().opcoes());

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", Partida.OPCAO_PAGAR_DOIS)
				.build()).aplicado());
		assertEquals(1, partida.especialistasDe("J1").size());
		assertEquals(8, partida.ouro("J1"), "falha permite pagar 2 ouros pela contratação");
		assertTrue(partida.visaoPublicaPara("J2").paraJson().toString().contains("GLORIA-07"));

		Partida outra = FixtureFase08.partida(Dado.comResultadosFixos(falha));
		assertTrue(enviar(outra, "J1", especialista("GLORIA-07")).aplicado());
		assertTrue(enviar(outra, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", outra.decisaoPendente().id())
				.put("opcao", Partida.OPCAO_DESISTIR)
				.build()).aplicado());
		assertTrue(outra.especialistasDe("J1").isEmpty());
		assertEquals(10, outra.ouro("J1"));
	}

	@Test
	void auditoriaDeCatalogoClassificaEfeitosComoConfirmadosOuPlaceholder() {
		Catalogo real = CatalogoXml.carregar();
		assertTrue(real.cartas().stream().noneMatch(Carta::placeholder),
				"catálogo oficial consolidado sem placeholder");
		assertTrue(real.cartas().stream().noneMatch(carta -> carta.detalhes().placeholder()),
				"detalhes oficiais consolidados sem placeholder");

		Catalogo fixture = FixtureFase08.catalogoTeste();
		assertTrue(fixture.cartas().stream().allMatch(this::classificado));
		assertTrue(fixture.cartas(TipoCarta.GLORIA).stream()
				.anyMatch(carta -> carta.detalhes().possuiEfeitoConfirmado()));
		assertTrue(fixture.cartas(TipoCarta.MISSAO).stream().anyMatch(Carta::placeholder));
	}

	private boolean classificado(Carta carta) {
		if (carta.placeholder()) {
			return true;
		}
		DetalhesCarta detalhes = carta.detalhes();
		if (detalhes.placeholder()) {
			return true;
		}
		if (!detalhes.possuiEfeitoConfirmado()) {
			return true;
		}
		return EfeitoCarta.MISSAO_PADRAO.equals(detalhes.efeito().codigo())
				|| EfeitoCarta.RUMOR_PADRAO.equals(detalhes.efeito().codigo())
				|| EfeitoCarta.NAVEGAR_PERFEITAMENTE.equals(detalhes.efeito().codigo());
	}
}
