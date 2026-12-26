package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TurnoRedeTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static final class Coletor implements BarramentoRede.Ouvinte {

		private final List<Envelope> envelopes = new CopyOnWriteArrayList<>();

		@Override
		public void aoReceber(Envelope envelope) {
			envelopes.add(envelope);
		}

		private void limpar() {
			envelopes.clear();
		}

		private Envelope aguardar(TipoMensagem tipo, Predicate<Envelope> condicao, long timeoutMs) {
			long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
			while (System.nanoTime() < prazo) {
				for (Envelope envelope : envelopes) {
					if (envelope.tipo() == tipo && condicao.test(envelope)) {
						return envelope;
					}
				}
				try {
					Thread.sleep(10);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new AssertionError("Interrompido aguardando " + tipo, e);
				}
			}
			throw new AssertionError("Tempo esgotado aguardando " + tipo + "; recebidos=" + envelopes);
		}

		private JsonObject aguardarPartida(Predicate<JsonObject> condicao, long timeoutMs) {
			return aguardar(TipoMensagem.ESTADO_PARTIDA, e -> condicao.test(e.payload()), timeoutMs).payload();
		}
	}

	private static ConfiguracaoRede config() {
		return new ConfiguracaoRede(0, 2, 2, false, 2000, 10_000, 30_000);
	}

	private static ClientePartida novoCliente(int porta, ConfiguracaoRede configuracao, Coletor coletor) {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		barramento.adicionarOuvinte(coletor);
		return new ClientePartida("127.0.0.1", porta, configuracao, barramento);
	}

	private static JsonObject publica(JsonObject payload) {
		return payload.getObject("visaoPublica").orElseThrow();
	}

	private static Predicate<JsonObject> preparacaoRevelada() {
		return payload -> payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.flatMap(publica -> publica.getBoolean("revelada"))
				.orElse(false);
	}

	private static JsonObject posicao(JsonObject publica, String jogador) {
		return publica.getObject("posicoes").orElseThrow().getObject(jogador).orElseThrow();
	}

	@Test
	void servidorAplicaTurnoMovimentoEProibicaoForaDoTurnoEmRede() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-06", "Sala Turnos", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregar(), new AleatoriedadeFixa())) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			guest.marcarPronto(true);
			hostBus.aguardar(TipoMensagem.ESTADO_SALA,
					e -> AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload()).participantes().size() == 2
							&& AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload()).participante(guestId).pronto(),
					3000);
			host.iniciarPartida();
			hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().negate().test(e.payload()),
					3000);
			guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().negate().test(e.payload()),
					3000);
			host.escolherNavio(TipoNavio.ESCUNA);
			guest.escolherNavio(TipoNavio.CARAVELA);
			hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().test(e.payload()), 3000);
			guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().test(e.payload()), 3000);

			servidor.partida().registrarMovimento(hostId, "Z01", "P01");
			servidor.partida().registrarMovimento(guestId, "Z02", "P02");
			servidor.publicarEstadoPartida();
			hostBus.limpar();
			guestBus.limpar();

			host.mover("Z01", "");
			JsonObject hostResultado = hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getBoolean("aplicado").orElse(false), 3000).payload();
			assertTrue(hostResultado.getObject("resultado").isPresent());
			JsonObject aposMovimento = hostBus.aguardarPartida(payload -> publica(payload)
					.getString("jogadorAtivo").map(hostId::equals).orElse(false)
					&& publica(payload).getNumber("acoesRestantes")
							.map(n -> n.intValue() == 2).orElse(false),
					3000);
			JsonObject posicaoHost = posicao(publica(aposMovimento), hostId);
			assertEquals("MAR", posicaoHost.getString("local").orElse(""));
			assertEquals("Z01", posicaoHost.getString("zona").orElse(""));

			guestBus.limpar();
			guest.passar();
			Envelope erro = guestBus.aguardar(TipoMensagem.ERRO,
					e -> "FORA_DO_TURNO".equals(e.payload().getString("codigo").orElse("")), 3000);
			assertEquals("FORA_DO_TURNO", erro.payload().getString("codigo").orElse(""));

			hostBus.limpar();
			host.passar();
			JsonObject vezGuest = hostBus.aguardarPartida(payload -> publica(payload)
					.getString("jogadorAtivo").map(guestId::equals).orElse(false)
					&& publica(payload).getNumber("acoesRestantes")
							.map(n -> n.intValue() == 3).orElse(false),
					3000);
			assertEquals(1, publica(vezGuest).getNumber("rodada").map(BigDecimal::intValue).orElse(0));

			guestBus.limpar();
			guest.mover("Z02", "");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getBoolean("aplicado").orElse(false), 3000);
			guest.passar();
			JsonObject novaRodada = hostBus.aguardarPartida(payload -> publica(payload)
					.getNumber("rodada").map(n -> n.intValue() == 2).orElse(false)
					&& publica(payload).getString("jogadorAtivo").map(hostId::equals).orElse(false),
					3000);
			assertTrue(publica(novaRodada).getObject("eventoAtual").isPresent());

			host.fechar();
			guest.fechar();
		}
	}
}
