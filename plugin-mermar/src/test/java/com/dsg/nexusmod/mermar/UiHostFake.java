package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.TaskNotificationType;

final class UiHostFake implements UiHost {

	final List<String> abertos = new ArrayList<>();
	final List<String> alternados = new ArrayList<>();
	final List<ScreenDefinition> telasAbertas = new CopyOnWriteArrayList<>();
	final NotificacoesFake notificacoes = new NotificacoesFake();
	int fechamentos;

	@Override
	public void addNotification(String message, TaskNotificationType type) {
		notificacoes.addNotification(message, type);
	}

	@Override
	public void openSidePanel(String id) {
		abertos.add(id);
	}

	@Override
	public void toggleSidePanel(String id) {
		alternados.add(id);
	}

	@Override
	public void closeSidePanel() {
		fechamentos++;
	}

	@Override
	public void openScreen(ScreenDefinition screen) {
		telasAbertas.add(screen);
	}
}
