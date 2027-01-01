package com.dsg.nexusmod.mermar;

import java.awt.Image;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.JComponent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;

/**
 * Fábrica da surface do tabuleiro da tela de jogo. O tabuleiro isométrico é o
 * padrão e só é construído quando todas as etapas (layout validado, fornecedor
 * de artes, arte-base obrigatória e pré-carregamento das imagens) tiverem
 * sucesso; qualquer falha cai no clássico naquela tela/sessão sem alterar a
 * configuração. O tabuleiro clássico (mapa 2D) só é escolhido de início no modo
 * teste.
 *
 * <p>A preparação isométrica ({@link #prepararIsometrico}) não toca em Swing e
 * deve rodar fora da EDT; a montagem dos componentes ({@link #montarIsometrico})
 * roda na EDT com as imagens já pré-carregadas, sem I/O em construtor/paint.
 */
final class FabricaTabuleiroJogo {

	private static final Logger LOG = LoggerFactory.getLogger(FabricaTabuleiroJogo.class);

	record Resultado(SuperficieTabuleiro superficie, JComponent componente, TabuleiroPanel classico,
			boolean isometrico) {
	}

	record PreparacaoIsometrica(LayoutIsometrico layout, MapaCatalogo mapa, FornecedorArtes artes,
			Map<String, Image> imagens) {

		PreparacaoIsometrica {
			imagens = imagens == null ? Map.of()
					: Collections.unmodifiableMap(new LinkedHashMap<>(imagens));
		}
	}

	interface Dependencias {

		LayoutIsometrico carregarLayout(Catalogo catalogo);

		FornecedorArtes criarFornecedorArtes();

		TabuleiroIsometricoPanel criarPainel(LayoutIsometrico layout, MapaCatalogo mapa,
				FornecedorArtes artes);

		SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel, Catalogo catalogo);

