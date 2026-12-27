package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code RAJADA_DE_VENTO} com capacidade de ataque mercante.
 *
 * <p>Na janela de ícones do ataque mercante cancela uma fuga pendente
 * ({@link TipoCancelamento#FUGA}); a resolução direta informa
 * {@code sucessoAdicionado=1} sem mutar estado. Estratégia sem estado.</p>
 */
public enum RajadaDeVento implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de fuga do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.FUGA;
	}

	/**
	 * Aplica o efeito informativo de sucesso adicional na disputa.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code sucessoAdicionado=1} e
	 *         {@code sucessoRemovidoOponente=false}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		return new ResultadoEfeitoGloria(false, "Rajada de vento: sucesso adicionado à disputa",
				ObjetoJson.builder().put("sucessoAdicionado", BigDecimal.ONE)
						.put("sucessoRemovidoOponente", false).build());
	}
}
