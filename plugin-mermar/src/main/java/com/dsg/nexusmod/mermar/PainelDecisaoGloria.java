package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCompraRumorGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoVenda;

/**
 * Painel genérico de decisão reativa de carta/especialista fora das telas
 * dedicadas: mostra a descrição, as opções e os dados selecionáveis da
 * decisão pendente autorizada e envia {@code RESOLVER_DECISAO} ao servidor.
 */
final class PainelDecisaoGloria extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final LocalImpacto[] LOCAIS_REPARO = { LocalImpacto.CASCO, LocalImpacto.MASTROS,
			LocalImpacto.CARGA, LocalImpacto.TRIPULACAO, LocalImpacto.CANHOES };
	private static final String[] ROTULOS_REPARO = { "Casco", "Mastros", "Carga", "Tripulação", "Canhões" };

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
	private final JPanel reparoPainel = new JPanel();
	private final Map<LocalImpacto, JProgressBar> barrasReparo = new EnumMap<>(LocalImpacto.class);
	private final Map<LocalImpacto, JLabel> textosReparo = new EnumMap<>(LocalImpacto.class);
	private final JLabel rumorInterrogar = new JLabel(" ");
	private final JPanel extrasPainel = new JPanel();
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
		configurarReparos();
		configurarRumorInterrogar();
		extrasPainel.setLayout(new BoxLayout(extrasPainel, BoxLayout.Y_AXIS));
		extrasPainel.setOpaque(false);
		extrasPainel.add(reparoPainel);
		extrasPainel.add(rumorInterrogar);
		JPanel centroEscolha = new JPanel(new BorderLayout(4, 4));
		centroEscolha.setOpaque(false);
		centroEscolha.add(extrasPainel, BorderLayout.NORTH);
		centroEscolha.add(dadosPainel, BorderLayout.CENTER);
		escolha.add(centroEscolha, BorderLayout.CENTER);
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
		atualizarReparos(estado, decisao.id().startsWith(Partida.DECISAO_GLORIA_REPARO));
		atualizarRumorInterrogar(estado, decisao,
				decisao.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR));
		atualizarControles();
	}

	private void configurarRumorInterrogar() {
		rumorInterrogar.setName("rumorInterrogarInfo");
		rumorInterrogar.setForeground(EstiloComercioPorto.CREME);
		rumorInterrogar.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		rumorInterrogar.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
		rumorInterrogar.setVisible(false);
	}

	private void atualizarRumorInterrogar(ModeloPartida estado, DecisaoApresentacao decisao, boolean visivel) {
		rumorInterrogar.setVisible(visivel);
		if (!visivel || estado == null || decisao == null) {
			if (!visivel) {
				rumorInterrogar.setText(" ");
			}
			return;
		}
		ObjetoApresentacao privada = estado.privada();
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		List<String> atuais = nomesRumoresAtuais(recursos);
		List<String> opcoesRumor = new ArrayList<>();
		for (String opcao : decisao.opcoes()) {
			if (Partida.OPCAO_NAO_USAR.equals(opcao)
					|| EfeitoCompraRumorGloria.OPCAO_COMPRAR.equals(opcao)) {
				continue;
			}
			String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcao);
			if (!rotulo.isBlank()) {
				opcoesRumor.add(rotulo);
			}
		}
		StringBuilder texto = new StringBuilder("Rumor atual: ")
				.append(atuais.isEmpty() ? "nenhum" : String.join(", ", atuais));
		if (opcoesRumor.isEmpty()) {
			texto.append(" · ao comprar, escolha qual conservar; o não escolhido é descartado.");
		} else {
			texto.append(" · Opções de rumor: ").append(String.join(" / ", opcoesRumor))
					.append(" · o rumor não conservado é descartado.");
		}
		rumorInterrogar.setText(texto.toString());
		rumorInterrogar.revalidate();
		rumorInterrogar.repaint();
	}

	private static List<String> nomesRumoresAtuais(ObjetoApresentacao recursos) {
		List<String> nomes = new ArrayList<>();
		if (recursos == null) {
			return nomes;
		}
		ListaApresentacao lista = recursos.getArray("rumores").orElse(ListaApresentacao.empty());
		for (ValorApresentacao valor : lista.values()) {
			if (!(valor instanceof ObjetoApresentacao objeto)) {
				continue;
			}
			String nome = objeto.getString("nome").orElse(objeto.getString("id").orElse(""));
			if (!nome.isBlank()) {
				nomes.add(nome);
			}
		}
		if (nomes.isEmpty()) {
			ObjetoApresentacao rumor = recursos.getObject("rumor").orElse(null);
			if (rumor != null && !rumor.isEmpty()) {
				String nome = rumor.getString("nome").orElse(rumor.getString("id").orElse(""));
				if (!nome.isBlank()) {
					nomes.add(nome);
				}
			}
		}
		return nomes;
	}

	boolean rumorInterrogarVisivel() {
		return rumorInterrogar.isVisible();
	}

	String textoRumorInterrogar() {
		return rumorInterrogar.getText();
	}

	private void configurarReparos() {
		reparoPainel.setLayout(new BoxLayout(reparoPainel, BoxLayout.Y_AXIS));
		reparoPainel.setOpaque(false);
		reparoPainel.setVisible(false);
		for (int i = 0; i < LOCAIS_REPARO.length; i++) {
			LocalImpacto local = LOCAIS_REPARO[i];
			JLabel texto = new JLabel(ROTULOS_REPARO[i]);
			texto.setName("reparoLocal_" + local.name());
			texto.setForeground(EstiloComercioPorto.CREME);
			JProgressBar barra = new JProgressBar(0, 1);
			barra.setName("barraReparo_" + local.name());
			barra.setStringPainted(true);
			barra.setString(ROTULOS_REPARO[i]);
			barra.setForeground(EstiloComercioPorto.VERDE_OK);
			JPanel linha = new JPanel(new BorderLayout(8, 0));
			linha.setOpaque(false);
			linha.add(texto, BorderLayout.WEST);
			linha.add(barra, BorderLayout.CENTER);
			reparoPainel.add(linha);
			barrasReparo.put(local, barra);
			textosReparo.put(local, texto);
		}
	}

	private void atualizarReparos(ModeloPartida estado, boolean visivel) {
		reparoPainel.setVisible(visivel);
		if (!visivel || estado == null) {
			return;
		}
		ObjetoApresentacao privada = estado.privada();
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao danos = recursos.getObject("danos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao locais = recursos.getObject("locaisImpacto")
				.or(() -> navio.getObject("locaisImpacto")).orElse(ObjetoApresentacao.empty());
		int tripulacaoAtual = recursos.getNumber("tripulacaoAtual").map(BigDecimal::intValue).orElse(-1);
		for (int i = 0; i < LOCAIS_REPARO.length; i++) {
			LocalImpacto local = LOCAIS_REPARO[i];
			int maximo = maximoLocal(local, locais, navio);
			int dano = danoLocal(danos, local);
			int atual = local == LocalImpacto.TRIPULACAO && tripulacaoAtual >= 0
					? Math.min(maximo, Math.max(0, tripulacaoAtual))
					: Math.max(0, maximo - dano);
			int faltando = Math.max(0, maximo - atual);
			JProgressBar barra = barrasReparo.get(local);
			if (barra != null) {
				barra.setMaximum(Math.max(1, maximo));
				barra.setValue(Math.min(atual, Math.max(1, maximo)));
				barra.setString(ROTULOS_REPARO[i] + ": " + atual + "/" + maximo
						+ (faltando > 0 ? " (dano " + faltando + ")" : ""));
			}
			JLabel texto = textosReparo.get(local);
			if (texto != null) {
				texto.setText(ROTULOS_REPARO[i]
						+ (faltando > 0 ? " — dano " + faltando : " — sem dano"));
			}
		}
		reparoPainel.revalidate();
		reparoPainel.repaint();
	}

	private static int maximoLocal(LocalImpacto local, ObjetoApresentacao locais, ObjetoApresentacao navio) {
		String chave = local.name().toLowerCase(Locale.ROOT);
		if (locais != null && locais.contains(chave)) {
			return inteiro(locais, chave);
		}
		if (navio == null || navio.isEmpty()) {
			return 0;
		}
		return switch (local) {
		case CASCO, MASTROS -> inteiro(navio, "rigidez");
		case CARGA -> inteiro(navio, "carga");
		case TRIPULACAO -> inteiro(navio, "tripulacao");
		case CANHOES -> inteiro(navio, "canhoes");
		};
	}

	private static int danoLocal(ObjetoApresentacao danos, LocalImpacto local) {
		if (danos == null) {
			return 0;
		}
		String chave = local.name().toLowerCase(Locale.ROOT);
		var valor = danos.getNumber(chave);
		if (valor.isEmpty()) {
			valor = danos.getNumber(local.name());
		}
		return valor.map(BigDecimal::intValue).orElse(0);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		if (objeto == null) {
			return 0;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(0);
	}

	boolean reparoVisivel() {
		return reparoPainel.isVisible();
	}

	JProgressBar barraReparo(LocalImpacto local) {
		return barrasReparo.get(local);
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
		if (decisaoId.startsWith(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA)) {
			if (EfeitoVenda.OPCAO_USAR.equals(opcao)) {
				return "USAR CONTRABANDO (TESTAR INFLUÊNCIA)";
			}
			if (EfeitoVenda.OPCAO_NAO_USAR.equals(opcao)) {
				return "NÃO USAR";
			}
		}
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcao);
		return rotulo.isBlank() ? opcao : rotulo;
	}

	private void limpar() {
		decisaoId = "";
		valoresOpcoes.clear();
		opcoes.removeAllItems();
		dadosPainel.removeAll();
		caixasDados.clear();
		reparoPainel.setVisible(false);
		rumorInterrogar.setVisible(false);
		rumorInterrogar.setText(" ");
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

	String descricao() {
		return descricao.getText();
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
