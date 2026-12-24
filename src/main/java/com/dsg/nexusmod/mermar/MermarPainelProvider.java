package com.dsg.nexusmod.mermar;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.SidePanelDefinition;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.nexusmod.ui.SidePanelProvider;

/**
 * Contribui o painel lateral fixo (DOCKED, com split) da partida, com as abas
 * Jogador, Partida e Demanda.
 */
@Extension
public class MermarPainelProvider implements SidePanelProvider {

	@Inject
	private PluginServices services;

	@Override
	public List<SidePanelDefinition> sidePanels() {
		return List.of(
				SidePanelDefinition.builder()
						.id(MermarPaineis.ACOES)
						.title("Ações da partida")
						.iconDescription("app:MENU")
						.mode(SidePanelMode.DOCKED)
						.preferredWidth(420)
						.minWidth(320)
						.maxWidth(0)
						.collapsible(true)
						.startCollapsed(false)
						.order(10)
						.factory(() -> new MermarAcoesController(estado()))
						.build());
	}

	private MermarEstadoJogo estado() {
		PluginServices atuais = services;
		return atuais == null ? new MermarEstadoJogo(Catalogo.carregar()) : MermarEstadoJogo.obter(atuais);
	}
}
