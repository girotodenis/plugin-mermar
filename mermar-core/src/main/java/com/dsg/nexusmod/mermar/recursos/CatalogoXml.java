package com.dsg.nexusmod.mermar.recursos;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import com.dsg.nexusmod.mermar.dominio.AdjacenciaMapa;
import com.dsg.nexusmod.mermar.dominio.AtivacaoNpc;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.Direcao;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.EventoDetalhes;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.MomentoEvento;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TipoAcaoRumor;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DirecaoMapa;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.FichaMercador;
import com.dsg.nexusmod.mermar.dominio.FichaRecompensa;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Adaptador de recursos para os catálogos XML do jogo. Valida e transforma os
 * arquivos {@code mermar/catalogos/*.xml} em dados do modelo
 * {@link Catalogo}, sem acoplar o modelo ao ClassLoader, ao parser XML ou a
 * um sistema de logging. Avisos são entregues ao {@link Consumer} informado
 * pela borda (por exemplo, o logger do plugin).
 */
public final class CatalogoXml {

	private static final String DIRETORIO = "mermar/catalogos/";
	private static final String ARQUIVO_CAPITAES = "capitaes.xml";
	private static final String ARQUIVO_NAVIOS = "navios.xml";
	private static final String ARQUIVO_CARTAS = "cartas.xml";
	private static final String ARQUIVO_FICHAS = "fichas.xml";
	private static final String ARQUIVO_MAPA = "mapa.xml";

	private CatalogoXml() {
	}

	public static Catalogo carregar() {
		return carregar(Catalogo.class.getClassLoader());
	}

	public static Catalogo carregar(ClassLoader classLoader) {
		return carregar(classLoader, aviso -> {
		});
	}

	public static Catalogo carregar(ClassLoader classLoader, Consumer<String> avisos) {
		Objects.requireNonNull(classLoader, "classLoader é obrigatório");
		Consumer<String> log = avisos == null ? aviso -> {
		} : avisos;

		MapaCatalogo mapa = carregarMapa(raiz(classLoader, ARQUIVO_MAPA), ARQUIVO_MAPA, log);

		Element raizCapitaes = raiz(classLoader, ARQUIVO_CAPITAES);
		int quantidadeOficialCapitaes = inteiroAtributo(raizCapitaes, "quantidade-oficial");
		List<Capitao> capitaes = carregarCapitaes(raizCapitaes, quantidadeOficialCapitaes, mapa, log);

		Element raizNavios = raiz(classLoader, ARQUIVO_NAVIOS);
		int quantidadeOficialNavios = inteiroAtributo(raizNavios, "quantidade-oficial");
		List<Navio> navios = carregarNavios(raizNavios, quantidadeOficialNavios, log);

		Map<TipoCarta, Integer> quantidadesCartas = new EnumMap<>(TipoCarta.class);
		Map<String, String> mercadoriaPorCarta = new HashMap<>();
		Map<String, TipoModificacao> modificacaoPorCarta = new HashMap<>();
		List<Carta> cartas = carregarCartas(raiz(classLoader, ARQUIVO_CARTAS), quantidadesCartas,
				mercadoriaPorCarta, modificacaoPorCarta, log);

		Map<TipoFicha, Integer> quantidadesFichas = new EnumMap<>(TipoFicha.class);
		Map<String, String> mercadoriaPorFicha = new HashMap<>();
		Set<String> mercadoriasConhecidas = Set.copyOf(mercadoriaPorCarta.values());
		List<Ficha> fichas = carregarFichas(raiz(classLoader, ARQUIVO_FICHAS), quantidadesFichas,
				mercadoriaPorFicha, mercadoriasConhecidas, log);

		Catalogo catalogo = Catalogo.de(new Catalogo.Dados(quantidadeOficialCapitaes, quantidadeOficialNavios,
				capitaes, navios, cartas, fichas, quantidadesCartas, quantidadesFichas, mercadoriaPorCarta,
				modificacaoPorCarta, mercadoriaPorFicha, mapa));
		if (catalogo.contemPlaceholders()) {
			log.accept(String.format(
					"Catálogo Mermar carregado com %d de %d itens em placeholder; conteúdo completo pendente de conferência",
					catalogo.totalPlaceholders(), catalogo.totalItens()));
		} else {
			log.accept(String.format("Catálogo Mermar carregado com %d itens conferidos", catalogo.totalItens()));
		}
		return catalogo;
	}

	/**
	 * Perfil provisório explícito para testes/diagnóstico: mantém todos os
	 * itens marcados como placeholder e preenche perícias 2/2/2/2 apenas nos
	 * capitães placeholder ainda sem qualquer valor no catálogo. Valores
	 * oficiais continuam pendentes de conferência e não são afirmados por este
	 * perfil. O fluxo padrão de partida usa {@link #carregar(ClassLoader)} e
	 * nunca aplica este perfil silenciosamente.
	 */
	public static Catalogo carregarProvisorio() {
		return carregarProvisorio(Catalogo.class.getClassLoader());
	}

	public static Catalogo carregarProvisorio(ClassLoader classLoader) {
		return carregarProvisorio(classLoader, aviso -> {
		});
	}

	public static Catalogo carregarProvisorio(ClassLoader classLoader, Consumer<String> avisos) {
		Consumer<String> log = avisos == null ? aviso -> {
		} : avisos;
		Catalogo base = carregar(classLoader, log);
		List<Capitao> capitaes = new ArrayList<>(base.capitaes().size());
		for (Capitao capitao : base.capitaes()) {
			if (capitao.placeholder() && capitao.pericias().equals(Pericias.desconhecidas())) {
				capitaes.add(new Capitao(capitao.id(), capitao.nome(), capitao.nacionalidade(),
						capitao.portoOrigem(), new Pericias(2, 2, 2, 2), capitao.habilidadeEspecial(), true,
						capitao.habilidade()));
			} else {
				capitaes.add(capitao);
			}
		}
		log.accept("Catálogo Mermar em perfil provisório de jogo: perícias 2/2/2/2 apenas em capitães placeholder sem perícias (valores não oficiais)");
		Catalogo.Dados dados = base.dados();
		return Catalogo.de(new Catalogo.Dados(dados.quantidadeOficialCapitaes(), dados.quantidadeOficialNavios(),
				capitaes, dados.navios(), dados.cartas(), dados.fichas(), dados.quantidadesOficiaisCartas(),
				dados.quantidadesOficiaisFichas(), dados.mercadoriaPorCarta(), dados.modificacaoPorCarta(),
				dados.mercadoriaPorFicha(), dados.mapa()));
	}

	private static MapaCatalogo carregarMapa(Element raiz, String arquivo, Consumer<String> log) {
		boolean placeholderRaiz = booleanoAtributo(raiz, "data-placeholder");
		String fonteRaiz = atributoOpcional(raiz, "fonte");
		if (!placeholderRaiz && fonteRaiz.isEmpty()) {
			throw new IllegalStateException("Mapa não placeholder exige atributo fonte: " + arquivo);
		}
		String tipo = atributoOpcional(raiz, "tipo");
		if (!tipo.isEmpty() && !"MAPA".equalsIgnoreCase(tipo)) {
			throw new IllegalStateException("Tipo inválido no catálogo de mapa: " + tipo);
		}
		int quantidadeOficial = inteiroAtributoOpcional(raiz, "quantidade-oficial", -1, arquivo);
		double transparenciaPadrao = decimalAtributoOpcional(raiz, "transparencia-padrao", 0.75, arquivo);
		List<ZonaMapa> zonas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element elemento : filhos(raiz, "zona")) {
			String id = registrarId(ids, elemento, arquivo);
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
			throw new IllegalStateException("Mapa " + arquivo + " possui " + zonas.size()
					+ " zonas, divergente da quantidade oficial " + quantidadeOficial);
		}
		MapaCatalogo mapa = new MapaCatalogo(zonas, placeholderRaiz, fonteRaiz);
		List<String> divergencias = mapa.divergenciasSimetria();
		if (!divergencias.isEmpty()) {
			if (!placeholderRaiz) {
				throw new IllegalStateException("Mapa " + arquivo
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

	private static Map<String, String> carregarParametros(Element pai, String nomeFilho, String contexto) {
		Map<String, String> parametros = new LinkedHashMap<>();
		for (Element elemento : filhos(pai, nomeFilho)) {
			String nome = atributo(elemento, "nome");
			String valor = atributo(elemento, "valor");
			parametros.put(nome, valor);
		}
		return parametros;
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

	private static List<Navio> carregarNavios(Element raiz, int quantidadeOficial, Consumer<String> log) {
		List<Navio> itens = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element item : filhos(raiz, "item")) {
			String id = registrarId(ids, item, ARQUIVO_NAVIOS);
			boolean placeholder = itemPlaceholder(item);
			String textoMiniaturas = textoFilhoOpcional(item, "miniaturas");
			Integer miniaturas = textoMiniaturas.isEmpty() ? null
					: interpretarInteiro(textoMiniaturas, "miniaturas em " + id);
			Navio navio = new Navio(id, TipoNavio.valueOf(textoFilho(item, "tipo")), inteiroFilho(item, "rigidez"),
					inteiroFilho(item, "carga"), inteiroFilho(item, "tripulacao"), inteiroFilho(item, "canhoes"),
					inteiroFilho(item, "manobrabilidade"), placeholder, miniaturas);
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

	private static List<Carta> carregarCartas(Element raiz, Map<TipoCarta, Integer> quantidades,
			Map<String, String> mercadoriaPorCarta, Map<String, TipoModificacao> modificacaoPorCarta,
			Consumer<String> log) {
		List<Carta> todas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element familia : filhos(raiz, "familia")) {
			TipoCarta tipo = TipoCarta.valueOf(atributo(familia, "tipo"));
			if (quantidades.containsKey(tipo)) {
				throw new IllegalStateException("Família de carta duplicada em " + ARQUIVO_CARTAS + ": " + tipo);
			}
			int quantidadeOficial = inteiroAtributo(familia, "quantidade-oficial");
			quantidades.put(tipo, quantidadeOficial);

			List<Carta> itens = new ArrayList<>();
			for (Element item : filhos(familia, "item")) {
				String id = registrarId(ids, item, ARQUIVO_CARTAS);
				boolean placeholder = itemPlaceholder(item);
				itens.add(new Carta(id, tipo, textoFilho(item, "texto"),
						booleanoFilho(item, "efeito-resolvido", false), placeholder,
						carregarDetalhesCarta(item)));
				if (tipo == TipoCarta.CARGA) {
					String mercadoria = textoFilhoOpcional(item, "mercadoria");
					if (!mercadoria.isEmpty()) {
						mercadoriaPorCarta.put(id, mercadoria.toUpperCase(Locale.ROOT));
					}
				}
				if (tipo == TipoCarta.MODIFICACAO) {
					String modificacao = textoFilhoOpcional(item, "modificacao");
					if (!modificacao.isEmpty()) {
						try {
							modificacaoPorCarta.put(id,
									TipoModificacao.valueOf(modificacao.toUpperCase(Locale.ROOT)));
						} catch (IllegalArgumentException e) {
							throw new IllegalStateException("Tipo de modificação inválido em " + ARQUIVO_CARTAS
									+ " para " + id + ": " + modificacao, e);
						}
					}
				}
			}
			validarQuantidade("CARTA/" + tipo, itens.size(), quantidadeOficial);
			int sequencia = itens.size() + 1;
			while (itens.size() < quantidadeOficial) {
				String id = gerarId(ids, "CARTA-" + tipo.name(), sequencia++);
				itens.add(Carta.placeholder(id, tipo));
				logarPlaceholderGerado("CARTA/" + tipo, id, log);
			}
			todas.addAll(itens);
		}
		return todas;
	}

	private static DetalhesCarta carregarDetalhesCarta(Element item) {
		List<Element> encontrados = filhos(item, "detalhes");
		if (encontrados.isEmpty()) {
			return DetalhesCarta.pendente();
		}
		if (encontrados.size() > 1) {
			throw new IllegalStateException("Elemento <detalhes> repetido na carta " + item.getAttribute("id"));
		}
		Element detalhes = encontrados.get(0);
		String contexto = "carta " + item.getAttribute("id");
		String nome = textoFilhoOpcional(item, "nome");
		boolean placeholder = booleanoAtributoOpcional(detalhes, "placeholder", false);
		Map<LocalImpacto, Integer> impactos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = inteiroAtributoOpcional(detalhes,
					"impacto-" + local.name().toLowerCase(Locale.ROOT), 0, contexto);
			if (valor > 0) {
				impactos.put(local, valor);
			}
		}
		return new DetalhesCarta(
				atributoOpcional(detalhes, "local"),
				atributoOpcional(detalhes, "local-conclusao"),
				enumAtributoOpcional(detalhes, "acao", TipoAcaoRumor.class, contexto),
				enumAtributoOpcional(detalhes, "pericia", Pericia.class, contexto),
				enumAtributoOpcional(detalhes, "conclusao", TipoConclusaoMissao.class, contexto),
				inteiroAtributoOpcional(detalhes, "recompensa-ouro", 0, contexto),
				new EfeitoCarta(atributoOpcional(detalhes, "efeito"),
						booleanoAtributoOpcional(detalhes, "efeito-confirmado", false)),
				placeholder,
				booleanoAtributoOpcional(detalhes, "revelar", false),
				booleanoAtributoOpcional(detalhes, "manter-visivel", false),
				booleanoAtributoOpcional(detalhes, "permite-outro-rumor", false),
				janelasAtributo(detalhes, contexto),
				enumAtributoOpcional(detalhes, "especialista", TipoEspecialista.class, contexto),
				impactos,
				inteiroAtributoOpcional(detalhes, "saque-ouro", 0, contexto),
				inteiroAtributoOpcional(detalhes, "fuga", 0, contexto),
				carregarEventoDetalhes(item, detalhes, contexto),
				atributoOpcional(detalhes, "local-excecao"),
				atributoOpcional(detalhes, "arma-tipo"),
				atributoOpcional(detalhes, "destino-carta"),
				carregarParametros(detalhes, "meta", contexto),
				nome);
	}

	private static EventoDetalhes carregarEventoDetalhes(Element item, Element detalhes, String contexto) {
		MomentoEvento momento = null;
		String textoMomento = atributoOpcional(detalhes, "momento");
		if (!textoMomento.isEmpty()) {
			momento = MomentoEvento.de(textoMomento);
		}
		boolean manter = booleanoAtributoOpcional(detalhes, "manter", false);
		List<AtivacaoNpc> ativacoes = new ArrayList<>();
		for (Element ativacao : filhos(detalhes, "ativacao")) {
			String textoTipo = atributoOpcional(ativacao, "tipo");
			String textoCategoria = atributoOpcional(ativacao, "categoria");
			String tipo = textoCategoria.isEmpty() ? textoTipo : textoCategoria;
			CategoriaNpc categoria = CategoriaNpc.de(tipo);
			Direcao direcao = Direcao.de(atributo(ativacao, "direcao"));
			Nacao nacao = Nacao.DESCONHECIDA;
			String textoNacao = atributoOpcional(ativacao, "nacao");
			if (!textoNacao.isEmpty()) {
				nacao = Nacao.valueOf(textoNacao.toUpperCase(Locale.ROOT));
			}
			TipoNavio embarcacao = null;
			String textoEmbarcacao = atributoOpcional(ativacao, "embarcacao");
			if (!textoEmbarcacao.isEmpty()) {
				embarcacao = TipoNavio.valueOf(textoEmbarcacao.toUpperCase(Locale.ROOT));
			}
			ativacoes.add(new AtivacaoNpc(categoria, nacao, embarcacao, direcao));
		}
		EntradaNpc entradaNpc = null;
		List<Element> npcs = filhos(detalhes, "npc");
		if (npcs.size() > 1) {
			throw new IllegalStateException("Elemento <npc> repetido em " + contexto);
		}
		if (!npcs.isEmpty()) {
			Element npc = npcs.get(0);
			String id = atributoOpcional(npc, "id");
			if (id.isEmpty()) {
				id = atributo(item, "id");
			}
			String capitao = atributoOpcional(npc, "capitao");
			if (capitao.isEmpty()) {
				capitao = "NPC " + id;
			}
			String textoTipo = atributoOpcional(npc, "tipo");
			if (textoTipo.isEmpty()) {
				textoTipo = atributoOpcional(npc, "categoria");
			}
			CategoriaNpc categoria = CategoriaNpc.de(textoTipo);
			Nacao nacao = Nacao.DESCONHECIDA;
			String textoNacao = atributoOpcional(npc, "nacao");
			if (!textoNacao.isEmpty()) {
				nacao = Nacao.valueOf(textoNacao.toUpperCase(Locale.ROOT));
			}
			TipoNavio embarcacao = null;
			String textoEmbarcacao = atributoOpcional(npc, "embarcacao");
			if (!textoEmbarcacao.isEmpty()) {
				embarcacao = TipoNavio.valueOf(textoEmbarcacao.toUpperCase(Locale.ROOT));
			} else if (categoria == CategoriaNpc.NAVAL) {
				embarcacao = TipoNavio.FRAGATA;
			}
			String zona = atributoOpcional(npc, "zona");
			if (zona.isEmpty()) {
				zona = atributoOpcional(detalhes, "local");
			}
			Pericias pericias = new Pericias(
					inteiroAtributoOpcional(npc, "navegacao", 0, contexto),
					inteiroAtributoOpcional(npc, "rastrear", 0, contexto),
					inteiroAtributoOpcional(npc, "lideranca", 0, contexto),
					inteiroAtributoOpcional(npc, "influencia", 0, contexto));
			int rodada = inteiroAtributoOpcional(npc, "rodada", 0, contexto);
			boolean placeholderNpc = booleanoAtributoOpcional(npc, "placeholder", false);
			entradaNpc = new EntradaNpc(id, capitao, categoria, nacao, embarcacao, zona, pericias, rodada,
					placeholderNpc);
		}
		Map<String, String> parametros = new LinkedHashMap<>();
		for (Element parametro : filhos(detalhes, "parametro")) {
			String nome = atributo(parametro, "nome");
			String valor = atributo(parametro, "valor");
			parametros.put(nome, valor);
		}
		EventoDetalhes evento = new EventoDetalhes(momento, manter, ativacoes, entradaNpc, parametros);
		return evento.temDados() ? evento : EventoDetalhes.vazio();
	}

	private static Set<ContextoUso> janelasAtributo(Element elemento, String contexto) {
		String valor = atributoOpcional(elemento, "janelas");
		if (valor.isEmpty()) {
			return Set.of();
		}
		Set<ContextoUso> janelas = new HashSet<>();
		for (String parte : valor.split(",")) {
			String nome = parte.trim();
			if (nome.isEmpty()) {
				continue;
			}
			try {
				janelas.add(ContextoUso.valueOf(nome.toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException e) {
				throw new IllegalStateException("Janela inválida em " + contexto + ": " + nome, e);
			}
		}
		return janelas;
	}

	private static Integer valorOpcional(Element item, String id) {
		String texto = textoFilhoOpcional(item, "valor");
		return texto.isEmpty() ? null : interpretarInteiro(texto, "valor da ficha " + id);
	}

	private static String atributoOpcional(Element elemento, String nome) {
		if (!elemento.hasAttribute(nome)) {
			return "";
		}
		return elemento.getAttribute(nome).trim();
	}

	private static int inteiroAtributoOpcional(Element elemento, String nome, int padrao, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarInteiro(valor, nome + " em " + contexto);
	}

	private static boolean booleanoAtributoOpcional(Element elemento, String nome, boolean padrao) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarBooleano(valor, nome + " em <" + elemento.getTagName() + ">");
	}

	private static double decimalAtributoOpcional(Element elemento, String nome, double padrao, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		return interpretarDecimal(valor, nome + " em " + contexto);
	}

	private static Double decimalAtributoOpcionalNulo(Element elemento, String nome, String contexto) {
		String valor = atributoOpcional(elemento, nome);
		if (valor.isEmpty()) {
			return null;
		}
		return interpretarDecimal(valor, nome + " em " + contexto);
	}

	private static <E extends Enum<E>> E enumAtributoOpcional(Element elemento, String nome, Class<E> tipo,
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

	private static List<Ficha> carregarFichas(Element raiz, Map<TipoFicha, Integer> quantidades,
			Map<String, String> mercadoriaPorFicha, Set<String> mercadoriasConhecidas, Consumer<String> log) {
		List<Ficha> todas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element familia : filhos(raiz, "familia")) {
			TipoFicha tipo = TipoFicha.valueOf(atributo(familia, "tipo"));
			if (quantidades.containsKey(tipo)) {
				throw new IllegalStateException("Família de ficha duplicada em " + ARQUIVO_FICHAS + ": " + tipo);
			}
			int quantidadeOficial = inteiroAtributo(familia, "quantidade-oficial");
			quantidades.put(tipo, quantidadeOficial);

			List<Ficha> itens = new ArrayList<>();
			for (Element item : filhos(familia, "item")) {
				String id = registrarId(ids, item, ARQUIVO_FICHAS);
				boolean placeholder = itemPlaceholder(item);
				Nacao nacionalidade = Nacao.DESCONHECIDA;
				String textoNacionalidade = textoFilhoOpcional(item, "nacionalidade");
				if (!textoNacionalidade.isBlank()) {
					try {
						nacionalidade = Nacao.valueOf(textoNacionalidade.toUpperCase(Locale.ROOT));
					} catch (IllegalArgumentException e) {
						throw new IllegalStateException(
								"Nacionalidade inválida na ficha " + id + ": " + textoNacionalidade, e);
					}
				}
				itens.add(new Ficha(id, tipo, textoFilho(item, "descricao"), placeholder, nacionalidade,
						textoFilhoOpcional(item, "posicao"), valorOpcional(item, id),
						carregarParametros(item, "meta", "ficha " + id)));
				if (tipo == TipoFicha.DEMANDA) {
					String mercadoria = textoFilhoOpcional(item, "mercadoria");
					if (!mercadoria.isEmpty()) {
						mercadoriaPorFicha.put(id, mercadoria.toUpperCase(Locale.ROOT));
					}
				}
			}
			validarQuantidade("FICHA/" + tipo, itens.size(), quantidadeOficial);
			int sequencia = itens.size() + 1;
			while (itens.size() < quantidadeOficial) {
				String id = gerarId(ids, "FICHA-" + tipo.name(), sequencia++);
				itens.add(Ficha.placeholder(id, tipo));
				logarPlaceholderGerado("FICHA/" + tipo, id, log);
			}
			if (tipo == TipoFicha.DEMANDA) {
				validarDemandas(itens, mercadoriaPorFicha, mercadoriasConhecidas);
			}
			if (tipo == TipoFicha.MERCADOR) {
				validarMercadores(itens);
			}
			if (tipo == TipoFicha.RECOMPENSA) {
				validarRecompensas(itens);
			}
			todas.addAll(itens);
		}
		return todas;
	}

	/**
	 * Fichas de DEMANDA usam a mercadoria classificada no catálogo de cargas
	 * como dado estruturado aplicável, mesmo permanecendo placeholder até a
	 * conferência oficial. Quando o catálogo ainda não classificou nenhuma
	 * carga, exige apenas a mercadoria preenchida.
	 */
	private static void validarDemandas(List<Ficha> demandas, Map<String, String> mercadoriaPorFicha,
			Set<String> mercadoriasConhecidas) {
		for (Ficha ficha : demandas) {
			String mercadoria = mercadoriaPorFicha.get(ficha.id());
			if (mercadoria == null || mercadoria.isBlank()) {
				throw new IllegalStateException("Ficha de demanda sem mercadoria em " + ARQUIVO_FICHAS + ": "
						+ ficha.id());
			}
			if (!mercadoriasConhecidas.isEmpty() && !mercadoriasConhecidas.contains(mercadoria)) {
				throw new IllegalStateException("Mercadoria desconhecida na ficha de demanda " + ficha.id()
						+ ": " + mercadoria);
			}
		}
	}

	/**
	 * Fichas de MERCADOR aceitam nacionalidade impressa (&lt;nacionalidade&gt;) ou
	 * revelação provisória pela zona (&lt;meta nome="nacionalidade-revelacao"
	 * valor="zona"/&gt;), sem confirmar o placeholder. Ficha sem nenhuma das duas
	 * segue sem dados mínimos e mantém o encontro bloqueado na partida.
	 */
	private static void validarMercadores(List<Ficha> mercadores) {
		for (Ficha ficha : mercadores) {
			String revelacao = ficha.metadado(FichaMercador.META_NACIONALIDADE_REVELACAO);
			if (revelacao != null && !FichaMercador.REVELACAO_ZONA.equalsIgnoreCase(revelacao)) {
				throw new IllegalStateException("Revelação de nacionalidade inválida na ficha de mercador "
						+ ficha.id() + ": " + revelacao);
			}
			if (revelacao != null && ficha.nacionalidadeConhecida()) {
				throw new IllegalStateException("Ficha de mercador " + ficha.id()
						+ " declara nacionalidade e revelação pela zona ao mesmo tempo");
			}
		}
	}

	/**
	 * Fichas de RECOMPENSA aceitam nacionalidade em {@code <nacionalidade>} ou no
	 * metadado {@code nacao}; quando os dois existem devem coincidir. Fichas sem
	 * dados mínimos continuam placeholder e mantêm a trilha pendente.
	 */
	private static void validarRecompensas(List<Ficha> recompensas) {
		for (Ficha ficha : recompensas) {
			String textoNacao = ficha.metadado(FichaRecompensa.META_NACAO);
			if (textoNacao == null || textoNacao.isBlank()) {
				continue;
			}
			Nacao nacaoMeta;
			try {
				nacaoMeta = Nacao.valueOf(textoNacao.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				throw new IllegalStateException("Nacionalidade inválida na ficha de recompensa "
						+ ficha.id() + ": " + textoNacao, e);
			}
			if (ficha.nacionalidadeConhecida() && ficha.nacionalidade() != nacaoMeta) {
				throw new IllegalStateException("Ficha de recompensa " + ficha.id()
						+ " declara nacionalidades divergentes: " + ficha.nacionalidade() + " e " + nacaoMeta);
			}
		}
	}

	private static Element raiz(ClassLoader classLoader, String arquivo) {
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

	private static String registrarId(Set<String> ids, Element item, String arquivo) {
		String id = atributo(item, "id");
		if (!ids.add(id)) {
			throw new IllegalStateException("Id duplicado em " + arquivo + ": " + id);
		}
		return id;
	}

	private static boolean itemPlaceholder(Element item) {
		boolean placeholder = booleanoAtributo(item, "data-placeholder");
		if (!placeholder && !item.hasAttribute("fonte")) {
			throw new IllegalStateException("Item não placeholder exige atributo fonte: " + item.getAttribute("id"));
		}
		return placeholder;
	}

	private static void validarQuantidade(String familia, int carregados, int quantidadeOficial) {
		if (carregados > quantidadeOficial) {
			throw new IllegalStateException("Família " + familia + " possui " + carregados
					+ " itens, acima da quantidade oficial " + quantidadeOficial);
		}
	}

	private static String gerarId(Set<String> ids, String prefixo, int sequenciaInicial) {
		int sequencia = sequenciaInicial;
		String id;
		do {
			id = String.format("%s-PLACEHOLDER-%02d", prefixo, sequencia++);
		} while (!ids.add(id));
		return id;
	}

	private static void logarPlaceholderGerado(String familia, String id, Consumer<String> log) {
		log.accept(String.format(
				"Catálogo Mermar — item ausente em %s representado por placeholder identificado: %s", familia, id));
	}

	private static List<Element> filhos(Element pai, String nome) {
		List<Element> resultado = new ArrayList<>();
		for (Node no = pai.getFirstChild(); no != null; no = no.getNextSibling()) {
			if (no instanceof Element elemento && nome.equals(elemento.getTagName())) {
				resultado.add(elemento);
			}
		}
		return resultado;
	}

	private static Element filhoUnico(Element pai, String nome) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.size() != 1) {
			throw new IllegalStateException("Esperado exatamente um elemento <" + nome + "> em <" + pai.getTagName()
					+ ">, encontrado(s): " + encontrados.size());
		}
		return encontrados.get(0);
	}

	private static String textoFilho(Element pai, String nome) {
		String texto = filhoUnico(pai, nome).getTextContent().trim();
		if (texto.isEmpty()) {
			throw new IllegalStateException("Texto vazio em <" + nome + "> de <" + pai.getTagName() + ">");
		}
		return texto;
	}

	private static String textoFilhoOpcional(Element pai, String nome) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.isEmpty()) {
			return "";
		}
		if (encontrados.size() > 1) {
			throw new IllegalStateException("Elemento <" + nome + "> repetido em <" + pai.getTagName() + ">");
		}
		return encontrados.get(0).getTextContent().trim();
	}

	private static int inteiroFilho(Element pai, String nome) {
		return interpretarInteiro(textoFilho(pai, nome), nome);
	}

	private static boolean booleanoFilho(Element pai, String nome, boolean padrao) {
		List<Element> encontrados = filhos(pai, nome);
		if (encontrados.isEmpty()) {
			return padrao;
		}
		if (encontrados.size() > 1) {
			throw new IllegalStateException("Elemento <" + nome + "> repetido em <" + pai.getTagName() + ">");
		}
		return interpretarBooleano(encontrados.get(0).getTextContent().trim(), nome);
	}

	private static String atributo(Element elemento, String nome) {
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

	private static int inteiroAtributo(Element elemento, String nome) {
		return interpretarInteiro(atributo(elemento, nome), nome);
	}

	private static boolean booleanoAtributo(Element elemento, String nome) {
		return interpretarBooleano(atributo(elemento, nome), nome);
	}

	private static int interpretarInteiro(String valor, String contexto) {
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Valor inteiro inválido para " + contexto + ": " + valor, e);
		}
	}

	private static boolean interpretarBooleano(String valor, String contexto) {
		if ("true".equalsIgnoreCase(valor)) {
			return true;
		}
		if ("false".equalsIgnoreCase(valor)) {
			return false;
		}
		throw new IllegalStateException("Valor booleano inválido para " + contexto + ": " + valor);
	}

	private static double interpretarDecimal(String valor, String contexto) {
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
