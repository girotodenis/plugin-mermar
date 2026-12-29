package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.Objects;

/**
 * Impactos de canhão recém-causados por um participante que habilitam a
 * oferta da recarga rápida (ex.: Recarga rápida) após o disparo ou o impacto
 * de Canhões giratórios.
 */
public record RecargaPendente(String origemId, String alvoId, int impactosCausados) {

	public RecargaPendente {
		Objects.requireNonNull(origemId, "origem é obrigatória");
		Objects.requireNonNull(alvoId, "alvo é obrigatório");
		if (impactosCausados <= 0) {
			throw new IllegalArgumentException("Impactos causados deve ser positivo: " + impactosCausados);
		}
	}
}
