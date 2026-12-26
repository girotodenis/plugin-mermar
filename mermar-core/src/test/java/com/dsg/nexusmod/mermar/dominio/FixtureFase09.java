package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 09, sem conteúdo oficial do jogo base. */
final class FixtureFase09 {

	private FixtureFase09() {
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

	record CargaTeste(int ouro, int fuga, int casco, int carga, int mastros, int tripulacao, int canhoes,
			String mercadoria) {

		CargaTeste(int ouro, int fuga, int casco, int carga, int mastros, int tripulacao, int canhoes) {
			this(ouro, fuga, casco, carga, mastros, tripulacao, canhoes, "ACUCAR");
		}

		static CargaTeste simples(int ouro) {
			return new CargaTeste(ouro, 0, 0, 0, 0, 0, 0);
		}

		static CargaTeste comFuga(int ouro, int fuga, int casco, int carga, int tripulacao) {
			return new CargaTeste(ouro, fuga, casco, carga, 0, tripulacao, 0);
		}
	}

	private static final String CAPITAES_TESTE = """
			<?xml version="1.0" encoding="UTF-8"?>
			<catalogo tipo="CAPITAO" quantidade-oficial="16" data-placeholder="false">
				<item id="CAP-09-01" data-placeholder="false" fonte="fixture-teste-fase09">
					<nome>Capitão Teste 09-01</nome>
					<nacionalidade>ESPANHA</nacionalidade>
					<porto-origem>P01</porto-origem>
					<pericias navegacao="3" rastrear="2" lideranca="2" influencia="2" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-09-02" data-placeholder="false" fonte="fixture-teste-fase09">
					<nome>Capitão Teste 09-02</nome>
					<nacionalidade>INGLATERRA</nacionalidade>
					<porto-origem>P02</porto-origem>
					<pericias navegacao="2" rastrear="1" lideranca="1" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
			</catalogo>
			""";

	static Catalogo catalogoTeste(CargaTeste... cargas) {
		return catalogoTeste(true, cargas);
	}

	static Catalogo catalogoTeste(boolean cargasConfirmadas, CargaTeste... cargas) {
		return catalogoTeste(cargasConfirmadas, false, cargas);
	}

	/** Usa fichas de mercador com nacionalidade revelada pela zona (regra 10.2). */
	static Catalogo catalogoTesteFichasPorZona(CargaTeste... cargas) {
		return catalogoTeste(true, true, cargas);
	}

	private static Catalogo catalogoTeste(boolean cargasConfirmadas, boolean fichasPorZona,
			CargaTeste... cargas) {
		ClassLoader base = FixtureFase09.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return stream(CAPITAES_TESTE);
				}
				if ("mermar/catalogos/cartas.xml".equals(name)) {
					return stream(cartasXml(cargas, cargasConfirmadas));
				}
				if ("mermar/catalogos/fichas.xml".equals(name)) {
					return stream(fichasPorZona ? fichasXmlPorZona() : fichasXml());
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comFixtures);
	}

	private static InputStream stream(String xml) {
		return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
	}

