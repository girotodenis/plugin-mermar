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

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoReacaoTesteEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.Observador;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Neblina;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ObservadorTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String CARTA_67 = "CARTA-GLORIA-67";
	private static final String CARTA_68 = "CARTA-GLORIA-68";
	private static final String CARTA_06 = "CARTA-GLORIA-06";
	private static final String CARTA_NEBLINA = "CARTA-GLORIA-12";
	private static final String CARTA_ESCOLTA = "CARTA-GLORIA-13";
	private static final String NPC_ESCOLTA = "NPC-NAV";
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

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Especialista especialista(String jogador, String cartaId) {
		Carta carta = carta(cartaId);
		return new Especialista(jogador, carta, carta.detalhes());
	}

	private static Partida partidaOficial(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-OBSERVADOR", List.of(J1, J2), preparacao, dado);
	}

	private static void esvaziarBaralhoGloria(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
	}

	private static Partida partidaComEspecialista(String cartaEspecialista, Dado dado, String... cartasGloria) {
		Partida partida = partidaOficial(dado);
		esvaziarBaralhoGloria(partida);
		partida.acessoEfeitos().definirEspecialistas(J1,
				List.of(especialista(J1, cartaEspecialista)));
		for (String cartaId : cartasGloria) {
			partida.preparacao().adicionarCartaGloria(J1, carta(cartaId));
		}
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		return partida;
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

	private static ObjetoJson rastrear(String alvo) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null) {
			builder.put("alvo", alvo);
		}
		return builder.build();
	}

	private static Dado dadoFalhaDepoisSucesso(int dadosRastreio) {
		int[] chamadas = { 0 };
		return Dado.comSorteio(() -> {
			chamadas[0]++;
			return chamadas[0] <= dadosRastreio ? FaceDado.UM : FaceDado.SUCESSO_1;
		});
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static Partida partidaCombate(Dado dado) {
		Partida partida = FixtureFase11.partida(dado);
		FixtureFase11.definirNavios(partida, navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4));
		return partida;
	}

	private static void darEspecialista(Partida partida, String jogador, String cartaEspecialista) {
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(especialista(jogador, cartaEspecialista)));
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		FixtureFase11.adicionarEstado(partida, jogador,
				ObjetoJson.builder().put("ouro", BigDecimal.valueOf(ouro)).build());
	}

	@Test
	void estrategiaRegistradaDeclaraReacaoDeRastrearEImunidades() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.OBSERVADOR));
		EfeitoReacaoTesteEspecialista reacao = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.OBSERVADOR, EfeitoReacaoTesteEspecialista.class).orElseThrow();
		ImunidadeEfeitoEspecialista imunidade = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.OBSERVADOR, ImunidadeEfeitoEspecialista.class).orElseThrow();
		assertEquals(Set.of(Pericia.RASTREAR), reacao.periciasReagidas());
		assertEquals("Observador", reacao.rotuloReacao());
		assertEquals(1, reacao.dadosRepetidos(null, J1, especialista(J1, CARTA_67)));
		assertEquals(1, reacao.dadosRepetidos(null, J1, especialista(J1, CARTA_68)));
		assertEquals(Set.of(EfeitoCarta.NEBLINA, EfeitoCarta.ESCOLTA), imunidade.efeitosImunizados());
		assertEquals("Observador", imunidade.rotuloImunidade());
		assertEquals(TipoEspecialista.OBSERVADOR, Observador.tipo());
		for (String id : List.of(CARTA_67, CARTA_68)) {
			assertEquals(TipoEspecialista.OBSERVADOR, carta(id).detalhes().especialista(), id);
		}
	}

	@Test
	void rastreioComObservadorOfereceRepetirUmDadoAntesDeExploracaoHabil() {
		for (String cartaEspecialista : List.of(CARTA_67, CARTA_68)) {
			Partida modelo = partidaComEspecialista(cartaEspecialista, Dado.comSorteio(() -> FaceDado.UM));
			int dadosRastreio = modelo.preparacao().capitao(J1).valor(Pericia.RASTREAR);
			assertTrue(dadosRastreio >= 1, "capitão deve ter ao menos 1 dado de Rastrear");
			Partida partida = partidaComEspecialista(cartaEspecialista, dadoFalhaDepoisSucesso(dadosRastreio),
					CARTA_06);
			String opcaoRepetir = EfeitoReacaoTesteEspecialista.opcaoRepetirDado("Observador", 0);

			Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear(null));

			assertTrue(rastreio.aplicado());
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaEspecialista);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO), decisao.id());
			assertEquals(J1, decisao.jogadorId());
			assertTrue(decisao.opcoes().contains(opcaoRepetir), decisao.opcoes().toString());
			assertTrue(decisao.opcoes().contains(EfeitoReacaoTesteEspecialista.OPCAO_NAO_USAR));
			assertTrue(decisao.opcoes().stream()
					.noneMatch(opcao -> opcao.startsWith("USAR") || opcao.startsWith("NAO_USAR_USAR")),
					"decisão do especialista não usa opções de carta");
			assertTrue(decisao.descricao().contains("Observador"), decisao.descricao());
			assertTrue(decisao.descricao().contains("Repetir 1 dado (Observador)"), decisao.descricao());
			assertTrue(decisao.descricao().contains("1 dado por teste"), decisao.descricao());
			assertTrue(decisao.descricao().contains("Rastrear"), decisao.descricao());
			assertTrue(decisao.dadosSelecionaveis().isEmpty());
			assertFalse(partida.visaoPublicaPara(J2).paraJson().toString()
					.contains("Repetir 1 dado (Observador)"),
					cartaEspecialista + ": a oferta do especialista é privada do dono");
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
					.contains("Repetir 1 dado (Observador)"));
			assertEquals(1, partida.testesPericia().size());
			TestePericia original = partida.testesPericia().get(0);
			assertFalse(original.sucesso());
			assertEquals(0, original.sucessos());
			assertTrue(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(CARTA_06)),
					"Exploração hábil permanece na mão até a decisão do especialista");
			assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
					partida.visaoPublicaPara(J2).paraJson().get("eventos"),
					"eventos públicos devem ser iguais entre jogadores");

			resolver(partida, opcaoRepetir);

			assertNull(partida.decisaoPendente(), "sucesso após a repetição dispensa Exploração hábil");
			assertEquals(1, partida.testesPericia().size(), "a repetição aplica sobre o teste existente");
			TestePericia repetido = partida.testesPericia().get(0);
			assertEquals(original.id(), repetido.id());
			assertTrue(repetido.sucesso());
			assertEquals(1, repetido.sucessos());
			assertTrue(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(CARTA_06)),
					"Exploração hábil permanece na mão quando o teste fica bem-sucedido");
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "ESPECIALISTA".equals(evento.acao())
							&& evento.detalhePublico().contains("Observador")
							&& evento.detalhePublico().contains("dado 1")
							&& evento.detalhePublico().contains("FALHA → SUCESSO")),
					"evento público registra a repetição do dado");
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> Partida.ACAO_RASTREAR.equals(evento.acao())
							&& evento.detalhePublico().contains("resultado SUCESSO")),
					"evento público registra o rastreio atualizado");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Observador")
							&& mensagem.texto().contains("dado 1")),
					"mensagem privada registra a repetição");
			assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
					partida.visaoPublicaPara(J2).paraJson().get("eventos"),
					"eventos públicos devem ser iguais entre jogadores");
		}
	}

	@Test
	void rastreioComObservadorQueAindaFalhaOfereceExploracaoHabilDepois() {
		Partida partida = partidaComEspecialista(CARTA_67, Dado.comSorteio(() -> FaceDado.UM), CARTA_06);
		String opcaoRepetir = EfeitoReacaoTesteEspecialista.opcaoRepetirDado("Observador", 0);

		enviar(partida, J1, rastrear(null));
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO));

		resolver(partida, opcaoRepetir);

		Partida.DecisaoPendente gloria = partida.decisaoPendente();
		assertNotNull(gloria, "falha após a repetição deve oferecer Exploração hábil");
		assertTrue(gloria.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), gloria.id());
		TestePericia teste = partida.testesPericia().get(0);
		assertFalse(teste.sucesso(), "repetição ainda falhou");
		assertEquals(0, teste.sucessos());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_06)),
				"Exploração hábil permanece na mão até a decisão dela");

		resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

		assertTrue(partida.testesPericia().get(0).sucesso());
		assertEquals(1, partida.testesPericia().get(0).sucessos());
		assertEquals(1, partida.testesPericia().size());
	}

	@Test
	void recusarRepeticaoMantemResultadoESegueFluxo() {
		Partida partida = partidaComEspecialista(CARTA_68, Dado.comSorteio(() -> FaceDado.UM), CARTA_06);
		enviar(partida, J1, rastrear(null));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO));

		resolver(partida, EfeitoReacaoTesteEspecialista.OPCAO_NAO_USAR);

		Partida.DecisaoPendente gloria = partida.decisaoPendente();
		assertNotNull(gloria, "recusa mantém a falha e oferece Exploração hábil");
		assertTrue(gloria.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), gloria.id());
		assertFalse(partida.testesPericia().get(0).sucesso());
		assertEquals(0, partida.testesPericia().get(0).sucessos());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Observador")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_06)),
				"recusar não consome Exploração hábil");
	}

	@Test
	void rastreioSemObservadorNaoOfereceReacaoDeEspecialista() {
		Partida partida = partidaOficial(Dado.comSorteio(() -> FaceDado.UM));
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(J1, carta(CARTA_06));
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");

		enviar(partida, J1, rastrear(null));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), decisao.id());
	}

	@Test
	void observadorNaoReageForaDeRastrearNemAlteraEstado() {
		Partida partida = FixtureFase07.partida(Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM));
		darEspecialista(partida, J1, CARTA_67);
		partida.definirEstadoPrivado(J1, ObjetoJson.builder()
				.put("tripulacaoAtual", BigDecimal.ZERO)
				.put("ouro", BigDecimal.valueOf(10))
				.build());

		Partida.ResultadoComando recrutou = enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build());

		assertTrue(recrutou.aplicado());
		assertNull(partida.decisaoPendente(), "Observador não reage a teste de Liderança");
		assertEquals(1, partida.testesPericia().size());
		assertEquals(Pericia.LIDERANCA, partida.testesPericia().get(0).pericia());
		assertTrue(partida.testesPericia().get(0).sucesso());
		assertEquals(2, partida.tripulacaoAtual(J1));
		assertEquals(10, partida.ouro(J1));
	}

	@Test
	void neblinaContraOponenteComObservadorEBloqueadaPorInteiro() {
		for (String cartaEspecialista : List.of(CARTA_67, CARTA_68)) {
			Partida partida = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
			darEspecialista(partida, J1, cartaEspecialista);
			Carta neblina = carta(CARTA_NEBLINA);
			partida.preparacao().adicionarCartaGloria(J2, neblina);

			partida.iniciarCombateNaval(J1, J2);

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaEspecialista);
			assertFalse(decisao.id().startsWith("COMBATE_INICIO_GLORIA_"),
					cartaEspecialista + ": Neblina não deve ser oferecida contra imune: " + decisao.id());
			assertTrue(decisao.id().startsWith("COMBATE_DECLARACAO_"), decisao.id());
			assertTrue(partida.preparacao().cartasGloria(J2).contains(neblina), "carta permanece na mão");
			assertFalse(partida.visaoPublicaPara(J1).paraJson().toString()
					.contains("protecoesInicioCombate"));
			assertTrue(partida.eventos().stream()
					.noneMatch(evento -> "COMBATE_INICIO_GLORIA".equals(evento.acao())),
					"Neblina bloqueada não registra uso público");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Neblina: bloqueada")
							&& mensagem.texto().contains("Observador")),
					"dono da Neblina vê o motivo legível");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Imune por Observador")
							&& mensagem.texto().contains("Neblina de J2 bloqueada")),
					"jogador imune vê o aviso de imunidade");
			assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
					partida.visaoPublicaPara(J2).paraJson().get("eventos"),
					"visão pública igual entre jogadores");
		}
	}

	@Test
	void neblinaSemObservadorContinuaNormalEUsarContraImuneERejeitado() {
		Partida semObservador = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
		Carta neblina = carta(CARTA_NEBLINA);
		semObservador.preparacao().adicionarCartaGloria(J2, neblina);
		semObservador.iniciarCombateNaval(J1, J2);
		Partida.DecisaoPendente normal = semObservador.decisaoPendente();
		assertNotNull(normal);
		assertTrue(normal.id().startsWith("COMBATE_INICIO_GLORIA_"), normal.id());
		assertEquals(J2, normal.jogadorId());

		Partida comObservador = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
		darEspecialista(comObservador, J1, CARTA_67);
		comObservador.preparacao().adicionarCartaGloria(J2, neblina);
		comObservador.iniciarCombateNaval(J1, J2);
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(comObservador);
		Gloria gloria = new Gloria(neblina);
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> Neblina.INSTANCIA.aplicar(contexto, J2, 1L, gloria));
		assertEquals(RegraJogoException.ALVO_INVALIDO, erro.codigo());
		assertTrue(erro.getMessage().contains("imune"), erro.getMessage());
		assertTrue(erro.getMessage().contains("Observador"), erro.getMessage());
		assertTrue(comObservador.preparacao().cartasGloria(J2).contains(neblina));
	}

	@Test
	void escoltaContraOponenteComObservadorExibeMotivoENaoAplica() {
		for (String cartaEspecialista : List.of(CARTA_67, CARTA_68)) {
			Partida partida = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
			darEspecialista(partida, J2, cartaEspecialista);
			definirOuro(partida, J1, 10);
			partida.registrarMovimento(J1, "Z01", "");
			partida.inserirNpc(new Npc(NPC_ESCOLTA, "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
					TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z01", false));
			Carta escolta = carta(CARTA_ESCOLTA);
			partida.preparacao().adicionarCartaGloria(J1, escolta);

			partida.iniciarCombateNaval(J1, J2);

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaEspecialista);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA), decisao.id());
			assertEquals(J1, decisao.jogadorId());
			String opcaoIndisponivel = CARTA_ESCOLTA + "@"
					+ com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL;
			assertTrue(decisao.opcoes().contains(opcaoIndisponivel), decisao.opcoes().toString());
			assertFalse(decisao.opcoes().stream().anyMatch(opcao -> opcao.contains("@LUTAR@")),
					"Escolta não pode ser oferecida contra imune");
			String motivo = decisao.opcoesIndisponiveis().get(opcaoIndisponivel);
			assertNotNull(motivo, "motivo da opção desabilitada");
			assertTrue(motivo.contains("imune"), motivo);
			assertTrue(motivo.contains("Observador"), motivo);
			assertTrue(decisao.descricao().contains("indisponível"), decisao.descricao());
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Imune por Observador")
							&& mensagem.texto().contains("Escolta de J1 bloqueada")),
					"jogador imune vê o aviso de imunidade");

			FixtureFase11.responder(partida, opcaoIndisponivel);

			assertEquals(10, partida.ouro(J1), "rejeição não debita ouro");
			assertTrue(partida.preparacao().cartasGloria(J1).contains(escolta), "carta mantida na mão");
			assertNotNull(partida.decisaoPendente());
			assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
					partida.decisaoPendente().id());
			assertTrue(partida.eventos().stream()
					.noneMatch(evento -> "COMBATE_ESCOLTA".equals(evento.acao())),
					"Escolta bloqueada não é registrada como usada");
			assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
					partida.visaoPublicaPara(J2).paraJson().get("eventos"),
					"visão pública igual entre jogadores");
		}
	}

	@Test
	void escoltaSemObservadorContinuaNormal() {
		Partida partida = partidaCombate(Dado.comSorteio(() -> FaceDado.UM));
		definirOuro(partida, J1, 10);
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(new Npc(NPC_ESCOLTA, "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z01", false));
		partida.preparacao().adicionarCartaGloria(J1, carta(CARTA_ESCOLTA));

		partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESCOLTA), decisao.id());
		assertTrue(decisao.opcoes().contains(CARTA_ESCOLTA + "@LUTAR@" + NPC_ESCOLTA),
				decisao.opcoes().toString());
		assertTrue(decisao.opcoesIndisponiveis().isEmpty());
	}
}
