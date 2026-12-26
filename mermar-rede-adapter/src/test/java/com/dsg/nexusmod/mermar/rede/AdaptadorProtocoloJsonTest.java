package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;

class AdaptadorProtocoloJsonTest {

	@Test
	void converteHostParaNucleoEPreservaNomesTiposNulosEAusencia() {
		JsonObject host = JsonObject.builder()
				.put("texto", "valor")
				.put("numero", new BigDecimal("12.50"))
				.put("sim", true)
				.put("vazio", (String) null)
				.put("lista", JsonArray.of(new JsonString("a"),
						JsonObject.builder().put("k", BigDecimal.ONE).build()))
				.put("objeto", JsonObject.builder().put("interno", false).build())
				.build();
		ObjetoJson nucleo = AdaptadorProtocoloJson.paraNucleo(host);

		assertEquals("valor", nucleo.getString("texto").orElseThrow());
		assertEquals(0, nucleo.getNumber("numero").orElseThrow().compareTo(new BigDecimal("12.50")));
		assertEquals(true, nucleo.getBoolean("sim").orElseThrow());
		assertTrue(nucleo.contains("vazio"));
		assertTrue(nucleo.get("vazio") instanceof NuloJson);
		assertFalse(nucleo.contains("ausente"));
		assertEquals("a", ((TextoJson) ((ListaJson) nucleo.get("lista")).get(0)).value());
		assertEquals(false, nucleo.getObject("objeto").orElseThrow().getBoolean("interno").orElseThrow());
		assertEquals(host, AdaptadorProtocoloJson.paraHost(nucleo));
		assertEquals(host.keys(), AdaptadorProtocoloJson.paraHost(nucleo).keys(),
				"ordem e nomes das chaves são preservados");
		assertEquals(2, nucleo.getArray("lista").orElseThrow().size());
		assertEquals(JsonObject.empty(), AdaptadorProtocoloJson.paraHost((ObjetoJson) null));
		assertTrue(AdaptadorProtocoloJson.paraNucleo((JsonObject) null).isEmpty());
	}

	@Test
	void converteComandosEResultadosPreservandoContratoObservavel() {
		JsonObject wire = JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", "Z01")
				.put("porto", (String) null)
				.put("extra", JsonArray.ofStrings(List.of("x", "y")))
				.build();
		ComandoJogo comando = AdaptadorProtocoloJson.paraComando(wire);
		assertEquals(Partida.ACAO_MOVER, comando.acao().orElseThrow());
		assertEquals("Z01", comando.texto("zona").orElseThrow());
		assertTrue(comando.contem("porto"));
		assertTrue(comando.texto("porto").isEmpty());
		assertEquals(List.of("x", "y"), comando.lista("extra").orElseThrow().values().stream()
				.map(valor -> ((TextoJson) valor).value()).toList());
		assertNull(AdaptadorProtocoloJson.paraComando(null));

		ObjetoJson resultadoInterno = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(3))
				.put("jogador", "J1")
				.put("acao", Partida.ACAO_PASSAR)
				.put("detalhe", "passou a vez")
				.build();
		Partida.ResultadoComando resultado = new Partida.ResultadoComando(true, false, 3, resultadoInterno);
		JsonObject resultadoWire = AdaptadorProtocoloJson.paraHost(resultado);
		assertEquals(3, resultadoWire.getNumber("sequencia").orElseThrow().longValue());
		assertTrue(resultadoWire.getBoolean("aplicado").orElse(false));
		assertFalse(resultadoWire.getBoolean("duplicado").orElse(true));
		assertEquals("J1", resultadoWire.getObject("resultado").orElseThrow().getString("jogador").orElseThrow());
		assertEquals(Partida.ACAO_PASSAR,
				resultadoWire.getObject("resultado").orElseThrow().getString("acao").orElseThrow());
		assertEquals("J1", resultado.jogador());
		assertEquals(Partida.ACAO_PASSAR, resultado.acao());
		assertEquals("passou a vez", resultado.detalhe());
	}

	@Test
	void converteVisoesESalaSemVazamentoOuAlteracaoDeFormato() {
		VisaoPublica publica = new VisaoPublica(ObjetoJson.builder().put("partida", "P1").build());
		VisaoPrivada privada = new VisaoPrivada("J1",
				ObjetoJson.builder().put("jogador", "J1").put("segredo", "SEGREDO").build());
		VisaoPreparacao preparacao = new VisaoPreparacao("J1",
				ObjetoJson.builder().put("revelada", false).build(),
				ObjetoJson.builder().put("escolha", "ESCUNA").build());
		assertEquals(publica.paraJson(), AdaptadorProtocoloJson.paraNucleo(
				AdaptadorProtocoloJson.paraHost(publica)));
		assertEquals(privada.paraJson(), AdaptadorProtocoloJson.paraNucleo(
				AdaptadorProtocoloJson.paraHost(privada)));
		assertEquals(preparacao.paraJson(), AdaptadorProtocoloJson.paraNucleo(
				AdaptadorProtocoloJson.paraHost(preparacao)));
		assertTrue(AdaptadorProtocoloJson.paraHost(preparacao).getObject("privada").isPresent());
		assertFalse(AdaptadorProtocoloJson.paraHost(publica).contains("segredo"));

		SalaSnapshot sala = new SalaSnapshot("S1", "Sala", Sala.Estado.AGUARDANDO, 2, 4, false, "J1",
				List.of(new SalaSnapshot.Participante("J1", "Host", true, true, true)));
		JsonObject salaHost = AdaptadorProtocoloJson.paraHost(sala);
		assertEquals("S1", salaHost.getString("id").orElseThrow());
		assertEquals(sala, AdaptadorProtocoloJson.salaSnapshotDeHost(salaHost));
	}
}
