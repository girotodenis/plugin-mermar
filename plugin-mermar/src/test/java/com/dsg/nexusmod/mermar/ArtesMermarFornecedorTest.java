package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

class ArtesMermarFornecedorTest {

	private static final class ClassLoaderSemRecursos extends ClassLoader {

		ClassLoaderSemRecursos() {
			super(null);
		}

		@Override
		public InputStream getResourceAsStream(String name) {
			return null;
		}
	}

	@Test
	void devolveVazioQuandoRecursoIsometricoNaoExiste() {
		ArtesMermarFornecedor fornecedor = new ArtesMermarFornecedor(new ClassLoaderSemRecursos());

		assertTrue(fornecedor.imagem(FornecedorArtes.CHAVE_MAPA_BASE).isEmpty());
		assertTrue(fornecedor.imagem("inexistente").isEmpty());
		assertTrue(fornecedor.imagem(null).isEmpty());
		assertTrue(fornecedor.porto("P01", Nacao.ESPANHA).isEmpty());
		assertTrue(fornecedor.porto("P01", null).isEmpty());
		assertTrue(fornecedor.porto("P01", Nacao.DESCONHECIDA).isEmpty());
		assertTrue(fornecedor.porto("", Nacao.ESPANHA).isEmpty());
		assertTrue(fornecedor.embarcacaoNpc(TipoNavio.ESCUNA, 0, Nacao.ESPANHA, true).isEmpty());
		assertTrue(fornecedor.embarcacaoNpc(TipoNavio.FRAGATA, 3, Nacao.FRANCA, false).isEmpty());
		assertTrue(fornecedor.mercador(Nacao.ESPANHA).isEmpty());
		assertTrue(fornecedor.mercador(null).isEmpty());
		assertTrue(fornecedor.mercador(Nacao.DESCONHECIDA).isEmpty());
		assertTrue(fornecedor.naufragio().isEmpty());
		assertTrue(fornecedor.caixasCarga().isEmpty());
	}

	@Test
	void carregaPortosESpritesIsometricosDosRecursos() {
		ArtesMermarFornecedor fornecedor = new ArtesMermarFornecedor();

		var mapaBase = fornecedor.imagem(FornecedorArtes.CHAVE_MAPA_BASE).orElseThrow();
		assertEquals(2560, mapaBase.getWidth(null));
		assertEquals(1440, mapaBase.getHeight(null));

		for (Nacao nacao : new Nacao[] { Nacao.INGLATERRA, Nacao.ESPANHA, Nacao.FRANCA, Nacao.HOLANDA }) {
			var porto = fornecedor.porto("P01", nacao).orElseThrow();
			assertEquals(512, porto.getWidth(null));
			assertEquals(384, porto.getHeight(null));
		}
		var jogador = fornecedor.embarcacaoJogador(TipoNavio.ESCUNA, 1).orElseThrow();
		assertSame(jogador, fornecedor.embarcacaoJogador(TipoNavio.ESCUNA, 1).orElseThrow(),
				"cache seguro deve reutilizar a imagem sem nova leitura");
		assertTrue(fornecedor.embarcacaoJogador(TipoNavio.GALEAO, 5).isPresent());
		var npc = fornecedor.embarcacaoNpc(TipoNavio.ESCUNA, 1, Nacao.ESPANHA, true).orElseThrow();
		assertSame(npc, fornecedor.embarcacaoNpc(TipoNavio.ESCUNA, 1, Nacao.ESPANHA, true).orElseThrow());
		assertTrue(fornecedor.embarcacaoNpc(TipoNavio.FRAGATA, 3, Nacao.FRANCA, false).isPresent());
	}

	@Test
	void carregaArtesReaisDeMercantesENaufragioECaixas() {
		ArtesMermarFornecedor fornecedor = new ArtesMermarFornecedor();

		for (Nacao nacao : new Nacao[] { Nacao.INGLATERRA, Nacao.ESPANHA, Nacao.FRANCA, Nacao.HOLANDA }) {
			var imagem = fornecedor.mercador(nacao).orElseThrow();
			assertEquals(256, imagem.getWidth(null), "mercador " + nacao);
			assertEquals(256, imagem.getHeight(null), "mercador " + nacao);
			assertSame(imagem, fornecedor.mercador(nacao).orElseThrow(),
					"cache deve reutilizar a arte do mercador " + nacao);
		}
		assertTrue(fornecedor.mercador(Nacao.DESCONHECIDA).isEmpty());
		assertTrue(fornecedor.mercador(null).isEmpty());

		var naufragio = fornecedor.naufragio().orElseThrow();
		assertEquals(256, naufragio.getWidth(null));
		assertEquals(256, naufragio.getHeight(null));
		assertSame(naufragio, fornecedor.naufragio().orElseThrow());

		var caixas = fornecedor.caixasCarga().orElseThrow();
		assertEquals(224, caixas.getWidth(null));
		assertEquals(224, caixas.getHeight(null));
		assertSame(caixas, fornecedor.caixasCarga().orElseThrow());
	}

	@Test
	void embarcacaoJogadorUsaSpritesClassicosExistentesComoFallback() {
		ArtesMermarFornecedor fornecedor = new ArtesMermarFornecedor(new ClassLoaderSemRecursos());

		assertTrue(fornecedor.embarcacaoJogador(TipoNavio.ESCUNA, 0).isPresent());
		assertFalse(fornecedor.embarcacaoJogador(TipoNavio.DESCONHECIDO, 0).isPresent());
		assertThrows(NullPointerException.class, () -> fornecedor.embarcacaoJogador(null, 0));
	}
}
