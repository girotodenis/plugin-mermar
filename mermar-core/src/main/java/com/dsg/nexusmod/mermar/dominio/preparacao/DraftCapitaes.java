package com.dsg.nexusmod.mermar.dominio.preparacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;

/**
 * Estado e transições da distribuição de capitães: sorteio direto, lotes por
 * jogador, draft de cartas e sucessão. Uso interno de {@code Preparacao},
 * sempre sob o lock da preparação; as consultas retornam cópias imutáveis e a
 * ordem de distribuição/validação é preservada.
 */
public final class DraftCapitaes {

	public static final int TAMANHO_MAO_DRAFT = 3;

	@FunctionalInterface
	public interface ValidadorCapitao {
		void validar(Capitao capitao);
	}

	private final List<String> jogadores;
	private final ModoCapitaes modo;
	private final boolean draftAtivoConfigurado;
	private final ValidadorCapitao validador;

	private final Map<String, Capitao> capitaes = new LinkedHashMap<>();
	private final List<Capitao> capitaesReserva = new ArrayList<>();
	private final Map<String, List<Capitao>> lotes = new LinkedHashMap<>();
	private final Map<String, List<Capitao>> disponiveisSucessao = new LinkedHashMap<>();
	private final Map<String, List<Capitao>> maosDraft = new LinkedHashMap<>();
	private final Map<String, List<Capitao>> reservasDraft = new LinkedHashMap<>();
	private final List<Capitao> baralhoDraft = new ArrayList<>();
	private final Set<String> escolhasDraft = new LinkedHashSet<>();

	private boolean draftAtivo;
	private int rodadaDraft;
	private int totalRodadasDraft;
	private String sentidoDraft = "ESQUERDA";
	private int capitaesPorJogadorDraft;

	private DraftCapitaes(List<String> jogadores, List<Capitao> disponiveis, ModoCapitaes modo,
			boolean draftAtivoConfigurado, ValidadorCapitao validador) {
		this.jogadores = List.copyOf(Objects.requireNonNull(jogadores, "jogadores são obrigatórios"));
		this.modo = modo == null ? ModoCapitaes.SORTEIO_DIRETO : modo;
		this.draftAtivoConfigurado = draftAtivoConfigurado;
		this.validador = validador == null ? capitao -> {
		} : validador;
		distribuir(Objects.requireNonNull(disponiveis, "capitães disponíveis são obrigatórios"));
	}

	/**
	 * Distribui capitães já embaralhados conforme modo e configuração de draft,
	 * preservando a ordem de validação e de consumo da lista.
	 */
	public static DraftCapitaes distribuir(List<String> jogadores, List<Capitao> disponiveis,
			ModoCapitaes modo, boolean draftAtivoConfigurado, ValidadorCapitao validador) {
		return new DraftCapitaes(jogadores, disponiveis, modo, draftAtivoConfigurado, validador);
	}

