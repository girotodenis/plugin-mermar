package com.dsg.nexusmod.mermar.recursos.catalogo;

import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.atributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.carregarParametros;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.filhos;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.gerarId;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.inteiroAtributo;
import static com.dsg.nexusmod.mermar.recursos.catalogo.XmlCatalogo.interpretarInteiro;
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

import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.FichaMercador;
import com.dsg.nexusmod.mermar.dominio.FichaRecompensa;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;

/** Carrega {@code fichas.xml} por família e valida demandas, mercadores e recompensas. */
public final class CarregadorFichasXml {

	private static final String ARQUIVO_FICHAS = "fichas.xml";

	/**
	 * Fichas carregadas e índices derivados por família.
	 *
	 * @param fichas              todas as fichas carregadas (com placeholders)
	 * @param quantidades         quantidade oficial declarada por família
	 * @param mercadoriaPorFicha  mercadoria (maiúscula) por id de ficha de
	 *                            demanda
	 */
	public record Resultado(List<Ficha> fichas, Map<TipoFicha, Integer> quantidades,
			Map<String, String> mercadoriaPorFicha) {
		public Resultado {
			fichas = List.copyOf(fichas);
			quantidades = Map.copyOf(quantidades);
			mercadoriaPorFicha = Map.copyOf(mercadoriaPorFicha);
		}
	}

	private CarregadorFichasXml() {
	}

	/**
	 * Carrega {@code fichas.xml} por família ({@code <familia tipo=...>}),
	 * rejeitando famílias repetidas, validando a quantidade oficial e
	 * completando itens faltantes com placeholders. Ao final aplica as
	 * validações específicas de DEMANDA (mercadoria conhecida), MERCADOR
	 * (revelação de nacionalidade) e RECOMPENSA (coerência de nacionalidade).
	 *
	 * @param classLoader          ClassLoader de origem do recurso
	 * @param mercadoriasConhecidas mercadorias de carga conhecidas no catálogo
	 *                             (vazio dispensa a checagem de existência)
	 * @param log                  consumidor de avisos de placeholders
	 * @return fichas e índices derivados
	 * @throws IllegalStateException em XML, id, família, quantidade, enum ou
	 *                               regra de família inválidos
	 */
	public static Resultado carregar(ClassLoader classLoader, Set<String> mercadoriasConhecidas,
			Consumer<String> log) {
		Element raiz = raiz(classLoader, ARQUIVO_FICHAS);
		Map<TipoFicha, Integer> quantidades = new EnumMap<>(TipoFicha.class);
		Map<String, String> mercadoriaPorFicha = new HashMap<>();
		List<Ficha> fichas = carregarFichas(raiz, quantidades, mercadoriaPorFicha, mercadoriasConhecidas, log);
		return new Resultado(fichas, quantidades, mercadoriaPorFicha);
	}

	/**
	 * Lê o filho opcional {@code <valor>} como inteiro.
	 *
	 * @param item elemento da ficha
	 * @param id   id da ficha para mensagens de erro
	 * @return valor inteiro ou {@code null} se ausente/vazio
	 */
	private static Integer valorOpcional(Element item, String id) {
		String texto = textoFilhoOpcional(item, "valor");
		return texto.isEmpty() ? null : interpretarInteiro(texto, "valor da ficha " + id);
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
				// Nacionalidade é opcional; ausência mantém DESCONHECIDA.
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
						// Maiúsculas para comparar com as mercadorias conhecidas das
						// cartas de carga.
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
			// Validações por família rodam após a geração de placeholders para
			// cobrir também as fichas ausentes completadas.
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
}
