package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;

class AjudaContextualTest {

	private static AjudaContextual.Contexto contexto(AjudaContextual.Tela tela,
			AjudaContextual.EstadoPreparacao preparacao, AjudaContextual.EstadoPorto porto) {
		return new AjudaContextual.Contexto(false, false, false, tela, preparacao, false, "", "", false,
				"", true, true, 3, porto, "J2");
	}

	private static AjudaContextual.EstadoPorto portoAberto(int aba, boolean... flags) {
		boolean acaoUtilizada = flags.length > 0 && flags[0];
		boolean vendasBloqueadas = flags.length > 1 && flags[1];
		boolean compraEmAndamento = flags.length > 2 && flags[2];
		return new AjudaContextual.EstadoPorto(true, true, aba, acaoUtilizada, vendasBloqueadas,
				compraEmAndamento, List.of(), "Z01", "P01");
	}

	@Test
	void ajudaDeCombateEAtaqueMercanteExplicaNeblina() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Neblina"));
		assertTrue(combate.regra().contains("armas de longo alcance"));

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Neblina"));
		assertTrue(mercante.regra().contains("riscado"));
		assertTrue(mercante.regra().contains("Presa fácil"));
		assertTrue(mercante.regra().contains("até 5"));

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true, "COMBATE_INICIO_GLORIA_1",
				"Usar Neblina: escolha a ação de combate", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Neblina"));
		assertTrue(conteudo.regra().contains("armas de longo alcance"));
	}


	@Test
	void ajudaDoTabuleiroMencionaViewIsometricaEControlesDeCamera() {
		AjudaContextual.Conteudo mar = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mar.regra().contains("tabuleiro isométrico é sempre o padrão"), mar.regra());
		assertTrue(mar.regra().contains("Mapa 2D (somente modo teste)"), mar.regra());
		assertTrue(mar.regra().contains("roda do mouse"), mar.regra());
		assertTrue(mar.regra().contains("0 ou Home"), mar.regra());
		assertTrue(mar.regra().contains("setas"), mar.regra());
		assertTrue(mar.regra().contains("fit cover"), mar.regra());
		assertTrue(mar.regra().contains("sem faixas vazias"), mar.regra());
		assertTrue(mar.regra().contains("pode cortar temporariamente as bordas"), mar.regra());
		assertTrue(mar.regra().contains("não se sobrepõem a outros barcos"), mar.regra());
		assertTrue(mar.regra().contains("sempre virados para a esquerda"), mar.regra());
		assertTrue(mar.regra().contains("anel colorido encostado no porto"), mar.regra());
		assertTrue(mar.regra().contains("profundidade"), mar.regra());
		assertTrue(mar.regra().contains("Jogador 1 vermelho"), mar.regra());
		assertTrue(mar.regra().contains("Jogador 2 verde"), mar.regra());
		assertTrue(mar.regra().contains("Jogador 3 amarelo"), mar.regra());
		assertTrue(mar.regra().contains("Jogador 4 azul"), mar.regra());
		assertTrue(mar.regra().contains("NPC pirata preto"), mar.regra());
		assertTrue(mar.regra().contains("NPC não pirata branco"), mar.regra());
		assertTrue(mar.regra().contains("sombra"), mar.regra());
		assertTrue(mar.regra().contains("qualquer ponto do anel colorido do próprio barco"), mar.regra());
		assertTrue(mar.regra().contains("anel vermelho único"), mar.regra());
		assertTrue(mar.regra().contains("naufrágio") && mar.regra().contains("caixas de carga"), mar.regra());
		assertTrue(mar.regra().contains("R+2"), mar.regra());
		assertTrue(mar.regra().contains("clássico é fallback"), mar.regra());

		AjudaContextual.Conteudo porto = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(porto.regra().contains("Mapa 2D (somente modo teste)"), porto.regra());
	}

	@Test
	void ajudaDeMissaoExplicaCaçadoEPrioridadeDeCacaPirata() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z04")));
		assertTrue(relatorio.regra().contains("Caçado"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Caçador Pirata"), relatorio.regra());
		assertTrue(relatorio.regra().contains("prioridade de caça"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z04")));
		assertTrue(menu.regra().contains("Caçado") || menu.oQueFazer().contains("Missão"), menu.regra());
	}

	@Test
	void ajudaDeMissaoExplicaCartasDeCorso() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z13")));
		assertTrue(relatorio.regra().contains("Cartas de corso"), relatorio.regra());
		assertTrue(relatorio.regra().contains("francesa"), relatorio.regra());
		assertTrue(relatorio.regra().contains("espanhola"), relatorio.regra());
		assertTrue(relatorio.regra().contains("inglesa"), relatorio.regra());
		assertTrue(relatorio.regra().contains("ignoram você"), relatorio.regra());
		assertTrue(relatorio.regra().contains("+3 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("recompensa da nação corsária"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z13")));
		assertTrue(menu.regra().contains("Cartas de corso"), menu.regra());
		assertTrue(menu.regra().contains("francesa"), menu.regra());
		assertTrue(menu.regra().contains("espanhola"), menu.regra());
		assertTrue(menu.regra().contains("inglesa"), menu.regra());
		assertTrue(menu.regra().contains("ignoram você"), menu.regra());
	}

	@Test
	void ajudaDeMissaoExplicaFraudeSuja() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z09")));
		assertTrue(relatorio.regra().contains("Fraude suja"), relatorio.regra());
		assertTrue(relatorio.regra().contains("12 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("não debitados"), relatorio.regra());
		assertTrue(relatorio.regra().contains("tripulação 1"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Liderança 2"), relatorio.regra());
		assertTrue(relatorio.regra().contains("empate"), relatorio.regra());
		assertTrue(relatorio.regra().contains("derrota mata o capitão"), relatorio.regra());
		assertFalse(relatorio.regra().contains("FRAUDE_SUJA"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z09")));
		assertTrue(menu.regra().contains("Fraude suja"), menu.regra());
		assertTrue(menu.regra().contains("tripulação 1"), menu.regra());
		assertTrue(menu.regra().contains("Liderança 2"), menu.regra());
	}

	@Test
	void ajudaDeMissaoExplicaOPaiDaDesculpa() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z12")));
		assertTrue(relatorio.regra().contains("O pai da desculpa"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Curaçao"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Rastrear"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Influência não ocorre"), relatorio.regra());
		assertTrue(relatorio.regra().contains("10 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("permanece no porto"), relatorio.regra());
		assertFalse(relatorio.regra().contains("O_PAI_DA_DESCULPA"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z12")));
		assertTrue(menu.regra().contains("O pai da desculpa"), menu.regra());
		assertTrue(menu.regra().contains("Rastrear"), menu.regra());
		assertTrue(menu.regra().contains("Influência"), menu.regra());
		assertTrue(menu.regra().contains("10 ouros"), menu.regra());
		assertTrue(menu.regra().contains("permanece no porto de Curaçao"), menu.regra());
		assertFalse(menu.regra().contains("O_PAI_DA_DESCULPA"), menu.regra());
	}

	@Test
	void ajudaDeMissaoExplicaColonosEmPerigo() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z06")));
		assertTrue(relatorio.regra().contains("Colonos em perigo"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Santo Domingo"), relatorio.regra());
		assertTrue(relatorio.regra().contains("tripulação 2"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Liderança 1"), relatorio.regra());
		assertTrue(relatorio.regra().contains("vitória ou empate sem vencedor"), relatorio.regra());
		assertTrue(relatorio.regra().contains("10 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("demais atividades de porto"), relatorio.regra());
		assertTrue(relatorio.regra().contains("derrota mata o capitão"), relatorio.regra());
		assertFalse(relatorio.regra().contains("COLONOS_EM_PERIGO"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z06")));
		assertTrue(menu.regra().contains("Colonos em perigo"), menu.regra());
		assertTrue(menu.regra().contains("tripulação 2"), menu.regra());
		assertTrue(menu.regra().contains("Liderança 1"), menu.regra());
		assertTrue(menu.regra().contains("empate"), menu.regra());
		assertFalse(menu.regra().contains("COLONOS_EM_PERIGO"), menu.regra());
	}

	@Test
	void ajudaDeMissaoEDecisaoExplicaLillyLivre() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z15")));
		assertTrue(relatorio.regra().contains("Lilly livre"), relatorio.regra());
		assertTrue(relatorio.regra().contains("almirante"), relatorio.regra());
		assertTrue(relatorio.regra().contains("NPC naval"), relatorio.regra());
		assertTrue(relatorio.regra().contains("1 rodada"), relatorio.regra());
		assertTrue(relatorio.regra().contains("interromper"), relatorio.regra());
		assertTrue(relatorio.regra().contains("15 ouros"), relatorio.regra());
		assertFalse(relatorio.regra().contains("LILLY_LIVRE"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z15")));
		assertTrue(menu.regra().contains("Lilly livre"), menu.regra());
		assertTrue(menu.regra().contains("almirante"), menu.regra());
		assertTrue(menu.regra().contains("interromper"), menu.regra());

		AjudaContextual.Contexto escolha = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE + "1",
				"Lilly livre: escolha o almirante adversário entre os NPCs navais ativos.", false, "", true,
				true, 3, AjudaContextual.EstadoPorto.mar("Z15"), "J1");
		AjudaContextual.Conteudo conteudoEscolha = AjudaContextual.para(escolha);
		assertTrue(conteudoEscolha.regra().contains("Lilly livre"), conteudoEscolha.regra());
		assertTrue(conteudoEscolha.regra().contains("NPC naval"), conteudoEscolha.regra());
		assertTrue(conteudoEscolha.regra().contains("1 rodada"), conteudoEscolha.regra());

		AjudaContextual.Contexto interromper = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO + "1",
				"Lilly livre: rodadas sobrevividas: 1. Escolha CONTINUAR ou INTERROMPER.", false, "", true,
				true, 3, AjudaContextual.EstadoPorto.mar("Z15"), "J1");
		AjudaContextual.Conteudo conteudoInterromper = AjudaContextual.para(interromper);
		assertTrue(conteudoInterromper.regra().contains("INTERROMPER"), conteudoInterromper.regra());
		assertTrue(conteudoInterromper.regra().contains("15 ouros"), conteudoInterromper.regra());
		assertTrue(conteudoInterromper.regra().contains("rodadas sobrevividas"),
				conteudoInterromper.regra());
	}

	@Test
	void ajudaDeMissaoExplicaMagiaNegra() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z02")));
		assertTrue(relatorio.regra().contains("Magia negra"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Liderança"), relatorio.regra());
		assertTrue(relatorio.regra().contains("zona marítima"), relatorio.regra());
		assertTrue(relatorio.regra().contains("descartado com aviso"), relatorio.regra());
		assertFalse(relatorio.regra().contains("MAGIA_NEGRA"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z02")));
		assertTrue(menu.regra().contains("Magia negra"), menu.regra());
		assertTrue(menu.regra().contains("Petite Goave"), menu.regra());

		AjudaContextual.Conteudo mover = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MOVER, "MOVER", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z02")));
		assertTrue(mover.regra().contains("Magia negra"), mover.regra());
		assertTrue(mover.regra().contains("Liderança"), mover.regra());
	}

	@Test
	void ajudaDeMissaoExplicaSigaOCaminhoENavioEspanhol() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z04")));
		assertTrue(relatorio.regra().contains("Siga o caminho"), relatorio.regra());
		assertTrue(relatorio.regra().contains("navio naval espanhol"), relatorio.regra());

		AjudaContextual.Conteudo focoMissao = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z04")));
		assertTrue(focoMissao.regra().contains("Siga o caminho"), focoMissao.regra());

		AjudaContextual.Conteudo rastrearJogador = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR_JOGADOR, "Jogador", "",
						true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z04")));
		assertTrue(rastrearJogador.regra().contains("Siga o caminho"), rastrearJogador.regra());
		assertTrue(rastrearJogador.regra().contains("navio naval espanhol"), rastrearJogador.regra());
	}

	@Test
	void ajudaDeCombateAtaqueEDecisaoExplicaSalveOQuePuder() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Salve o que puder"), combate.regra());
		assertTrue(combate.regra().contains("3 pontos"), combate.regra());
		assertTrue(combate.regra().contains("canhões"), combate.regra());
		assertTrue(combate.regra().contains("tripulação"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Salve o que puder"), mercante.regra());
		assertTrue(mercante.regra().contains("3 pontos"), mercante.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REPARO + "1",
				"Salve o que puder: distribua até 3 pontos de reparo", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Salve o que puder"), conteudo.regra());
		assertTrue(conteudo.regra().contains("até 3 pontos"), conteudo.regra());
		assertTrue(conteudo.regra().contains("casco"), conteudo.regra());
		assertTrue(conteudo.regra().contains("canhões"), conteudo.regra());
		assertTrue(conteudo.regra().contains("tripulação"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar mantém a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("consome"), conteudo.regra());
	}

	@Test
	void ajudaDeCombateAtaqueEDecisaoExplicaInterrogar() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Interrogar"), combate.regra());
		assertTrue(combate.regra().contains("combate de tripulação"), combate.regra());
		assertTrue(combate.regra().contains("2 ouros"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Interrogar"), mercante.regra());
		assertTrue(mercante.regra().contains("2 ouros"), mercante.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_INTERROGAR + "1",
				"Interrogar: comprar um rumor por 2 ouro(s)?", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Interrogar"), conteudo.regra());
		assertTrue(conteudo.regra().contains("comprar um rumor"), conteudo.regra());
		assertTrue(conteudo.regra().contains("escolha qual conservar"), conteudo.regra());
		assertTrue(conteudo.regra().contains("descartado"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar a oferta mantém a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("consome"), conteudo.regra());
	}

	@Test
	void ajudaDeCombateAtaqueEDecisaoExplicaDiarioDoCapitao() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Diário do capitão"), combate.regra());
		assertTrue(combate.regra().contains("navio naval"), combate.regra());
		assertTrue(combate.regra().contains("1 zona"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Diário do capitão"), mercante.regra());
		assertTrue(mercante.regra().contains("navio naval"), mercante.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_DIARIO + "1",
				"Diário do capitão: o navio naval mais próximo é Capitão Naval (na zona Tortuga).",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Diário do capitão"), conteudo.regra());
		assertTrue(conteudo.regra().contains("navio naval mais próximo"), conteudo.regra());
		assertTrue(conteudo.regra().contains("1 zona"), conteudo.regra());
		assertTrue(conteudo.regra().contains("consome a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar mantém a carta"), conteudo.regra());
	}

	@Test
	void ajudaDeCombateEDecisaoExplicaEscolta() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Escolta"), combate.regra());
		assertTrue(combate.regra().contains("navio naval"), combate.regra());
		assertTrue(combate.regra().contains("evitar a batalha"), combate.regra());
		assertTrue(combate.regra().contains("5 ouros"), combate.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_ESCOLTA + "1",
				"Escolta: escolha o navio naval presente na sua zona para lutar no lugar de J1 contra J2.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Escolta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("mesma zona"), conteudo.regra());
		assertTrue(conteudo.regra().contains("desabilitada com o motivo"), conteudo.regra());
		assertTrue(conteudo.regra().contains("5 ouros"), conteudo.regra());
	}

	@Test
	void ajudaDoCombateEDaDecisaoExplicaReunirPoder() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Reunir poder"), combate.regra());
		assertTrue(combate.regra().contains("Alerta Pirata"), combate.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_NAVIO_MISSAO + "1",
				"Reunir poder: no início do combate naval você pode lutar com o navio Alerta Pirata.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Reunir poder"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Alerta Pirata"), conteudo.regra());
		assertTrue(conteudo.regra().contains("combate continua com o seu"), conteudo.regra());
	}

	@Test
	void decisaoDeMitigacaoDoAtaqueMercanteExplicaPresaFacil() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA + "1",
				"Presa fácil: 2 dado(s) rolado(s); 1 sucesso(s).", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Presa fácil"), conteudo.regra());
		assertTrue(conteudo.regra().contains("um por sucesso"), conteudo.regra());
		assertTrue(conteudo.regra().contains("já cancelado"), conteudo.regra());
	}

	@Test
	void decisaoDeReacaoDeImpactoExplicaTiroFrouxo() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_REACAO_IMPACTO + "1",
				"Tiro frouxo: cancelar o impacto de J1 em J2 (MASTROS) e refleti-lo ao atacante?", false, "",
				true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Tiro frouxo"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Canhões giratórios"), conteudo.regra());
		assertTrue(conteudo.regra().contains("reflet"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Tiro frouxo"), combate.regra());
		assertTrue(combate.regra().contains("Canhões giratórios"), combate.regra());
	}

	@Test
	void decisaoDeRecargaRapidaExplicaRegrasLimitesECanhoesGiratorios() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_RECARGA_RAPIDA + "1",
				"Recarga rápida: após causar 2 impacto(s) de canhão, rolar 2 dado(s) para gerar novos "
						+ "impactos em J2 com nova localização?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Recarga rápida"), conteudo.regra());
		assertTrue(conteudo.regra().contains("limite de 5 dados"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Canhões giratórios"), conteudo.regra());
		assertTrue(conteudo.regra().contains("não encadeiam"), conteudo.regra());
		assertTrue(conteudo.regra().contains("casco"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Recarga rápida"), combate.regra());
		assertTrue(combate.regra().contains("Canhões giratórios"), combate.regra());
		assertTrue(combate.regra().contains("nova localização"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Recarga rápida não se aplica ao ataque mercante"),
				mercante.regra());
	}

	@Test
	void decisaoDeEvitarAbordagemExplicaCartaEExcecaoDeGanchos() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM + "1",
				"Evitar abordagem: cancelar a abordagem bem-sucedida de J1 contra J2?", false, "",
				true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Evitar abordagem"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Ganchos"), conteudo.regra());
		assertTrue(conteudo.regra().contains("combate de tripulação"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Evitar abordagem"), combate.regra());
		assertTrue(combate.regra().contains("Ganchos"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Evitar abordagem"), mercante.regra());
		assertTrue(mercante.regra().contains("fuga"), mercante.regra());
	}

	@Test
	void decisaoDeRajadaDeVentoExplicaSucessosEFuga() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS + "1",
				"Rajada de vento: sucessos da disputa de Navegação — você (J2): 2; oponente (J1): 1.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Rajada de vento"), conteudo.regra());
		assertTrue(conteudo.regra().contains("sucesso"), conteudo.regra());
		assertTrue(conteudo.regra().contains("fuga"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Rajada de vento"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Rajada de vento"), mercante.regra());
		assertTrue(mercante.regra().contains("ícone de fuga"), mercante.regra());
	}

	@Test
	void decisaoDeRerrolarCanhaoExplicaOpcoesEImunidadeDoMestreAtirador() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				"COMBATE_GLORIA_NAVEGACAO_1",
				"Rerrolar canhão: ao atirar, repetir todo o seu teste de Navegação ou obrigar o oponente "
						+ "a repetir o dele.", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Rerrolar canhão"), conteudo.regra());
		assertTrue(conteudo.regra().contains("oponente"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Mestre atirador"), conteudo.regra());
		assertTrue(conteudo.regra().contains("imune"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Rerrolar canhão"), combate.regra());
		assertTrue(combate.regra().contains("Mestre atirador"), combate.regra());
		assertTrue(combate.regra().contains("imune"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Rerrolar canhão"), mercante.regra());
		assertTrue(mercante.regra().contains("ícone de impacto"), mercante.regra());
	}

	@Test
	void decisaoDeMestreAtiradorExplicaCancelamentoUsoEImunidades() {
		AjudaContextual.Contexto combate = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO + "1",
				"Mestre atirador: cancelar o impacto de J1 em J2 nos Canhões "
						+ "(1 uso por batalha; uso restante: 1)?", false, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo conteudoCombate = AjudaContextual.para(combate);
		assertTrue(conteudoCombate.regra().contains("Mestre atirador"), conteudoCombate.regra());
		assertTrue(conteudoCombate.regra().contains("CANHOES"), conteudoCombate.regra());
		assertTrue(conteudoCombate.regra().contains("uma vez por batalha"), conteudoCombate.regra());
		assertTrue(conteudoCombate.regra().contains("Rerrolar canhão"), conteudoCombate.regra());
		assertTrue(conteudoCombate.regra().contains("Tiro frouxo"), conteudoCombate.regra());

		AjudaContextual.Contexto mercante = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO + "1",
				"Mestre atirador: cancelar 1 impacto nos canhões no ataque mercante", false, "", true,
				true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudoMercante = AjudaContextual.para(mercante);
		assertTrue(conteudoMercante.regra().contains("Mestre atirador"), conteudoMercante.regra());
		assertTrue(conteudoMercante.regra().contains("ataque mercante"), conteudoMercante.regra());
		assertTrue(conteudoMercante.regra().contains("imune"), conteudoMercante.regra());

		AjudaContextual.Conteudo ajudaCombate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(ajudaCombate.regra().contains("Mestre atirador"), ajudaCombate.regra());
		assertTrue(ajudaCombate.regra().contains("Tiro frouxo"), ajudaCombate.regra());
		assertTrue(ajudaCombate.regra().contains("imune"), ajudaCombate.regra());

		AjudaContextual.Conteudo ajudaMercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(ajudaMercante.regra().contains("Mestre atirador"), ajudaMercante.regra());
		assertTrue(ajudaMercante.regra().contains("canhões"), ajudaMercante.regra());
	}

	@Test
	void decisaoDeCapitaoAtiradorExplicaRepeticaoPorAcertoEPuas() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL + "1",
				"Capitão atirador: acerto com canhões de J1 em J2 — repetir 1 dado de "
						+ "localização de impacto? Dado atual: Mastros.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Capitão atirador"), conteudo.regra());
		assertTrue(conteudo.regra().contains("1 repetição por acerto"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Puas"), conteudo.regra());
		assertTrue(conteudo.regra().contains("o alvo escolhe o local"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Canhões giratórios"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Capitão atirador"), combate.regra());
		assertTrue(combate.regra().contains("Puas"), combate.regra());
		assertTrue(combate.regra().contains("Recarga rápida"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Capitão atirador não se aplica ao ataque mercante"),
				mercante.regra());
	}

	@Test
	void ajudaDeCombateEAtaqueMercanteExplicaMedicoDoNavioEImunidadeAPraga() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Médico do navio"), combate.regra());
		assertTrue(combate.regra().contains("Liderança"), combate.regra());
		assertTrue(combate.regra().contains("imune à Praga"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Médico do navio"), mercante.regra());
		assertTrue(mercante.regra().contains("ataque mercante"), mercante.regra());
		assertTrue(mercante.regra().contains("imune à Praga"), mercante.regra());

		AjudaContextual.Conteudo feedback = AjudaContextual.para(contexto(
				AjudaContextual.Tela.FEEDBACK_EVENTO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(feedback.regra().contains("Médico do navio"), feedback.regra());
		assertTrue(feedback.regra().contains("Praga"), feedback.regra());
	}

	@Test
	void decisaoDeReacaoDeRastreioExplicaExploracaoHabilEConsumo() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_RASTREIO + "1",
				"Exploração hábil: o teste de Rastrear falhou; considerar a rolagem com 1 sucesso?",
				false, "", true, true, 2, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Exploração hábil"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Rastrear"), conteudo.regra());
		assertTrue(conteudo.regra().contains("1 sucesso"), conteudo.regra());
		assertTrue(conteudo.regra().contains("sem nova rolagem"), conteudo.regra());
		assertTrue(conteudo.regra().contains("recusar mantém a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("descarta a carta"), conteudo.regra());

		AjudaContextual.Conteudo rastrear = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR, "RASTREAR", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(rastrear.regra().contains("Exploração hábil"), rastrear.regra());
		assertTrue(rastrear.regra().contains("1 sucesso"), rastrear.regra());
	}

	@Test
	void decisaoDeAcabarComORumExplicaConversaoEPreviaDoDescarteDeRum() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_TESTE + "1",
				"Acabar com o rum: o teste de Influência falhou; transformar em sucesso?", false, "", true,
				true, 2, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Acabar com o rum"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Liderança ou Influência"), conteudo.regra());
		assertTrue(conteudo.regra().contains("sem nova rolagem"), conteudo.regra());
		assertTrue(conteudo.regra().contains("SUCESSO"), conteudo.regra());
		assertTrue(conteudo.regra().contains("carga de RUM"), conteudo.regra());
		assertTrue(conteudo.regra().contains("recusar mantém a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("combate"), conteudo.regra());

		AjudaContextual.Conteudo porto = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(porto.regra().contains("Acabar com o rum"), porto.regra());

		AjudaContextual.Conteudo mar = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mar.regra().contains("Acabar com o rum"), mar.regra());
	}

	@Test
	void decisaoDeObservadorExplicaRepeticaoDeDadoNoRastrearEImunidades() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO + "1",
				"Observador: repetir 1 dado do teste de Rastrear?", false, "", true, true, 2,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Observador"), conteudo.regra());
		assertTrue(conteudo.regra().contains("1 dado por teste"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Rastrear"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Exploração hábil"), conteudo.regra());
		assertTrue(conteudo.regra().contains("recusar"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Observador"), combate.regra());
		assertTrue(combate.regra().contains("Neblina e Escolta"), combate.regra());

		AjudaContextual.Conteudo rastrear = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR, "RASTREAR", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(rastrear.regra().contains("Observador"), rastrear.regra());
		assertTrue(rastrear.regra().contains("1 dado por teste"), rastrear.regra());
	}

	@Test
	void decisaoReativaDeGloriaExplicaDialogoERecusa() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true, "GLORIA_REATIVA_3",
				"Transformar a falha em sucesso?", false, "", true, true, 2,
				AjudaContextual.EstadoPorto.mar(""), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.regra().contains("Reação de carta"));
		assertTrue(conteudo.oQueFazer().contains("Decisão"));
	}

	@Test
	void antesDaPartidaExplicaComoComecar() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, true, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "", false, false, 0, null, "");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertEquals("Antes da partida", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Sala em rede"));
		assertTrue(conteudo.regra().contains("10 ouros"));
	}

	@Test
	void preparacaoEmLotePedeCapitaoEEmbarcacao() {
		AjudaContextual.EstadoPreparacao prep = new AjudaContextual.EstadoPreparacao(true, false, true,
				true, false, false);
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, prep, AjudaContextual.EstadoPorto.mar("")));
		assertEquals("Preparação — capitão e embarcação", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("capitão do seu lote"));
		assertTrue(conteudo.oQueFazer().contains("Escuna ou Caravela"));
		assertTrue(conteudo.regra().contains("lote"));
		assertTrue(conteudo.regra().contains("secreta"));
	}

	@Test
	void preparacaoPorSorteioPedeApenasEmbarcacao() {
		AjudaContextual.EstadoPreparacao prep = new AjudaContextual.EstadoPreparacao(true, false, false,
				false, true, false);
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, prep, AjudaContextual.EstadoPorto.mar("")));
		assertEquals("Preparação — escolha da embarcação", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Sua embarcação"));
		assertTrue(conteudo.regra().contains("Escuna e Caravela"));
	}

	@Test
	void noMarMostraMovimentoAtracarEDesatracar() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z10")));
		assertEquals("No mapa (mar)", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Z10"));
		assertTrue(conteudo.oQueFazer().contains("Mover"));
		assertTrue(conteudo.regra().contains("Mover"));
		assertTrue(conteudo.regra().contains("Atracar"));
		assertTrue(conteudo.regra().contains("Desatracar"));
	}

	@Test
	void atracadoSemAcaoAbertaListaAcoesDePortoERegras() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("No porto", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("P01"));
		assertTrue(conteudo.oQueFazer().contains("Abrir ação de porto"));
		assertTrue(conteudo.oQueFazer().contains("Vender, Comprar"));
		assertTrue(conteudo.regra().contains("1 ação de porto por turno"));
		assertTrue(conteudo.regra().contains("Desatracar"));
	}

	@Test
	void abaVenderExplicaPrecosEDemanda() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_VENDER)));
		assertEquals("Vender mercadoria", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Vender selecionadas"));
		assertTrue(conteudo.regra().contains("6 ouros"));
		assertTrue(conteudo.regra().contains("troca a demanda"));
		assertTrue(conteudo.regra().contains("Comissário de bordo"), conteudo.regra());
		assertTrue(conteudo.regra().contains("+2 ouros extras"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Malandragem"), conteudo.regra());
		assertTrue(conteudo.regra().contains("carga ou ouro"), conteudo.regra());
	}

	@Test
	void abaComprarExplicaConsultaDeOferta() {
		AjudaContextual.Conteudo semConsulta = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_COMPRAR)));
		assertEquals("Comprar mercadoria", semConsulta.topico());
		assertTrue(semConsulta.oQueFazer().contains("Consultar oferta"));
		assertTrue(semConsulta.regra().contains("oferta secreta"));

		AjudaContextual.Conteudo comConsulta = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_COMPRAR, false, false, true)));
		assertTrue(comConsulta.oQueFazer().contains("oferta já está aberta"));
		assertTrue(comConsulta.oQueFazer().contains("Comprar selecionadas"));
	}

	@Test
	void abaTripulacaoRumorExplicaObterRumor() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				portoAberto(AjudaContextual.ABA_PORTO_TRIPULACAO)));
		assertEquals("Tripulação, missão e rumor", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("Obter rumor"));
		assertTrue(conteudo.regra().contains("2 ouros"));
		assertTrue(conteudo.regra().contains("Influência"));
		assertTrue(conteudo.regra().contains("limite"));
	}

	@Test
	void telaObterRumorTemAjudaPropria() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.OBTER_RUMOR, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Obter rumor", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("MANTER RUMOR ATUAL"));
		assertTrue(conteudo.regra().contains("2 ouros"));
	}

	@Test
	void telaEnterrarOuroTemAjudaPropria() {
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ENTERRAR_OURO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Enterrar tesouro", conteudo.topico());
		assertTrue(conteudo.oQueFazer().contains("ENTERRAR TESOURO"));
		assertTrue(conteudo.regra().contains("10 em Ouro"));
		assertTrue(conteudo.regra().contains("St. Maarten"));
	}

	@Test
	void telasDedicadasDeCompraEVendaTemAjudaPropria() {
		AjudaContextual.Conteudo compra = AjudaContextual.para(contexto(
				AjudaContextual.Tela.COMPRA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Comprar mercadoria", compra.topico());
		assertTrue(compra.oQueFazer().contains("CONFIRMAR COMPRA"));

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(
				AjudaContextual.Tela.VENDA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertEquals("Vender mercadoria", venda.topico());
		assertTrue(venda.oQueFazer().contains("CONFIRMAR VENDA"));
	}

	@Test
	void decisaoSaqueEEncerramentoMudamOContexto() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true, "COMBATE_DECLARACAO", "Declare uma ação",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudoDecisao = AjudaContextual.para(decisao);
		assertEquals("Decisão pendente", conteudoDecisao.topico());
		assertTrue(conteudoDecisao.regra().contains("Combate naval"));

		AjudaContextual.Contexto saque = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", true, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		assertEquals("Saque pendente", AjudaContextual.para(saque).topico());

		AjudaContextual.Contexto encerrada = new AjudaContextual.Contexto(false, false, true,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "", false, false, 0, null, "");
		assertEquals("Partida encerrada", AjudaContextual.para(encerrada).topico());
	}

	@Test
	void aguardandoDecisaoDeOutroJogadorExplicaBloqueio() {
		AjudaContextual.Contexto c = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", false, "J3", false, false, 0,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(c);
		assertTrue(conteudo.topico().contains("J3"));
		assertTrue(conteudo.oQueFazer().contains("J3"));
		assertTrue(conteudo.regra().contains("não são aceitos"));
	}

	@Test
	void atividadeJaUsadaNoPortoAlteraOrientacao() {
		AjudaContextual.EstadoPorto porto = new AjudaContextual.EstadoPorto(true, true,
				AjudaContextual.ABA_PORTO_VENDER, false, false, false,
				List.of(AcaoPorto.ATIVIDADE_VENDER), "Z01", "P01");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(), porto));
		assertTrue(conteudo.oQueFazer().contains("já foi usada nesta ação de porto"));
	}

	@Test
	void focoDoMenuDoJogadorTrazRegrasDoManual() {
		AjudaContextual.Contexto mar = contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z10"));
		AjudaContextual.Conteudo mover = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MOVER, "MOVER", "", true), mar);
		assertEquals("Mover", mover.topico());
		assertTrue(mover.regra().contains("Zonas Marítimas adjacentes"));
		assertTrue(mover.regra().contains("Cada um destes movimentos equivale a uma ação"));

		AjudaContextual.Conteudo rastrear = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR_MERCADOR, "Mercador",
						"", true), mar);
		assertEquals("Rastrear mercador", rastrear.topico());
		assertTrue(rastrear.regra().contains("Ficha de Mercador"));
		assertTrue(rastrear.regra().contains("trilha de Mercador"));
		assertTrue(rastrear.regra().contains("12+ em Ouro"));

		AjudaContextual.Conteudo porto = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.PORTO, "PORTO", "", true), mar);
		assertTrue(porto.regra().contains("uma vez por turno"));
		assertTrue(porto.regra().contains("Vender Mercadorias"));

		AjudaContextual.Conteudo enterrar = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.PORTO_ENTERRAR_OURO,
						"ENTERRAR OURO", "", true), mar);
		assertTrue(enterrar.regra().contains("Porto de Origem"));
		assertTrue(enterrar.regra().contains("10 em Ouro"));
		assertTrue(enterrar.regra().contains("segredo"));

		AjudaContextual.Conteudo desabilitado = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.PORTO_VENDER, "VENDER MERCADORIA",
						"Indisponível fora do porto", false), mar);
		assertEquals("Vender mercadoria", desabilitado.topico());
		assertTrue(desabilitado.oQueFazer().contains("Indisponível fora do porto"));

		AjudaContextual.Conteudo rumor = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RUMOR, "RUMOR",
						"Investigar exige atracar em Porto Teste 01", false), mar);
		assertEquals("Rumor", rumor.topico());
		assertTrue(rumor.regra().contains("precondição"));
		assertTrue(rumor.oQueFazer().contains("Investigar exige atracar em Porto Teste 01"));
	}

	@Test
	void focoDeDecisaoUsaRegraDoTipoDeDecisao() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true, "COMBATE_DECLARACAO", "Declare uma ação",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo opcao = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.DECISAO_OPCAO, "ATIRAR", "", true),
				decisao);
		assertEquals("Decisão — ATIRAR", opcao.topico());
		assertTrue(opcao.oQueFazer().contains("ATIRAR"));
		assertTrue(opcao.regra().contains("Combate naval"));
	}

	@Test
	void decisaoDeRerrolarCombateDeTripulacaoExplicaJanelaEImunidade() {
		AjudaContextual.Contexto alvo = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				"COMBATE_TRIPULACAO_GLORIA_1",
				"Rerrolar combate de tripulação: rerrolar dados de Liderança.", false, "", true, true, 2,
				AjudaContextual.EstadoPorto.mar(""), "J1");
		AjudaContextual.Conteudo escolha = AjudaContextual.para(alvo);
		assertTrue(escolha.regra().contains("Rerrolar combate de tripulação"), escolha.regra());
		assertTrue(escolha.regra().contains("oponente"), escolha.regra());
		assertTrue(escolha.regra().contains("Mestre das armas"), escolha.regra());
		assertTrue(escolha.regra().contains("1 dado próprio"), escolha.regra());
		assertTrue(escolha.regra().contains("1 uso por rodada"), escolha.regra());
		assertTrue(escolha.regra().contains("restaurado na rodada seguinte"), escolha.regra());

		AjudaContextual.Contexto dados = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				"COMBATE_TRIPULACAO_GLORIA_DADOS_PROPRIO_2",
				"Rerrolar combate de tripulação: selecione os dados.", false, "", true, true, 2,
				AjudaContextual.EstadoPorto.mar(""), "J1");
		assertTrue(AjudaContextual.para(dados).regra().contains("selecione os dados"),
				AjudaContextual.para(dados).regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Rerrolar combate de tripulação"), combate.regra());
		assertTrue(combate.regra().contains("Mestre das armas"), combate.regra());
		assertTrue(combate.regra().contains("não pode ser forçado a repetir Liderança"), combate.regra());
		assertTrue(combate.regra().contains("1 dado próprio"), combate.regra());
		assertTrue(combate.regra().contains("1 uso por rodada"), combate.regra());
		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(AjudaContextual.Tela.ATAQUE_MERCANTE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Rerrolar combate de tripulação"), mercante.regra());
		assertTrue(mercante.regra().contains("impacto de tripulação"), mercante.regra());
	}

	@Test
	void ajudaDeCombateAtaqueEDecisaoExplicaVitimaDeInfluencia() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Vítima de influência"), combate.regra());
		assertTrue(combate.regra().contains("navio naval NPC"), combate.regra());
		assertTrue(combate.regra().contains("+1 nível de recompensa"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Vítima de influência"), mercante.regra());
		assertTrue(mercante.regra().contains("ataque mercante"), mercante.regra());
		assertTrue(mercante.regra().contains("+1 nível de recompensa"), mercante.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_VITIMA + "1",
				"Vítima de influência: J1 venceu um navio naval NPC; atribuir +1 nível de recompensa da nação "
						+ "ESPANHA a J1 (nível 1 → 2)?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Vítima de influência"), conteudo.regra());
		assertTrue(conteudo.regra().contains("navio naval NPC"), conteudo.regra());
		assertTrue(conteudo.regra().contains("ataque mercante"), conteudo.regra());
		assertTrue(conteudo.regra().contains("nação da embarcação"), conteudo.regra());
		assertTrue(conteudo.regra().contains("confirme a atribuição"), conteudo.regra());
		assertTrue(conteudo.regra().contains("limite de 5"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar mantém a carta") || conteudo.regra().contains("recuse"),
				conteudo.regra());
	}

	@Test
	void ajudaExplicaGrandeEscapadaNoRastreioENoAtaqueMercante() {
		AjudaContextual.Conteudo tabuleiro = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(tabuleiro.regra().contains("Grande escapada"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("fugir antes do combate"), tabuleiro.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Grande escapada"), mercante.regra());
		assertTrue(mercante.regra().contains("descarta todas as cartas compradas"), mercante.regra());
		assertTrue(mercante.regra().contains("encerra o ataque"), mercante.regra());

		AjudaContextual.Contexto decisaoAtaque = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MERCANTE_FUGA_GLORIA + "1",
				"Grande escapada: descartar as cartas compradas e encerrar o ataque?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo ataque = AjudaContextual.para(decisaoAtaque);
		assertTrue(ataque.regra().contains("Grande escapada"), ataque.regra());
		assertTrue(ataque.regra().contains("cartas compradas"), ataque.regra());
		assertTrue(ataque.regra().contains("encerra o ataque"), ataque.regra());
		assertTrue(ataque.regra().contains("efeitos já disparados"), ataque.regra());
		assertTrue(ataque.regra().contains("Recusar mantém a carta"), ataque.regra());

		AjudaContextual.Contexto decisaoEncontro = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_FUGA_ENCONTRO + "1",
				"Grande escapada: você foi encontrado por Rastrear. Fugir antes do combate?",
				false, "", true, true, 2, AjudaContextual.EstadoPorto.mar("Z01"), "J2");
		AjudaContextual.Conteudo encontro = AjudaContextual.para(decisaoEncontro);
		assertTrue(encontro.regra().contains("Grande escapada"), encontro.regra());
		assertTrue(encontro.regra().contains("Rastrear"), encontro.regra());
		assertTrue(encontro.regra().contains("fugir antes do combate"), encontro.regra());
		assertTrue(encontro.regra().contains("rastreador perde o encontro"), encontro.regra());
		assertTrue(encontro.regra().contains("permanecendo na zona"), encontro.regra());
		assertTrue(encontro.regra().contains("não gera recompensa"), encontro.regra());
		assertTrue(encontro.regra().contains("Recusar mantém a carta"), encontro.regra());
	}

	@Test
	void ajudaExplicaSubornoNoMarNoMarRastreioEDecisao() {
		AjudaContextual.Conteudo tabuleiro = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(tabuleiro.regra().contains("Suborno no mar"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("5 ouros"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("NPC hostil"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("permanecendo na zona"), tabuleiro.regra());

		AjudaContextual.Conteudo rastrear = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR, "RASTREAR", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(rastrear.regra().contains("Suborno no mar"), rastrear.regra());
		assertTrue(rastrear.regra().contains("5 ouros"), rastrear.regra());
		assertTrue(rastrear.regra().contains("não é NPC"), rastrear.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_SUBORNO + "1",
				"Suborno no mar: pagar 5 ouros para evitar a batalha contra o NPC hostil NPC-PI?",
				false, "", true, true, 2, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Suborno no mar"), conteudo.regra());
		assertTrue(conteudo.regra().contains("5 ouros"), conteudo.regra());
		assertTrue(conteudo.regra().contains("NPC hostil"), conteudo.regra());
		assertTrue(conteudo.regra().contains("recompensa"), conteudo.regra());
		assertTrue(conteudo.regra().contains("glória extra"), conteudo.regra());
		assertTrue(conteudo.regra().contains("permanece na zona"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar mantém a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("indisponível"), conteudo.regra());
	}

	@Test
	void ajudaExplicaEleFoiPorAliNoMarRastreioEDecisao() {
		AjudaContextual.Conteudo tabuleiro = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(tabuleiro.regra().contains("Ele foi por ali"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("zona marítima adjacente"), tabuleiro.regra());
		assertTrue(tabuleiro.regra().contains("evitar a batalha"), tabuleiro.regra());

		AjudaContextual.Conteudo rastrear = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RASTREAR, "RASTREAR", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(rastrear.regra().contains("Ele foi por ali"), rastrear.regra());
		assertTrue(rastrear.regra().contains("zona marítima adjacente"), rastrear.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI + "1",
				"Ele foi por ali: ao encontrar o NPC Capitão Pirata (NPC-PI) na zona Nassau.",
				false, "", true, true, 2, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Ele foi por ali"), conteudo.regra());
		assertTrue(conteudo.regra().contains("NPC encontrado"), conteudo.regra());
		assertTrue(conteudo.regra().contains("zonas adjacentes"), conteudo.regra());
		assertTrue(conteudo.regra().contains("EVITAR"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar mantém a carta"), conteudo.regra());
	}

	@Test
	void ajudaExplicaSobreviventeNaDecisaoETelasDeResultado() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Sobrevivente"), combate.regra());
		assertTrue(combate.regra().contains("escuna ou caravela"), combate.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Sobrevivente"), mercante.regra());
		assertTrue(mercante.regra().contains("porto de origem"), mercante.regra());

		AjudaContextual.Conteudo resumo = AjudaContextual.para(contexto(AjudaContextual.Tela.RESUMO_TURNO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(resumo.regra().contains("Sobrevivente"), resumo.regra());
		assertTrue(resumo.regra().contains("porto de origem"), resumo.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_RETORNO_SOBREVIVENTE + "1",
				"Sobrevivente: escolha a embarcação para retornar no porto de origem (Havana)",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Sobrevivente"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Escuna ou Caravela"), conteudo.regra());
		assertTrue(conteudo.regra().contains("ouro, cargas, modificações"), conteudo.regra());
		assertTrue(conteudo.regra().contains("cartas de glória, rumores, missão e recompensas"),
				conteudo.regra());
	}

	@Test
	void ajudaExplicaNavioComUmaHistoriaNaDecisaoETelasDeResultado() {
		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(combate.regra().contains("Navio com uma história"), combate.regra());
		assertTrue(combate.regra().contains("tripulação recuperada"), combate.regra());

		AjudaContextual.Conteudo resumo = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RESUMO_TURNO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(resumo.regra().contains("Navio com uma história"), resumo.regra());
		assertTrue(resumo.regra().contains("zona do combate"), resumo.regra());

		AjudaContextual.Contexto saque = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, false, "", "", true, "", true, true, 3,
				AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		assertTrue(AjudaContextual.para(saque).regra().contains("Navio com uma história"));

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_NAVIO_HISTORIA + "1",
				"Navio com uma história: você perdeu o combate de tripulação",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Navio com uma história"), conteudo.regra());
		assertTrue(conteudo.regra().contains("mesma zona do combate"), conteudo.regra());
		assertTrue(conteudo.regra().contains("descarta a carta"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Recusar"), conteudo.regra());
	}

	@Test
	void ajudaExplicaTraidoNaDecisaoENoPorto() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + "1",
				"Traído: o teste de Liderança de J1 falhou; pagar 5 ouros ou escapar?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.atracado("Z01", "P01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Traído"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Liderança"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Pagar 5 ouros"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Escapar pelo restante do turno"), conteudo.regra());
		assertTrue(conteudo.regra().contains("ações restantes"), conteudo.regra());
		assertTrue(conteudo.regra().contains("indisponível"), conteudo.regra());

		AjudaContextual.Conteudo porto = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(porto.regra().contains("Traído"), porto.regra());
		assertTrue(porto.regra().contains("Liderança"), porto.regra());
		assertTrue(porto.regra().contains("5 ouros"), porto.regra());
	}

	@Test
	void ajudaExplicaContrabandoNaVendaNaDecisaoENoPorto() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_CONTRABANDO_VENDA + "1",
				"Contrabando: você vendeu 2 carga(s) em Havana. Usar a carta descarta-a e testa Influência.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.atracado("Z01", "P01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Contrabando"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Influência"), conteudo.regra());
		assertTrue(conteudo.regra().contains("2 ouros por carga vendida"), conteudo.regra());
		assertTrue(conteudo.regra().contains("perde o ouro ganho na venda de uma das cartas vendidas"),
				conteudo.regra());

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(AjudaContextual.Tela.VENDA,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(venda.regra().contains("Contrabando"), venda.regra());
		assertTrue(venda.regra().contains("Influência"), venda.regra());
		assertTrue(venda.regra().contains("perde o ouro ganho na venda de uma das cartas vendidas"),
				venda.regra());

		AjudaContextual.Conteudo porto = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(porto.regra().contains("Contrabando"), porto.regra());
		assertTrue(porto.regra().contains("Influência"), porto.regra());
	}

	@Test
	void ajudaExplicaBrindemRapazesNaDecisaoENoPorto() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO + "2",
				"Brindem rapazes: J1 acabou de escolher uma ação de porto em Havana; usar a carta o escolhe como alvo.",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.atracado("Z01", "P01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Brindem rapazes"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Liderança"), conteudo.regra());
		assertTrue(conteudo.regra().contains("tripulação do alvo vai a zero"), conteudo.regra());
		assertTrue(conteudo.regra().contains("carta de glória aleatória"), conteudo.regra());
		assertFalse(conteudo.regra().contains("Traído"), conteudo.regra());

		AjudaContextual.Conteudo porto = AjudaContextual.para(contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(porto.regra().contains("Brindem rapazes"), porto.regra());
		assertTrue(porto.regra().contains("Liderança"), porto.regra());
		assertTrue(porto.regra().contains("carta de glória aleatória"), porto.regra());
	}

	@Test
	void ajudaExplicaMotimNaDecisaoNaVendaENoAtaqueMercante() {
		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_MOTIM + "1",
				"Motim: você recebeu 12 ouros de ouro base por venda; pagar 5 ou testar Liderança?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.atracado("Z01", "P01"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Motim"), conteudo.regra());
		assertTrue(conteudo.regra().contains("12 ouros de ouro base"), conteudo.regra());
		assertTrue(conteudo.regra().contains("pagar 5"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Liderança"), conteudo.regra());
		assertTrue(conteudo.regra().contains("10 ouros"), conteudo.regra());
		assertTrue(conteudo.regra().contains("capitão morre"), conteudo.regra());

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(AjudaContextual.Tela.VENDA,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z01", "P01")));
		assertTrue(venda.regra().contains("Motim"), venda.regra());
		assertTrue(venda.regra().contains("12 ouros de ouro base"), venda.regra());
		assertTrue(venda.regra().contains("pagar 5"), venda.regra());
		assertTrue(venda.regra().contains("Liderança"), venda.regra());

		AjudaContextual.Conteudo mercante = AjudaContextual.para(contexto(
				AjudaContextual.Tela.ATAQUE_MERCANTE, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.mar("Z01")));
		assertTrue(mercante.regra().contains("Motim"), mercante.regra());
		assertTrue(mercante.regra().contains("ataque mercante"), mercante.regra());
		assertTrue(mercante.regra().contains("pagar 5"), mercante.regra());
		assertTrue(mercante.regra().contains("Liderança"), mercante.regra());
	}

	@Test
	void ajudaExplicaContrabandoDeArmasNaMissaoENaCompra() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z14", "P14")));
		assertTrue(relatorio.regra().contains("Contrabando de armas"), relatorio.regra());
		assertTrue(relatorio.regra().contains("ocupam toda a capacidade"), relatorio.regra());
		assertTrue(relatorio.regra().contains("5 ouros por espaço de carga"), relatorio.regra());
		assertTrue(relatorio.regra().contains("recompensa espanhola"), relatorio.regra());
		assertTrue(relatorio.regra().contains("volta ao mar"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z14", "P14")));
		assertTrue(menu.regra().contains("Contrabando de armas"), menu.regra());
		assertTrue(menu.regra().contains("não permitem carregar outras mercadorias"), menu.regra());

		AjudaContextual.Conteudo compra = AjudaContextual.para(contexto(
				AjudaContextual.Tela.COMPRA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z14", "P14")));
		assertTrue(compra.regra().contains("Contrabando de armas"), compra.regra());
		assertTrue(compra.regra().contains("não é possível comprar outras mercadorias"), compra.regra());
	}

	@Test
	void ajudaDeMissaoExplicaCargaPreciosa() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z02", "P01")));
		assertTrue(relatorio.regra().contains("Carga preciosa"), relatorio.regra());
		assertTrue(relatorio.regra().contains("15 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("não é reembolsado"), relatorio.regra());
		assertTrue(relatorio.regra().contains("1 espaço"), relatorio.regra());
		assertTrue(relatorio.regra().contains("perdem-se como carga comum"), relatorio.regra());
		assertTrue(relatorio.regra().contains("35 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("25 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("recompensa inglesa"), relatorio.regra());
		assertFalse(relatorio.regra().contains("CARGA_PRECIOSA"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z02", "P01")));
		assertTrue(menu.regra().contains("Carga preciosa"), menu.regra());
		assertTrue(menu.regra().contains("joias"), menu.regra());
		assertTrue(menu.regra().contains("perdem-se como carga comum"), menu.regra());

		AjudaContextual.Conteudo compra = AjudaContextual.para(contexto(
				AjudaContextual.Tela.COMPRA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z02", "P01")));
		assertTrue(compra.regra().contains("Carga preciosa"), compra.regra());
		assertTrue(compra.regra().contains("1 espaço"), compra.regra());

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(
				AjudaContextual.Tela.VENDA, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z02", "P01")));
		assertTrue(venda.regra().contains("Carga preciosa"), venda.regra());
		assertTrue(venda.regra().contains("não podem ser vendidas"), venda.regra());
	}

	@Test
	void ajudaDeMissaoEDecisaoExplicaTransporteDePrisioneiro() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z09", "P09")));
		assertTrue(relatorio.regra().contains("Transporte de prisioneiro"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Prisioneiro libertado"), relatorio.regra());
		assertTrue(relatorio.regra().contains("INGLATERRA"), relatorio.regra());
		assertTrue(relatorio.regra().contains("1 impacto na tripulação"), relatorio.regra());
		assertFalse(relatorio.regra().contains("TRANSPORTE_DE_PRISIONEIRO"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z09", "P09")));
		assertTrue(menu.regra().contains("Transporte de prisioneiro"), menu.regra());
		assertTrue(menu.regra().contains("Nassau"), menu.regra());
		assertTrue(menu.regra().contains("Prisioneiro libertado"), menu.regra());

		AjudaContextual.Conteudo mover = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MOVER, "MOVER", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z09", "P09")));
		assertTrue(mover.regra().contains("Transporte de prisioneiro"), mover.regra());
		assertTrue(mover.regra().contains("Port Royal"), mover.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_SAIDA_PORTO + "1",
				"Transporte de prisioneiro: Libertar o prisioneiro e contratá-lo como especialista?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.mar("Z09"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Transporte de prisioneiro"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Prisioneiro libertado"), conteudo.regra());
		assertTrue(conteudo.regra().contains("INGLATERRA"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Nassau"), conteudo.regra());
		assertFalse(conteudo.regra().contains("TRANSPORTE_DE_PRISIONEIRO"), conteudo.regra());

		AjudaContextual.Conteudo combate = AjudaContextual.para(contexto(AjudaContextual.Tela.COMBATE,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z09")));
		assertTrue(combate.regra().contains("Prisioneiro libertado"), combate.regra());
		assertTrue(combate.regra().contains("tripulação"), combate.regra());
	}

	@Test
	void ajudaDeMissaoVendaEDecisaoExplicaContratadorDeNavio() {
		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z03", "P03")));
		assertTrue(relatorio.regra().contains("Contratador de navio"), relatorio.regra());
		assertTrue(relatorio.regra().contains("+3 ouros"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Old Providence"), relatorio.regra());
		assertTrue(relatorio.regra().contains("não é elegível"), relatorio.regra());
		assertTrue(relatorio.regra().contains("concluir"), relatorio.regra());
		assertTrue(relatorio.regra().contains("continuar vendendo"), relatorio.regra());
		assertFalse(relatorio.regra().contains("CONTRATADOR_DE_NAVIO"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z03", "P03")));
		assertTrue(menu.regra().contains("Contratador de navio"), menu.regra());
		assertTrue(menu.regra().contains("Old Providence"), menu.regra());
		assertTrue(menu.regra().contains("não é elegível"), menu.regra());

		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(AjudaContextual.Tela.VENDA,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z03", "P03")));
		assertTrue(venda.regra().contains("Contratador de navio"), venda.regra());
		assertTrue(venda.regra().contains("Madeira comprada em Old Providence não é elegível"), venda.regra());

		AjudaContextual.Contexto decisao = new AjudaContextual.Contexto(false, false, false,
				AjudaContextual.Tela.TABULEIRO, null, true,
				com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_CONCLUIR_VENDA + "1",
				"Contratador de navio: concluir a missão agora ou continuar vendendo?",
				false, "", true, true, 3, AjudaContextual.EstadoPorto.atracado("Z03", "P03"), "J1");
		AjudaContextual.Conteudo conteudo = AjudaContextual.para(decisao);
		assertTrue(conteudo.regra().contains("Contratador de navio"), conteudo.regra());
		assertTrue(conteudo.regra().contains("concluir a missão"), conteudo.regra());
		assertTrue(conteudo.regra().contains("continuar vendendo"), conteudo.regra());
		assertTrue(conteudo.regra().contains("Old Providence"), conteudo.regra());
		assertFalse(conteudo.regra().contains("CONTRATADOR_DE_NAVIO"), conteudo.regra());
	}

	@Test
	void ajudaDeMissaoVendaExplicaOPerito() {
		AjudaContextual.Conteudo venda = AjudaContextual.para(contexto(AjudaContextual.Tela.VENDA,
				AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z06", "P06")));
		assertTrue(venda.regra().contains("O perito"), venda.regra());
		assertTrue(venda.regra().contains("Basse-Terre"), venda.regra());
		assertTrue(venda.regra().contains("Curaçao"), venda.regra());
		assertTrue(venda.regra().contains("9 ouros"), venda.regra());
		assertTrue(venda.regra().contains("preço normal"), venda.regra());
		assertTrue(venda.regra().contains("conclui automaticamente"), venda.regra());

		AjudaContextual.Conteudo relatorio = AjudaContextual.para(contexto(
				AjudaContextual.Tela.RELATORIO_MISSAO, AjudaContextual.EstadoPreparacao.nenhuma(),
				AjudaContextual.EstadoPorto.atracado("Z06", "P06")));
		assertTrue(relatorio.regra().contains("O perito"), relatorio.regra());
		assertTrue(relatorio.regra().contains("Curaçao"), relatorio.regra());
		assertTrue(relatorio.regra().contains("9 ouros"), relatorio.regra());

		AjudaContextual.Conteudo menu = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MISSAO, "MISSÃO", "", true),
				contexto(AjudaContextual.Tela.TABULEIRO, AjudaContextual.EstadoPreparacao.nenhuma(),
						AjudaContextual.EstadoPorto.atracado("Z06", "P06")));
		assertTrue(menu.regra().contains("O perito"), menu.regra());
		assertTrue(menu.regra().contains("Basse-Terre"), menu.regra());
	}
	@Test
	void declararVitoriaFicaNoMenuFlutuanteComBotaoLegadoAlternativoECondicoes() {
		AjudaContextual.Contexto ctx = contexto(AjudaContextual.Tela.TABULEIRO,
				AjudaContextual.EstadoPreparacao.nenhuma(), AjudaContextual.EstadoPorto.mar("Z01"));
		AjudaContextual.Conteudo noMar = AjudaContextual.para(ctx);
		assertTrue(noMar.oQueFazer().contains("Declarar vitória"),
				"menu do mar deve citar Declarar vitória");
		assertTrue(noMar.oQueFazer().contains("aba Turno")
				&& noMar.oQueFazer().contains("alternativa"));
		assertTrue(noMar.regra().contains("menu flutuante do navio"));
		assertTrue(noMar.regra().contains("ação livre"));
		assertTrue(noMar.regra().contains("glória pública + pontos secretos >= meta"));
		assertTrue(noMar.regra().contains("fim da rodada"));

		AjudaContextual.Conteudo foco = AjudaContextual.paraFocoMenu(
				new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.DECLARAR_VITORIA,
						"Declarar vitória", "", true),
				ctx);
		assertEquals("Declarar vitória", foco.topico());
		assertTrue(foco.oQueFazer().contains("ação livre"));
		assertTrue(foco.regra().contains("menu flutuante do próprio navio"));
		assertTrue(foco.regra().contains("botão Declarar vitória da aba Turno"));
		assertTrue(foco.regra().contains("glória pública + pontos secretos >= meta"));
		assertTrue(foco.regra().contains("fim da rodada"));
	}

}
