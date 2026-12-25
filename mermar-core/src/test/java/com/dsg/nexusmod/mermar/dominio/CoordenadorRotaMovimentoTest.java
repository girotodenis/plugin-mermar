package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.rota.Agendador;
import com.dsg.nexusmod.mermar.aplicacao.rota.Agendamento;
import com.dsg.nexusmod.mermar.aplicacao.rota.CoordenadorRotaMovimento;
import com.dsg.nexusmod.mermar.aplicacao.rota.EstadoRota;
import com.dsg.nexusmod.mermar.aplicacao.rota.EventoRota;
import com.dsg.nexusmod.mermar.aplicacao.rota.ResultadoRota;

class CoordenadorRotaMovimentoTest {

	private static final class AgendadorFalso implements Agendador {

		private static final class Tarefa implements Agendamento {
			private final long atrasoMs;
			private final Runnable tarefa;
			private final AtomicBoolean cancelada = new AtomicBoolean();

			private Tarefa(long atrasoMs, Runnable tarefa) {
				this.atrasoMs = atrasoMs;
				this.tarefa = tarefa;
			}

			@Override
			public void cancelar() {
				cancelada.set(true);
			}

			boolean cancelada() {
				return cancelada.get();
			}

			void dispararMesmoCancelada() {
				tarefa.run();
			}
		}

		private final List<Tarefa> tarefas = new ArrayList<>();

		@Override
		public synchronized Agendamento agendar(long atrasoMs, Runnable tarefa) {
			Tarefa nova = new Tarefa(atrasoMs, tarefa);
			tarefas.add(nova);
			return nova;
		}

		synchronized Tarefa ultima() {
			return tarefas.get(tarefas.size() - 1);
		}

		synchronized int total() {
			return tarefas.size();
		}
	}

	private static ResultadoRota resultado(long sequencia, String zona) {
		return new ResultadoRota(sequencia, true, false, Partida.ACAO_MOVER, zona, Optional.of(true), false);
	}

	private static EstadoRota estado(String zona, int acoes) {
		return new EstadoRota(zona, false, false, "", "", "J1", acoes);
	}

	private static <T extends EventoRota> List<T> eventos(List<EventoRota> eventos, Class<T> tipo) {
		return eventos.stream().filter(tipo::isInstance).map(tipo::cast).toList();
	}

	@Test
	void enviaUmTrechoPorVezEConcluiComEstadoEResultadoEmQualquerOrdemEAposAnimacao() {
		AgendadorFalso agendador = new AgendadorFalso();
		List<EventoRota> assincronos = new ArrayList<>();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500,
				assincronos::addAll);

		List<EventoRota> inicio = coordenador.iniciar("J1", List.of("Z02", "Z04"));
		assertEquals(1, inicio.size());
		EventoRota.EnviarTrecho primeiro = assertInstanceOf(EventoRota.EnviarTrecho.class, inicio.get(0));
		assertEquals(0, primeiro.indice());
		assertEquals("Z02", primeiro.zona());
		assertEquals("MOVER", primeiro.intencao().acao());
		assertEquals("Z02", primeiro.intencao().documento().getString("zona").orElse(""));
		assertEquals("", primeiro.intencao().documento().getString("porto").orElseThrow());
		assertEquals(1, coordenador.idRota());
		assertTrue(coordenador.ativa());

		// O resultado chega antes do número de sequência e antes do estado.
		assertTrue(coordenador.aoReceberResultado(resultado(1, "Z02")).isEmpty());
		assertTrue(coordenador.registrarSequencia(1).isEmpty());
		coordenador.aguardarAnimacao();
		assertTrue(coordenador.aoReceberEstado(estado("Z02", 2)).isEmpty(),
				"não avança enquanto a animação do trecho não termina");
		assertEquals("Z02", coordenador.zonaAtualEsperada());

		List<EventoRota> aposAnimacao = coordenador.aoTerminarAnimacao();
		assertEquals(2, aposAnimacao.size());
		EventoRota.TrechoConfirmado confirmado = assertInstanceOf(EventoRota.TrechoConfirmado.class,
				aposAnimacao.get(0));
		assertEquals(0, confirmado.indice());
		assertEquals("Z02", confirmado.zona());
		EventoRota.EnviarTrecho segundo = assertInstanceOf(EventoRota.EnviarTrecho.class,
				aposAnimacao.get(1));
		assertEquals(1, segundo.indice());
		assertEquals("Z04", segundo.zona());
		assertEquals(1, coordenador.indiceAtual());
		assertEquals(0, coordenador.sequenciaAtual());
		assertFalse(agendador.ultima().cancelada());
		assertTrue(agendador.tarefas.get(0).cancelada(), "timeout do trecho anterior é cancelado");

