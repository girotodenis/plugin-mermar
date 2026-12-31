package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.List;
import java.util.Objects;

/**
 * Polígono simples em coordenadas de mundo (vértices em ordem, sem repetir o
 * primeiro no final). Usado para as zonas e para a área dos portos no layout
 * isométrico; suporta ponto interno, área, centroide e caixa delimitadora.
 *
 * @param vertices vértices do polígono (no mínimo 3)
 */
public record PoligonoIsometrico(List<Ponto2D> vertices) {

	private static final double EPS = 1e-9;

	public PoligonoIsometrico {
		Objects.requireNonNull(vertices, "vértices do polígono são obrigatórios");
		if (vertices.size() < 3) {
			throw new IllegalArgumentException("Polígono exige ao menos 3 vértices: " + vertices.size());
		}
		vertices = List.copyOf(vertices);
		for (Ponto2D vertice : vertices) {
			Objects.requireNonNull(vertice, "vértice do polígono não pode ser nulo");
		}
	}

	/**
	 * Indica se o ponto está dentro do polígono ou sobre uma aresta/vértice.
	 *
	 * @param x coordenada X em unidades de mundo
	 * @param y coordenada Y em unidades de mundo
	 * @return {@code true} quando o ponto pertence ao polígono (inclusive borda)
	 */
	public boolean contem(double x, double y) {
		if (!Double.isFinite(x) || !Double.isFinite(y)) {
			return false;
		}
		int n = vertices.size();
		for (int i = 0, j = n - 1; i < n; j = i++) {
			Ponto2D a = vertices.get(j);
			Ponto2D b = vertices.get(i);
			if (sobreSegmento(x, y, a, b)) {
				return true;
			}
		}
		boolean dentro = false;
		for (int i = 0, j = n - 1; i < n; j = i++) {
			Ponto2D a = vertices.get(j);
			Ponto2D b = vertices.get(i);
			if ((a.y() > y) != (b.y() > y)) {
				double xIntersecao = a.x() + (y - a.y()) * (b.x() - a.x()) / (b.y() - a.y());
				if (x < xIntersecao) {
					dentro = !dentro;
				}
			}
		}
		return dentro;
	}

	/** Sobrecarga de {@link #contem(double, double)} para {@link Ponto2D}. */
	public boolean contem(Ponto2D ponto) {
		return ponto != null && contem(ponto.x(), ponto.y());
	}

	private static boolean sobreSegmento(double x, double y, Ponto2D a, Ponto2D b) {
		double dx = b.x() - a.x();
		double dy = b.y() - a.y();
		double comprimento = Math.hypot(dx, dy);
		if (comprimento <= EPS) {
			return Math.hypot(x - a.x(), y - a.y()) <= EPS;
		}
		double distanciaLinha = Math.abs((x - a.x()) * dy - (y - a.y()) * dx) / comprimento;
		if (distanciaLinha > EPS) {
			return false;
		}
		double projecao = ((x - a.x()) * dx + (y - a.y()) * dy) / (comprimento * comprimento);
		return projecao >= -EPS && projecao <= 1.0 + EPS;
	}

	/** Área absoluta do polígono (fórmula de Gauss/shoelace). */
	public double area() {
		double soma = 0.0;
		int n = vertices.size();
		for (int i = 0; i < n; i++) {
			Ponto2D a = vertices.get(i);
			Ponto2D b = vertices.get((i + 1) % n);
			soma += a.x() * b.y() - b.x() * a.y();
		}
		return Math.abs(soma) / 2.0;
	}

	/**
	 * Centroide geométrico (média ponderada por área). Para polígono degenerado
	 * (área nula) devolve a média simples dos vértices.
	 */
	public Ponto2D centroide() {
		double somaArea = 0.0;
		double somaX = 0.0;
		double somaY = 0.0;
		int n = vertices.size();
		for (int i = 0; i < n; i++) {
			Ponto2D a = vertices.get(i);
			Ponto2D b = vertices.get((i + 1) % n);
			double cruz = a.x() * b.y() - b.x() * a.y();
			somaArea += cruz;
			somaX += (a.x() + b.x()) * cruz;
			somaY += (a.y() + b.y()) * cruz;
		}
		if (Math.abs(somaArea) <= EPS) {
			double mediaX = 0.0;
			double mediaY = 0.0;
			for (Ponto2D v : vertices) {
				mediaX += v.x();
				mediaY += v.y();
			}
			return new Ponto2D(mediaX / n, mediaY / n);
		}
		double fator = 1.0 / (3.0 * somaArea);
		return new Ponto2D(somaX * fator, somaY * fator);
	}

	/** Largura da caixa delimitadora (máximo X - mínimo X). */
	public double largura() {
		double min = Double.POSITIVE_INFINITY;
		double max = Double.NEGATIVE_INFINITY;
		for (Ponto2D v : vertices) {
			min = Math.min(min, v.x());
			max = Math.max(max, v.x());
		}
		return max - min;
	}

	/** Altura da caixa delimitadora (máximo Y - mínimo Y). */
	public double altura() {
		double min = Double.POSITIVE_INFINITY;
		double max = Double.NEGATIVE_INFINITY;
		for (Ponto2D v : vertices) {
			min = Math.min(min, v.y());
			max = Math.max(max, v.y());
		}
		return max - min;
	}
}
