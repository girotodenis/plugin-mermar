package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 07, sem conteúdo oficial do jogo base. */
final class FixtureFase07 {

	private FixtureFase07() {
	}

	/** Embaralhamento neutro e primeiro jogador sempre no índice 0 (J1). */
	static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// ordem preservada para os testes
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static final String CAPITAES_TESTE = """
			<?xml version="1.0" encoding="UTF-8"?>
			<catalogo tipo="CAPITAO" quantidade-oficial="16" data-placeholder="false">
				<item id="CAP-TESTE-01" data-placeholder="false" fonte="fixture-teste-fase07">
					<nome>Capitão Teste 01</nome>
					<nacionalidade>ESPANHA</nacionalidade>
					<porto-origem>P01</porto-origem>
					<pericias navegacao="3" rastrear="2" lideranca="2" influencia="0" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-TESTE-02" data-placeholder="false" fonte="fixture-teste-fase07">
					<nome>Capitão Teste 02</nome>
					<nacionalidade>INGLATERRA</nacionalidade>
					<porto-origem>P02</porto-origem>
					<pericias navegacao="2" rastrear="1" lideranca="1" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
			</catalogo>
			""";

	static Catalogo catalogoTeste() {
		return catalogoTeste(true, true);
	}

	static Catalogo catalogoTeste(boolean modificacoesClassificadas) {
		return catalogoTeste(modificacoesClassificadas, true);
	}

	static Catalogo catalogoTeste(boolean modificacoesClassificadas, boolean armasClassificadas) {
		ClassLoader base = FixtureFase07.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return stream(CAPITAES_TESTE);
				}
				if ("mermar/catalogos/cartas.xml".equals(name)) {
					return stream(cartasXml(modificacoesClassificadas, armasClassificadas));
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

	private static String cartasXml(boolean modificacoesClassificadas, boolean armasClassificadas) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase07\">\n");
		familiaSimples(sb, "EVENTO", 34);
		familiaSimples(sb, "GLORIA", 70);
		familiaSimples(sb, "MISSAO", 25);
		familiaSimples(sb, "RUMOR", 25);
		familiaCarga(sb);
		familiaModificacao(sb, modificacoesClassificadas);
		familiaArmaEspecial(sb, armasClassificadas);
		sb.append("</catalogo>\n");
		return sb.toString();
	}

	private static String fichasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase07\">\n");
		sb.append("<familia tipo=\"DEMANDA\" quantidade-oficial=\"24\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 24; i++) {
			String mercadoria = switch (i) {
				case 0 -> "ACUCAR";
				case 1 -> "RUM";
				case 2 -> "CAFE";
				case 3 -> "CACAU";
				default -> List.of("ACUCAR", "RUM", "CAFE", "CACAU").get(i % 4);
			};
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

	private static void familiaSimples(StringBuilder sb, String tipo, int quantidade) {
		sb.append("<familia tipo=\"").append(tipo).append("\" quantidade-oficial=\"").append(quantidade)
				.append("\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= quantidade; i++) {
			sb.append("\t<item id=\"").append(tipo).append("-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] ").append(tipo).append(" ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaArmaEspecial(StringBuilder sb, boolean classificadas) {
		sb.append("<familia tipo=\"ARMA_ESPECIAL\" quantidade-oficial=\"12\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 12; i++) {
			sb.append("\t<item id=\"ARMA-").append(String.format("%02d", i)).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] ARMA_ESPECIAL ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			if (classificadas) {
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

	private static void familiaModificacao(StringBuilder sb, boolean classificadas) {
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
			if (classificadas) {
				sb.append("\t\t<modificacao>").append(tipo.name()).append("</modificacao>\n");
				sb.append("\t\t<detalhes placeholder=\"true\" efeito=\"").append(tipo.name())
						.append("\" efeito-confirmado=\"false\">\n");
				if (tipo == TipoModificacao.CASCO_REFORCADO) {
					sb.append("\t\t\t<meta nome=\"absorve-impacto\" valor=\"1\" />\n");
					sb.append("\t\t\t<meta nome=\"custo-reativacao\" valor=\"3\" />\n");
				}
				sb.append("\t\t\t<meta nome=\"confirmacao-pendente\" valor=\"fixture\" />\n");
				sb.append("\t\t</detalhes>\n");
			}
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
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
		return preparacaoRevelada(List.of("J1", "J2"));
	}

	static Preparacao preparacaoRevelada(List<String> jogadores) {
		Preparacao preparacao = new Preparacao(catalogoTeste(), jogadores, new AleatoriedadeNeutra());
		for (String jogador : jogadores) {
			preparacao.escolherNavio(jogador, jogador.equals("J2") ? TipoNavio.CARAVELA : TipoNavio.ESCUNA);
		}
		return preparacao;
	}

	static Partida partida(Dado dado) {
		return new Partida("M-07", List.of("J1", "J2"), preparacaoRevelada(), dado);
	}

	static Partida partida() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	static Partida partidaSemClassificacaoModificacao() {
		return partidaSemClassificacaoModificacao(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	static Partida partidaSemClassificacaoModificacao(Dado dado) {
		Preparacao preparacao = new Preparacao(catalogoTeste(false), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-07-SEM-MODIFICACAO", List.of("J1", "J2"), preparacao, dado);
	}

	static Partida partidaSemClassificacaoArma() {
		return partidaSemClassificacaoArma(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	static Partida partidaSemClassificacaoArma(Dado dado) {
		Preparacao preparacao = new Preparacao(catalogoTeste(true, false), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-07-SEM-ARMA", List.of("J1", "J2"), preparacao, dado);
	}
}
