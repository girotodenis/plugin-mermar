package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;

import javax.swing.LookAndFeel;
import javax.swing.UIDefaults;

import org.junit.jupiter.api.Test;

class MermarTemaProviderTest {

	private static Color cor(UIDefaults defaults, String chave) {
		Color cor = defaults.getColor(chave);
		assertNotNull(cor, "cor ausente nos defaults do tema: " + chave);
		return new Color(cor.getRed(), cor.getGreen(), cor.getBlue());
	}

	@Test
	void expoeTemaDoEstaleiroComoContribuicaoDeTema() {
		MermarTemaProvider provider = new MermarTemaProvider();

		assertEquals("mermar-estaleiro", provider.id());
		assertEquals("Mermar Estaleiro", provider.name());
		assertEquals(MermarLookAndFeel.class.getName(), provider.lookAndFeelClassName());
	}

	@Test
	void temaCarregaLookAndFeelPorReflexaoComoNoHost() throws Exception {
		MermarTemaProvider provider = new MermarTemaProvider();
		Class<?> tipo = Class.forName(provider.lookAndFeelClassName(), true,
				provider.getClass().getClassLoader());

		assertTrue(LookAndFeel.class.isAssignableFrom(tipo));
		LookAndFeel lookAndFeel = (LookAndFeel) tipo.getDeclaredConstructor().newInstance();
		assertEquals("Mermar Estaleiro", lookAndFeel.getName());
		assertNotNull(lookAndFeel.getDescription());
	}

	@Test
	void coresDoTemaSeguemAPaletaDeMadeiraOuroEPergaminho() throws Exception {
		UIDefaults defaults = new MermarLookAndFeel().getDefaults();

		assertEquals(new Color(0x24150C), cor(defaults, "Panel.background"));
		assertEquals(new Color(0xF4E6C4), cor(defaults, "Label.foreground"));
		assertEquals(new Color(0x3A2416), cor(defaults, "Button.background"));
		assertEquals(new Color(0xE7C15B), cor(defaults, "Component.accentColor"));
		assertEquals(new Color(0xE7C15B), cor(defaults, "TabbedPane.underlineColor"));
		assertEquals(new Color(0xEAD9B0), cor(defaults, "ToolTip.background"));
		assertEquals(new Color(0x3A2412), cor(defaults, "ToolTip.foreground"));
		assertEquals(new Color(0x6B4A22), cor(defaults, "ScrollBar.thumb"));
		assertEquals(new Color(0x2E1C0F), cor(defaults, "List.background"));
	}

	@Test
	void temaContinuaEscuroParaIconesEContraste() throws Exception {
		MermarLookAndFeel lookAndFeel = new MermarLookAndFeel();
		assertTrue(lookAndFeel.isDark());
		assertEquals("Mermar Estaleiro", lookAndFeel.getName());
	}
}
