package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;

/**
 * Tela final pública com vencedores, condição/motivo/desempate, meta,
 * pontuação de todos e o detalhamento das glórias apenas do(s) vencedor(es)
 * (glórias públicas com rodada, origem dos pontos ocultos por rodada e rodada
 * da declaração), lido de {@code resultado.detalhesVencedores}.
 */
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

			Map<String, ObjetoApresentacao> pontuacoes = pontuacoesPorJogador(resultado);
			Map<String, ObjetoApresentacao> detalhes = detalhesVencedores(resultado, publica);
			Set<String> exibidos = new LinkedHashSet<>();
			for (Map.Entry<String, ObjetoApresentacao> entrada : pontuacoes.entrySet()) {
				String jogador = entrada.getKey();
				exibidos.add(jogador);
				conteudo.add(painelJogador(modelo, jogador, entrada.getValue(), detalhes.get(jogador)));
			}
			for (Map.Entry<String, ObjetoApresentacao> entrada : detalhes.entrySet()) {
				if (exibidos.add(entrada.getKey())) {
					conteudo.add(painelJogador(modelo, entrada.getKey(), null, entrada.getValue()));
				}
			}
		}
		conteudo.revalidate();
		conteudo.repaint();
	}

	private JPanel painelJogador(ModeloPartida modelo, String jogador, ObjetoApresentacao pontuacao,
			ObjetoApresentacao detalhe) {
		JPanel painelJogador = painelTexto();
		painelJogador.setLayout(new GridLayout(0, 1, 4, 4));
		JLabel cabecalho = new JLabel(nome(modelo, jogador));
		cabecalho.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
		cabecalho.setForeground(EstiloComercioPorto.OURO_CLARO);
		painelJogador.add(cabecalho);

		painelJogador.add(new JLabel(linhaPontuacao(pontuacao, detalhe)));
		if (detalhe != null) {
			adicionarDetalheVencedor(painelJogador, detalhe);
		}
		return painelJogador;
	}

	private static String linhaPontuacao(ObjetoApresentacao pontuacao, ObjetoApresentacao detalhe) {
		ObjetoApresentacao base = pontuacao;
		if (base == null && detalhe != null) {
			// Contrato final: pontuação do vencedor aninhada em detalhe.pontuacao;
			// sem ela, cai nos campos no nível do detalhe (tolerância a formatos antigos).
			base = detalhe.getObject("pontuacao").orElse(detalhe);
		}
		if (base == null) {
			base = ObjetoApresentacao.empty();
		}
		int publicaGloria = inteiro(base, "gloriaPublica");
		int ouro = inteiro(base, "ouroEnterrado");
		int secretos = inteiro(base, "pontosSecretos");
		int total = inteiro(base, "pontosTotais");
		return "Glória pública: " + publicaGloria
				+ " | Ouro enterrado: " + ouro
				+ " | Pontos secretos: " + secretos
				+ " | Total: " + total;
	}

	private static void adicionarDetalheVencedor(JPanel painel, ObjetoApresentacao detalhe) {
		int rodadaDeclaracao = inteiro(detalhe, "rodadaDeclaracao");
		if (rodadaDeclaracao > 0) {
			painel.add(new JLabel("Rodada da declaração: " + rodadaDeclaracao));
		}

		List<ObjetoApresentacao> glorias = objetos(detalhe, "glorias");
		painel.add(new JLabel("Glórias públicas obtidas: " + glorias.size()));
		if (glorias.isEmpty()) {
			painel.add(new JLabel("Nenhuma glória pública registrada."));
		} else {
			for (ObjetoApresentacao gloria : glorias) {
				painel.add(new JLabel("• " + textoGloria(gloria)));
			}
		}

		List<ObjetoApresentacao> movimentos = objetos(detalhe, "ouroEnterradoPorRodada",
				"ouroEnterradoMovimentos");
		painel.add(new JLabel("Ouro enterrado (origem dos pontos ocultos):"));
		if (movimentos.isEmpty()) {
			painel.add(new JLabel("Nenhum movimento de ouro enterrado registrado."));
		} else {
			for (ObjetoApresentacao movimento : movimentos) {
				painel.add(new JLabel("• " + textoMovimentoOuro(movimento)));
			}
		}
	}

	private static String textoGloria(ObjetoApresentacao gloria) {
		String descricao = gloria.getString("descricao")
				.or(() -> gloria.getString("motivo"))
				.orElse("Glória");
		int rodada = inteiro(gloria, "rodada");
		int acumulada = inteiro(gloria, "gloriaPublica");
		boolean carta = gloria.getBoolean("cartaConcedida").orElse(false);
		StringBuilder texto = new StringBuilder(descricao);
		if (rodada > 0) {
			texto.append(" — rodada ").append(rodada);
		}
		if (acumulada > 0) {
			texto.append(" | acumulada ").append(acumulada);
		}
		if (carta) {
			texto.append(" | carta de glória recebida");
		}
		return texto.toString();
	}

	private static String textoMovimentoOuro(ObjetoApresentacao movimento) {
		int rodada = inteiro(movimento, "rodada");
		// Contrato final: delta assinado (depósito positivo; retirada/gasto/sucessão
		// negativos); fallback tolerante para quantidade se o nome variar.
		int delta = movimento.getNumber("delta").map(numero -> numero.intValue())
				.orElseGet(() -> inteiro(movimento, "quantidade"));
		int totalAcumulado = inteiro(movimento, "totalAcumulado");
		StringBuilder texto = new StringBuilder();
		if (rodada > 0) {
			texto.append("Rodada ").append(rodada).append(": ");
		}
		texto.append(delta > 0 ? "+" + delta : String.valueOf(delta)).append(" de ouro enterrado");
		texto.append(" (total acumulado: ").append(totalAcumulado).append(")");
		return texto.toString();
	}

	private static Map<String, ObjetoApresentacao> pontuacoesPorJogador(ObjetoApresentacao resultado) {
		Map<String, ObjetoApresentacao> porJogador = new LinkedHashMap<>();
		for (ObjetoApresentacao pontuacao : objetos(resultado, "pontuacoes")) {
			String jogador = pontuacao.getString("jogador")
					.or(() -> pontuacao.getString("jogadorId")).orElse("");
			if (!jogador.isBlank()) {
				porJogador.put(jogador, pontuacao);
			}
		}
		return porJogador;
	}

	private static Map<String, ObjetoApresentacao> detalhesVencedores(ObjetoApresentacao resultado,
			ObjetoApresentacao publica) {
		List<ObjetoApresentacao> detalhes = objetos(resultado, "detalhesVencedores");
		if (detalhes.isEmpty()) {
			detalhes = objetos(publica, "detalhesVencedores");
		}
		Map<String, ObjetoApresentacao> porJogador = new LinkedHashMap<>();
		for (ObjetoApresentacao detalhe : detalhes) {
			String jogador = detalhe.getString("jogador")
					.or(() -> detalhe.getString("jogadorId")).orElse("");
			if (!jogador.isBlank()) {
				porJogador.put(jogador, detalhe);
			}
		}
		return porJogador;
	}

	private static List<ObjetoApresentacao> objetos(ObjetoApresentacao objeto, String... chaves) {
		for (String chave : chaves) {
			List<ObjetoApresentacao> lista = new ArrayList<>();
			objeto.getArray(chave).ifPresent(array -> {
				for (ValorApresentacao valor : array.values()) {
					if (valor instanceof ObjetoApresentacao item) {
						lista.add(item);
					}
				}
			});
			if (!lista.isEmpty()) {
				return lista;
			}
		}
		return List.of();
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

	private static List<String> textos(ListaApresentacao valores) {
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : valores.values()) {
			if (valor instanceof TextoApresentacao texto) {
				textos.add(texto.value());
			} else if (valor != null && !(valor instanceof ObjetoApresentacao)) {
				String id = String.valueOf(valor.toJavaObject());
				if (!id.isBlank() && !"null".equals(id)) {
					textos.add(id);
				}
			}
		}
		return textos;
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		if (objeto == null) {
			return 0;
		}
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
