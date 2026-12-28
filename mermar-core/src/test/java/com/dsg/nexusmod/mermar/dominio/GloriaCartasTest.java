package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobertura de uso de cada uma das 70 cartas de glória do catálogo oficial. */
class GloriaCartasTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Partida partidaOficial(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-GLORIA-CARTAS", List.of(J1, J2), preparacao, dado);
	}

	private static Partida partidaOficial() {
		return partidaOficial(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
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

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static void adicionarCarta(Partida partida, String id) {
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(id));
	}

	private static Partida.ResultadoComando usar(Partida partida, String id) {
		adicionarCarta(partida, id);
		Partida.ResultadoComando resultado = enviar(partida, J1, usarCarta(id));
		assertTrue(resultado.aplicado(), "carta deveria ser usada: " + id);
		return resultado;
	}

	private static void posicionar(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
	}

	private static void adicionarEstado(Partida partida, String jogador, ObjetoJson extras) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		for (String chave : extras.keys()) {
			builder.put(chave, extras.get(chave));
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("ouro", BigDecimal.valueOf(ouro)).build());
	}

	private static void definirCarga(Partida partida, String jogador, List<String> ids) {
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("carga", ListaJson.ofStrings(ids)).build());
	}

	private static void definirDanos(Partida partida, String jogador, LocalImpacto local, int pontos) {
		ObjetoJson danosAtuais = partida.estadoPrivado(jogador) == null ? null
				: partida.estadoPrivado(jogador).getObject("danos").orElse(null);
		ObjetoJson.Builder danos = ObjetoJson.builder();
		if (danosAtuais != null) {
			for (String chave : danosAtuais.keys()) {
				danos.put(chave, danosAtuais.get(chave));
			}
		}
		danos.put(local.name().toLowerCase(java.util.Locale.ROOT), BigDecimal.valueOf(pontos));
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("danos", danos.build()).build());
	}

	private static void definirTripulacao(Partida partida, String jogador, int valor) {
		adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("tripulacaoAtual", BigDecimal.valueOf(valor)).build());
	}

	private static List<String> cargasDaMercadoria(String mercadoria, int quantidade) {
		List<String> ids = new ArrayList<>();
		for (Carta carta : CATALOGO.cartas(TipoCarta.CARGA)) {
			if (ids.size() >= quantidade) {
				break;
			}
			if (mercadoria.equalsIgnoreCase(CATALOGO.mercadoriaDaCarta(carta.id()).orElse(""))) {
				ids.add(carta.id());
			}
		}
		assertTrue(ids.size() >= quantidade, "cargas suficientes para " + mercadoria);
		return ids;
	}

	private static void inserirNpcNaval(Partida partida, String zona) {
		partida.inserirNpc(new Npc("NPC-NAV", "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
	}

	private static void assertEspecialistaOficial(int numero, TipoEspecialista tipo) {
		String id = String.format("CARTA-GLORIA-%02d", numero);
		Carta carta = cartaOficial(id);
		Partida partida = partidaOficial();
		partida.rodada();
		String porto = carta.detalhes().local();
		posicionar(partida, J1, porto);

		Partida.ResultadoComando resultado = enviar(partida, J1, especialista(id));

		assertTrue(resultado.aplicado());
		assertTrue(resultado.resultado().getBoolean("contratado").orElse(false));
		Especialista contratado = partida.especialistasDe(J1).stream()
				.filter(especialista -> especialista.id().equals(id)).findFirst().orElseThrow();
		assertEquals(tipo, contratado.tipo());
		assertEquals(porto, contratado.portoContratacao());
	}

	@Test
	void carta01AprendizAdeptoRepeteEfeitoDeOutroJogador() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial("CARTA-GLORIA-24"));
		assertTrue(enviar(partida, J1, passar()).aplicado());
		assertTrue(enviar(partida, J2, usarCarta("CARTA-GLORIA-24")).aplicado());
		assertTrue(enviar(partida, J2, passar()).aplicado());

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-01");

		assertEquals("CARTA-GLORIA-24", usou.resultado().getString("cartaRepetida").orElse(""));
		assertEquals(EfeitoCarta.NAVEGAR_PERFEITAMENTE,
				usou.resultado().getString("efeitoRepetido").orElse(""));
	}

	@Test
	void cartasDeRerrolagemEAprendizSaoResolvidasUmaVezENaoPermitemCopiarAprendiz() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial("CARTA-GLORIA-27"));
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial("CARTA-GLORIA-01"));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-01"));
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		assertTrue(enviar(partida, J1, passar()).aplicado());
		assertTrue(enviar(partida, J2, usarCarta("CARTA-GLORIA-27")).aplicado());
		assertTrue(enviar(partida, J2, passar()).aplicado());
		Partida.ResultadoComando copia = enviar(partida, J1, usarCarta("CARTA-GLORIA-01"));

		assertEquals("CARTA-GLORIA-27", copia.resultado().getString("cartaRepetida").orElse(""));
		assertEquals(EfeitoCarta.RERROLAR_CANHAO,
				copia.resultado().getString("efeitoRepetido").orElse(""));
		List<TestePericia> testesCarta = partida.testesPericia().stream()
				.filter(teste -> "CARTA_GLORIA".equals(teste.contexto())).toList();
		assertEquals(List.of(J2, J1), testesCarta.stream().map(TestePericia::jogadorId).toList(),
				"a rerrolagem copiada resolve depois da carta original");
		assertEquals(descarteAntes + 2, partida.preparacao().cartasGloriaNoDescarte());
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.noneMatch(carta -> "CARTA-GLORIA-27".equals(carta.id())));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> "CARTA-GLORIA-01".equals(carta.id())));

		assertEquals("CARTA-GLORIA-27",
				partida.preparacao().removerCartaGloriaDoDescarte("CARTA-GLORIA-27").orElseThrow().id());
		assertEquals("CARTA-GLORIA-01",
				partida.preparacao().removerCartaGloriaDoDescarte("CARTA-GLORIA-01").orElseThrow().id());
		assertEquals(descarteAntes, partida.preparacao().cartasGloriaNoDescarte());

		assertTrue(enviar(partida, J1, passar()).aplicado());
		long sequencia = partida.ultimaSequencia(J2) + 1;
		int testesAntesDaCopiaProibida = partida.testesPericia().size();
		RegraJogoException copiarAprendiz = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(J2, sequencia, usarCarta("CARTA-GLORIA-01")));
		assertEquals(RegraJogoException.EVENTO_INVALIDO, copiarAprendiz.codigo());
		assertEquals(testesAntesDaCopiaProibida, partida.testesPericia().size(),
				"a tentativa proibida não executa o efeito pela segunda vez");
		assertTrue(partida.preparacao().cartasGloria(J2).stream()
				.anyMatch(carta -> "CARTA-GLORIA-01".equals(carta.id())),
				"a cópia proibida não consome a carta nem dispara novo efeito");
		assertEquals(descarteAntes, partida.preparacao().cartasGloriaNoDescarte());
	}

	@Test
	void carta02SobreviventeConservaCapitaoAposDerrota() {
		Partida partida = partidaOficial();
		partida.rodada();
		definirTripulacao(partida, J1, 0);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-02");
		assertTrue(usou.resultado().getBoolean("protegido").orElse(false));

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);

		assertEquals(J2, tripulacao.vencedorId());
		assertFalse(partida.capitaoMorto(J1));
	}

	@Test
	void carta02SobreviventeRetornaNoPortoDeOrigemComEscolhaDeNavio() {
		Partida partida = partidaOficial();
		partida.rodada();
		String portoOrigem = partida.preparacao().capitao(J1).portoOrigem();
		String zonaOrigem = partida.preparacao().zonaDoPorto(portoOrigem);
		definirTripulacao(partida, J1, 0);
		usar(partida, "CARTA-GLORIA-02");

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		assertEquals(J2, tripulacao.vencedorId());
		assertFalse(partida.capitaoMorto(J1));
		assertEquals(J2, partida.jogadorAtivo(), "turno de J1 encerra com o retorno pendente");
		ObjetoJson pendente = partida.visaoPrivadaPara(J1).paraJson()
				.getObject("retornoPortoOrigem").orElseThrow();
		assertEquals(portoOrigem, pendente.getString("portoOrigem").orElse(""));
		assertTrue(pendente.getBoolean("escolhaPendente").orElse(false));

		assertTrue(enviar(partida, J2, passar()).aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "retorno abre decisão no início do próximo turno");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_RETORNO_SOBREVIVENTE));
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of(TipoNavio.ESCUNA.name(), TipoNavio.CARAVELA.name()), decisao.opcoes());
		assertEquals("", partida.jogadorAtivo(), "turno bloqueado até a escolha do navio");

		assertTrue(resolverDecisao(partida, TipoNavio.CARAVELA.name()).aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio(J1).tipo());
		PosicaoNavio posicao = partida.posicaoNavio(J1);
		assertTrue(posicao.emPorto(), "retorno posiciona o jogador no porto de origem");
		assertEquals(zonaOrigem, posicao.zonaId());
		assertEquals(portoOrigem, posicao.portoId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> "CARTA-GLORIA-02".equals(carta.id())),
				"carta de Sobrevivente é consumida");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("retornoPortoOrigem").isEmpty(),
				"estado temporário é limpo ao aplicar o retorno");
		ObjetoJson resumo = partida.visaoPrivadaPara(J1).paraJson()
				.getObject("resumoTurno").orElseThrow();
		ObjetoJson retorno = resumo.getObject("retornoPortoOrigem").orElseThrow();
		assertEquals(portoOrigem, retorno.getString("portoOrigem").orElse(""));
		assertEquals(TipoNavio.CARAVELA.name(), retorno.getString("navio").orElse(""));
		assertFalse(retorno.getBoolean("escolhaPendente").orElse(true));
		assertTrue(partida.acessoVisao().resolucaoGloria(J1).detalhe().contains("retorno no porto de origem"));
	}

	@Test
	void carta02SobreviventeAplicaBensDoNavioPerdidoEPremiaDerrotador() {
		Partida partida = partidaOficial();
		partida.rodada();
		String cargaId = CATALOGO.cartas(TipoCarta.CARGA).get(0).id();
		adicionarEstado(partida, J1, ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("carga", ListaJson.ofStrings(List.of(cargaId)))
				.put("modificacoes", ListaJson.ofStrings(List.of(TipoModificacao.PORAO_ESTENDIDO.name())))
				.put("armasEspeciais", ListaJson.ofStrings(List.of("ARMA-01")))
				.build());
		Carta especialistaCarta = CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.detalhes().especialista() != null).findFirst().orElseThrow();
		partida.acessoEfeitos().definirEspecialistas(J1,
				List.of(new Especialista(J1, especialistaCarta, especialistaCarta.detalhes())));
		Carta missaoCarta = CATALOGO.cartas(TipoCarta.MISSAO).get(0);
		partida.definirModoTeste(true);
		assertTrue(enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
				.put("tipo", TipoCarta.MISSAO.name())
				.put("carta", missaoCarta.id())
				.build()).aplicado());
		partida.definirModoTeste(false);
		Carta rumorCarta = CATALOGO.cartas(TipoCarta.RUMOR).get(0);
		partida.acessoEfeitos().adicionarRumorSecreto(J1, new Rumor(rumorCarta));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-03"));
		Nacao nacaoJ2 = partida.preparacao().capitao(J2).nacionalidade();
		Nacao nacaoRecompensa = nacaoJ2 == Nacao.FRANCA ? Nacao.INGLATERRA : Nacao.FRANCA;
		partida.adicionarRecompensa(J1, nacaoRecompensa, 1, "teste");
		int ouroJ2Antes = partida.ouro(J2);
		definirTripulacao(partida, J1, 0);
		usar(partida, "CARTA-GLORIA-02");

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);

		assertEquals(J2, tripulacao.vencedorId());
		assertFalse(partida.capitaoMorto(J1));
		assertEquals(0, partida.ouro(J1));
		assertTrue(partida.carga(J1).isEmpty());
		assertTrue(partida.modificacoes(J1).isEmpty());
		assertTrue(partida.armasEspeciais(J1).isEmpty());
		assertTrue(partida.especialistasDe(J1).isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> "CARTA-GLORIA-03".equals(carta.id())),
				"cartas de glória são mantidas");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> "CARTA-GLORIA-02".equals(carta.id())),
				"não recebe novas cartas de glória pela morte");
		assertTrue(partida.rumoresSecretosDe(J1).stream()
				.anyMatch(rumor -> rumor.carta().id().equals(rumorCarta.id())),
				"rumores são mantidos");
		assertTrue(partida.missaoDoJogador(J1).isPresent(), "missão é mantida");
		assertEquals(1, partida.tabuleiro().recompensa(J1, nacaoRecompensa),
				"recompensas são mantidas");
		assertTrue(partida.ouro(J2) >= ouroJ2Antes + 5,
				"derrotador recebe o prêmio aplicável pela derrota do pirata");
	}

	@Test
	void carta02SobreviventeRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-02");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-02")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("CARTA-GLORIA-02")
				|| erro.getMessage().contains("Sobrevivente"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> "CARTA-GLORIA-02".equals(carta.id())),
				"uso direto rejeitado não consome a carta");
	}

	@Test
	void derrotaSemSobreviventeMantemFluxoNormalDeMorte() {
		Partida partida = partidaOficial();
		partida.rodada();
		definirTripulacao(partida, J1, 0);

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);

		assertEquals(J2, tripulacao.vencedorId());
		assertTrue(partida.capitaoMorto(J1));
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("retornoPortoOrigem").isEmpty());
	}

	private static Partida.ResultadoComando resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao);
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	@Test
	void carta03AcumularEmQualquerPortoPermiteEnterrarOuro() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionar(partida, J1, "P02");
		definirOuro(partida, J1, 10);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-03");
		assertEquals("P02", usou.resultado().getString("porto").orElse(""));

		Partida.ResultadoComando enterro = enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(5))
				.build());

		assertTrue(enterro.aplicado());
		assertEquals(5, partida.ouroEnterrado(J1));
	}

	@Test
	void carta04ContrabandoRejeitaUsoDiretoForaDaVenda() {
		Partida partida = partidaOficial();
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-04");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-04")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Contrabando"), erro.getMessage());
		assertTrue(erro.getMessage().contains("vender mercadorias"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-04")), "carta mantida na mão");
		assertTrue(partida.testesPericia().isEmpty());
	}

	@Test
	void carta05MotimRejeitaUsoDiretoForaDoGatilho() {
		assertMotimRejeitaUsoDireto("CARTA-GLORIA-05");
	}

	private static void assertMotimRejeitaUsoDireto(String cartaId) {
		Partida partida = partidaOficial();
		partida.rodada();
		adicionarCarta(partida, cartaId);
		int testesAntes = partida.testesPericia().size();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta(cartaId)));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Motim"), erro.getMessage());
		assertTrue(erro.getMessage().contains("venda ou ataque mercante"), erro.getMessage());
		assertFalse(erro.getMessage().contains(cartaId), erro.getMessage());
		assertEquals(testesAntes, partida.testesPericia().size(), "uso direto não executa teste");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(cartaId)), "uso direto rejeitado não consome a carta");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void carta06ExploracaoHabilRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-06");
		int testesAntes = partida.testesPericia().size();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-06")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Exploração hábil"), erro.getMessage());
		assertTrue(erro.getMessage().contains("Rastrear"), erro.getMessage());
		assertEquals(testesAntes, partida.testesPericia().size(), "não deve criar novo teste");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-06")), "carta deve permanecer na mão");
	}

	@Test
	void carta07FalsasAcusacoesAtribuiRecompensaAPirataNoMar() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionar(partida, J1, "P01");
		posicionarNoMar(partida, J2, "Z01");
		partida.adicionarRecompensa(J2, Nacao.FRANCA, 1, "teste");

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-07");

		assertEquals(J2, usou.resultado().getString("alvo").orElse(""));
		assertEquals(1, partida.tabuleiro().recompensa(J2, Nacao.INGLATERRA));
	}

	@Test
	void carta08TramarTransfereRecompensaParaJogadorNoMar() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J2, "Z01");
		partida.adicionarRecompensa(J1, Nacao.FRANCA, 1, "teste");
		partida.adicionarRecompensa(J2, Nacao.INGLATERRA, 1, "teste");

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-08");

		assertTrue(usou.resultado().getBoolean("transferida").orElse(false));
		assertEquals(0, partida.tabuleiro().recompensa(J1, Nacao.FRANCA));
		assertEquals(1, partida.tabuleiro().recompensa(J2, Nacao.FRANCA));
	}

	@Test
	void carta09MotimRejeitaUsoDiretoForaDoGatilho() {
		assertMotimRejeitaUsoDireto("CARTA-GLORIA-09");
	}

	@Test
	void carta10OAZaradoDescartaEspecialistaDoAlvoQueFalha() {
		Partida partida = partidaOficial(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.UM));
		partida.rodada();
		posicionar(partida, J2, "P11");
		assertTrue(enviar(partida, J1, passar()).aplicado());
		assertTrue(enviar(partida, J2, especialista("CARTA-GLORIA-55")).aplicado());
		assertTrue(enviar(partida, J2, passar()).aplicado());

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-10");

		assertEquals(J2, usou.resultado().getString("alvo").orElse(""));
		assertTrue(usou.resultado().getBoolean("descartado").orElse(false));
		assertTrue(partida.especialistasDe(J2).isEmpty());
	}

	@Test
	void carta11TraidoRejeitaUsoDiretoForaDaAcaoDePorto() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		partida.adicionarRecompensa(J1, Nacao.FRANCA, 1, "teste");
		definirOuro(partida, J1, 10);
		adicionarCarta(partida, "CARTA-GLORIA-11");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-11")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertEquals(10, partida.ouro(J1), "uso direto rejeitado não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-11")), "carta mantida na mão");
	}

	@Test
	void carta12NeblinaDeclaraCapacidadeDeInicioDeCombate() {
		Gloria gloria = new Gloria(cartaOficial("CARTA-GLORIA-12"));
		assertTrue(com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(),
						com.dsg.nexusmod.mermar.dominio.efeito.EfeitoInicioCombate.class)
				.map(com.dsg.nexusmod.mermar.dominio.efeito.EfeitoInicioCombate::bloqueiaArmasLongoAlcance)
				.orElse(false));
	}

	@Test
	void carta13EscoltaRejeitaUsoDiretoForaDoInicioDoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionar(partida, J1, "P01");
		inserirNpcNaval(partida, "Z01");
		definirOuro(partida, J1, 10);
		adicionarCarta(partida, "CARTA-GLORIA-13");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-13")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertEquals(10, partida.ouro(J1), "uso direto rejeitado não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-13")), "carta mantida na mão");
	}

	@Test
	void carta14ReparosEmergenciaisCancelaUmImpacto() {
		Partida partida = partidaOficial();
		partida.rodada();
		definirDanos(partida, J1, LocalImpacto.CASCO, 2);
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-14");

		assertEquals(1, usou.resultado().getNumber("impactosCancelados").orElseThrow().intValue());
		assertEquals(1, partida.dano(J1, LocalImpacto.CASCO));
	}

	@Test
	void carta15BrindemRapazesRejeitaUsoDiretoForaDaAcaoDePorto() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-15");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-15")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-15")), "carta mantida na mão");
	}

	@Test
	void carta16PresaFacilRolaDadoPorRecompensa() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		partida.adicionarRecompensa(J1, Nacao.INGLATERRA, 1, "teste");

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-16");

		assertEquals(1, usou.resultado().getNumber("dadosRolados").orElseThrow().intValue());
		assertEquals(1, usou.resultado().getNumber("sucessos").orElseThrow().intValue());
	}

	@Test
	void carta17RerrolarCombateDeTripulacaoRejeitaUsoDireto() {
		assertUsoDiretoRejeitado("CARTA-GLORIA-17");
	}

	@Test
	void carta18RerrolarCombateDeTripulacaoRejeitaUsoDireto() {
		assertUsoDiretoRejeitado("CARTA-GLORIA-18");
	}

	private static void assertUsoDiretoRejeitado(String cartaId) {
		for (ContextoUso contexto : List.of(ContextoUso.COMBATE_TRIPULACAO, ContextoUso.ATAQUE_MERCANTE)) {
			Partida partida = partidaOficial();
			partida.rodada();
			partida.definirContextoUso(contexto);
			adicionarCarta(partida, cartaId);
			RegraJogoException erro = assertThrows(RegraJogoException.class,
					() -> enviar(partida, J1, usarCarta(cartaId)));
			assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo(), contexto.name());
			assertTrue(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(cartaId)),
					"o uso direto rejeitado não consome a carta: " + cartaId);
		}
	}

	@Test
	void carta19EscoltaRejeitaUsoDiretoForaDoInicioDoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionar(partida, J1, "P01");
		inserirNpcNaval(partida, "Z01");
		definirOuro(partida, J1, 10);
		adicionarCarta(partida, "CARTA-GLORIA-19");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-19")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertEquals(10, partida.ouro(J1), "uso direto rejeitado não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-19")), "carta mantida na mão");
	}

	@Test
	void carta20PresaFacilRolaDadoPorRecompensa() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		partida.adicionarRecompensa(J1, Nacao.INGLATERRA, 1, "teste");
		partida.adicionarRecompensa(J1, Nacao.FRANCA, 1, "teste");

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-20");

		assertEquals(2, usou.resultado().getNumber("dadosRolados").orElseThrow().intValue());
		assertEquals(2, usou.resultado().getNumber("sucessos").orElseThrow().intValue());
	}

	@Test
	void carta21RerrolarCombateDeTripulacaoRejeitaUsoDireto() {
		assertUsoDiretoRejeitado("CARTA-GLORIA-21");
	}

	@Test
	void carta22PerdoarRemoveRecompensa() {
		assertPerdao("CARTA-GLORIA-22");
	}

	@Test
	void carta23MalandragemRoubaCincoOuros() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionar(partida, J1, "P01");
		int ouroJ1 = partida.ouro(J1);
		int ouroJ2 = partida.ouro(J2);

		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-23");

		assertEquals(EfeitoCarta.MALANDRAGEM, usou.resultado().getString("efeito").orElse(""));
		assertEquals(ouroJ1 + 5, partida.ouro(J1));
		assertEquals(ouroJ2 - 5, partida.ouro(J2));
	}

	@Test
	void carta24NavegarPerfeitamenteConcedeAcaoAdicional() {
		assertNavegarPerfeitamente("CARTA-GLORIA-24");
	}

	@Test
	void carta25NavegarPerfeitamenteConcedeAcaoAdicional() {
		assertNavegarPerfeitamente("CARTA-GLORIA-25");
	}

	@Test
	void carta26PerdoarRemoveRecompensa() {
		assertPerdao("CARTA-GLORIA-26");
	}

	@Test
	void carta27RerrolarCanhaoExecutaNovoTesteDeNavegacao() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-27");
		assertTrue(usou.resultado().getBoolean("rerrolado").orElse(false));
	}

	@Test
	void carta28RecargaRapidaRejeitaUsoDiretoNoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-28");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-28")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("janela após causar impactos de canhão"),
				erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-28")),
				"carta não é consumida na rejeição");
	}

	@Test
	void carta29RerrolarNavegacaoExecutaNovoTeste() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-29");
		assertTrue(usou.resultado().getBoolean("rerrolado").orElse(false));
	}

	@Test
	void carta30RecargaRapidaNaoSeAplicaAoAtaqueMercante() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		adicionarCarta(partida, "CARTA-GLORIA-30");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-30")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("não se aplica ao ataque mercante"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-30")),
				"carta não é consumida na rejeição");
	}

	@Test
	void carta31TiroFrouxoRejeitaUsoDiretoNoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-31");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-31")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-31")),
				"carta não é consumida na rejeição");
	}

	@Test
	void carta32EvitarAbordagemRejeitaUsoDiretoNoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-32");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-32")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-32")),
				"carta não é consumida na rejeição");
	}

	@Test
	void carta33RerrolarCanhaoExecutaNovoTesteDeNavegacao() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-33");
		assertTrue(usou.resultado().getBoolean("rerrolado").orElse(false));
	}

	@Test
	void carta34RajadaDeVentoRejeitaUsoDiretoNoCombate() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-34");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-34")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-34")),
				"carta não é consumida na rejeição");
	}

	@Test
	void carta35RerrolarCanhaoExecutaNovoTesteDeNavegacao() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-35");
		assertTrue(usou.resultado().getBoolean("rerrolado").orElse(false));
	}

	@Test
	void carta36NeblinaDeclaraCapacidadeDeIconeLivreNoMercante() {
		Gloria gloria = new Gloria(cartaOficial("CARTA-GLORIA-36"));
		assertTrue(com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(),
						com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante.class)
				.map(capacidade -> capacidade.tipoCancelamento()
						== com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante.TipoCancelamento.ICONE_LIVRE)
				.orElse(false));
	}

	@Test
	void carta37NavioComUmaHistoriaPreservaNavioNaDerrotaSemReivindicacao() {
		executarPreservacaoNavioComUmaHistoria("CARTA-GLORIA-37");
	}

	@Test
	void carta38AmizadeConvenienteConverteFalhaDeInfluencia() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-38");
		assertTrue(usou.resultado().getBoolean("convertido").orElse(false));
		assertTrue(usou.resultado().getObject("teste").orElseThrow().getBoolean("sucesso").orElse(false));
	}

	@Test
	void carta39VitimaDeInfluenciaRejeitaUsoDiretoForaDoGatilho() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J2, "Z01");
		adicionarCarta(partida, "CARTA-GLORIA-39");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-39")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Vítima de influência"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-39")), "carta deve permanecer na mão");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void carta40NavioComUmaHistoriaPreservaNavioNaDerrotaSemReivindicacao() {
		executarPreservacaoNavioComUmaHistoria("CARTA-GLORIA-40");
	}

	private static void executarPreservacaoNavioComUmaHistoria(String cartaId) {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		adicionarCarta(partida, cartaId);
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirDanos(partida, J1, LocalImpacto.MASTROS, 1);
		definirTripulacao(partida, J1, 0);
		TipoNavio tipoOriginal = partida.preparacao().navio(J1).tipo();

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		assertEquals(J2, tripulacao.vencedorId());
		assertTrue(partida.capitaoMorto(J1));
		assertTrue(partida.saquePendente(J2).isPresent());
		assertNull(partida.decisaoPendente(),
				"a oferta aguarda a decisão do adversário sobre reivindicar o navio");

		// O adversário saqueia sem capturar/reivindicar o navio.
		partida.aplicarSaque(J2, Saque.Escolha.nenhuma());

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "derrota sem reivindicação deve oferecer a carta");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_NAVIO_HISTORIA), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of("NAO_USAR", "USAR"), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Navio com uma história"), decisao.descricao());
		assertTrue(decisao.descricao().contains(tipoOriginal.rotulo()), decisao.descricao());
		ObjetoJson navioPendente = partida.visaoPrivadaPara(J1).paraJson()
				.getObject("navioPreservado").orElseThrow();
		assertEquals(tipoOriginal.name(), navioPendente.getString("navio").orElse(""));
		assertEquals("Z01", navioPendente.getString("zona").orElse(""));
		assertTrue(navioPendente.getBoolean("escolhaPendente").orElse(false));
		assertEquals(partida.visaoPublicaPara(J1).paraJson(), partida.visaoPublicaPara(J2).paraJson(),
				"visão pública permanece igual entre jogadores");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().getObject("navioPreservado").isEmpty());
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().getObject("decisaoPendente").isEmpty());

		assertTrue(resolverDecisao(partida, "USAR").aplicado());
		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> carta.id().equals(cartaId)), "carta é descartada ao usar");
		ObjetoJson navioConfirmado = partida.visaoPrivadaPara(J1).paraJson()
				.getObject("navioPreservado").orElseThrow();
		assertEquals(tipoOriginal.name(), navioConfirmado.getString("navio").orElse(""));
		assertFalse(navioConfirmado.getBoolean("escolhaPendente").orElse(true));
		assertTrue(partida.acessoVisao().resolucaoGloria(J1).detalhe()
				.contains("Navio com uma história"));
		assertEquals(cartaId, partida.acessoEfeitos().ultimoUsoGloriaDeOutroJogador(J2)
				.orElseThrow().carta().id(), "uso da carta é registrado para reações");
		assertTrue(partida.visaoPublicaPara(J2).paraJson().toString()
				.contains("Navio com uma história"), "evento público do uso");

		assertEquals(J2, partida.jogadorAtivo());
		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());
		assertFalse(partida.capitaoMorto(J1));
		assertFalse(partida.capitaoEmSucessao(J1));
		assertEquals(tipoOriginal, partida.preparacao().navio(J1).tipo());
		assertEquals(1, partida.dano(J1, LocalImpacto.CASCO));
		assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS));
		assertEquals(0, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertEquals(partida.preparacao().navio(J1).tripulacao(), partida.tripulacaoAtual(J1),
				"tripulação é recuperada");
		PosicaoNavio posicao = partida.posicaoNavio(J1);
		assertEquals("Z01", posicao.zonaId(), "novo capitão inicia na mesma zona do combate");
		assertFalse(posicao.emPorto());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado").isEmpty(),
				"estado temporário é limpo ao aplicar a sucessão");
		ObjetoJson resumo = partida.visaoPrivadaPara(J1).paraJson()
				.getObject("resumoTurno").orElseThrow();
		ObjetoJson navioResumo = resumo.getObject("navioPreservado").orElseThrow();
		assertEquals(tipoOriginal.name(), navioResumo.getString("navio").orElse(""));
		assertEquals("Z01", navioResumo.getString("zona").orElse(""));
		assertEquals(2, navioResumo.getNumber("danoTotal").orElseThrow().intValue());
		assertTrue(navioResumo.getBoolean("tripulacaoRecuperada").orElse(false));
		assertFalse(navioResumo.getBoolean("escolhaPendente").orElse(true));
	}

	@Test
	void navioComUmaHistoriaRejeitaUsoDiretoForaDaJanela() {
		for (String cartaId : List.of("CARTA-GLORIA-37", "CARTA-GLORIA-40")) {
			Partida partida = partidaOficial();
			partida.rodada();
			adicionarCarta(partida, cartaId);

			RegraJogoException erro = assertThrows(RegraJogoException.class,
					() -> enviar(partida, J1, usarCarta(cartaId)));

			assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
			assertTrue(erro.getMessage().contains("Navio com uma história"), erro.getMessage());
			assertTrue(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(cartaId)), "uso direto rejeitado não consome a carta");
			assertNull(partida.decisaoPendente());
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado").isEmpty());
		}
	}

	@Test
	void navioComUmaHistoriaRecusaMantemFluxoNormalDeSucessao() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		adicionarCarta(partida, "CARTA-GLORIA-37");
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirTripulacao(partida, J1, 0);

		partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		partida.aplicarSaque(J2, Saque.Escolha.nenhuma());
		assertNotNull(partida.decisaoPendente());

		assertTrue(resolverDecisao(partida, "NAO_USAR").aplicado());
		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado").isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-37")),
				"recusa mantém a carta até o fluxo normal de sucessão");

		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO),
				"sucessão normal não preserva o dano do navio perdido");
		PosicaoNavio posicao = partida.posicaoNavio(J1);
		assertTrue(posicao.emPorto(), "sucessão normal inicia no porto de origem do sucessor");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> carta.id().equals("CARTA-GLORIA-37")),
				"carta não passa ao novo capitão");
	}

	@Test
	void navioComUmaHistoriaAdversarioReivindicouNavioMantemFluxoNormal() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		adicionarCarta(partida, "CARTA-GLORIA-37");
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirTripulacao(partida, J1, 0);

		partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		Saque.Resultado saque = partida.capturarNavio(J2);

		assertTrue(saque.navioCapturado());
		assertNull(partida.decisaoPendente(), "adversário reivindicou o navio; carta não é oferecida");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado").isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.noneMatch(carta -> carta.id().equals("CARTA-GLORIA-37")));

		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO),
				"navio preservado não é aplicado quando o adversário reivindica");
		assertTrue(partida.posicaoNavio(J1).emPorto());
	}

	@Test
	void navioComUmaHistoriaSemCartaMantemFluxoNormal() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirTripulacao(partida, J1, 0);

		partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		partida.aplicarSaque(J2, Saque.Escolha.nenhuma());

		assertTrue(partida.capitaoMorto(J1));
		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado").isEmpty());
		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO));
		assertTrue(partida.posicaoNavio(J1).emPorto());
	}

	@Test
	void navioComUmaHistoriaAdversarioNaoJogadorOfereceLogoAposADerrota() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		adicionarCarta(partida, "CARTA-GLORIA-40");
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirTripulacao(partida, J1, 0);

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "GRUPO", 2, 2);

		assertEquals("GRUPO", tripulacao.vencedorId());
		assertTrue(partida.capitaoMorto(J1));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_NAVIO_HISTORIA));
		assertEquals(J1, decisao.jogadorId());
		assertTrue(resolverDecisao(partida, "USAR").aplicado());
		assertNotNull(partida.visaoPrivadaPara(J1).paraJson().getObject("navioPreservado"));
		// A decisão foi resolvida durante o turno de J2: a sucessão aplica ao iniciar o turno de J1.
		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(1, partida.dano(J1, LocalImpacto.CASCO));
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());
	}

	@Test
	void navioComUmaHistoriaSaquePendenteNoInicioDoTurnoNaoPermiteCaptura() {
		Partida partida = partidaOficial();
		partida.rodada();
		posicionarNoMar(partida, J1, "Z01");
		adicionarCarta(partida, "CARTA-GLORIA-37");
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirTripulacao(partida, J1, 0);

		partida.iniciarCombateTripulacaoEntreJogadores(J2, J1);
		assertTrue(partida.saquePendente(J2).orElseThrow().podeCapturarNavio());
		assertNull(partida.decisaoPendente(), "ainda sem oferta enquanto o adversário pode reivindicar");

		assertTrue(enviar(partida, J2, passar()).aplicado());

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "adversário não reivindicou antes de o turno do derrotado começar");
		assertEquals(J1, decisao.jogadorId());
		assertFalse(partida.saquePendente(J2).orElseThrow().podeCapturarNavio(),
				"navio preservado não pode mais ser capturado");

		assertTrue(resolverDecisao(partida, "USAR").aplicado());
		assertEquals(J1, partida.jogadorAtivo(), "turno do novo capitão inicia após a decisão");
		assertEquals(1, partida.dano(J1, LocalImpacto.CASCO));
		assertEquals("Z01", partida.posicaoNavio(J1).zonaId());
		assertEquals(partida.preparacao().navio(J1).tripulacao(), partida.tripulacaoAtual(J1));
	}

	@Test
	void carta41DiarioDoCapitaoRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		inserirNpcNaval(partida, "Z02");
		partida.definirContextoUso(ContextoUso.COMBATE_TRIPULACAO);
		adicionarCarta(partida, "CARTA-GLORIA-41");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-41")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Diário do capitão"), erro.getMessage());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-41")), "carta deve permanecer na mão");
	}

	@Test
	void carta42SubornoNoMarRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		definirOuro(partida, J1, 10);
		adicionarCarta(partida, "CARTA-GLORIA-42");

		RegraJogoException semJanela = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-42")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, semJanela.codigo());
		assertTrue(semJanela.getMessage().contains("Suborno no mar"), semJanela.getMessage());

		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		RegraJogoException emCombate = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-42")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, emCombate.codigo());
		assertTrue(emCombate.getMessage().contains("antes do combate"), emCombate.getMessage());
		assertEquals(10, partida.ouro(J1), "uso direto rejeitado não gasta ouro");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-42")), "carta deve permanecer na mão");
	}

	@Test
	void carta43GrandeEscapadaRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-43");

		RegraJogoException semJanela = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-43")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, semJanela.codigo());

		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		RegraJogoException semAtaque = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-43")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, semAtaque.codigo());
		assertTrue(semAtaque.getMessage().contains("Grande escapada"), semAtaque.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-43")), "carta deve permanecer na mão");
	}

	@Test
	void carta44AcabarComORumRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		definirCarga(partida, J1, List.of("CARTA-CARGA-25"));
		adicionarCarta(partida, "CARTA-GLORIA-44");
		int testesAntes = partida.testesPericia().size();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-44")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Acabar com o rum"), erro.getMessage());
		assertTrue(erro.getMessage().contains("Liderança ou Influência"), erro.getMessage());
		assertEquals(testesAntes, partida.testesPericia().size(), "não deve criar novo teste");
		assertFalse(partida.carga(J1).isEmpty(), "uso direto rejeitado não descarta a carga");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-44")), "carta deve permanecer na mão");
	}

	@Test
	void carta45DiarioDoCapitaoRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		inserirNpcNaval(partida, "Z02");
		partida.definirContextoUso(ContextoUso.ATAQUE_MERCANTE);
		adicionarCarta(partida, "CARTA-GLORIA-45");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-45")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Diário do capitão"), erro.getMessage());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-45")), "carta deve permanecer na mão");
	}

	@Test
	void carta46SalveOQuePuderRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		definirDanos(partida, J1, LocalImpacto.CASCO, 2);
		definirDanos(partida, J1, LocalImpacto.CARGA, 2);
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		adicionarCarta(partida, "CARTA-GLORIA-46");
		int totalAntes = partida.dano(J1, LocalImpacto.CASCO) + partida.dano(J1, LocalImpacto.CARGA);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-46")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertEquals(totalAntes, partida.dano(J1, LocalImpacto.CASCO) + partida.dano(J1, LocalImpacto.CARGA));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-46")), "carta deve permanecer na mão");
	}

	@Test
	void carta47ExploracaoHabilRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-47");
		int testesAntes = partida.testesPericia().size();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-47")));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Exploração hábil"), erro.getMessage());
		assertEquals(testesAntes, partida.testesPericia().size(), "não deve criar novo teste");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-47")), "carta deve permanecer na mão");
	}

	@Test
	void carta48NovosTruquesCompraDuasCartasEDevolveEstaAoBaralho() {
		Partida partida = partidaOficial();
		partida.rodada();
		adicionarCarta(partida, "CARTA-GLORIA-48");
		int maoAntes = partida.preparacao().cartasGloria(J1).size();

		Partida.ResultadoComando usou = enviar(partida, J1, usarCarta("CARTA-GLORIA-48"));

		assertTrue(usou.aplicado());
		assertEquals(2, usou.resultado().getNumber("cartasCompradas").orElseThrow().intValue());
		assertEquals(maoAntes + 1, partida.preparacao().cartasGloria(J1).size());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-48")));
	}

	@Test
	void carta49InterrogarRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_TRIPULACAO);
		adicionarCarta(partida, "CARTA-GLORIA-49");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-49")));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Interrogar"), erro.getMessage());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-49")));
		assertTrue(partida.rumorDe(J1).isEmpty());
	}

	@Test
	void carta50AtividadeNavalMoveNpc() {
		assertAtividadeNaval("CARTA-GLORIA-50");
	}

	@Test
	void carta51AtividadeNavalMoveNpc() {
		assertAtividadeNaval("CARTA-GLORIA-51");
	}

	@Test
	void carta52EleFoiPorAliRejeitaUsoDiretoForaDaJanela() {
		Partida partida = partidaOficial();
		partida.rodada();
		inserirNpcNaval(partida, "Z02");
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> usar(partida, "CARTA-GLORIA-52"));
		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Ele foi por ali"), erro.getMessage());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-52")));
	}

	@Test
	void carta53PerdoarRemoveRecompensa() {
		assertPerdao("CARTA-GLORIA-53");
	}

	@Test
	void carta54RerrolarNavegacaoExecutaNovoTeste() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		Partida.ResultadoComando usou = usar(partida, "CARTA-GLORIA-54");
		assertTrue(usou.resultado().getBoolean("rerrolado").orElse(false));
	}

	private static void assertPerdao(String id) {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.adicionarRecompensa(J1, Nacao.ESPANHA, 1, "teste");
		Partida.ResultadoComando usou = usar(partida, id);
		assertEquals(EfeitoCarta.PERDOAR, usou.resultado().getString("efeito").orElse(""));
		assertEquals(0, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA));
	}

	private static void assertNavegarPerfeitamente(String id) {
		Partida partida = partidaOficial();
		partida.rodada();
		int acoesAntes = partida.acoesRestantes();
		Partida.ResultadoComando usou = usar(partida, id);
		int adicionais = usou.resultado().getNumber("acoesAdicionais").orElseThrow().intValue();
		assertEquals(EfeitoCarta.NAVEGAR_PERFEITAMENTE, usou.resultado().getString("efeito").orElse(""));
		assertEquals(acoesAntes + adicionais, partida.acoesRestantes());
	}

	private static void assertAtividadeNaval(String id) {
		Partida partida = partidaOficial();
		partida.rodada();
		inserirNpcNaval(partida, "Z01");
		int ouroAntes = partida.ouro(J1);
		int acoesAntes = partida.acoesRestantes();
		Partida.ResultadoComando usou = usar(partida, id);
		if (partida.decisaoPendente() != null) {
			String opcao = partida.decisaoPendente().opcoes().stream()
					.filter(candidata -> candidata.startsWith("NPC-NAV->")).findFirst().orElseThrow();
			enviar(partida, partida.decisaoPendente().jogadorId(), ObjetoJson.builder()
					.put("acao", Partida.ACAO_RESOLVER_DECISAO)
					.put("decisaoId", partida.decisaoPendente().id())
					.put("opcao", opcao)
					.build());
		}
		assertEquals(EfeitoCarta.ATIVIDADE_NAVAL, usou.resultado().getString("efeito").orElse(""));
		assertEquals(ouroAntes - 5, partida.ouro(J1));
		assertEquals(acoesAntes - 1, partida.acoesRestantes());
		assertFalse("Z01".equals(partida.npcPorId("NPC-NAV").orElseThrow().zonaId()));
	}

	@Test
	void carta55EspecialistaComissarioLuisMoreno() {
		assertEspecialistaOficial(55, TipoEspecialista.COMISSARIO_DE_BORDO);
	}

	@Test
	void carta56EspecialistaComissarioAdrienVanObdam() {
		assertEspecialistaOficial(56, TipoEspecialista.COMISSARIO_DE_BORDO);
	}

	@Test
	void carta57EspecialistaMedicoAdrienVanObdam() {
		assertEspecialistaOficial(57, TipoEspecialista.MEDICO_DO_NAVIO);
	}

	@Test
	void carta58EspecialistaMestreEmVelejarFlorisMaet() {
		assertEspecialistaOficial(58, TipoEspecialista.MESTRE_EM_VELEJAR);
	}

	@Test
	void carta59EspecialistaMestreEmVelejarFrancoisDeLaCharette() {
		assertEspecialistaOficial(59, TipoEspecialista.MESTRE_EM_VELEJAR);
	}

	@Test
	void carta60EspecialistaMedicoDavidByfield() {
		assertEspecialistaOficial(60, TipoEspecialista.MEDICO_DO_NAVIO);
	}

	@Test
	void carta61EspecialistaMestreDasArmasJosephHays() {
		assertEspecialistaOficial(61, TipoEspecialista.MESTRE_DAS_ARMAS);
	}

	@Test
	void carta62EspecialistaCarpinteiroDiegoPerez() {
		assertEspecialistaOficial(62, TipoEspecialista.MESTRE_CARPINTEIRO);
	}

	@Test
	void carta63EspecialistaCarpinteiroAndrewCobb() {
		assertEspecialistaOficial(63, TipoEspecialista.MESTRE_CARPINTEIRO);
	}

	@Test
	void carta64EspecialistaMestreDasArmasJacquesBonnaire() {
		assertEspecialistaOficial(64, TipoEspecialista.MESTRE_DAS_ARMAS);
	}

	@Test
	void carta65EspecialistaMestreAtiradorRamonDeRojas() {
		assertEspecialistaOficial(65, TipoEspecialista.MESTRE_ATIRADOR);
	}

	@Test
	void carta66EspecialistaMestreAtiradorJacobRapenburgh() {
		assertEspecialistaOficial(66, TipoEspecialista.MESTRE_ATIRADOR);
	}

	@Test
	void carta67EspecialistaObservadorKofiBrunsveldt() {
		assertEspecialistaOficial(67, TipoEspecialista.OBSERVADOR);
	}

	@Test
	void carta68EspecialistaObservadorJulienDubois() {
		assertEspecialistaOficial(68, TipoEspecialista.OBSERVADOR);
	}

	@Test
	void carta69EspecialistaCapitaoAtiradorRaulDeTorres() {
		assertEspecialistaOficial(69, TipoEspecialista.CAPITAO_ATIRADOR);
	}

	@Test
	void carta70EspecialistaCapitaoAtiradorJohnMitchell() {
		assertEspecialistaOficial(70, TipoEspecialista.CAPITAO_ATIRADOR);
	}
}
