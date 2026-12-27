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

	public Map<String, Ficha> demandaPorPorto() {
		return copiaOrdenada(demandaPorPorto);
	}

	public Map<String, Carta> modificacaoPorPorto() {
		return copiaOrdenada(modificacaoPorPorto);
	}

	public Map<String, Ficha> mercadorPorZona() {
		return copiaOrdenada(mercadorPorZona);
	}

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
			demandaPorPorto.remove(portoId);
		}
		return nova;
	}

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
