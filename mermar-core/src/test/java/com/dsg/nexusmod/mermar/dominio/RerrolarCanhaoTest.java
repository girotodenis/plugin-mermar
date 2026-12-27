package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.combate.AmbienteCombateNaval;
import com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateNaval;
import com.dsg.nexusmod.mermar.dominio.combate.ImpactoPendente;
import com.dsg.nexusmod.mermar.dominio.combate.MaquinaCombateNaval;
import com.dsg.nexusmod.mermar.dominio.combate.PassoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RerrolarCanhao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RerrolarCanhaoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARTAS = List.of("CARTA-GLORIA-27", "CARTA-GLORIA-33",
			"CARTA-GLORIA-35");

	private static Carta carta(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Navio navio(int rigidez, int carga, int tripulacao, int canhoes, int manobrabilidade) {
		return FixtureFase11.navio(rigidez, carga, tripulacao, canhoes, manobrabilidade);
	}

	private static Partida partidaCombate(Navio j1, Navio j2, FaceDado... faces) {
		Partida partida = FixtureFase11.partida(Dado.comResultadosFixos(faces));
		FixtureFase11.definirNavios(partida, j1, j2);
		return partida;
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static TestePericia testeDe(Partida partida, String jogador) {
		return partida.testesPericia().stream()
				.filter(teste -> teste.jogadorId().equals(jogador) && teste.pericia() == Pericia.NAVEGACAO)
				.reduce((primeiro, segundo) -> segundo).orElseThrow();
	}

	@Test
	void estrategiaDeclaraRepeticaoTotalCancelamentoEForcaContraOponente() {
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.IMPACTO, RerrolarCanhao.INSTANCIA.tipoCancelamento());
		assertTrue(RerrolarCanhao.INSTANCIA.podeRerrolarEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(RerrolarCanhao.INSTANCIA.podeRerrolarEm(ContextoUso.ATAQUE_MERCANTE));
		assertTrue(RerrolarCanhao.INSTANCIA.exigeAcaoAtirar());
		assertTrue(RerrolarCanhao.INSTANCIA.repeteTodoOTeste());
		assertTrue(RerrolarCanhao.INSTANCIA.permiteForcarOponente());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RERROLAR_CANHAO, EfeitoCombate.class).isPresent());
		for (String id : CARTAS) {
			assertEquals(EfeitoCarta.RERROLAR_CANHAO, new Gloria(carta(id)).efeitoCodigo(), id);
		}
	}

	@Test
	void aoAtirarCadaCartaOfereceRepetirProprioTesteOuForcarOponente() {
		for (String id : CARTAS) {
			Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					FaceDado.UM, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.UM);
			Carta carta = carta(id);
			partida.preparacao().adicionarCartaGloria(J1, carta);
			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, id);
			assertTrue(janela.id().startsWith("COMBATE_GLORIA_NAVEGACAO_"), janela.id());
			assertEquals(J1, janela.jogadorId());
			assertTrue(janela.opcoes().containsAll(List.of(carta.id() + "@AGRESSOR",
					carta.id() + "@DEFENSOR", Partida.OPCAO_NAO_USAR)), id + ": " + janela.opcoes());
			assertTrue(janela.descricao().contains("Rerrolar canhão"), janela.descricao());
			assertTrue(janela.descricao().contains("oponente"), janela.descricao());
			resolver(partida, Partida.OPCAO_NAO_USAR);
		}
	}

	@Test
	void forcarOponenteRepeteTesteDefensorEConsomeCartaEmTodasAsCopias() {
		for (String id : CARTAS) {
			Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					// Rodada 1: J1 sem sucessos, J2 com 2 sucessos (causaria 1 impacto em J1)
					FaceDado.UM, FaceDado.UM, FaceDado.UM,
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
					// Repetição forçada do teste de J2: 2 dados sem sucesso
					FaceDado.UM, FaceDado.UM);
			Carta carta = carta(id);
			partida.preparacao().adicionarCartaGloria(J1, carta);
			Combate combate = partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			resolver(partida, carta.id() + "@DEFENSOR");

			Partida.DecisaoPendente dados = partida.decisaoPendente();
			assertNotNull(dados, id);
			assertTrue(dados.id().startsWith("COMBATE_GLORIA_DADOS_DEFENSOR_"), dados.id());
			assertEquals(J1, dados.jogadorId());
			assertTrue(dados.dadosSelecionaveis().isEmpty(),
					"Rerrolar canhão repete o teste inteiro, não dados individuais");
			assertTrue(dados.descricao().contains("Rerrolar canhão"), dados.descricao());
			assertTrue(dados.descricao().contains(J2), dados.descricao());
			resolver(partida, Partida.ACAO_USAR_CARTA_GLORIA);

			assertEquals(List.of(FaceDado.UM, FaceDado.UM), testeDe(partida, J2).rolagem().dados(), id);
			assertTrue(combate.rodadas().get(0).disputa().semVencedor(), id);
			assertEquals(0, combate.rodadas().get(0).impactosDefensor(), id);
			assertEquals(0, combate.rodadas().get(0).impactosAgressor(), id);
			assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), id);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_RERROLAGEM_GLORIA".equals(evento.acao())
							&& evento.detalhePublico().contains("Rerrolar canhão")
							&& evento.detalhePublico().contains(J2)),
					id + ": evento público deve registrar o alvo/teste repetido");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Rerrolar canhão")
							&& mensagem.texto().contains(J2)),
					id + ": mensagem privada deve registrar o alvo/teste repetido");
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("Rerrolar canhão"),
					"visão privada registra a resolução da carta");
			Partida.DecisaoPendente proxima = partida.decisaoPendente();
			assertNotNull(proxima, id);
			assertTrue(proxima.id().startsWith("COMBATE_DECLARACAO_"),
					"a carta consumida não é oferecida novamente: " + proxima.id());
		}
	}

	@Test
	void repetirProprioTesteRecalculaImpactosDaRodada() {
		for (String id : CARTAS) {
			Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					// Rodada 1: nenhum sucesso nos dois testes de Navegação
					FaceDado.UM, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.UM,
					// Repetição do próprio teste de J1: 3 sucessos
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.SUCESSO_1,
					// Localização do impacto de J1 em J2: MASTROS
					FaceDado.DOIS);
			Carta carta = carta(id);
			partida.preparacao().adicionarCartaGloria(J1, carta);
			Combate combate = partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			resolver(partida, carta.id() + "@AGRESSOR");

			Partida.DecisaoPendente dados = partida.decisaoPendente();
			assertNotNull(dados, id);
			assertTrue(dados.id().startsWith("COMBATE_GLORIA_DADOS_AGRESSOR_"), dados.id());
			assertTrue(dados.descricao().contains("Rerrolar canhão"), dados.descricao());
			assertTrue(dados.descricao().contains("seu teste"), dados.descricao());
			resolver(partida, Partida.ACAO_USAR_CARTA_GLORIA);

			assertEquals(J1, combate.rodadas().get(0).disputa().vencedorId(), id);
			assertEquals(1, combate.rodadas().get(0).impactosAgressor(), id);
			assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), id);
			assertEquals(0, partida.dano(J1, LocalImpacto.MASTROS), id);
			assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), id);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_RERROLAGEM_GLORIA".equals(evento.acao())
							&& evento.detalhePublico().contains("Rerrolar canhão")
							&& evento.detalhePublico().contains("próprio")),
					id + ": evento público deve registrar a repetição do próprio teste");
		}
	}

	@Test
	void portadorQueNaoDeclarouAtirarSoPodeRepetirTesteDeQuemAtirou() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				// Rodada 2: J1 foge e J2 atira
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM);
		Carta carta = carta("CARTA-GLORIA-27");
		partida.preparacao().adicionarCartaGloria(J1, carta);
		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		resolver(partida, Partida.OPCAO_NAO_USAR);

		declarar(partida, "FUGIR", "ATIRAR");

		Partida.DecisaoPendente janela = partida.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("COMBATE_GLORIA_NAVEGACAO_"), janela.id());
		assertTrue(janela.opcoes().contains(carta.id() + "@DEFENSOR"), janela.opcoes().toString());
		assertFalse(janela.opcoes().contains(carta.id() + "@AGRESSOR"),
				"o portador que não atirou não repete o próprio teste: " + janela.opcoes());
		resolver(partida, Partida.OPCAO_NAO_USAR);
		assertTrue(partida.preparacao().cartasGloria(J1).contains(carta),
				"recusar não consome a carta");
	}

	@Test
	void ataqueMercanteCancelaUmIconeDeImpactoComQualquerCopia() {
		for (String id : CARTAS) {
			Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
					FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
					new FixtureFase09.CargaTeste(2, 2, 0, 0, 2, 0, 0),
					FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
			Carta carta = carta(id);
			partida.preparacao().adicionarCartaGloria(J1, carta);
			partida.registrarMovimento(J1, "Z01", "");
			assertTrue(enviar(partida, J1, ObjetoJson.builder()
					.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
			resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

			Partida.DecisaoPendente janela = partida.decisaoPendente();
			assertNotNull(janela, id);
			assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
			assertTrue(janela.opcoes().contains(carta.id() + "@MASTROS"), janela.opcoes().toString());

			resolver(partida, carta.id() + "@MASTROS");

			assertEquals(1, partida.dano(J1, LocalImpacto.MASTROS), id + ": um de dois ícones ignorado");
			assertEquals(0, partida.dano(J1, LocalImpacto.CASCO), id);
			assertTrue(partida.preparacao().cartasGloria(J1).isEmpty(), id + ": carta consumida");
			Partida.Evento evento = partida.eventos().stream()
					.filter(item -> "ATAQUE_MERCANTE".equals(item.acao()))
					.reduce((anterior, atual) -> atual).orElseThrow();
			assertTrue(evento.detalhePublico().contains("ícones ignorados: MASTROS"),
					evento.detalhePublico());
		}
	}

	@Test
	void ataqueMercanteSemRerrolarCanhaoSegueFluxoNormal() {
		Partida partida = FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 2, 0, 0, 2, 0, 0),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
		partida.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(partida, Partida.OPCAO_ATACAR_MERCANTE);

		assertTrue(partida.decisaoPendente() == null
				|| !partida.decisaoPendente().id().startsWith("MERCANTE_GLORIA_ICONES_"),
				"sem carta, a janela de ícones de glória não é aberta");
		assertEquals(2, partida.dano(J1, LocalImpacto.MASTROS), "todos os ícones de impacto aplicados");
	}

	@Test
	void imunidadeDeEspecialistaPreparadaBloqueiaForcarOponenteEPreservaPropriaRepeticao() {
		ImunidadeEfeitoEspecialista mestreAtiradorSimulado = () -> Set.of(EfeitoCarta.RERROLAR_CANHAO);
		assertTrue(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(mestreAtiradorSimulado),
				EfeitoCarta.RERROLAR_CANHAO));
		assertFalse(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(mestreAtiradorSimulado),
				EfeitoCarta.RERROLAR_NAVEGACAO));
		assertFalse(ImunidadeEfeitoEspecialista.algumaImuneA(List.of(), EfeitoCarta.RERROLAR_CANHAO));

		List<String> semImunidade = opcoesGloriaNavegacao(false);
		assertTrue(semImunidade.contains("CARTA-GLORIA-27@AGRESSOR"), semImunidade.toString());
		assertTrue(semImunidade.contains("CARTA-GLORIA-27@DEFENSOR"), semImunidade.toString());

		List<String> comImunidade = opcoesGloriaNavegacao(true);
		assertTrue(comImunidade.contains("CARTA-GLORIA-27@AGRESSOR"),
				"a repetição do próprio teste segue permitida: " + comImunidade);
		assertFalse(comImunidade.contains("CARTA-GLORIA-27@DEFENSOR"),
				"opção de forçar o oponente imune deve ser bloqueada: " + comImunidade);
		assertTrue(comImunidade.contains(Partida.OPCAO_NAO_USAR));
	}

	private static List<String> opcoesGloriaNavegacao(boolean oponenteImune) {
		Combate combate = new Combate(J1, J2);
		combate.declarar(J1, Combate.Acao.ATIRAR);
		combate.declarar(J2, Combate.Acao.ATIRAR);
		Dado dado = Dado.comResultadosFixos(FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM);
		MaquinaCombateNaval maquina = new MaquinaCombateNaval(new EstadoCombateNaval(),
				new AmbienteFake(dado, oponenteImune));
		maquina.iniciar(combate);
		Optional<PassoCombate> passo = maquina.avancar();
		assertTrue(passo.isPresent(), "esperava pedido de decisão");
		assertTrue(passo.get() instanceof PassoCombate.PedidoDecisaoGloriaNavegacao, passo.get().toString());
		PassoCombate.PedidoDecisaoGloriaNavegacao pedido =
				(PassoCombate.PedidoDecisaoGloriaNavegacao) passo.get();
		assertEquals(J1, pedido.jogadorId());
		return pedido.opcoes();
	}

	private static final class AmbienteFake implements AmbienteCombateNaval {

		private final Dado dado;
		private final boolean oponenteImune;
		private final Combate.CombatenteNaval j1 = new Combate.CombatenteNaval(J1, 3, 4, 1, 2, false);
		private final Combate.CombatenteNaval j2 = new Combate.CombatenteNaval(J2, 2, 4, 1, 2, false);
		private int proximoTeste;

		AmbienteFake(Dado dado, boolean oponenteImune) {
			this.dado = dado;
			this.oponenteImune = oponenteImune;
		}

		@Override
		public boolean ehJogador(String participanteId) {
			return J1.equals(participanteId) || J2.equals(participanteId);
		}

		@Override
		public boolean localDestruido(String participanteId, LocalImpacto local) {
			return false;
		}

		@Override
		public int aplicarDano(String participanteId, LocalImpacto local) {
			return 0;
		}

		@Override
		public boolean alvoEhPirata(String participanteId) {
			return false;
		}

		@Override
		public int tripulacaoAtualParticipante(String participanteId) {
			return 2;
		}

		@Override
		public Combate.CombatenteNaval estadoNaval(String participanteId) {
			return J1.equals(participanteId) ? j1 : j2;
		}

		@Override
		public List<String> armasDe(String jogadorId) {
			return List.of();
		}

		@Override
		public Optional<ArmasEspeciais.Tipo> tipoArmaEspecial(String armaId) {
			return Optional.empty();
		}

		@Override
		public boolean possuiPuas(String jogadorId) {
			return false;
		}

		@Override
		public Dado dado() {
			return dado;
		}

		@Override
		public String proximoTesteId() {
			return "T" + (++proximoTeste);
		}

		@Override
		public void registrarTestePericia(TestePericia teste) {
		}

		@Override
		public List<String> cartasGloriaRerrolarNavegacao(String jogadorId) {
			return J1.equals(jogadorId) ? List.of("CARTA-GLORIA-27") : List.of();
		}

		@Override
		public boolean cartaGloriaExigeAtirar(String jogadorId, String cartaId) {
			return true;
		}

		@Override
		public boolean cartaGloriaPodeRepetirTesteDoOponente(String jogadorId, String cartaId, String alvoId) {
			return !oponenteImune;
		}

		@Override
		public boolean cascoReforcadoAtivo(String participanteId) {
			return false;
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeProvisoria(String jogadorId, String codigo) {
			return Optional.empty();
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeMudarLocalImpacto(String jogadorId) {
			return Optional.empty();
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeEvitarImpactoCanhaoPirata(String jogadorId,
				String oponenteId) {
			return Optional.empty();
		}

		@Override
		public int usosHabilidadeCombate(String jogadorId, HabilidadeCapitao habilidade) {
			return 0;
		}

		@Override
		public void registrarEventoCombate(String atorId, String acao, String detalhe) {
		}

		@Override
		public void registrarImpactoResolvido(ImpactoPendente impacto, LocalImpacto localFinal,
				boolean redirecionadoCasco, boolean anulado, boolean absorvido) {
		}

		@Override
		public void iniciarCombateTripulacaoPorAbordagem(String abordadorId, String alvoId) {
		}
	}
}
