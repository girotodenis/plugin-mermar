package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Transcrição provisória da Sessão 04 (CM-05, CM-06, CM-07, IM-12..IM-16) e bloqueios mantidos. */
class CatalogoSessao04Test {

	private static Carta carta(Catalogo catalogo, TipoCarta tipo, String id) {
		return catalogo.cartas(tipo).stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
	}

	private static void exigirConsolidado(Carta carta) {
		assertFalse(carta.placeholder(), "carta oficial consolidada: " + carta.id());
		assertFalse(carta.detalhes().placeholder(), "detalhes consolidados: " + carta.id());
		assertFalse(carta.efeitoResolvido());
		assertTrue(carta.detalhes().possuiEfeitoConfirmado(), "efeito confirmado: " + carta.id());
		assertFalse(carta.detalhes().nome().isBlank(), "título transcrito: " + carta.id());
		assertFalse(carta.detalhes().efeito().codigo().isBlank(), "código de efeito pendente: " + carta.id());
	}

	@Test
	void carregaSetentaGloriasComTitulosMetadadosEJanelasSemConfirmarEfeitos() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<Carta> glorias = catalogo.cartas(TipoCarta.GLORIA);

		assertEquals(70, glorias.size());
		assertTrue(glorias.stream().allMatch(carta -> !carta.detalhes().nome().isBlank()));
		glorias.forEach(CatalogoSessao04Test::exigirConsolidado);

		Carta aprendiz = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-01");
		assertEquals("Aprendiz adepto", aprendiz.detalhes().nome());
		assertEquals("APRENDIZ_ADEPTO", aprendiz.detalhes().efeito().codigo());
		assertNotNull(aprendiz.detalhes().metadado("confirmacao-pendente"));

