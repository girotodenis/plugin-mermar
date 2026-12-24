package com.dsg.nexusmod.mermar;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Edita as coordenadas de zona e porto em {@code mapa.xml} preservando o
 * restante do arquivo. Usado pelo editor de desenvolvimento
 * {@link EditorMapaMermar}.
 */
final class MapaXmlEditor {

	private static final Path CAMINHO_RELATIVO = Path.of("plugin-mermar", "src", "main", "resources", "mermar",
			"catalogos", "mapa.xml");
	private static final Path CAMINHO_MODULO = Path.of("src", "main", "resources", "mermar", "catalogos",
			"mapa.xml");
	private static final Pattern PADRAO_ZONA = Pattern.compile("<zona\\b[^>]*>");
	private static final Pattern PADRAO_ATRIBUTO = Pattern.compile("([\\w-]+)\\s*=\\s*\"([^\"]*)\"");
	private static final String PROPRIEDADE_ARQUIVO = "mermar.mapa.xml";

	static final class ZonaEditor {

		private final String id;
		private final String nome;
		private final String porto;
		private final String nacionalidade;
		private final String portoId;
		private final boolean possuiPorto;
		private double xOriginal;
		private double yOriginal;
		private Double portoXOriginal;
		private Double portoYOriginal;
		private double x;
		private double y;
		private Double portoX;
		private Double portoY;
		private boolean zonaAlterada;
		private boolean portoAlterado;

		private ZonaEditor(String id, String nome, String porto, String nacionalidade, String portoId,
				double x, double y, Double portoX, Double portoY) {
			this.id = id;
			this.nome = nome;
			this.porto = porto;
			this.nacionalidade = nacionalidade;
			this.portoId = portoId;
			this.possuiPorto = !porto.isBlank();
			this.xOriginal = x;
			this.yOriginal = y;
			this.x = x;
			this.y = y;
			this.portoXOriginal = portoX;
			this.portoYOriginal = portoY;
			this.portoX = portoX;
			this.portoY = portoY;
		}

		String id() {
			return id;
		}

		String nome() {
			return nome;
		}

		String porto() {
			return porto;
		}

		String nacionalidade() {
			return nacionalidade;
		}

		String portoId() {
			return portoId;
		}

		boolean possuiPorto() {
			return possuiPorto;
		}

		double x() {
			return x;
		}

		double y() {
			return y;
		}

		Double portoX() {
			return portoX;
		}

		Double portoY() {
			return portoY;
		}

		boolean alterada() {
			return zonaAlterada || portoAlterado;
		}

		private void marcarSalva() {
			xOriginal = x;
			yOriginal = y;
			portoXOriginal = portoX;
			portoYOriginal = portoY;
			zonaAlterada = false;
			portoAlterado = false;
		}
	}

	private final Path arquivo;
	private List<ZonaEditor> zonas = List.of();
	private String conteudoOriginal = "";
	private boolean alterado;

	MapaXmlEditor(Path arquivo) throws IOException {
		this.arquivo = arquivo.toAbsolutePath().normalize();
		carregar();
	}

	Path arquivo() {
		return arquivo;
	}

	List<ZonaEditor> zonas() {
		return List.copyOf(zonas);
	}

	ZonaEditor zona(String id) {
		if (id == null || id.isBlank()) {
			return null;
		}
		for (ZonaEditor zona : zonas) {
			if (zona.id().equalsIgnoreCase(id.trim())) {
				return zona;
			}
		}
		return null;
	}

	boolean alterado() {
		return alterado;
	}

	void carregar() throws IOException {
		conteudoOriginal = Files.readString(arquivo, StandardCharsets.UTF_8);
		zonas = analisar(conteudoOriginal);
		if (zonas.isEmpty()) {
			throw new IOException("Nenhuma zona encontrada em " + arquivo);
		}
		alterado = false;
	}

	boolean moverZona(String id, double x, double y) {
		ZonaEditor zona = zona(id);
		if (zona == null) {
			return false;
		}
		zona.x = x;
		zona.y = y;
		zona.zonaAlterada = true;
		alterado = true;
		return true;
	}

	boolean moverPorto(String id, double x, double y) {
		ZonaEditor zona = zona(id);
		if (zona == null || !zona.possuiPorto()) {
			return false;
		}
		zona.portoX = x;
		zona.portoY = y;
		zona.portoAlterado = true;
		alterado = true;
		return true;
	}

