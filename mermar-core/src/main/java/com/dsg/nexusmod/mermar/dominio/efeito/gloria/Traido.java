package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoAcaoPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code TRAIDO} (CARTA-GLORIA-11).
 *
 * <p>Reage quando um jogador pirata escolhe uma ação de porto: o dono da carta
 * pode usá-la para obrigar o pirata a testar Liderança. Em sucesso a ação de
 * porto continua normalmente; em falha o pirata escolhe entre pagar 5 ouros e
 * continuar ou escapar pelo restante do turno (consumindo as ações restantes e
 * encerrando o turno). Sem 5 ouros, pagar fica indisponível com motivo e o
 * pirata é obrigado a escapar. Uso direto fora do gatilho é rejeitado com
 * {@code JANELA_INVALIDA}. Estratégia sem estado.</p>
 */
public enum Traido implements EfeitoGloria, EfeitoReacaoAcaoPorto {
	INSTANCIA;

	public static final int CUSTO_OURO = 5;
	public static final String OPCAO_PAGAR = "PAGAR_5_OUROS";
	public static final String OPCAO_ESCAPAR = "ESCAPAR";
	private static final String NOME_CARTA_PADRAO = "Traído";

	/**
	 * Rejeita o uso direto da carta fora do gatilho de ação de porto de um
	 * jogador pirata.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria)
						+ " só pode ser usada reativamente depois que um jogador pirata escolhe uma ação de porto");
	}

	@Override
	public boolean reageA(ContextoEfeitoGloria contexto, String donoId, String alvoId, Gloria gloria) {
		return contexto != null && !Objects.equals(donoId, alvoId) && contexto.ehPirata(alvoId);
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			String portoId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		String local = portoId == null || portoId.isBlank() ? "" : " em " + portoId;
		return nome + ": " + alvoId + " é um jogador pirata e escolheu uma ação de porto" + local
				+ ". Usar a carta descarta-a e obriga " + alvoId + " a testar Liderança; em sucesso a ação "
				+ "continua normalmente, em falha " + alvoId
				+ " escolhe pagar 5 ouros e continuar ou escapar pelo restante do turno "
				+ "(consumindo as ações restantes e encerrando o turno). Recusar mantém a carta na mão.";
	}

	@Override
	public Resultado aplicar(ContextoEfeitoGloria contexto, String donoId, String alvoId, long sequencia,
			String portoId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		if (!contexto.ehPirata(alvoId)) {
			throw contexto.rejeitar(donoId, sequencia, RegraJogoException.ALVO_INVALIDO,
					nome + " exige um jogador pirata como alvo");
		}
		TestePericia teste = contexto.executarTestePericia(alvoId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson extraBase = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("porto", portoId == null ? "" : portoId)
				.put("teste", teste.paraJson())
				.put("ouroPago", BigDecimal.ZERO)
				.put("escapou", false)
				.put("turnoEncerrado", false)
				.build();
		if (teste.sucesso()) {
			return new Resultado(nome + ": " + alvoId + " passou no teste de Liderança ("
					+ teste.sucessos() + " sucesso(s)) e continua a ação de porto", extraBase, null);
		}
		String detalheTeste = nome + ": " + alvoId + " falhou no teste de Liderança ("
				+ teste.sucessos() + " sucesso(s), resultado FALHA)";
		int ouro = contexto.ouroDe(alvoId);
		List<String> opcoes = new ArrayList<>();
		Map<String, String> indisponiveis = new LinkedHashMap<>();
		String descricao;
		if (ouro >= CUSTO_OURO) {
			opcoes.add(OPCAO_PAGAR);
			opcoes.add(OPCAO_ESCAPAR);
			descricao = nome + ": o teste de Liderança de " + alvoId
					+ " falhou. Escolha \"Pagar 5 ouros e continuar a ação de porto\" ou "
					+ "\"Escapar pelo restante do turno\": pagar 5 ouros debita 5 ouros e mantém a ação "
					+ "de porto; escapar consome as ações restantes e encerra o turno.";
		} else {
			String opcaoIndisponivel = EfeitoReacaoAcaoPorto.opcaoIndisponivel(OPCAO_PAGAR);
			String motivo = "Pagar 5 ouros exige 5 ouros; você possui " + ouro + " ouro(s). "
					+ "Sem saldo suficiente, você é obrigado a escapar e encerrar o turno.";
			opcoes.add(opcaoIndisponivel);
			opcoes.add(OPCAO_ESCAPAR);
			indisponiveis.put(opcaoIndisponivel, motivo);
			descricao = nome + ": o teste de Liderança de " + alvoId + " falhou, mas pagar 5 ouros está "
					+ "indisponível (" + motivo + ") A única opção é escapar pelo restante do turno, "
					+ "consumindo as ações restantes e encerrando o turno.";
		}
		return new Resultado(detalheTeste, extraBase,
				new EfeitoReacaoAcaoPorto.Escolha(descricao, opcoes, indisponiveis));
	}

	@Override
	public ResultadoEscolha aplicarEscolha(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			long sequencia, String portoId, Gloria gloria, String opcao) {
		String nome = nomeCarta(gloria);
		String escolha = opcao == null ? "" : opcao.trim();
		String opcaoIndisponivel = EfeitoReacaoAcaoPorto.opcaoIndisponivel(OPCAO_PAGAR);
		if (OPCAO_PAGAR.equals(escolha) || opcaoIndisponivel.equals(escolha)) {
			int ouro = contexto.ouroDe(alvoId);
			if (opcaoIndisponivel.equals(escolha) || ouro < CUSTO_OURO) {
				return resultadoEscapar(alvoId, portoId,
						"pagamento de 5 ouros indisponível (possui " + ouro + " ouro(s)); obrigado a escapar");
			}
			contexto.definirOuro(alvoId, ouro - CUSTO_OURO);
			return new ResultadoEscolha("pagou 5 ouros e continua a ação de porto",
					ObjetoJson.builder()
							.put("alvo", alvoId)
							.put("porto", portoId == null ? "" : portoId)
							.put("ouroPago", BigDecimal.valueOf(CUSTO_OURO))
							.put("escapou", false)
							.put("turnoEncerrado", false)
							.build(),
					false);
		}
		if (OPCAO_ESCAPAR.equals(escolha)) {
			return resultadoEscapar(alvoId, portoId, "escapou pelo restante do turno");
		}
		throw contexto.rejeitar(alvoId, sequencia, RegraJogoException.DECISAO_INVALIDA,
				"Opção inválida para " + nome + ": " + escolha);
	}

	private static ResultadoEscolha resultadoEscapar(String alvoId, String portoId, String motivo) {
		return new ResultadoEscolha(
				motivo + "; ações restantes consumidas e turno encerrado",
				ObjetoJson.builder()
						.put("alvo", alvoId)
						.put("porto", portoId == null ? "" : portoId)
						.put("ouroPago", BigDecimal.ZERO)
						.put("escapou", true)
						.put("turnoEncerrado", true)
						.build(),
				true);
	}
}
