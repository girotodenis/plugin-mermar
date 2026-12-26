package com.dsg.nexusmod.mermar.dominio.efeito;

/** Capacidade de uma estratégia de glória cancelar ícones no ataque mercante. */
public interface EfeitoAtaqueMercante {

	enum TipoCancelamento {
		IMPACTO, FUGA
	}

	TipoCancelamento tipoCancelamento();
}
