package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JToggleButton;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaAtaqueMercanteTest {

	private static JsonObject ataqueJson() {
		return JsonObject.builder()
				.put("jogador", "J1").put("zona", "Z01").put("ficha", "FICHA-MERCADOR-01")
				.put("nacionalidade", "INGLATERRA")
				.put("sucessosRestantes", BigDecimal.valueOf(2))
				.put("falhasRestantes", BigDecimal.ONE)
				.put("cartas", JsonArray.of(
						JsonObject.builder().put("id", "CARTA-CARGA-01").put("mercadoria", "COMIDA")
								.put("saqueOuro", BigDecimal.valueOf(2)).put("fuga", BigDecimal.ONE)
								.put("impactos", JsonObject.builder().put("mastros", BigDecimal.ONE).build())
								.build(),
						JsonObject.builder().put("id", "CARTA-CARGA-02").put("mercadoria", "RUM")
								.put("saqueOuro", BigDecimal.valueOf(3)).put("fuga", BigDecimal.ZERO)
								.put("impactos", JsonObject.builder().put("casco", BigDecimal.ONE).build())
								.build()))
				.build();
	}

	private static JsonObject ataqueComIgnorados() {
		JsonObject base = ataqueJson();
		JsonObject.Builder novo = JsonObject.builder();
		for (String chave : base.keys()) {
			novo.put(chave, base.get(chave));
		}
		novo.put("impactosCancelados", JsonObject.builder().put("MASTROS", BigDecimal.ONE).build())
				.put("fugasCanceladas", BigDecimal.ONE);
		return novo.build();
	}

	private static JsonObject payload(String decisaoId, List<String> opcoes, JsonObject ataque) {
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("posicoes", JsonObject.builder().put("J1", JsonObject.builder()
						.put("zona", "Z01").put("porto", "").put("local", "MAR").build()).build())
				.put("tabuleiro", JsonObject.builder()
						.put("zonas", JsonArray.of(JsonObject.builder().put("id", "Z01")
								.put("nome", "Nassau").build()))
						.put("mercadoresNaTrilha", JsonArray.of(JsonObject.builder()
								.put("id", "FICHA-MERCADOR-01").put("nacionalidade", "INGLATERRA").build()))
						.build())
				.put("testesPericia", JsonArray.of(JsonObject.builder()
						.put("id", "T1").put("jogador", "J1").put("pericia", "RASTREAR")
						.put("contexto", "RASTREAR").put("sucesso", true)
						.put("sucessos", BigDecimal.valueOf(2)).put("quantidadeDados", BigDecimal.valueOf(3))
						.build()));
		if (ataque != null) {
			publica.put("ataqueMercante", ataque);
		}
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("ouro", BigDecimal.valueOf(1450))
						.put("tripulacaoAtual", BigDecimal.valueOf(3))
						.put("capitao", JsonObject.builder().put("id", "CAP-01")
								.put("nome", "Edward Taylor").put("nacionalidade", "ESPANHA")
								.put("pericias", JsonObject.builder()
										.put("navegacao", BigDecimal.valueOf(4)).build())
								.build())
						.put("navio", JsonObject.builder().put("id", "NAV-1").put("tipo", "GALEAO")
								.put("tipoRotulo", "Galeão").put("carga", BigDecimal.valueOf(4))
								.put("canhoes", BigDecimal.valueOf(4)).put("tripulacao", BigDecimal.valueOf(3))
								.build())
						.put("danos", JsonObject.builder().put("carga", BigDecimal.ZERO)
								.put("tripulacao", BigDecimal.ZERO).put("canhoes", BigDecimal.ZERO).build())
						.build());
		if (decisaoId != null) {
			privada.put("decisaoPendente", JsonObject.builder()
					.put("id", decisaoId).put("jogador", "J1")
					.put("descricao", "Mercador FICHA-MERCADOR-01 (INGLATERRA) em Z01: atacar ou deixar partir?")
					.putStrings("opcoes", opcoes)
					.build());
		}
		return JsonObject.builder().put("visaoPublica", publica.build())
				.put("visaoPrivada", privada.build()).build();
	}

	private static JsonObject relatorioDerrotaJson() {
		return JsonObject.builder()
				.put("jogador", "J1")
				.put("zona", "Z01")
				.put("ficha", "FICHA-MERCADOR-01")
				.put("nacionalidade", "INGLATERRA")
				.put("venceu", false)
				.put("sucesso", false)
				.put("motivoCodigo", "EMBARCACAO_AFUNDADA")
				.put("motivo", "Embarcação afundada")
				.putStrings("locaisDestruidos", List.of("CASCO"))
				.put("danos", JsonArray.of(
						JsonObject.builder().put("local", "CASCO").put("rotulo", "Casco")
								.put("dano", BigDecimal.valueOf(2)).put("valorInicial", BigDecimal.valueOf(2))
								.put("impactoAtaque", BigDecimal.valueOf(1)).put("destruido", true)
								.put("critico", false).build(),
						JsonObject.builder().put("local", "MASTROS").put("rotulo", "Mastros")
								.put("dano", BigDecimal.valueOf(1)).put("valorInicial", BigDecimal.valueOf(2))
								.put("impactoAtaque", BigDecimal.valueOf(1)).put("destruido", false)
								.put("critico", true).build(),
						JsonObject.builder().put("local", "CANHOES").put("rotulo", "Canhões")
								.put("dano", BigDecimal.valueOf(0)).put("valorInicial", BigDecimal.valueOf(1))
								.put("impactoAtaque", BigDecimal.valueOf(0)).put("destruido", false)
								.put("critico", false).build(),
						JsonObject.builder().put("local", "CARGA").put("rotulo", "Carga")
								.put("dano", BigDecimal.valueOf(0)).put("valorInicial", BigDecimal.valueOf(2))
								.put("impactoAtaque", BigDecimal.valueOf(0)).put("destruido", false)
								.put("critico", false).build(),
						JsonObject.builder().put("local", "TRIPULACAO").put("rotulo", "Tripulação")
								.put("dano", BigDecimal.valueOf(0)).put("valorInicial", BigDecimal.valueOf(2))
								.put("impactoAtaque", BigDecimal.valueOf(0)).put("destruido", false)
								.put("critico", false).build()))
				.put("perdas", JsonObject.builder()
						.put("cargasPerdidas", BigDecimal.valueOf(3))
						.put("cartasCargaPerdidas", JsonArray.of(
								JsonObject.builder().put("id", "CARTA-CARGA-01").put("mercadoria", "COMIDA")
										.build(),
								JsonObject.builder().put("id", "CARTA-CARGA-02").put("mercadoria", "RUM")
										.build(),
								JsonObject.builder().put("id", "CARTA-CARGA-03").put("mercadoria", "AGUCAR")
										.build()))
						.put("ouroNaoObtido", BigDecimal.valueOf(12))
						.put("ouroRecebido", BigDecimal.ZERO)
						.put("recompensaNacao", "INGLATERRA")
						.put("recompensaNivel", BigDecimal.ONE)
						.put("hostilidade", true)
						.put("embarcacaoAfundada", true)
						.put("capitaoMorto", false)
						.build())
				.put("estadoFicha", "Ficha de Mercador devolvida virada para baixo à trilha")
				.put("fichaNaTrilha", true)
				.build();
	}

	private static JsonObject comRelatorioDeDerrota(JsonObject payload) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}

		novaPrivada.put("relatorioAtaqueMercante", relatorioDerrotaJson());
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			total.put(chave, payload.get(chave));
		}
		total.put("visaoPrivada", novaPrivada.build());
		return total.build();
	}

	private static JsonObject comRelatorioDeSucesso(JsonObject payload) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		JsonObject relatorio = JsonObject.builder()
				.put("jogador", "J1")
				.put("zona", "Z01")
				.put("ficha", "FICHA-MERCADOR-01")
				.put("nacionalidade", "INGLATERRA")
				.put("venceu", true)
				.put("sucesso", true)
				.put("ouroSaque", BigDecimal.valueOf(12))
				.put("ouroRecebido", BigDecimal.valueOf(12))
				.put("bonusMissao", BigDecimal.ZERO)
				.put("bonusZona", BigDecimal.ZERO)
				.put("danos", JsonArray.of(
						JsonObject.builder().put("local", "MASTROS").put("rotulo", "Mastros")
								.put("dano", BigDecimal.ONE).put("valorInicial", BigDecimal.valueOf(2))
								.put("impactoAtaque", BigDecimal.ONE).put("destruido", false)
								.put("critico", true).build()))
				.put("cargasMantidas", JsonArray.of(
						JsonObject.builder().put("id", "CARTA-CARGA-01").put("mercadoria", "COMIDA").build(),
						JsonObject.builder().put("id", "CARTA-CARGA-02").put("mercadoria", "RUM").build()))
				.put("cargasPerdidas", JsonArray.of(
						JsonObject.builder().put("id", "CARTA-CARGA-03").put("mercadoria", "AÇÚCAR").build()))
				.put("gloriaGanha", true)
				.put("cartaGloriaConcedida", true)
				.put("cartaGloria", JsonObject.builder()
						.put("id", "GLORIA-01").put("nome", "Presa fácil").build())
				.build();
		novaPrivada.put("relatorioAtaqueMercante", relatorio);
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			total.put(chave, payload.get(chave));
		}
		total.put("visaoPrivada", novaPrivada.build());
		return total.build();
	}

	private static JsonObject comSobreviventeNoRelatorio(JsonObject payload, String portoOrigem) {
		JsonObject relatorioOriginal = relatorioDerrotaJson();
		JsonObject perdasOriginais = relatorioOriginal.getObject("perdas").orElseThrow();
		JsonObject.Builder perdas = JsonObject.builder();
		for (String chave : perdasOriginais.keys()) {
			perdas.put(chave, perdasOriginais.get(chave));
		}
		perdas.put("capitaoConservado", true).put("retornoPortoOrigem", portoOrigem);
		JsonObject.Builder relatorio = JsonObject.builder();
		for (String chave : relatorioOriginal.keys()) {
			relatorio.put(chave, relatorioOriginal.get(chave));
		}
		relatorio.put("perdas", perdas.build());

		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("relatorioAtaqueMercante", relatorio.build());
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			total.put(chave, payload.get(chave));
		}
		total.put("visaoPrivada", novaPrivada.build());
		return total.build();
	}

	private static JsonObject comDadosSelecionaveis(JsonObject original, int... indices) {
		JsonObject privada = original.getObject("visaoPrivada").orElseThrow();
		JsonObject decisao = privada.getObject("decisaoPendente").orElseThrow();
		JsonObject.Builder novaDecisao = JsonObject.builder();
		for (String chave : decisao.keys()) {
			novaDecisao.put(chave, decisao.get(chave));
		}
		novaDecisao.put("dadosSelecionaveis", JsonArray.of(java.util.Arrays.stream(indices)
				.mapToObj(indice -> new com.dsg.nexusmod.json.JsonNumber(BigDecimal.valueOf(indice)))
				.toArray(com.dsg.nexusmod.json.JsonValue[]::new)));
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("decisaoPendente", novaDecisao.build());
		return JsonObject.builder().put("visaoPublica", original.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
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

	private static int valorFace(String face) {
		return switch (face) {
		case "UM" -> 1;
		case "DOIS" -> 2;
		case "TRES" -> 3;
		case "QUATRO" -> 4;
		default -> 0;
		};
	}

	private static JsonObject comMitigacao(JsonObject original, String cartaId, int dadosRolados, int sucessos,
			List<String> faces) {
		JsonObject privada = original.getObject("visaoPrivada").orElseThrow();
		JsonObject decisao = privada.getObject("decisaoPendente").orElseThrow();
		JsonObject.Builder novaDecisao = JsonObject.builder();
		for (String chave : decisao.keys()) {
			novaDecisao.put(chave, decisao.get(chave));
		}
		novaDecisao.put("descricao", "Presa fácil: " + dadosRolados + " dado(s) rolado(s); " + sucessos
				+ " sucesso(s). Escolha os ícones de impacto a ignorar.");
		JsonArray facesJson = JsonArray.of(faces.stream()
				.map(face -> (com.dsg.nexusmod.json.JsonValue) JsonObject.builder()
						.put("face", face)
						.put("sucesso", face.startsWith("SUCESSO"))
						.put("valorNumerico", BigDecimal.valueOf(valorFace(face)))
						.build())
				.toArray(com.dsg.nexusmod.json.JsonValue[]::new));
		JsonObject mitigacao = JsonObject.builder()
				.put("jogador", "J1")
				.put("carta", cartaId)
				.put("nome", "Presa fácil")
				.put("dadosRolados", BigDecimal.valueOf(dadosRolados))
				.put("sucessos", BigDecimal.valueOf(sucessos))
				.put("faces", facesJson)
				.build();
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("decisaoPendente", novaDecisao.build());
		novaPrivada.put("mitigacaoAtaqueMercante", mitigacao);
		return JsonObject.builder().put("visaoPublica", original.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comDescricaoDecisao(JsonObject original, String descricao) {
		JsonObject privada = original.getObject("visaoPrivada").orElseThrow();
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
		return JsonObject.builder().put("visaoPublica", original.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	@Test
	void decisaoDeMestreAtiradorNoMercanteMostraUsoImunidadeEEnviaOpcao() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		String descricao = "Mestre atirador: cancelar 1 impacto nos canhões no ataque mercante "
				+ "(1 uso por ataque mercante; uso restante: 1)? "
				+ "O portador é imune a Rerrolar canhão e Tiro frouxo.";
		JsonObject base = comDescricaoDecisao(payload(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO + "1",
				List.of(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO, Partida.OPCAO_NAO_USAR), ataqueJson()),
				descricao);
		tela.iniciar(ModelosTeste.visao(base));

		assertEquals(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO + "1", tela.decisaoIdAtual());
		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada(), "padrão é continuar sem usar");
		assertTrue(tela.textoMitigacao().contains("Mestre atirador"), tela.textoMitigacao());
		assertTrue(tela.textoMitigacao().contains("uso restante: 1"), tela.textoMitigacao());
		assertTrue(tela.textoMitigacao().contains("imune a Rerrolar canhão e Tiro frouxo"),
				tela.textoMitigacao());
		tela.selecionarOpcao(Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);
		assertEquals("USAR MESTRE ATIRADOR", tela.textoBotaoPrincipal());
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO
						.equals(enviado.getString("opcao").orElse("")));
		assertEquals(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO + "1",
				comando.getString("decisaoId").orElse(""));
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(),
				Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO);
		assertTrue(rotulo.contains("MESTRE ATIRADOR"), rotulo);
		assertFalse(rotulo.contains("USAR_ESPECIALISTA_IMPACTO"), rotulo);
	}

	@Test
	void janelaDeMitigacaoPresaFacilMostraDadosSucessosESelecaoEEnviaEscolha() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		JsonObject base = payload(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA + "1",
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-16@CASCO,MASTROS",
						"CARTA-GLORIA-16@MASTROS,MASTROS"),
				ataqueComIgnorados());
		tela.iniciar(ModelosTeste.visao(comMitigacao(base, "CARTA-GLORIA-16", 3, 2,
				List.of("SUCESSO_1", "SUCESSO_1", "UM"))));

		assertEquals(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA + "1", tela.decisaoIdAtual());
		assertTrue(tela.textoMitigacao().contains("3 dado(s) rolado(s)"), tela.textoMitigacao());
		assertTrue(tela.textoMitigacao().contains("2 sucesso(s)"), tela.textoMitigacao());
		assertTrue(tela.textoMitigacao().contains("CAVEIRA"), tela.textoMitigacao());
		assertTrue(tela.textoFeedback().contains("escolha os ícones de impacto a ignorar"),
				tela.textoFeedback());
		assertEquals("Ícones ignorados: Mastros, Fuga", tela.textoIconesIgnorados());
		assertEquals("CONTINUAR SEM USAR CARTA", tela.botaoPrincipal().getText());
		tela.selecionarOpcao("CARTA-GLORIA-16@CASCO,MASTROS");
		assertEquals("USAR CARTA DE GLÓRIA", tela.botaoPrincipal().getText());
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "CARTA-GLORIA-16@CASCO,MASTROS".equals(enviado.getString("opcao").orElse("")));
		assertEquals(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA + "1",
				comando.getString("decisaoId").orElse(""));
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(),
				"CARTA-GLORIA-16@CASCO,MASTROS");
		assertTrue(rotulo.contains("PRESA FÁCIL"), rotulo);
		assertTrue(rotulo.contains("IGNORAR IMPACTOS EM"), rotulo);
		assertTrue(rotulo.contains("CASCO"), rotulo);
		assertTrue(rotulo.contains("MASTROS"), rotulo);
		assertFalse(rotulo.contains("CARTA-GLORIA"), rotulo);
	}

	@Test
	void janelaDeGloriaEnviaCartaEDadosSelecionados() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(comDadosSelecionaveis(payload("MERCANTE_GLORIA_NAVEGACAO_1",
				List.of("CARTA-GLORIA-29", Partida.OPCAO_NAO_USAR), ataqueJson()), 0, 1, 2)));
		assertEquals("CONTINUAR SEM USAR CARTA", tela.botaoPrincipal().getText());
		tela.selecionarOpcao("CARTA-GLORIA-29");
		JToggleButton dado = dado(tela, "dadoGloriaMercante:1");
		assertNotNull(dado);
		dado.doClick();
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "CARTA-GLORIA-29".equals(enviado.getString("opcao").orElse("")));
		assertEquals("MERCANTE_GLORIA_NAVEGACAO_1", comando.getString("decisaoId").orElse(""));
		assertEquals(BigDecimal.ONE, comando.getArray("dados").orElseThrow().get(0).toJavaObject());
	}

	@Test
	void janelaDeIconesExibeRerrolarCanhaoEAceitaQualquerCopia() {
		for (String id : List.of("CARTA-GLORIA-27", "CARTA-GLORIA-33", "CARTA-GLORIA-35")) {
			List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
			TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
					() -> { });
			String opcao = id + "@MASTROS";
			tela.iniciar(ModelosTeste.visao(payload("MERCANTE_GLORIA_ICONES_4",
					List.of(Partida.OPCAO_NAO_USAR, opcao), ataqueJson())));
			tela.selecionarOpcao(opcao);
			tela.botaoPrincipal().doClick();
			EventoJogo comando = aguardarComando(enviados,
					enviado -> opcao.equals(enviado.getString("opcao").orElse("")));
			assertEquals("MERCANTE_GLORIA_ICONES_4", comando.getString("decisaoId").orElse(""));

			String rotulo = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), opcao);
			assertTrue(rotulo.contains("RERROLAR CANHÃO"), rotulo);
			assertTrue(rotulo.contains("MASTROS"), rotulo);
			assertFalse(rotulo.contains("CARTA-GLORIA"), rotulo);
		}
	}

	@Test
	void janelaDeGloriaEnviaCartaEIconeEscolhidos() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_GLORIA_ICONES_2",
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-14@CASCO"), ataqueJson())));
		assertEquals("CONTINUAR SEM USAR CARTA", tela.botaoPrincipal().getText());
		tela.selecionarOpcao("CARTA-GLORIA-14@CASCO");
		assertEquals("USAR CARTA DE GLÓRIA", tela.botaoPrincipal().getText());
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "CARTA-GLORIA-14@CASCO".equals(enviado.getString("opcao").orElse("")));
		assertEquals("MERCANTE_GLORIA_ICONES_2", comando.getString("decisaoId").orElse(""));
	}

	@Test
	void janelaDeNeblinaListaTodosOsIconesEMostraIgnoradosNoResumo() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_GLORIA_ICONES_2",
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-12@MASTROS", "CARTA-GLORIA-12@CASCO",
						"CARTA-GLORIA-12@FUGA"),
				ataqueComIgnorados())));
		assertEquals("Ícones ignorados: Mastros, Fuga", tela.textoIconesIgnorados());
		tela.selecionarOpcao("CARTA-GLORIA-12@FUGA");
		assertEquals("USAR CARTA DE GLÓRIA", tela.botaoPrincipal().getText());
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "CARTA-GLORIA-12@FUGA".equals(enviado.getString("opcao").orElse("")));
		assertEquals("MERCANTE_GLORIA_ICONES_2", comando.getString("decisaoId").orElse(""));
		assertTrue(RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), "CARTA-GLORIA-12@MASTROS")
				.contains("NEBLINA"));
		assertFalse(RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), "CARTA-GLORIA-36@FUGA")
				.contains("CARTA-GLORIA"));
		assertTrue(RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), "CARTA-GLORIA-31@MASTROS")
				.contains("TIRO FROUXO"));
		assertTrue(RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), "CARTA-GLORIA-31@REFLETIR")
				.contains("REFLETIR IMPACTO"));
		String rotuloEvitarAbordagem = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(),
				"CARTA-GLORIA-32@FUGA");
		assertTrue(rotuloEvitarAbordagem.contains("EVITAR ABORDAGEM"), rotuloEvitarAbordagem);
		assertTrue(rotuloEvitarAbordagem.contains("IGNORAR FUGA"), rotuloEvitarAbordagem);
		assertFalse(rotuloEvitarAbordagem.contains("CARTA-GLORIA"), rotuloEvitarAbordagem);
	}

	@Test
	void decisaoDeAtaqueSelecionaAtacarEEnviaResolucao() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE), null)));

		assertEquals("MERCANTE_ATAQUE_1", tela.decisaoIdAtual());
		assertEquals(Partida.OPCAO_ATACAR_MERCANTE, tela.opcaoSelecionada());
		assertEquals("LANÇAR ATAQUE / DISPARAR", tela.textoBotaoPrincipal());
		assertTrue(tela.textoFeedback().contains("SUCESSO"));
		assertTrue(tela.botaoPrincipal().isEnabled());
		tela.botaoPrincipal().doClick();

		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals("MERCANTE_ATAQUE_1", comando.getString("decisaoId").orElse(""));
		assertEquals(Partida.OPCAO_ATACAR_MERCANTE, comando.getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeCargaSelecionaOpcaoPorBotaoEEnviaOperacao() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		List<String> opcoes = List.of(Partida.OPCAO_ADICIONAR_CARGA,
				Partida.OPCAO_DESCARTAR_CARGA + "CARTA-CARGA-01",
				Partida.OPCAO_TROCAR_CARGA + "CARTA-CARGA-01", Partida.OPCAO_PARAR);
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", opcoes, ataqueJson())));

		assertEquals(Partida.OPCAO_PARAR, tela.opcaoSelecionada());
		assertEquals("PARAR E RESOLVER ATAQUE", tela.textoBotaoPrincipal());
		JButton selecionar = achar(tela, JButton.class,
				"selecionarOpcao:" + Partida.OPCAO_DESCARTAR_CARGA + "CARTA-CARGA-01");
		assertNotNull(selecionar);
		selecionar.doClick();
		assertEquals(Partida.OPCAO_DESCARTAR_CARGA + "CARTA-CARGA-01", tela.opcaoSelecionada());
		assertEquals("CONFIRMAR DESCARTE", tela.textoBotaoPrincipal());

		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals(Partida.OPCAO_DESCARTAR_CARGA + "CARTA-CARGA-01",
				comando.getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeCargaMantidaConfirmaCartaSelecionada() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		String opcao = Partida.OPCAO_MANTER_CARGAS + "CARTA-CARGA-02";
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> {
				});
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_MANTER_CARGA_3", List.of(opcao), ataqueJson())));

		assertEquals(opcao, tela.opcaoSelecionada());
		assertEquals("CONFIRMAR CARGA", tela.textoBotaoPrincipal());
		tela.botaoPrincipal().doClick();

		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals(opcao, comando.getString("opcao").orElse(""));
	}

	@Test
	void desistirEmDecisaoDeAtaqueEnviaDeixarPartirEVoltaAoTabuleiroAoReceberEstado() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE), null)));

		tela.botaoDesistir().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals(Partida.OPCAO_DEIXAR_PARTIR_MERCANTE, comando.getString("opcao").orElse(""));
		assertTrue(voltas.isEmpty());

		JsonObject resultado = JsonObject.builder().put("aplicado", true).put("duplicado", false)
				.put("resultado", JsonObject.builder().put("detalhe", "Mercador deixado partir").build())
				.build();
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resultado)));
		assertTrue(tela.operacaoConfirmada());
		assertTrue(voltas.isEmpty(), "aguarda o estado da partida antes de voltar");
		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payload(null, List.of(), null))));
		assertEquals(1, voltas.size());
	}

	@Test
	void desistirEmDecisaoDeNacionalidadeVoltaSemEnviarComando() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_NACIONALIDADE_3", List.of("ESPANHA", "INGLATERRA"), null)));

		tela.botaoDesistir().doClick();

		assertEquals(1, voltas.size());
		assertTrue(enviados.isEmpty());
		assertFalse(tela.operacaoConfirmada());
	}

	@Test
	void estadoComNovaDecisaoAtualizaATelaSemVoltarEResolveFechaAoTerminar() {
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE), null)));

		JsonObject resultado = JsonObject.builder().put("aplicado", true).put("duplicado", false)
				.put("resultado", JsonObject.builder().put("detalhe", "Ataque iniciado").build()).build();
		tela.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, resultado)));
		List<String> opcoesCarga = List.of(Partida.OPCAO_ADICIONAR_CARGA, Partida.OPCAO_PARAR);
		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				payload("MERCANTE_CARGA_2", opcoesCarga, ataqueJson()))));
		assertTrue(voltas.isEmpty());
		assertEquals("MERCANTE_CARGA_2", tela.decisaoIdAtual());
		assertEquals(Partida.OPCAO_PARAR, tela.opcaoSelecionada());

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 3,
				payload(null, List.of(), null))));
		assertEquals(1, voltas.size());
	}

	@Test
	void sucessoMantemRelatorioComSaqueECargasAteConfirmar() {
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), evento -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));

		JsonObject sucesso = comRelatorioDeSucesso(payload(null, List.of(), null));
		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, sucesso)));

		assertTrue(tela.emResultadoSucesso());
		assertTrue(voltas.isEmpty(), "sucesso não volta ao mapa antes da confirmação");
		assertEquals("CONFIRMAR", tela.textoBotaoPrincipal());
		String relatorio = tela.textoRelatorioSucesso();
		assertTrue(relatorio.contains("Saque recebido: 12 ouros"), relatorio);
		assertTrue(relatorio.contains("Cargas levadas: COMIDA, RUM"), relatorio);
		assertTrue(relatorio.contains("Cargas perdidas: AÇÚCAR"), relatorio);
		assertTrue(relatorio.contains("Mastros: 1/2 CRÍTICO"), relatorio);
		assertTrue(relatorio.contains("Glória: ganhou +1"), relatorio);
		assertTrue(relatorio.contains("carta de glória: Presa fácil"), relatorio);

		tela.botaoPrincipal().doClick();
		assertEquals(1, voltas.size());
	}

	@Test
	void derrotaMantemTelaComRelatorioInlineEApenasConfirmarVolta() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
				() -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));

		JsonObject derrota = comRelatorioDeDerrota(payload(null, List.of(), null));
		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, derrota)));

		assertTrue(tela.emResultadoDerrota());
		assertTrue(voltas.isEmpty(), "derrota não fecha a tela antes de confirmar");
		assertTrue(tela.opcoes().isEmpty(), "ações de cartas ficam indisponíveis no resultado");
		assertEquals("CONFIRMAR", tela.textoBotaoPrincipal());
		assertTrue(tela.botaoPrincipal().isEnabled());
		assertFalse(tela.botaoDesistir().isEnabled());
		assertFalse(tela.botaoDesistir().isVisible());
		String relatorio = tela.textoRelatorioDerrota();
		assertTrue(relatorio.contains("Embarcação afundada"), relatorio);
		assertTrue(relatorio.contains("Casco: 2/2 DESTRUÍDO"), relatorio);
		assertTrue(relatorio.contains("Mastros: 1/2 CRÍTICO"), relatorio);
		assertTrue(relatorio.contains("Cargas perdidas: 3"), relatorio);
		assertTrue(relatorio.contains("Ouro não obtido: 12"), relatorio);
		assertTrue(relatorio.contains("Ficha de Mercador devolvida virada para baixo à trilha"), relatorio);
		assertTrue(tela.textoFeedback().contains("Embarcação afundada"));

		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}

		tela.botaoDesistir().doClick();
		assertTrue(voltas.isEmpty(), "desistir fica desabilitado no relatório de derrota");
		tela.botaoPrincipal().doClick();
		assertTrue(tela.resultadoConfirmado());
		assertEquals(1, voltas.size());
		assertTrue(enviados.isEmpty(), "confirmar relatório de derrota não envia novo comando");
	}

	@Test
	void derrotaExibeBlocoDePosBatalhaDoMedico() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject base = comRelatorioDeDerrota(payload(null, List.of(), null));
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: ataque sem saque").build(),
				JsonObject.builder().put("acao", "ESPECIALISTA")
						.put("detalhe", "Médico do navio: teste de Liderança com 1 sucesso(s); "
								+ "recuperou 1 tripulação(ões) (tripulação 1/2 → 2/2)")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertTrue(tela.emResultadoDerrota());
		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Médico do navio"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Liderança"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.textoRelatorioDerrota().contains("Pós-batalha: Médico do navio"),
				tela.textoRelatorioDerrota());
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
	void erroMantemATelaComFeedback() {
		List<Integer> voltas = new ArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> voltas.add(1));
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE), null)));
		JsonObject erro = JsonObject.builder().put("codigo", "ATAQUE_MERCANTE_INVALIDO")
				.put("mensagem", "Ataque bloqueado").build();
		tela.aoReceberErro(ModelosTeste.erro(new Envelope(TipoMensagem.ERRO, "P1", "J1", 1, erro)));

		assertTrue(tela.textoFeedback().contains("ATAQUE_MERCANTE_INVALIDO"));
		assertTrue(voltas.isEmpty());
	}

	@Test
	void janelaDeIconesExibeRerrolarCombateDeTripulacaoRestritoATripulacao() {
		for (String id : List.of("CARTA-GLORIA-17", "CARTA-GLORIA-18", "CARTA-GLORIA-21")) {
			List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
			TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null,
					() -> { });
			String opcao = id + "@TRIPULACAO";
			tela.iniciar(ModelosTeste.visao(payload("MERCANTE_GLORIA_ICONES_5",
					List.of(Partida.OPCAO_NAO_USAR, opcao), ataqueJson())));

			assertEquals("MERCANTE_GLORIA_ICONES_5", tela.decisaoIdAtual());
			assertTrue(tela.opcoes().contains(opcao), tela.opcoes().toString());
			tela.selecionarOpcao(opcao);
			assertEquals("USAR CARTA DE GLÓRIA", tela.botaoPrincipal().getText());
			tela.botaoPrincipal().doClick();
			EventoJogo comando = aguardarComando(enviados,
					enviado -> opcao.equals(enviado.getString("opcao").orElse("")));
			assertEquals("MERCANTE_GLORIA_ICONES_5", comando.getString("decisaoId").orElse(""));
			assertTrue(comando.getArray("dados").isEmpty());

			String rotulo = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), opcao);
			assertTrue(rotulo.contains("RERROLAR COMBATE DE TRIPULAÇÃO"), rotulo);
			assertTrue(rotulo.contains("TRIPULAÇÃO"), rotulo);
			assertFalse(rotulo.contains("CARTA-GLORIA"), rotulo);
		}
	}
	@Test
	void derrotaExibeBlocoDePosBatalhaDoSalveOQuePuder() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject base = comRelatorioDeDerrota(payload(null, List.of(), null));
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: ataque sem saque").build(),
				JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("detalhe",
								"Salve o que puder: reparou 3 ponto(s) de dano (CASCO 1, CANHOES 1, TRIPULACAO 1)")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Salve o que puder"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("reparou 3 ponto(s)"),
				tela.posBatalhaRegistro().toString());
	}

	@Test
	void ataqueExibeBlocoDePosBatalhaDoInterrogar() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject base = payload(null, List.of(), null);
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: SAQUE com sucesso, 8 ouros")
						.build(),
				JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("detalhe", "Interrogar: rumor 'Ilha do tesouro' obtido por 2 ouro(s)")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Interrogar"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Ilha do tesouro"),
				tela.posBatalhaRegistro().toString());
	}

	@Test
	void ataqueExibeBlocoDePosBatalhaDoDiarioDoCapitao() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject base = payload(null, List.of(), null);
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: SAQUE com sucesso, 8 ouros")
						.build(),
				JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("detalhe",
								"Diário do capitão: o navio naval de Capitão Naval moveu de Tortuga para Havana")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Diário do capitão"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Tortuga"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Havana"),
				tela.posBatalhaRegistro().toString());
	}

	@Test
	void ataqueExibeBlocoDePosBatalhaDaVitimaDeInfluencia() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2", List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject base = payload(null, List.of(), null);
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: SAQUE com sucesso, 8 ouros")
						.build(),
				JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("detalhe",
								"Vítima de influência: J1 recebeu +1 nível de recompensa da nação INGLATERRA "
										+ "por ataque mercante (nível 2)")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertEquals(1, tela.posBatalhaRegistro().size());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("Vítima de influência"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("INGLATERRA"),
				tela.posBatalhaRegistro().toString());
		assertTrue(tela.posBatalhaRegistro().get(0).contains("ataque mercante"),
				tela.posBatalhaRegistro().toString());
	}

	@Test
	void decisaoDeGrandeEscapadaNoMercanteMostraDescarteEncerramentoEEnviaUso() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), enviados::add, null, () -> { });
		String descricao = "Grande escapada: descartar todas as 2 carta(s) comprada(s) no ataque mercante e "
				+ "encerrar o ataque? Confirme para consumir a carta, descartar as cartas compradas e encerrar "
				+ "o ataque sem resolver o saque; recuse para continuar o ataque. Os efeitos já disparados são "
				+ "mantidos.";
		JsonObject base = comDescricaoDecisao(payload(Partida.DECISAO_MERCANTE_FUGA_GLORIA + "1",
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-43"), ataqueJson()), descricao);
		tela.iniciar(ModelosTeste.visao(base));

		assertEquals(Partida.DECISAO_MERCANTE_FUGA_GLORIA + "1", tela.decisaoIdAtual());
		assertEquals(Partida.OPCAO_NAO_USAR, tela.opcaoSelecionada(), "padrão é continuar sem usar");
		assertEquals("CONTINUAR SEM USAR CARTA", tela.botaoPrincipal().getText());
		tela.selecionarOpcao("CARTA-GLORIA-43");
		assertEquals("USAR CARTA DE GLÓRIA", tela.botaoPrincipal().getText());
		tela.setSize(1180, 760);
		tela.doLayout();
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
		tela.botaoPrincipal().doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> "CARTA-GLORIA-43".equals(enviado.getString("opcao").orElse("")));
		assertEquals(Partida.DECISAO_MERCANTE_FUGA_GLORIA + "1",
				comando.getString("decisaoId").orElse(""));
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, comando.getString("acao").orElse(""));
		String rotulo = RotulosMapa.rotuloOpcaoDecisao(CatalogoXml.carregar(), "CARTA-GLORIA-43");
		assertTrue(rotulo.contains("GRANDE ESCAPADA"), rotulo);
		assertFalse(rotulo.contains("CARTA-GLORIA"), rotulo);
	}

	@Test
	void resumoDeEncerramentoDaGrandeEscapadaFicaVisivelNoAtaque() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> { });
		tela.iniciar(ModelosTeste.visao(payload(Partida.DECISAO_MERCANTE_FUGA_GLORIA + "1",
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-43"), ataqueJson())));
		JsonObject base = comRelatorioDeDerrota(payload(null, List.of(), null));
		JsonObject publica = base.getObject("visaoPublica").orElseThrow();
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("eventos", JsonArray.of(
				JsonObject.builder().put("acao", "ATAQUE_MERCANTE")
						.put("detalhe", "Ataque mercante em Z01: ataque iniciado").build(),
				JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("detalhe",
								"Grande escapada: ataque mercante encerrado; 3 carta(s) descartada(s)")
						.build()));
		JsonObject comEventos = JsonObject.builder()
				.put("visaoPublica", novaPublica.build())
				.put("visaoPrivada", base.get("visaoPrivada"))
				.build();

		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				comEventos)));

		assertEquals(1, tela.posBatalhaRegistro().size());
		String resumo = tela.posBatalhaRegistro().get(0);
		assertTrue(resumo.contains("Grande escapada"), resumo);
		assertTrue(resumo.contains("ataque mercante encerrado"), resumo);
		assertTrue(resumo.contains("3 carta(s) descartada(s)"), resumo);
		assertTrue(tela.textoRelatorioDerrota().contains(
				"Pós-batalha: Grande escapada: ataque mercante encerrado; 3 carta(s) descartada(s)"),
				tela.textoRelatorioDerrota());
	}

	@Test
	void derrotaComSobreviventeExibeRetornoPortoEEscolhaDeNavio() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> {
		}, null, () -> {
		});
		tela.iniciar(ModelosTeste.visao(payload("MERCANTE_CARGA_2",
				List.of(Partida.OPCAO_PARAR), ataqueJson())));
		JsonObject derrota = comSobreviventeNoRelatorio(payload(null, List.of(), null), "P02");
		tela.atualizar(ModelosTeste.visao(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				derrota)));

		assertTrue(tela.emResultadoDerrota());
		String relatorio = tela.textoRelatorioDerrota();
		assertTrue(relatorio.contains("Sobrevivente: capitão conservado"), relatorio);
		assertTrue(relatorio.contains("Havana"), relatorio);
		assertTrue(relatorio.contains("escuna ou caravela"), relatorio);
	}

	private static JsonObject comMotimNoRecurso(JsonObject payload) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		JsonObject carta = JsonObject.builder()
				.put("id", "CARTA-GLORIA-05")
				.put("nome", "Motim")
				.put("efeitoCodigo", "MOTIM")
				.build();
		JsonObject.Builder novosRecursos = JsonObject.builder();
		for (String chave : recursos.keys()) {
			novosRecursos.put(chave, recursos.get(chave));
		}
		novosRecursos.put("cartasGloria", JsonArray.of(carta)).put("cartas", JsonArray.of(carta));
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("recursos", novosRecursos.build());
		return JsonObject.builder()
				.put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build())
				.build();
	}

	@Test
	void motimDisponivelApareceNoResumoEDicaInicialDoAtaque() {
		TelaAtaqueMercante tela = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> { }, null,
				() -> { });
		JsonObject base = comMotimNoRecurso(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE),
				ataqueJson()));
		tela.iniciar(ModelosTeste.visao(base));

		assertTrue(tela.motimDisponivel());
		String resumo = tela.resumoMotim();
		assertTrue(resumo.contains("Motim"), resumo);
		assertTrue(resumo.contains("12+ Ouros de ouro base"), resumo);
		assertTrue(resumo.contains("pagar 5"), resumo);
		assertTrue(resumo.contains("Liderança"), resumo);
		assertTrue(tela.textoFeedback().contains("Motim"), tela.textoFeedback());

		TelaAtaqueMercante sem = new TelaAtaqueMercante(CatalogoXml.carregar(), comando -> { }, null,
				() -> { });
		sem.iniciar(ModelosTeste.visao(payload("MERCANTE_ATAQUE_1",
				List.of(Partida.OPCAO_ATACAR_MERCANTE, Partida.OPCAO_DEIXAR_PARTIR_MERCANTE),
				ataqueJson())));
		assertFalse(sem.motimDisponivel());
		assertTrue(sem.resumoMotim().isBlank());
	}

}
