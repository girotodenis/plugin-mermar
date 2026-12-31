package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.Objects;

/**
 * Geometria de um porto no layout isométrico. O {@code id} é o identificador
 * canônico {@code P01..P16} de {@code MapaCatalogo.portosPorId()} e
 * {@code zonaId} é a zona dona do porto ({@code P01 -> Z01} ... {@code P16 ->
 * Z16}); a zona Z17 não possui porto.
 *
 * @param id identificador canônico do porto ({@code P01..P16})
 * @param zonaId identificador da zona que contém o porto
 * @param poligono área clicável do porto em coordenadas de mundo
 * @param ancora âncora do porto (centro para sprite/menu)
 */
public record PortoIsometrico(String id, String zonaId, PoligonoIsometrico poligono, Ponto2D ancora) {

	public PortoIsometrico {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do porto isométrico é obrigatório");
		}
		if (zonaId == null || zonaId.isBlank()) {
			throw new IllegalArgumentException("zonaId do porto isométrico é obrigatório");
		}
		Objects.requireNonNull(poligono, "polígono do porto é obrigatório");
		Objects.requireNonNull(ancora, "âncora do porto é obrigatória");
	}
}
