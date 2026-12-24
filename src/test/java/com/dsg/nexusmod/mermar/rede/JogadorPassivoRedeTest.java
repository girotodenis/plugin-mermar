package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.RedeFase14Fixture.Coletor;

class JogadorPassivoRedeTest {

	private static final class PrimeiroJogadorAutomatico implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// preserva a ordem para manter o cenário determinístico
		}

		@Override
		public int proximoInt(int limite) {
			return limite > 1 ? 1 : 0;
		}
	}

	@Test
	void criaDeZeroAQuatroJogadoresEValidaLimiteDaSala() throws IOException {
		ConfiguracaoRede config = new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000);
		for (int quantidade = 0; quantidade <= 4; quantidade++) {
			try (ServidorPartida servidor = new ServidorPartida("P-QTD", "Sala", "Host", 0,
					config, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
					new PrimeiroJogadorAutomatico(), quantidade, ModoCapitaes.SORTEIO_DIRETO, false)) {
				SalaSnapshot snapshot = servidor.salaSnapshot();
				assertEquals(quantidade + 1, snapshot.participantes().size());
				for (int numero = 2; numero < quantidade + 2; numero++) {
					SalaSnapshot.Participante jogador = snapshot.participante("J" + numero);
					assertNotNull(jogador);
					assertTrue(jogador.pronto());
					assertTrue(jogador.conectado());
					assertEquals("Jogador " + numero + " (automático)", jogador.nome());
				}
			}
		}
		for (int quantidade : List.of(-1, 5)) {
			assertThrows(IllegalArgumentException.class, () -> new ServidorPartida("P-INV", "Sala", "Host", 0,
					config, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
					new PrimeiroJogadorAutomatico(), quantidade, ModoCapitaes.SORTEIO_DIRETO, false));
		}
		ConfiguracaoRede salaMenor = new ConfiguracaoRede(0, 2, 3, false, 2000, 10_000, 30_000);
		assertThrows(IllegalArgumentException.class, () -> new ServidorPartida("P-LIM", "Sala", "Host", 0,
				salaMenor, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new PrimeiroJogadorAutomatico(), 3, ModoCapitaes.SORTEIO_DIRETO, false));
	}

	@Test
	void quatroJogadoresAutomaticosCompletamDraftPreparacaoETurnos() throws IOException {
		ConfiguracaoRede config = new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000);
		Coletor bus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-DRAFT-AUTO", "Sala", "Host", 0,
				config, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new PrimeiroJogadorAutomatico(), 4, ModoCapitaes.LOTE_ESCOLHA, true)) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), config, bus);
			host.conectar("Host", servidor.anfitriaoId(), servidor.anfitriaoToken());
			host.iniciarPartida();
			bus.aguardarPartida(payload -> servidor.partida() != null
					&& servidor.partida().preparacao().draftAtivo()
					&& servidor.partida().preparacao().draftConfirmadoPor("J5"), 3000);
			Preparacao prep = servidor.partida().preparacao();
			for (int numero = 2; numero <= 5; numero++) {
				assertTrue(prep.draftConfirmadoPor("J" + numero));
			}

			String primeira = prep.primeiraCartaDraft("J1").orElseThrow().id();
			host.enviarComando(JsonObject.builder().put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
					.put("capitao", primeira).build());
			bus.aguardarPartida(payload -> prep.draftAtivo() && prep.draftConfirmadoPor("J5")
					&& prep.maoDraft("J1").size() == 2, 3000);
			String segunda = prep.primeiraCartaDraft("J1").orElseThrow().id();
			host.enviarComando(JsonObject.builder().put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
					.put("capitao", segunda).build());
			bus.aguardarPartida(payload -> !prep.draftAtivo()
					&& prep.escolhaNavio("J5") == TipoNavio.ESCUNA, 3000);
			for (int numero = 2; numero <= 5; numero++) {
				assertEquals(TipoNavio.ESCUNA, prep.escolhaNavio("J" + numero));
				assertTrue(servidor.partida().ultimaSequencia("J" + numero) >= 3);
			}
			host.escolherCapitaoInicial(prep.loteDe("J1").get(0).id(), TipoNavio.ESCUNA);
			bus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			for (int numero = 2; numero <= 5; numero++) {
				String jogador = "J" + numero;
				servidor.definirDecisaoPendente("DEC-" + jogador, jogador, "Decisão de teste", List.of("A", "B"));
				servidor.processarJogadorPassivo();
				assertNull(servidor.partida().decisaoPendente());
				assertTrue(servidor.partida().eventos().stream().anyMatch(evento ->
						jogador.equals(evento.jogadorId()) && Partida.ACAO_RESOLVER_DECISAO.equals(evento.acao())));
			}
			host.passar();
			bus.aguardarPartida(payload -> servidor.partida().eventos().stream()
					.filter(evento -> Partida.ACAO_PASSAR.equals(evento.acao()))
					.map(Partida.Evento::jogadorId).distinct().count() == 5, 3000);
			host.fechar();
		}
	}

	@Test
	void convidadoRecebeIdentidadeDepoisDosJogadoresAutomaticos() throws IOException {
		ConfiguracaoRede config = new ConfiguracaoRede(0, 2, 5, false, 2000, 10_000, 30_000);
		try (ServidorPartida servidor = new ServidorPartida("P-CONVIDADO", "Sala", "Host", 0,
				config, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new PrimeiroJogadorAutomatico(), 2, ModoCapitaes.SORTEIO_DIRETO, false)) {
			servidor.iniciar();
			ClientePartida convidado = RedeFase14Fixture.novoCliente(servidor.portaLocal(), config, new Coletor());
			try {
				convidado.conectar("Convidado");
				assertEquals("J4", convidado.idJogador());
			} finally {
				convidado.fechar();
			}
		}
	}

	@Test
	void sessaoHospedaQuantidadeSolicitadaERejeitaQuantidadeInvalidaSemFecharSala() throws IOException {
		int porta;
		try (ServerSocket socket = new ServerSocket(0)) {
			porta = socket.getLocalPort();
		}
		ConfiguracaoRede config = new ConfiguracaoRede(porta, 2, 5, false, 2000, 10_000, 30_000);
		try (SessaoRede sessao = new SessaoRede(config, new BarramentoRede(Runnable::run),
				RedeFase14Fixture.catalogoTeste(), new PrimeiroJogadorAutomatico())) {
			sessao.hospedar("Sala", "Host", porta, 4, ModoCapitaes.LOTE_ESCOLHA, true);
			ServidorPartida servidor = sessao.servidor();
			assertEquals(5, servidor.salaSnapshot().participantes().size());
			assertThrows(FalhaConexaoException.class,
					() -> sessao.hospedar("Sala", "Host", porta, 5, ModoCapitaes.LOTE_ESCOLHA, true));
			assertEquals(servidor, sessao.servidor());
			assertTrue(sessao.ativa());
		}
	}

	@Test
	void modoTesteAdicionaJogadorAutomaticoQuePassaVezEResolveDecisoes() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-TESTE", "Sala Teste", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new PrimeiroJogadorAutomatico(), true)) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			String hostId = host.idJogador();

			SalaSnapshot sala = hostBus.aguardarSala(snapshot -> snapshot.estado() == Sala.Estado.AGUARDANDO
					&& snapshot.participantes().size() == 2
					&& snapshot.participante(ServidorPartida.ID_JOGADOR_PASSIVO) != null
					&& snapshot.participante(ServidorPartida.ID_JOGADOR_PASSIVO).pronto()
					&& snapshot.participante(ServidorPartida.ID_JOGADOR_PASSIVO).conectado(), 3000);
			assertEquals(2, sala.participantes().size());

			host.iniciarPartida();
			hostBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
			assertEquals(TipoNavio.ESCUNA,
					servidor.partida().preparacao().escolhaNavio(ServidorPartida.ID_JOGADOR_PASSIVO));
			assertEquals(List.of(hostId), servidor.partida().preparacao().jogadoresAguardando());

			host.escolherNavio(TipoNavio.ESCUNA);
			JsonObject estadoInicial = hostBus.aguardarPartida(payload -> {
				JsonObject publica = RedeFase14Fixture.publica(payload);
				return RedeFase14Fixture.preparacaoRevelada(payload)
						&& hostId.equals(publica.getString("jogadorAtivo").orElse(""))
						&& publica.getNumber("acoesRestantes").map(n -> n.intValue() == 3).orElse(false);
			}, 3000);
			assertEquals(1, RedeFase14Fixture.publica(estadoInicial).getNumber("rodada")
					.map(BigDecimal::intValue).orElse(0));
			assertTrue(servidor.partida().eventos().stream().anyMatch(evento ->
					ServidorPartida.ID_JOGADOR_PASSIVO.equals(evento.jogadorId())
							&& Partida.ACAO_PASSAR.equals(evento.acao())),
					"o jogador automático deve passar o turno quando for o primeiro jogador");

			host.mover("Z01", "");
			hostBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getNumber("acoesRestantes").map(n -> n.intValue() == 2).orElse(false), 3000);
			host.passar();
			JsonObject proximaRodada = hostBus.aguardarPartida(payload -> {
				JsonObject publica = RedeFase14Fixture.publica(payload);
				return publica.getNumber("rodada").map(n -> n.intValue() >= 2).orElse(false)
						&& hostId.equals(publica.getString("jogadorAtivo").orElse(""))
						&& publica.getNumber("acoesRestantes").map(n -> n.intValue() == 3).orElse(false);
			}, 3000);
			assertEquals(hostId, RedeFase14Fixture.publica(proximaRodada).getString("jogadorAtivo").orElse(""));

			servidor.definirDecisaoPendente("DEC-TESTE", ServidorPartida.ID_JOGADOR_PASSIVO,
					"Escolher opção de teste", List.of("A", "B"));
			assertNotNull(servidor.partida().decisaoPendente());
			servidor.processarJogadorPassivo();
			assertNull(servidor.partida().decisaoPendente());
			assertTrue(servidor.partida().eventos().stream().anyMatch(evento ->
					ServidorPartida.ID_JOGADOR_PASSIVO.equals(evento.jogadorId())
							&& Partida.ACAO_RESOLVER_DECISAO.equals(evento.acao())),
					"decisões pendentes do jogador automático devem ser resolvidas");

			host.fechar();
		}
	}
}
