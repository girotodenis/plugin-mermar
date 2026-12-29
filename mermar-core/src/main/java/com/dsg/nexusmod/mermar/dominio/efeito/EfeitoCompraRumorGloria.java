package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Rumor;

/**
 * Capacidade opcional de cartas de GLÓRIA que oferecem comprar um rumor na
 * janela pós-vitória ou ao receber a carta (ex.: Interrogar).
 *
 * <p>A capacidade concentra custo, validação de pré-requisitos, compra e
 * escolha entre o rumor atual e o novo; o orquestrador apenas abre as decisões
 * tipadas, consome a carta e registra o resultado. Estratégias são sem
 * estado.</p>
 */
public interface EfeitoCompraRumorGloria {

	/** Opção para confirmar a compra do rumor. */
	String OPCAO_COMPRAR = "COMPRAR";

	/**
	 * Motivo pelo qual a compra não pode ser feita (código de regra e texto
	 * legível).
	 */
	record Impedimento(String codigo, String mensagem) {

		public Impedimento {
			Objects.requireNonNull(codigo, "código é obrigatório");
			Objects.requireNonNull(mensagem, "mensagem é obrigatória");
		}
	}

	/**
	 * Resultado da compra do rumor.
	 *
	 * @param novo                rumor comprado do baralho
	 * @param atuais              rumores secretos atuais do jogador
	 * @param limite              limite de rumores secretos do jogador
	 * @param escolhaPendente     se exige escolha entre atual e novo
	 * @param conservarEscolhido  quando há escolha, indica se ela é "qual
	 *                            conservar" (limite 1) ou "qual descartar"
	 * @param detalhe             detalhe da compra já concluída (sem escolha)
	 */
	record CompraRumor(Rumor novo, List<Rumor> atuais, int limite, boolean escolhaPendente,
			boolean conservarEscolhido, String detalhe) {

		public CompraRumor {
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
			atuais = List.copyOf(Objects.requireNonNullElse(atuais, List.of()));
			if (limite < 0) {
				throw new IllegalArgumentException("Limite de rumores inválido: " + limite);
			}
			if (detalhe == null) {
				detalhe = "";
			}
		}
	}

	/**
	 * Custo em ouro para comprar o rumor.
	 *
	 * @param gloria carta de glória avaliada
	 * @return custo em ouro
	 */
	int custoCompra(Gloria gloria);

	/**
	 * Verifica os pré-requisitos da compra (preparação, baralho, ouro e limite
	 * de rumores).
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return impedimento com código e motivo, ou {@code null} se disponível
	 */
	Impedimento impedimento(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Valida os pré-requisitos e executa a compra: debita o ouro, retira a carta
	 * do baralho de rumores e entrega o rumor ao jogador quando não há conflito
	 * de limite. Havendo conflito, devolve {@link CompraRumor#escolhaPendente()}
	 * sem alterar os rumores atuais.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return resultado da compra
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com o motivo do
	 *         impedimento, se a compra não for possível
	 */
	CompraRumor comprar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Resolve a escolha de rumor pendente, descartando as cartas não
	 * conservadas.
	 *
	 * @param contexto            contrato de leitura/mutação do estado
	 * @param jogadorId           jogador dono da carta
	 * @param gloria              carta de glória em resolução
	 * @param atuais              rumores secretos atuais do jogador
	 * @param novo                rumor comprado
	 * @param conservarEscolhido  se a opção é o rumor a conservar; senão, o
	 *                            rumor a descartar
	 * @param opcao               id do rumor escolhido
	 * @return detalhe textual do resultado da escolha
	 */
	String resolverEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, List<Rumor> atuais,
			Rumor novo, boolean conservarEscolhido, String opcao);

	/**
	 * Descrição da oferta exibida na decisão (custo, limite e rumor atual).
	 *
	 * @param contexto  contrato de leitura do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return descrição legível
	 */
	String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Descrição da escolha pendente entre os rumores.
	 *
	 * @param atuais             rumores secretos atuais
	 * @param novo               rumor comprado
	 * @param limite             limite de rumores secretos
	 * @param conservarEscolhido se a escolha é qual conservar; senão, qual
	 *                           descartar
	 * @return descrição legível
	 */
	String descricaoEscolha(List<Rumor> atuais, Rumor novo, int limite, boolean conservarEscolhido);
}
