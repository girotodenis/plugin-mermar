package com.dsg.nexusmod.mermar.recursos;

import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo;
import com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorCapitaesXml;
import com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorCartasXml;
import com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorFichasXml;
import com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorMapaXml;
import com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorNaviosXml;

/**
 * Adaptador de infraestrutura que implementa {@link FonteCatalogo} lendo os
 * catálogos XML do jogo ({@code mermar/catalogos/*.xml}) do ClassLoader
 * informado. Orquestra os carregadores por arquivo do pacote
 * {@code recursos.catalogo} e monta o modelo {@link Catalogo}, sem acoplar o
 * modelo ao ClassLoader, ao parser XML ou a um sistema de logging. Avisos são
 * entregues ao {@link Consumer} informado pela borda (por exemplo, o logger do
 * plugin).
 */
public final class FonteCatalogoXml implements FonteCatalogo {

	private final ClassLoader classLoader;

	/**
	 * @param classLoader ClassLoader de origem dos XMLs; não nulo
	 * @throws NullPointerException se {@code classLoader} for {@code null}
	 */
	public FonteCatalogoXml(ClassLoader classLoader) {
		this.classLoader = Objects.requireNonNull(classLoader, "classLoader é obrigatório");
	}

	/**
	 * Carrega e monta o catálogo na ordem fixa: mapa, capitães (usam os portos
	 * do mapa), navios, cartas e fichas (validam mercadorias contra as cargas
	 * conhecidas das cartas). Avisos de placeholders gerados, divergências de
	 * simetria do mapa placeholder e o resumo final são entregues ao consumidor
	 * informado; consumidor nulo descarta os avisos.
	 *
	 * @param avisos consumidor de avisos (pode ser {@code null})
	 * @return catálogo imutável montado pelo domínio
	 * @throws IllegalStateException em falha de leitura/validação dos XMLs ou
	 *                               de montagem do catálogo
	 */
	@Override
	public Catalogo carregar(Consumer<String> avisos) {
		Consumer<String> log = avisos == null ? aviso -> {
		} : avisos;

		MapaCatalogo mapa = CarregadorMapaXml.carregar(classLoader, log);
		CarregadorCapitaesXml.Resultado capitaes = CarregadorCapitaesXml.carregar(classLoader, mapa, log);
		CarregadorNaviosXml.Resultado navios = CarregadorNaviosXml.carregar(classLoader, log);
		CarregadorCartasXml.Resultado cartas = CarregadorCartasXml.carregar(classLoader, log);
		// Cartas vêm antes das fichas: demandas validam mercadoria contra as cargas
		// conhecidas do catálogo de cartas.
		Set<String> mercadoriasConhecidas = Set.copyOf(cartas.mercadoriaPorCarta().values());
		CarregadorFichasXml.Resultado fichas = CarregadorFichasXml.carregar(classLoader, mercadoriasConhecidas, log);

		Catalogo catalogo = Catalogo.de(new Catalogo.Dados(capitaes.quantidadeOficial(), navios.quantidadeOficial(),
				capitaes.capitaes(), navios.navios(), cartas.cartas(), fichas.fichas(), cartas.quantidades(),
				fichas.quantidades(), cartas.mercadoriaPorCarta(), cartas.modificacaoPorCarta(),
				fichas.mercadoriaPorFicha(), mapa));
		// Resumo final informa se ainda há itens placeholder pendentes de conferência.
		if (catalogo.contemPlaceholders()) {
			log.accept(String.format(
					"Catálogo Mermar carregado com %d de %d itens em placeholder; conteúdo completo pendente de conferência",
					catalogo.totalPlaceholders(), catalogo.totalItens()));
		} else {
			log.accept(String.format("Catálogo Mermar carregado com %d itens conferidos", catalogo.totalItens()));
		}
		return catalogo;
	}
}
