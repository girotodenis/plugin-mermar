package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Formas de ganhar um ponto de glória pública e uma carta de glória (regras, p. 3). */
class GloriaGanhoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("alvo", alvo)
				.build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static ObjetoJson missao(String operacao, String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", operacao)
				.put("missao", id)
				.build();
	}

	private static ObjetoJson comprarNavio(TipoNavio tipo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name())
				.build();
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		partida.definirEstadoPrivado(jogador, ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(ouro))
				.build());
	}

	private static void definirCargas(Partida partida, String jogador, List<String> cargas) {
		partida.definirEstadoPrivado(jogador, ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(cargas))
				.build());
	}

	private static void resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, J1, passar());
		enviar(partida, J2, passar());
		assertEquals(J1, partida.jogadorAtivo());
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	private static void assertGloriaObtida(Partida partida, String jogador, MotivoGloria motivo,
			int cartasAntes, int deckAntes) {
		assertEquals(1, partida.gloriaPublica(jogador), "um ponto de glória pública");
		assertEquals(cartasAntes + 1, partida.preparacao().cartasGloria(jogador).size(),
				"uma carta de glória vai para a mão");
		assertEquals(deckAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.GLORIA),
				"a carta vem do baralho de glória");
		List<Partida.RegistroGloria> registros = partida.registrosGloriaDe(jogador);
		assertEquals(1, registros.size());
		assertEquals(motivo, registros.get(0).motivo());
		assertTrue(registros.get(0).cartaConcedida());
	}

	@Test
	void derrotarJogadorSobrevivendoACombateDeTripulacaoConcedeGloria() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);

		assertEquals(J1, tripulacao.vencedorId());
		assertTrue(partida.capitaoMorto(J2));
		assertGloriaObtida(partida, J1, MotivoGloria.COMBATE_VENCIDO, cartasAntes, deckAntes);
		assertTrue(partida.registrosGloriaDe(J2).isEmpty(), "derrotado não recebe glória");
	}

	@Test
	void derrotarNpcSobrevivendoACombateDeTripulacaoConcedeGloria() {
		Partida partida = FixtureFase12.partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.inserirNpc(FixtureFase11.npcPirata("NPC-PI", "Z02"));
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "NPC-PI", 1, 1);

		assertEquals(J1, tripulacao.vencedorId());
		assertTrue(partida.npcPorId("NPC-PI").isEmpty());
		assertGloriaObtida(partida, J1, MotivoGloria.COMBATE_VENCIDO, cartasAntes, deckAntes);
	}

	@Test
	void derrotarJogadorEmCombateNavalSobrevivendoConcedeGloria() {
		Partida partida = FixtureFase12.partida(5, Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1));
		FixtureFase12.definirDanosCasco(partida, J2, 1);
		partida.preparacao().substituirNavio(J2, FixtureFase11.navio(2, 4, 1, 1, 2));
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Combate combate = partida.iniciarCombateNaval(J1, J2);
		resolverDecisao(partida, "ATIRAR");
		resolverDecisao(partida, "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_LOCAL_"));
		resolverDecisao(partida, "CASCO");

		assertEquals(Combate.Desfecho.VITORIA_NAVAL, combate.desfecho());
		assertGloriaObtida(partida, J1, MotivoGloria.COMBATE_VENCIDO, cartasAntes, deckAntes);
	}

	@Test
	void venderTresCargasEmDemandaConcedeGloriaECarta() {
		Partida partida = FixtureFase07.partida();
		definirCargas(partida, J1, List.of("CARGA-01", "CARGA-02", "CARGA-03", "CARGA-05"));
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Partida.ResultadoComando venda = enviar(partida, J1,
				vender("CARGA-01", "CARGA-02", "CARGA-03", "CARGA-05"));

		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("cartasEmDemanda").orElseThrow().intValue());
		assertTrue(venda.resultado().getBoolean("gloriaGanha").orElse(false));
		assertGloriaObtida(partida, J1, MotivoGloria.VENDA_DEMANDA, cartasAntes, deckAntes);
	}

	@Test
	void venderDuasCargasEmDemandaComOutraMercadoriaNaoConcedeGloria() {
		Partida partida = FixtureFase07.partida();
		definirCargas(partida, J1, List.of("CARGA-01", "CARGA-02", "CARGA-05"));
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Partida.ResultadoComando venda = enviar(partida, J1,
				vender("CARGA-01", "CARGA-02", "CARGA-05"));

		assertTrue(venda.aplicado());
		assertEquals(2, venda.resultado().getNumber("cartasEmDemanda").orElseThrow().intValue());
		assertFalse(venda.resultado().getBoolean("gloriaGanha").orElse(true));
		assertEquals(0, partida.gloriaPublica(J1));
		assertEquals(cartasAntes, partida.preparacao().cartasGloria(J1).size());
		assertEquals(deckAntes, partida.preparacao().cartasRestantes(TipoCarta.GLORIA));
		assertTrue(partida.registrosGloriaDe(J1).isEmpty());
	}

	@Test
	void saquearDozeOurosEmAtaqueMercanteConcedeGloriaECarta() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento(J1, "Z01", "");
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolverDecisao(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertEquals(22, partida.ouro(J1), "10 iniciais + 12 de saque");
		assertGloriaObtida(partida, J1, MotivoGloria.SAQUE_MERCANTE, cartasAntes, deckAntes);
	}

	@Test
	void saquearOnzeOurosEmAtaqueMercanteNaoConcedeGloria() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(3));
		partida.registrarMovimento(J1, "Z01", "");
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolverDecisao(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertEquals(21, partida.ouro(J1), "10 iniciais + 11 de saque");
		assertEquals(0, partida.gloriaPublica(J1));
		assertEquals(cartasAntes, partida.preparacao().cartasGloria(J1).size());
		assertEquals(deckAntes, partida.preparacao().cartasRestantes(TipoCarta.GLORIA));
		assertTrue(partida.registrosGloriaDe(J1).isEmpty());
	}

	@Test
	void concluirMissaoConcedeGloriaECarta() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, J1, missao("REIVINDICAR", "MISSAO-01")).aplicado());
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando conclusao = enviar(partida, J1, missao("CONCLUIR", "MISSAO-01"));

		assertTrue(conclusao.aplicado());
		assertTrue(conclusao.resultado().getBoolean("gloriaGanha").orElse(false));
		assertGloriaObtida(partida, J1, MotivoGloria.MISSAO_CONCLUIDA, cartasAntes, deckAntes);
		assertTrue(partida.missaoDoJogador(J1).isEmpty());
	}

	@Test
	void descobrirRumorVerdadeiroConcedeGloriaECarta() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, J1, atividade(AcaoPorto.ATIVIDADE_RUMOR)).aplicado());
		int cartasAntes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		Partida.ResultadoComando investigacao = enviar(partida, J1,
				atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));

		assertTrue(investigacao.aplicado());
		assertTrue(investigacao.resultado().getBoolean("sucesso").orElse(false));
		assertGloriaObtida(partida, J1, MotivoGloria.RUMOR_VERDADEIRO, cartasAntes, deckAntes);
		assertTrue(partida.rumorDe(J1).isEmpty());
	}

	@Test
	void comprarFragataOuGaleaoConcedeGloriaUmaVezPorCapitao() {
		Partida partida = FixtureFase07.partida();
		definirOuro(partida, J1, 300);
		definirOuro(partida, J2, 300);
		int cartasJ1Antes = partida.preparacao().cartasGloria(J1).size();
		int deckAntes = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);

		assertTrue(enviar(partida, J1, comprarNavio(TipoNavio.FRAGATA)).aplicado());
		assertGloriaObtida(partida, J1, MotivoGloria.PRIMEIRA_FRAGATA_OU_GALEAO,
				cartasJ1Antes, deckAntes);

		assertTrue(enviar(partida, J1, passar()).aplicado());
		int cartasJ2Antes = partida.preparacao().cartasGloria(J2).size();
		int deckDepoisJ1 = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);
		assertTrue(enviar(partida, J2, comprarNavio(TipoNavio.FRAGATA)).aplicado());
		assertGloriaObtida(partida, J2, MotivoGloria.PRIMEIRA_FRAGATA_OU_GALEAO,
				cartasJ2Antes, deckDepoisJ1);
		assertTrue(enviar(partida, J2, passar()).aplicado());
		assertEquals(J1, partida.jogadorAtivo());

		int cartasJ1Depois = partida.preparacao().cartasGloria(J1).size();
		int deckDepoisJ2 = partida.preparacao().cartasRestantes(TipoCarta.GLORIA);
		assertTrue(enviar(partida, J1, comprarNavio(TipoNavio.GALEAO)).aplicado());

		assertEquals(1, partida.gloriaPublica(J1),
				"galeão após fragata não gera novo ponto para o mesmo capitão");
		assertEquals(1, partida.registrosGloriaDe(J1).size());
		assertEquals(cartasJ1Depois, partida.preparacao().cartasGloria(J1).size());
		assertEquals(deckDepoisJ2, partida.preparacao().cartasRestantes(TipoCarta.GLORIA));
	}
}
