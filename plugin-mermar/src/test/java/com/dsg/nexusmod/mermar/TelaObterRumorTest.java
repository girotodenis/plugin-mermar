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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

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

class TelaObterRumorTest {

	private static final String TEXTO_CONFIRMAR = "CONFIRMAR & VOLTAR AO MAPA";

	private static JsonObject rumorJson(String id, String nome, String local, String acao, String pericia,
			int ouro) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("texto", "[placeholder] " + nome + " — rumor de teste.")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.put("recompensaOuro", BigDecimal.valueOf(ouro))
				.put("local", local)
				.put("acao", acao)
				.put("pericia", pericia)
				.put("efeitoCodigo", "RUMOR_PADRAO")
				.build();
	}

	private static JsonObject payload(JsonObject rumorAtual, JsonObject decisaoPendente,
			List<String> atividadesUtilizadas) {
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z01").put("porto", "P01").put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P01").put("nome", "Havana").build()))
						.build());
		JsonObject.Builder recursos = JsonObject.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("capitao", JsonObject.builder()
						.put("id", "CAP-01").put("nome", "Edward Taylor")
						.put("nacionalidade", "INGLATERRA").build())
				.put("navio", JsonObject.builder().put("tipoRotulo", "Galeão").build());
		if (rumorAtual != null) {
			recursos.put("rumor", rumorAtual);
		}
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", recursos.build())
				.put("porto", JsonObject.builder()
						.put("porto", "P01")
						.putStrings("atividadesUtilizadas", atividadesUtilizadas)
						.build());
		if (decisaoPendente != null) {
			privada.put("decisaoPendente", decisaoPendente);
		}
		return JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", privada.build())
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
				.put("pericia", "INFLUENCIA")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf(0))
				.put("sucesso", false)
				.put("dados", JsonArray.of(dado("UM", false, 1), dado("DOIS", false, 2)))
				.build();
	}

	private static Envelope resultadoObter(boolean sucesso, JsonObject teste, int custo, int ouro,
			JsonObject rumor, JsonObject rumorNovo, boolean escolhaPendente, boolean rumorEspecial) {
		JsonObject.Builder resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", "OBTER")
				.put("sucesso", sucesso)
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouro));
		if (teste != null) {
			resultado.put("teste", teste);
		}
		if (rumor != null) {
			resultado.put("rumor", rumor);
		}
		if (rumorNovo != null) {
			resultado.put("rumorNovo", rumorNovo);
		}
		if (escolhaPendente) {
			resultado.put("escolhaPendente", true);
		}
		if (rumorEspecial) {
			resultado.put("rumorEspecial", true);
		}
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado.build())
				.build();
		return new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resposta);
	}

	private static Envelope resultadoDecisao(String opcao) {
		JsonObject resultado = JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("opcao", opcao)
				.put("jogador", "J1")
				.build();
		JsonObject resposta = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", resultado)
				.build();
		return new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 2, resposta);
	}

	private static JsonObject decisaoLimite(String id, String atualId, String novoId) {
		return JsonObject.builder()
				.put("id", id)
				.put("jogador", "J1")
				.put("descricao", "Limite de um rumor: escolher qual manter")
				.putStrings("opcoes", List.of(atualId, novoId))
				.build();
	}

	private static EventoJogo aguardarComando(List<EventoJogo> enviados, Predicate<EventoJogo> condicao) {
		long prazo = System.nanoTime() + 2_000_000_000L;
		while (System.nanoTime() < prazo) {
			for (EventoJogo comando : enviados) {
				if (condicao.test(comando)) {
					return comando;
				}
			}
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError(e);
			}
		}
		throw new AssertionError("Comando não enviado; enviados=" + enviados);
	}

	private static TelaObterRumor tela(List<EventoJogo> enviados, BarramentoRede barramento,
			List<Boolean> voltou) {
		return new TelaObterRumor(CatalogoXml.carregar(), enviados::add, ModelosTeste.fonte(barramento), () -> voltou.add(true));
	}

	private static void pintar(TelaObterRumor tela) {
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void abrirTelaEnviaObterEExibeTesteECartaDoNovoRumor() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaObterRumor tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(null, null, List.of())));

		EventoJogo obter = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_RUMOR.equals(c.getString("atividade").orElse(""))
						&& "OBTER".equals(c.getString("operacao").orElse("")));
		assertEquals(Partida.ACAO_PORTO, obter.getString("acao").orElse(""));
		assertEquals("TAVERNA DE HAVANA - OBTER UM RUMOR", tela.tituloTela());
		assertEquals("AGUARDANDO", tela.textoVeredito());
		assertEquals("ROLANDO INFLUÊNCIA...", tela.botaoConfirmarTela().getText());
		assertFalse(tela.botaoConfirmarTela().isEnabled());
		pintar(tela);

		JsonObject novo = rumorJson("RUMOR-01", "Rumor verdadeiro de porto", "P01", "PORTO", "INFLUENCIA",
				5);
		barramento.publicar(resultadoObter(true, testeSucesso(), 2, 8, novo, null, false, false));

		assertEquals("SUCESSO", tela.textoVeredito());
		assertEquals(Boolean.TRUE, tela.sucesso());
		assertEquals(2, tela.custoPago());
		assertEquals("Influência", tela.periciaTeste());
		assertEquals(4, tela.dados().size());
		assertEquals(2, tela.sucessosDados());
		assertEquals(4, tela.totalDados());
		assertTrue(tela.dados().get(0).sucesso());
		assertFalse(tela.dados().get(2).sucesso());
		assertEquals("Rumor verdadeiro de porto", tela.nomeNovoRumor());
		assertFalse(tela.modoDecisao());
		assertTrue(tela.textoLegendaRodape().contains("Sucesso"));
		assertEquals(TEXTO_CONFIRMAR, tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		pintar(tela);

		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
		assertEquals(1, enviados.size(), "confirmar não reenvia comandos");
	}

	@Test
	void falhaNoTesteExibeMensagemEPodeConfirmar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaObterRumor tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(null, null, List.of())));
		aguardarComando(enviados,
				c -> "OBTER".equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultadoObter(false, testeFalha(), 2, 8, null, null, false, false));

		assertEquals("FALHA", tela.textoVeredito());
		assertEquals(Boolean.FALSE, tela.sucesso());
		assertEquals(2, tela.dados().size());
		assertEquals(0, tela.sucessosDados());
		assertTrue(tela.textoLegendaRodape().contains("Falha no teste"));
		assertEquals(TEXTO_CONFIRMAR, tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		pintar(tela);

		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void decisaoDeLimiteMostraDoisRumoresERoteiaEscolha() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		JsonObject atual = rumorJson("RUMOR-01", "Rumor Atual", "P01", "PORTO", "INFLUENCIA", 5);
		JsonObject novo = rumorJson("RUMOR-02", "Rumor Novo", "Z01", "RASTREAR", "RASTREAR", 0);
		JsonObject decisao = decisaoLimite("RUMOR_ESCOLHA_1", "RUMOR-01", "RUMOR-02");
		TelaObterRumor tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(atual, null, List.of())));
		aguardarComando(enviados,
				c -> "OBTER".equals(c.getString("operacao").orElse("")));

		barramento.publicar(resultadoObter(true, testeSucesso(), 2, 8, null, novo, true, false));
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payload(atual, decisao, List.of())));

		assertTrue(tela.modoDecisao());
		assertEquals("Rumor Atual", tela.nomeRumorAtual());
		assertEquals("Rumor Novo", tela.nomeNovoRumor());
		assertTrue(tela.botaoManter().isVisible());
		assertTrue(tela.botaoTrocar().isVisible());
		assertTrue(tela.botaoManter().isEnabled());
		assertTrue(tela.botaoTrocar().isEnabled());
		assertFalse(tela.botaoConfirmarTela().isEnabled(),
				"com a decisão pendente o rodapé aguarda a escolha");
		assertEquals("ESCOLHA UM RUMOR PARA CONTINUAR", tela.botaoConfirmarTela().getText());
		pintar(tela);

		tela.botaoTrocar().doClick();
		EventoJogo escolha = aguardarComando(enviados,
				c -> Partida.ACAO_RESOLVER_DECISAO.equals(c.getString("acao").orElse("")));
		assertEquals("RUMOR_ESCOLHA_1", escolha.getString("decisaoId").orElse(""));
		assertEquals("RUMOR-02", escolha.getString("opcao").orElse(""));

		barramento.publicar(resultadoDecisao("RUMOR-02"));
		assertTrue(tela.decisaoResolvida());
		assertFalse(tela.escolhaMantemAtual());
		assertFalse(tela.botaoManter().isVisible());
		assertFalse(tela.botaoTrocar().isVisible());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		assertEquals(TEXTO_CONFIRMAR, tela.botaoConfirmarTela().getText());
		pintar(tela);

		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void decisaoDeLimiteMantemRumorAtualQuandoEscolhido() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		JsonObject atual = rumorJson("RUMOR-01", "Rumor Atual", "P01", "PORTO", "INFLUENCIA", 5);
		JsonObject novo = rumorJson("RUMOR-02", "Rumor Novo", "Z01", "RASTREAR", "RASTREAR", 0);
		JsonObject decisao = decisaoLimite("RUMOR_ESCOLHA_2", "RUMOR-01", "RUMOR-02");
		TelaObterRumor tela = tela(enviados, barramento, new ArrayList<>());
		tela.iniciar(ModelosTeste.visao(payload(atual, null, List.of())));
		aguardarComando(enviados,
				c -> "OBTER".equals(c.getString("operacao").orElse("")));
		barramento.publicar(resultadoObter(true, testeSucesso(), 2, 8, null, novo, true, false));
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payload(atual, decisao, List.of())));

		tela.botaoManter().doClick();
		EventoJogo escolha = aguardarComando(enviados,
				c -> Partida.ACAO_RESOLVER_DECISAO.equals(c.getString("acao").orElse("")));
		assertEquals("RUMOR-01", escolha.getString("opcao").orElse(""));

		barramento.publicar(resultadoDecisao("RUMOR-01"));
		assertTrue(tela.decisaoResolvida());
		assertTrue(tela.escolhaMantemAtual());
		assertTrue(tela.textoLegendaRodape().contains("manteve o rumor atual"));
	}

	@Test
	void erroDoServidorExibeErroEPermiteVoltar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaObterRumor tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(null, null, List.of())));
		aguardarComando(enviados,
				c -> "OBTER".equals(c.getString("operacao").orElse("")));

		barramento.publicar(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1,
				JsonObject.builder()
						.put("codigo", "OURO_INSUFICIENTE")
						.put("mensagem", "Ouro insuficiente para obter rumor")
						.build()));

		assertEquals("ERRO", tela.textoVeredito());
		assertEquals(TEXTO_CONFIRMAR, tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		pintar(tela);
		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}

	@Test
	void atividadeJaUsadaNaoEnviaComandoEPermiteVoltar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Boolean> voltou = new ArrayList<>();
		TelaObterRumor tela = tela(enviados, barramento, voltou);
		tela.iniciar(ModelosTeste.visao(payload(null, null, List.of(AcaoPorto.ATIVIDADE_RUMOR))));

		assertTrue(enviados.isEmpty(), "atividade já usada não deve reenviar OBTER");
		assertEquals("ERRO", tela.textoVeredito());
		assertEquals(TEXTO_CONFIRMAR, tela.botaoConfirmarTela().getText());
		assertTrue(tela.botaoConfirmarTela().isEnabled());
		tela.botaoConfirmarTela().doClick();
		assertTrue(tela.operacaoConfirmada());
		assertEquals(1, voltou.size());
	}
}
