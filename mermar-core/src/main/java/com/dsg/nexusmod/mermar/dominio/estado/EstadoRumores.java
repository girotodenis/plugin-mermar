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

	/**
	 * Cópia imutável dos rumores secretos do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return lista imutável de rumores secretos
	 */
	public List<Rumor> rumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
	}

	/**
	 * Primeiro rumor secreto do jogador (rumor principal).
	 *
	 * @param jogadorId identificador do jogador
	 * @return primeiro rumor secreto, ou {@code null}
	 */
	public Rumor rumorSecretoPrincipal(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null || lista.isEmpty() ? null : lista.get(0);
	}

	/**
	 * Adiciona um rumor secreto ao jogador, ignorando nulos e deduplicando por
	 * id.
	 *
	 * @param jogadorId identificador do jogador
	 * @param rumor rumor a adicionar
	 */
	public void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
		if (rumor == null) {
			return;
		}
		List<Rumor> lista = rumoresSecretosPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>());
		if (lista.stream().noneMatch(existente -> existente.id().equals(rumor.id()))) {
			lista.add(rumor);
		}
	}

	/**
	 * Remove o rumor secreto do jogador pelo id, descartando a entrada do jogador
	 * quando a lista fica vazia.
	 *
	 * @param jogadorId identificador do jogador
	 * @param rumorId identificador do rumor
	 * @return {@code true} se algum rumor foi removido
	 */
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

	/**
	 * Remove e devolve todos os rumores secretos do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return cópia imutável dos rumores removidos
	 */
	public List<Rumor> removerTodosRumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.remove(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
	}

	/**
	 * Cópia imutável dos rumores visíveis (efeitos ativos) do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return lista imutável de rumores visíveis
	 */
	public List<Rumor> rumoresVisiveis(String jogadorId) {
		return List.copyOf(rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()));
	}

	/**
	 * Adiciona um rumor visível ao jogador; não deduplica (efeitos iguais podem
	 * coexistir e são consumidos em ordem de inserção).
	 *
	 * @param jogadorId identificador do jogador
	 * @param rumor rumor visível
	 */
	public void adicionarRumorVisivel(String jogadorId, Rumor rumor) {
		rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(rumor);
	}

	/**
	 * Indica se o jogador possui algum rumor visível com o código de efeito.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do efeito do rumor
	 * @return {@code true} se houver correspondência
	 */
	public boolean possuiEfeitoVisivel(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(rumor -> codigo.equals(rumor.efeitoCodigo()));
	}

	/**
	 * Primeiro rumor visível do jogador com o código de efeito.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do efeito
	 * @return rumor correspondente, ou {@code null}
	 */
	public Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(rumor -> codigo.equals(rumor.efeitoCodigo())).findFirst().orElse(null);
	}

	/**
	 * Consome (remove) o primeiro rumor visível do jogador com o código de efeito.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do efeito
	 * @return rumor consumido, ou {@code null} se não havia correspondência
	 */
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

	/**
	 * Remove todos os rumores visíveis do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void removerRumoresVisiveis(String jogadorId) {
		rumoresVisiveisPorJogador.remove(jogadorId);
	}

	/**
	 * Cópia imutável do mapa de rumores visíveis por jogador.
	 *
	 * @return mapa não modificável de listas imutáveis
	 */
	public Map<String, List<Rumor>> copiaRumoresVisiveisPorJogador() {
		Map<String, List<Rumor>> copia = new LinkedHashMap<>();
		for (Map.Entry<String, List<Rumor>> entrada : rumoresVisiveisPorJogador.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	/**
	 * Registra um efeito de rumor ativo no turno informado para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param rumor rumor/efeito ativado
	 * @param turno turno em que o efeito foi registrado
	 */
	public void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor, int turno) {
		efeitosRumorTurnoPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>())
				.add(new EfeitoRumorAtivo(rumor, turno));
	}

	/**
	 * Localiza o primeiro efeito de rumor ativo do jogador no turno e código
	 * informados.
	 *
	 * @param jogadorId identificador do jogador
	 * @param codigo código do efeito
	 * @param turno turno de ativação
	 * @return efeito ativo correspondente, ou {@code null}
	 */
	public EfeitoRumorAtivo efeitoRumorAtivo(String jogadorId, String codigo, int turno) {
		return efeitosRumorTurnoPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(ativo -> ativo.turno() == turno && codigo.equals(ativo.rumor().efeitoCodigo()))
				.findFirst().orElse(null);
	}

	/**
	 * Remove todos os efeitos de rumor do turno registrados para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void removerEfeitosRumorTurno(String jogadorId) {
		efeitosRumorTurnoPorJogador.remove(jogadorId);
	}

	/**
	 * Define a última resolução de rumor registrada para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param resolucao resolução registrada
	 */
	public void definirResolucaoRumor(String jogadorId, ResolucaoRumor resolucao) {
		resolucaoRumorPorJogador.put(jogadorId, resolucao);
	}

	/**
	 * Última resolução de rumor do jogador, se houver.
	 *
	 * @param jogadorId identificador do jogador
	 * @return resolução registrada, ou {@code null}
	 */
	public ResolucaoRumor resolucaoRumor(String jogadorId) {
		return resolucaoRumorPorJogador.get(jogadorId);
	}

	/**
	 * Define a última resolução de glória registrada para o jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param resolucao resolução registrada
	 */
	public void definirResolucaoGloria(String jogadorId, ResolucaoGloria resolucao) {
		resolucaoGloriaPorJogador.put(jogadorId, resolucao);
	}

	/**
	 * Última resolução de glória do jogador, se houver.
	 *
	 * @param jogadorId identificador do jogador
	 * @return resolução registrada, ou {@code null}
	 */
	public ResolucaoGloria resolucaoGloria(String jogadorId) {
		return resolucaoGloriaPorJogador.get(jogadorId);
	}

	/**
	 * Registra um uso de carta de glória no histórico da partida.
	 *
	 * @param uso uso registrado
	 */
	public void registrarUsoGloria(UsoGloria uso) {
		usosGloria.add(uso);
	}

	/**
	 * Último uso de glória feito por um jogador diferente do informado,
	 * percorrendo o histórico do fim para o início (usado por efeitos que
	 * reagem à glória alheia).
	 *
	 * @param jogadorId identificador do jogador a excluir
	 * @return último uso de outro jogador, ou vazio
	 */
	public Optional<UsoGloria> ultimoUsoDeOutroJogador(String jogadorId) {
		for (int i = usosGloria.size() - 1; i >= 0; i--) {
			UsoGloria uso = usosGloria.get(i);
			if (!uso.jogadorId().equals(jogadorId)) {
				return Optional.of(uso);
			}
		}
		return Optional.empty();
	}

	/**
	 * Fila imutável de cartas de glória a recolher pelo jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return cópia imutável da fila
	 */
	public List<Carta> cartasGloriaParaRecolher(String jogadorId) {
		return List.copyOf(cartasGloriaParaRecolherPorJogador.getOrDefault(jogadorId, List.of()));
	}

	/**
	 * Adiciona uma carta à fila de recolha de glória do jogador, deduplicando por
	 * id.
	 *
	 * @param jogadorId identificador do jogador
	 * @param carta carta a recolher
	 */
	public void adicionarCartaGloriaParaRecolher(String jogadorId, Carta carta) {
		List<Carta> fila = cartasGloriaParaRecolherPorJogador.computeIfAbsent(jogadorId,
				chave -> new ArrayList<>());
		if (fila.stream().noneMatch(existente -> existente.id().equals(carta.id()))) {
			fila.add(carta);
		}
	}

	/**
	 * Remove uma carta da fila de recolha de glória do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param carta carta a remover (comparada pelo id)
	 */
	public void removerCartaGloriaParaRecolher(String jogadorId, Carta carta) {
		List<Carta> fila = cartasGloriaParaRecolherPorJogador.get(jogadorId);
		if (fila != null) {
			fila.removeIf(existente -> existente.id().equals(carta.id()));
			if (fila.isEmpty()) {
				cartasGloriaParaRecolherPorJogador.remove(jogadorId);
			}
		}
	}

	/**
	 * Cópia imutável dos especialistas contratados pelo jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return lista imutável de especialistas
	 */
	public List<Especialista> especialistas(String jogadorId) {
		return List.copyOf(especialistasPorJogador.getOrDefault(jogadorId, List.of()));
	}

	/**
	 * Verifica se o jogador possui especialista de um determinado tipo.
	 *
	 * @param jogadorId identificador do jogador
	 * @param tipo tipo do especialista
	 * @return {@code true} se possuir
	 */
	public boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
		return especialistasPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(especialista -> especialista.tipo() == tipo);
	}

	/**
	 * Verifica se a carta de especialista já foi contratada por qualquer
	 * jogador (unicidade global da carta no jogo).
	 *
	 * @param cartaId identificador da carta de especialista
	 * @return {@code true} se já estiver em uso
	 */
	public boolean especialistaJaContratado(String cartaId) {
		return especialistasPorJogador.values().stream()
				.flatMap(List::stream)
				.anyMatch(especialista -> especialista.id().equals(cartaId));
	}

	/**
	 * Adiciona um especialista ao jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param especialista especialista contratado
	 */
	public void adicionarEspecialista(String jogadorId, Especialista especialista) {
		especialistasPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(especialista);
	}

	/**
	 * Substitui a lista de especialistas do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param especialistas nova lista de especialistas
	 */
	public void definirEspecialistas(String jogadorId, List<Especialista> especialistas) {
		especialistasPorJogador.put(jogadorId, new ArrayList<>(especialistas));
	}

	/**
	 * Remove todos os especialistas do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 */
	public void removerEspecialistas(String jogadorId) {
		especialistasPorJogador.remove(jogadorId);
	}

	/**
	 * Cópia imutável do mapa de especialistas por jogador.
	 *
	 * @return mapa não modificável de listas imutáveis
	 */
	public Map<String, List<Especialista>> copiaEspecialistasPorJogador() {
		Map<String, List<Especialista>> copia = new LinkedHashMap<>();
		for (Map.Entry<String, List<Especialista>> entrada : especialistasPorJogador.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	/**
	 * Efeito de rumor ativo no turno informado.
	 *
	 * @param rumor rumor que originou o efeito
	 * @param turno turno de ativação
	 */
	public record EfeitoRumorAtivo(Rumor rumor, int turno) {
	}

	/**
	 * Registro de um uso de carta de glória.
	 *
	 * @param jogadorId jogador que usou a carta
	 * @param carta carta de glória usada
	 * @param efeito código do efeito aplicado
	 * @param detalhe descrição textual do uso
	 * @param extra dados extras JSON do efeito, quando houver
	 */
	public record UsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra) {
	}
}
