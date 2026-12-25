package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.rede.BarramentoRede.EstadoConexao;

class ServidorClienteTest {

	private static ConfiguracaoRede config(int minimo, int maximo) {
		return new ConfiguracaoRede(0, minimo, maximo, false, 2000, 10_000, 30_000);
	}

	private static final class ColetorBus implements BarramentoRede.Ouvinte {

		private final List<Envelope> envelopes = new CopyOnWriteArrayList<>();
		private final List<EstadoConexao> estados = new CopyOnWriteArrayList<>();
		private final List<String> detalhesEstado = new CopyOnWriteArrayList<>();

		@Override
		public void aoReceber(Envelope envelope) {
			envelopes.add(envelope);
		}

		@Override
		public void aoMudarEstado(EstadoConexao estado, String detalhe) {
			estados.add(estado);
			detalhesEstado.add(detalhe);
		}

		private void limparMensagens() {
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

		private SalaSnapshot aguardarSala(Predicate<SalaSnapshot> condicao, long timeoutMs) {
			Envelope envelope = aguardar(TipoMensagem.ESTADO_SALA,
					e -> condicao.test(AdaptadorProtocoloJson.salaSnapshotDeHost(e.payload())), timeoutMs);
			return AdaptadorProtocoloJson.salaSnapshotDeHost(envelope.payload());
		}

		private JsonObject aguardarPartida(Predicate<JsonObject> condicao, long timeoutMs) {
			Envelope envelope = aguardar(TipoMensagem.ESTADO_PARTIDA, e -> condicao.test(e.payload()), timeoutMs);
			return envelope.payload();
		}
	}

	private static ClientePartida novoCliente(int porta, ConfiguracaoRede configuracao, ColetorBus coletor) {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		barramento.adicionarOuvinte(coletor);
		return new ClientePartida("127.0.0.1", porta, configuracao, barramento);
	}


	private static boolean pronto(SalaSnapshot sala, String jogadorId) {
		SalaSnapshot.Participante participante = sala.participante(jogadorId);
		return participante != null && participante.pronto();
	}

	private static JsonObject comando(String acao) {
		return JsonObject.builder().put("acao", acao).build();
	}

	@Test
	void criaSalaEntraProntidaoValidaLimitesEInicia() throws IOException {
		ConfiguracaoRede configuracao = config(2, 2);
		ColetorBus hostBus = new ColetorBus();
		ColetorBus guestBus = new ColetorBus();
		ColetorBus terceiroBus = new ColetorBus();
		ColetorBus aposInicioBus = new ColetorBus();
		try (ServidorPartida servidor = new ServidorPartida("P-1", "Sala Teste", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run))) {
			servidor.iniciar();
			assertTrue(servidor.portaLocal() > 0);
			assertFalse(servidor.enderecosLocais().isEmpty());

			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			assertEquals(servidor.anfitriaoId(), host.idJogador());
			assertNotNull(host.tokenReconexao());
			SalaSnapshot salaInicial = hostBus.aguardarSala(
					sala -> sala.participantes().size() == 1
							&& sala.participante(host.idJogador()).conectado(),
					3000);
			assertEquals("Sala Teste", salaInicial.nome());
			assertEquals(Sala.Estado.AGUARDANDO, salaInicial.estado());
			assertFalse(salaInicial.paraJson().toString().contains("token"));

			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			assertNotEquals(host.idJogador(), guest.idJogador());
			SalaSnapshot sala2 = guestBus.aguardarSala(
					sala -> sala.participantes().size() == 2
							&& sala.participantes().stream().allMatch(SalaSnapshot.Participante::conectado),
					3000);
			assertFalse(sala2.paraJson().toString().contains("token"));
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2, 3000);
			String guestId = guest.idJogador();

