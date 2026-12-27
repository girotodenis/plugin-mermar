package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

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
	 * Incrementa a versão da partida para invalidar visões em cache.
	 */
	void incrementarVersao();
}
