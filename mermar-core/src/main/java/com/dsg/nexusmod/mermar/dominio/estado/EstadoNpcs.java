package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.ControleNpc;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida.EncontroNpc;

/**
 * Estado dos NPCs (ativos, pilhas, controles, encontros e entradas agendadas)
 * extraído de {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}; consultas retornam cópias imutáveis e as mutações passam
 * por operações de domínio.
 */
public final class EstadoNpcs {

	private final Map<String, Npc> npcsAtivos = new LinkedHashMap<>();
	private final Map<String, Deque<Npc>> pilhasNpc = new LinkedHashMap<>();
	private final List<EntradaNpcAgendada> entradasNpcAgendadas = new ArrayList<>();
	private final List<EncontroNpc> encontrosNpc = new ArrayList<>();
	private final List<EncontroNpcPendente> encontrosNpcPendentes = new ArrayList<>();
	private final Map<String, ControleNpc> controlesNpc = new LinkedHashMap<>();

	public Optional<Npc> porId(String npcId) {
		if (npcId == null) {
			return Optional.empty();
		}
		return npcsAtivos.values().stream().filter(npc -> npc.id().equals(npcId)).findFirst();
	}

	public Optional<Npc> porIdNaZona(String npcId, String zonaId) {
		return npcsAtivos.values().stream()
				.filter(npc -> npc.id().equals(npcId) && npc.zonaId().equals(zonaId))
				.findFirst();
	}

	public Optional<Npc> porChave(String chave) {
		return chave == null ? Optional.empty() : Optional.ofNullable(npcsAtivos.get(chave));
	}

	public List<Npc> todos() {
		return List.copyOf(npcsAtivos.values());
	}

	public List<Npc> emPilhas() {
		List<Npc> lista = new ArrayList<>();
		for (Deque<Npc> pilha : pilhasNpc.values()) {
			lista.addAll(pilha);
		}
		return List.copyOf(lista);
	}

	public List<Npc> pilha(String chave) {
		Deque<Npc> pilha = chave == null ? null : pilhasNpc.get(chave);
		return pilha == null ? List.of() : List.copyOf(pilha);
	}

	public void inserir(Npc npc) {
		String chave = npc.chave();
		Npc anterior = npcsAtivos.put(chave, npc);
		if (anterior != null) {
			pilhasNpc.computeIfAbsent(chave, valor -> new ArrayDeque<>()).push(anterior.copia());
		}
	}

	public RemocaoNpc removerDerrotado(String npcId) {
		Npc npc = porId(npcId).orElse(null);
		if (npc == null) {
			return new RemocaoNpc(false, null);
		}
		String chave = npc.chave();
		npcsAtivos.remove(chave);
		Npc retorno = null;
		Deque<Npc> pilha = pilhasNpc.get(chave);
		if (pilha != null && !pilha.isEmpty()) {
			retorno = pilha.pop();
			npcsAtivos.put(chave, retorno);
		}
		controlesNpc.remove(npcId);
		return new RemocaoNpc(true, retorno);
	}

	public void agendarEntrada(int rodada, EntradaNpc entrada) {
		entradasNpcAgendadas.add(new EntradaNpcAgendada(rodada, entrada));
	}

	public List<EntradaNpc> retirarEntradasAgendadasAte(int rodada) {
		List<EntradaNpcAgendada> paraAplicar = new ArrayList<>();
		for (EntradaNpcAgendada agendada : entradasNpcAgendadas) {
			if (agendada.rodada() <= rodada) {
				paraAplicar.add(agendada);
			}
		}
		entradasNpcAgendadas.removeAll(paraAplicar);
		List<EntradaNpc> entradas = new ArrayList<>();
		for (EntradaNpcAgendada agendada : paraAplicar) {
			entradas.add(agendada.entrada());
		}
		return List.copyOf(entradas);
	}

	public void registrarEncontro(EncontroNpc encontro) {
		encontrosNpc.add(encontro);
		encontrosNpcPendentes.add(new EncontroNpcPendente(encontro.jogadorId(), encontro.npcId(),
				encontro.ordem(), encontro.contexto()));
	}

	public List<EncontroNpc> encontros() {
		return List.copyOf(encontrosNpc);
	}

	public Optional<EncontroNpcPendente> retirarProximoEncontroPendente() {
		if (encontrosNpcPendentes.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(encontrosNpcPendentes.remove(0));
	}

	public Optional<ControleNpc> controle(String npcId) {
		return npcId == null ? Optional.empty() : Optional.ofNullable(controlesNpc.get(npcId.trim()));
	}

	public Optional<ControleNpc> controlePorChave(String chave) {
		return chave == null ? Optional.empty() : Optional.ofNullable(controlesNpc.get(chave));
	}

	public List<ControleNpc> controles() {
		return List.copyOf(controlesNpc.values());
	}

	public void definirControle(String npcId, ControleNpc controle) {
		controlesNpc.put(npcId, controle);
	}

	private record EntradaNpcAgendada(int rodada, EntradaNpc entrada) {
	}

	public record EncontroNpcPendente(String jogadorId, String npcId, int ordem, String contexto) {
	}

	public record RemocaoNpc(boolean removido, Npc retorno) {
	}
}
