package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.ui.TaskNotificationType;

class NotificadorTest {

	@Test
	void encaminhaMensagensComTipoPorSeveridadeECor() throws Exception {
		NotificacoesFake notificacoes = new NotificacoesFake();
		Notificador notificador = notificacoes.notificador();

		SwingUtilities.invokeAndWait(() -> {
			notificador.erro("falha");
			notificador.aviso("cuidado");
			notificador.info("informação");
			notificador.sucesso("sucesso");
			notificador.notificar("erro por cor", EstiloComercioPorto.VERMELHO_ERRO);
			notificador.notificar("sucesso por cor", EstiloComercioPorto.VERDE_OK);
			notificador.notificar("info por cor", EstiloComercioPorto.CREME);
		});

		List<NotificacoesFake.Enviada> enviadas = notificacoes.enviadas;
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.ERROR && e.mensagem().equals("falha")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.WARN && e.mensagem().equals("cuidado")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.INFO && e.mensagem().equals("informação")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS && e.mensagem().equals("sucesso")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.ERROR && e.mensagem().equals("erro por cor")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS && e.mensagem().equals("sucesso por cor")));
		assertTrue(enviadas.stream().anyMatch(e -> e.tipo() == TaskNotificationType.INFO && e.mensagem().equals("info por cor")));
	}

	@Test
	void ignoraMensagensVaziasEAndamento() throws Exception {
		NotificacoesFake notificacoes = new NotificacoesFake();
		Notificador notificador = notificacoes.notificador();

		SwingUtilities.invokeAndWait(() -> {
			notificador.info("   ");
			notificador.erro(null);
			notificador.info("Enviando: Mover...");
			notificador.info("Rolando os dados...");
		});

		assertTrue(notificacoes.enviadas.isEmpty());
	}

	@Test
	void semHostConectadoNaoFalha() {
		Notificador notificador = new Notificador();
		notificador.erro("sem host");
		notificador.notificar("sem host", EstiloComercioPorto.VERMELHO_ERRO);
	}
}
