package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Contratador de navio" ({@code CONTRATADOR_DE_NAVIO}): bonificação
 * da venda de madeira em Old Providence (P03).
 *
 * <p>Estratégia sem estado. O hook {@link #ajusteVenda} adiciona
 * {@code bonus-por-carta} (padrão 0) ao preço base — {@code substituiPreco =
 * false} — somente quando a venda ocorre no porto local da missão e a
 * mercadoria é {@code MADEIRA}, sem diferenciar maiúsculas. A conclusão da
 * missão acontece na primeira venda elegível no agregado. Tratamento especial
 * de madeira recomprada e troca de demanda permanecem pendentes.</p>
 */
public enum ContratadorDeNavio implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Ajusta a venda de {@code MADEIRA} no porto local da missão, somando
	 * {@code bonus-por-carta} (padrão 0) ao preço base.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que vende
	 * @param missao missão com o porto local e o parâmetro {@code bonus-por-carta}
	 * @param portoId porto onde a venda ocorre
	 * @param mercadoria mercadoria vendida
	 * @param cargaId id da carga vendida
	 * @return ajuste aditivo quando o porto e a mercadoria casam; vazio caso
	 *         contrário
	 */
	@Override
	public Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (!portoId.equals(missao.detalhes().local())) {
			return Optional.empty();
		}
		if (!"MADEIRA".equalsIgnoreCase(mercadoria)) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(false, missao.parametroInteiro("bonus-por-carta", 0)));
	}
}
