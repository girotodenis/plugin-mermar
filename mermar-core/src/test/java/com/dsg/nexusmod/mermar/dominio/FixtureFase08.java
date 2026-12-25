package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 08, sem conteúdo oficial do jogo base. */
final class FixtureFase08 {

	private FixtureFase08() {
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

	private static final String CAPITAES_TESTE = """
			<?xml version="1.0" encoding="UTF-8"?>
			<catalogo tipo="CAPITAO" quantidade-oficial="16" data-placeholder="false">
				<item id="CAP-08-01" data-placeholder="false" fonte="fixture-teste-fase08">
					<nome>Capitão Teste 08-01</nome>
					<nacionalidade>ESPANHA</nacionalidade>
					<porto-origem>P01</porto-origem>
					<pericias navegacao="2" rastrear="2" lideranca="2" influencia="2" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-08-02" data-placeholder="false" fonte="fixture-teste-fase08">
					<nome>Capitão Teste 08-02</nome>
					<nacionalidade>INGLATERRA</nacionalidade>
					<porto-origem>P02</porto-origem>
					<pericias navegacao="1" rastrear="1" lideranca="1" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
			</catalogo>
			""";

	static Catalogo catalogoTeste() {
		return catalogo(false);
	}

	/** Catálogo de teste com uma missão extra que pede para permanecer ativa na falha. */
	static Catalogo catalogoComMissaoMantidaNaFalha() {
		return catalogo(true);
	}

	private static Catalogo catalogo(boolean missaoMantemFalha) {
		ClassLoader base = FixtureFase08.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return stream(CAPITAES_TESTE);
				}
				if ("mermar/catalogos/cartas.xml".equals(name)) {
					return stream(cartasXml(missaoMantemFalha));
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

	private static String cartasXml(boolean missaoMantemFalha) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase08\">\n");
		familiaSimples(sb, "EVENTO", 34);

		sb.append("<familia tipo=\"GLORIA\" quantidade-oficial=\"70\" data-placeholder=\"true\">\n");
		carta(sb, "GLORIA-01", true, "Carta inicial de teste (fora de combate)",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-02", true, "Carta inicial de teste (combate naval)",
				"<detalhes placeholder=\"false\" janelas=\"COMBATE_NAVAL\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-03", true, "Carta de glória de teste para limite de mão",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-04", true, "Carta de glória de teste para limite de mão",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-05", true, "Carta de glória de teste para limite de mão",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-06", true, "Carta de glória de teste para limite de mão",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"NAVEGAR_PERFEITAMENTE\" efeito-confirmado=\"true\" />");
		carta(sb, "GLORIA-07", false, "Especialista de teste: médico em P01",
				"<detalhes placeholder=\"false\" local=\"P01\" especialista=\"MEDICO_DO_NAVIO\" efeito=\"MEDICO_NAVIO\" efeito-confirmado=\"false\" />");
		carta(sb, "GLORIA-08", false, "Especialista de teste: carpinteiro em P01",
				"<detalhes placeholder=\"false\" local=\"P01\" especialista=\"MESTRE_CARPINTEIRO\" efeito=\"CARPINTEIRO\" efeito-confirmado=\"false\" />");
		carta(sb, "GLORIA-09", false, "Especialista de teste: outro médico em P01",
				"<detalhes placeholder=\"false\" local=\"P01\" especialista=\"MEDICO_DO_NAVIO\" efeito=\"MEDICO_NAVIO\" efeito-confirmado=\"false\" />");
		carta(sb, "GLORIA-10", false, "Especialista de teste: observador em P02",
				"<detalhes placeholder=\"false\" local=\"P02\" especialista=\"OBSERVADOR\" efeito=\"OBSERVADOR\" efeito-confirmado=\"false\" />");
		carta(sb, "GLORIA-11", true, "Carta de glória com efeito em placeholder",
				"<detalhes placeholder=\"false\" janelas=\"FORA_COMBATE\" efeito=\"EFEITO_NAO_CONFIRMADO\" efeito-confirmado=\"false\" />");
		sb.append("</familia>\n");

		sb.append("<familia tipo=\"MISSAO\" quantidade-oficial=\"25\" data-placeholder=\"true\">\n");
		cartaMissao(sb, "MISSAO-01", "Missão de teste P01", "P01", "INFLUENCIA", "P01", 10, true);
		cartaMissao(sb, "MISSAO-02", "Missão de teste P01 B", "P01", "INFLUENCIA", "P01", 5, true);
		cartaMissao(sb, "MISSAO-03", "Missão de teste P01 C", "P01", "INFLUENCIA", "P01", 0, true);
		sb.append("<item id=\"MISSAO-04\" data-placeholder=\"true\">\n");
		sb.append("\t<texto>[fixture] Missão sem metadados confirmados</texto>\n");
		sb.append("\t<efeito-resolvido>false</efeito-resolvido>\n");
		sb.append("</item>\n");
		if (missaoMantemFalha) {
			sb.append("<item id=\"MISSAO-05\" data-placeholder=\"false\" fonte=\"fixture-teste-fase08\">\n");
			sb.append("\t<nome>Missão que permanece na falha</nome>\n");
			sb.append("\t<texto>[fixture] Sequência de testes que mantém a missão ativa na falha</texto>\n");
			sb.append("\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t<detalhes placeholder=\"false\" local=\"P01\" pericia=\"INFLUENCIA\""
					+ " local-conclusao=\"P01\" conclusao=\"SEQUENCIA_DE_TESTES\" recompensa-ouro=\"10\""
					+ " efeito=\"MISSAO_PADRAO\" efeito-confirmado=\"true\">\n");
			sb.append("\t\t<meta nome=\"mantem-em-falha\" valor=\"true\" />\n");
			sb.append("\t</detalhes>\n");
			sb.append("</item>\n");
		}
		sb.append("</familia>\n");

		sb.append("<familia tipo=\"RUMOR\" quantidade-oficial=\"25\" data-placeholder=\"true\">\n");
		cartaRumor(sb, "RUMOR-01", "Rumor verdadeiro de porto em P01", "P01", "PORTO", "INFLUENCIA", true,
				5, false, false);
		cartaRumor(sb, "RUMOR-02", "Rumor de mar na zona Z01", "Z01", "RASTREAR", "RASTREAR", false, 0, false,
				false);
		cartaRumor(sb, "RUMOR-03", "Rumor visivel de teste em P01", "P01", "PORTO", "INFLUENCIA", true, 0, true,
				false);
		cartaRumor(sb, "RUMOR-04", "Rumor com efeito em placeholder", "P01", "PORTO", "INFLUENCIA", true, 0,
				false, false);
		cartaRumor(sb, "RUMOR-05", "Rumor especial de teste que permite outro rumor", "P01", "PORTO",
				"INFLUENCIA", true, 0, true, true);
		sb.append("</familia>\n");

		familiaCarga(sb);
		familiaModificacao(sb);
		familiaSimples(sb, "ARMA_ESPECIAL", 12);
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static void carta(StringBuilder sb, String id, boolean efeitoResolvido, String texto, String detalhes) {
		sb.append("\t<item id=\"").append(id).append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase08\">\n");
		sb.append("\t\t<texto>").append(texto).append("</texto>\n");
		sb.append("\t\t<efeito-resolvido>").append(efeitoResolvido).append("</efeito-resolvido>\n");
		sb.append("\t\t").append(detalhes).append("\n");
		sb.append("\t</item>\n");
	}

