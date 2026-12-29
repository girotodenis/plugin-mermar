package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaResolucaoMissaoTest {

	private static final String TEXTO_BOTAO = "REIVINDICAR RECOMPENSAS & VOLTAR AO MAPA";

	private static JsonObject missao(String id, String nome, String texto, String porto,
			String localConclusao, String conclusao, String pericia, int ouro) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("texto", texto)
				.put("status", "REIVINDICADA")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(ouro))
				.put("porto", porto)
				.put("localConclusao", localConclusao)
				.put("conclusao", conclusao)
				.put("requisitoPericia", pericia)
				.build();
	}

	private static JsonObject posicao(boolean emPorto, String local) {
		return emPorto
				? JsonObject.builder().put("zona", "Z16").put("porto", local).put("local", "PORTO").build()
				: JsonObject.builder().put("zona", local).put("porto", "").put("local", "MAR").build();
	}

	private static JsonObject payload(boolean emPorto, String local, JsonObject missao) {
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder().put("J1", posicao(emPorto, local)).build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(
								JsonObject.builder().put("id", "P16").put("nome", "Trinidad").build(),
								JsonObject.builder().put("id", "P06").put("nome", "Basse-Terre").build()))
						.put("zonas", JsonArray.of(
								JsonObject.builder().put("id", "Z14").put("nome", "Bridgetown").build(),
								JsonObject.builder().put("id", "Z16").put("nome", "Trinidad").build()))
						.build())
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("capitao", JsonObject.builder().put("nome", "Edward Taylor").build())
						.put("navio", JsonObject.builder()
								.put("tipoRotulo", "Galeão").put("nome", "Vingança").build())
						.put("ouro", BigDecimal.valueOf(37))
						.put("missao", missao)
						.build())
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static JsonObject dado(String face, boolean sucesso, int valor) {
		return JsonObject.builder()
				.put("face", face)
				.put("sucesso", sucesso)
				.put("valorNumerico", BigDecimal.valueOf(valor))
				.build();
	}

	private static JsonObject testeSucesso() {
		return JsonObject.builder()
				.put("pericia", "INFLUENCIA")
				.put("quantidadeDados", BigDecimal.valueOf(4))
				.put("sucessos", BigDecimal.valueOf(2))
				.put("sucesso", true)
				.put("dados", JsonArray.of(
						dado("SUCESSO_1", true, 0),
						dado("SUCESSO_2", true, 0),
						dado("UM", false, 1),
						dado("DOIS", false, 2)))
				.build();
	}

	private static JsonObject testeFalha() {
		return JsonObject.builder()
				.put("pericia", "RASTREAR")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf(0))
				.put("sucesso", false)
				.put("dados", JsonArray.of(
						dado("UM", false, 1),
						dado("DOIS", false, 2)))
				.build();
	}

	private static Envelope resultadoPorto(boolean sucesso, JsonObject missaoCarta, JsonObject teste,
			boolean missaoRemovida, boolean missaoMantida, int ouroRecebido, boolean gloriaGanha,
			boolean cartaGloriaConcedida, String recompensaNacao, String beneficio) {
		JsonObject.Builder resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missaoCarta.getString("id").orElse(""))
				.put("sucesso", sucesso)
				.put("missaoCarta", missaoCarta)
				.put("missaoRemovidaDoTabuleiro", missaoRemovida)
				.put("missaoMantida", missaoMantida)
				.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
				.put("gloriaGanha", gloriaGanha)
				.put("cartaGloriaConcedida", cartaGloriaConcedida);
		if (sucesso) {
			resultado.put("missaoConcluida", true);
		} else {
			resultado.put("missaoFalhada", true);
		}
		if (teste != null) {
			resultado.put("teste", teste);
		}
		if (recompensaNacao != null && !recompensaNacao.isBlank()) {
			resultado.put("recompensaNacao", recompensaNacao);
		}
		if (beneficio != null && !beneficio.isBlank()) {
			resultado.put("beneficio", beneficio);
		}
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado.build())
				.build();
		return new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta);
	}

	@FunctionalInterface
	private interface EnviadorFake extends TelaResolucaoMissao.Enviador {
	}

	private static TelaResolucaoMissao tela(EnviadorFake enviador, BarramentoRede barramento,
			List<Boolean> voltou) {
		return new TelaResolucaoMissao(CatalogoXml.carregar(), enviador, ModelosTeste.fonte(barramento), () -> voltou.add(true));
	}

	private static void pintar(TelaResolucaoMissao tela) {
		tela.setSize(1180, 760);
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void progressoDePostoMostraRecompensaParcialSemDeclararMissaoConcluida() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-16", "Postos comerciais holandeses",
				"Estabelecer postos", "P12", "P12", "PROGRESSO_EM_PORTOS", "INFLUENCIA", 20);
		tela.iniciar(ModelosTeste.visao(payload(true, "P01", missao)));
		assertTrue(tela.textoRecompensa().contains("+5 Ouro por posto"));
		assertTrue(tela.textoRecompensa().contains("+20 Ouros na conclusão"));
		JsonObject resultado = JsonObject.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO).put("operacao", "PROGRESSO")
				.put("missao", "CARTA-MISSAO-16").put("sucesso", true).put("teste", testeSucesso())
				.put("postos", BigDecimal.ONE).put("postosNecessarios", BigDecimal.valueOf(4))
				.put("ouroRecebido", BigDecimal.valueOf(5)).build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("resultado", resultado).build()));
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("missão continua ativa")));
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("1/4")));
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("+5 Ouro")));
		assertFalse(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão cumprida")));
		assertEquals("VOLTAR AO MAPA", tela.botaoConfirmar().getText());
		pintar(tela);
	}

	@Test
	void telaDePortoMostraCabecalhoCartaRequisitoERecompensasAntesDoResultado() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-01", "Caçado",
				"[placeholder] Transportar passageiro de Tortuga a Trinidad", "P04", "P16",
				"TRANSPORTE_ENTRE_PORTOS", "INFLUENCIA", 15);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		assertEquals("RESOLVER MISSÃO - PORTO DE TRINIDAD", tela.tituloTela());
		assertEquals("Caçado", tela.tituloMissao());
		assertEquals("CAPITÃO EDWARD TAYLOR", tela.textoCapitao());
		assertEquals("NAVIO GALEÃO \"Vingança\"", tela.textoNavio());
		assertEquals("OURO DISPONÍVEL: 37", tela.textoOuro());
		assertEquals("AÇÕES RESTANTES: 2/3", tela.textoAcoesRestantes());
		assertTrue(tela.textoRequisito().contains("Ir a Trinidad"));
		assertTrue(tela.textoRequisito().contains("Testar Influência"));
		assertTrue(tela.textoObjetivo().contains("Transportar passageiro"));
		assertTrue(tela.textoRecompensa().contains("+15 Ouros"));
		assertTrue(tela.textoRecompensa().contains("+1 Ponto de Glória"));
		assertTrue(tela.textoRecompensa().contains("Carta de Glória"));
		assertEquals("Influência", tela.periciaTeste());
		assertEquals("AGUARDANDO", tela.textoVeredito());
		assertTrue(tela.missaoPlaceholder());
		assertEquals("Rolando os dados...", tela.textoFeedback());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Aguardando")));
		pintar(tela);
	}

	@Test
	void telaDeCacadoMostraEfeitoAtivoENpcAoResolver() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-01")
				.put("nome", "Caçado")
				.put("texto", "Transportar passageiro de Tortuga a Trinidad")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(15))
				.put("porto", "P04")
				.put("localConclusao", "P16")
				.put("conclusao", "TRANSPORTE_ENTRE_PORTOS")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Caçado ativo: prioridade de caça pirata e navio pirata em Tortuga")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		assertTrue(tela.textoObjetivo().contains("Caçado ativo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("navio pirata em Tortuga"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-01")
				.put("sucesso", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(15))
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", true)
				.put("missaoConcluida", true)
				.put("efeitoEncerradoTexto",
						"Caçado encerrado: prioridade de caça pirata removida")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Caçado encerrado")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-01") || linha.contains("CACADO-PIRATA")));
	}

	@Test
	void telaDeCartaFrancesaDeCorsoMostraEfeitoAtivoEEncerramento() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-07")
				.put("nome", "Carta francesa de corso")
				.put("texto", "Carta francesa de corso — navios franceses ignoram o jogador e ataques a não franceses recebem +3 ouros")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.ZERO)
				.put("porto", "P06")
				.put("localConclusao", "")
				.put("conclusao", "DERROTAR_EMBARCACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Carta francesa de corso ativo: navios da nação FRANCA ignoram você; outras nações tratam você como pirata; ataque mercante contra outra nação recebe +3 ouros; receber recompensa FRANCA encerra a missão")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P06", missao)));

		assertTrue(tela.textoObjetivo().contains("Carta francesa de corso ativo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("FRANCA"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("+3 ouros"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("CARTA_FRANCESA_DE_CORSO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-07")
				.put("sucesso", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("missaoConcluida", true)
				.put("efeitoEncerradoTexto",
						"Carta francesa de corso encerrado: efeito de corso desativado")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta francesa de corso encerrado")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA_FRANCESA_DE_CORSO")));
	}

	@Test
	void telaDeCartaEspanholaDeCorsoMostraEfeitoAtivoEEncerramento() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-11")
				.put("nome", "Carta espanhola de corso")
				.put("texto", "Carta espanhola de corso — navios espanhóis ignoram o jogador e ataques a não espanhóis recebem +3 ouros")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.ZERO)
				.put("porto", "P10")
				.put("localConclusao", "")
				.put("conclusao", "DERROTAR_EMBARCACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Carta espanhola de corso ativo: navios da nação ESPANHA ignoram você; outras nações tratam você como pirata; ataque mercante contra outra nação recebe +3 ouros; receber recompensa ESPANHA encerra a missão")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P10", missao)));

		assertTrue(tela.textoObjetivo().contains("Carta espanhola de corso ativo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("ESPANHA"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("+3 ouros"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("CARTA_ESPANHOLA_DE_CORSO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-11")
				.put("sucesso", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("missaoConcluida", true)
				.put("efeitoEncerradoTexto",
						"Carta espanhola de corso encerrado: efeito de corso desativado")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta espanhola de corso encerrado")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA_ESPANHOLA_DE_CORSO")));
	}

	@Test
	void telaDeCartaInglesaDeCorsoMostraEfeitoAtivoEEncerramento() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-15")
				.put("nome", "Carta inglesa de corso")
				.put("texto", "Carta inglesa de corso — navios ingleses ignoram o jogador e ataques a não ingleses recebem +3 ouros")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.ZERO)
				.put("porto", "P14")
				.put("localConclusao", "")
				.put("conclusao", "DERROTAR_EMBARCACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Carta inglesa de corso ativo: navios da nação INGLATERRA ignoram você; outras nações tratam você como pirata; ataque mercante contra outra nação recebe +3 ouros; receber recompensa INGLATERRA encerra a missão")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P14", missao)));

		assertTrue(tela.textoObjetivo().contains("Carta inglesa de corso ativo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("INGLATERRA"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("+3 ouros"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("CARTA_INGLESA_DE_CORSO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-15")
				.put("sucesso", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("missaoConcluida", true)
				.put("efeitoEncerradoTexto",
						"Carta inglesa de corso encerrado: efeito de corso desativado")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta inglesa de corso encerrado")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA_INGLESA_DE_CORSO")));
	}

	@Test
	void telaDeSigaOCaminhoMostraConclusaoOuroEAvisoDoConfrontoNoRastrear() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-14")
				.put("nome", "Siga o caminho")
				.put("texto", "Encontrar por Rastrear um jogador pirata escolhido e receber 10 ouros")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(10))
				.put("porto", "P08")
				.put("localConclusao", "")
				.put("conclusao", "RASTREAR_NO_MAR")
				.put("requisitoPericia", "")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(false, "Z17", missao)));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR)
				.put("missao", "CARTA-MISSAO-14")
				.put("sucesso", true)
				.put("teste", testeSucesso())
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("missaoConcluida", true)
				.put("navioEspanholConfronto", true)
				.put("navioEspanholAviso",
						"Siga o caminho: o navio naval espanhol de Capitão Espanhol foi para a zona Mar do Caribe e enfrenta o pirata J2")
				.put("efeitoEncerradoTexto",
						"Siga o caminho encerrado: confronto com o navio naval espanhol de Capitão Espanhol em Mar do Caribe")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão cumprida")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+10 Ouro adicionados ao baú")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Siga o caminho encerrado: confronto com o navio naval espanhol")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-14")));
		pintar(tela);
	}

	@Test
	void resolucaoDeMagiaNegraExibeZonasTestadasNoObjetivo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-06")
				.put("nome", "Magia negra")
				.put("texto", "Magia negra — levar passageira a Petite Goave")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(5))
				.put("porto", "P02")
				.put("localConclusao", "P05")
				.put("conclusao", "TRANSPORTE_ENTRE_PORTOS")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Magia negra ativo: teste de Liderança em cada zona marítima alcançada (o primeiro ao sair do porto de reivindicação, um por zona); zonas testadas (1): Havana")
				.put("testesLiderancaFeitos", BigDecimal.ONE)
				.putStrings("zonasTestadas", List.of("Havana"))
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		assertTrue(tela.textoObjetivo().contains("Magia negra ativo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Liderança"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Havana"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("MAGIA_NEGRA"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("CARTA-MISSAO-06"), tela.textoObjetivo());
	}

	@Test
	void resolucaoDeMagiaNegraExibeAvisoDeDescarteDeExcedente() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-06")
				.put("nome", "Magia negra")
				.put("texto", "Magia negra — levar passageira a Petite Goave")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(5))
				.put("porto", "P02")
				.put("localConclusao", "P05")
				.put("conclusao", "TRANSPORTE_ENTRE_PORTOS")
				.put("requisitoPericia", "INFLUENCIA")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-06")
				.put("sucesso", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("missaoConcluida", true)
				.put("ouroRecebido", BigDecimal.valueOf(5))
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.putStrings("cargasRecebidas", List.of("CARGA-01"))
				.put("cargasDescartadas", BigDecimal.ONE)
				.put("rumoresDescartados", BigDecimal.ONE)
				.putStrings("avisosRecompensa", List.of(
						"Magia negra: capacidade de carga do navio atingida (2); 1 carta(s) de carga descartada(s)",
						"Magia negra: limite de rumores atingido (2); 1 rumor(es) descartado(s)"))
				.put("efeitoEncerradoTexto", "Magia negra encerrado: testes de Liderança por zona concluídos")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão cumprida")));
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Magia negra encerrado")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("capacidade de carga do navio") && linha.contains("descartada")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("limite de rumores") && linha.contains("descartado")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-06") || linha.contains("MAGIA_NEGRA")));
	}

	@Test
	void telaDeMarUsaTituloDaZonaERequisitoDeRastrear() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-02", "Flora de fauna",
				"[placeholder] Na zona de Bridgetown, gastar ação de Rastrear", "P06", "", "RASTREAR_NO_MAR",
				"INFLUENCIA", 0);
		tela.iniciar(ModelosTeste.visao(payload(false, "Z14", missao)));

		assertEquals("RESOLVER MISSÃO - MAR DE BRIDGETOWN", tela.tituloTela());
		assertTrue(tela.textoRequisito().contains("Rastrear no mar de Bridgetown"));
	}

	@Test
	void resultadoDeSucessoExibeDadosVereditoEDesfechoEConfirmaSemEnviarComando() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		List<EventoJogo> enviados = new ArrayList<>();
		TelaResolucaoMissao tela = tela(enviados::add, barramento, voltou);
		JsonObject missao = missao("CARTA-MISSAO-24", "Intimidar estaleiro",
				"[placeholder] Em Trinidad, testar Influência", "P16", "P16", "ACAO_PORTO", "INFLUENCIA",
				0);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		barramento.publicar(resultadoPorto(true, missao, testeSucesso(), true, false, 15, true, true,
				"ESPANHA", "INTIMIDAR_ESTALEIRO"));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals(Boolean.TRUE, tela.sucesso());
		assertEquals(4, tela.dados().size());
		assertEquals(2, tela.sucessosDados());
		assertEquals(4, tela.totalDados());
		assertTrue(tela.dados().get(0).sucesso());
		assertFalse(tela.dados().get(2).sucesso());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão cumprida")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+15 Ouro adicionados ao baú")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+1 Ponto de Glória conquistado")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Ganhou 1 Carta de Glória")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Recompensa com a Espanha")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("modificações por 1 ouro")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Carta de Missão removida do Tabuleiro do Jogador")));
		assertTrue(tela.textoFeedback().contains("Relatório pronto"));
		assertEquals(TEXTO_BOTAO, tela.botaoConfirmar().getText());
		assertFalse(tela.operacaoConfirmada());
		assertTrue(enviados.isEmpty(), "a tela não reenvia comandos");
		pintar(tela);

		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
		assertTrue(enviados.isEmpty());
		tela.confirmar();
		assertEquals(1, voltou.size(), "confirmação deve chamar aoVoltar apenas uma vez");
	}

	@Test
	void sucessoSemTesteIndicaConclusaoDireta() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-01", "Caçado", "[placeholder] Transportar passageiro",
				"P04", "P16", "TRANSPORTE_ENTRE_PORTOS", "INFLUENCIA", 15);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		barramento.publicar(resultadoPorto(true, missao, null, true, false, 15, true, true, null, null));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.dados().isEmpty());
		assertFalse(tela.sequenciaTestes());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão cumprida")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+15 Ouro adicionados ao baú")));
		pintar(tela);
	}

	@Test
	void sequenciaDeTestesComSucessoExibeAsDuasFileirasECuraçao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-04", "O pai da desculpa",
				"[placeholder] Testar Rastrear e depois Influência", "P12", "P12", "SEQUENCIA_DE_TESTES",
				"INFLUENCIA", 10);
		tela.iniciar(ModelosTeste.visao(payload(true, "P12", missao)));
		assertTrue(tela.textoRequisito().contains("Rastrear"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("não ocorre"), tela.textoRequisito());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-04")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("testeRastrear", testeSucesso())
				.put("testeInfluencia", testeSucesso())
				.put("posicaoFinal", "PORTO")
				.put("portoFinal", "P12")
				.put("efeitoEncerradoTexto", "O pai da desculpa encerrado: +10 ouros recebidos")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.sequenciaTestes());
		assertEquals(4, tela.dadosRastrear().size());
		assertEquals(4, tela.dadosInfluencia().size());
		assertEquals(8, tela.dados().size());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("+10 Ouro adicionados ao baú")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("O pai da desculpa encerrado: +10 ouros recebidos")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Você permanece no porto de Curaçao")));
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("CARTA-MISSAO-04") || linha.contains("O_PAI_DA_DESCULPA")));
		pintar(tela);
	}

	@Test
	void sequenciaDeTestesInterrompidaNaFalhaDeRastrearNaoExibeInfluencia() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-04", "O pai da desculpa",
				"[placeholder] Testar Rastrear e depois Influência", "P12", "P12", "SEQUENCIA_DE_TESTES",
				"INFLUENCIA", 10);
		tela.iniciar(ModelosTeste.visao(payload(true, "P12", missao)));

		JsonObject testeRastrear = testeFalha();
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-04")
				.put("sucesso", false)
				.put("missaoFalhada", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", false)
				.put("cartaGloriaConcedida", false)
				.put("testeRastrear", testeRastrear)
				.put("sequenciaInterrompida", true)
				.put("testeSequenciaFalho", "RASTREAR")
				.put("testeSequenciaNaoRealizado", "INFLUENCIA")
				.put("posicaoFinal", "PORTO")
				.put("portoFinal", "P12")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("FALHA", tela.textoVeredito());
		assertTrue(tela.sequenciaTestes());
		assertEquals(2, tela.dadosRastrear().size());
		assertTrue(tela.dadosInfluencia().isEmpty());
		assertEquals(2, tela.dados().size());
		assertEquals(0, tela.sucessosDados());
		assertEquals("Rastrear", tela.periciaTeste());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains(
						"Sequência interrompida na falha do teste de Rastrear; o teste de Influência não ocorreu.")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("A carta de missão foi descartada")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Você permanece no porto de Curaçao")));
		pintar(tela);
	}

	@Test
	void falhaExibeMissaoNaoConcluidaEDestinoDaCarta() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-04", "O pai da desculpa",
				"[placeholder] Testar Rastrear e depois Influência", "P12", "P12", "SEQUENCIA_DE_TESTES",
				"INFLUENCIA", 10);
		tela.iniciar(ModelosTeste.visao(payload(true, "P12", missao)));

		barramento.publicar(resultadoPorto(false, missao, testeFalha(), true, false, 0, false, false,
				null, null));

		assertEquals("FALHA", tela.textoVeredito());
		assertEquals(Boolean.FALSE, tela.sucesso());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Missão não concluída")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Nenhuma recompensa atribuída")));
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("A carta de missão foi descartada")));
		pintar(tela);

		BarramentoRede outro = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao mantida = tela(comando -> {
		}, outro, new ArrayList<>());
		mantida.iniciar(ModelosTeste.visao(payload(true, "P12", missao)));
		outro.publicar(resultadoPorto(false, missao, null, false, true, 0, false, false, null, null));
		assertEquals("FALHA", mantida.textoVeredito());
		assertTrue(mantida.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("permanece no Tabuleiro do Jogador")));
	}

	@Test
	void erroDoServidorExibeVereditoErroEFeedbackEPermiteVoltar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<Boolean> voltou = new ArrayList<>();
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao("CARTA-MISSAO-01", "Caçado",
				"[placeholder] Transportar passageiro", "P04", "P16", "TRANSPORTE_ENTRE_PORTOS",
				"INFLUENCIA", 15))));

		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1,
				JsonObject.builder()
						.put("codigo", "MISSAO_PORTO_INVALIDO")
						.put("mensagem", "Missão deve ser concluída no porto P16")
						.build()));

		assertEquals("ERRO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("MISSAO_PORTO_INVALIDO")));
		assertTrue(tela.textoFeedback().contains("MISSAO_PORTO_INVALIDO"));
		pintar(tela);
		tela.botaoConfirmar().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void telaDeFraudeSujaMostraAdversarioERequisitoETrataEmpateEVitoria() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-17")
				.put("nome", "Fraude suja")
				.put("texto", "Fraude suja — mostrar 12 ouros para enfrentar adversário com tripulação 1 e Liderança 2 em combate de tripulação")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(10))
				.put("porto", "P09")
				.put("localConclusao", "P09")
				.put("conclusao", "COMBATE_TRIPULACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("adversarioNome", "Adversário")
				.put("adversarioTripulacao", BigDecimal.ONE)
				.put("adversarioLideranca", BigDecimal.valueOf(2))
				.put("requisitoOuros", BigDecimal.valueOf(12))
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Fraude suja ativo: exige ao menos 12 ouros na reivindicação (não debitados); combate contra Adversário (tripulação 1, Liderança 2)")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P09", missao)));

		assertTrue(tela.textoRequisito().contains("Testar Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("adversário"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("tripulação 1"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Liderança 2"), tela.textoRequisito());
		assertTrue(tela.textoObjetivo().contains("12 ouros"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("FRAUDE_SUJA"), tela.textoObjetivo());

		JsonObject empate = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-17")
				.put("sucesso", false)
				.put("missaoMantida", true)
				.put("missaoRemovidaDoTabuleiro", false)
				.put("empate", true)
				.put("combateDesfecho", "SEM_VENCEDOR")
				.put("desfechoCombateTexto", "Fraude suja: combate de tripulação contra Adversário (tripulação 1, Liderança 2) empatou sem vencedor; a missão permanece ativa")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", empate).build()));
		assertEquals("FALHA", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("empatou sem vencedor")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("permanece no Tabuleiro")),
				tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("FRAUDE_SUJA")),
				tela.efeitosRelatados().toString());
		pintar(tela);

		BarramentoRede outro = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao vitoria = tela(comando -> {
		}, outro, new ArrayList<>());
		vitoria.iniciar(ModelosTeste.visao(payload(true, "P09", missao)));
		JsonObject ganhou = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-17")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("vitoria", true)
				.put("combateDesfecho", "VITORIA_PRIMEIRO")
				.put("desfechoCombateTexto", "Fraude suja: vitória no combate de tripulação contra Adversário (tripulação 1, Liderança 2); missão concluída com +10 ouros e remoção de 1 recompensa inglesa")
				.put("efeitoEncerradoTexto", "Fraude suja encerrado: +10 ouros recebidos e 1 recompensa inglesa removida")
				.build();
		outro.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", ganhou).build()));
		assertEquals("SUCESSO", vitoria.textoVeredito());
		assertTrue(vitoria.efeitosRelatados().stream().anyMatch(linha -> linha.contains("vitória no combate de tripulação")),
				vitoria.efeitosRelatados().toString());
		assertTrue(vitoria.efeitosRelatados().stream().anyMatch(linha -> linha.contains("+10 Ouro")),
				vitoria.efeitosRelatados().toString());
		pintar(vitoria);
	}

	@Test
	void telaDeColonosEmPerigoMostraAdversarioERequisitoEBeneficioNoPorto() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-18")
				.put("nome", "Colonos em perigo")
				.put("texto", "Colonos em perigo — após reivindicar, enfrentar grupo com tripulação 2 e Liderança 1; sobreviver conclui com 10 ouros e permite atividades em Santo Domingo.")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(10))
				.put("porto", "P07")
				.put("localConclusao", "P07")
				.put("conclusao", "COMBATE_TRIPULACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("adversarioNome", "Grupo")
				.put("adversarioTripulacao", BigDecimal.valueOf(2))
				.put("adversarioLideranca", BigDecimal.ONE)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Colonos em perigo ativo: na reivindicação em Santo Domingo o combate de tripulação começa direto contra Grupo (tripulação 2, Liderança 1)")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P07", missao)));

		assertTrue(tela.textoRequisito().contains("Testar Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("adversário"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("tripulação 2"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("Liderança 1"), tela.textoRequisito());
		assertTrue(tela.textoObjetivo().contains("Santo Domingo"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("tripulação 2"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("COLONOS_EM_PERIGO"), tela.textoObjetivo());
		pintar(tela);
	}

	@Test
	void telaDeLillyLivreMostraAlmiranteRodadaInterromperEConclusao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-20")
				.put("nome", "Lilly livre")
				.put("texto", "Lilly livre — resgatar pessoa de almirante de embarcação naval escolhida.")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(15))
				.put("porto", "P15")
				.put("localConclusao", "P15")
				.put("conclusao", "COMBATE_TRIPULACAO")
				.put("requisitoPericia", "INFLUENCIA")
				.put("adversarioEscolhaNpcNaval", true)
				.put("rodadasParaInterromper", BigDecimal.ONE)
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Lilly livre ativo: na conclusão em St. John escolha o almirante adversário entre os NPCs navais ativos; após sobreviver a 1 rodada você pode interromper e concluir com +15 ouros ou continuar.")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P15", missao)));

		assertTrue(tela.textoRequisito().contains("Testar Influência"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("almirante"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("NPC naval ativo"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("1 rodada"), tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("interromper"), tela.textoRequisito());
		assertTrue(tela.textoObjetivo().contains("Lilly livre"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("almirante"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("1 rodada"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("interromper"), tela.textoObjetivo());
		assertFalse(tela.textoObjetivo().contains("LILLY_LIVRE"), tela.textoObjetivo());

		JsonObject escolha = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-20")
				.put("sucesso", false)
				.put("escolhaPendente", true)
				.put("escolhaAdversario", true)
				.put("desfechoCombateTexto", "Lilly livre: escolha o almirante adversário entre os NPCs navais ativos.")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", escolha).build()));
		assertEquals("AGUARDANDO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("almirante")),
				tela.efeitosRelatados().toString());

		JsonObject rodada = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-20")
				.put("sucesso", false)
				.put("escolhaPendente", true)
				.put("combateEmAndamento", true)
				.put("desfechoCombateTexto", "Lilly livre: rodadas sobrevividas: 1 — adversário: Capitão Naval (Fragata, Espanha). Escolha CONTINUAR ou INTERROMPER.")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 2,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", rodada).build()));
		assertEquals("AGUARDANDO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("rodadas sobrevividas: 1")),
				tela.efeitosRelatados().toString());

		JsonObject interrompido = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-20")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(15))
				.put("rodadasSobrevividas", BigDecimal.ONE)
				.put("decisao", "interromper/fugir")
				.put("desfechoCombateTexto", "Lilly livre: combate de tripulação contra Capitão Naval (Fragata, Espanha) (tripulação 3, Liderança 2) interrompido; rodadas sobrevividas: 1; decisão: interromper/fugir; a pessoa foi resgatada e a missão concluída com +15 ouros")
				.put("efeitoEncerradoTexto", "Lilly livre encerrado: +15 ouros recebidos pelo resgate no combate de tripulação (interrompido ou vencido)")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 3,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", interrompido).build()));
		assertEquals("SUCESSO", tela.textoVeredito());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("interrompido")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("rodadas sobrevividas: 1")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("+15 Ouro")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("Lilly livre encerrado")),
				tela.efeitosRelatados().toString());
		assertFalse(tela.efeitosRelatados().stream().anyMatch(linha -> linha.contains("LILLY_LIVRE")),
				tela.efeitosRelatados().toString());
		pintar(tela);
	}

	@Test
	void contrabandoDeArmasSucessoMostraCalculoCargaEDestinoDasArmas() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-05", "Contrabando de armas",
				"Transportar armas a Trinidad ocupando toda a capacidade", "P14", "P16", "ACAO_PORTO",
				"INFLUENCIA", 0);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-05")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(10))
				.put("gloriaGanha", false)
				.put("cartaGloriaConcedida", false)
				.put("teste", testeSucesso())
				.put("espacosCarga", BigDecimal.valueOf(2))
				.put("ouroPorEspacoCarga", BigDecimal.valueOf(5))
				.put("calculoRecompensa", "2 espaço(s) × 5 Ouro = 10 Ouro")
				.put("destinoArmas", "Armas da missão entregues em Trinidad; o porão foi liberado.")
				.put("posicaoFinal", "PORTO")
				.put("portoFinal", "P16")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("2 espaço(s) × 5 Ouro = 10 Ouro"), efeitos);
		assertTrue(efeitos.contains("+10 Ouro adicionados ao baú"), efeitos);
		assertTrue(efeitos.contains("Armas da missão entregues em Trinidad"), efeitos);
		assertTrue(efeitos.contains("Você permanece no porto de Trinidad"), efeitos);
		assertFalse(efeitos.contains("CONTRABANDO_DE_ARMAS"), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-05"), efeitos);
		pintar(tela);
	}

	@Test
	void contrabandoDeArmasFalhaMostraRecompensaEspanholaDestinoDasArmasEMar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-05", "Contrabando de armas",
				"Transportar armas a Trinidad ocupando toda a capacidade", "P14", "P16", "ACAO_PORTO",
				"INFLUENCIA", 0);
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-05")
				.put("sucesso", false)
				.put("missaoFalhada", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", false)
				.put("cartaGloriaConcedida", false)
				.put("teste", testeFalha())
				.put("recompensaNacao", "ESPANHA")
				.put("destinoArmas",
						"Armas da missão descartadas; o porão foi liberado. O navio voltou ao mar na zona de Trinidad.")
				.put("posicaoFinal", "MAR")
				.put("zonaFinal", "Z16")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("FALHA", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("+1 Recompensa com a Espanha"), efeitos);
		assertTrue(efeitos.contains("Armas da missão descartadas"), efeitos);
		assertTrue(efeitos.contains("porão foi liberado"), efeitos);
		assertTrue(efeitos.contains("Você voltou ao mar na zona Trinidad"), efeitos);
		assertTrue(efeitos.contains("A carta de missão foi descartada"), efeitos);
		assertFalse(efeitos.contains("Nenhuma recompensa atribuída"), efeitos);
		assertFalse(efeitos.contains("CONTRABANDO_DE_ARMAS"), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-05"), efeitos);
		pintar(tela);
	}

	@Test
	void cargaPreciosaMostraSeguroOpcoesCalculoEDestinoDasJoias() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missao("CARTA-MISSAO-19", "Carga preciosa",
				"Carga preciosa — pagar seguro de 15 ouros antes de reivindicar; transportar joias a Bridgetown rende 35 ouros, ou devolvê-las em porto francês rende 25 ouros e recompensa inglesa.",
				"P01", "P14", "TRANSPORTE_ENTRE_PORTOS", "INFLUENCIA", 0);
		tela.iniciar(ModelosTeste.visao(payload(true, "P14", missao)));

		assertTrue(tela.textoRecompensa().contains("35 Ouro (opção A)"), tela.textoRecompensa());
		assertTrue(tela.textoRecompensa().contains("25 Ouro (opção B)"), tela.textoRecompensa());
		assertTrue(tela.textoRecompensa().contains("Recompensa Inglaterra (opção B)"),
				tela.textoRecompensa());
		assertTrue(tela.textoRequisito().contains("Pagar seguro de 15 Ouro na reivindicação"),
				tela.textoRequisito());
		assertTrue(tela.textoRequisito().contains("não reembolsável"), tela.textoRequisito());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", "CARTA-MISSAO-19")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(35))
				.put("gloriaGanha", false)
				.put("cartaGloriaConcedida", false)
				.put("teste", testeSucesso())
				.put("calculoRecompensa",
						"Opção A: 35 ouros (líquido de 20 após o seguro de 15 ouros); Opção B: 25 ouros + recompensa INGLATERRA (líquido de 10)")
				.put("destinoJoias",
						"Joias da missão entregues/devolvidas e removidas do porão; a capacidade foi liberada.")
				.put("efeitoEncerradoTexto",
						"Carga preciosa encerrada: joias entregues ou devolvidas; o porão foi liberado")
				.put("posicaoFinal", "PORTO")
				.put("portoFinal", "P14")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Carga preciosa encerrada"), efeitos);
		assertTrue(efeitos.contains("Joias da missão entregues/devolvidas"), efeitos);
		assertTrue(efeitos.contains("capacidade foi liberada"), efeitos);
		assertTrue(efeitos.contains("+35 Ouro adicionados ao baú"), efeitos);
		assertTrue(efeitos.contains("Opção A: 35 ouros"), efeitos);
		assertFalse(efeitos.contains("CARGA_PRECIOSA"), efeitos);
		assertFalse(efeitos.contains("CARTA-MISSAO-19"), efeitos);
	}

	@Test
	void resolucaoDeTransporteDePrisioneiroExibeOpcaoEResultadoDeLibertacao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-22")
				.put("nome", "Transporte de prisioneiro")
				.put("texto", "Transporte de prisioneiro — levar prisioneiro a Nassau por 10 ouros ou "
						+ "libertá-lo após sair do porto e contratá-lo como especialista gerando recompensa inglesa.")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(10))
				.put("porto", "P09")
				.put("localConclusao", "P01")
				.put("conclusao", "TRANSPORTE_ENTRE_PORTOS")
				.put("requisitoPericia", "INFLUENCIA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto",
						"Transporte de prisioneiro ativa: leve o prisioneiro a Nassau para concluir por 10 ouros "
								+ "ou, ao sair de Port Royal com a missão ativa, liberte-o e contrate-o como "
								+ "especialista Prisioneiro libertado (sem custo; +1 recompensa INGLATERRA; anula "
								+ "1 impacto na tripulação uma vez por batalha/ataque, permanente enquanto "
								+ "contratado; conclui a missão).")
				.put("opcoesConclusao",
						"Opção A — Nassau (P01): 10 ouros; Opção B — sair de Port Royal: libertar o prisioneiro "
								+ "como especialista (+1 recompensa INGLATERRA, missão concluída sem ouro).")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P16", missao)));

		assertTrue(tela.textoObjetivo().contains("Transporte de prisioneiro ativa"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Prisioneiro libertado"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("INGLATERRA"), tela.textoObjetivo());
		assertTrue(tela.textoRecompensa().contains("10"), tela.textoRecompensa());
		assertFalse(tela.textoObjetivo().contains("TRANSPORTE_DE_PRISIONEIRO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("operacao", "LIBERTAR_PRISIONEIRO")
				.put("missao", "CARTA-MISSAO-22")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("recompensaNacao", "INGLATERRA")
				.put("prisioneiroLibertado", true)
				.put("especialista", "Prisioneiro libertado")
				.put("especialistaConcedido", true)
				.put("efeitoEncerradoTexto",
						"Transporte de prisioneiro encerrado: prisioneiro libertado e contratado como "
								+ "especialista Prisioneiro libertado")
				.put("missaoCarta", missao)
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta));

		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Transporte de prisioneiro encerrado")), tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Prisioneiro libertado")), tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.anyMatch(linha -> linha.contains("Recompensa com a Inglaterra")),
				tela.efeitosRelatados().toString());
		assertTrue(tela.efeitosRelatados().stream()
				.noneMatch(linha -> linha.contains("TRANSPORTE_DE_PRISIONEIRO")),
				tela.efeitosRelatados().toString());
	}

	private static JsonObject missaoContratadorDeNavio() {
		return JsonObject.builder()
				.put("id", "CARTA-MISSAO-21")
				.put("nome", "Contratador de navio")
				.put("texto", "Contratador de navio — em Old Providence, receber 3 ouros extras por carta "
						+ "de madeira vendida e poder concluir a missão a cada venda.")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.ZERO)
				.put("porto", "P03")
				.put("localConclusao", "P03")
				.put("conclusao", "VENDA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "Contratador de navio ativa: em Old Providence (P03), cada carta "
						+ "de Madeira comprada em outro porto recebe +3 ouros extras na venda; cada venda "
						+ "elegível oferece a decisão de concluir a missão agora ou continuar vendendo. "
						+ "Madeira comprada em Old Providence não é elegível.")
				.put("opcoesConclusao", "Cada venda de madeira elegível em Old Providence oferece a "
						+ "escolha: concluir a missão agora ou continuar vendendo.")
				.build();
	}

	@Test
	void resolucaoDeContratadorDeNavioExibeBonusStatusEDesfechoDeConclusao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missaoContratadorDeNavio();
		tela.iniciar(ModelosTeste.visao(payload(true, "P03", missao)));

		assertTrue(tela.textoObjetivo().contains("Contratador de navio ativa"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Old Providence"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("não é elegível"), tela.textoObjetivo());
		assertTrue(tela.textoRecompensa().contains("3 Ouro por carta de madeira elegível em Old Providence"),
				tela.textoRecompensa());
		assertFalse(tela.textoObjetivo().contains("CONTRATADOR_DE_NAVIO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("operacao", "CONCLUIR_VENDA")
				.put("missao", "CARTA-MISSAO-21")
				.put("sucesso", true)
				.put("missaoConcluida", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("efeitoEncerradoTexto", "Contratador de navio encerrado: missão concluída na venda "
						+ "de madeira em Old Providence")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Contratador de navio encerrado"), efeitos);
		assertTrue(efeitos.contains("Carta de Missão removida do Tabuleiro do Jogador"), efeitos);
		assertFalse(efeitos.contains("CONTRATADOR_DE_NAVIO"), efeitos);
	}

	@Test
	void resolucaoDeContratadorDeNavioExibeContinuarVendendo() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = missaoContratadorDeNavio();
		tela.iniciar(ModelosTeste.visao(payload(true, "P03", missao)));

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("operacao", "CONTINUAR_VENDA")
				.put("missao", "CARTA-MISSAO-21")
				.put("sucesso", false)
				.put("missaoConcluida", false)
				.put("missaoMantida", true)
				.put("missaoRemovidaDoTabuleiro", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("Contratador de navio: missão mantida ativa; continue vendendo."),
				efeitos);
		assertFalse(efeitos.contains("A missão permanece no Tabuleiro do Jogador para nova tentativa."),
				efeitos);
	}

	@Test
	void resolucaoDeOperitoExibeRegraPrecoFixoRecompensaEDesfechoDaVendaAutomatica() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		TelaResolucaoMissao tela = tela(comando -> {
		}, barramento, new ArrayList<>());
		JsonObject missao = JsonObject.builder()
				.put("id", "CARTA-MISSAO-25")
				.put("nome", "O perito")
				.put("texto", "O perito — vender em Basse-Terre especiarias compradas em Curaçao durante "
						+ "ação de porto, recebendo 9 ouros por carta elegível antes de concluir.")
				.put("status", "REIVINDICADA")
				.put("placeholder", false)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.ZERO)
				.put("porto", "P06")
				.put("localConclusao", "P06")
				.put("conclusao", "VENDA")
				.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", "O perito ativa: em Basse-Terre (P06), cada carta de Especiarias "
						+ "comprada em Curaçao (P12) vale 9 ouros na venda; a demanda local não altera nem "
						+ "pontua essa venda. A missão conclui automaticamente após a primeira venda "
						+ "elegível, e outras cargas na mesma ação vendem pelo preço normal.")
				.build();
		tela.iniciar(ModelosTeste.visao(payload(true, "P06", missao)));

		assertTrue(tela.textoObjetivo().contains("O perito ativa"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Curaçao"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("Basse-Terre"), tela.textoObjetivo());
		assertTrue(tela.textoObjetivo().contains("preço normal"), tela.textoObjetivo());
		assertTrue(tela.textoRecompensa().contains("9 Ouro por carta elegível em Basse-Terre"),
				tela.textoRecompensa());
		assertFalse(tela.textoObjetivo().contains("O_PERITO"), tela.textoObjetivo());

		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("sucesso", true)
				.put("missao", "CARTA-MISSAO-25")
				.put("missaoConcluida", true)
				.put("missaoCarta", missao)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.ZERO)
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", false)
				.put("efeitoEncerradoTexto", "O perito encerrado: missão concluída na venda de "
						+ "especiarias de Curaçao em Basse-Terre")
				.build();
		barramento.publicar(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				JsonObject.builder().put("aplicado", true).put("duplicado", false)
						.put("resultado", resultado).build()));

		assertEquals("SUCESSO", tela.textoVeredito());
		String efeitos = String.join(" | ", tela.efeitosRelatados());
		assertTrue(efeitos.contains("O perito encerrado"), efeitos);
		assertTrue(efeitos.contains("Carta de Missão removida do Tabuleiro do Jogador"), efeitos);
		assertFalse(efeitos.contains("O_PERITO"), efeitos);
	}
}
