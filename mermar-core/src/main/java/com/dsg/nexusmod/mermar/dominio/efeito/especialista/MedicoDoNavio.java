package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Médico do navio" ({@code MEDICO_DO_NAVIO}, CARTA-GLORIA-57 e
 * 60): após batalha, inclusive ataque mercante, testa Liderança e recupera 1
 * tripulação por sucesso, limitado à tripulação máxima do navio; é imune a
 * {@code PRAGA}.
 *
 * <p>O teste é automático e imediato ao fim do combate naval, combate de
 * tripulação ou ataque mercante, sem decisão nem estado temporário. A
 * recuperação respeita a capacidade do navio e é registrada em evento público,
 * mensagem privada e feedback de evento. A imunidade é declarada por
 * {@link ImunidadeEfeitoEspecialista} e consultada pelo agregado antes de
 * aplicar o impacto da Praga e o bloqueio de porto ao jogador portador.
 * Estratégia sem estado.</p>
 */
public enum MedicoDoNavio
		implements EfeitoPosBatalhaEspecialista, ImunidadeEfeitoEspecialista {
	INSTANCIA;

	/** Contexto de auditoria do teste de Liderança pós-batalha. */
	public static final String CONTEXTO_POS_BATALHA = "POS_BATALHA_ESPECIALISTA";

	private static final Set<String> EFEITOS_IMUNIZADOS = Collections.unmodifiableSet(
			new LinkedHashSet<>(Set.of(EfeitoCarta.PRAGA)));

	@Override
	public Set<String> efeitosImunizados() {
		return EFEITOS_IMUNIZADOS;
	}

	@Override
	public String rotuloImunidade() {
		return rotuloPosBatalha();
	}

	@Override
	public String rotuloPosBatalha() {
		return "Médico do navio";
	}

	@Override
	public boolean disponivelNoPosBatalha(ContextoEspecialista contexto, String jogadorId,
			Especialista especialista) {
		return especialista != null
				&& especialista.efeitoProvisorioAplicavel()
				&& contexto.tripulacaoMaxima(jogadorId) > 0;
	}

	@Override
	public LocalImpacto localRecuperado() {
		return LocalImpacto.TRIPULACAO;
	}

	@Override
	public int limiteRecuperacaoPorBatalha() {
		return Navio.VALOR_MAXIMO;
	}

	@Override
	public ResultadoPosBatalhaEspecialista aplicarNoPosBatalha(ContextoEspecialista contexto, String jogadorId,
			Especialista especialista) {
		if (!disponivelNoPosBatalha(contexto, jogadorId, especialista)) {
			return null;
		}
		int antes = contexto.tripulacaoAtual(jogadorId);
		int maxima = contexto.tripulacaoMaxima(jogadorId);
		TestePericia teste = contexto.executarTesteLideranca(jogadorId, CONTEXTO_POS_BATALHA);
		int desejado = Math.min(teste.sucessos(), limiteRecuperacaoPorBatalha());
		int recuperados = contexto.recuperarTripulacao(jogadorId, desejado);
		int depois = contexto.tripulacaoAtual(jogadorId);
		String detalhe = "Médico do navio: teste de Liderança com " + teste.sucessos()
				+ " sucesso(s); recuperou " + recuperados + " tripulação(ões) (tripulação "
				+ antes + "/" + maxima + " → " + depois + "/" + maxima + ")";
		contexto.registrarEventoPublico(jogadorId, "ESPECIALISTA", detalhe);
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.incrementarVersao();
		return new ResultadoPosBatalhaEspecialista(rotuloPosBatalha(), teste, recuperados, detalhe);
	}

	/**
	 * Indica o tipo de especialista desta estratégia.
	 *
	 * @return tipo de especialista registrado
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.MEDICO_DO_NAVIO;
	}
}
