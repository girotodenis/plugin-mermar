package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.List;
import java.util.Objects;

/**
 * Geometria de uma zona no layout isométrico: polígono da célula de Voronoi
 * recortada no mundo 2560x1440, âncora principal e slots de posicionamento
 * para navios e NPCs. Contém apenas dados geométricos; nomes, vizinhos, efeitos e
 * nacionalidades permanecem em {@code mapa.xml}.
 *
 * @param id identificador canônico da zona ({@code Z01..Z17})
 * @param poligono polígono da zona em coordenadas de mundo
 * @param ancora âncora principal da zona (usada para menus/centro)
 * @param ancorasNavio posições preferenciais de navios na zona
 * @param ancorasNpc posições preferenciais de NPCs na zona
 * @param ancoraMercador posição preferencial opcional do mercador/marcador da
 *        zona (pode ser nula; nesse caso usa-se {@code ancora})
 */
public record ZonaIsometrica(String id, PoligonoIsometrico poligono, Ponto2D ancora,
		List<Ponto2D> ancorasNavio, List<Ponto2D> ancorasNpc, Ponto2D ancoraMercador) {

	/**
	 * Construtor compatível com chamadas atuais (sem {@code ancoraMercador}).
	 */
	public ZonaIsometrica(String id, PoligonoIsometrico poligono, Ponto2D ancora,
			List<Ponto2D> ancorasNavio, List<Ponto2D> ancorasNpc) {
		this(id, poligono, ancora, ancorasNavio, ancorasNpc, null);
	}

	public ZonaIsometrica {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da zona isométrica é obrigatório");
		}
		Objects.requireNonNull(poligono, "polígono da zona é obrigatório");
		Objects.requireNonNull(ancora, "âncora da zona é obrigatória");
		ancorasNavio = List.copyOf(Objects.requireNonNull(ancorasNavio, "âncoras de navio são obrigatórias"));
		ancorasNpc = List.copyOf(Objects.requireNonNull(ancorasNpc, "âncoras de NPC são obrigatórias"));
	}
}
