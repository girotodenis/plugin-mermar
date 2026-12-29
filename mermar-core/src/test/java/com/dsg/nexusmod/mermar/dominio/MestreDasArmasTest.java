package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoCombateTripulacaoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.MestreDasArmas;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MestreDasArmasTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARTAS_61_64 = List.of("CARTA-GLORIA-61", "CARTA-GLORIA-64");
	private static final String OPCAO_ESPECIALISTA = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA;

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Dado dadoFixo(FaceDado... faces) {
		int[] indice = {0};
		return Dado.comSorteio(() -> indice[0] < faces.length ? faces[indice[0]++] : FaceDado.UM);
	}

	private static Partida partidaTripulacao(Dado dado) {
		Partida partida = FixtureFase11.partida(dado);
		FixtureFase11.definirNavios(partida,
				FixtureFase11.navio(4, 2, 2, 1, 4),
				FixtureFase11.navio(4, 2, 2, 1, 4));
		return partida;
	}

	private static void darMestreDasArmas(Partida partida, String jogador, String cartaId) {
		Carta carta = carta(cartaId);
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(new Especialista(jogador, carta, carta.detalhes())));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void responder(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static boolean temOpcaoEspecialista(Partida.DecisaoPendente decisao) {
		return decisao.opcoes().stream()
				.anyMatch(opcao -> opcao.startsWith(OPCAO_ESPECIALISTA + "@"));
	}

	@Test
	void estrategiaRegistradaDeclaraRepeticaoDeLiderancaEImunidade() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.MESTRE_DAS_ARMAS));
		EfeitoCombateTripulacaoEspecialista repeticao = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS, EfeitoCombateTripulacaoEspecialista.class)
				.orElseThrow();
		ImunidadeEfeitoEspecialista imunidade = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS, ImunidadeEfeitoEspecialista.class)
				.orElseThrow();
		assertTrue(repeticao.podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO));
		assertFalse(repeticao.podeRerrolarEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(repeticao.podeRerrolarEm(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(repeticao.podeRerrolarEm(ContextoUso.FORA_COMBATE));
		assertEquals("Mestre das armas", repeticao.rotuloRerrolagem());
		assertEquals(Set.of(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO), imunidade.efeitosImunizados());
		assertEquals("Mestre das armas", imunidade.rotuloImunidade());
		assertEquals(TipoEspecialista.MESTRE_DAS_ARMAS, MestreDasArmas.tipo());
		for (String id : CARTAS_61_64) {
			Carta carta = carta(id);
			assertEquals(TipoEspecialista.MESTRE_DAS_ARMAS, carta.detalhes().especialista(), id);
			assertTrue(carta.texto().contains("Mestre das armas"), id);
		}
		assertTrue(carta("CARTA-GLORIA-61").texto().contains("um dado"));
		assertTrue(carta("CARTA-GLORIA-64").texto().contains("cópia de Mestre das armas"));
	}

	@Test
	void rodadaPermiteRepetirUmDadoProprioEDepoisRestauraUsoNaRodadaSeguinte() {
		for (String cartaId : CARTAS_61_64) {
			Partida partida = partidaTripulacao(dadoFixo(
					// Rodada 1: J1 [UM, DOIS] x J2 [UM, DOIS] -> 0 x 0 sucessos
					FaceDado.UM, FaceDado.DOIS,
					FaceDado.UM, FaceDado.DOIS,
					// Mestre das armas: dado 1 de J1 vira SUCESSO_1 (0 -> 1 sucesso)
					FaceDado.SUCESSO_1,
					// Rodada 2: J1 [UM, UM] x J2 [UM, UM] -> 0 x 0 sucessos
					FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.UM,
					// Mestre das armas: dado 1 de J1 vira SUCESSO_1 (0 -> 1 sucesso)
					FaceDado.SUCESSO_1));
			darMestreDasArmas(partida, J1, cartaId);
			partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-17"));

			Tripulacao tripulacao = partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);

			assertFalse(tripulacao.encerrado(), cartaId + ": o combate pausa após rolar Liderança");
			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, cartaId);
			assertTrue(janela.id().startsWith(Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA), janela.id());
			assertEquals(J1, janela.jogadorId());
			assertTrue(janela.opcoes().contains(OPCAO_ESPECIALISTA + "@0"),
					cartaId + ": " + janela.opcoes());
			assertTrue(janela.opcoes().contains(OPCAO_ESPECIALISTA + "@1"),
					cartaId + ": " + janela.opcoes());
			assertFalse(janela.opcoes().contains(OPCAO_ESPECIALISTA + "@2"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains("CARTA-GLORIA-17@PROPRIO"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains("CARTA-GLORIA-17@OPONENTE"), janela.opcoes().toString());
			assertTrue(janela.opcoes().contains(Partida.OPCAO_NAO_USAR), janela.opcoes().toString());
			assertTrue(janela.descricao().contains("Mestre das armas"), janela.descricao());
			assertTrue(janela.descricao().contains("1 uso por rodada"), janela.descricao());
			assertTrue(janela.descricao().contains("1 dado próprio"), janela.descricao());

			responder(partida, OPCAO_ESPECIALISTA + "@0");

			Partida.DecisaoPendente segundaNaRodada = partida.decisaoPendente();
			assertNotNull(segundaNaRodada, cartaId + ": ainda há carta na mão na mesma rodada");
			assertEquals(J1, segundaNaRodada.jogadorId());
			assertFalse(temOpcaoEspecialista(segundaNaRodada),
					cartaId + ": segundo uso do especialista na mesma rodada indisponível: "
							+ segundaNaRodada.opcoes());
			assertTrue(segundaNaRodada.opcoes().contains("CARTA-GLORIA-17@PROPRIO"),
					segundaNaRodada.opcoes().toString());
			assertFalse(segundaNaRodada.descricao().contains("Mestre das armas"),
					segundaNaRodada.descricao());

			responder(partida, Partida.OPCAO_NAO_USAR);

			assertEquals(1, tripulacao.rodadas().size(), cartaId);
			assertTrue(temOpcaoEspecialista(partida.decisaoPendente()),
					cartaId + ": o uso é restaurado na nova rodada: "
							+ partida.decisaoPendente().opcoes());
			assertTrue(partida.decisaoPendente().descricao().contains("Mestre das armas"),
					partida.decisaoPendente().descricao());
			assertTrue(partida.decisaoPendente().descricao().contains("sucessos atuais: 0"),
					partida.decisaoPendente().descricao());

			responder(partida, OPCAO_ESPECIALISTA + "@0");

			Partida.DecisaoPendente segundaRodadaCarta = partida.decisaoPendente();
			assertNotNull(segundaRodadaCarta, cartaId + ": janela da carta antes de aplicar a rodada 2");
			assertFalse(temOpcaoEspecialista(segundaRodadaCarta),
					cartaId + ": uso da rodada 2 já consumido");
			responder(partida, Partida.OPCAO_NAO_USAR);

			assertNull(partida.decisaoPendente(), cartaId);
			Tripulacao finalizada = partida.combatesTripulacao()
					.get(partida.combatesTripulacao().size() - 1);
			assertTrue(finalizada.encerrado(), cartaId);
			assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, finalizada.desfecho(), cartaId);
			assertEquals(J1, finalizada.vencedorId(), cartaId);
			assertEquals(2, finalizada.rodadas().size(), cartaId);
			assertEquals(1, finalizada.rodadas().get(0).testePrimeiro().sucessos(), cartaId);
			assertEquals(1, finalizada.rodadas().get(1).testePrimeiro().sucessos(), cartaId);
			assertTrue(finalizada.rodadas().get(0).testePrimeiro().rolagem().dados().get(0).sucesso(),
					cartaId);
			assertTrue(finalizada.rodadas().get(1).testePrimeiro().rolagem().dados().get(0).sucesso(),
					cartaId);
			assertTrue(partida.tripulacaoCombateAtual().isEmpty(), cartaId);
			assertEquals(ContextoUso.FORA_COMBATE, partida.contextoUso(), cartaId);
			assertTrue(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(item -> item.id().equals("CARTA-GLORIA-17")),
					cartaId + ": a carta não foi consumida");
			assertEquals(2, partida.eventos().stream()
					.filter(evento -> "COMBATE_TRIPULACAO_ESPECIALISTA".equals(evento.acao())).count(),
					cartaId);
			assertTrue(partida.eventos().stream()
					.filter(evento -> "COMBATE_TRIPULACAO_ESPECIALISTA".equals(evento.acao()))
					.allMatch(evento -> evento.detalhePublico().contains("Mestre das armas")
							&& evento.detalhePublico().contains("dado 1")
							&& evento.detalhePublico().contains("1 uso por rodada")
							&& evento.detalhePublico().contains("0→1")
							&& evento.detalhePublico().contains("rolagem [")),
					cartaId + ": evento registra o dado repetido e a rolagem");
			assertEquals(2, partida.mensagensPrivadas().stream()
					.filter(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Mestre das armas")
							&& mensagem.texto().contains("dado 1")
							&& mensagem.texto().contains("0→1"))
					.count(), cartaId);
			assertTrue(partida.testesPericia().stream()
					.anyMatch(teste -> Partida.CONTEXTO_COMBATE_TRIPULACAO.equals(teste.contexto())
							&& J1.equals(teste.jogadorId()) && teste.sucessos() == 1
							&& teste.rolagem().dados().get(0).sucesso()),
					cartaId + ": histórico registra o teste repetido");
		}
	}

	@Test
	void mestreDasArmasDoOponenteImpedeForcarRepeticaoMantendoPropriaPermitida() {
		for (String cartaId : CARTAS_61_64) {
			Partida partida = partidaTripulacao(dadoFixo(
					// J1: 2 sucessos; J2: 0 sucessos -> J1 vence a rodada
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
					FaceDado.UM, FaceDado.UM));
			darMestreDasArmas(partida, J2, cartaId);
			partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-17"));
			partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-18"));

			partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);

			Partida.DecisaoPendente janelaJ1 = partida.decisaoPendente();
			assertNotNull(janelaJ1, cartaId);
			assertEquals(J1, janelaJ1.jogadorId());
			assertTrue(janelaJ1.opcoes().contains("CARTA-GLORIA-17@PROPRIO"),
					janelaJ1.opcoes().toString());
			assertFalse(janelaJ1.opcoes().contains("CARTA-GLORIA-17@OPONENTE"),
					cartaId + ": forçar o oponente imune deve ser omitido: " + janelaJ1.opcoes());
			assertTrue(janelaJ1.descricao().contains("imune a Rerrolar combate de tripulação"),
					janelaJ1.descricao());
			assertTrue(janelaJ1.descricao().contains("Mestre das armas"), janelaJ1.descricao());
			assertTrue(janelaJ1.descricao().contains("só é possível repetir o próprio teste"),
					janelaJ1.descricao());
			responder(partida, Partida.OPCAO_NAO_USAR);

			Partida.DecisaoPendente janelaJ2 = partida.decisaoPendente();
			assertNotNull(janelaJ2, cartaId);
			assertEquals(J2, janelaJ2.jogadorId());
			assertTrue(janelaJ2.opcoes().contains("CARTA-GLORIA-18@PROPRIO"),
					cartaId + ": o portador imune ainda pode repetir o próprio teste: "
							+ janelaJ2.opcoes());
			assertTrue(temOpcaoEspecialista(janelaJ2),
					cartaId + ": o portador pode repetir 1 dado próprio: " + janelaJ2.opcoes());
			assertFalse(janelaJ2.descricao().contains("imune a Rerrolar"),
					cartaId + ": a imunidade só bloqueia a repetição forçada");
			responder(partida, Partida.OPCAO_NAO_USAR);

			assertNull(partida.decisaoPendente(), cartaId);
			Tripulacao finalizada = partida.combatesTripulacao()
					.get(partida.combatesTripulacao().size() - 1);
			assertTrue(finalizada.encerrado(), cartaId);
			assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, finalizada.desfecho(), cartaId);
		}
	}

	@Test
	void semMestreDasArmasOponentePodeSerForcadoARepetir() {
		Partida partida = partidaTripulacao(dadoFixo(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.UM));
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-17"));

		partida.iniciarCombateTripulacaoEntreJogadores(J1, J2);

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertEquals(J1, janela.jogadorId());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-17@PROPRIO"), janela.opcoes().toString());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-17@OPONENTE"), janela.opcoes().toString());
		assertFalse(janela.descricao().contains("imune a Rerrolar"), janela.descricao());
		assertFalse(temOpcaoEspecialista(janela), janela.opcoes().toString());

		responder(partida, Partida.OPCAO_NAO_USAR);
		assertNull(partida.decisaoPendente());
	}

	@Test
	void novoCombateRestauraOUsoDoMestreDasArmas() {
		Partida partida = partidaTripulacao(dadoFixo(
				// Combate 1: J1 obtém 1 sucesso e encerra contra tripulação 1
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Combate 2: J1 obtém 1 sucesso e encerra contra tripulação 1
				FaceDado.SUCESSO_1, FaceDado.UM));
		darMestreDasArmas(partida, J1, "CARTA-GLORIA-61");

		partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);
		assertTrue(temOpcaoEspecialista(partida.decisaoPendente()),
				"primeiro combate oferece o Mestre das armas");
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertNull(partida.decisaoPendente());
		assertTrue(partida.tripulacaoCombateAtual().isEmpty());

		partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);
		assertTrue(temOpcaoEspecialista(partida.decisaoPendente()),
				"novo combate restaura o uso do Mestre das armas");
		responder(partida, Partida.OPCAO_NAO_USAR);
		assertNull(partida.decisaoPendente());
	}
}
