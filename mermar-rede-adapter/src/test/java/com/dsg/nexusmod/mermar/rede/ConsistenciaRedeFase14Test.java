package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.RedeFase14Fixture.Coletor;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.ProvedorRede;

class ConsistenciaRedeFase14Test {

	private static ServidorPartida servidor(String id, ConfiguracaoRede configuracao) throws IOException {
		ServidorPartida servidor = new ServidorPartida(id, "Sala Consistencia", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run), RedeFase14Fixture.catalogoTeste(),
				new RedeFase14Fixture.AleatoriedadeNeutra());
		servidor.iniciar();
		return servidor;
	}

	private static JsonObject iniciarComPreparacaoRevelada(ServidorPartida servidor, ClientePartida host,
			ClientePartida guest, Coletor hostBus, Coletor guestBus) throws IOException {
		guest.marcarPronto(true);
		hostBus.aguardarSala(sala -> sala.participantes().size() == 2
				&& sala.participante(guest.idJogador()).pronto(), 3000);
		host.iniciarPartida();
		hostBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
		guestBus.aguardarPartida(RedeFase14Fixture::emEscolhaSecreta, 3000);
		host.escolherNavio(TipoNavio.ESCUNA);
		guest.escolherNavio(TipoNavio.CARAVELA);
		hostBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
		JsonObject revelada = guestBus.aguardarPartida(RedeFase14Fixture::preparacaoRevelada, 3000);
		hostBus.limpar();
		guestBus.limpar();
		return revelada;
	}

	private static void definirEstado(Partida partida, String jogadorId, JsonObject extras) {
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson atual = partida.estadoPrivado(jogadorId);
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.Builder builder =
				com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		if (extras != null) {
			com.dsg.nexusmod.mermar.dominio.json.ObjetoJson extra =
					AdaptadorProtocoloJson.paraNucleo(extras);
			for (String chave : extra.keys()) {
				builder.put(chave, extra.get(chave));
			}
		}
		partida.definirEstadoPrivado(jogadorId, builder.build());
	}

	private static void definirDanoCanhoes(Partida partida, String jogadorId, int dano) {
		definirEstado(partida, jogadorId, JsonObject.builder()
				.put("danos", JsonObject.builder()
						.put("canhoes", BigDecimal.valueOf(dano))
						.build())
				.build());
	}

	private static JsonObject aguardarDecisaoRede(Coletor bus, Partida partida) {
		Partida.DecisaoPendente atual = partida.decisaoPendente();
		assertNotNull(atual, "esperava decisão pendente na partida");
		JsonObject payload = bus.aguardarPartida(visao -> {
			JsonObject decisao = RedeFase14Fixture.decisaoPendente(visao);
			return decisao != null && atual.id().equals(decisao.getString("id").orElse(""));
		}, 3000);
		return RedeFase14Fixture.decisaoPendente(payload);
	}

	private static JsonObject resolverDecisaoRede(ClientePartida cliente, Coletor bus, String id, String opcao,
			List<Integer> dados) throws IOException {
		Envelope envelope = dados == null ? cliente.resolverDecisao(id, opcao)
				: cliente.resolverDecisao(id, opcao, dados);
		Envelope resultado = bus.aguardar(TipoMensagem.RESULTADO_COMANDO,
				evento -> evento.payload().getNumber("sequencia")
						.map(numero -> numero.longValue() == envelope.sequencia()).orElse(false)
						&& evento.payload().getBoolean("aplicado").orElse(false), 3000);
		return resultado.payload();
	}

	@Test
	void reconexaoDuranteTurnoRestauraVisaoEAcaoNaoDuplicada() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-2", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			host.passar();
			hostBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse("")), 3000);

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			assertEquals(guestId, servidor.partida().jogadorAtivo());
			assertEquals(3, servidor.partida().acoesRestantes());
			int eventosAntes = servidor.partida().totalEventos();

			hostBus.limpar();
			host.passar();
			JsonObject foraDoTurno = hostBus.aguardarErro(envelope -> RegraJogoException.FORA_DO_TURNO
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(RegraJogoException.FORA_DO_TURNO, foraDoTurno.getString("codigo").orElse(""));
			assertEquals(eventosAntes, servidor.partida().totalEventos());

			guestBus.limpar();
			guest.reconectar();
			guestBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse(""))
					&& RedeFase14Fixture.publica(payload).getNumber("acoesRestantes")
							.map(numero -> numero.intValue() == 3).orElse(false)
					&& "PORTO".equals(RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), guestId)
							.getString("local").orElse(""))
					&& RedeFase14Fixture.visaoPrivada(payload).getObject("recursos").isPresent(), 3000);

			Envelope movimento = guest.mover("Z02", "");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == movimento.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			guestBus.aguardarPartida(payload -> "MAR".equals(
					RedeFase14Fixture.posicao(RedeFase14Fixture.publica(payload), guestId)
							.getString("local").orElse(""))
					&& RedeFase14Fixture.publica(payload).getNumber("acoesRestantes")
							.map(numero -> numero.intValue() == 2).orElse(false), 3000);
			int eventosAposMovimento = servidor.partida().totalEventos();
			assertEquals(eventosAntes + 1, eventosAposMovimento);
			assertEquals(2, servidor.partida().acoesRestantes());

			guest.reenviar(movimento);
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == movimento.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("duplicado").orElse(false)
							&& !envelope.payload().getBoolean("aplicado").orElse(true), 3000);
			assertEquals(eventosAposMovimento, servidor.partida().totalEventos());
			assertEquals(2, servidor.partida().acoesRestantes());
			assertEquals(movimento.sequencia(), servidor.partida().ultimaSequencia(guestId));

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void reconexaoDuranteReacaoRestauraDecisaoSemAvancarNemDuplicar() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-3", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			servidor.definirDecisaoPendente("REACAO-14", guestId, "Reagir ao ataque", List.of("ACEITAR", "RECUSAR"));
			JsonObject decisaoGuest = RedeFase14Fixture.decisaoPendente(guestBus.aguardarPartida(
					payload -> RedeFase14Fixture.decisaoPendente(payload) != null
							&& "REACAO-14".equals(RedeFase14Fixture.decisaoPendente(payload)
									.getString("id").orElse("")), 3000));
			assertEquals(guestId, decisaoGuest.getString("jogador").orElse(""));
			JsonObject visaoHost = hostBus.aguardarPartida(payload -> guestId.equals(
					payload.getString("aguardandoJogador").orElse("")), 3000);
			assertNull(RedeFase14Fixture.decisaoPendente(visaoHost));
			assertFalse(visaoHost.toString().contains("Reagir ao ataque"));
			int eventosAntes = servidor.partida().totalEventos();

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			assertNotNull(servidor.partida().decisaoPendente());
			assertEquals("REACAO-14", servidor.partida().decisaoPendente().id());
			assertEquals(guestId, servidor.partida().decisaoPendente().jogadorId());
			assertEquals(eventosAntes, servidor.partida().totalEventos());

			guestBus.limpar();
			guest.reconectar();
			JsonObject reconectado = guestBus.aguardarPartida(payload -> RedeFase14Fixture
					.decisaoPendente(payload) != null
					&& "REACAO-14".equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse("")), 3000);
			assertTrue(RedeFase14Fixture.decisaoPendente(reconectado).toString().contains("Reagir ao ataque"));

			Envelope resposta = guest.resolverDecisao("REACAO-14", "ACEITAR");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == resposta.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			guestBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) == null
					&& payload.getString("aguardandoJogador").orElse("").isEmpty(), 3000);
			assertNull(servidor.partida().decisaoPendente());
			assertEquals(eventosAntes + 1, servidor.partida().totalEventos());

			guest.reenviar(resposta);
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == resposta.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("duplicado").orElse(false)
							&& !envelope.payload().getBoolean("aplicado").orElse(true), 3000);
			assertEquals(eventosAntes + 1, servidor.partida().totalEventos());
			assertEquals(resposta.sequencia(), servidor.partida().ultimaSequencia(guestId));

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void reconexaoDuranteCombateNaoRerrolaNemDuplicaDeclaracao() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-4", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			servidor.partida().iniciarCombateNaval(hostId, guestId);
			servidor.publicarEstadoPartida();
			JsonObject decisaoHost = RedeFase14Fixture.decisaoPendente(hostBus.aguardarPartida(
					payload -> RedeFase14Fixture.decisaoPendente(payload) != null
							&& RedeFase14Fixture.decisaoPendente(payload).getString("id").orElse("")
									.startsWith("COMBATE_DECLARACAO_"), 3000));
			String idDeclaracaoHost = decisaoHost.getString("id").orElse("");
			assertEquals(hostId, decisaoHost.getString("jogador").orElse(""));
			assertTrue(decisaoHost.toString().contains("ATIRAR"));
			JsonObject visaoGuest = guestBus.aguardarPartida(payload -> hostId.equals(
					payload.getString("aguardandoJogador").orElse("")), 3000);
			assertNull(RedeFase14Fixture.decisaoPendente(visaoGuest));
			assertTrue(RedeFase14Fixture.publica(visaoGuest).getBoolean("emCombate").orElse(false));
			assertTrue(servidor.partida().testesPericia().isEmpty());

			host.desconectar();
			guestBus.aguardarSala(sala -> sala.participante(hostId) != null
					&& !sala.participante(hostId).conectado(), 3000);
			assertEquals(idDeclaracaoHost, servidor.partida().decisaoPendente().id());
			assertTrue(servidor.partida().testesPericia().isEmpty());

			hostBus.limpar();
			host.reconectar();
			hostBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) != null
					&& idDeclaracaoHost.equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse(""))
					&& RedeFase14Fixture.publica(payload).getBoolean("emCombate").orElse(false), 3000);
			assertTrue(servidor.partida().testesPericia().isEmpty(), "reconexão não rerrola dados");

			Envelope declaracaoHost = host.resolverDecisao(idDeclaracaoHost, "ATIRAR");
			hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == declaracaoHost.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			hostBus.aguardarPartida(payload -> guestId.equals(payload.getString("aguardandoJogador")
					.orElse("")), 3000);
			String idDeclaracaoGuest = servidor.partida().decisaoPendente().id();
			assertEquals(guestId, servidor.partida().decisaoPendente().jogadorId());
			assertTrue(servidor.partida().testesPericia().isEmpty());

			host.reenviar(declaracaoHost);
			hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == declaracaoHost.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("duplicado").orElse(false)
							&& !envelope.payload().getBoolean("aplicado").orElse(true), 3000);
			assertEquals(idDeclaracaoGuest, servidor.partida().decisaoPendente().id());
			assertTrue(servidor.partida().testesPericia().isEmpty());

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			guestBus.limpar();
			guest.reconectar();
			guestBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) != null
					&& idDeclaracaoGuest.equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse(""))
					&& RedeFase14Fixture.publica(payload).getBoolean("emCombate").orElse(false), 3000);
			assertTrue(servidor.partida().testesPericia().isEmpty());

			Envelope declaracaoGuest = guest.resolverDecisao(idDeclaracaoGuest, "ATIRAR");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == declaracaoGuest.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			assertEquals(2, servidor.partida().testesPericia().size());
			int testesAposResolucao = servidor.partida().testesPericia().size();

			guest.reenviar(declaracaoGuest);
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == declaracaoGuest.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("duplicado").orElse(false)
							&& !envelope.payload().getBoolean("aplicado").orElse(true), 3000);
			assertEquals(testesAposResolucao, servidor.partida().testesPericia().size(),
					"declaração repetida não rerrola dados");

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void selecaoParcialDeDadosDeGanchosPelaRedeEConservadaNaReconexao() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-10", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			servidor.partida().preparacao().substituirNavio(hostId,
					new Navio("NAVIO-" + hostId, TipoNavio.ESCUNA, 5, 2, 5, 1, 4, false));
			servidor.partida().preparacao().substituirNavio(guestId,
					new Navio("NAVIO-" + guestId, TipoNavio.CARAVELA, 5, 4, 5, 1, 2, false));
			definirEstado(servidor.partida(), hostId, JsonObject.builder()
					.put("armasEspeciais", JsonArray.ofStrings(List.of("ARMA-GANCHOS")))
					.build());
			// Rodada 1 sem impactos: canhões danificados impedem tiros; são reativados antes da rodada 2,
			// quando ATIRAR passa a exigir canhões ativos.
			definirDanoCanhoes(servidor.partida(), hostId, 1);
			definirDanoCanhoes(servidor.partida(), guestId, 1);
			servidor.partida().iniciarCombateNaval(hostId, guestId);
			servidor.publicarEstadoPartida();

			JsonObject hostDeclara = aguardarDecisaoRede(hostBus, servidor.partida());
			assertEquals(hostId, hostDeclara.getString("jogador").orElse(""));
			resolverDecisaoRede(host, hostBus, hostDeclara.getString("id").orElse(""), "ATIRAR", null);
			JsonObject guestDeclara = aguardarDecisaoRede(guestBus, servidor.partida());
			assertEquals(guestId, guestDeclara.getString("jogador").orElse(""));
			resolverDecisaoRede(guest, guestBus, guestDeclara.getString("id").orElse(""), "ATIRAR", null);
			definirDanoCanhoes(servidor.partida(), hostId, 0);
			definirDanoCanhoes(servidor.partida(), guestId, 0);

			JsonObject hostRodada2 = aguardarDecisaoRede(hostBus, servidor.partida());
			resolverDecisaoRede(host, hostBus, hostRodada2.getString("id").orElse(""), "ABORDAR", null);
			JsonObject guestRodada2 = aguardarDecisaoRede(guestBus, servidor.partida());
			resolverDecisaoRede(guest, guestBus, guestRodada2.getString("id").orElse(""), "ATIRAR", null);

			JsonObject ganchos = aguardarDecisaoRede(hostBus, servidor.partida());
			String idGanchos = ganchos.getString("id").orElse("");
			assertTrue(idGanchos.startsWith("COMBATE_GANCHOS_"), "esperava janela de ganchos: " + idGanchos);
			JsonArray dados = ganchos.getArray("dadosSelecionaveis").orElseThrow();
			assertTrue(dados.size() >= 2, "host deve ter ao menos dois dados de Navegação no fixture");
			int indice = ((JsonNumber) dados.get(0)).value().intValue();

			host.desconectar();
			guestBus.aguardarSala(sala -> sala.participante(hostId) != null
					&& !sala.participante(hostId).conectado(), 3000);
			assertEquals(idGanchos, servidor.partida().decisaoPendente().id());
			hostBus.limpar();
			host.reconectar();
			JsonObject reconectado = aguardarDecisaoRede(hostBus, servidor.partida());
			assertEquals(idGanchos, reconectado.getString("id").orElse(""));
			assertEquals(dados, reconectado.getArray("dadosSelecionaveis").orElseThrow(),
					"seleção de dados é preservada na reconexão");

			JsonObject resultado = resolverDecisaoRede(host, hostBus, idGanchos, Partida.OPCAO_USAR_GANCHOS,
					List.of(indice));
			JsonObject interno = resultado.getObject("resultado").orElseThrow();
			JsonArray dadosEnviados = interno.getArray("dados").orElseThrow();
			assertEquals(1, dadosEnviados.size());
			assertEquals(indice, ((JsonNumber) dadosEnviados.get(0)).value().intValue());
			assertTrue(servidor.partida().armasEspeciais(hostId).isEmpty(),
					"ganchos são consumidos ao repetir o subconjunto escolhido");

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void saqueComSelecaoItemAItemPelaRedeFicaRestritoAVisaoPrivada() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-11", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			Partida partida = servidor.partida();
			definirEstado(partida, guestId, JsonObject.builder()
					.put("tripulacaoAtual", BigDecimal.ZERO)
					.put("ouro", BigDecimal.valueOf(7))
					.put("carga", JsonArray.of(AdaptadorProtocoloJson.paraHost(new Carga("CARGA-01", "ACUCAR").paraJson()),
							AdaptadorProtocoloJson.paraHost(new Carga("CARGA-02", "RUM").paraJson())))
					.build());
			hostBus.limpar();
			guestBus.limpar();
			partida.iniciarCombateTripulacaoEntreJogadores(hostId, guestId);
			servidor.publicarEstadoPartida();

			JsonObject visaoHost = hostBus.aguardarPartida(payload -> RedeFase14Fixture.visaoPrivada(payload)
					.getObject("saquePendente").isPresent(), 3000);
			JsonObject saque = RedeFase14Fixture.visaoPrivada(visaoHost).getObject("saquePendente").orElseThrow();
			assertEquals(2, saque.getArray("cargas").orElseThrow().size());
			JsonObject visaoGuest = guestBus.aguardarPartida(payload -> true, 3000);
			assertTrue(RedeFase14Fixture.visaoPrivada(visaoGuest).getObject("saquePendente").isEmpty());
			assertFalse(RedeFase14Fixture.publica(visaoGuest).toString().contains("saquePendente"));
			assertFalse(RedeFase14Fixture.publica(visaoHost).toString().contains("saquePendente"));

			int ouroAntes = partida.ouro(hostId);
			Envelope comando = host.enviarComando(JsonObject.builder()
					.put("acao", Partida.ACAO_APLICAR_SAQUE)
					.put("modo", "SELECAO")
					.put("ouro", BigDecimal.valueOf(3))
					.put("cargas", JsonArray.ofStrings(List.of("CARGA-02")))
					.build());
			hostBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					evento -> evento.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == comando.sequencia()).orElse(false)
							&& evento.payload().getBoolean("aplicado").orElse(false), 3000);
			assertEquals(ouroAntes + 3, partida.ouro(hostId));
			assertTrue(partida.carga(hostId).stream().anyMatch(carga -> carga.id().equals("CARGA-02")));
			assertTrue(partida.saquePendente(hostId).isEmpty());
			assertEquals(0, partida.ouro(guestId));
			assertTrue(partida.carga(guestId).isEmpty());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void visaoAutorizadaDaRedeForneceAlvosEArmasParaSelecaoGuiada() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-12", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);
			Partida partida = servidor.partida();
			String zonaHost = RedeFase14Fixture.posicao(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara(hostId)), hostId)
					.getString("zona").orElse("");
			assertTrue(zonaHost.matches("Z\\d{2}"), "zona inicial do anfitrião deve ser válida: " + zonaHost);
			partida.inserirNpc(new Npc("NPC-GUIADO", "Capitão Guiado", CategoriaNpc.PIRATA,
					Nacao.DESCONHECIDA, TipoNavio.ESCUNA, new Pericias(2, 2, 2, 0), zonaHost, false));
			definirEstado(partida, hostId, JsonObject.builder()
					.put("armasEspeciais", JsonArray.ofStrings(List.of("ARMA-GUIADA")))
					.build());
			servidor.publicarEstadoPartida();

			JsonObject payload = hostBus.aguardarPartida(visao -> RedeFase14Fixture.visaoPrivada(visao)
					.getObject("recursos").flatMap(recursos -> recursos.getArray("armasEspeciais"))
					.map(armas -> armas.size() > 0).orElse(false), 3000);
			JsonObject publica = RedeFase14Fixture.publica(payload);
			assertNotNull(publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(hostId))
					.orElse(null), "posição pública para alvo de jogador");
			assertTrue(publica.getArray("npcs").orElse(JsonArray.empty()).values().stream()
					.anyMatch(valor -> valor instanceof JsonObject npc
							&& "NPC-GUIADO".equals(npc.getString("id").orElse(""))
							&& zonaHost.equals(npc.getString("zona").orElse(""))),
					"NPC da zona atual deve estar na visão pública para seleção guiada");
			assertTrue(publica.getArray("mercadoresPorZona").orElse(JsonArray.empty()).values().stream()
					.anyMatch(valor -> valor instanceof JsonObject mercador
							&& zonaHost.equals(mercador.getString("zona").orElse(""))),
					"ficha de mercador da zona deve estar na visão pública");
			JsonObject privada = RedeFase14Fixture.visaoPrivada(payload);
			assertTrue(privada.getObject("recursos").orElse(JsonObject.empty())
					.getArray("armasEspeciais").orElse(JsonArray.empty()).toString().contains("ARMA-GUIADA"),
					"armas especiais possuídas ficam na visão privada do destinatário");
			assertFalse(publica.toString().contains("ARMA-GUIADA"), "armas privadas não vazam na visão pública");

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void desconexaoDoControladorNpcSuspendeDecisaoEReconexaoRestaura() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-9", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			Npc npc = new Npc("NPC-PI", "Capitão PI", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
					new Pericias(2, 2, 2, 0), "Z01", false);
			servidor.partida().inserirNpc(npc);
			servidor.partida().iniciarCombateNaval(npc.id(), hostId);
			servidor.publicarEstadoPartida();
			assertEquals(guestId, servidor.partida().controleNpc(npc.id()).orElseThrow().controladorId());
			JsonObject decisao = RedeFase14Fixture.decisaoPendente(guestBus.aguardarPartida(
					payload -> RedeFase14Fixture.decisaoPendente(payload) != null
							&& RedeFase14Fixture.decisaoPendente(payload).getString("id").orElse("")
									.startsWith("COMBATE_DECLARACAO_"), 3000));
			String idDecisao = decisao.getString("id").orElse("");

			guest.desconectar();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			assertTrue(servidor.partida().controleNpc(npc.id()).orElseThrow().controladorDesconectado());
			assertEquals(idDecisao, servidor.partida().decisaoPendente().id());

			guestBus.limpar();
			guest.reconectar();
			assertFalse(servidor.partida().controleNpc(npc.id()).orElseThrow().controladorDesconectado());
			guestBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) != null
					&& idDecisao.equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse("")), 3000);

			Envelope resposta = guest.resolverDecisao(idDecisao, "ATIRAR");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == resposta.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			assertEquals(hostId, servidor.partida().decisaoPendente().jogadorId());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void perdaDoAnfitriaoEncerraConexaoSemMigracaoNemReconexao() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		ServidorPartida servidor = servidor("P-14-5", configuracao);
		ClientePartida host = null;
		ClientePartida guest = null;
		try {
			host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			servidor.close();
			assertTrue(servidor.estaFechado());
			assertTrue(guestBus.aguardarEstado(BarramentoRede.EstadoConexao.DESCONECTADO, 3000));
			assertFalse(guest.conectado());
			assertThrows(FalhaConexaoException.class, guest::reconectar);
			assertFalse(guest.conectado());
		} finally {
			servidor.close();
			if (host != null) {
				host.fechar();
			}
			if (guest != null) {
				guest.fechar();
			}
		}
	}

	@Test
	void abandonoMantemAssentoEDecisaoAguardandoEAceitaRetornoComIdentidade() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		try (ServidorPartida servidor = servidor("P-14-6", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, guestBus);
			guest.conectar("Convidado");
			String hostId = host.idJogador();
			String guestId = guest.idJogador();
			String guestToken = guest.tokenReconexao();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);

			servidor.definirDecisaoPendente("DEC-ABANDONO", guestId, "Decisão do convidado",
					List.of("A", "B"));
			guestBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) != null
					&& "DEC-ABANDONO".equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse("")), 3000);
			int eventosAntes = servidor.partida().totalEventos();

			guest.sair();
			hostBus.aguardarSala(sala -> sala.participante(guestId) != null
					&& !sala.participante(guestId).conectado(), 3000);
			SalaSnapshot sala = servidor.salaSnapshot();
			assertEquals(2, sala.participantes().size());
			assertNotNull(sala.participante(guestId));
			assertEquals(List.of(hostId, guestId), servidor.sala().idsParticipantes());
			assertEquals("DEC-ABANDONO", servidor.partida().decisaoPendente().id());
			assertEquals(guestId, servidor.partida().decisaoPendente().jogadorId());
			assertEquals(eventosAntes, servidor.partida().totalEventos());

			host.enviarComando(JsonObject.builder()
					.put("acao", Partida.ACAO_RESOLVER_DECISAO)
					.put("decisaoId", "DEC-ABANDONO")
					.put("opcao", "A")
					.build());
			JsonObject recusa = hostBus.aguardarErro(envelope -> RegraJogoException.AGUARDANDO_DECISAO
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(RegraJogoException.AGUARDANDO_DECISAO, recusa.getString("codigo").orElse(""));
			assertEquals(eventosAntes, servidor.partida().totalEventos());

			guestBus.limpar();
			guest.reconectar();
			assertEquals(guestId, guest.idJogador());
			assertEquals(guestToken, guest.tokenReconexao());
			guestBus.aguardarPartida(payload -> RedeFase14Fixture.decisaoPendente(payload) != null
					&& "DEC-ABANDONO".equals(RedeFase14Fixture.decisaoPendente(payload)
							.getString("id").orElse(""))
					&& payload.getObject("sala").map(AdaptadorProtocoloJson::salaSnapshotDeHost)
							.map(estado -> estado.participante(guestId) != null
									&& estado.participante(guestId).conectado())
							.orElse(false), 3000);

			Envelope resposta = guest.resolverDecisao("DEC-ABANDONO", "A");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == resposta.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			assertNull(servidor.partida().decisaoPendente());
			assertEquals(eventosAntes + 1, servidor.partida().totalEventos());
			assertEquals(2, servidor.salaSnapshot().participantes().size());

			guest.fechar();
			host.fechar();
		}
	}

	private static ClientePartida novoClienteComProvedor(ProvedorRede provedor, int porta,
			ConfiguracaoRede configuracao, Coletor coletor) {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		barramento.adicionarOuvinte(coletor);
		return new ClientePartida(provedor, "127.0.0.1", porta, configuracao, barramento);
	}

	private static void dormir(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new AssertionError("Interrompido durante a espera", e);
		}
	}

	@Test
	void falhaDeEnvioNaoConsomeSequenciaENaoBloqueiaAcoesSeguintes() throws Exception {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		ProvedorComFalhas provedor = new ProvedorComFalhas(ProvedorRedePadrao.novo());
		try (ServidorPartida servidor = servidor("P-14-SEQ1", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoClienteComProvedor(provedor, servidor.portaLocal(), configuracao,
					guestBus);
			guest.conectar("Convidado");
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);
			long sequenciaPreparacao = servidor.partida().ultimaSequencia(guestId);

			host.passar();
			hostBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse("")), 3000);

			provedor.falharEnvio.set(true);
			assertThrows(FalhaConexaoException.class, () -> guest.mover("Z02", ""));
			provedor.falharEnvio.set(false);
			assertEquals(sequenciaPreparacao, servidor.partida().ultimaSequencia(guestId),
					"envio falho não pode consumir sequência no anfitrião");

			guestBus.limpar();
			Envelope movimento = guest.mover("Z02", "");
			assertEquals(sequenciaPreparacao + 1, movimento.sequencia(),
					"próximo envio deve reutilizar a sequência devolvida pela falha");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == movimento.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			assertEquals(movimento.sequencia(), servidor.partida().ultimaSequencia(guestId));

			guest.fechar();
			host.fechar();
		} finally {
			provedor.fechar();
		}
	}

	@Test
	void comandoPerdidoNoTransitoEhCorrigidoPelaReconexaoComSequenciaDoAnfitriao() throws Exception {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		Coletor hostBus = new Coletor();
		Coletor guestBus = new Coletor();
		ProvedorComFalhas provedor = new ProvedorComFalhas(ProvedorRedePadrao.novo());
		try (ServidorPartida servidor = servidor("P-14-SEQ2", configuracao)) {
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, hostBus);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = novoClienteComProvedor(provedor, servidor.portaLocal(), configuracao,
					guestBus);
			guest.conectar("Convidado");
			String guestId = guest.idJogador();
			iniciarComPreparacaoRevelada(servidor, host, guest, hostBus, guestBus);
			long sequenciaPreparacao = servidor.partida().ultimaSequencia(guestId);

			host.passar();
			hostBus.aguardarPartida(payload -> guestId.equals(RedeFase14Fixture.publica(payload)
					.getString("jogadorAtivo").orElse("")), 3000);

			provedor.descartarProximo.set(true);
			Envelope perdido = guest.mover("Z02", "");
			assertEquals(sequenciaPreparacao + 1, perdido.sequencia());
			dormir(200);
			assertEquals(sequenciaPreparacao, servidor.partida().ultimaSequencia(guestId),
					"comando perdido no trânsito não pode chegar ao anfitrião");

			guestBus.limpar();
			guest.mover("Z02", "");
			JsonObject erro = guestBus.aguardarErro(envelope -> RegraJogoException.FORA_DE_ORDEM
					.equals(envelope.payload().getString("codigo").orElse("")), 3000);
			assertEquals(RegraJogoException.FORA_DE_ORDEM, erro.getString("codigo").orElse(""));

			guestBus.limpar();
			guest.desconectar();
			guest.reconectar();
			Envelope retomado = guest.mover("Z02", "");
			assertEquals(sequenciaPreparacao + 1, retomado.sequencia(),
					"reconexão deve realinhar a sequência local à última aceita pelo anfitrião");
			guestBus.aguardar(TipoMensagem.RESULTADO_COMANDO,
					envelope -> envelope.payload().getNumber("sequencia")
							.map(numero -> numero.longValue() == retomado.sequencia()).orElse(false)
							&& envelope.payload().getBoolean("aplicado").orElse(false), 3000);
			assertEquals(retomado.sequencia(), servidor.partida().ultimaSequencia(guestId));

			guest.fechar();
			host.fechar();
		} finally {
			provedor.fechar();
		}
	}

	/** Provedor de teste: delega ao real e permite simular falha/perda de envio. */
	private static final class ProvedorComFalhas implements ProvedorRede {

		private final ProvedorRede delegado;
		private final AtomicBoolean falharEnvio = new AtomicBoolean();
		private final AtomicBoolean descartarProximo = new AtomicBoolean();

		private ProvedorComFalhas(ProvedorRede delegado) {
			this.delegado = delegado;
		}

		@Override
		public String idProvedor() {
			return delegado.idProvedor();
		}

		@Override
		public Set<CapacidadeRede> capacidades() throws FalhaRedeException {
			return delegado.capacidades();
		}

		@Override
		public com.dsg.nexusmod.network.SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
			return delegado.criarSala(opcoes);
		}

		@Override
		public com.dsg.nexusmod.network.SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
			return new SessaoComFalhas(delegado.entrar(opcoes), this);
		}

		@Override
		public void fechar() {
			delegado.fechar();
		}
	}

	private static final class SessaoComFalhas implements com.dsg.nexusmod.network.SessaoRede {

		private final com.dsg.nexusmod.network.SessaoRede delegado;
		private final ProvedorComFalhas provedor;

		private SessaoComFalhas(com.dsg.nexusmod.network.SessaoRede delegado, ProvedorComFalhas provedor) {
			this.delegado = delegado;
			this.provedor = provedor;
		}

		@Override
		public String id() {
			return delegado.id();
		}

		@Override
		public String idJogador() {
			return delegado.idJogador();
		}

		@Override
		public String idSala() {
			return delegado.idSala();
		}

		@Override
		public boolean anfitriao() {
			return delegado.anfitriao();
		}

		@Override
		public boolean conectada() {
			return delegado.conectada();
		}

		@Override
		public EstadoConexaoRede estadoConexao() {
			return delegado.estadoConexao();
		}

		@Override
		public Optional<EstadoSalaRede> sala() {
			return delegado.sala();
		}

		@Override
		public List<String> enderecosLocais() {
			return delegado.enderecosLocais();
		}

		@Override
		public int portaLocal() {
			return delegado.portaLocal();
		}

		@Override
		public AssinaturaRede assinar(OuvinteRede ouvinte) {
			return delegado.assinar(ouvinte);
		}

		@Override
		public void marcarPronto(boolean pronto) throws FalhaRedeException {
			delegado.marcarPronto(pronto);
		}

		@Override
		public void iniciar() throws FalhaRedeException {
			delegado.iniciar();
		}

		@Override
		public void enviar(MensagemRede mensagem) throws FalhaRedeException {
			if (provedor.falharEnvio.get()) {
				throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "falha simulada no envio");
			}
			if (provedor.descartarProximo.compareAndSet(true, false)) {
				return;
			}
			delegado.enviar(mensagem);
		}

		@Override
		public void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
			delegado.enviarPara(idJogadorDestino, mensagem);
		}

		@Override
		public void desconectar() throws FalhaRedeException {
			delegado.desconectar();
		}

		@Override
		public void reconectar() throws FalhaRedeException {
			delegado.reconectar();
		}

		@Override
		public void sair() throws FalhaRedeException {
			delegado.sair();
		}

		@Override
		public void fechar() {
			delegado.fechar();
		}

		@Override
		public java.util.concurrent.CompletableFuture<EnderecoPublico> publicar(String token) {
			return delegado.publicar(token);
		}

		@Override
		public void pararPublicacao() {
			delegado.pararPublicacao();
		}

		@Override
		public EnderecoPublico enderecoPublico() {
			return delegado.enderecoPublico();
		}

		@Override
		public EstadoPublicacao estadoPublicacao() {
			return delegado.estadoPublicacao();
		}
	}
}
