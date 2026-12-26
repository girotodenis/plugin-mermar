package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Rodada da partida: ordem dos jogadores e etapas obrigatórias executadas
 * antes dos turnos. A ordem das etapas é verificada no registro para que
 * preparativos e evento sempre antecedam os turnos.
 */
public final class Rodada {

	public enum Etapa {
		VERIFICAR_TRILHA_MERCADORES,
		COMPRAR_EVENTO,
		ATIVAR_NPCS,
		RESOLVER_EVENTO,
		TURNOS
	}

	public record RegistroEtapa(Etapa etapa, String detalhe) {

		public RegistroEtapa {
			Objects.requireNonNull(etapa, "etapa da rodada é obrigatória");
			detalhe = detalhe == null ? "" : detalhe;
		}

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("etapa", etapa.name())
					.put("detalhe", detalhe)
					.build();
		}
	}

	private final int numero;
	private final List<String> ordem;
	private final List<RegistroEtapa> etapas = new ArrayList<>();
	private int indiceJogadorAtual;
	private Carta evento;
	private boolean turnosIniciados;

	public Rodada(int numero, List<String> ordem) {
		if (numero < 1) {
			throw new IllegalArgumentException("Número da rodada deve ser positivo: " + numero);
		}
		if (ordem == null || ordem.isEmpty()) {
			throw new IllegalArgumentException("Ordem de jogadores da rodada é obrigatória");
		}
		this.numero = numero;
		this.ordem = List.copyOf(ordem);
	}

	public int numero() {
		return numero;
	}

	public List<String> ordem() {
		return ordem;
	}

	public String jogadorAtual() {
		return ordem.get(indiceJogadorAtual);
	}

	public int indiceJogadorAtual() {
		return indiceJogadorAtual;
	}

	public synchronized void registrarEtapa(Etapa etapa, String detalhe) {
		Objects.requireNonNull(etapa, "etapa da rodada é obrigatória");
		Etapa esperada = etapas.size() < Etapa.values().length ? Etapa.values()[etapas.size()] : null;
		if (esperada != etapa) {
			throw new IllegalStateException(
					"Etapa fora de ordem na rodada " + numero + ": esperada " + esperada + ", recebida " + etapa);
		}
		etapas.add(new RegistroEtapa(etapa, detalhe));
	}

	public synchronized void definirEvento(Carta evento) {
		this.evento = evento;
	}

	public synchronized Carta evento() {
		return evento;
	}

	public synchronized List<RegistroEtapa> etapas() {
		return List.copyOf(etapas);
	}

	public synchronized void iniciarTurnos() {
		if (evento == null) {
			throw new IllegalStateException("Rodada sem evento não pode iniciar turnos");
		}
		turnosIniciados = true;
		indiceJogadorAtual = 0;
	}

	public synchronized boolean turnosIniciados() {
		return turnosIniciados;
	}

	/** Avança para o próximo jogador da rodada; falso quando a rodada termina. */
	public synchronized boolean avancarJogador() {
		if (indiceJogadorAtual + 1 >= ordem.size()) {
			return false;
		}
		indiceJogadorAtual++;
		return true;
	}

	public synchronized ObjetoJson eventoJson() {
		if (evento == null) {
			return null;
		}
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", evento.id())
				.put("tipo", evento.tipo().name())
				.put("texto", evento.texto())
				.put("efeitoResolvido", evento.efeitoResolvido())
				.put("placeholder", evento.placeholder())
				.put("efeitoCodigo", evento.detalhes().efeito().codigo())
				.put("efeitoConfirmado", evento.detalhes().possuiEfeitoConfirmado())
				.put("manterEvento", evento.detalhes().evento().manter());
		if (evento.detalhes().evento().momento() != null) {
			builder.put("momento", evento.detalhes().evento().momento().name());
		}
		if (evento.detalhes().temDados()) {
			builder.put("detalhes", evento.detalhes().paraJson());
		}
		return builder.build();
	}

	public synchronized ListaJson etapasJson() {
		List<ValorJson> valores = new ArrayList<>(etapas.size());
		for (RegistroEtapa registro : etapas) {
			valores.add(registro.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	public synchronized ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("numero", BigDecimal.valueOf(numero))
				.putStrings("ordem", ordem)
				.put("jogadorAtual", turnosIniciados ? jogadorAtual() : "")
				.put("turnosIniciados", turnosIniciados)
				.put("etapas", etapasJson());
		if (evento != null) {
			builder.put("evento", eventoJson());
		}
		return builder.build();
	}
}
