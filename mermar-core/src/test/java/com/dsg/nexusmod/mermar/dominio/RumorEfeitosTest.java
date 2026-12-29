package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobertura de resolução das 25 cartas de rumor do catálogo oficial. */
class RumorEfeitosTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static final class DadoControlado implements Dado.Sorteio {
		private FaceDado face = FaceDado.SUCESSO_1;
		private boolean umSucesso;

		@Override
		public FaceDado sortear() {
			if (umSucesso) {
				umSucesso = false;
				face = FaceDado.UM;
				return FaceDado.SUCESSO_1;
			}
			return face;
		}
	}

	private static final class AleatoriedadeOrdenada implements Aleatoriedade {
		private final List<String> rumores;
		private final List<String> missoes;
		private final List<String> cargas;
		private final List<String> capitaes;

		private AleatoriedadeOrdenada(List<String> rumores, List<String> missoes,
				List<String> cargas, List<String> capitaes) {
			this.rumores = rumores == null ? List.of() : List.copyOf(rumores);
			this.missoes = missoes == null ? List.of() : List.copyOf(missoes);
			this.cargas = cargas == null ? List.of() : List.copyOf(cargas);
			this.capitaes = capitaes == null ? List.of("CAP-05", "CAP-01") : List.copyOf(capitaes);
		}

		@Override
		public <T> void embaralhar(List<T> lista) {
			if (lista.isEmpty()) {
				return;
			}
			Object primeiro = lista.get(0);
			if (primeiro instanceof Carta carta) {
				List<String> ordem = switch (carta.tipo()) {
					case RUMOR -> rumores;
					case MISSAO -> missoes;
					case CARGA -> cargas;
					default -> List.of();
				};
				reordenar(lista, ordem);
			} else if (primeiro instanceof Capitao) {
				reordenar(lista, capitaes);
			}
		}

		private static <T> void reordenar(List<T> lista, List<String> ids) {
			if (ids.isEmpty()) {
				return;
			}
			List<T> originais = new ArrayList<>(lista);
			List<T> reordenadas = new ArrayList<>();
			for (String id : ids) {
				for (T item : originais) {
					if (item instanceof Carta carta && carta.id().equals(id)
							&& !reordenadas.contains(item)) {
						reordenadas.add(item);
						break;
					}
					if (item instanceof Capitao capitao && capitao.id().equals(id)
							&& !reordenadas.contains(item)) {
						reordenadas.add(item);
						break;
					}
				}
			}
			for (T item : originais) {
				if (!reordenadas.contains(item)) {
					reordenadas.add(item);
				}
			}
			lista.clear();
			lista.addAll(reordenadas);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partida(List<String> rumores, List<String> missoes, List<String> cargas,
			List<String> capitaes, TipoNavio navioJ1, Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new AleatoriedadeOrdenada(rumores, missoes, cargas, capitaes));
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		if (navioJ1 != TipoNavio.CARAVELA) {
			preparacao.substituirNavio(J1,
					NaviosIniciais.criarDoTipo("NAVIO-" + J1, navioJ1, CATALOGO));
		}
		return new Partida("M-RUMOR-EFEITOS", List.of(J1, J2), preparacao, dado);
	}

	private static Partida partida(String rumorPrimeiro, TipoNavio navioJ1, Dado dado) {
		return partida(List.of(rumorPrimeiro), List.of(), List.of(),
				List.of("CAP-05", "CAP-01"), navioJ1, dado);
	}

	private static Partida partida(String rumorPrimeiro) {
		return partida(rumorPrimeiro, TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson investigarNoMar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("investigarRumor", true)
				.build();
	}

	private static ObjetoJson investigarNoPorto() {
		return atividade(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void posicionarNoMar(Partida partida, String jogador, String zona) {
		partida.registrarMovimento(jogador, zona, "");
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, J1, passar());
		if (!J1.equals(partida.jogadorAtivo())) {
			enviar(partida, J2, passar());
		}
		assertEquals(J1, partida.jogadorAtivo());
	}

	private static void obterRumor(Partida partida, String porto) {
		posicionarNoPorto(partida, J1, porto);
		Partida.ResultadoComando obteve = enviar(partida, J1, atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(obteve.aplicado(), "obter rumor aplicado");
		assertTrue(obteve.resultado().getBoolean("sucesso").orElse(false), "teste de rumor deveria passar");
	}

	private static void resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void adicionarEstado(Partida partida, String jogador, ObjetoJson extras) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		for (String chave : extras.keys()) {
			builder.put(chave, extras.get(chave));
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	private static void definirOuro(Partida partida, int ouro) {
		adicionarEstado(partida, J1,
				ObjetoJson.builder().put("ouro", BigDecimal.valueOf(ouro)).build());
	}

	private static void adicionarCartaGloria(Partida partida, String jogador, String cartaId) {
		Carta carta = CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(candidata -> candidata.id().equals(cartaId)).findFirst().orElseThrow();
		partida.preparacao().adicionarCartaGloria(jogador, carta);
	}

	private static void definirCarga(Partida partida, List<String> ids) {
		adicionarEstado(partida, J1,
				ObjetoJson.builder().put("carga", ListaJson.ofStrings(ids)).build());
	}

	private static void definirDanos(Partida partida, LocalImpacto local, int pontos) {
		ObjetoJson danosAtuais = partida.estadoPrivado(J1) == null ? null
				: partida.estadoPrivado(J1).getObject("danos").orElse(null);
		ObjetoJson.Builder danos = ObjetoJson.builder();
		if (danosAtuais != null) {
			for (String chave : danosAtuais.keys()) {
				danos.put(chave, danosAtuais.get(chave));
			}
		}
		danos.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.valueOf(pontos));
		adicionarEstado(partida, J1,
				ObjetoJson.builder().put("danos", danos.build()).build());
	}

	private static void definirTripulacao(Partida partida, int valor) {
		adicionarEstado(partida, J1,
				ObjetoJson.builder().put("tripulacaoAtual", BigDecimal.valueOf(valor)).build());
	}

	private static Npc npcNaval(String id, Nacao nacao, String zona) {
		return new Npc(id, "Capitão " + id, CategoriaNpc.NAVAL, nacao, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 2), zona, false);
	}

	private static ObjetoJson comandoMover(String zona) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build();
	}

	private static ObjetoJson comandoEstaleiro(String servico, ObjetoJson... extras) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", servico);
		for (ObjetoJson extra : extras) {
			for (String chave : extra.keys()) {
				builder.put(chave, extra.get(chave));
			}
		}
		return builder.build();
	}

	private static ObjetoJson vender(List<String> cargas) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(cargas))
				.build();
	}

	private static ObjetoJson comprar(List<String> cargas) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(cargas))
				.build();
	}

	@Test
	void catalogoTemTodosOsEfeitosDeRumorImplementados() {
		List<Carta> rumores = CATALOGO.cartas(TipoCarta.RUMOR);
		assertEquals(25, rumores.size());
		for (Carta rumor : rumores) {
			assertTrue(rumor.detalhes().possuiEfeitoConfirmado(), "efeito confirmado: " + rumor.id());
			assertTrue(Partida.efeitoRumorImplementado(rumor.detalhes().efeito().codigo()),
					"efeito implementado: " + rumor.id() + " (" + rumor.detalhes().efeito().codigo() + ")");
		}
		assertFalse(Partida.efeitoRumorImplementado("EFEITO_INEXISTENTE"));
	}

	@Test
	void carta01OCovardeAbreEscolhaEAplicaOpcao1E2() {
		Partida p = partida("CARTA-RUMOR-01");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z03");
		int ouroAntes = p.ouro(J1);
		Partida.ResultadoComando r = enviar(p, J1, investigarNoMar());
		assertTrue(r.aplicado());
		assertTrue(r.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals(List.of("5-ouros+4-cargas", "10-ouros-adicionais+2-recompensas-inglesas"),
				p.decisaoPendente().opcoes());
		resolverDecisao(p, "5-ouros+4-cargas");
		assertEquals(ouroAntes + 5, p.ouro(J1));
		assertEquals(4, p.carga(J1).size());

		Partida p2 = partida("CARTA-RUMOR-01");
		obterRumor(p2, "P01");
		avancarParaProximoTurnoDeJ1(p2);
		posicionarNoMar(p2, J1, "Z03");
		int ouroAntes2 = p2.ouro(J1);
		enviar(p2, J1, investigarNoMar());
		resolverDecisao(p2, "10-ouros-adicionais+2-recompensas-inglesas");
		assertEquals(ouroAntes2 + 10, p2.ouro(J1));
		assertEquals(2, p2.tabuleiro().recompensa(J1, Nacao.INGLATERRA));
	}

	@Test
	void carta02IlhaDoTesouroAplicaCombateDeTripulacaoEPerdeMataCovarde() {
		Partida vitoria = partida("CARTA-RUMOR-02", TipoNavio.FRAGATA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(vitoria, "P01");
		avancarParaProximoTurnoDeJ1(vitoria);
		posicionarNoMar(vitoria, J1, "Z09");
		int ouroAntes = vitoria.ouro(J1);
		Partida.ResultadoComando r = enviar(vitoria, J1, investigarNoMar());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.ILHA_DO_TESOURO, r.resultado().getString("efeitoCodigo").orElse(""));
		assertEquals(ouroAntes + 20, vitoria.ouro(J1));
		assertFalse(vitoria.capitaoMorto(J1));
		assertTrue(vitoria.rumorDe(J1).isEmpty());

		Partida derrota = partida(List.of("CARTA-RUMOR-02"), List.of(), List.of(),
				List.of("CAP-14", "CAP-01"), TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(derrota, "P01");
		avancarParaProximoTurnoDeJ1(derrota);
		posicionarNoMar(derrota, J1, "Z09");
		Partida.ResultadoComando r2 = enviar(derrota, J1, investigarNoMar());
		assertTrue(derrota.capitaoMorto(J1), "perder o combate de tripulação mata o capitão");
		assertTrue(r2.resultado().getString("efeitoDetalhe").orElse("").contains("morreu"));
	}

	@Test
	void carta03MuitasBruxasEscolheOuroOuCartaVisivelComServicosGratuitos() {
		Partida ouro = partida("CARTA-RUMOR-03");
		obterRumor(ouro, "P01");
		avancarParaProximoTurnoDeJ1(ouro);
		posicionarNoMar(ouro, J1, "Z07");
		int ouroAntes = ouro.ouro(J1);
		Partida.ResultadoComando rOuro = enviar(ouro, J1, investigarNoMar());
		assertTrue(rOuro.resultado().getBoolean("escolhaPendente").orElse(false));
		resolverDecisao(ouro, "10-ouros");
		assertEquals(ouroAntes + 10, ouro.ouro(J1));
		assertTrue(ouro.rumoresVisiveisDe(J1).isEmpty());

		Partida bruxas = partida("CARTA-RUMOR-03");
		obterRumor(bruxas, "P01");
		avancarParaProximoTurnoDeJ1(bruxas);
		posicionarNoMar(bruxas, J1, "Z07");
		enviar(bruxas, J1, investigarNoMar());
		resolverDecisao(bruxas, "carta-visivel+rumor+recrutamento-condicional");
		assertEquals(1, bruxas.rumoresVisiveisDe(J1).size());
		assertEquals(EfeitoCarta.MUITAS_BRUXAS, bruxas.rumoresVisiveisDe(J1).get(0).efeitoCodigo());
		assertTrue(bruxas.rumorDe(J1).isPresent(), "opção 2 obtém um rumor");

		definirTripulacao(bruxas, 0);
		posicionarNoPorto(bruxas, J1, "P01");
		int testesAntes = bruxas.testesPericia().size();
		Partida.ResultadoComando recruta = enviar(bruxas, J1,
				atividade(AcaoPorto.ATIVIDADE_RECRUTAR));
		assertTrue(recruta.aplicado());
		assertTrue(recruta.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(0, recruta.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(testesAntes, bruxas.testesPericia().size(), "Muitas bruxas dispensa teste");
		assertEquals(1, bruxas.tripulacaoAtual(J1));

		Partida.ResultadoComando especialista = enviar(bruxas, J1,
				ObjetoJson.builder()
						.put("acao", Partida.ACAO_PORTO)
						.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
						.put("carta", "CARTA-GLORIA-55")
						.build());
		assertTrue(especialista.aplicado());
		assertTrue(especialista.resultado().getBoolean("contratado").orElse(false));
		assertEquals(0, especialista.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(testesAntes, bruxas.testesPericia().size());
		assertEquals(1, bruxas.especialistasDe(J1).size());

		Partida.ResultadoComando rumor = enviar(bruxas, J1,
				atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(rumor.aplicado());
		assertEquals(0, rumor.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(testesAntes, bruxas.testesPericia().size());
	}

	@Test
	void carta04ONavioDeEscravosLutaSobreviveEReivindicaNavioOuRecebe15Ouros() {
		Partida semRecompensa = partida("CARTA-RUMOR-04", TipoNavio.FRAGATA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(semRecompensa, "P01");
		avancarParaProximoTurnoDeJ1(semRecompensa);
		posicionarNoMar(semRecompensa, J1, "Z16");
		int ouroAntes = semRecompensa.ouro(J1);
		enviar(semRecompensa, J1, investigarNoMar());
		assertEquals(ouroAntes + 15, semRecompensa.ouro(J1));
		assertEquals(TipoNavio.FRAGATA, semRecompensa.preparacao().navio(J1).tipo());

		Partida comRecompensa = partida("CARTA-RUMOR-04", TipoNavio.FRAGATA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		comRecompensa.definirRecompensa(J1, Nacao.ESPANHA, 1);
		obterRumor(comRecompensa, "P01");
		avancarParaProximoTurnoDeJ1(comRecompensa);
		posicionarNoMar(comRecompensa, J1, "Z16");
		enviar(comRecompensa, J1, investigarNoMar());
		assertTrue(comRecompensa.decisaoPendente() != null);
		assertEquals(List.of(Partida.OPCAO_REIVINDICAR_NAVIO, "15-ouros"),
				comRecompensa.decisaoPendente().opcoes());
		resolverDecisao(comRecompensa, Partida.OPCAO_REIVINDICAR_NAVIO);
		assertEquals(TipoNavio.GALEAO, comRecompensa.preparacao().navio(J1).tipo());
		assertTrue(comRecompensa.tripulacaoAtual(J1) > 0);
	}

	@Test
	void carta05PostoComercialHolandesAplicaOuroCargasERecompensa() {
		Partida p = partida("CARTA-RUMOR-05");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z13");
		int ouroAntes = p.ouro(J1);
		enviar(p, J1, investigarNoMar());
		assertEquals(ouroAntes + 10, p.ouro(J1));
		assertEquals(5, p.carga(J1).size());
		assertEquals(1, p.tabuleiro().recompensa(J1, Nacao.HOLANDA));
	}

	@Test
	void carta06LasTresTorresAbreEscolhaEAplicaOpcao() {
		Partida p = partida("CARTA-RUMOR-06");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z16");
		int ouroAntes = p.ouro(J1);
		enviar(p, J1, investigarNoMar());
		resolverDecisao(p, "15-ouros+recompensa-espanhola");
		assertEquals(ouroAntes + 15, p.ouro(J1));
		assertEquals(1, p.tabuleiro().recompensa(J1, Nacao.ESPANHA));
	}

	@Test
	void carta07CavernasCosteirasDepositaERecuperaOuroNaZonaMaritima() {
		Partida p = partida("CARTA-RUMOR-07");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z10");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoMar());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.CAVERNAS_COSTEIRAS, p.rumoresVisiveisDe(J1).get(0).efeitoCodigo());
		int ouroAntes = p.ouro(J1);

		Partida.ResultadoComando deposito = enviar(p, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ENTERRAR_OURO)
				.put("operacao", Partida.OPCAO_CAVERNAS_DEPOSITAR)
				.put("quantidade", BigDecimal.valueOf(5))
				.build());
		assertTrue(deposito.aplicado());
		assertEquals(ouroAntes - 5, p.ouro(J1));
		assertEquals(5, deposito.resultado().getNumber("ouroCavernas").orElseThrow().intValue());
		assertEquals(5, p.ouroEnterrado(J1));

		Partida.ResultadoComando recuperacao = enviar(p, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_ENTERRAR_OURO)
				.put("operacao", Partida.OPCAO_CAVERNAS_RECUPERAR)
				.put("quantidade", BigDecimal.valueOf(2))
				.build());
		assertTrue(recuperacao.aplicado());
		assertEquals(ouroAntes - 3, p.ouro(J1));
		assertEquals(3, recuperacao.resultado().getNumber("ouroCavernas").orElseThrow().intValue());
		assertEquals(3, p.ouroEnterrado(J1));
	}

	@Test
	void carta08PerdidoNoMarAplicaOuroERemoveRecompensasHolandesas() {
		Partida p = partida("CARTA-RUMOR-08");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z12");
		p.definirRecompensa(J1, Nacao.HOLANDA, 3);
		int ouroAntes = p.ouro(J1);
		enviar(p, J1, investigarNoMar());
		assertEquals(ouroAntes + 10, p.ouro(J1));
		assertEquals(0, p.tabuleiro().recompensa(J1, Nacao.HOLANDA));
	}

	@Test
	void carta09NobresEspanhoisDaRecompensaEAcartaVisivelEvitaCombateEspanhol() {
		Partida p = partida("CARTA-RUMOR-09");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z02");
		int ouroAntes = p.ouro(J1);
		enviar(p, J1, investigarNoMar());
		assertEquals(ouroAntes + 15, p.ouro(J1));
		assertEquals(1, p.tabuleiro().recompensa(J1, Nacao.ESPANHA));
		assertEquals(1, p.rumoresVisiveisDe(J1).size());

		p.inserirNpc(npcNaval("N-ESPANHOL", Nacao.ESPANHA, "Z02"));
		p.registrarMovimento(J1, "Z02", "P02");
		Partida.ResultadoComando move = enviar(p, J1, comandoMover("Z02"));
		assertTrue(move.aplicado());
		assertTrue(p.rumoresVisiveisDe(J1).isEmpty(), "carta descartada para evitar o combate");
		assertTrue(p.encontrosNpc().isEmpty(), "combate naval espanhol evitado");
		assertTrue(p.combateAtual().isEmpty());
	}

	@Test
	void cartas10E14CoresFalsasPagamCustoExigemDoisSucessosEDescartamComRecompensa() {
		for (String id : List.of("CARTA-RUMOR-10", "CARTA-RUMOR-14")) {
			Partida p = partida(id);
			obterRumor(p, "P01");
			avancarParaProximoTurnoDeJ1(p);
			posicionarNoPorto(p, J1, "P09");
			int ouroAntes = p.ouro(J1);
			Partida.ResultadoComando investigou = enviar(p, J1, investigarNoPorto());
			assertTrue(investigou.resultado().getBoolean("sucesso").orElse(false));
			assertEquals(ouroAntes - 2, p.ouro(J1), "Cores falsas custa 2 ouros");
			assertEquals(1, p.rumoresVisiveisDe(J1).size());
			assertEquals(id, p.rumoresVisiveisDe(J1).get(0).id());

			p.definirRecompensa(J1, Nacao.ESPANHA, 1);
			p.inserirNpc(npcNaval("N-ESPANHOL-" + id, Nacao.ESPANHA, "Z09"));
			p.registrarMovimento(J1, "Z09", "P09");
			enviar(p, J1, comandoMover("Z09"));
			assertTrue(p.rumoresVisiveisDe(J1).isEmpty(), "carta descartada ao ser encontrado");
			assertEquals(2, p.tabuleiro().recompensa(J1, Nacao.ESPANHA),
					"gera recompensa da nação naval");
			assertFalse(p.encontrosNpc().isEmpty());
		}
	}

	@Test
	void carta10CoresFalsasExigeDoisSucessosDeRastrearDoNavioNaval() {
		DadoControlado dado = new DadoControlado();
		Partida p = partida("CARTA-RUMOR-10", TipoNavio.CARAVELA, Dado.comSorteio(dado));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P09");
		enviar(p, J1, investigarNoPorto());
		p.definirRecompensa(J1, Nacao.ESPANHA, 1);
		p.inserirNpc(npcNaval("N-ESPANHOL", Nacao.ESPANHA, "Z09"));
		p.registrarMovimento(J1, "Z09", "P09");
		dado.umSucesso = true;
		enviar(p, J1, comandoMover("Z09"));
		assertTrue(p.rumoresVisiveisDe(J1).size() == 1,
				"com apenas um sucesso o navio naval não encontra o jogador");
		assertTrue(p.encontrosNpc().isEmpty());
		assertEquals(1, p.tabuleiro().recompensa(J1, Nacao.ESPANHA));
	}

	@Test
	void carta11CasamentoAplicaBonusNaVendaDoTurnoEmNassau() {
		Partida p = partida("CARTA-RUMOR-11");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P01");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		definirCarga(p, List.of("CARTA-CARGA-01"));
		Partida.ResultadoComando venda = enviar(p, J1, vender(List.of("CARTA-CARGA-01")));
		assertTrue(venda.aplicado());
		assertEquals(2, venda.resultado().getNumber("bonusRumor").orElseThrow().intValue());
	}

	@Test
	void carta12NaviosBaratosEReparosAplicaPrecosEmHavana() {
		Partida p = partida("CARTA-RUMOR-12");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P02");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		definirOuro(p, 100);
		definirDanos(p, LocalImpacto.CASCO, 2);
		definirDanos(p, LocalImpacto.CANHOES, 1);
		Partida.ResultadoComando reparo = enviar(p, J1, comandoEstaleiro(AcaoPorto.SERVICO_REPARAR));
		assertTrue(reparo.aplicado());
		assertEquals(2, reparo.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(0, p.dano(J1, LocalImpacto.CASCO));
		assertEquals(0, p.dano(J1, LocalImpacto.CANHOES));
		assertEquals(98, p.ouro(J1));

		Partida.ResultadoComando navio = enviar(p, J1, comandoEstaleiro(AcaoPorto.SERVICO_COMPRAR_NAVIO,
				ObjetoJson.builder().put("navio", "FRAGATA").build()));
		assertTrue(navio.aplicado());
		assertEquals(25, navio.resultado().getNumber("valorCompra").orElseThrow().intValue());
		assertEquals(TipoNavio.FRAGATA, p.preparacao().navio(J1).tipo());

		int ouroAntesMod = p.ouro(J1);
		Partida.ResultadoComando mod = enviar(p, J1,
				comandoEstaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertTrue(mod.aplicado());
		assertEquals(1, mod.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(ouroAntesMod - 1, p.ouro(J1));
	}

	@Test
	void carta13AlanMacCallVendeArmaPorUmOuroEReparaCanhaoAposBatalha() {
		Partida p = partida("CARTA-RUMOR-13");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P01");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(1, p.rumoresVisiveisDe(J1).size());
		definirOuro(p, 10);
		Partida.ResultadoComando arma = enviar(p, J1, comandoEstaleiro(AcaoPorto.SERVICO_ARMA_ESPECIAL,
				ObjetoJson.builder().put("operacao", "COMPRAR")
						.put("arma", "CARTA-ARMA_ESPECIAL-01").build()));
		assertTrue(arma.aplicado());
		assertEquals(1, arma.resultado().getNumber("custo").orElseThrow().intValue());
		assertTrue(p.armasEspeciais(J1).contains("CARTA-ARMA_ESPECIAL-01"));

		definirDanos(p, LocalImpacto.CANHOES, 2);
		Tripulacao combate = p.iniciarCombateTripulacao(J1, "ADVERSARIO", 1, 0);
		assertEquals(J1, combate.vencedorId());
		assertEquals(1, p.dano(J1, LocalImpacto.CANHOES),
				"Alan MacCall repara 1 canhão após a batalha");
	}

	@Test
	void carta15AbandonadoMantidoVisivelDeixaObterRumorGratuitoEmHavana() {
		Partida p = partida("CARTA-RUMOR-15");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z02");
		enviar(p, J1, investigarNoMar());
		assertEquals(EfeitoCarta.ABANDONADO, p.rumoresVisiveisDe(J1).get(0).efeitoCodigo());
		posicionarNoPorto(p, J1, "P02");
		int ouroAntes = p.ouro(J1);
		int testesAntes = p.testesPericia().size();
		Partida.ResultadoComando obteve = enviar(p, J1,
				atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(obteve.aplicado());
		assertEquals(0, obteve.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(ouroAntes, p.ouro(J1));
		assertEquals(testesAntes, p.testesPericia().size());
		assertTrue(p.rumorDe(J1).isPresent());
	}

	@Test
	void carta16VisitaAoMarquesDispensaTesteParaObterRumorEmPortoFrances() {
		Partida p = partida("CARTA-RUMOR-16");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P06");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.VISITA_AO_MARQUES, p.rumoresVisiveisDe(J1).get(0).efeitoCodigo());
		int ouroAntes = p.ouro(J1);
		int testesAntes = p.testesPericia().size();
		Partida.ResultadoComando obteve = enviar(p, J1,
				atividade(AcaoPorto.ATIVIDADE_RUMOR));
		assertTrue(obteve.aplicado());
		assertEquals(2, obteve.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(ouroAntes - 2, p.ouro(J1));
		assertEquals(testesAntes, p.testesPericia().size());
	}

	@Test
	void carta17GrandeSuprimentoCobraUmOuroPorCartaNoTurno() {
		Partida p = partida("CARTA-RUMOR-17");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P13");
		enviar(p, J1, investigarNoPorto());
		Partida.ResultadoComando consulta = enviar(p, J1, atividade(AcaoPorto.ATIVIDADE_COMPRAR));
		String idCarga = "";
		for (ValorJson valor : consulta.resultado().getArray("oferta").orElse(ListaJson.empty()).values()) {
			if (valor instanceof ObjetoJson item) {
				idCarga = item.getString("id").orElse("");
				break;
			}
		}
		assertFalse(idCarga.isBlank());
		int ouroAntes = p.ouro(J1);
		enviar(p, J1, comprar(List.of(idCarga)));
		assertEquals(ouroAntes - 1, p.ouro(J1));
	}

	@Test
	void carta18MilharesDeProdutosOfereceCincoCargasForaDeDemanda() {
		Partida p = partida(List.of("CARTA-RUMOR-18"), List.of(), List.of("CARTA-CARGA-09"),
				List.of("CAP-05", "CAP-01"), TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P05");
		enviar(p, J1, investigarNoPorto());
		Partida.ResultadoComando consulta = enviar(p, J1, atividade(AcaoPorto.ATIVIDADE_COMPRAR));
		assertTrue(consulta.aplicado());
		assertEquals(5, consulta.resultado().getNumber("tamanhoOferta").orElseThrow().intValue());
		assertEquals(EfeitoCarta.MILHARES_DE_PRODUTOS,
				consulta.resultado().getString("efeitoRumor").orElse(""));
		assertTrue(consulta.resultado().getArray("oferta").orElse(ListaJson.empty()).toString()
				.contains("CARTA-CARGA-09"), "oferta ignora a demanda do porto");
	}

	@Test
	void carta19UmEmpregadorDesesperadoTestaInfluenciaAposConcluirMissao() {
		Partida p = partida(List.of("CARTA-RUMOR-19"), List.of("CARTA-MISSAO-01"), List.of(),
				List.of("CAP-05", "CAP-01"), TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P04");
		Partida.ResultadoComando reivindicou = enviar(p, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", "CARTA-MISSAO-01")
				.build());
		assertTrue(reivindicou.aplicado());
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P16");
		int ouroAntes = p.ouro(J1);
		int testesAntes = p.testesPericia().size();
		Partida.ResultadoComando concluiu = enviar(p, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-01")
				.build());
		assertTrue(concluiu.aplicado());
		assertEquals(ouroAntes + 15 + 5, p.ouro(J1), "recompensa da missão + 5 do rumor");
		assertEquals(testesAntes + 1, p.testesPericia().size());
		assertTrue(p.rumorDe(J1).isEmpty(), "rumor revelado e descartado");
	}

	@Test
	void carta20TesouroIndianoAplicaCombateERecompensaDe15Ouros() {
		Partida p = partida("CARTA-RUMOR-20", TipoNavio.FRAGATA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z10");
		int ouroAntes = p.ouro(J1);
		Partida.ResultadoComando r = enviar(p, J1, investigarNoMar());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.TESOURO_INDIANO, r.resultado().getString("efeitoCodigo").orElse(""));
		assertEquals(ouroAntes + 15, p.ouro(J1));
		assertFalse(p.capitaoMorto(J1));
	}

	@Test
	void carta21ADamaDeBrancoReivindicaFragataAvariadaETransfereTripulacao() {
		Partida p = partida("CARTA-RUMOR-21");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoMar(p, J1, "Z14");
		int tripulacaoAntes = p.tripulacaoAtual(J1);
		Partida.ResultadoComando r = enviar(p, J1, investigarNoMar());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(EfeitoCarta.A_DAMA_DE_BRANCO, r.resultado().getString("efeitoCodigo").orElse(""));
		assertEquals(TipoNavio.FRAGATA, p.preparacao().navio(J1).tipo());
		assertEquals(2, p.dano(J1, LocalImpacto.CASCO));
		assertEquals(3, p.dano(J1, LocalImpacto.MASTROS));
		assertEquals(3, p.dano(J1, LocalImpacto.CANHOES));
		assertEquals(3, p.dano(J1, LocalImpacto.CARGA));
		assertEquals(Math.min(tripulacaoAntes, 3), p.tripulacaoAtual(J1));
	}

	@Test
	void carta22OEstoquePirataDa15OurosEColocaAlertaPirataNaZona() {
		Partida p = partida("CARTA-RUMOR-22");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P07");
		int ouroAntes = p.ouro(J1);
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("sucesso").orElse(false));
		assertEquals(ouroAntes + 15, p.ouro(J1));
		Npc alerta = p.npcPorId(Partida.NPC_ALERTA_PIRATA).orElseThrow();
		assertEquals("Z07", alerta.zonaId());
		assertEquals(CategoriaNpc.PIRATA, alerta.categoria());

		p.definirRecompensa(J1, Nacao.INGLATERRA, 1);
		p.registrarMovimento(J1, "Z07", "P07");
		enviar(p, J1, comandoMover("Z07"));
		assertTrue(p.encontrosNpc().stream()
				.anyMatch(encontro -> Partida.NPC_ALERTA_PIRATA.equals(encontro.npcId())),
				"Alerta Pirata rastreia o jogador mesmo sendo pirata");
	}

	@Test
	void carta23FilhaTagarelaCompraTresRumoresEEscolheUm() {
		Partida p = partida(List.of("CARTA-RUMOR-23", "CARTA-RUMOR-01", "CARTA-RUMOR-02"),
				List.of(), List.of(), List.of("CAP-05", "CAP-01"), TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P06");
		Partida.ResultadoComando r = enviar(p, J1, investigarNoPorto());
		assertTrue(r.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals(3, p.decisaoPendente().opcoes().size());
		assertEquals(List.of("CARTA-RUMOR-01", "CARTA-RUMOR-02", "CARTA-RUMOR-03"),
				p.decisaoPendente().opcoes());
		resolverDecisao(p, "CARTA-RUMOR-02");
		assertEquals("CARTA-RUMOR-02", p.rumorDe(J1).orElseThrow().id());
		assertEquals(3, p.preparacao().rumoresNoDescarte(), "R23 e os dois rumores não escolhidos");
	}

	@Test
	void carta23FilhaTagarelaObrigaManterNavioFantasma() {
		Partida p = partida(List.of("CARTA-RUMOR-23", "CARTA-RUMOR-25", "CARTA-RUMOR-01"),
				List.of(), List.of(), List.of("CAP-05", "CAP-01"), TipoNavio.CARAVELA,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P06");
		enviar(p, J1, investigarNoPorto());
		assertEquals(List.of("CARTA-RUMOR-25"), p.decisaoPendente().opcoes(),
				"Navio fantasma, quando aparece, precisa ser mantido obrigatoriamente");
		resolverDecisao(p, "CARTA-RUMOR-25");
		assertTrue(p.rumorDe(J1).isEmpty());
		assertEquals(1, p.rumoresVisiveisDe(J1).size());
		assertEquals("CARTA-RUMOR-25", p.rumoresVisiveisDe(J1).get(0).id());
	}

	@Test
	void carta24DonaldoDozeBolsosDaUmOuroPorSucessoNaVenda() {
		Partida p = partida("CARTA-RUMOR-24");
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		enviar(p, J1, investigarNoPorto());
		assertEquals(1, p.rumoresVisiveisDe(J1).size());
		assertTrue(p.especialistasDe(J1).stream()
				.anyMatch(especialista -> especialista.tipo() == TipoEspecialista.DONALDO_DOZE_BOLSOS),
				"Donaldo Doze Bolsos deve passar a valer como especialista");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		definirCarga(p, List.of("CARTA-CARGA-01"));
		int ouroAntes = p.ouro(J1);
		Partida.ResultadoComando venda = enviar(p, J1, vender(List.of("CARTA-CARGA-01")));
		assertTrue(venda.aplicado());
		int bonus = venda.resultado().getNumber("bonusDonaldo").orElseThrow().intValue();
		assertTrue(bonus >= 1, "1 ouro por sucesso de Influência");
		assertEquals(ouroAntes + 3 + bonus, p.ouro(J1), "preço base 3 + bônus de Donaldo");
		assertTrue(p.carga(J1).isEmpty());
	}

	@Test
	void carta24DonaldoDozeBolsosFalhaNaInfluenciaPerdeCargaEscolhida() {
		DadoControlado dado = new DadoControlado();
		Partida p = partida("CARTA-RUMOR-24", TipoNavio.CARAVELA, Dado.comSorteio(dado));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		enviar(p, J1, investigarNoPorto());
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		definirCarga(p, List.of("CARTA-CARGA-01", "CARTA-CARGA-02"));
		dado.face = FaceDado.UM;
		Partida.ResultadoComando venda = enviar(p, J1, vender(List.of("CARTA-CARGA-01")));
		assertTrue(venda.aplicado());
		assertEquals(0, venda.resultado().getNumber("bonusDonaldo").orElseThrow().intValue());
		assertEquals("CARTA-CARGA-02", venda.resultado().getString("cargaPerdida").orElse(""));
		assertTrue(p.carga(J1).isEmpty());
	}

	@Test
	void carta24DonaldoDozeBolsosAcabarComORumConverteFalhaDeInfluenciaNaVenda() {
		DadoControlado dado = new DadoControlado();
		Partida p = partida("CARTA-RUMOR-24", TipoNavio.CARAVELA, Dado.comSorteio(dado));
		obterRumor(p, "P01");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		enviar(p, J1, investigarNoPorto());
		adicionarCartaGloria(p, J1, "CARTA-GLORIA-44");
		avancarParaProximoTurnoDeJ1(p);
		posicionarNoPorto(p, J1, "P11");
		definirCarga(p, List.of("CARTA-CARGA-01", "CARTA-CARGA-02"));
		dado.face = FaceDado.UM;
		int ouroAntes = p.ouro(J1);

		Partida.ResultadoComando venda = enviar(p, J1, vender(List.of("CARTA-CARGA-01")));

		assertTrue(venda.aplicado());
		assertTrue(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		Partida.DecisaoPendente decisao = p.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_TESTE), decisao.id());
		assertTrue(decisao.descricao().contains("Influência"), decisao.descricao());
		resolverDecisao(p, EfeitoReacaoTeste.OPCAO_USAR);

		assertNull(p.decisaoPendente());
		assertTrue(p.testesPericia().get(p.testesPericia().size() - 1).sucesso());
		assertEquals(ouroAntes + 3 + 1, p.ouro(J1), "venda base + bônus de Donaldo convertido");
		assertEquals(List.of("CARTA-CARGA-02"),
				p.carga(J1).stream().map(Carga::id).toList(), "nenhuma carga perdida");
		assertFalse(p.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-44")),
				"sem opção de RUM a carta é descartada");
	}

	@Test
	void carta25NavioFantasmaTestaLiderancaNaPrimeiraTentativaEmZonaDeOrigem() {
		Partida sucesso = partida("CARTA-RUMOR-25");
		obterRumor(sucesso, "P01");
		assertTrue(sucesso.rumorDe(J1).isEmpty());
		assertEquals(1, sucesso.rumoresVisiveisDe(J1).size());
		assertEquals("CARTA-RUMOR-25", sucesso.rumoresVisiveisDe(J1).get(0).id());
		avancarParaProximoTurnoDeJ1(sucesso);
		String portoOrigem = sucesso.preparacao().capitao(J1).portoOrigem();
		String zonaOrigem = sucesso.preparacao().zonaDoPorto(portoOrigem);
		posicionarNoPorto(sucesso, J1, portoOrigem);
		Partida.ResultadoComando move = enviar(sucesso, J1, comandoMover(zonaOrigem));
		assertTrue(move.aplicado());
		assertEquals(EfeitoCarta.NAVIO_FANTASMA, move.resultado().getString("efeitoRumor").orElse(""));
		assertFalse(sucesso.posicaoNavio(J1).emPorto());
		assertTrue(sucesso.rumoresVisiveisDe(J1).isEmpty(), "carta consumida na primeira tentativa");

		DadoControlado dado = new DadoControlado();
		Partida falha = partida("CARTA-RUMOR-25", TipoNavio.CARAVELA, Dado.comSorteio(dado));
		obterRumor(falha, "P01");
		avancarParaProximoTurnoDeJ1(falha);
		String portoOrigem2 = falha.preparacao().capitao(J1).portoOrigem();
		String zonaOrigem2 = falha.preparacao().zonaDoPorto(portoOrigem2);
		posicionarNoPorto(falha, J1, portoOrigem2);
		dado.face = FaceDado.UM;
		Partida.ResultadoComando move2 = enviar(falha, J1, comandoMover(zonaOrigem2));
		assertTrue(move2.aplicado());
		assertEquals(false, move2.resultado().getBoolean("sucesso").orElse(true));
		assertTrue(falha.posicaoNavio(J1).emPorto());
		assertTrue(falha.rumoresVisiveisDe(J1).isEmpty());
	}
}
