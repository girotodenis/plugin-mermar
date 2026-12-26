package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.network.provedor.ConfiguracaoProvedorRede;
import com.dsg.nexusmod.network.provedor.ConfiguracaoPublicacao;
import com.dsg.nexusmod.network.provedor.GatewayWebSocket;
import com.dsg.nexusmod.network.provedor.ProvedorRedeTcp;

/** Fluxo do Mermar pelo provedor genérico usando o caminho WebSocket/gateway. */
class FluxoRedeWebSocketAdapterTest {

	@Test
	void convidadoEntraPeloGatewayWebSocketDoProvedor() throws Exception {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		ProvedorRedeTcp provedor = new ProvedorRedeTcp(
				new ConfiguracaoProvedorRede(3000, 500, 3000,
						new ConfiguracaoPublicacao(false, "", 2000, "")),
				Runnable::run);
		RedeFase14Fixture.Coletor hostBus = new RedeFase14Fixture.Coletor();
		RedeFase14Fixture.Coletor guestBus = new RedeFase14Fixture.Coletor();
		try (ServidorPartida servidor = new ServidorPartida(provedor, "P-WS", "Sala WS", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new RedeFase14Fixture.AleatoriedadeNeutra(), 0, ModoCapitaes.SORTEIO_DIRETO,
				false, null);
				GatewayWebSocket gateway = new GatewayWebSocket(servidor.portaLocal())) {
			servidor.iniciar();
			BarramentoRede hostBarramento = new BarramentoRede(Runnable::run);
			hostBarramento.adicionarOuvinte(hostBus);
			ClientePartida host = new ClientePartida(provedor, "127.0.0.1", servidor.portaLocal(), configuracao,
					hostBarramento);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			BarramentoRede guestBarramento = new BarramentoRede(Runnable::run);
			guestBarramento.adicionarOuvinte(guestBus);
			ClientePartida convidado = new ClientePartida(provedor, "ws://127.0.0.1:" + gateway.porta(), 443,
					configuracao, guestBarramento);
			try {
				convidado.conectar("Convidado");
				assertEquals("J2", convidado.idJogador());
				assertTrue(convidado.conectado());
				convidado.marcarPronto(true);
				hostBus.aguardarSala(sala -> sala.participantes().size() == 2
						&& sala.participante("J2") != null && sala.participante("J2").pronto(), 5000);
				host.iniciarPartida();
				guestBus.aguardarPartida(payload -> payload.getObject("sala").isPresent(), 5000);
				assertEquals(Sala.Estado.INICIADA, servidor.salaSnapshot().estado());
			} finally {
				convidado.fechar();
				host.fechar();
			}
		} finally {
			provedor.fechar();
		}
	}
}
