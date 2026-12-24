package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Componente de cabeçalho que indica de quem é a vez e quantas ações o jogador
 * já usou no turno atual. Permanece oculto quando não há partida ativa.
 */
final class MermarCabecalhoPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	static final Color COR_SUA_VEZ = EstiloComercioPorto.VERDE_OK;
	static final Color COR_AGUARDE = EstiloComercioPorto.OURO;
	static final Color COR_SUCESSO = EstiloComercioPorto.VERDE_OK;
	static final Color COR_FRACASSO = EstiloComercioPorto.VERMELHO_ERRO;

	private final MermarEstadoJogo estado;
	private final JLabel statusLabel = new JLabel();
	private final JLabel acoesLabel = new JLabel();
	private final JLabel resultadoLabel = new JLabel();
	private final BarramentoRede.Ouvinte ouvinte;
	private boolean ouvindo;

	MermarCabecalhoPanel(MermarEstadoJogo estado) {
		super();
		this.estado = estado;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(1, 12, 1, 14));
		statusLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
		statusLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		acoesLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10f));
		acoesLabel.setForeground(EstiloComercioPorto.CREME);
		resultadoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
		resultadoLabel.setForeground(EstiloComercioPorto.CREME);
		resultadoLabel.setVisible(false);
		for (JLabel label : new JLabel[] { statusLabel, acoesLabel, resultadoLabel }) {
			label.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(label);
		}
		add(Box.createVerticalGlue());
		ouvinte = new BarramentoRede.Ouvinte() {
			@Override
			public void aoReceber(Envelope envelope) {
				if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA
						|| envelope.tipo() == TipoMensagem.ESTADO_SALA) {
					atualizar();
				}
			}

			@Override
			public void aoMudarEstado(BarramentoRede.EstadoConexao estadoConexao, String detalhe) {
				if (estadoConexao == BarramentoRede.EstadoConexao.DESCONECTADO
						|| estadoConexao == BarramentoRede.EstadoConexao.ERRO) {
					setVisible(false);
				}
			}
		};
		iniciarOuvinte();
		atualizar();
	}

	void iniciarOuvinte() {
		if (ouvindo) {
			return;
		}
		estado.rede().barramento().adicionarOuvinte(ouvinte);
		ouvindo = true;
	}

	void dispor() {
		if (!ouvindo) {
			return;
		}
		estado.rede().barramento().removerOuvinte(ouvinte);
		ouvindo = false;
	}

	void atualizar() {
		JsonObject payload = estado.ultimoEstadoPartida();
		JsonObject visaoPublica = payload == null ? null : payload.getObject("visaoPublica").orElse(null);
		if (payload == null || visaoPublica == null || !estado.partidaAtiva()
				|| "ENCERRADA".equalsIgnoreCase(visaoPublica.getString("estado").orElse(""))) {
			setVisible(false);
			return;
		}
		String jogadorAtivo = visaoPublica.getString("jogadorAtivo").orElse("");
		if (jogadorAtivo.isBlank()) {
			setVisible(false);
			return;
		}
		String meuId = meuId(payload);
		int acoesRestantes = visaoPublica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		if (jogadorAtivo.equals(meuId)) {
			int acoesUsadas = Math.max(0, Turno.ACOES_PRINCIPAIS - acoesRestantes);
			statusLabel.setText("Sua vez");
			acoesLabel.setText("Ações usadas: " + acoesUsadas);
			aplicarCor(COR_SUA_VEZ);
		} else {
			String nome = nomeJogador(jogadorAtivo, payload);
			statusLabel.setText("Aguarde a vez do jogador " + (nome.isBlank() ? jogadorAtivo : nome));
			acoesLabel.setText("Ações usadas: 0");
			aplicarCor(COR_AGUARDE);
		}
		atualizarResultado(visaoPublica, meuId);
		setVisible(true);
	}

	private void atualizarResultado(JsonObject visaoPublica, String meuId) {
		JsonObject teste = ultimoTeste(visaoPublica, meuId);
		if (teste == null) {
			resultadoLabel.setText("");
			resultadoLabel.setVisible(false);
			return;
		}
		boolean sucesso = teste.getBoolean("sucesso").orElse(false);
		String pericia = teste.getString("pericia").orElse("?");
		int quantidadeDados = teste.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(0);
		int sucessos = teste.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
		resultadoLabel.setText("Perícia " + pericia + ": " + quantidadeDados + " dado(s), "
				+ sucessos + " sucesso(s), resultado " + (sucesso ? "Sucesso" : "Fracasso"));
		resultadoLabel.setForeground(sucesso ? COR_SUCESSO : COR_FRACASSO);
		resultadoLabel.setVisible(true);
	}

	private static JsonObject ultimoTeste(JsonObject visaoPublica, String meuId) {
		JsonArray testes = visaoPublica.getArray("testesPericia").orElse(JsonArray.empty());
		JsonObject ultimo = null;
		JsonObject ultimoGeral = null;
		for (JsonValue valor : testes.values()) {
			if (!(valor instanceof JsonObject teste)) {
				continue;
			}
			ultimoGeral = teste;
			if (!meuId.isBlank() && meuId.equals(teste.getString("jogador").orElse(""))) {
				ultimo = teste;
			}
		}
		return meuId.isBlank() ? ultimoGeral : ultimo;
	}

	private void aplicarCor(Color cor) {
		statusLabel.setForeground(cor);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		int largura = getWidth();
		int altura = getHeight();
		if (largura > 0 && altura > 0) {
			RoundRectangle2D forma = new RoundRectangle2D.Double(0, 0, largura - 1, altura - 1, 12, 12);
			g2.setColor(new Color(0, 0, 0, 90));
			g2.fill(new RoundRectangle2D.Double(2, 3, largura - 1, altura - 1, 12, 12));
			g2.setPaint(new GradientPaint(0, 0, new Color(0x3E2615), 0, altura, new Color(0x1C1008)));
			g2.fill(forma);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(forma);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(1f));
			g2.draw(new RoundRectangle2D.Double(3, 3, largura - 7, altura - 7, 9, 9));
			g2.setColor(EstiloComercioPorto.OURO);
			g2.fillOval(2, altura / 2 - 3, 5, 5);
		}
		g2.dispose();
	}

	private String meuId(JsonObject payload) {
		ClientePartida cliente = estado.rede().cliente();
		String meuId = cliente == null || cliente.idJogador() == null ? "" : cliente.idJogador();
		if (meuId.isBlank() && payload != null) {
			meuId = payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getString("jogador"))
					.orElse("");
		}
		return meuId;
	}

	private String nomeJogador(String jogadorId, JsonObject payload) {
		Map<String, String> nomes = new LinkedHashMap<>();
		lerParticipantes(estado.ultimoEstadoSala(), nomes);
		if (payload != null) {
			lerParticipantes(payload.getObject("sala").orElse(null), nomes);
		}
		ClientePartida cliente = estado.rede().cliente();
		if (cliente != null && cliente.idJogador() != null && !cliente.idJogador().isBlank()
				&& cliente.nome() != null && !cliente.nome().isBlank()) {
			nomes.putIfAbsent(cliente.idJogador(), cliente.nome());
		}
		return nomes.getOrDefault(jogadorId, "");
	}

	private static void lerParticipantes(JsonObject sala, Map<String, String> nomes) {
		if (sala == null) {
			return;
		}
		for (JsonValue valor : sala.getArray("participantes").orElse(JsonArray.empty()).values()) {
			if (!(valor instanceof JsonObject participante)) {
				continue;
			}
			String id = participante.getString("id").orElse("");
			String nome = participante.getString("nome").orElse("");
			if (!id.isBlank() && !nome.isBlank()) {
				nomes.put(id, nome);
			}
		}
	}

	JLabel statusLabel() {
		return statusLabel;
	}

	JLabel acoesLabel() {
		return acoesLabel;
	}

	JLabel resultadoLabel() {
		return resultadoLabel;
	}
}
