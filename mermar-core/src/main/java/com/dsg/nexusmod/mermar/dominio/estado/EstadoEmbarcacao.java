package com.dsg.nexusmod.mermar.dominio.estado;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.PoliticaDescarteCarga;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Estado operacional da embarcação de um jogador (danos, tripulação e carga)
 * preservado no documento privado de {@code Partida}. É imutável: cada
 * transição devolve um novo estado, e {@code Partida} permanece dona do
 * armazenamento, do lock e do formato JSON idêntico ao snapshot.
 */
public final class EstadoEmbarcacao {

	private static final String CHAVE_DANOS = "danos";
	private static final String CHAVE_TRIPULACAO_ATUAL = "tripulacaoAtual";
	private static final String CHAVE_CARGA = "carga";

	private final ObjetoJson estado;

	private EstadoEmbarcacao(ObjetoJson estado) {
		this.estado = estado == null ? ObjetoJson.empty() : estado;
	}

	/**
	 * Cria o estado da embarcação a partir do documento privado existente; nulo
	 * vira documento vazio.
	 *
	 * @param estadoPrivado documento JSON privado do jogador (pode ser nulo)
	 * @return estado imutável sobre o documento informado
	 */
	public static EstadoEmbarcacao de(ObjetoJson estadoPrivado) {
		return new EstadoEmbarcacao(estadoPrivado);
	}

	/**
	 * Documento JSON privado atualmente representado.
	 *
	 * @return documento JSON imutável
	 */
	public ObjetoJson paraJson() {
		return estado;
	}

