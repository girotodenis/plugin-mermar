package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAjusteSucessosNavegacao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RajadaDeVento;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RajadaDeVentoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String OPCAO_ADICIONAR = "CARTA-GLORIA-34@"
			+ EfeitoAjusteSucessosNavegacao.TipoAjuste.ADICIONAR_SUCESSO_PROPRIO.name();
	private static final String OPCAO_REMOVER = "CARTA-GLORIA-34@"
			+ EfeitoAjusteSucessosNavegacao.TipoAjuste.REMOVER_SUCESSO_OPONENTE.name();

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

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao), "opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(FixtureFase11.responder(partida, opcao).aplicado());
	}

	/**
	 * Rodada 1 sem sucessos (sem impactos) e rodada 2 em que J2 foge vencendo a
	 * disputa (2 sucessos x 1 de J1): a fuga fica bloqueada pelos 1 sucesso de J1.
	 */
	private static FaceDado[] facesFugaBloqueadaPorUmSucesso() {
		return new FaceDado[] {
				// Rodada 1: J1 (3 dados) e J2 (2 dados) sem sucessos
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Rodada 2: J1 1 sucesso; J2 (fugindo) 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2,
				// Localização do impacto de J1 em J2 quando a fuga fica bloqueada: MASTROS
				FaceDado.DOIS };
	}

	private static Partida partidaFugaBloqueada(Carta cartaJ2) {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				facesFugaBloqueadaPorUmSucesso());
		if (cartaJ2 != null) {
			partida.preparacao().adicionarCartaGloria(J2, cartaJ2);
		}
		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ATIRAR", "FUGIR");
		return partida;
	}

	@Test
	void estrategiaDeclaraAjustesDeSucessosECancelamentoDeFugaNoMercante() {
		assertEquals(EfeitoAtaqueMercante.TipoCancelamento.FUGA, RajadaDeVento.INSTANCIA.tipoCancelamento());
		assertEquals(java.util.Set.of(EfeitoAjusteSucessosNavegacao.TipoAjuste.ADICIONAR_SUCESSO_PROPRIO,
				EfeitoAjusteSucessosNavegacao.TipoAjuste.REMOVER_SUCESSO_OPONENTE),
				RajadaDeVento.INSTANCIA.tiposAjuste());
		assertTrue(RajadaDeVento.INSTANCIA.podeAjustarEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(RajadaDeVento.INSTANCIA.podeAjustarEm(ContextoUso.ATAQUE_MERCANTE));
		assertFalse(RajadaDeVento.INSTANCIA.podeAjustarEm(ContextoUso.FORA_COMBATE));
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RAJADA_DE_VENTO, EfeitoAjusteSucessosNavegacao.class).isPresent());
		assertTrue(RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.RAJADA_DE_VENTO, EfeitoAtaqueMercante.class).isPresent());
	}

	@Test
	void removerUmSucessoDoOponenteConverteFugaBloqueadaEmFugaBemSucedida() {
		Partida partida = partidaFugaBloqueada(carta("CARTA-GLORIA-34"));
		Combate combate = partida.combateAtual().orElseThrow();

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS), decisao.id());
		assertEquals(J2, decisao.jogadorId());
		assertEquals(List.of(OPCAO_ADICIONAR, OPCAO_REMOVER, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Rajada de vento"), decisao.descricao());
		assertTrue(decisao.descricao().contains("você (J2): 2"), decisao.descricao());
		assertTrue(decisao.descricao().contains("oponente (J1): 1"), decisao.descricao());

		resolver(partida, OPCAO_REMOVER);

		assertEquals(0, combate.sucessosAjustados(J1), "sucesso do oponente removido");
		assertEquals(2, combate.sucessosAjustados(J2));
		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.FUGA, combate.desfecho());
		assertEquals(J2, combate.fugitivoId());
		Combate.ResultadoRodadaNaval rodada = combate.ultimaRodada();
		assertTrue(rodada.fugaBemSucedida(), "a fuga passa a ser bem-sucedida com o oponente sem sucessos");
		assertFalse(rodada.fugaBloqueada());
		assertEquals(2, rodada.disputa().sucessosVencedor());
		assertEquals(0, rodada.disputa().sucessosPerdedor());
		assertEquals(2, combate.rodadas().size(), "a rodada é resolvida uma única vez");
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty(), "carta consumida ao confirmar");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_AJUSTE_SUCESSOS_GLORIA".equals(evento.acao())
						&& evento.detalhePublico().contains("Rajada de vento")
						&& evento.detalhePublico().contains("removido")
						&& evento.detalhePublico().contains("1→0")),
				"evento público com a opção e os sucessos antes/depois");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Rajada de vento")
						&& mensagem.texto().contains("1→0")),
				"mensagem privada com os sucessos antes/depois");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains("Rajada de vento"),
				"resolução da carta registrada na visão privada");
		ObjetoJson testeAgressor = combate.paraJson().getObject("testeAgressor").orElseThrow();
		assertEquals(0, testeAgressor.getNumber("sucessos").orElseThrow().intValue());
		assertEquals(-1, testeAgressor.getNumber("ajusteSucessos").orElseThrow().intValue());
		ObjetoJson ultima = combate.paraJson().getObject("ultimaRodada").orElseThrow();
		assertTrue(ultima.getBoolean("fugaBemSucedida").orElse(false));
		assertEquals(2, ultima.getObject("disputa").orElseThrow()
				.getNumber("sucessosVencedor").orElseThrow().intValue());
		assertEquals(0, ultima.getObject("disputa").orElseThrow()
				.getNumber("sucessosPerdedor").orElseThrow().intValue());
	}

	@Test
	void adicionarUmSucessoProprioMantemFugaBloqueadaECombateContinua() {
		Partida partida = partidaFugaBloqueada(carta("CARTA-GLORIA-34"));
		Combate combate = partida.combateAtual().orElseThrow();
		assertTrue(partida.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS));

		resolver(partida, OPCAO_ADICIONAR);

		Combate.ResultadoRodadaNaval rodada = combate.ultimaRodada();
		assertEquals(3, rodada.disputa().sucessosVencedor(), "o sucesso próprio é adicionado à disputa");
		assertEquals(1, rodada.disputa().sucessosPerdedor());
		assertEquals(1, rodada.ajusteSucessosDefensor());
		assertEquals(0, rodada.ajusteSucessosAgressor());
		ObjetoJson testeDefensor = rodada.paraJson().getObject("testeDefensor").orElseThrow();
		assertEquals(3, testeDefensor.getNumber("sucessos").orElseThrow().intValue());
		assertFalse(combate.encerrado(), "com a fuga ainda bloqueada o combate continua");
		assertTrue(rodada.fugaBloqueada());
		assertFalse(rodada.fugaBemSucedida());
		assertEquals(3, combate.rodada());
		assertTrue(partida.preparacao().cartasGloria(J2).isEmpty(), "carta consumida ao confirmar");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_AJUSTE_SUCESSOS_GLORIA".equals(evento.acao())
						&& evento.detalhePublico().contains("adicionado")
						&& evento.detalhePublico().contains("2→3")),
				"evento público do sucesso próprio adicionado");
		Partida.DecisaoPendente proxima = partida.decisaoPendente();
		assertNotNull(proxima);
		assertTrue(proxima.id().startsWith("COMBATE_DECLARACAO_"), proxima.id());
		assertEquals(J1, proxima.jogadorId());
	}

	@Test
	void semCartaOuRecusaMantemResultadoOriginalEFluxoNormal() {
		Partida semCarta = partidaFugaBloqueada(null);
		Combate combateSemCarta = semCarta.combateAtual().orElseThrow();
		Partida.DecisaoPendente proximaSemCarta = semCarta.decisaoPendente();
		assertNotNull(proximaSemCarta);
		assertTrue(proximaSemCarta.id().startsWith("COMBATE_DECLARACAO_"), proximaSemCarta.id());
		assertTrue(proximaSemCarta.descricao().contains("rodada 3"), proximaSemCarta.descricao());
		assertTrue(combateSemCarta.ultimaRodada().fugaBloqueada());
		assertTrue(semCarta.eventos().stream()
				.noneMatch(evento -> "COMBATE_AJUSTE_SUCESSOS_GLORIA".equals(evento.acao())));

		Partida comRecusa = partidaFugaBloqueada(carta("CARTA-GLORIA-34"));
		Combate combateComRecusa = comRecusa.combateAtual().orElseThrow();
		assertTrue(comRecusa.decisaoPendente().id().startsWith(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS));
		resolver(comRecusa, Partida.OPCAO_NAO_USAR);

		Combate.ResultadoRodadaNaval rodadaRecusa = combateComRecusa.ultimaRodada();
		assertEquals(1, rodadaRecusa.disputa().sucessosPerdedor());
		assertEquals(2, rodadaRecusa.disputa().sucessosVencedor());
		assertEquals(0, rodadaRecusa.ajusteSucessosAgressor());
		assertEquals(0, rodadaRecusa.ajusteSucessosDefensor());
		assertTrue(rodadaRecusa.fugaBloqueada());
		assertEquals(1, comRecusa.preparacao().cartasGloria(J2).size(), "recusar não consome a carta");
		assertTrue(comRecusa.eventos().stream()
				.noneMatch(evento -> "COMBATE_AJUSTE_SUCESSOS_GLORIA".equals(evento.acao())));
		assertTrue(comRecusa.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				comRecusa.decisaoPendente().id());
	}

	@Test
	void semFugaDeclaradaNaoAbreJanelaNemConsomeCarta() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Rodada 1: ambos atiram e não há fuga
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS);
		partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-34"));
		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente proxima = partida.decisaoPendente();
		assertNotNull(proxima);
		assertTrue(proxima.id().startsWith("COMBATE_DECLARACAO_"), proxima.id());
		assertEquals(1, partida.preparacao().cartasGloria(J2).size(), "carta preservada fora da janela de fuga");
	}

	@Test
	void semSucessoDoOponenteAOpcaoDeRemoverNaoEOferecida() {
		Partida partida = partidaCombate(navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// Rodada 1 sem sucessos
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Rodada 2: J1 sem sucessos; J2 foge com 1 sucesso
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.SUCESSO_1, FaceDado.UM);
		partida.preparacao().adicionarCartaGloria(J2, carta("CARTA-GLORIA-34"));
		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		declarar(partida, "ATIRAR", "FUGIR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS), decisao.id());
		assertEquals(List.of(OPCAO_ADICIONAR, Partida.OPCAO_NAO_USAR), decisao.opcoes());
		assertEquals(J2, decisao.jogadorId());

		resolver(partida, Partida.OPCAO_NAO_USAR);

		Combate combate = partida.combateAtual().orElseThrow();
		assertTrue(combate.encerrado());
		assertEquals(Combate.Desfecho.FUGA, combate.desfecho());
		assertTrue(combate.ultimaRodada().fugaBemSucedida());
		assertEquals(1, partida.preparacao().cartasGloria(J2).size());
	}

	private static Partida partidaMercanteComFuga() {
		return FixtureFase09.partida(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.DOIS, FaceDado.TRES),
				new FixtureFase09.CargaTeste(2, 4, 0, 0, 0, 0, 0),
				FixtureFase09.CargaTeste.simples(3), FixtureFase09.CargaTeste.simples(4));
	}

	@Test
	void ataqueMercanteCancelaUmIconeDeFugaComCartaESemCartaNadaMuda() {
		Partida comCarta = partidaMercanteComFuga();
		comCarta.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-34"));
		comCarta.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(comCarta, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(comCarta, Partida.OPCAO_ATACAR_MERCANTE);

		Partida.DecisaoPendente janela = comCarta.decisaoPendente();
		assertNotNull(janela);
		assertTrue(janela.id().startsWith("MERCANTE_GLORIA_ICONES_"), janela.id());
		assertTrue(janela.opcoes().contains("CARTA-GLORIA-34@FUGA"), janela.opcoes().toString());
		resolver(comCarta, "CARTA-GLORIA-34@FUGA");

		assertTrue(comCarta.preparacao().cartasGloria(J1).isEmpty(), "carta consumida no ataque mercante");
		assertEquals(19, comCarta.ouro(J1), "cancelar a fuga permite receber o saque");
		assertTrue(comCarta.eventos().stream()
				.filter(evento -> "ATAQUE_MERCANTE".equals(evento.acao()))
				.anyMatch(evento -> evento.detalhePublico().contains("ignorados")
						&& evento.detalhePublico().contains("FUGA")),
				"resumo indica o ícone de fuga ignorado");

		Partida semCarta = partidaMercanteComFuga();
		semCarta.registrarMovimento(J1, "Z01", "");
		assertTrue(enviar(semCarta, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "MERCADOR-Z01").build()).aplicado());
		resolver(semCarta, Partida.OPCAO_ATACAR_MERCANTE);

		assertTrue(semCarta.decisaoPendente() == null, "sem carta não abre janela de ícones");
		assertEquals(10, semCarta.ouro(J1), "sem carta a fuga impede o saque e nada muda");
	}
}
