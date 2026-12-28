package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade de especialista repetir um dado de localização de impacto após um
 * acerto (ex.: Capitão atirador, CARTA-GLORIA-69/70).
 *
 * <p>A regra confirmada (D-17) é de 1 repetição por acerto — por disparo que
 * causa impacto(s) —, não por impacto nem por batalha, em canhões (ATIRAR e
 * Armas de longo alcance) e Puas. A capacidade é sem estado: a elegibilidade
 * do disparo e o uso por acerto ficam no combate naval
 * ({@code MaquinaCombateNaval}/{@code EstadoCombateNaval}), limpos ao final da
 * rodada/combate. A repetição é oferecida ao dono do especialista pelo fluxo
 * de impactos e usa decisão tipada com continuação em
 * {@code ContinuacaoDecisao}.</p>
 */
public interface EfeitoLocalImpactoEspecialista extends EstrategiaEspecialista {

	/** Opção que confirma repetir o dado de localização de impacto. */
	String OPCAO_REPETIR_LOCALIZACAO = "REPETIR_LOCALIZACAO";

	/**
	 * Indica se o especialista pode repetir a localização de impacto no contexto.
	 *
	 * @param contexto contexto de uso (combate naval, ataque mercante etc.)
	 * @return {@code true} quando a repetição é permitida nesse contexto
	 */
	boolean podeRepetirLocalImpactoEm(ContextoUso contexto);

	/**
	 * Indica se a capacidade também é oferecida em disparos das Puas, que não
	 * são dano de canhão.
	 *
	 * @return {@code true} quando o especialista aceita acertos de Puas
	 */
	boolean aceitaPuas();

	/**
	 * Rótulo curto do especialista exibido nas decisões, eventos e mensagens.
	 *
	 * @return rótulo legível do especialista
	 */
	String rotuloRepeticaoLocal();
}
