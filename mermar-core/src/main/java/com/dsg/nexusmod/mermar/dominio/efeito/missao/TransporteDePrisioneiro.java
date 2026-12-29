package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.PrisioneiroLibertado;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Transporte de prisioneiro" ({@code TRANSPORTE_DE_PRISIONEIRO}):
 * transporte de Port Royal (P09) a Nassau (P01).
 *
 * <p>Estratégia sem estado. A reivindicação em P09 testa Influência; a
 * conclusão genérica de {@code TRANSPORTE_ENTRE_PORTOS} em P01 paga 10 ouros
 * do catálogo. Ao sair do porto de origem com a missão ativa, oferece em
 * decisão tipada a alternativa de libertar o prisioneiro e contratá-lo como
 * especialista da missão ({@link PrisioneiroLibertado}): sem custo, concede
 * o especialista (anula 1 impacto na tripulação uma vez por batalha/ataque,
 * permanente enquanto contratado), +1 recompensa INGLATERRA e encerra a missão
 * como concluída (D-66). Recusar mantém a viagem para concluir em Nassau.</p>
 */
public enum TransporteDePrisioneiro implements EfeitoMissao {
	INSTANCIA;

	/** Opção que liberta o prisioneiro e o contrata como especialista. */
	public static final String OPCAO_LIBERTAR = "LIBERTAR_PRISIONEIRO";

	/** Opção que mantém o prisioneiro a bordo para concluir em Nassau. */
	public static final String OPCAO_RECUSAR = "NAO_LIBERTAR";

	private static final String NOME_PADRAO = "Transporte de prisioneiro";

	@Override
	public Optional<OfertaSaidaPorto> aoSairDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId) {
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			return Optional.empty();
		}
		if (portoId == null || !portoId.equals(missao.portoReivindicacao())) {
			return Optional.empty();
		}
		String nomeCarta = nomeMissao(missao);
		String descricao = nomeCarta + ": Libertar o prisioneiro e contratá-lo como especialista? "
				+ "Aceitar não tem custo: você recebe o especialista " + PrisioneiroLibertado.NOME
				+ " (anula 1 impacto na tripulação uma vez por batalha/ataque, permanente enquanto "
				+ "contratado), +1 recompensa INGLATERRA e a missão é concluída. "
				+ "Recusar mantém a viagem para concluir em Nassau por "
				+ missao.detalhes().recompensaOuro() + " ouros.";
		return Optional.of(new OfertaSaidaPorto(descricao,
				List.of(OPCAO_LIBERTAR, OPCAO_RECUSAR), OPCAO_LIBERTAR,
				PrisioneiroLibertado.cartaMissao(), PrisioneiroLibertado.NOME, Nacao.INGLATERRA));
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		String nomeCarta = nomeMissao(missao);
		String texto = nomeCarta
				+ " ativa: leve o prisioneiro a Nassau para concluir por "
				+ missao.detalhes().recompensaOuro()
				+ " ouros ou, ao sair de Port Royal com a missão ativa, liberte-o e contrate-o como "
				+ "especialista " + PrisioneiroLibertado.NOME
				+ " (sem custo; +1 recompensa INGLATERRA; anula 1 impacto na tripulação uma vez por "
				+ "batalha/ataque, permanente enquanto contratado; conclui a missão).";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("opcoesConclusao", "Opção A — Nassau (P01): "
						+ missao.detalhes().recompensaOuro() + " ouros; Opção B — sair de Port Royal: "
						+ "libertar o prisioneiro como especialista (+1 recompensa INGLATERRA, missão "
						+ "concluída sem ouro).");
	}

	@Override
	public void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		ObjetoJson.Builder detalhes = ObjetoJson.builder();
		detalhesPrivadosMissao(contexto, jogadorId, missao, detalhes);
		ObjetoJson objeto = detalhes.build();
		for (String chave : objeto.keys()) {
			builder.put(chave, objeto.get(chave));
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: prisioneiro entregue em Nassau ou libertado como especialista");
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
