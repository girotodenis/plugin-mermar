package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.AdaptadorPartidaLocal;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.FalhaPortaException;
import com.dsg.nexusmod.mermar.aplicacao.porta.OuvintePartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaCicloVidaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaComandosPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaObservacaoPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaSalaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaVisaoPartida;

class PortaPartidaSegregacaoTest {

	@Test
	void adaptadorLocalExpoeTodasAsCapacidadesEPortaCompativel() {
		AdaptadorPartidaLocal porta = new AdaptadorPartidaLocal(FixtureFase07.partida(), "J1", Runnable::run);
		assertInstanceOf(PortaPartida.class, porta);
		assertInstanceOf(AutoCloseable.class, porta);
		assertInstanceOf(PortaComandosPartida.class, porta);
		assertInstanceOf(PortaVisaoPartida.class, porta);
		assertInstanceOf(PortaSalaPartida.class, porta);
		assertInstanceOf(PortaObservacaoPartida.class, porta);
		assertInstanceOf(PortaCicloVidaPartida.class, porta);
		porta.close();
	}

	@Test
	void capacidadesMenoresSaoUtilizaveisIndependentemente() {
		AdaptadorPartidaLocal implementacao = new AdaptadorPartidaLocal(FixtureFase07.partida(), "J1",
				Runnable::run);
		PortaComandosPartida comandos = implementacao;
		PortaVisaoPartida visao = implementacao;
		PortaSalaPartida sala = implementacao;
		PortaObservacaoPartida observacao = implementacao;

		assertEquals("J1", comandos.jogadorId());
		assertTrue(visao.visao().isPresent());
		assertEquals("J1", visao.visao().orElseThrow().jogadorId());
		assertTrue(sala.sala().isEmpty());

		List<ResultadoJogo> resultados = new CopyOnWriteArrayList<>();
		Assinatura assinatura = observacao.assinar(new OuvintePartida() {
			@Override
			public void aoReceberResultado(ResultadoJogo resultado) {
				resultados.add(resultado);
			}
		});
		assertTrue(assinatura.ativa());
		ResultadoJogo resultado = comandos.executar(IntencaoJogo.mover("Z01"));
		assertTrue(resultado.aplicado());
		assertEquals(List.of(resultado), resultados);
		assertEquals("J1", visao.visao().orElseThrow().jogadorId());
		assinatura.cancelar();
		implementacao.close();
	}

	@Test
	void cicloDeVidaFecharEIdempotenteEPreservaFalhas() {
		AdaptadorPartidaLocal implementacao = new AdaptadorPartidaLocal(FixtureFase07.partida(), "J1",
				Runnable::run);
		PortaCicloVidaPartida cicloVida = implementacao;
		PortaComandosPartida comandos = implementacao;
		PortaObservacaoPartida observacao = implementacao;

		assertFalse(cicloVida.fechada());
		cicloVida.fechar();
		assertTrue(cicloVida.fechada());
		cicloVida.fechar();
		cicloVida.close();
		assertTrue(cicloVida.fechada());

		Assinatura tardia = observacao.assinar(new OuvintePartida() {
		});
		assertFalse(tardia.ativa());
		FalhaPortaException falha = assertThrows(FalhaPortaException.class,
				() -> comandos.executar(IntencaoJogo.passar()));
		assertEquals(FalhaPortaException.FECHADA, falha.codigo());
	}

	@Test
	void portaPartidaContinuaAgregandoAsCapacidades() {
		PortaPartida porta = new AdaptadorPartidaLocal(FixtureFase07.partida(), "J1", Runnable::run);
		PortaComandosPartida comandos = porta;
		PortaVisaoPartida visao = porta;
		PortaSalaPartida sala = porta;
		PortaObservacaoPartida observacao = porta;
		PortaCicloVidaPartida cicloVida = porta;

		assertEquals("J1", comandos.jogadorId());
		assertTrue(visao.visao().isPresent());
		assertTrue(sala.sala().isEmpty());
		Assinatura assinatura = observacao.assinar(new OuvintePartida() {
		});
		assertTrue(assinatura.ativa());
		assertFalse(cicloVida.fechada());
		porta.fechar();
		assertTrue(cicloVida.fechada());
	}
}