		Carta neblina = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-12");
		assertEquals("Neblina", neblina.detalhes().nome());
		assertTrue(neblina.detalhes().janelaPermitida(ContextoUso.COMBATE_NAVAL));
		assertTrue(neblina.detalhes().janelaPermitida(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(neblina.detalhes().janelaPermitida(ContextoUso.FORA_COMBATE));

		Carta presaFacil = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-16");
		assertTrue(presaFacil.detalhes().janelaPermitida(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(presaFacil.detalhes().janelaPermitida(ContextoUso.COMBATE_NAVAL));

		Carta navegar = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-24");
		assertEquals("Navegar perfeitamente", navegar.detalhes().nome());
		assertEquals(EfeitoCarta.NAVEGAR_PERFEITAMENTE, navegar.detalhes().efeito().codigo());
		assertTrue(navegar.detalhes().possuiEfeitoConfirmado(),
				"efeito do catálogo consolidado está confirmado");
		assertTrue(navegar.detalhes().janelaPermitida(ContextoUso.FORA_COMBATE));
		assertTrue(new Gloria(navegar).efeitoProvisorioAplicavel());

		Gloria gloria = new Gloria(neblina);
		assertFalse(gloria.placeholder());
		assertTrue(gloria.efeitoConfirmado());
		assertTrue(gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL));

		assertTrue(new Gloria(aprendiz).podeSerUsadaEm(ContextoUso.FORA_COMBATE),
				"janela provisória transcrita permite o uso da carta reativa");
		assertTrue(new Gloria(aprendiz).efeitoProvisorioAplicavel());
	}

	@Test
	void carregaEspecialistasComTipoEPortoDistribuidosEComEfeitoBloqueado() {
		Catalogo catalogo = CatalogoXml.carregar();
		Map<String, ZonaMapa> portos = catalogo.mapa().portosPorId();
		Map<TipoEspecialista, Integer> porTipo = new EnumMap<>(TipoEspecialista.class);

		for (int numero = 55; numero <= 70; numero++) {
			Carta especialista = carta(catalogo, TipoCarta.GLORIA, String.format("CARTA-GLORIA-%02d", numero));
			exigirConsolidado(especialista);
			DetalhesCarta detalhes = especialista.detalhes();
			assertNotNull(detalhes.especialista(), "tipo de especialista: " + especialista.id());
			assertFalse(detalhes.metadado("personagem").isBlank(), "personagem: " + especialista.id());
			assertTrue(portos.containsKey(detalhes.local()),
					"porto do especialista deve existir no mapa: " + especialista.id());
			porTipo.merge(detalhes.especialista(), 1, Integer::sum);
			Especialista contratado = new Especialista("J1", especialista, detalhes);
			assertEquals(detalhes.especialista(), contratado.tipo());
			assertEquals(detalhes.local(), contratado.portoContratacao());
			assertFalse(contratado.placeholder());
			assertTrue(contratado.efeitoConfirmado());
			assertTrue(contratado.efeitoProvisorioAplicavel(),
					"tipo, local e efeito estruturados permitem contratação provisória");
			contratado.exigirEfeitoConfirmado();
		}

		assertEquals(8, porTipo.size());
		assertTrue(porTipo.values().stream().allMatch(quantidade -> quantidade == 2),
				"cada um dos 8 tipos possui duas cartas de especialista");

		Carta luisMoreno = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-55");
		assertEquals("P11", luisMoreno.detalhes().local());
		assertEquals("Caracas", portos.get("P11").porto());
		assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, luisMoreno.detalhes().especialista());
		assertEquals("Luis Moreno", luisMoreno.detalhes().metadado("personagem"));

		Carta adrienComissario = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-56");
		Carta adrienMedico = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-57");
		assertEquals("Adrien van Obdam", adrienComissario.detalhes().metadado("personagem"));
		assertEquals("Adrien van Obdam", adrienMedico.detalhes().metadado("personagem"));
		assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, adrienComissario.detalhes().especialista());
		assertEquals(TipoEspecialista.MEDICO_DO_NAVIO, adrienMedico.detalhes().especialista());
		assertTrue(adrienComissario.detalhes().metadado("confirmacao-resolvida").contains("identidade-adrien-van-obdam=distintos"),
				"identidade resolvida: dois especialistas distintos com o mesmo nome");
		assertTrue(adrienMedico.detalhes().metadado("confirmacao-resolvida").contains("identidade-adrien-van-obdam=distintos"),
				"identidade resolvida: dois especialistas distintos com o mesmo nome");
		assertNull(adrienComissario.detalhes().metadado("confirmacao-pendente"),
				"pendências do comissário resolvidas e removidas do catálogo");
		assertNull(adrienMedico.detalhes().metadado("confirmacao-pendente"),
				"pendência de identidade resolvida e removida do catálogo");
		for (Carta comissario : List.of(luisMoreno, adrienComissario)) {
			String resolvida = comissario.detalhes().metadado("confirmacao-resolvida");
			assertTrue(resolvida.contains("bonus-por-venda-ou-carga=por_venda"),
					"bônus de +2 ouros por venda: " + comissario.id());
			assertTrue(resolvida.contains("imunidade=cartas_que_afetam_carga_ou_ouro"),
					"imunidade às cartas de glória que afetam carga ou ouro: " + comissario.id());
		}

		Carta andrewCobb = carta(catalogo, TipoCarta.GLORIA, "CARTA-GLORIA-63");
		assertEquals(TipoEspecialista.MESTRE_CARPINTEIRO, andrewCobb.detalhes().especialista());
		String pendenciaAndrew = andrewCobb.detalhes().metadado("confirmacao-pendente");
		assertTrue(pendenciaAndrew == null || pendenciaAndrew.isBlank(),
				"decisão de catálogo convertida em efeito confirmado: " + pendenciaAndrew);
		assertTrue(andrewCobb.detalhes().janelaPermitida(ContextoUso.FORA_COMBATE));
		assertTrue(com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas.PADRAO
				.contem(andrewCobb.detalhes().especialista()),
				"especialista da carta 63 precisa ter estratégia registrada");
	}

