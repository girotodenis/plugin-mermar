package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * e âncoras das 17 zonas {@code Z01..Z17} (incluindo {@code ancoraMercador}
 * opcional), polígonos/âncoras dos 16 portos {@code P01..P16} na zona correta
 * e slots de navios/NPCs por zona). As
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
 * porto (polígono e âncora) contido na sua zona; exatamente 4 slots de navio e
 * 6 slots de NPC distintos por zona; soma das áreas das zonas igual à área do
 * mundo e cobertura sem lacunas nem sobreposição interna. As classes
 * são imutáveis e de lógica pura (sem Swing).
 *
 * <p>A fábrica pública
 * {@link #deGeometria(int, double, double, String, String, String, List, List, MapaCatalogo)}
 * é o único ponto de validação/criação para o editor visual: recebe listas de
 * {@link ZonaIsometrica}/{@link PortoIsometrico} já construídas com seus
 * construtores públicos e aplica exatamente as mesmas invariantes de
 * {@link #deJson(String, MapaCatalogo)} e {@link #carregar(Path, MapaCatalogo)},
 * que apenas interpretam a entrada e delegam à fábrica.
 *
 * <p>{@link #paraJson()} é a forma canônica de persistência do layout para o
 * editor visual (schema atual, ordem estável de campos/arrays e números com
 * round-trip exato). Toda validação de integridade — 17 zonas/16 portos, Z17
 * sem porto, portos na zona correta, âncoras/polígonos/slots dentro das zonas e
 * do mundo, IDs duplicados/desconhecidos — é aplicada novamente no parse por
 * {@link #deJson(String, MapaCatalogo)} ou
 * {@link #carregar(Path, MapaCatalogo)}; a escrita atômica/backup do arquivo é
 * responsabilidade do editor.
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

	/**
	 * Margem da base do pivô do porto em unidades de mundo. A arte do porto tem
	 * 512x384 com pivô base em {@code (h-16)} da imagem, ou seja,
	 * {@code 16/384} da altura: no sprite desenhado de 135 mundo a base fica em
	 * {@code y = âncora.y + 16/384*135 = âncora.y + 5.625} e o topo em
	 * {@code âncora.y - 368/384*135 = âncora.y - 129.375}.
	 */
	public static final double PORTO_MARGEM_BASE_MUNDO = PORTO_ALTURA_MUNDO * (16.0 / 384.0);

	/** Quantidade canônica de slots de navio (jogadores) por zona. */
	public static final int ANCORAS_NAVIO_POR_ZONA = 4;

	/** Quantidade canônica de slots de NPC por zona (4 nacionalidades + 2 piratas). */
	public static final int ANCORAS_NPC_POR_ZONA = 6;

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
	 * Carrega o layout de um arquivo UTF-8 e valida contra o mapa.
	 *
	 * <p>Lê o arquivo inteiro como UTF-8 e delega a
	 * {@link #carregar(InputStream, MapaCatalogo)}/{@link #deJson(String, MapaCatalogo)}.
	 * Arquivo inexistente/ilegível ou JSON malformado/divergente do mapa lançam
	 * {@link LayoutIsometricoException} com mensagem contextual.
	 *
	 * @param arquivo caminho do arquivo JSON do layout (não nulo)
	 * @param mapa catálogo do mapa usado como fonte de verdade (não nulo)
	 * @return layout isométrico validado
	 * @throws LayoutIsometricoException se o arquivo não puder ser lido ou o JSON
	 *         for inválido/divergente do mapa
	 */
	public static LayoutIsometrico carregar(Path arquivo, MapaCatalogo mapa) {
		Objects.requireNonNull(arquivo, "arquivo do layout é obrigatório");
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		try {
			return deJson(Files.readString(arquivo, StandardCharsets.UTF_8), mapa);
		} catch (IOException e) {
			throw new LayoutIsometricoException(
					"Falha ao ler layout isométrico do arquivo " + arquivo + ": " + e.getMessage(), e);
		}
	}

	/**
	 * Interpreta o texto JSON do layout e delega a validação e a criação à
	 * fábrica {@link #deGeometria(int, double, double, String, String, String, List, List, MapaCatalogo)},
	 * que concentra todas as invariantes geométricas e contra o {@code mapa.xml}.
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
		Map<String, Object> mundo = comoMapa(obter(objeto, "mundo", "raiz"), "mundo");
		double mundoLargura = comoNumero(obter(mundo, "largura", "mundo"), "mundo.largura");
		double mundoAltura = comoNumero(obter(mundo, "altura", "mundo"), "mundo.altura");
		String origem = comoTexto(obter(mundo, "origem", "mundo"), "mundo.origem");
		String proporcao = comoTexto(obter(mundo, "proporcao", "mundo"), "mundo.proporcao");
		String unidade = mundo.containsKey("unidade")
				? comoTexto(obter(mundo, "unidade", "mundo"), "mundo.unidade")
				: "px";
		List<ZonaIsometrica> zonas = lerZonas(
				comoLista(obter(objeto, "zonas", "raiz"), "zonas"));
		List<PortoIsometrico> portos = lerPortos(
				comoLista(obter(objeto, "portos", "raiz"), "portos"));
		return deGeometria(versao, mundoLargura, mundoAltura, origem, proporcao, unidade, zonas, portos,
				mapa);
	}

	/**
	 * Fábrica pública única de validação e criação do layout a partir da
	 * geometria já estruturada (usada pelo editor visual para montar o layout
	 * editado sem duplicar invariantes).
	 *
	 * <p>Valida e aplica as mesmas regras de {@link #deJson(String, MapaCatalogo)}
	 * e {@link #carregar(Path, MapaCatalogo)}: versão suportada; mundo positivo,
	 * origem {@code TOPO_ESQUERDA} e proporção 2:1; IDs únicos e exatamente as 17
	 * zonas de {@link MapaCatalogo#porId()}; exatamente os 16 portos
	 * {@code P01..P16} de {@link MapaCatalogo#portosPorId()} na zona correta (Z17
	 * sem porto); polígonos com pelo menos 3 vértices, área positiva e contidos
	 * no mundo; âncoras e slots de navio/NPC dentro do polígono da zona; porto
	 * (polígono e âncora) contido na sua zona; soma das áreas das zonas igual à
	 * área do mundo e cobertura do mundo sem lacunas nem sobreposição interna.
	 * Os records {@link ZonaIsometrica}, {@link PortoIsometrico},
	 * {@link PoligonoIsometrico} e {@link Ponto2D} são públicos e seus
	 * construtores podem ser usados pelo editor antes de chamar esta fábrica.
	 *
	 * @param versao versão do schema ({@link #VERSAO_SUPORTADA})
	 * @param mundoLargura largura do mundo em unidades de mundo ({@code > 0})
	 * @param mundoAltura altura do mundo em unidades de mundo ({@code > 0})
	 * @param origem origem das coordenadas ({@code TOPO_ESQUERDA})
	 * @param proporcao proporção declarada ({@code 2:1})
	 * @param unidade unidade informativa (por exemplo {@code px})
	 * @param zonas lista com as 17 zonas do mapa (ordem preservada)
	 * @param portos lista com os 16 portos do mapa (ordem preservada)
	 * @param mapa catálogo do mapa usado como fonte de verdade (não nulo)
	 * @return layout imutável validado
	 * @throws LayoutIsometricoException se qualquer invariante de geometria ou
	 *         divergência em relação ao {@code mapa.xml} for violada
	 */
	public static LayoutIsometrico deGeometria(int versao, double mundoLargura, double mundoAltura,
			String origem, String proporcao, String unidade, List<ZonaIsometrica> zonas,
			List<PortoIsometrico> portos, MapaCatalogo mapa) {
		Objects.requireNonNull(mapa, "mapa do catálogo é obrigatório");
		if (versao != VERSAO_SUPORTADA) {
			throw erro("Versão de layout isométrico não suportada: " + versao
					+ " (esperada " + VERSAO_SUPORTADA + ")");
		}
		validarNumeroPositivo(mundoLargura, "mundo.largura");
		validarNumeroPositivo(mundoAltura, "mundo.altura");
		String origemNormalizada = textoObrigatorio(origem, "mundo.origem");
		if (!"TOPO_ESQUERDA".equalsIgnoreCase(origemNormalizada)) {
			throw erro("Origem do mundo inválida: " + origemNormalizada + " (esperada TOPO_ESQUERDA)");
		}
		String proporcaoNormalizada = textoObrigatorio(proporcao, "mundo.proporcao");
		if (!"2:1".equals(proporcaoNormalizada.replace(" ", ""))) {
			throw erro("Proporção do mundo inválida: " + proporcaoNormalizada + " (esperada 2:1)");
		}
		String unidadeNormalizada = textoObrigatorio(unidade, "mundo.unidade");
		if (zonas == null) {
			throw erro("Lista de zonas é obrigatória");
		}
		if (portos == null) {
			throw erro("Lista de portos é obrigatória");
		}
		List<ZonaIsometrica> zonasValidadas = validarZonas(zonas, mundoLargura, mundoAltura);
		List<PortoIsometrico> portosValidados = validarPortos(portos, mundoLargura, mundoAltura);
		LayoutIsometrico layout = new LayoutIsometrico(versao, mundoLargura, mundoAltura,
				origemNormalizada, proporcaoNormalizada, unidadeNormalizada, zonasValidadas, portosValidados);
		layout.validarContraMapa(mapa);
		layout.validarCobertura();
		return layout;
	}

	private static List<ZonaIsometrica> lerZonas(List<Object> lista) {
		List<ZonaIsometrica> zonas = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			String contexto = "zonas[" + i + "]";
			Map<String, Object> objeto = comoMapa(lista.get(i), contexto);
			String id = comoTexto(obter(objeto, "id", contexto), contexto + ".id");
			PoligonoIsometrico poligono = lerPoligono(obter(objeto, "poligono", contexto),
					contexto + ".poligono");
			Ponto2D ancora = lerPonto(obter(objeto, "ancora", contexto), contexto + ".ancora");
			List<Ponto2D> ancorasNavio = lerPontos(
					comoLista(obter(objeto, "ancorasNavio", contexto), contexto + ".ancorasNavio"),
					contexto + ".ancorasNavio");
			List<Ponto2D> ancorasNpc = lerPontos(
					comoLista(obter(objeto, "ancorasNpc", contexto), contexto + ".ancorasNpc"),
					contexto + ".ancorasNpc");
			Ponto2D ancoraMercador = null;
			Object valorMercador = objeto.get("ancoraMercador");
			if (valorMercador != null) {
				ancoraMercador = lerPonto(valorMercador, contexto + ".ancoraMercador");
			}
			zonas.add(new ZonaIsometrica(id, poligono, ancora, ancorasNavio, ancorasNpc, ancoraMercador));
		}
		return zonas;
	}

	private static List<Ponto2D> lerPontos(List<Object> lista, String contexto) {
		List<Ponto2D> pontos = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			pontos.add(lerPonto(lista.get(i), contexto + "[" + i + "]"));
		}
		return pontos;
	}

	private static List<PortoIsometrico> lerPortos(List<Object> lista) {
		List<PortoIsometrico> portos = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			String contexto = "portos[" + i + "]";
			Map<String, Object> objeto = comoMapa(lista.get(i), contexto);
			String id = comoTexto(obter(objeto, "id", contexto), contexto + ".id");
			String zonaId = comoTexto(obter(objeto, "zonaId", contexto), contexto + ".zonaId");
			PoligonoIsometrico poligono = lerPoligono(obter(objeto, "poligono", contexto),
					contexto + ".poligono");
			Ponto2D ancora = lerPonto(obter(objeto, "ancora", contexto), contexto + ".ancora");
			portos.add(new PortoIsometrico(id, zonaId, poligono, ancora));
		}
		return portos;
	}

	private static List<ZonaIsometrica> validarZonas(List<ZonaIsometrica> zonas, double mundoLargura,
			double mundoAltura) {
		List<ZonaIsometrica> validadas = new ArrayList<>(zonas.size());
		Set<String> ids = new LinkedHashSet<>();
		for (int i = 0; i < zonas.size(); i++) {
			ZonaIsometrica zona = zonas.get(i);
			if (zona == null) {
				throw erro("Zona nula no layout isométrico em zonas[" + i + "]");
			}
			String id = textoObrigatorio(zona.id(), "zonas[" + i + "].id");
			if (!ids.add(id)) {
				throw erro("Zona duplicada no layout isométrico: " + id);
			}
			PoligonoIsometrico poligono = zona.poligono();
			validarPoligono(poligono, "zona " + id, mundoLargura, mundoAltura);
			if (!poligono.contem(zona.ancora())) {
				throw erro("Âncora da zona " + id + " fora do polígono");
			}
			List<Ponto2D> ancorasNavio = zona.ancorasNavio();
			if (ancorasNavio.isEmpty()) {
				throw erro("Zona " + id + " sem âncoras de navio");
			}
			if (ancorasNavio.size() != ANCORAS_NAVIO_POR_ZONA) {
				throw erro("Zona " + id + " deve ter exatamente " + ANCORAS_NAVIO_POR_ZONA
						+ " âncoras de navio (recebidas " + ancorasNavio.size() + ")");
			}
			validarAncoras(ancorasNavio, poligono, id, "navio");
			List<Ponto2D> ancorasNpc = zona.ancorasNpc();
			if (ancorasNpc.isEmpty()) {
				throw erro("Zona " + id + " sem âncoras de NPC");
			}
			if (ancorasNpc.size() != ANCORAS_NPC_POR_ZONA) {
				throw erro("Zona " + id + " deve ter exatamente " + ANCORAS_NPC_POR_ZONA
						+ " âncoras de NPC (recebidas " + ancorasNpc.size() + ")");
			}
			validarAncoras(ancorasNpc, poligono, id, "NPC");
			Ponto2D ancoraMercador = zona.ancoraMercador();
			if (ancoraMercador != null) {
				if (!poligono.contem(ancoraMercador)) {
					throw erro("Âncora de mercador da zona " + id + " fora do polígono");
				}
				if (ancoraMercador.x() < 0.0 || ancoraMercador.y() < 0.0
						|| ancoraMercador.x() > mundoLargura || ancoraMercador.y() > mundoAltura) {
					throw erro("Âncora de mercador da zona " + id + " fora do mundo");
				}
			}
			validadas.add(zona);
		}
		return validadas;
	}

	private static void validarAncoras(List<Ponto2D> ancoras, PoligonoIsometrico poligono, String zonaId,
			String tipo) {
		Set<Ponto2D> vistas = new LinkedHashSet<>();
		for (Ponto2D ponto : ancoras) {
			if (ponto == null) {
				throw erro("Âncora de " + tipo + " nula na zona " + zonaId);
			}
			if (!vistas.add(ponto)) {
				throw erro("Âncora de " + tipo + " duplicada na zona " + zonaId + ": (" + ponto.x()
						+ ", " + ponto.y() + ")");
			}
			if (!poligono.contem(ponto)) {
				throw erro("Âncora de " + tipo + " fora da zona " + zonaId + ": (" + ponto.x() + ", "
						+ ponto.y() + ")");
			}
		}
	}

	private static List<PortoIsometrico> validarPortos(List<PortoIsometrico> portos, double mundoLargura,
			double mundoAltura) {
		List<PortoIsometrico> validados = new ArrayList<>(portos.size());
		Set<String> ids = new LinkedHashSet<>();
		Set<String> zonasComPorto = new LinkedHashSet<>();
		for (int i = 0; i < portos.size(); i++) {
			PortoIsometrico porto = portos.get(i);
			if (porto == null) {
				throw erro("Porto nulo no layout isométrico em portos[" + i + "]");
			}
			String id = textoObrigatorio(porto.id(), "portos[" + i + "].id");
			if (!ids.add(id)) {
				throw erro("Porto duplicado no layout isométrico: " + id);
			}
			String zonaId = textoObrigatorio(porto.zonaId(), "portos[" + i + "].zonaId");
			if (!zonasComPorto.add(zonaId)) {
				throw erro("Zona com mais de um porto no layout isométrico: " + zonaId);
			}
			PoligonoIsometrico poligono = porto.poligono();
			validarPoligono(poligono, "porto " + id, mundoLargura, mundoAltura);
			if (!poligono.contem(porto.ancora())) {
				throw erro("Âncora do porto " + id + " fora do seu polígono");
			}
			validados.add(porto);
		}
		return validados;
	}

	private static void validarPoligono(PoligonoIsometrico poligono, String contexto, double mundoLargura,
			double mundoAltura) {
		for (Ponto2D ponto : poligono.vertices()) {
			if (!Double.isFinite(ponto.x()) || !Double.isFinite(ponto.y()) || ponto.x() < -EPS
					|| ponto.y() < -EPS || ponto.x() > mundoLargura + EPS
					|| ponto.y() > mundoAltura + EPS) {
				throw erro("Vértice fora do mundo em " + contexto + ": (" + ponto.x() + ", " + ponto.y()
						+ ")");
			}
		}
		if (!(poligono.area() > EPS)) {
			throw erro("Polígono " + contexto + " tem área nula");
		}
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

	private void validarCobertura() {
		double areaMundo = mundoLargura * mundoAltura;
		double areaZonas = 0.0;
		for (ZonaIsometrica zona : zonas) {
			areaZonas += zona.poligono().area();
		}
		double tolerancia = Math.max(1.0, areaMundo * 1e-6);
		if (!(Math.abs(areaZonas - areaMundo) <= tolerancia)) {
			throw erro("Soma das áreas das zonas (" + areaZonas + ") difere da área do mundo ("
					+ areaMundo + ")");
		}
		// Amostragem determinística de cobertura: todo ponto amostrado deve estar
		// em uma zona; múltiplas zonas só são aceitas sobre fronteira compartilhada.
		final int colunas = 32;
		final int linhas = 18;
		for (int i = 0; i < colunas; i++) {
			double x = ((i + 0.371) / colunas) * mundoLargura;
			for (int j = 0; j < linhas; j++) {
				double y = ((j + 0.613) / linhas) * mundoAltura;
				Ponto2D ponto = new Ponto2D(x, y);
				int contidas = 0;
				boolean naFronteira = false;
				for (ZonaIsometrica zona : zonas) {
					if (zona.poligono().contem(ponto)) {
						contidas++;
						if (estaNaFronteira(zona.poligono(), ponto)) {
							naFronteira = true;
						}
					}
				}
				if (contidas == 0) {
					throw erro("Cobertura incompleta: ponto sem zona em (" + x + ", " + y + ")");
				}
				if (contidas > 1 && !naFronteira) {
					throw erro("Sobreposição de zonas no ponto (" + x + ", " + y + ")");
				}
			}
		}
	}

	private static boolean estaNaFronteira(PoligonoIsometrico poligono, Ponto2D ponto) {
		final double eps = 1e-7;
		List<Ponto2D> vertices = poligono.vertices();
		for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
			Ponto2D a = vertices.get(j);
			Ponto2D b = vertices.get(i);
			double dx = b.x() - a.x();
			double dy = b.y() - a.y();
			double comprimento = Math.hypot(dx, dy);
			if (comprimento <= EPS) {
				if (ponto.distancia(a) <= eps) {
					return true;
				}
				continue;
			}
			double distanciaLinha = Math.abs((ponto.x() - a.x()) * dy - (ponto.y() - a.y()) * dx)
					/ comprimento;
			if (distanciaLinha <= eps) {
				double projecao = ((ponto.x() - a.x()) * dx + (ponto.y() - a.y()) * dy)
						/ (comprimento * comprimento);
				if (projecao >= -eps && projecao <= 1.0 + eps) {
					return true;
				}
			}
		}
		return false;
	}

	private static PoligonoIsometrico lerPoligono(Object valor, String contexto) {
		List<Object> lista = comoLista(valor, contexto);
		if (lista.size() < 3) {
			throw erro("Polígono " + contexto + " exige ao menos 3 vértices: " + lista.size());
		}
		List<Ponto2D> vertices = new ArrayList<>(lista.size());
		for (int i = 0; i < lista.size(); i++) {
			vertices.add(lerPonto(lista.get(i), contexto + "[" + i + "]"));
		}
		return new PoligonoIsometrico(vertices);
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
		if (valor instanceof String texto) {
			return textoObrigatorio(texto, contexto);
		}
		throw erro("Texto esperado em " + contexto);
	}

	private static String textoObrigatorio(String valor, String contexto) {
		if (valor == null || valor.isBlank()) {
			throw erro("Texto esperado em " + contexto);
		}
		return valor.trim();
	}

	private static double comoNumero(Object valor, String contexto) {
		if (valor instanceof Double numero && Double.isFinite(numero)) {
			return numero;
		}
		throw erro("Número esperado em " + contexto);
	}

	private static void validarNumeroPositivo(double valor, String contexto) {
		if (!Double.isFinite(valor) || valor <= 0.0) {
			throw erro("Número positivo esperado em " + contexto + ": " + valor);
		}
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

	/**
	 * Serializa o layout completo no schema JSON atual, de forma legível e
	 * canônica: campos e arrays preservam a ordem do schema ({@code versao},
	 * {@code mundo}, {@code zonas}, {@code portos}; zona com {@code id},
	 * {@code poligono}, {@code ancora}, {@code ancorasNavio}, {@code ancorasNpc};
	 * porto com {@code id}, {@code zonaId}, {@code poligono}, {@code ancora}).
	 *
	 * <p>É a forma canônica de persistência do layout para o editor visual. O
	 * texto gerado é aceito por {@link #deJson(String, MapaCatalogo)} e
	 * {@link #deGeometria(int, double, double, String, String, String, List, List, MapaCatalogo)}
	 * (e pode ser gravado em arquivo para {@link #carregar(Path, MapaCatalogo)}); um
	 * round-trip {@code paraJson() -> deJson(...) -> paraJson()} é estável e
	 * preserva todos os valores dentro da precisão de {@code double}. A validação
	 * completa (17 zonas/16 portos, Z17 sem porto, portos na zona correta,
	 * polígonos/âncoras/slots no mundo e nas zonas, IDs duplicados/desconhecidos)
	 * ocorre sempre no parse, não na serialização.
	 *
	 * @return texto JSON completo do layout, com quebra de linha final
	 * @throws IllegalStateException se algum valor numérico não for finito
	 */
	public String paraJson() {
		StringBuilder sb = new StringBuilder(8192);
		sb.append("{\n");
		sb.append("  \"versao\": ").append(versao).append(",\n");
		sb.append("  \"mundo\": {\"largura\": ").append(formatarNumero(mundoLargura))
				.append(", \"altura\": ").append(formatarNumero(mundoAltura))
				.append(", \"origem\": ").append(escaparTexto(origem))
				.append(", \"proporcao\": ").append(escaparTexto(proporcao))
				.append(", \"unidade\": ").append(escaparTexto(unidade)).append("},\n");
		sb.append("  \"zonas\": [\n");
		for (int i = 0; i < zonas.size(); i++) {
			ZonaIsometrica zona = zonas.get(i);
			sb.append("    {\"id\": ").append(escaparTexto(zona.id()))
					.append(", \"poligono\": ").append(poligonoJson(zona.poligono()))
					.append(", \"ancora\": ").append(pontoJson(zona.ancora()))
					.append(", \"ancorasNavio\": ").append(pontosJson(zona.ancorasNavio()))
					.append(", \"ancorasNpc\": ").append(pontosJson(zona.ancorasNpc()));
			if (zona.ancoraMercador() != null) {
				sb.append(", \"ancoraMercador\": ").append(pontoJson(zona.ancoraMercador()));
			}
			sb.append('}');
			if (i < zonas.size() - 1) {
				sb.append(',');
			}
			sb.append('\n');
		}
		sb.append("  ],\n");
		sb.append("  \"portos\": [\n");
		for (int i = 0; i < portos.size(); i++) {
			PortoIsometrico porto = portos.get(i);
			sb.append("    {\"id\": ").append(escaparTexto(porto.id()))
					.append(", \"zonaId\": ").append(escaparTexto(porto.zonaId()))
					.append(", \"poligono\": ").append(poligonoJson(porto.poligono()))
					.append(", \"ancora\": ").append(pontoJson(porto.ancora())).append('}');
			if (i < portos.size() - 1) {
				sb.append(',');
			}
			sb.append('\n');
		}
		sb.append("  ]\n");
		sb.append("}\n");
		return sb.toString();
	}

	private static String poligonoJson(PoligonoIsometrico poligono) {
		return pontosJson(poligono.vertices());
	}

	private static String pontosJson(List<Ponto2D> pontos) {
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < pontos.size(); i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(pontoJson(pontos.get(i)));
		}
		return sb.append(']').toString();
	}

	private static String pontoJson(Ponto2D ponto) {
		return "[" + formatarNumero(ponto.x()) + ", " + formatarNumero(ponto.y()) + "]";
	}

	private static String formatarNumero(double valor) {
		if (!Double.isFinite(valor)) {
			throw new IllegalStateException("Layout contém número não finito: " + valor);
		}
		if (valor == 0.0) {
			return "0";
		}
		if (valor == Math.rint(valor) && Math.abs(valor) < 1e15) {
			return Long.toString((long) valor);
		}
		return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
	}

	private static String escaparTexto(String texto) {
		StringBuilder sb = new StringBuilder(texto.length() + 2).append('"');
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			switch (c) {
				case '"' -> sb.append("\\\"");
				case '\\' -> sb.append("\\\\");
				case '\b' -> sb.append("\\b");
				case '\f' -> sb.append("\\f");
				case '\n' -> sb.append("\\n");
				case '\r' -> sb.append("\\r");
				case '\t' -> sb.append("\\t");
				default -> {
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
				}
			}
		}
		return sb.append('"').toString();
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
	 * Âncora preferencial do mercador/marcador da zona informada: usa
	 * {@link ZonaIsometrica#ancoraMercador()} quando presente ou faz fallback
	 * para {@link ZonaIsometrica#ancora()}; devolve vazio para zona inexistente
	 * ou {@code null}.
	 *
	 * @param zonaId id canônico da zona ({@code Z01..Z17})
	 * @return ponto em coordenadas de mundo, ou vazio se a zona não existir
	 */
	public Optional<Ponto2D> ancoraMercador(String zonaId) {
		ZonaIsometrica zona = zonaId == null ? null : zonasPorId.get(zonaId);
		if (zona == null) {
			return Optional.empty();
		}
		return Optional.of(zona.ancoraMercador() != null ? zona.ancoraMercador() : zona.ancora());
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
