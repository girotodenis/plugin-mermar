package com.dsg.nexusmod.mermar;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsField;

/**
 * Seção de configurações globais do plugin Mermar. As opções de preparação e
 * hospedagem são lidas pelo anfitrião ao hospedar a sala.
 */
@Extension
public final class MermarSettingsContributor implements SettingsContributor {

	public static final String ID = "mermar";
	public static final String CHAVE_MODO_CAPITAES = "preparacao.capitaesPorLote";
	public static final String CHAVE_CARD_DRAFTING = "preparacao.cardDrafting";
	public static final String CHAVE_QUANTIDADE_JOGADORES_TESTE = "rede.quantidadeJogadoresTeste";
	public static final String CHAVE_META_GLORIA = "partida.metaGloria";
	public static final String CHAVE_REBARALHAR_EVENTOS = "partida.rebaralharEventos";
	public static final String CHAVE_ROLAGEM_DADOS_ANIMACAO = "dados.rolagemAnimacao";
	public static final String CHAVE_TABULEIRO_ISOMETRICO = "visualizacao.tabuleiroIsometrico";
	public static final String CHAVE_BARRA_ACOES_JOGADOR = "visualizacao.barraAcoesJogador";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public String title() {
		return "Mermar";
	}

	@Override
	public List<SettingsField> fields() {
		return List.of(SettingsField.bool(CHAVE_MODO_CAPITAES,
				"Seleção manual de capitães",
				true),
				SettingsField.bool(CHAVE_CARD_DRAFTING,
						"Card Drafting / Pick and Pass",
						false),
				SettingsField.text(CHAVE_QUANTIDADE_JOGADORES_TESTE,
						"Quantidade de jogadores automáticos para teste (0 a 4; 0 desativa)", "0"),
				SettingsField.text(CHAVE_META_GLORIA,
						"Quantidade de glórias para finalizar o jogo", "10"),
				SettingsField.bool(CHAVE_REBARALHAR_EVENTOS,
						"Rebaralhar eventos", false),
				SettingsField.bool(CHAVE_ROLAGEM_DADOS_ANIMACAO,
						"Rolar Dados Animação", true),
				SettingsField.bool(CHAVE_TABULEIRO_ISOMETRICO,
						"Tabuleiro isométrico", false),
				SettingsField.bool(CHAVE_BARRA_ACOES_JOGADOR,
						"Barra de ações do jogador", true));
	}
}
