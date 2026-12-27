package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code RECARGA_RAPIDA}.
 *
 * <p>Rola {@code max(1, min(5, impactosCombateAtual))} dados. Havendo combate
 * atual com oponente identificado, cada sucesso causa 1 ponto de dano no
 * {@code CASCO} do oponente; sem combate atual (por exemplo, ataque mercante),
 * apenas devolve a rolagem informativa. Estratégia sem estado.</p>
 */
public enum RecargaRapida implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Rola os dados de recarga e, se houver oponente em combate, aplica dano no
	 * casco.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code dadosRolados},
	 *         {@code sucessos}, {@code impactosAdicionais} e {@code alvo}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int impactos = contexto.impactosCombateAtual();
		int dados = Math.max(1, Math.min(5, impactos));
		Rolagem rolagem = contexto.rolarDados(dados);
		int sucessos = rolagem.sucessos();
		String alvo = contexto.oponenteCombate(jogadorId);
		int causados = 0;
		if (alvo != null && sucessos > 0) {
			for (int i = 0; i < sucessos; i++) {
				contexto.aplicarUmPontoDanoParticipante(alvo, LocalImpacto.CASCO);
				causados++;
			}
		}
		return new ResultadoEfeitoGloria(false,
				"Recarga rápida: " + sucessos + " impacto(s) adicional(is)"
						+ (alvo == null ? "" : " em " + alvo),
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosAdicionais", BigDecimal.valueOf(causados))
						.put("alvo", alvo == null ? "" : alvo).build());
	}
}
