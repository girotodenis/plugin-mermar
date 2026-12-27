package com.dsg.nexusmod.mermar.recursos;

import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Fachada compatível do adaptador de recursos para os catálogos XML do jogo.
 * As chamadas delegam para {@link FonteCatalogoXml}, implementação da porta
 * {@link com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo}, preservando
 * assinaturas, avisos, ordem de carga, placeholders e erros existentes.
 */
public final class CatalogoXml {

	private CatalogoXml() {
	}

	/**
	 * Carrega o catálogo oficial usando o ClassLoader de {@link Catalogo}.
	 *
	 * @return catálogo carregado
	 */
	public static Catalogo carregar() {
		return carregar(Catalogo.class.getClassLoader());
	}

	/**
	 * Carrega o catálogo oficial sem coletar avisos.
	 *
	 * @param classLoader ClassLoader usado para localizar
	 *                    {@code mermar/catalogos/*.xml}
	 * @return catálogo carregado
	 */
	public static Catalogo carregar(ClassLoader classLoader) {
		return new FonteCatalogoXml(classLoader).carregar();
	}

	/**
	 * Carrega o catálogo oficial entregando os avisos de carga ao consumidor
	 * informado.
	 *
	 * @param classLoader ClassLoader de origem dos XMLs
	 * @param avisos      consumidor de avisos (pode ser {@code null})
	 * @return catálogo carregado
	 */
	public static Catalogo carregar(ClassLoader classLoader, Consumer<String> avisos) {
		return new FonteCatalogoXml(classLoader).carregar(avisos);
	}

	/**
	 * Perfil provisório explícito para testes/diagnóstico: mantém todos os
	 * itens marcados como placeholder e preenche perícias 2/2/2/2 apenas nos
	 * capitães placeholder ainda sem qualquer valor no catálogo. Valores
	 * oficiais continuam pendentes de conferência e não são afirmados por este
	 * perfil. O fluxo padrão de partida usa {@link #carregar(ClassLoader)} e
	 * nunca aplica este perfil silenciosamente.
	 */
	public static Catalogo carregarProvisorio() {
		return carregarProvisorio(Catalogo.class.getClassLoader());
	}

	/**
	 * Carrega o catálogo no perfil provisório explícito sem coletar avisos.
	 *
	 * @param classLoader ClassLoader de origem dos XMLs
	 * @return catálogo com o perfil provisório aplicado
	 */
	public static Catalogo carregarProvisorio(ClassLoader classLoader) {
		return new FonteCatalogoXml(classLoader).carregarProvisorio();
	}

	/**
	 * Carrega o catálogo no perfil provisório explícito entregando os avisos ao
	 * consumidor informado.
	 *
	 * @param classLoader ClassLoader de origem dos XMLs
	 * @param avisos      consumidor de avisos (pode ser {@code null})
	 * @return catálogo com o perfil provisório aplicado
	 */
	public static Catalogo carregarProvisorio(ClassLoader classLoader, Consumer<String> avisos) {
		return new FonteCatalogoXml(classLoader).carregarProvisorio(avisos);
	}
}
