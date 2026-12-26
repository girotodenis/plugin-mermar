package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ComercioRedeTest {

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

	private static List<String> idsOferta(JsonArray oferta) {
		List<String> ids = new ArrayList<>();
		for (JsonValue valor : oferta.values()) {
			if (valor instanceof JsonObject item) {
				ids.add(item.getString("id").orElse(""));
			}
		}
		return ids;
	}

	@Test
	void consultaDeCompraFicaSomenteNaVisaoPrivadaDoCompradorEmRede() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-07", "Sala Comércio", "Anfitriao", 0,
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
			hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> e.payload().getObject("visaoPublica")
					.flatMap(publica -> publica.getObject("posicoes"))
					.flatMap(posicoes -> posicoes.getObject(hostId))
					.flatMap(posicao -> posicao.getString("porto"))
					.map("P01"::equals).orElse(false), 3000);
			guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA, e -> e.payload().getObject("visaoPublica")
					.flatMap(publica -> publica.getObject("posicoes"))
					.flatMap(posicoes -> posicoes.getObject(guestId))
					.flatMap(posicao -> posicao.getString("porto"))
					.map("P02"::equals).orElse(false), 3000);
			hostBus.limpar();
			guestBus.limpar();

			host.acaoPorto(JsonObject.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
					.build());
			Envelope resultado = hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getBoolean("aplicado").orElse(false), 3000);
			JsonObject corpo = resultado.payload().getObject("resultado").orElseThrow();
			List<String> idsResultado = idsOferta(corpo.getArray("oferta").orElse(JsonArray.empty()));
			assertEquals(6, idsResultado.size());
			assertFalse(idsResultado.isEmpty());

			Envelope privado = hostBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> e.payload().getObject("visaoPrivada")
							.flatMap(privada -> privada.getObject("porto"))
							.flatMap(porto -> porto.getArray("oferta"))
							.isPresent(),
					3000);
			List<String> idsPrivados = idsOferta(privado.payload().getObject("visaoPrivada").orElseThrow()
					.getObject("porto").orElseThrow().getArray("oferta").orElseThrow());
			assertEquals(idsResultado, idsPrivados);

			Envelope atualizacaoGuest = guestBus.aguardar(TipoMensagem.ESTADO_PARTIDA,
					e -> e.payload().getObject("visaoPublica")
							.flatMap(publica -> publica.getBoolean("acaoPortoUtilizada"))
							.orElse(false),
					3000);
			String payloadGuest = atualizacaoGuest.payload().toString();
			for (String id : idsResultado) {
				assertFalse(payloadGuest.contains(id), "visão do adversário vazou a oferta: " + id);
			}
			assertTrue(guestBus.envelopes.stream()
					.noneMatch(e -> e.tipo() == TipoMensagem.RESULTADO_COMANDO),
					"resultado privado da consulta não é enviado ao adversário");
			assertTrue(guestBus.envelopes.stream()
					.filter(e -> e.tipo() == TipoMensagem.ESTADO_PARTIDA)
					.noneMatch(e -> e.payload().getObject("visaoPrivada")
							.flatMap(privada -> privada.getObject("porto"))
							.isPresent()),
					"visão privada alheia não contém a ação de porto do comprador");

			host.fechar();
			guest.fechar();
		}
	}
}
