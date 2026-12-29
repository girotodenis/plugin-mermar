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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.Cacado;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ContratadorDeNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.TransporteDePrisioneiro;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcabarComORum;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Cobre a conclusão de cada uma das 25 cartas de missão: ao concluir, o efeito
 * provisório da carta (ouro, carga, rumor, recompensa, benefício permanente,
 * remoção de recompensa) precisa ser aplicado no estado do jogo.
 */
class MissaoEfeitosTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson missao(String operacao, String id) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", id);
		if (operacao != null) {
			builder.put("operacao", operacao);
		}
		return builder.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	private static ObjetoJson rastrear(String alvo) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null) {
			builder.put("alvo", alvo);
		}
		return builder.build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson comprar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build();
	}

	private static ObjetoJson comprar(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson estaleiroModificacao() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO)
				.build();
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void adicionarCartaGloria(Partida partida, String jogador, String cartaId) {
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(candidata -> candidata.id().equals(cartaId)).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria(jogador, carta);
	}

	private static String cargaRum() {
		Catalogo catalogo = CatalogoXml.carregar();
		return catalogo.cartas(TipoCarta.CARGA).stream().map(Carta::id)
				.filter(id -> "RUM".equalsIgnoreCase(catalogo.mercadoriaDaCarta(id).orElse("")))
				.findFirst().orElseThrow();
	}

	private static void definirCargaNoEstado(Partida partida, String jogador, String cargaId) {
		partida.definirEstadoPrivado(jogador, ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("carga", ListaJson.ofStrings(List.of(cargaId)))
				.build());
	}

	private static boolean cartaGloriaNaMao(Partida partida, String jogador, String cartaId) {
		return partida.preparacao().cartasGloria(jogador).stream()
				.anyMatch(carta -> carta.id().equals(cartaId));
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		if (!"J1".equals(partida.jogadorAtivo())) {
			enviar(partida, "J2", passar());
		}
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static Aleatoriedade ordenarMissaoECargas(String missaoPrimeira, String... cargasPrimeiro) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)) {
					return;
				}
				List<Carta> originais = new ArrayList<>();
				for (T item : lista) {
					originais.add((Carta) item);
				}
				List<Carta> reordenadas = new ArrayList<>();
				if (primeira.tipo() == TipoCarta.MISSAO && missaoPrimeira != null) {
					originais.stream().filter(carta -> carta.id().equals(missaoPrimeira)).findFirst()
							.ifPresent(reordenadas::add);
				} else if (primeira.tipo() == TipoCarta.CARGA && cargasPrimeiro.length > 0) {
					for (String id : cargasPrimeiro) {
						originais.stream().filter(carta -> carta.id().equals(id)).findFirst()
								.ifPresent(reordenadas::add);
					}
				}
				for (Carta carta : originais) {
					if (!reordenadas.contains(carta)) {
						reordenadas.add(carta);
					}
				}
				@SuppressWarnings("unchecked")
				List<Carta> destino = (List<Carta>) lista;
				destino.clear();
				destino.addAll(reordenadas);
			}

			@Override
			public int proximoInt(int limite) {
				return 0;
			}
		};
	}

	private static Partida partida(Catalogo catalogo, String missaoPrimeira, Dado dado,
			String... cargasPrimeiro) {
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				ordenarMissaoECargas(missaoPrimeira, cargasPrimeiro));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-MISSAO-EFEITO", List.of("J1", "J2"), preparacao, dado);
	}

	private static Partida partidaOficial(String missaoPrimeira, String... cargasPrimeiro) {
		return partida(CatalogoXml.carregar(), missaoPrimeira,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1), cargasPrimeiro);
	}

	private static Partida partidaComCapitaes(String missaoPrimeira, String capitaoJ1, String capitaoJ2,
			Dado dado) {
		Aleatoriedade base = ordenarMissaoECargas(missaoPrimeira);
		Aleatoriedade ordenada = new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (!lista.isEmpty() && lista.get(0) instanceof Capitao) {
					List<Capitao> originais = new ArrayList<>();
					for (T item : lista) {
						originais.add((Capitao) item);
					}
					List<Capitao> reordenados = new ArrayList<>();
					for (String id : List.of(capitaoJ1, capitaoJ2)) {
						originais.stream().filter(capitao -> capitao.id().equals(id)).findFirst()
								.ifPresent(reordenados::add);
					}
					for (Capitao capitao : originais) {
						if (!reordenados.contains(capitao)) {
							reordenados.add(capitao);
						}
					}
					@SuppressWarnings("unchecked")
					List<Capitao> destino = (List<Capitao>) lista;
					destino.clear();
					destino.addAll(reordenados);
					return;
				}
				base.embaralhar(lista);
			}

			@Override
			public int proximoInt(int limite) {
				return base.proximoInt(limite);
			}
		};
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"), ordenada);
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-MISSAO-EFEITO", List.of("J1", "J2"), preparacao, dado);
	}

	private static void definirTripulacao(Partida partida, String jogador, int valor) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		builder.put("tripulacaoAtual", BigDecimal.valueOf(valor));
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static Partida partidaComMercadores(String missaoPrimeira) {
		Catalogo catalogo = FixtureFase09.catalogoOficialComMercadoresConhecidos();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				ordenarMissaoECargas(missaoPrimeira));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Navio fragata = catalogo.navios().stream().filter(n -> n.tipo() == TipoNavio.FRAGATA)
				.findFirst().orElseThrow();
		preparacao.substituirNavio("J1", fragata);
		return new Partida("M-MISSAO-MERCADOR", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static void reivindicarNoPorto(Partida partida, String porto, String missaoId) {
		posicionarNoPorto(partida, "J1", porto);
		assertTrue(enviar(partida, "J1", missao(null, missaoId)).aplicado());
		assertEquals(missaoId, partida.missaoDoJogador("J1").orElseThrow().id());
	}

	private static String comprarCarga(Partida partida, String porto, String mercadoria) {
		return comprarCargas(partida, porto, mercadoria, 1).get(0);
	}

	private static List<String> comprarCargas(Partida partida, String porto, String mercadoria,
			int quantidade) {
		posicionarNoPorto(partida, "J1", porto);
		Partida.ResultadoComando consulta = enviar(partida, "J1", comprar());
		assertTrue(consulta.aplicado());
		List<String> ids = new ArrayList<>();
		for (ValorJson valor : consulta.resultado().getArray("oferta").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item
					&& mercadoria.equalsIgnoreCase(item.getString("mercadoria").orElse(""))) {
				ids.add(item.getString("id").orElse(""));
				if (ids.size() == quantidade) {
					break;
				}
			}
		}
		assertEquals(quantidade, ids.size(), "oferta deveria conter " + quantidade + " de " + mercadoria);
		assertTrue(enviar(partida, "J1", comprar(ids.toArray(String[]::new))).aplicado());
		return ids;
	}

	private static List<String> comprarCargaEspecifica(Partida partida, String porto,
			String... mercadorias) {
		posicionarNoPorto(partida, "J1", porto);
		Partida.ResultadoComando consulta = enviar(partida, "J1", comprar());
		assertTrue(consulta.aplicado());
		List<String> ids = new ArrayList<>();
		for (String mercadoria : mercadorias) {
			for (ValorJson valor : consulta.resultado().getArray("oferta").orElseThrow().values()) {
				if (valor instanceof ObjetoJson item
						&& mercadoria.equalsIgnoreCase(item.getString("mercadoria").orElse(""))) {
					String id = item.getString("id").orElse("");
					if (!ids.contains(id)) {
						ids.add(id);
						break;
					}
				}
			}
		}
		assertEquals(mercadorias.length, ids.size(),
				"oferta deveria conter " + List.of(mercadorias) + ": " + consulta.resultado());
		assertTrue(enviar(partida, "J1", comprar(ids.toArray(String[]::new))).aplicado());
		return ids;
	}

	private static void definirDemanda(Partida partida, String porto, String mercadoria) {
		Ficha ficha = null;
		if (mercadoria != null && !mercadoria.isBlank()) {
			Catalogo catalogo = CatalogoXml.carregar();
			ficha = catalogo.fichas(TipoFicha.DEMANDA).stream()
					.filter(candidata -> mercadoria.equalsIgnoreCase(
							catalogo.mercadoriaDaFicha(candidata.id()).orElse("")))
					.findFirst().orElseThrow();
		}
		partida.tabuleiro().substituirDemanda(porto, ficha);
	}

	private static void atacarMercador(Partida partida, String zona, String nacionalidadeEscolhida) {
		posicionarNoMar(partida, "J1", zona);
		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-" + zona)).aplicado());
		while (partida.decisaoPendente() != null) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String opcao;
			if (decisao.id().startsWith("MERCANTE_NACIONALIDADE_")) {
				opcao = nacionalidadeEscolhida == null ? decisao.opcoes().get(0)
						: decisao.opcoes().stream().filter(nacionalidadeEscolhida::equals).findFirst()
								.orElse(decisao.opcoes().get(0));
			} else if (decisao.id().startsWith("MERCANTE_ATAQUE_")) {
				opcao = Partida.OPCAO_ATACAR_MERCANTE;
			} else if (decisao.id().startsWith("MERCANTE_CARGA_")
					|| decisao.id().startsWith("MERCANTE_ARMA_")) {
				opcao = Partida.OPCAO_PARAR;
			} else {
				throw new AssertionError("Decisão inesperada: " + decisao.id());
			}
			resolver(partida, opcao);
		}
	}

	private static void derrotarEmbarcacao(Partida partida) {
		partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.ESCUNA);
	}

	private static int inteiroExtraido(String padrao, String texto) {
		Matcher matcher = Pattern.compile(padrao).matcher(texto);
		assertTrue(matcher.find(), "padrão não encontrado: " + padrao + " em " + texto);
		return Integer.parseInt(matcher.group(1));
	}

	private static String ultimoDetalheAtaqueMercante(Partida partida) {
		return partida.eventos().stream().filter(evento -> "ATAQUE_MERCANTE".equals(evento.acao()))
				.reduce((primeiro, segundo) -> segundo).map(Partida.Evento::detalhePublico).orElse("");
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(m -> m.id().equals(missaoId)).findFirst().orElseThrow()
				.status();
	}

	@Test
	void carta01CacadoConcluiTransporteCom15Ouros() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-01"));
		assertTrue(concluiu.aplicado());
		assertEquals(15, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-01"));
	}

	@Test
	void cacadoColocaNpcDedicadoNoInicioDoProximoTurnoENaoAntes() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		String zonaTortuga = partida.preparacao().zonaDoPorto("P04");
		posicionarNoPorto(partida, "J1", "P04");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-01"));
		assertTrue(reivindicou.aplicado());
		assertTrue(partida.npcPorId(Cacado.NPC_ID).isEmpty(),
				"o NPC dedicado só surge no início do próximo turno do dono");
		String textoReivindicacao = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(textoReivindicacao.contains("Caçado ativo"), textoReivindicacao);
		assertTrue(textoReivindicacao.contains("próximo turno"), textoReivindicacao);
		assertFalse(textoReivindicacao.contains(Cacado.NPC_ID),
				"mensagem não deve expor o código do NPC: " + textoReivindicacao);

		avancarParaProximoTurnoDeJ1(partida);

		Npc npc = partida.npcPorId(Cacado.NPC_ID).orElseThrow();
		assertEquals("Caçador Pirata", npc.capitao());
		assertEquals(CategoriaNpc.PIRATA, npc.categoria());
		assertEquals(Nacao.DESCONHECIDA, npc.nacao());
		assertEquals(TipoNavio.ESCUNA, npc.embarcacao());
		assertEquals(new Pericias(2, 2, 2, 2), npc.pericias());
		assertEquals(zonaTortuga, npc.zonaId());
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		String textoAtivo = missaoJson.getString("efeitoAtivoTexto").orElse("");
		assertTrue(textoAtivo.contains("Caçado ativo"), textoAtivo);
		assertTrue(textoAtivo.contains("navio pirata em"), textoAtivo);
		assertTrue(missaoJson.getBoolean("npcMissaoPresente").orElse(false));
	}

	@Test
	void cacadoNaoCriaNpcQuandoJaExistePirataNaZonaDoJogador() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		String zonaTortuga = partida.preparacao().zonaDoPorto("P04");
		partida.inserirNpc(new Npc("NPC-PIRATA-EXISTENTE", "Pirata Existente", CategoriaNpc.PIRATA,
				Nacao.DESCONHECIDA, TipoNavio.ESCUNA, new Pericias(2, 2, 2, 2), zonaTortuga, false));
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");

		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(partida.npcPorId(Cacado.NPC_ID).isEmpty());
		assertTrue(partida.npcPorId("NPC-PIRATA-EXISTENTE").isPresent());
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		String texto = missaoJson.getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("já presente"), texto);
		assertFalse(missaoJson.getBoolean("npcMissaoPresente").orElse(true));
	}

	@Test
	void cacadoPrioridadeCacaPirataValeParaQualquerNpcPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");
		posicionarNoMar(partida, "J1", "Z01");
		posicionarNoMar(partida, "J2", "Z01");
		partida.inserirNpc(new Npc("NPC-PI", "Capitão Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA,
				TipoNavio.ESCUNA, new Pericias(2, 2, 2, 2), "Z01", false));
		partida.definirEstadoPrivado("J2", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(100))
				.put("carga", ListaJson.empty())
				.build());

		assertEquals(List.of("J1", "J2"), partida.alvosEmPrioridade("NPC-PI"),
				"o dono da missão vai ao topo da prioridade de caça de qualquer NPC pirata");
	}

	@Test
	void cacadoConcluirRemoveNpcDedicadoELimpaEstado() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(partida.npcPorId(Cacado.NPC_ID).isPresent());
		posicionarNoPorto(partida, "J1", "P16");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-01"));

		assertTrue(concluiu.aplicado());
		assertTrue(partida.npcPorId(Cacado.NPC_ID).isEmpty());
		assertEquals("Caçado encerrado: prioridade de caça pirata removida",
				concluiu.resultado().getString("efeitoEncerradoTexto").orElse(""));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-01"));
	}

	@Test
	void cacadoFalharRemoveNpcDedicadoELimpaEstado() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(partida.npcPorId(Cacado.NPC_ID).isPresent());
		Missao missao = partida.missaoDoJogador("J1").orElseThrow();

		partida.acessoEfeitos().falharMissao(missao, "J1", "teste de falha forçado");

		assertTrue(partida.npcPorId(Cacado.NPC_ID).isEmpty());
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-01"));
	}

	@Test
	void carta02FloraDeFaunaConcluiRastreandoZ14Com5PorSucesso() {
		Partida partida = partidaOficial("CARTA-MISSAO-02");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-02");
		posicionarNoMar(partida, "J1", "Z14");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear(null));
		assertTrue(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		int sucessos = rastreou.resultado().getNumber("sucessos").orElseThrow().intValue();
		assertEquals(5 * sucessos, rastreou.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 5 * sucessos, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-02"));
	}

	@Test
	void carta03CartaHolandesaDeCorsoConcluiAoDerrotarEmbarcacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-03");
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		derrotarEmbarcacao(partida);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-03"));
		assertEquals(1, partida.gloriaPublica("J1"));
	}

	@Test
	void carta03CartaHolandesaDeCorsoExpoeEfeitoAtivoEEncerraAoConcluir() {
		Partida partida = partidaOficial("CARTA-MISSAO-03");
		posicionarNoPorto(partida, "J1", "P13");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-03"));
		assertTrue(reivindicou.aplicado());
		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Carta holandesa de corso"), texto);
		assertTrue(texto.contains("HOLANDA"), texto);
		assertTrue(texto.contains("+3 ouros"), texto);
		assertFalse(texto.contains("CARTA_HOLANDESA_DE_CORSO"), texto);
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		assertEquals("HOLANDA", missaoJson.getString("nacaoCorsaria").orElse(""));
		assertEquals(3, missaoJson.getNumber("bonusAtaqueMercante").orElseThrow().intValue());

		derrotarEmbarcacao(partida);

		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-03"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao concluir");
	}

	@Test
	void carta03CartaHolandesaDeCorsoNavioHolandesIgnoraJogadorComRegistro() {
		Partida partida = partidaOficial("CARTA-MISSAO-03");
		partida.definirRecompensa("J1", Nacao.FRANCA, 3);
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		String zona = partida.preparacao().zonaDoPorto("P13");
		partida.inserirNpc(new Npc("NPC-NL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(partida, "J1", zona);
		int testesAntes = partida.testesPericia().size();

		avancarParaProximoTurnoDeJ1(partida);

		assertEquals(testesAntes, partida.testesPericia().size(),
				"navio holandês não rastreia o jogador com a carta ativa");
		assertTrue(partida.encontrosNpc().isEmpty(), "não deve gerar encontro/combate");
		assertFalse(partida.emCombate());
		assertTrue(partida.alvosEmPrioridade("NPC-NL").isEmpty(),
				"navio holandês não persegue o dono da carta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> evento.detalhePublico().contains("ignora você")
						&& evento.detalhePublico().contains("Carta holandesa de corso")
						&& !evento.detalhePublico().contains("CARTA_HOLANDESA_DE_CORSO")),
				"evento deve registrar que o navio holandês ignora o jogador");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("ignora você")
						&& mensagem.texto().contains("Carta holandesa de corso")));
	}

	@Test
	void carta03CartaHolandesaDeCorsoOutrasNacoesPerseguemJogadorComoPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-03");
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		String zona = partida.preparacao().zonaDoPorto("P13");
		partida.inserirNpc(new Npc("NPC-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		partida.inserirNpc(new Npc("NPC-NL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(partida, "J1", zona);

		assertTrue(partida.alvosEmPrioridade("NPC-FR").contains("J1"),
				"outras nações tratam o dono da carta como pirata mesmo sem recompensa");
		assertTrue(partida.alvosEmPrioridade("NPC-NL").isEmpty(),
				"a nação corsária ignora o dono da carta");
		assertTrue(partida.npcsHostisNaZona("J1").stream().anyMatch(npc -> "NPC-FR".equals(npc.id())));
		assertTrue(partida.npcsHostisNaZona("J1").stream().noneMatch(npc -> "NPC-NL".equals(npc.id())));

		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(partida.testesPericia().stream().anyMatch(teste -> "NPC:NPC-FR".equals(teste.jogadorId())),
				"navio de outra nação rastreia o dono da carta como pirata");
		assertTrue(partida.encontrosNpc().stream().anyMatch(encontro -> "NPC-FR".equals(encontro.npcId())));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("NPC-NL rastreou")));
	}

	@Test
	void carta03CartaHolandesaDeCorsoNaoAlteraNpcsSemMissaoAtiva() {
		Partida comRecompensa = partidaOficial("CARTA-MISSAO-03");
		comRecompensa.definirRecompensa("J1", Nacao.INGLATERRA, 3);
		comRecompensa.rodada();
		String zona = comRecompensa.preparacao().zonaDoPorto("P13");
		comRecompensa.inserirNpc(new Npc("NPC-NL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(comRecompensa, "J1", zona);

		avancarParaProximoTurnoDeJ1(comRecompensa);

		assertTrue(comRecompensa.testesPericia().stream()
				.anyMatch(teste -> "NPC:NPC-NL".equals(teste.jogadorId())),
				"sem missão o navio holandês rastreia normalmente");
		assertTrue(comRecompensa.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("ignora você")));

		Partida semRecompensa = partidaOficial("CARTA-MISSAO-03");
		reivindicarNoPorto(semRecompensa, "P13", "CARTA-MISSAO-03");
		derrotarEmbarcacao(semRecompensa);
		String zonaSem = semRecompensa.preparacao().zonaDoPorto("P13");
		semRecompensa.inserirNpc(new Npc("NPC-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zonaSem, false));
		posicionarNoMar(semRecompensa, "J1", zonaSem);
		assertFalse(semRecompensa.alvosEmPrioridade("NPC-FR").contains("J1"),
				"encerrada a carta, outra nação volta ao comportamento normal (sem alvo sem recompensa)");
		assertTrue(semRecompensa.alvosEmPrioridade("NPC-FR").isEmpty());
	}

	@Test
	void carta03CartaHolandesaDeCorsoReceberRecompensaHolandesaFalhaELimpaEfeito() {
		Partida partida = partidaOficial("CARTA-MISSAO-03");
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").orElseThrow().getBoolean("efeitoAtivo").orElse(false));

		partida.adicionarRecompensa("J1", Nacao.HOLANDA, 1, "TESTE");

		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-03"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao falhar");
	}

	@Test
	void carta03CartaHolandesaDeCorsoAtaqueMercanteRecebeTresOurosFixoForaDoSaque() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-03");
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z06", "FRANCA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertTrue(detalhe.contains("bônus de missão +3 ouros"), detalhe);
		assertEquals(saque, inteiroExtraido("SAQUE com sucesso, (\\d+) ouros", detalhe),
				"o saque não inclui o bônus de missão");
		assertEquals(ouroAntes + saque + 3, partida.ouro("J1"),
				"o bônus de +3 é ouro fixo uma vez por ataque, fora do saque");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-03"),
				"o ataque mercante não conclui a carta de corso");
	}

	@Test
	void carta03CartaHolandesaDeCorsoAtaqueMercanteHolandesSemBonusEFalhaMissao() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-03");
		reivindicarNoPorto(partida, "P13", "CARTA-MISSAO-03");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z12", "HOLANDA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		assertFalse(detalhe.contains("bônus de missão"), detalhe);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertEquals(ouroAntes + saque, partida.ouro("J1"));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-03"),
				"recompensa holandesa recebida no ataque encerra a carta de corso");
	}

	@Test
	void carta04OPaiDaDesculpaExecutaSequenciaDeTestes() {
		Partida partida = partidaOficial("CARTA-MISSAO-04");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		int testesAntes = partida.testesPericia().size();
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));
		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(testesAntes + 2, partida.testesPericia().size());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-04"));
	}

	@Test
	void carta05ContrabandoDeArmasPagaPorEspacoDeCarga() {
		Partida partida = partidaOficial("CARTA-MISSAO-05");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-05");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		int capacidade = partida.capacidadeCarga("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-05"));
		assertTrue(concluiu.aplicado());
		assertEquals(5 * capacidade, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 5 * capacidade, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-05"));
	}

	@Test
	void carta06MagiaNegraConcluiComDuasCargasEUmRumor() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P05");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-06"));
		assertTrue(concluiu.aplicado());
		assertEquals(5, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 5, partida.ouro("J1"));
		assertEquals(2, partida.carga("J1").size());
		assertTrue(partida.rumorDe("J1").isPresent());
		assertEquals(2, concluiu.resultado().getArray("cargasRecebidas").orElseThrow().size());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-06"));
	}

	@Test
	void carta06MagiaNegraReivindicacaoExpoeEfeitoAtivoSemCodigoCru() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		posicionarNoPorto(partida, "J1", "P02");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-06"));
		assertTrue(reivindicou.aplicado());

		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Magia negra ativo"), texto);
		assertTrue(texto.contains("Liderança"), texto);
		assertTrue(texto.contains("nenhuma zona testada"), texto);
		assertFalse(texto.contains("MAGIA_NEGRA"), texto);
		assertFalse(texto.contains("CARTA-MISSAO-06"), texto);

		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		assertEquals(0, missaoJson.getNumber("testesLiderancaFeitos").orElseThrow().intValue());
		assertTrue(missaoJson.getArray("zonasTestadas").orElseThrow().values().isEmpty());
	}

	@Test
	void carta06MagiaNegraTestaLiderancaAoSairDoPortoEUmaVezPorZona() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		int testesAntes = partida.testesPericia().size();

		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_HAVANA, "")).aplicado());
		assertEquals(testesAntes + 1, partida.testesPericia().size(),
				"o primeiro teste ocorre ao sair do porto de reivindicação para a zona de Havana");
		TestePericia primeiroTeste = partida.testesPericia().get(partida.testesPericia().size() - 1);
		assertEquals(Pericia.LIDERANCA, primeiroTeste.pericia());
		assertEquals("J1", primeiroTeste.jogadorId());
		assertTrue(primeiroTeste.sucesso());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-06"));
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertEquals(1, missaoJson.getNumber("testesLiderancaFeitos").orElseThrow().intValue());
		assertEquals(1, missaoJson.getArray("zonasTestadas").orElseThrow().values().size());
		assertTrue(missaoJson.getString("efeitoAtivoTexto").orElse("").contains("Havana"));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "MISSAO".equals(evento.acao())
						&& evento.detalhePublico().contains("Magia negra")
						&& evento.detalhePublico().contains("Liderança")
						&& evento.detalhePublico().contains("Havana")
						&& evento.detalhePublico().contains("SUCESSO")
						&& !evento.detalhePublico().contains("MAGIA_NEGRA")
						&& !evento.detalhePublico().contains("CARTA-MISSAO-06")),
				"evento público deve citar o nome da carta e a zona, sem código cru");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Magia negra")
						&& mensagem.texto().contains("Havana")),
				"mensagem privada deve registrar o teste de Liderança");

		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_HAVANA, "P02")).aplicado());
		assertEquals(testesAntes + 1, partida.testesPericia().size(), "atracar não executa novo teste");
		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_HAVANA, "")).aplicado());
		assertEquals(testesAntes + 1, partida.testesPericia().size(),
				"sair novamente do porto para a mesma zona não repete o teste");

		assertEquals("J2", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());
		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_NASSAU, "")).aplicado());
		assertEquals(testesAntes + 2, partida.testesPericia().size(),
				"nova zona marítima alcançada executa um teste");
		assertTrue(partida.testesPericia().stream().anyMatch(teste -> teste.pericia() == Pericia.LIDERANCA
				&& teste.contexto().contains(Partida.ZONA_NASSAU)));
		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_HAVANA, "")).aplicado());
		assertEquals(testesAntes + 2, partida.testesPericia().size(),
				"voltar para zona já testada não duplica o teste");
		ObjetoJson missaoFinal = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertEquals(2, missaoFinal.getNumber("testesLiderancaFeitos").orElseThrow().intValue());
		assertEquals(2, missaoFinal.getArray("zonasTestadas").orElseThrow().values().size());
	}

	@Test
	void carta06MagiaNegraFalhaNoTesteDeLiderancaEncerraMissaoSemTravarTurno() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				ordenarMissaoECargas("CARTA-MISSAO-06"));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		int dadosInfluencia = preparacao.capitao("J1").valor(Pericia.INFLUENCIA);
		AtomicInteger sucessosRestantes = new AtomicInteger(dadosInfluencia);
		Dado dado = Dado.comSorteio(() -> sucessosRestantes.getAndDecrement() > 0
				? FaceDado.SUCESSO_1 : FaceDado.UM);
		Partida partida = new Partida("M-MISSAO-FALHA-ZONA", List.of("J1", "J2"), preparacao, dado);
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando movimento = enviar(partida, "J1", mover(Partida.ZONA_HAVANA, ""));

		assertTrue(movimento.aplicado());
		assertEquals(testesAntes + 1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(partida.testesPericia().size() - 1);
		assertEquals(Pericia.LIDERANCA, teste.pericia());
		assertFalse(teste.sucesso());
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-06"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "a falha encerra a missão sem sucesso");
		assertEquals(PosicaoNavio.noMar(Partida.ZONA_HAVANA), partida.posicaoNavio("J1"),
				"o movimento é aplicado e a falha não trava o turno");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "o estado temporário da missão é limpo");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "MISSAO".equals(evento.acao())
						&& evento.detalhePublico().contains("Magia negra")
						&& evento.detalhePublico().contains("FALHA")),
				"evento público deve citar a carta e a falha");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Magia negra")
						&& mensagem.texto().contains("Havana")));
		assertNull(partida.decisaoPendente());
		assertTrue(enviar(partida, "J1", passar()).aplicado(), "o turno continua normalmente");
	}

	@Test
	void carta06MagiaNegraConclusaoDescartaCargaExcedenteComAviso() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		String cargaExistente = CatalogoXml.carregar().cartas(TipoCarta.CARGA).get(0).id();
		definirCargaNoEstado(partida, "J1", cargaExistente);
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P05");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-06"));

		assertTrue(concluiu.aplicado());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-06"));
		assertEquals(ouroAntes + 5, partida.ouro("J1"));
		assertEquals(2, partida.carga("J1").size(), "a capacidade do navio limita as cargas recebidas");
		assertEquals(1, concluiu.resultado().getArray("cargasRecebidas").orElseThrow().size());
		assertEquals(1, concluiu.resultado().getNumber("cargasDescartadas").orElseThrow().intValue());
		assertTrue(concluiu.resultado().getArray("avisosRecompensa").isPresent());
		String avisos = concluiu.resultado().getArray("avisosRecompensa").orElseThrow().toString();
		assertTrue(avisos.contains("Magia negra") && avisos.contains("capacidade de carga"), avisos);
		assertTrue(partida.rumorDe("J1").isPresent());
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Magia negra")
				&& evento.detalhePublico().contains("capacidade de carga")),
				"o descarte do excedente deve gerar evento público avisando");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Magia negra")
						&& mensagem.texto().contains("capacidade de carga")));
	}

	@Test
	void carta06MagiaNegraConclusaoDescartaRumorExcedenteComAviso() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		for (int i = 0; i < 2; i++) {
			Carta carta = partida.preparacao().comprarCarta(TipoCarta.RUMOR).orElseThrow();
			partida.acessoEfeitos().adicionarRumorSecreto("J1", new Rumor(carta));
		}
		posicionarNoPorto(partida, "J1", "P05");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-06"));

		assertTrue(concluiu.aplicado());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-06"));
		assertEquals(ouroAntes + 5, partida.ouro("J1"));
		assertEquals(2, partida.rumoresSecretosDe("J1").size(), "o limite de rumores é respeitado");
		assertEquals(2, partida.carga("J1").size());
		assertEquals(1, concluiu.resultado().getNumber("rumoresDescartados").orElseThrow().intValue());
		assertTrue(concluiu.resultado().getObject("rumor").isEmpty());
		String avisos = concluiu.resultado().getArray("avisosRecompensa").orElseThrow().toString();
		assertTrue(avisos.contains("Magia negra") && avisos.contains("limite de rumores"), avisos);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Magia negra")
				&& evento.detalhePublico().contains("limite de rumores")));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Magia negra")
						&& mensagem.texto().contains("limite de rumores")));
	}

	@Test
	void carta06MagiaNegraConclusaoSemRumorNoBaralhoConcluiComAviso() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		while (partida.preparacao().comprarCarta(TipoCarta.RUMOR).isPresent()) {
			// esgota o baralho de rumores para o cenário sem carta
		}
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-06");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P05");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-06"));

		assertTrue(concluiu.aplicado(), "sem carta de rumor a conclusão não é rejeitada");
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-06"));
		assertEquals(ouroAntes + 5, partida.ouro("J1"));
		assertEquals(2, partida.carga("J1").size());
		assertTrue(partida.rumorDe("J1").isEmpty());
		assertEquals(0, concluiu.resultado().getNumber("rumoresDescartados").orElseThrow().intValue());
		String avisos = concluiu.resultado().getArray("avisosRecompensa").orElseThrow().toString();
		assertTrue(avisos.contains("Magia negra") && avisos.contains("baralho de rumores")
				&& avisos.contains("não recebido"), avisos);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("baralho de rumores")
				&& evento.detalhePublico().contains("Magia negra")));
	}

	@Test
	void carta06MagiaNegraSemMissaoAtivaMovimentoNaoExecutaTeste() {
		Partida partida = partidaOficial("CARTA-MISSAO-06");
		posicionarNoPorto(partida, "J1", "P02");
		int testesAntes = partida.testesPericia().size();

		assertTrue(enviar(partida, "J1", mover(Partida.ZONA_HAVANA, "")).aplicado());

		assertEquals(testesAntes, partida.testesPericia().size(),
				"sem missão ativa o movimento não executa teste de Liderança");
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("Magia negra")));
	}

	@Test
	void carta07CartaFrancesaDeCorsoConcluiAoDerrotarEmbarcacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-07");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		derrotarEmbarcacao(partida);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-07"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa ao concluir");
	}

	@Test
	void carta07CartaFrancesaDeCorsoExpoeEfeitoAtivoEEncerraAoConcluir() {
		Partida partida = partidaOficial("CARTA-MISSAO-07");
		posicionarNoPorto(partida, "J1", "P06");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-07"));
		assertTrue(reivindicou.aplicado());
		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Carta francesa de corso"), texto);
		assertTrue(texto.contains("FRANCA"), texto);
		assertTrue(texto.contains("+3 ouros"), texto);
		assertFalse(texto.contains("CARTA_FRANCESA_DE_CORSO"), texto);
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		assertEquals("FRANCA", missaoJson.getString("nacaoCorsaria").orElse(""));
		assertEquals(3, missaoJson.getNumber("bonusAtaqueMercante").orElseThrow().intValue());

		derrotarEmbarcacao(partida);

		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-07"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao concluir");
	}

	@Test
	void carta07CartaFrancesaDeCorsoNavioFrancesIgnoraJogadorComRegistro() {
		Partida partida = partidaOficial("CARTA-MISSAO-07");
		partida.definirRecompensa("J1", Nacao.HOLANDA, 3);
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		String zona = partida.preparacao().zonaDoPorto("P06");
		partida.inserirNpc(new Npc("NPC-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando movimento = enviar(partida, "J1",
				ObjetoJson.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build());

		assertTrue(movimento.aplicado());
		assertFalse(partida.posicaoNavio("J1").emPorto());
		assertEquals(testesAntes, partida.testesPericia().size(),
				"navio francês não rastreia o jogador com a carta ativa");
		assertTrue(partida.encontrosNpc().isEmpty(), "não deve gerar encontro/combate");
		assertFalse(partida.emCombate());
		assertTrue(partida.alvosEmPrioridade("NPC-FR").isEmpty(),
				"navio francês não persegue o dono da carta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> evento.detalhePublico().contains("ignora você")
						&& evento.detalhePublico().contains("Carta francesa de corso")
						&& !evento.detalhePublico().contains("CARTA_FRANCESA_DE_CORSO")),
				"evento deve registrar que o navio francês ignora o jogador");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("ignora você")
						&& mensagem.texto().contains("Carta francesa de corso")));
	}

	@Test
	void carta07CartaFrancesaDeCorsoOutrasNacoesPerseguemJogadorComoPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-07");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		String zona = partida.preparacao().zonaDoPorto("P06");
		partida.inserirNpc(new Npc("NPC-NL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		partida.inserirNpc(new Npc("NPC-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(partida, "J1", zona);

		assertTrue(partida.alvosEmPrioridade("NPC-NL").contains("J1"),
				"outras nações tratam o dono da carta como pirata mesmo sem recompensa");
		assertTrue(partida.alvosEmPrioridade("NPC-FR").isEmpty(),
				"a nação corsária ignora o dono da carta");
		assertTrue(partida.npcsHostisNaZona("J1").stream().anyMatch(npc -> "NPC-NL".equals(npc.id())));
		assertTrue(partida.npcsHostisNaZona("J1").stream().noneMatch(npc -> "NPC-FR".equals(npc.id())));

		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(partida.testesPericia().stream().anyMatch(teste -> "NPC:NPC-NL".equals(teste.jogadorId())),
				"navio de outra nação rastreia o dono da carta como pirata");
		assertTrue(partida.encontrosNpc().stream().anyMatch(encontro -> "NPC-NL".equals(encontro.npcId())));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("NPC-FR rastreou")));
	}

	@Test
	void carta07CartaFrancesaDeCorsoNaoAlteraNpcsSemMissaoAtiva() {
		Partida comRecompensa = partidaOficial("CARTA-MISSAO-07");
		comRecompensa.definirRecompensa("J1", Nacao.INGLATERRA, 3);
		comRecompensa.rodada();
		String zona = comRecompensa.preparacao().zonaDoPorto("P06");
		comRecompensa.inserirNpc(new Npc("NPC-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(comRecompensa, "J1", zona);

		avancarParaProximoTurnoDeJ1(comRecompensa);

		assertTrue(comRecompensa.testesPericia().stream()
				.anyMatch(teste -> "NPC:NPC-FR".equals(teste.jogadorId())),
				"sem missão o navio francês rastreia normalmente");
		assertTrue(comRecompensa.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("ignora você")));

		Partida semRecompensa = partidaOficial("CARTA-MISSAO-07");
		reivindicarNoPorto(semRecompensa, "P06", "CARTA-MISSAO-07");
		derrotarEmbarcacao(semRecompensa);
		String zonaSem = semRecompensa.preparacao().zonaDoPorto("P06");
		semRecompensa.inserirNpc(new Npc("NPC-NL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zonaSem, false));
		posicionarNoMar(semRecompensa, "J1", zonaSem);
		assertTrue(semRecompensa.alvosEmPrioridade("NPC-NL").isEmpty(),
				"encerrada a carta, outra nação volta ao comportamento normal (sem alvo sem recompensa)");
	}

	@Test
	void carta07CartaFrancesaDeCorsoReceberRecompensaFrancesaFalhaELimpaEfeito() {
		Partida partida = partidaOficial("CARTA-MISSAO-07");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").orElseThrow().getBoolean("efeitoAtivo").orElse(false));

		partida.adicionarRecompensa("J1", Nacao.FRANCA, 1, "TESTE");

		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-07"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao falhar");
	}

	@Test
	void carta07CartaFrancesaDeCorsoAtaqueMercanteRecebeTresOurosFixoForaDoSaque() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-07");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z12", "HOLANDA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertTrue(detalhe.contains("bônus de missão +3 ouros"), detalhe);
		assertEquals(saque, inteiroExtraido("SAQUE com sucesso, (\\d+) ouros", detalhe),
				"o saque não inclui o bônus de missão");
		assertEquals(ouroAntes + saque + 3, partida.ouro("J1"),
				"o bônus de +3 é ouro fixo uma vez por ataque, fora do saque");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-07"),
				"o ataque mercante não conclui a carta de corso");
	}

	@Test
	void carta07CartaFrancesaDeCorsoAtaqueMercanteFrancesSemBonusEFalhaMissao() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-07");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-07");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z06", "FRANCA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		assertFalse(detalhe.contains("bônus de missão"), detalhe);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertEquals(ouroAntes + saque, partida.ouro("J1"));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-07"),
				"recompensa francesa recebida no ataque encerra a carta de corso");
	}

	@Test
	void carta08DataProibidaConcluiAtaqueMercanteESuspendeRecompensas() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-08");
		reivindicarNoPorto(partida, "P05", "CARTA-MISSAO-08");
		String zona = partida.tabuleiro().mercadorPorZona().keySet().iterator().next();
		atacarMercador(partida, zona, null);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-08"));
		assertEquals(1, partida.gloriaPublica("J1"));
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				assertEquals(0, partida.tabuleiro().recompensa("J1", nacao));
			}
		}
	}

	@Test
	void carta09MercadoresFrancesesDevemMorrerDaCincoOurosPorEventoEConcluiEmTres() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-09");
		reivindicarNoPorto(partida, "P02", "CARTA-MISSAO-09");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		int eventos = 0;
		for (String zona : List.of("Z02", "Z06", "Z10")) {
			atacarMercador(partida, zona, "FRANCA");
			eventos++;
			if (eventos < 3) {
				ObjetoJson missao = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
						.getObject("missao").orElseThrow();
				assertEquals(eventos, missao.getNumber("eventosConcluidos").orElseThrow().intValue());
				assertEquals(3, missao.getNumber("eventosNecessarios").orElseThrow().intValue());
			}
			avancarParaProximoTurnoDeJ1(partida);
		}
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-09"));
		assertTrue(partida.ouro("J1") > ouroAntes);
	}

	@Test
	void carta10ReunirPoderConcluiAoDerrotarEmbarcacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-10");
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-10");
		derrotarEmbarcacao(partida);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-10"));
	}

	@Test
	void carta11CartaEspanholaDeCorsoConcluiAoDerrotarEmbarcacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-11");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		derrotarEmbarcacao(partida);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-11"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa ao concluir");
	}

	@Test
	void carta11CartaEspanholaDeCorsoExpoeEfeitoAtivoEEncerraAoConcluir() {
		Partida partida = partidaOficial("CARTA-MISSAO-11");
		posicionarNoPorto(partida, "J1", "P10");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-11"));
		assertTrue(reivindicou.aplicado());
		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Carta espanhola de corso"), texto);
		assertTrue(texto.contains("ESPANHA"), texto);
		assertTrue(texto.contains("+3 ouros"), texto);
		assertFalse(texto.contains("CARTA_ESPANHOLA_DE_CORSO"), texto);
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		assertEquals("ESPANHA", missaoJson.getString("nacaoCorsaria").orElse(""));
		assertEquals(3, missaoJson.getNumber("bonusAtaqueMercante").orElseThrow().intValue());

		derrotarEmbarcacao(partida);

		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-11"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao concluir");
	}

	@Test
	void carta11CartaEspanholaDeCorsoNavioEspanholIgnoraJogadorComRegistro() {
		Partida partida = partidaOficial("CARTA-MISSAO-11");
		partida.definirRecompensa("J1", Nacao.HOLANDA, 3);
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		String zona = partida.preparacao().zonaDoPorto("P10");
		partida.inserirNpc(new Npc("NPC-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando movimento = enviar(partida, "J1",
				ObjetoJson.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build());

		assertTrue(movimento.aplicado());
		assertFalse(partida.posicaoNavio("J1").emPorto());
		assertEquals(testesAntes, partida.testesPericia().size(),
				"navio espanhol não rastreia o jogador com a carta ativa");
		assertTrue(partida.encontrosNpc().isEmpty(), "não deve gerar encontro/combate");
		assertFalse(partida.emCombate());
		assertTrue(partida.alvosEmPrioridade("NPC-ES").isEmpty(),
				"navio espanhol não persegue o dono da carta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> evento.detalhePublico().contains("ignora você")
						&& evento.detalhePublico().contains("Carta espanhola de corso")
						&& !evento.detalhePublico().contains("CARTA_ESPANHOLA_DE_CORSO")),
				"evento deve registrar que o navio espanhol ignora o jogador");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("ignora você")
						&& mensagem.texto().contains("Carta espanhola de corso")));
	}

	@Test
	void carta11CartaEspanholaDeCorsoOutrasNacoesPerseguemJogadorComoPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-11");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		String zona = partida.preparacao().zonaDoPorto("P10");
		partida.inserirNpc(new Npc("NPC-HOL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		partida.inserirNpc(new Npc("NPC-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(partida, "J1", zona);

		assertTrue(partida.alvosEmPrioridade("NPC-HOL").contains("J1"),
				"outras nações tratam o dono da carta como pirata mesmo sem recompensa");
		assertTrue(partida.alvosEmPrioridade("NPC-ES").isEmpty(),
				"a nação corsária ignora o dono da carta");
		assertTrue(partida.npcsHostisNaZona("J1").stream().anyMatch(npc -> "NPC-HOL".equals(npc.id())));
		assertTrue(partida.npcsHostisNaZona("J1").stream().noneMatch(npc -> "NPC-ES".equals(npc.id())));

		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(partida.testesPericia().stream().anyMatch(teste -> "NPC:NPC-HOL".equals(teste.jogadorId())),
				"navio de outra nação rastreia o dono da carta como pirata");
		assertTrue(partida.encontrosNpc().stream().anyMatch(encontro -> "NPC-HOL".equals(encontro.npcId())));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("NPC-ES rastreou")));
	}

	@Test
	void carta11CartaEspanholaDeCorsoNaoAlteraNpcsSemMissaoAtiva() {
		Partida comRecompensa = partidaOficial("CARTA-MISSAO-11");
		comRecompensa.definirRecompensa("J1", Nacao.HOLANDA, 3);
		comRecompensa.rodada();
		String zona = comRecompensa.preparacao().zonaDoPorto("P10");
		comRecompensa.inserirNpc(new Npc("NPC-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(comRecompensa, "J1", zona);

		avancarParaProximoTurnoDeJ1(comRecompensa);

		assertTrue(comRecompensa.testesPericia().stream()
				.anyMatch(teste -> "NPC:NPC-ES".equals(teste.jogadorId())),
				"sem missão o navio espanhol rastreia normalmente");
		assertTrue(comRecompensa.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("ignora você")));

		Partida semRecompensa = partidaOficial("CARTA-MISSAO-11");
		reivindicarNoPorto(semRecompensa, "P10", "CARTA-MISSAO-11");
		derrotarEmbarcacao(semRecompensa);
		String zonaSem = semRecompensa.preparacao().zonaDoPorto("P10");
		semRecompensa.inserirNpc(new Npc("NPC-HOL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zonaSem, false));
		posicionarNoMar(semRecompensa, "J1", zonaSem);
		assertTrue(semRecompensa.alvosEmPrioridade("NPC-HOL").isEmpty(),
				"encerrada a carta, outra nação volta ao comportamento normal (sem alvo sem recompensa)");
	}

	@Test
	void carta11CartaEspanholaDeCorsoReceberRecompensaEspanholaFalhaELimpaEfeito() {
		Partida partida = partidaOficial("CARTA-MISSAO-11");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").orElseThrow().getBoolean("efeitoAtivo").orElse(false));

		partida.adicionarRecompensa("J1", Nacao.ESPANHA, 1, "TESTE");

		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-11"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao falhar");
	}

	@Test
	void carta11CartaEspanholaDeCorsoAtaqueMercanteRecebeTresOurosFixoForaDoSaque() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-11");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z12", "HOLANDA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertTrue(detalhe.contains("bônus de missão +3 ouros"), detalhe);
		assertEquals(saque, inteiroExtraido("SAQUE com sucesso, (\\d+) ouros", detalhe),
				"o saque não inclui o bônus de missão");
		assertEquals(ouroAntes + saque + 3, partida.ouro("J1"),
				"o bônus de +3 é ouro fixo uma vez por ataque, fora do saque");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-11"),
				"o ataque mercante não conclui a carta de corso");
	}

	@Test
	void carta11CartaEspanholaDeCorsoAtaqueMercanteEspanholSemBonusEFalhaMissao() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-11");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-11");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z10", "ESPANHA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		assertFalse(detalhe.contains("bônus de missão"), detalhe);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertEquals(ouroAntes + saque, partida.ouro("J1"));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-11"),
				"recompensa espanhola recebida no ataque encerra a carta de corso");
	}

	@Test
	void carta12MateAEscoriaPirataPagaDezOurosAlemDoPremio() {
		Partida partida = partidaOficial("CARTA-MISSAO-12");
		reivindicarNoPorto(partida, "P10", "CARTA-MISSAO-12");
		int ouroAntes = partida.ouro("J1");
		int premio = partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.ESCUNA);
		assertEquals(ouroAntes + premio + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-12"));
	}

	@Test
	void carta13ReunirInformacaoConcedeDezOurosERumor() {
		Partida partida = partidaOficial("CARTA-MISSAO-13");
		reivindicarNoPorto(partida, "P01", "CARTA-MISSAO-13");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P02");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-13"));
		assertTrue(concluiu.aplicado());
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertTrue(partida.rumorDe("J1").isPresent());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-13"));
	}

	@Test
	void carta14SigaOCaminhoConcluiAoRastrearJogadorPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-14");
		reivindicarNoPorto(partida, "P08", "CARTA-MISSAO-14");
		posicionarNoMar(partida, "J1", "Z17");
		posicionarNoMar(partida, "J2", "Z17");
		partida.definirRecompensa("J2", Nacao.ESPANHA, 1);
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear("J2"));
		assertTrue(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(10, rastreou.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-14"));
		assertFalse(rastreou.resultado().getBoolean("navioEspanholConfronto").orElse(true),
				"sem navio naval espanhol em jogo nada mais acontece");
		assertTrue(partida.encontrosNpc().isEmpty(), "nenhum encontro NPC é agendado sem navio espanhol");
		assertTrue(rastreou.detalhe().contains("Siga o caminho"), rastreou.detalhe());
		assertTrue(rastreou.detalhe().contains("nenhum navio naval espanhol"), rastreou.detalhe());
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Siga o caminho")
				&& evento.detalhePublico().contains("nenhum navio naval espanhol")));
	}

	@Test
	void carta14SigaOCaminhoMoveNavioNavalEspanholParaZonaDoPirataEAbreConfrontoNpc() {
		Partida partida = partidaOficial("CARTA-MISSAO-14");
		reivindicarNoPorto(partida, "P08", "CARTA-MISSAO-14");
		posicionarNoMar(partida, "J1", "Z17");
		posicionarNoMar(partida, "J2", "Z17");
		partida.definirRecompensa("J2", Nacao.ESPANHA, 1);
		avancarParaProximoTurnoDeJ1(partida);
		partida.inserirNpc(new Npc("NPC-NAV-FR", "Capitão Francês", CategoriaNpc.NAVAL, Nacao.FRANCA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z04", false));
		partida.inserirNpc(new Npc("NPC-NAV-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z04", false));
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear("J2"));

		assertTrue(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(10, rastreou.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-14"));
		assertTrue(rastreou.resultado().getBoolean("navioEspanholConfronto").orElse(false));
		assertEquals("Capitão Espanhol",
				rastreou.resultado().getString("navioEspanholNome").orElse(""));
		assertTrue(rastreou.detalhe().contains("Siga o caminho"), rastreou.detalhe());
		assertTrue(rastreou.detalhe().contains("Capitão Espanhol"), rastreou.detalhe());
		assertEquals("Z17", partida.npcPorId("NPC-NAV-ES").orElseThrow().zonaId(),
				"o navio naval espanhol é movido à zona do pirata");
		assertEquals("Z04", partida.npcPorId("NPC-NAV-FR").orElseThrow().zonaId(),
				"navio naval de outra nação não é movido");
		List<Partida.EncontroNpc> encontros = partida.encontrosNpc();
		assertEquals(1, encontros.size());
		assertEquals("J2", encontros.get(0).jogadorId());
		assertEquals("NPC-NAV-ES", encontros.get(0).npcId());
		assertEquals(1, encontros.get(0).ordem());
		Combate combate = partida.combateAtual().orElseThrow();
		assertEquals("NPC-NAV-ES", combate.agressorId());
		assertEquals("J2", combate.defensorId(), "o pirata controla o próprio navio (defensor)");
		assertEquals("J1", partida.controleNpc("NPC-NAV-ES").orElseThrow().controladorId());
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Siga o caminho")
				&& evento.detalhePublico().contains("Capitão Espanhol")));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Siga o caminho")
						&& mensagem.texto().contains("Capitão Espanhol")));
		assertFalse(rastreou.resultado().getString("navioEspanholZona").orElse("").isBlank());
		assertTrue(rastreou.resultado().getString("efeitoEncerradoTexto").orElse("")
				.startsWith("Siga o caminho encerrado: confronto com o navio naval espanhol de Capitão Espanhol"),
				rastreou.resultado().getString("efeitoEncerradoTexto").orElse(""));
	}

	@Test
	void carta14SigaOCaminhoNaoConcluiNemMoveEspanholQuandoAlvoNaoEhPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-14");
		reivindicarNoPorto(partida, "P08", "CARTA-MISSAO-14");
		posicionarNoMar(partida, "J1", "Z17");
		posicionarNoMar(partida, "J2", "Z17");
		avancarParaProximoTurnoDeJ1(partida);
		partida.inserirNpc(new Npc("NPC-NAV-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z04", false));
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear("J2"));

		assertFalse(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-14"));
		assertEquals("Z04", partida.npcPorId("NPC-NAV-ES").orElseThrow().zonaId());
		assertTrue(partida.encontrosNpc().isEmpty());
	}

	@Test
	void carta14SigaOCaminhoOfereceReacaoDeGloriaAoPirataAntesDoConfrontoNpc() {
		Partida partida = partidaOficial("CARTA-MISSAO-14");
		reivindicarNoPorto(partida, "P08", "CARTA-MISSAO-14");
		posicionarNoMar(partida, "J1", "Z17");
		posicionarNoMar(partida, "J2", "Z17");
		partida.definirRecompensa("J2", Nacao.ESPANHA, 1);
		avancarParaProximoTurnoDeJ1(partida);
		partida.inserirNpc(new Npc("NPC-NAV-ES", "Capitão Espanhol", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z04", false));
		adicionarCartaGloria(partida, "J2", "CARTA-GLORIA-43");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear("J2"));

		assertTrue(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "oferta de reação do encontro NPC ao pirata");
		assertEquals("J2", decisao.jogadorId());
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_FUGA_ENCONTRO), decisao.id());
		assertTrue(decisao.opcoes().contains("CARTA-GLORIA-43"));
		assertTrue(partida.combateAtual().isEmpty(), "a decisão de reação antecede o combate");
		assertEquals("Z17", partida.npcPorId("NPC-NAV-ES").orElseThrow().zonaId());

		resolver(partida, "CARTA-GLORIA-43");

		assertTrue(partida.combateAtual().isEmpty(), "Grande escapada evita o confronto NPC");
		assertFalse(partida.preparacao().cartasGloria("J2").stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-43")));
		assertEquals("Z17", partida.npcPorId("NPC-NAV-ES").orElseThrow().zonaId(),
				"o navio espanhol permanece na zona do pirata");
	}

	@Test
	void carta15CartaInglesaDeCorsoConcluiAoDerrotarEmbarcacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-15");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		derrotarEmbarcacao(partida);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-15"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa ao concluir");
	}

	@Test
	void carta15CartaInglesaDeCorsoExpoeEfeitoAtivoEEncerraAoConcluir() {
		Partida partida = partidaOficial("CARTA-MISSAO-15");
		posicionarNoPorto(partida, "J1", "P14");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-15"));
		assertTrue(reivindicou.aplicado());
		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Carta inglesa de corso"), texto);
		assertTrue(texto.contains("INGLATERRA"), texto);
		assertTrue(texto.contains("+3 ouros"), texto);
		assertFalse(texto.contains("CARTA_INGLESA_DE_CORSO"), texto);
		ObjetoJson missaoJson = partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.orElseThrow().getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("efeitoAtivo").orElse(false));
		assertEquals("INGLATERRA", missaoJson.getString("nacaoCorsaria").orElse(""));
		assertEquals(3, missaoJson.getNumber("bonusAtaqueMercante").orElseThrow().intValue());

		derrotarEmbarcacao(partida);

		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-15"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao concluir");
	}

	@Test
	void carta15CartaInglesaDeCorsoNavioInglesIgnoraJogadorComRegistro() {
		Partida partida = partidaOficial("CARTA-MISSAO-15");
		partida.definirRecompensa("J1", Nacao.HOLANDA, 3);
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		String zona = partida.preparacao().zonaDoPorto("P14");
		partida.inserirNpc(new Npc("NPC-ING", "Capitão Inglês", CategoriaNpc.NAVAL, Nacao.INGLATERRA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando movimento = enviar(partida, "J1",
				ObjetoJson.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build());

		assertTrue(movimento.aplicado());
		assertFalse(partida.posicaoNavio("J1").emPorto());
		assertEquals(testesAntes, partida.testesPericia().size(),
				"navio inglês não rastreia o jogador com a carta ativa");
		assertTrue(partida.encontrosNpc().isEmpty(), "não deve gerar encontro/combate");
		assertFalse(partida.emCombate());
		assertTrue(partida.alvosEmPrioridade("NPC-ING").isEmpty(),
				"navio inglês não persegue o dono da carta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> evento.detalhePublico().contains("ignora você")
						&& evento.detalhePublico().contains("Carta inglesa de corso")
						&& !evento.detalhePublico().contains("CARTA_INGLESA_DE_CORSO")),
				"evento deve registrar que o navio inglês ignora o jogador");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("ignora você")
						&& mensagem.texto().contains("Carta inglesa de corso")));
	}

	@Test
	void carta15CartaInglesaDeCorsoOutrasNacoesPerseguemJogadorComoPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-15");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		String zona = partida.preparacao().zonaDoPorto("P14");
		partida.inserirNpc(new Npc("NPC-HOL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		partida.inserirNpc(new Npc("NPC-ING", "Capitão Inglês", CategoriaNpc.NAVAL, Nacao.INGLATERRA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(partida, "J1", zona);

		assertTrue(partida.alvosEmPrioridade("NPC-HOL").contains("J1"),
				"outras nações tratam o dono da carta como pirata mesmo sem recompensa");
		assertTrue(partida.alvosEmPrioridade("NPC-ING").isEmpty(),
				"a nação corsária ignora o dono da carta");
		assertTrue(partida.npcsHostisNaZona("J1").stream().anyMatch(npc -> "NPC-HOL".equals(npc.id())));
		assertTrue(partida.npcsHostisNaZona("J1").stream().noneMatch(npc -> "NPC-ING".equals(npc.id())));

		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(partida.testesPericia().stream().anyMatch(teste -> "NPC:NPC-HOL".equals(teste.jogadorId())),
				"navio de outra nação rastreia o dono da carta como pirata");
		assertTrue(partida.encontrosNpc().stream().anyMatch(encontro -> "NPC-HOL".equals(encontro.npcId())));
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("NPC-ING rastreou")));
	}

	@Test
	void carta15CartaInglesaDeCorsoNaoAlteraNpcsSemMissaoAtiva() {
		Partida comRecompensa = partidaOficial("CARTA-MISSAO-15");
		comRecompensa.definirRecompensa("J1", Nacao.HOLANDA, 3);
		comRecompensa.rodada();
		String zona = comRecompensa.preparacao().zonaDoPorto("P14");
		comRecompensa.inserirNpc(new Npc("NPC-ING", "Capitão Inglês", CategoriaNpc.NAVAL, Nacao.INGLATERRA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zona, false));
		posicionarNoMar(comRecompensa, "J1", zona);

		avancarParaProximoTurnoDeJ1(comRecompensa);

		assertTrue(comRecompensa.testesPericia().stream()
				.anyMatch(teste -> "NPC:NPC-ING".equals(teste.jogadorId())),
				"sem missão o navio inglês rastreia normalmente");
		assertTrue(comRecompensa.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("ignora você")));

		Partida semRecompensa = partidaOficial("CARTA-MISSAO-15");
		reivindicarNoPorto(semRecompensa, "P14", "CARTA-MISSAO-15");
		derrotarEmbarcacao(semRecompensa);
		String zonaSem = semRecompensa.preparacao().zonaDoPorto("P14");
		semRecompensa.inserirNpc(new Npc("NPC-HOL", "Capitão Holandês", CategoriaNpc.NAVAL, Nacao.HOLANDA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), zonaSem, false));
		posicionarNoMar(semRecompensa, "J1", zonaSem);
		assertTrue(semRecompensa.alvosEmPrioridade("NPC-HOL").isEmpty(),
				"encerrada a carta, outra nação volta ao comportamento normal (sem alvo sem recompensa)");
	}

	@Test
	void carta15CartaInglesaDeCorsoReceberRecompensaInglesaFalhaELimpaEfeito() {
		Partida partida = partidaOficial("CARTA-MISSAO-15");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").orElseThrow().getBoolean("efeitoAtivo").orElse(false));

		partida.adicionarRecompensa("J1", Nacao.INGLATERRA, 1, "TESTE");

		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-15"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "missão deixa de estar ativa");
		assertTrue(partida.visaoPrivadaPara("J1").paraJson().getObject("recursos").orElseThrow()
				.getObject("missao").isEmpty(), "efeito ativo deixa de ser exposto ao falhar");
	}

	@Test
	void carta15CartaInglesaDeCorsoAtaqueMercanteRecebeTresOurosFixoForaDoSaque() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-15");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z12", "HOLANDA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertTrue(detalhe.contains("bônus de missão +3 ouros"), detalhe);
		assertEquals(saque, inteiroExtraido("SAQUE com sucesso, (\\d+) ouros", detalhe),
				"o saque não inclui o bônus de missão");
		assertEquals(ouroAntes + saque + 3, partida.ouro("J1"),
				"o bônus de +3 é ouro fixo uma vez por ataque, fora do saque");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-15"),
				"o ataque mercante não conclui a carta de corso");
	}

	@Test
	void carta15CartaInglesaDeCorsoAtaqueMercanteInglesSemBonusEFalhaMissao() {
		Partida partida = partidaComMercadores("CARTA-MISSAO-15");
		reivindicarNoPorto(partida, "P14", "CARTA-MISSAO-15");
		int ouroAntes = partida.ouro("J1");

		atacarMercador(partida, "Z14", "INGLATERRA");

		String detalhe = ultimoDetalheAtaqueMercante(partida);
		assertFalse(detalhe.contains("bônus de missão"), detalhe);
		int saque = inteiroExtraido("saque (\\d+) ouros", detalhe);
		assertEquals(ouroAntes + saque, partida.ouro("J1"));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-15"),
				"recompensa inglesa recebida no ataque encerra a carta de corso");
	}

	@Test
	void carta16PostosComerciaisHolandesesConcluiAposQuatroPostos() {
		Partida partida = partidaOficial("CARTA-MISSAO-16");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-16");
		for (String porto : List.of("P01", "P02", "P06", "P09")) {
			avancarParaProximoTurnoDeJ1(partida);
			posicionarNoPorto(partida, "J1", porto);
			int ouroAntesPosto = partida.ouro("J1");
			Partida.ResultadoComando progresso = enviar(partida, "J1", missao("PROGRESSO", "CARTA-MISSAO-16"));
			assertTrue(progresso.aplicado());
			assertTrue(progresso.resultado().getBoolean("sucesso").orElse(false));
			assertEquals(5, progresso.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
			assertEquals(ouroAntesPosto + 5, partida.ouro("J1"));
		}
		int ouroAposPostos = partida.ouro("J1");
		assertThrows(RegraJogoException.class,
				() -> enviar(partida, "J1", missao("PROGRESSO", "CARTA-MISSAO-16")));
		assertEquals(ouroAposPostos, partida.ouro("J1"));
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P12");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-16"));
		assertTrue(concluiu.aplicado());
		assertEquals(20, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 20, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-16"));
	}

	@Test
	void carta17FraudeSujaRejeitaReivindicacaoComMenosDe12Ouros() {
		Partida partida = partidaOficial("CARTA-MISSAO-17");
		partida.preparacao().definirOuroInicial("J1", 11);
		posicionarNoPorto(partida, "J1", "P09");

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, "J1", missao(null, "CARTA-MISSAO-17")));

		assertEquals(RegraJogoException.OURO_INSUFICIENTE, erro.codigo());
		assertEquals(11, partida.ouro("J1"));
		assertEquals(Missao.Status.DISPONIVEL, status(partida, "CARTA-MISSAO-17"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void carta17FraudeSujaExige12OurosSemDebitarEMostraAdversarioERequisito() {
		Partida partida = partidaOficial("CARTA-MISSAO-17");
		partida.preparacao().definirOuroInicial("J1", 12);
		posicionarNoPorto(partida, "J1", "P09");

		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-17"));

		assertTrue(reivindicou.aplicado());
		assertEquals(12, partida.ouro("J1"), "os 12 ouros são exigidos, não debitados");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-17"));
		String efeitoAtivo = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(efeitoAtivo.contains("Fraude suja"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("12 ouros"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("tripulação 1"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("Liderança 2"), efeitoAtivo);
		assertFalse(efeitoAtivo.contains("FRAUDE_SUJA"), efeitoAtivo);
		assertEquals(1, reivindicou.resultado().getNumber("adversarioTripulacao").orElseThrow().intValue());
		assertEquals(2, reivindicou.resultado().getNumber("adversarioLideranca").orElseThrow().intValue());
		assertEquals(12, reivindicou.resultado().getNumber("requisitoOuros").orElseThrow().intValue());
	}

	@Test
	void carta17FraudeSujaConcluiDiretoContraAdversarioFixoEPaga10ERemoveRecompensaInglesa() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-17", "CAP-01", "CAP-02",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.preparacao().definirOuroInicial("J1", 12);
		definirTripulacao(partida, "J1", 1);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-17");
		assertEquals(12, partida.ouro("J1"), "a reivindicação não debita os 12 ouros");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-17"));

		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.resultado().getBoolean("sucesso").orElse(false));
		assertTrue(concluiu.resultado().getBoolean("vitoria").orElse(false));
		assertTrue(concluiu.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(1, concluiu.resultado().getNumber("adversarioTripulacao").orElseThrow().intValue());
		assertEquals(2, concluiu.resultado().getNumber("adversarioLideranca").orElseThrow().intValue());
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(22, partida.ouro("J1"), "12 ouros mantidos + 10 de recompensa");
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-17"));
		assertFalse(partida.capitaoMorto("J1"));
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Fraude suja")
				&& evento.detalhePublico().contains("vitória no combate de tripulação")),
				"evento público deve usar o nome da carta no desfecho");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Fraude suja")
				&& mensagem.texto().contains("vitória no combate de tripulação")),
				"mensagem privada deve usar o nome da carta no desfecho");
		assertFalse(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("FRAUDE_SUJA")),
				"evento não deve expor o código cru da carta");
	}

	@Test
	void carta17FraudeSujaEmpateMantemMissaoAtivaSemRecompensaRemocaoOuMorte() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-17", "CAP-02", "CAP-01",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.preparacao().definirOuroInicial("J1", 12);
		definirTripulacao(partida, "J1", 1);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-17");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-17"));

		assertTrue(concluiu.aplicado());
		assertFalse(concluiu.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(concluiu.resultado().getBoolean("empate").orElse(false));
		assertTrue(concluiu.resultado().getBoolean("missaoMantida").orElse(false));
		assertEquals("SEM_VENCEDOR", concluiu.resultado().getString("combateDesfecho").orElse(""));
		assertEquals(12, partida.ouro("J1"), "empate não concede 10 ouros");
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA),
				"empate não remove recompensa inglesa");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-17"),
				"empate mantém a missão ativa");
		assertFalse(partida.capitaoMorto("J1"), "empate não mata o capitão");
		String desfecho = concluiu.resultado().getString("desfechoCombateTexto").orElse("");
		assertTrue(desfecho.contains("Fraude suja") && desfecho.contains("empatou sem vencedor"),
				desfecho);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Fraude suja")
				&& evento.detalhePublico().contains("empatou sem vencedor")),
				"evento público deve registrar o empate com o nome da carta");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Fraude suja")
				&& mensagem.texto().contains("empatou sem vencedor")),
				"mensagem privada deve registrar o empate com o nome da carta");
	}

	@Test
	void carta17FraudeSujaDerrotaMataCapitaoEDescartaMissao() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-17", "CAP-14", "CAP-01",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.preparacao().definirOuroInicial("J1", 12);
		definirTripulacao(partida, "J1", 1);
		partida.definirRecompensa("J1", Nacao.INGLATERRA, 1);
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-17");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-17"));

		assertTrue(concluiu.aplicado());
		assertFalse(concluiu.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(concluiu.resultado().getBoolean("derrota").orElse(false));
		assertTrue(concluiu.resultado().getBoolean("capitaoMorto").orElse(false));
		assertTrue(partida.capitaoMorto("J1"), "derrota no combate de tripulação mata o capitão");
		assertEquals(0, partida.ouro("J1"), "morte descarta o ouro; derrota não paga a recompensa");
		assertFalse(partida.eventos().stream().anyMatch(evento -> evento.detalhePublico()
				.contains("Recompensa INGLATERRA reduzida")),
				"derrota não remove recompensa inglesa");
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "morte descarta a missão ativa");
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Fraude suja")
				&& evento.detalhePublico().contains("derrota no combate de tripulação")),
				"evento público deve registrar a derrota com o nome da carta");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Fraude suja")
				&& mensagem.texto().contains("derrota no combate de tripulação")),
				"mensagem privada deve registrar a derrota com o nome da carta");
	}

	@Test
	void carta18ColonosEmPerigoReivindicarIniciaCombateFixoEVitoriaConcluiCom10Ouros() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-18", "CAP-01", "CAP-02",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		int ouroAntes = partida.ouro("J1");
		posicionarNoPorto(partida, "J1", "P07");

		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-18"));

		assertTrue(reivindicou.aplicado());
		assertTrue(reivindicou.resultado().getBoolean("sucesso").orElse(false));
		assertTrue(reivindicou.resultado().getBoolean("vitoria").orElse(false));
		assertFalse(reivindicou.resultado().getBoolean("empate").orElse(true));
		assertTrue(reivindicou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(2, reivindicou.resultado().getNumber("adversarioTripulacao").orElseThrow().intValue());
		assertEquals(1, reivindicou.resultado().getNumber("adversarioLideranca").orElseThrow().intValue());
		assertEquals(10, reivindicou.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-18"));
		assertFalse(partida.capitaoMorto("J1"));
		assertEquals("P07", partida.posicaoNavio("J1").portoId(),
				"o jogador permanece em Santo Domingo");
		String desfecho = reivindicou.resultado().getString("desfechoCombateTexto").orElse("");
		assertTrue(desfecho.contains("Colonos em perigo"), desfecho);
		assertTrue(desfecho.contains("vitória no combate de tripulação"), desfecho);
		assertTrue(desfecho.contains("tripulação 2") && desfecho.contains("Liderança 1"), desfecho);
		assertFalse(desfecho.contains(EfeitoCarta.COLONOS_EM_PERIGO), desfecho);
		String efeitoAtivo = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(efeitoAtivo.contains("Colonos em perigo"), efeitoAtivo);
		assertTrue(reivindicou.resultado().getString("efeitoEncerradoTexto").orElse("")
				.contains("Santo Domingo"), "o relatório deve mostrar o benefício em Santo Domingo");
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Colonos em perigo")
				&& evento.detalhePublico().contains("vitória no combate de tripulação")),
				"evento público deve usar o nome da carta no desfecho");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Colonos em perigo")
				&& mensagem.texto().contains("vitória no combate de tripulação")),
				"mensagem privada deve usar o nome da carta no desfecho");
		assertFalse(partida.eventos().stream().anyMatch(evento -> evento.detalhePublico()
				.contains(EfeitoCarta.COLONOS_EM_PERIGO)), "evento não deve expor o código cru da carta");
		assertFalse(partida.mensagensPrivadas().stream().anyMatch(mensagem -> mensagem.texto()
				.contains(EfeitoCarta.COLONOS_EM_PERIGO)), "mensagem não deve expor o código cru da carta");
		List<String> atividades = partida.acessoVisao().acaoPortoAtual("J1").orElseThrow()
				.atividadesUtilizadas();
		assertTrue(atividades.contains(AcaoPorto.ATIVIDADE_MISSAO), atividades.toString());
		assertTrue(enviar(partida, "J1", comprar()).aplicado(),
				"demais atividades de porto seguem liberadas no mesmo turno");
		assertTrue(partida.acessoVisao().acaoPortoAtual("J1").orElseThrow().compraEmAndamento(),
				"a atividade de compra segue disponível no mesmo turno");
		assertEquals("J1", partida.jogadorAtivo(), "o turno continua com o jogador em Santo Domingo");
	}

	@Test
	void carta18ColonosEmPerigoEmpateSobreviveEConcluiCom10Ouros() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-18", "CAP-14", "CAP-01",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirTripulacao(partida, "J1", 2);
		int ouroAntes = partida.ouro("J1");
		posicionarNoPorto(partida, "J1", "P07");

		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-18"));

		assertTrue(reivindicou.aplicado());
		assertTrue(reivindicou.resultado().getBoolean("empate").orElse(false));
		assertEquals("SEM_VENCEDOR", reivindicou.resultado().getString("combateDesfecho").orElse(""));
		assertTrue(reivindicou.resultado().getBoolean("sucesso").orElse(false));
		assertTrue(reivindicou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(ouroAntes + 10, partida.ouro("J1"), "empate sobrevive e paga 10 ouros");
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-18"));
		assertFalse(partida.capitaoMorto("J1"), "empate não mata o capitão");
		assertEquals("P07", partida.posicaoNavio("J1").portoId(),
				"o jogador permanece em Santo Domingo");
		String desfecho = reivindicou.resultado().getString("desfechoCombateTexto").orElse("");
		assertTrue(desfecho.contains("Colonos em perigo") && desfecho.contains("empatou sem vencedor"),
				desfecho);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Colonos em perigo")
				&& evento.detalhePublico().contains("empatou sem vencedor")),
				"evento público deve registrar o empate com o nome da carta");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Colonos em perigo")
				&& mensagem.texto().contains("empatou sem vencedor")),
				"mensagem privada deve registrar o empate com o nome da carta");
		assertTrue(enviar(partida, "J1", comprar()).aplicado(),
				"demais atividades de porto seguem liberadas no mesmo turno");
	}

	@Test
	void carta18ColonosEmPerigoDerrotaMataCapitaoEDescartaMissao() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-18", "CAP-14", "CAP-01",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirTripulacao(partida, "J1", 1);
		posicionarNoPorto(partida, "J1", "P07");

		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-18"));

		assertTrue(reivindicou.aplicado());
		assertTrue(reivindicou.resultado().getBoolean("derrota").orElse(false));
		assertFalse(reivindicou.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(reivindicou.resultado().getBoolean("capitaoMorto").orElse(false));
		assertTrue(reivindicou.resultado().getBoolean("missaoFalhada").orElse(false));
		assertTrue(reivindicou.resultado().getNumber("ouroRecebido").isEmpty(),
				"derrota não paga a recompensa");
		assertTrue(partida.capitaoMorto("J1"), "derrota no combate de tripulação mata o capitão");
		assertTrue(partida.missaoDoJogador("J1").isEmpty(), "morte descarta a missão ativa");
		String desfecho = reivindicou.resultado().getString("desfechoCombateTexto").orElse("");
		assertTrue(desfecho.contains("Colonos em perigo")
				&& desfecho.contains("derrota no combate de tripulação"), desfecho);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Colonos em perigo")
				&& evento.detalhePublico().contains("derrota no combate de tripulação")),
				"evento público deve registrar a derrota com o nome da carta");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(mensagem.destinatarioId())
				&& mensagem.texto().contains("Colonos em perigo")
				&& mensagem.texto().contains("derrota no combate de tripulação")),
				"mensagem privada deve registrar a derrota com o nome da carta");
	}

	@Test
	void carta18ColonosEmPerigoSemMissaoAtivaNaoConcluiNada() {
		Partida partida = partidaComCapitaes("CARTA-MISSAO-18", "CAP-01", "CAP-02",
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		int ouroAntes = partida.ouro("J1");

		Tripulacao tripulacao = partida.iniciarCombateTripulacao("J1", "Grupo", 2, 1);

		assertEquals("J1", tripulacao.vencedorId());
		assertEquals(ouroAntes, partida.ouro("J1"), "sem missão ativa nada é pago");
		assertEquals(Missao.Status.DISPONIVEL, status(partida, "CARTA-MISSAO-18"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void carta19CargaPreciosaPagaSeguroEOpcoesDeConclusao() {
		Partida opcaoA = partidaOficial("CARTA-MISSAO-19");
		opcaoA.preparacao().definirOuroInicial("J1", 20);
		reivindicarNoPorto(opcaoA, "P01", "CARTA-MISSAO-19");
		assertEquals(5, opcaoA.ouro("J1"), "20 − 15 de seguro");
		avancarParaProximoTurnoDeJ1(opcaoA);
		posicionarNoPorto(opcaoA, "J1", "P14");
		Partida.ResultadoComando concluiuA = enviar(opcaoA, "J1", missao("CONCLUIR", "CARTA-MISSAO-19"));
		assertTrue(concluiuA.aplicado());
		assertEquals(35, concluiuA.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(40, opcaoA.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(opcaoA, "CARTA-MISSAO-19"));

		Partida opcaoB = partidaOficial("CARTA-MISSAO-19");
		opcaoB.preparacao().definirOuroInicial("J1", 20);
		reivindicarNoPorto(opcaoB, "P01", "CARTA-MISSAO-19");
		avancarParaProximoTurnoDeJ1(opcaoB);
		posicionarNoPorto(opcaoB, "J1", "P06");
		Partida.ResultadoComando concluiuB = enviar(opcaoB, "J1", missao("CONCLUIR", "CARTA-MISSAO-19"));
		assertTrue(concluiuB.aplicado());
		assertEquals(25, concluiuB.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(30, opcaoB.ouro("J1"));
		assertEquals(1, opcaoB.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(Missao.Status.CONCLUIDA, status(opcaoB, "CARTA-MISSAO-19"));
	}

	@Test
	void carta20LillyLivreConcluiAoVencerCombateDeTripulacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-20");
		reivindicarNoPorto(partida, "P15", "CARTA-MISSAO-20");
		int ouroAntes = partida.ouro("J1");
		Tripulacao tripulacao = partida.iniciarCombateTripulacao("J1", "ALMIRANTE", 1, 1);
		assertEquals("J1", tripulacao.vencedorId());
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-20"));
	}

	@Test
	void carta21ContratadorDeNavioMadeiraDeOutroPortoPagaBonusEOfertaDecisaoDeConclusao() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String carga = comprarCarga(partida, "P02", "MADEIRA");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(6, venda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"preço base 3 + bônus da carta 3");
		assertEquals(3, venda.resultado().getNumber("bonusMissao").orElseThrow().intValue());
		assertEquals(ouroAntes + 6, partida.ouro("J1"));
		assertFalse(venda.resultado().getBoolean("missaoConcluida").orElse(false),
				"a conclusão só ocorre após a decisão do jogador");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-21"));
		assertTrue(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(venda.resultado().getString("detalhe").orElse("").contains("Contratador de navio"),
				venda.resultado().getString("detalhe").orElse(""));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_MISSAO_CONCLUIR_VENDA), decisao.id());
		assertEquals(List.of(ContratadorDeNavio.OPCAO_CONCLUIR, ContratadorDeNavio.OPCAO_CONTINUAR),
				decisao.opcoes());
		assertTrue(decisao.descricao().contains("Contratador de navio"), decisao.descricao());
		int recompensa = partida.missaoDoJogador("J1").orElseThrow().detalhes().recompensaOuro();
		resolver(partida, ContratadorDeNavio.OPCAO_CONCLUIR);
		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-21"));
		assertEquals(ouroAntes + 6 + recompensa, partida.ouro("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Contratador de navio")));
	}

	@Test
	void carta21ContratadorDeNavioContinuarVendendoMantemMissaoAtivaEOfertaDeNovo() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		List<String> cargas = comprarCargas(partida, "P02", "MADEIRA", 2);
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando primeiraVenda = enviar(partida, "J1", vender(cargas.get(0)));
		assertTrue(primeiraVenda.aplicado());
		assertEquals(3, primeiraVenda.resultado().getNumber("bonusMissao").orElseThrow().intValue());
		assertNotNull(partida.decisaoPendente());
		resolver(partida, ContratadorDeNavio.OPCAO_CONTINUAR);
		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-21"));
		assertEquals(ouroAntes + 6, partida.ouro("J1"));
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Contratador de navio")
				&& evento.detalhePublico().contains("continua")));
		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando segundaVenda = enviar(partida, "J1", vender(cargas.get(1)));
		assertTrue(segundaVenda.aplicado());
		assertEquals(6, segundaVenda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(3, segundaVenda.resultado().getNumber("bonusMissao").orElseThrow().intValue());
		assertTrue(segundaVenda.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_MISSAO_CONCLUIR_VENDA));
		resolver(partida, ContratadorDeNavio.OPCAO_CONCLUIR);
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-21"));
	}

	@Test
	void carta21ContratadorDeNavioMadeiraCompradaEmOldProvidenceNaoRecebeBonusNaoConclui() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String carga = comprarCarga(partida, "P03", "MADEIRA");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"madeira comprada em Old Providence não recebe bônus");
		assertEquals(0, venda.resultado().getNumber("bonusMissao").map(BigDecimal::intValue).orElse(0));
		assertEquals(ouroAntes + 3, partida.ouro("J1"));
		assertFalse(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertFalse(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-21"));
	}

	@Test
	void carta21ContratadorDeNavioDemandaNaoAlteraBonusNemElegibilidade() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String carga = comprarCarga(partida, "P02", "MADEIRA");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		definirDemanda(partida, "P03", "MADEIRA");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(9, venda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"preço base em demanda 6 + bônus 3");
		assertEquals(3, venda.resultado().getNumber("bonusMissao").orElseThrow().intValue());
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_MISSAO_CONCLUIR_VENDA));

		Partida semDemanda = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String cargaSemDemanda = comprarCarga(semDemanda, "P02", "MADEIRA");
		avancarParaProximoTurnoDeJ1(semDemanda);
		reivindicarNoPorto(semDemanda, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(semDemanda);
		definirDemanda(semDemanda, "P03", null);
		Partida.ResultadoComando vendaSemDemanda = enviar(semDemanda, "J1", vender(cargaSemDemanda));
		assertTrue(vendaSemDemanda.aplicado());
		assertEquals(6, vendaSemDemanda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"preço base sem demanda 3 + bônus 3");
		assertEquals(3, vendaSemDemanda.resultado().getNumber("bonusMissao").orElseThrow().intValue());
		assertNotNull(semDemanda.decisaoPendente());
	}

	@Test
	void carta21ContratadorDeNavioOutraMercadoriaOuOutroPortoNaoRecebeBonus() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String madeira = comprarCarga(partida, "P02", "MADEIRA");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		definirDemanda(partida, "P02", null);
		posicionarNoPorto(partida, "J1", "P02");
		Partida.ResultadoComando outroPorto = enviar(partida, "J1", vender(madeira));
		assertTrue(outroPorto.aplicado());
		assertEquals(3, outroPorto.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(0, outroPorto.resultado().getNumber("bonusMissao").map(BigDecimal::intValue).orElse(0));
		assertNull(partida.decisaoPendente());

		Partida partidaRum = partidaOficial("CARTA-MISSAO-21", cargaRum());
		String rum = comprarCarga(partidaRum, "P02", "RUM");
		avancarParaProximoTurnoDeJ1(partidaRum);
		reivindicarNoPorto(partidaRum, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partidaRum);
		definirDemanda(partidaRum, "P03", null);
		Partida.ResultadoComando outraMercadoria = enviar(partidaRum, "J1", vender(rum));
		assertTrue(outraMercadoria.aplicado());
		assertEquals(3, outraMercadoria.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(0, outraMercadoria.resultado().getNumber("bonusMissao").map(BigDecimal::intValue)
				.orElse(0));
		assertNull(partidaRum.decisaoPendente());
	}

	@Test
	void carta21ContratadorDeNavioSemMissaoAtivaNaoOfereceDecisao() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		String carga = comprarCarga(partida, "P02", "MADEIRA");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P03");
		definirDemanda(partida, "P03", null);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(0, venda.resultado().getNumber("bonusMissao").map(BigDecimal::intValue).orElse(0));
		assertEquals(ouroAntes + 3, partida.ouro("J1"));
		assertNull(partida.decisaoPendente());
	}

	@Test
	void carta21ContratadorDeNavioMadeiraSemOrigemRegistradaNaoRecebeBonus() {
		Partida partida = partidaOficial("CARTA-MISSAO-21", "CARTA-CARGA-49", "CARTA-CARGA-50");
		definirCargaNoEstado(partida, "J1", "CARTA-CARGA-49");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P03", "CARTA-MISSAO-21");
		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando venda = enviar(partida, "J1", vender("CARTA-CARGA-49"));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(0, venda.resultado().getNumber("bonusMissao").map(BigDecimal::intValue).orElse(0));
		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-21"));
	}

	@Test
	void carta22TransporteDePrisioneiroConcluiTransporteCom10Ouros() {
		Partida partida = partidaOficial("CARTA-MISSAO-22");
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-22");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P01");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-22"));
		assertTrue(concluiu.aplicado());
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-22"));
	}

	@Test
	void carta22TransporteDePrisioneiroLibertaAoSairDePortRoyalEContrataEspecialista() {
		Partida partida = partidaOficial("CARTA-MISSAO-22");
		posicionarNoPorto(partida, "J1", "P09");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-22"));
		assertTrue(reivindicou.aplicado());
		String efeitoAtivo = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(efeitoAtivo.contains("Transporte de prisioneiro"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("Prisioneiro libertado"), efeitoAtivo);
		assertTrue(efeitoAtivo.contains("INGLATERRA"), efeitoAtivo);
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando mov = enviar(partida, "J1", mover("Z09", null));

		assertTrue(mov.aplicado());
		assertTrue(mov.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_MISSAO_SAIDA_PORTO), decisao.id());
		assertEquals(List.of(TransporteDePrisioneiro.OPCAO_LIBERTAR,
				TransporteDePrisioneiro.OPCAO_RECUSAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Transporte de prisioneiro"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Prisioneiro libertado"), decisao.descricao());
		assertTrue(decisao.descricao().contains("INGLATERRA"), decisao.descricao());
		assertFalse(partida.posicaoNavio("J1").emPorto());

		resolver(partida, TransporteDePrisioneiro.OPCAO_LIBERTAR);

		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-22"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertEquals(1, partida.especialistasDe("J1").size());
		Especialista especialista = partida.especialistasDe("J1").get(0);
		assertEquals(TipoEspecialista.PRISIONEIRO_LIBERTADO, especialista.tipo());
		assertEquals("Prisioneiro libertado", especialista.detalhes().nome());
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Transporte de prisioneiro")
				&& evento.detalhePublico().contains("Prisioneiro libertado")),
				"evento público com o nome da carta e do especialista");
		assertTrue(partida.mensagensPrivadas().stream().anyMatch(mensagem -> "J1".equals(
				mensagem.destinatarioId())
				&& mensagem.texto().contains("Transporte de prisioneiro")
				&& mensagem.texto().contains("Prisioneiro libertado")),
				"mensagem privada com o nome da carta e do especialista");

		posicionarNoPorto(partida, "J1", "P09");
		Partida.ResultadoComando movNovamente = enviar(partida, "J1", mover("Z09", null));
		assertTrue(movNovamente.aplicado());
		assertFalse(movNovamente.resultado().getBoolean("escolhaPendente").orElse(false),
				"missão encerrada não oferece a decisão de novo");
		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.especialistasDe("J1").size(),
				"especialista não é criado duas vezes");
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA),
				"recompensa INGLATERRA não é concedida duas vezes");
	}

	@Test
	void carta22TransporteDePrisioneiroRecusaMantemMissaoEConcluiEmNassau() {
		Partida partida = partidaOficial("CARTA-MISSAO-22");
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-22");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando mov = enviar(partida, "J1", mover("Z09", null));
		assertTrue(mov.aplicado());
		assertNotNull(partida.decisaoPendente());
		resolver(partida, TransporteDePrisioneiro.OPCAO_RECUSAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.especialistasDe("J1").isEmpty());
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-22"));
		assertFalse(partida.posicaoNavio("J1").emPorto());

		posicionarNoPorto(partida, "J1", "P01");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-22"));
		assertTrue(concluiu.aplicado());
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-22"));
		assertTrue(partida.especialistasDe("J1").isEmpty());
		assertEquals(0, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
	}

	@Test
	void carta22TransporteDePrisioneiroSemMissaoAtivaNaoOfereceDecisaoNaSaidaDoPorto() {
		Partida partida = partidaOficial("CARTA-MISSAO-22");
		posicionarNoPorto(partida, "J1", "P09");

		Partida.ResultadoComando mov = enviar(partida, "J1", mover("Z09", null));

		assertTrue(mov.aplicado());
		assertFalse(mov.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNull(partida.decisaoPendente());
	}

	@Test
	void carta22TransporteDePrisioneiroNaoOfereceDecisaoSoSaiDoPortoDeOrigem() {
		Partida partida = partidaOficial("CARTA-MISSAO-22");
		reivindicarNoPorto(partida, "P09", "CARTA-MISSAO-22");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P01");

		Partida.ResultadoComando mov = enviar(partida, "J1", mover("Z01", null));

		assertTrue(mov.aplicado());
		assertFalse(mov.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-22"));
	}

	@Test
	void carta23EscoltaRealConcluiDentroDoPrazoERecebe20Ouros() {
		Partida partida = partidaOficial("CARTA-MISSAO-23");
		reivindicarNoPorto(partida, "P11", "CARTA-MISSAO-23");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P02");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-23"));
		assertTrue(concluiu.aplicado());
		assertEquals(20, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 20, partida.ouro("J1"));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-23"));
	}

	@Test
	void carta24IntimidarEstaleiroTestaInfluenciaSaiDoPortoEBeneficiaModificacao() {
		Partida partida = partidaOficial("CARTA-MISSAO-24");
		reivindicarNoPorto(partida, "P16", "CARTA-MISSAO-24");
		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-24"));
		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.resultado().getBoolean("missaoConcluida").orElse(false));
		assertTrue(concluiu.resultado().getBoolean("foraDoPorto").orElse(false));
		assertFalse(partida.posicaoNavio("J1").emPorto());
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-24"));

		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando compra = enviar(partida, "J1", estaleiroModificacao());
		assertTrue(compra.aplicado());
		assertEquals(1, compra.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(ouroAntes - 1, partida.ouro("J1"));
	}

	@Test
	void carta25OPeritoVendeEspeciariaDeCuracaoPor9OurosEConclui() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String carga = comprarCarga(partida, "P12", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(9, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertEquals(ouroAntes + 9, partida.ouro("J1"));
		assertTrue(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-25"));
	}

	@Test
	void carta25OPeritoProjetaPrecoFixoElegiveisEOrigemNoRelatorio() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String elegivel = comprarCarga(partida, "P12", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		String outraOrigem = comprarCarga(partida, "P02", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P06");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-25"));
		assertTrue(reivindicou.aplicado());
		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("O perito"), texto);
		assertTrue(texto.contains("Curaçao"), texto);
		assertTrue(texto.contains("Basse-Terre"), texto);
		assertTrue(texto.contains("9 ouros"), texto);
		assertTrue(texto.contains("demanda local não altera"), texto);
		assertTrue(texto.contains("conclui automaticamente"), texto);
		assertTrue(reivindicou.resultado().getBoolean("substituiPrecoVenda").orElse(false));
		assertEquals(9, reivindicou.resultado().getNumber("bonusVendaPorCarta").orElseThrow().intValue());
		assertTrue(reivindicou.resultado().getString("origemVendaElegivel").orElse("").contains("Curaçao"));
		assertTrue(reivindicou.resultado().getString("localVendaElegivel").orElse("").contains("Basse-Terre"));

		ObjetoJson recursos = partida.visaoPrivadaPara("J1").paraJson()
				.getObject("recursos").orElseThrow();
		ObjetoJson missaoJson = recursos.getObject("missao").orElseThrow();
		assertTrue(missaoJson.getBoolean("substituiPrecoVenda").orElse(false));
		assertEquals(9, missaoJson.getNumber("bonusVendaPorCarta").orElseThrow().intValue());
		assertTrue(missaoJson.getArray("cargasVendaElegiveis").orElseThrow().toString().contains(elegivel));
		assertTrue(missaoJson.getArray("cargasVendaInelegiveis").orElseThrow().toString().contains(outraOrigem));
		assertTrue(missaoJson.getString("efeitoAtivoTexto").orElse("").contains("Curaçao"));
		assertEquals("Especiarias compradas fora de Curaçao não são elegíveis",
				missaoJson.getString("motivoVendaInelegivel").orElse(""));
	}

	@Test
	void carta25OPeritoVendaMistaMantemOutrasCargasAoPrecoNormalEConclui() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10",
				"CARTA-CARGA-01");
		List<String> cargas = comprarCargaEspecifica(partida, "P12", "ESPECIARIAS", "COMIDA");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partida);
		definirDemanda(partida, "P06", null);
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(cargas.toArray(String[]::new)));
		assertTrue(venda.aplicado());
		assertEquals(12, venda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"especiaria elegível a 9 ouros + comida ao preço normal de 3 ouros");
		assertEquals(ouroAntes + 12, partida.ouro("J1"));
		assertTrue(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-25"));
		List<ObjetoJson> itens = new ArrayList<>();
		for (ValorJson valor : venda.resultado().getArray("cargasVendidas").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item) {
				itens.add(item);
			}
		}
		assertEquals(2, itens.size());
		assertTrue(itens.stream().anyMatch(item -> "ESPECIARIAS".equals(item.getString("mercadoria").orElse(""))
				&& item.getNumber("preco").orElseThrow().intValue() == 9));
		assertTrue(itens.stream().anyMatch(item -> "COMIDA".equals(item.getString("mercadoria").orElse(""))
				&& item.getNumber("preco").orElseThrow().intValue() == 3));
		String detalhe = venda.resultado().getString("detalhe").orElse("");
		assertTrue(detalhe.contains("O perito"), detalhe);
		assertTrue(venda.resultado().getString("efeitoEncerradoTexto").orElse("")
				.contains("O perito encerrado"), venda.resultado().getString("efeitoEncerradoTexto").orElse(""));
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("O perito")));
	}

	@Test
	void carta25OPeritoEspeciariaDeOutraOrigemNaoRecebePrecoEspecialNemConclui() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String carga = comprarCarga(partida, "P02", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partida);
		definirDemanda(partida, "P06", null);
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertFalse(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-25"));
	}

	@Test
	void carta25OPeritoOutraMercadoriaOuOutroPortoNaoRecebePrecoEspecialNemConclui() {
		Partida partidaOutraMercadoria = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-01",
				"CARTA-CARGA-02");
		String comida = comprarCarga(partidaOutraMercadoria, "P12", "COMIDA");
		avancarParaProximoTurnoDeJ1(partidaOutraMercadoria);
		reivindicarNoPorto(partidaOutraMercadoria, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partidaOutraMercadoria);
		definirDemanda(partidaOutraMercadoria, "P06", null);
		Partida.ResultadoComando outraMercadoria = enviar(partidaOutraMercadoria, "J1", vender(comida));
		assertTrue(outraMercadoria.aplicado());
		assertEquals(3, outraMercadoria.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertFalse(outraMercadoria.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.REIVINDICADA, status(partidaOutraMercadoria, "CARTA-MISSAO-25"));

		Partida partidaOutroPorto = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String especiaria = comprarCarga(partidaOutroPorto, "P12", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partidaOutroPorto);
		reivindicarNoPorto(partidaOutroPorto, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partidaOutroPorto);
		posicionarNoPorto(partidaOutroPorto, "J1", "P02");
		definirDemanda(partidaOutroPorto, "P02", null);
		Partida.ResultadoComando outroPorto = enviar(partidaOutroPorto, "J1", vender(especiaria));
		assertTrue(outroPorto.aplicado());
		assertEquals(3, outroPorto.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertFalse(outroPorto.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.REIVINDICADA, status(partidaOutroPorto, "CARTA-MISSAO-25"));
	}

	@Test
	void carta25OPeritoDemandaLocalNaoAlteraPrecoDe9NemPontua() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String carga = comprarCarga(partida, "P12", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-25");
		avancarParaProximoTurnoDeJ1(partida);
		definirDemanda(partida, "P06", "ESPECIARIAS");
		Ficha demandaAntes = partida.tabuleiro().demandaDe("P06");
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(9, venda.resultado().getNumber("totalOuros").orElseThrow().intValue(),
				"demanda local não altera o preço fixo de 9 ouros");
		assertEquals(0, venda.resultado().getNumber("cartasEmDemanda").orElseThrow().intValue());
		assertFalse(venda.resultado().getBoolean("demandaTrocada").orElse(false));
		assertEquals(demandaAntes, partida.tabuleiro().demandaDe("P06"));
		assertTrue(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-25"));
	}

	@Test
	void carta25OPeritoSemMissaoAtivaVendaAoPrecoNormal() {
		Partida partida = partidaOficial("CARTA-MISSAO-25", "CARTA-CARGA-09", "CARTA-CARGA-10");
		String carga = comprarCarga(partida, "P12", "ESPECIARIAS");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P06");
		definirDemanda(partida, "P06", null);
		Partida.ResultadoComando venda = enviar(partida, "J1", vender(carga));
		assertTrue(venda.aplicado());
		assertEquals(3, venda.resultado().getNumber("totalOuros").orElseThrow().intValue());
		assertFalse(venda.resultado().getBoolean("missaoConcluida").orElse(false));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void carta24AcabarComORumConverteFalhaDeInfluenciaSemConsumirNovoTeste() {
		Partida partida = partida(CatalogoXml.carregar(), "CARTA-MISSAO-24",
				Dado.comSorteio(() -> FaceDado.UM));
		reivindicarNoPorto(partida, "P16", "CARTA-MISSAO-24");
		adicionarCartaGloria(partida, "J1", "CARTA-GLORIA-44");
		avancarParaProximoTurnoDeJ1(partida);
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-24"));

		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals(testesAntes + 1, partida.testesPericia().size());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_TESTE), decisao.id());
		assertEquals(List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR),
				decisao.opcoes());
		assertTrue(decisao.descricao().contains("Acabar com o rum"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Influência"), decisao.descricao());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-24"));

		resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(testesAntes + 1, partida.testesPericia().size(), "não deve criar nova rolagem/teste");
		assertTrue(partida.testesPericia().get(partida.testesPericia().size() - 1).sucesso());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-24"));
		assertFalse(partida.posicaoNavio("J1").emPorto());
		assertFalse(cartaGloriaNaMao(partida, "J1", "CARTA-GLORIA-44"), "sem RUM a carta é descartada");
	}

	@Test
	void carta24AcabarComORumComRumDescartaCargaEMantemCarta() {
		Partida partida = partida(CatalogoXml.carregar(), "CARTA-MISSAO-24",
				Dado.comSorteio(() -> FaceDado.UM));
		reivindicarNoPorto(partida, "P16", "CARTA-MISSAO-24");
		adicionarCartaGloria(partida, "J1", "CARTA-GLORIA-44");
		definirCargaNoEstado(partida, "J1", cargaRum());
		avancarParaProximoTurnoDeJ1(partida);

		enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-24"));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals(List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR,
				AcabarComORum.OPCAO_USAR_MANTER_CARTA), decisao.opcoes());
		assertTrue(decisao.descricao().contains("carga de RUM"), decisao.descricao());

		resolver(partida, AcabarComORum.OPCAO_USAR_MANTER_CARTA);

		assertNull(partida.decisaoPendente());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-24"));
		assertTrue(cartaGloriaNaMao(partida, "J1", "CARTA-GLORIA-44"), "descartar RUM mantém a carta");
		assertTrue(partida.carga("J1").isEmpty(), "carga de RUM descartada");
	}
}
