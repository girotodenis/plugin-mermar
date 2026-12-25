package com.dsg.nexusmod.mermar;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Fixture da Sessão 02: mapa confirmado sintético com 17 zonas/16 portos para
 * exercitar a topologia oficial, a preparação e as trilhas sem conteúdo oficial.
 */
public final class FixtureMapaOficial {

	private static final String DIRETORIO = "mermar/catalogos/";

	private FixtureMapaOficial() {
	}

	/** Embaralhamento neutro e primeiro jogador sempre no índice 0 (J1). */
	public static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// ordem preservada para os testes
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	public static Catalogo catalogo() {
		return carregar(false, false, null);
	}

	public static Catalogo catalogoConfirmado() {
		return carregar(true, true, null);
	}

	public static Catalogo catalogoComCapitaesConfirmados(String portoOrigem) {
		return carregar(false, false, portoOrigem);
	}

	private static Catalogo carregar(boolean cartasConfirmadas, boolean fichasConfirmadas, String capitaoPorto) {
		ClassLoader base = FixtureMapaOficial.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ((DIRETORIO + "mapa.xml").equals(name)) {
					return stream(mapaXml());
				}
				if (cartasConfirmadas && (DIRETORIO + "cartas.xml").equals(name)) {
					return stream(cartasXml());
				}
				if (fichasConfirmadas && (DIRETORIO + "fichas.xml").equals(name)) {
					return stream(fichasXml());
				}
				if (capitaoPorto != null && (DIRETORIO + "capitaes.xml").equals(name)) {
					return stream(capitaesXml(capitaoPorto));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comFixtures);
	}

	private static InputStream stream(String xml) {
		return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
	}

