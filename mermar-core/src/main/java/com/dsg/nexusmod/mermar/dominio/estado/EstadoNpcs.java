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

	/**
	 * Localiza um NPC ativo pelo identificador lógico, percorrendo os NPCs
	 * ativos (a chave do mapa pode incluir zona/contexto).
	 *
	 * @param npcId identificador lógico do NPC
	 * @return NPC encontrado, ou vazio (incluindo {@code npcId} nulo)
	 */
	public Optional<Npc> porId(String npcId) {
		if (npcId == null) {
			return Optional.empty();
		}
		return npcsAtivos.values().stream().filter(npc -> npc.id().equals(npcId)).findFirst();
	}

	/**
	 * Localiza um NPC ativo pelo identificador lógico dentro de uma zona.
	 *
	 * @param npcId identificador lógico do NPC
	 * @param zonaId zona onde o NPC deve estar
	 * @return NPC encontrado, ou vazio
	 */
	public Optional<Npc> porIdNaZona(String npcId, String zonaId) {
		return npcsAtivos.values().stream()
				.filter(npc -> npc.id().equals(npcId) && npc.zonaId().equals(zonaId))
				.findFirst();
	}

	/**
	 * Consulta o NPC ativo diretamente pela chave de armazenamento.
	 *
	 * @param chave chave do NPC
	 * @return NPC da chave, ou vazio
	 */
	public Optional<Npc> porChave(String chave) {
		return chave == null ? Optional.empty() : Optional.ofNullable(npcsAtivos.get(chave));
	}

	/**
	 * Cópia imutável de todos os NPCs ativos.
	 *
	 * @return lista imutável de NPCs ativos
	 */
	public List<Npc> todos() {
		return List.copyOf(npcsAtivos.values());
	}

	/**
	 * Todos os NPCs empilhados (substituídos anteriormente por outro NPC da mesma
	 * chave e guardados para retorno após a derrota).
	 *
	 * @return lista imutável com o conteúdo de todas as pilhas
	 */
	public List<Npc> emPilhas() {
		List<Npc> lista = new ArrayList<>();
		for (Deque<Npc> pilha : pilhasNpc.values()) {
			lista.addAll(pilha);
		}
		return List.copyOf(lista);
	}

	/**
	 * Conteúdo atual da pilha de NPCs de uma chave (topo primeiro).
	 *
	 * @param chave chave do NPC
	 * @return cópia imutável da pilha, ou lista vazia
	 */
	public List<Npc> pilha(String chave) {
		Deque<Npc> pilha = chave == null ? null : pilhasNpc.get(chave);
		return pilha == null ? List.of() : List.copyOf(pilha);
	}

	/**
	 * Insere um NPC ativo pela sua chave; se já existir NPC da mesma chave, o
	 * anterior é empilhado (cópia) e será restaurado quando o atual for derrotado.
	 *
	 * @param npc NPC a inserir
	 */
	public void inserir(Npc npc) {
		String chave = npc.chave();
		Npc anterior = npcsAtivos.put(chave, npc);
		if (anterior != null) {
			pilhasNpc.computeIfAbsent(chave, valor -> new ArrayDeque<>()).push(anterior.copia());
		}
	}

	/**
	 * Remove o NPC derrotado e, havendo pilha para a mesma chave, restaura o NPC
	 * anterior como ativo; também descarta o controle associado ao identificador.
	 *
	 * @param npcId identificador lógico do NPC derrotado
	 * @return resultado com indicação de remoção e o NPC restaurado, se houver
	 */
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

	/**
	 * Agenda a entrada de um NPC para a rodada informada.
	 *
	 * @param rodada rodada limite em que a entrada deve ser aplicada
	 * @param entrada entrada agendada
	 */
	public void agendarEntrada(int rodada, EntradaNpc entrada) {
		entradasNpcAgendadas.add(new EntradaNpcAgendada(rodada, entrada));
	}

	/**
	 * Retira e devolve todas as entradas agendadas para rodadas até a informada,
	 * preservando a ordem de agendamento.
	 *
	 * @param rodada rodada corrente (limite inclusivo)
	 * @return lista imutável das entradas a aplicar
	 */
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

	/**
	 * Registra um encontro e o coloca na fila de encontros pendentes para
	 * processamento em ordem (FIFO).
	 *
	 * @param encontro encontro com jogador, NPC, ordem e contexto
	 */
	public void registrarEncontro(EncontroNpc encontro) {
		encontrosNpc.add(encontro);
		encontrosNpcPendentes.add(new EncontroNpcPendente(encontro.jogadorId(), encontro.npcId(),
				encontro.ordem(), encontro.contexto()));
	}

	/**
	 * Histórico imutável dos encontros registrados.
	 *
	 * @return lista imutável de encontros
	 */
	public List<EncontroNpc> encontros() {
		return List.copyOf(encontrosNpc);
	}

	/**
	 * Retira o próximo encontro pendente da fila (primeiro registrado).
	 *
	 * @return próximo encontro pendente, ou vazio
	 */
	public Optional<EncontroNpcPendente> retirarProximoEncontroPendente() {
		if (encontrosNpcPendentes.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(encontrosNpcPendentes.remove(0));
	}

	/**
	 * Consulta o controle de um NPC pelo identificador (com trim de espaços).
	 *
	 * @param npcId identificador do NPC
	 * @return controle associado, ou vazio
	 */
	public Optional<ControleNpc> controle(String npcId) {
		return npcId == null ? Optional.empty() : Optional.ofNullable(controlesNpc.get(npcId.trim()));
	}

	/**
	 * Consulta o controle de um NPC pela chave exata de armazenamento.
	 *
	 * @param chave chave do NPC
	 * @return controle associado, ou vazio
	 */
	public Optional<ControleNpc> controlePorChave(String chave) {
		return chave == null ? Optional.empty() : Optional.ofNullable(controlesNpc.get(chave));
	}

	/**
	 * Cópia imutável de todos os controles de NPC.
	 *
	 * @return lista imutável de controles
	 */
	public List<ControleNpc> controles() {
		return List.copyOf(controlesNpc.values());
	}

	/**
	 * Define o controle de um NPC, sobrescrevendo o anterior.
	 *
	 * @param npcId identificador do NPC
	 * @param controle controle a registrar
	 */
	public void definirControle(String npcId, ControleNpc controle) {
		controlesNpc.put(npcId, controle);
	}

	private record EntradaNpcAgendada(int rodada, EntradaNpc entrada) {
	}

	/**
	 * Encontro de NPC pendente de processamento na fila.
	 *
	 * @param jogadorId jogador que encontrará o NPC
	 * @param npcId identificador do NPC
	 * @param ordem ordem do encontro
	 * @param contexto contexto/origem do encontro
	 */
	public record EncontroNpcPendente(String jogadorId, String npcId, int ordem, String contexto) {
	}

	/**
	 * Resultado da remoção de um NPC derrotado.
	 *
	 * @param removido indica se o NPC foi encontrado e removido
	 * @param retorno NPC restaurado da pilha, ou {@code null}
	 */
	public record RemocaoNpc(boolean removido, Npc retorno) {
	}
}
