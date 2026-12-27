package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoGloria;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoRumor;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Estado de rumores, glória e especialistas por jogador extraído de
 * {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}; consultas retornam cópias imutáveis e as mutações passam
 * por operações de domínio.
 */
public final class EstadoRumores {

	private final Map<String, List<Rumor>> rumoresSecretosPorJogador = new LinkedHashMap<>();
	private final Map<String, List<Carta>> cartasGloriaParaRecolherPorJogador = new LinkedHashMap<>();
	private final Map<String, List<Rumor>> rumoresVisiveisPorJogador = new LinkedHashMap<>();
	private final Map<String, List<EfeitoRumorAtivo>> efeitosRumorTurnoPorJogador = new LinkedHashMap<>();
	private final Map<String, ResolucaoRumor> resolucaoRumorPorJogador = new LinkedHashMap<>();
	private final Map<String, ResolucaoGloria> resolucaoGloriaPorJogador = new LinkedHashMap<>();
	private final List<UsoGloria> usosGloria = new ArrayList<>();
	private final Map<String, List<Especialista>> especialistasPorJogador = new LinkedHashMap<>();

	public List<Rumor> rumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
	}

	public Rumor rumorSecretoPrincipal(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null || lista.isEmpty() ? null : lista.get(0);
	}

	public void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
		if (rumor == null) {
			return;
		}
		List<Rumor> lista = rumoresSecretosPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>());
		if (lista.stream().noneMatch(existente -> existente.id().equals(rumor.id()))) {
			lista.add(rumor);
		}
	}

	public boolean removerRumorSecreto(String jogadorId, String rumorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		if (lista == null || rumorId == null || rumorId.isBlank()) {
			return false;
		}
		boolean removido = lista.removeIf(rumor -> rumor.id().equals(rumorId));
		if (lista.isEmpty()) {
			rumoresSecretosPorJogador.remove(jogadorId);
		}
		return removido;
	}

	public List<Rumor> removerTodosRumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.remove(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
	}

	public List<Rumor> rumoresVisiveis(String jogadorId) {
		return List.copyOf(rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public void adicionarRumorVisivel(String jogadorId, Rumor rumor) {
		rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(rumor);
	}

	public boolean possuiEfeitoVisivel(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(rumor -> codigo.equals(rumor.efeitoCodigo()));
	}

	public Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(rumor -> codigo.equals(rumor.efeitoCodigo())).findFirst().orElse(null);
	}

	public Rumor consumirRumorVisivel(String jogadorId, String codigo) {
		List<Rumor> lista = rumoresVisiveisPorJogador.get(jogadorId);
		if (lista == null || lista.isEmpty()) {
			return null;
		}
		for (int i = 0; i < lista.size(); i++) {
			Rumor rumor = lista.get(i);
			if (!codigo.equals(rumor.efeitoCodigo())) {
				continue;
			}
			lista.remove(i);
			if (lista.isEmpty()) {
				rumoresVisiveisPorJogador.remove(jogadorId);
			}
			return rumor;
		}
		return null;
	}

	public void removerRumoresVisiveis(String jogadorId) {
		rumoresVisiveisPorJogador.remove(jogadorId);
	}

	public Map<String, List<Rumor>> copiaRumoresVisiveisPorJogador() {
		Map<String, List<Rumor>> copia = new LinkedHashMap<>();
		for (Map.Entry<String, List<Rumor>> entrada : rumoresVisiveisPorJogador.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	public void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor, int turno) {
		efeitosRumorTurnoPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>())
				.add(new EfeitoRumorAtivo(rumor, turno));
	}

	public EfeitoRumorAtivo efeitoRumorAtivo(String jogadorId, String codigo, int turno) {
		return efeitosRumorTurnoPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(ativo -> ativo.turno() == turno && codigo.equals(ativo.rumor().efeitoCodigo()))
				.findFirst().orElse(null);
	}

	public void removerEfeitosRumorTurno(String jogadorId) {
		efeitosRumorTurnoPorJogador.remove(jogadorId);
	}

	public void definirResolucaoRumor(String jogadorId, ResolucaoRumor resolucao) {
		resolucaoRumorPorJogador.put(jogadorId, resolucao);
	}

	public ResolucaoRumor resolucaoRumor(String jogadorId) {
		return resolucaoRumorPorJogador.get(jogadorId);
	}

	public void definirResolucaoGloria(String jogadorId, ResolucaoGloria resolucao) {
		resolucaoGloriaPorJogador.put(jogadorId, resolucao);
	}

	public ResolucaoGloria resolucaoGloria(String jogadorId) {
		return resolucaoGloriaPorJogador.get(jogadorId);
	}

	public void registrarUsoGloria(UsoGloria uso) {
		usosGloria.add(uso);
	}

	public Optional<UsoGloria> ultimoUsoDeOutroJogador(String jogadorId) {
		for (int i = usosGloria.size() - 1; i >= 0; i--) {
			UsoGloria uso = usosGloria.get(i);
			if (!uso.jogadorId().equals(jogadorId)) {
				return Optional.of(uso);
			}
		}
		return Optional.empty();
	}

	public List<Carta> cartasGloriaParaRecolher(String jogadorId) {
		return List.copyOf(cartasGloriaParaRecolherPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public void adicionarCartaGloriaParaRecolher(String jogadorId, Carta carta) {
		List<Carta> fila = cartasGloriaParaRecolherPorJogador.computeIfAbsent(jogadorId,
				chave -> new ArrayList<>());
		if (fila.stream().noneMatch(existente -> existente.id().equals(carta.id()))) {
			fila.add(carta);
		}
	}

	public void removerCartaGloriaParaRecolher(String jogadorId, Carta carta) {
		List<Carta> fila = cartasGloriaParaRecolherPorJogador.get(jogadorId);
		if (fila != null) {
			fila.removeIf(existente -> existente.id().equals(carta.id()));
			if (fila.isEmpty()) {
				cartasGloriaParaRecolherPorJogador.remove(jogadorId);
			}
		}
	}

	public List<Especialista> especialistas(String jogadorId) {
		return List.copyOf(especialistasPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
		return especialistasPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(especialista -> especialista.tipo() == tipo);
	}

	public boolean especialistaJaContratado(String cartaId) {
		return especialistasPorJogador.values().stream()
				.flatMap(List::stream)
				.anyMatch(especialista -> especialista.id().equals(cartaId));
	}

	public void adicionarEspecialista(String jogadorId, Especialista especialista) {
		especialistasPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(especialista);
	}

	public void definirEspecialistas(String jogadorId, List<Especialista> especialistas) {
		especialistasPorJogador.put(jogadorId, new ArrayList<>(especialistas));
	}

	public void removerEspecialistas(String jogadorId) {
		especialistasPorJogador.remove(jogadorId);
	}

	public Map<String, List<Especialista>> copiaEspecialistasPorJogador() {
		Map<String, List<Especialista>> copia = new LinkedHashMap<>();
		for (Map.Entry<String, List<Especialista>> entrada : especialistasPorJogador.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	public record EfeitoRumorAtivo(Rumor rumor, int turno) {
	}

	public record UsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra) {
	}
}
