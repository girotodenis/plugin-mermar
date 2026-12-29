package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Capacidade opcional das cartas de GLÓRIA que reagem quando outro jogador
 * escolhe uma ação de porto (ex.: Traído).
 *
 * <p>O fluxo de abertura da ação de porto consulta o registro de GLÓRIA por
 * esta interface, oferece a decisão tipada ao dono da carta e, ao confirmar,
 * consome a carta e aplica a reação. A reação pode abrir uma escolha para o
 * jogador alvo (ex.: Traído: pagar 5 ouros e continuar ou escapar pelo restante
 * do turno), devolvida em {@link Resultado#escolha()}, ou resolver o efeito
 * imediatamente (ex.: Brindem rapazes testa Liderança e pune o alvo em falha).
 * A oferta, o consumo da carta, a decisão e o encerramento do turno permanecem
 * no orquestrador; estratégias são sem estado.</p>
 */
public interface EfeitoReacaoAcaoPorto {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para confirmar o uso da carta. */
	String OPCAO_USAR = "USAR";

	/** Separador entre o código da opção e o sufixo de indisponibilidade. */
	String SEPARADOR_OPCAO = "@";

	/** Sufixo da opção exibida desabilitada quando está indisponível. */
	String SUFIXO_INDISPONIVEL = "INDISPONIVEL";

	/**
	 * Escolha apresentada ao jogador alvo depois de a carta ser confirmada pelo
	 * dono (ex.: pagar 5 ouros e continuar ou escapar).
	 *
	 * @param descricao            texto legível da escolha
	 * @param opcoes               lista ordenada de opções
	 * @param opcoesIndisponiveis  motivos por opção indisponível
	 */
	record Escolha(String descricao, List<String> opcoes, Map<String, String> opcoesIndisponiveis) {

		public Escolha {
			descricao = Objects.requireNonNullElse(descricao, "");
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
			LinkedHashMap<String, String> motivos = new LinkedHashMap<>();
			if (opcoesIndisponiveis != null) {
				for (Map.Entry<String, String> entrada : opcoesIndisponiveis.entrySet()) {
					if (entrada.getKey() != null && entrada.getValue() != null
							&& !entrada.getValue().isBlank()) {
						motivos.put(entrada.getKey(), entrada.getValue());
					}
				}
			}
			opcoesIndisponiveis = Collections.unmodifiableMap(motivos);
		}
	}

	/**
	 * Resultado da reação confirmada pelo dono da carta.
	 *
	 * @param detalhe  texto legível do resultado (teste e consequência)
	 * @param extra    dados extras JSON do registro de uso/resolução
	 * @param escolha  escolha pendente para o jogador alvo, ou {@code null}
	 */
	record Resultado(String detalhe, ObjetoJson extra, Escolha escolha) {

		public Resultado {
			detalhe = Objects.requireNonNullElse(detalhe, "");
			extra = extra == null ? ObjetoJson.empty() : extra;
		}

		/** Indica que a reação abriu uma escolha para o jogador alvo. */
		public boolean escolhaPendente() {
			return escolha != null;
		}
	}

	/**
	 * Resultado da escolha do jogador alvo depois da reação.
	 *
	 * @param detalhe       texto legível da consequência
	 * @param extra         dados extras JSON do registro de uso/resolução
	 * @param encerrarTurno indica que o alvo escapa e o turno deve encerrar
	 */
	record ResultadoEscolha(String detalhe, ObjetoJson extra, boolean encerrarTurno) {

		public ResultadoEscolha {
			detalhe = Objects.requireNonNullElse(detalhe, "");
			extra = extra == null ? ObjetoJson.empty() : extra;
		}
	}

	/**
	 * Indica se a carta se aplica ao jogador alvo informado. A implementação
	 * padrão reage a qualquer alvo; estratégias restringem o alvo quando a carta
	 * exige uma condição (ex.: o alvo precisa ser pirata).
	 */
	default boolean reageA(ContextoEfeitoGloria contexto, String donoId, String alvoId, Gloria gloria) {
		return true;
	}

	/** Nome legível da carta avaliada, com fallback para o nome padrão do efeito. */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? "Reação à ação de porto" : nome.trim();
	}

	/**
	 * Opções oferecidas ao dono da carta na decisão de reação.
	 *
	 * @return lista ordenada de opções
	 */
	default List<String> opcoesOferta(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			Gloria gloria) {
		return List.of(OPCAO_NAO_USAR, OPCAO_USAR);
	}

	/**
	 * Descrição legível da oferta ao dono da carta.
	 *
	 * @param contexto contrato de leitura do estado
	 * @param donoId   dono da carta que decide
	 * @param alvoId   jogador que escolheu a ação de porto
	 * @param portoId  porto da ação escolhida
	 * @param gloria   carta de glória avaliada
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			String portoId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		return nome + ": " + alvoId + " escolheu uma ação de porto"
				+ (portoId == null || portoId.isBlank() ? "" : " em " + portoId)
				+ ". Usar a carta descarta-a e aplica a reação ao alvo; recusar mantém a carta na mão.";
	}

	/**
	 * Aplica a reação confirmada pelo dono da carta.
	 *
	 * @param contexto  contrato de leitura e mutação do estado
	 * @param donoId    dono da carta
	 * @param alvoId    jogador que escolheu a ação de porto
	 * @param sequencia sequência do comando original
	 * @param portoId   porto da ação escolhida
	 * @param gloria    carta de glória em resolução
	 * @return resultado da reação, com escolha pendente quando o alvo precisa decidir
	 */
	Resultado aplicar(ContextoEfeitoGloria contexto, String donoId, String alvoId, long sequencia,
			String portoId, Gloria gloria);

	/**
	 * Aplica a escolha do jogador alvo depois da reação.
	 *
	 * @param contexto  contrato de leitura e mutação do estado
	 * @param donoId    dono da carta
	 * @param alvoId    jogador alvo que escolheu
	 * @param sequencia sequência do comando original
	 * @param portoId   porto da ação escolhida
	 * @param gloria    carta de glória em resolução
	 * @param opcao     opção escolhida pelo alvo
	 * @return consequência da escolha
	 * @throws UnsupportedOperationException quando a estratégia não possui escolha pendente
	 */
	default ResultadoEscolha aplicarEscolha(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			long sequencia, String portoId, Gloria gloria, String opcao) {
		throw new UnsupportedOperationException(
				"Efeito de reação à ação de porto sem escolha pendente: " + gloria.efeitoCodigo());
	}

	/**
	 * Monta a opção desabilitada exibida quando a opção está indisponível.
	 *
	 * @param opcao código da opção
	 * @return opção serializável com sufixo de indisponibilidade
	 */
	static String opcaoIndisponivel(String opcao) {
		return String.valueOf(opcao) + SEPARADOR_OPCAO + SUFIXO_INDISPONIVEL;
	}
}
