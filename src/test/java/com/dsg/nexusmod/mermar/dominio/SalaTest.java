package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SalaTest {

	private static Sala sala(int minimo, int maximo) {
		return new Sala("M-1", "Sala Teste", "J1", "Anfitriao", "token-anfitriao", minimo, maximo, false);
	}

	@Test
	void entrarProntidaoEInicioValido() {
		Sala sala = sala(2, 2);
		assertEquals(1, sala.snapshot().participantes().size());
		sala.definirConectado("J1", true);

		MembroSala convidado = sala.entrarNovo("Convidado", "J2", "token-convidado");
		assertEquals("J2", convidado.id());
		assertFalse(convidado.pronto());
		assertTrue(convidado.conectado());
		assertEquals(2, sala.snapshot().participantes().size());

		assertThrows(RegraJogoException.class, () -> sala.iniciar("J1"),
				"início com participante não pronto deve falhar");
		sala.definirPronto("J2", true);

		RegraJogoException naoAnfitriao = assertThrows(RegraJogoException.class, () -> sala.iniciar("J2"));
		assertEquals(RegraJogoException.NAO_ANFITRIAO, naoAnfitriao.codigo());

		SalaSnapshot snapshot = sala.iniciar("J1");
		assertEquals(Sala.Estado.INICIADA, snapshot.estado());
		assertTrue(sala.estaIniciada());
		assertEquals(2, snapshot.participantes().size());
	}

	@Test
	void participanteAutomaticoEntraProntoConectadoEPermiteInicio() {
		Sala sala = sala(2, 2);
		sala.definirConectado("J1", true);

		MembroSala automatico = sala.entrarAutomatico("Jogador 2 (automático)", "J2", "token-auto");

		assertEquals("J2", automatico.id());
		assertTrue(automatico.pronto());
		assertTrue(automatico.conectado());
		assertFalse(automatico.anfitriao());
		SalaSnapshot snapshot = sala.iniciar("J1");
		assertEquals(Sala.Estado.INICIADA, snapshot.estado());
		assertEquals(2, snapshot.participantes().size());
	}

	@Test
	void recusaEntradaAcimaDoMaximoEDepoisDoInicio() {
		Sala sala = sala(2, 2);
		sala.definirConectado("J1", true);
		sala.entrarNovo("Convidado", "J2", "token-2");

		RegraJogoException cheia = assertThrows(RegraJogoException.class,
				() -> sala.entrarNovo("Terceiro", "J3", "token-3"));
		assertEquals(RegraJogoException.SALA_CHEIA, cheia.codigo());
		assertEquals(2, sala.snapshot().participantes().size());

		sala.definirPronto("J2", true);
		sala.iniciar("J1");
		RegraJogoException aposInicio = assertThrows(RegraJogoException.class,
				() -> sala.entrarNovo("Outro", "J4", "token-4"));
		assertEquals(RegraJogoException.PARTIDA_JA_INICIADA, aposInicio.codigo());
		assertThrows(RegraJogoException.class, () -> sala.definirPronto("J1", false));
	}

	@Test
	void recusaInicioForaDoIntervaloConfigurado() {
		Sala sala = sala(3, 5);
		sala.definirConectado("J1", true);
		sala.entrarNovo("Convidado", "J2", "token-2");
		sala.definirPronto("J2", true);

		RegraJogoException erro = assertThrows(RegraJogoException.class, () -> sala.iniciar("J1"));
		assertEquals(RegraJogoException.INICIO_INVALIDO, erro.codigo());
		assertTrue(erro.getMessage().contains("fora do intervalo"));
		assertEquals(Sala.Estado.AGUARDANDO, sala.snapshot().estado());
	}

	@Test
	void recusaInicioComParticipanteDesconectado() {
		Sala sala = sala(2, 3);
		sala.definirConectado("J1", true);
		sala.entrarNovo("Convidado", "J2", "token-2");
		sala.definirPronto("J2", true);
		sala.definirConectado("J2", false);

		RegraJogoException erro = assertThrows(RegraJogoException.class, () -> sala.iniciar("J1"));
		assertEquals(RegraJogoException.INICIO_INVALIDO, erro.codigo());
		assertTrue(erro.getMessage().contains("conectados"));
	}

	@Test
	void reconexaoExigeMesmoTokenEPreservaIdentidade() {
		Sala sala = sala(2, 3);
		sala.definirConectado("J1", true);
		sala.entrarNovo("Convidado", "J2", "token-2");
		sala.definirConectado("J2", false);

		assertFalse(sala.membro("J2").conectado());
		RegraJogoException invalido = assertThrows(RegraJogoException.class,
				() -> sala.reconectar("J2", "token-errado"));
		assertEquals(RegraJogoException.IDENTIDADE_INVALIDA, invalido.codigo());

		MembroSala reconectado = sala.reconectar("J2", "token-2");
		assertEquals("J2", reconectado.id());
		assertTrue(reconectado.conectado());
		assertEquals(2, sala.snapshot().participantes().size());
	}

	@Test
	void snapshotNaoExpoeTokensDeReconexao() {
		Sala sala = sala(2, 3);
		sala.entrarNovo("Convidado", "J2", "token-secreto-2");

		SalaSnapshot snapshot = sala.snapshot();
		String json = snapshot.paraJson().toString();
		assertFalse(json.contains("token-anfitriao"));
		assertFalse(json.contains("token-secreto-2"));
		assertEquals(snapshot, SalaSnapshot.deJson(snapshot.paraJson()));
		assertNotNull(snapshot.participante("J2"));
		assertNotNull(snapshot.participante("J1"));
		assertTrue(snapshot.participante("J1").anfitriao());
	}

	@Test
	void sairAntesDoInicioRemoveConvidadoMasPreservaAnfitriao() {
		Sala sala = sala(2, 3);
		sala.entrarNovo("Convidado", "J2", "token-2");
		sala.removerOuDesconectar("J2");
		assertEquals(1, sala.snapshot().participantes().size());

		sala.definirConectado("J1", true);
		sala.removerOuDesconectar("J1");
		assertEquals(1, sala.snapshot().participantes().size());
		assertFalse(sala.membro("J1").conectado());
	}
}
