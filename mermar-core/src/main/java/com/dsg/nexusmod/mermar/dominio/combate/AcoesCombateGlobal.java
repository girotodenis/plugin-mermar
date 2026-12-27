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

	boolean cartaGloriaExigeAtirar(String jogadorId, String cartaId);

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
}
