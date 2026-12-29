package com.dsg.nexusmod.mermar.dominio.combate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;

class MaquinaCombateTripulacaoTest {

	private static final class AmbienteFixo implements AmbienteCombateTripulacao {

		private final Map<String, Integer> tripulacoes = new HashMap<>();
		private final Map<String, Integer> liderancas = new HashMap<>();
		private final Dado dado;
		private final List<TestePericia> testes = new ArrayList<>();
		private final List<String> eventos = new ArrayList<>();
		private final List<String> aplicacoes = new ArrayList<>();
		private int sequenciaTeste;

		private AmbienteFixo(Dado dado) {
			this.dado = dado;
		}

		AmbienteFixo comParticipante(String id, int tripulacao, int lideranca) {
			tripulacoes.put(id, tripulacao);
			liderancas.put(id, lideranca);
			return this;
		}

		@Override
		public int tripulacaoAtual(String participanteId) {
			return tripulacoes.getOrDefault(participanteId, 0);
		}

		@Override
		public int lideranca(String participanteId) {
			return liderancas.getOrDefault(participanteId, 0);
		}

		@Override
		public List<TestePericia.Modificador> modificadoresLideranca(String participanteId) {
			return List.of();
		}

		@Override
		public String proximoTesteId() {
			return "T" + (++sequenciaTeste);
		}

		@Override
		public Dado dado() {
			return dado;
		}

		@Override
		public void registrarTestePericia(TestePericia teste) {
			testes.add(teste);
		}

		@Override
		public void registrarEventoCombate(String atorId, String acao, String detalhe) {
			eventos.add(atorId + "|" + acao + "|" + detalhe);
		}

		@Override
		public void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal) {
			aplicacoes.add(participanteId + "=" + tripulacaoFinal);
		}
	}

	@Test
	void iniciarEntreJogadoresExecutaRodadasRegistraEstadoEAplicaAosDois() {
		AmbienteFixo ambiente = new AmbienteFixo(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.SUCESSO_2, FaceDado.UM, FaceDado.DOIS,
				FaceDado.UM))
				.comParticipante("J1", 2, 4)
				.comParticipante("J2", 1, 1);
		EstadoCombateTripulacao estado = new EstadoCombateTripulacao();
		MaquinaCombateTripulacao maquina = new MaquinaCombateTripulacao(estado, ambiente);

		Tripulacao tripulacao = maquina.iniciarEntreJogadores("J1", "J2");

		assertSame(tripulacao, estado.atual());
		assertEquals(List.of(tripulacao), estado.historico());
		assertTrue(tripulacao.encerrado());
		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, tripulacao.desfecho());
		assertEquals("J1", tripulacao.vencedorId());
		assertEquals("J2", tripulacao.perdedorId());
		assertEquals("Tripulação reduzida a zero", tripulacao.motivoEncerramento());
		assertEquals(List.of("J1=2", "J2=0"), ambiente.aplicacoes);
		assertEquals(List.of("T1", "T2"), ambiente.testes.stream().map(TestePericia::id).toList());
		assertEquals(List.of(Combate.CONTEXTO_TRIPULACAO, Combate.CONTEXTO_TRIPULACAO),
				ambiente.testes.stream().map(TestePericia::contexto).toList());
		assertEquals(1, ambiente.eventos.size());
		assertTrue(ambiente.eventos.get(0).startsWith(
				"J1|COMBATE_TRIPULACAO|Liderança: J1 2 sucesso(s), J2 0 sucesso(s); tripulação 2 x 0"));
		estado.limparAtual();
		assertNull(estado.atual());
		assertEquals(1, estado.historico().size());
	}

	@Test
	void iniciarAvulsoSemTripulacaoEncerraSemRodadaEAplicaApenasParticipante() {
		AmbienteFixo ambiente = new AmbienteFixo(Dado.comResultadosFixos())
				.comParticipante("J1", 0, 0);
		EstadoCombateTripulacao estado = new EstadoCombateTripulacao();
		MaquinaCombateTripulacao maquina = new MaquinaCombateTripulacao(estado, ambiente);

		Tripulacao tripulacao = maquina.iniciarAvulso("J1", "GRUPO", 2, 0);

		assertTrue(tripulacao.encerrado());
		assertEquals(Tripulacao.Desfecho.VITORIA_SEGUNDO, tripulacao.desfecho());
		assertEquals("GRUPO", tripulacao.vencedorId());
		assertEquals("J1", tripulacao.perdedorId());
		assertEquals("Tripulação do primeiro combatente já estava a zero",
				tripulacao.motivoEncerramento());
		assertTrue(tripulacao.rodadas().isEmpty());
		assertTrue(ambiente.testes.isEmpty());
		assertTrue(ambiente.eventos.isEmpty());
		assertEquals(List.of("J1=0"), ambiente.aplicacoes);
		assertSame(tripulacao, estado.atual());
	}

	@Test
	void iniciarPorAbordagemAplicaTripulacaoAosDoisParticipantes() {
		AmbienteFixo ambiente = new AmbienteFixo(Dado.comResultadosFixos(
				FaceDado.SUCESSO_1, FaceDado.UM, FaceDado.SUCESSO_1))
				.comParticipante("J1", 2, 2)
				.comParticipante("NPC", 1, 1);
		EstadoCombateTripulacao estado = new EstadoCombateTripulacao();
		MaquinaCombateTripulacao maquina = new MaquinaCombateTripulacao(estado, ambiente);

		Tripulacao tripulacao = maquina.iniciarPorAbordagem("J1", "NPC");

		assertEquals(Tripulacao.Desfecho.VITORIA_PRIMEIRO, tripulacao.desfecho());
		assertEquals("J1", tripulacao.vencedorId());
		assertEquals("NPC", tripulacao.perdedorId());
		assertEquals(List.of("J1=1", "NPC=0"), ambiente.aplicacoes);
		assertEquals(1, estado.historico().size());
		assertSame(tripulacao, estado.atual());
	}
}
