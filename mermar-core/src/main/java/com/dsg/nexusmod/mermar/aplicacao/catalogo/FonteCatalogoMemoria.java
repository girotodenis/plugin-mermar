package com.dsg.nexusmod.mermar.aplicacao.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo;

/**
 * Implementação em memória da porta {@link FonteCatalogo} para testes e
 * composição sem XML nem {@link ClassLoader}. Recebe um {@link Catalogo} já
 * construído (por exemplo via {@link Catalogo#de(Catalogo.Dados)}) e,
 * opcionalmente, os avisos de carga que devem ser entregues a cada chamada de
 * {@link #carregar(Consumer)}. O catálogo retornado é sempre o mesmo modelo
 * imutável fornecido na construção.
 */
public final class FonteCatalogoMemoria implements FonteCatalogo {

	private final Catalogo catalogo;
	private final List<String> avisos;

	/**
	 * @param catalogo catálogo imutável já construído
	 */
	public FonteCatalogoMemoria(Catalogo catalogo) {
		this(catalogo, List.of());
	}

	/**
	 * @param catalogo catálogo imutável já construído
	 * @param avisos avisos fixos entregues a cada {@link #carregar(Consumer)}
	 */
	public FonteCatalogoMemoria(Catalogo catalogo, List<String> avisos) {
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		this.avisos = List.copyOf(Objects.requireNonNull(avisos, "avisos são obrigatórios"));
	}

	/** Cria a fonte a partir de dados já validados, sem XML nem ClassLoader. */
	public static FonteCatalogoMemoria de(Catalogo.Dados dados) {
		return new FonteCatalogoMemoria(Catalogo.de(Objects.requireNonNull(dados,
				"dados do catálogo são obrigatórios")));
	}

	/** Cria a fonte a partir de dados já validados e avisos de carga pré-definidos. */
	public static FonteCatalogoMemoria de(Catalogo.Dados dados, List<String> avisos) {
		return new FonteCatalogoMemoria(Catalogo.de(Objects.requireNonNull(dados,
				"dados do catálogo são obrigatórios")), avisos);
	}

	/**
	 * Reemite os avisos configurados e devolve sempre a mesma instância imutável
	 * de {@link Catalogo}. Idempotente e thread-safe após a construção; o
	 * consumidor de avisos nulo é tratado como no-op.
	 */
	@Override
	public Catalogo carregar(Consumer<String> avisos) {
		Consumer<String> log = avisos == null ? aviso -> {
		} : avisos;
		for (String aviso : this.avisos) {
			log.accept(aviso);
		}
		return catalogo;
	}
}
