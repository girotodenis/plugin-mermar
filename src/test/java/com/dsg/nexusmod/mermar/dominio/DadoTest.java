package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class DadoTest {

	@Test
	void facesTemQuatroNumerosEDoisSucessos() {
		long numericas = Arrays.stream(FaceDado.values()).filter(face -> !face.sucesso()).count();
		long sucessos = Arrays.stream(FaceDado.values()).filter(FaceDado::sucesso).count();
		Set<Integer> valoresNumericos = Arrays.stream(FaceDado.values()).filter(face -> !face.sucesso())
				.map(FaceDado::valorNumerico).collect(Collectors.toSet());

		assertEquals(4, numericas);
		assertEquals(2, sucessos);
		assertEquals(Set.of(1, 2, 3, 4), valoresNumericos);
		assertEquals(FaceDado.UM, FaceDado.deIndice(0));
		assertThrows(IllegalArgumentException.class, () -> FaceDado.deIndice(6));
		assertThrows(IllegalArgumentException.class, () -> FaceDado.deIndice(-1));
	}

	@Test
	void rolagemComResultadosFixosContaSucessosESomaNumerica() {
		Dado dado = Dado.comResultadosFixos(FaceDado.UM, FaceDado.SUCESSO_1, FaceDado.QUATRO, FaceDado.SUCESSO_2,
				FaceDado.DOIS);

		Rolagem rolagem = dado.rolar(5);

		assertEquals(5, rolagem.quantidade());
		assertEquals(2, rolagem.sucessos());
		assertEquals(7, rolagem.somaNumerica());
		assertTrue(rolagem.sucesso());
	}

	@Test
	void rolagemSemSucessoFalhaEUsaSomenteOsNumeros() {
		Rolagem rolagem = Dado.comResultadosFixos(FaceDado.UM, FaceDado.TRES).rolar(2);

		assertFalse(rolagem.sucesso());
		assertEquals(0, rolagem.sucessos());
		assertEquals(4, rolagem.somaNumerica());
	}

	@Test
	void resultadosFixosEsgotadosFalham() {
		Dado dado = Dado.comResultadosFixos(FaceDado.DOIS);
		assertEquals(1, dado.rolar(1).quantidade());
		assertThrows(IllegalStateException.class, () -> dado.rolar(1));
	}

	@Test
	void sorteioInjetadoPodeSerDeterministico() {
		Dado dado = Dado.comSorteio(() -> FaceDado.SUCESSO_1);
		Rolagem rolagem = dado.rolar(3);

		assertEquals(3, rolagem.quantidade());
		assertEquals(3, rolagem.sucessos());
	}

	@Test
	void aleatorioProduzResultadosValidosEQuantidadeRejeitaNegativo() {
		Dado dado = Dado.aleatorio();
		Rolagem rolagem = dado.rolar(200);

		assertEquals(200, rolagem.quantidade());
		assertTrue(rolagem.sucessos() >= 0 && rolagem.sucessos() <= 200);
		assertTrue(rolagem.dados().stream()
				.allMatch(face -> face.sucesso() || (face.valorNumerico() >= 1 && face.valorNumerico() <= 4)));
		assertEquals(0, dado.rolar(0).quantidade());
		assertThrows(IllegalArgumentException.class, () -> dado.rolar(-1));
	}
}
