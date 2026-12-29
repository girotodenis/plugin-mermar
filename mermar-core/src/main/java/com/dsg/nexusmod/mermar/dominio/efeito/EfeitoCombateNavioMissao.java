package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;

/**
 * Capacidade opcional das missões que oferecem um navio alternativo no início
 * do combate naval do dono da missão (ex.: Reunir poder usa o primeiro NPC
 * pirata ativo na mesma zona do jogador ou em zona adjacente, chamado "Alerta
 * Pirata" na carta).
 *
 * <p>O orquestrador abre a decisão tipada no início do combate naval. Ao
 * confirmar o uso, o NPC escolhido é movido para a zona do jogador e passa a
 * ser o combatente no lugar do navio próprio (atributos, canhões, tripulação e
 * perícias do NPC). Se o navio alternativo for derrotado, o combate continua
 * com o navio próprio do jogador na mesma batalha, sem morte nem perda do
 * navio. Estratégias são sem estado.</p>
 */
public interface EfeitoCombateNavioMissao {

	/** Nome exibido do elemento de combate alternativo na carta. */
	String NOME_ALERTA_PIRATA = "Alerta Pirata";

	/** Prefixo da opção que confirma o uso do navio alternativo. */
	String PREFIXO_OPCAO_USAR = "ALERTA_PIRATA@";

	/**
	 * Instantâneo legível do navio alternativo oferecido ao jogador.
	 *
	 * @param npcId            identificador do NPC pirata escolhido
	 * @param capitao          nome do capitão do NPC
	 * @param embarcacaoRotulo rótulo legível da embarcação do NPC
	 * @param zonaId           zona atual do NPC no momento da oferta
	 */
	record Navio(String npcId, String capitao, String embarcacaoRotulo, String zonaId) {

		public Navio {
			Objects.requireNonNull(npcId, "npc é obrigatório");
			capitao = Objects.requireNonNullElse(capitao, "");
			embarcacaoRotulo = Objects.requireNonNullElse(embarcacaoRotulo, "");
			zonaId = Objects.requireNonNullElse(zonaId, "");
		}
	}

	/**
	 * Devolve o navio alternativo disponível para o jogador no início do
	 * combate naval contra o oponente informado, ou vazio quando a missão não
	 * oferece a escolha ou nenhum NPC elegível está na mesma zona ou adjacente.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa do jogador
	 * @param oponenteId participante adversário do combate (nunca é escolhido)
	 * @return navio alternativo disponível, ou vazio
	 */
	Optional<Navio> navioDisponivel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String oponenteId);

	/**
	 * Monta a descrição legível da oferta exibida na decisão de início do
	 * combate naval.
	 *
	 * @param contexto   contrato de leitura/mutação do estado
	 * @param jogadorId  jogador dono da missão
	 * @param missao     missão ativa do jogador
	 * @param navio      navio alternativo disponível
	 * @param oponenteId participante adversário do combate
	 * @return texto da oferta
	 */
	String descricaoOferta(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, Navio navio,
			String oponenteId);

	/**
	 * Ativa o navio alternativo escolhido: move o NPC para a zona do jogador e
	 * devolve o detalhe legível do uso para eventos e mensagens.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa do jogador
	 * @param navio     navio alternativo escolhido
	 * @return detalhe legível do uso
	 */
	String ativar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, Navio navio);

	/**
	 * Texto legível do desfecho quando o navio alternativo é derrotado e o
	 * combate continua com o navio próprio do jogador.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa do jogador
	 * @param npcId     identificador do NPC derrotado
	 * @return detalhe legível da derrota do navio alternativo
	 */
	String descricaoDerrota(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String npcId);

	/**
	 * Monta a opção executável que confirma o uso do navio alternativo.
	 *
	 * @param npcId identificador do NPC escolhido
	 * @return opção serializável
	 */
	static String opcaoUsar(String npcId) {
		return PREFIXO_OPCAO_USAR + (npcId == null ? "" : npcId);
	}
}
