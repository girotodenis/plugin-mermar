package com.dsg.nexusmod.mermar.dominio.testes;

import java.util.Objects;
import java.util.function.Supplier;

import com.dsg.nexusmod.mermar.dominio.RegraJogoException;

/**
 * Estado e política explícitos do modo teste. Concentra a permissão das
 * operações de teste (escolha manual de evento, adicionar carta/recurso ao
 * inventário) sem mover estado para fora do agregado (D-008).
 */
public final class ModoTeste {

	private boolean ativo;

	/**
	 * Indica se o modo teste está ativo. Acesso sincronizado para visibilidade
	 * entre threads que compartilham o mesmo agregado.
	 *
	 * @return {@code true} quando as ações de teste estão permitidas
	 */
	public synchronized boolean ativo() {
		return ativo;
	}

	/**
	 * Liga ou desliga o modo teste.
	 *
	 * @param ativo novo estado do flag
	 */
	public synchronized void definir(boolean ativo) {
		this.ativo = ativo;
	}

	/**
	 * Verifica a permissão de uma operação de teste; quando inativo, lança a
	 * rejeição produzida pelo contexto da partida (mesmo código/mensagem).
	 *
	 * @param erroQuandoInativo fábrica lazy da rejeição contextual, avaliada só
	 *                           quando o modo está inativo
	 * @throws NullPointerException se a fábrica for nula
	 * @throws RegraJogoException com o erro produzido pela fábrica quando inativo
	 */
	public void exigirAtivo(Supplier<RegraJogoException> erroQuandoInativo) {
		if (!ativo()) {
			throw Objects.requireNonNull(erroQuandoInativo, "erro de permissão é obrigatório").get();
		}
	}
}
