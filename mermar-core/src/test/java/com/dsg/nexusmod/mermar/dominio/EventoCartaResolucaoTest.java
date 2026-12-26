package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Resolução provisória de cada carta de evento oficial do catálogo. */
class EventoCartaResolucaoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String FILLER = "CARTA-EVENTO-03";
	private static final String FILLER_ALTERNATIVO = "CARTA-EVENTO-16";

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

	private static String fillerPara(int numeroEvento) {
		return numeroEvento == 3 ? FILLER_ALTERNATIVO : FILLER;
	}

	private static String idEvento(int numeroEvento) {
		return String.format("CARTA-EVENTO-%02d", numeroEvento);
	}

	private static Preparacao preparacaoComEvento(int numeroEvento, String... depoisIds) {
		Catalogo catalogo = CatalogoXml.carregar();
		Preparacao preparacao = new Preparacao(catalogo, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.ESCUNA);
		preparacao.escolherNavio(J2, TipoNavio.CARAVELA);

		List<Carta> deck = new ArrayList<>();
		while (true) {
			Optional<Carta> carta = preparacao.comprarCarta(TipoCarta.EVENTO);
			if (carta.isEmpty()) {
				break;
			}
			deck.add(carta.get());
		}
		String targetId = idEvento(numeroEvento);
		String fillerId = fillerPara(numeroEvento);
		Carta target = deck.stream().filter(carta -> carta.id().equals(targetId)).findFirst().orElseThrow();
		Carta filler = deck.stream().filter(carta -> carta.id().equals(fillerId)).findFirst().orElseThrow();
		List<String> prioridade = new ArrayList<>(List.of(depoisIds));
		prioridade.add(fillerId);
		prioridade.add(targetId);

		preparacao.devolverCarta(TipoCarta.EVENTO, filler);
		preparacao.devolverCarta(TipoCarta.EVENTO, target);
		for (String depoisId : depoisIds) {
			Carta depois = deck.stream().filter(carta -> carta.id().equals(depoisId)).findFirst().orElseThrow();
			preparacao.devolverCarta(TipoCarta.EVENTO, depois);
		}
		for (Carta carta : deck) {
			if (!prioridade.contains(carta.id())) {
				preparacao.devolverCarta(TipoCarta.EVENTO, carta);
			}
		}
		return preparacao;
	}

	private static Partida novaPartida(int numeroEvento, Dado dado, String... depoisIds) {
		return new Partida("M-EVENTO-" + numeroEvento, List.of(J1, J2),
				preparacaoComEvento(numeroEvento, depoisIds), dado);
	}

	private static Npc npc(String id, CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao, String zona) {
		return new Npc(id, "Capitão " + id, categoria, nacao, embarcacao,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	private static void inserirNpcs(Partida partida, String zona) {
		partida.inserirNpc(npc("NPC-ES", CategoriaNpc.NAVAL, Nacao.ESPANHA, TipoNavio.FRAGATA, zona));
		partida.inserirNpc(npc("NPC-EN", CategoriaNpc.NAVAL, Nacao.INGLATERRA, TipoNavio.FRAGATA, zona));
		partida.inserirNpc(npc("NPC-FR", CategoriaNpc.NAVAL, Nacao.FRANCA, TipoNavio.FRAGATA, zona));
		partida.inserirNpc(npc("NPC-NL", CategoriaNpc.NAVAL, Nacao.HOLANDA, TipoNavio.FRAGATA, zona));
		partida.inserirNpc(npc("NPC-PE", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA, zona));
		partida.inserirNpc(npc("NPC-PF", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.FRAGATA, zona));
	}

	/**
	 * A primeira rodada resolve um evento de Clemência sem efeitos duradouros;
	 * durante os turnos, posiciona os capitães e os NPCs para a carta alvo, que
	 * é comprada e resolvida no início da rodada seguinte.
	 */
	private static void prepararRodadaDoEvento(Partida partida, String zonaJ1, String portoJ1, String zonaNpcs,
			Runnable ajuste) {
		partida.rodada();
		partida.registrarMovimento(J1, zonaJ1, portoJ1);
		partida.registrarMovimento(J2, "Z02", "P02");
		inserirNpcs(partida, zonaNpcs);
		if (ajuste != null) {
			ajuste.run();
		}
		assertTrue(partida.aplicarComando(J1, 1, passar()).aplicado());
		assertTrue(partida.aplicarComando(J2, 1, passar()).aplicado());
		assertEquals(2, partida.rodada());
	}

	private static Partida.ResolucaoEvento resolucao(Partida partida, String id) {
		return partida.resolucoesEvento().stream()
				.filter(resolucao -> resolucao.eventoId().equals(id))
				.reduce((primeira, ultima) -> ultima)
				.orElseThrow();
	}

	private static Partida.ResolucaoEvento assertResolucaoProvisoria(Partida partida, int numeroEvento,
			String efeito, MomentoEvento momento) {
		String id = idEvento(numeroEvento);
		Evento evento = partida.eventoAtual().orElseThrow();
		assertEquals(id, evento.id());
		assertFalse(evento.placeholder(), "carta oficial consolidada: " + id);
		Partida.ResolucaoEvento resolucao = resolucao(partida, id);
		assertEquals(efeito, resolucao.efeito());
		assertEquals(momento, resolucao.momento());
		assertTrue(resolucao.confirmado());
		assertFalse(resolucao.placeholderBloqueado());
		assertTrue(resolucao.aplicado());
		assertFalse(resolucao.mantido());
		assertFalse(resolucao.detalhe().isBlank());
		return resolucao;
	}

	private static void assertAtivacoesNaOrdem(Partida.ResolucaoEvento resolucao, String... npcIds) {
		List<String> ids = resolucao.ativacoes().stream()
				.map(ativacao -> ativacao.substring(0, ativacao.indexOf(':')))
				.toList();
		assertEquals(List.of(npcIds), ids);
	}

	private static void assertTempestadeOficial(int numeroEvento, int intensidade, String... ativacoes) {
		Partida partida = novaPartida(numeroEvento, Dado.comSorteio(() -> FaceDado.UM));
		prepararRodadaDoEvento(partida, "Z01", "", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, numeroEvento,
				EfeitoCarta.TEMPESTADE, MomentoEvento.DURANTE_TURNOS);
		assertAtivacoesNaOrdem(resolucao, ativacoes);
		assertEquals(String.valueOf(intensidade), partida.eventoAtual().orElseThrow().parametro("intensidade"));
		assertEquals(2, partida.acoesRestantes(), "tempestade reduz uma ação do capitão no mar");

		assertTrue(partida.aplicarComando(J1, 2, passar()).aplicado());
		int danoTotal = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			danoTotal += partida.dano(J1, local);
		}
		assertEquals(intensidade, danoTotal, "sem sucessos de Navegação, todos os impactos são aplicados");
	}

	@Test
	void cartaEvento01GuerraEPazDeclaraGuerraEAtivaNpcsNaOrdem() {
		Partida partida = novaPartida(1, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 1,
				EfeitoCarta.GUERRA_E_PAZ, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-FR", "NPC-EN", "NPC-PE");
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.MAN_O_WAR, partida.npcPorId("NPC-ES").orElseThrow().embarcacao());
		assertEquals(TipoNavio.MAN_O_WAR, partida.npcPorId("NPC-EN").orElseThrow().embarcacao());
	}

	@Test
	void cartaEvento02GuerraEPazEncerraGuerraExistente() {
		Partida partida = novaPartida(2, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17",
				() -> partida.definirGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 2,
				EfeitoCarta.GUERRA_E_PAZ, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-PE", "NPC-ES", "NPC-FR");
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(TipoNavio.FRAGATA, partida.npcPorId("NPC-ES").orElseThrow().embarcacao());
		assertEquals(TipoNavio.FRAGATA, partida.npcPorId("NPC-EN").orElseThrow().embarcacao());
	}

	@Test
	void cartaEvento03ClemenciaPermitePerdaoDuranteOTurno() {
		Partida partida = novaPartida(3, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);
		partida.definirRecompensa(J1, Nacao.INGLATERRA, 1);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 3,
				EfeitoCarta.CLEMENCIA, MomentoEvento.DURANTE_TURNOS);
		assertAtivacoesNaOrdem(resolucao, "NPC-PF", "NPC-NL", "NPC-EN");

		partida.pagarPerdao(J1, Nacao.INGLATERRA);
		assertEquals(0, partida.tabuleiro().recompensa(J1, Nacao.INGLATERRA));
		assertEquals(5, partida.ouro(J1));
	}

	@Test
	void cartaEvento04GuerraEPazDeclaraGuerraComSuasAtivacoes() {
		Partida partida = novaPartida(4, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 4,
				EfeitoCarta.GUERRA_E_PAZ, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-EN", "NPC-ES", "NPC-PF");
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
	}

	@Test
	void cartaEvento05AtaqueEmSanJuanTrocaControleEDeslocaCapitao() {
		Partida partida = novaPartida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z08", "P08", "Z12", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 5,
				EfeitoCarta.ATAQUE_SAN_JUAN, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-PE", "NPC-ES", "NPC-EN");
		assertEquals(Nacao.INGLATERRA, partida.tabuleiro().porto("P08").nacao());
		assertEquals(PosicaoNavio.noMar("Z08"), partida.posicaoNavio(J1),
				"capitão no porto é deslocado para o mar da zona no início do turno");
	}

	@Test
	void cartaEvento06MuitoQuietoCompraEResolveDoisEventos() {
		Partida partida = novaPartida(6, Dado.comSorteio(() -> FaceDado.SUCESSO_1),
				"CARTA-EVENTO-07", "CARTA-EVENTO-08");
		partida.definirRecompensa(J1, Nacao.INGLATERRA, 1);
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 6,
				EfeitoCarta.MUITO_QUIETO, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-PF", "NPC-NL", "NPC-ES");

		Partida.ResolucaoEvento forteNoCrime = resolucao(partida, "CARTA-EVENTO-07");
		assertEquals(EfeitoCarta.FORTE_NO_CRIME, forteNoCrime.efeito());
		assertTrue(forteNoCrime.aplicado());
		assertAtivacoesNaOrdem(forteNoCrime, "NPC-FR", "NPC-NL", "NPC-PE");
		assertEquals(2, partida.tabuleiro().recompensa(J1, Nacao.INGLATERRA));

		Partida.ResolucaoEvento guerra = resolucao(partida, "CARTA-EVENTO-08");
		assertEquals(EfeitoCarta.GUERRA_E_PAZ, guerra.efeito());
		assertTrue(guerra.aplicado());
		assertAtivacoesNaOrdem(guerra, "NPC-PF", "NPC-NL", "NPC-FR");
		assertTrue(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
		assertEquals(30, partida.preparacao().cartasRestantes(TipoCarta.EVENTO),
				"evento alvo + dois eventos comprados por Muito quieto");
	}

	@Test
	void cartaEvento07ForteNoCrimeAumentaRecompensasExistentes() {
		Partida partida = novaPartida(7, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.definirRecompensa(J1, Nacao.INGLATERRA, 1);
		partida.definirRecompensa(J1, Nacao.HOLANDA, 5);
		partida.definirRecompensa(J2, Nacao.FRANCA, 1);
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 7,
				EfeitoCarta.FORTE_NO_CRIME, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-FR", "NPC-NL", "NPC-PE");
		assertEquals(2, partida.tabuleiro().recompensa(J1, Nacao.INGLATERRA));
		assertEquals(5, partida.tabuleiro().recompensa(J1, Nacao.HOLANDA));
		assertEquals(1, partida.tabuleiro().recompensa(J2, Nacao.FRANCA));
		assertEquals(0, partida.tabuleiro().recompensa(J2, Nacao.INGLATERRA));
	}

	@Test
	void cartaEvento08GuerraEPazEncerraGuerraComAtivacoesProprias() {
		Partida partida = novaPartida(8, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17",
				() -> partida.definirGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 8,
				EfeitoCarta.GUERRA_E_PAZ, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-PF", "NPC-NL", "NPC-FR");
		assertFalse(partida.emGuerra(Nacao.ESPANHA, Nacao.INGLATERRA));
	}

	@Test
	void cartaEvento09PragaSorteiaDemandasEBloqueiaPorto() {
		Partida partida = novaPartida(9, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		int reservaAntes = partida.preparacao().demandasReserva().size();
		prepararRodadaDoEvento(partida, "Z16", "P16", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 9,
				EfeitoCarta.PRAGA, MomentoEvento.DURANTE_TURNOS);
		assertAtivacoesNaOrdem(resolucao, "NPC-PE", "NPC-ES", "NPC-NL");
		assertEquals(reservaAntes - 4, partida.preparacao().demandasReserva().size());
		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO),
				"capitão no porto bloqueado recebe impacto em tripulação no início do turno");

		assertTrue(partida.aplicarComando(J1, 2, mover("Z16", "")).aplicado());
		RegraJogoException bloqueio = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(J1, 3, mover("Z16", "P16")));
		assertEquals(RegraJogoException.PORTO_BLOQUEADO, bloqueio.codigo());
	}

	@Test
	void cartaEvento10ForteNoCrimeAumentaRecompensasComOutroCenario() {
		Partida partida = novaPartida(10, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.definirRecompensa(J1, Nacao.HOLANDA, 5);
		partida.definirRecompensa(J2, Nacao.INGLATERRA, 1);
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 10,
				EfeitoCarta.FORTE_NO_CRIME, MomentoEvento.IMEDIATO);
		assertAtivacoesNaOrdem(resolucao, "NPC-EN", "NPC-FR", "NPC-PF");
		assertEquals(5, partida.tabuleiro().recompensa(J1, Nacao.HOLANDA));
		assertEquals(2, partida.tabuleiro().recompensa(J2, Nacao.INGLATERRA));
	}

	@Test
	void cartaEvento11AltoMarAplicaTempestadeDeIntensidade1() {
		assertTempestadeOficial(11, 1, "NPC-PE", "NPC-ES", "NPC-EN");
	}

	@Test
	void cartaEvento12DepressaoTropicalAplicaTempestadeDeIntensidade3() {
		assertTempestadeOficial(12, 3, "NPC-PF", "NPC-NL", "NPC-ES");
	}

	@Test
	void cartaEvento13FuracaoAplicaTempestadeDeIntensidade5() {
		assertTempestadeOficial(13, 5, "NPC-FR", "NPC-NL", "NPC-PE");
	}

	@Test
	void cartaEvento14TempestadeViolentaAplicaTempestadeDeIntensidade4() {
		assertTempestadeOficial(14, 4, "NPC-EN", "NPC-FR", "NPC-PF");
	}

	@Test
	void cartaEvento15VendavalForteAplicaTempestadeDeIntensidade2() {
		assertTempestadeOficial(15, 2, "NPC-EN", "NPC-NL", "NPC-PF");
	}

	@Test
	void cartaEvento16ClemenciaPermitePerdaoComZeroRecompensas() {
		Partida partida = novaPartida(16, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		prepararRodadaDoEvento(partida, "Z01", "P01", "Z17", null);

		Partida.ResolucaoEvento resolucao = assertResolucaoProvisoria(partida, 16,
				EfeitoCarta.CLEMENCIA, MomentoEvento.DURANTE_TURNOS);
		assertAtivacoesNaOrdem(resolucao, "NPC-FR", "NPC-ES", "NPC-PE");

		partida.pagarPerdao(J1, Nacao.HOLANDA);
		assertEquals(0, partida.tabuleiro().recompensa(J1, Nacao.HOLANDA));
		assertEquals(5, partida.ouro(J1));
	}
}
