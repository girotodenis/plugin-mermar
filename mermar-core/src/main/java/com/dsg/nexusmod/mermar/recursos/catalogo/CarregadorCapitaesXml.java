package com.dsg.nexusmod.mermar.recursos.catalogo;

import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.booleanoAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.carregarParametros;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhoUnico;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhos;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.gerarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributo;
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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import org.w3c.dom.Element;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/** Carrega {@code capitaes.xml}, resolvendo porto de origem e nacionalidade pelo mapa. */
public final class CarregadorCapitaesXml {

	private static final String ARQUIVO_CAPITAES = "capitaes.xml";

	/** Quantidade oficial declarada na raiz e capitães carregados (com placeholders). */
	public record Resultado(int quantidadeOficial, List<Capitao> capitaes) {
		public Resultado {
			capitaes = List.copyOf(capitaes);
		}
	}

	private CarregadorCapitaesXml() {
	}

	public static Resultado carregar(ClassLoader classLoader, MapaCatalogo mapa, Consumer<String> log) {
		Element raizCapitaes = raiz(classLoader, ARQUIVO_CAPITAES);
		int quantidadeOficial = inteiroAtributo(raizCapitaes, "quantidade-oficial");
		return new Resultado(quantidadeOficial, carregarCapitaes(raizCapitaes, quantidadeOficial, mapa, log));
	}

	private static HabilidadeCapitao carregarHabilidade(Element item, String id) {
		List<Element> encontradas = filhos(item, "habilidade");
		if (encontradas.isEmpty()) {
			return null;
		}
		if (encontradas.size() > 1) {
			throw new IllegalStateException("Elemento <habilidade> repetido no capitão " + id);
		}
		Element habilidade = encontradas.get(0);
		return new HabilidadeCapitao(atributo(habilidade, "codigo"),
				carregarParametros(habilidade, "parametro", "capitão " + id),
				booleanoAtributoOpcional(habilidade, "confirmado", false));
	}

	private static List<Capitao> carregarCapitaes(Element raiz, int quantidadeOficial, MapaCatalogo mapa,
			Consumer<String> log) {
		List<Capitao> itens = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		Map<String, ZonaMapa> portos = mapa == null ? Map.of() : mapa.portosPorId();
		for (Element item : filhos(raiz, "item")) {
			String id = registrarId(ids, item, ARQUIVO_CAPITAES);
			boolean placeholder = itemPlaceholder(item);
			String porto = resolverPortoOrigem(textoFilho(item, "porto-origem"), mapa);
			Nacao nacionalidade = nacionalidadeCapitao(item, portos.get(porto), id);
			Element pericias = filhoUnico(item, "pericias");
			itens.add(new Capitao(id, textoFilho(item, "nome"), nacionalidade, porto,
					new Pericias(inteiroAtributo(pericias, "navegacao"), inteiroAtributo(pericias, "rastrear"),
							inteiroAtributo(pericias, "lideranca"), inteiroAtributo(pericias, "influencia")),
					textoFilho(item, "habilidade-especial"), placeholder, carregarHabilidade(item, id)));
		}
		validarQuantidade("CAPITAO", itens.size(), quantidadeOficial);
		int sequencia = itens.size() + 1;
		while (itens.size() < quantidadeOficial) {
			int numero = sequencia++;
			String id = gerarId(ids, "CAP", numero);
			// Porto provisório do mapa placeholder (P01..P16) para permitir o
			// protótipo jogável; o conteúdo oficial segue pendente de conferência.
			String portoPlaceholder = String.format("P%02d", Math.min(16, numero));
			itens.add(new Capitao(id, "[placeholder] Capitão — conteúdo pendente", Nacao.DESCONHECIDA,
					portoPlaceholder, Pericias.desconhecidas(),
					"[placeholder] Habilidade especial pendente de confirmação", true));
			logarPlaceholderGerado("CAPITAO", id, log);
		}
		return itens;
	}

	/**
	 * Resolve o porto de origem para o id do mapa ({@code Pxx}) quando o valor
	 * informado coincide com um id ou nome de porto do catálogo. Valores fora
	 * do mapa são preservados para que a preparação recuse o capitão confirmado
	 * com {@code CONTEUDO_INSUFICIENTE}.
	 */
	private static String resolverPortoOrigem(String texto, MapaCatalogo mapa) {
		String valor = texto.trim();
		if (mapa != null) {
			if (mapa.portosPorId().containsKey(valor)) {
				return valor;
			}
			Optional<String> porNome = mapa.portoIdPorNome(valor);
			if (porNome.isPresent()) {
				return porNome.get();
			}
		}
		return valor;
	}

	private static Nacao nacionalidadeCapitao(Element item, ZonaMapa zona, String id) {
		String texto = textoFilhoOpcional(item, "nacionalidade");
		if (!texto.isBlank()) {
			Nacao explicita;
			try {
				explicita = Nacao.valueOf(texto.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				throw new IllegalStateException("Nacionalidade inválida no capitão " + id + ": " + texto, e);
			}
			if (explicita != Nacao.DESCONHECIDA) {
				return explicita;
			}
		}
		return zona == null ? Nacao.DESCONHECIDA : zona.nacao();
	}
}
