package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class TestePericiaTest {

	@Test
	void quantidadeDeDadosSomaPericiaEModificadoresEConformeCriterio() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.QUATRO, FaceDado.DOIS);
		TestePericia teste = TestePericia.executar("T1", "J1", Pericia.RASTREAR, 2,
				List.of(new TestePericia.Modificador("efeito", 1), new TestePericia.Modificador("ferimento", 1)),
				TestePericia.Criterio.SUCESSO, "RASTREAR", dado);

		assertEquals(4, teste.quantidadeDados());
		assertEquals(4, teste.rolagem().quantidade());
		assertEquals(2, teste.totalModificadores());
		assertEquals(1, teste.sucessos());
		assertEquals(7, teste.somaNumerica());
		assertTrue(teste.sucesso());
		assertEquals(1, teste.valorConformeCriterio());

		TestePericia porQuantidade = TestePericia.executar("T2", "J1", Pericia.NAVEGACAO, 2, List.of(),
				TestePericia.Criterio.QUANTIDADE_SUCESSOS, "COMBATE",
				Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		assertEquals(2, porQuantidade.sucessos());
		assertEquals(2, porQuantidade.valorConformeCriterio());

		ObjetoJson json = teste.paraJson();
		assertEquals("T1", json.getString("id").orElse(""));
		assertEquals(4, json.getNumber("quantidadeDados").orElseThrow().intValue());
		assertEquals(1, json.getNumber("sucessos").orElseThrow().intValue());
		assertEquals(7, json.getNumber("somaNumerica").orElseThrow().intValue());
		assertEquals(4, json.getArray("dados").orElseThrow().size());
		assertEquals(2, json.getArray("modificadores").orElseThrow().size());
		assertTrue(json.getBoolean("sucesso").orElse(false));
	}

	@Test
	void falhaSemCaveirasEDesempateComparaSucessosDepoisSoma() {
		TestePericia falha = TestePericia.executar("T3", "J1", Pericia.RASTREAR, 2, List.of(),
				TestePericia.Criterio.SUCESSO, "RASTREAR",
				Dado.comResultadosFixos(FaceDado.UM, FaceDado.TRES));
		assertFalse(falha.sucesso());
		assertEquals(0, falha.sucessos());
		assertEquals(4, falha.somaNumerica());
		assertEquals(0, falha.valorConformeCriterio());

		TestePericia a = TestePericia.executar("A", "J1", Pericia.NAVEGACAO, 2, List.of(),
				TestePericia.Criterio.DESEMPATE, "COMBATE",
				Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.QUATRO));
		TestePericia b = TestePericia.executar("B", "J2", Pericia.NAVEGACAO, 2, List.of(),
				TestePericia.Criterio.DESEMPATE, "COMBATE",
				Dado.comResultadosFixos(FaceDado.SUCESSO_2, FaceDado.UM));
		assertEquals(1, a.sucessos());
		assertEquals(1, b.sucessos());
		assertTrue(TestePericia.compararParaDesempate(a, b) > 0, "soma maior devem vencer no desempate");
		assertTrue(TestePericia.compararParaDesempate(b, a) < 0);

		TestePericia maisSucessos = TestePericia.executar("C", "J1", Pericia.NAVEGACAO, 3, List.of(),
				TestePericia.Criterio.DESEMPATE, "COMBATE",
				Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM));
		assertTrue(TestePericia.compararParaDesempate(maisSucessos, a) > 0,
				"mais sucessos vencem antes da soma");
	}

	@Test
	void modificadorNegativoLimitaQuantidadeAZero() {
		Dado dado = Dado.comResultadosFixos(FaceDado.SUCESSO_1);
		TestePericia teste = TestePericia.executar("T4", "J1", Pericia.INFLUENCIA, 0,
				List.of(new TestePericia.Modificador("penalidade", -2)),
				TestePericia.Criterio.SUCESSO, "TESTE", dado);

		assertEquals(0, teste.quantidadeDados());
		assertFalse(teste.sucesso());
		assertEquals(0, teste.sucessos());
	}
}
