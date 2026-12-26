package com.dsg.nexusmod.mermar.dominio.combate;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;

public record ArmaOportunidadeCombate(String donoId, String alvoId, String armaId,
		ArmasEspeciais.Tipo tipo) {
}
