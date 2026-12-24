package com.dsg.nexusmod.mermar;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.ui.FooterActionDefinition;
import com.dsg.nexusmod.ui.FooterActionProvider;

/**
 * Ações de rodapé para abrir/alternar os painéis laterais do plugin, no mesmo
 * padrão do botão das configurações globais.
 */
@Extension
public class MermarRodapeProvider implements FooterActionProvider {

	@Override
	public List<FooterActionDefinition> footerActions() {
		return List.of(
				FooterActionDefinition.builder()
						.id("mermar.rodape.acoes")
						.tooltip("Ações da partida")
						.iconDescription("app:MENU")
						.order(10)
						.onAction(host -> host.toggleSidePanel(MermarPaineis.ACOES))
						.build());
	}
}
