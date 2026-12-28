package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collection;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoGloriaNegativoCargaOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria;

/**
 * Capacidade de especialista tornar o jogador imune a cartas de glória que
 * afetam negativamente sua carga ou seu ouro (ex.: Comissário de bordo contra
 * {@code Malandragem}).
 *
 * <p>O reconhecimento do efeito negativo é genérico: consulta-se o registro de
 * glória pelo código do efeito e verifica-se se a estratégia declara
 * {@link EfeitoGloriaNegativoCargaOuro}. Assim, futuras cartas de glória que
 * prejudiquem carga ou ouro herdam a imunidade automaticamente, sem alterar o
 * especialista nem o agregado. As estratégias são sem estado.</p>
 */
public interface ImunidadeGloriaCargaOuroEspecialista extends EstrategiaEspecialista {

	/**
	 * Rótulo legível do especialista exibido nas explicações de imunidade.
	 *
	 * @return rótulo do especialista
	 */
	default String rotuloImunidade() {
		return "Especialista";
	}

	/**
	 * Indica se o código de efeito pertence a uma carta de glória classificada
	 * como negativa para a carga ou o ouro de outro jogador.
	 *
	 * @param codigoEfeito código do efeito avaliado
	 * @return {@code true} quando o efeito prejudica carga ou ouro de outro jogador
	 */
	static boolean efeitoNegativoCargaOuro(String codigoEfeito) {
		if (codigoEfeito == null || codigoEfeito.isBlank()) {
			return false;
		}
		return RegistroEfeitos.PADRAO.gloria().obter(codigoEfeito)
				.map(efeito -> efeito instanceof EfeitoGloriaNegativoCargaOuro)
				.orElse(false);
	}

	/**
	 * Indica se alguma estratégia de especialista informada é imune ao efeito de
	 * glória avaliado, considerando apenas efeitos classificados como negativos
	 * para carga ou ouro.
	 *
	 * @param estrategias   estratégias de especialista a consultar
	 * @param codigoEfeito  código do efeito de glória avaliado
	 * @return {@code true} quando há imunidade ao efeito
	 */
	static boolean algumaImuneA(Collection<? extends EstrategiaEspecialista> estrategias, String codigoEfeito) {
		if (estrategias == null || !efeitoNegativoCargaOuro(codigoEfeito)) {
			return false;
		}
		Optional<EfeitoGloria> efeito = RegistroEfeitos.PADRAO.gloria().obter(codigoEfeito);
		return efeito.isPresent() && protegidoContraEfeito(estrategias, efeito.get());
	}

	/**
	 * Indica se alguma estratégia de especialista protege contra a estratégia de
	 * glória informada, quando ela é classificada como negativa para carga ou
	 * ouro.
	 *
	 * @param estrategias estratégias de especialista a consultar
	 * @param efeito      estratégia de glória avaliada
	 * @return {@code true} quando há proteção
	 */
	static boolean protegidoContraEfeito(Collection<? extends EstrategiaEspecialista> estrategias,
			EfeitoGloria efeito) {
		if (estrategias == null || !(efeito instanceof EfeitoGloriaNegativoCargaOuro)) {
			return false;
		}
		for (EstrategiaEspecialista estrategia : estrategias) {
			if (estrategia instanceof ImunidadeGloriaCargaOuroEspecialista) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Indica se algum dos especialistas informados torna o jogador imune ao
	 * efeito de glória informado, consultando o registro de especialistas.
	 *
	 * @param especialistas especialistas do jogador
	 * @param codigoEfeito  código do efeito de glória avaliado
	 * @return {@code true} quando há imunidade ao efeito
	 */
	static boolean jogadorImuneA(Collection<Especialista> especialistas, String codigoEfeito) {
		if (especialistas == null || !efeitoNegativoCargaOuro(codigoEfeito)) {
			return false;
		}
		for (Especialista especialista : especialistas) {
			if (especialista == null) {
				continue;
			}
			if (RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeGloriaCargaOuroEspecialista.class).isPresent()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Rótulo legível do especialista que concede imunidade ao efeito de glória
	 * negativo para carga ou ouro, ou string vazia quando nenhum a concede.
	 *
	 * @param especialistas especialistas do jogador
	 * @param codigoEfeito  código do efeito de glória avaliado
	 * @return rótulo legível do especialista imune
	 */
	static String rotuloImunidadeJogador(Collection<Especialista> especialistas, String codigoEfeito) {
		if (especialistas == null || !efeitoNegativoCargaOuro(codigoEfeito)) {
			return "";
		}
		for (Especialista especialista : especialistas) {
			if (especialista == null) {
				continue;
			}
			Optional<ImunidadeGloriaCargaOuroEspecialista> imunidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeGloriaCargaOuroEspecialista.class);
			if (imunidade.isPresent()) {
				return imunidade.get().rotuloImunidade();
			}
		}
		return "";
	}
}
