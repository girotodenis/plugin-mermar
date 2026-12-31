package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;

class AcoesPanelTest {

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-ACOES", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	@SuppressWarnings("unchecked")
	private static <T extends Component> T achar(Container raiz, Class<T> tipo, String nomeOuTexto) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				if (componente instanceof JButton botao && nomeOuTexto.equals(botao.getText())) {
					return (T) botao;
				}
				if (componente instanceof JComboBox<?> combo && nomeOuTexto.equals(combo.getName())) {
					return (T) combo;
				}
				if (componente instanceof JList<?> lista && nomeOuTexto.equals(lista.getName())) {
					return (T) lista;
				}
				if (componente instanceof JTextField campo && nomeOuTexto.equals(campo.getName())) {
					return (T) campo;
				}
				if (componente instanceof JCheckBox caixa && nomeOuTexto.equals(caixa.getName())) {
					return (T) caixa;
				}
			}
			if (componente instanceof Container container) {
				T encontrado = achar(container, tipo, nomeOuTexto);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Component> T acharPorNome(Container raiz, Class<T> tipo, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente) && nome.equals(componente.getName())) {
				return (T) componente;
			}
			if (componente instanceof Container container) {
				T encontrado = acharPorNome(container, tipo, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static int contarPorNome(Component raiz, String nome) {
		int total = nome.equals(raiz.getName()) ? 1 : 0;
		if (raiz instanceof Container container) {
			for (Component filho : container.getComponents()) {
				total += contarPorNome(filho, nome);
			}
		}
		return total;
	}

	private static void clicar(Component componente) {
		componente.dispatchEvent(new MouseEvent(componente, MouseEvent.MOUSE_CLICKED,
				System.currentTimeMillis(), 0, 5, 5, 1, false, MouseEvent.BUTTON1));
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

	@Test
	void antesDaPartidaNaoHabilitaAcoes() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		assertFalse(achar(painel, JButton.class, "Passar").isEnabled());
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled());
		assertFalse(achar(painel, JButton.class, "Abrir ação de porto").isEnabled());
	}

	@Test
	@SuppressWarnings({ "unchecked", "rawtypes" })
	void controlesDeTurnoPortoEConsultaDeCompraEnviamComandosCorretos() {
		Partida partida = partidaRevelada();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		JButton passar = achar(painel, JButton.class, "Passar");
		assertNotNull(passar);
		assertFalse(passar.isEnabled(), "J1 ainda tem ações restantes e não pode passar");

		JButton abrirPorto = achar(painel, JButton.class, "Abrir ação de porto");
		assertNotNull(abrirPorto);
		assertTrue(abrirPorto.isEnabled(), "J1 começa em porto válido do mapa placeholder");
		enviados.clear();
		abrirPorto.doClick();
		EventoJogo comandoPorto = aguardarComando(enviados,
				comando -> Partida.ACAO_PORTO.equals(comando.getString("acao").orElse(""))
						&& !comando.contains("atividade"));
		partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1, comandoDe(comandoPorto));
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		JButton consultar = achar(painel, JButton.class, "Consultar oferta");
		assertNotNull(consultar);
		assertTrue(consultar.isEnabled(), "ação de porto aberta deve permitir consultar oferta");
		enviados.clear();
		consultar.doClick();
		EventoJogo consulta = aguardarComando(enviados,
				comando -> AcaoPorto.ATIVIDADE_COMPRAR.equals(comando.getString("atividade").orElse("")));
		partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1, comandoDe(consulta));
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		JList<?> ofertaList = achar(painel, JList.class, "ofertaList");
		assertNotNull(ofertaList);
		assertTrue(ofertaList.getModel().getSize() > 0, "consulta secreta deve preencher a oferta privada");
		ListCellRenderer rendererOferta = ofertaList.getCellRenderer();
		Component celulaOferta = rendererOferta.getListCellRendererComponent(ofertaList,
				ofertaList.getModel().getElementAt(0), 0, false, false);
		assertTrue(celulaOferta instanceof JLabel);
		assertFalse(((JLabel) celulaOferta).getText().isBlank());
		assertNotNull(((JLabel) celulaOferta).getIcon(), "oferta deve exibir o token da carga");
		ofertaList.setSelectedIndex(0);
		JButton comprar = achar(painel, JButton.class, "Comprar selecionadas");
		assertNotNull(comprar);
		assertTrue(comprar.isEnabled());
		enviados.clear();
		comprar.doClick();
		EventoJogo compra = aguardarComando(enviados,
				comando -> AcaoPorto.ATIVIDADE_COMPRAR.equals(comando.getString("atividade").orElse(""))
						&& comando.getArray("cargas").map(array -> array.size() > 0).orElse(false));
		assertEquals(1, compra.getArray("cargas").orElseThrow().size());
	}

	@Test
	void jogadorForaDoTurnoEFicaoPendenteSaoExibidosEDecisaoEnviaOpcao() {
		Partida partida = partidaRevelada();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J2"))));
		JButton passarJ2 = achar(painel, JButton.class, "Passar");
		assertNotNull(passarJ2);
		assertFalse(passarJ2.isEnabled(), "J2 não pode agir no turno de J1");

		partida.definirDecisaoPendente("DEC-TESTE", "J1", "Escolher uma opção", List.of("A", "B"));
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));
		JComboBox<?> opcoes = achar(painel, JComboBox.class, "decisaoOpcoesCombo");
		assertNotNull(opcoes);
		assertEquals(2, opcoes.getItemCount());
		opcoes.setSelectedIndex(1);
		JButton responder = achar(painel, JButton.class, "Responder decisão");
		assertNotNull(responder);
		assertTrue(responder.isEnabled());
		responder.doClick();
		EventoJogo decisao = aguardarComando(enviados,
				comando -> Partida.ACAO_RESOLVER_DECISAO.equals(comando.getString("acao").orElse("")));
		assertEquals("DEC-TESTE", decisao.getString("decisaoId").orElse(""));
		assertEquals("B", decisao.getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeMovimentoExibeNomeDaZonaNaComboEEnviaCodigo() {
		Partida partida = partidaRevelada();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		partida.definirDecisaoPendente("NPC_ESPANHOL_1", "J1", "Escolher direção",
				List.of("Z09", Partida.OPCAO_CANCELAR_MOVIMENTO));
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		JComboBox<?> opcoes = achar(painel, JComboBox.class, "decisaoOpcoesCombo");
		assertNotNull(opcoes);
		assertEquals("Port Royal", String.valueOf(opcoes.getItemAt(0)));
		assertEquals("CANCELAR MOVIMENTO", String.valueOf(opcoes.getItemAt(1)));
		JButton responder = achar(painel, JButton.class, "Responder decisão");
		assertNotNull(responder);
		responder.doClick();
		EventoJogo decisao = aguardarComando(enviados,
				comando -> Partida.ACAO_RESOLVER_DECISAO.equals(comando.getString("acao").orElse("")));
		assertEquals("Z09", decisao.getString("opcao").orElse(""));
	}

	@Test
	void decisaoComDadosSelecionaveisEnviaSubconjuntoEscolhido() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("decisaoPendente", JsonObject.builder()
						.put("id", "COMBATE_GANCHOS_1")
						.put("jogador", "J1")
						.put("descricao", "Escolha os dados a repetir")
						.put("opcoes", JsonArray.ofStrings(List.of(Partida.OPCAO_USAR_GANCHOS,
								Partida.OPCAO_NAO_USAR)))
						.put("dadosSelecionaveis", JsonArray.of(new JsonNumber(BigDecimal.ZERO),
								new JsonNumber(BigDecimal.ONE), new JsonNumber(BigDecimal.valueOf(2))))
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payload));

		JList<?> dados = achar(painel, JList.class, "decisaoDadosList");
		assertNotNull(dados);
		assertEquals(3, dados.getModel().getSize());
		assertEquals("Dado 1", String.valueOf(dados.getModel().getElementAt(0)));
		dados.setSelectedIndices(new int[] { 1, 2 });
		JButton responder = achar(painel, JButton.class, "Responder decisão");
		assertNotNull(responder);
		assertTrue(responder.isEnabled());
		responder.doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals("COMBATE_GANCHOS_1", comando.getString("decisaoId").orElse(""));
		assertEquals(Partida.OPCAO_USAR_GANCHOS, comando.getString("opcao").orElse(""));
		ListaApresentacao array = comando.getArray("dados").orElseThrow();
		assertEquals(2, array.size());
		assertEquals(1, ((NumeroApresentacao) array.get(0)).value().intValue());
		assertEquals(2, ((NumeroApresentacao) array.get(1)).value().intValue());
	}

	@Test
	void saquePendenteHabilitaAcoesDeSaque() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("saquePendente", JsonObject.builder()
								.put("alvo", "J2")
								.put("tipoAlvo", "JOGADOR")
								.put("ouroDisponivel", BigDecimal.valueOf(7))
								.put("cargas", JsonArray.empty())
								.put("cartasGloria", JsonArray.empty())
								.put("armas", JsonArray.empty())
								.put("especialistas", JsonArray.empty())
								.put("podeCapturarNavio", true)
								.build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payload));

		JButton saquear = achar(painel, JButton.class, "Saquear tudo");
		assertNotNull(saquear);
		assertTrue(saquear.isEnabled());
		saquear.doClick();
		EventoJogo comando = aguardarComando(enviados,
				comandoSaque -> Partida.ACAO_APLICAR_SAQUE.equals(comandoSaque.getString("acao").orElse("")));
		assertEquals("TUDO", comando.getString("modo").orElse(""));
	}

	@SuppressWarnings("unchecked")
	private static <T extends JComboBox<?>> T selecionarPorTexto(T combo, String trecho) {
		for (int i = 0; i < combo.getItemCount(); i++) {
			if (String.valueOf(combo.getItemAt(i)).contains(trecho)) {
				combo.setSelectedIndex(i);
				return combo;
			}
		}
		throw new AssertionError("Opção não encontrada: " + trecho + " em " + combo);
	}

	private static JsonObject payloadComPosicoesEAlvos() {
		return payloadComPosicoesEAlvos("PORTO");
	}

	private static JsonObject payloadComPosicoesEAlvos(String localJ1) {
		String portoJ1 = "PORTO".equals(localJ1) ? "P01" : "";
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.putStrings("jogadores", List.of("J1", "J2"))
						.put("zonas", JsonArray.of(JsonObject.builder().put("id", "Z01").build()))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder().put("zona", "Z01").put("porto", portoJ1)
										.put("local", localJ1).build())
								.put("J2", JsonObject.builder().put("zona", "Z01").put("porto", "")
										.put("local", "MAR").build())
								.build())
						.put("npcs", JsonArray.of(JsonObject.builder().put("id", "NPC-1")
								.put("capitao", "Capitão NPC").put("zona", "Z01")
								.put("embarcacaoRotulo", "Escuna").build()))
						.put("mercadoresPorZona", JsonArray.of(JsonObject.builder().put("zona", "Z01")
								.put("presente", true).build()))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("armasEspeciais", JsonArray.ofStrings(List.of("ARMA-OWNED")))
								.build())
						.build())
				.build();
	}

	@Test
	void decisaoPendenteNaVisaoPrivadaTambemEPreenchidaEResolvida() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("decisaoPendente", JsonObject.builder()
								.put("id", "DEC-PRIVADA")
								.put("jogador", "J1")
								.put("descricao", "Escolha uma opção")
								.put("opcoes", JsonArray.ofStrings(List.of("A", "B")))
								.build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payload));

		JComboBox<?> opcoes = achar(painel, JComboBox.class, "decisaoOpcoesCombo");
		assertNotNull(opcoes);
		assertEquals(2, opcoes.getItemCount());
		opcoes.setSelectedIndex(1);
		JButton responder = achar(painel, JButton.class, "Responder decisão");
		assertNotNull(responder);
		assertTrue(responder.isEnabled());
		responder.doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Partida.ACAO_RESOLVER_DECISAO.equals(enviado.getString("acao").orElse("")));
		assertEquals("DEC-PRIVADA", comando.getString("decisaoId").orElse(""));
		assertEquals("B", comando.getString("opcao").orElse(""));
	}

	@Test
	void selecaoGuiadaDeAlvosListaJogadorNpcEMercadorDaZonaAtual() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payloadComPosicoesEAlvos()));

		JComboBox<?> alvoCombo = achar(painel, JComboBox.class, "alvoCombo");
		assertNotNull(alvoCombo);
		assertEquals(4, alvoCombo.getItemCount(), "Sem alvo + jogador + NPC + mercador");
		JButton rastrear = achar(painel, JButton.class, "Rastrear");
		assertNotNull(rastrear);
		assertFalse(rastrear.isEnabled(), "atracado no porto não pode rastrear");
		assertFalse(alvoCombo.isEnabled(), "alvos de rastreio ficam bloqueados no porto");

		painel.atualizar(ModelosTeste.visao(payloadComPosicoesEAlvos("MAR")));
		alvoCombo = achar(painel, JComboBox.class, "alvoCombo");
		rastrear = achar(painel, JButton.class, "Rastrear");
		assertNotNull(alvoCombo);
		assertNotNull(rastrear);
		assertTrue(rastrear.isEnabled(), "no mar o rastreio fica disponível");
		assertTrue(alvoCombo.isEnabled());

		for (String[] caso : List.of(new String[] { "Jogador J2", "J2" }, new String[] { "NPC-1", "NPC-1" },
				new String[] { "Ficha de mercador", "MERCADOR-Z01" })) {
			selecionarPorTexto(alvoCombo, caso[0]);
			enviados.clear();
			rastrear.doClick();
			EventoJogo comando = aguardarComando(enviados,
					enviado -> Partida.ACAO_RASTREAR.equals(enviado.getString("acao").orElse("")));
			assertEquals(caso[1], comando.getString("alvo").orElse(""));
		}
	}

	@Test
	void selecaoGuiadaDeArmaEEspecialistaUsaCatalogoEPortoAtual() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", payloadComPosicoesEAlvos().getObject("visaoPublica").orElseThrow())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("armasEspeciais", JsonArray.ofStrings(List.of("ARMA-OWNED")))
								.build())
						.put("porto", JsonObject.builder().put("porto", "P01").build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payload));

		JComboBox<?> servico = achar(painel, JComboBox.class, "servicoCombo");
		JComboBox<?> arma = achar(painel, JComboBox.class, "armaCombo");
		JComboBox<?> operacaoArma = achar(painel, JComboBox.class, "operacaoArmaCombo");
		assertNotNull(servico);
		assertNotNull(arma);
		assertNotNull(operacaoArma);
		selecionarPorTexto(servico, AcaoPorto.SERVICO_ARMA_ESPECIAL);
		assertEquals(12, arma.getItemCount(), "catálogo oficial possui 12 armas especiais consolidadas");
		selecionarPorTexto(arma, "CARTA-ARMA_ESPECIAL-01");
		assertFalse(String.valueOf(arma.getSelectedItem()).contains("PROVISÓRIO"));
		JButton estaleiro = achar(painel, JButton.class, "Executar estaleiro");
		assertNotNull(estaleiro);
		assertTrue(estaleiro.isEnabled());
		estaleiro.doClick();
		EventoJogo compra = aguardarComando(enviados,
				enviado -> AcaoPorto.SERVICO_ARMA_ESPECIAL.equals(enviado.getString("servico").orElse("")));
		assertEquals("CARTA-ARMA_ESPECIAL-01", compra.getString("arma").orElse(""));
		assertEquals("COMPRAR", compra.getString("operacao").orElse(""));

		enviados.clear();
		operacaoArma.setSelectedItem("VENDER");
		assertEquals(1, arma.getItemCount(), "venda guiada lista apenas armas possuídas");
		selecionarPorTexto(arma, "ARMA-OWNED");
		estaleiro.doClick();
		EventoJogo venda = aguardarComando(enviados,
				enviado -> "VENDER".equals(enviado.getString("operacao").orElse("")));
		assertEquals("ARMA-OWNED", venda.getString("arma").orElse(""));

		JComboBox<?> especialista = achar(painel, JComboBox.class, "especialistaCombo");
		assertNotNull(especialista);
		assertEquals(1, especialista.getItemCount(), "P01 possui um especialista no catálogo provisório");
		assertTrue(String.valueOf(especialista.getItemAt(0)).contains("Andrew Cobb"));
		JButton contratar = achar(painel, JButton.class, "Contratar especialista");
		assertNotNull(contratar);
		assertTrue(contratar.isEnabled());
		enviados.clear();
		contratar.doClick();
		EventoJogo contrato = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_ESPECIALISTA.equals(enviado.getString("atividade").orElse("")));
		assertEquals("CARTA-GLORIA-63", contrato.getString("carta").orElse(""));
	}

	@Test
	void selecaoItemAItemDeSaqueEnviaCamposSelecionados() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("saquePendente", JsonObject.builder()
								.put("alvo", "J2")
								.put("tipoAlvo", "JOGADOR")
								.put("ouroDisponivel", BigDecimal.valueOf(7))
								.put("cargas", JsonArray.of(
										AdaptadorProtocoloJson.paraHost(new Carga("CARGA-01", "ACUCAR").paraJson()),
										AdaptadorProtocoloJson.paraHost(new Carga("CARGA-02", "RUM").paraJson())))
								.put("cartasGloria", JsonArray.ofStrings(List.of("CARTA-GLORIA-01")))
								.put("rumor", "CARTA-RUMOR-01")
								.put("armas", JsonArray.ofStrings(List.of("ARMA-01")))
								.put("especialistas", JsonArray.ofStrings(List.of("CARTA-GLORIA-63")))
								.put("podeCapturarNavio", true)
								.build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(payload));

		JTextField ouro = achar(painel, JTextField.class, "saqueOuroField");
		JList<?> cargas = achar(painel, JList.class, "saqueCargasList");
		JList<?> cartas = achar(painel, JList.class, "saqueCartasList");
		JList<?> armas = achar(painel, JList.class, "saqueArmasList");
		JList<?> especialistas = achar(painel, JList.class, "saqueEspecialistasList");
		JCheckBox rumor = achar(painel, JCheckBox.class, "saqueRumorCheck");
		JCheckBox capturar = achar(painel, JCheckBox.class, "saqueCapturarCheck");
		assertNotNull(ouro);
		assertNotNull(cargas);
		assertNotNull(cartas);
		assertNotNull(armas);
		assertNotNull(especialistas);
		assertNotNull(rumor);
		assertNotNull(capturar);
		assertEquals(2, cargas.getModel().getSize());
		ouro.setText("3");
		cargas.setSelectedIndex(1);
		cartas.setSelectedIndex(0);
		armas.setSelectedIndex(0);
		especialistas.setSelectedIndex(0);
		rumor.setSelected(true);
		capturar.setSelected(true);
		JButton aplicar = achar(painel, JButton.class, "Aplicar seleção");
		assertNotNull(aplicar);
		assertTrue(aplicar.isEnabled());
		aplicar.doClick();

		EventoJogo comando = aguardarComando(enviados,
				enviado -> "SELECAO".equals(enviado.getString("modo").orElse("")));
		assertEquals(3, comando.getNumber("ouro").orElseThrow().intValue());
		assertEquals("CARGA-02", comando.getArray("cargas").orElseThrow().values().get(0).toJavaObject());
		assertEquals("CARTA-GLORIA-01", comando.getArray("cartas").orElseThrow().values().get(0).toJavaObject());
		assertEquals("ARMA-01", comando.getArray("armas").orElseThrow().values().get(0).toJavaObject());
		assertEquals("CARTA-GLORIA-63",
				comando.getArray("especialistas").orElseThrow().values().get(0).toJavaObject());
		assertTrue(comando.getBoolean("rumor").orElse(false));
		assertTrue(comando.getBoolean("capturarNavio").orElse(false));
	}

	@Test
	void abasPrincipaisExibemJogadorPartidaEDemandaComInformacoesDaPartida() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		assertEquals(4, painel.abasPrincipais().getTabCount());
		assertEquals("Jogador", painel.abasPrincipais().getTitleAt(0));
		assertEquals("Partida", painel.abasPrincipais().getTitleAt(1));
		assertEquals("Demanda", painel.abasPrincipais().getTitleAt(2));
		assertEquals("Ajuda", painel.abasPrincipais().getTitleAt(3));
		JScrollPane rolagem = assertInstanceOf(JScrollPane.class,
				painel.abasPrincipais().getComponentAt(1));
		assertSame(painel.informacoesPanel(), rolagem.getViewport().getView());
		JScrollPane rolagemDemanda = assertInstanceOf(JScrollPane.class,
				painel.abasPrincipais().getComponentAt(2));
		assertSame(painel.demandasPanel(), rolagemDemanda.getViewport().getView());
		JScrollPane rolagemAjuda = assertInstanceOf(JScrollPane.class,
				painel.abasPrincipais().getComponentAt(3));
		assertSame(painel.ajudaPanel(), rolagemAjuda.getViewport().getView());

		painel.atualizar(ModelosTeste.visao(JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("rodada", BigDecimal.valueOf(3))
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build()));
		assertTrue(painel.informacoesPanel().textoIndicadores().contains("Rodada: 3"));
		assertTrue(painel.informacoesPanel().textoIndicadores().contains("Ações restantes: 2"));

		painel.atualizar(ModelosTeste.visao(DemandasPanelTest.payloadPartida("EM_ANDAMENTO",
				List.of(DemandasPanelTest.zona("Z01", "Nassau", true, "INGLATERRA")),
				List.of(DemandasPanelTest.porto("P01", "Nassau", "Z01", "INGLATERRA",
						DemandasPanelTest.demandaRevelada("ACUCAR", "Demanda", true))))));
		assertEquals("Açúcar", painel.demandasPanel().linha("Z01").demandaNome());
	}

	@Test
	void abasIncluemTurnoPortoDecisaoESaque() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		assertEquals(4, painel.abas().getTabCount());
		assertEquals("Turno", painel.abas().getTitleAt(0));
		assertEquals("Porto", painel.abas().getTitleAt(1));
		assertEquals("Decisão", painel.abas().getTitleAt(2));
		assertEquals("Saque", painel.abas().getTitleAt(3));
	}

	@Test
	void ajudaAcompanhaPreparacaoMapaEPorto() {
		AcoesPanel painel = new AcoesPanel(comando -> { });

		JsonObject preparacaoEmLote = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.ZERO)
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", false)
								.put("modoCapitaes", "LOTE_ESCOLHA")
								.build())
						.put("privada", JsonObject.builder()
								.put("decisaoPendente", JsonObject.builder()
										.put("id", Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO)
										.put("descricao", "Escolha capitão e embarcação")
										.build())
								.build())
						.build())
				.build();
		painel.atualizar(ModelosTeste.visao(preparacaoEmLote));
		assertEquals("Preparação — capitão e embarcação", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoOQueFazer().contains("capitão do seu lote"));

		JsonObject noMar = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder().put("zona", "Z01").put("local", "MAR").build())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
		painel.atualizar(ModelosTeste.visao(noMar));
		assertEquals("No mapa (mar)", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoRegra().contains("Atracar"));
		assertTrue(painel.ajudaPanel().textoRegra().contains("Desatracar"));

		JsonObject noPorto = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z01")
										.put("porto", "P01")
										.put("local", "PORTO")
										.build())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("porto", JsonObject.builder()
								.put("porto", "P01")
								.put("zona", "Z01")
								.put("vendasBloqueadas", false)
								.put("compraEmAndamento", false)
								.put("atividadesUtilizadas", JsonArray.empty())
								.build())
						.build())
				.build();
		painel.atualizar(ModelosTeste.visao(noPorto));
		assertEquals("Vender mercadoria", painel.ajudaPanel().topico());

		painel.portoAbas().setSelectedIndex(AjudaContextual.ABA_PORTO_COMPRAR);
		assertEquals("Comprar mercadoria", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoOQueFazer().contains("Consultar oferta"));

		painel.portoAbas().setSelectedIndex(AjudaContextual.ABA_PORTO_TRIPULACAO);
		assertEquals("Tripulação, missão e rumor", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoRegra().contains("Obter rumor"));

		painel.definirTelaAtiva(AjudaContextual.Tela.OBTER_RUMOR);
		assertEquals("Obter rumor", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoOQueFazer().contains("MANTER RUMOR ATUAL"));

		painel.definirTelaAtiva(AjudaContextual.Tela.TABULEIRO);
		assertEquals("Tripulação, missão e rumor", painel.ajudaPanel().topico());
	}

	@Test
	void focoDoMenuFlutuanteTrocaAjudaERestauraAoLimpar() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder().put("zona", "Z01").put("local", "MAR").build())
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build()));
		assertEquals("No mapa (mar)", painel.ajudaPanel().topico());

		painel.definirFocoAjudaMenu(new AjudaContextual.FocoMenu(
				AjudaContextual.TopicoMenu.RASTREAR_MERCADOR, "Mercador", "", true));
		assertEquals("Rastrear mercador", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoRegra().contains("Ficha de Mercador"));

		painel.definirFocoAjudaMenu(new AjudaContextual.FocoMenu(
				AjudaContextual.TopicoMenu.PORTO_VENDER, "VENDER MERCADORIA", "Indisponível fora do porto",
				false));
		assertEquals("Vender mercadoria", painel.ajudaPanel().topico());
		assertTrue(painel.ajudaPanel().textoOQueFazer().contains("Indisponível fora do porto"));

		painel.definirFocoAjudaMenu(AjudaContextual.FocoMenu.nenhum());
		assertEquals("No mapa (mar)", painel.ajudaPanel().topico());
	}

	@Test
	void escolhaDeNavioFicaNoCardSuaEmbarcacaoEEnviaComandoEscolherNavio() {
		JsonObject payloadPendente = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.ZERO)
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", false)
								.put("aguardandoEscolha", JsonArray.ofStrings(List.of("J1", "J2")))
								.build())
						.put("privada", JsonObject.builder()
								.put("decisaoPendente", JsonObject.builder()
										.put("descricao", "Escolha embarcação")
										.build())
								.build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);

		painel.atualizar(ModelosTeste.visao(payloadPendente));
		assertTrue(painel.cartasJogador().escolhaNavioVisivel());
		JButton escuna = achar(painel, JButton.class, "Escuna");
		JButton caravela = achar(painel, JButton.class, "Caravela");
		assertNotNull(escuna, "botão token da Escuna no card Sua embarcação");
		assertNotNull(caravela, "botão token da Caravela no card Sua embarcação");
		assertTrue(escuna.isEnabled());
		assertTrue(caravela.isEnabled());

		caravela.doClick();
		EventoJogo comando = aguardarComando(enviados,
				enviado -> Preparacao.ACAO_ESCOLHER_NAVIO.equals(enviado.getString("acao").orElse("")));
		assertEquals(TipoNavio.CARAVELA.name(), comando.getString("navio").orElse(""));

		JsonObject payloadRegistrado = JsonObject.builder()
				.put("visaoPublica", payloadPendente.getObject("visaoPublica").orElseThrow())
				.put("visaoPrivada", payloadPendente.getObject("visaoPrivada").orElseThrow())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder().put("revelada", false)
								.putStrings("aguardandoEscolha", List.of("J2")).build())
						.put("privada", JsonObject.builder()
								.put("navio", JsonObject.builder().put("tipoRotulo", "Caravela").build())
								.build())
						.build())
				.build();
		painel.atualizar(ModelosTeste.visao(payloadRegistrado));
		assertFalse(painel.cartasJogador().escolhaNavioVisivel(),
				"após a escolha os botões-token somem");
		assertFalse(escuna.isEnabled());
		assertFalse(caravela.isEnabled());
		assertTrue(painel.cartasJogador().textoEmbarcacao().contains("Caravela"));
		assertTrue(painel.cartasJogador().textoEmbarcacao().contains("Escolha registrada"));

		JsonObject payloadRevelado = JsonObject.builder()
				.put("visaoPublica", payloadPendente.getObject("visaoPublica").orElseThrow())
				.put("visaoPrivada", payloadPendente.getObject("visaoPrivada").orElseThrow())
				.put("preparacao", JsonObject.builder()
						.put("publica", JsonObject.builder()
								.put("revelada", true)
								.putStrings("aguardandoEscolha", List.of())
								.build())
						.put("privada", JsonObject.builder()
								.put("navio", JsonObject.builder().put("tipoRotulo", "Caravela").build())
								.build())
						.build())
				.build();
		painel.atualizar(ModelosTeste.visao(payloadRevelado));
		assertFalse(painel.cartasJogador().escolhaNavioVisivel());
		assertFalse(escuna.isEnabled());
		assertFalse(caravela.isEnabled());
		assertTrue(painel.cartasJogador().textoEmbarcacao().contains("Caravela"));
	}

	private static JsonObject payloadCartasJogador(int danoCasco, int tripulacaoAtual, boolean comMissao,
			boolean comRumor) {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("limiteMaoGloria", BigDecimal.valueOf(4))
						.put("gloriaPublica", JsonObject.builder().put("J1", BigDecimal.ZERO).build())
						.put("trilhaGloria", JsonObject.builder()
								.put("meta", BigDecimal.TEN)
								.put("valores", JsonObject.builder().put("J1", BigDecimal.ZERO).build())
								.build())
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P01").put("nome", "Nassau").build()))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("capitao", JsonObject.builder()
										.put("id", "CAP-03")
										.put("nome", "Frances Wright")
										.put("portoOrigem", "P01")
										.put("pericias", JsonObject.builder()
												.put("navegacao", BigDecimal.valueOf(2))
												.put("rastrear", BigDecimal.valueOf(3))
												.put("lideranca", BigDecimal.valueOf(3))
												.put("influencia", BigDecimal.valueOf(2))
												.build())
										.put("habilidadeEspecial",
												"Em portos ingleses, repara gratuitamente um ponto de dano.")
										.build())
								.put("navio", JsonObject.builder()
										.put("tipo", "ESCUNA")
										.put("tipoRotulo", "Escuna")
										.put("rigidez", BigDecimal.valueOf(2))
										.put("carga", BigDecimal.valueOf(2))
										.put("tripulacao", BigDecimal.valueOf(2))
										.put("canhoes", BigDecimal.valueOf(1))
										.put("manobrabilidade", BigDecimal.valueOf(4))
										.put("placeholder", true)
										.build())
								.put("locaisImpacto", JsonObject.builder()
										.put("casco", BigDecimal.valueOf(2))
										.put("mastros", BigDecimal.valueOf(2))
										.put("carga", BigDecimal.valueOf(2))
										.put("tripulacao", BigDecimal.valueOf(2))
										.put("canhoes", BigDecimal.valueOf(1))
										.build())
								.put("danos", JsonObject.builder()
										.put("casco", BigDecimal.valueOf(danoCasco))
										.put("mastros", BigDecimal.ZERO)
										.put("carga", BigDecimal.ZERO)
										.put("tripulacao", BigDecimal.ZERO)
										.put("canhoes", BigDecimal.ZERO)
										.build())
								.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoAtual))
								.put("ouro", BigDecimal.TEN)
								.put("ouroEnterrado", BigDecimal.ZERO)
								.put("carga", JsonArray.of(
										AdaptadorProtocoloJson.paraHost(new Carga("CARGA-01", "ACUCAR").paraJson()),
										AdaptadorProtocoloJson.paraHost(new Carga("CARGA-02", "RUM").paraJson())))
								.put("cartas", JsonArray.of(JsonObject.builder()
										.put("id", "CARTA-GLORIA-01")
										.put("texto", "Receba 2 ouros extras ao vender mercadorias.")
										.build()))
								.put("missao", comMissao
										? JsonObject.builder()
												.put("id", "CARTA-MISSAO-01")
												.put("nome", "Entrega em Nassau")
												.put("texto", "Leve a carga ao porto.")
												.build()
										: JsonNull.INSTANCE)
								.put("rumor", comRumor
										? JsonObject.builder()
												.put("id", "CARTA-RUMOR-01")
												.put("texto", "Mapa do tesouro em Port Royal.")
												.build()
										: JsonNull.INSTANCE)
								.build())
						.build())
				.build();
	}

	@Test
	void cartoesAcimaDasAbasExibemCapitaoEmbarcacaoEABordo() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, false, false)));

		String capitao = painel.cartasJogador().textoCapitao();
		assertTrue(capitao.contains("Frances Wright"));
		assertTrue(capitao.contains("Nassau"));
		assertTrue(capitao.contains("Habilidade especial"));
		assertTrue(capitao.contains("Navegação 2"));
		assertTrue(capitao.contains("Rastrear 3"));
		assertTrue(capitao.contains("Liderança 3"));
		assertTrue(capitao.contains("Influência 2"));
		assertTrue(capitao.contains("Glória pública 0/10"));
		assertTrue(capitao.contains("Ouro enterrado 0 · privado"));
		assertTrue(capitao.contains("Pirataria: Não pirata"));
		assertTrue(capitao.contains("Caçado por: nenhuma nação"));

		String embarcacao = painel.cartasJogador().textoEmbarcacao();
		assertTrue(embarcacao.contains("Escuna"));
		assertTrue(embarcacao.contains("Casco 2/2"));
		assertTrue(embarcacao.contains("Mastros 2/2"));
		assertTrue(embarcacao.contains("Carga 2/2"));
		assertTrue(embarcacao.contains("Tripulação 2/2"));
		assertTrue(embarcacao.contains("Canhões 1/1"));
		assertTrue(embarcacao.contains("Manobrabilidade 4"));
		assertTrue(embarcacao.contains("Ouro a bordo 10"));
		assertTrue(embarcacao.contains("Sem danos"));
		assertFalse(embarcacao.toLowerCase().contains("miniatura"),
				"miniatura ausente não é exibida como se existisse");

		var abasABordo = painel.cartasJogador().abasABordo();
		assertEquals(5, abasABordo.getTabCount());
		assertEquals("Sua embarcação", abasABordo.getTitleAt(0));
		assertEquals("Carga 2", abasABordo.getTitleAt(1));
		assertEquals("Cartas de glória 1", abasABordo.getTitleAt(2));
		assertEquals("Missão 0", abasABordo.getTitleAt(3));
		assertEquals("Rumor 0", abasABordo.getTitleAt(4));
		assertTrue(painel.cartasJogador().textoAbaABordo(0).contains("Escuna"),
				"a primeira aba traz os dados da embarcação");
		String rumor = painel.cartasJogador().textoAbaABordo(4);
		assertTrue(rumor.contains("Nenhum rumor em mãos"));
		assertTrue(rumor.contains("Rumores descobertos aparecerão aqui, em sua área privada."));
		String carga = painel.cartasJogador().textoAbaABordo(1);
		assertTrue(carga.contains("Açúcar"));
		assertTrue(carga.contains("Rum"));
	}

	@Test
	void cartaoDoCapitaoExibePirataENacoesQueOCacam() {
		JsonObject payload = comRecompensasPublicas(payloadCartasJogador(0, 2, false, false), "J1",
				"ESPANHA=2", "INGLATERRA=1");
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payload));

		String capitao = painel.cartasJogador().textoCapitao();
		assertTrue(capitao.contains("Pirataria: Pirata"));
		assertTrue(capitao.contains("Caçado por: Espanha (nível 2), Inglaterra (nível 1)"));
	}

	private static JsonObject comRecompensasPublicas(JsonObject payload, String jogadorId, String... linhas) {
		JsonObject base = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		JsonObject.Builder publica = JsonObject.builder();
		for (String chave : base.keys()) {
			publica.put(chave, base.get(chave));
		}
		publica.put("trilhaRecompensas", JsonObject.builder()
				.put("porJogador", JsonObject.builder()
						.putStrings(jogadorId, List.of(linhas))
						.build())
				.build());
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			total.put(chave, payload.get(chave));
		}
		total.put("visaoPublica", publica.build());
		return total.build();
	}

	private static JsonObject comClemencia(JsonObject payload, boolean disponivel, boolean saldo, boolean usado) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			novaPrivada.put(chave, privada.get(chave));
		}
		novaPrivada.put("clemencia", JsonObject.builder().put("evento", "CARTA-EVENTO-03")
				.put("custo", BigDecimal.valueOf(5)).put("disponivel", disponivel)
				.put("saldoSuficiente", saldo).put("usado", usado).build());
		JsonObject.Builder resultado = JsonObject.builder();
		for (String chave : payload.keys()) {
			resultado.put(chave, payload.get(chave));
		}
		return resultado.put("visaoPrivada", novaPrivada.build()).build();
	}

	@Test
	void clemenciaMostraIconesElegiveisEExigeConfirmacaoAntesDeEnviar() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		List<String> confirmacoes = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		JsonObject base = comRecompensasPublicas(payloadCartasJogador(0, 2, false, false), "J1",
				"ESPANHA=2", "INGLATERRA=1", "FRANCA=1");
		painel.atualizar(ModelosTeste.visao(base));
		assertNull(acharPorNome(painel, JButton.class, "perdao:INGLATERRA"));
		painel.atualizar(ModelosTeste.visao(comClemencia(base, true, true, false)));
		JButton botao = acharPorNome(painel, JButton.class, "perdao:INGLATERRA");
		assertNotNull(botao);
		assertNotNull(botao.getIcon());
		assertTrue(botao.isEnabled());
		assertNotNull(acharPorNome(painel, JButton.class, "perdao:FRANCA"));
		assertNull(acharPorNome(painel, JButton.class, "perdao:ESPANHA"));
		painel.definirConfirmacaoPerdao((nacao, custo) -> {
			confirmacoes.add(nacao + ":" + custo);
			return false;
		});
		botao.doClick();
		assertEquals(List.of("INGLATERRA:5"), confirmacoes);
		assertTrue(enviados.isEmpty());
		painel.definirConfirmacaoPerdao((nacao, custo) -> true);
		botao.doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PAGAR_PERDAO.equals(c.getString("acao").orElse("")));
		assertEquals("CARTA-EVENTO-03", comando.getString("evento").orElse(""));
		assertEquals("INGLATERRA", comando.getString("nacao").orElse(""));
		assertFalse(botao.isEnabled());
		painel.atualizarEstadoConexao(EstadoConexao.DESCONECTADO, "");
		painel.atualizar(ModelosTeste.visao(comClemencia(base, true, true, false)));
		assertTrue(acharPorNome(painel, JButton.class, "perdao:INGLATERRA").isEnabled());
		painel.atualizar(ModelosTeste.visao(comClemencia(base, false, true, true)));
		assertNull(acharPorNome(painel, JButton.class, "perdao:FRANCA"));
	}

	@Test
	void clemenciaDesabilitaIconeSemSaldoOuForaDoTurno() {
		AcoesPanel painel = new AcoesPanel(comando -> {});
		JsonObject base = comRecompensasPublicas(payloadCartasJogador(0, 2, false, false), "J1",
				"INGLATERRA=1");
		painel.atualizar(ModelosTeste.visao(comClemencia(base, false, true, false)));
		assertFalse(acharPorNome(painel, JButton.class, "perdao:INGLATERRA").isEnabled());
		painel.atualizar(ModelosTeste.visao(comClemencia(base, true, false, false)));
		JButton botao = acharPorNome(painel, JButton.class, "perdao:INGLATERRA");
		assertFalse(botao.isEnabled());
		assertTrue(botao.getToolTipText().contains("insuficiente"));
	}

	@Test
	void cartoesRefletemDanosEMissaoERumorPrivados() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(1, 1, true, true)));

		String embarcacao = painel.cartasJogador().textoEmbarcacao();
		assertTrue(embarcacao.contains("Com danos (2)"));
		assertTrue(embarcacao.contains("Casco 1/2"));
		assertTrue(embarcacao.contains("Tripulação 1/2"));

		var abasABordo = painel.cartasJogador().abasABordo();
		assertEquals("Missão 1", abasABordo.getTitleAt(3));
		assertEquals("Rumor 1", abasABordo.getTitleAt(4));
		assertTrue(painel.cartasJogador().textoAbaABordo(3).contains("Entrega em Nassau"));
		assertTrue(painel.cartasJogador().textoAbaABordo(4).contains("Mapa do tesouro em Port Royal."));
	}

	@Test
	void cartasDeGloriaExibemNomeEmVezDoCodigo() {
		JsonArray cartas = JsonArray.of(JsonObject.builder()
				.put("id", "CARTA-GLORIA-24")
				.put("nome", "Navegar perfeitamente")
				.put("texto", "Receba ação extra")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.put("efeitoImplementado", true)
				.build());
		JsonObject resolucao = JsonObject.builder()
				.put("cartaId", "CARTA-GLORIA-24")
				.put("nome", "Navegar perfeitamente")
				.put("detalhe", "Navegar perfeitamente: +1 ação")
				.build();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(comCartasGloria(payloadCartasJogador(0, 2, false, false), cartas,
				resolucao)));

		String texto = painel.cartasJogador().textoAbaABordo(2);
		assertTrue(texto.contains("Navegar perfeitamente"));
		assertFalse(texto.contains("Última carta de glória: CARTA-GLORIA-24"));
	}

	@Test
	void cartasDeGloriaDistinguemEfeitoProvisorioDeBloqueadoEExibemUltimaResolucao() {
		JsonArray cartas = JsonArray.of(
				JsonObject.builder().put("id", "CARTA-GLORIA-24")
						.put("texto", "Navegar perfeitamente")
						.put("placeholder", true)
						.put("dadosProvisorios", true)
						.put("efeitoImplementado", true)
						.build(),
				JsonObject.builder().put("id", "CARTA-GLORIA-12")
						.put("texto", "Neblina")
						.put("placeholder", true)
						.put("dadosProvisorios", true)
						.put("efeitoImplementado", false)
						.build(),
				JsonObject.builder().put("id", "CARTA-GLORIA-01")
						.put("texto", "Aprendiz adepto")
						.put("placeholder", true)
						.put("dadosProvisorios", false)
						.put("motivoPlaceholder", "janelas de uso não transcritas")
						.build());
		JsonObject resolucao = JsonObject.builder()
				.put("cartaId", "CARTA-GLORIA-24")
				.put("detalhe", "Navegar perfeitamente: +1 ação(ões) adicional(is)")
				.build();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(comCartasGloria(payloadCartasJogador(0, 2, false, false), cartas, resolucao)));

		String texto = painel.cartasJogador().textoAbaABordo(2);
		assertTrue(texto.contains("efeito provisório aplicável"));
		assertTrue(texto.contains("efeito provisório bloqueado (não implementado)"));
		assertTrue(texto.contains("bloqueado: janelas de uso não transcritas"));
		assertTrue(texto.contains("Última carta de glória: CARTA-GLORIA-24"));
	}

	private static JsonObject comCartasGloria(JsonObject payload, JsonArray cartas, JsonObject resolucaoGloria) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject recursos = privada.getObject("recursos").orElseThrow();
		JsonObject.Builder recursosNovos = JsonObject.builder();
		for (String chave : recursos.keys()) {
			if (!"cartas".equals(chave)) {
				recursosNovos.put(chave, recursos.get(chave));
			}
		}
		recursosNovos.put("cartas", cartas);
		if (resolucaoGloria != null) {
			recursosNovos.put("resolucaoGloria", resolucaoGloria);
		}
		JsonObject.Builder privadaNova = JsonObject.builder();
		for (String chave : privada.keys()) {
			if (!"recursos".equals(chave)) {
				privadaNova.put(chave, privada.get(chave));
			}
		}
		privadaNova.put("recursos", recursosNovos.build());
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			if (!"visaoPrivada".equals(chave)) {
				total.put(chave, payload.get(chave));
			}
		}
		total.put("visaoPrivada", privadaNova.build());
		return total.build();
	}

	private static JsonObject payloadZona(JsonObject demanda, JsonObject modificacao, boolean demandaUsada) {
		JsonObject.Builder privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder().put("ouro", BigDecimal.TEN).build());
		if (demandaUsada) {
			privada.put("porto", JsonObject.builder()
					.put("porto", "P02")
					.put("vendasBloqueadas", true)
					.putStrings("atividadesUtilizadas", List.of("VENDER"))
					.build());
		}
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
								.build())
						.put("zonas", JsonArray.of(JsonObject.builder()
								.put("id", "Z02").put("nome", "Havana").put("possuiPorto", true)
								.put("nacionalidade", "ESPANHA")
								.put("efeitoLocal", "Não-piratas podem vender mercadorias em demanda por 7 ouros.")
								.put("efeitoConfirmado", true)
								.build()))
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P02").put("nome", "Havana").put("zona", "Z02")
								.put("demanda", demanda)
								.put("modificacao", modificacao)
								.build()))
						.build())
				.put("visaoPrivada", privada.build())
				.build();
	}

	@Test
	void cartaoZonaExibeHabilidadeDemandaEModificacaoPublica() {
		JsonObject demanda = JsonObject.builder()
				.put("revelada", true).put("viradaParaBaixo", false)
				.put("id", "FICHA-DEMANDA-01").put("descricao", "Demanda de Açúcar")
				.put("mercadoria", "ACUCAR")
				.build();
		JsonObject modificacao = JsonObject.builder()
				.put("revelada", true).put("viradaParaBaixo", false)
				.put("rotulo", "Casco reforçado").put("efeito", "Pode absorver um impacto")
				.build();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadZona(demanda, modificacao, false)));

		String zona = painel.cartasJogador().textoZona();
		assertTrue(zona.contains("Havana"));
		assertTrue(zona.contains("no porto P02"));
		assertTrue(zona.contains("Não-piratas podem vender mercadorias em demanda por 7 ouros."));
		assertTrue(zona.contains("Disponível: Açúcar"));
		assertTrue(zona.contains("Pública: Casco reforçado"));
	}

	@Test
	void cartaoZonaMarcaModificacaoProvisoriaComSelo() {
		JsonObject demanda = JsonObject.builder()
				.put("revelada", true).put("viradaParaBaixo", false)
				.put("id", "FICHA-DEMANDA-01").put("descricao", "Demanda de Açúcar")
				.put("mercadoria", "ACUCAR")
				.build();
		JsonObject modificacao = JsonObject.builder()
				.put("revelada", true).put("viradaParaBaixo", false)
				.put("rotulo", "Casco reforçado").put("efeito", "Pode absorver um impacto")
				.put("placeholder", true).put("provisorio", true)
				.build();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadZona(demanda, modificacao, false)));

		assertTrue(painel.cartasJogador().textoZona()
				.contains("Pública: Casco reforçado — Pode absorver um impacto (PROVISÓRIO)"));
	}

	@Test
	void cartaoZonaExibeDemandaModificacaoOcultasUsadasEAusentes() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		JsonObject oculta = JsonObject.builder().put("revelada", false).put("viradaParaBaixo", true).build();
		painel.atualizar(ModelosTeste.visao(payloadZona(oculta, oculta, false)));
		String zonaOculta = painel.cartasJogador().textoZona();
		assertTrue(zonaOculta.contains("Demanda: Presente, virada para baixo (oculta)."));
		assertTrue(zonaOculta.contains("Modificação à venda: Oculta, virada para baixo."));

		JsonObject vazia = JsonObject.builder().put("revelada", true).put("viradaParaBaixo", false).build();
		painel.atualizar(ModelosTeste.visao(payloadZona(vazia, vazia, false)));
		String zonaVazia = painel.cartasJogador().textoZona();
		assertTrue(zonaVazia.contains("Sem demanda disponível"));
		assertTrue(zonaVazia.contains("Nenhuma modificação disponível para venda."));

		painel.atualizar(ModelosTeste.visao(payloadZona(oculta, oculta, true)));
		assertTrue(painel.cartasJogador().textoZona().contains("Já usada neste turno"));
	}

	@Test
	void abaJogadorExibeZonaEAcoesSemBotaoAbrirAcoes() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadZona(JsonObject.builder().put("revelada", false).build(),
				JsonObject.builder().put("revelada", false).build(), false)));
		assertNull(achar(painel, JButton.class, "Abrir ações da partida"));
		assertTrue(painel.cartasJogador().cartaoZona().isVisible());
		assertFalse(painel.abas().getParent().isVisible());
	}

	@Test
	void decisaoDeCargaDoAtaqueMercanteExibeValoresDasCartasReveladas() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(1))
						.put("ataqueMercante", JsonObject.builder()
								.put("jogador", "J1")
								.put("cartas", JsonArray.of(JsonObject.builder()
										.put("id", "CARTA-CARGA-01")
										.put("mercadoria", "COMIDA")
										.put("saqueOuro", BigDecimal.ONE)
										.put("fuga", BigDecimal.ONE)
										.put("impactos", JsonObject.empty())
										.build()))
								.build())
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("decisaoPendente", JsonObject.builder()
								.put("id", "MERCANTE_CARGA_1")
								.put("jogador", "J1")
								.put("descricao", "Navegação: usar um sucesso para alterar a carga")
								.put("opcoes", JsonArray.ofStrings(List.of(
										Partida.OPCAO_TROCAR_CARGA + "CARTA-CARGA-01",
										Partida.OPCAO_PARAR)))
								.build())
						.build())
				.build();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payload));

		JComboBox<?> opcoes = achar(painel, JComboBox.class, "decisaoOpcoesCombo");
		assertNotNull(opcoes);
		assertEquals(2, opcoes.getItemCount());
		String trocar = String.valueOf(opcoes.getItemAt(0));
		assertTrue(trocar.contains("CARTA-CARGA-01"));
		assertTrue(trocar.contains("Comida"));
		assertTrue(trocar.contains("saque 1"));
		assertTrue(trocar.contains("fuga 1"));
		assertEquals("Parar e resolver ataque", String.valueOf(opcoes.getItemAt(1)));
	}

	private static JsonObject comRumor(JsonObject payload, String acao, String local) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		JsonObject.Builder recursosBuilder = JsonObject.builder();
		for (String chave : recursos.keys()) {
			recursosBuilder.put(chave, recursos.get(chave));
		}
		recursosBuilder.put("rumor", JsonObject.builder()
				.put("id", "RUMOR-01")
				.put("nome", "Rumor")
				.put("local", local)
				.put("acao", acao)
				.put("pericia", "PORTO".equals(acao) ? "INFLUENCIA" : "RASTREAR")
				.put("dadosProvisorios", true)
				.put("placeholder", false)
				.put("manterVisivel", false)
				.build());
		JsonObject.Builder privadaBuilder = JsonObject.builder();
		for (String chave : privada.keys()) {
			privadaBuilder.put(chave, privada.get(chave));
		}
		privadaBuilder.put("recursos", recursosBuilder.build());
		if ("PORTO".equals(acao)) {
			privadaBuilder.put("porto", JsonObject.builder()
					.put("porto", local)
					.put("vendasBloqueadas", false)
					.put("compraEmAndamento", false)
					.put("atividadesUtilizadas", JsonArray.empty())
					.build());
		}
		JsonObject.Builder payloadBuilder = JsonObject.builder();
		for (String chave : payload.keys()) {
			payloadBuilder.put(chave, payload.get(chave));
		}
		payloadBuilder.put("visaoPrivada", privadaBuilder.build());
		return payloadBuilder.build();
	}

	@Test
	void botaoLegadoDeRumorNoPortoSoHabilitaNoLocalCorretoERedirecionaParaResolucao() {
		Partida partida = partidaRevelada();
		partida.registrarMovimento("J1", "Z01", "P01");
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		List<String> acionados = new CopyOnWriteArrayList<>();
		painel.definirAoResolverRumor(acionados::add);
		painel.atualizar(ModelosTeste.visao(comRumor(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1")), "PORTO", "P01")));

		JButton porto = achar(painel, JButton.class, "Investigar rumor (porto)");
		JButton mar = achar(painel, JButton.class, "Investigar rumor (mar)");
		assertNotNull(porto);
		assertNotNull(mar);
		assertTrue(porto.isEnabled(), "rumor de porto no porto atual habilita o botão legado");
		assertFalse(mar.isEnabled(), "atracado no porto não habilita investigação no mar");
		porto.doClick();
		assertEquals(List.of("PORTO"), acionados);
		assertTrue(enviados.isEmpty(), "redirecionar não envia comando direto");

		painel.atualizar(ModelosTeste.visao(comRumor(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1")), "PORTO", "P02")));
		assertFalse(achar(painel, JButton.class, "Investigar rumor (porto)").isEnabled(),
				"rumor de outro porto não habilita o botão legado");
	}

	@Test
	void botaoLegadoDeRumorNoMarSoHabilitaNaZonaDoRumorEEnviaQuandoSemCallback() {
		Partida partida = partidaRevelada();
		partida.registrarMovimento("J1", "Z01", "");
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(comRumor(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1")), "RASTREAR", "Z01")));

		JButton mar = achar(painel, JButton.class, "Investigar rumor (mar)");
		assertTrue(mar.isEnabled(), "rumor de mar na zona atual habilita o botão legado");
		mar.doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_RASTREAR.equals(c.getString("acao").orElse("")));
		assertTrue(comando.getBoolean("investigarRumor").orElse(false));

		painel.atualizar(ModelosTeste.visao(comRumor(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1")), "RASTREAR", "Z99")));
		assertFalse(achar(painel, JButton.class, "Investigar rumor (mar)").isEnabled(),
				"rumor de outra zona não habilita o botão legado");
	}

	@Test
	void cartaDeMissaoExibeProgressoEBotaoDeAcao() {
		CartasJogadorPanel painel = new CartasJogadorPanel(CatalogoXml.carregar());
		List<Boolean> chamados = new CopyOnWriteArrayList<>();
		painel.definirAoResolverMissao(() -> chamados.add(true));
		JsonObject missao = JsonObject.builder().put("id", "CARTA-MISSAO-16")
				.put("nome", "Postos comerciais holandeses").put("conclusao", "PROGRESSO_EM_PORTOS")
				.put("postosEstabelecidos", BigDecimal.ONE).put("postosNecessarios", BigDecimal.valueOf(4))
				.build();
		painel.atualizar(ModelosTeste.objeto(JsonObject.empty()), ModelosTeste.objeto(JsonObject.builder()
				.put("recursos", JsonObject.builder().put("missao", missao).build()).build()),
				ModelosTeste.objeto(JsonObject.empty()), "J1");
		assertTrue(painel.textoAbaABordo(3).contains("1/4"));
		JButton botao = acharPorNome(painel, JButton.class, "acaoMissao");
		assertNotNull(botao);
		assertEquals("Estabelecer posto", botao.getText());
		botao.doClick();
		assertEquals(1, chamados.size());
	}

	@Test
	void comboLegadoDeMissaoNaoOfereceConcluirEResolverMissaoEnviaComandosDaTela() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		JComboBox<?> combo = achar(painel, JComboBox.class, "operacaoMissaoCombo");
		assertNotNull(combo);
		assertEquals(1, combo.getItemCount());
		assertEquals("REIVINDICAR", combo.getItemAt(0));

		painel.acionarResolverMissaoMenu("ACAO_PORTO", "CARTA-MISSAO-01", "CONCLUIR");
		EventoJogo concluir = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_MISSAO.equals(c.getString("atividade").orElse("")));
		assertEquals("CONCLUIR", concluir.getString("operacao").orElse(""));
		assertEquals("CARTA-MISSAO-01", concluir.getString("missao").orElse(""));

		painel.acionarResolverMissaoMenu("PROGRESSO_EM_PORTOS", "CARTA-MISSAO-16", "PROGRESSO");
		EventoJogo progresso = aguardarComando(enviados,
				c -> "PROGRESSO".equals(c.getString("operacao").orElse("")));
		assertEquals("CARTA-MISSAO-16", progresso.getString("missao").orElse(""));

		painel.acionarResolverMissaoMenu("RASTREAR_NO_MAR", "CARTA-MISSAO-02", "CONCLUIR");
		EventoJogo rastrear = aguardarComando(enviados,
				c -> Partida.ACAO_RASTREAR.equals(c.getString("acao").orElse("")));
		assertFalse(rastrear.getBoolean("investigarRumor").orElse(false));
	}

	@Test
	void obterRumorRedirecionaParaTelaDedicadaQuandoHaCallback() {
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder().put("ouro", BigDecimal.valueOf(20)).build())
						.put("porto", JsonObject.builder().put("porto", "P01").build())
						.build())
				.build();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		List<Boolean> redirecionados = new CopyOnWriteArrayList<>();
		painel.definirAoObterRumor(() -> redirecionados.add(true));
		painel.atualizar(ModelosTeste.visao(payload));

		JButton obter = achar(painel, JButton.class, "Obter rumor");
		assertNotNull(obter);
		assertTrue(obter.isEnabled());
		obter.doClick();
		assertEquals(1, redirecionados.size());
		assertTrue(enviados.isEmpty(), "redirecionar não envia comando direto");

		AcoesPanel legado = new AcoesPanel(enviados::add);
		legado.atualizar(ModelosTeste.visao(payload));
		JButton obterLegado = achar(legado, JButton.class, "Obter rumor");
		assertNotNull(obterLegado);
		obterLegado.doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_RUMOR.equals(c.getString("atividade").orElse("")));
		assertEquals("OBTER", comando.getString("operacao").orElse(""));
	}

	@Test
	void semAcoesForaDoPortoMantemPassarHabilitadoNoTurnoAtual() {
		Partida partida = partidaRevelada();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		JsonObject publica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		JsonObject.Builder novaPublica = JsonObject.builder();
		for (String chave : publica.keys()) {
			novaPublica.put(chave, publica.get(chave));
		}
		novaPublica.put("acoesRestantes", BigDecimal.ZERO);
		JsonObject.Builder novaRaiz = JsonObject.builder();
		for (String chave : payload.keys()) {
			if (!"visaoPublica".equals(chave)) {
				novaRaiz.put(chave, payload.get(chave));
			}
		}
		novaRaiz.put("visaoPublica", novaPublica.build());
		painel.atualizar(ModelosTeste.visao(novaRaiz.build()));

		JButton passar = achar(painel, JButton.class, "Passar");
		assertNotNull(passar);
		assertTrue(passar.isEnabled());
		passar.doClick();
		assertEquals(Partida.ACAO_PASSAR, aguardarComando(enviados,
				comando -> Partida.ACAO_PASSAR.equals(comando.getString("acao").orElse("")))
				.getString("acao").orElse(""));
	}

	@Test
	void modoTesteHabilitaPassarMesmoComAcoesRestantes() {
		Partida partida = partidaRevelada();
		assertEquals(3, partida.acoesRestantes(), "turno inicia com três ações");
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(comModoTeste(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1")))));

		JButton passar = achar(painel, JButton.class, "Passar");
		assertNotNull(passar);
		assertTrue(passar.isEnabled(), "no modo teste passar fica disponível com ações restantes");
		passar.doClick();
		assertEquals(Partida.ACAO_PASSAR, aguardarComando(enviados,
				comando -> Partida.ACAO_PASSAR.equals(comando.getString("acao").orElse("")))
				.getString("acao").orElse(""));
	}

	private static JsonObject comModoTeste(JsonObject payload) {
		JsonObject base = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		JsonObject.Builder publica = JsonObject.builder();
		for (String chave : base.keys()) {
			publica.put(chave, base.get(chave));
		}
		publica.put("modoTeste", true);
		JsonObject.Builder raiz = JsonObject.builder();
		for (String chave : payload.keys()) {
			if (!"visaoPublica".equals(chave)) {
				raiz.put(chave, payload.get(chave));
			}
		}
		raiz.put("visaoPublica", publica.build());
		return raiz.build();
	}

	@Test
	void sessaoDePortoAbertaHabilitaPassarEPortoMesmoSemAcoesRestantes() {
		Partida partida = partidaRevelada();
		PosicaoNavio inicial = partida.posicaoNavio("J1");
		assertTrue(inicial.emPorto());
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER).put("zona", inicial.zonaId()).build());
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", inicial.zonaId()).put("porto", inicial.portoId()).build());
		aplicar(partida, "J1", JsonObject.builder().put("acao", Partida.ACAO_PORTO).build());
		assertEquals(0, partida.acoesRestantes());
		assertNotNull(partida.acaoPortoAtual());

		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);
		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		assertTrue(achar(painel, JButton.class, "Passar").isEnabled(),
				"com a sessão de porto aberta o jogador ainda pode passar a vez");
		assertTrue(achar(painel, JButton.class, "Consultar oferta").isEnabled(),
				"atividades de porto continuam disponíveis sem ações restantes");
		assertFalse(achar(painel, JButton.class, "Mover").isEnabled());
		assertFalse(achar(painel, JButton.class, "Rastrear").isEnabled());
		assertFalse(achar(painel, JButton.class, "Aposentar").isEnabled());

		achar(painel, JButton.class, "Passar").doClick();
		assertEquals(Partida.ACAO_PASSAR, aguardarComando(enviados,
				comando -> Partida.ACAO_PASSAR.equals(comando.getString("acao").orElse("")))
				.getString("acao").orElse(""));
	}

	private static ComandoJogo comandoDe(EventoJogo evento) {
		return ComandoJogo.de(evento.dados().paraObjetoJson());
	}

	private static void aplicar(Partida partida, String jogador, JsonObject comando) {
		assertTrue(partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, AdaptadorProtocoloJson.paraComando(comando)).aplicado());
	}

	@Test
	void cartaoDoCapitaoExibeOuroDisponivelEAcoesRestantesAoLadoDoNome() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, false, false)));

		String capitao = painel.cartasJogador().textoCapitao();
		assertTrue(capitao.contains("Ouro disponível 10"), "ouro disponível vem de recursos.ouro");
		assertTrue(capitao.contains("Ações restantes 2/3"), "ações restantes vêm da visão pública");
	}

	@Test
	void cartaoDaEmbarcacaoExibeMelhoriasEArmasEspeciais() {
		JsonObject payload = comEquipamento(payloadCartasJogador(0, 2, false, false),
				JsonArray.ofStrings(List.of("DORMITORIOS_EXTRAS", "VELAS_E_AMARRACOES_AVANCADAS")),
				JsonArray.ofStrings(List.of("GANCHOS")));
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payload));

		String embarcacao = painel.cartasJogador().textoEmbarcacao();
		assertTrue(embarcacao.contains("Melhorias: Dormitórios extras, Velas e amarrações avançadas"));
		assertTrue(embarcacao.contains("Armas especiais: Ganchos"));
	}

	@Test
	void cartaoDaEmbarcacaoSemEquipamentoIndicaAusencia() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, false, false)));

		String embarcacao = painel.cartasJogador().textoEmbarcacao();
		assertTrue(embarcacao.contains("Melhorias: Nenhuma"));
		assertTrue(embarcacao.contains("Armas especiais: Nenhuma"));
	}

	@Test
	void cartaoDaEmbarcacaoExibeTokensDeEquipamentoComTooltip() {
		JsonObject payload = comEquipamento(payloadCartasJogador(0, 2, false, false),
				JsonArray.ofStrings(List.of("DORMITORIOS_EXTRAS", "CASCO_REFORCADO")),
				JsonArray.ofStrings(List.of("CARTA-ARMA_ESPECIAL-01", "TIROS_DE_CORRENTE")));
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payload));

		JComponent dormitorios = acharPorNome(painel, JComponent.class,
				"tokenMelhoria:DORMITORIOS_EXTRAS");
		JComponent casco = acharPorNome(painel, JComponent.class, "tokenMelhoria:CASCO_REFORCADO");
		JComponent ganchos = acharPorNome(painel, JComponent.class, "tokenArmaEspecial:GANCHOS");
		JComponent corrente = acharPorNome(painel, JComponent.class,
				"tokenArmaEspecial:TIROS_DE_CORRENTE");
		assertNotNull(dormitorios, "melhoria instalada aparece como token com imagem");
		assertNotNull(casco, "melhoria instalada aparece como token com imagem");
		assertNotNull(ganchos, "arma especial a bordo aparece como token com imagem");
		assertNotNull(corrente, "arma especial a bordo aparece como token com imagem");
		assertTrue(dormitorios.getToolTipText().contains("Dormitórios extras"));
		assertTrue(dormitorios.getToolTipText().contains("tripulação"));
		assertTrue(casco.getToolTipText().contains("Casco reforçado"));
		assertTrue(casco.getToolTipText().contains("absorver"));
		assertTrue(ganchos.getToolTipText().contains("Ganchos"));
		assertTrue(ganchos.getToolTipText().contains("abordar"));
		assertTrue(corrente.getToolTipText().contains("Tiros de corrente"));
		assertTrue(corrente.getToolTipText().contains("mastros"));
	}

	@Test
	void cartaoDaEmbarcacaoSemEquipamentoOcultaTokensDeEquipamento() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, false, false)));

		JComponent melhorias = acharPorNome(painel, JComponent.class, "tokensMelhorias");
		JComponent armas = acharPorNome(painel, JComponent.class, "tokensArmasEspeciais");
		assertNotNull(melhorias);
		assertNotNull(armas);
		assertFalse(melhorias.isVisible(), "sem melhorias a faixa de tokens fica oculta");
		assertFalse(armas.isVisible(), "sem armas a faixa de tokens fica oculta");
	}

	private static JsonObject comEquipamento(JsonObject payload, JsonArray modificacoes, JsonArray armasEspeciais) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject recursos = privada.getObject("recursos").orElseThrow();
		JsonObject.Builder recursosNovos = JsonObject.builder();
		for (String chave : recursos.keys()) {
			recursosNovos.put(chave, recursos.get(chave));
		}
		recursosNovos.put("modificacoes", modificacoes);
		recursosNovos.put("armasEspeciais", armasEspeciais);
		JsonObject.Builder privadaNova = JsonObject.builder();
		for (String chave : privada.keys()) {
			if (!"recursos".equals(chave)) {
				privadaNova.put(chave, privada.get(chave));
			}
		}
		privadaNova.put("recursos", recursosNovos.build());
		JsonObject.Builder total = JsonObject.builder();
		for (String chave : payload.keys()) {
			if (!"visaoPrivada".equals(chave)) {
				total.put(chave, payload.get(chave));
			}
		}
		total.put("visaoPrivada", privadaNova.build());
		return total.build();
	}

	@Test
	void cliqueNaImagemDoCapitaoAcionaAberturaDoMenuDeAcoes() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		int[] aberturas = { 0 };
		painel.definirAbrirMenuAcoes(() -> aberturas[0]++);
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, false, false)));

		JComponent avatar = acharPorNome(painel, JComponent.class, "avatarCapitao");
		assertNotNull(avatar, "imagem do capitão deve estar presente no card");
		clicar(avatar);

		assertEquals(1, aberturas[0], "clique na imagem do capitão pede a abertura do menu flutuante");
	}

	@Test
	void cliqueNoNomeOuIconeDaZonaAcionaAberturaDoMenuDaZona() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		List<String> zonasAbertas = new CopyOnWriteArrayList<>();
		painel.definirAbrirMenuZona(zonasAbertas::add);
		painel.atualizar(ModelosTeste.visao(payloadZona(JsonObject.builder().put("revelada", false).build(),
				JsonObject.builder().put("revelada", false).build(), false)));

		JComponent icone = acharPorNome(painel, JComponent.class, "iconeZona");
		JLabel nome = acharPorNome(painel, JLabel.class, "nomeZona");
		assertNotNull(icone, "ícone da zona atual deve estar presente no card");
		assertNotNull(nome, "nome da zona atual deve estar presente no card");

		clicar(icone);
		clicar(nome);

		assertEquals(List.of("Z02", "Z02"), zonasAbertas);
		assertEquals("Z02", painel.zonaIdAtual());
	}

	@Test
	void abasABordoExibemCartasEmCartoesPequenos() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.atualizar(ModelosTeste.visao(payloadCartasJogador(0, 2, true, true)));

		var abas = painel.cartasJogador().abasABordo();
		assertEquals(1, contarPorNome(abas.getComponentAt(2), "cartaPequena"),
				"cartas de glória aparecem como cartas pequenas");
		assertEquals(1, contarPorNome(abas.getComponentAt(3), "cartaPequena"),
				"missão aparece como carta pequena");
		assertEquals(1, contarPorNome(abas.getComponentAt(4), "cartaPequena"),
				"rumor aparece como carta pequena");
	}

	@Test
	void menuDeDecisaoEnviaResolucaoComIdEOpcao() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);

		painel.acionarResolverDecisaoMenu("COMBATE_DECLARACAO_1", "ATIRAR");

		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_RESOLVER_DECISAO.equals(c.getString("acao").orElse("")));
		assertEquals("COMBATE_DECLARACAO_1", comando.getString("decisaoId").orElse(""));
		assertEquals("ATIRAR", comando.getString("opcao").orElse(""));
	}

	@Test
	void decisaoPendenteSelecionaAbaDecisaoNaAbaJogador() {
		AcoesPanel painel = new AcoesPanel(comando -> { });
		painel.abasPrincipais().setSelectedIndex(1);
		painel.abas().setSelectedIndex(0);
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.put("aguardandoJogador", "J1")
						.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.put("decisaoPendente", JsonObject.builder()
						.put("id", "COMBATE_DECLARACAO_1")
						.put("descricao", "Combate naval (rodada 1): J1 declara sua ação")
						.putStrings("opcoes", List.of("ATIRAR"))
						.build())
				.build();

		painel.atualizar(ModelosTeste.visao(payload));

		assertEquals(0, painel.abasPrincipais().getSelectedIndex(),
				"decisão pendente traz o jogador para a aba Jogador");
		assertEquals(2, painel.abas().getSelectedIndex(),
				"decisão pendente abre a aba Decisão");
		assertFalse(painel.abas().getParent().isVisible(),
				"abas antigas de ação permanecem ocultas, pois foram substituídas");
	}
	private static JsonObject comCampoBooleano(JsonObject original, String chave, boolean valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	private static JsonObject comCampoTexto(JsonObject original, String chave, String valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	private static JsonObject comCampoNumero(JsonObject original, String chave, int valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, BigDecimal.valueOf(valor)).build();
	}

	private static JsonObject comCampoObjeto(JsonObject original, String chave, JsonObject valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	/**
	 * Injeta de forma sintética {@code visaoPrivada.recursos.podeDeclararVitoria}
	 * no payload autorizado real, enquanto o contrato do core está em validação.
	 */
	private static JsonObject payloadComFlagVitoria(Partida partida, String jogador, boolean flag) {
		JsonObject documento = AdaptadorProtocoloJson.paraHost(partida.visaoPara(jogador));
		JsonObject privada = documento.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		JsonObject novaPrivada = comCampoObjeto(privada, "recursos",
				comCampoBooleano(recursos, "podeDeclararVitoria", flag));
		return comCampoObjeto(documento, "visaoPrivada", novaPrivada);
	}

	private static JsonObject comPublica(JsonObject documento,
			java.util.function.UnaryOperator<JsonObject> mudanca) {
		JsonObject publica = documento.getObject("visaoPublica").orElse(JsonObject.empty());
		return comCampoObjeto(documento, "visaoPublica", mudanca.apply(publica));
	}

	@Test
	void declararVitoriaLegadoUsaFlagPrivadaDoDominio() {
		Partida partida = partidaRevelada();
		AcoesPanel painel = new AcoesPanel(comando -> { });

		painel.atualizar(ModelosTeste.visao(payloadComFlagVitoria(partida, "J1", true)));
		assertTrue(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"botão legado habilita quando recursos.podeDeclararVitoria é true");

		painel.atualizar(ModelosTeste.visao(payloadComFlagVitoria(partida, "J1", false)));
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"botão legado desabilita quando a flag privada é false");

		painel.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"payload antigo sem a flag equivale a não elegível");
	}

	@Test
	void declararVitoriaLegadoNaoExigeAcoesRestantesEDesabilitaForaDaVezOuEncerrada() {
		Partida partida = partidaRevelada();
		AcoesPanel painel = new AcoesPanel(comando -> { });
		JsonObject comFlag = payloadComFlagVitoria(partida, "J1", true);

		painel.atualizar(ModelosTeste.visao(comPublica(comFlag,
				publica -> comCampoNumero(publica, "acoesRestantes", 0))));
		assertTrue(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"declaração é ação livre: não exige acoesRestantes > 0");

		JsonObject semFlag = payloadComFlagVitoria(partida, "J1", false);
		painel.atualizar(ModelosTeste.visao(comPublica(semFlag,
				publica -> comCampoTexto(publica, "jogadorAtivo", "J2"))));
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled(), "fora da vez");

		painel.atualizar(ModelosTeste.visao(comPublica(semFlag,
				publica -> comCampoTexto(publica, "aguardandoJogador", "J2"))));
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"com decisão pendente");

		painel.atualizar(ModelosTeste.visao(comPublica(comFlag,
				publica -> comCampoTexto(publica, "estado", "ENCERRADA"))));
		assertFalse(achar(painel, JButton.class, "Declarar vitória").isEnabled(),
				"partida encerrada desabilita o botão mesmo que a flag chegue true");
	}

	@Test
	void acionarDeclararVitoriaMenuEEnviarPeloBotaoLegadoUsamOMesmoComando() {
		Partida partida = partidaRevelada();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel painel = new AcoesPanel(enviados::add);

		painel.acionarDeclararVitoriaMenu();
		EventoJogo peloMenu = aguardarComando(enviados,
				comando -> Partida.ACAO_DECLARAR_VITORIA.equals(comando.getString("acao").orElse("")));
		assertEquals(Partida.ACAO_DECLARAR_VITORIA, peloMenu.getString("acao").orElse(""));

		enviados.clear();
		painel.atualizar(ModelosTeste.visao(payloadComFlagVitoria(partida, "J1", true)));
		JButton botao = achar(painel, JButton.class, "Declarar vitória");
		assertNotNull(botao);
		botao.doClick();
		EventoJogo peloBotao = aguardarComando(enviados,
				comando -> Partida.ACAO_DECLARAR_VITORIA.equals(comando.getString("acao").orElse("")));
		assertEquals(peloMenu.dados(), peloBotao.dados(),
				"menu flutuante e botão legado enviam o mesmo comando DeclararVitoria");
	}

}
