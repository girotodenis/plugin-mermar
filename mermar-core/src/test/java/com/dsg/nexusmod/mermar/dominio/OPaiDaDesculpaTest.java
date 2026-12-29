package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobre a CARTA-MISSAO-04 (O pai da desculpa) conforme a decisão D-63. */
class OPaiDaDesculpaTest {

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

	private static void reivindicarNoPorto(Partida partida, String porto, String missaoId) {
		posicionarNoPorto(partida, "J1", porto);
		assertTrue(enviar(partida, "J1", missao(null, missaoId)).aplicado());
		assertEquals(missaoId, partida.missaoDoJogador("J1").orElseThrow().id());
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(m -> m.id().equals(missaoId)).findFirst().orElseThrow()
				.status();
	}

	private static Aleatoriedade ordenarMissaoECargas(String missaoPrimeira) {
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

	private static Preparacao preparacaoOficial(Catalogo catalogo, String missaoPrimeira) {
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				ordenarMissaoECargas(missaoPrimeira));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	private static Partida partidaOficial(String missaoPrimeira,
			java.util.function.IntPredicate sucessoPorIndice) {
		Preparacao preparacao = preparacaoOficial(CatalogoXml.carregar(), missaoPrimeira);
		AtomicInteger indice = new AtomicInteger();
		Dado dado = Dado.comSorteio(() -> sucessoPorIndice.test(indice.getAndIncrement())
				? FaceDado.SUCESSO_1 : FaceDado.UM);
		return new Partida("M-OPAI-DA-DESCULPA", List.of("J1", "J2"), preparacao, dado);
	}

	private static Partida partidaRastrearOkInfluenciaFalha(String missaoPrimeira) {
		Preparacao preparacao = preparacaoOficial(CatalogoXml.carregar(), missaoPrimeira);
		int dadosRastrear = preparacao.capitao("J1").valor(Pericia.RASTREAR);
		AtomicInteger indice = new AtomicInteger();
		Dado dado = Dado.comSorteio(() -> indice.getAndIncrement() < dadosRastrear
				? FaceDado.SUCESSO_1 : FaceDado.UM);
		return new Partida("M-OPAI-DA-DESCULPA", List.of("J1", "J2"), preparacao, dado);
	}

	private static Partida partidaSequenciaFalha(Catalogo catalogo, String missaoId) {
		Preparacao preparacao = preparacaoOficial(catalogo, missaoId);
		int influencia = preparacao.capitao("J1").valor(Pericia.INFLUENCIA);
		int rastrear = preparacao.capitao("J1").valor(Pericia.RASTREAR);
		FaceDado[] faces = new FaceDado[influencia + rastrear + influencia];
		Arrays.fill(faces, FaceDado.UM);
		Arrays.fill(faces, 0, influencia, FaceDado.SUCESSO_1);
		return new Partida("M-OPAI-SEQUENCIA-OUTRA", List.of("J1", "J2"), preparacao,
				Dado.comResultadosFixos(faces));
	}

	@Test
	void sucessoNosDoisTestesConcluiPagaDezOurosEPermaneceNoPorto() {
		Partida partida = partidaOficial("CARTA-MISSAO-04", indice -> true);
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertTrue(extra.getBoolean("sucesso").orElse(false));
		assertTrue(extra.getBoolean("missaoConcluida").orElse(false));
		assertEquals(10, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertTrue(extra.getObject("testeRastrear").isPresent());
		assertTrue(extra.getObject("testeInfluencia").isPresent());
		assertFalse(extra.getBoolean("sequenciaInterrompida").orElse(false));
		assertEquals("PORTO", extra.getString("posicaoFinal").orElse(""));
		assertEquals("P12", extra.getString("portoFinal").orElse(""));
		assertTrue(extra.getString("efeitoEncerradoTexto").orElse("")
				.contains("O pai da desculpa encerrado: +10 ouros recebidos"));
		assertEquals(testesAntes + 2, partida.testesPericia().size());
		assertEquals(Missao.Status.CONCLUIDA, status(partida, "CARTA-MISSAO-04"));
		assertTrue(partida.posicaoNavio("J1").emPorto());
		assertEquals("P12", partida.posicaoNavio("J1").portoId());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "MISSAO".equals(evento.acao())
						&& evento.detalhePublico().contains("O pai da desculpa")
						&& evento.detalhePublico().contains("concluída")),
				"evento público deve citar o nome da carta");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("O_PAI_DA_DESCULPA")));
	}

	@Test
	void falhaNoRastrearNaoExecutaInfluenciaEFracassaNoPorto() {
		Partida partida = partidaOficial("CARTA-MISSAO-04", indice -> false);
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);
		int ouroAntes = partida.ouro("J1");
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertTrue(extra.getObject("testeRastrear").isPresent());
		assertFalse(extra.contains("testeInfluencia"), "Influência não deve ser rolada após falha em Rastrear");
		assertTrue(extra.getBoolean("sequenciaInterrompida").orElse(false));
		assertEquals("RASTREAR", extra.getString("testeSequenciaFalho").orElse(""));
		assertEquals("INFLUENCIA", extra.getString("testeSequenciaNaoRealizado").orElse(""));
		assertEquals("PORTO", extra.getString("posicaoFinal").orElse(""));
		assertEquals("P12", extra.getString("portoFinal").orElse(""));
		assertEquals(0, extra.getNumber("ouroRecebido").orElse(java.math.BigDecimal.ZERO).intValue());
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(testesAntes + 1, partida.testesPericia().size(),
				"somente o teste de Rastrear deve ser executado");
		assertTrue(partida.testesPericia().stream()
				.noneMatch(teste -> teste.contexto().contains("MISSAO:CARTA-MISSAO-04:INFLUENCIA")));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-04"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.posicaoNavio("J1").emPorto());
		assertEquals("P12", partida.posicaoNavio("J1").portoId());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "MISSAO".equals(evento.acao())
						&& evento.detalhePublico().contains("O pai da desculpa")
						&& evento.detalhePublico().contains("sequência interrompida na falha do teste de Rastrear")),
				"evento público deve citar o nome da carta e a parada na falha");
		assertTrue(partida.eventos().stream()
				.noneMatch(evento -> evento.detalhePublico().contains("O_PAI_DA_DESCULPA")
						|| evento.detalhePublico().contains("CARTA-MISSAO-04")),
				() -> "eventos com código cru: " + partida.eventos());
	}

	@Test
	void falhaNoInfluenciaDepoisDeRastrearOkFracassaEPermaneceNoPorto() {
		Partida partida = partidaRastrearOkInfluenciaFalha("CARTA-MISSAO-04");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertTrue(extra.getObject("testeRastrear").orElseThrow().getBoolean("sucesso").orElse(false));
		assertFalse(extra.getObject("testeInfluencia").orElseThrow().getBoolean("sucesso").orElse(true));
		assertFalse(extra.getBoolean("sequenciaInterrompida").orElse(false));
		assertEquals("INFLUENCIA", extra.getString("testeSequenciaFalho").orElse(""));
		assertFalse(extra.contains("testeSequenciaNaoRealizado"));
		assertEquals("P12", extra.getString("portoFinal").orElse(""));
		assertEquals(testesAntes + 2, partida.testesPericia().size());
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-04"));
		assertTrue(partida.posicaoNavio("J1").emPorto());
		assertEquals("P12", partida.posicaoNavio("J1").portoId());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> mensagem.texto().contains("O pai da desculpa")
						&& mensagem.texto().contains("fracassou")));
	}

	@Test
	void tentativaForaDaJanelaERejeitadaSemAlterarEstado() {
		Partida partida = partidaOficial("CARTA-MISSAO-04", indice -> true);
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		int ouroAntes = partida.ouro("J1");
		int testesAntes = partida.testesPericia().size();

		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA,
				recusar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04")).codigo(),
				"a atividade MISSAO já foi usada na reivindicação do mesmo turno");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-04"));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(testesAntes, partida.testesPericia().size());

		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P01");
		assertEquals(RegraJogoException.MISSAO_PORTO_INVALIDO,
				recusar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04")).codigo(),
				"a sequência só é aceita no porto de Curaçao (P12)");
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "CARTA-MISSAO-04"));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(testesAntes, partida.testesPericia().size());
	}

	@Test
	void outraMissaoComSequenciaNaoInterrompeNaFalha() {
		Partida partida = partidaSequenciaFalha(FixtureFase08.catalogoComMissaoMantidaNaFalha(),
				"MISSAO-05");
		reivindicarNoPorto(partida, "P01", "MISSAO-05");
		avancarParaProximoTurnoDeJ1(partida);
		int testesAntes = partida.testesPericia().size();

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "MISSAO-05"));

		assertTrue(concluiu.aplicado());
		ObjetoJson extra = concluiu.resultado();
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoMantida").orElse(false));
		assertTrue(extra.getObject("testeRastrear").isPresent());
		assertTrue(extra.getObject("testeInfluencia").isPresent(),
				"missões sem o hook continuam executando os dois testes");
		assertFalse(extra.getBoolean("sequenciaInterrompida").orElse(false));
		assertEquals(testesAntes + 2, partida.testesPericia().size());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "MISSAO-05"));
	}
}
