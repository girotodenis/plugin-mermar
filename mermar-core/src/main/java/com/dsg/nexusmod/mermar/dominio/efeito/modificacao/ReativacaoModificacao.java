package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Map;

/** Capacidade de modificação ser reativada no porto após o uso. */
public interface ReativacaoModificacao extends EstrategiaModificacao {

	boolean regraConfirmada(Map<String, String> parametros);

	int custoReativacao(Map<String, String> parametros);
}
