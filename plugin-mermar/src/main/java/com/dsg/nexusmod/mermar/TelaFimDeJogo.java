package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;

/** Tela final pública com vencedores, pontuação e resumo das glórias obtidas. */
final class TelaFimDeJogo extends JPanel {

	private static final long serialVersionUID = 1L;

	private final Runnable aoFechar;
	private final JPanel conteudo = new JPanel();
	private final JLabel titulo = new JLabel("FIM DE JOGO", SwingConstants.CENTER);

	TelaFimDeJogo(Runnable aoFechar) {
		this.aoFechar = aoFechar == null ? () -> { } : aoFechar;
		setLayout(new BorderLayout());
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 24f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		add(titulo, BorderLayout.NORTH);

		conteudo.setOpaque(false);
		conteudo.setLayout(new GridLayout(0, 1, 8, 8));
		JScrollPane rolagem = new JScrollPane(conteudo);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setBorder(null);
		add(rolagem, BorderLayout.CENTER);

		JButton fechar = new JButton("Voltar ao tabuleiro");
		fechar.setName("fecharFimDeJogo");
		fechar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
		fechar.addActionListener(evento -> this.aoFechar.run());
		JPanel rodape = new JPanel();
		rodape.setOpaque(false);
		rodape.add(fechar);
		add(rodape, BorderLayout.SOUTH);
	}

	void atualizar(ModeloPartida modelo) {
		conteudo.removeAll();
		if (modelo == null) {
			adicionarTexto("Resultado indisponível.");
		} else {
			ObjetoApresentacao publica = modelo.publica();
			ObjetoApresentacao resultado = publica.getObject("resultado")
					.orElse(ObjetoApresentacao.empty());

			String condicao = resultado.getString("condicaoEncerramento")
					.orElse(publica.getString("condicaoEncerramento").orElse(""));
			String motivo = resultado.getString("motivoEncerramento").orElse("");
			String desempate = resultado.getString("desempate").orElse("");
			int rodada = inteiro(resultado, "rodada");
			int meta = inteiro(resultado, "meta");

			List<String> vencedores = textos(resultado.getArray("vencedores")
					.orElse(ListaApresentacao.empty()));
			if (vencedores.isEmpty()) {
				vencedores = textos(publica.getArray("vencedores").orElse(ListaApresentacao.empty()));
			}

			JPanel vencedor = painelTexto();
			JLabel destaque = new JLabel(vencedores.isEmpty()
					? "Sem vencedor"
					: vencedores.size() == 1
						? "Vencedor: " + nome(modelo, vencedores.get(0))
						: "Vencedores conjuntos: " + nomes(modelo, vencedores),
					SwingConstants.CENTER);
			destaque.setFont(EstiloComercioPorto.fonte(Font.BOLD, 18f));
			destaque.setForeground(EstiloComercioPorto.OURO_CLARO);
			vencedor.add(destaque);
			conteudo.add(vencedor);

			adicionarTexto("Condição: " + (condicao.isBlank() ? "Encerramento" : condicao));
			if (!motivo.isBlank()) {
				adicionarTexto("Motivo: " + motivo);
			}
			if (!desempate.isBlank()) {
				adicionarTexto("Desempate: " + desempate);
			}
			if (rodada > 0) {
				adicionarTexto("Rodada: " + rodada);
			}
			if (meta > 0) {
				adicionarTexto("Meta: " + meta + " glórias");
			}

			Map<String, List<ObjetoApresentacao>> glorias = gloriasPorJogador(
					publica.getArray("gloriaCausas").orElse(ListaApresentacao.empty()));
			ListaApresentacao pontuacoes = resultado.getArray("pontuacoes")
					.orElse(ListaApresentacao.empty());
			for (ValorApresentacao valor : pontuacoes.values()) {
				if (!(valor instanceof ObjetoApresentacao pontuacao)) {
					continue;
				}
				String jogador = pontuacao.getString("jogador").orElse("");
				String tituloJogador = nome(modelo, jogador);
				JPanel painelJogador = painelTexto();
				painelJogador.setLayout(new GridLayout(0, 1, 4, 4));
				JLabel cabecalho = new JLabel(tituloJogador);
				cabecalho.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
				cabecalho.setForeground(EstiloComercioPorto.OURO_CLARO);
				painelJogador.add(cabecalho);

				int publicaGloria = inteiro(pontuacao, "gloriaPublica");
				int ouro = inteiro(pontuacao, "ouroEnterrado");
				int secretos = inteiro(pontuacao, "pontosSecretos");
				int total = inteiro(pontuacao, "pontosTotais");
				painelJogador.add(new JLabel("Glória pública: " + publicaGloria
						+ " | Ouro enterrado: " + ouro
						+ " | Pontos secretos: " + secretos
						+ " | Total: " + total));

				List<ObjetoApresentacao> causas = glorias.getOrDefault(jogador, List.of());
				painelJogador.add(new JLabel("Glórias obtidas: " + causas.size()));
				if (causas.isEmpty()) {
					painelJogador.add(new JLabel("Nenhuma glória registrada."));
				} else {
					for (ObjetoApresentacao causa : causas) {
						String descricao = causa.getString("descricao")
								.orElse(causa.getString("motivo").orElse("Glória"));
						int acumulada = inteiro(causa, "gloriaPublica");
						boolean carta = causa.getBoolean("cartaConcedida").orElse(false);
						painelJogador.add(new JLabel("• " + descricao
								+ " — acumulada " + acumulada
								+ (carta ? " | carta de glória recebida" : "")));
					}
				}
				conteudo.add(painelJogador);
			}
		}
		conteudo.revalidate();
		conteudo.repaint();
	}

	private void adicionarTexto(String texto) {
		JPanel painel = painelTexto();
		painel.add(new JLabel(texto));
		conteudo.add(painel);
	}

	private JPanel painelTexto() {
		JPanel painel = new JPanel();
		painel.setOpaque(true);
		painel.setBackground(new Color(248, 239, 213));
		painel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(154, 119, 69)),
				BorderFactory.createEmptyBorder(10, 12, 10, 12)));
		painel.setPreferredSize(new Dimension(500, 52));
		return painel;
	}

	private static Map<String, List<ObjetoApresentacao>> gloriasPorJogador(ListaApresentacao valores) {
		Map<String, List<ObjetoApresentacao>> porJogador = new LinkedHashMap<>();
		for (ValorApresentacao valor : valores.values()) {
			if (!(valor instanceof ObjetoApresentacao causa)) {
				continue;
		}
			String jogador = causa.getString("jogador").orElse("");
			porJogador.computeIfAbsent(jogador, chave -> new ArrayList<>()).add(causa);
		}
		return porJogador;
	}

	private static List<String> textos(ListaApresentacao valores) {
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : valores.values()) {
			if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao texto) {
				textos.add(texto.value());
			}
		}
		return textos;
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		return objeto.getNumber(chave).map(numero -> numero.intValue()).orElse(0);
	}

	private static String nome(ModeloPartida modelo, String jogador) {
		if (jogador == null || jogador.isBlank()) {
			return "";
		}
		String nome = modelo.nomesJogadores().get(jogador);
		return nome == null || nome.isBlank() ? jogador : nome;
	}

	private static String nomes(ModeloPartida modelo, List<String> jogadores) {
		List<String> nomes = new ArrayList<>();
		for (String jogador : jogadores) {
			nomes.add(nome(modelo, jogador));
		}
		return String.join(", ", nomes);
	}
}
