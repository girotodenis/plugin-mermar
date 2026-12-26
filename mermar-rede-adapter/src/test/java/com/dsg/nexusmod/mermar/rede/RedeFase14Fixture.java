package com.dsg.nexusmod.mermar.rede;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Apoio determinístico da validação de rede da fase 14, sem conteúdo oficial. */
final class RedeFase14Fixture {

	private RedeFase14Fixture() {
	}

	static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// ordem preservada para que J1 receba o capitão/porto de teste 01
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	static final class Coletor implements BarramentoRede.Ouvinte {

		private final List<Envelope> envelopes = new CopyOnWriteArrayList<>();
		private final List<BarramentoRede.EstadoConexao> estados = new CopyOnWriteArrayList<>();
		private final List<String> detalhesEstado = new CopyOnWriteArrayList<>();

		@Override
		public void aoReceber(Envelope envelope) {
			envelopes.add(envelope);
		}

		@Override
		public void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
			estados.add(estado);
			detalhesEstado.add(detalhe);
		}

		void limpar() {
			envelopes.clear();
		}

		boolean aguardarEstado(BarramentoRede.EstadoConexao estado, long timeoutMs) {
			long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
			while (System.nanoTime() < prazo) {
				if (!estados.isEmpty() && estados.get(estados.size() - 1) == estado) {
					return true;
				}
				dormir(10);
			}
			return false;
		}

		Envelope aguardar(TipoMensagem tipo, Predicate<Envelope> condicao, long timeoutMs) {
			long prazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
			while (System.nanoTime() < prazo) {
				for (Envelope envelope : envelopes) {
					if (envelope.tipo() == tipo && condicao.test(envelope)) {
						return envelope;
					}
				}
				dormir(10);
			}
			throw new AssertionError("Tempo esgotado aguardando " + tipo + "; recebidos=" + envelopes);
		}

		JsonObject aguardarPartida(Predicate<JsonObject> condicao, long timeoutMs) {
			return aguardar(TipoMensagem.ESTADO_PARTIDA, envelope -> condicao.test(envelope.payload()), timeoutMs)
					.payload();
		}

		JsonObject aguardarErro(Predicate<Envelope> condicao, long timeoutMs) {
			return aguardar(TipoMensagem.ERRO, condicao, timeoutMs).payload();
		}

		SalaSnapshot aguardarSala(Predicate<SalaSnapshot> condicao, long timeoutMs) {
			Envelope envelope = aguardar(TipoMensagem.ESTADO_SALA,
					evento -> condicao.test(AdaptadorProtocoloJson.salaSnapshotDeHost(evento.payload())), timeoutMs);
			return AdaptadorProtocoloJson.salaSnapshotDeHost(envelope.payload());
		}
	}

	private static void dormir(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new AssertionError("Interrompido durante a espera da rede", e);
		}
	}

	static ConfiguracaoRede configuracao() {
		return new ConfiguracaoRede(0, 2, 2, false, 2000, 10_000, 30_000);
	}

	static ClientePartida novoCliente(int porta, ConfiguracaoRede configuracao, Coletor coletor) {
		BarramentoRede barramento = new BarramentoRede(Runnable::run);
		barramento.adicionarOuvinte(coletor);
		return new ClientePartida("127.0.0.1", porta, configuracao, barramento);
	}

	static Catalogo catalogoTeste() {
		ClassLoader base = RedeFase14Fixture.class.getClassLoader();
		ClassLoader comCapitaesDeTeste = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return new ByteArrayInputStream(CAPITAES_TESTE.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comCapitaesDeTeste);
	}

	private static final String CAPITAES_TESTE = capitaesTeste();

	private static String capitaesTeste() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo tipo=\"CAPITAO\" quantidade-oficial=\"16\" data-placeholder=\"false\">\n");
		for (int i = 1; i <= 16; i++) {
			sb.append("\t<item id=\"CAP-14-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase14\">\n");
			sb.append("\t\t<nome>Capitão Teste 14-").append(String.format("%02d", i)).append("</nome>\n");
			sb.append("\t\t<nacionalidade>ESPANHA</nacionalidade>\n");
			sb.append("\t\t<porto-origem>P").append(String.format("%02d", i)).append("</porto-origem>\n");
			sb.append("\t\t<pericias navegacao=\"2\" rastrear=\"2\" lideranca=\"2\" influencia=\"2\" />\n");
			sb.append("\t\t<habilidade-especial>Habilidade de teste</habilidade-especial>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	static JsonObject publica(JsonObject payload) {
		return payload.getObject("visaoPublica")
				.orElseThrow(() -> new AssertionError("payload sem visão pública: " + payload));
	}

	static JsonObject preparacaoPublica(JsonObject payload) {
		return payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.orElseThrow(() -> new AssertionError("payload sem preparação pública: " + payload));
	}

	static JsonObject preparacaoPrivada(JsonObject payload) {
		return payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("privada"))
				.orElseThrow(() -> new AssertionError("payload sem preparação privada: " + payload));
	}

	static JsonObject visaoPrivada(JsonObject payload) {
		return payload.getObject("visaoPrivada")
				.orElseThrow(() -> new AssertionError("payload sem visão privada: " + payload));
	}

	static JsonObject posicao(JsonObject visaoPublica, String jogadorId) {
		return visaoPublica.getObject("posicoes").orElseThrow().getObject(jogadorId)
				.orElseThrow(() -> new AssertionError("posição ausente para " + jogadorId + ": " + visaoPublica));
	}

	static JsonObject decisaoPendente(JsonObject payload) {
		return payload.getObject("decisaoPendente").orElse(null);
	}

	static boolean preparacaoRevelada(JsonObject payload) {
		return payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.flatMap(publica -> publica.getBoolean("revelada"))
				.orElse(false);
	}

	static boolean emEscolhaSecreta(JsonObject payload) {
		return payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.flatMap(publica -> publica.getBoolean("revelada"))
				.map(revelada -> !revelada)
				.orElse(false);
	}

	static boolean contemEvento(JsonObject payload, String acao) {
		JsonArray eventos = payload.getArray("eventos").orElse(null);
		if (eventos == null) {
			return false;
		}
		for (JsonValue valor : eventos.values()) {
			if (valor instanceof JsonObject objeto && acao.equals(objeto.getString("acao").orElse(""))) {
				return true;
			}
		}
		return false;
	}
}
