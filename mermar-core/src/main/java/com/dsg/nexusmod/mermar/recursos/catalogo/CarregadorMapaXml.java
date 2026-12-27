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

	public static MapaCatalogo carregar(ClassLoader classLoader, Consumer<String> log) {
		return carregarMapa(raiz(classLoader, ARQUIVO_MAPA), log);
	}

	private static MapaCatalogo carregarMapa(Element raiz, Consumer<String> log) {
		boolean placeholderRaiz = booleanoAtributo(raiz, "data-placeholder");
		String fonteRaiz = atributoOpcional(raiz, "fonte");
		if (!placeholderRaiz && fonteRaiz.isEmpty()) {
			throw new IllegalStateException("Mapa não placeholder exige atributo fonte: " + ARQUIVO_MAPA);
		}
		String tipo = atributoOpcional(raiz, "tipo");
		if (!tipo.isEmpty() && !"MAPA".equalsIgnoreCase(tipo)) {
			throw new IllegalStateException("Tipo inválido no catálogo de mapa: " + tipo);
		}
		int quantidadeOficial = inteiroAtributoOpcional(raiz, "quantidade-oficial", -1, ARQUIVO_MAPA);
		double transparenciaPadrao = decimalAtributoOpcional(raiz, "transparencia-padrao", 0.75, ARQUIVO_MAPA);
		List<ZonaMapa> zonas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element elemento : filhos(raiz, "zona")) {
			String id = registrarId(ids, elemento, ARQUIVO_MAPA);
			String nome = atributo(elemento, "nome");
			String porto = atributoOpcional(elemento, "porto");
			Nacao nacao = nacionalidadeMapa(atributoOpcional(elemento, "nacionalidade"), id);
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
			if (!placeholderRaiz) {
				throw new IllegalStateException("Mapa " + ARQUIVO_MAPA
						+ " não placeholder possui adjacências assimétricas: " + divergencias);
			}
			log.accept(String.format("Catálogo de mapa carregado com %d divergência(s) de simetria: %s",
					divergencias.size(), divergencias));
		}
		return mapa;
	}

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
