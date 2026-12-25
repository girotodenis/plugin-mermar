package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.AdaptadorPartidaLocal;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.DistribuidorOuvintesPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.porta.FalhaPortaException;
import com.dsg.nexusmod.mermar.aplicacao.porta.OuvintePartida;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class PortaPartidaLocalTest {

	private static final class OuvinteGravador implements OuvintePartida {
		private final List<String> eventos = new CopyOnWriteArrayList<>();
		private final List<VisaoJogador> visoes = new CopyOnWriteArrayList<>();
		private final List<ResultadoJogo> resultados = new CopyOnWriteArrayList<>();
		private final List<ErroJogo> erros = new CopyOnWriteArrayList<>();
		private final List<EstadoConexao> conexoes = new CopyOnWriteArrayList<>();

		@Override
		public void aoReceberVisao(VisaoJogador visao, SalaSnapshot sala) {
			visoes.add(visao);
			eventos.add("visao:" + visao.jogadorId());
		}

		@Override
		public void aoReceberResultado(ResultadoJogo resultado) {
			resultados.add(resultado);
			eventos.add("resultado:" + resultado.sequencia());
		}

		@Override
		public void aoReceberErro(ErroJogo erro) {
			erros.add(erro);
			eventos.add("erro:" + erro.codigo());
		}

		@Override
		public void aoMudarConexao(EstadoConexao estado, String detalhe) {
			conexoes.add(estado);
			eventos.add("conexao:" + estado);
		}
	}

	@Test
	void adaptadorLocalAplicaPeloServicoEEntregaSoVisaoDoProprioJogador() {
		Partida partida = FixtureFase07.partida();
		AdaptadorPartidaLocal porta = new AdaptadorPartidaLocal(partida, "J1", Runnable::run);
		OuvinteGravador ouvinte = new OuvinteGravador();
		Assinatura assinatura = porta.assinar(ouvinte);
		assertTrue(assinatura.ativa());
		assertEquals("J1", porta.jogadorId());
		assertFalse(porta.fechada());
		assertTrue(porta.visao().isPresent());
		assertEquals(PosicaoNavio.emPorto("Z01", "P01"), partida.posicaoNavio("J1"));
		assertEquals(1, porta.proximaSequencia());

		ResultadoJogo resultado = porta.executar(IntencaoJogo.mover("Z01"));
		assertTrue(resultado.aplicado());
		assertEquals(1, resultado.sequencia());
		assertEquals(Partida.ACAO_MOVER, resultado.acao());
		assertEquals(PosicaoNavio.noMar("Z01"), partida.posicaoNavio("J1"));
		assertEquals("J1", porta.visao().orElseThrow().visaoPrivada().jogadorId());
		assertEquals(1, ouvinte.resultados.size());
		assertEquals(1, ouvinte.visoes.size());
		assertEquals("J1", ouvinte.visoes.get(0).jogadorId());
		assertEquals(List.of("resultado:1", "visao:J1"), ouvinte.eventos,
				"resultado é entregue antes da visão autorizada");
		assertThrows(IllegalArgumentException.class,
				() -> porta.visao().orElseThrow().paraJogador("J2"));
		assertTrue(porta.visao().orElseThrow().paraDocumento().toString().contains("Z01"));

		porta.publicarConexao(EstadoConexao.CONECTANDO, "local");
		assertEquals(List.of(EstadoConexao.CONECTANDO), ouvinte.conexoes);
	}

	@Test
	void erroDeRegraViraEventoDeErroSemAlterarUltimaVisaoECancelamentoInterrompeEntrega() {
		Partida partida = FixtureFase07.partida();
		AdaptadorPartidaLocal porta = new AdaptadorPartidaLocal(partida, "J1", Runnable::run);
		OuvinteGravador primeiro = new OuvinteGravador();
		OuvinteGravador segundo = new OuvinteGravador();
		Assinatura assinaturaPrimeiro = porta.assinar(primeiro);
		porta.assinar(segundo);
		porta.executar(IntencaoJogo.mover("Z01"));
		assertEquals(1, primeiro.resultados.size());
		assertEquals(1, segundo.resultados.size());
		int eventosPrimeiro = primeiro.eventos.size();
		VisaoJogador visaoAntes = porta.visao().orElseThrow();

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> porta.executar(IntencaoJogo.mover("Z01")));
		assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, erro.codigo());
		assertEquals(1, primeiro.erros.size());
		assertEquals("MOVIMENTO_INVALIDO", primeiro.erros.get(0).codigo());
		assertEquals(1, segundo.erros.size());
		assertEquals(visaoAntes.paraDocumento(), porta.visao().orElseThrow().paraDocumento());
		assertTrue(primeiro.eventos.size() > eventosPrimeiro);

		assinaturaPrimeiro.cancelar();
		assinaturaPrimeiro.cancelar();
		assertFalse(assinaturaPrimeiro.ativa());
		int eventosPrimeiroAposCancelar = primeiro.eventos.size();
		int eventosSegundo = segundo.eventos.size();
		porta.executar(IntencaoJogo.passar());
		assertEquals(eventosPrimeiroAposCancelar, primeiro.eventos.size());
		assertTrue(segundo.eventos.size() > eventosSegundo);

		porta.close();
		assertTrue(porta.fechada());
		Assinatura tardia = porta.assinar(new OuvinteGravador());
		assertFalse(tardia.ativa());
		FalhaPortaException falha = assertThrows(FalhaPortaException.class,
				() -> porta.executar(IntencaoJogo.passar()));
		assertEquals(FalhaPortaException.FECHADA, falha.codigo());
		porta.fechar();
	}

	@Test
	void distribuidorPreservaOrdemPorAssinanteECancelaPendencias() {
		List<Runnable> pendentes = new ArrayList<>();
		DistribuidorOuvintesPartida distribuidor = new DistribuidorOuvintesPartida(pendentes::add);
		List<String> recebidos = new ArrayList<>();
		List<String> cancelado = new ArrayList<>();
		distribuidor.assinar(new OuvintePartida() {
			@Override
			public void aoReceberResultado(ResultadoJogo resultado) {
				recebidos.add("resultado-" + resultado.sequencia());
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				recebidos.add("erro-" + erro.codigo());
			}
		});
		Assinatura assinaturaCancelavel = distribuidor.assinar(new OuvintePartida() {
			@Override
			public void aoReceberResultado(ResultadoJogo resultado) {
				cancelado.add("resultado-" + resultado.sequencia());
			}
		});
		assertEquals(2, distribuidor.quantidadeOuvintes());
		distribuidor.publicarResultado(new ResultadoJogo(true, false, 1, ObjetoJson.empty()));
		distribuidor.publicarErro(new ErroJogo("E-1", "falha"));
		assertTrue(recebidos.isEmpty(), "entrega respeita o executor injetado");
		assinaturaCancelavel.cancelar();
		assertEquals(1, distribuidor.quantidadeOuvintes());
		while (!pendentes.isEmpty()) {
			List<Runnable> rodada = new ArrayList<>(pendentes);
			pendenciasLimpar(pendentes);
			for (Runnable tarefa : rodada) {
				tarefa.run();
			}
		}
		assertEquals(List.of("resultado-1", "erro-E-1"), recebidos);
		assertTrue(cancelado.isEmpty(), "cancelamento descarta entregas pendentes");
		distribuidor.fechar();
		distribuidor.publicarErro(new ErroJogo("E-2", "ignorado"));
		assertTrue(pendentes.isEmpty());
		assertTrue(distribuidor.fechado());
		assertEquals(0, distribuidor.quantidadeOuvintes());
		Assinatura aposFechar = distribuidor.assinar(new OuvintePartida() {
		});
		assertFalse(aposFechar.ativa());
	}

	private static void pendenciasLimpar(List<Runnable> pendentes) {
		pendentes.clear();
	}
}
