package com.dsg.nexusmod.mermar.recursos.catalogo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * Helpers XML compartilhados pelos carregadores do catálogo: leitura segura
 * dos arquivos, acesso a atributos/filhos, conversão de valores e validação
 * básica de itens e placeholders. Mantém as mensagens de erro e avisos
 * emitidos pelo carregamento.
 */
final class XmlCatalogo {

	private static final String DIRETORIO = "mermar/catalogos/";

	private XmlCatalogo() {
	}

	static Element raiz(ClassLoader classLoader, String arquivo) {
		String caminho = DIRETORIO + arquivo;
		try (InputStream entrada = classLoader.getResourceAsStream(caminho)) {
			if (entrada == null) {
				throw new IllegalStateException("Recurso de catálogo não encontrado: " + caminho);
			}
			DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
			fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			fabrica.setFeature("http://xml.org/sax/features/external-general-entities", false);
			fabrica.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
			fabrica.setXIncludeAware(false);
			fabrica.setExpandEntityReferences(false);
			Document documento = fabrica.newDocumentBuilder().parse(entrada);
			Element raiz = documento.getDocumentElement();
			if (!"catalogo".equals(raiz.getTagName())) {
				throw new IllegalStateException("Raiz inválida em " + caminho + ": " + raiz.getTagName());
			}
			return raiz;
		} catch (IOException | SAXException | ParserConfigurationException e) {
			throw new IllegalStateException("Falha ao ler catálogo: " + caminho, e);
		}
	}

	static Map<String, String> carregarParametros(Element pai, String nomeFilho, String contexto) {
		Map<String, String> parametros = new LinkedHashMap<>();
		for (Element elemento : filhos(pai, nomeFilho)) {
			String nome = atributo(elemento, "nome");
			String valor = atributo(elemento, "valor");
			parametros.put(nome, valor);
		}
		return parametros;
	}

	static String atributoOpcional(Element elemento, String nome) {
		if (!elemento.hasAttribute(nome)) {
			return "";
		}
		return elemento.getAttribute(nome).trim();
	}

	static int inteiroAtributoOpcional(Element elemento, String nome, int padrao, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarInteiro(valor, nome + " em " + contexto);
	}

	static boolean booleanoAtributoOpcional(Element elemento, String nome, boolean padrao) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarBooleano(valor, nome + " em <" + elemento.getTagName() + ">");
	}

	static double decimalAtributoOpcional(Element elemento, String nome, double padrao, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarDecimal(valor, nome + " em " + contexto);
	}

	static Double decimalAtributoOpcionalNulo(Element elemento, String nome, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return null;
		}
		return interpretarDecimal(valor, nome + " em " + contexto);
	}

	static <E extends Enum<E>> E enumAtributoOpcional(Element elemento, String nome, Class<E> tipo,
			String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return null;
		}
		try {
			return Enum.valueOf(tipo, valor.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new IllegalStateException("Valor inválido para " + nome + " em " + contexto + ": " + valor, e);
		}
	}

	static String registrarId(Set<String> ids, Element item, String arquivo) {
		String id = atributo(item, "id");
		if (!ids.add(id)) {
			throw new IllegalStateException("Id duplicado em " + arquivo + ": " + id);
		}
		return id;
	}

	static boolean itemPlaceholder(Element item) {
		boolean placeholder = booleanoAtributo(item, "data-placeholder");
		if (!placeholder && !item.hasAttribute("fonte")) {
			throw new IllegalStateException("Item não placeholder exige atributo fonte: " + item.getAttribute("id"));
		}
		return placeholder;
	}

	static void validarQuantidade(String familia, int carregados, int quantidadeOficial) {
		if (carregados > quantidadeOficial) {
			throw new IllegalStateException("Família " + familia + " possui " + carregados
					+ " itens, acima da quantidade oficial " + quantidadeOficial);
		}
	}

	static String gerarId(Set<String> ids, String prefixo, int sequenciaInicial) {
		int sequencia = sequenciaInicial;
		String id;
		do {
			id = String.format("%s-PLACEHOLDER-%02d", prefixo, sequencia++);
		} while (!ids.add(id));
		return id;
	}

	static void logarPlaceholderGerado(String familia, String id, Consumer<String> log) {
		log.accept(String.format(
				"Catálogo Mermar — item ausente em %s representado por placeholder identificado: %s", familia, id));
	}

	static List<Element> filhos(Element pai, String nome) {
		List<Element> resultado = new ArrayList<>();
		for (Node no = pai.getFirstChild(); no != null; no = no.getNextSibling()) {
			if (no instanceof Element elemento && nome.equals(elemento.getTagName())) {
				resultado.add(elemento);
			}
		}
		return resultado;
	}

	static Element filhoUnico(Element pai, String nome) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.size() != 1) {
			throw new IllegalStateException("Esperado exatamente um elemento <" + nome + "> em <" + pai.getTagName()
					+ ">, encontrado(s): " + encontrados.size());
		}
		return encontrados.get(0);
	}

	static String textoFilho(Element pai, String nome) {
		String texto = filhoUnico(pai, nome).getTextContent().trim();
		if (texto.isEmpty()) {
			throw new IllegalStateException("Texto vazio em <" + nome + "> de <" + pai.getTagName() + ">");
		}
		return texto;
	}

	static String textoFilhoOpcional(Element pai, String nome) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.isEmpty()) {
			return "";
		}
		if (encontrados.size() > 1) {
			throw new IllegalStateException("Elemento <" + nome + "> repetido em <" + pai.getTagName() + ">");
		}
		return encontrados.get(0).getTextContent().trim();
	}

	static int inteiroFilho(Element pai, String nome) {
		return interpretarInteiro(textoFilho(pai, nome), nome);
	}

	static boolean booleanoFilho(Element pai, String nome, boolean padrao) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.isEmpty()) {
			return padrao;
		}
		if (encontrados.size() > 1) {
			throw new IllegalStateException("Elemento <" + nome + "> repetido em <" + pai.getTagName() + ">");
		}
		return interpretarBooleano(encontrados.get(0).getTextContent().trim(), nome);
	}

	static String atributo(Element elemento, String nome) {
		if (!elemento.hasAttribute(nome)) {
			throw new IllegalStateException("Atributo obrigatório ausente: " + nome + " em <" + elemento.getTagName()
					+ ">");
		}
		String valor = elemento.getAttribute(nome).trim();
		if (valor.isEmpty()) {
			throw new IllegalStateException("Atributo vazio: " + nome + " em <" + elemento.getTagName() + ">");
		}
		return valor;
	}

	static int inteiroAtributo(Element elemento, String nome) {
		return interpretarInteiro(atributo(elemento, nome), nome);
	}

	static boolean booleanoAtributo(Element elemento, String nome) {
		return interpretarBooleano(atributo(elemento, nome), nome);
	}

	static int interpretarInteiro(String valor, String contexto) {
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Valor inteiro inválido para " + contexto + ": " + valor, e);
		}
	}

	static boolean interpretarBooleano(String valor, String contexto) {
		if ("true".equalsIgnoreCase(valor)) {
			return true;
		}
		if ("false".equalsIgnoreCase(valor)) {
			return false;
		}
		throw new IllegalStateException("Valor booleano inválido para " + contexto + ": " + valor);
	}

	static double interpretarDecimal(String valor, String contexto) {
		try {
			double numero = Double.parseDouble(valor);
			if (!Double.isFinite(numero)) {
				throw new NumberFormatException("valor não finito");
			}
			return numero;
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Valor decimal inválido para " + contexto + ": " + valor, e);
		}
	}
}
