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

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReparoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.SalveOQuePuder;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class SalveOQuePuderTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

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

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-SALVE-O-QUE-PUDER", List.of(J1, J2), preparacao,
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

	private static void definirDanos(Partida partida, String jogador, LocalImpacto local, int pontos) {
		ObjetoJson atual = partida.estadoPrivado(jogador);
		ObjetoJson.Builder estado = ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				estado.put(chave, atual.get(chave));
			}
		}
		ObjetoJson danosAtuais = atual == null ? ObjetoJson.empty()
				: atual.getObject("danos").orElse(ObjetoJson.empty());
		ObjetoJson.Builder danos = ObjetoJson.builder();
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put(local.name().toLowerCase(java.util.Locale.ROOT), BigDecimal.valueOf(pontos));
		estado.put("danos", danos.build());
		partida.definirEstadoPrivado(jogador, estado.build());
	}

	private static Partida partidaCombate(Dado dado) {
		Partida partida = FixtureFase12.partida(5, dado);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-46"));
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		partida.preparacao().substituirNavio(J2, FixtureFase11.navio(2, 4, 1, 1, 2));
		FixtureFase12.definirDanosCasco(partida, J2, 1);
		definirDanos(partida, J1, LocalImpacto.CASCO, 1);
		definirDanos(partida, J1, LocalImpacto.CANHOES, 1);
		definirDanos(partida, J1, LocalImpacto.TRIPULACAO, 1);
		return partida;
	}

	private static void vencerCombateNaval(Partida partida) {
		partida.iniciarCombateNaval(J1, J2);
		resolver(partida, "ATIRAR");
		resolver(partida, "ATIRAR");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_LOCAL_"),
				partida.decisaoPendente().id() + " " + partida.decisaoPendente().descricao());
		resolver(partida, "CASCO");
	}

	private static ObjetoJson rastrear(String alvo) {
		return ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR).put("alvo", alvo).build();
	}

	private static Dado dadoRastreioSucessoNavegacaoSemSucessos() {
		return Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES);
	}

	@Test
	void capacidadeDeclaraMomentosELimiteTres() {
		EfeitoPosBatalha posBatalha = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.SALVE_O_QUE_PUDER, EfeitoPosBatalha.class).orElseThrow();
		assertEquals(Set.of(EfeitoPosBatalha.Momento.APOS_COMBATE_NAVAL,
				EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE,
				EfeitoPosBatalha.Momento.AO_RECEBER_CARTA), posBatalha.momentosDisponiveis());
		EfeitoReparoGloria reparo = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.SALVE_O_QUE_PUDER, EfeitoReparoGloria.class).orElseThrow();
		assertEquals(3, reparo.limiteReparos(new Gloria(cartaOficial("CARTA-GLORIA-46"))));
		assertEquals(List.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS,
				LocalImpacto.CANHOES, LocalImpacto.TRIPULACAO), reparo.locais());
		assertEquals(3, SalveOQuePuder.LIMITE_REPAROS);
	}

	@Test
	void vitoriaNavalOfereceDistribuicaoIncluiCanhoesETripulacaoEConsomeCarta() {
		Partida partida = partidaCombate(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1));
		Carta carta = cartaOficial("CARTA-GLORIA-46");
		int tripulacaoAntes = partida.tripulacaoAtual(J1);
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		vencerCombateNaval(partida);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "vitória deve oferecer Salve o que puder");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REPARO), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("Salve o que puder"), decisao.descricao());
		assertTrue(decisao.descricao().contains("3 ponto(s)"), decisao.descricao());
		assertTrue(decisao.opcoes().containsAll(List.of(Partida.OPCAO_NAO_USAR,
				"CASCO", "CANHOES", "TRIPULACAO")), decisao.opcoes().toString());
		assertFalse(decisao.opcoes().contains("CARGA"));
		assertFalse(decisao.opcoes().contains("MASTROS"));

		resolver(partida, "CANHOES");
		assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES));
		Partida.DecisaoPendente passo2 = partida.decisaoPendente();
		assertNotNull(passo2);
		assertTrue(passo2.id().startsWith(Partida.DECISAO_GLORIA_REPARO), passo2.id());
		assertFalse(decisao.id().equals(passo2.id()), "cada passo de reparo é uma decisão própria");
		assertTrue(passo2.opcoes().containsAll(List.of("CONCLUIR", "CASCO", "TRIPULACAO")),
				passo2.opcoes().toString());
		assertFalse(passo2.opcoes().contains("CANHOES"));

		resolver(partida, "TRIPULACAO");
		assertEquals(tripulacaoAntes + 1, partida.tripulacaoAtual(J1));
		assertEquals(0, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertNotNull(partida.decisaoPendente());

		resolver(partida, "CASCO");
		assertEquals(0, partida.dano(J1, LocalImpacto.CASCO));
		assertNull(partida.decisaoPendente());
		assertFalse(partida.preparacao().cartasGloria(J1).contains(carta));
		assertTrue(partida.preparacao().cartasGloriaNoDescarte() > descarteAntes);
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Salve o que puder")
						&& evento.detalhePublico().contains("reparou 3 ponto(s)")
						&& evento.detalhePublico().contains("CANHOES")
						&& evento.detalhePublico().contains("TRIPULACAO")
						&& evento.detalhePublico().contains("CASCO")),
				"evento público deve detalhar os reparos");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Salve o que puder")
						&& mensagem.texto().contains("reparou 3 ponto(s)")
						&& mensagem.texto().contains("CANHOES")),
				"mensagem privada deve detalhar os reparos");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Salve o que puder: reparou 3 ponto(s) de dano"),
				"projeção privada deve registrar a resolução");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void recusarNoPosVitoriaMantemCartaEDanos() {
		Partida partida = partidaCombate(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.SUCESSO_1));
		Carta carta = cartaOficial("CARTA-GLORIA-46");

		vencerCombateNaval(partida);
		assertNotNull(partida.decisaoPendente());

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.dano(J1, LocalImpacto.CASCO));
		assertEquals(1, partida.dano(J1, LocalImpacto.CANHOES));
		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertTrue(partida.preparacao().cartasGloria(J1).contains(carta),
				"recusar não consome a carta");
	}

	@Test
	void vitoriaNoAtaqueMercanteOfereceSalveOQuePuderEPermiteConcluirAntesDeGastarTudo() {
		Partida partida = FixtureFase09.partida(dadoRastreioSucessoNavegacaoSemSucessos(),
				FixtureFase09.CargaTeste.simples(4), FixtureFase09.CargaTeste.simples(4),
				FixtureFase09.CargaTeste.simples(4));
		Carta carta = cartaOficial("CARTA-GLORIA-46");
		partida.preparacao().adicionarCartaGloria(J1, carta);
		partida.preparacao().substituirNavio(J1, FixtureFase11.navio(4, 4, 3, 2, 4));
		definirDanos(partida, J1, LocalImpacto.CANHOES, 1);
		definirDanos(partida, J1, LocalImpacto.TRIPULACAO, 1);

		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, rastrear("MERCADOR-Z01")).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ataque mercante vencido deve oferecer Salve o que puder");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REPARO), decisao.id());
		assertTrue(decisao.opcoes().containsAll(List.of(Partida.OPCAO_NAO_USAR,
				"CANHOES", "TRIPULACAO")), decisao.opcoes().toString());

		resolver(partida, "CANHOES");
		assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES));
		assertNotNull(partida.decisaoPendente());
		resolver(partida, "CONCLUIR");

		assertNull(partida.decisaoPendente());
		assertEquals(0, partida.dano(J1, LocalImpacto.CANHOES));
		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertFalse(partida.preparacao().cartasGloria(J1).contains(carta));
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("reparou 1 ponto(s)")
						&& evento.detalhePublico().contains("CANHOES")),
				"evento deve registrar apenas o reparo efetivamente aplicado");
	}

	@Test
	void aoReceberCartaAbreJanelaImediataERecusarMantemCarta() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!"CARTA-GLORIA-46".equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		Partida partida = new Partida("M-SALVE-AO-RECEBER", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definirDanos(partida, J1, LocalImpacto.MASTROS, 2);

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		Carta carta = cartaOficial("CARTA-GLORIA-46");
		assertTrue(partida.preparacao().cartasGloria(J1).contains(carta),
				"carta comprada deve entrar na mão");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "ao receber a carta a janela deve abrir imediatamente");
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REPARO), decisao.id());
		assertTrue(decisao.descricao().contains("Salve o que puder"), decisao.descricao());
		assertTrue(decisao.opcoes().containsAll(List.of(Partida.OPCAO_NAO_USAR, "MASTROS")),
				decisao.opcoes().toString());
		assertFalse(decisao.opcoes().contains("CASCO"));

		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).contains(carta));
		assertEquals(2, partida.dano(J1, LocalImpacto.MASTROS));
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Salve o que puder")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
	}

	@Test
	void semDanoNaoAbreJanelaAoReceber() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			if (!"CARTA-GLORIA-46".equals(carta.id())) {
				preparacao.retirarCarta(TipoCarta.GLORIA, carta.id());
			}
		}
		Partida partida = new Partida("M-SALVE-SEM-DANO", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));

		assertTrue(partida.concederGloriaPublica(J1, MotivoGloria.COMBATE_VENCIDO));

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-46")));
	}

	@Test
	void usoDiretoForaDaJanelaRejeitaSemAlterarEstado() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-46"));
		definirDanos(partida, J1, LocalImpacto.CASCO, 2);
		partida.definirContextoUso(ContextoUso.COMBATE_NAVAL);
		ObjetoJson comando = ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", "CARTA-GLORIA-46")
				.build();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, comando));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Salve o que puder"), erro.getMessage());
		assertEquals(2, partida.dano(J1, LocalImpacto.CASCO));
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals("CARTA-GLORIA-46")));
		assertNull(partida.decisaoPendente());
	}
}
