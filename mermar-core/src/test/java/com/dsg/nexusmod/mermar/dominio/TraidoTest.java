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
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Traido;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TraidoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String CARTA = "CARTA-GLORIA-11";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta cartaTraido() {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(CARTA)).findFirst().orElseThrow();
	}

	private static Partida partida(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-TRAIDO", List.of(J1, J2), preparacao, dado);
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void tornarPirata(Partida partida, String jogador) {
		partida.adicionarRecompensa(jogador, Nacao.FRANCA, 1, "teste-traido");
	}

	private static void darCartaAoDono(Partida partida) {
		partida.preparacao().adicionarCartaGloria(J2, cartaTraido());
	}

	private static void definirOuro(Partida partida, String jogador, int ouro) {
		partida.acessoEfeitos().definirOuro(jogador, ouro);
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson abrirPorto() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PORTO).build();
	}

	private static ObjetoJson recrutar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build();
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

	private static Partida cenarioFalha(int ouro) {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		tornarPirata(partida, J1);
		posicionarNoPorto(partida, J1, "P01");
		darCartaAoDono(partida);
		definirOuro(partida, J1, ouro);
		return partida;
	}

	private static Partida cenarioSucesso(int ouro) {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		tornarPirata(partida, J1);
		posicionarNoPorto(partida, J1, "P01");
		darCartaAoDono(partida);
		definirOuro(partida, J1, ouro);
		return partida;
	}

	private static boolean cartaNaMao(Partida partida, String jogador) {
		return partida.preparacao().cartasGloria(jogador).stream()
				.anyMatch(carta -> carta.id().equals(CARTA));
	}

	@Test
	void capacidadeRegistradaReageQuandoPirataEscolheAcaoDePorto() {
		EfeitoReacaoAcaoPorto capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.TRAIDO, EfeitoReacaoAcaoPorto.class).orElseThrow();
		assertTrue(capacidade == Traido.INSTANCIA);
		assertTrue(capacidade.reageA(new com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida(
				cenarioSucesso(10)), J2, J1, new Gloria(cartaTraido())));
	}

	@Test
	void usoDiretoRejeitadoComJanelaInvalidaEMantemCarta() {
		Partida partida = partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		tornarPirata(partida, J1);
		partida.preparacao().adicionarCartaGloria(J1, cartaTraido());

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Traído"), erro.getMessage());
		assertTrue(cartaNaMao(partida, J1), "uso direto rejeitado mantém a carta");
		assertNull(partida.decisaoPendente());
	}

	@Test
	void pirataEscolheAcaoDePortoDonoReageFalhaEEscapaEncerraTurno() {
		Partida partida = cenarioFalha(10);
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		Partida.ResultadoComando abertura = enviar(partida, J1, abrirPorto());

		assertTrue(abertura.aplicado());
		assertTrue(abertura.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto já foi escolhida");
		assertEquals(2, partida.acoesRestantes(), "abrir a ação de porto consome 1 ação");
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO), oferta.id());
		assertEquals(J2, oferta.jogadorId(), "o dono da carta decide se reage");
		assertEquals(List.of(EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR, EfeitoReacaoAcaoPorto.OPCAO_USAR),
				oferta.opcoes());
		assertTrue(oferta.descricao().contains("Traído"), oferta.descricao());
		assertTrue(oferta.descricao().contains("Liderança"), oferta.descricao());
		assertTrue(oferta.descricao().contains("pirata"), oferta.descricao());
		assertTrue(partida.testesPericia().isEmpty(), "o teste ocorre só quando o dono usa a carta");

		Partida.ResultadoComando usou = resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertFalse(cartaNaMao(partida, J2), "usar a carta consome a carta do dono");
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals(1, partida.testesPericia().size(), "testa Liderança do pirata");
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(J1, teste.jogadorId());
		assertEquals(Pericia.LIDERANCA, teste.pericia());
		assertFalse(teste.sucesso(), "rolagem forçada falha");

		Partida.DecisaoPendente escolha = partida.decisaoPendente();
		assertNotNull(escolha);
		assertTrue(escolha.id().startsWith(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA),
				escolha.id());
		assertEquals(J1, escolha.jogadorId(), "o pirata escolhe pagar ou escapar");
		assertEquals(List.of(Traido.OPCAO_PAGAR, Traido.OPCAO_ESCAPAR), escolha.opcoes());
		assertTrue(escolha.opcoesIndisponiveis().isEmpty());
		assertTrue(escolha.descricao().contains("Liderança"), escolha.descricao());
		assertTrue(escolha.descricao().contains("pagar 5 ouros"), escolha.descricao());
		assertTrue(escolha.descricao().contains("escapar"), escolha.descricao());
		assertTrue(escolha.descricao().contains("ações restantes"), escolha.descricao());

		Partida.ResultadoComando escapou = resolver(partida, J1, Traido.OPCAO_ESCAPAR);

		assertTrue(escapou.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(10, partida.ouro(J1), "escapar não paga ouro");
		assertEquals(J2, partida.jogadorAtivo(), "escapar encerra o turno do pirata");
		assertNull(partida.acaoPortoAtual(), "a ação de porto é encerrada ao escapar");
		Partida.Evento evento = partida.eventos().stream()
				.filter(item -> Partida.ACAO_USAR_CARTA_GLORIA.equals(item.acao())
						&& item.detalhePublico().contains("Traído"))
				.reduce((primeiro, segundo) -> segundo).orElseThrow();
		assertTrue(evento.detalhePublico().contains("escapou"), evento.detalhePublico());
		assertTrue(evento.detalhePublico().contains("turno encerrado"), evento.detalhePublico());
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Traído")
						&& mensagem.texto().contains("escapou")),
				"mensagem privada do pirata registra a fuga");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J2.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Traído")
						&& mensagem.texto().contains("escapou")),
				"mensagem privada do dono registra o resultado");
		String privadaDono = partida.visaoPrivadaPara(J2).paraJson().toString();
		assertTrue(privadaDono.contains("resolucaoGloria"), privadaDono);
		assertTrue(privadaDono.contains("Traído"), privadaDono);
		assertTrue(privadaDono.contains("escapou"), privadaDono);
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void falhaComOuroPagaCincoEMantemAcaoDePorto() {
		Partida partida = cenarioFalha(10);

		enviar(partida, J1, abrirPorto());
		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);
		assertNotNull(partida.decisaoPendente());
		resolver(partida, J1, Traido.OPCAO_PAGAR);

		assertNull(partida.decisaoPendente());
		assertEquals(5, partida.ouro(J1), "pagar debita 5 ouros");
		assertEquals(2, partida.acoesRestantes(), "pagar mantém as ações restantes");
		assertEquals(J1, partida.jogadorAtivo(), "o turno do pirata continua");
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto continua aberta");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Traído")
						&& evento.detalhePublico().contains("pagou 5 ouros")),
				"evento público registra o pagamento");
		assertTrue(partida.visaoPrivadaPara(J2).paraJson().toString().contains("pagou 5 ouros"),
				"projeção privada do dono registra o resultado");
	}

	@Test
	void sucessoNoTesteDeLiderancaPirataContinuaNormalmente() {
		Partida partida = cenarioSucesso(10);

		enviar(partida, J1, abrirPorto());
		Partida.ResultadoComando usou = resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertNull(partida.decisaoPendente(), "sucesso no teste não abre escolha");
		TestePericia teste = partida.testesPericia().stream()
				.filter(item -> Pericia.LIDERANCA.equals(item.pericia())).findFirst().orElseThrow();
		assertTrue(teste.sucesso());
		assertEquals(10, partida.ouro(J1), "sucesso não cobra ouro");
		assertEquals(2, partida.acoesRestantes());
		assertEquals(J1, partida.jogadorAtivo());
		assertNotNull(partida.acaoPortoAtual(), "a ação de porto continua normalmente");
		assertFalse(cartaNaMao(partida, J2), "a carta foi consumida na reação");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Traído")
						&& evento.detalhePublico().contains("passou no teste de Liderança")),
				"evento público registra o sucesso");
	}

	@Test
	void semCincoOurosPagarIndisponivelComMotivoEObrigaEscapar() {
		Partida partida = cenarioFalha(4);

		enviar(partida, J1, abrirPorto());
		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);
		Partida.DecisaoPendente escolha = partida.decisaoPendente();

		assertNotNull(escolha);
		assertEquals(J1, escolha.jogadorId());
		String indisponivel = EfeitoReacaoAcaoPorto.opcaoIndisponivel(Traido.OPCAO_PAGAR);
		assertEquals(List.of(indisponivel, Traido.OPCAO_ESCAPAR), escolha.opcoes());
		assertTrue(escolha.opcoesIndisponiveis().containsKey(indisponivel));
		assertTrue(escolha.opcoesIndisponiveis().get(indisponivel).contains("5 ouros"),
				escolha.opcoesIndisponiveis().get(indisponivel));
		assertTrue(escolha.descricao().contains("indisponível"), escolha.descricao());
		assertTrue(escolha.descricao().contains("5 ouros"), escolha.descricao());
		assertTrue(escolha.descricao().contains("escapar"), escolha.descricao());

		resolver(partida, J1, Traido.OPCAO_ESCAPAR);

		assertEquals(4, partida.ouro(J1), "sem saldo não paga ouro");
		assertEquals(J2, partida.jogadorAtivo(), "escapar encerra o turno");
		assertNull(partida.acaoPortoAtual());
		assertEquals(CARTA, partida.acessoEfeitos().ultimoUsoGloriaDeOutroJogador(J1)
				.orElseThrow().carta().id(), "uso da carta registrado");
	}

	@Test
	void selecionarPagamentoIndisponivelTambemObrigaEscapar() {
		Partida partida = cenarioFalha(4);

		enviar(partida, J1, abrirPorto());
		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);
		String indisponivel = EfeitoReacaoAcaoPorto.opcaoIndisponivel(Traido.OPCAO_PAGAR);
		resolver(partida, J1, indisponivel);

		assertNull(partida.decisaoPendente());
		assertEquals(4, partida.ouro(J1), "pagamento indisponível não debita ouro");
		assertEquals(J2, partida.jogadorAtivo(), "o pirata é obrigado a escapar e encerra o turno");
		assertNull(partida.acaoPortoAtual());
	}

	@Test
	void recusaDoDonoMantemCartaEAcaoDePorto() {
		Partida partida = cenarioFalha(10);

		enviar(partida, J1, abrirPorto());
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(cartaNaMao(partida, J2), "recusar mantém a carta na mão");
		assertTrue(partida.testesPericia().isEmpty(), "recusar não executa teste");
		assertEquals(10, partida.ouro(J1));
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
	void semPirataOuSemCartaNadaMuda() {
		Partida semPirata = partida(Dado.comSorteio(() -> FaceDado.UM));
		semPirata.rodada();
		posicionarNoPorto(semPirata, J1, "P01");
		darCartaAoDono(semPirata);
		Partida.ResultadoComando aberturaSemPirata = enviar(semPirata, J1, abrirPorto());
		assertTrue(aberturaSemPirata.aplicado());
		assertNull(semPirata.decisaoPendente(), "jogador não pirata não dispara Traído");
		assertNotNull(semPirata.acaoPortoAtual());
		assertEquals(2, semPirata.acoesRestantes());
		assertTrue(cartaNaMao(semPirata, J2));

		Partida semCarta = partida(Dado.comSorteio(() -> FaceDado.UM));
		semCarta.rodada();
		tornarPirata(semCarta, J1);
		posicionarNoPorto(semCarta, J1, "P01");
		Partida.ResultadoComando aberturaSemCarta = enviar(semCarta, J1, abrirPorto());
		assertTrue(aberturaSemCarta.aplicado());
		assertNull(semCarta.decisaoPendente(), "sem carta na mão nada acontece");
		assertNotNull(semCarta.acaoPortoAtual());
		assertEquals(2, semCarta.acoesRestantes());
		assertTrue(semCarta.testesPericia().isEmpty());
	}

	@Test
	void atividadeEscolhidaNaAberturaDaAcaoDePortoEExecutadaDepoisDaReacao() {
		Partida partida = cenarioSucesso(10);

		Partida.ResultadoComando recrutou = enviar(partida, J1, recrutar());

		assertTrue(recrutou.aplicado());
		assertTrue(recrutou.resultado().getBoolean("escolhaPendente").orElse(false));
		assertNotNull(partida.decisaoPendente());
		assertFalse(partida.acaoPortoAtual().utilizada(AcaoPorto.ATIVIDADE_RECRUTAR),
				"a atividade não executa antes da reação");

		resolver(partida, J2, EfeitoReacaoAcaoPorto.OPCAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.acaoPortoAtual().utilizada(AcaoPorto.ATIVIDADE_RECRUTAR),
				"a atividade escolhida é retomada depois da reação");
		assertTrue(partida.testesPericia().size() >= 2, "traído e recrutamento rolam Liderança");
	}
}