			ClientePartida terceiro = novoCliente(servidor.portaLocal(), configuracao, terceiroBus);
			FalhaConexaoException cheia = assertThrows(FalhaConexaoException.class,
					() -> terceiro.conectar("Terceiro"));
			assertEquals(RegraJogoException.SALA_CHEIA, cheia.codigo());
			assertTrue(terceiroBus.estados.stream().noneMatch(estado -> estado == EstadoConexao.CONECTADO));
			terceiro.fechar();

			host.iniciarPartida();
			hostBus.aguardar(TipoMensagem.ERRO,
					e -> RegraJogoException.INICIO_INVALIDO.equals(e.payload().getString("codigo").orElse("")),
					3000);
			assertTrue(hostBus.envelopes.stream().noneMatch(e -> e.tipo() == TipoMensagem.ESTADO_PARTIDA));
			assertEquals(Sala.Estado.AGUARDANDO, servidor.salaSnapshot().estado());

			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> pronto(sala, guestId), 3000);
			guestBus.aguardarSala(sala -> pronto(sala, guestId), 3000);

			host.iniciarPartida();
			JsonObject visaoHost = hostBus.aguardarPartida(
					payload -> payload.getObject("sala")
							.map(AdaptadorProtocoloJson::salaSnapshotDeHost)
							.map(sala -> sala.estado() == Sala.Estado.INICIADA)
							.orElse(false),
					3000);
			JsonObject visaoGuest = guestBus.aguardarPartida(
					payload -> payload.getObject("sala")
							.map(AdaptadorProtocoloJson::salaSnapshotDeHost)
							.map(sala -> sala.estado() == Sala.Estado.INICIADA)
							.orElse(false),
					3000);
			assertTrue(visaoHost.contains("privado"));
			assertTrue(visaoGuest.contains("privado"));
			assertEquals(Sala.Estado.INICIADA, servidor.salaSnapshot().estado());

