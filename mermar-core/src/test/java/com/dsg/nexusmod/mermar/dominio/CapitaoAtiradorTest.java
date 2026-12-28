package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.especialista.CapitaoAtirador;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoLocalImpactoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CapitaoAtiradorTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARTAS_69_70 = List.of("CARTA-GLORIA-69", "CARTA-GLORIA-70");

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

	private static void darCapitaoAtirador(Partida partida, String jogador, String cartaId) {
		Carta carta = carta(cartaId);
		partida.acessoEfeitos().definirEspecialistas(jogador,
				List.of(new Especialista(jogador, carta, carta.detalhes())));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static void resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static void declarar(Partida partida, String opcaoJ1, String opcaoJ2) {
		assertNotNull(partida.decisaoPendente());
		assertEquals(J1, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ1);
		assertNotNull(partida.decisaoPendente());
		assertEquals(J2, partida.decisaoPendente().jogadorId());
		FixtureFase11.responder(partida, opcaoJ2);
	}

	@Test
	void estrategiaRegistradaDeclaraRepeticaoDeLocalizacaoEmCanhoesEPuas() {
		assertTrue(RegistroEspecialistas.PADRAO.contem(TipoEspecialista.CAPITAO_ATIRADOR));
		EfeitoLocalImpactoEspecialista capacidade = RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.CAPITAO_ATIRADOR, EfeitoLocalImpactoEspecialista.class)
				.orElseThrow();
		assertTrue(capacidade.podeRepetirLocalImpactoEm(ContextoUso.COMBATE_NAVAL));
		assertFalse(capacidade.podeRepetirLocalImpactoEm(ContextoUso.ATAQUE_MERCANTE),
				"ataque mercante não possui dado de localização de impacto");
		assertFalse(capacidade.podeRepetirLocalImpactoEm(ContextoUso.COMBATE_TRIPULACAO));
		assertFalse(capacidade.podeRepetirLocalImpactoEm(ContextoUso.FORA_COMBATE));
		assertTrue(capacidade.aceitaPuas());
		assertEquals("Capitão atirador", capacidade.rotuloRepeticaoLocal());
		assertEquals(TipoEspecialista.CAPITAO_ATIRADOR, CapitaoAtirador.tipo());
		for (String id : CARTAS_69_70) {
			assertEquals(TipoEspecialista.CAPITAO_ATIRADOR, carta(id).detalhes().especialista(), id);
		}
	}

	@Test
	void acertoComCanhaoOfereceRepeticaoEAplicaNovaLocalizacaoNasDuasCopias() {
		for (String cartaId : CARTAS_69_70) {
			Partida partida = partidaCombate(
					navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
					// J1 (3 dados): 1 sucesso; J2 (2 dados): 0 sucessos -> J1 causa 1 impacto
					FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
					FaceDado.UM, FaceDado.DOIS,
					// Localização original do impacto: MASTROS
					FaceDado.DOIS,
					// Repetição pelo Capitão atirador: CANHOES
					FaceDado.QUATRO);
			darCapitaoAtirador(partida, J1, cartaId);

			partida.iniciarCombateNaval(J1, J2);
			declarar(partida, "ATIRAR", "ATIRAR");

			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, cartaId);
			assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL), decisao.id());
			assertEquals(J1, decisao.jogadorId(), cartaId + ": a repetição pertence ao atacante");
			assertEquals(List.of(EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO,
					Partida.OPCAO_NAO_USAR), decisao.opcoes());
			assertTrue(decisao.descricao().contains("Capitão atirador"), decisao.descricao());
			assertTrue(decisao.descricao().contains("acerto com canhões"), decisao.descricao());
			assertTrue(decisao.descricao().contains("Dado atual: Mastros"), decisao.descricao());
			assertTrue(decisao.descricao().contains("1 repetição por acerto"), decisao.descricao());
			assertFalse(partida.visaoPublicaPara(J2).paraJson().toString()
					.contains("repetir 1 dado de localização"),
					cartaId + ": descrição da decisão é privada do atacante");
			assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
					.contains("repetir 1 dado de localização"),
					cartaId + ": visão privada do atacante traz a decisão");

			resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

			assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS), cartaId + ": local original substituído");
			assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), cartaId + ": nova localização aplicada");
			List<Partida.ImpactoCombate> impactos = partida.impactosCombateAtual();
			assertEquals(1, impactos.size(), cartaId);
			assertEquals(LocalImpacto.CANHOES, impactos.get(0).localFinal(), cartaId);
			assertEquals(LocalImpacto.CANHOES, impactos.get(0).localRolado(), cartaId);
			assertEquals(FaceDado.QUATRO, impactos.get(0).faceLocalizacao(), cartaId);
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
							&& evento.detalhePublico().contains("Capitão atirador")
							&& evento.detalhePublico().contains("localização repetida")
							&& evento.detalhePublico().contains("Mastros → Canhões")),
					cartaId + ": evento público registra localização original e nova");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains("Capitão atirador")
							&& mensagem.texto().contains("Mastros → Canhões")),
					cartaId + ": mensagem privada registra localização original e nova");
			assertNotNull(partida.decisaoPendente(), cartaId);
			assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
					cartaId + ": sem nova oferta para o mesmo acerto: " + partida.decisaoPendente().id());
		}
	}

	@Test
	void multiplosImpactosPermitemUmaUnicaRepeticaoPorAcerto() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 2 sucessos; J2 (2 dados): 0 sucessos -> J1 causa 2 impactos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localizações: MASTROS e TRIPULACAO
				FaceDado.DOIS, FaceDado.TRES,
				// Repetição do primeiro impacto: CANHOES
				FaceDado.QUATRO);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL), decisao.id());
		assertTrue(decisao.descricao().contains("Dado atual: Mastros"), decisao.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), "primeiro impacto repetido");
		assertEquals(1, partida.dano(J2, LocalImpacto.TRIPULACAO), "segundo impacto aplicado sem nova oferta");
		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS), "local original substituído");
		assertEquals(1, partida.eventos().stream()
				.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count(),
				"apenas uma repetição para o mesmo acerto (disparo)");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"o segundo impacto não reabre a repetição: " + partida.decisaoPendente().id());
	}

	@Test
	void recusarPrimeiroImpactoPermiteRepetirORestanteDoMesmoAcertoAindaUmaVez() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS, FaceDado.TRES,
				FaceDado.QUATRO);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-70");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		assertTrue(partida.decisaoPendente().descricao().contains("Dado atual: Mastros"));
		resolver(partida, Partida.OPCAO_NAO_USAR);

		assertEquals(1, partida.dano(J2, LocalImpacto.MASTROS), "primeiro impacto mantido");
		Partida.DecisaoPendente segundo = partida.decisaoPendente();
		assertNotNull(segundo);
		assertTrue(segundo.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL),
				"o mesmo acerto ainda pode repetir no impacto seguinte: " + segundo.id());
		assertTrue(segundo.descricao().contains("Dado atual: Tripulação"), segundo.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), "segundo impacto repetido");
		assertEquals(0, partida.dano(J2, LocalImpacto.TRIPULACAO));
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void semAcertoNaoOfereceRepeticao() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				// J1 (3 dados): 0 sucessos; J2 (2 dados): 1 sucesso -> J2 causa 1 impacto
				FaceDado.UM, FaceDado.DOIS, FaceDado.TRES,
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Localização do impacto de J2 em J1: TRIPULACAO
				FaceDado.TRES);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				"J1 não acertou e J2 não possui o especialista: " + partida.decisaoPendente().id());
		assertEquals(1, partida.dano(J1, LocalImpacto.TRIPULACAO));
		assertEquals(0, partida.eventos().stream()
				.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count());
	}

	@Test
	void disparoDasPuasTambemOfereceRepeticaoDeLocalizacao() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 1, 1, 4),
				// Rodada 1: 0 sucessos dos dois lados -> sem impactos, avança para a rodada 2
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM,
				// Rodada 2 (J1 atira, J2 foge): localização do impacto de Puas: MASTROS
				FaceDado.DOIS,
				// Repetição pelo Capitão atirador: CANHOES
				FaceDado.QUATRO,
				// Navegação após as Puas: 0 sucessos
				FaceDado.UM, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.UM);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.PUAS);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		declarar(partida, "ATIRAR", "FUGIR");

		Partida.DecisaoPendente puas = partida.decisaoPendente();
		assertNotNull(puas);
		assertTrue(puas.id().startsWith("COMBATE_PUAS_"), puas.id());
		resolver(partida, Partida.OPCAO_USAR_PUAS);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("Capitão atirador"), decisao.descricao());
		assertTrue(decisao.descricao().contains("disparo das Puas"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Dado atual: Mastros"), decisao.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS), "localização de Puas substituída");
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES), "nova localização de Puas aplicada");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("disparo das Puas")
						&& evento.detalhePublico().contains("Mastros → Canhões")),
				"evento registra a repetição do disparo das Puas");
		assertNotNull(partida.decisaoPendente());
	}

	@Test
	void armasDeLongoAlcanceTambemDisparamUmaRepeticaoPorSalva() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 3, 4), navio(4, 4, 2, 1, 4),
				// Armas de longo alcance de J1 (3 dados): 2 sucessos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				// Localizações dos 2 impactos: MASTROS e TRIPULACAO
				FaceDado.DOIS, FaceDado.TRES,
				// Repetição do primeiro impacto: CANHOES
				FaceDado.QUATRO);
		FixtureFase11.definirModificacoes(partida, J1, TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-70");

		Combate combate = partida.iniciarCombateNaval(J1, J2);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("acerto com canhões"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Dado atual: Mastros"), decisao.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, combate.rodada(), "impactos antecedem a primeira rodada");
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));
		assertEquals(1, partida.dano(J2, LocalImpacto.TRIPULACAO));
		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS));
		assertEquals(1, partida.eventos().stream()
				.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count(),
				"uma repetição por salva de Armas de longo alcance");
		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void repeticaoQueGeraEscolhaDoAlvoAbreAJanelaDeLocalExistente() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização original: MASTROS
				FaceDado.DOIS,
				// Repetição com sucesso (caveira): escolha do alvo
				FaceDado.SUCESSO_1);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertNotNull(escolha);
		assertTrue(escolha.id().startsWith("COMBATE_LOCAL_"), escolha.id());
		assertEquals(J2, escolha.jogadorId(), "nova rolagem com sucesso dá a escolha do local ao alvo");
		assertEquals(LocalizacaoDano.locaisDeEscolha().stream().map(Enum::name).toList(),
				escolha.opcoes());

		resolver(partida, LocalImpacto.CARGA.name());

		assertEquals(1, partida.dano(J2, LocalImpacto.CARGA));
		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertEquals(LocalImpacto.CARGA, impacto.localFinal());
		assertTrue(impacto.escolhaDoAlvo());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())
						&& evento.detalhePublico().contains("Mastros → Caveira (escolha do alvo)")),
				"evento registra a rolagem com escolha do alvo");
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
	}

	@Test
	void repeticaoDeRolagemComEscolhaDoAlvoSubstituiPorLocalFixo() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 1, 4),
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localização original: sucesso (escolha do alvo)
				FaceDado.SUCESSO_1,
				// Repetição antes da escolha do alvo: CANHOES fixo
				FaceDado.QUATRO);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-70");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL),
				"a repetição é oferecida ao atacante antes da escolha do alvo: " + decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.descricao().contains("Dado atual: Caveira (escolha do alvo)"),
				decisao.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));
		Partida.ImpactoCombate impacto = partida.impactosCombateAtual().get(0);
		assertFalse(impacto.escolhaDoAlvo(), "a nova rolagem fixa substitui a escolha do alvo");
		assertEquals(LocalImpacto.CANHOES, impacto.localFinal());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void impactosGeradosPelaRecargaRapidaNaoGanhamNovaRepeticao() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 2, 4), navio(4, 4, 2, 1, 4),
				// J1 causa 2 impactos
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_1, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				// Localizações dos 2 impactos: MASTROS e TRIPULACAO
				FaceDado.DOIS, FaceDado.TRES,
				// Recarga rápida: 2 dados -> 1 sucesso
				FaceDado.SUCESSO_1, FaceDado.UM,
				// Nova localização do impacto da recarga: CANHOES
				FaceDado.QUATRO,
				// Repetição do primeiro impacto original: CARGA
				FaceDado.UM);
		partida.preparacao().adicionarCartaGloria(J1, carta("CARTA-GLORIA-28"));
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente recarga = partida.decisaoPendente();
		assertNotNull(recarga);
		assertTrue(recarga.id().startsWith(Partida.DECISAO_COMBATE_RECARGA_RAPIDA), recarga.id());
		resolver(partida, "CARTA-GLORIA-28@GERAR_IMPACTOS");

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL), decisao.id());
		assertTrue(decisao.descricao().contains("Dado atual: Mastros"), decisao.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CARGA), "impacto original repetido");
		assertEquals(1, partida.dano(J2, LocalImpacto.TRIPULACAO), "segundo impacto original aplicado");
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES),
				"impacto gerado pela recarga aplicado sem nova repetição");
		assertEquals(0, partida.dano(J2, LocalImpacto.MASTROS));
		assertEquals(1, partida.eventos().stream()
				.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count(),
				"a recarga rápida não cria novo acerto elegível à repetição");
		assertEquals(3, partida.impactosCombateAtual().size());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"),
				partida.decisaoPendente().id());
	}

	@Test
	void repeticaoVoltaADisponivelEmNovoAcertoDaRodadaSeguinte() {
		Partida partida = partidaCombate(
				navio(4, 2, 2, 1, 4), navio(4, 4, 2, 2, 4),
				// Rodada 1: J1 vence e causa 1 impacto; localização MASTROS; repetição CANHOES
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.DOIS, FaceDado.QUATRO,
				// Rodada 2: J1 vence e causa 1 impacto; localização TRIPULACAO; repetição CARGA
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.UM,
				FaceDado.UM, FaceDado.DOIS,
				FaceDado.TRES, FaceDado.UM);
		darCapitaoAtirador(partida, J1, "CARTA-GLORIA-69");

		partida.iniciarCombateNaval(J1, J2);
		declarar(partida, "ATIRAR", "ATIRAR");
		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);
		assertEquals(1, partida.dano(J2, LocalImpacto.CANHOES));

		assertNotNull(partida.decisaoPendente());
		assertTrue(partida.decisaoPendente().id().startsWith("COMBATE_DECLARACAO_"));
		declarar(partida, "ATIRAR", "ATIRAR");

		Partida.DecisaoPendente segundaRodada = partida.decisaoPendente();
		assertNotNull(segundaRodada);
		assertTrue(segundaRodada.id().startsWith(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL),
				"o novo acerto permite repetir novamente (não é por batalha): " + segundaRodada.id());
		assertEquals(J1, segundaRodada.jogadorId());
		assertTrue(segundaRodada.descricao().contains("Dado atual: Tripulação"),
				segundaRodada.descricao());

		resolver(partida, EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);

		assertEquals(1, partida.dano(J2, LocalImpacto.CARGA));
		assertEquals(0, partida.dano(J2, LocalImpacto.TRIPULACAO));
		assertEquals(2, partida.eventos().stream()
				.filter(evento -> "COMBATE_ESPECIALISTA".equals(evento.acao())).count());
	}
}
