package com.dsg.nexusmod.mermar;

import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.dsg.nexusmod.mermar.aplicacao.rota.Agendador;
import com.dsg.nexusmod.mermar.aplicacao.rota.Agendamento;

/**
 * Adaptador de agenda/relógio da apresentação: executa o timeout da rota na
 * Event Dispatch Thread usando um {@link Timer} Swing, mantendo o temporizador
 * fora do núcleo.
 */
final class AgendadorEdtSwing implements Agendador {

	@Override
	public Agendamento agendar(long atrasoMs, Runnable tarefa) {
		AtomicBoolean cancelado = new AtomicBoolean();
		Timer[] timer = new Timer[1];
		Runnable criar = () -> {
			if (cancelado.get()) {
				return;
			}
			Timer novo = new Timer((int) Math.max(1L, Math.min(Integer.MAX_VALUE, atrasoMs)), evento -> {
				if (!cancelado.get()) {
					tarefa.run();
				}
			});
			novo.setRepeats(false);
			timer[0] = novo;
			novo.start();
		};
		SwingUtilities.invokeLater(criar);
		return () -> {
			if (cancelado.compareAndSet(false, true)) {
				Runnable parar = () -> {
					if (timer[0] != null) {
						timer[0].stop();
					}
				};
				if (SwingUtilities.isEventDispatchThread()) {
					parar.run();
				} else {
					SwingUtilities.invokeLater(parar);
				}
			}
		};
	}
}
