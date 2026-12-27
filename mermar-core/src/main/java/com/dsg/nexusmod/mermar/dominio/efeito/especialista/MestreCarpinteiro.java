package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Especialista "Mestre carpinteiro" ({@code MESTRE_CARPINTEIRO}): repara 1
 * ponto de dano ao fim do turno no primeiro local danificado, na ordem
 * {@code CASCO}, {@code CARGA}, {@code MASTROS}.
 *
 * <p>Pré-condições: o especialista deve ter dados provisórios aplicáveis e
 * não possuir a pendência {@code efeito-impressao-repeticao-navegacao}. O
 * reparo ignora {@code CANHOES} e {@code TRIPULACAO}, registra evento público
 * de tipo {@code ESPECIALISTA} e mensagem privada e incrementa a versão. Se
 * nenhum local da ordem tiver dano, não altera estado e retorna
 * {@code false}. Estratégia sem estado.</p>
 */
public enum MestreCarpinteiro implements ReparoFimDeTurnoEspecialista {
	INSTANCIA;

	private static final String PENDENCIA_REPETICAO_NAVEGACAO = "efeito-impresso-repeticao-navegacao";
	private static final List<LocalImpacto> LOCAIS = List.of(LocalImpacto.CASCO, LocalImpacto.CARGA,
			LocalImpacto.MASTROS);

	/**
	 * Repara 1 ponto no primeiro local danificado da ordem
	 * {@code CASCO -> CARGA -> MASTROS}, quando os dados do especialista são
	 * aplicáveis e não há pendência de repetição de navegação.
	 *
	 * <p>Efeitos colaterais: reduz o dano em 1, registra evento público
	 * {@code ESPECIALISTA}, registra mensagem privada e incrementa a versão.</p>
	 *
	 * @param contexto operações de especialista no agregado
	 * @param jogadorId jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return {@code true} quando um impacto foi reparado; {@code false} quando
	 *         o especialista não está apto ou não há dano nos locais elegíveis
	 */
	@Override
	public boolean repararFimDeTurno(ContextoEspecialista contexto, String jogadorId, Especialista especialista) {
		if (!especialista.efeitoProvisorioAplicavel()
				|| especialista.possuiPendencia(PENDENCIA_REPETICAO_NAVEGACAO)) {
			return false;
		}
		for (LocalImpacto local : LOCAIS) {
			if (contexto.dano(jogadorId, local) <= 0) {
				continue;
			}
			// Repara apenas um ponto por fim de turno, no primeiro local da ordem fixa.
			contexto.aplicarDano(jogadorId, local, -1);
			String detalhe = "Carpinteiro " + especialista.id() + " reparou 1 impacto em "
					+ local.name().toLowerCase(Locale.ROOT) + " ao fim do turno";
			contexto.registrarEventoPublico(jogadorId, "ESPECIALISTA", detalhe);
			contexto.registrarMensagemPrivada(jogadorId, detalhe);
			contexto.incrementarVersao();
			return true;
		}
		return false;
	}
}
