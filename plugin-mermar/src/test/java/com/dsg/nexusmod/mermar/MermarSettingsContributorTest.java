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
		assertEquals(8, fields.size());
		SettingsField campo = fields.get(0);
		assertEquals(MermarSettingsContributor.CHAVE_MODO_CAPITAES, campo.key());
		assertEquals("preparacao.capitaesPorLote", campo.key());
		assertEquals(SettingsField.Type.BOOLEAN, campo.type());
		assertEquals("true", campo.defaultValue());

		SettingsField cardDrafting = fields.get(1);
		assertEquals(MermarSettingsContributor.CHAVE_CARD_DRAFTING, cardDrafting.key());
		assertEquals(SettingsField.Type.BOOLEAN, cardDrafting.type());
		assertEquals("false", cardDrafting.defaultValue());

		SettingsField modoTeste = fields.get(2);
		assertEquals(MermarSettingsContributor.CHAVE_QUANTIDADE_JOGADORES_TESTE, modoTeste.key());
		assertEquals(SettingsField.Type.TEXT, modoTeste.type());
		assertEquals("0", modoTeste.defaultValue());

		SettingsField metaGloria = fields.get(3);
		assertEquals(MermarSettingsContributor.CHAVE_META_GLORIA, metaGloria.key());
		assertEquals(SettingsField.Type.TEXT, metaGloria.type());
		assertEquals("10", metaGloria.defaultValue());

		SettingsField rebaralhar = fields.get(4);
		assertEquals(MermarSettingsContributor.CHAVE_REBARALHAR_EVENTOS, rebaralhar.key());
		assertEquals(SettingsField.Type.BOOLEAN, rebaralhar.type());
		assertEquals("false", rebaralhar.defaultValue());

		SettingsField rolagemDados = fields.get(5);
		assertEquals(MermarSettingsContributor.CHAVE_ROLAGEM_DADOS_ANIMACAO, rolagemDados.key());
		assertEquals("Rolar Dados Animação", rolagemDados.label());
		assertEquals(SettingsField.Type.BOOLEAN, rolagemDados.type());
		assertEquals("true", rolagemDados.defaultValue());

		SettingsField tabuleiroIsometrico = fields.get(6);
		assertEquals(MermarSettingsContributor.CHAVE_TABULEIRO_ISOMETRICO, tabuleiroIsometrico.key());
		assertEquals("visualizacao.tabuleiroIsometrico", tabuleiroIsometrico.key());
		assertEquals("Tabuleiro isométrico", tabuleiroIsometrico.label());
		assertEquals(SettingsField.Type.BOOLEAN, tabuleiroIsometrico.type());
		assertEquals("false", tabuleiroIsometrico.defaultValue());

		SettingsField barraAcoes = fields.get(7);
		assertEquals(MermarSettingsContributor.CHAVE_BARRA_ACOES_JOGADOR, barraAcoes.key());
		assertEquals("visualizacao.barraAcoesJogador", barraAcoes.key());
		assertEquals("Barra de ações do jogador", barraAcoes.label());
		assertEquals(SettingsField.Type.BOOLEAN, barraAcoes.type());
		assertEquals("true", barraAcoes.defaultValue(), "barra de ações aparece por padrão");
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
