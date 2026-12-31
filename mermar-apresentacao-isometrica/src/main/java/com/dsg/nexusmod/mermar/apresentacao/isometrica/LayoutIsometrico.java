package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Layout geométrico isométrico do tabuleiro: lê e valida o recurso JSON
 * {@code /mermar/isometrico/mapa-isometrico.json} contra o {@code mapa.xml}
 * ({@link MapaCatalogo}).
 *
 * <p>O JSON contém apenas geometria (versão, dimensões do mundo 2:1, polígonos
 * e âncoras das 17 zonas {@code Z01..Z17}, polígonos/âncoras dos 16 portos
 * {@code P01..P16} na zona correta e slots de navios/NPCs por zona). As
 * posições relativas acompanham as coordenadas 2D de {@code mapa.xml}
 * ({@code x}/{@code y} e {@code porto-x}/{@code porto-y}); os polígonos das
 * zonas são células de Voronoi recortadas no retângulo do mundo. Nomes,
 * vizinhos, efeitos e nacionalidades não são duplicados aqui: continuam sendo
 * fonte do {@code mapa.xml}. A zona {@code Z17} (Mar do Caribe) não possui
 * porto.
 *
 * <p>Invariantes validadas na carga: dimensões positivas e proporção 2:1;
 * exatamente as 17 zonas do mapa, sem IDs duplicados, desconhecidos ou
 * ausentes; exatamente os 16 portos {@code P01..P16} de
 * {@link MapaCatalogo#portosPorId()} com {@code zonaId} correspondente, sem
 * duplicados/desconhecidos; polígonos com pelo menos 3 vértices, área positiva
 * e dentro do mundo; âncoras e slots de navio/NPC dentro do polígono da zona;
 * porto (polígono e âncora) contido na sua zona. As classes são imutáveis e de
 * lógica pura (sem Swing).
 */
public final class LayoutIsometrico {

	/** Caminho absoluto do recurso do layout no classpath do módulo. */
	public static final String RECURSO = "/mermar/isometrico/mapa-isometrico.json";

	/** Versão de formato suportada pelo leitor. */
	public static final int VERSAO_SUPORTADA = 1;

	/**
	 * Largura nominal em unidades de mundo do sprite/área clicável do porto
	 * (180, proporção 4:3). Independente do polígono geométrico do porto no JSON,
	 * que serve apenas para hit-test/validação da célula.
	 */
	public static final double PORTO_LARGURA_MUNDO = 180.0;

	/** Altura nominal em unidades de mundo do sprite/área clicável do porto (135, 4:3). */
	public static final double PORTO_ALTURA_MUNDO = 135.0;

	/** Margem da base do pivô do porto em unidades de mundo (base em y = altura - 16). */
	public static final double PORTO_MARGEM_BASE_MUNDO = 16.0;

	private static final double EPS = 1e-9;

	private final int versao;
	private final double mundoLargura;
	private final double mundoAltura;
	private final String origem;
	private final String proporcao;
	private final String unidade;
	private final List<ZonaIsometrica> zonas;
	private final List<PortoIsometrico> portos;
	private final Map<String, ZonaIsometrica> zonasPorId;
	private final Map<String, PortoIsometrico> portosPorId;

	private LayoutIsometrico(int versao, double mundoLargura, double mundoAltura, String origem,
			String proporcao, String unidade, List<ZonaIsometrica> zonas, List<PortoIsometrico> portos) {
		this.versao = versao;
		this.mundoLargura = mundoLargura;
		this.mundoAltura = mundoAltura;
		this.origem = origem;
		this.proporcao = proporcao;
		this.unidade = unidade;
		this.zonas = List.copyOf(zonas);
		this.portos = List.copyOf(portos);
		Map<String, ZonaIsometrica> mapaZonas = new LinkedHashMap<>();
		for (ZonaIsometrica zona : this.zonas) {
			mapaZonas.put(zona.id(), zona);
		}
		this.zonasPorId = Collections.unmodifiableMap(mapaZonas);
		Map<String, PortoIsometrico> mapaPortos = new LinkedHashMap<>();
		for (PortoIsometrico porto : this.portos) {
			mapaPortos.put(porto.id(), porto);
		}
		this.portosPorId = Collections.unmodifiableMap(mapaPortos);
	}

	/**
	 * Carrega o layout padrão do classpath e valida contra o {@code mapa.xml}
	 * oficial ({@link CatalogoXml#carregar()}).
	 *
	 * @return layout isométrico validado
	 * @throws LayoutIsometricoException se o recurso estiver ausente, malformado
	 *         ou divergente do {@code mapa.xml}
	 */
	public static LayoutIsometrico carregar() {
		return carregar(CatalogoXml.carregar().mapa());
	}

	/**
	 * Carrega o layout padrão do classpath usando um {@link MapaCatalogo} já
	 * disponível, sem chamar {@link CatalogoXml#carregar()}. Indicado para
	 * carregamento em thread de fundo (fora da EDT) quando o chamador já possui
	 * o catálogo da partida.
	 *
	 * @param mapa catálogo do mapa usado como fonte de verdade (não nulo)
	 * @return layout isométrico validado
	 * @throws LayoutIsometricoException se o recurso estiver ausente, malformado
	 *         ou divergente do mapa
	 */
	public static LayoutIsometrico carregar(MapaCatalogo mapa) {
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		InputStream entrada = LayoutIsometrico.class.getResourceAsStream(RECURSO);
		if (entrada == null) {
			throw new LayoutIsometricoException("Recurso de layout isométrico ausente: " + RECURSO);
		}
		try (InputStream in = entrada) {
			return carregar(in, mapa);
		} catch (IOException e) {
			throw new LayoutIsometricoException("Falha ao ler layout isométrico: " + e.getMessage(), e);
		}
	}

	/**
	 * Lê o layout de um {@link InputStream} em UTF-8 e valida contra o mapa.
	 *
	 * @param entrada fluxo com o JSON do layout (não nulo)
	 * @param mapa catálogo do mapa usado como fonte de verdade (não nulo)
	 * @return layout isométrico validado
	 * @throws LayoutIsometricoException se o JSON for inválido ou divergente do mapa
	 */
	public static LayoutIsometrico carregar(InputStream entrada, MapaCatalogo mapa) {
		Objects.requireNonNull(entrada, "entrada do layout é obrigatória");
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		try {
			String json = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
			return deJson(json, mapa);
		} catch (IOException e) {
			throw new LayoutIsometricoException("Falha ao ler layout isométrico: " + e.getMessage(), e);
		}
	}

	/**
	 * Interpreta o texto JSON do layout e valida contra o mapa.
	 *
	 * @param json texto JSON do layout
	 * @param mapa catálogo do mapa usado como fonte de verdade
	 * @return layout isométrico validado
	 * @throws LayoutIsometricoException se o JSON for inválido ou divergente do mapa
	 */
	public static LayoutIsometrico deJson(String json, MapaCatalogo mapa) {
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		Object raiz = JsonIsometrico.ler(json);
		Map<String, Object> objeto = comoMapa(raiz, "raiz do layout");
		int versao = comoInteiro(obter(objeto, "versao", "raiz"), "versao");
		if (versao != VERSAO_SUPORTADA) {
			throw erro("Versão de layout isométrico não suportada: " + versao
					+ " (esperada " + VERSAO_SUPORTADA + ")");
		}
		Map<String, Object> mundo = comoMapa(obter(objeto, "mundo", "raiz"), "mundo");
		double mundoLargura = comoNumeroPositivo(obter(mundo, "largura", "mundo"), "mundo.largura");
		double mundoAltura = comoNumeroPositivo(obter(mundo, "altura", "mundo"), "mundo.altura");
		String origem = comoTexto(obter(mundo, "origem", "mundo"), "mundo.origem");
		if (!"TOPO_ESQUERDA".equalsIgnoreCase(origem)) {
			throw erro("Origem do mundo inválida: " + origem + " (esperada TOPO_ESQUERDA)");
		}
		String proporcao = comoTexto(obter(mundo, "proporcao", "mundo"), "mundo.proporcao");
		if (!"2:1".equals(proporcao.replace(" ", ""))) {
			throw erro("Proporção do mundo inválida: " + proporcao + " (esperada 2:1)");
		}
		String unidade = mundo.containsKey("unidade")
				? comoTexto(obter(mundo, "unidade", "mundo"), "mundo.unidade")
				: "px";

		List<ZonaIsometrica> zonas = lerZonas(comoLista(obter(objeto, "zonas", "raiz"), "zonas"),
				mundoLargura, mundoAltura);
		List<PortoIsometrico> portos = lerPortos(
				comoLista(obter(objeto, "portos", "raiz"), "portos"), mundoLargura, mundoAltura);
		LayoutIsometrico layout = new LayoutIsometrico(versao, mundoLargura, mundoAltura, origem,
				proporcao, unidade, zonas, portos);
		layout.validarContraMapa(mapa);
		return layout;
	}

	private static List<ZonaIsometrica> lerZonas(List<Object> lista, double mundoLargura, double mundoAltura) {
		List<ZonaIsometrica> zonas = new ArrayList<>(lista.size());
		Set<String> ids = new LinkedHashSet<>();
		for (int i = 0; i < lista.size(); i++) {
			String contexto = "zonas[" + i + "]";
			Map<String, Object> objeto = comoMapa(lista.get(i), contexto);
			String id = comoTexto(obter(objeto, "id", contexto), contexto + ".id");
			if (!ids.add(id)) {
				throw erro("Zona duplicada no layout isométrico: " + id);
			}
			PoligonoIsometrico poligono = lerPoligono(obter(objeto, "poligono", contexto),
					contexto + ".poligono", mundoLargura, mundoAltura);
			Ponto2D ancora = lerPonto(obter(objeto, "ancora", contexto), contexto + ".ancora");
			if (!poligono.contem(ancora)) {
				throw erro("Âncora da zona " + id + " fora do polígono");
			}
			List<Ponto2D> ancorasNavio = lerPontos(
					comoLista(obter(objeto, "ancorasNavio", contexto), contexto + ".ancorasNavio"),
					contexto + ".ancorasNavio", poligono, id, "navio");
			if (ancorasNavio.isEmpty()) {
				throw erro("Zona " + id + " sem âncoras de navio");
			}
			List<Ponto2D> ancorasNpc = lerPontos(
					comoLista(obter(objeto, "ancorasNpc", contexto), contexto + ".ancorasNpc"),
					contexto + ".ancorasNpc", poligono, id, "NPC");
			if (ancorasNpc.isEmpty()) {
				throw erro("Zona " + id + " sem âncoras de NPC");
			}
			zonas.add(new ZonaIsometrica(id, poligono, ancora, ancorasNavio, ancorasNpc));
		}
		return zonas;
	}

	private static List<Ponto2D> lerPontos(List<Object> lista, String contexto, PoligonoIsometrico poligono,
			String zonaId, String tipo) {
		List<Ponto2D> pontos = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			Ponto2D ponto = lerPonto(lista.get(i), contexto + "[" + i + "]");
			if (!poligono.contem(ponto)) {
				throw erro("Âncora de " + tipo + " fora da zona " + zonaId + ": (" + ponto.x() + ", "
						+ ponto.y() + ")");
			}
			pontos.add(ponto);
		}
		return pontos;
	}

	private static List<PortoIsometrico> lerPortos(List<Object> lista, double mundoLargura,
			double mundoAltura) {
		List<PortoIsometrico> portos = new ArrayList<>(lista.size());
		Set<String> ids = new LinkedHashSet<>();
		Set<String> zonasComPorto = new LinkedHashSet<>();
		for (int i = 0; i < lista.size(); i++) {
			String contexto = "portos[" + i + "]";
			Map<String, Object> objeto = comoMapa(lista.get(i), contexto);
			String id = comoTexto(obter(objeto, "id", contexto), contexto + ".id");
			if (!ids.add(id)) {
				throw erro("Porto duplicado no layout isométrico: " + id);
			}
			String zonaId = comoTexto(obter(objeto, "zonaId", contexto), contexto + ".zonaId");
			if (!zonasComPorto.add(zonaId)) {
				throw erro("Zona com mais de um porto no layout isométrico: " + zonaId);
			}
			PoligonoIsometrico poligono = lerPoligono(obter(objeto, "poligono", contexto),
					contexto + ".poligono", mundoLargura, mundoAltura);
			Ponto2D ancora = lerPonto(obter(objeto, "ancora", contexto), contexto + ".ancora");
			if (!poligono.contem(ancora)) {
				throw erro("Âncora do porto " + id + " fora do seu polígono");
			}
			portos.add(new PortoIsometrico(id, zonaId, poligono, ancora));
		}
		return portos;
	}

	private void validarContraMapa(MapaCatalogo mapa) {
		Set<String> zonasEsperadas = mapa.porId().keySet();
		for (ZonaIsometrica zona : zonas) {
			if (!zonasEsperadas.contains(zona.id())) {
				throw erro("Zona desconhecida no layout isométrico: " + zona.id());
			}
		}
		for (String esperada : zonasEsperadas) {
			if (!zonasPorId.containsKey(esperada)) {
				throw erro("Zona ausente no layout isométrico: " + esperada);
			}
		}
		Map<String, ZonaMapa> portosEsperados = mapa.portosPorId();
		for (PortoIsometrico porto : portos) {
			if (!portosEsperados.containsKey(porto.id())) {
				throw erro("Porto desconhecido no layout isométrico: " + porto.id());
			}
		}
		for (String esperado : portosEsperados.keySet()) {
			if (!portosPorId.containsKey(esperado)) {
				throw erro("Porto ausente no layout isométrico: " + esperado);
			}
		}
		for (PortoIsometrico porto : portos) {
			ZonaMapa zonaEsperada = portosEsperados.get(porto.id());
			if (!zonaEsperada.id().equals(porto.zonaId())) {
				throw erro("Porto " + porto.id() + " pertence à zona " + zonaEsperada.id()
						+ ", mas está declarado em " + porto.zonaId());
			}
			ZonaIsometrica zona = zonasPorId.get(porto.zonaId());
			if (zona == null) {
				throw erro("Porto " + porto.id() + " aponta para zona desconhecida: " + porto.zonaId());
			}
			for (Ponto2D vertice : porto.poligono().vertices()) {
				if (!zona.poligono().contem(vertice)) {
					throw erro("Polígono do porto " + porto.id() + " não está contido na zona "
							+ porto.zonaId());
				}
			}
			if (!zona.poligono().contem(porto.ancora())) {
				throw erro("Âncora do porto " + porto.id() + " fora da zona " + porto.zonaId());
			}
		}
	}

	private static PoligonoIsometrico lerPoligono(Object valor, String contexto, double mundoLargura,
			double mundoAltura) {
		List<Object> lista = comoLista(valor, contexto);
		if (lista.size() < 3) {
			throw erro("Polígono " + contexto + " exige ao menos 3 vértices: " + lista.size());
		}
		List<Ponto2D> vertices = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			Ponto2D ponto = lerPonto(lista.get(i), contexto + "[" + i + "]");
			if (ponto.x() < -EPS || ponto.y() < -EPS || ponto.x() > mundoLargura + EPS
					|| ponto.y() > mundoAltura + EPS) {
				throw erro("Vértice fora do mundo em " + contexto + ": (" + ponto.x() + ", " + ponto.y() + ")");
			}
			vertices.add(ponto);
		}
		PoligonoIsometrico poligono = new PoligonoIsometrico(vertices);
		if (poligono.area() <= EPS) {
			throw erro("Polígono " + contexto + " tem área nula");
		}
		return poligono;
	}

	private static Ponto2D lerPonto(Object valor, String contexto) {
		if (valor instanceof List<?> coordenadas && coordenadas.size() == 2) {
			return new Ponto2D(comoNumero(coordenadas.get(0), contexto + "[0]"),
					comoNumero(coordenadas.get(1), contexto + "[1]"));
		}
		throw erro("Ponto " + contexto + " deve ser um par [x, y]");
	}

	private static Object obter(Map<String, Object> objeto, String chave, String contexto) {
		if (!objeto.containsKey(chave)) {
			throw erro("Campo obrigatório ausente: " + contexto + "." + chave);
		}
		return objeto.get(chave);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> comoMapa(Object valor, String contexto) {
		if (valor instanceof Map<?, ?>) {
			return (Map<String, Object>) valor;
		}
		throw erro("Objeto esperado em " + contexto);
	}

	@SuppressWarnings("unchecked")
	private static List<Object> comoLista(Object valor, String contexto) {
		if (valor instanceof List<?>) {
			return (List<Object>) valor;
		}
		throw erro("Lista esperada em " + contexto);
	}

	private static String comoTexto(Object valor, String contexto) {
		if (valor instanceof String texto && !texto.isBlank()) {
			return texto.trim();
		}
		throw erro("Texto esperado em " + contexto);
	}

	private static double comoNumero(Object valor, String contexto) {
		if (valor instanceof Double numero && Double.isFinite(numero)) {
			return numero;
		}
		throw erro("Número esperado em " + contexto);
	}

	private static double comoNumeroPositivo(Object valor, String contexto) {
		double numero = comoNumero(valor, contexto);
		if (numero <= 0) {
			throw erro("Número positivo esperado em " + contexto + ": " + numero);
		}
		return numero;
	}

	private static int comoInteiro(Object valor, String contexto) {
		double numero = comoNumero(valor, contexto);
		if (numero != Math.rint(numero) || numero < Integer.MIN_VALUE || numero > Integer.MAX_VALUE) {
			throw erro("Inteiro esperado em " + contexto + ": " + numero);
		}
		return (int) numero;
	}

	private static LayoutIsometricoException erro(String mensagem) {
		return new LayoutIsometricoException(mensagem);
	}

	/** Versão do formato do layout lido. */
	public int versao() {
		return versao;
	}

	/** Largura do mundo em unidades de mundo. */
	public double mundoLargura() {
		return mundoLargura;
	}

	/** Altura do mundo em unidades de mundo. */
	public double mundoAltura() {
		return mundoAltura;
	}

	/** Origem das coordenadas (sempre {@code TOPO_ESQUERDA}). */
	public String origem() {
		return origem;
	}

	/** Proporção isométrica declarada (sempre {@code 2:1}). */
	public String proporcao() {
		return proporcao;
	}

	/** Unidade das coordenadas (informativa; por padrão {@code px}). */
	public String unidade() {
		return unidade;
	}

	/** Zonas na ordem do JSON (não modificável). */
	public List<ZonaIsometrica> zonas() {
		return zonas;
	}

	/** Portos na ordem do JSON (não modificável). */
	public List<PortoIsometrico> portos() {
		return portos;
	}

	/** Índice imutável de zonas por id. */
	public Map<String, ZonaIsometrica> zonasPorId() {
		return zonasPorId;
	}

	/** Índice imutável de portos por id. */
	public Map<String, PortoIsometrico> portosPorId() {
		return portosPorId;
	}

	/** Busca uma zona pelo id canônico. */
	public Optional<ZonaIsometrica> zona(String id) {
		return id == null ? Optional.empty() : Optional.ofNullable(zonasPorId.get(id));
	}

	/** Busca um porto pelo id canônico {@code Pxx}. */
	public Optional<PortoIsometrico> porto(String id) {
		return id == null ? Optional.empty() : Optional.ofNullable(portosPorId.get(id));
	}

	/** Slots de navio da zona informada (lista vazia se a zona não existir). */
	public List<Ponto2D> ancorasNavio(String zonaId) {
		ZonaIsometrica zona = zonaId == null ? null : zonasPorId.get(zonaId);
		return zona == null ? List.of() : zona.ancorasNavio();
	}

	/** Slots de NPC da zona informada (lista vazia se a zona não existir). */
	public List<Ponto2D> ancorasNpc(String zonaId) {
		ZonaIsometrica zona = zonaId == null ? null : zonasPorId.get(zonaId);
		return zona == null ? List.of() : zona.ancorasNpc();
	}

	/** Mapa imutável zona → slots de navio. */
	public Map<String, List<Ponto2D>> ancorasNavioPorZona() {
		Map<String, List<Ponto2D>> mapa = new LinkedHashMap<>();
		for (ZonaIsometrica zona : zonas) {
			mapa.put(zona.id(), zona.ancorasNavio());
		}
		return Collections.unmodifiableMap(mapa);
	}

	/** Mapa imutável zona → slots de NPC. */
	public Map<String, List<Ponto2D>> ancorasNpcPorZona() {
		Map<String, List<Ponto2D>> mapa = new LinkedHashMap<>();
		for (ZonaIsometrica zona : zonas) {
			mapa.put(zona.id(), zona.ancorasNpc());
		}
		return Collections.unmodifiableMap(mapa);
	}

	/** Âncora do porto informado, se existir. */
	public Optional<Ponto2D> ancoraPorto(String portoId) {
		return porto(portoId).map(PortoIsometrico::ancora);
	}

	/**
	 * Localiza a zona que contém o ponto de mundo informado (incluindo borda;
	 * em fronteira compartilhada vale a primeira zona na ordem do JSON).
	 *
	 * @param ponto ponto em coordenadas de mundo
	 * @return zona encontrada, ou vazio se o ponto estiver fora do mundo/zona
	 */
	public Optional<ZonaIsometrica> zonaEm(Ponto2D ponto) {
		if (ponto == null) {
			return Optional.empty();
		}
		for (ZonaIsometrica zona : zonas) {
			if (zona.poligono().contem(ponto)) {
				return Optional.of(zona);
			}
		}
		return Optional.empty();
	}

	/** Sobrecarga de {@link #zonaEm(Ponto2D)} para coordenadas soltas. */
	public Optional<ZonaIsometrica> zonaEm(double mundoX, double mundoY) {
		return zonaEm(new Ponto2D(mundoX, mundoY));
	}
}