	private static String cartasXml(CargaTeste[] cargas, boolean cargasConfirmadas) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase09\">\n");
		familiaSimples(sb, "EVENTO", 34);
		familiaSimples(sb, "GLORIA", 70);
		familiaSimples(sb, "MISSAO", 25);
		familiaSimples(sb, "RUMOR", 25);
		familiaCarga(sb, cargasConfirmadas, cargas);
		familiaModificacao(sb);
		familiaArmaEspecial(sb);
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

	private static void familiaCarga(StringBuilder sb, boolean cargasConfirmadas, CargaTeste... cargas) {
		sb.append("<familia tipo=\"CARGA\" quantidade-oficial=\"64\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 64; i++) {
			if (!cargasConfirmadas) {
				sb.append("\t<item id=\"CARGA-").append(String.format("%02d", i + 1))
						.append("\" data-placeholder=\"true\">\n");
				sb.append("\t\t<texto>[placeholder] Carga pendente</texto>\n");
				sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
				sb.append("\t</item>\n");
				continue;
			}
			CargaTeste carga = i < cargas.length ? cargas[i] : CargaTeste.simples(0);
			sb.append("\t<item id=\"CARGA-").append(String.format("%02d", i + 1))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase09\">\n");
			sb.append("\t\t<texto>[fixture] Carga de ataque ").append(i + 1).append("</texto>\n");
			sb.append("\t\t<mercadoria>").append(carga.mercadoria()).append("</mercadoria>\n");
			sb.append("\t\t<efeito-resolvido>true</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"false\" efeito=\"CARGA_ATAQUE\" efeito-confirmado=\"true\"");
			sb.append(" saque-ouro=\"").append(carga.ouro()).append("\"");
			sb.append(" fuga=\"").append(carga.fuga()).append("\"");
			sb.append(" impacto-casco=\"").append(carga.casco()).append("\"");
			sb.append(" impacto-carga=\"").append(carga.carga()).append("\"");
			sb.append(" impacto-mastros=\"").append(carga.mastros()).append("\"");
			sb.append(" impacto-tripulacao=\"").append(carga.tripulacao()).append("\"");
			sb.append(" impacto-canhoes=\"").append(carga.canhoes()).append("\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaModificacao(StringBuilder sb) {
		List<TipoModificacao> tipos = List.of(TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.DORMITORIOS_EXTRAS, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS);
		sb.append("<familia tipo=\"MODIFICACAO\" quantidade-oficial=\"16\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 16; i++) {
			TipoModificacao tipo = tipos.get((i - 1) % tipos.size());
			sb.append("\t<item id=\"MOD-").append(String.format("%02d", i)).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Modificação ").append(i).append("</texto>\n");
			sb.append("\t\t<modificacao>").append(tipo.name()).append("</modificacao>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static void familiaArmaEspecial(StringBuilder sb) {
		sb.append("<familia tipo=\"ARMA_ESPECIAL\" quantidade-oficial=\"12\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 12; i++) {
			String tipoArma = switch ((i - 1) % 3) {
				case 0 -> "GANCHOS";
				case 1 -> "TIROS_DE_CORRENTE";
				default -> "TIROS_DE_ESTILHACOS";
			};
			sb.append("\t<item id=\"ARMA-").append(String.format("%02d", i)).append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Arma especial ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"true\" efeito=\"").append(tipoArma)
					.append("\" efeito-confirmado=\"false\" arma-tipo=\"").append(tipoArma).append("\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static String fichasXml() {
		return fichasXml(false);
	}

	private static String fichasXmlPorZona() {
		return fichasXml(true);
	}

	private static String fichasXml(boolean porZona) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase09\">\n");
		sb.append("<familia tipo=\"DEMANDA\" quantidade-oficial=\"24\" data-placeholder=\"true\">\n");
		for (int i = 1; i <= 24; i++) {
			sb.append("\t<item id=\"FICHA-DEMANDA-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] Demanda ").append(i).append("</descricao>\n");
			sb.append("\t\t<mercadoria>ACUCAR</mercadoria>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		sb.append("<familia tipo=\"MERCADOR\" quantidade-oficial=\"17\" data-placeholder=\"")
				.append(porZona ? "true" : "false").append("\">\n");
		List<Nacao> nacoes = List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.ESPANHA, Nacao.HOLANDA);
		for (int i = 1; i <= 17; i++) {
			sb.append("\t<item id=\"FICHA-MERCADOR-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"").append(porZona ? "true" : "false")
					.append("\" fonte=\"fixture-teste-fase09\">\n");
			sb.append("\t\t<descricao>[fixture] Ficha de mercador ").append(i).append("</descricao>\n");
			if (porZona) {
				sb.append("\t\t<meta nome=\"nacionalidade-revelacao\" valor=\"zona\" />\n");
			} else {
				String nacao = nacoes.get((i - 1) % nacoes.size()).name();
				sb.append("\t\t<nacionalidade>").append(nacao).append("</nacionalidade>\n");
			}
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

	static Preparacao preparacaoRevelada(CargaTeste... cargas) {
		Preparacao preparacao = new Preparacao(catalogoTeste(cargas), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	static Partida partida(Dado dado, CargaTeste... cargas) {
		return new Partida("M-09", List.of("J1", "J2"), preparacaoRevelada(cargas), dado);
	}

	static Partida partidaComCargasPlaceholder(Dado dado) {
		Preparacao preparacao = new Preparacao(catalogoTeste(false), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-09-PLACEHOLDER", List.of("J1", "J2"), preparacao, dado);
	}

	static Partida partidaComFichasPorZona(Dado dado, CargaTeste... cargas) {
		Preparacao preparacao = new Preparacao(catalogoTesteFichasPorZona(cargas), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-09-ZONAS", List.of("J1", "J2"), preparacao, dado);
	}

	/** Catálogo oficial de cartas (64 cartas de carga de carga.md) com fichas de mercador conhecidas. */
	static Catalogo catalogoOficialComMercadoresConhecidos() {
		ClassLoader base = FixtureFase09.class.getClassLoader();
		ClassLoader custom = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/fichas.xml".equals(name)) {
					return stream(fichasXml());
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(custom);
	}

	static Partida partidaComCargasOficiais(Dado dado) {
		Preparacao preparacao = new Preparacao(catalogoOficialComMercadoresConhecidos(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-09-OFICIAL", List.of("J1", "J2"), preparacao, dado);
	}

	static Partida partida(CargaTeste... cargas) {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), cargas);
	}

	static Partida partida() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CargaTeste.simples(4), CargaTeste.simples(4),
				CargaTeste.simples(4));
	}

	static Partida partida(Dado dado) {
		return partida(dado, CargaTeste.simples(4), CargaTeste.simples(4), CargaTeste.simples(4));
	}
}
