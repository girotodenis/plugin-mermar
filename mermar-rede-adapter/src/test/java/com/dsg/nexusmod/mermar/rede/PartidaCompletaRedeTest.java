package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.RedeFase14Fixture.Coletor;

class PartidaCompletaRedeTest {

	@Test
	void partidaCompletaDaSalaAoResultadoEmRede() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-14-1", "Sala Fase 14", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new RedeFase14Fixture.AleatoriedadeNeutra())) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();

			hostBus.aguardarSala(sala -> sala.participantes().size() == 2, 3000);
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& sala.participante(guestId).pronto(), 3000);

			host.iniciarPartida();
			JsonObject hostEscolha = hostBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
			JsonObject guestEscolha = guestBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
			assertFalse(RedeFase14Fixture.preparacaoPublica(hostEscolha).contains("capitaes"));
			assertFalse(RedeFase14Fixture.preparacaoPublica(guestEscolha).contains("navios"));
			String capitaoHost = RedeFase14Fixture.preparacaoPrivada(hostEscolha).getObject("capitao")
					.flatMap(capitao -> capitao.getString("id")).orElse("");
			String capitaoGuest = RedeFase14Fixture.preparacaoPrivada(guestEscolha).getObject("capitao")
					.flatMap(capitao -> capitao.getString("id")).orElse("");
			assertFalse(capitaoHost.isBlank());
			assertFalse(capitaoGuest.isBlank());
			assertFalse(capitaoHost.equals(capitaoGuest));
			assertFalse(guestEscolha.toString().contains(capitaoHost));
			assertFalse(hostEscolha.toString().contains(capitaoGuest));

			host.escolherNavio(TipoNavio.ESCUNA);
			guest.escolherNavio(TipoNavio.CARAVELA);
			JsonObject hostRevelado = hostBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			JsonObject guestRevelado = guestBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			JsonObject publicaRevelada = RedeFase14Fixture.preparacaoPublica(hostRevelado);
			assertEquals(hostId, publicaRevelada.getString("primeiroJogador").orElse(""));
			assertTrue(publicaRevelada.getObject("capitaes").orElseThrow().contains(hostId));
			assertTrue(hostRevelado.toString().contains(capitaoHost));
			assertTrue(hostRevelado.toString().contains(capitaoGuest));
			JsonObject estadoInicial = RedeFase14Fixture.publica(hostRevelado);
			assertEquals(1, estadoInicial.getNumber("rodada").map(BigDecimal::intValue).orElse(0));
			assertEquals(hostId, estadoInicial.getString("jogadorAtivo").orElse(""));
			assertEquals(3, estadoInicial.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0));
			assertEquals("PORTO", RedeFase14Fixture.posicao(estadoInicial, hostId).getString("local").orElse(""));
			hostBus.limpar();
			guestBus.limpar();

			host.mover("Z01", "");
			RedeFase14Fixture.publica(hostBus.aguardarPartida(payload -> "MAR".equals(
					RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), hostId)
							.getString("local").orElse(""))
					&& RedeFase14Fixture.publica(payload).getNumber("acoesRestantes")
							.map(numero -> numero.intValue() == 2).orElse(false), 3000));
			guestBus.aguardarPartida(payload -> "MAR".equals(
					RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), hostId)
							.getString("local").orElse("")), 3000);

			host.passar();
			JsonObject vezGuest = RedeFase14Fixture.publica(guestBus.aguardarPartida(payload -> guestId.equals(
					RedeFase14Fixture.publica(payload).getString("jogadorAtivo").orElse("")), 3000));
			assertEquals(3, vezGuest.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0));

			guest.mover("Z02", "");
			guestBus.aguardarPartida(payload -> "MAR".equals(
					RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), guestId)
							.getString("local").orElse(""))
					&& RedeFase14Fixture.publica(payload).getNumber("acoesRestantes")
							.map(numero -> numero.intValue() == 2).orElse(false), 3000);
			guest.passar();
			JsonObject segundaRodada = RedeFase14Fixture.publica(hostBus.aguardarPartida(
					payload -> RedeFase14Fixture.publica(payload).getNumber("rodada")
							.map(numero -> numero.intValue() == 2).orElse(false)
							&& hostId.equals(RedeFase14Fixture.publica(payload)
									.getString("jogadorAtivo").orElse("")), 3000));
			assertEquals(2, segundaRodada.getNumber("rodada").orElseThrow().intValue());
			assertTrue(RedeFase14Fixture.contemEvento(hostBus.aguardarPartida(
					payload -> RedeFase14Fixture.contemEvento(payload, Partida.ACAO_MOVER)
							&& RedeFase14Fixture.contemEvento(payload, Partida.ACAO_PASSAR), 3000),
					Partida.ACAO_MOVER));

			Partida partida = servidor.partida();
			partida.tabuleiro().adicionarGloria(hostId, 5);
			partida.anunciarEnterroOuro(hostId, 100);
			servidor.publicarEstadoPartida();
			JsonObject guestAntesDaDeclaracao = guestBus.aguardarPartida(
					payload -> RedeFase14Fixture.contemEvento(payload, "ENTERRO_OURO"), 3000);
			assertEquals(0, RedeFase14Fixture.visaoPrivada(guestAntesDaDeclaracao).getObject("recursos")
					.flatMap(recursos -> recursos.getNumber("ouroEnterrado"))
					.map(BigDecimal::intValue).orElse(-1));
			assertTrue(RedeFase14Fixture.publica(guestAntesDaDeclaracao).getObject("resultado").isEmpty());
			JsonObject anonimo = guestAntesDaDeclaracao.getArray("eventos").orElseThrow().values().stream()
					.filter(valor -> valor instanceof JsonObject)
					.map(valor -> (JsonObject) valor)
					.filter(evento -> "ENTERRO_OURO".equals(evento.getString("acao").orElse("")))
					.findFirst().orElseThrow();
			assertTrue(anonimo.getString("detalhe").orElse("").contains("quantia não revelada"));

			host.declararVitoria();
			JsonObject hostDeclaracao = hostBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("declaracaoVitoria").isPresent(), 3000);
			JsonObject guestDeclaracao = guestBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("declaracaoVitoria").isPresent(), 3000);
			JsonObject declaracao = RedeFase14Fixture.publica(hostDeclaracao).getObject("declaracaoVitoria")
					.orElseThrow();
			assertEquals(hostId, declaracao.getString("jogador").orElse(""));
			assertEquals(10, declaracao.getNumber("pontosTotais").orElseThrow().intValue());
			assertTrue(RedeFase14Fixture.publica(guestDeclaracao).getObject("resultado").isEmpty());
			assertEquals("EM_ANDAMENTO", RedeFase14Fixture.publica(hostDeclaracao)
					.getString("estado").orElse(""));

			host.passar();
			hostBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse("")), 3000);
			guest.passar();
			JsonObject hostResultado = hostBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("resultado").isPresent(), 3000);
			JsonObject guestResultado = guestBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("resultado").isPresent(), 3000);
			for (JsonObject payload : List.of(hostResultado, guestResultado)) {
				JsonObject publica = RedeFase14Fixture.publica(payload);
				assertEquals("ENCERRADA", publica.getString("estado").orElse(""));
				JsonObject resultado = publica.getObject("resultado").orElseThrow();
				assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA,
						resultado.getString("condicaoEncerramento").orElse(""));
				assertEquals("NENHUM", resultado.getString("desempate").orElse(""));
				assertEquals(hostId, resultado.getString("vencedor").orElse(""));
				JsonObject pontuacaoHost = pontuacoes(resultado).get(hostId);
				assertEquals(5, pontuacaoHost.getNumber("gloriaPublica").orElseThrow().intValue());
				assertEquals(100, pontuacaoHost.getNumber("ouroEnterrado").orElseThrow().intValue());
				assertEquals(5, pontuacaoHost.getNumber("pontosSecretos").orElseThrow().intValue());
				assertEquals(10, pontuacaoHost.getNumber("pontosTotais").orElseThrow().intValue());
			}

			int eventosFinais = servidor.partida().totalEventos();
			hostBus.limpar();
			host.passar();
			JsonObject erro = hostBus.aguardarErro(envelope -> RegraJogoException.PARTIDA_ENCERRADA
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(RegraJogoException.PARTIDA_ENCERRADA, erro.getString("codigo").orElse(""));
			assertEquals(eventosFinais, servidor.partida().totalEventos());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void partidaCompletaEncerraPorAusenciaDeEventoNoInicioDaSegundaRodada() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-14-7", "Sala Fase 14 Eventos", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new RedeFase14Fixture.AleatoriedadeNeutra())) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();

			hostBus.aguardarSala(sala -> sala.participantes().size() == 2, 3000);
			guest.marcarPronto(true);
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& sala.participante(guestId).pronto(), 3000);
			host.iniciarPartida();
			hostBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
			guestBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
			host.escolherNavio(TipoNavio.ESCUNA);
			guest.escolherNavio(TipoNavio.CARAVELA);
			hostBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			guestBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			hostBus.limpar();
			guestBus.limpar();

			Partida partida = servidor.partida();
			assertTrue(partida.rodadaAtual() != null && partida.rodadaAtual().numero() == 1);
			while (partida.preparacao().comprarCarta(TipoCarta.EVENTO).isPresent()) {
				// esgota o baralho de eventos para a próxima rodada encerrar por regra
			}

			host.mover("Z01", "");
			hostBus.aguardarPartida(payload -> "MAR".equals(
					RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), hostId)
							.getString("local").orElse("")), 3000);
			host.passar();
			hostBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse("")), 3000);
			guest.passar();

			JsonObject hostResultado = hostBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("resultado").isPresent(), 3000);
			JsonObject guestResultado = guestBus.aguardarPartida(payload -> RedeFase14Fixture.publica(payload)
					.getObject("resultado").isPresent(), 3000);
			for (JsonObject payload : List.of(hostResultado, guestResultado)) {
				JsonObject publica = RedeFase14Fixture.publica(payload);
				assertEquals("ENCERRADA", publica.getString("estado").orElse(""));
				JsonObject resultado = publica.getObject("resultado").orElseThrow();
				assertEquals("SEM_CARTA_EVENTO", resultado.getString("condicaoEncerramento").orElse(""));
				assertEquals("SEM_CARTA_EVENTO", resultado.getString("motivoEncerramento").orElse(""));
				assertEquals("VENCEDORES_CONJUNTOS", resultado.getString("desempate").orElse(""));
				assertTrue(resultado.getArray("vencedores").orElseThrow().toString().contains(hostId));
				assertTrue(resultado.getArray("vencedores").orElseThrow().toString().contains(guestId));
			}
			assertTrue(servidor.partida().encerrada());
			int eventosFinais = servidor.partida().totalEventos();
			guestBus.limpar();
			guest.passar();
			guestBus.aguardarErro(envelope -> RegraJogoException.PARTIDA_ENCERRADA
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(eventosFinais, servidor.partida().totalEventos());

			host.fechar();
			guest.fechar();
		}
	}

	private static Map<String, JsonObject> pontuacoes(JsonObject resultado) {
		Map<String, JsonObject> porJogador = new java.util.LinkedHashMap<>();
		for (JsonValue valor : resultado.getArray("pontuacoes").orElseThrow().values()) {
			JsonObject pontuacao = (JsonObject) valor;
			porJogador.put(pontuacao.getString("jogador").orElse(""), pontuacao);
		}
		return porJogador;
	}
}
