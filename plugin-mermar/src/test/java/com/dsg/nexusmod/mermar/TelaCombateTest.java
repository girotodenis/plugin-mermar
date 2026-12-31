package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import javax.swing.JToggleButton;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoCombateTripulacaoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoLocalImpactoEspecialista;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaCombateTest {

	private static JsonObject participante(String id, String papel, String capitao, String nome) {
		return JsonObject.builder()
				.put("id", id)
				.put("papel", papel)
				.put("tipo", "JOGADOR")
				.put("nome", nome)
				.put("capitaoId", "CAP-" + id)
				.put("capitaoNome", capitao)
				.put("nacionalidade", "INGLATERRA")
				.put("categoria", "")
				.put("navioTipo", "FRAGATA")
				.put("navioTipoRotulo", "Fragata")
				.put("casco", BigDecimal.valueOf(4))
				.put("cascoMax", BigDecimal.valueOf(4))
				.put("velame", BigDecimal.valueOf(4))
				.put("velameMax", BigDecimal.valueOf(4))
				.put("tripulacao", BigDecimal.valueOf(3))
				.put("tripulacaoMax", BigDecimal.valueOf(3))
				.put("canhoes", BigDecimal.valueOf(2))
				.put("canhoesMax", BigDecimal.valueOf(2))
				.put("carga", BigDecimal.valueOf(2))
				.put("cargaMax", BigDecimal.valueOf(2))
				.put("manobrabilidade", BigDecimal.valueOf(3))
				.put("navegacao", BigDecimal.valueOf(3))
				.put("lideranca", BigDecimal.valueOf(2))
				.put("afundado", false)
				.put("destruidos", JsonArray.empty())
				.build();
	}

	private static JsonObject payload(String papel, boolean emCombate, boolean encerrado, String decisaoId,
			List<String> opcoes, List<Integer> dadosSelecionaveis, String meuId, String aguardando,
			JsonObject testeAgressor) {
		JsonObject.Builder combate = JsonObject.builder()
				.put("agressor", "J1")
				.put("defensor", "J2")
				.put("numero", BigDecimal.ONE)
				.put("rodada", BigDecimal.ONE)
				.put("fase", encerrado ? "" : "DECLARACAO")
				.put("papel", papel)
				.put("zonaId", "Z09")
				.put("zonaNome", "Port Royal")
				.put("encerrado", encerrado)
				.put("desfecho", encerrado ? "VITORIA_NAVAL" : "EM_ANDAMENTO")
				.put("motivoEncerramento", encerrado ? "Navio defensor afundou" : "")
				.put("vencedor", encerrado ? "J1" : "")
				.put("perdedor", encerrado ? "J2" : "")
				.put("declaracoes", JsonObject.empty())
				.put("impactos", JsonArray.empty())
				.put("impactosPendentes", BigDecimal.ZERO)
				.put("participantes", JsonArray.of(
						participante("J1", "AGRESSOR", "Edward Taylor", "Denis"),
						participante("J2", "DEFENSOR", "Henry Morgan", "Sikuma")));
		if (testeAgressor != null) {
			combate.put("testeAgressor", testeAgressor);
		}
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("emCombate", emCombate)
				.put("combate", combate.build())
				.put("aguardandoJogador", aguardando == null ? "" : aguardando)
				.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
				.put("eventos", JsonArray.of(JsonObject.builder()
						.put("acao", "COMBATE_INICIO")
						.put("detalhe", "Combate naval entre J1 (agressor) e J2 (defensor)")
						.build()))
				.build();
		JsonObject.Builder privada = JsonObject.builder().put("jogador", meuId);
		if (decisaoId != null) {
			JsonObject.Builder decisao = JsonObject.builder()
					.put("id", decisaoId)
					.put("jogador", meuId)
					.put("descricao", "Combate naval (rodada 1): " + meuId + " declara sua ação")
					.put("opcoes", JsonArray.ofStrings(opcoes));
			if (!dadosSelecionaveis.isEmpty()) {
				decisao.put("dadosSelecionaveis", JsonArray.of(dadosSelecionaveis.stream()
						.map(indice -> (JsonValue) new com.dsg.nexusmod.json.JsonNumber(
								BigDecimal.valueOf(indice)))
						.toArray(JsonValue[]::new)));
			}
			privada.put("decisaoPendente", decisao.build());
		}
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada.build())
				.build();
	}

	private static JsonObject testeComDados() {
		return JsonObject.builder()
				.put("pericia", "NAVEGACAO")
				.put("quantidadeDados", BigDecimal.valueOf(3))
				.put("sucessos", BigDecimal.valueOf(1))
				.put("sucesso", true)
				.put("dados", JsonArray.of(
						JsonObject.builder().put("face", "SUCESSO_1").put("sucesso", true)
								.put("valorNumerico", BigDecimal.ZERO).build(),
						JsonObject.builder().put("face", "DOIS").put("sucesso", false)
								.put("valorNumerico", BigDecimal.valueOf(2)).build(),
						JsonObject.builder().put("face", "UM").put("sucesso", false)
								.put("valorNumerico", BigDecimal.ONE).build()))
				.build();
	}

	private static JsonObject comTesteDefensor(JsonObject payload, JsonObject teste) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject combate = publica.getObject("combate").orElseThrow();
		JsonObject.Builder novoCombate = JsonObject.builder();
		for (String chave : combate.keys()) {
			novoCombate.put(chave, combate.get(chave));
		}
		novoCombate.put("testeDefensor", teste);
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("combate", novoCombate.build());
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject comProtecoesInicio(JsonObject payload, String jogador, String carta,
			String acao) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject combate = publica.getObject("combate").orElseThrow();
		JsonObject.Builder novoCombate = JsonObject.builder();
		for (String chave : combate.keys()) {
			novoCombate.put(chave, combate.get(chave));
		}
		novoCombate.put("protecoesInicioCombate", JsonArray.of(JsonObject.builder()
				.put("jogador", jogador).put("carta", carta).put("acao", acao).build()));
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("combate", novoCombate.build());
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject comDescricaoDecisao(JsonObject payload, String descricao) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject decisao = privada.getObject("decisaoPendente").orElseThrow();
		JsonObject.Builder novaDecisao = JsonObject.builder();
		for (String chave : decisao.keys()) {
			novaDecisao.put(chave, decisao.get(chave));
		}
		novaDecisao.put("descricao", descricao);
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("decisaoPendente", novaDecisao.build());
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comOpcoesIndisponiveis(JsonObject payload, String... chavesValores) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject decisao = privada.getObject("decisaoPendente").orElseThrow();
		JsonObject.Builder motivos = JsonObject.builder();
		for (int i = 0; i + 1 < chavesValores.length; i += 2) {
			motivos.put(chavesValores[i], chavesValores[i + 1]);
		}
		JsonObject.Builder novaDecisao = JsonObject.builder();
		for (String chave : decisao.keys()) {
			novaDecisao.put(chave, decisao.get(chave));
		}
		novaDecisao.put("opcoesIndisponiveis", motivos.build());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("decisaoPendente", novaDecisao.build());
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comSaquePendente(JsonObject payload, boolean capturar,
			JsonObject... cargas) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("saquePendente", JsonObject.builder()
				.put("alvo", "J2")
				.put("tipoAlvo", "JOGADOR")
				.put("ouroDisponivel", BigDecimal.valueOf(7))
				.put("cargas", JsonArray.of(cargas))
				.put("cartasGloria", JsonArray.ofStrings(List.of("CARTA-GLORIA-01")))
				.put("rumor", "CARTA-RUMOR-01")
				.put("armas", JsonArray.ofStrings(List.of("ARMA-01")))
				.put("especialistas", JsonArray.ofStrings(List.of("CARTA-GLORIA-63")))
				.put("podeCapturarNavio", capturar)
				.build());
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comNpcsPublicos(JsonObject payload, JsonObject... npcs) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("npcs", JsonArray.of(npcs));
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject comEventos(JsonObject payload, JsonObject... eventos) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(eventos));
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject comRelatorioCombate(JsonObject payload, JsonObject rodada,
			JsonObject... impactos) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject combate = publica.getObject("combate").orElseThrow();
		JsonObject.Builder novoCombate = JsonObject.builder();
		for (String chave : combate.keys()) {
			novoCombate.put(chave, combate.get(chave));
		}
		novoCombate.put("rodadas", JsonArray.of(rodada));
		if (impactos.length > 0) {
			novoCombate.put("impactos", JsonArray.of(impactos));
		}
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("combate", novoCombate.build());
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject comNavioPreservado(JsonObject payload, String navio, String navioRotulo,
			String zona, String zonaNome, int danoTotal, boolean escolhaPendente) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("navioPreservado", JsonObject.builder()
				.put("jogador", "J2")
				.put("carta", "CARTA-GLORIA-37")
				.put("cartaNome", "Navio com uma história")
				.put("navio", navio)
				.put("navioRotulo", navioRotulo)
				.put("zona", zona)
				.put("zonaNome", zonaNome)
				.put("danos", JsonObject.builder().put("casco", BigDecimal.ONE)
						.put("mastros", BigDecimal.valueOf(danoTotal - 1)).build())
				.put("danoTotal", BigDecimal.valueOf(danoTotal))
				.put("escolhaPendente", escolhaPendente)
				.put("tripulacaoRecuperada", true)
				.build());
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comImpactos(JsonObject payload, JsonObject... impactos) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject combate = publica.getObject("combate").orElseThrow();
		JsonObject.Builder novoCombate = JsonObject.builder();
		for (String chave : combate.keys()) {
			novoCombate.put(chave, combate.get(chave));
		}
		novoCombate.put("impactos", JsonArray.of(impactos));
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("combate", novoCombate.build());
		return JsonObject.builder().put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", payload.get("visaoPrivada")).build();
	}

	private static JsonObject evento(String acao, String detalhe) {
		return JsonObject.builder().put("acao", acao).put("detalhe", detalhe).build();
	}

	private static JToggleButton dado(Container painel, String nome) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JToggleButton botao && nome.equals(botao.getName())) {
				return botao;
			}
			if (componente instanceof Container filho) {
				JToggleButton encontrado = dado(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static TelaCombate tela(List<EventoJogo> enviados, List<Boolean> voltou) {
		TelaCombate.Enviador enviador = enviados == null ? null : enviados::add;
		return new TelaCombate(CatalogoXml.carregar(), enviador, null, () -> {
			if (voltou != null) {
				voltou.add(true);
			}
		});
	}

	private static void esperar(BooleanSupplier condicao) throws InterruptedException {
		long limite = System.currentTimeMillis() + 3000;
		while (!condicao.getAsBoolean() && System.currentTimeMillis() < limite) {
			Thread.sleep(10);
		}
		assertTrue(condicao.getAsBoolean(), "tempo esgotado aguardando o envio do comando");
	}

	private static void pintar(TelaCombate tela, int largura, int altura) {
		tela.setSize(largura, altura);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void agressorRecebeDecisaoDeDeclaracaoEPodeConfirmar() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());

		tela.iniciar(ModelosTeste.visao(payload("AGRESSOR", true, false, "COMBATE_DECLARACAO_1",
				List.of("ATIRAR", "ABORDAR", "FUGIR"), List.of(), "J1", "", null)));

		assertFalse(tela.emResultado());
		assertEquals("COMBATE_DECLARACAO_1", tela.decisaoIdAtual());
		assertEquals(List.of("ATIRAR", "ABORDAR", "FUGIR"), tela.opcoes());
		assertEquals("AGRESSOR", tela.papel());
		assertEquals(2, tela.participantes().size());
		assertEquals("ATIRAR", tela.opcaoSelecionada());
		assertTrue(tela.botaoPrincipal().isEnabled());
		assertTrue(tela.textoDecisao().contains("declara"));

		tela.selecionarOpcao("ABORDAR");
		assertEquals("ABORDAR", tela.opcaoSelecionada());
		assertTrue(tela.botaoPrincipal().getText().contains("ABORDAR"));

		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, comando.getString("acao").orElse(""));
		assertEquals("COMBATE_DECLARACAO_1", comando.getString("decisaoId").orElse(""));
		assertEquals("ABORDAR", comando.getString("opcao").orElse(""));
		assertTrue(comando.getArray("dados").isEmpty());
	}

	@Test
	void defensorAguardandoAdversarioNaoConsegueConfirmar() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());

		tela.iniciar(ModelosTeste.visao(payload("DEFENSOR", true, false, null, List.of(), List.of(), "J2", "J1", null)));

		assertFalse(tela.emResultado());
		assertEquals("DEFENSOR", tela.papel());
		assertTrue(tela.decisaoIdAtual().isBlank());
		assertFalse(tela.botaoPrincipal().isEnabled());
		assertTrue(tela.botaoPrincipal().getText().startsWith("AGUARDANDO"));
		assertTrue(tela.textoDecisao().contains("Aguardando a decisão de"));
		assertTrue(tela.textoDecisao().contains("Denis"));
	}

	@Test
	void rerrolagemDeGloriaMostraDadosDoAdversarioEEnviaSelecao() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		JsonObject testeDefensor = JsonObject.builder().put("dados", JsonArray.of(
				JsonObject.builder().put("sucesso", false).put("valorNumerico", BigDecimal.valueOf(4)).build()))
				.build();
		tela.iniciar(ModelosTeste.visao(comTesteDefensor(payload("AGRESSOR", true, false, "COMBATE_GLORIA_DADOS_DEFENSOR_9",
				List.of(Partida.OPCAO_NAO_USAR, Partida.ACAO_USAR_CARTA_GLORIA),
				List.of(0), "J1", "J1", testeComDados()), testeDefensor)));
		JToggleButton dado = dado(tela, "dadoCombate:0");
		assertNotNull(dado);
		assertTrue(dado.getText().contains("(4)"));
		tela.selecionarOpcao(Partida.ACAO_USAR_CARTA_GLORIA);
		tela.alternarDado(0);
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals(Partida.ACAO_USAR_CARTA_GLORIA, enviados.get(0).getString("opcao").orElse(""));
		assertEquals(BigDecimal.ZERO, enviados.get(0).getArray("dados").orElseThrow().get(0).toJavaObject());
	}

	@Test
	void decisaoComDadosSelecionaveisEnviaOsDadosMarcados() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());

		tela.iniciar(ModelosTeste.visao(payloadCombateGanchos()));

		assertEquals("COMBATE_GANCHOS_7", tela.decisaoIdAtual());
		assertEquals(List.of("USAR_GANCHOS", "NAO_USAR"), tela.opcoes());
		assertTrue(tela.dadosSelecionados().isEmpty());

		tela.alternarDado(1);
		assertEquals(Set.of(1), tela.dadosSelecionados());
		tela.selecionarOpcao("USAR_GANCHOS");
		tela.confirmar();

		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals("USAR_GANCHOS", comando.getString("opcao").orElse(""));
		assertEquals(1, comando.getArray("dados").orElse(ListaApresentacao.empty()).size());
		assertEquals(BigDecimal.ONE, comando.getArray("dados").orElseThrow().get(0).toJavaObject());
	}

	private static JsonObject payloadCombateGanchos() {
		JsonObject decisao = JsonObject.builder()
				.put("id", "COMBATE_GANCHOS_7")
				.put("jogador", "J1")
				.put("descricao", "Ganchos de J1: repetir dados de Navegação?")
				.put("opcoes", JsonArray.ofStrings(List.of("USAR_GANCHOS", "NAO_USAR")))
				.put("dadosSelecionaveis", JsonArray.of(
						new com.dsg.nexusmod.json.JsonNumber(BigDecimal.ZERO),
						new com.dsg.nexusmod.json.JsonNumber(BigDecimal.ONE),
						new com.dsg.nexusmod.json.JsonNumber(BigDecimal.valueOf(2))))
				.build();
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.ONE)
				.put("emCombate", true)
				.put("aguardandoJogador", "J1")
				.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
				.put("combate", JsonObject.builder()
						.put("agressor", "J1")
						.put("defensor", "J2")
						.put("numero", BigDecimal.ONE)
						.put("rodada", BigDecimal.ONE)
						.put("fase", "GANCHOS")
						.put("papel", "AGRESSOR")
						.put("zonaNome", "Port Royal")
						.put("encerrado", false)
						.put("desfecho", "EM_ANDAMENTO")
						.put("participantes", JsonArray.of(
								participante("J1", "AGRESSOR", "Edward Taylor", "Denis"),
								participante("J2", "DEFENSOR", "Henry Morgan", "Sikuma")))
						.put("testeAgressor", testeComDados())
						.put("declaracoes", JsonObject.builder()
								.put("J1", "ABORDAR").put("J2", "ATIRAR").build())
						.put("impactos", JsonArray.empty())
						.put("impactosPendentes", BigDecimal.ZERO)
						.build())
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("decisaoPendente", decisao)
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	@Test
	void decisaoDeInicioDeCombateMostraAcaoProtegidaEStatusDaNeblina() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		JsonObject base = payload("AGRESSOR", true, false, "COMBATE_INICIO_GLORIA_1",
				List.of("ATIRAR", "ABORDAR", "FUGIR", Partida.OPCAO_NAO_USAR), List.of(), "J1", "", null);
		tela.iniciar(ModelosTeste.visao(comProtecoesInicio(base, "J2", "Neblina", "ATIRAR")));

		assertEquals("COMBATE_INICIO_GLORIA_1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of("ATIRAR", "ABORDAR", "FUGIR",
				Partida.OPCAO_NAO_USAR)));
		assertTrue(tela.statusProtecaoInicio().contains("Neblina: proteção ativa"));
		assertTrue(tela.statusRodape().contains("Neblina: proteção ativa"));
		tela.selecionarOpcao("ABORDAR");
		assertTrue(tela.botaoPrincipal().getText().contains("PROTEGER ABORDAR"));
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals("COMBATE_INICIO_GLORIA_1", comando.getString("decisaoId").orElse(""));
		assertEquals("ABORDAR", comando.getString("opcao").orElse(""));
		pintar(tela, 1080, 757);
	}

	@Test
	void decisaoDeCancelamentoDoMestreAtiradorMostraUsoRestanteEImunidades() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String descricao = "Mestre atirador: cancelar o impacto de J1 em J2 nos Canhões "
				+ "(1 uso por batalha; uso restante: 1)? O portador é imune a Rerrolar canhão e Tiro frouxo.";
		JsonObject base = comDescricaoDecisao(payload("DEFENSOR", true, false,
				Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO + "1",
				List.of(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, Partida.OPCAO_NAO_USAR),
				List.of(), "J2", "", null), descricao);
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_ESPECIALISTA",
						"Mestre atirador: impacto de J1 em J2 nos Canhões cancelado (1 uso por batalha)"),
				evento("COMBATE_IMPACTO",
						"Impacto de J1 em J2 em CANHOES cancelado por Mestre atirador"));
		tela.iniciar(ModelosTeste.visao(comRegistro));

		assertEquals(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO + "1", tela.decisaoIdAtual());
		assertTrue(tela.textoDecisao().contains("Mestre atirador"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("uso restante: 1"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("imune a Rerrolar canhão e Tiro frouxo"),
				tela.textoDecisao());
		tela.selecionarOpcao(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);
		assertTrue(tela.botaoPrincipal().getText().contains("USAR MESTRE ATIRADOR"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Mestre atirador") && texto.contains("cancelado")),
				tela.eventosRegistro().toString());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_ESPECIALISTA_IMPACTO + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, comando.getString("opcao").orElse(""));
		pintar(tela, 1080, 757);
	}

	@Test
	void decisaoDeReacaoDeImpactoExibeTiroFrouxoERegistraReflexao() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		JsonObject base = comDescricaoDecisao(payload("DEFENSOR", true, false,
				Partida.DECISAO_COMBATE_REACAO_IMPACTO + "1",
				List.of("CARTA-GLORIA-31@REFLETIR", Partida.OPCAO_NAO_USAR),
				List.of(), "J2", "", null),
				"Tiro frouxo: cancelar o impacto de J1 em J2 (MASTROS) e refleti-lo ao atacante?");
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_REACAO_GLORIA",
						"Tiro frouxo: impacto de J1 em J2 (MASTROS) cancelado e refletido ao atacante J1"),
				evento("COMBATE_IMPACTO",
						"Impacto de J1 em J2 refletido ao atacante: MASTROS"));
		tela.iniciar(ModelosTeste.visao(comRegistro));

		assertEquals(Partida.DECISAO_COMBATE_REACAO_IMPACTO + "1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of("CARTA-GLORIA-31@REFLETIR",
				Partida.OPCAO_NAO_USAR)), tela.opcoes().toString());
		assertTrue(tela.textoDecisao().contains("Tiro frouxo"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("refleti-lo"), tela.textoDecisao());
		tela.selecionarOpcao("CARTA-GLORIA-31@REFLETIR");
		assertTrue(tela.botaoPrincipal().getText().contains("USAR TIRO FROUXO"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_REACAO_IMPACTO + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals("CARTA-GLORIA-31@REFLETIR", comando.getString("opcao").orElse(""));
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Tiro frouxo")
						&& texto.contains("refletido ao atacante")),
				tela.eventosRegistro().toString());
		pintar(tela, 1080, 757);
	}

	@Test
	void decisaoDeRecargaRapidaExibeDadosSucessosNovaLocalizacaoERegistro() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcao = "CARTA-GLORIA-28@GERAR_IMPACTOS";
		String descricao = "Recarga rápida: após causar 2 impacto(s) de canhão, rolar 2 dado(s) para gerar "
				+ "novos impactos em J2 com nova localização? Cada sucesso gera 1 novo impacto; "
				+ "a carta é descartada ao confirmar.";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				Partida.DECISAO_COMBATE_RECARGA_RAPIDA + "1",
				List.of(opcao, Partida.OPCAO_NAO_USAR), List.of(), "J1", "", null), descricao);
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_RECARGA_RAPIDA",
						"Recarga rápida: 2 dado(s) rolado(s) [CAVEIRA, 1]; 1 sucesso(s) — "
								+ "1 novo(s) impacto(s) em J2 com nova localização: CANHOES"),
				evento("COMBATE_IMPACTO", "Impacto de J1 em J2: CANHOES"));
		JsonObject comImpactos = comImpactos(comRegistro,
				JsonObject.builder().put("ordem", BigDecimal.valueOf(3))
						.put("origem", "J1").put("alvo", "J2")
						.put("localFinal", "CANHOES").build());
		tela.iniciar(ModelosTeste.visao(comImpactos));

		assertEquals(Partida.DECISAO_COMBATE_RECARGA_RAPIDA + "1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of(opcao, Partida.OPCAO_NAO_USAR)),
				tela.opcoes().toString());
		assertTrue(tela.textoDecisao().contains("Recarga rápida"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("2 dado(s)"), tela.textoDecisao());
		tela.selecionarOpcao(opcao);
		assertTrue(tela.botaoPrincipal().getText().contains("USAR RECARGA RÁPIDA"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_RECARGA_RAPIDA + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(opcao, comando.getString("opcao").orElse(""));
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Recarga rápida")
						&& texto.contains("2 dado(s) rolado(s)")
						&& texto.contains("1 sucesso(s)")
						&& texto.contains("nova localização")
						&& texto.contains("Canhões")),
				tela.eventosRegistro().toString());
		pintar(tela, 1080, 757);
	}

	@Test
	void rotulosDeOpcoesDaRecargaRapidaUsamNomeDaCarta() {
		Catalogo catalogo = CatalogoXml.carregar();
		for (String id : List.of("CARTA-GLORIA-28", "CARTA-GLORIA-30")) {
			String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, id + "@GERAR_IMPACTOS");
			assertTrue(rotulo.contains("RECARGA RÁPIDA"), rotulo);
			assertTrue(rotulo.contains("GERAR NOVOS IMPACTOS"), rotulo);
			assertFalse(rotulo.contains("CARTA-GLORIA"), rotulo);
		}
	}

	@Test
	void decisaoDeEvitarAbordagemExibeOpcaoRegistroEMotivoDaExcecao() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcaoCancelar = "CARTA-GLORIA-32@" + Partida.OPCAO_TIPO_CANCELAR_ABORDAGEM;
		JsonObject base = comDescricaoDecisao(payload("DEFENSOR", true, false,
				Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM + "1",
				List.of(opcaoCancelar, Partida.OPCAO_NAO_USAR),
				List.of(), "J2", "", null),
				"Evitar abordagem: cancelar a abordagem bem-sucedida de J1 contra J2? "
						+ "O combate naval continua e a carta é consumida");
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_ABORDAGEM_GANCHOS",
						"Abordagem de J1 em J2: o abordador usou Ganchos, o que impede Evitar abordagem"),
				evento("COMBATE_ABORDAGEM_CANCELADA",
						"Evitar abordagem: abordagem de J1 contra J2 cancelada; o combate naval continua"));
		tela.iniciar(ModelosTeste.visao(comRegistro));

		assertEquals(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM + "1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of(opcaoCancelar, Partida.OPCAO_NAO_USAR)),
				tela.opcoes().toString());
		assertTrue(tela.textoDecisao().contains("Evitar abordagem"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("abordagem bem-sucedida"), tela.textoDecisao());
		tela.selecionarOpcao(opcaoCancelar);
		assertTrue(tela.botaoPrincipal().getText().contains("USAR EVITAR ABORDAGEM"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_EVITAR_ABORDAGEM + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(opcaoCancelar, comando.getString("opcao").orElse(""));
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Evitar abordagem")
						&& texto.contains("cancelada")),
				tela.eventosRegistro().toString());
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Ganchos")),
				tela.eventosRegistro().toString());
		pintar(tela, 1080, 757);
	}

	@Test
	void decisaoDeRajadaDeVentoExibeSucessosOpcoesERegistro() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String adicionar = "CARTA-GLORIA-34@ADICIONAR_SUCESSO_PROPRIO";
		String remover = "CARTA-GLORIA-34@REMOVER_SUCESSO_OPONENTE";
		JsonObject base = comDescricaoDecisao(payload("DEFENSOR", true, false,
				Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS + "1",
				List.of(adicionar, remover, Partida.OPCAO_NAO_USAR),
				List.of(), "J2", "", testeComDados()),
				"Rajada de vento: sucessos da disputa de Navegação — você (J2): 2; oponente (J1): 1. "
						+ "Adicionar 1 sucesso próprio ou remover 1 do oponente?");
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_AJUSTE_SUCESSOS_GLORIA",
						"Rajada de vento: 1 sucesso do oponente removido na disputa de Navegação "
								+ "(sucessos: você 2→2, oponente 1→0)"));
		tela.iniciar(ModelosTeste.visao(comRegistro));

		assertEquals(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS + "1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of(adicionar, remover, Partida.OPCAO_NAO_USAR)),
				tela.opcoes().toString());
		assertTrue(tela.textoDecisao().contains("Rajada de vento"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("você (J2): 2"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("oponente (J1): 1"), tela.textoDecisao());
		tela.selecionarOpcao(remover);
		assertTrue(tela.botaoPrincipal().getText().contains("RAJADA DE VENTO"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("OPONENTE"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_AJUSTE_SUCESSOS + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(remover, comando.getString("opcao").orElse(""));
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Rajada de vento") && texto.contains("1→0")),
				tela.eventosRegistro().toString());
		pintar(tela, 1080, 757);
	}

	@Test
	void rotulosDeOpcoesDaRajadaDeVentoUsamNomeDaCarta() {
		Catalogo catalogo = CatalogoXml.carregar();
		String adicionar = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				"CARTA-GLORIA-34@ADICIONAR_SUCESSO_PROPRIO");
		String remover = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				"CARTA-GLORIA-34@REMOVER_SUCESSO_OPONENTE");
		assertTrue(adicionar.contains("RAJADA DE VENTO"), adicionar);
		assertTrue(adicionar.contains("+1 SUCESSO PRÓPRIO"), adicionar);
		assertTrue(remover.contains("RAJADA DE VENTO"), remover);
		assertTrue(remover.contains("REMOVER 1 SUCESSO DO OPONENTE"), remover);
		assertFalse(adicionar.contains("CARTA-GLORIA"), adicionar);
		assertFalse(remover.contains("CARTA-GLORIA"), remover);
	}

	@Test
	void decisaoDeRerrolarCanhaoExibeOpcoesProprioForcarERegistroDoAlvo() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String meuTeste = "CARTA-GLORIA-27@AGRESSOR";
		String forcar = "CARTA-GLORIA-27@DEFENSOR";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				"COMBATE_GLORIA_NAVEGACAO_1",
				List.of(Partida.OPCAO_NAO_USAR, meuTeste, forcar),
				List.of(), "J1", "", testeComDados()),
				"Rerrolar canhão: ao atirar, repetir todo o seu teste de Navegação ou obrigar o "
						+ "oponente a repetir o dele.");
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_RERROLAGEM_GLORIA",
						"Rerrolar canhão: repetiu o teste de Navegação de J2 (2 dado(s), 0 sucesso(s))"));
		tela.iniciar(ModelosTeste.visao(comRegistro));

		assertEquals("COMBATE_GLORIA_NAVEGACAO_1", tela.decisaoIdAtual());
		assertTrue(tela.opcoes().containsAll(List.of(Partida.OPCAO_NAO_USAR, meuTeste, forcar)),
				tela.opcoes().toString());
		assertTrue(tela.textoDecisao().contains("Rerrolar canhão"), tela.textoDecisao());

		tela.selecionarOpcao(meuTeste);
		assertTrue(tela.botaoPrincipal().getText().contains("RERROLAR CANHÃO"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("REPETIR MEU TESTE"),
				tela.botaoPrincipal().getText());

		tela.selecionarOpcao(forcar);
		assertTrue(tela.botaoPrincipal().getText().contains("FORÇAR OPONENTE"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals("COMBATE_GLORIA_NAVEGACAO_1", comando.getString("decisaoId").orElse(""));
		assertEquals(forcar, comando.getString("opcao").orElse(""));
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Rerrolar canhão")
						&& (texto.contains("Sikuma") || texto.contains("J2"))),
				tela.eventosRegistro().toString());
		pintar(tela, 1080, 757);

		Catalogo catalogo = CatalogoXml.carregar();
		String rotuloAgressor = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				"CARTA-GLORIA-33@AGRESSOR");
		String rotuloDefensor = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				"CARTA-GLORIA-35@DEFENSOR");
		assertTrue(rotuloAgressor.contains("RERROLAR CANHÃO"), rotuloAgressor);
		assertTrue(rotuloAgressor.contains("AGRESSOR"), rotuloAgressor);
		assertTrue(rotuloDefensor.contains("RERROLAR CANHÃO"), rotuloDefensor);
		assertTrue(rotuloDefensor.contains("DEFENSOR"), rotuloDefensor);
		assertFalse(rotuloAgressor.contains("CARTA-GLORIA"), rotuloAgressor);
		assertFalse(rotuloDefensor.contains("CARTA-GLORIA"), rotuloDefensor);
	}

	@Test
	void decisaoDeLocalUsaRotuloDoLocalEAtualizaAoProximoPasso() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());

		tela.iniciar(ModelosTeste.visao(payload("AGRESSOR", true, false, "COMBATE_DECLARACAO_1",
				List.of("ATIRAR", "ABORDAR", "FUGIR"), List.of(), "J1", "", null)));
		tela.selecionarOpcao("ATIRAR");

		tela.atualizar(ModelosTeste.visao(payload("AGRESSOR", true, false, "COMBATE_LOCAL_4",
				List.of("CASCO", "CARGA", "MASTROS", "TRIPULACAO", "CANHOES"), List.of(), "J1", "", null)));

		assertEquals("COMBATE_LOCAL_4", tela.decisaoIdAtual());
		assertEquals(List.of("CASCO", "CARGA", "MASTROS", "TRIPULACAO", "CANHOES"), tela.opcoes());
		assertEquals("CASCO", tela.opcaoSelecionada());
		tela.selecionarOpcao("MASTROS");
		assertTrue(tela.botaoPrincipal().getText().contains("ATINGIR VELAME"));

		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals("COMBATE_LOCAL_4", comando.getString("decisaoId").orElse(""));
		assertEquals("MASTROS", comando.getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeRepeticaoDeLocalizacaoDoCapitaoAtiradorExibeDadoAtualOpcaoENovaLocalizacao()
			throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcao = EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO;
		String descricao = "Capitão atirador: acerto com canhões de J1 em J2 — repetir 1 dado de "
				+ "localização de impacto? Dado atual: Mastros. 1 repetição por acerto; a nova "
				+ "localização substitui a sorteada.";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL + "1",
				List.of(opcao, Partida.OPCAO_NAO_USAR), List.of(), "J1", "", null), descricao);
		JsonObject comRegistro = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_ESPECIALISTA",
						"Capitão atirador: impacto de J1 em J2 (acerto com canhões) — "
								+ "localização repetida: Mastros → Canhões"));
		JsonObject comImpactos = comImpactos(comRegistro,
				JsonObject.builder().put("ordem", BigDecimal.ONE)
						.put("origem", "J1").put("alvo", "J2")
						.put("localFinal", "CANHOES").build());
		tela.iniciar(ModelosTeste.visao(comImpactos));

		assertEquals(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL + "1", tela.decisaoIdAtual());
		assertEquals(List.of(opcao, Partida.OPCAO_NAO_USAR), tela.opcoes());
		assertTrue(tela.textoDecisao().contains("Capitão atirador"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("Dado atual: Mastros"), tela.textoDecisao());
		tela.selecionarOpcao(opcao);
		assertTrue(tela.botaoPrincipal().getText().contains("REPETIR LOCALIZAÇÃO"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("CAPITÃO ATIRADOR"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Capitão atirador")
						&& texto.contains("localização repetida")
						&& texto.contains("Mastros → Canhões")),
				tela.eventosRegistro().toString());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		EventoJogo comando = enviados.get(0);
		assertEquals(Partida.DECISAO_COMBATE_ESPECIALISTA_LOCAL + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(opcao, comando.getString("opcao").orElse(""));
		pintar(tela, 1080, 757);
	}

	@Test
	void rotuloDaOpcaoDeRepeticaoDeLocalizacaoUsaNomeDoEspecialista() {
		Catalogo catalogo = CatalogoXml.carregar();
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO);
		assertTrue(rotulo.contains("CAPITÃO ATIRADOR"), rotulo);
		assertTrue(rotulo.contains("REPETIR LOCALIZAÇÃO"), rotulo);
		assertFalse(rotulo.contains("REPETIR_LOCALIZACAO"), rotulo);
	}

	@Test
	void combateEncerradoExibeResultadoDoPosBatalhaDoMedico() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J1)"),
				evento("ESPECIALISTA",
						"Médico do navio: teste de Liderança com 2 sucesso(s); recuperou 1 tripulação(ões) "
								+ "(tripulação 2/3 → 3/3)"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Médico do navio"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Liderança"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("recuperou 1 tripulação"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.eventosRegistro().stream()
				.anyMatch(texto -> texto.contains("Médico do navio")
						&& texto.contains("recuperou 1 tripulação")),
				tela.eventosRegistro().toString());
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoMostraResultadoEVoltaAoTabuleiro() {
		List<Boolean> voltou = new ArrayList<>();
		TelaCombate tela = tela(new ArrayList<>(), voltou);

		tela.iniciar(ModelosTeste.visao(payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null)));

		assertTrue(tela.emResultado());
		assertEquals("VOLTAR AO TABULEIRO", tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().isEnabled());
		assertFalse(tela.botaoVoltar().isVisible());
		assertTrue(tela.statusRodape().contains("encerrado"));

		tela.confirmar();
		assertEquals(1, voltou.size());
	}

	@Test
	void ocultarDuranteCombateAtivoChamaCallbackSemMarcarResultado() {
		List<Boolean> voltou = new ArrayList<>();
		TelaCombate tela = tela(new ArrayList<>(), voltou);

		tela.iniciar(ModelosTeste.visao(payload("AGRESSOR", true, false, "COMBATE_DECLARACAO_1",
				List.of("ATIRAR"), List.of(), "J1", "", null)));
		assertTrue(tela.botaoVoltar().isVisible());

		tela.ocultar();

		assertEquals(1, voltou.size());
		assertFalse(tela.emResultado());
	}

	@Test
	void registroDoCombateMostraApenasEventosDoCombateComTextosAmigaveis() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", true, false, "COMBATE_DECLARACAO_1",
				List.of("ATIRAR"), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("HABILIDADE_CAPITAO",
						"Habilidade do capitão ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA: teste de INFLUENCIA aprovado para aportar em P13"),
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_DECLARACAO", "J1 declarou ATIRAR; J2 declarou FUGIR"),
				evento("HABILIDADE_CAPITAO",
						"Habilidade do capitão MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA: impacto recebido de J1 mudou de CASCO para TRIPULACAO"),
				evento("COMBATE_ARMA_ESPECIAL",
						"Arma especial CARTA-ARMA_ESPECIAL-01 usada por J2: sucessos direcionados a MASTROS"),
				evento("COMBATE_FINALIZADO", ""));

		tela.iniciar(ModelosTeste.visao(com));

		List<String> registro = tela.eventosRegistro();
		assertEquals(5, registro.size());
		assertTrue(registro.contains("Combate naval entre Denis (agressor) e Sikuma (defensor)"));
		assertTrue(registro.contains("Denis declarou ATIRAR; Sikuma declarou FUGIR"));
		assertTrue(registro.contains(
				"Habilidade de Capitão (Mudar local do impacto): impacto recebido de Denis mudou de Casco para Tripulação"));
		assertTrue(registro.contains(
				"Arma especial Ganchos usada por Sikuma: sucessos direcionados a Velame"));
		assertTrue(registro.contains("Finalizado"));
		assertFalse(registro.stream().anyMatch(texto -> texto.contains("ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA")));
		assertFalse(registro.stream().anyMatch(texto -> texto.contains("CARTA-ARMA_ESPECIAL-01")));
	}

	@Test
	void registroDoCombateHumanizaHabilidadeDeAporte() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", true, false, "COMBATE_DECLARACAO_1",
				List.of("ATIRAR"), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("HABILIDADE_CAPITAO",
						"Habilidade do capitão ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA: teste de INFLUENCIA aprovado para aportar em P13"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(List.of("Combate naval entre Denis (agressor) e Sikuma (defensor)",
				"Habilidade de Capitão: Teste de Influência aprovado para aportar em P13"),
				tela.eventosRegistro());
	}

	@Test
	void resultadoDoCombateIncluiRelatorioDasFasesTestesDanosERecursoUsado() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject rodada = JsonObject.builder()
				.put("rodada", BigDecimal.ONE)
				.put("acaoAgressor", "ATIRAR")
				.put("acaoDefensor", "ATIRAR")
				.put("impactosAgressor", BigDecimal.valueOf(2))
				.put("impactosDefensor", BigDecimal.ONE)
				.put("testeAgressor", testeComDados())
				.build();
		JsonObject impacto = JsonObject.builder()
				.put("origem", "J1")
				.put("alvo", "J2")
				.put("localFinal", "MASTROS")
				.put("anulado", false)
				.put("absorvido", false)
				.build();
		JsonObject com = comEventos(
				comRelatorioCombate(base, rodada, impacto),
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_REACAO_GLORIA", "J2 usou Presa fácil"),
				evento("COMBATE_ARMA_ESPECIAL", "J1 usou Ganchos"),
				evento("COMBATE_MODIFICACAO", "J1 usou Casco reforçado"));
		tela.iniciar(ModelosTeste.visao(com));

		List<String> relatorio = tela.relatorioBatalha();
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("Rodada 1")),
				relatorio.toString());
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("1 sucesso(s)")),
				relatorio.toString());
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("Danos")),
				relatorio.toString());
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("Carta de glória")),
				relatorio.toString());
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("Melhoria / arma")),
				relatorio.toString());
		assertTrue(relatorio.stream().anyMatch(linha -> linha.contains("Velame")),
				relatorio.toString());
	}

	@Test
	void resultadoCombateExibeOpcaoDeReivindicarEmbarcacaoESelecionarEspolio() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject carga = JsonObject.builder()
				.put("id", "CARGA-01")
				.put("mercadoria", "Açúcar")
				.build();
		JsonObject com = comSaquePendente(base, true, carga);

		tela.iniciar(ModelosTeste.visao(com));

		assertTrue(tela.emResultado());
		assertTrue(tela.saquePendenteDisponivel());
		assertTrue(tela.podeReivindicarEmbarcacao());
		pintar(tela, 1180, 760);
	}

	@Test
	void pintaTelaAtivaEEncerradaSemErro() {
		TelaCombate ativa = tela(new ArrayList<>(), new ArrayList<>());
		ativa.iniciar(ModelosTeste.visao(payloadCombateGanchos()));
		pintar(ativa, 1180, 760);
		pintar(ativa, 1080, 757);
		pintar(ativa, 640, 480);

		TelaCombate encerrada = tela(new ArrayList<>(), new ArrayList<>());
		encerrada.iniciar(ModelosTeste.visao(payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null)));
		pintar(encerrada, 1180, 760);
		pintar(encerrada, 640, 480);

		assertNotNull(ativa.faseRotuloAtual());
	}

	private static JsonObject testeLideranca(String jogador, String face0, boolean sucesso0, int valor0,
			String face1, boolean sucesso1, int valor1) {
		return JsonObject.builder()
				.put("id", "T-" + jogador)
				.put("jogador", jogador)
				.put("pericia", "LIDERANCA")
				.put("contexto", "COMBATE_TRIPULACAO")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("sucessos", BigDecimal.valueOf((sucesso0 ? 1 : 0) + (sucesso1 ? 1 : 0)))
				.put("dados", JsonArray.of(
						JsonObject.builder().put("face", face0).put("sucesso", sucesso0)
								.put("valorNumerico", BigDecimal.valueOf(valor0)).build(),
						JsonObject.builder().put("face", face1).put("sucesso", sucesso1)
								.put("valorNumerico", BigDecimal.valueOf(valor1)).build()))
				.build();
	}

	private static JsonObject comTripulacao(JsonObject payload, JsonObject... testes) {
		JsonObject publica = payload.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder nova = JsonObject.builder();
		for (String chave : publica.keys()) {
			nova.put(chave, publica.get(chave));
		}
		nova.put("combateTripulacao", JsonObject.builder().put("primeiro", "J1").put("segundo", "J2").build());
		nova.put("testesPericia", JsonArray.of(testes));
		return JsonObject.builder()
				.put("visaoPublica", nova.build())
				.put("visaoPrivada", payload.get("visaoPrivada"))
				.build();
	}

	@Test
	void decisaoDeRerrolarCombateDeTripulacaoExibeNomeDaCartaEOpcoesDeAlvo() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String meu = "CARTA-GLORIA-17@PROPRIO";
		String oponente = "CARTA-GLORIA-17@OPONENTE";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				"COMBATE_TRIPULACAO_GLORIA_1",
				List.of(meu, oponente, Partida.OPCAO_NAO_USAR), List.of(), "J1", "", null),
				"Rerrolar combate de tripulação: rerrolar dados de Liderança no combate de tripulação.");
		tela.iniciar(ModelosTeste.visao(base));

		assertEquals("COMBATE_TRIPULACAO_GLORIA_1", tela.decisaoIdAtual());
		assertTrue(tela.textoDecisao().contains("Rerrolar combate de tripulação"), tela.textoDecisao());
		tela.selecionarOpcao(meu);
		assertTrue(tela.botaoPrincipal().getText().contains("RERROLAR COMBATE DE TRIPULAÇÃO"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("REPETIR MEU TESTE"),
				tela.botaoPrincipal().getText());
		assertFalse(tela.botaoPrincipal().getText().contains("CARTA-GLORIA-17"),
				tela.botaoPrincipal().getText());
		tela.selecionarOpcao(oponente);
		assertTrue(tela.botaoPrincipal().getText().contains("REPETIR TESTE DO OPONENTE"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals("COMBATE_TRIPULACAO_GLORIA_1", enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals(oponente, enviados.get(0).getString("opcao").orElse(""));

		Catalogo catalogo = CatalogoXml.carregar();
		String rotuloProprio = RotulosMapa.rotuloOpcaoDecisao(catalogo, "CARTA-GLORIA-17@PROPRIO");
		String rotuloOponente = RotulosMapa.rotuloOpcaoDecisao(catalogo, "CARTA-GLORIA-17@OPONENTE");
		assertTrue(rotuloProprio.contains("RERROLAR COMBATE DE TRIPULAÇÃO"), rotuloProprio);
		assertTrue(rotuloProprio.contains("REPETIR MEU TESTE"), rotuloProprio);
		assertTrue(rotuloOponente.contains("REPETIR TESTE DO OPONENTE"), rotuloOponente);
		assertFalse(rotuloProprio.contains("CARTA-GLORIA"), rotuloProprio);
	}

	@Test
	void decisaoDeRerrolarCombateDeTripulacaoSelecionaDadosDoTesteAlvo() throws Exception {
		for (String alvo : List.of(Partida.OPCAO_RERROLAR_TESTE_PROPRIO,
				Partida.OPCAO_RERROLAR_TESTE_OPONENTE)) {
			List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
			TelaCombate tela = tela(enviados, new ArrayList<>());
			String decisaoId = Partida.DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS + alvo + "_2";
			JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false, decisaoId,
					List.of(Partida.OPCAO_NAO_USAR, Partida.ACAO_USAR_CARTA_GLORIA),
					List.of(0, 1), "J1", "", null),
					"Rerrolar combate de tripulação: selecione os dados do teste de Liderança a repetir.");
			JsonObject testeJ1 = testeLideranca("J1", "SUCESSO_1", true, 0, "DOIS", false, 2);
			JsonObject testeJ2 = testeLideranca("J2", "UM", false, 1, "TRES", false, 3);
			tela.iniciar(ModelosTeste.visao(comTripulacao(base, testeJ1, testeJ2)));

			assertEquals(decisaoId, tela.decisaoIdAtual());
			JToggleButton dado0 = dado(tela, "dadoCombate:0");
			JToggleButton dado1 = dado(tela, "dadoCombate:1");
			assertNotNull(dado0, alvo);
			assertNotNull(dado1, alvo);
			if (Partida.OPCAO_RERROLAR_TESTE_PROPRIO.equals(alvo)) {
				assertTrue(dado0.getText().contains("(sucesso)"), dado0.getText());
				assertTrue(dado1.getText().contains("(2)"), dado1.getText());
			} else {
				assertTrue(dado0.getText().contains("(1)"), dado0.getText());
				assertTrue(dado1.getText().contains("(3)"), dado1.getText());
			}
			tela.selecionarOpcao(Partida.ACAO_USAR_CARTA_GLORIA);
			tela.alternarDado(1);
			tela.confirmar();
			esperar(() -> !enviados.isEmpty());
			EventoJogo comando = enviados.get(0);
			assertEquals(decisaoId, comando.getString("decisaoId").orElse(""));
			assertEquals(Partida.ACAO_USAR_CARTA_GLORIA, comando.getString("opcao").orElse(""));
			assertEquals(BigDecimal.ONE, comando.getArray("dados").orElseThrow().get(0).toJavaObject());
		}
	}

	@Test
	void decisaoDeMestreDasArmasNaTripulacaoExibeOpcaoDeDadoSemCodigoCru() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcaoDado0 = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@0";
		String opcaoDado1 = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@1";
		String descricao = "Mestre das armas: repetir 1 dado próprio do teste de Liderança por rodada "
				+ "(1 uso por rodada; sucessos atuais: 1). Escolha qual dado repetir.";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				"COMBATE_TRIPULACAO_GLORIA_3",
				List.of(opcaoDado0, opcaoDado1, Partida.OPCAO_NAO_USAR),
				List.of(), "J1", "", null), descricao);
		JsonObject testeJ1 = testeLideranca("J1", "SUCESSO_1", true, 0, "DOIS", false, 2);
		JsonObject testeJ2 = testeLideranca("J2", "UM", false, 1, "TRES", false, 3);
		tela.iniciar(ModelosTeste.visao(comTripulacao(base, testeJ1, testeJ2)));

		assertEquals("COMBATE_TRIPULACAO_GLORIA_3", tela.decisaoIdAtual());
		assertTrue(tela.textoDecisao().contains("Mestre das armas"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("1 uso por rodada"), tela.textoDecisao());
		tela.selecionarOpcao(opcaoDado0);
		assertTrue(tela.botaoPrincipal().getText().contains("MESTRE DAS ARMAS"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("DADO 1"),
				tela.botaoPrincipal().getText());
		assertFalse(tela.botaoPrincipal().getText().contains("ESPECIALISTA_LIDERANCA"),
				tela.botaoPrincipal().getText());
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals(opcaoDado0, enviados.get(0).getString("opcao").orElse(""));

		Catalogo catalogo = CatalogoXml.carregar();
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcaoDado0);
		assertTrue(rotulo.contains("MESTRE DAS ARMAS"), rotulo);
		assertTrue(rotulo.contains("DADO 1"), rotulo);
		assertFalse(rotulo.contains("ESPECIALISTA_LIDERANCA"), rotulo);
	}

	@Test
	void decisaoDeTripulacaoComOponenteImuneExibeAvisoDoMestreDasArmas() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcao = "CARTA-GLORIA-17@PROPRIO";
		String descricao = "Rerrolar combate de tripulação: rerrolar dados de Liderança no combate de "
				+ "tripulação — repetir qualquer quantidade de dados do seu teste ou do teste de J2. "
				+ "A carta é consumida ao confirmar. O oponente é imune a Rerrolar combate de tripulação "
				+ "(Mestre das armas): só é possível repetir o próprio teste.";
		JsonObject base = comDescricaoDecisao(payload("AGRESSOR", true, false,
				"COMBATE_TRIPULACAO_GLORIA_4",
				List.of(opcao, Partida.OPCAO_NAO_USAR),
				List.of(), "J1", "", null), descricao);
		JsonObject testeJ1 = testeLideranca("J1", "UM", false, 1, "DOIS", false, 2);
		JsonObject testeJ2 = testeLideranca("J2", "UM", false, 1, "DOIS", false, 2);
		tela.iniciar(ModelosTeste.visao(comTripulacao(base, testeJ1, testeJ2)));

		assertTrue(tela.textoDecisao().contains("Mestre das armas"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("imune a Rerrolar combate de tripulação"),
				tela.textoDecisao());
		assertFalse(tela.opcoes().contains("CARTA-GLORIA-17@OPONENTE"), tela.opcoes().toString());
		tela.selecionarOpcao(opcao);
		assertTrue(tela.botaoPrincipal().getText().contains("REPETIR MEU TESTE"),
				tela.botaoPrincipal().getText());
	}
	@Test
	void decisaoDeEscoltaExibeNavioEAcaoComRotulosAmigaveis() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcaoUsar = "CARTA-GLORIA-13@LUTAR@NPC-NAV";
		JsonObject base = payload("AGRESSOR", true, false, Partida.DECISAO_COMBATE_ESCOLTA + "1",
				List.of(Partida.OPCAO_NAO_USAR, opcaoUsar), List.of(), "J1", "", null);
		JsonObject baseComNpc = comNpcsPublicos(base, JsonObject.builder()
				.put("id", "NPC-NAV").put("capitao", "Capitão Naval")
				.put("embarcacaoRotulo", "Fragata").build());

		tela.iniciar(ModelosTeste.visao(baseComNpc));

		assertEquals(Partida.DECISAO_COMBATE_ESCOLTA + "1", tela.decisaoIdAtual());
		assertEquals(List.of(Partida.OPCAO_NAO_USAR, opcaoUsar), tela.opcoes());
		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada());
		assertTrue(tela.opcaoHabilitada(opcaoUsar));
		tela.selecionarOpcao(opcaoUsar);
		assertEquals(opcaoUsar, tela.opcaoSelecionada());
		assertTrue(tela.botaoPrincipal().getText().contains("USAR ESCOLTA"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("LUTAR NO LUGAR"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("Capitão Naval"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.subtituloOpcaoParaTestes(opcaoUsar).contains("Paga 5 ouros"),
				tela.subtituloOpcaoParaTestes(opcaoUsar));
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals(opcaoUsar, enviados.get(0).getString("opcao").orElse(""));

		Catalogo catalogo = CatalogoXml.carregar();
		String rotuloLutar = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcaoUsar);
		assertTrue(rotuloLutar.contains("ESCOLTA"), rotuloLutar);
		assertTrue(rotuloLutar.contains("LUTAR NO LUGAR"), rotuloLutar);
		assertFalse(rotuloLutar.contains("CARTA-GLORIA"), rotuloLutar);
		String rotuloEvitar = RotulosMapa.rotuloOpcaoDecisao(catalogo, "CARTA-GLORIA-19@EVITAR@NPC-NAV");
		assertTrue(rotuloEvitar.contains("ESCOLTA"), rotuloEvitar);
		assertTrue(rotuloEvitar.contains("EVITAR BATALHA"), rotuloEvitar);
		String rotuloIndisponivel = RotulosMapa.rotuloOpcaoDecisao(catalogo,
				"CARTA-GLORIA-13@INDISPONIVEL");
		assertTrue(rotuloIndisponivel.contains("ESCOLTA"), rotuloIndisponivel);
		assertTrue(rotuloIndisponivel.contains("INDISPONÍVEL"), rotuloIndisponivel);
	}

	@Test
	void decisaoDeNavioDeMissaoExibeAlertaPirataComRotulosAmigaveis() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		String opcaoUsar = EfeitoCombateNavioMissao.opcaoUsar("NPC-PI");
		JsonObject base = payload("AGRESSOR", true, false, Partida.DECISAO_COMBATE_NAVIO_MISSAO + "1",
				List.of(Partida.OPCAO_NAO_USAR, opcaoUsar), List.of(), "J1", "", null);
		JsonObject baseComNpc = comNpcsPublicos(base, JsonObject.builder()
				.put("id", "NPC-PI").put("capitao", "Capitão Pirata")
				.put("embarcacaoRotulo", "Escuna").build());

		tela.iniciar(ModelosTeste.visao(baseComNpc));

		assertEquals(Partida.DECISAO_COMBATE_NAVIO_MISSAO + "1", tela.decisaoIdAtual());
		assertEquals(List.of(Partida.OPCAO_NAO_USAR, opcaoUsar), tela.opcoes());
		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada());
		assertTrue(tela.opcaoHabilitada(opcaoUsar));
		tela.selecionarOpcao(opcaoUsar);
		assertEquals(opcaoUsar, tela.opcaoSelecionada());
		assertTrue(tela.botaoPrincipal().getText().contains("USAR ALERTA PIRATA"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.botaoPrincipal().getText().contains("Capitão Pirata"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.subtituloOpcaoParaTestes(opcaoUsar).contains("combate continua com o seu navio"),
				tela.subtituloOpcaoParaTestes(opcaoUsar));
		tela.selecionarOpcao(Partida.OPCAO_NAO_USAR);
		assertTrue(tela.botaoPrincipal().getText().contains("USAR MEU NAVIO"),
				tela.botaoPrincipal().getText());
		assertTrue(tela.subtituloOpcaoParaTestes(Partida.OPCAO_NAO_USAR).contains("seu próprio navio"),
				tela.subtituloOpcaoParaTestes(Partida.OPCAO_NAO_USAR));
		tela.selecionarOpcao(opcaoUsar);
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals(opcaoUsar, enviados.get(0).getString("opcao").orElse(""));

		Catalogo catalogo = CatalogoXml.carregar();
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(catalogo, opcaoUsar);
		assertTrue(rotulo.contains("ALERTA PIRATA"), rotulo);
		assertTrue(rotulo.contains("NPC-PI"), rotulo);
	}

	@Test
	void decisaoDeEscoltaIndisponivelExibeOpcaoDesabilitadaComMotivo() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		String opcaoIndisponivel = "CARTA-GLORIA-13@INDISPONIVEL";
		JsonObject base = payload("AGRESSOR", true, false, Partida.DECISAO_COMBATE_ESCOLTA + "2",
				List.of(Partida.OPCAO_NAO_USAR, opcaoIndisponivel), List.of(), "J1", "", null);
		JsonObject comMotivo = comOpcoesIndisponiveis(base, opcaoIndisponivel,
				"Escolta exige 5 ouros");

		tela.iniciar(ModelosTeste.visao(comMotivo));

		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada());
		assertFalse(tela.opcaoHabilitada(opcaoIndisponivel));
		assertTrue(tela.opcaoHabilitada(Partida.OPCAO_NAO_USAR));
		assertEquals("Escolta exige 5 ouros", tela.motivosOpcoes().get(opcaoIndisponivel));
		assertTrue(tela.rotuloOpcaoParaTestes(opcaoIndisponivel).contains("INDISPONÍVEL"),
				tela.rotuloOpcaoParaTestes(opcaoIndisponivel));
		assertTrue(tela.subtituloOpcaoParaTestes(opcaoIndisponivel).contains("Indisponível"),
				tela.subtituloOpcaoParaTestes(opcaoIndisponivel));
		assertTrue(tela.subtituloOpcaoParaTestes(opcaoIndisponivel).contains("5 ouros"),
				tela.subtituloOpcaoParaTestes(opcaoIndisponivel));
		tela.selecionarOpcao(opcaoIndisponivel);
		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada(),
				"opção desabilitada não pode ser selecionada");
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeReparoDoSalveOQuePuderNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J1)"),
				evento(Partida.ACAO_USAR_CARTA_GLORIA,
						"Salve o que puder: reparou 3 ponto(s) de dano (CASCO 1, CANHOES 1, TRIPULACAO 1)"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Salve o que puder"), texto);
		assertTrue(texto.contains("reparou 3 ponto(s)"), texto);
		assertTrue(texto.contains("Casco"), texto);
		assertTrue(texto.contains("Canhões"), texto);
		assertTrue(texto.contains("Tripulação"), texto);
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeInterrogarNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J1)"),
				evento(Partida.ACAO_USAR_CARTA_GLORIA,
						"Interrogar: rumor 'Ilha do tesouro' obtido por 2 ouro(s)"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Interrogar"), texto);
		assertTrue(texto.contains("Ilha do tesouro"), texto);
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeDiarioDoCapitaoNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J1)"),
				evento(Partida.ACAO_USAR_CARTA_GLORIA,
						"Diário do capitão: o navio naval de Capitão Naval moveu de Tortuga para Havana"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Diário do capitão"), texto);
		assertTrue(texto.contains("Capitão Naval"), texto);
		assertTrue(texto.contains("Tortuga"), texto);
		assertTrue(texto.contains("Havana"), texto);
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeVitimaDeInfluenciaNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e NPC-NAV (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J1)"),
				evento(Partida.ACAO_USAR_CARTA_GLORIA,
						"Vítima de influência: J1 recebeu +1 nível de recompensa da nação ESPANHA "
								+ "por navio naval NPC (nível 2)"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Vítima de influência"), texto);
		assertTrue(texto.contains("recebeu +1 nível de recompensa"), texto);
		assertTrue(texto.contains("ESPANHA"), texto);
		assertTrue(texto.contains("navio naval NPC"), texto);
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeRetornoSobreviventeNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("AGRESSOR", false, true, null, List.of(), List.of(), "J1", "", null);
		JsonObject com = comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Navio defensor afundou (vencedor: J2)"),
				evento("SUCESSAO", "Sobrevivente: capitão de J1 conservado após a derrota; retorno no "
						+ "próximo turno no porto de origem (Havana) com escolha de escuna ou caravela"));

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Sobrevivente"), texto);
		assertTrue(texto.contains("Havana"), texto);
		assertTrue(texto.contains("escuna ou caravela"), texto);
		pintar(tela, 1180, 760);
	}

	@Test
	void combateEncerradoExibeNavioPreservadoNoPosBatalha() {
		TelaCombate tela = tela(new ArrayList<>(), new ArrayList<>());
		JsonObject base = payload("DEFENSOR", false, true, null, List.of(), List.of(), "J2", "", null);
		JsonObject com = comNavioPreservado(comEventos(base,
				evento("COMBATE_INICIO", "Combate naval entre J1 (agressor) e J2 (defensor)"),
				evento("COMBATE_FIM", "Combate de tripulação vencido por J1")),
				"CARAVELA", "Caravela", "Z01", "Nassau", 2, false);

		tela.iniciar(ModelosTeste.visao(com));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String texto = tela.posBatalhaRegistro().get(0);
		assertTrue(texto.contains("Navio com uma história"), texto);
		assertTrue(texto.contains("Caravela"), texto);
		assertTrue(texto.contains("Nassau"), texto);
		assertTrue(texto.contains("danos: 2"), texto);
		assertTrue(texto.contains("novo capitão inicia com ele"), texto);
		pintar(tela, 1180, 760);
	}


	@Test
	void decisaoDeCombateDeTripulacaoDaMissaoExibeAdversarioRodadasEOpcoes() throws Exception {
		List<EventoJogo> enviados = Collections.synchronizedList(new ArrayList<>());
		TelaCombate tela = tela(enviados, new ArrayList<>());
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("emCombate", true)
				.put("combateTripulacao", JsonObject.builder()
						.put("primeiro", "J1")
						.put("segundo", "Almirante Capitão Naval (Fragata, Espanha)")
						.put("rodada", BigDecimal.ONE)
						.put("tripulacaoPrimeiro", BigDecimal.valueOf(2))
						.put("tripulacaoSegundo", BigDecimal.valueOf(3))
						.put("liderancaPrimeiro", BigDecimal.valueOf(3))
						.put("liderancaSegundo", BigDecimal.valueOf(2))
						.put("encerrado", false)
						.put("desfecho", "EM_ANDAMENTO")
						.build())
				.put("eventos", JsonArray.empty())
				.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("decisaoPendente", JsonObject.builder()
						.put("id", Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO + "1")
						.put("jogador", "J1")
						.put("descricao", "Lilly livre: rodadas sobrevividas: 1 — adversário: Capitão Naval (Fragata, Espanha) (tripulação 3, Liderança 2). Escolha CONTINUAR ou INTERROMPER.")
						.putStrings("opcoes", List.of(EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO,
								EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO))
						.build())
				.build();
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();

		tela.iniciar(ModelosTeste.visao(payload));

		assertEquals(Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO + "1", tela.decisaoIdAtual());
		assertEquals(List.of(EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO,
				EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO), tela.opcoes());
		assertTrue(tela.statusRodape().contains("Combate de tripulação"), tela.statusRodape());
		assertTrue(tela.statusRodape().contains("rodada 1"), tela.statusRodape());
		assertTrue(tela.statusRodape().contains("Capitão Naval"), tela.statusRodape());
		assertTrue(tela.textoDecisao().contains("rodadas sobrevividas: 1"), tela.textoDecisao());
		assertTrue(tela.textoDecisao().contains("Capitão Naval"), tela.textoDecisao());
		tela.selecionarOpcao(EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO);
		assertTrue(tela.botaoPrincipal().getText().contains("INTERROMPER"), tela.botaoPrincipal().getText());
		assertTrue(tela.subtituloOpcaoParaTestes(EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO)
				.contains("conclui a missão"), tela.subtituloOpcaoParaTestes(
						EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO));
		tela.confirmar();
		esperar(() -> !enviados.isEmpty());
		assertEquals(EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO,
				enviados.get(0).getString("opcao").orElse(""));
		pintar(tela, 1180, 760);

		Catalogo catalogo = CatalogoXml.carregar();
		assertEquals("INTERROMPER (RESGATAR A PESSOA E CONCLUIR A MISSÃO)",
				RotulosMapa.rotuloOpcaoDecisao(catalogo,
						EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO));
		assertEquals("CONTINUAR O COMBATE", RotulosMapa.rotuloOpcaoDecisao(catalogo,
				EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO));
	}
}
