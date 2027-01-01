package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

class CenaMercadorTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static Dado dadoRastreioSucesso() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	private static ObjetoJson mesa(Partida partida, String jogador) {
		ObjetoJson publica = partida.visaoPublicaPara(jogador).paraJson();
		return publica.getObject("tabuleiro").orElse(publica);
	}

	private static List<ObjetoJson> desfechos(Partida partida, String jogador) {
		List<ObjetoJson> lista = new ArrayList<>();
		for (ValorJson valor : mesa(partida, jogador).getArray("desfechosMercador").orElseThrow().values()) {
			lista.add((ObjetoJson) valor);
		}
		return lista;
	}

	private static ObjetoJson mercadorPublicoDaZona(Partida partida, String jogador, String zonaId) {
		for (ValorJson valor : mesa(partida, jogador).getArray("mercadoresPorZona").orElseThrow().values()) {
			ObjetoJson mercador = (ObjetoJson) valor;
			if (zonaId.equals(mercador.getString("zona").orElse(""))) {
				return mercador;
			}
		}
		throw new AssertionError("mercador ausente na visão pública da zona " + zonaId);
	}

	private static ObjetoJson comDanos(Partida partida, String jogador, LocalImpacto local, int pontos) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		if (atual == null) {
			atual = ObjetoJson.empty();
		}
		ObjetoJson.Builder danos = ObjetoJson.builder();
		ObjetoJson danosAtuais = atual.getObject("danos").orElse(ObjetoJson.empty());
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put(local.name().toLowerCase(java.util.Locale.ROOT), BigDecimal.valueOf(pontos));
		ObjetoJson.Builder estado = ObjetoJson.builder();
		for (String chave : atual.keys()) {
			estado.put(chave, atual.get(chave));
		}
		estado.put("danos", danos.build());
		partida.definirEstadoPrivado(jogador, estado.build());
		return estado.build();
	}

	private static void atacarZ01(Partida partida) {
		partida.registrarMovimento("J1", "Z01", "");
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
	}

	@Test
	void registrarValidaCamposZonaSubstituiEExpurgaEmRR1R2() {
		Partida partida = FixtureFase09.partida();
		Tabuleiro tabuleiro = partida.tabuleiro();

		assertThrows(IllegalArgumentException.class,
				() -> new Tabuleiro.CenaMercador(" ", "FICHA-MERCADOR-01", Nacao.INGLATERRA,
						Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 1));
		assertThrows(IllegalArgumentException.class,
				() -> new Tabuleiro.CenaMercador("Z01", " ", Nacao.INGLATERRA,
						Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 1));
		assertThrows(IllegalArgumentException.class,
				() -> new Tabuleiro.CenaMercador("Z01", "FICHA-MERCADOR-01", null,
						Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 1));
		assertThrows(IllegalArgumentException.class,
				() -> new Tabuleiro.CenaMercador("Z01", "FICHA-MERCADOR-01", Nacao.INGLATERRA, null, 1));
		assertThrows(IllegalArgumentException.class,
				() -> new Tabuleiro.CenaMercador("Z01", "FICHA-MERCADOR-01", Nacao.INGLATERRA,
						Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 0));
		assertThrows(IllegalArgumentException.class, () -> tabuleiro.registrarCenaMercador(null));
		RegraJogoException zonaInvalida = assertThrows(RegraJogoException.class,
				() -> tabuleiro.registrarCenaMercador(new Tabuleiro.CenaMercador("Z99", "FICHA-MERCADOR-01",
						Nacao.INGLATERRA, Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 1)));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, zonaInvalida.codigo());

		Tabuleiro.CenaMercador cena = new Tabuleiro.CenaMercador("Z02", "FICHA-MERCADOR-02", Nacao.FRANCA,
				Tabuleiro.CenaMercador.Tipo.CARGAS, 1);
		tabuleiro.registrarCenaMercador(cena);
		tabuleiro.registrarCenaMercador(new Tabuleiro.CenaMercador("Z01", "FICHA-MERCADOR-01",
				Nacao.INGLATERRA, Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, 1));
		assertEquals(2, tabuleiro.cenasMercador().size());
		assertEquals(cena, tabuleiro.cenasMercador().get("Z02"));
		assertThrows(UnsupportedOperationException.class, () -> tabuleiro.cenasMercador().clear(),
				"cenasMercador() deve ser cópia somente leitura");

		Tabuleiro.CenaMercador substituta = new Tabuleiro.CenaMercador("Z01", "FICHA-MERCADOR-02",
				Nacao.HOLANDA, Tabuleiro.CenaMercador.Tipo.CARGAS, 2);
		tabuleiro.registrarCenaMercador(substituta);
		assertEquals(2, tabuleiro.cenasMercador().size());
		assertEquals(substituta, tabuleiro.cenasMercador().get("Z01"),
				"registrar substitui a cena da mesma zona");
		assertEquals(1, tabuleiro.cenasMercador().get("Z02").rodadaCriacao());

		Tabuleiro fresca = FixtureFase09.partida().tabuleiro();
		fresca.registrarCenaMercador(cena);
		fresca.expurgarCenasMercador(1);
		assertNotNull(fresca.cenasMercador().get("Z02"), "visível em R");
		fresca.expurgarCenasMercador(2);
		assertNotNull(fresca.cenasMercador().get("Z02"), "visível em R+1");
		fresca.expurgarCenasMercador(3);
		assertNull(fresca.cenasMercador().get("Z02"), "expurgada no início de R+2");

		List<ObjetoJson> ordenados = desfechos(partida, "J2");
		assertEquals(2, ordenados.size());
		assertEquals("Z01", ordenados.get(0).getString("zona").orElse(""));
		assertEquals("Z02", ordenados.get(1).getString("zona").orElse(""));
	}

	@Test
	void mercadorOcultoNaoVazaIdNacionalidadeEDesfechosSempreExistemVazios() {
		Partida partida = FixtureFase09.partida();
		ObjetoJson mesa = mesa(partida, "J2");
		assertTrue(mesa.getArray("desfechosMercador").isPresent(),
				"array desfechosMercador deve existir mesmo vazio");
		assertEquals(0, mesa.getArray("desfechosMercador").orElseThrow().size());
		ObjetoJson oculto = mercadorPublicoDaZona(partida, "J2", "Z01");
		assertTrue(oculto.getBoolean("presente").orElse(false));
		assertFalse(oculto.getBoolean("revelada").orElse(true));
		assertTrue(oculto.getBoolean("viradaParaBaixo").orElse(false));
		assertFalse(oculto.contains("id"), "mercador oculto não pode vazar id");
		assertFalse(oculto.contains("nacionalidade"), "mercador oculto não pode vazar nacionalidade");
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString().contains("FICHA-MERCADOR-01"));
	}

	@Test
	void deixarPartirExpoeMercadorReveladoSemDesfecho() {
		Partida partida = FixtureFase09.partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.registrarMovimento("J1", "Z01", "");
		partida.tabuleiro().definirNacaoPorto("P01", Nacao.FRANCA);
		partida.tabuleiro().definirNacaoZona("Z01", Nacao.FRANCA);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, "FRANCA");
		assertTrue(partida.decisaoPendente().id().startsWith("MERCANTE_ATAQUE_"));
		resolver(partida, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE);

		for (String jogador : List.of("J1", "J2")) {
			ObjetoJson mercador = mercadorPublicoDaZona(partida, jogador, "Z01");
			assertTrue(mercador.getBoolean("presente").orElse(false));
			assertTrue(mercador.getBoolean("revelada").orElse(false));
			assertFalse(mercador.getBoolean("viradaParaBaixo").orElse(true));
			assertEquals("FICHA-MERCADOR-01", mercador.getString("id").orElse(""));
			assertEquals("FRANCA", mercador.getString("nacionalidade").orElse(""));
			assertEquals(0, desfechos(partida, jogador).size());
			assertTrue(mesa(partida, jogador).getArray("desfechosMercador").isPresent());
		}
	}

	@Test
	void ataqueComSucessoRegistraNaufragioEReconexaoMantemDesfecho() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucesso(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		String fichaId = partida.tabuleiro().mercadorDaZona("Z01").id();
		atacarZ01(partida);
		assertNull(partida.decisaoPendente());

		Tabuleiro.CenaMercador cena = partida.tabuleiro().cenasMercador().get("Z01");
		assertNotNull(cena, "ataque bem-sucedido cria cena NAUFRAGIO");
		assertEquals("Z01", cena.zonaId());
		assertEquals(fichaId, cena.fichaId());
		assertEquals(Nacao.INGLATERRA, cena.nacionalidade());
		assertEquals(Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, cena.tipo());
		assertEquals(partida.rodada(), cena.rodadaCriacao());

		for (String jogador : List.of("J1", "J2")) {
			List<ObjetoJson> desfechos = desfechos(partida, jogador);
			assertEquals(1, desfechos.size());
			ObjetoJson desfecho = desfechos.get(0);
			assertEquals("Z01", desfecho.getString("zona").orElse(""));
			assertEquals("NAUFRAGIO", desfecho.getString("tipo").orElse(""));
			assertEquals(fichaId, desfecho.getString("fichaId").orElse(""));
			assertEquals("INGLATERRA", desfecho.getString("nacionalidade").orElse(""));
			assertEquals(cena.rodadaCriacao(),
					desfecho.getNumber("rodadaCriacao").orElseThrow().intValue());
			assertEquals(cena.rodadaCriacao() + 2,
					desfecho.getNumber("rodadaExpiracao").orElseThrow().intValue());
		}
		// Nova leitura/snapshot (reconexão) da mesma Partida mantém o desfecho.
		var reconexao = partida.visaoPublicaPara("J2");
		ObjetoJson mesaReconectada = reconexao.paraJson().getObject("tabuleiro")
				.orElse(reconexao.paraJson());
		assertEquals(1, mesaReconectada.getArray("desfechosMercador").orElseThrow().size());
	}

	@Test
	void ataqueComEscolhaDeCargasSoRegistraCenaAposRetornoFinal() {
		FixtureFase09.CargaTeste impacto = new FixtureFase09.CargaTeste(4, 0, 0, 1, 0, 0, 0);
		Partida partida = FixtureFase09.partida(dadoRastreioSucesso(), impacto,
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4));
		String fichaId = partida.tabuleiro().mercadorDaZona("Z01").id();
		atacarZ01(partida);

		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertNotNull(escolha, "esperava decisão de manter cargas");
		assertTrue(escolha.id().startsWith("MERCANTE_MANTER_CARGA_"), escolha.id());
		assertTrue(partida.tabuleiro().cenasMercador().isEmpty(),
				"nenhuma cena antes do retorno final da escolha de cargas");
		assertEquals(0, desfechos(partida, "J2").size());

		String opcao = escolha.opcoes().stream()
				.filter(candidata -> candidata.startsWith(Partida.OPCAO_MANTER_CARGAS))
				.findFirst().orElseThrow();
		resolver(partida, opcao);
		assertNull(partida.decisaoPendente());
		Tabuleiro.CenaMercador cena = partida.tabuleiro().cenasMercador().get("Z01");
		assertNotNull(cena);
		assertEquals(Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, cena.tipo());
		assertEquals(fichaId, cena.fichaId());
		assertEquals(1, desfechos(partida, "J2").size());
	}

	@Test
	void fugaRegistraCaixasDeCarga() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucesso(),
				FixtureFase09.CargaTeste.comFuga(5, 2, 1, 1, 1),
				FixtureFase09.CargaTeste.comFuga(5, 1, 0, 0, 0),
				FixtureFase09.CargaTeste.comFuga(5, 1, 0, 0, 0));
		String fichaId = partida.tabuleiro().mercadorDaZona("Z01").id();
		atacarZ01(partida);
		assertNull(partida.decisaoPendente());

		Tabuleiro.CenaMercador cena = partida.tabuleiro().cenasMercador().get("Z01");
		assertNotNull(cena, "fuga do mercador cria cena CARGAS");
		assertEquals(Tabuleiro.CenaMercador.Tipo.CARGAS, cena.tipo());
		assertEquals(fichaId, cena.fichaId());
		assertEquals(Nacao.INGLATERRA, cena.nacionalidade());
		assertEquals(partida.rodada(), cena.rodadaCriacao());
		ObjetoJson desfecho = desfechos(partida, "J2").get(0);
		assertEquals("CARGAS", desfecho.getString("tipo").orElse(""));
		assertEquals("Z01", desfecho.getString("zona").orElse(""));
	}

	@Test
	void localDestruidoNaoRegistraCena() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucesso(),
				new FixtureFase09.CargaTeste(4, 0, 0, 0, 1, 0, 0),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento("J1", "Z01", "");
		comDanos(partida, "J1", LocalImpacto.MASTROS, 1);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);
		assertNull(partida.decisaoPendente());
		assertTrue(partida.tabuleiro().cenasMercador().isEmpty(), "local destruído não cria cena");
		assertEquals(0, desfechos(partida, "J2").size());
	}

	@Test
	void expurgoOcorreNoInicioDaRodadaR2ViaPartida() {
		Partida partida = FixtureFase09.partida();
		int r = partida.rodada();
		String fichaId = partida.tabuleiro().mercadorDaZona("Z01").id();
		partida.tabuleiro().registrarCenaMercador(new Tabuleiro.CenaMercador("Z01", fichaId,
				Nacao.INGLATERRA, Tabuleiro.CenaMercador.Tipo.CARGAS, r));
		assertEquals(1, desfechos(partida, "J1").size());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals(r + 1, partida.rodada());
		assertNotNull(partida.tabuleiro().cenasMercador().get("Z01"), "visível em R+1");
		assertEquals(1, desfechos(partida, "J1").size());

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals(r + 2, partida.rodada());
		assertNull(partida.tabuleiro().cenasMercador().get("Z01"),
				"expurgada no início de R+2");
		assertEquals(0, desfechos(partida, "J1").size());
	}
}
