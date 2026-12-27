package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Registro das estratégias de modificação com regra própria no domínio. Tipos
 * cuja ficha ainda não tem comportamento confirmado no agregado não são
 * registrados; {@code ARMAS_DE_LONGO_ALCANCE} permanece ausente até sua
 * tarefa de implementação.
 */
public final class RegistroModificacoes {

	public static final RegistroModificacoes PADRAO = new RegistroModificacoes();

	private final Map<TipoModificacao, EstrategiaModificacao> estrategias;

	private RegistroModificacoes() {
		EnumMap<TipoModificacao, EstrategiaModificacao> mapa = new EnumMap<>(TipoModificacao.class);
		mapa.put(TipoModificacao.DORMITORIOS_EXTRAS, DormitoriosExtras.INSTANCIA);
		mapa.put(TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS, VelasEAmarracoesAvancadas.INSTANCIA);
		mapa.put(TipoModificacao.CASCO_REFORCADO, CascoReforcado.INSTANCIA);
		mapa.put(TipoModificacao.PORAO_ESTENDIDO, PoraoEstendido.INSTANCIA);
		mapa.put(TipoModificacao.PUAS, Puas.INSTANCIA);
		mapa.put(TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA, AberturaParaCanhaoExtra.INSTANCIA);
		mapa.put(TipoModificacao.CANHOES_GIRATORIOS, CanhoesGiratorios.INSTANCIA);
		this.estrategias = Collections.unmodifiableMap(mapa);
	}

	public boolean contem(TipoModificacao tipo) {
		return tipo != null && estrategias.containsKey(tipo);
	}

	public Optional<EstrategiaModificacao> obter(TipoModificacao tipo) {
		return tipo == null ? Optional.empty() : Optional.ofNullable(estrategias.get(tipo));
	}

	public <T> Optional<T> capacidade(TipoModificacao tipo, Class<T> capacidade) {
		return obter(tipo).filter(capacidade::isInstance).map(capacidade::cast);
	}

	public <T> List<T> capacidades(Class<T> capacidade) {
		return estrategias.values().stream()
				.filter(capacidade::isInstance)
				.map(capacidade::cast)
				.toList();
	}

	public <T> Optional<T> capacidadeDeAlguma(List<TipoModificacao> tipos, Class<T> capacidade) {
		if (tipos == null) {
			return Optional.empty();
		}
		for (TipoModificacao tipo : tipos) {
			Optional<T> encontrada = capacidade(tipo, capacidade);
			if (encontrada.isPresent()) {
				return encontrada;
			}
		}
		return Optional.empty();
	}

	public Set<TipoModificacao> tipos() {
		return estrategias.keySet();
	}
}
