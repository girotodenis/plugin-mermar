package com.dsg.nexusmod.mermar;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.JComponent;

import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;

/**
 * Contrato mínimo de interação entre uma surface de tabuleiro (clássica ou
 * isométrica) e a camada de menus/overlay do plugin. A surface recebe as
 * visões autorizadas, expõe âncoras de tela para os menus, traduz eventos de
 * cursor/clique/hover e fornece o contexto/itens já montados por
 * {@link ContextoMenuTabuleiro}, sem duplicar regras de menu.
 */
interface SuperficieTabuleiro {

	record AncoraTela(double x, double y) {
	}

	JComponent componente();

	void atualizarVisao(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada);

	void limparVisao();

	void definirOuvinteMenuAcoes(MenuAcoesFlutuante.Ouvinte ouvinte);

	void definirOuvinteFocoAjuda(Consumer<AjudaContextual.FocoMenu> ouvinte);

	boolean abrirMenuAcoes();

	boolean abrirMenuZona(String zonaId);

	void fecharMenuAcoes();

	void fecharMenuZona();

	MenuAcoesFlutuante.Contexto contextoMenuAtual();

	List<ModeloItemZona> itensZona(String zonaId);

	List<MenuZonaFlutuante.Rota> rotasParaZona(String zonaId);

	AncoraTela ancoraNavioProprio();

	AncoraTela ancoraZona(String zonaId);

	AncoraTela ancoraPorto(String portoId);

	void receberClique(int x, int y, boolean botaoEsquerdo);

	void receberHover(int x, int y);

	void receberSaidaMouse();

	boolean receberRoda(int x, int y, int rotacao);

	default void iniciarAnimacao() {
	}

	default void pararAnimacao() {
	}

	default boolean animandoMovimento() {
		return false;
	}

	default void aoTerminarMovimento(Runnable acao) {
	}

	default void definirMovimentoEmAndamento(boolean ativo) {
	}

	default boolean modoTeste() {
		return false;
	}

	default void liberarRecursos() {
	}
}
