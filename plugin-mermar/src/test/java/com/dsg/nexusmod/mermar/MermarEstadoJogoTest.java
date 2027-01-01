package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.SimplePluginScope;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsService;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MermarEstadoJogoTest {

	@Test
	void estadoCarregaCatalogoConsolidadoEConteudoCompleto() {
		Catalogo catalogo = CatalogoXml.carregar();
		MermarEstadoJogo estado = new MermarEstadoJogo(catalogo);

		assertSame(catalogo, estado.catalogo());
		assertTrue(estado.conteudoCompleto());
		assertNotNull(estado.rede());
		assertFalse(estado.rede().ativa());
		estado.encerrar();
		assertFalse(estado.rede().ativa());
	}

	@Test
	void configuracaoDeRedeCarregaIntervaloProvisorioDoRecurso() {
		ConfiguracaoRede configuracao = ConfiguracaoRede.carregar();

		assertEquals(45213, configuracao.portaPadrao());
		assertTrue(configuracao.limiteMinimoJogadores() >= 1);
		assertTrue(configuracao.limiteMaximoJogadores() >= configuracao.limiteMinimoJogadores());
		assertFalse(configuracao.intervaloConfirmado());
		assertTrue(configuracao.intervaloHeartbeatMs() < configuracao.timeoutInatividadeMs());
	}

	@Test
	void cacheGuardaUltimoEstadoAutorizadoEConexaoELimpaEmEncerrar() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				barramento);
		JsonObject sala = JsonObject.builder()
				.put("id", "SALA-1")
				.put("nome", "Sala Teste")
				.put("estado", "INICIADA")
				.put("limiteMinimo", BigDecimal.valueOf(2))
				.put("limiteMaximo", BigDecimal.valueOf(5))
				.put("intervaloConfirmado", false)
				.put("anfitriao", "J1")
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("nome", "Ana").put("anfitriao", true)
								.put("pronto", true).put("conectado", true).build(),
						JsonObject.builder().put("id", "J2").put("nome", "Bruno").put("anfitriao", false)
								.put("pronto", true).put("conectado", true).build()))
				.build();
		JsonObject partida = JsonObject.builder().put("visaoPublica", JsonObject.empty())
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build()).build();

		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-1", "J1", 1, sala));
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2, partida));
		barramento.publicarEstado(BarramentoRede.EstadoConexao.CONECTADO, "Conectado ao anfitrião");

		assertEquals("SALA-1", estado.ultimoEstadoSala().id());
		assertNotNull(estado.ultimoEstadoPartida());
		assertEquals(EstadoConexao.CONECTADO, estado.ultimoEstadoConexao());
		assertEquals("Conectado ao anfitrião", estado.ultimoDetalheConexao());
		assertTrue(estado.partidaAtiva());

		estado.encerrar();
		assertNull(estado.ultimoEstadoSala());
		assertNull(estado.ultimoEstadoPartida());
		assertEquals(EstadoConexao.DESCONECTADO, estado.ultimoEstadoConexao());
		assertEquals("", estado.ultimoDetalheConexao());
		assertFalse(estado.partidaAtiva());

		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-2", "J1", 3,
				JsonObject.builder().put("id", "SALA-2").build()));
		assertNull(estado.ultimoEstadoSala(), "ouvinte de cache deve ser removido em encerrar()");
	}

	@Test
	void limparCacheRemoveEstadoDePartidaSalaEConexao() {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				barramento);
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_SALA, "SALA-1", "J1", 1,
				JsonObject.builder()
				.put("id", "SALA-1")
				.put("nome", "Sala Teste")
				.put("estado", "INICIADA")
				.put("limiteMinimo", BigDecimal.valueOf(2))
				.put("limiteMaximo", BigDecimal.valueOf(5))
				.put("intervaloConfirmado", false)
				.put("anfitriao", "J1")
				.put("participantes", JsonArray.of(
						JsonObject.builder().put("id", "J1").put("nome", "Ana").put("anfitriao", true)
								.put("pronto", true).put("conectado", true).build(),
						JsonObject.builder().put("id", "J2").put("nome", "Bruno").put("anfitriao", false)
								.put("pronto", true).put("conectado", true).build()))
				.build()));
		barramento.publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 2,
				JsonObject.builder().put("visaoPublica", JsonObject.empty())
						.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build()).build()));

		estado.limparCache();

		assertNull(estado.ultimoEstadoSala());
		assertNull(estado.ultimoEstadoPartida());
		assertFalse(estado.partidaAtiva());
		estado.encerrar();
	}

	@Test
	void publicacaoDoPluginPreservaEstadoCriadoPeloProviderDuranteCarregamento() {
		SimplePluginScope escopo = new SimplePluginScope("mermar");
		PluginServices services = (PluginServices) Proxy.newProxyInstance(
				getClass().getClassLoader(), new Class<?>[] { PluginServices.class },
				(proxy, method, args) -> "scope".equals(method.getName()) ? escopo : null);

		MermarEstadoJogo criadoPeloProvider = MermarEstadoJogo.obter(services);
		MermarEstadoJogo estadoDoPlugin = new MermarEstadoJogo(CatalogoXml.carregar());

		MermarEstadoJogo publicado = MermarEstadoJogo.publicarNaSessao(services, estadoDoPlugin);

		assertSame(criadoPeloProvider, publicado,
				"o estado já usado pelo provider não pode ser substituído pelo estado do plugin");
		assertSame(criadoPeloProvider, MermarEstadoJogo.obter(services));
		criadoPeloProvider.encerrar();
		escopo.close();
	}

	@Test
	void modoCapitaesLeConfiguracaoGlobalSemCache() {
		SimplePluginScope escopo = new SimplePluginScope("mermar");
		Map<String, String> valores = new HashMap<>();
		SettingsService settings = new SettingsService() {
			@Override
			public String get(String pluginId, String key, String defaultValue) {
				return valores.getOrDefault(pluginId + ":" + key, defaultValue);
			}

			@Override
			public void set(String pluginId, String key, String value) {
				valores.put(pluginId + ":" + key, value);
			}

			@Override
			public Map<String, String> getAll(String pluginId) {
				return Map.of();
			}

			@Override
			public void register(SettingsContributor contributor) {
			}

			@Override
			public List<SettingsContributor> getContributors() {
				return List.of();
			}
		};
		PluginServices services = (PluginServices) Proxy.newProxyInstance(
				getClass().getClassLoader(), new Class<?>[] { PluginServices.class }, (proxy, method, args) -> {
					if ("scope".equals(method.getName())) {
						return escopo;
					}
					if ("settings".equals(method.getName())) {
						return settings;
					}
					return null;
				});

		MermarEstadoJogo estado = MermarEstadoJogo.obter(services);
		assertEquals(ModoCapitaes.LOTE_ESCOLHA, estado.modoCapitaes(),
				"padrão sem configuração é seleção manual");
		valores.put("mermar:preparacao.capitaesPorLote", "true");
		assertEquals(ModoCapitaes.LOTE_ESCOLHA, estado.modoCapitaes(),
				"alteração na configuração vale sem recarregar o plugin");
		valores.put("mermar:preparacao.capitaesPorLote", "false");
		assertEquals(ModoCapitaes.SORTEIO_DIRETO, estado.modoCapitaes());
		assertFalse(estado.mapa2dAtivo(), "mapa 2D começa desligado (isométrico é o padrão)");
		valores.put("mermar:visualizacao.mapa2D", "true");
		assertFalse(estado.mapa2dAtivo(), "mapa 2D exige modo teste ativo");
		valores.put("mermar:rede.quantidadeJogadoresTeste", "1");
		assertTrue(estado.modoTesteAtivo());
		assertTrue(estado.mapa2dAtivo(), "mapa 2D fica ativo com modo teste e opção marcada");
		valores.put("mermar:visualizacao.mapa2D", "false");
		assertFalse(estado.mapa2dAtivo(), "sem a opção marcada o tabuleiro isométrico é usado");
		valores.put("mermar:rede.quantidadeJogadoresTeste", "0");
		assertFalse(estado.modoTesteAtivo());
		assertTrue(estado.barraAcoesJogadorAtiva(), "barra de ações começa ativa por padrão");
		valores.put("mermar:visualizacao.barraAcoesJogador", "false");
		assertFalse(estado.barraAcoesJogadorAtiva());
		valores.put("mermar:visualizacao.barraAcoesJogador", "true");
		assertTrue(estado.barraAcoesJogadorAtiva());
		assertEquals(0, estado.quantidadeJogadoresTeste());
		for (int quantidade = 0; quantidade <= 4; quantidade++) {
			valores.put("mermar:rede.quantidadeJogadoresTeste", String.valueOf(quantidade));
			assertEquals(quantidade, estado.quantidadeJogadoresTeste());
		}
		for (String invalido : List.of("-1", "5", "true", "", "1.5")) {
			valores.put("mermar:rede.quantidadeJogadoresTeste", invalido);
			assertThrows(IllegalArgumentException.class, estado::quantidadeJogadoresTeste);
		}
		assertTrue(estado.rolagemDadosAnimacao());
		valores.put("mermar:dados.rolagemAnimacao", "false");
		assertFalse(estado.rolagemDadosAnimacao());
		valores.put("mermar:dados.rolagemAnimacao", "true");
		assertTrue(estado.rolagemDadosAnimacao());
		estado.encerrar();
		escopo.close();
	}

	@Test
	void mapa2dFicaDesligadoSemSettingsOuComExcecao() {
		SimplePluginScope escopo = new SimplePluginScope("mermar");
		PluginServices semSettings = (PluginServices) Proxy.newProxyInstance(
				getClass().getClassLoader(), new Class<?>[] { PluginServices.class }, (proxy, method, args) -> {
					if ("scope".equals(method.getName())) {
						return escopo;
					}
					return null;
				});
		MermarEstadoJogo estado = MermarEstadoJogo.obter(semSettings);
		assertFalse(estado.mapa2dAtivo(), "sem settings mantém o tabuleiro isométrico");
		assertFalse(estado.modoTesteAtivo(), "sem settings o modo teste fica desligado");
		assertTrue(estado.barraAcoesJogadorAtiva(), "sem settings mantém a barra ativa por padrão");

		PluginServices falhaSettings = (PluginServices) Proxy.newProxyInstance(
				getClass().getClassLoader(), new Class<?>[] { PluginServices.class }, (proxy, method, args) -> {
					if ("scope".equals(method.getName())) {
						return escopo;
					}
					if ("settings".equals(method.getName())) {
						throw new IllegalStateException("settings indisponível");
					}
					return null;
				});
		MermarEstadoJogo estadoComFalha = MermarEstadoJogo.obter(falhaSettings);
		assertSame(estado, estadoComFalha);
		assertFalse(estadoComFalha.mapa2dAtivo(),
				"exceção ao ler settings mantém o tabuleiro isométrico");
		assertTrue(estadoComFalha.barraAcoesJogadorAtiva(),
				"exceção ao ler settings mantém a barra ativa por padrão");
		estado.encerrar();
		escopo.close();
	}
}