	/**
	 * Documento de danos com todos os locais de impacto zerados, usando chaves
	 * minúsculas de {@code LocalImpacto}.
	 *
	 * @return objeto JSON imutável de danos zerados
	 */
	public static ObjetoJson danosZeradosJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			builder.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.ZERO);
		}
		return builder.build();
	}

	/**
	 * Dano registrado em um local de impacto. Lê a chave minúscula e, por
	 * compatibilidade, o nome legado em maiúsculas; ausência ou valor inválido
	 * resulta em zero.
	 *
	 * @param local local de impacto
	 * @return pontos de dano no local
	 */
	public int dano(LocalImpacto local) {
		ObjetoJson danos = estado.getObject(CHAVE_DANOS).orElse(null);
		if (danos == null) {
			return 0;
		}
		String chave = local.name().toLowerCase(Locale.ROOT);
		Optional<BigDecimal> valor = danos.getNumber(chave);
		if (valor.isEmpty()) {
			// Compatibilidade com snapshots antigos que gravaram a enum em maiúsculas.
			valor = danos.getNumber(local.name());
		}
		return valor.map(BigDecimal::intValue).orElse(0);
	}

	/**
	 * Soma dos danos em todos os locais exceto tribulação.
	 *
	 * @return dano total não relacionado à tripulação
	 */
	public int danoTotalNaoTripulacao() {
		int total = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local != LocalImpacto.TRIPULACAO) {
				total += dano(local);
			}
		}
		return total;
	}

	/**
	 * Retorna novo estado com o dano do local ajustado para o valor informado
	 * (limitado a zero, nunca negativo), normalizando a chave para minúsculas e
	 * removendo a chave legada em maiúsculas.
	 *
	 * @param local local de impacto
	 * @param pontos novo dano (valores negativos viram zero)
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comDano(LocalImpacto local, int pontos) {
		Map<String, ValorJson> valores = copiaValores();
		Map<String, ValorJson> danos = new LinkedHashMap<>();
		ObjetoJson atual = estado.getObject(CHAVE_DANOS).orElse(ObjetoJson.empty());
		for (String chave : atual.keys()) {
			danos.put(chave, atual.get(chave));
		}
		danos.remove(local.name());
		danos.put(local.name().toLowerCase(Locale.ROOT),
				new NumeroJson(BigDecimal.valueOf(Math.max(0, pontos))));
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : danos.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		valores.put(CHAVE_DANOS, builder.build());
		return new EstadoEmbarcacao(objetoDe(valores));
	}

	/**
	 * Incrementa (ou reduz, com delta negativo) o dano do local.
	 *
	 * @param local local de impacto
	 * @param delta variação do dano
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comDanoAdicional(LocalImpacto local, int delta) {
		return comDano(local, dano(local) + delta);
	}

	/**
	 * Retorna novo estado com todos os danos zerados.
	 *
	 * @return novo estado imutável sem danos
	 */
	public EstadoEmbarcacao semDanos() {
		Map<String, ValorJson> valores = copiaValores();
		valores.put(CHAVE_DANOS, danosZeradosJson());
		return new EstadoEmbarcacao(objetoDe(valores));
	}

	/**
	 * Tripulação atual: usa o valor explícito quando presente (limitado a zero)
	 * ou, na ausência, calcula {@code tripulacao do navio - dano de tripulação},
	 * também limitado a zero.
	 *
	 * @param navio navio registrado para o cálculo de fallback (pode ser nulo)
	 * @return tripulação atual não negativa
	 */
	public int tripulacaoAtual(Navio navio) {
		Optional<BigDecimal> valor = estado.getNumber(CHAVE_TRIPULACAO_ATUAL);
		if (valor.isPresent()) {
			return Math.max(0, valor.get().intValue());
		}
		if (navio == null) {
			return 0;
		}
		return Math.max(0, navio.tripulacao() - dano(LocalImpacto.TRIPULACAO));
	}

	/**
	 * Define a tripulação atual (limitada a zero).
	 *
	 * @param tripulacao nova tripulação atual
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comTripulacaoAtual(int tripulacao) {
		Map<String, ValorJson> valores = copiaValores();
		valores.put(CHAVE_TRIPULACAO_ATUAL,
				new NumeroJson(BigDecimal.valueOf(Math.max(0, tripulacao))));
		return new EstadoEmbarcacao(objetoDe(valores));
	}

	/**
	 * Define a tripulação atual e, havendo navio, sincroniza o dano de
	 * tripulação com {@code tripulacao do navio - tripulação atual}.
	 *
	 * @param tripulacao nova tripulação atual
	 * @param navio navio para sincronização, ou {@code null} para não sincronizar
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comTripulacaoAtualSincronizada(int tripulacao, Navio navio) {
		EstadoEmbarcacao atualizado = comTripulacaoAtual(tripulacao);
		return navio == null ? atualizado : atualizado.sincronizarDanoTripulacao(navio);
	}

	/**
	 * Recalcula o dano de tripulação a partir da tripulação atual e do total do
	 * navio.
	 *
	 * @param navio navio registrado; nulo devolve o próprio estado
	 * @return novo estado com o dano de tripulação sincronizado
	 */
	public EstadoEmbarcacao sincronizarDanoTripulacao(Navio navio) {
		if (navio == null) {
			return this;
		}
		int dano = Math.max(0, navio.tripulacao() - tripulacaoAtual(navio));
		return comDano(LocalImpacto.TRIPULACAO, dano);
	}

	/**
	 * Aplica perda de tripulação (limitada a zero) e sincroniza o dano de
	 * tripulação com o navio.
	 *
	 * @param quantidade tripulantes perdidos
	 * @param navio navio de referência para sincronização
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comPerdaDeTripulacao(int quantidade, Navio navio) {
		int atual = tripulacaoAtual(navio);
		return comTripulacaoAtual(Math.max(0, atual - quantidade)).sincronizarDanoTripulacao(navio);
	}

	/**
	 * Transição de assunção de uma nova embarcação: zera os danos, aplica os
	 * danos transferidos (exceto tripulação), define a tripulação transferida e
	 * sincroniza o dano de tripulação quando há navio registrado.
	 */
	public EstadoEmbarcacao assumirNavio(Navio novo, int tripulacaoTransferida,
			Map<LocalImpacto, Integer> danosTransferidos, boolean sincronizarDanoTripulacao) {
		EstadoEmbarcacao resultado = semDanos();
		if (danosTransferidos != null) {
			for (Map.Entry<LocalImpacto, Integer> entrada : danosTransferidos.entrySet()) {
				if (entrada.getKey() != LocalImpacto.TRIPULACAO && entrada.getValue() != null
						&& entrada.getValue() > 0) {
					resultado = resultado.comDano(entrada.getKey(), entrada.getValue());
				}
			}
		}
		resultado = resultado.comTripulacaoAtual(tripulacaoTransferida);
		return sincronizarDanoTripulacao ? resultado.sincronizarDanoTripulacao(novo) : resultado;
	}

	/** Troca de embarcação com tripulação transferida e danos zerados. */
	public EstadoEmbarcacao trocarNavio(int tripulacaoTransferida) {
		return comTripulacaoAtual(tripulacaoTransferida).semDanos();
	}

	/**
	 * Lê as cargas do documento ignorando registros inválidos; cargas sem
	 * mercadoria informada têm a mercadoria resolvida pela função fornecida.
	 *
	 * @param mercadoriaDaCarga resolve a mercadoria a partir do id da carga
	 *                           (pode ser nula)
	 * @return lista imutável de cargas válidas
	 */
	public List<Carga> cargas(Function<String, String> mercadoriaDaCarga) {
		ListaJson array = estado.getArray(CHAVE_CARGA).orElse(null);
		if (array == null) {
			return List.of();
		}
		List<Carga> cargas = new ArrayList<>();
		for (ValorJson valor : array.values()) {
			try {
				Carga carga = Carga.deJson(valor);
				if (carga.mercadoria().isEmpty()) {
					carga = new Carga(carga.id(),
							mercadoriaDaCarga == null ? "" : mercadoriaDaCarga.apply(carga.id()));
				}
				cargas.add(carga);
			} catch (RuntimeException ignored) {
				// registros de carga inválidos não entram na seleção
			}
		}
		return List.copyOf(cargas);
	}

	/**
	 * Substitui as cargas do documento pela lista serializada informada.
	 *
	 * @param cargas cargas a gravar
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comCargas(List<Carga> cargas) {
		List<ValorJson> valores = new ArrayList<>(cargas.size());
		for (Carga carga : cargas) {
			valores.add(carga.paraJson());
		}
		Map<String, ValorJson> estadoAtualizado = copiaValores();
		estadoAtualizado.put(CHAVE_CARGA, ListaJson.of(valores.toArray(ValorJson[]::new)));
		return new EstadoEmbarcacao(objetoDe(estadoAtualizado));
	}

	/**
	 * Acrescenta uma carga à lista existente.
	 *
	 * @param carga nova carga
	 * @param mercadoriaDaCarga resolve a mercadoria das cargas já existentes
	 * @return novo estado imutável
	 */
	public EstadoEmbarcacao comCargaAdicionada(Carga carga, Function<String, String> mercadoriaDaCarga) {
		List<Carga> atualizadas = new ArrayList<>(cargas(mercadoriaDaCarga));
		atualizadas.add(carga);
		return comCargas(atualizadas);
	}

	/**
	 * Descarta o excedente de carga quando a quantidade ultrapassa a capacidade,
	 * selecionando os índices mantidos por
	 * {@link PoliticaDescarteCarga#PADRAO}. Sem excedente, devolve o próprio
	 * estado com zero descartados.
	 *
	 * @param capacidade capacidade máxima do porão
	 * @return novo estado e quantidade de cargas descartadas
	 */
	public DescarteCarga descartarExcedenteDeCarga(int capacidade) {
		ListaJson carga = estado.getArray(CHAVE_CARGA).orElse(null);
		if (carga == null || carga.size() <= capacidade) {
			return new DescarteCarga(this, 0);
		}
		List<ValorJson> mantidos = new ArrayList<>(capacidade);
		for (int indice : PoliticaDescarteCarga.PADRAO.indicesMantidos(carga.size(), capacidade, null)) {
			mantidos.add(carga.get(indice));
		}
		int descartados = carga.size() - mantidos.size();
		ObjetoJson.Builder copia = ObjetoJson.builder();
		for (String chave : estado.keys()) {
			if (!CHAVE_CARGA.equals(chave)) {
				copia.put(chave, estado.get(chave));
			}
		}
		copia.put(CHAVE_CARGA, ListaJson.of(mantidos.toArray(ValorJson[]::new)));
		return new DescarteCarga(new EstadoEmbarcacao(copia.build()), descartados);
	}

	private Map<String, ValorJson> copiaValores() {
		Map<String, ValorJson> valores = new LinkedHashMap<>();
		for (String chave : estado.keys()) {
			valores.put(chave, estado.get(chave));
		}
		return valores;
	}

	private static ObjetoJson objetoDe(Map<String, ValorJson> valores) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		return builder.build();
	}

	/**
	 * Resultado do descarte de excedente de carga.
	 *
	 * @param estado novo estado da embarcação após o descarte
	 * @param descartados quantidade de cargas descartadas
	 */
	public record DescarteCarga(EstadoEmbarcacao estado, int descartados) {
	}
}
