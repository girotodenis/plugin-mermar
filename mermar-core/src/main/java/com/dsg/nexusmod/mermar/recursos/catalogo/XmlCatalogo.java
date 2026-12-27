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

	/**
	 * Abre o arquivo {@code mermar/catalogos/<arquivo>} pelo ClassLoader e
	 * devolve a raiz {@code <catalogo>}. O parser DOM é configurado sem DOCTYPE,
	 * entidades externas, XInclude, expansão de entidades nem acesso a
	 * DTD/esquemas externos.
	 *
	 * @param classLoader ClassLoader de origem do recurso
	 * @param arquivo     nome do arquivo dentro de {@code mermar/catalogos/}
	 * @return elemento raiz validado como {@code <catalogo>}
	 * @throws IllegalStateException se o recurso não existir, falhar a leitura ou
	 *                               a raiz for inválida
	 */
	static Element raiz(ClassLoader classLoader, String arquivo) {
		String caminho = DIRETORIO + arquivo;
		try (InputStream entrada = classLoader.getResourceAsStream(caminho)) {
			if (entrada == null) {
				throw new IllegalStateException("Recurso de catálogo não encontrado: " + caminho);
			}
			DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
			// Parser DOM restrito: sem DOCTYPE, entidades externas, XInclude ou
			// expansão de entidades.
			fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			fabrica.setFeature("http://xml.org/sax/features/external-general-entities", false);
			fabrica.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			// Bloqueia acesso a DTD e esquema externos via JAXP.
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

	/**
	 * Lê filhos {@code <nomeFilho nome="..." valor="..."/>} para um mapa que
	 * preserva a ordem de inserção. Repetições de {@code nome} sobrescrevem o
	 * valor sem alterar a posição original.
	 *
	 * @param pai        elemento pai
	 * @param nomeFilho  tag dos filhos lidos
	 * @param contexto   descrição do contexto de leitura
	 * @return mapa de parâmetros na ordem de leitura
	 */
	static Map<String, String> carregarParametros(Element pai, String nomeFilho, String contexto) {
		Map<String, String> parametros = new LinkedHashMap<>();
		for (Element elemento : filhos(pai, nomeFilho)) {
			String nome = atributo(elemento, "nome");
			String valor = atributo(elemento, "valor");
			parametros.put(nome, valor);
		}
		return parametros;
	}

	/**
	 * @param elemento elemento XML
	 * @param nome     nome do atributo
	 * @return valor aparado do atributo ou string vazia se ausente
	 */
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

	/**
	 * Lê um enum opcional sem diferenciar caixa; atributo ausente/vazio retorna
	 * {@code null} e valor desconhecido falha com {@link IllegalStateException}.
	 *
	 * @param elemento elemento XML
	 * @param nome     nome do atributo
	 * @param tipo     classe do enum
	 * @param contexto descrição usada em mensagens de erro
	 * @param <E>      tipo do enum
	 * @return valor do enum ou {@code null}
	 */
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

	/**
	 * Registra o id obrigatório do item e rejeita duplicidade dentro do arquivo.
	 *
	 * @param ids     conjunto de ids já vistos no arquivo
	 * @param item    elemento do item
	 * @param arquivo nome do arquivo para mensagem de erro
	 * @return id registrado
	 * @throws IllegalStateException se o id faltar/vazio ou estiver duplicado
	 */
	static String registrarId(Set<String> ids, Element item, String arquivo) {
		String id = atributo(item, "id");
		if (!ids.add(id)) {
			throw new IllegalStateException("Id duplicado em " + arquivo + ": " + id);
		}
		return id;
	}

	/**
	 * Indica se o item é placeholder ({@code data-placeholder}) e exige atributo
	 * {@code fonte} em itens oficiais (não placeholder).
	 *
	 * @param item elemento do item
	 * @return {@code true} se o item for placeholder
	 * @throws IllegalStateException se o item não for placeholder e não possuir
	 *                               {@code fonte}
	 */
	static boolean itemPlaceholder(Element item) {
		boolean placeholder = booleanoAtributo(item, "data-placeholder");
		if (!placeholder && !item.hasAttribute("fonte")) {
			throw new IllegalStateException("Item não placeholder exige atributo fonte: " + item.getAttribute("id"));
		}
		return placeholder;
	}

	/**
	 * Rejeita famílias que excedem a quantidade oficial declarada.
	 *
	 * @param familia          nome da família para mensagem de erro
	 * @param carregados       quantidade de itens efetivamente carregados
	 * @param quantidadeOficial quantidade declarada na raiz/família
	 * @throws IllegalStateException se {@code carregados > quantidadeOficial}
	 */
	static void validarQuantidade(String familia, int carregados, int quantidadeOficial) {
		if (carregados > quantidadeOficial) {
			throw new IllegalStateException("Família " + familia + " possui " + carregados
					+ " itens, acima da quantidade oficial " + quantidadeOficial);
		}
	}

	/**
	 * Gera um id único no formato {@code <PREFIXO>-PLACEHOLDER-NN} a partir da
	 * sequência informada, incrementando até evitar colisões com ids existentes.
	 *
	 * @param ids             conjunto de ids já usados (atualizado com o id novo)
	 * @param prefixo         prefixo do agregado
	 * @param sequenciaInicial primeiro número tentado
	 * @return id de placeholder único
	 */
	static String gerarId(Set<String> ids, String prefixo, int sequenciaInicial) {
		int sequencia = sequenciaInicial;
		String id;
		do {
			id = String.format("%s-PLACEHOLDER-%02d", prefixo, sequencia++);
		} while (!ids.add(id));
		return id;
	}

	/**
	 * Emite aviso padronizado de placeholder gerado.
	 *
	 * @param familia família do item ausente
	 * @param id      id do placeholder gerado
	 * @param log     consumidor de avisos
	 */
	static void logarPlaceholderGerado(String familia, String id, Consumer<String> log) {
		log.accept(String.format(
				"Catálogo Mermar — item ausente em %s representado por placeholder identificado: %s", familia, id));
	}

	/**
	 * @param pai  elemento pai
	 * @param nome tag dos filhos diretos procurados
	 * @return filhos diretos com a tag informada, na ordem do documento
	 */
	static List<Element> filhos(Element pai, String nome) {
		List<Element> resultado = new ArrayList<>();
		for (Node no = pai.getFirstChild(); no != null; no = no.getNextSibling()) {
			if (no instanceof Element elemento && nome.equals(elemento.getTagName())) {
				resultado.add(elemento);
			}
		}
		return resultado;
	}

	/**
	 * @param pai  elemento pai
	 * @param nome tag do filho obrigatório
	 * @return único filho com a tag informada
	 * @throws IllegalStateException se houver zero ou mais de um filho
	 */
	static Element filhoUnico(Element pai, String nome) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.size() != 1) {
			throw new IllegalStateException("Esperado exatamente um elemento <" + nome + "> em <" + pai.getTagName()
					+ ">, encontrado(s): " + encontrados.size());
		}
		return encontrados.get(0);
	}

	/**
	 * @param pai  elemento pai
	 * @param nome tag do filho obrigatório
	 * @return texto aparado do filho único
	 * @throws IllegalStateException se o filho faltar/repetir ou o texto for vazio
	 */
	static String textoFilho(Element pai, String nome) {
		String texto = filhoUnico(pai, nome).getTextContent().trim();
		if (texto.isEmpty()) {
			throw new IllegalStateException("Texto vazio em <" + nome + "> de <" + pai.getTagName() + ">");
		}
		return texto;
	}

	/**
	 * @param pai  elemento pai
	 * @param nome tag do filho opcional
	 * @return texto aparado do filho, ou string vazia se ausente
	 * @throws IllegalStateException se o filho aparecer mais de uma vez
	 */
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

	/**
	 * @param pai  elemento pai
	 * @param nome tag do filho obrigatório
	 * @return inteiro interpretado do texto do filho
	 */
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

	/**
	 * @param elemento elemento XML
	 * @param nome     nome do atributo obrigatório
	 * @return valor aparado e não vazio
	 * @throws IllegalStateException se o atributo faltar ou estiver vazio
	 */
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

	/**
	 * @param elemento elemento XML
	 * @param nome     nome do atributo obrigatório
	 * @return inteiro do atributo
	 */
	static int inteiroAtributo(Element elemento, String nome) {
		return interpretarInteiro(atributo(elemento, nome), nome);
	}

	/**
	 * @param elemento elemento XML
	 * @param nome     nome do atributo obrigatório
	 * @return booleano do atributo ({@code true}/{@code false})
	 */
	static boolean booleanoAtributo(Element elemento, String nome) {
		return interpretarBooleano(atributo(elemento, nome), nome);
	}

	/**
	 * @param valor    texto numérico inteiro
	 * @param contexto descrição para mensagem de erro
	 * @return valor inteiro
	 * @throws IllegalStateException se o texto não for um inteiro válido
	 */
	static int interpretarInteiro(String valor, String contexto) {
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Valor inteiro inválido para " + contexto + ": " + valor, e);
		}
	}

	/**
	 * Aceita estritamente {@code true} ou {@code false} (sem diferenciar caixa).
	 *
	 * @param valor    texto booleano
	 * @param contexto descrição para mensagem de erro
	 * @return valor booleano
	 * @throws IllegalStateException para qualquer outro texto
	 */
	static boolean interpretarBooleano(String valor, String contexto) {
		if ("true".equalsIgnoreCase(valor)) {
			return true;
		}
		if ("false".equalsIgnoreCase(valor)) {
			return false;
		}
		throw new IllegalStateException("Valor booleano inválido para " + contexto + ": " + valor);
	}

	/**
	 * Interpreta decimal finito (rejeita {@code NaN} e infinitos).
	 *
	 * @param valor    texto decimal
	 * @param contexto descrição para mensagem de erro
	 * @return valor decimal finito
	 * @throws IllegalStateException se o texto não for decimal finito válido
	 */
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
