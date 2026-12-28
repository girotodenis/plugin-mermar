package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoAcaoPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.BrindemRapazes;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class BrindemRapazesTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String CARTA = "CARTA-GLORIA-15";
	private static final String CARTA_ALVO_1 = "CARTA-GLORIA-12";
	private static final String CARTA_ALVO_2 = "CARTA-GLORIA-16";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Carta cartaBrindem() {
		return cartaOficial(CARTA);
	}

	private static Partida partida(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-BRINDEM", List.of(J1, J2), preparacao, dado);
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void darCartaAoDono(Partida partida) {
		partida.preparacao().adicionarCartaGloria(J2, cartaBrindem());
	}

	private static void darCartasAoAlvo(Partida partida) {
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_ALVO_1));
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA_ALVO_2));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson abrirPorto() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PORTO).build();
	}

	private static ObjetoJson resolver(String decisaoId, String opcao) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisaoId)
				.put("opcao", opcao)
				.build();
	}

	private static Partida.ResultadoComando resolver(Partida partida, String jogador, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertEquals(jogador, decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, jogador, resolver(decisao.id(), opcao));
	}

	private static Partida cenarioFalha(boolean cartasNoAlvo) {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		posicionarNoPorto(partida, J1, "P01");
		darCartaAoDono(partida);
		if (cartasNoAlvo) {
			darCartasAoAlvo(partida);
		}
		return partida;
	}

	private static Partida cenarioSucesso(boolean cartasNoAlvo) {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		posicionarNoPorto(partida, J1, "P01");
		darCartaAoDono(partida);
		if (cartasNoAlvo) {
			darCartasAoAlvo(partida);
		}
		return partida;
	}

	private static boolean cartaNaMao(Partida partida, String jogador, String cartaId) {
		return partida.preparacao().cartasGloria(jogador).stream()
				.anyMatch(carta -> carta.id().equals(cartaId));
	}

	@Test
	void capacidadeRegistradaReageAOutroJogador() {
		EfeitoReacaoAcaoPorto capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.BRINDEM_RAPAZES, EfeitoReacaoAcaoPorto.class).orElseThrow();
		assertTrue(capacidade == BrindemRapazes.INSTANCIA);
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(cenarioSucesso(true));
		assertTrue(capacidade.reageA(contexto, J2, J1, new Gloria(cartaBrindem())));
		assertFalse(capacidade.reageA(contexto, J2, J2, new Gloria(cartaBrindem())));
	}

	@Test
	void usoDiretoRejeitadoComJanelaInvalidaEMantemCarta() {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		partida.preparacao().adicionarCartaGloria(J1, cartaBrindem());

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Brindem rapazes"), erro.getMessage());
		assertTrue(erro.getMessage().contains("ação de porto"), erro.getMessage());
		assertTrue(cartaNaMao(partida, J1, CARTA), "uso direto rejeitado mantém a carta");
		assertNull(partida.decisaoPendente());
		assertTrue(partida.testesPericia().isEmpty());
	}

	@Test
	void outroJogadorEscolheAcaoDePortoDonoUsaCartaEMiraFalha() {
		Partida partida = cenarioFalha(true);
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();
		int cartasAlvoAntes = partida.preparacao().cartasGloria(J1).size();

		Partida.ResultadoComando abertura = enviar(partida, J1, abrirPorto());

		assertTrue(abertura.aplicado());
		assertTrue(abertura.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto já foi escolhida");
		assertEquals(2, partida.acoesRestantes(), "abrir a ação de porto consome 1 ação");
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO), oferta.id());
		assertEquals(J2, oferta.jogadorId(), "o dono da carta escolhe se usa a carta em J1");
		assertEquals(List.of(EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR, EfeitoReacaoAcaoPorto.OPCAO_USAR),
				oferta.opcoes());
		assertTrue(oferta.descricao().contains("Brindem rapazes"), oferta.descricao());
		assertTrue(oferta.descricao().contains(J1), oferta.descricao());
		assertTrue(oferta.descricao().contains("Liderança"), oferta.descricao());
		assertTrue(oferta.descricao().contains("tripulação"), oferta.descricao());
		assertTrue(oferta.descricao().contains("carta de glória"), oferta.descricao());
		assertFalse(oferta.descricao().contains(CARTA), "descrição não mostra código cru da carta");
		assertTrue(partida.testesPericia().isEmpty(), "o teste ocorre só quando o dono usa a carta");

		Partida.ResultadoComando usou = resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertNull(partida.decisaoPendente(), "Brindem rapazes não abre escolha adicional");
		assertFalse(cartaNaMao(partida, J2, CARTA), "usar a carta consome a carta do dono");
		assertEquals(descarteAntes + 2, partida.preparacao().cartasGloriaNoDescarte(),
				"descarta a carta usada e a carta de glória perdida pelo alvo");
		assertEquals(1, partida.testesPericia().size(), "testa Liderança do alvo");
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(J1, teste.jogadorId());
		assertEquals(Pericia.LIDERANCA, teste.pericia());
		assertFalse(teste.sucesso(), "rolagem forçada falha");

		assertEquals(0, partida.tripulacaoAtual(J1), "tripulação do alvo vai a zero");
		assertEquals(cartasAlvoAntes - 1, partida.preparacao().cartasGloria(J1).size(),
				"o alvo perde uma carta de glória aleatória");
		assertFalse(cartaNaMao(partida, J1, CARTA_ALVO_1), "a primeira carta da mão é descartada");
		assertTrue(cartaNaMao(partida, J1, CARTA_ALVO_2), "a outra carta permanece na mão");
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto continua após a reação");
		assertEquals(J1, partida.jogadorAtivo());
		assertEquals(2, partida.acoesRestantes());

		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao())
						&& item.detalhePublico().contains("Brindem rapazes"))
				.reduce((primeiro, segundo) -> segundo).orElseThrow();
		assertTrue(evento.detalhePublico().contains(J1), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("falhou no teste de Liderança"),
				evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("tripulação reduzida a zero"),
				evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("Neblina"), evento.detalhePublico());
		assertFalse(evento.detalhePublico().contains("CARTA-GLORIA"), evento.detalhePublico());

		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Brindem rapazes")
						&& mensagem.texto().contains("falhou no teste de Liderança")
						&& mensagem.texto().contains("tripulação reduzida a zero")
						&& mensagem.texto().contains("Neblina")),
				"mensagem privada do alvo registra o resultado");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Brindem rapazes")
						&& mensagem.texto().contains("falhou no teste de Liderança")),
				"mensagem privada do dono registra o resultado");

		String privadaDono = partida.visaoPrivadaPara(J2).paraJson().toString();
		assertTrue(privadaDono.contains("resolucaoGloria"), privadaDono);
		assertTrue(privadaDono.contains("Brindem rapazes"), privadaDono);
		assertTrue(privadaDono.contains("falhou no teste de Liderança"), privadaDono);
		assertTrue(privadaDono.contains("tripulação reduzida a zero"), privadaDono);
		assertTrue(privadaDono.contains("Neblina"), privadaDono);
		String privadaAlvo = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privadaAlvo.contains("Brindem rapazes"), privadaAlvo);
		assertTrue(privadaAlvo.contains("Neblina"), privadaAlvo);

		assertEquals(CARTA, partida.acessoEfeitos().ultimoUsoGloriaDeOutroJogador(J1)
				.orElseThrow().carta().id(), "uso da carta registrado");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void sucessoNoTesteDeLiderancaNaoAlteraTripulacaoNemCartasDoAlvo() {
		Partida partida = cenarioSucesso(true);
		int cartasAlvoAntes = partida.preparacao().cartasGloria(J1).size();
		int tripulacaoAntes = partida.tripulacaoAtual(J1);

		enviar(partida, J1, abrirPorto());
		Partida.ResultadoComando usou = resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertNull(partida.decisaoPendente());
		TestePericia teste = partida.testesPericia().stream()
				.filter(item -> Pericia.LIDERANCA.equals(item.pericia())).findFirst().orElseThrow();
		assertTrue(teste.sucesso());
		assertEquals(J1, teste.jogadorId());
		assertEquals(tripulacaoAntes, partida.tripulacaoAtual(J1), "sucesso não altera a tripulação");
		assertEquals(cartasAlvoAntes, partida.preparacao().cartasGloria(J1).size(),
				"sucesso não descarta cartas do alvo");
		assertTrue(cartaNaMao(partida, J1, CARTA_ALVO_1));
		assertFalse(cartaNaMao(partida, J2, CARTA), "a carta do dono é consumida ao usar");
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto continua normalmente");
		assertEquals(2, partida.acoesRestantes());
		assertEquals(J1, partida.jogadorAtivo());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Brindem rapazes")
						&& evento.detalhePublico().contains("passou no teste de Liderança")),
				"evento público registra o sucesso");
	}

	@Test
	void falhaSemCartaDeGloriaNoAlvoAindaZeraTripulacao() {
		Partida partida = cenarioFalha(false);
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		enviar(partida, J1, abrirPorto());
		Partida.ResultadoComando usou = resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertEquals(0, partida.tripulacaoAtual(J1));
		assertTrue(partida.preparacao().cartasGloria(J1).isEmpty());
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte(),
				"sem carta na mão do alvo, só a carta usada é descartada");
		String detalhe = partida.eventos().stream()
				.filter(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao()))
				.reduce((primeiro, segundo) -> segundo).orElseThrow().detalhePublico();
		assertTrue(detalhe.contains("tripulação reduzida a zero"), detalhe);
		assertFalse(detalhe.contains("perdeu"), detalhe);
	}

	@Test
	void recusaDoDonoMantemCartaEAcaoDePorto() {
		Partida partida = cenarioFalha(true);
		int cartasAlvoAntes = partida.preparacao().cartasGloria(J1).size();

		enviar(partida, J1, abrirPorto());
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(cartaNaMao(partida, J2, CARTA), "recusar mantém a carta na mão");
		assertTrue(partida.testesPericia().isEmpty(), "recusar não executa teste");
		assertEquals(cartasAlvoAntes, partida.preparacao().cartasGloria(J1).size());
		assertTrue(partida.tripulacaoAtual(J1) > 0, "recusar não zera a tripulação");
		assertEquals(2, partida.acoesRestantes());
		assertEquals(J1, partida.jogadorAtivo());
		assertNotNull(partida.acaoPortoAtual());
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())),
				"recusar não usa a carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("recusada")),
				"recusa registrada em mensagem privada");
	}

	@Test
	void semCartaNaMaoDoDonoOuUsoNoProprioPortoNaoOfereceCarta() {
		Partida semCarta = partida(Dado.comSorteio(() -> FaceDado.UM));
		semCarta.rodada();
		posicionarNoPorto(semCarta, J1, "P01");
		Partida.ResultadoComando aberturaSemCarta = enviar(semCarta, J1, abrirPorto());
		assertTrue(aberturaSemCarta.aplicado());
		assertNull(semCarta.decisaoPendente(), "sem carta na mão nada acontece");
		assertNotNull(semCarta.acaoPortoAtual());
		assertEquals(2, semCarta.acoesRestantes());
		assertTrue(semCarta.testesPericia().isEmpty());

		Partida alvoInvalido = cenarioFalha(true);
		Gloria gloria = new Gloria(cartaBrindem());
		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> BrindemRapazes.INSTANCIA.aplicar(new ContextoEfeitoPartida(alvoInvalido), J2, J2,
						1L, "P01", gloria));
		assertEquals(RegraJogoException.ALVO_INVALIDO, erro.codigo());
		assertTrue(erro.getMessage().contains("Brindem rapazes"), erro.getMessage());
		assertTrue(cartaNaMao(alvoInvalido, J2, CARTA), "alvo inválido não consome a carta");
	}

	@Test
	void atividadeEscolhidaNaAberturaDaAcaoDePortoEExecutadaDepoisDaReacao() {
		Partida partida = cenarioSucesso(true);

		Partida.ResultadoComando recrutou = enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build());

		assertTrue(recrutou.aplicado());
		assertTrue(recrutou.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.decisaoPendente());
		assertFalse(partida.acaoPortoAtual().utilizada(AcaoPorto.ATIVIDADE_RECRUTAR),
				"a atividade não executa antes da reação");

		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.acaoPortoAtual().utilizada(AcaoPorto.ATIVIDADE_RECRUTAR),
				"a atividade escolhida é retomada depois da reação");
		assertTrue(partida.testesPericia().size() >= 2, "Brindem rapazes e recrutamento rolam Liderança");
	}
}
