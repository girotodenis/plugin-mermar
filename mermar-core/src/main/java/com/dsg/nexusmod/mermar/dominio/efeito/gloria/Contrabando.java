package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoVenda;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code CONTRABANDO} (CARTA-GLORIA-04).
 *
 * <p>Ao vender mercadorias no porto, o dono da carta é oferecido em decisão
 * para testar Influência ({@code CARTA_GLORIA}). Cada sucesso soma
 * {@code 2} ouros por carga vendida. Em falha, a venda prossegue sem bônus e,
 * depois de concluir a venda, o jogador perde o ouro ganho na venda de uma das
 * cartas vendidas (sorteada entre elas). A carta é consumida ao usar; recusar
 * mantém a carta. O uso direto fora da janela de venda é rejeitado com
 * {@code JANELA_INVALIDA}. Estratégia sem estado.</p>
 */
public enum Contrabando implements EfeitoGloria, EfeitoVenda {
	INSTANCIA;

	private static final String NOME_CARTA_PADRAO = "Contrabando";
	private static final int OUROS_POR_SUCESSO_POR_CARGA = 2;

	/**
	 * Rejeita o uso direto da carta fora da janela de venda de mercadorias.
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
				nomeCarta(gloria) + " só pode ser usada ao vender mercadorias no porto");
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Venda venda) {
		String nome = nomeCarta(gloria);
		String porto = nomePorto(contexto, venda.portoId());
		return nome + ": você vendeu " + venda.cargasVendidas() + " carga(s)"
				+ (porto.isBlank() ? "" : " em " + porto)
				+ ". Usar a carta descarta-a e testa Influência; cada sucesso soma "
				+ OUROS_POR_SUCESSO_POR_CARGA + " ouros por carga vendida. Em falha, a venda prossegue "
				+ "sem bônus e você perde o ouro ganho na venda de uma das cartas vendidas "
				+ "(sorteada entre elas). Recusar mantém a carta na mão.";
	}

	/**
	 * Executa o teste de Influência e aplica bônus de venda ou o ouro perdido da
	 * carga sorteada, atualizando o ouro do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param venda     instantâneo da venda concluída
	 * @return resultado com detalhe legível e extra estruturado
	 */
	@Override
	public Resultado aplicar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Venda venda) {
		String nome = nomeCarta(gloria);
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		if (teste.sucesso()) {
			int bonus = OUROS_POR_SUCESSO_POR_CARGA * teste.sucessos() * venda.cargasVendidas();
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + bonus);
			ObjetoJson extra = ObjetoJson.builder()
					.put("teste", teste.paraJson())
					.put("sucessos", BigDecimal.valueOf(teste.sucessos()))
					.put("bonusContrabando", BigDecimal.valueOf(bonus))
					.put("ouroPerdido", BigDecimal.ZERO)
					.put("cargaPerdida", "")
					.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
					.build();
			String detalhe = nome + ": teste de Influência aprovado (" + teste.sucessos()
					+ " sucesso(s)); +" + bonus + " ouros (" + OUROS_POR_SUCESSO_POR_CARGA
					+ " ouros por sucesso × " + venda.cargasVendidas() + " carga(s) vendida(s))";
			return new Resultado(detalhe, extra);
		}
		ItemVenda escolhida = null;
		int ouroPerdido = 0;
		int cargas = venda.cargasVendidas();
		if (cargas > 0) {
			int indice = contexto.proximoInt(cargas);
			escolhida = venda.itens().get(Math.max(0, Math.min(indice, cargas - 1)));
			ouroPerdido = escolhida.valorOuros();
			if (ouroPerdido > 0) {
				contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) - ouroPerdido);
			}
		}
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("sucessos", BigDecimal.valueOf(teste.sucessos()))
				.put("bonusContrabando", BigDecimal.ZERO)
				.put("ouroPerdido", BigDecimal.valueOf(ouroPerdido))
				.put("cargaPerdida", escolhida == null ? "" : escolhida.cargaId())
				.put("ouro", BigDecimal.valueOf(contexto.ouroDe(jogadorId)))
				.build();
		String detalhe = nome + ": teste de Influência falhou (" + teste.sucessos()
				+ " sucesso(s)); venda mantida sem bônus"
				+ (escolhida == null || ouroPerdido <= 0 ? ""
						: "; perdeu " + ouroPerdido + " ouros da venda da carga "
								+ escolhida.cargaId());
		return new Resultado(detalhe, extra);
	}

	private static String nomePorto(ContextoEfeitoGloria contexto, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "";
		}
		return contexto.porto(portoId).map(Porto::nome).map(String::trim)
				.filter(nome -> !nome.isEmpty()).orElse(portoId);
	}
}
