package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecompensaVitoriaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code VITIMA_DE_INFLUENCIA} (CARTA-GLORIA-39).
 *
 * <p>Quando outro jogador derrota um navio naval NPC ou conclui um ataque
 * mercante com sucesso, o dono da carta pode atribuir ao vencedor +1 nível de
 * recompensa da nação da embarcação derrotada, com motivo
 * {@code GLORIA_VITIMA_DE_INFLUENCIA}. O alvo é sempre o vencedor do gatilho e
 * o limite da trilha de recompensa por nação é respeitado. A janela é aberta
 * pelo orquestrador via {@link EfeitoRecompensaVitoriaGloria}; o uso direto
 * fora do gatilho é rejeitado. Estratégia sem estado.</p>
 */
public enum VitimaDeInfluencia implements EfeitoGloria, EfeitoRecompensaVitoriaGloria {
	INSTANCIA;

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida ao dono quando outro
	 * jogador vence a embarcação naval NPC ou conclui o ataque mercante.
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
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada após outro jogador derrotar um navio naval NPC "
						+ "ou concluir um ataque mercante");
	}

	@Override
	public Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String donoId, Gloria gloria, String vencedorId,
			Nacao nacao, Origem origem) {
		if (!podeAtribuir(contexto, donoId, vencedorId, nacao, origem)) {
			return Optional.empty();
		}
		return Optional.of(new Alvo(vencedorId, nacao, origem));
	}

	@Override
	public Aplicacao atribuir(ContextoEfeitoGloria contexto, String donoId, Gloria gloria, Alvo alvo) {
		if (alvo == null
				|| !podeAtribuir(contexto, donoId, alvo.vencedorId(), alvo.nacao(), alvo.origem())) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					nomeCarta(gloria) + ": alvo inválido para a recompensa (o vencedor deve ser outro jogador, "
							+ "a nação da embarcação deve ser conhecida e a trilha não pode estar no máximo)");
		}
		int nivel = contexto.adicionarRecompensa(alvo.vencedorId(), alvo.nacao(), 1, MOTIVO_RECOMPENSA);
		String detalhe = nomeCarta(gloria) + ": " + alvo.vencedorId() + " recebeu +1 nível de recompensa da nação "
				+ alvo.nacao().name() + " por " + alvo.origem().rotulo() + " (nível " + nivel + ")";
		return new Aplicacao(alvo.vencedorId(), alvo.nacao(), nivel, detalhe);
	}

	private boolean podeAtribuir(ContextoEfeitoGloria contexto, String donoId, String vencedorId, Nacao nacao,
			Origem origem) {
		if (donoId == null || vencedorId == null || vencedorId.isBlank() || donoId.equals(vencedorId)) {
			return false;
		}
		if (nacao == null || nacao == Nacao.DESCONHECIDA || origem == null) {
			return false;
		}
		if (!contexto.jogadores().contains(vencedorId)) {
			return false;
		}
		return contexto.recompensaDe(vencedorId, nacao) < contexto.limiteRecompensaPorNacao();
	}
}
