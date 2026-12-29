package com.dsg.nexusmod.mermar.recursos.catalogo;

import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.booleanoAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.booleanoFilho;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.carregarParametros;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.enumAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhos;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.gerarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.itemPlaceholder;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.logarPlaceholderGerado;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.raiz;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.registrarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.textoFilho;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.textoFilhoOpcional;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.validarQuantidade;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.w3c.dom.Element;

import com.dsg.nexusmod.mermar.dominio.AtivacaoNpc;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.Direcao;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.EventoDetalhes;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.MomentoEvento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.TipoAcaoRumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/** Carrega {@code cartas.xml} por família, com detalhes, eventos e metadados. */
public final class CarregadorCartasXml {

	private static final String ARQUIVO_CARTAS = "cartas.xml";

	/**
	 * Cartas carregadas e índices derivados por família.
	 *
	 * @param cartas              todas as cartas carregadas (com placeholders)
	 * @param quantidades         quantidade oficial declarada por família
	 * @param mercadoriaPorCarta  mercadoria (maiúscula) por id de carta de carga
	 * @param modificacaoPorCarta tipo de modificação por id de carta de
	 *                            modificação
	 */
	public record Resultado(List<Carta> cartas, Map<TipoCarta, Integer> quantidades,
			Map<String, String> mercadoriaPorCarta, Map<String, TipoModificacao> modificacaoPorCarta) {
		public Resultado {
			cartas = List.copyOf(cartas);
			quantidades = Map.copyOf(quantidades);
			mercadoriaPorCarta = Map.copyOf(mercadoriaPorCarta);
			modificacaoPorCarta = Map.copyOf(modificacaoPorCarta);
		}
	}

	private CarregadorCartasXml() {
	}

	/**
	 * Carrega {@code cartas.xml} por família ({@code <familia tipo=...>}),
	 * montando detalhes, eventos e índices de mercadoria/modificação. Cada
	 * família rejeita repetição, valida a quantidade oficial e completa itens
	 * faltantes com placeholders identificados e avisados ao consumidor.
	 *
	 * @param classLoader ClassLoader de origem do recurso
	 * @param log         consumidor de avisos de placeholders
	 * @return cartas e índices derivados
	 * @throws IllegalStateException em XML, id, família, quantidade ou enum
	 *                               inválidos
	 */
	public static Resultado carregar(ClassLoader classLoader, Consumer<String> log) {
		Element raiz = raiz(classLoader, ARQUIVO_CARTAS);
		Map<TipoCarta, Integer> quantidades = new EnumMap<>(TipoCarta.class);
		Map<String, String> mercadoriaPorCarta = new HashMap<>();
		Map<String, TipoModificacao> modificacaoPorCarta = new HashMap<>();
		List<Carta> cartas = carregarCartas(raiz, quantidades, mercadoriaPorCarta, modificacaoPorCarta, log);
		return new Resultado(cartas, quantidades, mercadoriaPorCarta, modificacaoPorCarta);
	}

	private static List<Carta> carregarCartas(Element raiz, Map<TipoCarta, Integer> quantidades,
			Map<String, String> mercadoriaPorCarta, Map<String, TipoModificacao> modificacaoPorCarta,
			Consumer<String> log) {
		List<Carta> todas = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		for (Element familia : filhos(raiz, "familia")) {
			TipoCarta tipo = TipoCarta.valueOf(atributo(familia, "tipo"));
			// Uma família por tipo de carta, na ordem do arquivo.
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
						// Normaliza para maiúsculas: usado como chave de comparação
						// com as mercadorias das fichas de demanda.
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

	/**
	 * Lê o bloco opcional {@code <detalhes>} da carta. Ausência devolve
	 * {@link DetalhesCarta#pendente()}; repetição é erro. Atributos opcionais
	 * têm defaults neutros/zero e apenas impactos positivos entram no mapa.
	 *
	 * @param item elemento da carta
	 * @return detalhes da carta
	 * @throws IllegalStateException se houver detalhes repetidos ou valor/enum
	 *                               inválido
	 */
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
			// Impactos ausentes/zerados/negativos não compõem o mapa de impactos.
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

	/**
	 * Lê os dados de evento da carta ({@code <detalhes>}): momento, flag manter,
	 * ativações NPC, entrada de NPC e parâmetros. Retorna
	 * {@link EventoDetalhes#vazio()} quando nenhum dado de evento foi declarado.
	 *
	 * @param item     elemento da carta (usado como fallback do id do NPC)
	 * @param detalhes elemento {@code <detalhes>}
	 * @param contexto descrição para mensagens de erro
	 * @return detalhes de evento ou vazio
	 * @throws IllegalStateException em elemento repetido ou enum/número inválido
	 */
	private static EventoDetalhes carregarEventoDetalhes(Element item, Element detalhes, String contexto) {
		MomentoEvento momento = null;
		String textoMomento = atributoOpcional(detalhes, "momento");
		if (!textoMomento.isEmpty()) {
			momento = MomentoEvento.de(textoMomento);
		}
		boolean manter = booleanoAtributoOpcional(detalhes, "manter", false);
		List<AtivacaoNpc> ativacoes = new ArrayList<>();
		for (Element ativacao : filhos(detalhes, "ativacao")) {
			// categoria tem precedência sobre tipo como nome da categoria NPC.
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
			// NPC sem id explícito assume o id da carta; sem nome, "NPC <id>".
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
				// NPC naval sem embarcação explícita assume fragata.
				embarcacao = TipoNavio.FRAGATA;
			}
			// Zona do NPC herda o local da carta quando ausente.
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
		Map<String, String> parametros = carregarParametros(detalhes, "parametro", contexto);
		EventoDetalhes evento = new EventoDetalhes(momento, manter, ativacoes, entradaNpc, parametros);
		return evento.temDados() ? evento : EventoDetalhes.vazio();
	}

	/**
	 * Lê o atributo opcional {@code janelas} como lista separada por vírgulas de
	 * {@link ContextoUso}, sem diferenciar caixa; partes em branco são ignoradas.
	 *
	 * @param elemento elemento XML
	 * @param contexto descrição para mensagens de erro
	 * @return conjunto de janelas de uso ou vazio
	 * @throws IllegalStateException se alguma janela não for um {@link ContextoUso}
	 */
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
}
