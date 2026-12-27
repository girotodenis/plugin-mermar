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

	public void adicionarEventoDaRodada(Evento evento) {
		eventosDaRodada.add(evento);
	}

	public void adicionarEventoDaRodadaSeAusente(Evento evento) {
		if (!eventosDaRodada.contains(evento)) {
			eventosDaRodada.add(evento);
		}
	}

	public List<Evento> eventosDaRodada() {
		return List.copyOf(eventosDaRodada);
	}

	public void limparEventosDaRodada() {
		eventosDaRodada.clear();
	}

	public void adicionarEventoAtivoSeAusente(Evento evento) {
		boolean existente = eventosAtivos.stream().anyMatch(ativo -> ativo.id().equals(evento.id()));
		if (!existente) {
			eventosAtivos.add(evento);
		}
	}

	public List<Evento> eventosAtivos() {
		return List.copyOf(eventosAtivos);
	}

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

	public void registrarResolucao(ResolucaoEvento resolucao) {
		resolucoesEvento.add(resolucao);
	}

	public List<ResolucaoEvento> resolucoes() {
		return List.copyOf(resolucoesEvento);
	}

	public Optional<ResolucaoEvento> ultimaResolucao() {
		return resolucoesEvento.isEmpty() ? Optional.empty()
				: Optional.of(resolucoesEvento.get(resolucoesEvento.size() - 1));
	}

	public String detalheUltimaResolucaoDoEvento(String eventoId) {
		for (int i = resolucoesEvento.size() - 1; i >= 0; i--) {
			ResolucaoEvento resolucao = resolucoesEvento.get(i);
			if (eventoId.equals(resolucao.eventoId())) {
				return resolucao.detalhe();
			}
		}
		return "";
	}

	public List<Ficha> demandasPraga(String eventoId) {
		List<Ficha> demandas = demandasPragaPorEvento.get(eventoId);
		return demandas == null ? List.of() : List.copyOf(demandas);
	}

	public void registrarDemandasPraga(String eventoId, List<Ficha> fichas) {
		demandasPragaPorEvento.put(eventoId, List.copyOf(fichas));
	}

	public List<Ficha> retirarDemandasPraga(String eventoId) {
		List<Ficha> fichas = demandasPragaPorEvento.remove(eventoId);
		return fichas == null ? List.of() : List.copyOf(fichas);
	}

	public void guardarNacaoPortoAnterior(String eventoId, Nacao nacao) {
		nacaoPortoAnteriorEvento.putIfAbsent(eventoId, nacao);
	}

	public Nacao retirarNacaoPortoAnterior(String eventoId) {
		return nacaoPortoAnteriorEvento.remove(eventoId);
	}
}
