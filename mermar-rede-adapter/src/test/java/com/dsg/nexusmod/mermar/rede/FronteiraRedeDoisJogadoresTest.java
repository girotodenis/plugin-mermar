package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

class FronteiraRedeDoisJogadoresTest {

	private static final class AleatoriedadeNeutra implements com.dsg.nexusmod.mermar.dominio.Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static boolean pronto(com.dsg.nexusmod.mermar.dominio.SalaSnapshot sala, String jogadorId) {
		com.dsg.nexusmod.mermar.dominio.SalaSnapshot.Participante participante = sala.participante(jogadorId);
		return participante != null && participante.pronto();
	}

	@Test
	void doisJogadoresPreservamSigiloRejeicaoDuplicataEReconexaoPelaBorda() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		RedeFase14Fixture.Coletor hostBus = new RedeFase14Fixture.Coletor();
		RedeFase14Fixture.Coletor guestBus = new RedeFase14Fixture.Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-F3", "Sala Fronteira", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new AleatoriedadeNeutra())) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			String guestToken = guest.tokenReconexao();
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2 && pronto(sala, guestId), 3000);
			host.iniciarPartida();
			hostBus.aguardarPartida(payload -> payload.getObject("sala").isPresent(), 3000);
			guestBus.aguardarPartida(payload -> payload.getObject("sala").isPresent(), 3000);
			servidor.partida().preparacao().escolherNavio(hostId, TipoNavio.ESCUNA);
			servidor.partida().preparacao().escolherNavio(guestId, TipoNavio.CARAVELA);
			servidor.publicarEstadoPartida();
			hostBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			guestBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			hostBus.limpar();
			guestBus.limpar();

			servidor.partida().definirEstadoPrivado(hostId, AdaptadorProtocoloJson.paraNucleo(
					JsonObject.builder().put("ouro", "99").put("segredo", "SEGREDO_HOST").build()));
			servidor.partida().definirEstadoPrivado(guestId, AdaptadorProtocoloJson.paraNucleo(
					JsonObject.builder().put("carta", "SEGREDO_GUEST").build()));
			servidor.partida().definirDecisaoPendente("D-F3", hostId, "Decisão Secreta", List.of("A", "B"));
			servidor.publicarEstadoPartida();

			JsonObject visaoHost = hostBus.aguardarPartida(
					payload -> payload.getObject("decisaoPendente").isPresent(), 3000);
			JsonObject visaoGuest = guestBus.aguardarPartida(
					payload -> hostId.equals(payload.getString("aguardandoJogador").orElse("")), 3000);
			assertEquals(visaoHost.getObject("visaoPublica").orElseThrow(),
					visaoGuest.getObject("visaoPublica").orElseThrow(),
					"snapshot público deve ser idêntico para os dois jogadores");
			assertTrue(visaoHost.toString().contains("SEGREDO_HOST"));
			assertFalse(visaoHost.toString().contains("SEGREDO_GUEST"));
			assertTrue(visaoGuest.toString().contains("SEGREDO_GUEST"));
			assertFalse(visaoGuest.toString().contains("SEGREDO_HOST"));
			assertTrue(visaoHost.getObject("decisaoPendente").isPresent());
			assertTrue(visaoGuest.getObject("decisaoPendente").isEmpty());
			assertFalse(visaoGuest.toString().contains("Decisão Secreta"));
			assertEquals(AdaptadorProtocoloJson.paraHost(servidor.partida().visaoPara(hostId)).getObject("visaoPublica"),
					visaoHost.getObject("visaoPublica"));
			assertEquals(AdaptadorProtocoloJson.paraHost(servidor.partida().visaoPara(guestId)).getObject("visaoPrivada"),
					visaoGuest.getObject("visaoPrivada"));

			int eventosIniciais = servidor.partida().totalEventos();
			JsonObject semAcao = JsonObject.builder().put("acao", "  ").build();
			hostBus.limpar();
			Envelope rejeitado = host.enviarComando(semAcao);
			assertEquals(1, rejeitado.sequencia());
			hostBus.aguardarErro(envelope -> RegraJogoException.COMANDO_INVALIDO
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(1, servidor.partida().ultimaSequencia(hostId));

			hostBus.limpar();
			host.reenviar(rejeitado);
			JsonObject duplicadoRejeitado = hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getBoolean("duplicado").orElse(false), 3000).payload();
			assertFalse(duplicadoRejeitado.getBoolean("aplicado").orElse(true));
			JsonObject resultadoRejeitado = duplicadoRejeitado.getObject("resultado").orElseThrow();
			assertTrue(resultadoRejeitado.getBoolean("rejeitado").orElse(false));
			assertEquals(RegraJogoException.COMANDO_INVALIDO,
					resultadoRejeitado.getString("codigo").orElse(""));
			assertEquals(eventosIniciais, servidor.partida().totalEventos());

			hostBus.limpar();
			Envelope resolver = host.enviarComando(JsonObject.builder()
					.put("acao", Partida.ACAO_RESOLVER_DECISAO)
					.put("decisaoId", "D-F3")
					.put("opcao", "A")
					.build());
			assertEquals(2, resolver.sequencia());
			JsonObject aplicado = hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia").map(numero -> numero.longValue() == 2)
							.orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000).payload();
			assertFalse(aplicado.getBoolean("duplicado").orElse(true));
			assertEquals(eventosIniciais + 1, servidor.partida().totalEventos());
			hostBus.aguardarPartida(payload -> payload.getObject("decisaoPendente").isEmpty(), 3000);

			hostBus.limpar();
			host.reenviar(resolver);
			JsonObject duplicado = hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getBoolean("duplicado").orElse(false), 3000).payload();
			assertFalse(duplicado.getBoolean("aplicado").orElse(true));
			assertEquals(aplicado.getObject("resultado").orElseThrow(),
					duplicado.getObject("resultado").orElseThrow());
			assertEquals(eventosIniciais + 1, servidor.partida().totalEventos());

			guestBus.limpar();
			Envelope foraDoTurno = guest.enviarComando(
					JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build());
			assertEquals(1, foraDoTurno.sequencia());
			guestBus.aguardarErro(envelope -> RegraJogoException.FORA_DO_TURNO
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(1, servidor.partida().ultimaSequencia(guestId));

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			guestBus.limpar();
			guest.reconectar();
			assertEquals(guestId, guest.idJogador());
			assertEquals(guestToken, guest.tokenReconexao());
			JsonObject reconectado = guestBus.aguardarPartida(payload -> payload.getObject("sala")
					.map(AdaptadorProtocoloJson::salaSnapshotDeHost)
					.map(sala -> sala.estado() == Sala.Estado.INICIADA)
					.orElse(false), 3000);
			assertTrue(reconectado.toString().contains("SEGREDO_GUEST"));
			assertFalse(reconectado.toString().contains("SEGREDO_HOST"));
			guestBus.limpar();
			guest.reenviar(foraDoTurno);
			JsonObject rejeitadoAposReconexao = guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getBoolean("duplicado").orElse(false), 3000).payload();
			assertFalse(rejeitadoAposReconexao.getBoolean("aplicado").orElse(true));
			assertTrue(rejeitadoAposReconexao.getObject("resultado").orElseThrow()
					.getBoolean("rejeitado").orElse(false));
			assertNotNull(servidor.salaSnapshot().participante(guestId));

			host.fechar();
			guest.fechar();
		}
	}
}
