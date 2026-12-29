package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.PoliticaJogadorAutomatico;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CasosUsoPartidaTest {

	private static final class AleatoriedadeNeutra implements Aleatoriedade {
		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	private static ResultadoJogo executar(ServicoPartida servico, String jogador, IntencaoJogo intencao) {
		return servico.executar(jogador, servico.ultimaSequencia(jogador) + 1, intencao);
	}

	private static void definirEstado(Partida partida, String jogador, ObjetoJson estado) {
		partida.definirEstadoPrivado(jogador, estado);
	}

	@Test
	void preparacaoInicialDraftESucessaoPassamPeloServicoAutoritativo() {
		Preparacao preparacao = new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		Partida partida = new Partida("P-PREP", List.of("J1", "J2"), preparacao, dadoSucesso());
		ServicoPartida servico = ServicoPartida.de(partida);

		assertFalse(preparacao.revelada());
		ResultadoJogo escolhaJ1 = executar(servico, "J1", IntencaoJogo.escolherNavio(TipoNavio.ESCUNA));
		assertTrue(escolhaJ1.aplicado());
		assertFalse(escolhaJ1.duplicado());
		assertEquals(1, escolhaJ1.sequencia());
		assertEquals("J1", escolhaJ1.jogador());
		ResultadoJogo escolhaJ2 = executar(servico, "J2", IntencaoJogo.escolherNavio(TipoNavio.CARAVELA));
		assertTrue(escolhaJ2.aplicado());
		assertTrue(preparacao.revelada());
		assertFalse(partida.jogadorAtivo().isBlank());
		VisaoJogador visaoJ1 = servico.visaoPara("J1");
		assertEquals("J1", visaoJ1.jogadorId());
		assertEquals("J1", visaoJ1.visaoPrivada().jogadorId());
		assertThrows(IllegalArgumentException.class, () -> visaoJ1.paraJogador("J2"));

		Preparacao draftPrep = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeNeutra(), ModoCapitaes.LOTE_ESCOLHA, true);
		Partida draftPartida = new Partida("P-DRAFT", List.of("J1", "J2"), draftPrep, dadoSucesso());
		ServicoPartida draftServico = ServicoPartida.de(draftPartida);
		assertTrue(draftPrep.draftAtivo());
		String primeiraCarta = draftPrep.primeiraCartaDraft("J1").orElseThrow().id();
		ResultadoJogo draft = draftServico.escolherCapitaoDraft("J1", 1, primeiraCarta);
		assertTrue(draft.aplicado());
		ResultadoJogo repetida = draftServico.escolherCapitaoDraft("J1", 1, primeiraCarta);
		assertTrue(repetida.duplicado());
		assertFalse(repetida.aplicado());
		int confirmacoes = 1;
		while (draftPrep.draftAtivo() && confirmacoes < 50) {
			for (String jogador : List.of("J1", "J2")) {
				if (draftPrep.draftPendentePara(jogador)) {
					String carta = draftPrep.primeiraCartaDraft(jogador).orElseThrow().id();
					ResultadoJogo r = executar(draftServico, jogador,
							IntencaoJogo.escolherCapitaoDraft(carta));
					assertTrue(r.aplicado());
					confirmacoes++;
				}
			}
		}
		assertFalse(draftPrep.draftAtivo());
		assertEquals(8, draftPrep.loteDe("J1").size());
		assertEquals(8, draftPrep.loteDe("J2").size());
		for (String jogador : List.of("J1", "J2")) {
			String capitao = draftPrep.loteDe(jogador).get(0).id();
			ResultadoJogo navio = executar(draftServico, jogador,
					IntencaoJogo.escolherNavio(capitao, TipoNavio.ESCUNA));
			assertTrue(navio.aplicado());
		}
		assertTrue(draftPrep.revelada(), "escolha de navio encerra a preparação");

		Preparacao lotePrep = new Preparacao(FixtureFase12.catalogo(5), List.of("J1", "J2"),
				new AleatoriedadeNeutra(), ModoCapitaes.LOTE_ESCOLHA);
		lotePrep.escolherInicial("J1", lotePrep.loteDe("J1").get(0).id(), TipoNavio.ESCUNA);
		lotePrep.escolherInicial("J2", lotePrep.loteDe("J2").get(0).id(), TipoNavio.CARAVELA);
		Partida sucessaoPartida = new Partida("P-SUCESSAO", List.of("J1", "J2"), lotePrep, dadoSucesso());
		sucessaoPartida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		assertTrue(sucessaoPartida.capitaoEmSucessao("J2"));
		String sucessor = lotePrep.capitaesDisponiveisSucessao("J2").get(0).id();
		ServicoPartida sucessaoServico = ServicoPartida.de(sucessaoPartida);
		ResultadoJogo escolha = executar(sucessaoServico, "J2",
				IntencaoJogo.escolherSucessor(sucessor, TipoNavio.CARAVELA));
		assertTrue(escolha.aplicado());
		assertEquals(sucessor, sucessaoPartida.capitaoSucessor("J2").orElseThrow().id());
	}

	@Test
	void decisoesResumoEMovimentoSaoValidadosPeloAgregado() {
		Partida partida = FixtureFase06.partida();
		ServicoPartida servico = ServicoPartida.de(partida);
		servico.visaoPara("J1");
		String resumoId = servico.resumoInicioTurno("J1").orElseThrow().id();
		ResultadoJogo resumo = servico.confirmarResumo("J1", 1, resumoId);
		assertTrue(resumo.aplicado());
		assertFalse(servico.visaoPara("J1").visaoPrivada().paraJson().getObject("resumoTurno").isPresent());
		ResultadoJogo resumoDuplicado = servico.confirmarResumo("J1", 1, resumoId);
		assertTrue(resumoDuplicado.duplicado());
		assertFalse(resumoDuplicado.aplicado(), "reenvio não reaplica a confirmação");

		ServicoPartida movimentoServico = ServicoPartida.de(FixtureFase06.partida());
		ResultadoJogo movimento = movimentoServico.mover("J1", 1, "Z01");
		assertTrue(movimento.aplicado());
		assertEquals(Partida.ACAO_MOVER, movimento.acao());
		ResultadoJogo movimentoDuplicado = movimentoServico.mover("J1", 1, "Z01");
		assertTrue(movimentoDuplicado.duplicado());
		assertFalse(movimentoDuplicado.aplicado());
		assertEquals(movimento.resultado(), movimentoDuplicado.resultado());
		RegraJogoException invalido = assertThrows(RegraJogoException.class,
				() -> movimentoServico.mover("J1", 2, "Z99"));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, invalido.codigo());
		assertEquals(2, movimentoServico.ultimaSequencia("J1"));
		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> movimentoServico.mover("J1", 5, "Z02"));
		assertEquals(RegraJogoException.FORA_DE_ORDEM, foraDeOrdem.codigo());

		Partida decisaoPartida = FixtureFase06.partida();
		decisaoPartida.definirDecisaoPendente("D-CASO", "J1", "Escolha de teste", List.of("A", "B"));
		ServicoPartida decisaoServico = ServicoPartida.de(decisaoPartida);
		assertTrue(decisaoServico.decisaoPendente().isPresent());
		assertEquals(List.of("A", "B"), decisaoServico.decisaoPendente().orElseThrow().opcoes());
		VisaoJogador visaoJ1 = decisaoServico.visaoPara("J1");
		VisaoJogador visaoJ2 = decisaoServico.visaoPara("J2");
		assertEquals(visaoJ1.visaoPublica().paraJson(), visaoJ2.visaoPublica().paraJson());
		assertTrue(visaoJ1.decisaoPendente().isPresent());
		assertTrue(visaoJ2.decisaoPendente().isEmpty());
		assertFalse(visaoJ2.paraDocumento().toString().contains("Escolha de teste"));
		ResultadoJogo resolvida = decisaoServico.resolverDecisao("J1", 1, "D-CASO", "A");
		assertTrue(resolvida.aplicado());
		assertTrue(decisaoServico.decisaoPendente().isEmpty());
	}

	@Test
	void guardasComunsRegistramRejeicaoAntesDeDuplicidadeEDespacho() {
		ServicoPartida servico = ServicoPartida.de(FixtureFase06.partida());
		IntencaoJogo semAcao = IntencaoJogo.deDocumento(ObjetoJson.builder()
				.put("extensao", "preservada").build());

		RegraJogoException rejeitada = assertThrows(RegraJogoException.class,
				() -> servico.executar("J1", 1, semAcao));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, rejeitada.codigo());
		assertEquals("Comando deve informar 'acao'", rejeitada.getMessage());
		assertEquals(1, servico.ultimaSequencia("J1"));

		ResultadoJogo repetida = servico.passar("J1", 1);
		assertTrue(repetida.duplicado());
		assertFalse(repetida.aplicado());
		assertEquals("Comando deve informar 'acao'",
				repetida.resultado().getString("mensagem").orElseThrow());
		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> servico.passar("J1", 3));
		assertEquals(RegraJogoException.FORA_DE_ORDEM, foraDeOrdem.codigo());

		assertTrue(servico.passar("J1", 2).aplicado());
	}

	@Test
	void sobrecargaTipadaDespachaPelaVarianteEProtegeContraDocumentosIncoerentes() {
		RegraJogoException comandoAusente = assertThrows(RegraJogoException.class,
				() -> FixtureFase06.partida().aplicarComando("J1", 1, (ComandoJogo) null));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, comandoAusente.codigo());

		ObjetoJson passar = ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
		Partida tipada = FixtureFase06.partida();
		RegraJogoException desconhecida = assertThrows(RegraJogoException.class, () -> tipada.aplicarComandoTipado(
				"J1", 1, new com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.Desconhecida(passar)));
		assertEquals("Ação desconhecida no turno: PASSAR", desconhecida.getMessage());

		Partida incoerente = FixtureFase06.partida();
		ObjetoJson declarar = ObjetoJson.builder().put("acao", Partida.ACAO_DECLARAR_VITORIA).build();
		Partida legado = FixtureFase06.partida();
		RegraJogoException erroLegado = assertThrows(RegraJogoException.class,
				() -> legado.aplicarComando("J1", 1, ComandoJogo.de(declarar)));
		RegraJogoException erroTipado = assertThrows(RegraJogoException.class,
				() -> incoerente.aplicarComandoTipado("J1", 1,
						new com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.Passar(declarar)));
		assertEquals(erroLegado.codigo(), erroTipado.codigo());
		assertEquals(erroLegado.getMessage(), erroTipado.getMessage());

		ObjetoJson alias = ObjetoJson.builder().put("acao", " declarar_meta ").build();
		Partida legadoAlias = FixtureFase06.partida();
		ServicoPartida servicoAlias = ServicoPartida.de(FixtureFase06.partida());
		RegraJogoException erroAliasLegado = assertThrows(RegraJogoException.class,
				() -> legadoAlias.aplicarComando("J1", 1, ComandoJogo.de(alias)));
		RegraJogoException erroAliasTipado = assertThrows(RegraJogoException.class,
				() -> servicoAlias.executar("J1", 1, IntencaoJogo.deDocumento(alias)));
		assertEquals(erroAliasLegado.codigo(), erroAliasTipado.codigo());
		assertEquals(erroAliasLegado.getMessage(), erroAliasTipado.getMessage());
	}

	@Test
	void despachoTipadoCobrePreparacaoESubacaoDePortoComCompatibilidadeLegada() {
		ObjetoJson escolhaNavio = IntencaoJogo.escolherNavio(TipoNavio.ESCUNA).documento();
		Partida preparacaoTipada = new Partida("P-PREP-TIPADA",
				List.of("J1", "J2"), new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
						new AleatoriedadeNeutra()), dadoSucesso());
		Partida preparacaoLegada = new Partida("P-PREP-LEGADA",
				List.of("J1", "J2"), new Preparacao(FixtureFase07.catalogoTeste(), List.of("J1", "J2"),
						new AleatoriedadeNeutra()), dadoSucesso());
		var escolhaTipada = preparacaoTipada.aplicarComandoTipado("J1", 1,
				new com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.EscolherNavio(escolhaNavio));
		var escolhaLegada = preparacaoLegada.aplicarComando("J1", 1, ComandoJogo.de(escolhaNavio));
		assertEquals(escolhaLegada.resultado(), escolhaTipada.resultado());
		assertTrue(escolhaTipada.aplicado());

		Partida portoTipado = FixtureFase07.partida();
		Partida portoLegado = FixtureFase07.partida();
		for (Partida partida : List.of(portoTipado, portoLegado)) {
			partida.registrarMovimento("J1", partida.preparacao().zonaDoPorto("P05"), "P05");
			definirEstado(partida, "J1", ObjetoJson.builder()
					.put("carga", ListaJson.ofStrings(List.of("CARGA-05"))).build());
		}
		ObjetoJson abrirPorto = IntencaoJogo.abrirAcaoPorto().documento();
		ObjetoJson vender = IntencaoJogo.vender(List.of("CARGA-05")).documento();
		portoTipado.aplicarComandoTipado("J1", 1,
				new com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.AbrirAcaoPorto(abrirPorto));
		portoLegado.aplicarComando("J1", 1, ComandoJogo.de(abrirPorto));
		var vendaTipada = portoTipado.aplicarComandoTipado("J1", 2,
				new com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.Vender(vender));
		var vendaLegada = portoLegado.aplicarComando("J1", 2, ComandoJogo.de(vender));
		assertEquals(vendaLegada.resultado(), vendaTipada.resultado());
		assertEquals(portoLegado.ouro("J1"), portoTipado.ouro("J1"));
	}

	@Test
	void servicoEEntradaLegadaPreservamResultadoDuplicidadeEAcoesMinusculas() {
		ObjetoJson comando = ObjetoJson.builder().put("acao", "PASSAR").put("extra", "valor").build();
		Partida legado = FixtureFase06.partida();
		ServicoPartida servico = ServicoPartida.de(FixtureFase06.partida());
		var resultadoLegado = legado.aplicarComando("J1", 1, ComandoJogo.de(comando));
		ResultadoJogo resultadoTipado = servico.executar("J1", 1, IntencaoJogo.deDocumento(comando));
		assertEquals(resultadoLegado.resultado(), resultadoTipado.resultado());
		assertEquals(legado.aplicarComando("J1", 1, ComandoJogo.de(comando)).resultado(),
				servico.executar("J1", 1, IntencaoJogo.deDocumento(comando)).resultado());

		ObjetoJson minuscula = ObjetoJson.builder().put("acao", "passar").build();
		Partida outroLegado = FixtureFase06.partida();
		ServicoPartida outroServico = ServicoPartida.de(FixtureFase06.partida());
		RegraJogoException erroLegado = assertThrows(RegraJogoException.class,
				() -> outroLegado.aplicarComando("J1", 1, ComandoJogo.de(minuscula)));
		RegraJogoException erroTipado = assertThrows(RegraJogoException.class,
				() -> outroServico.executar("J1", 1, IntencaoJogo.deDocumento(minuscula)));
		assertEquals(erroLegado.codigo(), erroTipado.codigo());
		assertEquals(erroLegado.getMessage(), erroTipado.getMessage());
	}

	@Test
	void portoComercioEstaleiroRumoresMissoesESaqueUsamCasosDeUsoTipados() {
		Partida comercio = FixtureFase07.partida();
		comercio.registrarMovimento("J1", comercio.preparacao().zonaDoPorto("P05"), "P05");
		definirEstado(comercio, "J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-05"))).build());
		ServicoPartida servicoComercio = ServicoPartida.de(comercio);
		assertTrue(servicoComercio.abrirAcaoPorto("J1", 1).aplicado());
		ResultadoJogo venda = servicoComercio.vender("J1", 2, List.of("CARGA-05"));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.numero("totalOuros").orElseThrow().intValue());
		assertEquals(13, comercio.ouro("J1"));

		Partida estaleiro = FixtureFase07.partida();
		definirEstado(estaleiro, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(50)).build());
		ResultadoJogo navio = ServicoPartida.de(estaleiro).comprarNavio("J1", 1, TipoNavio.FRAGATA);
		assertTrue(navio.aplicado());
		assertEquals(TipoNavio.FRAGATA, estaleiro.preparacao().navio("J1").tipo());
		assertEquals(20, estaleiro.ouro("J1"));

		Partida rumor = FixtureFase08.partida();
		ServicoPartida servicoRumor = ServicoPartida.de(rumor);
		ResultadoJogo obteve = servicoRumor.obterRumor("J1", 1);
		assertTrue(obteve.aplicado());
		assertEquals(8, rumor.ouro("J1"));
		assertTrue(rumor.rumorDe("J1").isPresent());
		ResultadoJogo investigou = servicoRumor.investigarRumorNoPorto("J1", 2);
		assertTrue(investigou.aplicado());
		assertTrue(investigou.booleano("sucesso").orElse(false));

		Partida missao = FixtureFase08.partida();
		ServicoPartida servicoMissao = ServicoPartida.de(missao);
		ResultadoJogo reivindicou = servicoMissao.reivindicarMissao("J1", 1, "MISSAO-01");
		assertTrue(reivindicou.aplicado());
		assertEquals("MISSAO-01", missao.missaoDoJogador("J1").orElseThrow().id());
		assertTrue(servicoMissao.passar("J1", 2).aplicado());
		assertTrue(servicoMissao.passar("J2", 1).aplicado());
		ResultadoJogo concluiu = servicoMissao.concluirMissao("J1", 3, "MISSAO-01");
		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.booleano("gloriaGanha").orElse(false));
		assertEquals(20, missao.ouro("J1"));

		Partida saque = FixtureFase12.partida(5, dadoSucesso());
		FixtureFase12.definirOuro(saque, "J2", 7);
		FixtureFase12.definirCarga(saque, "J2", new Carga("CARGA-01", "ACUCAR"));
		saque.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		ServicoPartida servicoSaque = ServicoPartida.de(saque);
		ResultadoJogo saqueado = servicoSaque.aplicarSaque("J1", 1, "TUDO");
		assertTrue(saqueado.aplicado());
		assertEquals(17, saque.ouro("J1"));
		assertTrue(saque.saquePendente("J1").isEmpty());
	}

	@Test
	void combateResolveDecisoesAutorizadasESemVazarDecisaoPrivada() {
		Partida partida = FixtureFase11.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		FixtureFase11.definirNavios(partida, FixtureFase11.navio(4, 2, 3, 2, 4),
				FixtureFase11.navio(4, 4, 1, 1, 4));
		ServicoPartida servico = ServicoPartida.de(partida);
		Combate combate = servico.iniciarCombateNaval("J1", "J2");
		Partida.DecisaoPendente primeira = servico.decisaoPendente().orElseThrow();
		assertEquals("J1", primeira.jogadorId());
		assertTrue(primeira.id().startsWith("COMBATE_"));
		assertEquals(List.of("ATIRAR"), primeira.opcoes());
		assertTrue(servico.visaoPara("J1").decisaoPendente().isPresent());
		assertTrue(servico.visaoPara("J2").decisaoPendente().isEmpty());

		ResultadoJogo declaraJ1 = servico.declararCombate("J1", 1, primeira.id(), "ATIRAR");
		assertTrue(declaraJ1.aplicado());
		Partida.DecisaoPendente segunda = servico.decisaoPendente().orElseThrow();
		assertEquals("J2", segunda.jogadorId());
		assertTrue(segunda.id().startsWith("COMBATE_DECLARACAO_"));
		assertFalse(primeira.id().equals(segunda.id()));
		ResultadoJogo declaraJ2 = servico.declararCombate("J2", 1, segunda.id(), "ATIRAR");
		assertTrue(declaraJ2.aplicado());
		int guarda = 0;
		while (combate.rodada() == 1 && !combate.encerrado() && servico.decisaoPendente().isPresent()
				&& guarda++ < 20) {
			Partida.DecisaoPendente impacto = servico.decisaoPendente().orElseThrow();
			String opcao = impacto.opcoes().isEmpty() ? null : impacto.opcoes().get(0);
			ResultadoJogo resolucao = servico.resolverDecisao(impacto.jogadorId(),
					servico.ultimaSequencia(impacto.jogadorId()) + 1, impacto.id(), opcao);
			assertTrue(resolucao.aplicado());
		}
		assertFalse(combate.encerrado());
		assertEquals(2, combate.rodada());
		Partida.DecisaoPendente proxima = servico.decisaoPendente().orElseThrow();
		assertTrue(proxima.id().startsWith("COMBATE_DECLARACAO_"));
		assertTrue(proxima.opcoes().containsAll(List.of("ATIRAR", "ABORDAR", "FUGIR")));

		String outroJogador = "J1".equals(proxima.jogadorId()) ? "J2" : "J1";
		long proximaSequenciaOutro = servico.ultimaSequencia(outroJogador) + 1;
		assertThrows(RegraJogoException.class,
				() -> servico.declararCombate(outroJogador, proximaSequenciaOutro, proxima.id(), "ATIRAR"));
	}

	@Test
	void declaraVitoriaEEncerraPartidaComViewNeutraAutorizada() {
		Partida partida = FixtureFase12.partida(5, dadoSucesso());
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.tabuleiro().adicionarGloria("J2", 8);
		partida.anunciarEnterroOuro("J1", 20);
		partida.anunciarEnterroOuro("J2", 20);
		partida.visaoPublicaPara("J1");
		ServicoPartida servico = ServicoPartida.de(partida);

		assertTrue(servico.declararVitoria("J1", 1).aplicado());
		assertFalse(servico.encerrada());
		assertTrue(servico.passar("J1", 2).aplicado());
		assertFalse(servico.encerrada());
		assertTrue(servico.passar("J2", 1).aplicado());
		assertTrue(servico.encerrada());
		assertTrue(partida.resultadoFinal().isPresent());
		VisaoJogador visao = servico.visaoPara("J1");
		assertEquals("ENCERRADA", visao.visaoPublica().paraJson().getString("estado").orElse(""));
		assertNotNull(visao.paraDocumento());
		assertFalse(visao.paraDocumento().contains("sala"));
	}

	@Test
	void politicaAutomaticaUsaServicoEMantemPreparacaoDraftDecisoesEMovimento() {
		Partida partida = FixtureFase06.partida();
		ServicoPartida servico = ServicoPartida.de(partida);
		PoliticaJogadorAutomatico politica = new PoliticaJogadorAutomatico(new AleatoriedadeNeutra());

		partida.definirDecisaoPendente("D-AUTO", "J1", "Escolha automática", List.of("A", "B"));
		Optional<IntencaoJogo> decisao = politica.proximoComando(partida, "J1");
		assertTrue(decisao.isPresent());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, decisao.get().acao());
		assertEquals("A", decisao.get().documento().getString("opcao").orElse(""));
		List<String> falhas = new ArrayList<>();
		int passos = politica.processar(List.of("J1"), servico, (jogador, erro) -> falhas.add(erro));
		assertTrue(passos > 0);
		assertTrue(falhas.isEmpty(), "política deve usar comandos aceitos pelo serviço: " + falhas);
		assertFalse(partida.decisaoPendente() != null && "D-AUTO".equals(partida.decisaoPendente().id()));

		Partida partidaMov = FixtureFase06.partida();
		// O turno ativo é de J1; avança para J2 para testar o movimento da política.
		assertTrue(servicoPartida(partidaMov).passar("J1", 1).aplicado());
		assertEquals("J2", partidaMov.jogadorAtivo());
		String zona = partidaMov.posicaoNavio("J2").zonaId();
		partidaMov.inserirNpc(new Npc("NPC-AUTO", "Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA,
				TipoNavio.ESCUNA, new Pericias(1, 1, 1, 1), zona, false));
		PoliticaJogadorAutomatico politicaMov = new PoliticaJogadorAutomatico(new AleatoriedadeNeutra());
		assertEquals(Partida.ACAO_PASSAR, politicaMov.proximoComando(partidaMov, "J2").orElseThrow().acao());
		partidaMov.removerNpcDerrotado("NPC-AUTO");
		IntencaoJogo comando = politicaMov.proximoComando(partidaMov, "J2").orElseThrow();
		assertEquals(Partida.ACAO_MOVER, comando.acao());
	}

	private static ServicoPartida servicoPartida(Partida partida) {
		return ServicoPartida.de(partida);
	}
}
