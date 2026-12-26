package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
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
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PreparacaoRedeTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		private final int indicePrimeiroJogador;

		private AleatoriedadeFixa(int indicePrimeiroJogador) {
			this.indicePrimeiroJogador = indicePrimeiroJogador;
		}

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return indicePrimeiroJogador;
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
			return aguardar(TipoMensagem.ESTADO_PARTIDA, envelope -> condicao.test(envelope.payload()), timeoutMs)
					.payload();
		}

		private SalaSnapshot aguardarSala(Predicate<SalaSnapshot> condicao, long timeoutMs) {
			Envelope envelope = aguardar(TipoMensagem.ESTADO_SALA,
					e -> condicao.test(AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload())), timeoutMs);
			return AdaptadorProtocoloJson.salaSnapshotDeHost(envelope.payload());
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

	private static JsonObject preparacao(JsonObject payload) {
		return payload.getObject("preparacao")
				.orElseThrow(() -> new AssertionError("payload sem preparação: " + payload));
	}

	private static JsonObject publica(JsonObject payload) {
		return preparacao(payload).getObject("publica")
				.orElseThrow(() -> new AssertionError("preparação sem visão pública: " + payload));
	}

	private static JsonObject privada(JsonObject payload) {
		return preparacao(payload).getObject("privada")
				.orElseThrow(() -> new AssertionError("preparação sem visão privada: " + payload));
	}

	private static Predicate<JsonObject> aguardandoPreparacao() {
		return payload -> publica(payload).getBoolean("revelada").map(revelada -> !revelada).orElse(false);
	}

	private static Predicate<JsonObject> preparacaoRevelada() {
		return payload -> publica(payload).getBoolean("revelada").orElse(false);
	}

	@Test
	void revelacaoSimultaneaNaoVazaSegredosEReconexaoRestauraDecisaoSemDuplicar() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-04", "Sala Preparacao", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregar(), new AleatoriedadeFixa(0))) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& sala.participante(guestId).pronto(), 3000);

			host.iniciarPartida();
			JsonObject hostInicial = hostBus.aguardarPartida(aguardandoPreparacao(), 3000);
			JsonObject guestInicial = guestBus.aguardarPartida(aguardandoPreparacao(), 3000);
			assertEquals(Sala.Estado.INICIADA, servidor.salaSnapshot().estado());
			Preparacao preparacao = servidor.partida().preparacao();
			String capitaoHost = preparacao.capitao(hostId).id();
			String capitaoGuest = preparacao.capitao(guestId).id();
			assertFalse(capitaoHost.equals(capitaoGuest));

			JsonObject publicaInicialHost = publica(hostInicial);
			assertFalse(publicaInicialHost.contains("capitaes"));
			assertFalse(publicaInicialHost.contains("navios"));
			assertFalse(publicaInicialHost.toString().contains(capitaoHost));
			assertFalse(publicaInicialHost.toString().contains(capitaoGuest));
			assertEquals(17, publicaInicialHost.getArray("zonas").map(a -> a.size()).orElse(0));
			assertEquals(2, publicaInicialHost.getArray("missoesReveladas").map(a -> a.size()).orElse(0));

			JsonObject privadaHost = privada(hostInicial);
			assertEquals(capitaoHost,
					privadaHost.getObject("capitao").flatMap(c -> c.getString("id")).orElse(""));
			assertFalse(privadaHost.toString().contains(capitaoGuest));
			assertTrue(privadaHost.getObject("decisaoPendente").isPresent());
			assertEquals(Preparacao.ID_DECISAO_ESCOLHA_NAVIO,
					privadaHost.getObject("decisaoPendente").flatMap(d -> d.getString("id")).orElse(""));

			JsonObject publicaInicialGuest = publica(guestInicial);
			assertFalse(publicaInicialGuest.contains("capitaes"));
			assertFalse(publicaInicialGuest.contains("navios"));
			JsonObject privadaGuest = privada(guestInicial);
			assertEquals(capitaoGuest,
					privadaGuest.getObject("capitao").flatMap(c -> c.getString("id")).orElse(""));
			assertFalse(privadaGuest.toString().contains(capitaoHost));
			assertTrue(privadaGuest.getObject("decisaoPendente").isPresent());

			hostBus.limpar();
			guestBus.limpar();
			host.escolherNavio(TipoNavio.ESCUNA);
			JsonObject guestAposEscolhaHost = guestBus.aguardarPartida(payload -> aguardandoPreparacao().test(payload)
					&& publica(payload).getArray("aguardandoEscolha")
							.map(array -> array.size() == 1).orElse(false),
					3000);
			assertFalse(publica(guestAposEscolhaHost).contains("capitaes"));
			assertFalse(publica(guestAposEscolhaHost).contains("navios"));
			assertFalse(privada(guestAposEscolhaHost).toString().contains(capitaoHost));
			assertTrue(privada(guestAposEscolhaHost).getObject("decisaoPendente").isPresent());
			assertFalse(preparacao.revelada());

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			assertFalse(preparacao.revelada());

			guestBus.limpar();
			guest.reconectar();
			assertEquals(guestId, guest.idJogador());
			JsonObject guestReconectado = guestBus.aguardarPartida(payload -> publica(payload).getBoolean("revelada")
					.map(revelada -> !revelada).orElse(false)
					&& privada(payload).getObject("decisaoPendente").isPresent()
					&& privada(payload).getObject("capitao")
							.flatMap(c -> c.getString("id")).map(capitaoGuest::equals).orElse(false),
					3000);
			assertEquals(capitaoGuest,
					privada(guestReconectado).getObject("capitao").flatMap(c -> c.getString("id")).orElse(""));
			assertFalse(preparacao.revelada());

			hostBus.limpar();
			guestBus.limpar();
			Envelope escolhaGuest = guest.escolherNavio(TipoNavio.CARAVELA);
			JsonObject hostRevelado = hostBus.aguardarPartida(preparacaoRevelada(), 3000);
			JsonObject guestRevelado = guestBus.aguardarPartida(preparacaoRevelada(), 3000);
			for (JsonObject visao : List.of(hostRevelado, guestRevelado)) {
				JsonObject publica = publica(visao);
				assertTrue(publica.getObject("capitaes").isPresent());
				assertTrue(publica.getObject("navios").isPresent());
				assertTrue(publica.toString().contains(capitaoHost));
				assertTrue(publica.toString().contains(capitaoGuest));
				assertEquals(hostId, publica.getString("primeiroJogador").orElse(""));
				assertTrue(publica.getObject("sorteioPrimeiroJogador").isPresent());
			}
			JsonObject publicaHost = publica(hostRevelado);
			assertEquals(preparacao.posicao(hostId).porto(), publicaHost.getObject("posicoes")
					.flatMap(posicoes -> posicoes.getObject(hostId))
					.flatMap(posicao -> posicao.getString("porto")).orElse(""));

			JsonObject privadaHostRevelada = privada(hostRevelado);
			assertEquals(Preparacao.OURO_INICIAL,
					privadaHostRevelada.getNumber("ouro").map(n -> n.intValue()).orElse(0));
			assertTrue(privadaHostRevelada.getNumber("tripulacao").map(n -> n.intValue() == 2).orElse(false));
			assertEquals(2, privadaHostRevelada.getObject("locaisImpacto")
					.flatMap(l -> l.getNumber("casco")).map(n -> n.intValue()).orElse(0));
			assertTrue(privadaHostRevelada.getArray("cartasGloria").map(a -> a.isEmpty()).orElse(false));
			JsonObject privadaGuestRevelada = privada(guestRevelado);
			assertTrue(privadaGuestRevelada.getNumber("tripulacao").map(n -> n.intValue() == 1).orElse(false));
			assertEquals(3, privadaGuestRevelada.getObject("locaisImpacto")
					.flatMap(l -> l.getNumber("casco")).map(n -> n.intValue()).orElse(0));
			assertTrue(preparacao.cartasGloria(guestId).isEmpty());

			int eventosAntes = servidor.partida().totalEventos();
			assertEquals(2, eventosAntes);
			assertEquals(1, servidor.partida().ultimaSequencia(guestId));

			guestBus.limpar();
			guest.reenviar(escolhaGuest);
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getBoolean("duplicado").orElse(false)
							&& !e.payload().getBoolean("aplicado").orElse(true),
					3000);
			assertEquals(eventosAntes, servidor.partida().totalEventos());
			assertEquals(1, servidor.partida().ultimaSequencia(guestId));
			assertTrue(preparacao.revelada());
			assertEquals(2, preparacao.escolhas().size());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void modoLotePropagaModoEExigeEscolhaDoProprioLoteNaRede() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-LOTE", "Sala Lote", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregar(),
				new AleatoriedadeFixa(0), false, ModoCapitaes.LOTE_ESCOLHA)) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& sala.participante(guestId).pronto(), 3000);

			host.iniciarPartida();
			JsonObject hostInicial = hostBus.aguardarPartida(aguardandoPreparacao(), 3000);
			JsonObject guestInicial = guestBus.aguardarPartida(aguardandoPreparacao(), 3000);

			JsonObject prepPublica = publica(hostInicial);
			assertEquals("LOTE_ESCOLHA", prepPublica.getString("modoCapitaes").orElse(""));
			assertEquals(8, prepPublica.getNumber("capitaesPorJogador").map(n -> n.intValue()).orElse(0));
			assertEquals(0, prepPublica.getNumber("capitaesNaReserva").map(n -> n.intValue()).orElse(-1));
			assertEquals(2, prepPublica.getNumber("jogadores").map(n -> n.intValue()).orElse(0));
			assertFalse(prepPublica.contains("capitaes"), "lotes não vazam na visão pública");

			JsonObject prepPrivadaHost = privada(hostInicial);
			assertEquals("PREPARACAO_ESCOLHA_CAPITAO_NAVIO", prepPrivadaHost
					.getObject("decisaoPendente").flatMap(decisao -> decisao.getString("id")).orElse(""));
			JsonArray loteHost = prepPrivadaHost.getArray("loteCapitaes").orElseThrow();
			assertEquals(8, loteHost.size());
			String capitaoHost = ((JsonObject) loteHost.get(0)).getString("id").orElse("");
			String capitaoGuest = ((JsonObject) privada(guestInicial).getArray("loteCapitaes").orElseThrow()
					.get(0)).getString("id").orElse("");
			assertFalse(capitaoHost.isBlank());
			assertFalse(capitaoGuest.isBlank());
			assertFalse(capitaoHost.equals(capitaoGuest), "lotes disjuntos entre jogadores");

			host.escolherCapitaoInicial(capitaoHost, TipoNavio.ESCUNA);
			guest.escolherCapitaoInicial(capitaoGuest, TipoNavio.CARAVELA);
			JsonObject hostRevelado = hostBus.aguardarPartida(preparacaoRevelada(), 3000);
			JsonObject guestRevelado = guestBus.aguardarPartida(preparacaoRevelada(), 3000);
			JsonObject capitaesPublicos = publica(hostRevelado).getObject("capitaes").orElseThrow();
			assertEquals(capitaoHost, capitaesPublicos.getObject(hostId).orElseThrow()
					.getString("id").orElse(""));
			assertEquals(capitaoGuest, publica(guestRevelado).getObject("capitaes").orElseThrow()
					.getObject(guestId).orElseThrow().getString("id").orElse(""));

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void jogadorPassivoNoModoLoteEscolheDoProprioLoteSozinho() throws IOException {
		ConfiguracaoRede configuracao = config();
		Coletor hostBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-LOTE-P", "Sala Lote Passivo", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregar(),
				new AleatoriedadeFixa(0), true, ModoCapitaes.LOTE_ESCOLHA)) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& sala.participante(ServidorPartida.ID_JOGADOR_PASSIVO) != null
					&& sala.participante(ServidorPartida.ID_JOGADOR_PASSIVO).pronto(), 3000);

			host.iniciarPartida();
			JsonObject hostInicial = hostBus.aguardarPartida(aguardandoPreparacao(), 3000);
			String capitaoHost = ((JsonObject) privada(hostInicial).getArray("loteCapitaes").orElseThrow()
					.get(0)).getString("id").orElse("");
			assertFalse(capitaoHost.isBlank());
			host.escolherCapitaoInicial(capitaoHost, TipoNavio.ESCUNA);

			JsonObject hostRevelado = hostBus.aguardarPartida(preparacaoRevelada(), 3000);
			assertTrue(publica(hostRevelado).getObject("capitaes").orElseThrow()
					.contains(ServidorPartida.ID_JOGADOR_PASSIVO));
			assertNotNull(servidor.partida().preparacao().escolhaNavio(ServidorPartida.ID_JOGADOR_PASSIVO));
			host.fechar();
		}
	}
}
