package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.JButton;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaEstaleiroTest {

	private static JsonObject danos(int casco, int mastros, int carga, int canhoes, int tripulacao) {
		return JsonObject.builder()
				.put("casco", BigDecimal.valueOf(casco))
				.put("mastros", BigDecimal.valueOf(mastros))
				.put("carga", BigDecimal.valueOf(carga))
				.put("tripulacao", BigDecimal.valueOf(tripulacao))
				.put("canhoes", BigDecimal.valueOf(canhoes))
				.build();
	}

	private static JsonObject modificacaoPorto(String tipo, boolean revelada) {
		JsonObject.Builder builder = JsonObject.builder().put("revelada", revelada);
		if (revelada && tipo != null) {
			TipoModificacao modificacao = TipoModificacao.valueOf(tipo);
			builder.put("modificacao", modificacao.name())
					.put("rotulo", modificacao.rotulo())
					.put("efeito", modificacao.efeito());
		}
		return builder.build();
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, int acoes, boolean portoAberto,
			List<String> modificacoes, List<String> armas, String modificacaoPorto, boolean modificacaoRevelada,
			List<String> atividades, boolean cascoUsado) {
		return payload(jogadorAtivo, ouro, acoes, portoAberto, modificacoes, armas, modificacaoPorto,
				modificacaoRevelada, atividades, cascoUsado, 0);
	}

	private static JsonObject payload(String jogadorAtivo, int ouro, int acoes, boolean portoAberto,
			List<String> modificacoes, List<String> armas, String modificacaoPorto, boolean modificacaoRevelada,
			List<String> atividades, boolean cascoUsado, int danoTripulacao) {
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", jogadorAtivo)
				.put("acoesRestantes", BigDecimal.valueOf(acoes))
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P02")
								.put("nome", "Havana")
								.put("nacionalidade", "ESPANHA")
								.put("modificacao", modificacaoPorto(modificacaoPorto, modificacaoRevelada))
								.build()))
						.build())
				.build();
		JsonObject.Builder recursos = JsonObject.builder()
				.put("ouro", BigDecimal.valueOf(ouro))
				.put("capitao", JsonObject.builder()
						.put("id", "CAP-01").put("nome", "Edward Taylor")
						.put("nacionalidade", "ESPANHA").build())
				.put("navio", JsonObject.builder()
						.put("id", "NAV-1").put("tipo", "GALEAO").put("tipoRotulo", "Galeão")
						.put("rigidez", BigDecimal.valueOf(4))
						.put("carga", BigDecimal.valueOf(5))
						.put("tripulacao", BigDecimal.valueOf(4))
						.put("canhoes", BigDecimal.valueOf(4))
						.put("manobrabilidade", BigDecimal.valueOf(2))
						.build())
				.put("danos", danos(2, 1, 0, 0, danoTripulacao))
				.put("locaisImpacto", JsonObject.builder()
						.put("casco", BigDecimal.valueOf(4))
						.put("mastros", BigDecimal.valueOf(4))
						.put("carga", BigDecimal.valueOf(5))
						.put("tripulacao", BigDecimal.valueOf(4))
						.put("canhoes", BigDecimal.valueOf(4))
						.build())
				.putStrings("modificacoes", modificacoes)
				.putStrings("armasEspeciais", armas)
				.put("carga", JsonArray.empty());
		if (cascoUsado) {
			recursos.put("cascoReforcadoUsado", true);
		}
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", recursos.build())
				.build();
		if (portoAberto) {
			privada = JsonObject.builder()
					.put("jogador", "J1")
					.put("recursos", recursos.build())
					.put("porto", JsonObject.builder()
							.put("porto", "P02")
							.putStrings("atividadesUtilizadas", atividades)
							.build())
					.build();
		}
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static JsonObject padrao() {
		return payload("J1", 100, 2, true, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false);
	}

	private static JsonObject resultadoAplicado(String detalhe, String servico) {
		return JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder()
						.put("detalhe", detalhe)
						.put("servico", servico)
						.build())
				.build();
	}

	private static void aplicarResultado(TelaEstaleiro tela, String detalhe, String servico) {
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
				resultadoAplicado(detalhe, servico))));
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

	@SuppressWarnings("unchecked")
	private static <T extends Component> T achar(Container raiz, Class<T> tipo, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente) && componente instanceof JButton botao
					&& nome.equals(botao.getName())) {
				return (T) botao;
			}
			if (componente instanceof Container container) {
				T encontrado = achar(container, tipo, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static void assertComandoEstaleiro(EventoJogo comando, String servico) {
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
		assertEquals(AcaoPorto.ATIVIDADE_ESTALEIRO, comando.getString("atividade").orElse(""));
		assertEquals(servico, comando.getString("servico").orElse(""));
	}

	private static void confirmar(TelaEstaleiro tela) {
		JButton confirmar = tela.botaoConfirmar();
		assertNotNull(confirmar);
		assertTrue(confirmar.isEnabled(), "confirmação deveria estar habilitada");
		confirmar.doClick();
	}

	@Test
	void iniciarSemPortoAbertoNaoEnviaComando() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));
		Thread.sleep(60);
		assertTrue(enviados.isEmpty(), "o estaleiro só envia comando ao confirmar o carrinho");
		assertFalse(tela.botaoConfirmar().isEnabled(), "carrinho vazio não pode ser confirmado");
	}

	@Test
	void reparoSelecionaNoCarrinhoEEnviaApenasAoConfirmar() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton repararCasco = achar(tela, JButton.class, "reparar-CASCO");
		JButton repararTudoCasco = achar(tela, JButton.class, "repararTudo-CASCO");
		assertNotNull(repararCasco);
		assertNotNull(repararTudoCasco);
		assertTrue(repararCasco.isEnabled());
		assertTrue(repararTudoCasco.getText().contains("4 Ouro"), "2 pontos de dano custam 4 Ouro");

		repararCasco.doClick();
		Thread.sleep(60);
		assertTrue(enviados.isEmpty(), "adicionar ao carrinho não envia comando");
		assertTrue(repararCasco.getText().contains("NO CARRINHO"));
		assertTrue(tela.botaoConfirmar().isEnabled());

		confirmar(tela);
		EventoJogo um = aguardarComando(enviados,
				comando -> "REPARAR".equals(comando.getString("servico").orElse("")));
		assertComandoEstaleiro(um, AcaoPorto.SERVICO_REPARAR);
		assertEquals("CASCO", um.getString("local").orElse(""));
		assertEquals(1, um.getNumber("pontos").orElseThrow().intValue());

		JButton repararTudoCarga = achar(tela, JButton.class, "repararTudo-CARGA");
		assertNotNull(repararTudoCarga);
		assertFalse(repararTudoCarga.isEnabled(), "local sem dano não pode ser reparado");
		assertEquals("SEM DANO", repararTudoCarga.getText());
	}

	@Test
	void repararTudoUsaTotalDePontosDoLocal() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton repararTudoCasco = achar(tela, JButton.class, "repararTudo-CASCO");
		assertNotNull(repararTudoCasco);
		repararTudoCasco.doClick();
		confirmar(tela);
		EventoJogo tudo = aguardarComando(enviados,
				comando -> "REPARAR".equals(comando.getString("servico").orElse("")));
		assertEquals("CASCO", tudo.getString("local").orElse(""));
		assertEquals(2, tudo.getNumber("pontos").orElseThrow().intValue());
	}

	@Test
	void selecionarMesmoReparoNovamenteRemoveDoCarrinho() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton repararCasco = achar(tela, JButton.class, "reparar-CASCO");
		assertNotNull(repararCasco);
		repararCasco.doClick();
		assertTrue(repararCasco.getText().contains("NO CARRINHO"));
		repararCasco.doClick();
		assertFalse(repararCasco.getText().contains("NO CARRINHO"));
		assertFalse(tela.botaoConfirmar().isEnabled(), "carrinho ficou vazio");
		assertTrue(enviados.isEmpty());
	}

	@Test
	void reparoJaRealizadoPermiteContinuarReparandoNaMesmaAcaoDePorto() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REPARAR)), false)));

		JButton repararCasco = achar(tela, JButton.class, "reparar-CASCO");
		assertNotNull(repararCasco);
		assertTrue(repararCasco.isEnabled(), "reparo pode ser repetido enquanto houver dano");
		repararCasco.doClick();
		assertTrue(repararCasco.getText().contains("NO CARRINHO"));
		confirmar(tela);
		EventoJogo reparo = aguardarComando(enviados,
				enviado -> "REPARAR".equals(enviado.getString("servico").orElse("")));
		assertEquals("CASCO", reparo.getString("local").orElse(""));
	}

	@Test
	void reparoSelecionaVariosLocaisNoCarrinhoEEnviaEmSequencia() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton repararCasco = achar(tela, JButton.class, "repararTudo-CASCO");
		JButton repararMastros = achar(tela, JButton.class, "reparar-MASTROS");
		assertNotNull(repararCasco);
		assertNotNull(repararMastros);
		repararCasco.doClick();
		repararMastros.doClick();
		assertTrue(repararCasco.getText().contains("NO CARRINHO"));
		assertTrue(repararMastros.getText().contains("NO CARRINHO"));

		confirmar(tela);
		EventoJogo primeiro = aguardarComando(enviados,
				enviado -> "REPARAR".equals(enviado.getString("servico").orElse(""))
						&& "CASCO".equals(enviado.getString("local").orElse("")));
		assertEquals(2, primeiro.getNumber("pontos").orElseThrow().intValue());
		aplicarResultado(tela, "Reparou 2 pontos", AcaoPorto.SERVICO_REPARAR);

		EventoJogo segundo = aguardarComando(enviados,
				enviado -> "REPARAR".equals(enviado.getString("servico").orElse(""))
						&& "MASTROS".equals(enviado.getString("local").orElse("")));
		assertEquals(1, segundo.getNumber("pontos").orElseThrow().intValue());
		aplicarResultado(tela, "Reparou 1 ponto", AcaoPorto.SERVICO_REPARAR);
		assertFalse(tela.botaoConfirmar().isEnabled(), "carrinho foi concluído");
	}

	@Test
	void detalhesDoNavioComparaEAdicionaAoCarrinho() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton galeao = achar(tela, JButton.class, "detalhesNavio-GALEAO");
		assertNotNull(galeao);
		assertFalse(galeao.isEnabled(), "a embarcação atual não pode ser comprada");
		assertEquals("SEU NAVIO", galeao.getText());
		assertNull(achar(tela, JButton.class, "detalhesNavio-MAN_O_WAR"));

		JButton detalhesFragata = achar(tela, JButton.class, "detalhesNavio-FRAGATA");
		assertNotNull(detalhesFragata);
		assertTrue(detalhesFragata.isEnabled());
		assertEquals("VER DETALHES", detalhesFragata.getText());
		detalhesFragata.doClick();
		assertNotNull(achar(tela, JButton.class, "voltarDetalhesNavio"));

		JButton comprarFragata = achar(tela, JButton.class, "comprarNavio-FRAGATA");
		assertNotNull(comprarFragata);
		assertTrue(comprarFragata.isEnabled());
		comprarFragata.doClick();
		assertTrue(enviados.isEmpty(), "adicionar ao carrinho não envia comando");
		assertTrue(comprarFragata.getText().contains("REMOVER DO CARRINHO"));

		confirmar(tela);
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "COMPRAR_NAVIO".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(comando, AcaoPorto.SERVICO_COMPRAR_NAVIO);
		assertEquals("FRAGATA", comando.getString("navio").orElse(""));
	}

	@Test
	void instalacaoSoFicaDisponivelParaAModificacaoReveladaDoPorto() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton casco = achar(tela, JButton.class, "modificacao-CASCO_REFORCADO");
		JButton puas = achar(tela, JButton.class, "modificacao-PUAS");
		assertNotNull(casco);
		assertNotNull(puas);
		assertTrue(casco.isEnabled());
		assertTrue(casco.getText().startsWith("INSTALAR"));
		assertFalse(puas.isEnabled(), "apenas a modificação do porto pode ser instalada");

		casco.doClick();
		assertTrue(casco.getText().contains("NO CARRINHO"));
		confirmar(tela);
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "COMPRAR_MODIFICACAO".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(comando, AcaoPorto.SERVICO_MODIFICACAO);
	}

	@Test
	void modificacaoCompradaMostraCompradoEReativacaoDeCascoUsaServicoProprio() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of("CASCO_REFORCADO"), List.of(),
				"CASCO_REFORCADO", true, List.of(), false)));

		JButton casco = achar(tela, JButton.class, "modificacao-CASCO_REFORCADO");
		assertNotNull(casco);
		assertFalse(casco.isEnabled());
		assertTrue(casco.getText().contains("COMPRADO"));

		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of("CASCO_REFORCADO"), List.of(),
				"CASCO_REFORCADO", true, List.of(), true)));
		assertTrue(casco.isEnabled(), "casco reforçado inativo pode ser reativado no porto");
		assertEquals("REATIVAR", casco.getText());
		casco.doClick();
		assertTrue(casco.getText().contains("NO CARRINHO"));
		confirmar(tela);
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "REATIVAR_CASCO".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(comando, AcaoPorto.SERVICO_REATIVAR_CASCO);
	}

	@Test
	void armaEspecialCompraCartaClassificadaEVendeCartaPossuida() {
		Catalogo catalogo = CatalogoXml.carregar();
		String ganchosId = catalogo.cartas(TipoCarta.ARMA_ESPECIAL).stream()
				.filter(carta -> ArmasEspeciais.classificarEstruturado(carta).orElse(null)
						== ArmasEspeciais.Tipo.GANCHOS)
				.map(Carta::id)
				.findFirst()
				.orElseThrow();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(catalogo, enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		JButton ganchos = achar(tela, JButton.class, "arma-GANCHOS");
		assertNotNull(ganchos);
		assertTrue(ganchos.getText().contains("COMPRAR"));
		ganchos.doClick();
		assertTrue(ganchos.getText().contains("NO CARRINHO"));
		confirmar(tela);
		EventoJogo compra = aguardarComando(enviados,
				enviado -> "ARMA_ESPECIAL".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(compra, AcaoPorto.SERVICO_ARMA_ESPECIAL);
		assertEquals("COMPRAR", compra.getString("operacao").orElse(""));
		assertEquals(ganchosId, compra.getString("arma").orElse(""));

		List<EventoJogo> vendidos = new CopyOnWriteArrayList<>();
		TelaEstaleiro telaVenda = new TelaEstaleiro(catalogo, vendidos::add, null, () -> {
		});
		telaVenda.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of(), List.of("CARTA-ARMA_ESPECIAL-05"),
				"CASCO_REFORCADO", true, List.of(), false)));
		JButton corrente = achar(telaVenda, JButton.class, "arma-TIROS_DE_CORRENTE");
		assertNotNull(corrente);
		assertTrue(corrente.getText().contains("VENDER"));
		corrente.doClick();
		confirmar(telaVenda);
		EventoJogo venda = aguardarComando(vendidos,
				enviado -> "ARMA_ESPECIAL".equals(enviado.getString("servico").orElse("")));
		assertEquals("VENDER", venda.getString("operacao").orElse(""));
		assertEquals("CARTA-ARMA_ESPECIAL-05", venda.getString("arma").orElse(""));
	}

	@Test
	void tripulacaoUsaAtividadePropriaDeRecrutamento() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false, 2)));

		JButton contratar = achar(tela, JButton.class, "contratarTripulacao");
		assertNotNull(contratar);
		assertTrue(contratar.isEnabled(), "há tripulantes faltando");
		contratar.doClick();
		assertTrue(contratar.getText().contains("NO CARRINHO"));
		confirmar(tela);
		EventoJogo comando = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_RECRUTAR.equals(enviado.getString("atividade").orElse("")));
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
		assertFalse(comando.getString("servico").isPresent(),
				"recrutamento é atividade própria, sem serviço do estaleiro");
	}

	@Test
	void confirmacaoAplicaCarrinhoEmSequenciaEMantemEstaleiroAberto() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		achar(tela, JButton.class, "reparar-CASCO").doClick();
		achar(tela, JButton.class, "modificacao-CASCO_REFORCADO").doClick();
		achar(tela, JButton.class, "arma-GANCHOS").doClick();
		confirmar(tela);

		EventoJogo primeiro = aguardarComando(enviados,
				enviado -> "REPARAR".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(primeiro, AcaoPorto.SERVICO_REPARAR);
		assertTrue(tela.botaoConfirmar().getText().contains("APLICANDO"));
		assertFalse(tela.botaoConfirmar().isEnabled());

		aplicarResultado(tela, "Reparou 1 ponto", AcaoPorto.SERVICO_REPARAR);
		EventoJogo segundo = aguardarComando(enviados,
				enviado -> "COMPRAR_MODIFICACAO".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(segundo, AcaoPorto.SERVICO_MODIFICACAO);

		aplicarResultado(tela, "Comprou modificação", AcaoPorto.SERVICO_MODIFICACAO);
		EventoJogo terceiro = aguardarComando(enviados,
				enviado -> "ARMA_ESPECIAL".equals(enviado.getString("servico").orElse("")));
		assertComandoEstaleiro(terceiro, AcaoPorto.SERVICO_ARMA_ESPECIAL);

		aplicarResultado(tela, "Comprou arma", AcaoPorto.SERVICO_ARMA_ESPECIAL);
		assertFalse(tela.operacaoConfirmada());
		assertTrue(tela.textoFeedback().contains("Comprou arma"));
		assertFalse(tela.botaoConfirmar().isEnabled(), "carrinho foi concluído");
	}

	@Test
	void erroDuranteAConfirmacaoInterrompeFilaEMantemPendentes() throws Exception {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), enviados::add, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(padrao()));

		achar(tela, JButton.class, "reparar-CASCO").doClick();
		achar(tela, JButton.class, "modificacao-CASCO_REFORCADO").doClick();
		confirmar(tela);
		aguardarComando(enviados, enviado -> "REPARAR".equals(enviado.getString("servico").orElse("")));

		JsonObject erro = JsonObject.builder()
				.put("codigo", "OURO_INSUFICIENTE")
				.put("mensagem", "Ouro insuficiente para reparar")
				.build();
		tela.aoReceberErro(ModelosTeste.erro(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1, erro)));
		Thread.sleep(40);

		assertTrue(tela.textoFeedback().contains("OURO_INSUFICIENTE"));
		assertFalse(tela.botaoConfirmar().getText().contains("APLICANDO"));
		assertTrue(tela.botaoConfirmar().isEnabled(), "o serviço que falhou permanece no carrinho");
		assertEquals(1, enviados.size(), "a fila não deve continuar após o erro");
	}

	@Test
	void ouroInsuficienteDesabilitaServicosEAConfirmacao() {
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 3, 2, true, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false)));

		JButton repararTudo = achar(tela, JButton.class, "repararTudo-CASCO");
		JButton repararUm = achar(tela, JButton.class, "reparar-CASCO");
		assertNotNull(repararTudo);
		assertNotNull(repararUm);
		assertFalse(repararTudo.isEnabled(), "reparo de 4 Ouro não cabe em 3 Ouro");
		assertTrue(repararUm.isEnabled(), "reparo de 2 Ouro cabe em 3 Ouro");

		repararUm.doClick();
		JButton casco = achar(tela, JButton.class, "modificacao-CASCO_REFORCADO");
		JButton arma = achar(tela, JButton.class, "arma-GANCHOS");
		assertNotNull(casco);
		assertNotNull(arma);
		assertFalse(casco.isEnabled(), "2 + 3 Ouro excede os 3 Ouro disponíveis");
		assertFalse(arma.isEnabled(), "2 + 3 Ouro excede os 3 Ouro disponíveis");
		assertTrue(tela.botaoConfirmar().isEnabled(), "o reparo selecionado ainda cabe no ouro");

		JButton detalhes = achar(tela, JButton.class, "detalhesNavio-FRAGATA");
		detalhes.doClick();
		JButton comprar = achar(tela, JButton.class, "comprarNavio-FRAGATA");
		assertNotNull(comprar);
		assertFalse(comprar.isEnabled(), "custo líquido da Fragata excede o ouro disponível");
	}

	@Test
	void modificacaoComAtributoNoLimiteFicaDesabilitada() {
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of(), List.of(), "PORAO_ESTENDIDO", true,
				List.of(), false)));

		JButton porao = achar(tela, JButton.class, "modificacao-PORAO_ESTENDIDO");
		assertNotNull(porao);
		assertFalse(porao.isEnabled(), "carga já está em 5");
		assertTrue(porao.getToolTipText().contains("Limite máximo atingido"));
	}

	@Test
	void sairComCarrinhoPedeConfirmacaoAntesDeDescartar() {
		List<Integer> voltas = new ArrayList<>();
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(padrao()));

		achar(tela, JButton.class, "reparar-CASCO").doClick();
		JButton sair = tela.botaoVoltar();
		sair.doClick();
		assertTrue(voltas.isEmpty(), "primeiro clique apenas avisa");
		assertTrue(sair.getText().contains("DESCARTAR"));
		assertTrue(tela.textoFeedback().contains("DESCARTAR E SAIR"));

		sair.doClick();
		assertEquals(1, voltas.size());
	}

	@Test
	void foraDaVezDesabilitaServicos() {
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J2", 100, 2, false, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false, 2)));

		JButton repararCasco = achar(tela, JButton.class, "reparar-CASCO");
		JButton fragata = achar(tela, JButton.class, "detalhesNavio-FRAGATA");
		JButton casco = achar(tela, JButton.class, "modificacao-CASCO_REFORCADO");
		JButton ganchos = achar(tela, JButton.class, "arma-GANCHOS");
		JButton tripulacao = achar(tela, JButton.class, "contratarTripulacao");
		assertNotNull(repararCasco);
		assertNotNull(fragata);
		assertNotNull(casco);
		assertNotNull(ganchos);
		assertNotNull(tripulacao);
		assertFalse(repararCasco.isEnabled());
		assertFalse(fragata.isEnabled());
		assertFalse(casco.isEnabled());
		assertFalse(ganchos.isEnabled());
		assertFalse(tripulacao.isEnabled());
	}

	@Test
	void acaoDePortoAbertaPermiteServicosMesmoSemAcoesRestantes() {
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 0, true, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false)));

		JButton repararCasco = achar(tela, JButton.class, "reparar-CASCO");
		assertNotNull(repararCasco);
		assertTrue(repararCasco.isEnabled(),
				"com a ação de porto já aberta, os serviços seguem disponíveis mesmo sem ações restantes");

		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 0, false, List.of(), List.of(), "CASCO_REFORCADO", true,
				List.of(), false)));
		assertFalse(repararCasco.isEnabled(), "sem ação de porto aberta e sem ações, não pode iniciar serviço");
	}

	@Test
	void estadoAtualizaModificacaoEListaDeArmas() {
		TelaEstaleiro tela = new TelaEstaleiro(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("J1", 100, 2, true, List.of(), List.of("CARTA-ARMA_ESPECIAL-01"),
				"CASCO_REFORCADO", false, List.of(), false)));

		JButton casco = achar(tela, JButton.class, "modificacao-CASCO_REFORCADO");
		assertNotNull(casco);
		assertFalse(casco.isEnabled(), "modificação virada para baixo não pode ser instalada");
		JButton ganchos = achar(tela, JButton.class, "arma-GANCHOS");
		assertNotNull(ganchos);
		assertTrue(ganchos.getText().contains("VENDER"));
	}
}
