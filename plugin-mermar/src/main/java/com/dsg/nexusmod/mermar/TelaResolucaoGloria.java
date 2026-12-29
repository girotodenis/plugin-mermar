package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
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

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;

/** Apresenta a carta, a resolução e as escolhas disponibilizadas pelo servidor. */
final class TelaResolucaoGloria extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private final transient TelaResolucaoRumor.Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private final String cartaId;
	private transient Notificador notificador = new Notificador();
	private final JTextArea descricao = new JTextArea();
	private final JTextArea resultado = new JTextArea();
	private final JComboBox<String> opcoes = new JComboBox<>();
	private final JPanel dadosPainel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
	private final List<JCheckBox> caixasDados = new ArrayList<>();
	private final JLabel feedback = new JLabel(" ");
	private final EstiloComercioPorto.BotaoPorto usar = new EstiloComercioPorto.BotaoPorto("USAR CARTA", true);
	private final EstiloComercioPorto.BotaoPorto responder = new EstiloComercioPorto.BotaoPorto("CONFIRMAR ESCOLHA", true);
	private final EstiloComercioPorto.BotaoPorto voltar = new EstiloComercioPorto.BotaoPorto("VOLTAR", false);
	private transient Assinatura assinatura;
	private String decisaoId = "";
	private String acaoAguardada = "";
	private String decisaoRespondida = "";
	private boolean aguardando;
	private boolean usada;
	private transient ModeloPartida ultimoEstado = ModeloPartida.vazia();

	TelaResolucaoGloria(Catalogo catalogo, String cartaId, TelaResolucaoRumor.Enviador enviador,
			FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		this.cartaId = cartaId;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar;
		Carta carta = catalogo.cartas(TipoCarta.GLORIA).stream()
				.filter(item -> item.id().equals(cartaId)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Carta de glória desconhecida: " + cartaId));
		setLayout(new BorderLayout(12, 12));
		setBorder(BorderFactory.createEmptyBorder(72, 32, 24, 32));
		JLabel titulo = new JLabel(carta.detalhes().nome() + " — " + carta.id());
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 24));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		add(titulo, BorderLayout.NORTH);
		JPanel conteudo = new JPanel(new BorderLayout(0, 12));
		conteudo.setOpaque(false);
		configurarTexto(descricao);
		descricao.setText(carta.texto());
		conteudo.add(new JScrollPane(descricao), BorderLayout.NORTH);
		configurarTexto(resultado);
		resultado.setText("Confirme o uso para resolver a carta.");
		conteudo.add(new JScrollPane(resultado), BorderLayout.CENTER);
		JPanel escolha = new JPanel(new BorderLayout(8, 0));
		escolha.setOpaque(false);
		escolha.add(opcoes, BorderLayout.CENTER);
		escolha.add(responder, BorderLayout.EAST);
		dadosPainel.setOpaque(false);
		escolha.add(dadosPainel, BorderLayout.SOUTH);
		conteudo.add(escolha, BorderLayout.SOUTH);
		add(conteudo, BorderLayout.CENTER);
		JPanel rodape = new JPanel(new BorderLayout());
		rodape.setOpaque(false);
		feedback.setForeground(EstiloComercioPorto.CREME);
		rodape.add(feedback, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout());
		botoes.setOpaque(false);
		usar.setName("usarCartaGloria");
		responder.setName("responderEscolhaGloria");
		voltar.setName("voltarResolucaoGloria");
		botoes.add(usar);
		botoes.add(voltar);
		rodape.add(botoes, BorderLayout.CENTER);
		add(rodape, BorderLayout.SOUTH);
		usar.addActionListener(e -> enviar(new EventoJogo.UsarCartaGloria(cartaId)));
		responder.addActionListener(e -> {
			String opcao = (String) opcoes.getSelectedItem();
			if (opcao != null && !decisaoId.isBlank()) {
				enviar(new EventoJogo.ResolverDecisao(decisaoId, opcao, dadosSelecionados()));
			}
		});
		voltar.addActionListener(e -> aoVoltar.run());
		atualizarControles();
	}

	private static void configurarTexto(JTextArea campo) {
		campo.setEditable(false);
		campo.setLineWrap(true);
		campo.setWrapStyleWord(true);
		campo.setRows(5);
		campo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 16));
		campo.setBackground(EstiloComercioPorto.PERGAMINHO);
		campo.setForeground(EstiloComercioPorto.TINTA);
		campo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
	}

	void iniciar(ModeloPartida estado) {
		if (fonte != null && assinatura == null) {
			assinatura = fonte.assinar(new OuvinteTelaPartida() {
				@Override
				public void aoAtualizarPartida(ModeloPartida modelo) {
					atualizar(modelo);
				}

				@Override
				public void aoReceberResultado(ModeloResultado resultado) {
					TelaResolucaoGloria.this.aoReceberResultado(resultado);
				}

				@Override
				public void aoReceberErro(ErroJogo erro) {
					TelaResolucaoGloria.this.aoReceberErro(erro);
				}
			});
		}
		atualizar(estado);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
			assinatura = null;
		}
	}

	void atualizar(ModeloPartida estado) {
		if (estado == null) {
			return;
		}
		ultimoEstado = estado;
		ObjetoApresentacao privada = estado.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao decisao = estado.getObject("decisaoPendente")
				.or(() -> privada.getObject("decisaoPendente")).orElse(ObjetoApresentacao.empty());
		String id = decisao.getString("id").orElse("");
		if (id.startsWith("GLORIA_EFEITO_") && usada) {
			boolean mesmaDecisao = id.equals(decisaoId);
			Object selecionada = mesmaDecisao ? opcoes.getSelectedItem() : null;
			decisaoId = id;
			resultado.setText(decisao.getString("descricao").orElse("Escolha uma opção."));
			opcoes.removeAllItems();
			for (ValorApresentacao valor : decisao.getArray("opcoes").orElse(ListaApresentacao.empty()).values()) {
				opcoes.addItem(String.valueOf(valor.toJavaObject()));
			}
			if (selecionada != null) {
				opcoes.setSelectedItem(selecionada);
			}
			atualizarDados(decisao.getArray("dadosSelecionaveis").orElse(ListaApresentacao.empty()),
					mesmaDecisao);
		} else if (!decisaoId.isBlank() && !decisaoId.equals(id)) {
			decisaoId = "";
			opcoes.removeAllItems();
			limparDados();
			ObjetoApresentacao resolucao = privada.getObject("recursos")
					.flatMap(recursos -> recursos.getObject("resolucaoGloria")).orElse(ObjetoApresentacao.empty());
			if (cartaId.equals(resolucao.getString("cartaId").orElse(""))) {
				resultado.setText(resolucao.getString("detalhe").orElse(""));
			}
		}
		atualizarControles();
	}

	void aoReceberErro(ErroJogo erro) {
		if (!aguardando || erro == null) {
			return;
		}
		aguardando = false;
		acaoAguardada = "";
		decisaoRespondida = "";
		feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedback.setText(erro.mensagem().isBlank() ? "Falha ao resolver carta" : erro.mensagem());
		notificador.erro(feedback.getText());
		atualizarControles();
	}

	void aoReceberResultado(ModeloResultado resposta) {
		if (!aguardando || resposta == null) {
			return;
		}
		ObjetoApresentacao dados = resposta.dados();
		String acao = dados.getString("acao").orElse("");
		if (!acaoAguardada.equals(acao)) {
			return;
		}
		aguardando = false;
		acaoAguardada = "";
		if (resposta.aplicado()) {
			if (Partida.ACAO_USAR_CARTA_GLORIA.equals(acao)) {
				usada = true;
				resultado.setText(dados.getString("detalhe").orElse("Carta utilizada."));
				atualizar(ultimoEstado);
			} else if (decisaoId.equals(decisaoRespondida)) {
				decisaoId = "";
				opcoes.removeAllItems();
			}
			feedback.setText("Comando aplicado.");
		} else {
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Comando não aplicado.");
			notificador.erro("Comando não aplicado.");
		}
		decisaoRespondida = "";
		atualizarControles();
	}

	private void enviar(EventoJogo comando) {
		if (enviador == null || aguardando) {
			return;
		}
		try {
			aguardando = true;
			if (comando instanceof EventoJogo.UsarCartaGloria) {
				acaoAguardada = Partida.ACAO_USAR_CARTA_GLORIA;
				decisaoRespondida = "";
			} else if (comando instanceof EventoJogo.ResolverDecisao decisao) {
				acaoAguardada = Partida.ACAO_RESOLVER_DECISAO;
				decisaoRespondida = decisao.decisaoId();
			}
			atualizarControles();
			enviador.enviar(comando);
		} catch (IOException e) {
			aguardando = false;
			acaoAguardada = "";
			decisaoRespondida = "";
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText("Falha ao enviar comando: " + e.getMessage());
			notificador.erro(feedback.getText());
			atualizarControles();
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void atualizarDados(ListaApresentacao dados, boolean mesmaDecisao) {
		List<Integer> marcados = mesmaDecisao ? dadosSelecionados() : List.of();
		dadosPainel.removeAll();
		caixasDados.clear();
		for (ValorApresentacao valor : dados.values()) {
			Integer indice = indiceDe(valor);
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
		dadosPainel.setVisible(!caixasDados.isEmpty());
		dadosPainel.revalidate();
		dadosPainel.repaint();
	}

	private void limparDados() {
		dadosPainel.removeAll();
		caixasDados.clear();
		dadosPainel.setVisible(false);
	}

	private static Integer indiceDe(ValorApresentacao valor) {
		if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao numero) {
			return numero.value().intValue();
		}
		if (valor == null) {
			return null;
		}
		try {
			return Integer.parseInt(String.valueOf(valor.toJavaObject()).trim());
		} catch (NumberFormatException ignorada) {
			return null;
		}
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
		usar.setEnabled(!usada && !aguardando);
		responder.setEnabled(!decisaoId.isBlank() && opcoes.getItemCount() > 0 && !aguardando);
		opcoes.setEnabled(!decisaoId.isBlank() && !aguardando);
		voltar.setEnabled(!aguardando);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		EstiloComercioPorto.pintarFundoMadeira(g2, getWidth(), getHeight());
		g2.dispose();
	}
}
