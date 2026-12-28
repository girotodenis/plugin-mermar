package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCompraRumorGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class InterrogarTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_INTERROGAR = "CARTA-GLORIA-49";
	private static final String CARTA_NAVIO_FANTASMA = "CARTA-RUMOR-25";

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Carta rumorOficial(String id) {
		return CATALOGO.cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-INTERROGAR", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static ObjetoJson usarCarta(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", id)
				.build();
	}

	private static void removerTodasGloriasDoBaralho(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
	}

	private static void removerTodosRumoresDoBaralho(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.RUMOR)) {
			partida.preparacao().retirarCarta(TipoCarta.RUMOR, carta.id());
		}
	}

	private static Partida partidaComInterrogarNoBaralho(String nomePartida) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!CARTA_INTERROGAR.equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		return new Partida(nomePartida, List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static void declararEspera(Partida partida) {
		partida.acessoEfeitos().definirOuro(J1, 10);
	}

	@Test
	void capacidadeDeclaraMomentosECustoNormal() {
		EfeitoPosBatalha posBatalha = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.INTERROGAR, EfeitoPosBatalha.class).orElseThrow();
		assertEquals(Set.of(EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO,
				EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE,
				EfeitoPosBatalha.Momento.AO_RECEBER_CARTA), posBatalha.momentosDisponiveis());
		EfeitoCompraRumorGloria compra = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.INTERROGAR, EfeitoCompraRumorGloria.class).orElseThrow();
		assertEquals(RegrasRumor.CUSTO_RUMOR, compra.custoCompra(new Gloria(cartaOficial(CARTA_INTERROGAR))));
		assertEquals(2, RegrasRumor.CUSTO_RUMOR);
	}

	@Test
	void usoDiretoForaDaJanelaRejeitaSemAlterarEstado() {
		Partida partida = partidaOficial();
		partida.rodada();
		declararEspera(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_INTERROGAR));
		partida.definirContextoUso(ContextoUso.COMBATE_TRIPULACAO);
		int ouroAntes = partida.ouro(J1);
		int baralhoRumorAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, usarCarta(CARTA_INTERROGAR)));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Interrogar"), erro.getMessage());
		assertEquals(ouroAntes, partida.ouro(J1));
		assertEquals(baralhoRumorAntes, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		assertTrue(partida.rumorDe(J1).isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertNull(partida.decisaoPendente());
	}

	@Test
	void aoReceberCartaAbreJanelaImediataERecusarMantemCarta() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-RECEBER");
		declararEspera(partida);
		int baralhoRumorAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ao receber a carta a janela deve abrir imediatamente");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("Interrogar"), decisao.descricao());
		assertTrue(decisao.descricao().contains("2 ouro"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Limite de rumores"), decisao.descricao());
		assertEquals(List.of(Partida.OPCAO_NAO_USAR, EfeitoCompraRumorGloria.OPCAO_COMPRAR),
				decisao.opcoes());

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)), "recusar mantém a carta");
		assertEquals(10, partida.ouro(J1));
		assertEquals(baralhoRumorAntes, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		assertTrue(partida.rumorDe(J1).isEmpty());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Interrogar")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
	}

	@Test
	void aoReceberCartaAceitarCompraRumorSemRumorAtualEConsomeCarta() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-COMPRA");
		declararEspera(partida);
		int baralhoRumorAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);
		int gloriaDescarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));
		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		assertNull(partida.decisaoPendente());
		assertEquals(8, partida.ouro(J1));
		assertEquals(baralhoRumorAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		Rumor obtido = partida.rumorDe(J1).orElseThrow();
		String nomeObtido = obtido.detalhes().nome();
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)), "carta deve ser consumida");
		assertTrue(partida.preparacao().cartasGloriaNoDescarte() > gloriaDescarteAntes);
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Interrogar")
						&& evento.detalhePublico().contains(nomeObtido)),
				"evento público deve registrar o rumor comprado");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Interrogar")
						&& mensagem.texto().contains(nomeObtido)),
				"mensagem privada deve registrar o rumor comprado");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Interrogar: rumor '" + nomeObtido + "' obtido"),
				"projeção privada deve registrar a resolução");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void comRumorAtualEscolheEntreAtualENovoEDescartaONaoConservado() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-ESCOLHA-NOVO");
		declararEspera(partida);
		Carta atualCarta = partida.preparacao().comprarCarta(TipoCarta.RUMOR).orElseThrow();
		partida.acessoEfeitos().adicionarRumorSecreto(J1, new Rumor(atualCarta));
		int baralhoRumorAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);
		int descarteRumorAntes = partida.preparacao().rumoresNoDescarte();

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));
		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertNotNull(escolha, "com rumor atual deve abrir escolha");
		assertTrue(escolha.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR), escolha.id());
		assertTrue(escolha.descricao().contains("conservar"), escolha.descricao());
		assertTrue(escolha.descricao().contains("descartado"), escolha.descricao());
		assertTrue(escolha.descricao().contains(atualCarta.detalhes().nome()), escolha.descricao());
		assertEquals(2, escolha.opcoes().size());
		String novoId = escolha.opcoes().stream().filter(opcao -> !opcao.equals(atualCarta.id()))
				.findFirst().orElseThrow();
		Carta novoCarta = rumorOficial(novoId);
		assertTrue(escolha.descricao().contains(novoCarta.detalhes().nome()), escolha.descricao());
		assertEquals(8, partida.ouro(J1), "compra cobrada ao aceitar a oferta");
		assertEquals(baralhoRumorAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.RUMOR),
				"a compra do rumor não pode ser duplicada");

		resolver(partida, novoId);

		assertNull(partida.decisaoPendente());
		assertEquals(novoId, partida.rumorDe(J1).orElseThrow().id());
		assertEquals(descarteRumorAntes + 1, partida.preparacao().rumoresNoDescarte(),
				"rumor atual não conservado deve ir para o descarte");
		assertEquals(baralhoRumorAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.RUMOR),
				"resolver a escolha não compra outro rumor");
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Interrogar: rumor '" + novoCarta.detalhes().nome() + "' conservado"));
	}

	@Test
	void comRumorAtualEscolheAtualEDescartaNovo() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-ESCOLHA-ATUAL");
		declararEspera(partida);
		Carta atualCarta = partida.preparacao().comprarCarta(TipoCarta.RUMOR).orElseThrow();
		partida.acessoEfeitos().adicionarRumorSecreto(J1, new Rumor(atualCarta));
		int descarteRumorAntes = partida.preparacao().rumoresNoDescarte();

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));
		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);
		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertNotNull(escolha);

		resolver(partida, atualCarta.id());

		assertNull(partida.decisaoPendente());
		assertEquals(atualCarta.id(), partida.rumorDe(J1).orElseThrow().id());
		assertEquals(descarteRumorAntes + 1, partida.preparacao().rumoresNoDescarte(),
				"rumor novo não conservado deve ir para o descarte");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Interrogar: rumor '" + atualCarta.detalhes().nome() + "' conservado"));
	}

	@Test
	void rumorEspecialVisivelNaoEntraNaEscolhaNemOcupaLimite() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!CARTA_INTERROGAR.equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		Carta atualCarta = CATALOGO.cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> !CARTA_NAVIO_FANTASMA.equals(carta.id())).findFirst().orElseThrow();
		for (Carta carta : CATALOGO.cartas(TipoCarta.RUMOR)) {
			if (!CARTA_NAVIO_FANTASMA.equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.RUMOR, carta.id());
			}
		}
		Partida partida = new Partida("M-INTERROGAR-FANTASMA", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.acessoEfeitos().definirOuro(J1, 10);
		partida.acessoEfeitos().adicionarRumorSecreto(J1, new Rumor(atualCarta));
		int descarteRumorAntes = partida.preparacao().rumoresNoDescarte();

		partida.acessoEfeitos().adicionarCartaGloria(J1, cartaOficial(CARTA_INTERROGAR));
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR), oferta.id());
		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		assertNull(partida.decisaoPendente(), "rumor especial visível não abre escolha");
		assertEquals(8, partida.ouro(J1));
		assertEquals(0, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		assertEquals(atualCarta.id(), partida.rumorDe(J1).orElseThrow().id());
		assertEquals(1, partida.rumoresVisiveisDe(J1).size());
		assertEquals(CARTA_NAVIO_FANTASMA, partida.rumoresVisiveisDe(J1).get(0).id());
		assertEquals(descarteRumorAntes, partida.preparacao().rumoresNoDescarte());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
	}

	@Test
	void vitoriaEmCombateDeTripulacaoOfereceInterrogarECompraRumor() {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM));
		FixtureFase11.definirNavios(partida, FixtureFase11.navio(4, 2, 3, 2, 4),
				FixtureFase11.navio(4, 4, 1, 1, 4));
		removerTodasGloriasDoBaralho(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_INTERROGAR));
		declararEspera(partida);

		Tripulacao tripulacao = partida.iniciarCombateTripulacao(J1, "GRUPO", 1, 0);

		assertEquals(J1, tripulacao.vencedorId());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "vitória em combate de tripulação deve oferecer Interrogar");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR), decisao.id());
		assertTrue(decisao.opcoes().contains(EfeitoCompraRumorGloria.OPCAO_COMPRAR));
		int ouroAntes = partida.ouro(J1);

		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		assertNull(partida.decisaoPendente());
		assertEquals(ouroAntes - 2, partida.ouro(J1));
		assertFalse(partida.rumorDe(J1).isEmpty());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Interrogar")));
	}

	@Test
	void vitoriaNoAtaqueMercanteOfereceInterrogarECompraRumor() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		removerTodasGloriasDoBaralho(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_INTERROGAR));
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		declararEspera(partida);
		partida.registrarMovimento(J1, "Z01", "");

		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ataque mercante vencido deve oferecer Interrogar");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR), decisao.id());
		assertTrue(decisao.opcoes().contains(EfeitoCompraRumorGloria.OPCAO_COMPRAR));
		int ouroAntes = partida.ouro(J1);

		resolver(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		assertNull(partida.decisaoPendente());
		assertEquals(ouroAntes - 2, partida.ouro(J1));
		assertTrue(partida.rumorDe(J1).isPresent());
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
	}

	@Test
	void semOuroNaoOfereceComportamentoEMantemEstado() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-SEM-OURO");
		partida.acessoEfeitos().definirOuro(J1, 1);
		int baralhoRumorAntes = partida.preparacao().cartasRestantes(TipoCarta.RUMOR);

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.ouro(J1));
		assertEquals(baralhoRumorAntes, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		assertTrue(partida.rumorDe(J1).isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Interrogar indisponível")
						&& mensagem.texto().contains("Ouro insuficiente")),
				"motivo do impedimento deve ser registrado");
		EfeitoCompraRumorGloria compra = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.INTERROGAR, EfeitoCompraRumorGloria.class).orElseThrow();
		EfeitoCompraRumorGloria.Impedimento impedimento = compra.impedimento(
				new ContextoEfeitoPartida(partida), J1, new Gloria(cartaOficial(CARTA_INTERROGAR)));
		assertNotNull(impedimento);
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, impedimento.codigo());
	}

	@Test
	void semBaralhoDeRumorNaoOfereceComportamentoEMantemEstado() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-SEM-BARALHO");
		declararEspera(partida);
		removerTodosRumoresDoBaralho(partida);

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		assertNull(partida.decisaoPendente());
		assertEquals(10, partida.ouro(J1));
		assertEquals(0, partida.preparacao().cartasRestantes(TipoCarta.RUMOR));
		assertTrue(partida.rumorDe(J1).isEmpty());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Baralho de rumores esgotado")),
				"motivo do impedimento deve ser registrado");
		EfeitoCompraRumorGloria compra = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.INTERROGAR, EfeitoCompraRumorGloria.class).orElseThrow();
		EfeitoCompraRumorGloria.Impedimento impedimento = compra.impedimento(
				new ContextoEfeitoPartida(partida), J1, new Gloria(cartaOficial(CARTA_INTERROGAR)));
		assertNotNull(impedimento);
		assertEquals(RegraJogoException.CONTEUDO_INSUFICIENTE, impedimento.codigo());
	}

	@Test
	void maoDeGloriaAcimaDoLimiteNaoOfereceInterrogar() {
		Partida partida = partidaComInterrogarNoBaralho("M-INTERROGAR-MAO-CHEIA");
		declararEspera(partida);
		CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> !CARTA_INTERROGAR.equals(carta.id()))
				.limit(4)
				.forEach(carta -> partida.preparacao().adicionarCartaGloria(J1, carta));

		partida.acessoEfeitos().adicionarCartaGloria(J1, cartaOficial(CARTA_INTERROGAR));

		assertNull(partida.decisaoPendente(),
				"mão acima do limite não pode abrir oferta de Interrogar");
		assertEquals(5, partida.preparacao().cartasGloria(J1).size());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_INTERROGAR)));
		assertEquals(10, partida.ouro(J1));
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}
}
