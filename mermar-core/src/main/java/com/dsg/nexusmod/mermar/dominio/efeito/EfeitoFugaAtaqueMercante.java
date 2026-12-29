package com.dsg.nexusmod.mermar.dominio.efeito;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.OptionalInt;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que permitem descartar
 * todas as cartas compradas e encerrar o ataque mercante em curso.
 *
 * <p>O fluxo do ataque mercante consulta o registro de GLORIA por esta
 * interface para oferecer a decisão tipada ao jogador dono da carta. A
 * capacidade concentra o encerramento via {@code encerrarAtaqueMercante} e os
 * textos legíveis; o consumo da carta e o registro de resolução/uso ficam no
 * orquestrador.</p>
 */
public interface EfeitoFugaAtaqueMercante {

	/**
	 * Descrição legível da oferta no ataque mercante.
	 *
	 * @param gloria          carta de glória avaliada
	 * @param cartasCompradas quantidade de cartas de carga compradas no ataque
	 * @return descrição para a decisão pendente
	 */
	String descricaoOferta(Gloria gloria, int cartasCompradas);

	/**
	 * Detalhe legível do encerramento e do descarte.
	 *
	 * @param gloria          carta de glória consumida
	 * @param cartasDescartadas quantidade de cartas descartadas ao encerrar
	 * @return detalhe para evento público, resolução e mensagem privada
	 */
	String detalheFuga(Gloria gloria, int cartasDescartadas);

	/**
	 * Encerra o ataque mercante ativo do jogador, descartando todas as cartas
	 * compradas.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador dono da carta e do ataque
	 * @param gloria    carta de glória avaliada
	 * @return resultado com detalhe e extra de auditoria, ou vazio quando o
	 *         jogador não possui ataque mercante ativo
	 */
	default Optional<ResultadoEfeitoGloria> aplicarFuga(ContextoEfeitoGloria contexto, String jogadorId,
			Gloria gloria) {
		OptionalInt descartadas = contexto.encerrarAtaqueMercante(jogadorId);
		if (descartadas.isEmpty()) {
			return Optional.empty();
		}
		int total = descartadas.getAsInt();
		String detalhe = detalheFuga(gloria, total);
		ObjetoJson extra = ObjetoJson.builder()
				.put("ataqueEncerrado", true)
				.put("cartasDescartadas", BigDecimal.valueOf(total))
				.build();
		return Optional.of(new ResultadoEfeitoGloria(false, detalhe, extra));
	}
}
