package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class ExecutorEdtSwingTest {

	@Test
	void entregaComandosNaEdtDoSwingPreservandoAPoliticaDoPlugin() throws InterruptedException {
		ExecutorEdtSwing executor = new ExecutorEdtSwing();
		CountDownLatch executado = new CountDownLatch(1);
		AtomicBoolean naEdt = new AtomicBoolean();

		executor.execute(() -> {
			naEdt.set(SwingUtilities.isEventDispatchThread());
			executado.countDown();
		});

		assertTrue(executado.await(3, TimeUnit.SECONDS), "comando deve ser executado na EDT");
		assertTrue(naEdt.get(), "adaptador de apresentação deve despachar na EDT");
		assertThrows(NullPointerException.class, () -> executor.execute(null));
	}
}
