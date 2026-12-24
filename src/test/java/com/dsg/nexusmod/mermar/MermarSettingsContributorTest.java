package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.ui.SettingsField;

class MermarSettingsContributorTest {

	@Test
	void contribuiSecaoMermarComSelecaoManualLigadaPorPadrao() {
		MermarSettingsContributor contributor = new MermarSettingsContributor();

		assertEquals("mermar", contributor.id());
		assertEquals("Mermar", contributor.title());
		List<SettingsField> fields = contributor.fields();
		assertEquals(2, fields.size());
		SettingsField campo = fields.get(0);
		assertEquals(MermarSettingsContributor.CHAVE_MODO_CAPITAES, campo.key());
		assertEquals("preparacao.capitaesPorLote", campo.key());
		assertEquals(SettingsField.Type.BOOLEAN, campo.type());
		assertEquals("true", campo.defaultValue());

		SettingsField modoTeste = fields.get(1);
		assertEquals(MermarSettingsContributor.CHAVE_MODO_TESTE, modoTeste.key());
		assertEquals(SettingsField.Type.BOOLEAN, modoTeste.type());
		assertEquals("false", modoTeste.defaultValue());
	}

	@Test
	void configuracaoTextualViraModoDeCapitaes() {
		assertEquals(ModoCapitaes.LOTE_ESCOLHA, ModoCapitaes.deConfiguracao("true"));
		assertEquals(ModoCapitaes.LOTE_ESCOLHA, ModoCapitaes.deConfiguracao(" TRUE "));
		assertEquals(ModoCapitaes.SORTEIO_DIRETO, ModoCapitaes.deConfiguracao("false"));
		assertEquals(ModoCapitaes.SORTEIO_DIRETO, ModoCapitaes.deConfiguracao(""));
		assertEquals(ModoCapitaes.SORTEIO_DIRETO, ModoCapitaes.deConfiguracao(null));
	}
}
