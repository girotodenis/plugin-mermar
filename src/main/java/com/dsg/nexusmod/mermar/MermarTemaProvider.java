package com.dsg.nexusmod.mermar;

import org.pf4j.Extension;

import com.dsg.nexusmod.ui.ThemeContributor;

/**
 * Contribui o tema {@value #ID} para o NexusMod, com a paleta de madeira, ouro
 * e pergaminho das telas do Mermar (estaleiro).
 */
@Extension
public class MermarTemaProvider implements ThemeContributor {

	static final String ID = "mermar-estaleiro";
	static final String NOME = MermarLookAndFeel.NAME;

	@Override
	public String id() {
		return ID;
	}

	@Override
	public String name() {
		return NOME;
	}

	@Override
	public String lookAndFeelClassName() {
		return MermarLookAndFeel.class.getName();
	}
}
