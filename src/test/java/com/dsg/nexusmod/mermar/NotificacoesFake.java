package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.ui.TaskNotificationType;

final class NotificacoesFake implements NotificationService {

	record Enviada(String mensagem, TaskNotificationType tipo) {
	}

	final List<Enviada> enviadas = new ArrayList<>();

	@Override
	public void addNotification(String message, TaskNotificationType type) {
		enviadas.add(new Enviada(message, type));
	}

	Notificador notificador() {
		Notificador notificador = new Notificador();
		notificador.conectar(this);
		return notificador;
	}
}
