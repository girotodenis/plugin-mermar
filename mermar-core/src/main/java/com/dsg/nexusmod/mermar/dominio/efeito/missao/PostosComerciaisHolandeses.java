package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Postos comerciais holandeses"
 * ({@code POSTOS_COMERCIAIS_HOLANDESES}): estabelecer postos em portos não
 * holandeses a partir de Curaçao (P12).
 *
 * <p>Estratégia sem estado; o conjunto de portos com postos fica no agregado
 * ({@code portosMissao}). {@link #progresso} valida que o porto existe e não é
 * holandês, que o total ainda não atingiu {@code postos} (padrão 4) e que o
 * porto ainda não tem posto; exige atividade de missão não usada, executa
 * teste de {@code INFLUENCIA} (contexto {@code MISSAO:<id>:POSTO}), consome a
 * atividade e, em sucesso, registra o posto e paga {@code valor-por-posto}
 * (padrão 0, nunca negativo). A conclusão em P12 exige todos os {@code postos}
 * e paga 20 ouros do catálogo. Os detalhes privados expõem postos
 * estabelecidos, necessários e a lista de portos.</p>
 */
public enum PostosComerciaisHolandeses implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Estabelece um posto comercial no porto informado mediante teste de
	 * Influência.
	 *
	 * <p>Ordem: validações de porto/limite/duplicidade, exigência de atividade
	 * de missão livre, execução do teste de Influência, consumo da atividade de
	 * missão (mesmo em falha) e, em sucesso, registro do posto e crédito de
	 * {@code valor-por-posto} ouros.</p>
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que progride a missão
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missao missão com {@code postos} e {@code valor-por-posto}
	 * @param portoId porto onde o posto será estabelecido
	 * @return resultado sempre presente com o teste, ouro recebido e contagem
	 *         de postos (estabelecidos/necessários)
	 * @throws RegraJogoException com {@code MISSAO_PORTO_INVALIDO} para porto
	 *         inexistente/holandês e {@code MISSAO_INDISPONIVEL} quando o
	 *         limite foi atingido ou o porto já tem posto
	 */
	@Override
	public Optional<ResultadoProgresso> progresso(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, Missao missao, String portoId) {
		Porto porto = contexto.porto(portoId).orElse(null);
		if (porto == null || porto.nacao() == Nacao.HOLANDA) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Postos comerciais só podem ser estabelecidos em portos não holandeses");
		}
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		int necessarios = missao.parametroInteiro("postos", 4);
		if (portos.size() >= necessarios) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Todos os postos já foram estabelecidos; conclua a missão em "
							+ missao.localConclusao().orElse(""));
		}
		if (portos.contains(portoId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Já existe um posto comercial neste porto");
		}
		contexto.exigirAtividadeMissaoNaoUsada(jogadorId, sequencia);
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA,
				"MISSAO:" + missao.id() + ":POSTO");
		contexto.registrarAtividadeMissao(jogadorId);
		int ouroRecebido = 0;
		if (teste.sucesso()) {
			contexto.adicionarPostoMissao(jogadorId, missao.id(), portoId);
			ouroRecebido = Math.max(0, missao.parametroInteiro("valor-por-posto", 0));
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + ouroRecebido);
		}
		return Optional.of(new ResultadoProgresso(teste, ouroRecebido,
				contexto.portosMissao(jogadorId, missao.id()).size(), necessarios));
	}

	/**
	 * Exige que todos os {@code postos} (padrão 4) tenham sido estabelecidos
	 * antes de concluir a missão.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão com o parâmetro {@code postos}
	 * @param portoId porto de conclusão
	 * @throws RegraJogoException com {@code MISSAO_INDISPONIVEL} quando há
	 *         menos postos que o necessário
	 */
	@Override
	public void validarConclusaoPorto(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao, String portoId) {
		int necessarios = missao.parametroInteiro("postos", 4);
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		if (portos.size() < necessarios) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Missão " + missaoId + ": estabeleça " + necessarios + " postos antes de concluir ("
							+ portos.size() + " estabelecidos)");
		}
	}

	/**
	 * Inclui o campo {@code postos} com a quantidade necessária na conclusão.
	 *
	 * @param builder construtor JSON de saída
	 * @param missao missão com o parâmetro {@code postos}
	 */
	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("postos", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)));
	}

	/**
	 * Indica que a missão expõe detalhes privados de progresso.
	 *
	 * @return sempre {@code true}
	 */
	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	/**
	 * Adiciona {@code postosEstabelecidos}, {@code postosNecessarios} e
	 * {@code portosComPostos} ao JSON privado da missão.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param builder construtor JSON de saída
	 */
	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		builder.put("postosEstabelecidos", BigDecimal.valueOf(portos.size()))
				.put("postosNecessarios", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)))
				.putStrings("portosComPostos", List.copyOf(portos));
	}
}
