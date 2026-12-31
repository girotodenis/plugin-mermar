package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

class FornecedorArtesPlaceholderTest {

	@Test
	void geraPlaceholdersHeadlessPorChaveEmbarcacaoENacao() {
		FornecedorArtes fornecedor = new FornecedorArtesPlaceholder();

		Image mapa = fornecedor.imagem(FornecedorArtes.CHAVE_MAPA_BASE).orElseThrow();
		assertTrue(mapa instanceof BufferedImage);
		assertEquals(2560, mapa.getWidth(null));
		assertEquals(1440, mapa.getHeight(null));

		Image cartao = fornecedor.imagem("zona.Z01").orElseThrow();
		assertEquals(192, cartao.getWidth(null));
		assertEquals(96, cartao.getHeight(null));
		assertTrue(fornecedor.imagem(null).isEmpty());
		assertTrue(fornecedor.imagem("   ").isEmpty());

		for (TipoNavio tipo : TipoNavio.values()) {
			for (int direcao : new int[] { 0, 3, 7, -1, 8 }) {
				Image sprite = fornecedor.embarcacao(tipo, direcao, null).orElseThrow();
				assertTrue(sprite.getWidth(null) >= 96, "sprite de " + tipo);
				assertEquals(sprite.getWidth(null), sprite.getHeight(null));
			}
		}
		assertSame(fornecedor.embarcacao(TipoNavio.ESCUNA, -1, Nacao.ESPANHA).orElseThrow(),
				fornecedor.embarcacao(TipoNavio.ESCUNA, 7, Nacao.ESPANHA).orElseThrow(),
				"direções são normalizadas módulo 8 e cacheadas");
		assertNotNull(fornecedor.embarcacao(TipoNavio.GALEAO, 2, Nacao.FRANCA).orElseThrow());

		for (Nacao nacao : Nacao.values()) {
			Image porto = fornecedor.porto("P01", nacao).orElseThrow();
			assertEquals(160, porto.getWidth(null));
			assertEquals(120, porto.getHeight(null));
		}
		assertNotNull(fornecedor.porto("P02", null).orElseThrow());
		Image jogador = fornecedor.embarcacaoJogador(TipoNavio.ESCUNA, 0).orElseThrow();
		Image npc = fornecedor.embarcacaoNpc(TipoNavio.ESCUNA, 0, Nacao.ESPANHA, false).orElseThrow();
		Image pirata = fornecedor.embarcacaoNpc(TipoNavio.ESCUNA, 0, Nacao.DESCONHECIDA, true).orElseThrow();
		assertTrue(jogador.getWidth(null) >= 96);
		assertTrue(npc.getWidth(null) >= 96);
		assertTrue(pirata.getWidth(null) >= 96);
		assertTrue(FornecedorArtesPlaceholderTest.class.getResource("/mermar/isometrico/mapa-isometrico.json") != null);
		assertTrue(fornecedor.porto(null, Nacao.ESPANHA).isEmpty());
		assertTrue(fornecedor.porto("  ", Nacao.ESPANHA).isEmpty());
		assertThrows(NullPointerException.class, () -> fornecedor.embarcacao(null, 0, Nacao.ESPANHA));

		// Uso em superfície Java2D headless (sem exceção).
		BufferedImage destino = new BufferedImage(200, 120, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = destino.createGraphics();
		try {
			g.drawImage(fornecedor.porto("P01", Nacao.ESPANHA).orElseThrow(), 0, 0, null);
			g.drawImage(fornecedor.embarcacao(TipoNavio.GALEAO, 2, Nacao.FRANCA).orElseThrow(), 0, 0, null);
			g.drawImage(fornecedor.imagem("zona.Z01").orElseThrow(), 0, 0, null);
		} finally {
			g.dispose();
		}
		assertTrue(destino.getWidth() > 0);
	}
}
