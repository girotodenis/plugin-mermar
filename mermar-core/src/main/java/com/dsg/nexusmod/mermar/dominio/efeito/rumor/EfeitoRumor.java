package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Contrato das estratégias de efeito da família RUMOR.
 *
 * <p>Implementações são enumerações singleton sem estado e só interagem com o
 * jogo por {@link ContextoEfeitoRumor}. O registro
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos#rumor()} associa
 * cada código de efeito à estratégia correspondente.</p>
 */
public interface EfeitoRumor {

	/**
	 * Aplica o efeito imediato do rumor verdadeiro.
	 *
	 * <p>Efeitos com decisão registram a janela via
	 * {@code ContextoEfeitoRumor.solicitarEscolhaRumor} e devolvem
	 * {@link ResultadoEfeitoRumor} com {@code escolhaPendente = true}; a opção
	 * escolhida chega depois em {@link #aplicarEscolha}.</p>
	 *
	 * @param contexto contexto de operações de RUMOR
	 * @param jogadorId jogador dono do rumor (D-011)
	 * @param rumor rumor em resolução
	 * @return resultado com detalhe, pendência de escolha e ouro recebido pela
	 * estratégia
	 */
	ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor);

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias (D-011). */
	default ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, JogadorId jogadorId, Rumor rumor) {
		return aplicar(contexto, jogadorId.value(), rumor);
	}

	/**
	 * Conclui a escolha de um efeito que abriu decisão pendente. A implementação
	 * padrão rejeita quando o efeito não tem escolha.
	 *
	 * @param contexto contexto de operações de RUMOR
	 * @param jogadorId jogador que escolheu
	 * @param rumor rumor em resolução
	 * @param opcao opção escolhida entre as oferecidas
	 * @param dados dados salvos na decisão (ex.: cartas desenhadas)
	 * @return texto de resolução da escolha
	 * @throws UnsupportedOperationException se o efeito não possui escolha
	 * pendente
	 */
	default String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		throw new UnsupportedOperationException(
				"Efeito de rumor sem escolha pendente: " + rumor.efeitoCodigo());
	}

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias (D-011). */
	default String aplicarEscolha(ContextoEfeitoRumor contexto, JogadorId jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		return aplicarEscolha(contexto, jogadorId.value(), rumor, opcao, dados);
	}
}
