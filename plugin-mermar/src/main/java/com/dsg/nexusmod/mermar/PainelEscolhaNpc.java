package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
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
 * Painel de escolha de NPC/jogador e direção (zona adjacente opcional) para
 * decisões reativas: exibe as opções com nome legível e envia a opção e o
 * índice de direção selecionado em {@code RESOLVER_DECISAO}.
 */
final class PainelEscolhaNpc extends JPanel implements Notificavel {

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
	private final JComboBox<String> alvos = new JComboBox<>();
	private final JComboBox<String> direcoes = new JComboBox<>();
	private final List<String> valoresAlvos = new ArrayList<>();
	private final List<Integer> indicesDirecoes = new ArrayList<>();
	private final JLabel feedback = new JLabel(" ");
	private final EstiloComercioPorto.BotaoPorto confirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR", true);
	private final EstiloComercioPorto.BotaoPorto cancelar = new EstiloComercioPorto.BotaoPorto(
			"CANCELAR", false);
	private String decisaoId = "";
	private boolean aguardando;

	PainelEscolhaNpc(Catalogo catalogo, Enviador enviador, Runnable aoConcluir) {
		this.catalogo = catalogo;
		this.enviador = enviador;
		this.aoConcluir = aoConcluir;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		JLabel titulo = new JLabel("Escolher alvo");
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 18));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		add(titulo, BorderLayout.NORTH);
		descricao.setEditable(false);
		descricao.setLineWrap(true);
		descricao.setWrapStyleWord(true);
		descricao.setRows(3);
		descricao.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 15));
		descricao.setBackground(EstiloComercioPorto.PERGAMINHO);
		descricao.setForeground(EstiloComercioPorto.TINTA);
		descricao.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(new JScrollPane(descricao), BorderLayout.CENTER);
		JPanel escolha = new JPanel(new BorderLayout(8, 8));
		escolha.setOpaque(false);
		JPanel combos = new JPanel(new BorderLayout(8, 4));
		combos.setOpaque(false);
		combos.add(alvos, BorderLayout.NORTH);
		direcoes.setName("direcaoNpc");
		combos.add(direcoes, BorderLayout.SOUTH);
		escolha.add(combos, BorderLayout.NORTH);
		JPanel rodape = new JPanel(new BorderLayout(8, 0));
		rodape.setOpaque(false);
		feedback.setForeground(EstiloComercioPorto.CREME);
		rodape.add(feedback, BorderLayout.CENTER);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botoes.setOpaque(false);
		confirmar.setName("confirmarEscolhaNpc");
		cancelar.setName("cancelarEscolhaNpc");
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

	/**
	 * Atualiza alvos e direções a partir do snapshot autorizado.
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
		String alvoSelecionado = mesmaDecisao ? opcaoSelecionada() : "";
		Integer direcaoSelecionada = mesmaDecisao ? direcaoSelecionada() : null;
		decisaoId = decisao.id();
		descricao.setText(decisao.descricao().isBlank() ? "Escolha um alvo" : decisao.descricao());
		valoresAlvos.clear();
		alvos.removeAllItems();
		for (String opcao : decisao.opcoes()) {
			if (opcao == null || opcao.isBlank()) {
				continue;
			}
			valoresAlvos.add(opcao);
			alvos.addItem(rotulo(opcao));
		}
		if (!alvoSelecionado.isEmpty()) {
			int indice = valoresAlvos.indexOf(alvoSelecionado);
			if (indice >= 0) {
				alvos.setSelectedIndex(indice);
			}
		}
		indicesDirecoes.clear();
		direcoes.removeAllItems();
		for (Integer indice : decisao.dadosSelecionaveis()) {
			if (indice == null) {
				continue;
			}
			indicesDirecoes.add(indice);
			direcoes.addItem("Direção " + (indice + 1));
		}
		if (direcaoSelecionada != null) {
			int posicao = indicesDirecoes.indexOf(direcaoSelecionada);
			if (posicao >= 0) {
				direcoes.setSelectedIndex(posicao);
			}
		}
		direcoes.setVisible(!indicesDirecoes.isEmpty());
		atualizarControles();
	}

	private String rotulo(String opcao) {
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcao);
		return rotulo.isBlank() ? opcao : rotulo;
	}

	private void limpar() {
		decisaoId = "";
		valoresAlvos.clear();
		alvos.removeAllItems();
		indicesDirecoes.clear();
		direcoes.removeAllItems();
		descricao.setText("");
		atualizarControles();
	}

	/**
	 * Envia o alvo e a direção opcional escolhidos.
	 *
	 * @return {@code true} quando o evento foi despachado
	 */
	boolean confirmar() {
		if (enviador == null || aguardando || decisaoId.isBlank() || valoresAlvos.isEmpty()) {
			return false;
		}
		List<Integer> dados = direcaoSelecionada() == null ? List.of()
				: List.of(direcaoSelecionada());
		try {
			aguardando = true;
			atualizarControles();
			enviador.enviar(new EventoJogo.ResolverDecisao(decisaoId, opcaoSelecionada(), dados));
			return true;
		} catch (IOException e) {
			aguardando = false;
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Falha ao enviar escolha: " + e.getMessage());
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
			feedback.setText("Escolha aplicada.");
			if (aoConcluir != null) {
				aoConcluir.run();
			}
		} else {
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Escolha não aplicada.");
		}
		atualizarControles();
	}

	void aoReceberErro(ErroJogo erro) {
		if (!aguardando || erro == null) {
			return;
		}
		aguardando = false;
		feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedback.setText(erro.mensagem().isBlank() ? "Falha ao enviar escolha" : erro.mensagem());
		notificador.erro(feedback.getText());
		atualizarControles();
	}

	String decisaoId() {
		return decisaoId;
	}

	String descricao() {
		return descricao.getText();
	}

	boolean aguardando() {
		return aguardando;
	}

	List<String> alvosDisponiveis() {
		return List.copyOf(valoresAlvos);
	}

	String opcaoSelecionada() {
		int indice = alvos.getSelectedIndex();
		return indice < 0 || indice >= valoresAlvos.size() ? "" : valoresAlvos.get(indice);
	}

	Integer direcaoSelecionada() {
		int indice = direcoes.getSelectedIndex();
		return indice < 0 || indice >= indicesDirecoes.size() ? null : indicesDirecoes.get(indice);
	}

	private void atualizarControles() {
		confirmar.setEnabled(!decisaoId.isBlank() && !valoresAlvos.isEmpty() && !aguardando);
		alvos.setEnabled(!decisaoId.isBlank() && !aguardando);
		direcoes.setEnabled(!decisaoId.isBlank() && !indicesDirecoes.isEmpty() && !aguardando);
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}
}
