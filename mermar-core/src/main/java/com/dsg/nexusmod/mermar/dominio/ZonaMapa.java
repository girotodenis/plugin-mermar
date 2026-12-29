package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Zona marítima no catálogo estruturado do mapa. Enquanto o mapa não for
 * conferido visualmente, a zona permanece marcada como placeholder. As
 * coordenadas opcionais ({@code x}/{@code y} e {@code portoX}/{@code portoY})
 * são pixels da arte do tabuleiro (1088x915) e {@code transparencia} é a
 * opacidade da bola com o nome da zona (0 oculta; 1 opaca).
 */
public record ZonaMapa(String id, String nome, String porto, Nacao nacao, List<AdjacenciaMapa> adjacencias,
		String efeitoLocal, boolean efeitoConfirmado, boolean placeholder,
		Double posicaoX, Double posicaoY, Double portoX, Double portoY, double transparencia) {

	public ZonaMapa {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da zona do mapa é obrigatório");
		}
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome da zona do mapa é obrigatório");
		}
		porto = porto == null ? "" : porto.trim();
		nacao = nacao == null ? Nacao.DESCONHECIDA : nacao;
		adjacencias = adjacencias == null ? List.of() : List.copyOf(adjacencias);
		for (AdjacenciaMapa adjacencia : adjacencias) {
			Objects.requireNonNull(adjacencia, "adjacência da zona é obrigatória");
		}
		efeitoLocal = efeitoLocal == null ? "" : efeitoLocal.trim();
		if (efeitoConfirmado && efeitoLocal.isEmpty()) {
			throw new IllegalArgumentException("Efeito local confirmado exige texto na zona " + id);
		}
		if ((posicaoX == null) != (posicaoY == null)) {
			throw new IllegalArgumentException("Posição da zona exige x e y: " + id);
		}
		if ((portoX == null) != (portoY == null)) {
			throw new IllegalArgumentException("Posição do porto exige porto-x e porto-y: " + id);
		}
		if (posicaoX != null && (posicaoX < 0 || posicaoY < 0)) {
			throw new IllegalArgumentException("Posição da zona não pode ser negativa: " + id);
		}
		if (portoX != null && (portoX < 0 || portoY < 0)) {
			throw new IllegalArgumentException("Posição do porto não pode ser negativa: " + id);
		}
		if (transparencia < 0 || transparencia > 1) {
			throw new IllegalArgumentException("Transparência da zona deve estar entre 0 e 1: " + id);
		}
	}

	/** Indica se a zona possui coordenadas de layout (x/y) na arte do tabuleiro. */
	public boolean possuiLayout() {
		return posicaoX != null && posicaoY != null;
	}

	/** Indica se a zona possui coordenadas de layout do porto (portoX/portoY). */
	public boolean possuiLayoutPorto() {
		return portoX != null && portoY != null;
	}

	/** Indica se a zona possui um porto associado. */
	public boolean possuiPorto() {
		return !porto.isEmpty();
	}

	/** Ids das zonas vizinhas na ordem das adjacências. */
	public List<String> zonasVizinhas() {
		return adjacencias.stream().map(AdjacenciaMapa::zonaVizinha).toList();
	}

	/** Indica se a zona é diretamente adjacente à zona informada. */
	public boolean adjacenteA(String outraZonaId) {
		return outraZonaId != null && zonasVizinhas().contains(outraZonaId);
	}

	/** Adjacência que leva à zona informada, se existir. */
	public Optional<AdjacenciaMapa> adjacenciaPara(String outraZonaId) {
		if (outraZonaId == null) {
			return Optional.empty();
		}
		return adjacencias.stream().filter(a -> a.zonaVizinha().equals(outraZonaId)).findFirst();
	}
}
