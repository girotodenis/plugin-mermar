package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.OptionalInt;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code GRANDE_ESCAPADA}.
 *
 * <p>Encerra o ataque mercante em curso, descartando as cartas de carga do
 * ataque; se não houver ataque ativo, prepara a fuga. A limpeza do ataque é
 * feita pelo contexto ({@code encerrarAtaqueMercante}). Estratégia sem
 * estado.</p>
 */
public enum GrandeEscapada implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Tenta encerrar o ataque mercante ativo ou sinaliza fuga preparada.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code ataqueEncerrado} e
	 *         {@code cartasDescartadas} (quando encerrado) ou {@code fuga=true}
	 */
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
