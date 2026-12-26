package com.dsg.nexusmod.mermar.dominio.efeito;

public record ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe, int ouroRecebido) {

	public ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe) {
		this(escolhaPendente, detalhe, 0);
	}
}
