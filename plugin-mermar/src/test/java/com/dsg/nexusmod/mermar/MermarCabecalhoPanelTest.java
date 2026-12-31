package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.ui.TaskNotificationType;

class MermarCabecalhoPanelTest {

	private final BarramentoRede barramento = new BarramentoRede(Runnable::run);
	private final MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(),
			ConfiguracaoRede.carregar(), barramento);
	private final MermarCabecalhoPanel painel = new MermarCabecalhoPanel(estado);

	@Test
	void semPartidaAtivaNaoExibeNada() {
		assertFalse(painel.isVisible());
	}

	@Test
	void naVezDoJogadorExibeStatusVerdeEAcoesUsadas() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");

		assertTrue(painel.isVisible());
		assertEquals("Sua vez", painel.statusLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_SUA_VEZ, painel.statusLabel().getForeground());
		assertEquals("Ações usadas: 0", painel.acoesLabel().getText());

		publicarPartida("J1", 1, "EM_ANDAMENTO");
		assertEquals("Ações usadas: 2", painel.acoesLabel().getText());
		painel.dispor();
	}

	@Test
	void emPazExibeFundoAzulComTextoAmareloESemMedalhoes() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");

		assertEquals(MermarCabecalhoPanel.COR_FUNDO_PAZ, painel.portosPainel().getBackground());
		assertEquals(1, painel.portosPainel().getComponentCount());
		JLabel paz = (JLabel) painel.portosPainel().getComponent(0);
		assertEquals("PAZ", paz.getText());
		assertEquals(MermarCabecalhoPanel.COR_TEXTO_PAZ, paz.getForeground());
		painel.dispor();
	}

	@Test
	void naVezDeOutroJogadorExibeAvisoAmareloComNomeEAcoesZeradas() {
		publicarSala();
		publicarPartida("J2", 2, "EM_ANDAMENTO");

		assertTrue(painel.isVisible());
		assertEquals("Aguarde a vez do jogador Bruno", painel.statusLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_AGUARDE, painel.statusLabel().getForeground());
		assertEquals("Ações usadas: 0", painel.acoesLabel().getText());
		painel.dispor();
	}

	@Test
	void partidaEncerradaOuDesconexaoOcultaComponente() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");
		assertTrue(painel.isVisible());

		publicarPartida("J1", 0, "ENCERRADA");
		assertFalse(painel.isVisible());

		publicarPartida("J1", 3, "EM_ANDAMENTO");
		assertTrue(painel.isVisible());
		barramento.publicarEstado(BarramentoRede.EstadoConexao.DESCONECTADO, "Sala encerrada");
		assertFalse(painel.isVisible());
		painel.dispor();
	}

	@Test
	void exibeResultadoDoUltimoTesteDePericiaComCorDeSucessoOuFracasso() {
		publicarSala();
		publicarPartidaComTeste("J1", 2, "EM_ANDAMENTO", "RASTREAR", 3, 2, true);

		assertTrue(painel.resultadoLabel().isVisible());
		assertEquals("Perícia RASTREAR: 3 dado(s), 2 sucesso(s), resultado Sucesso",
				painel.resultadoLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_SUCESSO, painel.resultadoLabel().getForeground());

		publicarPartidaComTeste("J1", 1, "EM_ANDAMENTO", "NAVEGACAO", 2, 0, false);
		assertEquals("Perícia NAVEGACAO: 2 dado(s), 0 sucesso(s), resultado Fracasso",
				painel.resultadoLabel().getText());
		assertEquals(MermarCabecalhoPanel.COR_FRACASSO, painel.resultadoLabel().getForeground());
		painel.dispor();
	}

	@Test
	void secoesFicamComDuasLinhasEConteudoExtraVaiParaOLadoDireito() {
		publicarSala();
		publicarPartida("J1", 3, "EM_ANDAMENTO");

		for (java.awt.Component secao : painel.getComponents()) {
			assertEquals(2, ((java.awt.Container) secao).getComponentCount());
		}
		assertEquals(painel.statusLabel().getParent(), painel.acoesLabel().getParent().getParent());
		assertEquals(BoxLayout.X_AXIS, ((BoxLayout) painel.acoesLabel().getParent().getLayout()).getAxis());
		assertEquals(painel.eventoLabel().getParent(), painel.rodadaLabel().getParent());
		assertEquals(BoxLayout.X_AXIS, ((BoxLayout) painel.rodadaLabel().getParent().getLayout()).getAxis());
		assertEquals(BoxLayout.X_AXIS, ((BoxLayout) painel.missoesPainel().getLayout()).getAxis());
		painel.dispor();
	}

	@Test
	void exibeEventoMissoesComZonaEImagensDosPortosSeparadasPorX() {
		publicarSala();
		Carta evento = estado.catalogo().cartas(TipoCarta.EVENTO).get(0);
		Carta missaoUm = estado.catalogo().cartas(TipoCarta.MISSAO).get(0);
		Carta missaoDois = estado.catalogo().cartas(TipoCarta.MISSAO).get(1);
		String nomeEvento = CartasCatalogo.dadoDeCarta(estado.catalogo(), evento).titulo();
		String nomeMissaoUm = CartasCatalogo.dadoDeCarta(estado.catalogo(), missaoUm).titulo();
		String nomeMissaoDois = CartasCatalogo.dadoDeCarta(estado.catalogo(), missaoDois).titulo();
		String zonaUm = estado.catalogo().mapa().portosPorId().get("P01").nome();
		String zonaDois = estado.catalogo().mapa().portosPorId().get("P02").nome();

		JsonArray missoes = JsonArray.of(
				JsonObject.builder().put("id", missaoUm.id())
						.put("detalhes", JsonObject.builder().put("local", "P01").build()).build(),
				JsonObject.builder().put("id", missaoDois.id())
						.put("detalhes", JsonObject.builder().put("local", "P02").build()).build());
		JsonArray portos = JsonArray.of(
				JsonObject.builder().put("id", "P01").put("nome", "Nassau").put("zona", "Z01")
						.put("nacao", "ESPANHA").build(),
				JsonObject.builder().put("id", "P02").put("nome", "Havana").put("zona", "Z02")
						.put("nacao", "FRANCA").build());
		JsonArray zonas = JsonArray.of(
				JsonObject.builder().put("id", "Z01").put("nome", zonaUm).build(),
				JsonObject.builder().put("id", "Z02").put("nome", zonaDois).build());
		JsonObject visaoPublica = JsonObject.builder()
				.put("estado", "INICIADA")
				.put("rodada", java.math.BigDecimal.valueOf(2))
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", java.math.BigDecimal.valueOf(3))
				.put("guerras", JsonArray.of(JsonObject.builder()
						.put("primeira", "INGLATERRA")
						.put("segunda", "FRANCA")
						.build()))
				.put("eventoAtual", JsonObject.builder().put("id", evento.id()).build())
				.put("tabuleiro", JsonObject.builder()
						.put("missoesReveladas", missoes)
						.put("portos", portos)
						.put("zonas", zonas)
						.build())
				.build();
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", visaoPublica)
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, payload));

		assertEquals(nomeEvento, painel.eventoLabel().getToolTipText());
		assertEquals("2º rodada", painel.rodadaLabel().getText());
		assertEquals(new Dimension(290, 480), painel.eventoLabel().createToolTip().getPreferredSize());
		assertEquals(3, painel.missoesPainel().getComponentCount());
		assertEquals(nomeMissaoUm + " · " + zonaUm,
				((JLabel) painel.missoesPainel().getComponent(0)).getToolTipText());
		assertEquals("|", ((JLabel) painel.missoesPainel().getComponent(1)).getText());
		assertEquals(nomeMissaoDois + " · " + zonaDois,
				((JLabel) painel.missoesPainel().getComponent(2)).getToolTipText());
		assertEquals(new Dimension(290, 480),
				((JLabel) painel.missoesPainel().getComponent(0)).createToolTip().getPreferredSize());
		assertEquals(MermarCabecalhoPanel.COR_FUNDO_GUERRA, painel.portosPainel().getBackground());
		assertEquals(3, painel.portosPainel().getComponentCount());
		assertTrue(painel.portosPainel().getComponent(0) instanceof JLabel label && label.getIcon() != null);
		assertEquals("Inglaterra", ((JLabel) painel.portosPainel().getComponent(0)).getToolTipText());
		assertEquals(36, ((JLabel) painel.portosPainel().getComponent(0)).getIcon().getIconWidth());
		assertEquals("×", ((JLabel) painel.portosPainel().getComponent(1)).getText());
		assertTrue(painel.portosPainel().getComponent(2) instanceof JLabel label && label.getIcon() != null);
		assertEquals("França", ((JLabel) painel.portosPainel().getComponent(2)).getToolTipText());
		painel.dispor();
	}

	private void publicarSala() {
		publicarSala(barramento);
	}

	private void publicarSala(BarramentoRede alvo) {
		JsonObject sala = JsonObject.builder()
				.put("id", "SALA-1")
				.put("nome", "Sala Teste")
				.put("estado", "INICIADA")
				.put("limiteMinimo", BigDecimal.valueOf(2))
				.put("limiteMaximo", BigDecimal.valueOf(5))
				.put("intervaloConfirmado", false)
				.put("anfitriao", "J1")
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("nome", "Ana").put("anfitriao", true)
								.put("pronto", true).put("conectado", true).build(),
						JsonObject.builder().put("id", "J2").put("nome", "Bruno").put("anfitriao", false)
								.put("pronto", true).put("conectado", true).build()))
				.build();
		alvo.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-1", "J1", 1, sala));
	}

	private void publicarPartida(String jogadorAtivo, int acoesRestantes, String estadoPartida) {
		publicarPartida(barramento, jogadorAtivo, acoesRestantes, estadoPartida, null);
	}

	private void publicarPartidaComTeste(String jogadorAtivo, int acoesRestantes, String estadoPartida,
			String pericia, int quantidadeDados, int sucessos, boolean sucesso) {
		JsonObject teste = JsonObject.builder()
				.put("jogador", "J1")
				.put("pericia", pericia)
				.put("quantidadeDados", java.math.BigDecimal.valueOf(quantidadeDados))
				.put("sucessos", java.math.BigDecimal.valueOf(sucessos))
				.put("sucesso", sucesso)
				.build();
		publicarPartida(barramento, jogadorAtivo, acoesRestantes, estadoPartida, JsonArray.of(teste));
	}

	private void publicarPartida(BarramentoRede alvo, String jogadorAtivo, int acoesRestantes,
			String estadoPartida, JsonArray testesPericia) {
		JsonObject.Builder publica = JsonObject.builder()
				.put("estado", estadoPartida)
				.put("jogadorAtivo", jogadorAtivo)
				.put("acoesRestantes", java.math.BigDecimal.valueOf(acoesRestantes));
		if (testesPericia != null) {
			publica.put("testesPericia", testesPericia);
		}
		JsonObject payload = JsonObject.builder()
				.put("visaoPublica", publica.build())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
		alvo.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, payload));
	}

	private static void dormir(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new AssertionError("Interrompido durante a espera", e);
		}
	}

	private static boolean aguardar(BooleanSupplier condicao, long limiteMs) {
		long prazo = System.nanoTime() + limiteMs * 1_000_000L;
		while (System.nanoTime() < prazo) {
			if (condicao.getAsBoolean()) {
				return true;
			}
			dormir(10);
		}
		return condicao.getAsBoolean();
	}

	private static final class ReconexaoFake implements MermarCabecalhoPanel.Reconexao {

		final AtomicInteger tentativas = new AtomicInteger();
		volatile IOException falha;

		@Override
		public boolean disponivel() {
			return true;
		}

		@Override
		public void reconectar() throws IOException {
			tentativas.incrementAndGet();
			IOException atual = falha;
			if (atual != null) {
				throw atual;
			}
		}
	}

	@Test
	void perdaDeConexaoNotificaTentaReconectarEApareceBotaoNoPainel() throws Exception {
		BarramentoRede alvo = new BarramentoRede(Runnable::run);
		MermarEstadoJogo estadoRede = new MermarEstadoJogo(CatalogoXml.carregar(),
				ConfiguracaoRede.carregar(), alvo);
		NotificacoesFake notificacoes = new NotificacoesFake();
		estadoRede.notificador().conectar(notificacoes);
		ReconexaoFake reconexao = new ReconexaoFake();
		MermarCabecalhoPanel painelRede = new MermarCabecalhoPanel(estadoRede, reconexao);
		publicarSala(alvo);
		publicarPartida(alvo, "J1", 3, "EM_ANDAMENTO", null);
		assertTrue(painelRede.isVisible());
		assertFalse(painelRede.alertaConexaoVisivel());

		SwingUtilities.invokeAndWait(() -> alvo.publicarEstado(BarramentoRede.EstadoConexao.DESCONECTADO,
				"Conexão perdida: EOF"));
		assertTrue(aguardar(() -> reconexao.tentativas.get() == 1, 3000),
				"perda de conexão deve disparar reconexão automática");
		assertTrue(painelRede.isVisible(), "painel deve ficar visível com o alerta de rede");
		assertTrue(painelRede.alertaConexaoVisivel());
		assertTrue(notificacoes.enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.ERROR
				&& e.mensagem().contains("Falha na conexão de rede")));

		SwingUtilities.invokeAndWait(() -> alvo.publicarEstado(BarramentoRede.EstadoConexao.CONECTADO,
				"Reconectado"));
		assertTrue(notificacoes.enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS
				&& e.mensagem().contains("Conexão de rede restabelecida")));
		assertFalse(painelRede.alertaConexaoVisivel());
		assertTrue(painelRede.isVisible());
		painelRede.dispor();
	}

	@Test
	void botaoReconectarRefazTentativaEInformaSucessoAposFalha() throws Exception {
		BarramentoRede alvo = new BarramentoRede(Runnable::run);
		MermarEstadoJogo estadoRede = new MermarEstadoJogo(CatalogoXml.carregar(),
				ConfiguracaoRede.carregar(), alvo);
		NotificacoesFake notificacoes = new NotificacoesFake();
		estadoRede.notificador().conectar(notificacoes);
		ReconexaoFake reconexao = new ReconexaoFake();
		reconexao.falha = new IOException("anfitrião fora do ar");
		MermarCabecalhoPanel painelRede = new MermarCabecalhoPanel(estadoRede, reconexao);
		publicarSala(alvo);
		publicarPartida(alvo, "J1", 3, "EM_ANDAMENTO", null);

		SwingUtilities.invokeAndWait(() -> alvo.publicarEstado(BarramentoRede.EstadoConexao.DESCONECTADO,
				"Conexão perdida"));
		assertTrue(aguardar(painelRede.reconectarButton()::isEnabled, 3000),
				"após a tentativa automática falhar o botão deve ficar habilitado");
		assertEquals("Sem conexão: anfitrião fora do ar", painelRede.conexaoLabel().getText());
		assertTrue(notificacoes.enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.ERROR
				&& e.mensagem().contains("Falha ao reconectar: anfitrião fora do ar")));

		reconexao.falha = null;
		notificacoes.enviadas.clear();
		SwingUtilities.invokeAndWait(() -> painelRede.reconectarButton().doClick());
		assertTrue(aguardar(() -> reconexao.tentativas.get() == 2, 3000),
				"botão Reconectar deve disparar nova tentativa");
		SwingUtilities.invokeAndWait(() -> alvo.publicarEstado(BarramentoRede.EstadoConexao.CONECTADO,
				"Reconectado como J1"));
		assertTrue(notificacoes.enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS
				&& e.mensagem().contains("Conexão de rede restabelecida")));
		assertFalse(painelRede.alertaConexaoVisivel());
		painelRede.dispor();
	}
}
