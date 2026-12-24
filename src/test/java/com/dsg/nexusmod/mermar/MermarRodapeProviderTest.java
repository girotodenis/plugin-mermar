package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.ui.FooterActionDefinition;

class MermarRodapeProviderTest {

	@Test
	void expoeAcaoDeRodapeParaAlternarPainelDeAcoesSemBotaoDeInformacoes() {
		MermarRodapeProvider provider = new MermarRodapeProvider();
		List<FooterActionDefinition> acoes = provider.footerActions();
		assertEquals(1, acoes.size());

		FooterActionDefinition acoesPartida = acoes.stream()
				.filter(a -> "Ações da partida".equals(a.tooltip())).findFirst().orElseThrow();
		UiHostFake host = new UiHostFake();
		acoesPartida.onAction(host);
		assertTrue(host.alternados.contains(MermarPaineis.ACOES));
	}
}
