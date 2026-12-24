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
	public static final String CHAVE_MODO_TESTE = "rede.modoTeste";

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
				SettingsField.bool(CHAVE_MODO_TESTE,
						"Adicionar automaticamente um Jogador 2 que sempre passa a vez ao criar uma sala em rede local",
						false));
	}
}