		default SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel,
				Catalogo catalogo, boolean barraAcoesAtiva) {
			SuperficieTabuleiroIsometrica superficie = criarSuperficie(painel, catalogo);
			superficie.definirBarraAcoesAtiva(barraAcoesAtiva);
			return superficie;
		}

		default Map<String, Image> precarregarImagens(LayoutIsometrico layout, MapaCatalogo mapa,
				FornecedorArtes artes) {
			return TabuleiroIsometricoPanel.precarregarImagens(layout, mapa, artes);
		}

		default TabuleiroIsometricoPanel criarPainelPrecarregado(LayoutIsometrico layout,
				MapaCatalogo mapa, FornecedorArtes artes, Map<String, Image> imagens) {
			return new TabuleiroIsometricoPanel(layout, mapa, artes, imagens);
		}
	}

	private FabricaTabuleiroJogo() {
	}

	static Dependencias dependenciasPadrao() {
		return new Dependencias() {
			@Override
			public LayoutIsometrico carregarLayout(Catalogo catalogo) {
				return LayoutIsometrico.carregar(catalogo.mapa());
			}

			@Override
			public FornecedorArtes criarFornecedorArtes() {
				return new ArtesMermarFornecedor();
			}

			@Override
			public TabuleiroIsometricoPanel criarPainel(LayoutIsometrico layout, MapaCatalogo mapa,
					FornecedorArtes artes) {
				return new TabuleiroIsometricoPanel(layout, mapa, artes);
			}

			@Override
			public SuperficieTabuleiroIsometrica criarSuperficie(TabuleiroIsometricoPanel painel,
					Catalogo catalogo) {
				return new SuperficieTabuleiroIsometrica(painel, catalogo);
			}
		};
	}

	static ExecutorService criarExecutorCarregamento() {
		return Executors.newSingleThreadExecutor(execucao -> {
			Thread thread = new Thread(execucao, "mermar-isometrico-carregamento");
			thread.setDaemon(true);
			return thread;
		});
	}

	static Resultado criar(boolean isometrico, Catalogo catalogo) {
		return criar(isometrico, catalogo, dependenciasPadrao());
	}

	static Resultado criar(boolean isometrico, Catalogo catalogo, Dependencias dependencias) {
		return criar(isometrico, catalogo, dependencias, true);
	}

	static Resultado criar(boolean isometrico, Catalogo catalogo, Dependencias dependencias,
			boolean barraAcoesAtiva) {
		if (!isometrico) {
			return classico(barraAcoesAtiva);
		}
		Dependencias deps = dependencias == null ? dependenciasPadrao() : dependencias;
		try {
			PreparacaoIsometrica preparacao = prepararIsometrico(catalogo, deps);
			return montarIsometrico(preparacao, catalogo, deps, barraAcoesAtiva);
		} catch (RuntimeException e) {
			LOG.warn("Falha ao inicializar o tabuleiro isométrico; usando o tabuleiro clássico", e);
			return classico(barraAcoesAtiva);
		}
	}

	/**
	 * Executa somente o carregamento pesado (layout, fornecedor, arte-base e
	 * imagens) sem tocar em Swing; seguro para thread de fundo.
	 */
	static PreparacaoIsometrica prepararIsometrico(Catalogo catalogo, Dependencias dependencias) {
		Dependencias deps = dependencias == null ? dependenciasPadrao() : dependencias;
		if (catalogo == null || catalogo.mapa() == null) {
			throw new IllegalStateException("Catálogo/mapa indisponível para o tabuleiro isométrico");
		}
		LayoutIsometrico layout = deps.carregarLayout(catalogo);
		if (layout == null) {
			throw new IllegalStateException("Layout isométrico não carregado");
		}
		FornecedorArtes artes = deps.criarFornecedorArtes();
		if (artes == null) {
			throw new IllegalStateException("Fornecedor de artes isométrico ausente");
		}
		if (artes.imagem(FornecedorArtes.CHAVE_MAPA_BASE).isEmpty()) {
			throw new IllegalStateException(
					"Arte-base isométrica obrigatória ausente: " + FornecedorArtes.CHAVE_MAPA_BASE);
		}
		Map<String, Image> imagens = deps.precarregarImagens(layout, catalogo.mapa(), artes);
		if (imagens == null) {
			throw new IllegalStateException("Pré-carregamento de imagens isométricas não retornou mapa");
		}
		return new PreparacaoIsometrica(layout, catalogo.mapa(), artes, imagens);
	}

	/**
	 * Monta os componentes Swing a partir de uma preparação concluída; deve ser
	 * chamado na EDT e não realiza I/O (usa apenas o mapa de imagens pré-carregado).
	 */
	static Resultado montarIsometrico(PreparacaoIsometrica preparacao, Catalogo catalogo,
			Dependencias dependencias) {
		return montarIsometrico(preparacao, catalogo, dependencias, true);
	}

	static Resultado montarIsometrico(PreparacaoIsometrica preparacao, Catalogo catalogo,
			Dependencias dependencias, boolean barraAcoesAtiva) {
		if (preparacao == null) {
			throw new IllegalStateException("Preparação isométrica ausente");
		}
		Dependencias deps = dependencias == null ? dependenciasPadrao() : dependencias;
		TabuleiroIsometricoPanel painel = deps.criarPainelPrecarregado(preparacao.layout(),
				preparacao.mapa(), preparacao.artes(), preparacao.imagens());
		if (painel == null) {
			throw new IllegalStateException("Painel isométrico não criado");
		}
		SuperficieTabuleiroIsometrica superficie = deps.criarSuperficie(painel, catalogo, barraAcoesAtiva);
		if (superficie == null) {
			throw new IllegalStateException("Superfície isométrica não criada");
		}
		return new Resultado(superficie, superficie, null, true);
	}

	static Resultado classico() {
		return classico(true);
	}

	static Resultado classico(boolean barraAcoesAtiva) {
		TabuleiroPanel painel = new TabuleiroPanel();
		painel.definirBarraAcoesAtiva(barraAcoesAtiva);
		return new Resultado(painel, painel, painel, false);
	}
}
