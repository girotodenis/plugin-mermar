package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecargaRapida;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code RECARGA_RAPIDA} (CARTA-GLORIA-28/30).
 *
 * <p>No combate naval, após causar impactos de canhão, oferece rolar 1 dado
 * por impacto recém-causado (até o limite de 5 dados); cada sucesso gera um
 * novo impacto com nova localização no oponente, resolvido pela máquina de
 * combate. O impacto de Canhões giratórios também dispara a recarga. Os
 * impactos gerados pela recarga não encadeiam nova recarga. No ataque mercante
 * a carta não se aplica (não há impactos de canhão causados pelo jogador). O
 * uso direto fora dessas janelas é rejeitado. Estratégia sem estado.</p>
 */
public enum RecargaRapida implements EfeitoGloria, EfeitoRecargaRapida {
	INSTANCIA;

	/** Limite máximo de dados rolados por uso (1 por impacto recém-causado). */
	public static final int LIMITE_DADOS = 5;

	@Override
	public int limiteDados() {
		return LIMITE_DADOS;
	}

	@Override
	public boolean podeUsarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL;
	}

	/**
	 * Rejeita o uso direto da carta: no combate naval ela é usada pela janela
	 * reativa após causar impactos de canhão, e no ataque mercante não se
	 * aplica.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return nunca retorna; sempre lança rejeição de janela
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		ContextoUso uso = contexto.contextoUso();
		if (uso == ContextoUso.COMBATE_NAVAL) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Recarga rápida deve ser usada na janela após causar impactos de canhão no combate naval");
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Recarga rápida não se aplica ao ataque mercante: é necessária a geração de impactos de canhão no combate naval");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Recarga rápida só pode ser usada em combate naval ou ataque mercante");
	}
}
