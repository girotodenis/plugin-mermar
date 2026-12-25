package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/** Apresenta a carta, a resolução e as escolhas disponibilizadas pelo servidor. */
final class TelaResolucaoGloria extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private final transient TelaResolucaoRumor.Enviador enviador;
	private final transient BarramentoRede barramento;
	private final transient Runnable aoVoltar;
	private final String cartaId;
	private transient Notificador notificador = new Notificador();
	private final JTextArea descricao = new JTextArea();
	private final JTextArea resultado = new JTextArea();
	private final JComboBox<String> opcoes = new JComboBox<>();
	private final JLabel feedback = new JLabel(" ");
	private final EstiloComercioPorto.BotaoPorto usar = new EstiloComercioPorto.BotaoPorto("USAR CARTA", true);
	private final EstiloComercioPorto.BotaoPorto responder = new EstiloComercioPorto.BotaoPorto("CONFIRMAR ESCOLHA", true);
	private final EstiloComercioPorto.BotaoPorto voltar = new EstiloComercioPorto.BotaoPorto("VOLTAR", false);
	private transient BarramentoRede.Ouvinte ouvinte;
	private String decisaoId = "";
	private String acaoAguardada = "";
	private String decisaoRespondida = "";
	private boolean aguardando;
	private boolean usada;
	private transient JsonObject ultimoEstado = JsonObject.empty();

	TelaResolucaoGloria(Catalogo catalogo, String cartaId, TelaResolucaoRumor.Enviador enviador,
			BarramentoRede barramento, Runnable aoVoltar) {
		this.cartaId = cartaId;
		this.enviador = enviador;
		this.barramento = barramento;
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
		usar.addActionListener(e -> enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA).put("carta", cartaId).build()));
		responder.addActionListener(e -> {
			String opcao = (String) opcoes.getSelectedItem();
			if (opcao != null && !decisaoId.isBlank()) {
				enviar(JsonObject.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", decisaoId).put("opcao", opcao).build());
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

	void iniciar(JsonObject estado) {
		if (barramento != null && ouvinte == null) {
			ouvinte = this::aoReceber;
			barramento.adicionarOuvinte(ouvinte);
		}
		atualizar(estado);
	}

	void desativar() {
		if (barramento != null && ouvinte != null) {
			barramento.removerOuvinte(ouvinte);
			ouvinte = null;
		}
	}

	void atualizar(JsonObject estado) {
		if (estado == null) {
			return;
		}
		ultimoEstado = estado;
		JsonObject privada = estado.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject decisao = estado.getObject("decisaoPendente")
				.or(() -> privada.getObject("decisaoPendente")).orElse(JsonObject.empty());
		String id = decisao.getString("id").orElse("");
		if (id.startsWith("GLORIA_EFEITO_") && usada) {
			Object selecionada = id.equals(decisaoId) ? opcoes.getSelectedItem() : null;
			decisaoId = id;
			resultado.setText(decisao.getString("descricao").orElse("Escolha uma opção."));
			opcoes.removeAllItems();
			for (JsonValue valor : decisao.getArray("opcoes").orElse(JsonArray.empty()).values()) {
				opcoes.addItem(String.valueOf(valor.toJavaObject()));
			}
			if (selecionada != null) {
				opcoes.setSelectedItem(selecionada);
			}
		} else if (!decisaoId.isBlank() && !decisaoId.equals(id)) {
			decisaoId = "";
			opcoes.removeAllItems();
			JsonObject resolucao = privada.getObject("recursos")
					.flatMap(recursos -> recursos.getObject("resolucaoGloria")).orElse(JsonObject.empty());
			if (cartaId.equals(resolucao.getString("cartaId").orElse(""))) {
				resultado.setText(resolucao.getString("detalhe").orElse(""));
			}
		}
		atualizarControles();
	}

	void aoReceber(Envelope envelope) {
		if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
			atualizar(envelope.payload());
		} else if (aguardando && envelope.tipo() == TipoMensagem.ERRO) {
			aguardando = false;
			acaoAguardada = "";
			decisaoRespondida = "";
			feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
			feedback.setText(envelope.payload().getString("mensagem").orElse("Falha ao resolver carta"));
			notificador.erro(feedback.getText());
			atualizarControles();
		} else if (aguardando && envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
			JsonObject resposta = envelope.payload();
			JsonObject dados = resposta.getObject("resultado").orElse(JsonObject.empty());
			String acao = dados.getString("acao").orElse("");
			if (!acaoAguardada.equals(acao)) {
				return;
			}
			aguardando = false;
			acaoAguardada = "";
			if (resposta.getBoolean("aplicado").orElse(false)) {
				if (Partida.ACAO_USAR_CARTA_GLORIA.equals(acao)) {
					usada = true;
					resultado.setText(dados.getString("detalhe").orElse("Carta utilizada."));
					atualizar(ultimoEstado);
				} else if (decisaoId.equals(decisaoRespondida)) {
					decisaoId = "";
					opcoes.removeAllItems();
				}
				feedback.setText("Comando aplicado.");
				notificador.sucesso("Comando aplicado.");
			} else {
				feedback.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
				feedback.setText("Comando não aplicado.");
				notificador.erro("Comando não aplicado.");
			}
			decisaoRespondida = "";
			atualizarControles();
		}
	}

	private void enviar(JsonObject comando) {
		if (enviador == null || aguardando) {
			return;
		}
		try {
			aguardando = true;
			acaoAguardada = comando.getString("acao").orElse("");
			decisaoRespondida = comando.getString("decisaoId").orElse("");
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