	String gerarConteudo() {
		Matcher matcher = PADRAO_ZONA.matcher(conteudoOriginal);
		StringBuilder resultado = new StringBuilder();
		while (matcher.find()) {
			String tag = matcher.group();
			Map<String, String> atributos = atributos(tag);
			ZonaEditor zona = zona(atributos.get("id"));
			if (zona == null || !zona.alterada()) {
				matcher.appendReplacement(resultado, Matcher.quoteReplacement(tag));
				continue;
			}
			String novoTags = tag;
			if (zona.zonaAlterada) {
				novoTags = definirAtributo(novoTags, "x", formatar(zona.x));
				novoTags = definirAtributo(novoTags, "y", formatar(zona.y));
			}
			if (zona.portoAlterado && zona.portoX != null && zona.portoY != null) {
				novoTags = definirAtributo(novoTags, "porto-x", formatar(zona.portoX));
				novoTags = definirAtributo(novoTags, "porto-y", formatar(zona.portoY));
			}
			matcher.appendReplacement(resultado, Matcher.quoteReplacement(novoTags));
		}
		matcher.appendTail(resultado);
		return resultado.toString();
	}

	void salvar() throws IOException {
		String novoConteudo = gerarConteudo();
		Files.writeString(arquivo, novoConteudo, StandardCharsets.UTF_8);
		conteudoOriginal = novoConteudo;
		for (ZonaEditor zona : zonas) {
			zona.marcarSalva();
		}
		alterado = false;
	}

	static Path resolverArquivoPadrao() {
		String propriedade = System.getProperty(PROPRIEDADE_ARQUIVO);
		if (propriedade != null && !propriedade.isBlank()) {
			return Path.of(propriedade).toAbsolutePath().normalize();
		}
		Path encontrado = procurarMapaXml(Path.of("").toAbsolutePath());
		if (encontrado != null) {
			return encontrado;
		}
		try {
			URL local = MapaXmlEditor.class.getProtectionDomain().getCodeSource().getLocation();
			if (local != null) {
				encontrado = procurarMapaXml(Path.of(local.toURI()));
				if (encontrado != null) {
					return encontrado;
				}
			}
		} catch (URISyntaxException | RuntimeException e) {
			// Sem code source local (por exemplo, execução a partir de JAR).
		}
		return CAMINHO_RELATIVO.toAbsolutePath().normalize();
	}

	private static Path procurarMapaXml(Path inicio) {
		Path atual = inicio;
		for (int nivel = 0; nivel < 8 && atual != null; nivel++, atual = atual.getParent()) {
			Path direto = atual.resolve(CAMINHO_RELATIVO);
			if (Files.isRegularFile(direto)) {
				return direto.normalize();
			}
			if (atual.getFileName() != null && "plugin-mermar".equals(atual.getFileName().toString())) {
				Path modulo = atual.resolve(CAMINHO_MODULO);
				if (Files.isRegularFile(modulo)) {
					return modulo.normalize();
				}
			}
		}
		return null;
	}

	private static List<ZonaEditor> analisar(String conteudo) {
		List<ZonaEditor> zonas = new ArrayList<>();
		Matcher matcher = PADRAO_ZONA.matcher(conteudo);
		int sequenciaPorto = 1;
		while (matcher.find()) {
			Map<String, String> atributos = atributos(matcher.group());
			String id = atributos.get("id");
			if (id == null || id.isBlank()) {
				continue;
			}
			String nome = atributos.getOrDefault("nome", id);
			String porto = atributos.getOrDefault("porto", "");
			String nacionalidade = atributos.getOrDefault("nacionalidade", "");
			String portoId = porto.isBlank() ? "" : String.format(Locale.ROOT, "P%02d", sequenciaPorto++);
			Double x = numero(atributos.get("x"), "x", id);
			Double y = numero(atributos.get("y"), "y", id);
			zonas.add(new ZonaEditor(id, nome, porto, nacionalidade, portoId, x == null ? 0 : x,
					y == null ? 0 : y, numero(atributos.get("porto-x"), "porto-x", id),
					numero(atributos.get("porto-y"), "porto-y", id)));
		}
		return List.copyOf(zonas);
	}

	private static Map<String, String> atributos(String tag) {
		Map<String, String> atributos = new LinkedHashMap<>();
		Matcher matcher = PADRAO_ATRIBUTO.matcher(tag);
		while (matcher.find()) {
			atributos.put(matcher.group(1), matcher.group(2));
		}
		return atributos;
	}

	private static Double numero(String valor, String atributo, String id) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Double.parseDouble(valor.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Atributo " + atributo + " inválido na zona " + id + ": " + valor);
		}
	}

	private static String definirAtributo(String tag, String nome, String valor) {
		Pattern padrao = Pattern.compile("(?<![\\w-])" + Pattern.quote(nome) + "\\s*=\\s*\"[^\"]*\"");
		Matcher matcher = padrao.matcher(tag);
		if (matcher.find()) {
			return matcher.replaceFirst(Matcher.quoteReplacement(nome + "=\"" + valor + "\""));
		}
		int fechamento = tag.endsWith("/>") ? tag.length() - 2 : tag.length() - 1;
		return tag.substring(0, fechamento) + " " + nome + "=\"" + valor + "\"" + tag.substring(fechamento);
	}

	private static String formatar(double valor) {
		if (valor == Math.rint(valor) && Math.abs(valor) < 1_000_000_000d) {
			return Long.toString(Math.round(valor));
		}
		return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
	}
}
