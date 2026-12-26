package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MissaoTest {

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

	private static ObjetoJson rastrear(String alvo) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null) {
			builder.put("alvo", alvo);
		}
		return builder.build();
	}

	private static Aleatoriedade missoesPrimeiro(String... ids) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)
						|| primeira.tipo() != TipoCarta.MISSAO) {
					return;
				}
				List<Carta> originais = new ArrayList<>();
				for (T item : lista) {
					originais.add((Carta) item);
				}
				List<Carta> reordenadas = new ArrayList<>();
				for (String id : ids) {
					originais.stream().filter(carta -> carta.id().equals(id)).findFirst()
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
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"), missoesPrimeiro(missaoPrimeira));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-MISSAO", List.of("J1", "J2"), preparacao, dado);
	}

	private static Partida partidaOficial(String missaoPrimeira) {
		return partida(CatalogoXml.carregar(), missaoPrimeira, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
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

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		enviar(partida, "J2", passar());
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static FaceDado[] falhas(int quantidade) {
		FaceDado[] faces = new FaceDado[quantidade];
		for (int i = 0; i < quantidade; i++) {
			faces[i] = i % 2 == 0 ? FaceDado.UM : FaceDado.DOIS;
		}
		return faces;
	}

	@Test
	void tentativaFrustradaMantemMissaoDisponivelEPermiteNovaTentativaNoProximoTurno() {
		FaceDado[] faces = new FaceDado[4];
		faces[0] = FaceDado.UM;
		faces[1] = FaceDado.DOIS;
		faces[2] = FaceDado.SUCESSO_1;
		faces[3] = FaceDado.SUCESSO_1;
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(faces));
		assertEquals(2, partida.missoes().size());

		Partida.ResultadoComando falhou = enviar(partida, "J1", missao(null, "MISSAO-01"));
		assertTrue(falhou.aplicado());
		assertFalse(falhou.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(falhou.resultado().getBoolean("missaoMantidaDisponivel").orElse(false));
		assertEquals(Missao.Status.DISPONIVEL,
				partida.missoes().stream().filter(m -> m.id().equals("MISSAO-01")).findFirst().orElseThrow()
						.status());
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertEquals(2, partida.missoes().size(), "tentativa frustrada não revela nova missão");
		assertEquals(2, partida.acoesRestantes());
		assertEquals(1, partida.testesPericia().size());

		RegraJogoException semOutraAcaoPorto = recusar(partida, "J1", missao(null, "MISSAO-01"));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, semOutraAcaoPorto.codigo());
		assertEquals(1, partida.testesPericia().size(), "recusa não repete a rolagem");

		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando sucesso = enviar(partida, "J1", missao(null, "MISSAO-01"));
		assertTrue(sucesso.aplicado());
		assertTrue(sucesso.resultado().getBoolean("sucesso").orElse(false));
		assertEquals("MISSAO-01", partida.missaoDoJogador("J1").orElseThrow().id());
		assertEquals(3, partida.missoes().size(), "nova missão é revelada ao reivindicar");
		assertTrue(partida.missoes().stream()
				.anyMatch(m -> m.id().equals("MISSAO-03") && m.status() == Missao.Status.DISPONIVEL));
		ObjetoJson publica = partida.visaoPublicaPara("J2").paraJson();
		assertTrue(publica.getArray("missoes").orElseThrow().toString().contains("MISSAO-01"));
		assertTrue(publica.getArray("missoes").orElseThrow().toString().contains("J1"));
		assertEquals("MISSAO-01", partida.visaoPrivadaPara("J1").paraJson().getObject("recursos")
				.flatMap(recursos -> recursos.getObject("missao"))
				.flatMap(missao -> missao.getString("id")).orElse(""));
	}

	@Test
	void conclusaoConcedeGloriaCartaEBeneficioConfirmado() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", missao("REIVINDICAR", "MISSAO-01")).aplicado());
		int cartasAntes = partida.preparacao().cartasGloria("J1").size();
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "MISSAO-01"));
		assertTrue(concluiu.aplicado());
		assertTrue(concluiu.resultado().getBoolean("gloriaGanha").orElse(false));
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(20, partida.ouro("J1"), "10 iniciais + 10 da missão");
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(cartasAntes + 1, partida.preparacao().cartasGloria("J1").size());
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.registrosGloriaDe("J1").stream()
				.anyMatch(registro -> registro.motivo() == MotivoGloria.MISSAO_CONCLUIDA));

		RegraJogoException naoReivindicada = recusar(partida, "J1", missao("CONCLUIR", "MISSAO-03"));
		assertEquals(RegraJogoException.MISSAO_NAO_REIVINDICADA, naoReivindicada.codigo());
	}

	@Test
	void limiteDeUmaMissaoExigeEscolhaAoReivindicarNova() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", missao(null, "MISSAO-01")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);

		Partida.ResultadoComando segunda = enviar(partida, "J1", missao(null, "MISSAO-03"));
		assertTrue(segunda.aplicado());
		assertTrue(segunda.resultado().getBoolean("escolhaPendente").orElse(false));
		assertTrue(partida.decisaoPendente() != null);
		assertEquals("J1", partida.decisaoPendente().jogadorId());
		assertEquals(List.of("MISSAO-01", "MISSAO-03"), partida.decisaoPendente().opcoes());
		assertFalse(partida.visaoPublicaPara("J2").paraJson().toString().contains("Limite de uma missão"));

		Partida.ResultadoComando escolheu = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", "MISSAO-03")
				.build());
		assertTrue(escolheu.aplicado());
		assertTrue(partida.decisaoPendente() == null);
		assertEquals("MISSAO-03", partida.missaoDoJogador("J1").orElseThrow().id());
		assertEquals(Missao.Status.DESCARTADA,
				partida.missoes().stream().filter(m -> m.id().equals("MISSAO-01")).findFirst().orElseThrow()
						.status());
		assertTrue(partida.missoes().stream().anyMatch(m -> m.id().equals("MISSAO-04") && m.placeholder()),
				"nova missão placeholder é revelada, mas identificada");
	}

	@Test
	void missaoPlaceholderFicaMarcadaEBloqueadaEmJogo() {
		Partida partida = FixtureFase08.partida();
		assertTrue(enviar(partida, "J1", missao(null, "MISSAO-01")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", missao(null, "MISSAO-03")).aplicado());
		assertTrue(enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", "MISSAO-03")
				.build()).aplicado());
		avancarParaProximoTurnoDeJ1(partida);

		RegraJogoException bloqueada = recusar(partida, "J1", missao(null, "MISSAO-04"));
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, bloqueada.codigo());
		assertTrue(bloqueada.getMessage().contains("MISSAO-04"));
		assertTrue(bloqueada.getMessage().contains("placeholder"));

		Partida semConteudo = FixtureFase07.partida();
		RegraJogoException catalogoPlaceholder = recusar(semConteudo, "J1",
				missao(null, semConteudo.missoes().get(0).id()));
		assertEquals(RegraJogoException.EFEITO_PLACEHOLDER, catalogoPlaceholder.codigo());
	}

	@Test
	void requisitosEPortoDaMissaoSaoValidados() {
		Partida partida = FixtureFase08.partida(Dado.comResultadosFixos(falhas(4)));
		RegraJogoException inexistente = recusar(partida, "J1", missao(null, "MISSAO-999"));
		assertEquals(RegraJogoException.MISSAO_INVALIDA, inexistente.codigo());
		enviar(partida, "J1", passar());
		RegraJogoException porto = recusar(partida, "J2", missao(null, "MISSAO-01"));
		assertEquals(RegraJogoException.MISSAO_PORTO_INVALIDO, porto.codigo());
	}

	@Test
	void missaoOficialDeTransporteReivindicaEConcluiNoDestinoComOuroGloriaECarta() {
		Partida partida = partidaOficial("CARTA-MISSAO-01");
		posicionarNoPorto(partida, "J1", "P04");
		int ouroAntes = partida.ouro("J1");
		int cartasAntes = partida.preparacao().cartasGloria("J1").size();

		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, "CARTA-MISSAO-01"));
		assertTrue(reivindicou.aplicado());
		Missao ativa = partida.missaoDoJogador("J1").orElseThrow();
		assertEquals("CARTA-MISSAO-01", ativa.id());
		assertFalse(ativa.placeholder());
		assertTrue(ativa.efeitoProvisorioAplicavel());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-01"));
		assertTrue(concluiu.aplicado());
		assertEquals(15, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 15, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(cartasAntes + 1, partida.preparacao().cartasGloria("J1").size());
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertEquals(Missao.Status.CONCLUIDA, partida.missoes().stream()
				.filter(m -> m.id().equals("CARTA-MISSAO-01")).findFirst().orElseThrow().status());
	}

	@Test
	void missaoOficialDeRastrearNoMarConcluiComOuroPorSucesso() {
		Partida partida = partidaOficial("CARTA-MISSAO-02");
		posicionarNoPorto(partida, "J1", "P06");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-02")).aplicado());
		posicionarNoMar(partida, "J1", "Z14");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear(null));
		assertTrue(rastreou.aplicado());
		int sucessos = rastreou.resultado().getNumber("sucessos").orElseThrow().intValue();
		assertTrue(sucessos > 0);
		assertTrue(rastreou.resultado().getBoolean("missaoConcluida").orElse(false));
		assertEquals("CARTA-MISSAO-02", rastreou.resultado().getString("missao").orElse(""));
		assertEquals(5 * sucessos, rastreou.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 5 * sucessos, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
	}

	@Test
	void missaoOficialDeRastrearNoMarDescartaNaFalha() {
		Catalogo catalogo = CatalogoXml.carregar();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				missoesPrimeiro("CARTA-MISSAO-02"));
		int dadosInfluencia = preparacao.capitao("J1").valor(Pericia.INFLUENCIA);
		int dadosRastrear = preparacao.capitao("J1").valor(Pericia.RASTREAR);
		FaceDado[] faces = new FaceDado[dadosInfluencia + dadosRastrear];
		Arrays.fill(faces, 0, dadosInfluencia, FaceDado.SUCESSO_1);
		Arrays.fill(faces, dadosInfluencia, faces.length, FaceDado.UM);
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-MISSAO-FALHA", List.of("J1", "J2"), preparacao,
				Dado.comResultadosFixos(faces));
		posicionarNoPorto(partida, "J1", "P06");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-02")).aplicado());
		posicionarNoMar(partida, "J1", "Z14");
		int ouroAntes = partida.ouro("J1");

		Partida.ResultadoComando rastreou = enviar(partida, "J1", rastrear(null));
		assertTrue(rastreou.aplicado());
		assertTrue(rastreou.resultado().getBoolean("missaoFalhada").orElse(false));
		assertEquals("CARTA-MISSAO-02", rastreou.resultado().getString("missao").orElse(""));
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(0, partida.gloriaPublica("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertEquals(Missao.Status.DESCARTADA, partida.missoes().stream()
				.filter(m -> m.id().equals("CARTA-MISSAO-02")).findFirst().orElseThrow().status());
	}

	@Test
	void missoesOficiais14E19FicamProntasParaJogar() {
		Catalogo catalogo = CatalogoXml.carregar();
		for (String id : List.of("CARTA-MISSAO-14", "CARTA-MISSAO-19")) {
			Carta carta = catalogo.cartas(TipoCarta.MISSAO).stream()
					.filter(item -> item.id().equals(id)).findFirst().orElseThrow();
			Missao missao = new Missao(carta);
			assertTrue(missao.efeitoProvisorioAplicavel(), id + ": " + missao.motivoPlaceholder());
		}
	}

	@Test
	void missaoOficialDeSequenciaExigeNovoUsoDePorto() {
		Partida partida = partidaOficial("CARTA-MISSAO-04");
		posicionarNoPorto(partida, "J1", "P12");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-04")).aplicado());
		RegraJogoException erro = recusar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-04"));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, erro.codigo());
	}

	@Test
	void missaoOficialDeDerrotarPirataConcluiAoDerrotarPirata() {
		Partida partida = partidaOficial("CARTA-MISSAO-12");
		posicionarNoPorto(partida, "J1", "P10");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-12")).aplicado());
		int ouroAntes = partida.ouro("J1");
		int premio = partida.concederPremioDerrotaNpcPirata("J1", TipoNavio.ESCUNA);
		assertEquals(ouroAntes + 10 + premio, partida.ouro("J1"));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertEquals(Missao.Status.CONCLUIDA, partida.missoes().stream()
				.filter(m -> m.id().equals("CARTA-MISSAO-12")).findFirst().orElseThrow().status());
	}

	@Test
	void missaoOficialDeAcaoPortoPagaPorEspacoDeCarga() {
		Partida partida = partidaOficial("CARTA-MISSAO-05");
		posicionarNoPorto(partida, "J1", "P14");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-05")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P16");
		int ouroAntes = partida.ouro("J1");
		int capacidade = partida.preparacao().navio("J1").carga();
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-05"));
		assertTrue(concluiu.aplicado());
		assertEquals(5 * capacidade, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 5 * capacidade, partida.ouro("J1"));
	}

	@Test
	void missaoOficialDeReunirInformacaoConcedeOuroERumor() {
		Partida partida = partidaOficial("CARTA-MISSAO-13");
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-13")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P02");
		int ouroAntes = partida.ouro("J1");
		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", "CARTA-MISSAO-13"));
		assertTrue(concluiu.aplicado());
		assertEquals(10, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(ouroAntes + 10, partida.ouro("J1"));
		assertTrue(partida.rumorDe("J1").isPresent());
		assertNotNull(concluiu.resultado().getObject("rumor").orElse(null));
	}

	@Test
	void missaoOficialDeAtaqueMercanteConcluiNoAtaqueBemSucedido() {
		Catalogo catalogo = FixtureFase09.catalogoOficialComMercadoresConhecidos();
		Partida partida = partida(catalogo, "CARTA-MISSAO-08", Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		posicionarNoPorto(partida, "J1", "P05");
		assertTrue(enviar(partida, "J1", missao(null, "CARTA-MISSAO-08")).aplicado());
		String zona = partida.tabuleiro().mercadorPorZona().keySet().iterator().next();
		posicionarNoMar(partida, "J1", zona);
		int ouroAntes = partida.ouro("J1");

		assertTrue(enviar(partida, "J1", rastrear("MERCADOR-" + zona)).aplicado());
		while (partida.decisaoPendente() != null) {
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			String opcao;
			if (decisao.id().startsWith("MERCANTE_NACIONALIDADE_")) {
				opcao = decisao.opcoes().get(0);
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

		assertEquals(ouroAntes + 11, partida.ouro("J1"), "saque 6 + 5 ouros da missão");
		assertEquals(1, partida.gloriaPublica("J1"));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				assertEquals(0, partida.tabuleiro().recompensa("J1", nacao),
						"Data proibida suspende a recompensa da ação");
			}
		}
	}
}
