package com.dsg.nexusmod.mermar.dominio.testes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.RegraJogoException;

class ModoTesteTest {

	@Test
	void comecaInativoEAlternaEstado() {
		ModoTeste modoTeste = new ModoTeste();
		assertFalse(modoTeste.ativo());
		modoTeste.definir(true);
		assertTrue(modoTeste.ativo());
		modoTeste.definir(false);
		assertFalse(modoTeste.ativo());
	}

	@Test
	void exigirAtivoLancaARejeicaoProduzidaSomenteQuandoInativo() {
		ModoTeste modoTeste = new ModoTeste();
		AtomicInteger invocacoes = new AtomicInteger();
		RegraJogoException negado = assertThrows(RegraJogoException.class,
				() -> modoTeste.exigirAtivo(() -> {
					invocacoes.incrementAndGet();
					return new RegraJogoException(RegraJogoException.COMANDO_INVALIDO, "negado");
				}));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, negado.codigo());
		assertEquals("negado", negado.getMessage());
		assertEquals(1, invocacoes.get());

		modoTeste.definir(true);
		assertDoesNotThrow(() -> modoTeste.exigirAtivo(() -> {
			invocacoes.incrementAndGet();
			return new RegraJogoException(RegraJogoException.COMANDO_INVALIDO, "não deveria");
		}));
		assertEquals(1, invocacoes.get(), "erro não deve ser produzido quando permitido");
	}

	@Test
	void acoesCanonicasPreservamValoresHistoricos() {
		assertEquals("ESCOLHER_EVENTO", AcoesModoTeste.ESCOLHER_EVENTO);
		assertEquals("ADICIONAR_CARTA_TESTE", AcoesModoTeste.ADICIONAR_CARTA_TESTE);
		assertEquals("ADICIONAR_RECURSO_TESTE", AcoesModoTeste.ADICIONAR_RECURSO_TESTE);
	}
}
