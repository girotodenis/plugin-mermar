package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code MOTIM} (CARTA-GLORIA-05 e 09).
 *
 * <p>Após receber ao menos {@value #LIMIAR_OURO_BASE} ouros de ouro base por
 * venda no porto ou saque de ataque mercante, o dono da carta escolhe pagar
 * {@value #CUSTO_PAGAR} ouros (encerrando o motim) ou testar Liderança
 * ({@code CARTA_GLORIA}). Em sucesso não há pagamento; em falha deve pagar
 * {@value #CUSTO_FALHA} ouros ou, sem saldo suficiente, o capitão morre
 * (podendo consumir a proteção de {@code SOBREVIVENTE} no fluxo externo).
 * Sem ouro para pagar a escolha de 5, o capitão também morre. A carta é
 * consumida ao confirmar a decisão; o uso direto fora do gatilho é rejeitado
 * com {@code JANELA_INVALIDA}. Estratégia sem estado.</p>
 */
public enum Motim implements EfeitoGloria, EfeitoRecebimentoOuro {
	INSTANCIA;

	/** Limiar mínimo de ouro base recebido na operação para disparar a carta. */
	public static final int LIMIAR_OURO_BASE = 12;

	/** Ouro pago para encerrar o motim sem testar Liderança. */
	public static final int CUSTO_PAGAR = 5;

	/** Ouro devido em falha no teste de Liderança. */
	public static final int CUSTO_FALHA = 10;

	/** Resultado registrado quando o jogador pagou 5 ouros. */
	public static final String RESULTADO_PAGOU_5 = "PAGOU_5";

	/** Resultado registrado quando o teste de Liderança foi vencido. */
	public static final String RESULTADO_TESTE_SUCESSO = "TESTE_SUCESSO";

	/** Resultado registrado quando o jogador pagou 10 ouros após falhar. */
	public static final String RESULTADO_PAGOU_10 = "PAGOU_10";

	/** Resultado registrado quando o capitão morreu por não conseguir pagar. */
	public static final String RESULTADO_CAPITAO_MORTO = "CAPITAO_MORTO";

	/**
	 * Rejeita o uso direto da carta fora do gatilho de recebimento de ouro.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return nunca retorna; sempre lança rejeição de janela
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada após receber ao menos " + LIMIAR_OURO_BASE
						+ " ouros de ouro base por venda ou ataque mercante");
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? EfeitoRecebimentoOuro.NOME_CARTA_PADRAO : nome.trim();
	}

	@Override
	public boolean seAplica(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Recebimento recebimento) {
		return recebimento != null && recebimento.ouroBase() >= LIMIAR_OURO_BASE;
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Recebimento recebimento) {
		String nome = nomeCarta(gloria);
		int ouro = contexto == null ? 0 : contexto.ouroDe(jogadorId);
		StringBuilder texto = new StringBuilder()
				.append(nome).append(": você recebeu ").append(recebimento.ouroBase())
				.append(" ouros de ouro base por ").append(recebimento.origem().rotulo())
				.append(". Escolha pagar ").append(CUSTO_PAGAR)
				.append(" ouros para encerrar ou testar Liderança: em sucesso não paga; em falha paga ")
				.append(CUSTO_FALHA).append(" ouros ou morre. A carta será descartada.");
		if (ouro < CUSTO_PAGAR) {
			texto.append(" Você possui ").append(ouro).append(" ouro(s): sem ouro suficiente para pagar (")
					.append(CUSTO_PAGAR).append(" ou ").append(CUSTO_FALHA)
					.append("), o capitão morre.");
		} else if (ouro < CUSTO_FALHA) {
			texto.append(" Você possui ").append(ouro).append(" ouro(s): se falhar no teste e não puder pagar ")
					.append(CUSTO_FALHA).append(" ouros, o capitão morre.");
		}
		return texto.toString();
	}

	@Override
	public Resultado aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			Recebimento recebimento) {
		String nome = nomeCarta(gloria);
		String escolha = opcao == null ? "" : opcao.trim();
		if (OPCAO_PAGAR.equals(escolha)) {
			int disponivel = contexto.ouroDe(jogadorId);
			ObjetoJson.Builder extra = extraBase(recebimento)
					.put("escolha", OPCAO_PAGAR);
			if (disponivel >= CUSTO_PAGAR) {
				contexto.definirOuro(jogadorId, disponivel - CUSTO_PAGAR);
				String detalhe = nome + " (" + recebimento.origem().rotulo() + ", "
						+ recebimento.ouroBase() + " ouros de ouro base): escolheu pagar " + CUSTO_PAGAR
						+ " ouros e encerrar o motim";
				return new Resultado(detalhe, extra
						.put("resultado", RESULTADO_PAGOU_5)
						.put("ouroPago", BigDecimal.valueOf(CUSTO_PAGAR))
						.put("capitaoMorto", false)
						.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
						.build());
			}
			return morrer(contexto, jogadorId, nome, recebimento, extra,
					"escolheu pagar " + CUSTO_PAGAR + " ouros, mas não tem ouro suficiente");
		}
		if (OPCAO_TESTAR_LIDERANCA.equals(escolha)) {
			TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
			ObjetoJson.Builder extra = extraBase(recebimento)
					.put("escolha", OPCAO_TESTAR_LIDERANCA)
					.put("teste", teste.paraJson());
			if (teste.sucesso()) {
				String detalhe = nome + " (" + recebimento.origem().rotulo() + ", "
						+ recebimento.ouroBase() + " ouros de ouro base): teste de Liderança aprovado ("
						+ teste.sucessos() + " sucesso(s)); nenhum pagamento";
				return new Resultado(detalhe, extra
						.put("resultado", RESULTADO_TESTE_SUCESSO)
						.put("ouroPago", BigDecimal.ZERO)
						.put("capitaoMorto", false)
						.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
						.build());
			}
			int disponivel = contexto.ouroDe(jogadorId);
			if (disponivel >= CUSTO_FALHA) {
				contexto.definirOuro(jogadorId, disponivel - CUSTO_FALHA);
				String detalhe = nome + " (" + recebimento.origem().rotulo() + ", "
						+ recebimento.ouroBase() + " ouros de ouro base): teste de Liderança falhou ("
						+ teste.sucessos() + " sucesso(s)); pagou " + CUSTO_FALHA + " ouros";
				return new Resultado(detalhe, extra
						.put("resultado", RESULTADO_PAGOU_10)
						.put("ouroPago", BigDecimal.valueOf(CUSTO_FALHA))
						.put("capitaoMorto", false)
						.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
						.build());
			}
			return morrer(contexto, jogadorId, nome, recebimento, extra,
					"teste de Liderança falhou (" + teste.sucessos() + " sucesso(s)) e não há "
							+ CUSTO_FALHA + " ouros para pagar");
		}
		throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
				"Opção inválida para " + nome + ": " + escolha);
	}

	private static ObjetoJson.Builder extraBase(Recebimento recebimento) {
		return ObjetoJson.builder()
				.put("origem", recebimento.origem().name())
				.put("ouroBase", BigDecimal.valueOf(recebimento.ouroBase()));
	}

	private static Resultado morrer(ContextoEfeitoGloria contexto, String jogadorId, String nome,
			Recebimento recebimento, ObjetoJson.Builder extra, String motivo) {
		contexto.derrotarCapitao(jogadorId);
		String detalhe = nome + " (" + recebimento.origem().rotulo() + ", " + recebimento.ouroBase()
				+ " ouros de ouro base): " + motivo + "; capitão morreu";
		return new Resultado(detalhe, extra
				.put("resultado", RESULTADO_CAPITAO_MORTO)
				.put("ouroPago", BigDecimal.ZERO)
				.put("capitaoMorto", true)
				.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
				.build());
	}
}
