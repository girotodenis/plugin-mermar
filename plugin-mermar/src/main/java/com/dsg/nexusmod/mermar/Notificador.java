package com.dsg.nexusmod.mermar;

import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.ui.TaskNotificationType;

/**
 * Encaminha avisos, erros e resultados de testes de perícia (sucesso ou
 * falha) ao sistema de notificações do NexusMod, sem substituir o feedback
 * local de cada tela. Quando nenhum host está conectado (por exemplo, em
 * testes ou telas criadas fora do NexusMod), as chamadas são ignoradas.
 */
final class Notificador {

	private static final Logger LOG = LoggerFactory.getLogger(Notificador.class);

	private volatile NotificationService servico;

	void conectar(NotificationService servico) {
		this.servico = servico;
	}

	void erro(String mensagem) {
		enviar(mensagem, TaskNotificationType.ERROR);
	}

	void aviso(String mensagem) {
		enviar(mensagem, TaskNotificationType.WARN);
	}

	void sucesso(String mensagem) {
		enviar(mensagem, TaskNotificationType.SUCCESS);
	}

	void resultadoTeste(String mensagem, boolean sucesso) {
		enviar(mensagem, sucesso ? TaskNotificationType.SUCCESS : TaskNotificationType.WARN);
	}

	private void enviar(String mensagem, TaskNotificationType tipo) {
		NotificationService alvo = servico;
		if (alvo == null || mensagem == null || mensagem.isBlank()) {
			return;
		}
		String texto = mensagem.trim();
		if (ehAndamento(texto)) {
			return;
		}
		Runnable acao = () -> {
			try {
				alvo.addNotification(texto, tipo);
			} catch (RuntimeException e) {
				LOG.debug("Falha ao encaminhar notificação ao NexusMod: {}", texto, e);
			}
		};
		if (SwingUtilities.isEventDispatchThread()) {
			acao.run();
		} else {
			SwingUtilities.invokeLater(acao);
		}
	}

	private static boolean ehAndamento(String mensagem) {
		return mensagem.startsWith("Enviando:") || mensagem.startsWith("Rolando ");
	}
}
