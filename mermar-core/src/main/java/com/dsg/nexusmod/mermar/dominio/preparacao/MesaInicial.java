package com.dsg.nexusmod.mermar.dominio.preparacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;

/**
 * Mesa inicial da partida: demandas e modificações por porto, mercadores por
 * zona e missões reveladas. Uso interno de {@code Preparacao}, sempre sob o
 * lock da preparação; as consultas retornam cópias imutáveis e a distribuição
 * preserva a ordem de consumo de {@link Baralhos}.
 */
public final class MesaInicial {

	private final Map<String, Ficha> demandaPorPorto = new LinkedHashMap<>();
	private final Map<String, Carta> modificacaoPorPorto = new LinkedHashMap<>();
	private final Map<String, Ficha> mercadorPorZona = new LinkedHashMap<>();
	private final List<Carta> missoesReveladas = new ArrayList<>();

	/**
	 * Distribui a mesa inicial retirando do topo dos baralhos: uma demanda e uma
	 * modificação por porto, um mercador por zona e as primeiras missões
	 * reveladas; a ordem de consumo de {@link Baralhos} é preservada.
	 *
	 * @param baralhos montes da preparação, obrigatório
	 * @param portos portos que receberão demanda e modificação
	 * @param zonas zonas que receberão mercador
	 * @param quantidadeMissoesReveladas missões a revelar inicialmente
	 * @throws NullPointerException se baralhos, portos ou zonas forem nulos
	 */
	public MesaInicial(Baralhos baralhos, List<String> portos, List<String> zonas, int quantidadeMissoesReveladas) {
		Objects.requireNonNull(baralhos, "baralhos são obrigatórios");
		Objects.requireNonNull(portos, "portos são obrigatórios");
		Objects.requireNonNull(zonas, "zonas são obrigatórias");
		for (String porto : portos) {
			demandaPorPorto.put(porto, baralhos.retirarFichaDoTopo(TipoFicha.DEMANDA));
			modificacaoPorPorto.put(porto, baralhos.retirarCartaDoTopo(TipoCarta.MODIFICACAO));
		}
		for (String zona : zonas) {
			mercadorPorZona.put(zona, baralhos.retirarFichaDoTopo(TipoFicha.MERCADOR));
		}
		for (int i = 0; i < quantidadeMissoesReveladas; i++) {
			missoesReveladas.add(baralhos.retirarCartaDoTopo(TipoCarta.MISSAO));
		}
	}

	/**
	 * Cópia imutável da demanda (ficha) por porto.
	 *
	 * @return mapa ordenado não modificável porto → demanda
	 */
	public Map<String, Ficha> demandaPorPorto() {
		return copiaOrdenada(demandaPorPorto);
	}

	/**
	 * Cópia imutável da modificação (carta) por porto.
	 *
	 * @return mapa ordenado não modificável porto → modificação
	 */
	public Map<String, Carta> modificacaoPorPorto() {
		return copiaOrdenada(modificacaoPorPorto);
	}

	/**
	 * Cópia imutável do mercador (ficha) por zona.
	 *
	 * @return mapa ordenado não modificável zona → mercador
	 */
	public Map<String, Ficha> mercadorPorZona() {
		return copiaOrdenada(mercadorPorZona);
	}

	/**
	 * Cópia imutável das missões reveladas na mesa.
	 *
	 * @return lista imutável de missões reveladas
	 */
	public List<Carta> missoesReveladas() {
		return List.copyOf(missoesReveladas);
	}

	/**
	 * Troca a demanda do porto por uma da reserva, enviando a antiga ao
	 * descarte de demandas; vazio quando a reserva acabou e o porto fica sem
	 * demanda.
	 */
	public Optional<Ficha> trocarDemandaDoPorto(String portoId, Baralhos baralhos) {
		Objects.requireNonNull(baralhos, "baralhos são obrigatórios");
		Ficha antiga = portoId == null ? null : demandaPorPorto.get(portoId);
		Optional<Ficha> nova = baralhos.trocarDemanda(antiga);
		if (nova.isPresent()) {
			demandaPorPorto.put(portoId, nova.get());
		} else if (antiga != null) {
			// Reserva vazia: a demanda antiga vai para descarte e o porto fica sem demanda.
			demandaPorPorto.remove(portoId);
		}
		return nova;
	}

	/**
	 * Remove a modificação atribuída ao porto.
	 *
	 * @param portoId identificador do porto (ignorado se nulo)
	 */
	public void removerModificacaoDoPorto(String portoId) {
		if (portoId != null) {
			modificacaoPorPorto.remove(portoId);
		}
	}

	/**
	 * Revela a próxima missão do baralho, mantendo-a na lista de missões
	 * expostas. Vazio quando o baralho não possui carta disponível.
	 */
	public Optional<Carta> revelarMissao(Baralhos baralhos) {
		Objects.requireNonNull(baralhos, "baralhos são obrigatórios");
		Optional<Carta> carta = baralhos.comprarCarta(TipoCarta.MISSAO);
		carta.ifPresent(missoesReveladas::add);
		return carta;
	}

	private static <K, V> Map<K, V> copiaOrdenada(Map<K, V> origem) {
		return Collections.unmodifiableMap(new LinkedHashMap<>(origem));
	}
}
