package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.ui.ScreenDefinition;

final class UiHostFake implements UiHost {

	final List<String> abertos = new ArrayList<>();
	final List<String> alternados = new ArrayList<>();
	final List<ScreenDefinition> telasAbertas = new CopyOnWriteArrayList<>();
	int fechamentos;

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