	public static String mapaXml() {
		List<String> nacoes = List.of("ESPANHA", "ESPANHA", "INGLATERRA", "FRANCA", "HOLANDA",
				"ESPANHA", "INGLATERRA", "FRANCA", "HOLANDA", "ESPANHA",
				"INGLATERRA", "FRANCA", "HOLANDA", "ESPANHA", "INGLATERRA", "FRANCA");
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo tipo=\"MAPA\" quantidade-oficial=\"17\" data-placeholder=\"false\" "
				+ "fonte=\"fixture-teste-mapa-oficial\">\n");
		for (int i = 1; i <= 17; i++) {
			String id = String.format("Z%02d", i);
			String proxima = String.format("Z%02d", i == 17 ? 1 : i + 1);
			String anterior = String.format("Z%02d", i == 1 ? 17 : i - 1);
			boolean semPorto = i == 17;
			String nome = semPorto ? "Zona Teste sem porto" : "Zona Teste " + String.format("%02d", i);
			String nacao = semPorto ? "DESCONHECIDA" : nacoes.get(i - 1);
			sb.append("\t<zona id=\"").append(id).append("\" nome=\"").append(nome).append("\"");
			if (!semPorto) {
				sb.append(" porto=\"Porto Teste ").append(String.format("%02d", i)).append("\"");
			}
			sb.append(" nacionalidade=\"").append(nacao).append("\" data-placeholder=\"false\" "
					+ "fonte=\"fixture-teste-mapa-oficial\">\n");
			sb.append("\t\t<vizinho borda=\"L\" direcao=\"LESTE\" zona=\"").append(proxima).append("\" />\n");
			sb.append("\t\t<vizinho borda=\"O\" direcao=\"OESTE\" zona=\"").append(anterior).append("\" />\n");
			boolean efeitoConfirmado = i <= 2;
			sb.append("\t\t<efeito confirmado=\"").append(efeitoConfirmado).append("\">Efeito local de teste da zona ")
					.append(String.format("%02d", i)).append(efeitoConfirmado ? "." : " (pendente).")
					.append("</efeito>\n");
			sb.append("\t</zona>\n");
		}
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static String cartasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-sessao02\">\n");
		familiaVazia(sb, "EVENTO", 34);
		familiaVazia(sb, "GLORIA", 70);
		sb.append("\t<familia tipo=\"MISSAO\" quantidade-oficial=\"25\" data-placeholder=\"true\">\n");
		missao(sb, "MISSAO-S02-01", "P01", "P02");
		missao(sb, "MISSAO-S02-02", "P02", "P01");
		sb.append("\t</familia>\n");
		familiaVazia(sb, "RUMOR", 25);
		familiaVazia(sb, "CARGA", 64);
		familiaVazia(sb, "MODIFICACAO", 16);
		familiaVazia(sb, "ARMA_ESPECIAL", 12);
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static void familiaVazia(StringBuilder sb, String tipo, int quantidade) {
		sb.append("\t<familia tipo=\"").append(tipo).append("\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\" />\n");
	}

	private static void missao(StringBuilder sb, String id, String local, String localConclusao) {
		sb.append("\t\t<item id=\"").append(id).append("\" data-placeholder=\"false\" "
				+ "fonte=\"fixture-teste-sessao02\">\n");
		sb.append("\t\t\t<texto>[fixture] Missão S02 com local ").append(local).append(" e conclusão ")
				.append(localConclusao).append("</texto>\n");
		sb.append("\t\t\t<efeito-resolvido>true</efeito-resolvido>\n");
		sb.append("\t\t\t<detalhes placeholder=\"false\" local=\"").append(local).append("\" local-conclusao=\"")
				.append(localConclusao).append("\" pericia=\"RASTREAR\" conclusao=\"ACAO_PORTO\" "
						+ "recompensa-ouro=\"5\" efeito=\"MISSAO_PADRAO\" efeito-confirmado=\"true\" />\n");
		sb.append("\t\t</item>\n");
	}

	private static String fichasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-sessao02\">\n");
		familiaDemandas(sb, 24);
		List<Nacao> nacoes = List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.ESPANHA, Nacao.HOLANDA);
		sb.append("\t<familia tipo=\"MERCADOR\" quantidade-oficial=\"17\" data-placeholder=\"false\">\n");
		for (int i = 1; i <= 17; i++) {
			Nacao nacao = nacoes.get((i - 1) % nacoes.size());
			sb.append("\t\t<item id=\"FICHA-MERCADOR-S02-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-sessao02\">\n");
			sb.append("\t\t\t<descricao>[fixture] Ficha de mercador S02 ").append(i).append("</descricao>\n");
			sb.append("\t\t\t<nacionalidade>").append(nacao.name()).append("</nacionalidade>\n");
			sb.append("\t\t</item>\n");
		}
		sb.append("\t</familia>\n");
		sb.append("\t<familia tipo=\"RECOMPENSA\" quantidade-oficial=\"20\" data-placeholder=\"false\">\n");
		for (int i = 1; i <= 20; i++) {
			Nacao nacao = nacoes.get((i - 1) / 5 % nacoes.size());
			int nivel = (i - 1) % 5 + 1;
			sb.append("\t\t<item id=\"FICHA-RECOMPENSA-S02-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-sessao02\">\n");
			sb.append("\t\t\t<descricao>[fixture] Ficha de recompensa S02 ").append(i).append("</descricao>\n");
			sb.append("\t\t\t<nacionalidade>").append(nacao.name()).append("</nacionalidade>\n");
			sb.append("\t\t\t<posicao>TRILHA-").append(nivel).append("</posicao>\n");
			sb.append("\t\t\t<valor>5</valor>\n");
			sb.append("\t\t\t<meta nome=\"nacao\" valor=\"").append(nacao.name()).append("\" />\n");
			sb.append("\t\t</item>\n");
		}
		sb.append("\t</familia>\n");
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static void familiaFichaVazia(StringBuilder sb, String tipo, int quantidade) {
		sb.append("\t<familia tipo=\"").append(tipo).append("\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\" />\n");
	}

	private static void familiaDemandas(StringBuilder sb, int quantidade) {
		List<String> mercadorias = List.of("ACUCAR", "RUM", "COMIDA", "ESPECIARIAS",
				"TECIDOS", "TABACO", "CACAU", "MADEIRA");
		sb.append("\t<familia tipo=\"DEMANDA\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= quantidade; i++) {
			String mercadoria = mercadorias.get((i - 1) % mercadorias.size());
			sb.append("\t\t<item id=\"FICHA-DEMANDA-S02-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\" fonte=\"fixture-teste-sessao02\">\n");
			sb.append("\t\t\t<descricao>[fixture] Demanda de ").append(mercadoria).append("</descricao>\n");
			sb.append("\t\t\t<mercadoria>").append(mercadoria).append("</mercadoria>\n");
			sb.append("\t\t</item>\n");
		}
		sb.append("\t</familia>\n");
	}

	private static String capitaesXml(String portoOrigem) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo tipo=\"CAPITAO\" quantidade-oficial=\"16\" data-placeholder=\"false\" "
				+ "fonte=\"fixture-teste-sessao02\">\n");
		sb.append("\t<item id=\"CAP-S02-01\" data-placeholder=\"false\" fonte=\"fixture-teste-sessao02\">\n");
		sb.append("\t\t<nome>Capitão Teste S02</nome>\n");
		sb.append("\t\t<nacionalidade>ESPANHA</nacionalidade>\n");
		sb.append("\t\t<porto-origem>").append(portoOrigem).append("</porto-origem>\n");
		sb.append("\t\t<pericias navegacao=\"2\" rastrear=\"2\" lideranca=\"2\" influencia=\"2\" />\n");
		sb.append("\t\t<habilidade-especial>Habilidade de teste</habilidade-especial>\n");
		sb.append("\t</item>\n");
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	public static Preparacao preparacaoRevelada() {
		return preparacaoRevelada(catalogo());
	}

	public static Preparacao preparacaoRevelada(Catalogo catalogo) {
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"), new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}
}
