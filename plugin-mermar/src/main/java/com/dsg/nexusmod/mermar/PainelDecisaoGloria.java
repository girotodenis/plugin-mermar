package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;

/**
 * Painel genérico de decisão reativa de carta/especialista fora das telas
 * dedicadas: mostra a descrição, as opções e os dados selecionáveis da
 * decisão pendente autorizada e envia {@code RESOLVER_DECISAO} ao servidor.
 */
final class PainelDecisaoGloria extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient Runnable aoConcluir;
	private transient Notificador notificador = new Notificador();
	private final JTextArea descricao = new JTextArea();
	private final JComboBox<String> opcoes = new JComboBox<>();
	private final List<String> valoresOpcoes = new ArrayList<>();
	private final JPanel dadosPainel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
	private final List<JCheckBox> caixasDados = new ArrayList<>();
	private final JLabel feedback = new JLabel(" ");
	private final EstiloComercioPorto.BotaoPorto confirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR", true);
	private final EstiloComercioPorto.BotaoPorto cancelar = new EstiloComercioPorto.BotaoPorto(
			"CANCELAR", false);
	private String decisaoId = "";
	private boolean aguardando;

	PainelDecisaoGloria(Catalogo catalogo, Enviador enviador, Runnable aoConcluir) {
		this.catalogo = catalogo;
		this.enviador = enviador;
		this.aoConcluir = aoConcluir;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		JLabel titulo = new JLabel("Decisão de carta");
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 18));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		add(titulo, BorderLayout.NORTH);
		configurarTexto(descricao);
		add(new JScrollPane(descricao), BorderLayout.CENTER);
		JPanel escolha = new JPanel(new BorderLayout(8, 8));
		escolha.setOpaque(false);
		escolha.add(opcoes, BorderLayout.NORTH);
		dadosPainel.setOpaque(false);
		escolha.add(dadosPainel, BorderLayout.CENTER);
		JPanel rodape = new JPanel(new BorderLayout(8, 0));
		rodape.setOpaque(false);
		feedback.setForeground(EstiloComercioPorto.CREME);
		rodape.add(feedback, BorderLayout.CENTER);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botoes.setOpaque(false);
		confirmar.setName("confirmarDecisaoGloria");
		cancelar.setName("cancelarDecisaoGloria");
		botoes.add(cancelar);
		botoes.add(confirmar);
		rodape.add(botoes, BorderLayout.EAST);
		escolha.add(rodape, BorderLayout.SOUTH);
		add(escolha, BorderLayout.SOUTH);
		confirmar.addActionListener(e -> confirmar());
		cancelar.addActionListener(e -> {
			if (aoConcluir != null) {
				aoConcluir.run();
			}
		});
		atualizarControles();
	}

	private static void configurarTexto(JTextArea campo) {
		campo.setEditable(false);
		campo.setLineWrap(true);
		campo.setWrapStyleWord(true);
		campo.setRows(3);
		campo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 15));
		campo.setBackground(EstiloComercioPorto.PERGAMINHO);
		campo.setForeground(EstiloComercioPorto.TINTA);
		campo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
	}

	/**
	 * Atualiza o painel a partir do snapshot autorizado, preservando as escolhas
	 * enquanto a decisão pendente for a mesma.
	 *
	 * @param estado snapshot autorizado do jogador
	 */
	void atualizar(ModeloPartida estado) {
		if (estado == null) {
			return;
		}
		DecisaoApresentacao decisao = estado.decisaoPendente();
		if (decisao == null || decisao.id().isBlank()) {
			limpar();
			return;
		}
		boolean mesmaDecisao = decisao.id().equals(decisaoId);
		String opcaoSelecionada = mesmaDecisao ? opcaoSelecionada() : "";
		decisaoId = decisao.id();
		descricao.setText(decisao.descricao().isBlank() ? "Escolha uma opção" : decisao.descricao());
		valoresOpcoes.clear();
		opcoes.removeAllItems();
		for (String opcao : decisao.opcoes()) {
			valoresOpcoes.add(opcao);
			opcoes.addItem(rotulo(opcao));
		}
		int selecionada = valoresOpcoes.indexOf(opcaoSelecionada);
		if (selecionada >= 0) {
			opcoes.setSelectedIndex(selecionada);
		}
		atualizarDados(decisao.dadosSelecionaveis(), mesmaDecisao);
		atualizarControles();
	}

	private void atualizarDados(List<Integer> dados, boolean preservarSelecao) {
		List<Integer> marcados = preservarSelecao ? dadosSelecionados() : List.of();
		dadosPainel.removeAll();
		caixasDados.clear();
		for (Integer indice : dados) {
			if (indice == null) {
				continue;
			}
			JCheckBox caixa = new JCheckBox("Dado " + (indice + 1));
			caixa.setName("dadoSelecionavel_" + indice);
			caixa.setOpaque(false);
			caixa.setForeground(EstiloComercioPorto.CREME);
			caixa.setSelected(marcados.contains(indice));
			caixasDados.add(caixa);
			dadosPainel.add(caixa);
		}
		dadosPainel.revalidate();
		dadosPainel.repaint();
	}

	private String rotulo(String opcao) {
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcao);
		return rotulo.isBlank() ? opcao : rotulo;
	}

	private void limpar() {
		decisaoId = "";
		valoresOpcoes.clear();
		opcoes.removeAllItems();
		dadosPainel.removeAll();
		caixasDados.clear();
		descricao.setText("");
		atualizarControles();
	}

	/**
	 * Envia a opção e os dados selecionados ao servidor.
	 *
	 * @return {@code true} quando o evento foi despachado
	 */
	boolean confirmar() {
		if (enviador == null || aguardando || decisaoId.isBlank()) {
			return false;
		}
		String opcao = opcaoSelecionada();
		if (opcao.isBlank() && caixasDados.isEmpty()) {
			return false;
		}
		try {
			aguardando = true;
			atualizarControles();
			enviador.enviar(new EventoJogo.ResolverDecisao(decisaoId, opcao, dadosSelecionados()));
			return true;
		} catch (IOException e) {
			aguardando = false;
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Falha ao enviar decisão: " + e.getMessage());
			notificador.erro(feedback.getText());
			atualizarControles();
			return false;
		}
	}

	void aoReceberResultado(ModeloResultado resposta) {
		if (!aguardando || resposta == null) {
			return;
		}
		if (!Partida.ACAO_RESOLVER_DECISAO.equals(resposta.dados().getString("acao").orElse(""))) {
			return;
		}
		aguardando = false;
		if (resposta.aplicado()) {
			feedback.setForeground(EstiloComercioPorto.CREME);
			feedback.setText("Decisão aplicada.");
			if (aoConcluir != null) {
				aoConcluir.run();
			}
		} else {
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Decisão não aplicada.");
		}
		atualizarControles();
	}

	void aoReceberErro(ErroJogo erro) {
		if (!aguardando || erro == null) {
			return;
		}
		aguardando = false;
		feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedback.setText(erro.mensagem().isBlank() ? "Falha ao resolver decisão" : erro.mensagem());
		notificador.erro(feedback.getText());
		atualizarControles();
	}

	String decisaoId() {
		return decisaoId;
	}

	boolean aguardando() {
		return aguardando;
	}

	String opcaoSelecionada() {
		int indice = opcoes.getSelectedIndex();
		return indice < 0 || indice >= valoresOpcoes.size() ? "" : valoresOpcoes.get(indice);
	}

	List<Integer> dadosSelecionados() {
		List<Integer> selecionados = new ArrayList<>();
		for (JCheckBox caixa : caixasDados) {
			if (!caixa.isSelected()) {
				continue;
			}
			String nome = caixa.getName();
			if (nome == null || !nome.startsWith("dadoSelecionavel_")) {
				continue;
			}
			try {
				selecionados.add(Integer.parseInt(nome.substring("dadoSelecionavel_".length())));
			} catch (NumberFormatException ignorada) {
				// nome sem índice válido: ignora
			}
		}
		return selecionados;
	}

	private void atualizarControles() {
		boolean temEscolha = opcoes.getModel().getSize() > 0 || !caixasDados.isEmpty();
		confirmar.setEnabled(!decisaoId.isBlank() && temEscolha && !aguardando);
		opcoes.setEnabled(!decisaoId.isBlank() && !aguardando);
		for (JCheckBox caixa : caixasDados) {
			caixa.setEnabled(!decisaoId.isBlank() && !aguardando);
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}
}
