package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class BarramentoRedeAssinaturaTest {

	@Test
	void assinaturaCancelavelRemoveOuvinteECancelarEIdempotente() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		List<TipoMensagem> recebidas = new ArrayList<>();
		BarramentoRede.Ouvinte ouvinte = envelope -> recebidas.add(envelope.tipo());
		BarramentoRede.Assinatura assinatura = barramento.assinar(ouvinte);
		assertTrue(assinatura.ativa());
		assertEquals(1, barramento.quantidadeOuvintes());

		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "P", "", 0,
				com.dsg.nexusmod.json.JsonObject.empty()));
		assertEquals(List.of(TipoMensagem.ESTADO_SALA), recebidas);

		assinatura.cancelar();
		assinatura.cancelar();
		assinatura.close();
		assertFalse(assinatura.ativa());
		assertEquals(0, barramento.quantidadeOuvintes());
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "P", "", 0,
				com.dsg.nexusmod.json.JsonObject.empty()));
		assertEquals(List.of(TipoMensagem.ESTADO_SALA), recebidas);

		BarramentoRede.Assinatura nula = barramento.assinar(null);
		assertFalse(nula.ativa());
		nula.cancelar();
		assertEquals(0, barramento.quantidadeOuvintes());
	}
}
