package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobre o contrato aditivo de conclusão de missão usado pela tela Resolver Missão. */
class ResolucaoMissaoTest {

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

	private static ObjetoJson rastrear() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).build();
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

	private static Partida partida(Catalogo catalogo, String missaoPrimeira, Dado dado) {
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				ordenarMissaoECargas(missaoPrimeira));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-RESOLUCAO-MISSAO", List.of("J1", "J2"), preparacao, dado);
	}

	private static Partida partidaOficial(String missaoPrimeira) {
		return partida(CatalogoXml.carregar(), missaoPrimeira, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida partidaSequenciaFalha(Catalogo catalogo, String missaoId) {
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				ordenarMissaoECargas(missaoId));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		int influencia = preparacao.capitao("J1").valor(Pericia.INFLUENCIA);
		int rastrear = preparacao.capitao("J1").valor(Pericia.RASTREAR);
		FaceDado[] faces = new FaceDado[influencia + rastrear + influencia];
		Arrays.fill(faces, FaceDado.UM);
		Arrays.fill(faces, 0, influencia, FaceDado.SUCESSO_1);
		return new Partida("M-RESOLUCAO-FALHA", List.of("J1", "J2"), preparacao,
				Dado.comResultadosFixos(faces));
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

	private static ObjetoJson recursosMissao(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson()
				.getObject("recursos").orElseThrow()
				.getObject("missao").orElse(ObjetoJson.empty());
	}

	@Test
	void postosRegistramPagamentoUmaVezEExibemPortosNaReconexao() {
		Partida partida = partidaOficial("CARTA-MISSAO-16");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-16");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P01");
		int ouro = partida.ouro("J1");
		ObjetoJson comando = missao("PROGRESSO", "CARTA-MISSAO-16");
		long sequencia = partida.ultimaSequencia("J1") + 1;
		assertTrue(partida.aplicarComando("J1", sequencia, comando).aplicado());
		assertTrue(partida.aplicarComando("J1", sequencia, comando).duplicado());
		assertEquals(ouro + 5, partida.ouro("J1"));
		ObjetoJson missao = recursosMissao(partida, "J1");
		assertEquals(1, missao.getNumber("postosEstabelecidos").orElseThrow().intValue());
		assertEquals(List.of("P01"), missao.getArray("portosComPostos").orElseThrow().values().stream()
				.map(valor -> String.valueOf(valor.toJavaObject())).toList());
		assertTrue(recursosMissao(partida, "J2").isEmpty());
		avancarParaProximoTurnoDeJ1(partida);
		assertEquals(RegraJogoException.MISSAO_INDISPONIVEL, recusar(partida, "J1", comando).codigo());
		assertEquals(ouro + 5, partida.ouro("J1"));
	}

	@Test
	void postoFalhadoNaoPagaNemImpedeNovaTentativa() {
		AtomicBoolean sucesso = new AtomicBoolean(true);
		Partida partida = partida(CatalogoXml.carregar(), "CARTA-MISSAO-16",
				Dado.comSorteio(() -> sucesso.get() ? FaceDado.SUCESSO_1 : FaceDado.UM));
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-16");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P01");
		int ouro = partida.ouro("J1");
		sucesso.set(false);
		ObjetoJson falha = enviar(partida, "J1", missao("PROGRESSO", "CARTA-MISSAO-16")).resultado();
		assertFalse(falha.getBoolean("sucesso").orElseThrow());
		assertEquals(0, falha.getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouro, partida.ouro("J1"));
		assertEquals(0, recursosMissao(partida, "J1").getNumber("postosEstabelecidos").orElseThrow().intValue());
		avancarParaProximoTurnoDeJ1(partida);
		sucesso.set(true);
		assertTrue(enviar(partida, "J1", missao("PROGRESSO", "CARTA-MISSAO-16"))
				.resultado().getBoolean("sucesso").orElseThrow());
		assertEquals(ouro + 5, partida.ouro("J1"));
	}

	@Test
	void postosNaoPodemSerCriadosEmPortoHolandesOuConcluidosAntesDoPrazo() {
		Partida partida = partidaOficial("CARTA-MISSAO-16");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-16");
		avancarParaProximoTurnoDeJ1(partida);
		int ouro = partida.ouro("J1");
		assertEquals(RegraJogoException.MISSAO_PORTO_INVALIDO,
				recusar(partida, "J1", missao("PROGRESSO", "CARTA-MISSAO-16")).codigo());
		assertEquals(RegraJogoException.MISSAO_INDISPONIVEL,
				recusar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-16")).codigo());
		assertEquals(ouro, partida.ouro("J1"));
	}

	@Test
	void conclusaoEmPortoSemTestePublicaMissaoCartaGloriaEDesfecho() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		reivindicarNoPorto(partida, "P04", "CARTA-MISSAO-01");
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-01"));
		ObjetoJson extra = concluiu.resultado();
		assertTrue(concluiu.aplicado());
		assertTrue(extra.getBoolean("missaoConcluida").orElse(false));
		assertEquals("CARTA-MISSAO-01",
				extra.getObject("missaoCarta").orElseThrow().getString("id").orElse(""));
		assertEquals("Caçado",
				extra.getObject("missaoCarta").orElseThrow().getString("nome").orElse(""));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertFalse(extra.contains("teste"), "transporte sem perícia não rola dados");
		assertEquals(15, extra.getNumber("ouroRecebido").orElseThrow().intValue());
		assertTrue(extra.getBoolean("gloriaGanha").orElse(false));
		assertTrue(extra.getBoolean("cartaGloriaConcedida").orElse(false));
		assertTrue(recursosMissao(partida, "J1").isEmpty());
		assertTrue(partida.registrosGloria().stream()
				.anyMatch(registro -> registro.motivo() == MotivoGloria.MISSAO_CONCLUIDA
						&& registro.cartaConcedida()));
	}

	@Test
	void conclusaoSequenciaDeTestesPublicaOsDoisTestesECartaGloria() {
		Partida partida = partidaOficial("CARTA-MISSAO-04");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));
		ObjetoJson extra = concluiu.resultado();
		assertTrue(concluiu.aplicado());
		assertTrue(extra.getBoolean("missaoConcluida").orElse(false));
		assertTrue(extra.getObject("testeRastrear").isPresent());
		assertTrue(extra.getObject("testeInfluencia").isPresent());
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertTrue(extra.getBoolean("cartaGloriaConcedida").orElse(false));
		assertEquals(10, extra.getNumber("ouroRecebido").orElseThrow().intValue());
	}

	@Test
	void falhaSequenciaDeTestesDescartaACartaEReportaMissaoRemovida() {
		Partida partida = partidaSequenciaFalha(CatalogoXml.carregar(), "CARTA-MISSAO-04");
		reivindicarNoPorto(partida, "P12", "CARTA-MISSAO-04");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));
		ObjetoJson extra = concluiu.resultado();
		assertTrue(concluiu.aplicado());
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertEquals("CARTA-MISSAO-04",
				extra.getObject("missaoCarta").orElseThrow().getString("id").orElse(""));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertEquals(0, extra.getNumber("ouroRecebido").orElse(java.math.BigDecimal.ZERO).intValue());
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-04"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void rastrearNoMarNoDestinoPublicaTesteMissaoCartaEGloria() {
		Partida partida = partidaOficial("CARTA-MISSAO-02");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-02");
		posicionarNoMar(partida, "J1", "Z14");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear());
		ObjetoJson extra = rastreou.resultado();
		assertTrue(rastreou.aplicado());
		assertTrue(extra.getBoolean("missaoConcluida").orElse(false));
		assertEquals("CARTA-MISSAO-02",
				extra.getObject("missaoCarta").orElseThrow().getString("id").orElse(""));
		assertTrue(extra.getObject("teste").isPresent());
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertTrue(extra.getBoolean("cartaGloriaConcedida").orElse(false));
		assertTrue(extra.getNumber("ouroRecebido").orElseThrow().intValue() > 0);
	}

	@Test
	void falhaDeRastrearNoMarNoDestinoDescartaACartaEReportaMissaoRemovida() {
		Partida partida = partidaSequenciaFalha(CatalogoXml.carregar(), "CARTA-MISSAO-02");
		reivindicarNoPorto(partida, "P06", "CARTA-MISSAO-02");
		posicionarNoMar(partida, "J1", "Z14");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear());
		ObjetoJson extra = rastreou.resultado();
		assertTrue(rastreou.aplicado());
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertEquals("CARTA-MISSAO-02",
				extra.getObject("missaoCarta").orElseThrow().getString("id").orElse(""));
		assertTrue(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(false));
		assertFalse(extra.getBoolean("missaoMantida").orElse(true));
		assertEquals(Missao.Status.DESCARTADA, status(partida, "CARTA-MISSAO-02"));
	}

	@Test
	void missaoComMantemEmFalhaPermaneceReivindicadaNaFalha() {
		Partida partida = partidaSequenciaFalha(
				FixtureFase08.catalogoComMissaoMantidaNaFalha(), "MISSAO-05");
		reivindicarNoPorto(partida, "P01", "MISSAO-05");
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "MISSAO-05"));
		ObjetoJson extra = concluiu.resultado();
		assertTrue(concluiu.aplicado());
		assertFalse(extra.getBoolean("sucesso").orElse(true));
		assertTrue(extra.getBoolean("missaoFalhada").orElse(false));
		assertTrue(extra.getBoolean("missaoMantida").orElse(false));
		assertFalse(extra.getBoolean("missaoRemovidaDoTabuleiro").orElse(true));
		assertEquals("MISSAO-05", partida.missaoDoJogador("J1").orElseThrow().id());
		assertEquals(Missao.Status.REIVINDICADA, status(partida, "MISSAO-05"));
	}

	@Test
	void portoErradoEAtividadeRepetidaSaoRejeitados() {
		Partida portoErrado = partidaOficial("CARTA-MISSAO-01");
		reivindicarNoPorto(portoErrado, "P04", "CARTA-MISSAO-01");
		avancarParaProximoTurnoDeJ1(portoErrado);
		posicionarNoPorto(portoErrado, "J1", "P05");
		RegraJogoException local = recusar(portoErrado, "J1", missao("CONCLUIR", "CARTA-MISSAO-01"));
		assertEquals(RegraJogoException.MISSAO_PORTO_INVALIDO, local.codigo());

		Partida mesmaAcao = partidaOficial("CARTA-MISSAO-04");
		reivindicarNoPorto(mesmaAcao, "P12", "CARTA-MISSAO-04");
		RegraJogoException atividade = recusar(mesmaAcao, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, atividade.codigo());
	}
}
