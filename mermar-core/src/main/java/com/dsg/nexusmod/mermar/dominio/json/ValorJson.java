package com.dsg.nexusmod.mermar.dominio.json;

/**
 * Valor JSON imutável do núcleo do jogo. É um modelo neutro de documento,
 * independente do JSON do host, usado apenas nas bordas de comandos,
 * resultados, eventos e snapshots; os adaptadores externos convertem este
 * modelo para o formato de rede/UI.
 */
public sealed interface ValorJson
		permits ObjetoJson, ListaJson, TextoJson, NumeroJson, BooleanoJson, NuloJson {

	Object toJavaObject();
}
