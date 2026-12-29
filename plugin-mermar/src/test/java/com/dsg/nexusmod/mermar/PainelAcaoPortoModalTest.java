package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PainelAcaoPortoModalTest {

	@SuppressWarnings("unchecked")
	private static <T extends Component> T achar(Container raiz, Class<T> tipo, String texto) {
		for (Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				if (componente instanceof JButton botao && texto.equals(botao.getText())) {
					return (T) botao;
				}
			}
			if (componente instanceof Container container) {
				T encontrado = achar(container, tipo, texto);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JsonObject payloadPorto(String jogadorAtivo) {
		return JsonObject.builder()
				.put("visaoPublica", JsonObject.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", jogadorAtivo)
						.put("acoesRestantes", BigDecimal.valueOf(3))
						.put("posicoes", JsonObject.builder()
								.put("J1", JsonObject.builder()
										.put("zona", "Z01").put("porto", "P01").put("local", "PORTO").build())
								.build())
						.put("missoes", JsonArray.of(JsonObject.builder()
								.put("id", "MIS-1").put("status", "ATIVA").put("texto", "Levar carga").build()))
						.build())
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", JsonObject.builder()
								.put("ouro", BigDecimal.valueOf(20))
								.build())
						.put("porto", JsonObject.builder()
								.put("porto", "P01")
								.put("compraEmAndamento", false)
								.put("vendasBloqueadas", false)
								.put("atividadesUtilizadas", JsonArray.empty())
								.build())
						.build())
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

	@Test
	void modalMantemSomenteAsAbasDasOutrasAtividadesESelecaoInicialSegueAtividade() {
		PainelAcaoPortoModal estaleiro = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_ESTALEIRO);
		assertEquals(3, estaleiro.abas().getTabCount());
		assertEquals("Estaleiro", estaleiro.abas().getTitleAt(0));
		assertEquals("Tripulação/Missão/Rumor", estaleiro.abas().getTitleAt(1));
		assertEquals("Especialista/Ouro", estaleiro.abas().getTitleAt(2));
		assertEquals(PainelAcaoPortoModal.ABA_ESTALEIRO, estaleiro.abas().getSelectedIndex());

		PainelAcaoPortoModal rumor = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_RUMOR);
		assertEquals(PainelAcaoPortoModal.ABA_TRIPULACAO, rumor.abas().getSelectedIndex());

		PainelAcaoPortoModal enterro = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		assertEquals(PainelAcaoPortoModal.ABA_ESPECIALISTA, enterro.abas().getSelectedIndex());
	}

	@Test
	void abrirModalNaoEnviaComandoENaoConfirmaOperacao() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RUMOR);
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));

		assertTrue(enviados.isEmpty(), "abrir a modal não pode enviar comando");
		assertFalse(painel.operacaoConfirmada());
		assertTrue(painel.textoStatus().contains("P01"));
		assertTrue(painel.textoStatus().contains("ações restantes"));
		assertTrue(painel.textoFeedback().toLowerCase().contains("cancela"));
	}

	@Test
	void recrutarEnviaComandoDeAtividadeDoPorto() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RECRUTAR);
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));

		JButton recrutar = achar(painel, JButton.class, "Recrutar");
		assertNotNull(recrutar);
		assertTrue(recrutar.isEnabled());
		recrutar.doClick();

		EventoJogo comando = aguardarComando(enviados,
				enviado -> AcaoPorto.ATIVIDADE_RECRUTAR.equals(enviado.getString("atividade").orElse("")));
		assertEquals(Partida.ACAO_PORTO, comando.getString("acao").orElse(""));
	}

	@Test
	void foraDaVezControlesFicamDesabilitados() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RECRUTAR);
		painel.atualizar(ModelosTeste.visao(payloadPorto("J2")));

		JButton recrutar = achar(painel, JButton.class, "Recrutar");
		JButton estaleiro = achar(painel, JButton.class, "Executar estaleiro");
		assertNotNull(recrutar);
		assertNotNull(estaleiro);
		assertFalse(recrutar.isEnabled());
		assertFalse(estaleiro.isEnabled());
		recrutar.doClick();
		estaleiro.doClick();
		assertTrue(enviados.isEmpty());
	}

	@Test
	void resultadoAplicadoAtualizaFeedbackEMarcaOperacaoConfirmada() {
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_RUMOR);
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));
		JsonObject payload = JsonObject.builder()
				.put("aplicado", true)
				.put("duplicado", false)
				.put("resultado", JsonObject.builder().put("detalhe", "Rumor obtido").build())
				.build();
		painel.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1, payload)));

		assertTrue(painel.operacaoConfirmada());
		assertEquals("Rumor obtido", painel.textoFeedback());
		assertFalse(painel.textoStatus().isBlank());
	}

	@Test
	void somenteErrosSaoEncaminhadosAoNexusMod() throws Exception {
		NotificacoesFake notificacoes = new NotificacoesFake();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_RUMOR);
		painel.definirNotificador(notificacoes.notificador());
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));

		SwingUtilities.invokeAndWait(() -> {
			painel.aoReceberResultado(ModelosTeste.resultado(new Envelope(TipoMensagem.RESULTADO_COMANDO, "P1", "J1", 1,
					JsonObject.builder()
							.put("aplicado", true)
							.put("duplicado", false)
							.put("resultado", JsonObject.builder().put("detalhe", "Rumor obtido").build())
							.build())));
			painel.aoReceberErro(ModelosTeste.erro(new Envelope(TipoMensagem.ERRO, "P1", "J1", 2,
					JsonObject.builder()
							.put("codigo", "PORTO_INVALIDO")
							.put("mensagem", "sem porto")
							.build())));
		});

		assertEquals("PORTO_INVALIDO: sem porto", painel.textoFeedback());
		assertEquals(1, notificacoes.enviadas.size(), "sucesso aplicado não deve poluir as notificações");
		assertEquals(TaskNotificationType.ERROR, notificacoes.enviadas.get(0).tipo());
		assertEquals("PORTO_INVALIDO: sem porto", notificacoes.enviadas.get(0).mensagem());
	}

	private static JsonObject comRumorDePorto(JsonObject payload) {
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		JsonObject.Builder recursosBuilder = JsonObject.builder();
		for (String chave : recursos.keys()) {
			recursosBuilder.put(chave, recursos.get(chave));
		}
		recursosBuilder.put("rumor", JsonObject.builder()
				.put("id", "RUMOR-01")
				.put("nome", "Rumor")
				.put("local", "P01")
				.put("acao", "PORTO")
				.put("pericia", "INFLUENCIA")
				.put("dadosProvisorios", true)
				.put("placeholder", false)
				.put("manterVisivel", false)
				.build());
		JsonObject.Builder privadaBuilder = JsonObject.builder();
		for (String chave : privada.keys()) {
			privadaBuilder.put(chave, privada.get(chave));
		}
		privadaBuilder.put("recursos", recursosBuilder.build());
		JsonObject.Builder payloadBuilder = JsonObject.builder();
		for (String chave : payload.keys()) {
			payloadBuilder.put(chave, payload.get(chave));
		}
		payloadBuilder.put("visaoPrivada", privadaBuilder.build());
		return payloadBuilder.build();
	}

	@Test
	void investigarRumorPortoRedirecionaParaFluxoDedicadoQuandoHaCallback() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RUMOR);
		List<Boolean> redirecionados = new CopyOnWriteArrayList<>();
		painel.definirAoInvestigarRumor(() -> redirecionados.add(true));
		painel.atualizar(ModelosTeste.visao(comRumorDePorto(payloadPorto("J1"))));

		JButton investigar = achar(painel, JButton.class, "Investigar rumor (porto)");
		assertNotNull(investigar);
		assertTrue(investigar.isEnabled(), "rumor de porto no porto atual habilita o botão");
		investigar.doClick();
		assertEquals(1, redirecionados.size());
		assertTrue(enviados.isEmpty(), "redirecionar não envia comando direto");

		PainelAcaoPortoModal semRumor = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RUMOR);
		semRumor.atualizar(ModelosTeste.visao(payloadPorto("J1")));
		assertFalse(achar(semRumor, JButton.class, "Investigar rumor (porto)").isEnabled(),
				"sem rumor ativo o botão legado fica desabilitado");
	}

	private static JComboBox<?> acharCombo(Container raiz, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JComboBox<?> combo && nome.equals(combo.getName())) {
				return combo;
			}
			if (componente instanceof Container container) {
				JComboBox<?> encontrado = acharCombo(container, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@Test
	void comboLegadoDeMissaoOfereceApenasReivindicar() {
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), comando -> {
		}, AcaoPorto.ATIVIDADE_MISSAO);
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));
		JComboBox<?> combo = acharCombo(painel, "operacaoMissaoComboModal");
		assertNotNull(combo);
		assertEquals(1, combo.getItemCount());
		assertEquals("REIVINDICAR", combo.getItemAt(0));
	}

	@Test
	void obterRumorRedirecionaParaTelaDedicadaQuandoHaCallback() {
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		PainelAcaoPortoModal painel = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RUMOR);
		List<Boolean> redirecionados = new CopyOnWriteArrayList<>();
		painel.definirAoObterRumor(() -> redirecionados.add(true));
		painel.atualizar(ModelosTeste.visao(payloadPorto("J1")));

		JButton obter = achar(painel, JButton.class, "Obter rumor");
		assertNotNull(obter);
		assertTrue(obter.isEnabled());
		obter.doClick();
		assertEquals(1, redirecionados.size());
		assertTrue(enviados.isEmpty(), "redirecionar não envia comando direto");

		PainelAcaoPortoModal legado = new PainelAcaoPortoModal(CatalogoXml.carregar(), enviados::add,
				AcaoPorto.ATIVIDADE_RUMOR);
		legado.atualizar(ModelosTeste.visao(payloadPorto("J1")));
		JButton obterLegado = achar(legado, JButton.class, "Obter rumor");
		assertNotNull(obterLegado);
		obterLegado.doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_RUMOR.equals(c.getString("atividade").orElse("")));
		assertEquals("OBTER", comando.getString("operacao").orElse(""));
	}
}
