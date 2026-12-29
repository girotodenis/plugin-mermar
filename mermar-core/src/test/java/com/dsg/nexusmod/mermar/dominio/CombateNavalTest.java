package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CombateNavalTest {

	private static Partida partida(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static TestePericia testeDe(Partida partida, String jogador) {
		return partida.testesPericia().stream()
				.filter(teste -> teste.jogadorId().equals(jogador) && teste.pericia() == Pericia.NAVEGACAO)
				.reduce((primeiro, segundo) -> segundo).orElseThrow();
	}

	@Test
	void cartaDeGloriaRepeteDadosDoOponenteAntesDeResolverRodada() {
		Partida partida = partida(navio(4, 2, 3, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM);
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-29")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertTrue(escolha.id().startsWith("COMBATE_GLORIA_NAVEGACAO_"));
		assertTrue(escolha.opcoes().contains(carta.id() + "@DEFENSOR"));
		FixtureFase11.responder(partida, carta.id() + "@DEFENSOR");
		Partida.DecisaoPendente dados = partida.decisaoPendente();
		assertTrue(dados.id().startsWith("COMBATE_GLORIA_DADOS_DEFENSOR_"));
		assertEquals(List.of(0, 1), dados.dadosSelecionaveis());
		ObjetoJson resposta = ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", dados.id()).put("opcao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("dados", ListaJson.of(new NumeroJson(BigDecimal.ZERO))).build();
		assertThrows(RegraJogoException.class, () -> partida.aplicarComando("J2",
				partida.ultimaSequencia("J2") + 1, resposta));
		assertEquals(dados.id(), partida.decisaoPendente().id());
		assertTrue(partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1, resposta).aplicado());
		assertFalse(partida.preparacao().cartasGloria("J1").contains(carta));
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.DOIS), testeDe(partida, "J2").rolagem().dados());
		assertEquals("J2", combate.rodadas().get(0).disputa().vencedorId());
	}

	@Test
	void defensorPodeDesistirDaCartaSemConsumirOuRerrolar() {
		Partida partida = partida(navio(4, 2, 3, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS);
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-54")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", carta);
		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, carta.id() + "@AGRESSOR");
		FixtureFase11.responder(partida, Partida.OPCAO_NAO_USAR);
		assertTrue(partida.preparacao().cartasGloria("J2").contains(carta));
		assertEquals(2, partida.testesPericia().size());
		assertTrue(combate.rodadas().get(0).disputa().semVencedor());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void rerrolarCanhaoRepeteTodoOTesteDoAtirador() {
		Partida partida = partida(navio(4, 2, 3, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM);
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-27")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		FixtureFase11.responder(partida, carta.id() + "@DEFENSOR");
		assertTrue(partida.decisaoPendente().dadosSelecionaveis().isEmpty(),
				"a carta repete o teste inteiro, não dados individuais");
		FixtureFase11.responder(partida, Partida.ACAO_USAR_CARTA_GLORIA);
		assertEquals(List.of(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1), testeDe(partida, "J2").rolagem().dados());
		assertEquals("J2", combate.rodadas().get(0).disputa().vencedorId());
		assertFalse(partida.preparacao().cartasGloria("J1").contains(carta));
	}

	@Test
	void rerrolarCanhaoAoAtirarTambemPodeForcarTesteDoOponenteQueEstaFugindo() {
		Partida partida = partida(navio(4, 2, 3, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS);
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals("CARTA-GLORIA-33")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J1", carta);
		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		FixtureFase11.responder(partida, Partida.OPCAO_NAO_USAR);
		declarar(partida, "ATIRAR", "FUGIR");
		assertTrue(partida.decisaoPendente().opcoes().contains(carta.id() + "@AGRESSOR"));
		assertTrue(partida.decisaoPendente().opcoes().contains(carta.id() + "@DEFENSOR"),
				"ao atirar, o portador pode obrigar o oponente a repetir o teste dele");
	}

	@Test
	void primeiroDisparoVencedorUsaCanhoesPerdedorUsaSucessosEDanoESimultaneo() {
		Partida partida = partida(navio(4, 2, 3, 2, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes(),
				"na primeira rodada apenas atirar é permitido");
		assertEquals(Combate.TipoParticipante.JOGADOR, combate.tipoDo("J1"));
		assertEquals(ContextoUso.COMBATE_NAVAL, partida.contextoUso());

		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(2, combate.rodada());
		Combate.ResultadoRodadaNaval rodada = combate.rodadas().get(0);
		assertEquals("J1", rodada.disputa().vencedorId());
		assertEquals(2, rodada.impactosAgressor(), "vencedor causa um impacto por canhão");
		assertEquals(1, rodada.impactosDefensor(), "perdedor causa um impacto por sucesso limitado a canhões");
		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA));
		assertEquals(1, partida.dano("J2", LocalImpacto.MASTROS));
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO));
		assertEquals(2, partida.tripulacaoAtual("J1"), "dano simultâneo do perdedor é preservado");
		assertEquals(3, partida.impactosCombateAtual().size());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		assertTrue(partida.decisaoPendente().opcoes().containsAll(List.of("ATIRAR", "ABORDAR", "FUGIR")));
	}

	@Test
	void empateSemSucessosNaoVenceDisputaENaoAplicaImpactos() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
				FaceDado.UM, FaceDado.DOIS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(2, combate.rodada());
		assertTrue(combate.rodadas().get(0).disputa().semVencedor());
		assertEquals(0, combate.rodadas().get(0).impactosAgressor());
		assertEquals(0, combate.rodadas().get(0).impactosDefensor());
		assertTrue(partida.impactosCombateAtual().isEmpty());
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, partida.dano("J1", local));
			assertEquals(0, partida.dano("J2", local));
		}
	}

	@Test
	void empateComSucessosEPersistenciaDisparaTirosAplicaveisAntesDaProximaRodada() {
		Partida partida = partida(navio(4, 2, 2, 2, 4), navio(4, 4, 1, 2, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.SUCESSO_2, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(2, combate.rodada());
		Combate.ResultadoRodadaNaval rodada = combate.rodadas().get(0);
		assertTrue(rodada.disputa().semVencedor(), "1 sucesso e soma 2 para ambos");
		assertEquals(1, rodada.impactosAgressor());
		assertEquals(1, rodada.impactosDefensor());
		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA));
		assertEquals(1, partida.dano("J1", LocalImpacto.MASTROS));
	}

	@Test
	void vantagemDeManobrabilidadeConcedeDadoAdicionalNoTesteDeNavegacao() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 2),
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(4, testeDe(partida, "J1").quantidadeDados(), "perícia 3 + 1 pela manobrabilidade +2");
		assertEquals(2, testeDe(partida, "J2").quantidadeDados());
		assertEquals("J1", combate.agressorId());
		assertEquals(2, combate.rodada());
	}

	@Test
	void mastroDestruidoLimitaNavegacaoAUmDadoEApenasAtirar() {
		Partida partida = partida(navio(2, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirDanos(partida, "J1", "MASTROS", 2);

		partida.iniciarCombateNaval("J1", "J2");
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes());
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(1, testeDe(partida, "J1").quantidadeDados(), "apenas um dado com mastros destruídos");
		assertEquals(2, partida.combateAtual().orElseThrow().rodada());
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes(),
				"mastros destruídos impedem abordar e fugir");
	}

	@Test
	void localJaDestruidoRedirecionaImpactoAoSoCasco() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(3, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS);
		FixtureFase11.definirDanos(partida, "J2", "MASTROS", 3);

		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(3, partida.dano("J2", LocalImpacto.MASTROS));
		assertEquals(1, partida.dano("J2", LocalImpacto.CASCO));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertTrue(impacto.redirecionadoCasco());
		assertEquals(LocalImpacto.MASTROS, impacto.localRolado());
		assertEquals(LocalImpacto.CASCO, impacto.localFinal());
	}

	@Test
	void danoEmCargaReduzCapacidadeEDescartaCargaAleatoriamente() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 2, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM);
		FixtureFase11.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"),
				new Carga("CARGA-02", "CAFE"));

		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA));
		assertEquals(1, partida.carga("J2").size(), "capacidade 2 − 1 dano: uma carga descartada");
		assertEquals("CARGA-02", partida.carga("J2").get(0).id(),
				"descarte aleatório com a fonte neutra remove a primeira carga");
	}

	@Test
	void tirosDeEstilhacosDirecionamSucessosATripulacao() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1);
		FixtureFase11.definirArmas(partida, "J1", "ARMA-ESTILHACOS");

		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertNotNull(partida.decisaoPendente());
		assertEquals(List.of("ARMA-ESTILHACOS", Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		FixtureFase11.responder(partida, "ARMA-ESTILHACOS");

		assertEquals(1, partida.dano("J2", LocalImpacto.TRIPULACAO));
		assertEquals(0, partida.tripulacaoAtual("J2"));
		assertEquals(0, partida.dano("J2", LocalImpacto.CASCO));
		assertTrue(partida.armasEspeciais("J1").isEmpty(), "arma especial é gasta no uso");
		assertEquals("ARMA-ESTILHACOS", partida.impactosCombateAtual().get(0).armaEspecial());
	}

	@Test
	void armaClassificadaSomentePeloCatalogoDirecionaSucessos() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1);
		FixtureFase11.definirArmas(partida, "J1", "ARMA_ESPECIAL-03");

		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertNotNull(partida.decisaoPendente());
		assertEquals(List.of("ARMA_ESPECIAL-03", Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		FixtureFase11.responder(partida, "ARMA_ESPECIAL-03");

		assertEquals(1, partida.dano("J2", LocalImpacto.TRIPULACAO),
				"ARMA_ESPECIAL-03 é TIROS_DE_ESTILHACOS pelo metadado arma-tipo do catálogo");
		assertTrue(partida.armasEspeciais("J1").isEmpty(), "arma especial é gasta no uso");
		assertEquals("ARMA_ESPECIAL-03", partida.impactosCombateAtual().get(0).armaEspecial());
	}

	@Test
	void tirosDeCorrenteNaoTransferemAoCascoMastrosDestruidosNaMesmaRodada() {
		Partida partida = partida(navio(4, 2, 2, 3, 4), navio(3, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.SUCESSO_1);
		FixtureFase11.definirArmas(partida, "J1", "ARMA-CORRENTE");
		FixtureFase11.definirDanos(partida, "J2", "MASTROS", 2);

		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, "ARMA-CORRENTE");

		assertEquals(3, partida.dano("J2", LocalImpacto.MASTROS));
		assertEquals(0, partida.dano("J2", LocalImpacto.CASCO),
				"exceção impede transferir ao casco impactos em mastros destruídos na rodada de uso");
		List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
		assertEquals(3, impactos.size());
		assertFalse(impactos.get(0).anulado());
		assertEquals(LocalImpacto.MASTROS, impactos.get(0).localFinal());
		assertTrue(impactos.get(1).anulado());
		assertNull(impactos.get(1).localFinal());
		assertTrue(impactos.get(2).anulado());
		assertTrue(partida.armasEspeciais("J1").isEmpty());
	}

	@Test
	void abordagemAposTirosIniciaCombateDeTripulacaoSimultaneo() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM, FaceDado.DOIS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		declarar(partida, "ABORDAR", "ATIRAR");

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		assertEquals("J1", combate.vencedorId());
		assertEquals("J2", combate.perdedorId());
		assertTrue(partida.capitaoMorto("J2"));
		assertFalse(partida.capitaoMorto("J1"));
		assertEquals(0, partida.tripulacaoAtual("J2"));
		assertEquals(2, partida.tripulacaoAtual("J1"));
		assertEquals(1, partida.combatesTripulacao().size());
		Tripulacao tripulacao = partida.combatesTripulacao().get(0);
		assertTrue(tripulacao.encerrado());
		assertEquals("J1", tripulacao.vencedorId());
		assertEquals(1, tripulacao.rodadas().size());
		assertNull(partida.decisaoPendente());
	}

	@Test
	void duplaFugaEncerraSemDisputaEPuasProduzImpacto() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS);
		FixtureFase11.definirModificacoes(partida, "J1", TipoModificacao.PUAS);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		assertTrue(partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", partida.decisaoPendente().id())
						.put("opcao", "FUGIR").build()).aplicado());
		assertTrue(partida.aplicarComando("J2", partida.ultimaSequencia("J2") + 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", partida.decisaoPendente().id())
						.put("opcao", "FUGIR").build()).aplicado());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_PUAS, Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		FixtureFase11.responder(partida, Partida.OPCAO_USAR_PUAS);

		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.FUGA_DUPLA, combate.desfecho());
		assertNull(combate.vencedorId());
		assertEquals(1, partida.dano("J2", LocalImpacto.MASTROS));
		assertEquals(2, partida.testesPericia().size(),
				"dupla fuga encerra sem rolar nova disputa de navegação");
		assertNull(partida.decisaoPendente());
		assertTrue(partida.eventos().stream().anyMatch(evento -> evento.acao().equals("COMBATE_PUAS")));
	}

	@Test
	void cascoReforcadoAbsorveImpactoAposLocalizacaoEUmaVezAteReativar() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				FaceDado.TRES);
		FixtureFase11.definirModificacoes(partida, "J2", TipoModificacao.CASCO_REFORCADO);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_CASCO_"));
		assertEquals(List.of(Partida.OPCAO_USAR_CASCO_REFORCADO, Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		FixtureFase11.responder(partida, Partida.OPCAO_USAR_CASCO_REFORCADO);

		assertEquals(1, partida.tripulacaoAtual("J2"), "impacto absorvido não reduz a tripulação");
		assertEquals(0, partida.dano("J2", LocalImpacto.TRIPULACAO));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertTrue(impacto.absorvido());
		assertEquals(LocalImpacto.TRIPULACAO, impacto.localFinal());
		assertTrue(partida.estadoPrivado("J2").getBoolean("cascoReforcadoUsado").orElse(false));
		assertTrue(partida.eventos().stream().anyMatch(evento -> evento.acao().equals("COMBATE_CASCO_REFORCADO")));
		assertEquals(2, combate.rodada());

		Partida usada = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				FaceDado.TRES);
		FixtureFase11.definirModificacoes(usada, "J2", TipoModificacao.CASCO_REFORCADO);
		FixtureFase11.adicionarEstado(usada, "J2",
				ObjetoJson.builder().put("cascoReforcadoUsado", true).build());
		usada.iniciarCombateNaval("J1", "J2");
		declarar(usada, "ATIRAR", "ATIRAR");

		assertEquals("J1", usada.decisaoPendente().jogadorId());
		assertTrue(usada.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"casco usado não oferece nova absorção antes da reativação");
		assertEquals(0, usada.tripulacaoAtual("J2"));
	}

	@Test
	void cascoReforcadoSemRegraNoCatalogoFicaBloqueado() {
		Partida partida = FixtureFase07.partidaSemClassificacaoModificacao(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				FaceDado.TRES));
		FixtureFase11.definirNavios(partida, navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4));
		FixtureFase11.definirModificacoes(partida, "J2", TipoModificacao.CASCO_REFORCADO);
		partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");

		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"sem metadado de regra no catálogo, o casco reforçado não é ofertado");
		assertEquals(0, partida.tripulacaoAtual("J2"));
	}

	@Test
	void ganchosPermitemRepetirDadosAposEscolherAbordar() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.UM, FaceDado.DOIS, FaceDado.UM,
				FaceDado.DOIS, FaceDado.UM,
				FaceDado.UM, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirArmas(partida, "J1", "ARMA-GANCHOS");

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		declarar(partida, "ABORDAR", "ATIRAR");

		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_GANCHOS, Partida.OPCAO_NAO_USAR),
				partida.decisaoPendente().opcoes());
		FixtureFase11.responder(partida, Partida.OPCAO_USAR_GANCHOS);

		assertTrue(partida.armasEspeciais("J1").isEmpty());
		assertTrue(combate.encerrado());
		assertEquals("J1", combate.vencedorId());
		assertEquals(2, combate.rodadas().get(1).testeAgressor().sucessos(),
				"dados foram repetidos antes da comparação");
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
	}

	@Test
	void ganchosPermitemRepetirSubconjuntoDeDadosNaJanelaDigital() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.DOIS, FaceDado.DOIS, FaceDado.DOIS,
				FaceDado.DOIS, FaceDado.DOIS,
				FaceDado.UM, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1,
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM, FaceDado.DOIS);
		FixtureFase11.definirArmas(partida, "J1", "ARMA-GANCHOS");

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		declarar(partida, "ATIRAR", "ATIRAR");
		assertEquals(2, combate.rodada());
		declarar(partida, "ABORDAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals("J1", decisao.jogadorId());
		assertEquals(List.of(Partida.OPCAO_USAR_GANCHOS, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertEquals(List.of(0, 1, 2), decisao.dadosSelecionaveis());

		long sequenciaInvalida = partida.ultimaSequencia("J1") + 1;
		RegraJogoException indiceInvalido = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", sequenciaInvalida, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisao.id())
						.put("opcao", Partida.OPCAO_USAR_GANCHOS)
						.put("dados", ListaJson.of(new NumeroJson(BigDecimal.valueOf(9))))
						.build()));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, indiceInvalido.codigo());
		assertEquals(decisao.id(), partida.decisaoPendente().id(), "índice inválido não resolve a decisão");

		Partida.ResultadoComando resposta = partida.aplicarComando("J1",
				partida.ultimaSequencia("J1") + 1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisao.id())
						.put("opcao", Partida.OPCAO_USAR_GANCHOS)
						.put("dados", ListaJson.of(new NumeroJson(BigDecimal.valueOf(1))))
						.build());
		assertTrue(resposta.aplicado());
		assertEquals(1, resposta.resultado().getArray("dados").orElseThrow().get(0)
				.toJavaObject() instanceof BigDecimal numero ? numero.intValue() : -1);

		assertTrue(partida.armasEspeciais("J1").isEmpty());
		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.VITORIA_TRIPULACAO, combate.desfecho());
		TestePericia repetido = testeDe(partida, "J1");
		assertEquals(List.of(FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.DOIS),
				repetido.rolagem().dados(), "apenas o dado escolhido foi repetido");
		assertEquals(1, combate.rodadas().get(1).testeAgressor().sucessos());
	}

	@Test
	void reconexaoDuranteEscolhaMantemDecisaoEReentregaNaoDuplicaEfeito() {
		Partida partida = partida(navio(4, 2, 2, 1, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1);

		Combate combate = partida.iniciarCombateNaval("J1", "J2");
		String idInicial = partida.decisaoPendente().id();
		assertEquals(idInicial, partida.visaoPara("J1").getObject("decisaoPendente")
				.orElseThrow().getString("id").orElse(""));
		assertEquals(idInicial, partida.decisaoPendente().id());
		assertTrue(partida.testesPericia().isEmpty(), "abrir visão de reconexão não rerrola dados");

		long sequenciaJ1 = partida.ultimaSequencia("J1") + 1;
		ObjetoJson declararAtirar = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", idInicial)
				.put("opcao", "ATIRAR")
				.build();
		assertTrue(partida.aplicarComando("J1", sequenciaJ1, declararAtirar).aplicado());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		Partida.ResultadoComando repetida = partida.aplicarComando("J1", sequenciaJ1, declararAtirar);
		assertTrue(repetida.duplicado());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertTrue(partida.testesPericia().isEmpty());

		FixtureFase11.responder(partida, "ATIRAR");
		assertEquals(2, partida.testesPericia().size());
		assertNotNull(partida.decisaoPendente());
		String idLocal = partida.decisaoPendente().id();
		assertTrue(idLocal.startsWith("COMBATE_LOCAL_"));
		assertEquals(idLocal, partida.visaoPara("J2").getObject("decisaoPendente")
				.orElseThrow().getString("id").orElse(""));
		assertEquals(idLocal, partida.decisaoPendente().id());
		assertEquals(2, partida.testesPericia().size(), "escolha suspensa preserva a rolagem já feita");

		long sequenciaLocal = partida.ultimaSequencia("J2") + 1;
		ObjetoJson escolher = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", idLocal)
				.put("opcao", "CARGA")
				.build();
		assertTrue(partida.aplicarComando("J2", sequenciaLocal, escolher).aplicado());
		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA));
		int impactosAntes = partida.impactosCombateAtual().size();
		String decisaoSeguinte = partida.decisaoPendente().id();

		Partida.ResultadoComando reaplicado = partida.aplicarComando("J2", sequenciaLocal, escolher);
		assertTrue(reaplicado.duplicado());
		assertEquals(1, partida.dano("J2", LocalImpacto.CARGA), "impacto não é aplicado duas vezes");
		assertEquals(impactosAntes, partida.impactosCombateAtual().size());
		assertEquals(decisaoSeguinte, partida.decisaoPendente().id());
		assertEquals(2, combate.rodada());
	}

	@Test
	void npcEmCombateEResolvidoPorOutroJogadorEDesconexaoSuspendeSemAvancar() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS));
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		Combate combate = partida.iniciarCombateNaval("NPC-PI", "J1");
		assertEquals("J2", partida.controleNpc("NPC-PI").orElseThrow().controladorId());
		assertNotNull(partida.decisaoPendente());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes());
		String idDecisao = partida.decisaoPendente().id();

		partida.marcarControladorNpcDesconectado("NPC-PI");
		RegraJogoException aguardando = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", partida.ultimaSequencia("J2") + 1,
						ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
								.put("decisaoId", idDecisao).put("opcao", "ATIRAR").build()));
		assertEquals(RegraJogoException.AGUARDANDO_CONTROLADOR, aguardando.codigo());
		assertEquals(idDecisao, partida.decisaoPendente().id());
		assertTrue(partida.testesPericia().isEmpty(), "desconexão não avança nem rola dados");

		partida.reconectarControladorNpc("NPC-PI");
		FixtureFase11.responder(partida, "ATIRAR");
		assertEquals("J1", partida.decisaoPendente().jogadorId(),
				"após o agressor NPC declarar, o defensor J1 declara");
		assertEquals(1, combate.rodada());
		assertFalse(combate.encerrado());
	}

	@Test
	void controladorDeNpcVencedorNaoRecebeGloriaSaqueNemAlteraEstadoEVoltaAoMapa() {
		FaceDado[] faces = new FaceDado[40];
		Arrays.fill(faces, FaceDado.SUCESSO_1);
		faces[0] = FaceDado.SUCESSO_1;
		faces[1] = FaceDado.SUCESSO_2;
		faces[2] = FaceDado.SUCESSO_1;
		faces[3] = FaceDado.UM;
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, navio(2, 2, 2, 1, 2), navio(4, 2, 2, 1, 2));
		FixtureFase11.definirDanos(partida, "J1", "CASCO", 1);
		FixtureFase11.adicionarEstado(partida, "J2", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(8)).build());
		FixtureFase11.definirCarga(partida, "J2", new Carga("CARGA-01", "ACUCAR"));
		FixtureFase11.definirArmas(partida, "J2", "ARMA-01");
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		int gloriaAntes = partida.gloriaPublica("J2");
		int ouroAntes = partida.ouro("J2");
		List<String> cargasAntes = partida.carga("J2").stream().map(Carga::id).toList();
		List<String> armasAntes = partida.armasEspeciais("J2");
		List<String> cartasAntes = partida.preparacao().cartasGloria("J2").stream().map(Carta::id).toList();
		PosicaoNavio posicaoAntes = partida.posicaoNavio("J2");
		String estadoAntes = partida.estadoPrivado("J2").toString();

		Combate combate = partida.iniciarCombateNaval("NPC-PI", "J1");
		assertEquals("J2", partida.controleNpc("NPC-PI").orElseThrow().controladorId());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());
		assertTrue(FixtureFase11.responder(partida, "ATIRAR").aplicado());

		int protecoes = 0;
		while (partida.emCombate() && partida.decisaoPendente() != null && protecoes++ < 10) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String escolha = decisao.opcoes().contains("CASCO") ? "CASCO" : decisao.opcoes().get(0);
			assertTrue(FixtureFase11.responder(partida, escolha).aplicado());
		}

		assertFalse(partida.emCombate(), "a derrota do capitão encerra o combate e devolve o controle ao mapa");
		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertEquals("NPC-PI", combate.vencedorId());
		assertEquals(gloriaAntes, partida.gloriaPublica("J2"), "o controlador não ganha glória pelo NPC");
		assertTrue(partida.saquePendente("J2").isEmpty(), "o controlador não recebe o saque do NPC");
		assertEquals(ouroAntes, partida.ouro("J2"));
		assertEquals(cargasAntes, partida.carga("J2").stream().map(Carga::id).toList());
		assertEquals(armasAntes, partida.armasEspeciais("J2"));
		assertEquals(cartasAntes,
				partida.preparacao().cartasGloria("J2").stream().map(Carta::id).toList());
		assertEquals(posicaoAntes, partida.posicaoNavio("J2"));
		assertEquals(estadoAntes, partida.estadoPrivado("J2").toString());
		Npc npc = partida.npcPorId("NPC-PI").orElseThrow();
		assertEquals("Z01", npc.zonaId());
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(0, npc.dano(local), "NPC sobrevivente retorna sem dano: " + local);
		}
	}

	@Test
	void rastreioBemSucedidoContraJogadorAbreCombateComAgressorDeclarandoPrimeiro() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z01", "");
		partida.rodada();

		partida.aplicarComando("J1", 1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", "J2")
				.build());

		assertTrue(partida.emCombate());
		assertNotNull(partida.decisaoPendente());
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		assertEquals("J1", partida.combateAtual().orElseThrow().agressorId());
		assertEquals("J2", partida.combateAtual().orElseThrow().defensorId());
		assertEquals(2, partida.acoesRestantes(), "rastreio consumiu uma ação e o combate suspende o turno");
	}

	@Test
	void encontroComNpcHostilAbreCombateControladoPorOutroJogador() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		partida.rodada();
		partida.inserirNpc(new Npc("NPC-FR", "Capitão FR", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z01", false));
		partida.definirRecompensa("J1", Nacao.FRANCA, 1);

		partida.aplicarComando("J1", 1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01")
				.build());

		assertTrue(partida.emCombate());
		Combate combate = partida.combateAtual().orElseThrow();
		assertEquals("NPC-FR", combate.agressorId());
		assertEquals("J1", combate.defensorId());
		assertEquals("J2", partida.controleNpc("NPC-FR").orElseThrow().controladorId());
		assertEquals("J2", partida.decisaoPendente().jogadorId());
		assertEquals(List.of("ATIRAR"), partida.decisaoPendente().opcoes());
	}

	@Test
	void combateDeTripulacaoIniciadoPorMissaoOuRumorAplicaDanoLimitado() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM));

		Tripulacao tripulacao = partida.iniciarCombateTripulacao("J1", "GRUPO", 1, 1);

		assertTrue(tripulacao.encerrado());
		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, tripulacao.desfecho());
		assertEquals("J1", tripulacao.vencedorId());
		assertEquals("GRUPO", tripulacao.perdedorId());
		assertEquals(2, tripulacao.rodadas().get(0).impactosPrimeiro(),
				"impactos limitados pela tripulação de quem causa dano antes da rolagem");
		assertEquals(0, tripulacao.rodadas().get(0).tripulacaoDepoisSegundo(),
				"tripulação do adversário não fica negativa");
		assertEquals(2, partida.tripulacaoAtual("J1"));
		assertEquals(1, partida.combatesTripulacao().size());
	}

	@Test
	void visaoPublicaDoCombateTrazParticipantesFasePapelEImpactos() {
		Partida partida = partida(navio(4, 2, 3, 2, 4), navio(4, 4, 1, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.DOIS,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);

		partida.iniciarCombateNaval("J1", "J2");
		ObjetoJson visaoJ1 = partida.visaoPublicaPara("J1").paraJson();
		assertTrue(visaoJ1.getBoolean("emCombate").orElse(false));
		ObjetoJson combateJ1 = visaoJ1.getObject("combate").orElseThrow();
		assertEquals("AGRESSOR", combateJ1.getString("papel").orElse(""));
		assertEquals("DECLARACAO", combateJ1.getString("fase").orElse(""));
		assertEquals(1, combateJ1.getNumber("numero").map(BigDecimal::intValue).orElse(0));
		assertFalse(combateJ1.getString("zonaNome").orElse("").isBlank());
		assertEquals(2, combateJ1.getArray("participantes").orElse(ListaJson.empty()).size());
		ObjetoJson agressor = participantesDoCombate(combateJ1).get("J1");
		assertEquals("AGRESSOR", agressor.getString("papel").orElse(""));
		assertEquals("JOGADOR", agressor.getString("tipo").orElse(""));
		assertEquals(4, agressor.getNumber("casco").orElse(BigDecimal.ZERO).intValue());
		assertEquals(4, agressor.getNumber("cascoMax").orElse(BigDecimal.ZERO).intValue());
		assertEquals(3, agressor.getNumber("tripulacao").orElse(BigDecimal.ZERO).intValue());
		assertEquals(2, agressor.getNumber("canhoes").orElse(BigDecimal.ZERO).intValue());
		assertEquals(2, agressor.getNumber("carga").orElse(BigDecimal.ZERO).intValue());

		ObjetoJson visaoJ2 = partida.visaoPublicaPara("J2").paraJson();
		ObjetoJson combateJ2 = visaoJ2.getObject("combate").orElseThrow();
		assertEquals("DEFENSOR", combateJ2.getString("papel").orElse(""));

		ObjetoJson decisao = partida.visaoPara("J1").getObject("decisaoPendente").orElseThrow();
		assertEquals("COMBATE_DECLARACAO", decisao.getString("tipo").orElse(""));

		declarar(partida, "ATIRAR", "ATIRAR");

		ObjetoJson combateDepois = partida.visaoPublicaPara("J2").paraJson()
				.getObject("combate").orElseThrow();
		Map<String, ObjetoJson> depois = participantesDoCombate(combateDepois);
		assertEquals(2, depois.get("J1").getNumber("tripulacao").orElse(BigDecimal.ZERO).intValue(),
				"dano de tripulação de J1 aparece na visão pública do combate");
		assertEquals(3, depois.get("J2").getNumber("velame").orElse(BigDecimal.ZERO).intValue(),
				"mastro destruído reduz o velame no estado público do combate");
		assertEquals(3, depois.get("J2").getNumber("carga").orElse(BigDecimal.ZERO).intValue());
		assertEquals(3, combateDepois.getArray("impactos").orElse(ListaJson.empty()).size());
		assertTrue(combateDepois.getString("fase").orElse("").startsWith("DECLARACAO"));
	}

	@Test
	void visaoPublicaDoCombateIdentificaControladorDeNpc() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES, FaceDado.UM, FaceDado.DOIS));
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z01"));

		partida.iniciarCombateNaval("NPC-PI", "J1");

		ObjetoJson combateControlador = partida.visaoPublicaPara("J2").paraJson()
				.getObject("combate").orElseThrow();
		assertEquals("CONTROLADOR_NPC", combateControlador.getString("papel").orElse(""));
		assertEquals("NPC-PI", combateControlador.getString("participanteControlado").orElse(""));
		Map<String, ObjetoJson> participantes = participantesDoCombate(combateControlador);
		ObjetoJson npc = participantes.get("NPC-PI");
		assertEquals("NPC", npc.getString("tipo").orElse(""));
		assertEquals("AGRESSOR", npc.getString("papel").orElse(""));
		assertFalse(npc.getString("capitaoNome").orElse("").isBlank());
		assertEquals("DEFENSOR", partida.visaoPublicaPara("J1").paraJson()
				.getObject("combate").orElseThrow().getString("papel").orElse(""));
	}

	private static Map<String, ObjetoJson> participantesDoCombate(ObjetoJson combate) {
		Map<String, ObjetoJson> mapa = new java.util.LinkedHashMap<>();
		for (ValorJson valor : combate.getArray("participantes").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson objeto) {
				mapa.put(objeto.getString("id").orElse(""), objeto);
			}
		}
		return mapa;
	}

	@Test
	void rastreioEncontraJogadorComGrandeEscapadaEFugaEvitaCombateNaval() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z01", "");
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(c -> c.id().equals("CARTA-GLORIA-43")).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria("J2", carta);
		ObjetoJson rastrear = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", "J2").build();
		assertTrue(partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1, rastrear).aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO), decisao.id());
		assertTrue(partida.combateAtual().isEmpty());

		assertTrue(partida.aplicarComando("J2", partida.ultimaSequencia("J2") + 1,
				ObjetoJson.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisao.id()).put("opcao", "CARTA-GLORIA-43").build()).aplicado());

		assertTrue(partida.combateAtual().isEmpty(), "a fuga evita o combate naval");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_INICIO".equals(evento.acao())),
				"nenhum combate naval deve ser iniciado");
	}
}
