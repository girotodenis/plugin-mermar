package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TabuleiroRedeTest {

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
			throw new AssertionError("Tempo esgotado aguardando " + tipo);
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

	private static Predicate<JsonObject> preparacaoRevelada() {
		return payload -> payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.flatMap(publica -> publica.getBoolean("revelada"))
				.orElse(false);
	}

	private static Predicate<JsonObject> comVisaoPrivadaContendo(String trecho) {
		return payload -> payload.getObject("visaoPrivada")
				.map(privada -> privada.toString().contains(trecho)).orElse(false);
	}

	private static JsonObject publica(JsonObject payload) {
		return payload.getObject("visaoPublica").orElseThrow();
	}

	private static JsonObject privada(JsonObject payload) {
		return payload.getObject("visaoPrivada").orElseThrow();
	}

	private static JsonObject navioDe(JsonObject publica, String jogador) {
		for (var valor : publica.getArray("navios").orElseThrow().values()) {
			if (valor instanceof JsonObject navio && jogador.equals(navio.getString("jogador").orElse(""))) {
				return navio;
			}
		}
		throw new AssertionError("navio ausente: " + jogador);
	}

	@Test
	void enviaVisaoPublicaEMantemPrivadosSeparadosAteNaReconexao() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-05", "Sala Tabuleiro", "Anfitriao", 0,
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
			hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> preparacaoRevelada().negate().test(e.payload()), 3000);
			guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> preparacaoRevelada().negate().test(e.payload()), 3000);

			host.escolherNavio(TipoNavio.ESCUNA);
			guest.escolherNavio(TipoNavio.CARAVELA);
			hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().test(e.payload()), 3000);
			guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> preparacaoRevelada().test(e.payload()), 3000);
			assertEquals(Sala.Estado.INICIADA, servidor.salaSnapshot().estado());

			Preparacao preparacao = servidor.partida().preparacao();
			String demandaP02 = preparacao.demandaPorPorto().get("P02").id();
			String modificacaoP02 = preparacao.modificacaoPorPorto().get("P02").id();
			hostBus.limpar();
			guestBus.limpar();

			servidor.partida().definirEstadoPrivado(hostId, AdaptadorProtocoloJson.paraNucleo(JsonObject.builder()
					.put("ouro", BigDecimal.valueOf(47))
					.put("carga", JsonArray.ofStrings(List.of("CARGA_ANFITRIAO")))
					.put("segredo", "SEGREDO_ANFITRIAO")
					.build()));
			servidor.partida().definirEstadoPrivado(guestId, AdaptadorProtocoloJson.paraNucleo(JsonObject.builder()
					.put("missao", "MISSAO_CONVIDADO")
					.put("segredo", "SEGREDO_CONVIDADO")
					.build()));
			servidor.partida().registrarMensagemPrivada(hostId, "MENSAGEM_SO_ANFITRIAO");
			servidor.partida().registrarMensagemPrivada(guestId, "MENSAGEM_SO_CONVIDADO");
			servidor.partida().anunciarEnterroOuro(hostId, 54321);
			servidor.partida().revelarDemanda("P01");
			servidor.partida().registrarMovimento(guestId, "Z02", "");
			servidor.publicarEstadoPartida();

			JsonObject payloadHost = hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> comVisaoPrivadaContendo("MENSAGEM_SO_ANFITRIAO").test(e.payload()), 3000).payload();
			JsonObject payloadGuest = guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> comVisaoPrivadaContendo("MENSAGEM_SO_CONVIDADO").test(e.payload()), 3000).payload();

			JsonObject publicaHost = publica(payloadHost);
			JsonObject publicaGuest = publica(payloadGuest);
			assertEquals(publicaHost, publicaGuest);
			String publicaTexto = publicaHost.toString();
			for (String segredo : List.of("SEGREDO_ANFITRIAO", "SEGREDO_CONVIDADO", "CARGA_ANFITRIAO",
					"MISSAO_CONVIDADO", "MENSAGEM_SO_ANFITRIAO", "MENSAGEM_SO_CONVIDADO", "54321",
					modificacaoP02)) {
				assertFalse(publicaTexto.contains(segredo), "visão pública vazou: " + segredo);
			}
			assertTrue(publicaTexto.contains(demandaP02), "demanda é sempre pública");
			assertEquals(17, publicaHost.getArray("zonas").map(JsonArray::size).orElse(0));
			assertEquals(16, publicaHost.getArray("portos").map(JsonArray::size).orElse(0));
			assertFalse(publicaHost.getBoolean("mapaPlaceholder").orElse(true));
			assertTrue(publicaHost.getArray("eventos").orElseThrow().toString().contains("ENTERRO_OURO"));
			assertFalse(publicaHost.getArray("eventos").orElseThrow().toString().contains("54321"));
			JsonObject posicaoConvidado = navioDe(publicaHost, guestId).getObject("posicao").orElseThrow();
			assertEquals("MAR", posicaoConvidado.getString("local").orElse(""));
			assertEquals("Z02", posicaoConvidado.getString("zona").orElse(""));
			assertEquals(preparacao.primeiroJogador(),
					publicaHost.getString("jogadorAtivo").orElse(""));
			assertEquals(1, publicaHost.getNumber("rodada").map(BigDecimal::intValue).orElse(0));
			assertEquals(3, publicaHost.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0));

			String privadaHost = privada(payloadHost).toString();
			String privadaGuest = privada(payloadGuest).toString();
			assertTrue(privadaHost.contains("SEGREDO_ANFITRIAO"));
			assertTrue(privadaHost.contains("MENSAGEM_SO_ANFITRIAO"));
			assertFalse(privadaHost.contains("SEGREDO_CONVIDADO"));
			assertFalse(privadaHost.contains("MENSAGEM_SO_CONVIDADO"));
			assertTrue(privadaGuest.contains("SEGREDO_CONVIDADO"));
			assertTrue(privadaGuest.contains("MENSAGEM_SO_CONVIDADO"));
			assertFalse(privadaGuest.contains("SEGREDO_ANFITRIAO"));
			assertFalse(privadaGuest.contains("MENSAGEM_SO_ANFITRIAO"));
			assertTrue(privadaHost.contains("54321"));
			assertFalse(privadaGuest.contains("54321"));

			guest.desconectar();
			hostBus.aguardar(TipoMensagem.ESTADO_SALA,
					e -> AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload()).participante(guestId) != null
							&& !AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload()).participante(guestId).conectado(),
					3000);
			guestBus.limpar();
			guest.reconectar();
			JsonObject reconectado = guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> comVisaoPrivadaContendo("MENSAGEM_SO_CONVIDADO").test(e.payload())
							&& e.payload().getObject("visaoPublica")
									.map(publica -> publica.toString().contains("MOVER")).orElse(false),
					3000).payload();
			assertEquals(publicaHost, publica(reconectado));
			assertTrue(privada(reconectado).toString().contains("SEGREDO_CONVIDADO"));
			assertFalse(privada(reconectado).toString().contains("SEGREDO_ANFITRIAO"));
			assertEquals("MAR", navioDe(publica(reconectado), guestId).getObject("posicao")
					.flatMap(posicao -> posicao.getString("local")).orElse(""));

			host.fechar();
			guest.fechar();
		}
	}
}
