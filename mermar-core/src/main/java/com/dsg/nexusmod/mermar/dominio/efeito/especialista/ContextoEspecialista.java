package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Operações mínimas dos passivos de especialista sobre o estado da partida.
 *
 * <p>Implementado pelo adaptador do agregado; permite ler e reparar dano,
 * registrar eventos/mensagens e sinalizar alteração de versão sem expor
 * {@code Partida}.</p>
 */
public interface ContextoEspecialista {

	/**
	 * Dano acumulado atual em um local de impacto do navio.
	 *
	 * @param jogadorId id do jogador
	 * @param local local de impacto
	 * @return pontos de dano atuais (0 quando sem dano)
	 */
	int dano(String jogadorId, LocalImpacto local);

	/**
	 * Aplica um delta de dano ao local; valor negativo repara.
	 *
	 * @param jogadorId id do jogador
	 * @param local local de impacto
	 * @param delta variação de dano (ex.: {@code -1} para reparar)
	 */
	void aplicarDano(String jogadorId, LocalImpacto local, int delta);

	/**
	 * Registra um evento público no histórico da partida.
	 *
	 * @param jogadorId jogador relacionado ao evento
	 * @param tipo tipo/categoria do evento (ex.: {@code ESPECIALISTA})
	 * @param detalhe descrição pública
	 */
	void registrarEventoPublico(String jogadorId, String tipo, String detalhe);

	/**
	 * Registra uma mensagem privada ao jogador.
	 *
	 * @param jogadorId destinatário
	 * @param detalhe texto da mensagem
	 */
	void registrarMensagemPrivada(String jogadorId, String detalhe);

	/**
	 * Tripulação atual do navio do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return tripulação atual (0 quando ausente)
	 */
	int tripulacaoAtual(String jogadorId);

	/**
	 * Capacidade máxima de tripulação do navio do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return tripulação máxima do navio (0 quando não há navio)
	 */
	int tripulacaoMaxima(String jogadorId);

	/**
	 * Recupera tripulantes até a capacidade máxima do navio do jogador,
	 * sincronizando o dano de tripulação.
	 *
	 * @param jogadorId id do jogador
	 * @param quantidade tripulantes a recuperar
	 * @return quantidade efetivamente recuperada
	 */
	int recuperarTripulacao(String jogadorId, int quantidade);

	/**
	 * Executa e registra um teste de Liderança do jogador no contexto informado.
	 *
	 * @param jogadorId id do jogador
	 * @param contexto contexto do teste para auditoria
	 * @return teste de Liderança executado
	 */
	TestePericia executarTesteLideranca(String jogadorId, String contexto);

	/**
	 * Incrementa a versão da partida para invalidar visões em cache.
	 */
	void incrementarVersao();
}
