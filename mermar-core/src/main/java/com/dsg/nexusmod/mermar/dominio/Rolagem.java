package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Objects;

/** Resultado imutável de uma rolagem de dados. */
public record Rolagem(List<FaceDado> dados) {

	public Rolagem {
		Objects.requireNonNull(dados, "dados da rolagem são obrigatórios");
		dados = List.copyOf(dados);
	}

	/** Quantidade de dados rolados. */
	public int quantidade() {
		return dados.size();
	}

	/** Número de faces de sucesso (caveiras). */
	public int sucessos() {
		int total = 0;
		for (FaceDado face : dados) {
			if (face.sucesso()) {
				total++;
			}
		}
		return total;
	}

	/** Indica se houve ao menos um sucesso. */
	public boolean sucesso() {
		return sucessos() > 0;
	}

	/** Soma dos valores numéricos das faces (face de sucesso vale 0). */
	public int somaNumerica() {
		int total = 0;
		for (FaceDado face : dados) {
			total += face.valorNumerico();
		}
		return total;
	}
}
