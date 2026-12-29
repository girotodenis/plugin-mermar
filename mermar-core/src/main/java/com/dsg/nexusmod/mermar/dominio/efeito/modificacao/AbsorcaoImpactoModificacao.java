package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Map;

/** Capacidade de modificação absorver um impacto no combate naval após a localização. */
public interface AbsorcaoImpactoModificacao extends EstrategiaModificacao {

	boolean regraConfirmada(Map<String, String> parametros);

	boolean ativo(Map<String, String> parametros, boolean usado);

	String chaveEstadoUsado();
}
