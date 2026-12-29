package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Intimidar estaleiro" ({@code INTIMIDAR_ESTALEIRO}): ação de porto em
 * Trinidad (P16) com teste de Influência.
 *
 * <p>Estratégia sem estado. A conclusão é resolvida fora do porto
 * ({@link #concluirForaDoPorto()} retorna {@code true}): o agregado testa a
 * perícia ({@code teste-conclusao}, padrão Influência), aplica {@code +1} de
 * recompensa {@code ESPANHA} sempre — também na falha — em
 * {@link #aposTesteConclusaoForaDoPorto}, move o navio para o mar e, em
 * sucesso, ativa o benefício permanente
 * {@code EfeitoCarta.INTIMIDAR_ESTALEIRO}, que reduz a compra de modificação
 * para 1 ouro em {@link #beneficioCompraModificacao}. A falha descarta a
 * missão.</p>
 */
public enum IntimidarEstaleiro implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Expõe o benefício de compra de modificação por 1 ouro quando o jogador
	 * tem o benefício permanente {@code INTIMIDAR_ESTALEIRO}.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que compra modificação
	 * @return benefício com custo 1 e rótulo do código de efeito, ou vazio
	 */
	@Override
	public Optional<BeneficioCompraModificacao> beneficioCompraModificacao(ContextoEfeitoMissao contexto,
			String jogadorId) {
		if (contexto.possuiBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO)) {
			return Optional.of(new BeneficioCompraModificacao(1, EfeitoCarta.INTIMIDAR_ESTALEIRO));
		}
		return Optional.empty();
	}

	/**
	 * Indica que a conclusão é resolvida pelo fluxo fora do porto (teste,
	 * recompensa e saída do navio para o mar).
	 *
	 * @return sempre {@code true}
	 */
	@Override
	public boolean concluirForaDoPorto() {
		return true;
	}

	/**
	 * Aplica {@code +1} de recompensa {@code ESPANHA} com motivo
	 * {@code MISSAO:<id>} após o teste de conclusão, independentemente do
	 * resultado, e devolve a nação para o resultado do comando.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param missao missão do jogador
	 * @return {@code Nacao.ESPANHA}
	 */
	@Override
	public Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		contexto.adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
		return Nacao.ESPANHA;
	}

	/**
	 * Chamado pelo agregado somente quando o teste de conclusão tem sucesso:
	 * ativa o benefício permanente {@code INTIMIDAR_ESTALEIRO}.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que concluiu
	 * @param missao missão concluída
	 * @return código do benefício ativado ({@code EfeitoCarta.INTIMIDAR_ESTALEIRO})
	 */
	@Override
	public String aoConcluirConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		contexto.ativarBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO);
		return EfeitoCarta.INTIMIDAR_ESTALEIRO;
	}
}
