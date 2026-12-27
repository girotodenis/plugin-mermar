package com.dsg.nexusmod.mermar.recursos.catalogo;

import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.booleanoAtributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.booleanoAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.decimalAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.decimalAtributoOpcionalNulo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhos;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.raiz;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.registrarId;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

import org.w3c.dom.Element;

import com.dsg.nexusmod.mermar.dominio.AdjacenciaMapa;
import com.dsg.nexusmod.mermar.dominio.DirecaoMapa;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/** Carrega {@code mapa.xml}: zonas, adjacências e validação de simetria. */
public final class CarregadorMapaXml {

	private static final String ARQUIVO_MAPA = "mapa.xml";

	private CarregadorMapaXml() {
	}

	/**
	 * Carrega {@code mapa.xml}: valida raiz (placeholder/fonte/tipo), lê zonas,
	 * posições, portos, nacionalidades, efeitos locais e adjacências, valida
	 * quantidade oficial quando informada e verifica simetria das adjacências.
	 *
	 * @param classLoader ClassLoader de origem do recurso
	 * @param log         consumidor de avisos (divergências de simetria em mapa
	 *                    placeholder)
	 * @return catálogo de mapa
	 * @throws IllegalStateException em XML, id, quantidade, direção ou
	 *                               nacionalidade inválidos; mapa oficial com
	 *                               adjacências assimétricas falha
	 */
	public static MapaCatalogo carregar(ClassLoader classLoader, Consumer<String> log) {
		return carregarMapa(raiz(classLoader, ARQUIVO_MAPA), log);
	}

