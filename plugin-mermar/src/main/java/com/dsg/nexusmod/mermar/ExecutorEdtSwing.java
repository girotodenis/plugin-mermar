package com.dsg.nexusmod.mermar;

import java.util.Objects;
import java.util.concurrent.Executor;

import javax.swing.SwingUtilities;

/**
 * Adaptador de execução da apresentação: entrega as notificações do
 * barramento de rede na Event Dispatch Thread do Swing, preservando a política
 * de UI do plugin sem acoplar a biblioteca de rede ao Swing.
 */
final class ExecutorEdtSwing implements Executor {

	@Override
	public void execute(Runnable comando) {
		Objects.requireNonNull(comando, "comando é obrigatório");
		SwingUtilities.invokeLater(comando);
	}
}
