package com.dsg.nexusmod.mermar.dominio.estado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;

class EstadoEmbarcacaoTest {

	private static Navio navio(int tripulacao) {
		return new Navio("NAVIO-T", TipoNavio.ESCUNA, 2, 2, tripulacao, 1, 4, false);
	}

	@Test
	void danoLeChaveMinusculaOuMaiusculaEClampaNegativo() {
		EstadoEmbarcacao estado = EstadoEmbarcacao.de(ObjetoJson.builder()
				.put("ouro", BigDecimal.TEN)
				.put("danos", ObjetoJson.builder().put("CASCO", BigDecimal.valueOf(2)).build())
				.build());
		assertEquals(2, estado.dano(LocalImpacto.CASCO));
		assertEquals(2, estado.danoTotalNaoTripulacao());

		EstadoEmbarcacao reduzido = estado.comDanoAdicional(LocalImpacto.CASCO, -5);
		assertEquals(0, reduzido.dano(LocalImpacto.CASCO));
		assertEquals(BigDecimal.TEN, reduzido.paraJson().getNumber("ouro").orElseThrow());

		EstadoEmbarcacao adicionado = reduzido.comDanoAdicional(LocalImpacto.CARGA, 3);
		assertEquals(3, adicionado.dano(LocalImpacto.CARGA));
		assertEquals(3, adicionado.paraJson().getObject("danos").orElseThrow()
				.getNumber("carga").orElseThrow().intValue());
	}

	@Test
	void danosZeradosPreenchemTodosOsLocaisNaOrdemDoEnum() {
		ObjetoJson zerados = EstadoEmbarcacao.danosZeradosJson();
		assertEquals(List.of("casco", "carga", "mastros", "tripulacao", "canhoes"),
				List.copyOf(zerados.keys()));
		for (LocalImpacto local : LocalImpacto.values()) {
			assertEquals(BigDecimal.ZERO, zerados
					.getNumber(local.name().toLowerCase(java.util.Locale.ROOT)).orElseThrow());
		}
	}

	@Test
	void assumirNavioZeraDanosTransfereTripulacaoESincronizaDano() {
		EstadoEmbarcacao estado = EstadoEmbarcacao.de(ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(7))
				.put("tripulacaoAtual", BigDecimal.valueOf(4))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(2))
						.put("tripulacao", BigDecimal.valueOf(1))
						.build())
				.build());
		Navio novo = navio(3);
		EstadoEmbarcacao assumido = estado.assumirNavio(novo, 1,
				Map.of(LocalImpacto.CASCO, 2, LocalImpacto.TRIPULACAO, 1), true);

		assertEquals(2, assumido.dano(LocalImpacto.CASCO));
		assertEquals(0, assumido.dano(LocalImpacto.CANHOES));
		assertEquals(1, assumido.tripulacaoAtual(novo));
		assertEquals(2, assumido.dano(LocalImpacto.TRIPULACAO));
		assertEquals(BigDecimal.valueOf(7), assumido.paraJson().getNumber("ouro").orElseThrow());
	}

	@Test
	void sincronizaDanoDeTripulacaoEComPerdaRespeitaZero() {
		Navio navio = navio(3);
		EstadoEmbarcacao estado = EstadoEmbarcacao.de(ObjetoJson.builder()
				.put("tripulacaoAtual", BigDecimal.valueOf(1))
				.build());
		assertEquals(2, estado.sincronizarDanoTripulacao(navio).dano(LocalImpacto.TRIPULACAO));

		EstadoEmbarcacao perdido = estado.comPerdaDeTripulacao(5, navio);
		assertEquals(0, perdido.tripulacaoAtual(navio));
		assertEquals(3, perdido.dano(LocalImpacto.TRIPULACAO));
		assertEquals(0, estado.comPerdaDeTripulacao(1, null).tripulacaoAtual(null));
	}

	@Test
	void cargasResolveMercadoriaPadraoEIgnoraRegistrosInvalidos() {
		EstadoEmbarcacao estado = EstadoEmbarcacao.de(ObjetoJson.builder()
				.put("carga", ListaJson.of(
						ObjetoJson.builder().put("id", "CARGA-01").build(),
						new NumeroJson(BigDecimal.ONE),
						new TextoJson("CARGA-02")))
				.build());
		List<Carga> cargas = estado.cargas(id -> id.equals("CARGA-01") ? "ACUCAR" : "CAFE");
		assertEquals(List.of(new Carga("CARGA-01", "ACUCAR"), new Carga("CARGA-02", "CAFE")), cargas);

		EstadoEmbarcacao adicionada = estado.comCargaAdicionada(new Carga("CARGA-03", "TABACO"),
				id -> id.equals("CARGA-01") ? "ACUCAR" : "CAFE");
		assertEquals(3, adicionada.cargas(id -> "").size());
		assertTrue(adicionada.cargas(id -> "").stream().anyMatch(carga -> carga.id().equals("CARGA-03")));
	}

	@Test
	void descartarExcedenteMantemPoliticaPadraoEMoveCargaParaOFinal() {
		EstadoEmbarcacao estado = EstadoEmbarcacao.de(ObjetoJson.builder()
				.put("carga", ListaJson.of(
						ObjetoJson.builder().put("id", "CARGA-01").put("mercadoria", "ACUCAR").build(),
						ObjetoJson.builder().put("id", "CARGA-02").put("mercadoria", "CAFE").build(),
						ObjetoJson.builder().put("id", "CARGA-03").put("mercadoria", "TABACO").build()))
				.put("ouro", BigDecimal.ZERO)
				.build());
		EstadoEmbarcacao.DescarteCarga descarte = estado.descartarExcedenteDeCarga(2);
		assertEquals(1, descarte.descartados());
		assertEquals(2, descarte.estado().paraJson().getArray("carga").orElseThrow().size());
		assertEquals(List.of("ouro", "carga"), List.copyOf(descarte.estado().paraJson().keys()));

		assertEquals(0, estado.descartarExcedenteDeCarga(3).descartados());
		assertEquals(0, EstadoEmbarcacao.de(null).descartarExcedenteDeCarga(1).descartados());
	}
}
