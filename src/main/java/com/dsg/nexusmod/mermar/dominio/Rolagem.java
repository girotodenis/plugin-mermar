package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Objects;

/** Resultado imutável de uma rolagem de dados. */
public record Rolagem(List<FaceDado> dados) {

	public Rolagem {
		Objects.requireNonNull(dados, "dados da rolagem são obrigatórios");
		dados = List.copyOf(dados);
	}

	public int quantidade() {
		return dados.size();
	}

	public int sucessos() {
		int total = 0;
		for (FaceDado face : dados) {
			if (face.sucesso()) {
				total++;
			}
		}
		return total;
	}

	public boolean sucesso() {
		return sucessos() > 0;
	}

	public int somaNumerica() {
		int total = 0;
		for (FaceDado face : dados) {
			total += face.valorNumerico();
		}
		return total;
	}
}