		// Agora o estado chega antes do resultado.
		assertTrue(coordenador.aoReceberEstado(estado("Z04", 1)).isEmpty());
		assertTrue(coordenador.registrarSequencia(2).isEmpty());
		List<EventoRota> fim = coordenador.aoReceberResultado(resultado(2, "Z04"));
		assertEquals(2, fim.size());
		assertInstanceOf(EventoRota.TrechoConfirmado.class, fim.get(0));
		EventoRota.RotaConcluida concluida = assertInstanceOf(EventoRota.RotaConcluida.class,
				fim.get(1));
		assertEquals(List.of("Z02", "Z04"), concluida.zonas());
		assertFalse(coordenador.ativa());
		assertTrue(agendador.ultima().cancelada());
		assertTrue(assincronos.isEmpty());
	}

	@Test
	void ignoraResultadoDeOutraSequenciaOuDeOutraAcaoSemAvancar() {
		AgendadorFalso agendador = new AgendadorFalso();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500);
		coordenador.iniciar("J1", List.of("Z02", "Z04"));
		assertTrue(coordenador.aoReceberEstado(estado("Z02", 2)).isEmpty());
		assertTrue(coordenador.aoReceberResultado(new ResultadoRota(7, true, false, "PASSAR",
				"Z02", Optional.of(true), false)).isEmpty());
		assertTrue(coordenador.aoReceberResultado(resultado(99, "Z02")).isEmpty());
		assertTrue(coordenador.registrarSequencia(7).isEmpty());
		assertTrue(coordenador.aoReceberResultado(resultado(8, "Z02")).isEmpty(),
				"sequência antiga não corresponde à sequência atual");
		assertTrue(coordenador.aoReceberResultado(resultado(7, "Z04")).isEmpty(),
				"destino diferente do trecho atual é ignorado");
		assertEquals(0, coordenador.indiceAtual());
		assertTrue(coordenador.ativa());

		List<EventoRota> avancou = coordenador.aoReceberResultado(resultado(7, "Z02"));
		assertEquals(2, avancou.size());
		assertInstanceOf(EventoRota.TrechoConfirmado.class, avancou.get(0));
		assertInstanceOf(EventoRota.EnviarTrecho.class, avancou.get(1));
		assertEquals(1, coordenador.indiceAtual());
	}

	@Test
	void interrompeComAvisoQuandoEventoDeJogoAconteceNoTrechoIntermediario() {
		List<EstadoRota> eventosDeJogo = List.of(
				new EstadoRota("Z02", true, false, "", "", "J1", 1),
				new EstadoRota("Z02", false, false, "J1", "", "J1", 1),
				new EstadoRota("Z02", false, false, "", "J2", "J1", 1),
				new EstadoRota("Z02", false, false, "", "", "J2", 1),
				new EstadoRota("Z02", false, false, "", "", "J1", 0),
				new EstadoRota("Z02", false, true, "", "", "J1", 1));
		for (EstadoRota estado : eventosDeJogo) {
			assertInterrupcaoPorEstado(estado, false);
		}
		assertInterrupcaoPorEstado(estado("Z02", 1), true);
	}

	private static void assertInterrupcaoPorEstado(EstadoRota estado, boolean interrompidoNoResultado) {
		AgendadorFalso agendador = new AgendadorFalso();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500);
		coordenador.iniciar("J1", List.of("Z02", "Z04"));
		assertTrue(coordenador.aoReceberEstado(estado).isEmpty());
		coordenador.registrarSequencia(1);
		ResultadoRota resultado = new ResultadoRota(1, true, false, Partida.ACAO_MOVER, "Z02",
				Optional.of(true), interrompidoNoResultado);
		List<EventoRota> eventos = coordenador.aoReceberResultado(resultado);
		assertEquals(2, eventos.size());
		assertInstanceOf(EventoRota.TrechoConfirmado.class, eventos.get(0));
		EventoRota.RotaInterrompida interrupcao = assertInstanceOf(EventoRota.RotaInterrompida.class,
				eventos.get(1));
		assertEquals(EventoRota.TipoInterrupcao.AVISO, interrupcao.tipo());
		assertEquals("Z02", interrupcao.zonaAtual());
		assertEquals(1, interrupcao.trechosPercorridos());
		assertTrue(interrupcao.motivo().startsWith("Rota interrompida em Z02 após 1 ação(ões)."));
		assertFalse(coordenador.ativa());
		assertTrue(agendador.ultima().cancelada());
	}

	@Test
	void falhaDeRegraEnvioConexaoETempoEsgotadoInterrompemComoFalha() {
		assertFalhaSincrona(c -> c.aoReceberErro("Movimento recusado."), "Movimento recusado.");
		assertFalhaSincrona(c -> c.aoFalhaEnvio("Falha ao enviar movimento: timeout"),
				"Falha ao enviar movimento: timeout");
		assertFalhaSincrona(c -> c.aoMudarConexao(EstadoConexao.DESCONECTADO, "queda"),
				"Movimento interrompido: conexão indisponível. queda");
		assertTrue(new CoordenadorRotaMovimento(new AgendadorFalso(), 500)
				.aoMudarConexao(EstadoConexao.DESCONECTADO, "sem rota ativa").isEmpty());

		AgendadorFalso agendador = new AgendadorFalso();
		List<EventoRota> assincronos = new ArrayList<>();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500,
				assincronos::addAll);
		coordenador.iniciar("J1", List.of("Z02"));
		assertTrue(assincronos.isEmpty());
		agendador.ultima().dispararMesmoCancelada();
		assertEquals(1, assincronos.size());
		EventoRota.RotaInterrompida timeout = assertInstanceOf(EventoRota.RotaInterrompida.class,
				assincronos.get(0));
		assertEquals(EventoRota.TipoInterrupcao.FALHA, timeout.tipo());
		assertTrue(timeout.motivo().startsWith("Tempo esgotado aguardando o movimento."));
		assertFalse(coordenador.ativa());
		agendador.ultima().dispararMesmoCancelada();
		assertEquals(1, assincronos.size(), "geração obsoleta não emite outro timeout");
	}

	private static void assertFalhaSincrona(
			java.util.function.Function<CoordenadorRotaMovimento, List<EventoRota>> acao, String motivo) {
		AgendadorFalso agendador = new AgendadorFalso();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500);
		coordenador.iniciar("J1", List.of("Z02", "Z04"));
		List<EventoRota> eventos = acao.apply(coordenador);
		assertEquals(1, eventos.size());
		EventoRota.RotaInterrompida interrupcao = assertInstanceOf(EventoRota.RotaInterrompida.class,
				eventos.get(0));
		assertEquals(EventoRota.TipoInterrupcao.FALHA, interrupcao.tipo());
		assertEquals(motivo, interrupcao.motivo());
		assertFalse(coordenador.ativa());
		assertTrue(agendador.ultima().cancelada());
	}

	@Test
	void reconexaoCancelaRotaEIgnoraRespostasETimeoutDaRotaAnterior() {
		AgendadorFalso agendador = new AgendadorFalso();
		List<EventoRota> assincronos = new ArrayList<>();
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(agendador, 500,
				assincronos::addAll);
		coordenador.iniciar("J1", List.of("Z02"));
		AgendadorFalso.Tarefa timeoutAntigo = agendador.ultima();
		coordenador.aoReconectar();
		assertFalse(coordenador.ativa());
		assertTrue(timeoutAntigo.cancelada());
		assertTrue(coordenador.aoReceberEstado(estado("Z02", 2)).isEmpty());
		assertTrue(coordenador.aoReceberResultado(resultado(1, "Z02")).isEmpty());

		List<EventoRota> nova = coordenador.iniciar("J1", List.of("Z03"));
		EventoRota.EnviarTrecho primeiro = assertInstanceOf(EventoRota.EnviarTrecho.class, nova.get(0));
		assertEquals(2, coordenador.idRota());
		assertEquals("Z03", primeiro.zona());
		timeoutAntigo.dispararMesmoCancelada();
		assertTrue(assincronos.isEmpty(), "timeout da rota anterior não interrompe a nova rota");
		assertTrue(coordenador.ativa());

		coordenador.aoReceberEstado(estado("Z03", 1));
		coordenador.registrarSequencia(2);
		List<EventoRota> fim = coordenador.aoReceberResultado(resultado(2, "Z03"));
		assertInstanceOf(EventoRota.RotaConcluida.class, fim.get(1));
	}

	@Test
	void validaParametrosDaRota() {
		CoordenadorRotaMovimento coordenador = new CoordenadorRotaMovimento(new AgendadorFalso(), 500);
		assertThrows(IllegalArgumentException.class, () -> coordenador.iniciar("", List.of("Z02")));
		assertThrows(IllegalArgumentException.class, () -> coordenador.iniciar("J1", List.of()));
		assertThrows(IllegalArgumentException.class, () -> coordenador.iniciar("J1", List.of("")));
		assertThrows(IllegalArgumentException.class,
				() -> new CoordenadorRotaMovimento(new AgendadorFalso(), 0));
		assertTrue(eventos(List.of(), EventoRota.class).isEmpty());
	}
}
