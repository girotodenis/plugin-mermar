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

/**
 * Carta GLÓRIA {@code ACABAR_COM_O_RUM}.
 *
 * <p>Executa um teste de Influência ({@code CARTA_GLORIA}) e converte falha em
 * sucesso. Se o jogador possuir carga de rum, descarta uma carga {@code RUM} e
 * sua carta de carga e sinaliza {@code manterCarta=true} para que o fluxo
 * externo conserve a carta de glória; sem rum, aplica apenas o teste.</p>
 *
 * <p>Estratégia sem estado; regra em
 * {@link #aplicar(ContextoEfeitoGloria, String, long, Gloria)}.</p>
 */
public enum AcabarComORum implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o teste de Influência convertido em sucesso e, havendo carga de rum,
	 * descarta a primeira carga {@code RUM} do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste}, {@code convertido}
	 *         e, quando houver rum descartado, {@code manterCarta} e
	 *         {@code cargaDescartada}
	 */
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
		// Descarta a carga de rum para manter a carta de glória (custo optativo do efeito).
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
