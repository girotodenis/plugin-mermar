package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/** Operações mínimas dos passivos de especialista sobre o estado da partida. */
public interface ContextoEspecialista {

	int dano(String jogadorId, LocalImpacto local);

	void aplicarDano(String jogadorId, LocalImpacto local, int delta);

	void registrarEventoPublico(String jogadorId, String tipo, String detalhe);

	void registrarMensagemPrivada(String jogadorId, String detalhe);

	void incrementarVersao();
}