	@Test
	void carregaVinteECincoMissoesComLocaisRequisitosEConclusoesPendentes() {
		Catalogo catalogo = CatalogoXml.carregar();
		Map<String, ZonaMapa> portos = catalogo.mapa().portosPorId();
		List<Carta> missoes = catalogo.cartas(TipoCarta.MISSAO);

		assertEquals(25, missoes.size());
		for (Carta missao : missoes) {
			exigirConsolidado(missao);
			DetalhesCarta detalhes = missao.detalhes();
			assertTrue(detalhes.local().matches("P\\d{2}"), "porto de reivindicação: " + missao.id());
			assertTrue(portos.containsKey(detalhes.local()), "porto deve existir no mapa: " + missao.id());
			assertNotNull(detalhes.conclusaoMissao(), "conclusão documentada: " + missao.id());
			assertNotNull(detalhes.metadado("requisito"), "requisito documentado: " + missao.id());
		}
		long pendentes = missoes.stream()
				.filter(missao -> missao.detalhes().metadado("confirmacao-pendente") != null).count();
		assertEquals(6, pendentes, "6 missões têm pendência individual no backlog §7.4");
		assertEquals(25, missoes.stream().filter(missao -> new Missao(missao).efeitoProvisorioAplicavel()).count(),
				"25 missões possuem dados estruturados no catálogo consolidado");
		assertNull(carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-02").detalhes()
				.metadado("confirmacao-pendente"));
		assertNull(carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-12").detalhes()
				.metadado("confirmacao-pendente"));

		Carta cacado = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-01");
		assertEquals("Caçado", cacado.detalhes().nome());
		assertEquals("P04", cacado.detalhes().local());
		assertEquals("Tortuga", portos.get("P04").porto());
		assertEquals("P16", cacado.detalhes().localConclusao());
		assertEquals("Trinidad", portos.get("P16").porto());
		assertEquals(Pericia.INFLUENCIA, cacado.detalhes().pericia());
		assertEquals(TipoConclusaoMissao.TRANSPORTE_ENTRE_PORTOS, cacado.detalhes().conclusaoMissao());
		assertEquals(15, cacado.detalhes().recompensaOuro());
		assertNull(cacado.detalhes().metadado("confirmacao-pendente"),
				"pendência de Caçado resolvida em D-50");
		assertTrue(cacado.detalhes().metadado("confirmacao-resolvida").contains("npc-criado=npc_dedicado_escuna"),
				"decisão G0 registrada no catálogo");
		Missao missao = new Missao(cacado);
		assertFalse(missao.placeholder());
		assertTrue(missao.efeitoProvisorioAplicavel());
		assertEquals("P04", missao.portoReivindicacao());
		assertEquals(Pericia.INFLUENCIA, missao.requisito());
		assertEquals("P16", missao.localConclusao().orElseThrow());

		Missao siga = new Missao(carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-14"));
		assertTrue(siga.efeitoProvisorioAplicavel(),
				"Siga o caminho conclui por rastreio de pirata, sem zona fixa");
		Missao cargaPreciosa = new Missao(carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-19"));
		assertTrue(cargaPreciosa.efeitoProvisorioAplicavel());
		assertEquals("P14", cargaPreciosa.localConclusao().orElseThrow());

		Carta sequencia = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-04");
		assertNull(sequencia.detalhes().pericia(), "missão 4 não exige teste de Influência na reivindicação");
		assertEquals(TipoConclusaoMissao.SEQUENCIA_DE_TESTES, sequencia.detalhes().conclusaoMissao());
		assertEquals(10, sequencia.detalhes().recompensaOuro());
		assertNull(sequencia.detalhes().metadado("confirmacao-pendente"),
				"pendência de O pai da desculpa resolvida em D-63");
		assertTrue(sequencia.detalhes().metadado("confirmacao-resolvida").contains("posicao-resultante=no_porto"),
				"decisão G0 registrada no catálogo");

		Carta contrabandoArmas = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-05");
		assertNull(contrabandoArmas.detalhes().metadado("confirmacao-pendente"),
				"pendência de Contrabando de armas resolvida em D-64");
		assertTrue(contrabandoArmas.detalhes().metadado("confirmacao-resolvida")
				.contains("pagamento-capacidade=capacidade_atual"),
				"decisão G0 registrada no catálogo");

		Carta cartaCargaPreciosa = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-19");
		assertNull(cartaCargaPreciosa.detalhes().metadado("confirmacao-pendente"),
				"pendência de Carga preciosa resolvida em D-65");
		assertTrue(cartaCargaPreciosa.detalhes().metadado("confirmacao-resolvida")
				.contains("joias-capacidade=um_espaco"),
				"decisão G0 registrada no catálogo");

		Carta cartaContratador = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-21");
		assertNull(cartaContratador.detalhes().metadado("confirmacao-pendente"),
				"pendência de Contratador de navio resolvida em D-67");
		assertTrue(cartaContratador.detalhes().metadado("confirmacao-resolvida")
				.contains("madeira-recomprada=sem_bonus"),
				"decisão G0 registrada no catálogo");

		Carta cartaPrisioneiro = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-22");
		assertNull(cartaPrisioneiro.detalhes().metadado("confirmacao-pendente"),
				"pendência de Transporte de prisioneiro resolvida em D-66");
		assertTrue(cartaPrisioneiro.detalhes().metadado("confirmacao-resolvida")
				.contains("frequencia-protecao=uma_por_batalha"),
				"decisão G0 registrada no catálogo");

		Carta cartaPerito = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-25");
		assertNull(cartaPerito.detalhes().metadado("confirmacao-pendente"),
				"pendência de O perito resolvida em D-68");
		assertTrue(cartaPerito.detalhes().metadado("confirmacao-resolvida")
				.contains("pontuacao-demanda=demanda_nao_pontua"),
				"decisão G0 registrada no catálogo");

		Carta matarPirata = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-12");
		assertEquals(TipoConclusaoMissao.DERROTAR_PIRATA, matarPirata.detalhes().conclusaoMissao());
		assertEquals(10, matarPirata.detalhes().recompensaOuro());

		Carta fraude = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-17");
		assertEquals(TipoConclusaoMissao.COMBATE_TRIPULACAO, fraude.detalhes().conclusaoMissao());
		assertEquals("1", fraude.detalhes().metadado("adversario-tripulacao"));
		assertEquals("2", fraude.detalhes().metadado("adversario-lideranca"));
		assertTrue(fraude.detalhes().metadado("requisito").contains("12-ouros"));

		Carta intimidar = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-24");
		assertEquals(TipoConclusaoMissao.ACAO_PORTO, intimidar.detalhes().conclusaoMissao());
		assertNull(intimidar.detalhes().pericia());
		assertEquals("INFLUENCIA", intimidar.detalhes().metadado("teste-conclusao"));

		Carta lilly = carta(catalogo, TipoCarta.MISSAO, "CARTA-MISSAO-20");
		assertEquals(15, lilly.detalhes().recompensaOuro());
		assertNull(lilly.detalhes().metadado("confirmacao-pendente"),
				"pendência de Lilly livre resolvida em D-61");
		assertTrue(lilly.detalhes().metadado("confirmacao-resolvida").contains("rodadas-combate=uma"),
				"decisão G0 registrada no catálogo");
	}

	@Test
	void carregaVinteECincoRumoresComLocalAcaoEPersistenciaPendentes() {
		Catalogo catalogo = CatalogoXml.carregar();
		Map<String, ZonaMapa> portos = catalogo.mapa().portosPorId();
		Map<String, ZonaMapa> zonas = catalogo.mapa().porId();
		List<Carta> rumores = catalogo.cartas(TipoCarta.RUMOR);

		assertEquals(25, rumores.size());
		rumores.forEach(CatalogoSessao04Test::exigirConsolidado);
		assertEquals(23, rumores.stream().filter(carta -> new Rumor(carta).efeitoProvisorioAplicavel()).count(),
				"23 rumores possuem local, ação, perícia e efeito estruturado para investigação provisória");
		assertTrue(new Rumor(carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-08")).efeitoProvisorioAplicavel());
		assertTrue(new Rumor(carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-20")).efeitoProvisorioAplicavel());
		assertTrue(new Rumor(carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-21")).efeitoProvisorioAplicavel());
		assertFalse(new Rumor(carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-19")).efeitoProvisorioAplicavel());
		assertFalse(new Rumor(carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-25")).efeitoProvisorioAplicavel());

		Carta covarde = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-01");
		assertEquals("O covarde", covarde.detalhes().nome());
		assertEquals("Z03", covarde.detalhes().local());
		assertEquals("Old Providence", zonas.get("Z03").nome());
		assertEquals(TipoAcaoRumor.RASTREAR, covarde.detalhes().acaoRumor());
		assertEquals(Pericia.RASTREAR, covarde.detalhes().pericia());
		assertNotNull(covarde.detalhes().metadado("confirmacao-pendente"));

		Carta perdido = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-08");
		assertEquals("Z12", perdido.detalhes().local());
		assertEquals(TipoAcaoRumor.RASTREAR, perdido.detalhes().acaoRumor());
		assertEquals(10, perdido.detalhes().recompensaOuro());
		assertNull(perdido.detalhes().metadado("confirmacao-pendente"));
		assertFalse(perdido.detalhes().manterVisivelAposInvestigar());

		Carta coresFalsas = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-10");
		Carta coresFalsasCopia = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-14");
		assertEquals("Cores falsas", coresFalsas.detalhes().nome());
		assertEquals(coresFalsas.detalhes().nome(), coresFalsasCopia.detalhes().nome());
		assertEquals(coresFalsas.detalhes().efeito().codigo(), coresFalsasCopia.detalhes().efeito().codigo());
		assertEquals("P09", coresFalsas.detalhes().local());
		assertEquals("Port Royal", portos.get("P09").porto());
		assertEquals(TipoAcaoRumor.PORTO, coresFalsas.detalhes().acaoRumor());
		assertEquals(Pericia.INFLUENCIA, coresFalsas.detalhes().pericia());
		assertTrue(coresFalsas.detalhes().manterVisivelAposInvestigar());

		Carta empregador = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-19");
		assertTrue(empregador.detalhes().revelarAoInvestigar());
		assertEquals(Pericia.INFLUENCIA, empregador.detalhes().pericia());
		assertEquals(5, empregador.detalhes().recompensaOuro());
		assertTrue(empregador.detalhes().local().isBlank());
		assertNull(empregador.detalhes().acaoRumor());
		assertEquals("apos-concluir-missao", empregador.detalhes().metadado("gatilho"));

		for (String id : List.of("CARTA-RUMOR-20", "CARTA-RUMOR-21")) {
			Carta ambiguo = carta(catalogo, TipoCarta.RUMOR, id);
			assertEquals(TipoAcaoRumor.RASTREAR, ambiguo.detalhes().acaoRumor(),
					"R20/R21 seguem a ação de Rastrear do texto da carta: " + id);
			assertEquals(Pericia.RASTREAR, ambiguo.detalhes().pericia());
			assertTrue(ambiguo.detalhes().metadado("confirmacao-pendente")
					.contains("simbolo-porto-vs-texto-rastrear"));
		}
		assertEquals("Z10", carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-20").detalhes().local());
		assertEquals("Z14", carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-21").detalhes().local());
		assertEquals("Z10", carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-20").detalhes().metadado("local-texto"));
		assertEquals("Z14", carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-21").detalhes().metadado("local-texto"));

		Carta navioFantasma = carta(catalogo, TipoCarta.RUMOR, "CARTA-RUMOR-25");
		assertEquals("Navio fantasma", navioFantasma.detalhes().nome());
		assertTrue(navioFantasma.detalhes().manterVisivelAposInvestigar());
		assertTrue(navioFantasma.detalhes().permiteOutroRumor());
		assertNull(navioFantasma.detalhes().acaoRumor());
		assertEquals("LIDERANCA", navioFantasma.detalhes().metadado("teste"));
		Rumor rumor = new Rumor(navioFantasma);
		assertFalse(rumor.placeholder());
		assertTrue(rumor.permiteOutroRumor());
		assertTrue(rumor.manterVisivelAposInvestigar());
		assertTrue(rumor.efeitoConfirmado());
	}
}
