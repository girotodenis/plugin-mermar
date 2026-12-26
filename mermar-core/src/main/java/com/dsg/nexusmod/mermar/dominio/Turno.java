package com.dsg.nexusmod.mermar.dominio;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Turno de um jogador: até três ações principais e no máximo uma ação de porto. */
public final class Turno {

	public static final int ACOES_PRINCIPAIS = 3;

	private final String jogadorId;
	private int acoesRestantes = ACOES_PRINCIPAIS;
	private boolean acaoPortoUtilizada;
	private boolean acaoExecutada;
	private boolean falhaAportar;
	private boolean encerrado;
	private final Set<String> alvosRastreados = new LinkedHashSet<>();

	public Turno(String jogadorId) {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador do turno é obrigatório");
		}
		this.jogadorId = jogadorId;
	}

	public String jogadorId() {
		return jogadorId;
	}

	public int acoesRestantes() {
		return acoesRestantes;
	}

	public boolean encerrado() {
		return encerrado;
	}

	public boolean acaoPortoUtilizada() {
		return acaoPortoUtilizada;
	}

	public boolean possuiAcoes() {
		return !encerrado && acoesRestantes > 0;
	}

	public boolean acaoExecutada() {
		return acaoExecutada;
	}

	public void marcarAcaoExecutada() {
		acaoExecutada = true;
	}

	public void consumirAcao() {
		if (!possuiAcoes()) {
			throw new IllegalStateException("Sem ações restantes no turno de " + jogadorId);
		}
		acoesRestantes--;
		acaoExecutada = true;
	}

	public void adicionarAcoes(int quantidade) {
		if (quantidade <= 0) {
			return;
		}
		if (encerrado) {
			throw new IllegalStateException("Turno encerrado não recebe novas ações");
		}
		acoesRestantes += quantidade;
	}

	public void reduzirAcoes(int quantidade) {
		if (quantidade <= 0) {
			return;
		}
		if (encerrado) {
			throw new IllegalStateException("Turno encerrado não aceita redução de ações");
		}
		acoesRestantes = Math.max(0, acoesRestantes - quantidade);
	}

	public void registrarAcaoPorto() {
		if (acaoPortoUtilizada) {
			throw new RegraJogoException(RegraJogoException.ACAO_PORTO_LIMITE,
					"Ação de porto já utilizada neste turno");
		}
		acaoPortoUtilizada = true;
		acaoExecutada = true;
	}

	public boolean alvoRastreado(String alvo) {
		return alvo != null && alvosRastreados.contains(alvo);
	}

	public void registrarAlvoRastreado(String alvo) {
		if (alvo != null && !alvo.isBlank()) {
			alvosRastreados.add(alvo.trim());
		}
	}

	public boolean falhaAportar() {
		return falhaAportar;
	}

	public void registrarFalhaAportar() {
		falhaAportar = true;
		acaoExecutada = true;
	}

	public void encerrar() {
		encerrado = true;
		acoesRestantes = 0;
	}

	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("jogador", jogadorId)
				.put("acoesRestantes", java.math.BigDecimal.valueOf(acoesRestantes))
				.put("acaoPortoUtilizada", acaoPortoUtilizada)
				.put("acaoExecutada", acaoExecutada)
				.put("falhaAportar", falhaAportar)
				.put("encerrado", encerrado)
				.putStrings("alvosRastreados", alvosRastreados)
				.build();
	}

	@Override
	public String toString() {
		return "Turno[jogador=" + jogadorId + ", acoesRestantes=" + acoesRestantes
				+ ", acaoPortoUtilizada=" + acaoPortoUtilizada + ", encerrado=" + encerrado + "]";
	}

	@Override
	public boolean equals(Object outro) {
		if (this == outro) {
			return true;
		}
		if (!(outro instanceof Turno turno)) {
			return false;
		}
		return Objects.equals(jogadorId, turno.jogadorId);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(jogadorId);
	}
}
