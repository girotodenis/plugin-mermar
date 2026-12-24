package com.dsg.nexusmod.mermar;

import com.formdev.flatlaf.FlatDarkLaf;

/**
 * Look &amp; Feel do NexusMod no tema do jogo Mermar: madeira escura, ouro e
 * pergaminho do estaleiro. As cores são declaradas em
 * {@code MermarLookAndFeel.properties}, carregado pelo FlatLaf junto das
 * propriedades base do {@link FlatDarkLaf}.
 */
public class MermarLookAndFeel extends FlatDarkLaf {

	public static final String NAME = "Mermar Estaleiro";

	public static boolean setup() {
		return setup(new MermarLookAndFeel());
	}

	public static void installLafInfo() {
		installLafInfo(NAME, MermarLookAndFeel.class);
	}

	@Override
	public String getName() {
		return NAME;
	}

	@Override
	public String getDescription() {
		return "Tema do Mermar: madeira escura, ouro e pergaminho do estaleiro";
	}
}
