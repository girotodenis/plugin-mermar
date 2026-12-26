package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 12 (saque, captura, morte, sucessão e aposentadoria). */
final class FixtureFase12 {

	private FixtureFase12() {
	}

	static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	static Catalogo catalogo(int quantidadeCapitaes) {
		ClassLoader base = FixtureFase12.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return stream(capitaesXml(quantidadeCapitaes));
				}
				if ("mermar/catalogos/cartas.xml".equals(name)) {
					return stream(cartasXml());
				}
				if ("mermar/catalogos/fichas.xml".equals(name)) {
					return stream(fichasXml());
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comFixtures);
	}

	private static InputStream stream(String xml) {
		return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
	}

	private static String capitaesXml(int quantidade) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo tipo=\"CAPITAO\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"false\">\n");
		for (int i = 1; i <= quantidade; i++) {
			sb.append("\t<item id=\"CAP-12-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<nome>Capitão Teste 12-").append(String.format("%02d", i)).append("</nome>\n");
			sb.append("\t\t<nacionalidade>").append(i == 2 ? "INGLATERRA" : "ESPANHA").append("</nacionalidade>\n");
			sb.append("\t\t<porto-origem>P").append(String.format("%02d", i)).append("</porto-origem>\n");
			sb.append("\t\t<pericias navegacao=\"2\" rastrear=\"2\" lideranca=\"2\" influencia=\"2\" />\n");
			sb.append("\t\t<habilidade-especial>Habilidade de teste</habilidade-especial>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static String cartasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase12\">\n");
		familiaSimples(sb, "EVENTO", 34);
		familiaGloria(sb);
		familiaMissoes(sb);
		familiaRumores(sb);
		familiaCarga(sb);
		familiaModificacao(sb);
		familiaSimples(sb, "ARMA_ESPECIAL", 12);
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static void familiaSimples(StringBuilder sb, String tipo, int quantidade) {
		sb.append("<familia tipo=\"").append(tipo).append("\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= quantidade; i++) {
			String id = "ARMA_ESPECIAL".equals(tipo) ? String.format("ARMA-%02d", i)
					: tipo + "-" + String.format("%02d", i);
			sb.append("\t<item id=\"").append(id).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] ").append(tipo).append(" ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			if ("ARMA_ESPECIAL".equals(tipo)) {
				String tipoArma = switch ((i - 1) % 3) {
					case 0 -> "GANCHOS";
					case 1 -> "TIROS_DE_CORRENTE";
					default -> "TIROS_DE_ESTILHACOS";
				};
				sb.append("\t\t<detalhes placeholder=\"true\" efeito=\"").append(tipoArma)
						.append("\" efeito-confirmado=\"false\" arma-tipo=\"").append(tipoArma).append("\" />\n");
			}
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaGloria(StringBuilder sb) {
		sb.append("<familia tipo=\"GLORIA\" quantidade-oficial=\"70\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 70; i++) {
			String detalhes = "<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" "
					+ "efeito-confirmado=\"true\" />";
			if (i == 7) {
				detalhes = "<detalhes placeholder=\"false\" local=\"P01\" especialista=\"MEDICO_DO_NAVIO\" "
						+ "efeito=\"MEDICO_NAVIO\" efeito-confirmado=\"false\" />";
			} else if (i == 10) {
				detalhes = "<detalhes placeholder=\"false\" local=\"P02\" especialista=\"OBSERVADOR\" "
						+ "efeito=\"OBSERVADOR\" efeito-confirmado=\"false\" />";
			}
			sb.append("\t<item id=\"GLORIA-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<texto>[fixture] Carta de glória ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t\t").append(detalhes).append("\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaMissoes(StringBuilder sb) {
		sb.append("<familia tipo=\"MISSAO\" quantidade-oficial=\"25\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 25; i++) {
			String porto = i == 1 ? "P01" : i == 2 ? "P02" : "P03";
			sb.append("\t<item id=\"MISSAO-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<texto>[fixture] Missão ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"false\" local=\"").append(porto)
					.append("\" pericia=\"INFLUENCIA\" conclusao=\"ACAO_PORTO\" local-conclusao=\"")
					.append(porto).append("\" recompensa-ouro=\"0\" efeito=\"MISSAO_PADRAO\" ")
					.append("efeito-confirmado=\"true\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaRumores(StringBuilder sb) {
		sb.append("<familia tipo=\"RUMOR\" quantidade-oficial=\"25\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 25; i++) {
			sb.append("\t<item id=\"RUMOR-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<texto>[fixture] Rumor ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"false\" local=\"P01\" acao=\"PORTO\" pericia=\"INFLUENCIA\" ")
					.append("recompensa-ouro=\"0\" efeito=\"RUMOR_PADRAO\" efeito-confirmado=\"true\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaCarga(StringBuilder sb) {
		sb.append("<familia tipo=\"CARGA\" quantidade-oficial=\"64\" data-placeholder=\"true\">\n");
		List<String> mercado = List.of("ACUCAR", "RUM", "CAFE", "CACAU", "TABACO");
		for (int i = 1; i <= 64; i++) {
			int saque = i == 1 ? 1 : i == 2 ? 2 : i == 3 ? 3 : (i % 4);
			sb.append("\t<item id=\"CARGA-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<texto>[fixture] Carga ").append(i).append("</texto>\n");
			sb.append("\t\t<mercadoria>").append(mercado.get((i - 1) % mercado.size())).append("</mercadoria>\n");
			sb.append("\t\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"false\" efeito=\"CARGA_ATAQUE\" efeito-confirmado=\"true\" ")
					.append("saque-ouro=\"").append(saque).append("\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaModificacao(StringBuilder sb) {
		List<TipoModificacao> tipos = List.of(TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.DORMITORIOS_EXTRAS, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS);
		sb.append("<familia tipo=\"MODIFICACAO\" quantidade-oficial=\"16\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 16; i++) {
			sb.append("\t<item id=\"MOD-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Modificação ").append(i).append("</texto>\n");
			sb.append("\t\t<modificacao>").append(tipos.get((i - 1) % tipos.size()).name())
					.append("</modificacao>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static String fichasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase12\">\n");
		sb.append("<familia tipo=\"DEMANDA\" quantidade-oficial=\"24\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 24; i++) {
			sb.append("\t<item id=\"FICHA-DEMANDA-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] Demanda ").append(i).append("</descricao>\n");
			sb.append("\t\t<mercadoria>ACUCAR</mercadoria>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		sb.append("<familia tipo=\"MERCADOR\" quantidade-oficial=\"17\" data-placeholder=\"false\">\n");
		List<Nacao> nacoes = List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.ESPANHA, Nacao.HOLANDA);
		for (int i = 1; i <= 17; i++) {
			sb.append("\t<item id=\"FICHA-MERCADOR-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase12\">\n");
			sb.append("\t\t<descricao>[fixture] Ficha de mercador ").append(i).append("</descricao>\n");
			sb.append("\t\t<nacionalidade>").append(nacoes.get((i - 1) % 4).name()).append("</nacionalidade>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		sb.append("<familia tipo=\"RECOMPENSA\" quantidade-oficial=\"20\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 20; i++) {
			sb.append("\t<item id=\"FICHA-RECOMPENSA-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] Recompensa ").append(i).append("</descricao>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	static Preparacao preparacaoRevelada(int quantidadeCapitaes) {
		Preparacao preparacao = new Preparacao(catalogo(quantidadeCapitaes), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	static Partida partida(int quantidadeCapitaes, Dado dado) {
		return new Partida("M-12", List.of("J1", "J2"), preparacaoRevelada(quantidadeCapitaes), dado);
	}

	static Partida partida() {
		return partida(5, Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	static void adicionarEstado(Partida partida, String jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson extras) {
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson atual = partida.estadoPrivado(jogador);
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.Builder builder = com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder();
		if (atual != null) {
			for (String chave : atual.keys()) {
				builder.put(chave, atual.get(chave));
			}
		}
		if (extras != null) {
			for (String chave : extras.keys()) {
				builder.put(chave, extras.get(chave));
			}
		}
		partida.definirEstadoPrivado(jogador, builder.build());
	}

	static void definirOuro(Partida partida, String jogador, int ouro) {
		adicionarEstado(partida, jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
				.put("ouro", java.math.BigDecimal.valueOf(ouro)).build());
	}

	static void definirCarga(Partida partida, String jogador, Carga... cargas) {
		List<com.dsg.nexusmod.mermar.dominio.json.ValorJson> valores = new ArrayList<>();
		for (Carga carga : cargas) {
			valores.add(carga.paraJson());
		}
		adicionarEstado(partida, jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
				.put("carga", com.dsg.nexusmod.mermar.dominio.json.ListaJson.of(
						valores.toArray(com.dsg.nexusmod.mermar.dominio.json.ValorJson[]::new)))
				.build());
	}

	static void definirArmas(Partida partida, String jogador, String... armas) {
		adicionarEstado(partida, jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
				.put("armasEspeciais", com.dsg.nexusmod.mermar.dominio.json.ListaJson.ofStrings(List.of(armas)))
				.build());
	}

	static void definirModificacoes(Partida partida, String jogador, TipoModificacao... mods) {
		List<String> nomes = java.util.Arrays.stream(mods).map(Enum::name).toList();
		adicionarEstado(partida, jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
				.put("modificacoes", com.dsg.nexusmod.mermar.dominio.json.ListaJson.ofStrings(nomes))
				.build());
	}

	static void definirDanosCasco(Partida partida, String jogador, int pontos) {
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson atual = partida.estadoPrivado(jogador);
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.Builder danos = com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder();
		com.dsg.nexusmod.mermar.dominio.json.ObjetoJson danosAtuais = atual == null ? com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.empty()
				: atual.getObject("danos").orElse(com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.empty());
		for (String chave : danosAtuais.keys()) {
			danos.put(chave, danosAtuais.get(chave));
		}
		danos.put("casco", java.math.BigDecimal.valueOf(pontos));
		adicionarEstado(partida, jogador, com.dsg.nexusmod.mermar.dominio.json.ObjetoJson.builder()
				.put("danos", danos.build())
				.build());
	}

	static List<Carga> cargas(String... ids) {
		List<Carga> cargas = new ArrayList<>();
		for (String id : ids) {
			cargas.add(new Carga(id, ""));
		}
		return cargas;
	}
}
