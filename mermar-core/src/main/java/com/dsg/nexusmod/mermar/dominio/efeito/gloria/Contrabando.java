package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Contrabando implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			contexto.definirBonusContrabando(jogadorId, teste.sucessos());
			extra.put("sucessos", BigDecimal.valueOf(teste.sucessos()));
			return new ResultadoEfeitoGloria(false,
					"Contrabando: +" + (2 * teste.sucessos()) + " ouros por carga na próxima venda",
					extra.build());
		}
		Carga perdida = contexto.descartarCargaAleatoria(jogadorId);
		extra.put("cargaPerdida", perdida == null ? "" : perdida.id());
		return new ResultadoEfeitoGloria(false,
				"Contrabando falhou: " + (perdida == null ? "nenhuma carga perdida"
						: "carga perdida " + perdida.id()),
				extra.build());
	}
}
