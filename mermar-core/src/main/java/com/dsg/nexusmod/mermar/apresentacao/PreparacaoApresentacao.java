package com.dsg.nexusmod.mermar.apresentacao;

import java.util.ArrayList;
import java.util.List;

/** Preparação secreta autorizada do próprio jogador, em modelo neutro. */
public record PreparacaoApresentacao(boolean presente, ObjetoApresentacao publica, ObjetoApresentacao privada) {

	public PreparacaoApresentacao {
		publica = publica == null ? ObjetoApresentacao.empty() : publica;
		privada = privada == null ? ObjetoApresentacao.empty() : privada;
	}

	public static PreparacaoApresentacao ausente() {
		return new PreparacaoApresentacao(false, ObjetoApresentacao.empty(), ObjetoApresentacao.empty());
	}

	public static PreparacaoApresentacao de(ObjetoApresentacao preparacao) {
		if (preparacao == null || preparacao.isEmpty()) {
			return ausente();
		}
		return new PreparacaoApresentacao(true,
				preparacao.getObject("publica").orElse(ObjetoApresentacao.empty()),
				preparacao.getObject("privada").orElse(ObjetoApresentacao.empty()));
	}

	public boolean revelada() {
		return publica.getBoolean("revelada").orElse(false);
	}

	public String modoCapitaes() {
		return publica.getString("modoCapitaes").orElse("");
	}

	public boolean draftAtivo() {
		return publica.getObject("draft").flatMap(draft -> draft.getBoolean("ativo")).orElse(false);
	}

	public String decisaoPendenteId() {
		return privada.getObject("decisaoPendente").flatMap(d -> d.getString("id")).orElse("");
	}

	public List<String> opcoesSelecao() {
		List<String> opcoes = new ArrayList<>();
		if (draftAtivo()) {
			privada.getObject("draft").flatMap(d -> d.getArray("mao"))
					.ifPresent(lista -> adicionarIds(lista, opcoes));
		} else {
			privada.getArray("loteCapitaes").ifPresent(lista -> adicionarIds(lista, opcoes));
		}
		return List.copyOf(opcoes);
	}

	private static void adicionarIds(ListaApresentacao lista, List<String> destino) {
		for (ValorApresentacao valor : lista.values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String id = objeto.getString("id").orElse("");
				if (!id.isBlank()) {
					destino.add(id);
				}
			}
		}
	}
}
