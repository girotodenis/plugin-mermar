package com.dsg.nexusmod.mermar.dominio.projecao;

import java.util.ServiceLoader;

/**
 * Resolve a implementação de {@link ProjetorVisoes} do classpath via
 * {@link ServiceLoader}. O carregador é o da própria interface, não o do
 * contexto da thread, para manter a descoberta estável entre módulos.
 */
public final class Projecoes {

	private static volatile ProjetorVisoes instancia;

	private Projecoes() {
	}

	public static ProjetorVisoes atual() {
		ProjetorVisoes atual = instancia;
		if (atual == null) {
			synchronized (Projecoes.class) {
				atual = instancia;
				if (atual == null) {
					atual = carregar();
					instancia = atual;
				}
			}
		}
		return atual;
	}

	private static ProjetorVisoes carregar() {
		ServiceLoader<ProjetorVisoes> carregador = ServiceLoader.load(ProjetorVisoes.class,
				ProjetorVisoes.class.getClassLoader());
		return carregador.findFirst().orElseThrow(() -> new IllegalStateException(
				"Nenhuma implementação de " + ProjetorVisoes.class.getName()
						+ " encontrada via ServiceLoader (verifique META-INF/services no classpath)"));
	}
}
