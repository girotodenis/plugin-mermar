package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.ui.TaskNotificationType;

class NotificadorTest {

	@Test
	void encaminhaErroEResultadoDeTesteComTiposCorrespondentes() throws Exception {
		NotificacoesFake notificacoes = new NotificacoesFake();
		Notificador notificador = notificacoes.notificador();

		SwingUtilities.invokeAndWait(() -> {
			notificador.erro("falha");
			notificador.sucesso("reconectado");
			notificador.resultadoTeste("Teste de Influência: sucesso", true);
			notificador.resultadoTeste("Teste de Influência: falhou", false);
		});

		List<NotificacoesFake.Enviada> enviadas = notificacoes.enviadas;
		assertTrue(enviadas.stream()
				.anyMatch(e -> e.tipo() == TaskNotificationType.ERROR && e.mensagem().equals("falha")));
		assertTrue(enviadas.stream()
				.anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS
						&& e.mensagem().equals("reconectado")));
		assertTrue(enviadas.stream()
				.anyMatch(e -> e.tipo() == TaskNotificationType.SUCCESS
						&& e.mensagem().equals("Teste de Influência: sucesso")));
		assertTrue(enviadas.stream()
				.anyMatch(e -> e.tipo() == TaskNotificationType.WARN
						&& e.mensagem().equals("Teste de Influência: falhou")));
	}

	@Test
	void ignoraMensagensVaziasEAndamento() throws Exception {
		NotificacoesFake notificacoes = new NotificacoesFake();
		Notificador notificador = notificacoes.notificador();

		SwingUtilities.invokeAndWait(() -> {
			notificador.erro("   ");
			notificador.erro(null);
			notificador.erro("Enviando: Mover...");
			notificador.erro("Rolando os dados...");
		});

		assertTrue(notificacoes.enviadas.isEmpty());
	}

	@Test
	void semHostConectadoNaoFalha() {
		Notificador notificador = new Notificador();
		notificador.erro("sem host");
		notificador.resultadoTeste("sem host", true);
	}
}
