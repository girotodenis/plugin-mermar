package com.dsg.nexusmod.network;

/** Versões e identificadores estáveis da API genérica de rede. */
public final class VersaoApi {

	public static final VersaoProtocolo ATUAL = new VersaoProtocolo(1, 0);
	public static final String CAPABILITY = "nexusmod.network";
	public static final String TOPICO_EVENTOS = "nexusmod.network.eventos";

	private VersaoApi() {
	}
}
