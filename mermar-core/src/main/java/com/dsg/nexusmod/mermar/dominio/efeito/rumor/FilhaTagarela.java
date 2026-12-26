package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

public enum FilhaTagarela implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		List<Carta> cartas = new ArrayList<>();
		if (contexto.possuiPreparacao()) {
			int quantidade = rumor.parametroInteiro("quantidade", 3);
			for (int i = 0; i < quantidade; i++) {
				Optional<Carta> carta = contexto.comprarCarta(TipoCarta.RUMOR);
				if (carta.isEmpty()) {
					break;
				}
				cartas.add(carta.get());
			}
		}
		if (cartas.isEmpty()) {
			return new ResultadoEfeitoRumor(false, "Filha tagarela: baralho de rumores vazio");
		}
		final List<Carta> desenhadas = List.copyOf(cartas);
		Carta fantasma = cartaFantasma(desenhadas);
		List<Carta> opcoesCartas = fantasma == null ? desenhadas : List.of(fantasma);
		List<String> opcoes = opcoesCartas.stream().map(Carta::id).toList();
		String descricao = "Rumor " + rumor.id() + " (Filha tagarela): escolher rumor";
		contexto.solicitarEscolhaRumor(jogadorId, rumor, descricao, opcoes,
				new DadosEscolhaRumor(desenhadas));
		return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		List<Carta> desenhadas = dados.cartasDesenhadas();
		Carta fantasma = cartaFantasma(desenhadas);
		List<Carta> opcoesCartas = fantasma == null ? desenhadas : List.of(fantasma);
		Map<String, Carta> porId = new LinkedHashMap<>();
		for (Carta carta : opcoesCartas) {
			porId.put(carta.id(), carta);
		}
		Carta escolhida = porId.get(opcao);
		for (Carta carta : desenhadas) {
			if (escolhida == null || !carta.id().equals(escolhida.id())) {
				contexto.descartarCartaRumor(carta);
			}
		}
		if (escolhida == null) {
			return "Filha tagarela: opção inválida " + opcao;
		}
		return "Filha tagarela: escolhido " + escolhida.id() + "; "
				+ RumorApoio.entregarRumorDeEfeito(contexto, jogadorId, escolhida);
	}

	private static Carta cartaFantasma(List<Carta> desenhadas) {
		return desenhadas.stream()
				.filter(carta -> EfeitoCarta.NAVIO_FANTASMA.equals(carta.detalhes().efeito().codigo()))
				.findFirst().orElse(null);
	}
}
