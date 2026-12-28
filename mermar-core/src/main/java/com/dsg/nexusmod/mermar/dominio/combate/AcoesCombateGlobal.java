package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Porta de efeitos globais consultados/aplicados durante o combate naval:
 * testes, glória, habilidades, casco reforçado, eventos, abordagem e registro
 * dos impactos resolvidos.
 */
public interface AcoesCombateGlobal {

	Dado dado();

	String proximoTesteId();

	void registrarTestePericia(TestePericia teste);

	List<String> cartasGloriaRerrolarNavegacao(String jogadorId);

	/**
	 * Lista as cartas em mão do jogador com capacidade de ajustar os sucessos da
	 * disputa de Navegação (ex.: Rajada de vento).
	 */
	default List<String> cartasGloriaAjustarSucessosNavegacao(String jogadorId) {
		return List.of();
	}

	/** Indica se o jogador pode rerrolar Navegação com especialista nesta batalha. */
	default boolean podeRerrolarNavegacaoEspecialista(String jogadorId) {
		return false;
	}

	/**
	 * Indica se o alvo pode cancelar o impacto pendente no local informado com
	 * um especialista nesta batalha (ex.: Mestre atirador em {@code CANHOES}).
	 * Considera a capacidade do especialista e o uso único por batalha.
	 */
	default boolean podeMitigarImpactoEspecialista(String alvoId, LocalImpacto local) {
		return false;
	}

	/**
	 * Indica se a origem do impacto possui especialista que pode repetir o dado
	 * de localização deste acerto (ex.: Capitão atirador em canhões e Puas).
	 *
	 * @param origemId   participante que causou o impacto
	 * @param origemPuas {@code true} quando o impacto foi gerado por Puas
	 * @return {@code true} quando a repetição de localização é permitida
	 */
	default boolean podeRepetirLocalImpactoEspecialista(String origemId, boolean origemPuas) {
		return false;
	}

	boolean cartaGloriaExigeAtirar(String jogadorId, String cartaId);

	/**
	 * Indica se a carta de glória do jogador pode repetir o teste de Navegação
	 * do alvo oponente (ex.: Rerrolar canhão obrigando o oponente a repetir),
	 * considerando a capacidade da carta e a imunidade do alvo. Falso por padrão.
	 */
	default boolean cartaGloriaPodeRepetirTesteDoOponente(String jogadorId, String cartaId,
			String alvoId) {
		return false;
	}

	boolean cascoReforcadoAtivo(String participanteId);

	/**
	 * Indica se o alvo possui carta/reação de impacto que aceita Puas no local
	 * informado. Usado pela máquina para não oferecer reação a impacto de Puas
	 * quando nenhuma capacidade o aceita.
	 */
	default boolean existeReacaoImpactoPuas(String alvoId, LocalImpacto local) {
		return false;
	}

	Optional<HabilidadeCapitao> habilidadeProvisoria(String jogadorId, String codigo);

	Optional<HabilidadeCapitao> habilidadeMudarLocalImpacto(String jogadorId);

	Optional<HabilidadeCapitao> habilidadeEvitarImpactoCanhaoPirata(String jogadorId, String oponenteId);

	int usosHabilidadeCombate(String jogadorId, HabilidadeCapitao habilidade);

	void registrarEventoCombate(String atorId, String acao, String detalhe);

	void registrarImpactoResolvido(ImpactoPendente impacto, LocalImpacto localFinal, boolean redirecionadoCasco,
			boolean anulado, boolean absorvido);

	void iniciarCombateTripulacaoPorAbordagem(String abordadorId, String alvoId);

	/**
	 * Aplica os impactos de Canhões giratórios antes do combate de tripulação e
	 * devolve os impactos de canhão recém-causados (origem, alvo, quantidade)
	 * que habilitam a recarga rápida. Vazio por padrão.
	 *
	 * @param abordadorId participante que iniciou a abordagem
	 * @param alvoId      participante alvo da abordagem
	 * @return impactos de canhão recém-causados para oferta de recarga
	 */
	default List<RecargaPendente> aplicarCanhoesGiratoriosAbordagem(String abordadorId, String alvoId) {
		return List.of();
	}

	/**
	 * Indica que o combate de tripulação iniciado pela abordagem permanece em
	 * andamento (pausado por uma decisão pendente) e o combate naval deve aguardar
	 * a conclusão antes de encerrar. Falso por padrão.
	 *
	 * @return {@code true} quando o combate de tripulação ainda não terminou
	 */
	default boolean tripulacaoCombatePendente() {
		return false;
	}
}