	private static void cartaMissao(StringBuilder sb, String id, String texto, String porto, String pericia,
			String localConclusao, int ouro, boolean confirmado) {
		carta(sb, id, confirmado, texto,
				"<detalhes placeholder=\"false\" local=\"" + porto + "\" pericia=\"" + pericia
						+ "\" conclusao=\"ACAO_PORTO\" local-conclusao=\"" + localConclusao
						+ "\" recompensa-ouro=\"" + ouro + "\" efeito=\"MISSAO_PADRAO\" efeito-confirmado=\""
						+ confirmado + "\" />");
	}

	private static StringBuilder cartaRumor(StringBuilder sb, String id, String texto, String local, String acao,
			String pericia, boolean revelar, int ouro, boolean manterVisivel, boolean permiteOutro) {
		carta(sb, id, true, texto,
				"<detalhes placeholder=\"false\" local=\"" + local + "\" acao=\"" + acao + "\" pericia=\"" + pericia
						+ "\" recompensa-ouro=\"" + ouro + "\" revelar=\"" + revelar + "\" manter-visivel=\""
						+ manterVisivel + "\" permite-outro-rumor=\"" + permiteOutro
						+ "\" efeito=\"RUMOR_PADRAO\" efeito-confirmado=\"true\" />");
		return sb;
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
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaCarga(StringBuilder sb) {
		sb.append("<familia tipo=\"CARGA\" quantidade-oficial=\"64\" data-placeholder=\"true\">\n");
		List<String> restantes = List.of("RUM", "CAFE", "CACAU", "TABACO");
		for (int i = 0; i < 64; i++) {
			String mercadoria;
			if (i < 4) {
				mercadoria = "ACUCAR";
			} else if (i < 7) {
				mercadoria = "RUM";
			} else if (i < 9) {
				mercadoria = "CAFE";
			} else if (i < 10) {
				mercadoria = "CACAU";
			} else {
				mercadoria = restantes.get((i - 10) % restantes.size());
			}
			sb.append("\t<item id=\"CARGA-").append(String.format("%02d", i + 1)).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Carga ").append(mercadoria).append("</texto>\n");
			sb.append("\t\t<mercadoria>").append(mercadoria).append("</mercadoria>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaModificacao(StringBuilder sb) {
		List<TipoModificacao> tipos = List.of(TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.DORMITORIOS_EXTRAS, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS,
				TipoModificacao.CASCO_REFORCADO, TipoModificacao.PUAS,
				TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA, TipoModificacao.CANHOES_GIRATORIOS,
				TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
		sb.append("<familia tipo=\"MODIFICACAO\" quantidade-oficial=\"16\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 16; i++) {
			TipoModificacao tipo = tipos.get(i % tipos.size());
			sb.append("\t<item id=\"MOD-").append(String.format("%02d", i + 1)).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Modificação ").append(tipo.name()).append("</texto>\n");
			sb.append("\t\t<modificacao>").append(tipo.name()).append("</modificacao>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static String fichasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase08\">\n");
		sb.append("<familia tipo=\"DEMANDA\" quantidade-oficial=\"24\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 24; i++) {
			String mercadoria = List.of("ACUCAR", "RUM", "CAFE", "CACAU").get(i % 4);
			sb.append("\t<item id=\"FICHA-DEMANDA-").append(String.format("%02d", i + 1))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] Demanda de ").append(mercadoria).append("</descricao>\n");
			sb.append("\t\t<mercadoria>").append(mercadoria).append("</mercadoria>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		familiaFichasSimples(sb, "MERCADOR", 17);
		familiaFichasSimples(sb, "RECOMPENSA", 20);
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static void familiaFichasSimples(StringBuilder sb, String tipo, int quantidade) {
		sb.append("<familia tipo=\"").append(tipo).append("\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= quantidade; i++) {
			sb.append("\t<item id=\"FICHA-").append(tipo).append("-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] ").append(tipo).append(" ").append(i).append("</descricao>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	static Preparacao preparacaoRevelada() {
		Preparacao preparacao = new Preparacao(catalogoTeste(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	static Partida partida(Dado dado) {
		return new Partida("M-08", List.of("J1", "J2"), preparacaoRevelada(), dado);
	}

	static Partida partida() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}
}
