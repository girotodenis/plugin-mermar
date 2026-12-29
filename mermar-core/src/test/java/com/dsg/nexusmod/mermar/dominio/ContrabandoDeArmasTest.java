package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobre a CARTA-MISSAO-05 (Contrabando de armas) conforme o texto-fonte e a D-64. */
class ContrabandoDeArmasTest {

	private static final String MISSAO = "CARTA-MISSAO-05";
	private static final String MISSAO_NOVA = "CARTA-MISSAO-04";

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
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

	private static ObjetoJson comprar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.build();
	}

	private static ObjetoJson comprar(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(List.of(id)))
				.build();
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		if (!"J1".equals(partida.jogadorAtivo())) {
			enviar(partida, "J2", passar());
		}
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(m -> m.id().equals(missaoId)).findFirst().orElseThrow()
				.status();
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		builder.put("ouro", BigDecimal.valueOf(ouro));
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static void definirCarga(Partida partida, String jogador, String cargaId) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		builder.put("carga", ListaJson.ofStrings(List.of(cargaId)));
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static String primeiroIdOferta(Partida.ResultadoComando consulta) {
		for (ValorJson valor : consulta.resultado().getArray("oferta").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item) {
				String id = item.getString("id").orElse("");
				if (!id.isBlank()) {
					return id;
				}
			}
		}
		return "";
	}

	private static Aleatoriedade ordenar(List<String> missoesPrimeiro) {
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
				if (primeira.tipo() == TipoCarta.MISSAO) {
					for (String id : missoesPrimeiro) {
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

	private static Preparacao preparacaoOficial(String... missoesPrimeiro) {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				ordenar(List.of(missoesPrimeiro)));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	private static Partida partidaComSucesso(String... missoesPrimeiro) {
		return new Partida("M-CONTRABANDO", List.of("J1", "J2"),
				preparacaoOficial(missoesPrimeiro),
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida partidaComFalhaNaEntrega() {
		Preparacao preparacao = preparacaoOficial(MISSAO);
		int influencia = preparacao.capitao("J1").valor(Pericia.INFLUENCIA);
		AtomicInteger rolagens = new AtomicInteger();
		Dado dado = Dado.comSorteio(() -> rolagens.getAndIncrement() < influencia
				? FaceDado.SUCESSO_1 : FaceDado.UM);
		return new Partida("M-CONTRABANDO-FALHA", List.of("J1", "J2"), preparacao, dado);
	}

	private static ObjetoJson recursosMissao(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson().getObject("recursos")
				.flatMap(recursos -> recursos.getObject("missao"))
				.orElse(ObjetoJson.empty());
	}

	private static String mensagensPrivadas(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson().getArray("mensagensPrivadas")
				.map(ListaJson::toString).orElse("");
	}

	@Test
	void reivindicarOcupaTodaCapacidadeEBloqueiaCompraDeOutrasCargas() {
		Partida partida = partidaComSucesso(MISSAO);
		definirOuro(partida, "J1", 100);
		int capacidade = partida.capacidadeCarga("J1");
		assertEquals(2, capacidade, "escuna tem 2 espaços de carga");

		posicionarNoPorto(partida, "J1", "P14");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, MISSAO));
		assertTrue(reivindicou.aplicado());
		assertEquals(MISSAO, partida.missaoDoJogador("J1").orElseThrow().id());

		String texto = reivindicou.resultado().getString("efeitoAtivoTexto").orElse("");
		assertTrue(texto.contains("Contrabando de armas ativo"), texto);
		assertTrue(texto.contains("Armas da missão"), texto);
		assertTrue(texto.contains("ocupa toda a capacidade"), texto);
		assertTrue(texto.contains("2 × 5 = 10"), texto);
		assertFalse(texto.contains("CONTRABANDO_DE_ARMAS"), texto);
		assertFalse(texto.contains(MISSAO), texto);

		ObjetoJson missaoJson = recursosMissao(partida, "J1");
		assertEquals("Armas da missão", missaoJson.getString("cargaEspecialNome").orElse(""));
		assertTrue(missaoJson.getBoolean("cargaEspecialOcupaTodaCapacidade").orElse(false));
		assertEquals(capacidade,
				missaoJson.getNumber("capacidadeCargaOcupada").orElseThrow().intValue());
		assertEquals(5, missaoJson.getNumber("ouroPorEspacoCarga").orElseThrow().intValue());
		assertEquals(10, missaoJson.getNumber("ouroConclusaoMissao").orElseThrow().intValue());
		assertTrue(missaoJson.getString("calculoRecompensa").orElse("")
				.contains("2 espaço(s) × 5 Ouro = 10 Ouro"));
		assertTrue(partida.carga("J1").isEmpty(), "o porão não tem outras cargas");

		avancarParaProximoTurnoDeJ1(partida);
		RegraJogoException bloqueio = recusar(partida, "J1", comprar());
		assertEquals(RegraJogoException.COMPRA_INVALIDA, bloqueio.codigo());
		assertTrue(bloqueio.getMessage().contains("Contrabando de armas"), bloqueio.getMessage());
		assertTrue(bloqueio.getMessage().contains("porão"), bloqueio.getMessage());
		assertTrue(partida.carga("J1").isEmpty());
	}

	@Test
	void reivindicarComCargaNoPoraoERejeitado() {
		Partida partida = partidaComSucesso(MISSAO);
		definirOuro(partida, "J1", 100);
		String cargaId = partida.preparacao().catalogo().cartas(TipoCarta.CARGA).get(0).id();
		definirCarga(partida, "J1", cargaId);
		posicionarNoPorto(partida, "J1", "P14");

		RegraJogoException recusa = recusar(partida, "J1", missao(null, MISSAO));
		assertEquals(RegraJogoException.MISSAO_INVALIDA, recusa.codigo());
		assertTrue(recusa.getMessage().contains("Contrabando de armas"), recusa.getMessage());
		assertEquals(Missao.Status.DISPONIVEL, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void concluirEmTrinidadComInfluenciaPagaCincoPorEspacoERemoveArmas() {
		Preparacao preparacao = preparacaoOficial(MISSAO);
		Navio estendido = TipoModificacao.PORAO_ESTENDIDO.aplicar(preparacao.navio("J1"));
		preparacao.substituirNavio("J1", estendido);
		Partida partida = new Partida("M-CONTRABANDO-PORAO", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirOuro(partida, "J1", 100);
		assertEquals(3, partida.capacidadeCarga("J1"), "porão estendido aumenta a capacidade em 1");

		posicionarNoPorto(partida, "J1", "P14");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		assertEquals(3, recursosMissao(partida, "J1")
				.getNumber("capacidadeCargaOcupada").orElseThrow().intValue());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		int espanhaAntes = partida.tabuleiro().recompensa("J1", Nacao.ESPANHA);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", MISSAO));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertTrue(extra.getBoolean("sucesso").orElse(false));
		assertTrue(extra.getBoolean("missaoConcluida").orElse(false));
		assertEquals(15, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(3, extra.getNumber("espacosCarga").orElseThrow().intValue());
		assertEquals(5, extra.getNumber("ouroPorEspacoCarga").orElseThrow().intValue());
		assertTrue(extra.getString("calculoRecompensa").orElse("")
				.contains("3 espaço(s) × 5 Ouro = 15 Ouro"));
		assertTrue(extra.getString("destinoArmas").orElse("").contains("entregues"));
		assertEquals("PORTO", extra.getString("posicaoFinal").orElse(""));
		assertEquals("P16", extra.getString("portoFinal").orElse(""));
		assertTrue(partida.posicaoNavio("J1").emPorto(), "no sucesso permanece no porto de Trinidad");
		assertEquals(espanhaAntes, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA),
				"sucesso não concede recompensa espanhola");
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(mensagensPrivadas(partida, "J1").contains("Contrabando de armas"),
				mensagensPrivadas(partida, "J1"));

		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando consulta = enviar(partida, "J1", comprar());
		assertTrue(consulta.aplicado(), "porão liberado permite consultar oferta de compra");
		String id = primeiroIdOferta(consulta);
		assertFalse(id.isBlank());
		assertTrue(enviar(partida, "J1", comprar(id)).aplicado());
		assertEquals(1, partida.carga("J1").size());
	}

	@Test
	void falhaNaEntregaConcedeRecompensaEspanholaVoltaAoMarEDescartaArmas() {
		Partida partida = partidaComFalhaNaEntrega();
		definirOuro(partida, "J1", 100);
		posicionarNoPorto(partida, "J1", "P14");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		int espanhaAntes = partida.tabuleiro().recompensa("J1", Nacao.ESPANHA);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", MISSAO));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertEquals(0, extra.getNumber("ouroRecebido").map(BigDecimal::intValue).orElse(0));
		assertEquals(ouroAntes, partida.ouro("J1"), "falha não paga ouro por espaço de carga");
		assertEquals("ESPANHA", extra.getString("recompensaNacao").orElse(""));
		assertEquals(espanhaAntes + 1, partida.tabuleiro().recompensa("J1", Nacao.ESPANHA));
		assertEquals("MAR", extra.getString("posicaoFinal").orElse(""));
		String zonaTrinidad = partida.preparacao().zonaDoPorto("P16");
		assertEquals(zonaTrinidad, extra.getString("zonaFinal").orElse(""));
		PosicaoNavio posicao = partida.posicaoNavio("J1");
		assertFalse(posicao.emPorto(), "na falha o navio volta ao mar");
		assertEquals(zonaTrinidad, posicao.zonaId());
		assertEquals(Missao.Status.DESCARTADA, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(extra.getString("destinoArmas").orElse("").contains("descartadas"),
				extra.getString("destinoArmas").orElse(""));

		String privado = mensagensPrivadas(partida, "J1");
		assertTrue(privado.contains("Contrabando de armas"), privado);
		assertTrue(privado.contains("armas saíram do porão"), privado);
		assertFalse(privado.contains("CONTRABANDO_DE_ARMAS"), privado);

		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		assertTrue(enviar(partida, "J1", comprar()).aplicado(),
				"capacidade liberada após a falha permite nova compra");
	}

	@Test
	void escolherNovaMissaoDescartaContrabandoELiberaCapacidade() {
		Partida partida = partidaComSucesso(MISSAO, MISSAO_NOVA);
		definirOuro(partida, "J1", 100);
		posicionarNoPorto(partida, "J1", "P14");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P12");

		Partida.ResultadoComando tentativa = enviar(partida, "J1", missao(null, MISSAO_NOVA));
		assertTrue(tentativa.aplicado());
		assertTrue(tentativa.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("MISSAO_ESCOLHA_"), decisao.id());

		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", MISSAO_NOVA)
				.build()).aplicado());

		assertEquals(Missao.Status.DESCARTADA, status(partida, MISSAO));
		assertEquals(MISSAO_NOVA, partida.missaoDoJogador("J1").orElseThrow().id());
		String privado = mensagensPrivadas(partida, "J1");
		assertTrue(privado.contains("Contrabando de armas: as armas saíram do porão"), privado);
		assertTrue(privado.contains("capacidade foi liberada"), privado);

		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", comprar()).aplicado(),
				"capacidade liberada após descartar a missão permite nova compra");
	}
}
