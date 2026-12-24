package com.dsg.nexusmod.mermar;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsField;

/**
 * Seção de configurações globais do plugin Mermar. A chave de capitães em lote
 * é lida pelo anfitrião ao hospedar a sala; o padrão mantém o sorteio direto.
 */
@Extension
public final class MermarSettingsContributor implements SettingsContributor {

	public static final String ID = "mermar";
	public static final String CHAVE_MODO_CAPITAES = "preparacao.capitaesPorLote";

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
				"Distribuir capitães em lotes e permitir que cada jogador escolha o seu "
						+ "(tela de seleção de capitão e embarcação)",
				false));
	}
}
