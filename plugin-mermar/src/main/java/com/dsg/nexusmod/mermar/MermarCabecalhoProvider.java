package com.dsg.nexusmod.mermar;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.HeaderContributionDefinition;
import com.dsg.nexusmod.ui.HeaderContributionProvider;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Contribui o indicador de vez/ações do Mermar no lado direito do cabeçalho.
 */
@Extension
public class MermarCabecalhoProvider implements HeaderContributionProvider {

	@Inject
	private PluginServices services;

	@Override
	public List<HeaderContributionDefinition> headerContributions() {
		return List.of(HeaderContributionDefinition.builder()
				.id("mermar.cabecalho.turno")
				.title("Vez e ações do jogador")
				.order(10)
				.factory(() -> new MermarCabecalhoPanel(estadoAtual()))
				.disposer(obj -> {
					if (obj instanceof MermarCabecalhoPanel painel) {
						painel.dispor();
					}
				})
				.build());
	}

	private MermarEstadoJogo estadoAtual() {
		PluginServices atuais = services;
		return atuais == null ? new MermarEstadoJogo(CatalogoXml.carregar()) : MermarEstadoJogo.obter(atuais);
	}
}
