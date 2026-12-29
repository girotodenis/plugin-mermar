package com.dsg.nexusmod.mermar.dominio.json;

/**
 * Valor JSON imutável do núcleo do jogo. É um modelo neutro de documento,
 * independente do JSON do host, usado apenas nas bordas de comandos,
 * resultados, eventos e snapshots; os adaptadores externos convertem este
 * modelo para o formato de rede/UI.
 */
public sealed interface ValorJson
		permits ObjetoJson, ListaJson, TextoJson, NumeroJson, BooleanoJson, NuloJson {

	/**
	 * Converte este valor para a representação Java neutra do modelo (valores
	 * primitivos/Java puros e estruturas não modificáveis para objetos e
	 * listas); {@link NuloJson} devolve {@code null}.
	 *
	 * @return objeto Java equivalente, nunca uma referência mutável interna
	 */
	Object toJavaObject();
}
