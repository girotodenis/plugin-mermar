package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Carga preciosa" ({@code CARGA_PRECIOSA}): transporte de joias de
 * Havana (P01) a Bridgetown (P14) ou devolução em porto francês.
 *
 * <p>Pré-condição na reivindicação: possuir ao menos {@code seguro-ouro} ouros
 * (parâmetro do catálogo, padrão 0), debitados por
 * {@link #pagarSeguroReivindicacao}. A conclusão é aceita somente no
 * {@code localConclusao} da missão ou em porto francês. Opção A (local de
 * conclusão) paga {@code recompensa-opcao-a}; opção B (porto francês) paga
 * {@code recompensa-opcao-b} e concede recompensa à nação indicada em
 * {@code recompensa-opcao-b-nacao}. Parâmetros ausentes usam {@code ouroBase}.
 * Estratégia sem estado.</p>
 */
public enum CargaPreciosa implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Exige o pagamento do seguro antes de reivindicar: o ouro do jogador deve
	 * ser ao menos {@code seguro-ouro} (padrão 0). Não altera o estado.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão com o parâmetro {@code seguro-ouro}
	 * @throws RegraJogoException com {@code OURO_INSUFICIENTE} quando o saldo
	 *         não cobre o seguro
	 */
	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		int seguro = missao.parametroInteiro("seguro-ouro", 0);
		if (contexto.ouroDe(jogadorId) < seguro) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Missão " + missaoId + " exige pagar seguro de " + seguro
							+ " ouros antes da reivindicação");
		}
	}

	/**
	 * Debita o seguro de reivindicação ({@code seguro-ouro}, padrão 0) do ouro
	 * do jogador, sem permitir saldo negativo.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param missao missão com o parâmetro {@code seguro-ouro}
	 * @return valor do seguro considerado (0 quando não há cobrança)
	 */
	@Override
	public int pagarSeguroReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		int seguro = missao.parametroInteiro("seguro-ouro", 0);
		if (seguro > 0) {
			contexto.definirOuro(jogadorId, Math.max(0, contexto.ouroDe(jogadorId) - seguro));
		}
		return seguro;
	}

	/**
	 * Valida a conclusão no porto de conclusão da missão ou em qualquer porto
	 * francês.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão com o local de conclusão
	 * @param portoId porto onde a conclusão é tentada
	 * @return {@code true} quando o porto é válido
	 * @throws RegraJogoException com {@code MISSAO_PORTO_INVALIDO} quando o
	 *         porto não é o local de conclusão nem um porto francês
	 */
	@Override
	public boolean validarPortoConclusaoProprio(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, String missaoId, Missao missao, String portoId) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		boolean portoFrances = contexto.portoEhFrances(portoId);
		if (!opcaoA && !portoFrances) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Missão " + missaoId + " deve ser concluída em "
							+ localConclusao.orElse("porto francês") + " ou em porto francês");
		}
		return true;
	}

	/**
	 * Define a recompensa pela opção de conclusão: opção A no porto de
	 * conclusão (sem recompensa de nação) ou opção B em porto francês (com
	 * recompensa da nação indicada em {@code recompensa-opcao-b-nacao}).
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param missao missão com os parâmetros das opções
	 * @param portoId porto de conclusão já validado
	 * @param ouroBase ouro padrão de conclusão
	 * @return recompensa de ouro e nação (nação nula na opção A); valores
	 *         ausentes no catálogo caem para {@code ouroBase}
	 */
	@Override
	public RecompensaConclusao recompensaConclusao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int ouroBase) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		if (opcaoA) {
			return new RecompensaConclusao(missao.parametroInteiro("recompensa-opcao-a", ouroBase), null);
		}
		return new RecompensaConclusao(missao.parametroInteiro("recompensa-opcao-b", ouroBase),
				contexto.nacaoDe(missao.metadado("recompensa-opcao-b-nacao")));
	}
}
