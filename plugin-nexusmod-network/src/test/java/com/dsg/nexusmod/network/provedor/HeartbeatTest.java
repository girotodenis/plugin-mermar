package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

class HeartbeatTest {

	@Test
	void enviaPingEExpiraAposTimeoutSemAtividade() {
		AtomicLong relogio = new AtomicLong(1000);
		AtomicInteger pings = new AtomicInteger();
		AtomicInteger expiracoes = new AtomicInteger();
		Heartbeat heartbeat = new Heartbeat(1000, 5000, relogio::get);
		heartbeat.iniciar(new Heartbeat.Monitor() {
			@Override
			public void enviarPing() {
				pings.incrementAndGet();
			}

			@Override
			public void aoExpirar() {
				expiracoes.incrementAndGet();
			}
		});

		heartbeat.executarCiclo();
		assertEquals(1, pings.get());
		assertFalse(heartbeat.expirou());

		relogio.addAndGet(4000);
		heartbeat.registrarAtividade();
		relogio.addAndGet(4000);
		heartbeat.executarCiclo();
		assertEquals(2, pings.get());
		assertFalse(heartbeat.expirou());

		relogio.addAndGet(6000);
		heartbeat.executarCiclo();
		assertTrue(heartbeat.expirou());
		assertEquals(1, expiracoes.get());

		heartbeat.executarCiclo();
		assertEquals(2, pings.get());
		assertEquals(1, expiracoes.get());
		heartbeat.close();
	}

	@Test
	void agendadorExecutaCicloPeriodico() throws InterruptedException {
		ScheduledExecutorService agendador = Executors.newSingleThreadScheduledExecutor();
		AtomicInteger pings = new AtomicInteger();
		CountDownLatch latch = new CountDownLatch(1);
		Heartbeat heartbeat = new Heartbeat(20, 500, System::currentTimeMillis, agendador);
		try {
			heartbeat.iniciar(new Heartbeat.Monitor() {
				@Override
				public void enviarPing() {
					if (pings.incrementAndGet() >= 2) {
						latch.countDown();
					}
				}

				@Override
				public void aoExpirar() {
				}
			});
			assertTrue(latch.await(2, TimeUnit.SECONDS));
			assertTrue(pings.get() >= 2);
		} finally {
			heartbeat.close();
			agendador.shutdownNow();
		}
	}
}
