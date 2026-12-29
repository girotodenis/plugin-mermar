package com.dsg.nexusmod.mermar.recursos.catalogo;

import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhos;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.gerarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroFilho;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.interpretarInteiro;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.itemPlaceholder;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.logarPlaceholderGerado;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.raiz;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.registrarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.textoFilho;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.textoFilhoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.validarQuantidade;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.w3c.dom.Element;

import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/** Carrega {@code navios.xml} e completa embarcações ausentes como placeholders. */
public final class CarregadorNaviosXml {

	private static final String ARQUIVO_NAVIOS = "navios.xml";

	/**
	 * Quantidade oficial declarada na raiz e embarcações carregadas (com
	 * placeholders).
	 *
	 * @param quantidadeOficial total oficial declarado em {@code navios.xml}
	 * @param navios           embarcações carregadas e placeholders gerados
	 */
	public record Resultado(int quantidadeOficial, List<Navio> navios) {
		public Resultado {
			navios = List.copyOf(navios);
		}
	}

	private CarregadorNaviosXml() {
	}

	/**
	 * Carrega {@code navios.xml}. Embarcações faltantes até a quantidade oficial
	 * são completadas com placeholders de tipo desconhecido e atributos zerados,
	 * avisados ao consumidor.
	 *
	 * @param classLoader ClassLoader de origem do recurso
	 * @param log         consumidor de avisos
	 * @return quantidade oficial e lista imutável de embarcações
	 * @throws IllegalStateException em XML, id, quantidade, tipo ou atributos
	 *                               provisórios inválidos
	 */
	public static Resultado carregar(ClassLoader classLoader, Consumer<String> log) {
		Element raizNavios = raiz(classLoader, ARQUIVO_NAVIOS);
		int quantidadeOficial = inteiroAtributo(raizNavios, "quantidade-oficial");
		return new Resultado(quantidadeOficial, carregarNavios(raizNavios, quantidadeOficial, log));
	}

	private static List<Navio> carregarNavios(Element raiz, int quantidadeOficial, Consumer<String> log) {
		List<Navio> itens = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element item : filhos(raiz, "item")) {
			String id = registrarId(ids, item, ARQUIVO_NAVIOS);
			boolean placeholder = itemPlaceholder(item);
			// Miniaturas são opcionais; ausência mantém o valor nulo.
			String textoMiniaturas = textoFilhoOpcional(item, "miniaturas");
			Integer miniaturas = textoMiniaturas.isEmpty() ? null
					: interpretarInteiro(textoMiniaturas, "miniaturas em " + id);
			Navio navio = new Navio(id, TipoNavio.valueOf(textoFilho(item, "tipo")), inteiroFilho(item, "rigidez"),
					inteiroFilho(item, "carga"), inteiroFilho(item, "tripulacao"), inteiroFilho(item, "canhoes"),
					inteiroFilho(item, "manobrabilidade"), placeholder, miniaturas);
			// Garante coerência do modelo: tipo desconhecido só é aceito com
			// atributos provisórios completos (placeholders).
			if (!navio.atributosProvisoriosAplicaveis()) {
				throw new IllegalStateException("Embarcação " + id
						+ " possui tipo desconhecido ou atributos provisórios incompletos");
			}
			itens.add(navio);
		}
		validarQuantidade("EMBARCACAO", itens.size(), quantidadeOficial);
		int sequencia = itens.size() + 1;
		while (itens.size() < quantidadeOficial) {
			String id = gerarId(ids, "NAV", sequencia++);
			itens.add(new Navio(id, TipoNavio.DESCONHECIDO, 0, 0, 0, 0, 0, true));
			logarPlaceholderGerado("EMBARCACAO", id, log);
		}
		return itens;
	}
}
