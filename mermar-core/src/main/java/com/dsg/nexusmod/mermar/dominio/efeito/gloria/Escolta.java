package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;

/**
 * Carta GLÓRIA {@code ESCOLTA} (CARTA-GLORIA-13 e 19).
 *
 * <p>Paga 5 ouros para usar um navio naval presente na mesma zona do jogador:
 * no início de um combate contra outro jogador o navio luta no lugar do
 * jogador; no encontro contra um NPC pirata a batalha é evitada. Exige não
 * possuir recompensas, ter 5 ouros e um navio naval na zona. O uso direto da
 * carta é rejeitado: a oferta acontece pela decisão tipada do início do combate.
 * Estratégia sem estado — o pagamento e o registro no combate ficam no
 * orquestrador.</p>
 */
public enum Escolta implements EfeitoGloria, EfeitoEscoltaGloria {
	INSTANCIA;

	/**
	 * Valida as pré-condições e rejeita o uso direto (a carta é oferecida no
	 * início do combate). Quando alguma pré-condição falha, devolve o motivo
	 * correspondente sem debitar ouro.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		Optional<Impedimento> bloqueio = impedimento(contexto, jogadorId, gloria);
		if (bloqueio.isPresent()) {
			throw contexto.rejeitar(jogadorId, sequencia, bloqueio.get().codigo(), bloqueio.get().motivo());
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria)
						+ " é oferecida no início do combate contra jogador ou no encontro com NPC pirata;"
						+ " responda à decisão pendente");
	}

	@Override
	public Optional<Impedimento> impedimento(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		String oponente = contexto.oponenteCombate(jogadorId);
		if (oponente != null && contexto.jogadores().contains(oponente)
				&& ImunidadeEfeitoEspecialista.jogadorImuneA(contexto.especialistasDe(oponente),
						EfeitoCarta.ESCOLTA)) {
			String rotulo = ImunidadeEfeitoEspecialista.rotuloImunidadeJogador(
					contexto.especialistasDe(oponente), EfeitoCarta.ESCOLTA);
			return Optional.of(new Impedimento(RegraJogoException.ALVO_INVALIDO,
					nome + " bloqueada: " + oponente + " é imune a Escolta"
							+ (rotulo.isBlank() ? "" : " (" + rotulo + ")")));
		}
		if (contexto.ehPirata(jogadorId)) {
			return Optional.of(new Impedimento(RegraJogoException.RECOMPENSA_INVALIDA,
					nome + " exige não possuir recompensas"));
		}
		if (contexto.ouroDe(jogadorId) < CUSTO) {
			return Optional.of(new Impedimento(RegraJogoException.OURO_INSUFICIENTE,
					nome + " exige " + CUSTO + " ouros"));
		}
		if (naviosPresentes(contexto, jogadorId).isEmpty()) {
			return Optional.of(new Impedimento(RegraJogoException.ALVO_INVALIDO,
					nome + " exige um navio naval presente na mesma zona do jogador"));
		}
		return Optional.empty();
	}

	@Override
	public List<Navio> naviosPresentes(ContextoEfeitoGloria contexto, String jogadorId) {
		String zona = contexto.posicaoDe(jogadorId).map(PosicaoNavio::zonaId).map(String::trim).orElse("");
		if (zona.isBlank()) {
			return List.of();
		}
		List<Navio> navios = new ArrayList<>();
		for (Npc npc : contexto.npcs()) {
			if (npc.categoria() != CategoriaNpc.NAVAL || contexto.npcEmEscoltaAtiva(npc.id())) {
				continue;
			}
			if (!zona.equals(npc.zonaId().trim())) {
				continue;
			}
			navios.add(criarNavio(npc));
		}
		navios.sort(Comparator.comparing(Navio::npcId));
		return List.copyOf(navios);
	}

	private static Navio criarNavio(Npc npc) {
		com.dsg.nexusmod.mermar.dominio.Navio base = npc.navioBase();
		int casco = Math.max(0, base.rigidez() - npc.dano(LocalImpacto.CASCO));
		return new Navio(npc.id(), npc.capitao(), npc.embarcacao().rotulo(), npc.zonaId(), casco,
				npc.canhoesAtuais(), npc.tripulacaoAtual(), base.manobrabilidade());
	}

	@Override
	public Aplicacao ativar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId) {
		String nome = nomeCarta(gloria);
		if (contexto.contextoUso() != ContextoUso.COMBATE_NAVAL) {
			throw new RegraJogoException(RegraJogoException.JANELA_INVALIDA,
					nome + " só pode ser usada no início de um combate naval");
		}
		Optional<Impedimento> bloqueio = impedimento(contexto, jogadorId, gloria);
		if (bloqueio.isPresent()) {
			throw new RegraJogoException(bloqueio.get().codigo(), bloqueio.get().motivo());
		}
		Navio escolhido = naviosPresentes(contexto, jogadorId).stream()
				.filter(navio -> navio.npcId().equals(npcId)).findFirst()
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
						nome + " exige um navio naval presente na mesma zona do jogador: " + npcId));
		contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) - CUSTO);
		return new Aplicacao(escolhido, CUSTO);
	}
}
