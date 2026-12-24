package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Partida;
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
