package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Estratégia neutra usada pelos códigos {@code RUMOR_PADRAO} e
 * {@code RUMOR_TESTE} (códigos de teste/fixture, não presentes no catálogo):
 * não altera estado e devolve detalhe vazio.
 */
public enum RumorSemEfeito implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false, "");
	}
}
