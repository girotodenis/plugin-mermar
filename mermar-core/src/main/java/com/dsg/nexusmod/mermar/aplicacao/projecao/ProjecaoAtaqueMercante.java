package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Projeta o estado do ataque mercante compartilhado pela visão pública e
 * privada. Mantém as mesmas chaves do JSON consumido pela interface
 * ({@code jogador}, {@code zona}, {@code ficha}, {@code nacionalidade},
 * {@code sucessosRestantes}, {@code falhasRestantes}, {@code impactosCancelados},
 * {@code fugasCanceladas} e {@code cartas}). Por ser compartilhado, não inclui
 * dados secretos de outros jogadores além do que a visão de origem expõe.
 */
final class ProjecaoAtaqueMercante {

	private ProjecaoAtaqueMercante() {
	}

	/** Serializa o ataque mercante; chaves de impacto usam minúscula. */
	static ObjetoJson ataqueMercanteJson(Partida.AcessoVisao acesso,
			Partida.AcessoVisao.AtaqueMercanteVisao ataqueMercante) {
		List<ValorJson> cartas = new ArrayList<>(ataqueMercante.cartas().size());
		for (Carta carta : ataqueMercante.cartas()) {
			cartas.add(cartaCargaAtaqueJson(acesso, carta));
		}
		ObjetoJson.Builder cancelados = ObjetoJson.builder();
		for (Map.Entry<LocalImpacto, Integer> entrada : ataqueMercante.impactosCancelados().entrySet()) {
			cancelados.put(entrada.getKey().name(), BigDecimal.valueOf(entrada.getValue()));
		}
		return ObjetoJson.builder()
				.put("jogador", ataqueMercante.jogadorId())
				.put("zona", ataqueMercante.zonaId())
				.put("ficha", ataqueMercante.fichaId())
				.put("nacionalidade", ataqueMercante.nacionalidade().name())
				.put("sucessosRestantes", BigDecimal.valueOf(ataqueMercante.sucessosRestantes()))
				.put("falhasRestantes", BigDecimal.valueOf(ataqueMercante.falhasRestantes()))
				.put("impactosCancelados", cancelados.build())
				.put("fugasCanceladas", BigDecimal.valueOf(ataqueMercante.fugasCanceladas()))
				.put("cartas", ListaJson.of(cartas.toArray(ValorJson[]::new)))
				.build();
	}

	private static ObjetoJson cartaCargaAtaqueJson(Partida.AcessoVisao acesso, Carta carta) {
		DetalhesCarta detalhes = carta.detalhes();
		ObjetoJson.Builder impactos = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = detalhes.impacto(local);
			if (valor > 0) {
				impactos.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.valueOf(valor));
			}
		}
		return ObjetoJson.builder()
				.put("id", carta.id())
				.put("mercadoria", acesso.mercadoriaDaCarga(carta.id()))
				.put("saqueOuro", BigDecimal.valueOf(detalhes.saqueOuro()))
				.put("fuga", BigDecimal.valueOf(detalhes.iconeFuga()))
				.put("impactos", impactos.build())
				.put("placeholder", carta.placeholder())
				.put("dadosProvisorios", carta.possuiDadosCargaProvisorios())
				.build();
	}
}