	private void distribuir(List<Capitao> disponiveis) {
		if (draftAtivoConfigurado) {
			distribuirCapitaesPorDraft(disponiveis);
			return;
		}
		if (modo == ModoCapitaes.LOTE_ESCOLHA) {
			distribuirCapitaesEmLotes(disponiveis);
			return;
		}
		for (int i = 0; i < jogadores.size(); i++) {
			String jogador = jogadores.get(i);
			Capitao capitao = disponiveis.get(i);
			validarCapitao(capitao);
			capitaes.put(jogador, capitao);
		}
		for (Capitao reserva : disponiveis.subList(jogadores.size(), disponiveis.size())) {
			validarCapitao(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(jogadores.size(), disponiveis.size()));
	}

	private void distribuirCapitaesPorDraft(List<Capitao> disponiveis) {
		capitaesPorJogadorDraft = disponiveis.size() / jogadores.size();
		int indiceUsado = capitaesPorJogadorDraft * jogadores.size();
		for (Capitao reserva : disponiveis.subList(indiceUsado, disponiveis.size())) {
			validarCapitao(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(indiceUsado, disponiveis.size()));

		for (String jogador : jogadores) {
			maosDraft.put(jogador, new ArrayList<>());
			reservasDraft.put(jogador, new ArrayList<>());
		}

		totalRodadasDraft = (capitaesPorJogadorDraft + TAMANHO_MAO_DRAFT - 1) / TAMANHO_MAO_DRAFT;
		rodadaDraft = 1;
		draftAtivo = totalRodadasDraft > 0;
		sentidoDraft = "ESQUERDA";
		baralhoDraft.clear();
		baralhoDraft.addAll(disponiveis.subList(0, indiceUsado));
		distribuirProximaRodadaDraft();
	}

	private void distribuirProximaRodadaDraft() {
		int quantidade = Math.min(TAMANHO_MAO_DRAFT,
				capitaesPorJogadorDraft - ((rodadaDraft - 1) * TAMANHO_MAO_DRAFT));
		if (quantidade <= 0 || baralhoDraft.size() < quantidade * jogadores.size()) {
			return;
		}
		for (String jogador : jogadores) {
			List<Capitao> mao = maosDraft.get(jogador);
			mao.clear();
			for (int i = 0; i < quantidade; i++) {
				Capitao carta = baralhoDraft.remove(0);
				validarCapitao(carta);
				mao.add(carta);
			}
		}
		escolhasDraft.clear();
		sentidoDraft = rodadaDraft % 2 == 1 ? "ESQUERDA" : "DIREITA";
		if (quantidade == 1) {
			for (String jogador : jogadores) {
				List<Capitao> mao = maosDraft.get(jogador);
				reservasDraft.get(jogador).addAll(mao);
				mao.clear();
			}
			concluirRodadaDraft();
		}
	}

	private void distribuirCapitaesEmLotes(List<Capitao> disponiveis) {
		int porJogador = disponiveis.size() / jogadores.size();
		int indice = 0;
		for (String jogador : jogadores) {
			List<Capitao> bloco = new ArrayList<>(porJogador);
			for (int i = 0; i < porJogador; i++) {
				Capitao capitao = disponiveis.get(indice++);
				validarCapitao(capitao);
				bloco.add(capitao);
			}
			lotes.put(jogador, List.copyOf(bloco));
			disponiveisSucessao.put(jogador, new ArrayList<>(bloco));
		}
		for (Capitao reserva : disponiveis.subList(indice, disponiveis.size())) {
			validarCapitao(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(indice, disponiveis.size()));
	}

	private void validarCapitao(Capitao capitao) {
		validador.validar(capitao);
	}

	public boolean draftAtivo() {
		return draftAtivo;
	}

	public int rodadaDraft() {
		return rodadaDraft;
	}

	public int totalRodadasDraft() {
		return totalRodadasDraft;
	}

	public String sentidoDraft() {
		return sentidoDraft;
	}

	public boolean draftPendentePara(String jogadorId) {
		return draftAtivo && !escolhasDraft.contains(jogadorId);
	}

	public boolean draftConfirmadoPor(String jogadorId) {
		return escolhasDraft.contains(jogadorId);
	}

	public List<Capitao> maoDraft(String jogadorId) {
		return List.copyOf(maosDraft.getOrDefault(jogadorId, List.of()));
	}

	public List<Capitao> reservaDraft(String jogadorId) {
		return List.copyOf(reservasDraft.getOrDefault(jogadorId, List.of()));
	}

	public Optional<Capitao> primeiraCartaDraft(String jogadorId) {
		List<Capitao> mao = maosDraft.getOrDefault(jogadorId, List.of());
		return mao.isEmpty() ? Optional.empty() : Optional.of(mao.get(0));
	}

	public int totalCartasDraft() {
		return maosDraft.values().stream().mapToInt(List::size).sum();
	}

	/** Confirma a carta escolhida pelo jogador e executa passagem ou finalização automáticas. */
	public boolean escolherCapitaoDraft(String jogadorId, String capitaoId) {
		if (!draftAtivo) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"O draft de capitães não está ativo");
		}
		if (escolhasDraft.contains(jogadorId)) {
			return false;
		}
		List<Capitao> mao = maosDraft.get(jogadorId);
		if (mao == null || capitaoId == null || capitaoId.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Escolha uma carta válida da mão atual");
		}
		Capitao escolhido = null;
		for (Capitao carta : mao) {
			if (carta.id().equals(capitaoId.trim())) {
				escolhido = carta;
				break;
			}
		}
		if (escolhido == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Capitão " + capitaoId + " não está na mão atual de " + jogadorId);
		}
		mao.remove(escolhido);
		reservasDraft.get(jogadorId).add(escolhido);
		escolhasDraft.add(jogadorId);

		if (mao.size() == 1) {
			reservasDraft.get(jogadorId).add(mao.remove(0));
		}
		if (escolhasDraft.size() == jogadores.size()) {
			concluirPassoDraft();
		}
		return true;
	}

	private void concluirPassoDraft() {
		boolean todasAsMaosVazias = true;
		for (String jogador : jogadores) {
			List<Capitao> mao = maosDraft.get(jogador);
			if (mao.size() == 1) {
				reservasDraft.get(jogador).add(mao.remove(0));
			}
			if (!mao.isEmpty()) {
				todasAsMaosVazias = false;
			}
		}
		if (todasAsMaosVazias) {
			concluirRodadaDraft();
			return;
		}
		passarMaosDraft();
		escolhasDraft.clear();
	}

	private void passarMaosDraft() {
		Map<String, List<Capitao>> recebidas = new LinkedHashMap<>();
		for (String jogador : jogadores) {
			recebidas.put(jogador, new ArrayList<>());
		}
		for (int i = 0; i < jogadores.size(); i++) {
			String origem = jogadores.get(i);
			int destinoIndice = "ESQUERDA".equals(sentidoDraft)
					? (i + 1) % jogadores.size()
					: (i - 1 + jogadores.size()) % jogadores.size();
			recebidas.get(jogadores.get(destinoIndice)).addAll(maosDraft.get(origem));
		}
		for (String jogador : jogadores) {
			maosDraft.put(jogador, recebidas.get(jogador));
		}
	}

	private void concluirRodadaDraft() {
		escolhasDraft.clear();
		rodadaDraft++;
		if (rodadaDraft <= totalRodadasDraft) {
			distribuirProximaRodadaDraft();
		} else {
			finalizarDraft();
		}
	}

	private void finalizarDraft() {
		draftAtivo = false;
		lotes.clear();
		disponiveisSucessao.clear();
		for (String jogador : jogadores) {
			List<Capitao> reserva = reservasDraft.getOrDefault(jogador, List.of());
			List<Capitao> lote = new ArrayList<>(reserva);
			lotes.put(jogador, List.copyOf(lote));
			disponiveisSucessao.put(jogador, new ArrayList<>(lote));
		}
	}

	public List<Capitao> loteDe(String jogadorId) {
		return List.copyOf(lotes.getOrDefault(jogadorId, List.of()));
	}

	public Map<String, List<Capitao>> lotes() {
		Map<String, List<Capitao>> copia = new LinkedHashMap<>();
		for (Map.Entry<String, List<Capitao>> entrada : lotes.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	public int capitaesRestantesNoLote(String jogadorId) {
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			return capitaesReserva.size();
		}
		return disponiveisSucessao.getOrDefault(jogadorId, List.of()).size();
	}

	public boolean temCapitaoNoLote(String jogadorId) {
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			return !capitaesReserva.isEmpty();
		}
		return !disponiveisSucessao.getOrDefault(jogadorId, List.of()).isEmpty();
	}

	public List<Capitao> capitaesDisponiveisSucessao(String jogadorId) {
		return List.copyOf(disponiveisSucessao.getOrDefault(jogadorId, List.of()));
	}

	/** Retira do lote do jogador o capitão escolhido para sucessão. */
	public Optional<Capitao> escolherCapitaoSucessor(String jogadorId, String capitaoId) {
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Escolha manual de sucessor exige o modo de capitães em lote");
		}
		List<Capitao> lista = disponiveisSucessao.get(jogadorId);
		if (lista == null || capitaoId == null || capitaoId.isBlank()) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Capitão de sucessão inválido para " + jogadorId);
		}
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).id().equals(capitaoId.trim())) {
				return Optional.of(lista.remove(i));
			}
		}
		throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
				"Capitão " + capitaoId + " não está disponível no lote de " + jogadorId);
	}

	public int capitaesReservaRestantes() {
		return capitaesReserva.size();
	}

	public boolean temCapitaoReserva() {
		return !capitaesReserva.isEmpty();
	}

	public Optional<Capitao> retirarCapitaoReserva() {
		return capitaesReserva.isEmpty() ? Optional.empty() : Optional.of(capitaesReserva.remove(0));
	}

	public void devolverCapitaoReserva(Capitao capitao) {
		if (capitao != null) {
			capitaesReserva.add(capitao);
		}
	}

	public Map<String, Capitao> capitaesPorJogador() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(capitaes));
	}

	public Capitao capitao(String jogadorId) {
		return capitaes.get(jogadorId);
	}

	public void definirCapitao(String jogadorId, Capitao capitao) {
		capitaes.put(jogadorId, Objects.requireNonNull(capitao, "capitão é obrigatório"));
	}

	public void removerDisponivelSucessao(String jogadorId, String capitaoId) {
		List<Capitao> disponiveis = disponiveisSucessao.get(jogadorId);
		if (disponiveis != null) {
			disponiveis.removeIf(capitao -> capitao.id().equals(capitaoId));
		}
	}
}
