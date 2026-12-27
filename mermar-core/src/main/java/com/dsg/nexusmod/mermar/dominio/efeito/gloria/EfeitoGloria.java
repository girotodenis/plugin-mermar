package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Estratégia de resolução de uma carta GLÓRIA ou de uma capacidade relacionada.
 *
 * <p>Cada implementação é um enum sem estado com instância única
 * ({@code INSTANCIA}) registrada em {@code RegistroEfeitos.PADRAO.gloria()} pelo
 * código de efeito da carta ({@code EfeitoCarta}). O contrato recebe o
 * {@link ContextoEfeitoGloria} — que isola toda a mutação do agregado — o jogador
 * dono da carta, a sequência de resolução e a própria {@link Gloria}.</p>
 *
 * <p>Regras gerais:</p>
 * <ul>
 *   <li>rejeições de regra usam {@link ContextoEfeitoGloria#rejeitar(String, long, String, String)}
 *       com o código de {@code RegraJogoException} apropriado;</li>
 *   <li>quando a carta exige escolha do jogador, a estratégia solicita a decisão
 *       via {@link ContextoEfeitoGloria#solicitarEscolhaGloria} e devolve
 *       {@code escolhaPendente=true}; a continuação chega por
 *       {@link #aplicarEscolha(ContextoEfeitoGloria, String, Gloria, String, DadosEscolhaGloria)};</li>
 *   <li>capacidades passivas de combate/ataque mercante são declaradas por
 *       interfaces adicionais (como {@code EfeitoCombate} e
 *       {@code EfeitoAtaqueMercante}) e consultadas pelo fluxo da partida antes
 *       de aplicar o efeito.</li>
 * </ul>
 */
public interface EfeitoGloria extends RegistroEfeitos.EstrategiaEfeito {

	/**
	 * Aplica o efeito da carta GLÓRIA no contexto informado.
	 *
	 * @param contexto   contrato de leitura e mutação do estado da partida
	 * @param jogadorId  identificador do jogador que ativou a carta
	 * @param sequencia  sequência da carta/decisão em uso, usada em rejeições e escolhas
	 * @param gloria     carta de glória avaliada (código, contexto de uso e pendências)
	 * @return resultado com detalhe, escolha pendente e dados extras de auditoria
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException quando uma
	 *         pré-condição de regra é violada (turno, ouro, alvo, tabuleiro etc.)
	 */
	ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia, Gloria gloria);

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias. */
	default ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, JogadorId jogadorId, long sequencia,
			Gloria gloria) {
		return aplicar(contexto, jogadorId.value(), sequencia, gloria);
	}

	/**
	 * Continua a resolução de uma carta que abriu escolha pendente.
	 *
	 * <p>A implementação padrão rejeita a chamada: somente estratégias que
	 * solicitaram escolha devem sobrescrever este método. A opção escolhida é um
	 * dos valores previamente enviados em {@code solicitarEscolhaGloria}.</p>
	 *
	 * @param contexto  contrato de leitura e mutação do estado da partida
	 * @param jogadorId identificador do jogador que resolve a escolha
	 * @param gloria    carta de glória em resolução
	 * @param opcao     opção escolhida pelo jogador
	 * @param dados     dados auxiliares da decisão (rumores, especificadores etc.)
	 * @return detalhe textual do resultado da escolha
	 * @throws UnsupportedOperationException se a estratégia não possui escolha pendente
	 */
	default String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		throw new UnsupportedOperationException(
				"Efeito de glória sem escolha pendente: " + gloria.efeitoCodigo());
	}

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias. */
	default String aplicarEscolha(ContextoEfeitoGloria contexto, JogadorId jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		return aplicarEscolha(contexto, jogadorId.value(), gloria, opcao, dados);
	}
}
