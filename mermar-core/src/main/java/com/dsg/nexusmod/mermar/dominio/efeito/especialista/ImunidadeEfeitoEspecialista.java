package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoImunidade;

/**
 * Capacidade de especialista tornar o jogador imune a efeitos/cartas
 * específicos (ex.: Médico imune a Praga; Observador imune a Neblina e
 * Escolta; Mestre atirador imune a Rerrolar canhão e Tiro frouxo).
 *
 * <p>Complementa {@link ImunidadeMalandragemEspecialista} generalizando os
 * códigos imunizados e considera também a imunidade genérica a cartas de glória
 * que afetam negativamente carga ou ouro
 * ({@link ImunidadeGloriaCargaOuroEspecialista}). As estratégias consultam esta
 * capacidade antes de aplicar o efeito ao alvo.</p>
 */
public interface ImunidadeEfeitoEspecialista extends EstrategiaEspecialista {

	/**
	 * Códigos de efeito ({@code EfeitoCarta}) contra os quais o especialista
	 * torna o jogador imune.
	 *
	 * @return conjunto imutável de códigos imunizados
	 */
	Set<String> efeitosImunizados();

	/**
	 * Rótulo legível do especialista exibido nas explicações de imunidade.
	 *
	 * @return rótulo do especialista
	 */
	default String rotuloImunidade() {
		return "Especialista";
	}

	/**
	 * Indica se alguma estratégia de especialista é imune ao código de efeito
	 * informado, aceitando tanto {@link ImunidadeEfeitoEspecialista} quanto
	 * {@link EfeitoImunidade}.
	 *
	 * @param estrategias estratégias de especialista a consultar
	 * @param codigoEfeito código do efeito avaliado
	 * @return {@code true} quando há imunidade ao efeito
	 */
	static boolean algumaImuneA(Collection<? extends EstrategiaEspecialista> estrategias, String codigoEfeito) {
		if (estrategias == null || codigoEfeito == null) {
			return false;
		}
		if (ImunidadeGloriaCargaOuroEspecialista.algumaImuneA(estrategias, codigoEfeito)) {
			return true;
		}
		for (EstrategiaEspecialista estrategia : estrategias) {
			if (estrategia instanceof EfeitoImunidade imunidade && imunidade.imuneA(codigoEfeito)) {
				return true;
			}
			if (estrategia instanceof ImunidadeEfeitoEspecialista imunidadeEspecialista
					&& imunidadeEspecialista.efeitosImunizados().contains(codigoEfeito)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Indica se algum dos especialistas informados torna o jogador imune ao
	 * código de efeito, consultando o registro de especialistas.
	 *
	 * @param especialistas especialistas do jogador
	 * @param codigoEfeito  código do efeito avaliado
	 * @return {@code true} quando há imunidade ao efeito
	 */
	static boolean jogadorImuneA(Collection<Especialista> especialistas, String codigoEfeito) {
		if (especialistas == null || codigoEfeito == null) {
			return false;
		}
		for (Especialista especialista : especialistas) {
			if (especialista == null) {
				continue;
			}
			Optional<EstrategiaEspecialista> estrategia = RegistroEspecialistas.PADRAO
					.obter(especialista.tipo());
			if (estrategia.isPresent() && algumaImuneA(Set.of(estrategia.get()), codigoEfeito)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Rótulo legível do especialista que concede a imunidade ao efeito, ou
	 * string vazia quando nenhum especialista a concede.
	 *
	 * @param especialistas especialistas do jogador
	 * @param codigoEfeito  código do efeito avaliado
	 * @return rótulo legível do especialista imune
	 */
	static String rotuloImunidadeJogador(Collection<Especialista> especialistas, String codigoEfeito) {
		if (especialistas == null || codigoEfeito == null) {
			return "";
		}
		for (Especialista especialista : especialistas) {
			if (especialista == null) {
				continue;
			}
			Optional<ImunidadeEfeitoEspecialista> imunidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeEfeitoEspecialista.class);
			if (imunidade.isPresent() && imunidade.get().efeitosImunizados().contains(codigoEfeito)) {
				return imunidade.get().rotuloImunidade();
			}
		}
		return ImunidadeGloriaCargaOuroEspecialista.rotuloImunidadeJogador(especialistas, codigoEfeito);
	}
}
