package com.dsg.nexusmod.mermar.apresentacao.isometrica;

/**
 * Ponto bidimensional em coordenadas contínuas (mundo ou tela, conforme o
 * contexto). Tipo de valor imutável usado pela câmera, pelo layout e pelo
 * hit-test, sem dependência de Swing/AWT.
 *
 * @param x coordenada horizontal
 * @param y coordenada vertical
 */
public record Ponto2D(double x, double y) {

	public Ponto2D {
		if (!Double.isFinite(x) || !Double.isFinite(y)) {
			throw new IllegalArgumentException("Coordenadas devem ser finitas: (" + x + ", " + y + ")");
		}
	}

	/** Cria um ponto com as coordenadas informadas. */
	public static Ponto2D de(double x, double y) {
		return new Ponto2D(x, y);
	}

	/** Distância euclidiana entre este ponto e {@code outro}. */
	public double distancia(Ponto2D outro) {
		if (outro == null) {
			throw new IllegalArgumentException("outro ponto é obrigatório");
		}
		double dx = x - outro.x;
		double dy = y - outro.y;
		return Math.hypot(dx, dy);
	}

	/** Retorna um novo ponto deslocado por {@code (dx, dy)}. */
	public Ponto2D somar(double dx, double dy) {
		return new Ponto2D(x + dx, y + dy);
	}

	/** Interpola linearmente entre este ponto e {@code destino} no progresso informado. */
	public Ponto2D interpolar(Ponto2D destino, double progresso) {
		if (destino == null) {
			throw new IllegalArgumentException("destino é obrigatório");
		}
		double t = Math.max(0.0, Math.min(1.0, progresso));
		return new Ponto2D(x + (destino.x - x) * t, y + (destino.y - y) * t);
	}
}
