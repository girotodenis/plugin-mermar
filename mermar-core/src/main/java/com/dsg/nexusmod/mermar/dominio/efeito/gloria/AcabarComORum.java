package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum AcabarComORum implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia original = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? contexto.forcarSucessoUltimoTeste(original) : original;
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("convertido", convertido);
		Carga rum = contexto.cargaDe(jogadorId).stream()
				.filter(carga -> "RUM".equalsIgnoreCase(carga.mercadoria()))
				.findFirst().orElse(null);
		if (rum != null) {
			List<Carga> restantes = new ArrayList<>(contexto.cargaDe(jogadorId));
			restantes.removeIf(carga -> carga.id().equals(rum.id()));
			contexto.definirCarga(jogadorId, restantes);
			contexto.descartarCartaCarga(contexto.cartaCargaPorId(rum.id()));
			extra.put("manterCarta", true).put("cargaDescartada", rum.id());
			return new ResultadoEfeitoGloria(false,
					"Acabar com o rum: teste convertido em sucesso; descartou " + rum.id()
							+ " para manter a carta",
					extra.build());
		}
		return new ResultadoEfeitoGloria(false,
				"Acabar com o rum: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra.build());
	}
}
