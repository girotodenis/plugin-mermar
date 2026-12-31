package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.AdaptadorPartidaLocal;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.porta.FalhaPortaException;
import com.dsg.nexusmod.mermar.aplicacao.porta.OuvintePartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaPartida;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class AdaptadorPartidaRemotaTest {

	private static final class Cenario implements AutoCloseable {
		private final ServidorPartida servidor;
		private final ClientePartida host;
		private final ClientePartida guest;
		private final BarramentoRede hostBus;
		private final BarramentoRede guestBus;
		private final RedeFase14Fixture.Coletor hostColetor = new RedeFase14Fixture.Coletor();
		private final RedeFase14Fixture.Coletor guestColetor = new RedeFase14Fixture.Coletor();

		private Cenario(String partidaId) throws IOException {
			ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
			servidor = new ServidorPartida(partidaId, "Sala Contrato", "Anfitriao", 0, configuracao,
					new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
					new RedeFase14Fixture.AleatoriedadeNeutra());
			servidor.iniciar();
			hostBus = new BarramentoRede(Runnable::run);
			hostBus.adicionarOuvinte(hostColetor);
			host = new ClientePartida("127.0.0.1", servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			guestBus = new BarramentoRede(Runnable::run);
			guestBus.adicionarOuvinte(guestColetor);
			guest = new ClientePartida("127.0.0.1", servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			guest.marcarPronto(true);
			String guestId = guest.idJogador();
			hostColetor.aguardarSala(sala -> sala.participantes().size() == 2
					&& sala.participante(guestId) != null && sala.participante(guestId).pronto(), 3000);
			host.iniciarPartida();
			guestColetor.aguardarPartida(payload -> payload.getObject("visaoPublica").isPresent(), 3000);
		}

		private String hostId() {
			return host.idJogador();
		}

		private String guestId() {
			return guest.idJogador();
		}

		@Override
		public void close() {
			host.fechar();
			guest.fechar();
			servidor.close();
		}
	}

	private static void aguardarVisao(PortaPartida porta, Predicate<VisaoJogador> condicao, long timeoutMs) {
		long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
		while (System.nanoTime() < prazo) {
			if (porta.visao().filter(condicao).isPresent()) {
				return;
			}
			dormir(10);
		}
		throw new AssertionError("Tempo esgotado aguardando visão da porta; última=" + porta.visao());
	}

	private static void dormir(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new AssertionError("Interrompido", e);
		}
	}

	/**
	 * Copia o objeto JSON de nível superior sem o campo {@code versao}, que é um
	 * contador interno de estado: o serviço/servidor o incrementa em pontos extras
	 * da preparação, portanto local e remoto podem ter versões diferentes mesmo
	 * com o restante da visão pública idêntico.
	 */
	private static ObjetoJson semVersao(ObjetoJson original) {
		ObjetoJson.Builder copia = ObjetoJson.builder();
		for (String chave : original.keys()) {
			if (!"versao".equals(chave)) {
				copia.put(chave, original.get(chave));
			}
		}
		return copia.build();
	}

	private static void assertResultadoEquivalente(ResultadoJogo local, ResultadoJogo remoto) {
		assertEquals(local.aplicado(), remoto.aplicado());
		assertEquals(local.duplicado(), remoto.duplicado());
		assertEquals(local.sequencia(), remoto.sequencia());
		assertEquals(local.resultado(), remoto.resultado(),
				"resultado local e remoto devem preservar o mesmo contrato observável");
	}

	@Test
	void resultadosLocalERemotoSaoEquivalentesEServidorMantemAutoridade() throws IOException {
		try (Cenario cenario = new Cenario("P-CONTRATO")) {
			AdaptadorPartidaRemota hostRemoto = new AdaptadorPartidaRemota(cenario.host, cenario.hostBus,
					Runnable::run, 5000);
			AdaptadorPartidaRemota guestRemoto = new AdaptadorPartidaRemota(cenario.guest, cenario.guestBus,
					Runnable::run, 5000);
			assertEquals("J1", hostRemoto.jogadorId());
			assertEquals("J2", guestRemoto.jogadorId());

			Preparacao localPrep = new Preparacao(RedeFase14Fixture.catalogoTeste(), List.of("J1", "J2"),
					new RedeFase14Fixture.AleatoriedadeNeutra(), ModoCapitaes.SORTEIO_DIRETO, false);
			Partida localPartida = new Partida("P-CONTRATO", List.of("J1", "J2"), localPrep,
					Dado.comSorteio(() -> FaceDado.UM));
			ServicoPartida localServico = ServicoPartida.de(localPartida);
			AdaptadorPartidaLocal hostLocal = new AdaptadorPartidaLocal(localServico, "J1", Runnable::run);
			AdaptadorPartidaLocal guestLocal = new AdaptadorPartidaLocal(localServico, "J2", Runnable::run);

			assertResultadoEquivalente(hostLocal.executar(IntencaoJogo.escolherNavio(TipoNavio.ESCUNA)),
					hostRemoto.executar(IntencaoJogo.escolherNavio(TipoNavio.ESCUNA)));
			assertResultadoEquivalente(guestLocal.executar(IntencaoJogo.escolherNavio(TipoNavio.CARAVELA)),
					guestRemoto.executar(IntencaoJogo.escolherNavio(TipoNavio.CARAVELA)));
			assertResultadoEquivalente(hostLocal.executar(IntencaoJogo.mover("Z01")),
					hostRemoto.executar(IntencaoJogo.mover("Z01")));
			aguardarVisao(hostRemoto, visao -> visao.preparacao()
					.map(VisaoPreparacao::publica)
					.flatMap(publica -> publica.getBoolean("revelada")).orElse(false)
					&& "MAR".equals(visao.visaoPublica().paraJson().getObject("posicoes")
							.flatMap(posicoes -> posicoes.getObject("J1"))
							.flatMap(posicao -> posicao.getString("local")).orElse("")), 3000);
			aguardarVisao(guestRemoto, visao -> visao.preparacao()
					.map(VisaoPreparacao::publica)
					.flatMap(publica -> publica.getBoolean("revelada")).orElse(false)
					&& "MAR".equals(visao.visaoPublica().paraJson().getObject("posicoes")
							.flatMap(posicoes -> posicoes.getObject("J1"))
							.flatMap(posicao -> posicao.getString("local")).orElse("")), 3000);
			assertEquals(localPartida.posicaoNavio("J1"), PosicaoNavio.noMar("Z01"));
			assertEquals(localPartida.posicaoNavio("J1"),
					cenario.servidor.partida().posicaoNavio(cenario.hostId()));
			assertEquals(semVersao(localPartida.visaoPublicaPara("J1").paraJson()),
					semVersao(hostRemoto.visao().orElseThrow().visaoPublica().paraJson()),
					"visão pública local e remota devem ser idênticas exceto pelo contador interno de versão");
			assertEquals(cenario.guestId(), guestRemoto.jogadorId(),
					"a identidade da porta vem sempre do cliente autenticado");

			PosicaoNavio posicaoGuestAntes = cenario.servidor.partida().posicaoNavio(cenario.guestId());
			RegraJogoException localForaDoTurno = assertThrows(RegraJogoException.class,
					() -> guestLocal.executar(IntencaoJogo.mover("Z01")));
			RegraJogoException remotoForaDoTurno = assertThrows(RegraJogoException.class,
					() -> guestRemoto.executar(IntencaoJogo.mover("Z01")));
			assertEquals(RegraJogoException.FORA_DO_TURNO, localForaDoTurno.codigo());
			assertEquals(localForaDoTurno.codigo(), remotoForaDoTurno.codigo());
			assertEquals(posicaoGuestAntes, cenario.servidor.partida().posicaoNavio(cenario.guestId()),
					"cliente não aplica estado local nem altera o servidor quando recusado");

			String segredoHost = "SEGREDO_HOST_REMOTO";
			cenario.servidor.partida().definirEstadoPrivado(cenario.hostId(), AdaptadorProtocoloJson.paraNucleo(
					JsonObject.builder().put("segredo", segredoHost).build()));
			cenario.servidor.partida().definirDecisaoPendente("D-REMOTA", cenario.hostId(),
					"Decisão secreta remota", List.of("A", "B"));
			cenario.servidor.publicarEstadoPartida();
			aguardarVisao(hostRemoto, visao -> visao.decisaoPendente().isPresent()
					&& visao.paraDocumento().toString().contains(segredoHost), 3000);
			aguardarVisao(guestRemoto, visao -> visao.visaoPublica().paraJson()
					.getString("aguardandoDecisaoDe")
					.map(cenario.hostId()::equals)
					.orElse(false), 3000);
			VisaoJogador visaoHost = hostRemoto.visao().orElseThrow();
			VisaoJogador visaoGuest = guestRemoto.visao().orElseThrow();
			assertEquals(semVersao(visaoHost.visaoPublica().paraJson()),
					semVersao(visaoGuest.visaoPublica().paraJson()),
					"visões públicas do host e do guest devem ser idênticas exceto pelo contador interno de versão");
			assertTrue(visaoHost.decisaoPendente().isPresent());
			assertTrue(visaoGuest.decisaoPendente().isEmpty());
			assertFalse(visaoGuest.paraDocumento().toString().contains(segredoHost));
			assertFalse(visaoGuest.paraDocumento().toString().contains("Decisão secreta remota"));
			assertThrows(IllegalArgumentException.class, () -> visaoGuest.paraJogador(cenario.hostId()));

			JsonObject payloadHostFalso = AdaptadorProtocoloJson.paraHost(
					cenario.servidor.servico().visaoPara(cenario.hostId()));
			cenario.guestBus.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P-CONTRATO",
					cenario.hostId(), 0, payloadHostFalso));
			dormir(50);
			assertFalse(guestRemoto.visao().orElseThrow().paraDocumento().toString().contains(segredoHost),
					"envelope endereçado a outra identidade é descartado");
			hostRemoto.close();
			guestRemoto.close();
		}
	}

	@Test
	void entregaNaThreadInjetadaECancelamentoECicloDeVidaRemovemOuvinte() throws Exception {
		ExecutorService entrega = Executors.newSingleThreadExecutor(roda -> {
			Thread thread = new Thread(roda, "entrega-porta-teste");
			thread.setDaemon(true);
			return thread;
		});
		try (Cenario cenario = new Cenario("P-LISTENER")) {
			int ouvintesAntes = cenario.hostBus.quantidadeOuvintes();
			AdaptadorPartidaRemota porta = new AdaptadorPartidaRemota(cenario.host, cenario.hostBus, entrega,
					5000);
			assertEquals(ouvintesAntes + 1, cenario.hostBus.quantidadeOuvintes());
			CountDownLatch resultados = new CountDownLatch(1);
			List<String> threads = new CopyOnWriteArrayList<>();
			List<ResultadoJogo> recebidos = new CopyOnWriteArrayList<>();
			OuvintePartida ouvinte = new OuvintePartida() {
				@Override
				public void aoReceberResultado(ResultadoJogo resultado) {
					threads.add(Thread.currentThread().getName());
					recebidos.add(resultado);
					resultados.countDown();
				}
			};
			Assinatura assinatura = porta.assinar(ouvinte);
			assertTrue(assinatura.ativa());
			assertTrue(porta.executar(IntencaoJogo.escolherNavio(TipoNavio.ESCUNA)).aplicado());
			assertTrue(resultados.await(3, TimeUnit.SECONDS));
			assertTrue(threads.stream().allMatch("entrega-porta-teste"::equals),
					"ouvintes devem ser chamados pela thread de entrega injetada: " + threads);
			assertEquals(1, recebidos.size());

			assinatura.cancelar();
			assertFalse(assinatura.ativa());
			porta.executar(IntencaoJogo.mover("Z01"));
			dormir(150);
			assertEquals(1, recebidos.size(), "assinatura cancelada não recebe novos eventos");

			porta.close();
			assertTrue(porta.fechada());
			assertEquals(ouvintesAntes, cenario.hostBus.quantidadeOuvintes(),
					"fechar a porta remove seu ouvinte do barramento");
			FalhaPortaException fechada = assertThrows(FalhaPortaException.class,
					() -> porta.executar(IntencaoJogo.passar()));
			assertEquals(FalhaPortaException.FECHADA, fechada.codigo());
			Assinatura tardia = porta.assinar(ouvinte);
			assertFalse(tardia.ativa());
		} finally {
			entrega.shutdownNow();
		}
	}

	@Test
	void estadoDeConexaoEReconexaoSaoExpostosPelaPortaComErroTipado() throws IOException {
		try (Cenario cenario = new Cenario("P-CONEXAO")) {
			AdaptadorPartidaRemota portaHospede = new AdaptadorPartidaRemota(cenario.guest,
					cenario.guestBus, Runnable::run, 5000);
			List<EstadoConexao> estados = new CopyOnWriteArrayList<>();
			portaHospede.assinar(new OuvintePartida() {
				@Override
				public void aoMudarConexao(EstadoConexao estado, String detalhe) {
					estados.add(estado);
				}
			});
			cenario.guest.desconectar();
			long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(3000);
			while (System.nanoTime() < prazo && !estados.contains(EstadoConexao.DESCONECTADO)
					&& !estados.contains(EstadoConexao.ERRO)) {
				dormir(10);
			}
			assertTrue(estados.contains(EstadoConexao.DESCONECTADO) || estados.contains(EstadoConexao.ERRO),
					"mudança de conexão deve chegar tipada: " + estados);
			FalhaPortaException semConexao = assertThrows(FalhaPortaException.class,
					() -> portaHospede.executar(IntencaoJogo.passar()));
			assertEquals(FalhaPortaException.SEM_CONEXAO, semConexao.codigo());
			String tokenAntes = cenario.guest.tokenReconexao();
			cenario.guest.reconectar();
			assertEquals("J2", cenario.guest.idJogador());
			assertEquals(cenario.guestId(), cenario.guest.idJogador());
			assertEquals(tokenAntes, cenario.guest.tokenReconexao());
			assertEquals("J2", portaHospede.jogadorId());
			portaHospede.close();
		}
	}
}
