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

	/**
	 * Devolve a implementação única de {@link ProjetorVisoes}, carregada sob
	 * demanda. Thread-safe por double-checked locking sobre o campo
	 * {@code volatile}; a instância resolvida é reutilizada nas chamadas
	 * seguintes.
	 *
	 * @return implementação de projeção resolvida via {@link ServiceLoader}
	 * @throws IllegalStateException se nenhuma implementação estiver registrada
	 *                               no classpath
	 */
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
		// Class loader da própria interface: descoberta estável entre módulos,
		// sem depender do context class loader da thread.
		ServiceLoader<ProjetorVisoes> carregador = ServiceLoader.load(ProjetorVisoes.class,
				ProjetorVisoes.class.getClassLoader());
		return carregador.findFirst().orElseThrow(() -> new IllegalStateException(
				"Nenhuma implementação de " + ProjetorVisoes.class.getName()
						+ " encontrada via ServiceLoader (verifique META-INF/services no classpath)"));
	}
}
