package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.ui.HeaderContributionDefinition;

class MermarCabecalhoProviderTest {

	@Test
	void expoeIndicadorDeVezAcoesNoCabecalho() {
		MermarCabecalhoProvider provider = new MermarCabecalhoProvider();
		List<HeaderContributionDefinition> contribuicoes = provider.headerContributions();

		assertEquals(1, contribuicoes.size());
		HeaderContributionDefinition definicao = contribuicoes.get(0);
		assertEquals("mermar.cabecalho.turno", definicao.id());
		Object criado = definicao.factory().get();
		assertInstanceOf(MermarCabecalhoPanel.class, criado);
		definicao.disposer().accept(criado);
	}
}
