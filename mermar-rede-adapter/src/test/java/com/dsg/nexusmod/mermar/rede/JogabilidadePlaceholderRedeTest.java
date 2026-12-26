package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.RedeFase14Fixture.Coletor;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class JogabilidadePlaceholderRedeTest {

	@Test
	void capitaoPortoEMovimentoFuncionamComCatalogoPlaceholder() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = new ServidorPartida("P-14-8", "Sala Jogavel", "Anfitriao", 0,
				configuracao, new BarramentoRede(Runnable::run), CatalogoXml.carregarProvisorio(),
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
			JsonObject hostRevelado = hostBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			guestBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
			JsonObject posicaoInicial = RedeFase14Fixture.posicao(
					RedeFase14Fixture.publica(hostRevelado), hostId);
			String portoInicial = posicaoInicial.getString("porto").orElse("");
			String zonaInicial = posicaoInicial.getString("zona").orElse("");
			assertTrue(portoInicial.matches("P\\d{2}"), "porto placeholder válido para jogar: " + portoInicial);
			assertEquals("PORTO", posicaoInicial.getString("local").orElse(""));
			hostBus.limpar();
			guestBus.limpar();

			host.acaoPorto();
			JsonObject portoAberto = hostBus.aguardarPartida(payload -> portoInicial.equals(payload
					.getObject("visaoPrivada").flatMap(privada -> privada.getObject("porto"))
					.flatMap(porto -> porto.getString("porto")).orElse("")), 3000);
			assertEquals(2, RedeFase14Fixture.publica(portoAberto).getNumber("acoesRestantes")
					.map(BigDecimal::intValue).orElse(0));

			host.acaoPorto(JsonObject.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
					.build());
			hostBus.aguardarPartida(payload -> payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getObject("porto"))
					.flatMap(porto -> porto.getBoolean("compraEmAndamento")).orElse(false), 3000);
			JsonObject compra = AdaptadorProtocoloJson.paraHost(servidor.partida().visaoPara(hostId));
			assertTrue(compra.toString().contains("oferta"));
			JsonArray oferta = compra.getObject("visaoPrivada").orElseThrow().getObject("porto")
					.orElseThrow().getArray("oferta").orElseThrow();
			assertTrue(oferta.size() > 0);

			host.mover(zonaInicial, "");
			hostBus.aguardarPartida(payload -> "MAR".equals(RedeFase14Fixture.posicao(
					RedeFase14Fixture.publica(payload), hostId).getString("local").orElse("")), 3000);
			String zonaVizinha = servidor.partida().tabuleiro().zona(zonaInicial).adjacentes().get(0);
			host.mover(zonaVizinha, "");
			JsonObject aposMovimento = hostBus.aguardarPartida(payload -> zonaVizinha.equals(RedeFase14Fixture
					.posicao(RedeFase14Fixture.publica(payload), hostId).getString("zona").orElse("")), 3000);
			assertEquals(3, RedeFase14Fixture.publica(aposMovimento).getNumber("acoesRestantes")
					.map(BigDecimal::intValue).orElse(-1));
			assertEquals(guestId, RedeFase14Fixture.publica(aposMovimento)
					.getString("jogadorAtivo").orElse(""));

			host.fechar();
			guest.fechar();
		}
	}
}
