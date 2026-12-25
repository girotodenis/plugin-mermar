package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 10, sem conteúdo oficial do jogo base. */
final class FixtureFase10 {

	static final String EVENTO_NEUTRO = evento("EV-NEUTRO", EfeitoCarta.FORTE_NO_CRIME, "", "");

	private FixtureFase10() {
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

	/** Inverte listas e escolhe o último índice, para forçar desempates/sorteios. */
	static final class AleatoriedadeInversa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return Math.max(0, limite - 1);
		}
	}

	static String evento(String id, String efeito, String attrs, String children) {
		StringBuilder sb = new StringBuilder();
		sb.append("<item id=\"").append(id).append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase10\">\n");
		sb.append("\t<texto>[fixture] Evento ").append(id).append("</texto>\n");
		sb.append("\t<efeito-resolvido>true</efeito-resolvido>\n");
		sb.append("\t<detalhes placeholder=\"false\" efeito=\"").append(efeito)
				.append("\" efeito-confirmado=\"true\"");
		if (attrs != null && !attrs.isBlank()) {
			sb.append(" ").append(attrs);
		}
		sb.append(">").append(children == null ? "" : children).append("</detalhes>\n");
		sb.append("</item>\n");
		return sb.toString();
	}

	static String eventoNaoConfirmado(String id, String efeito, String children) {
		StringBuilder sb = new StringBuilder();
		sb.append("<item id=\"").append(id).append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase10\">\n");
		sb.append("\t<texto>[fixture] Evento não confirmado ").append(id).append("</texto>\n");
		sb.append("\t<efeito-resolvido>false</efeito-resolvido>\n");
		sb.append("\t<detalhes placeholder=\"false\" efeito=\"").append(efeito)
				.append("\" efeito-confirmado=\"false\">");
		sb.append(children == null ? "" : children).append("</detalhes>\n");
		sb.append("</item>\n");
		return sb.toString();
	}

	static String ativacaoNaval(Nacao nacao, Direcao direcao) {
		return "<ativacao tipo=\"NAVAL\" nacao=\"" + nacao.name() + "\" direcao=\"" + direcao.name() + "\" />";
	}

	static String ativacaoPirata(TipoNavio embarcacao, Direcao direcao) {
		return "<ativacao tipo=\"PIRATA\" embarcacao=\"" + embarcacao.name() + "\" direcao=\""
				+ direcao.name() + "\" />";
	}

	static String npcFilho(String id, String capitao, CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao,
			String zona, int navegacao, int rastrear, int lideranca, int rodada) {
		return "<npc id=\"" + id + "\" capitao=\"" + capitao + "\" tipo=\"" + categoria.name() + "\" nacao=\""
				+ (nacao == null ? Nacao.DESCONHECIDA.name() : nacao.name()) + "\" embarcacao=\""
				+ embarcacao.name() + "\" zona=\"" + zona + "\" navegacao=\"" + navegacao + "\" rastrear=\""
				+ rastrear + "\" lideranca=\"" + lideranca + "\" rodada=\"" + rodada + "\" />";
	}

	static String parametro(String nome, String valor) {
		return "<parametro nome=\"" + nome + "\" valor=\"" + valor + "\" />";
	}

	/** Configuração padrão: 4 capitães (J1 Espanha/P01, J2 Inglaterra/P02, J3 França/P03, J4 Holanda/P04). */
	private static final String CAPITAES_TESTE = """
			<?xml version="1.0" encoding="UTF-8"?>
			<catalogo tipo="CAPITAO" quantidade-oficial="16" data-placeholder="false">
				<item id="CAP-10-01" data-placeholder="false" fonte="fixture-teste-fase10">
					<nome>Capitão Teste 10-01</nome>
					<nacionalidade>ESPANHA</nacionalidade>
					<porto-origem>P01</porto-origem>
					<pericias navegacao="3" rastrear="2" lideranca="2" influencia="2" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-10-02" data-placeholder="false" fonte="fixture-teste-fase10">
					<nome>Capitão Teste 10-02</nome>
					<nacionalidade>INGLATERRA</nacionalidade>
					<porto-origem>P02</porto-origem>
					<pericias navegacao="2" rastrear="1" lideranca="2" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-10-03" data-placeholder="false" fonte="fixture-teste-fase10">
					<nome>Capitão Teste 10-03</nome>
					<nacionalidade>FRANCA</nacionalidade>
					<porto-origem>P03</porto-origem>
					<pericias navegacao="2" rastrear="2" lideranca="1" influencia="2" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-10-04" data-placeholder="false" fonte="fixture-teste-fase10">
					<nome>Capitão Teste 10-04</nome>
					<nacionalidade>HOLANDA</nacionalidade>
					<porto-origem>P04</porto-origem>
					<pericias navegacao="2" rastrear="2" lideranca="2" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
			</catalogo>
			""";

	static Catalogo catalogoTeste(String... cartasEvento) {
		ClassLoader base = FixtureFase10.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return stream(CAPITAES_TESTE);
				}
				if ("mermar/catalogos/cartas.xml".equals(name)) {
					return stream(cartasXml(cartasEvento));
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

	private static String cartasXml(String... cartasEvento) {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase10\">\n");
		sb.append("<familia tipo=\"EVENTO\" quantidade-oficial=\"34\" data-placeholder=\"true\">\n");
		List<String> eventos = new ArrayList<>();
		if (cartasEvento == null || cartasEvento.length == 0) {
			eventos.add(EVENTO_NEUTRO);
		} else {
			eventos.addAll(List.of(cartasEvento));
		}
		for (String evento : eventos) {
			sb.append(evento);
		}
		for (int i = eventos.size(); i < 34; i++) {
			sb.append("\t<item id=\"EVENTO-PLACEHOLDER-").append(String.format("%02d", i + 1))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Evento placeholder ").append(i + 1).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		familiaSimples(sb, "GLORIA", 70);
		familiaSimples(sb, "MISSAO", 25);
		familiaSimples(sb, "RUMOR", 25);
		familiaSimples(sb, "CARGA", 64);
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

	private static void familiaModificacao(StringBuilder sb) {
		List<TipoModificacao> tipos = List.of(TipoModificacao.PORAO_ESTENDIDO,
				TipoModificacao.DORMITORIOS_EXTRAS, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS,
				TipoModificacao.CASCO_REFORCADO, TipoModificacao.PUAS,
				TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA, TipoModificacao.CANHOES_GIRATORIOS,
				TipoModificacao.ARMAS_DE_LONGO_ALCANCE);
		sb.append("<familia tipo=\"MODIFICACAO\" quantidade-oficial=\"16\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 16; i++) {
			TipoModificacao tipo = tipos.get(i % tipos.size());
			sb.append("\t<item id=\"MOD-").append(String.format("%02d", i + 1))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] Modificação ").append(tipo.name()).append("</texto>\n");
			sb.append("\t\t<modificacao>").append(tipo.name()).append("</modificacao>\n");
			sb.append("\t\t<detalhes placeholder=\"true\" efeito=\"").append(tipo.name())
					.append("\" efeito-confirmado=\"false\">\n");
			if (tipo == TipoModificacao.CASCO_REFORCADO) {
				sb.append("\t\t\t<meta nome=\"absorve-impacto\" valor=\"1\" />\n");
				sb.append("\t\t\t<meta nome=\"custo-reativacao\" valor=\"3\" />\n");
			}
			sb.append("\t\t\t<meta nome=\"confirmacao-pendente\" valor=\"fixture\" />\n");
			sb.append("\t\t</detalhes>\n");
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
			sb.append("\t<item id=\"ARMA_ESPECIAL-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<texto>[fixture] ARMA_ESPECIAL ").append(i).append("</texto>\n");
			sb.append("\t\t<efeito-resolvido>false</efeito-resolvido>\n");
			sb.append("\t\t<detalhes placeholder=\"true\" efeito=\"").append(tipoArma)
					.append("\" efeito-confirmado=\"false\" arma-tipo=\"").append(tipoArma).append("\" />\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
	}

	private static String fichasXml() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append("<catalogo data-placeholder=\"true\" fonte=\"fixture-teste-fase10\">\n");
		List<String> mercadorias = List.of("ACUCAR", "RUM", "CAFE", "CACAU");
		sb.append("<familia tipo=\"DEMANDA\" quantidade-oficial=\"24\" data-placeholder=\"true\">\n");
		for (int i = 0; i < 24; i++) {
			String mercadoria = mercadorias.get(i % mercadorias.size());
			sb.append("\t<item id=\"FICHA-DEMANDA-").append(String.format("%02d", i + 1))
					.append("\" data-placeholder=\"true\">\n");
			sb.append("\t\t<descricao>[fixture] Demanda de ").append(mercadoria).append("</descricao>\n");
			sb.append("\t\t<mercadoria>").append(mercadoria).append("</mercadoria>\n");
			sb.append("\t</item>\n");
		}
		sb.append("</familia>\n");
		sb.append("<familia tipo=\"MERCADOR\" quantidade-oficial=\"17\" data-placeholder=\"false\">\n");
		List<Nacao> nacoes = List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.ESPANHA, Nacao.HOLANDA);
		for (int i = 1; i <= 17; i++) {
			String nacao = nacoes.get((i - 1) % nacoes.size()).name();
			sb.append("\t<item id=\"FICHA-MERCADOR-").append(String.format("%02d", i))
					.append("\" data-placeholder=\"false\" fonte=\"fixture-teste-fase10\">\n");
			sb.append("\t\t<descricao>[fixture] Ficha de mercador ").append(i).append("</descricao>\n");
			sb.append("\t\t<nacionalidade>").append(nacao).append("</nacionalidade>\n");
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

	static Preparacao preparacaoRevelada(List<String> jogadores, String... cartasEvento) {
		Preparacao preparacao = new Preparacao(catalogoTeste(cartasEvento), jogadores,
				new AleatoriedadeNeutra());
		for (int i = 0; i < jogadores.size(); i++) {
			preparacao.escolherNavio(jogadores.get(i), i % 2 == 0 ? TipoNavio.ESCUNA : TipoNavio.CARAVELA);
		}
		return preparacao;
	}

	static Partida partida(Dado dado, List<String> jogadores, String... cartasEvento) {
		return new Partida("M-10", jogadores, preparacaoRevelada(jogadores, cartasEvento), dado);
	}

	static Partida partida(Dado dado, String... cartasEvento) {
		return partida(dado, List.of("J1", "J2"), cartasEvento);
	}

	static Partida partida(String... cartasEvento) {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1), List.of("J1", "J2"), cartasEvento);
	}

	static Partida partidaCom4Jogadores(Dado dado, String... cartasEvento) {
		return partida(dado, List.of("J1", "J2", "J3", "J4"), cartasEvento);
	}
}
