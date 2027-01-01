package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;

/**
 * Dependências do tabuleiro que forçam o clássico nos testes de tela: o
 * carregamento isométrico falha de imediato (sem I/O de imagens) e a fábrica
 * mantém o tabuleiro clássico, como no fallback de produção.
 */
final class TabuleiroClassicoTeste {

	private TabuleiroClassicoTeste() {
	}

	static FabricaTabuleiroJogo.Dependencias dependencias() {
		return new FabricaTabuleiroJogo.Dependencias() {
			@Override
			public LayoutIsometrico carregarLayout(Catalogo catalogo) {
				throw new IllegalStateException("testes de tela usam o tabuleiro clássico");
			}

			@Override
			public FornecedorArtes criarFornecedorArtes() {
				throw new IllegalStateException("testes de tela usam o tabuleiro clássico");
			}

			@Override
			public TabuleiroIsometricoPanel criarPainel(LayoutIsometrico layout, MapaCatalogo mapa,
					FornecedorArtes artes) {
				throw new IllegalStateException("testes de tela usam o tabuleiro clássico");
			}

			@Override
			public SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel,
					Catalogo catalogo) {
				throw new IllegalStateException("testes de tela usam o tabuleiro clássico");
			}
		};
	}
}
