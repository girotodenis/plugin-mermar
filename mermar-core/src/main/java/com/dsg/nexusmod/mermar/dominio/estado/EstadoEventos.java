package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoEvento;

/**
 * Estado dos eventos de rodada, eventos persistentes e metadados de evento
 * extraído de {@code Partida}. Uso interno do agregado, sempre sob o lock de
 * {@code Partida}; consultas retornam cópias imutáveis e as mutações passam
 * por operações de domínio.
 */
public final class EstadoEventos {

	private final List<Evento> eventosDaRodada = new ArrayList<>();
	private final List<Evento> eventosAtivos = new ArrayList<>();
	private final List<ResolucaoEvento> resolucoesEvento = new ArrayList<>();
	private final Map<String, List<Ficha>> demandasPragaPorEvento = new LinkedHashMap<>();
	private final Map<String, Nacao> nacaoPortoAnteriorEvento = new LinkedHashMap<>();

	/**
	 * Adiciona um evento à lista de eventos da rodada (sem deduplicação).
	 *
	 * @param evento evento da rodada
	 */
	public void adicionarEventoDaRodada(Evento evento) {
		eventosDaRodada.add(evento);
	}

	/**
	 * Adiciona o evento à rodada apenas se ainda não estiver na lista.
	 *
	 * @param evento evento da rodada
	 */
	public void adicionarEventoDaRodadaSeAusente(Evento evento) {
		if (!eventosDaRodada.contains(evento)) {
			eventosDaRodada.add(evento);
		}
	}

	/**
	 * Cópia imutável dos eventos sorteados na rodada corrente.
	 *
	 * @return lista imutável de eventos da rodada
	 */
	public List<Evento> eventosDaRodada() {
		return List.copyOf(eventosDaRodada);
	}

	/** Limpa os eventos da rodada corrente (usado ao concluir a rodada). */
	public void limparEventosDaRodada() {
		eventosDaRodada.clear();
	}

	/**
	 * Adiciona um evento persistente/ativo se nenhum evento com o mesmo id já
	 * estiver ativo (deduplicação por id).
	 *
	 * @param evento evento a ativar
	 */
	public void adicionarEventoAtivoSeAusente(Evento evento) {
		boolean existente = eventosAtivos.stream().anyMatch(ativo -> ativo.id().equals(evento.id()));
		if (!existente) {
			eventosAtivos.add(evento);
		}
	}

	/**
	 * Cópia imutável dos eventos ativos/persistentes.
	 *
	 * @return lista imutável de eventos ativos
	 */
	public List<Evento> eventosAtivos() {
		return List.copyOf(eventosAtivos);
	}

	/**
	 * Eventos vigentes na partida: os da rodada corrente seguidos dos ativos que
	 * ainda não apareceram, comparados pelo id para evitar duplicidade.
	 *
	 * @return lista imutável de eventos vigentes
	 */
	public List<Evento> eventosVigentes() {
		List<Evento> vigentes = new ArrayList<>(eventosDaRodada);
		for (Evento evento : eventosAtivos) {
			boolean repetido = vigentes.stream().anyMatch(ativo -> ativo.id().equals(evento.id()));
			if (!repetido) {
				vigentes.add(evento);
			}
		}
		return List.copyOf(vigentes);
	}

	/**
	 * Registra uma resolução de evento no histórico em ordem de ocorrência.
	 *
	 * @param resolucao resolução registrada
	 */
	public void registrarResolucao(ResolucaoEvento resolucao) {
		resolucoesEvento.add(resolucao);
	}

	/**
	 * Cópia imutável do histórico de resoluções de evento.
	 *
	 * @return lista imutável de resoluções
	 */
	public List<ResolucaoEvento> resolucoes() {
		return List.copyOf(resolucoesEvento);
	}

	/**
	 * Última resolução registrada, se houver.
	 *
	 * @return última resolução ou vazio
	 */
	public Optional<ResolucaoEvento> ultimaResolucao() {
		return resolucoesEvento.isEmpty() ? Optional.empty()
				: Optional.of(resolucoesEvento.get(resolucoesEvento.size() - 1));
	}

	/**
	 * Detalhe da resolução mais recente de um evento específico, procurando do
	 * fim para o início do histórico.
	 *
	 * @param eventoId identificador do evento
	 * @return detalhe da última resolução do evento, ou string vazia
	 */
	public String detalheUltimaResolucaoDoEvento(String eventoId) {
		for (int i = resolucoesEvento.size() - 1; i >= 0; i--) {
			ResolucaoEvento resolucao = resolucoesEvento.get(i);
			if (eventoId.equals(resolucao.eventoId())) {
				return resolucao.detalhe();
			}
		}
		return "";
	}

	/**
	 * Demandas de Praga pendentes para o evento informado.
	 *
	 * @param eventoId identificador do evento
	 * @return cópia imutável das fichas de demanda, ou lista vazia
	 */
	public List<Ficha> demandasPraga(String eventoId) {
		List<Ficha> demandas = demandasPragaPorEvento.get(eventoId);
		return demandas == null ? List.of() : List.copyOf(demandas);
	}

	/**
	 * Registra as fichas de demanda da Praga associadas a um evento (cópia
	 * imutável).
	 *
	 * @param eventoId identificador do evento
	 * @param fichas fichas de demanda sorteadas
	 */
	public void registrarDemandasPraga(String eventoId, List<Ficha> fichas) {
		demandasPragaPorEvento.put(eventoId, List.copyOf(fichas));
	}

	/**
	 * Retira e devolve as demandas de Praga registradas para o evento.
	 *
	 * @param eventoId identificador do evento
	 * @return cópia imutável das fichas retiradas, ou lista vazia
	 */
	public List<Ficha> retirarDemandasPraga(String eventoId) {
		List<Ficha> fichas = demandasPragaPorEvento.remove(eventoId);
		return fichas == null ? List.of() : List.copyOf(fichas);
	}

	/**
	 * Guarda a nação do porto anterior ao evento, preservando o primeiro valor
	 * registrado para o evento (não sobrescreve).
	 *
	 * @param eventoId identificador do evento
	 * @param nacao nação a guardar
	 */
	public void guardarNacaoPortoAnterior(String eventoId, Nacao nacao) {
		nacaoPortoAnteriorEvento.putIfAbsent(eventoId, nacao);
	}

	/**
	 * Retira a nação do porto anterior guardada para o evento.
	 *
	 * @param eventoId identificador do evento
	 * @return nação guardada, ou {@code null}
	 */
	public Nacao retirarNacaoPortoAnterior(String eventoId) {
		return nacaoPortoAnteriorEvento.remove(eventoId);
	}
}
