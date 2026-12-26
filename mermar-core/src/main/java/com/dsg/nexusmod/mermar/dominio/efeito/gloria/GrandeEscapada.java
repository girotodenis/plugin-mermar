package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.OptionalInt;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum GrandeEscapada implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		OptionalInt descartadas = contexto.encerrarAtaqueMercante();
		if (descartadas.isPresent()) {
			int total = descartadas.getAsInt();
			return new ResultadoEfeitoGloria(false,
					"Grande escapada: ataque mercante encerrado; " + total + " carta(s) descartada(s)",
					ObjetoJson.builder().put("ataqueEncerrado", true)
							.put("cartasDescartadas", BigDecimal.valueOf(total)).build());
		}
		return new ResultadoEfeitoGloria(false, "Grande escapada: fuga preparada",
				ObjetoJson.builder().put("fuga", true).put("ataqueEncerrado", false).build());
	}
}