	private static MapaCatalogo carregarMapa(Element raiz, Consumer<String> log) {
		boolean placeholderRaiz = booleanoAtributo(raiz, "data-placeholder");
		String fonteRaiz = atributoOpcional(raiz, "fonte");
		// Mapa oficial exige fonte; mapa placeholder raiz dispensa a atribuição.
		if (!placeholderRaiz && fonteRaiz.isEmpty()) {
			throw new IllegalStateException("Mapa não placeholder exige atributo fonte: " + ARQUIVO_MAPA);
		}
		String tipo = atributoOpcional(raiz, "tipo");
		if (!tipo.isEmpty() && !"MAPA".equalsIgnoreCase(tipo)) {
			throw new IllegalStateException("Tipo inválido no catálogo de mapa: " + tipo);
		}
		// -1 significa quantidade oficial não informada (sem validação de total).
		int quantidadeOficial = inteiroAtributoOpcional(raiz, "quantidade-oficial", -1, ARQUIVO_MAPA);
		double transparenciaPadrao = decimalAtributoOpcional(raiz, "transparencia-padrao", 0.75, ARQUIVO_MAPA);
		List<ZonaMapa> zonas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element elemento : filhos(raiz, "zona")) {
			String id = registrarId(ids, elemento, ARQUIVO_MAPA);
			String nome = atributo(elemento, "nome");
			String porto = atributoOpcional(elemento, "porto");
			Nacao nacao = nacionalidadeMapa(atributoOpcional(elemento, "nacionalidade"), id);
			// Zona sem data-placeholder herda o status placeholder da raiz.
			boolean placeholder = booleanoAtributoOpcional(elemento, "data-placeholder", placeholderRaiz);
			if (!placeholder && fonteRaiz.isEmpty() && atributoOpcional(elemento, "fonte").isEmpty()) {
				throw new IllegalStateException("Zona não placeholder exige atributo fonte: " + id);
			}
			Double posicaoX = decimalAtributoOpcionalNulo(elemento, "x", "zona " + id);
			Double posicaoY = decimalAtributoOpcionalNulo(elemento, "y", "zona " + id);
			Double portoX = decimalAtributoOpcionalNulo(elemento, "porto-x", "zona " + id);
			Double portoY = decimalAtributoOpcionalNulo(elemento, "porto-y", "zona " + id);
			double transparencia = decimalAtributoOpcional(elemento, "transparencia", transparenciaPadrao,
					"zona " + id);
			List<AdjacenciaMapa> adjacencias = new ArrayList<>();
			for (Element vizinho : filhos(elemento, "vizinho")) {
				String textoDirecao = atributoOpcional(vizinho, "direcao");
				String borda = atributoOpcional(vizinho, "borda");
				if (textoDirecao.isEmpty() && borda.isEmpty()) {
					throw new IllegalStateException("Adjacência sem borda/direção na zona " + id);
				}
				// Aceita direção ou borda; quando só a direção é dada, a borda é
				// derivada da letra da direção.
				DirecaoMapa direcao = DirecaoMapa.de(textoDirecao.isEmpty() ? borda : textoDirecao);
				if (borda.isEmpty()) {
					borda = direcao.letra();
				}
				adjacencias.add(new AdjacenciaMapa(borda, direcao, atributo(vizinho, "zona")));
			}
			String efeitoLocal = "";
			boolean efeitoConfirmado = false;
			List<Element> efeitos = filhos(elemento, "efeito");
			if (efeitos.size() > 1) {
				throw new IllegalStateException("Elemento <efeito> repetido na zona " + id);
			}
			if (!efeitos.isEmpty()) {
				Element efeito = efeitos.get(0);
				efeitoLocal = efeito.getTextContent().trim();
				efeitoConfirmado = booleanoAtributoOpcional(efeito, "confirmado", false);
			}
			zonas.add(new ZonaMapa(id, nome, porto, nacao, adjacencias, efeitoLocal, efeitoConfirmado, placeholder,
					posicaoX, posicaoY, portoX, portoY, transparencia));
		}
		if (quantidadeOficial >= 0 && zonas.size() != quantidadeOficial) {
			throw new IllegalStateException("Mapa " + ARQUIVO_MAPA + " possui " + zonas.size()
					+ " zonas, divergente da quantidade oficial " + quantidadeOficial);
		}
		MapaCatalogo mapa = new MapaCatalogo(zonas, placeholderRaiz, fonteRaiz);
		List<String> divergencias = mapa.divergenciasSimetria();
		if (!divergencias.isEmpty()) {
			// Assimetria é apenas aviso no mapa placeholder; mapa oficial é rejeitado.
			if (!placeholderRaiz) {
				throw new IllegalStateException("Mapa " + ARQUIVO_MAPA
						+ " não placeholder possui adjacências assimétricas: " + divergencias);
			}
			log.accept(String.format("Catálogo de mapa carregado com %d divergência(s) de simetria: %s",
					divergencias.size(), divergencias));
		}
		return mapa;
	}

	/**
	 * Normaliza a nacionalidade da zona: aceita formas adjetivadas históricas
	 * ({@code INGLESA}, {@code ESPANHOLA}, {@code FRANCESA}, {@code HOLANDESA}),
	 * {@code SEM NACIONALIDADE}/{@code DESCONHECIDA} e nomes de {@link Nacao}.
	 *
	 * @param texto   valor textual do atributo (pode ser {@code null}/branco)
	 * @param zonaId  id da zona para mensagens de erro
	 * @return nacionalidade resolvida ou {@link Nacao#DESCONHECIDA}
	 * @throws IllegalStateException se o valor não for reconhecido
	 */
	private static Nacao nacionalidadeMapa(String texto, String zonaId) {
		if (texto == null || texto.isBlank()) {
			return Nacao.DESCONHECIDA;
		}
		String normalizado = texto.trim().toUpperCase(Locale.ROOT);
		return switch (normalizado) {
			case "DESCONHECIDA", "SEM NACIONALIDADE" -> Nacao.DESCONHECIDA;
			case "INGLESA" -> Nacao.INGLATERRA;
			case "ESPANHOLA" -> Nacao.ESPANHA;
			case "FRANCESA" -> Nacao.FRANCA;
			case "HOLANDESA" -> Nacao.HOLANDA;
			default -> {
				try {
					yield Nacao.valueOf(normalizado);
				} catch (IllegalArgumentException e) {
					throw new IllegalStateException("Nacionalidade inválida na zona " + zonaId + ": " + texto, e);
				}
			}
		};
	}
}