			ClientePartida depoisDoInicio = novoCliente(servidor.portaLocal(), configuracao, aposInicioBus);
			FalhaConexaoException recusada = assertThrows(FalhaConexaoException.class,
					() -> depoisDoInicio.conectar("Atrasado"));
			assertEquals(RegraJogoException.PARTIDA_JA_INICIADA, recusada.codigo());
			depoisDoInicio.fechar();

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void inicioAbaixoDoMinimoERecusado() throws IOException {
		ConfiguracaoRede configuracao = config(3, 5);
		ColetorBus hostBus = new ColetorBus();
		ColetorBus guestBus = new ColetorBus();
		try (ServidorPartida servidor = new ServidorPartida("P-2", "Sala Minima", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run))) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& pronto(sala, guest.idJogador()), 3000);

			host.iniciarPartida();
			Envelope erro = hostBus.aguardar(TipoMensagem.ERRO,
					e -> RegraJogoException.INICIO_INVALIDO.equals(e.payload().getString("codigo").orElse("")),
					3000);
			assertTrue(erro.payload().getString("mensagem").orElse("").contains("fora do intervalo"));
			assertTrue(hostBus.envelopes.stream().noneMatch(e -> e.tipo() == TipoMensagem.ESTADO_PARTIDA));
			assertEquals(Sala.Estado.AGUARDANDO, servidor.salaSnapshot().estado());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void falhaDeConexaoNaoAfirmaSucesso() throws IOException {
		int portaLivre;
		try (ServerSocket temporario = new ServerSocket(0)) {
			portaLivre = temporario.getLocalPort();
		}
		ColetorBus coletor = new ColetorBus();
		ClientePartida cliente = novoCliente(portaLivre, config(2, 5), coletor);

		FalhaConexaoException erro = assertThrows(FalhaConexaoException.class,
				() -> cliente.conectar("SemSala"));

		assertTrue(erro.getMessage().contains("127.0.0.1:" + portaLivre));
		assertTrue(coletor.estados.stream().noneMatch(estado -> estado == EstadoConexao.CONECTADO));
		assertEquals(EstadoConexao.ERRO, coletor.estados.get(coletor.estados.size() - 1));
		cliente.fechar();
	}

	@Test
	void reconexaoRestauraVisaoDecisaoPendenteEAplicacaoUnica() throws IOException {
		ConfiguracaoRede configuracao = config(2, 2);
		ColetorBus hostBus = new ColetorBus();
		ColetorBus guestBus = new ColetorBus();
		try (ServidorPartida servidor = new ServidorPartida("P-3", "Sala Reconexao", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run))) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String guestId = guest.idJogador();
			String guestToken = guest.tokenReconexao();
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& pronto(sala, guestId), 3000);
			host.iniciarPartida();
			guestBus.aguardarPartida(payload -> payload.getObject("sala")
					.map(AdaptadorProtocoloJson::salaSnapshotDeHost)
					.map(sala -> sala.estado() == Sala.Estado.INICIADA).orElse(false), 3000);

			Envelope comando = guest.enviarComando(comando("MARCAR"));
			assertEquals(1, comando.sequencia());
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getNumber("sequencia").map(numero -> numero.longValue() == 1).orElse(false)
							&& e.payload().getBoolean("aplicado").orElse(false),
					3000);
			assertEquals(1, servidor.partida().totalEventos());

			servidor.definirDecisaoPendente("D1", guestId, "Escolher rota", List.of("Norte", "Sul"));
			guestBus.aguardarPartida(
					payload -> payload.getObject("decisaoPendente")
							.map(decisao -> "D1".equals(decisao.getString("id").orElse("")))
							.orElse(false),
					3000);
			JsonObject visaoHostPendente = hostBus.aguardarPartida(
					payload -> guestId.equals(payload.getString("aguardandoJogador").orElse("")), 3000);
			assertTrue(visaoHostPendente.getObject("decisaoPendente").isEmpty());
			assertFalse(visaoHostPendente.toString().contains("Escolher rota"));

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			assertEquals(1, servidor.partida().totalEventos());
			assertNotNull(servidor.partida().decisaoPendente());

			guestBus.limparMensagens();
			guest.reconectar();
			assertEquals(guestId, guest.idJogador());
			assertEquals(guestToken, guest.tokenReconexao());
			JsonObject visaoReconectado = guestBus.aguardarPartida(
					payload -> payload.getObject("decisaoPendente")
							.map(decisao -> "D1".equals(decisao.getString("id").orElse("")))
							.orElse(false)
							&& payload.getObject("sala")
									.map(AdaptadorProtocoloJson::salaSnapshotDeHost)
									.map(sala -> sala.participantes().size() == 2)
									.orElse(false),
					3000);
			assertTrue(visaoReconectado.toString().contains("Escolher rota"));
			assertEquals(2, servidor.salaSnapshot().participantes().size());
			assertTrue(servidor.salaSnapshot().participante(guestId).conectado());

			guest.reenviar(comando);
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getBoolean("duplicado").orElse(false)
							&& !e.payload().getBoolean("aplicado").orElse(true),
					3000);
			assertEquals(1, servidor.partida().totalEventos());
			assertEquals(1, servidor.partida().ultimaSequencia(guestId));

			guest.enviarComando(comando("OUTRA"));
			guestBus.aguardar(TipoMensagem.ERRO,
					e -> RegraJogoException.AGUARDANDO_DECISAO
							.equals(e.payload().getString("codigo").orElse("")),
					3000);
			assertEquals(1, servidor.partida().totalEventos());
			assertEquals(2, servidor.partida().ultimaSequencia(guestId));

			servidor.partida().resolverDecisao("D1", guestId);
			servidor.publicarEstadoPartida();
			guestBus.aguardarPartida(payload -> payload.getObject("decisaoPendente").isEmpty()
					&& payload.getString("aguardandoJogador").isEmpty(), 3000);
			Envelope aposDecisao = guest.enviarComando(comando("APOS_DECISAO"));
			assertEquals(3, aposDecisao.sequencia());
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					e -> e.payload().getNumber("sequencia").map(numero -> numero.longValue() == 3).orElse(false)
							&& e.payload().getBoolean("aplicado").orElse(false),
					3000);
			assertEquals(2, servidor.partida().totalEventos());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void visaoAutorizadaNaoVazaDadosPrivadosDeOutroJogador() throws IOException {
		ConfiguracaoRede configuracao = config(2, 2);
		ColetorBus hostBus = new ColetorBus();
		ColetorBus guestBus = new ColetorBus();
		try (ServidorPartida servidor = new ServidorPartida("P-4", "Sala Privada", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run))) {
			servidor.iniciar();
			ClientePartida host = novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2
					&& pronto(sala, guestId), 3000);
			host.iniciarPartida();
			hostBus.aguardarPartida(payload -> payload.getObject("sala").isPresent(), 3000);
			guestBus.aguardarPartida(payload -> payload.getObject("sala").isPresent(), 3000);
			hostBus.limparMensagens();
			guestBus.limparMensagens();

			servidor.partida().definirEstadoPrivado(hostId, AdaptadorProtocoloJson.paraNucleo(
					JsonObject.builder().put("ouro", "99").put("segredo", "SEGREDO_ANFITRIAO").build()));
			servidor.partida().definirEstadoPrivado(guestId, AdaptadorProtocoloJson.paraNucleo(
					JsonObject.builder().put("carta", "SEGREDO_CONVIDADO").build()));
			servidor.publicarEstadoPartida();

			JsonObject visaoHost = hostBus.aguardarPartida(
					payload -> payload.getObject("privado").map(privado -> privado.contains("segredo"))
							.orElse(false),
					3000);
			JsonObject visaoGuest = guestBus.aguardarPartida(
					payload -> payload.getObject("privado").map(privado -> privado.contains("carta"))
							.orElse(false),
					3000);
			assertTrue(visaoHost.toString().contains("SEGREDO_ANFITRIAO"));
			assertFalse(visaoHost.toString().contains("SEGREDO_CONVIDADO"));
			assertTrue(visaoGuest.toString().contains("SEGREDO_CONVIDADO"));
			assertFalse(visaoGuest.toString().contains("SEGREDO_ANFITRIAO"));
			assertNull(servidor.partida().estadoPrivado(hostId).get("carta"));

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void sessaoRedeHospedaRecebeConvidadoEEncerraNoClose() throws IOException {
		ConfiguracaoRede configuracao = config(2, 3);
		int porta;
		try (ServerSocket temporario = new ServerSocket(0)) {
			porta = temporario.getLocalPort();
		}
		ColetorBus hostBus = new ColetorBus();
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		barramento.adicionarOuvinte(hostBus);
		ColetorBus guestBus = new ColetorBus();
		SessaoRede sessao = new SessaoRede(configuracao, barramento);
		try {
			SalaHospedada hospedada = sessao.hospedar("Sala Sessao", "Anfitriao", porta);
			assertEquals(porta, hospedada.porta());
			assertFalse(hospedada.enderecos().isEmpty());
			assertTrue(hospedada.textoEnderecos().contains(":" + porta));
			assertFalse(hospedada.intervaloConfirmado());
			assertTrue(sessao.ativa());
			SalaSnapshot sala1 = hostBus.aguardarSala(sala -> sala.participantes().size() == 1, 3000);
			assertEquals("Sala Sessao", sala1.nome());

			ClientePartida guest = novoCliente(hospedada.porta(), configuracao, guestBus);
			guest.conectar("Convidado");
			hostBus.aguardarSala(sala -> sala.participantes().size() == 2, 3000);
			guest.fechar();

			ServidorPartida servidor = sessao.servidor();
			sessao.close();
			assertFalse(sessao.ativa());
			assertTrue(servidor.estaFechado());
		} finally {
			sessao.close();
		}
	}
}
