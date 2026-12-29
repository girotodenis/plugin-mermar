package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Contrabando de armas" ({@code CONTRABANDO_DE_ARMAS}): transporte de
 * armas de Bridgetown (P14) a Trinidad (P16) em ação de porto.
 *
 * <p>Estratégia sem estado. Enquanto ativa, a carga especial "Armas da missão"
 * ocupa toda a capacidade atual do porão ({@link #capacidadeCargaMissao} devolve
 * zero, bloqueando novas cargas); a reivindicação em P14 testa Influência e
 * exige o porão vazio. A conclusão em P16 testa novamente Influência
 * ({@link #concluirForaDoPorto}): no sucesso paga
 * {@code recompensa-por-espaco-carga × capacidadeDeCarga} (5 ouros por espaço
 * de carga atual, com modificações) e entrega as armas, permanecendo no porto.
 * Na falha a missão é descartada, as armas saem do porão, o jogador recebe
 * {@code +1} recompensa espanhola e o navio volta ao mar na zona de Trinidad
 * (D-64).</p>
 */
public enum ContrabandoDeArmas implements EfeitoMissao {
	INSTANCIA;

	/** Nome exibível da carga especial que ocupa o porão enquanto a missão está ativa. */
	public static final String CARGA_ESPECIAL_NOME = "Armas da missão";

	private static final String NOME_PADRAO = "Contrabando de armas";
	private static final int OURO_POR_ESPACO_PADRAO = 5;

	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		if (!contexto.cargaDe(jogadorId).isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INVALIDA,
					nomeMissao(missao)
							+ ": o porão precisa estar vazio para receber as armas da missão");
		}
	}

	@Override
	public void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		int capacidade = capacidade(contexto, jogadorId);
		contexto.registrarMensagemPrivada(jogadorId, textoCargaEspecial(missao, capacidade));
	}

	@Override
	public void aoEncerrarMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean concluida) {
		String detalhe = concluida
				? nomeMissao(missao) + ": armas entregues em Trinidad; o porão foi liberado"
				: nomeMissao(missao) + ": as armas saíram do porão; a capacidade foi liberada";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
	}

	/**
	 * Enquanto a missão está ativa, as armas ocupam toda a capacidade atual do
	 * porão: nenhuma outra carga pode ser embarcada.
	 *
	 * @param contexto       contexto de efeitos da partida
	 * @param jogadorId      jogador dono da missão
	 * @param missao         missão ativa
	 * @param capacidadeBase capacidade de carga base do navio
	 * @return zero (todo o porão ocupado pelas armas)
	 */
	@Override
	public int capacidadeCargaMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			int capacidadeBase) {
		return 0;
	}

	@Override
	public boolean concluirForaDoPorto() {
		return true;
	}

	/**
	 * Na falha do teste de entrega em Trinidad, concede {@code +1} recompensa
	 * {@code ESPANHA} com motivo {@code MISSAO:<id>}; no sucesso não concede
	 * recompensa de nação.
	 */
	@Override
	public Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, boolean sucesso) {
		if (sucesso) {
			return null;
		}
		contexto.adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
		return Nacao.ESPANHA;
	}

	/** Na falha o navio volta ao mar na zona de Trinidad; no sucesso permanece no porto. */
	@Override
	public boolean moveParaMarNaConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, boolean sucesso) {
		return !sucesso;
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int capacidade = capacidade(contexto, jogadorId);
		int porEspaco = ouroPorEspaco(missao);
		int total = capacidade * porEspaco;
		String nome = nomeMissao(missao);
		String cargaTexto = CARGA_ESPECIAL_NOME + ": ocupa toda a capacidade ("
				+ capacidade + (capacidade == 1 ? " espaço" : " espaços") + ")";
		String texto = nome + " ativo: " + cargaTexto
				+ " e não permite carregar outros produtos. Conclusão em Trinidad: teste de Influência; "
				+ "sucesso paga " + porEspaco + " ouros por espaço de carga (" + capacidade + " × "
				+ porEspaco + " = " + total + " ouros) e entrega as armas; falha descarta a missão e as "
				+ "armas, concede +1 recompensa espanhola e devolve o navio ao mar na zona de Trinidad.";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("cargaEspecialNome", CARGA_ESPECIAL_NOME)
				.put("cargaEspecialTexto", cargaTexto)
				.put("cargaEspecialOcupaTodaCapacidade", true)
				.put("capacidadeCargaOcupada", BigDecimal.valueOf(capacidade))
				.put("capacidadeCargaTotal", BigDecimal.valueOf(capacidade))
				.put("espacosCargaMissao", BigDecimal.valueOf(capacidade))
				.put("ouroPorEspacoCarga", BigDecimal.valueOf(porEspaco))
				.put("ouroConclusaoMissao", BigDecimal.valueOf(total))
				.put("calculoRecompensa",
						capacidade + " espaço(s) × " + porEspaco + " Ouro = " + total + " Ouro");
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
				nomeMissao(missao) + " encerrado: as armas saíram do porão; a capacidade foi liberada");
	}

	@Override
	public void camposConclusaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, ObjetoJson.Builder builder) {
		int capacidade = capacidade(contexto, jogadorId);
		int porEspaco = ouroPorEspaco(missao);
		if (sucesso) {
			int total = capacidade * porEspaco;
			builder.put("espacosCarga", BigDecimal.valueOf(capacidade))
					.put("ouroPorEspacoCarga", BigDecimal.valueOf(porEspaco))
					.put("calculoRecompensa",
							capacidade + " espaço(s) × " + porEspaco + " Ouro = " + total + " Ouro")
					.put("destinoArmas",
							"Armas da missão entregues em Trinidad; o porão foi liberado.");
		} else {
			builder.put("destinoArmas",
					"Armas da missão descartadas; o porão foi liberado. O navio voltou ao mar na zona de Trinidad.");
		}
	}

	private static int capacidade(ContextoEfeitoMissao contexto, String jogadorId) {
		return contexto == null ? 0 : Math.max(0, contexto.capacidadeDeCarga(jogadorId));
	}

	private static int ouroPorEspaco(Missao missao) {
		return missao == null ? OURO_POR_ESPACO_PADRAO
				: missao.parametroInteiro("recompensa-por-espaco-carga", OURO_POR_ESPACO_PADRAO);
	}

	private static String textoCargaEspecial(Missao missao, int capacidade) {
		return nomeMissao(missao) + ": " + CARGA_ESPECIAL_NOME + " ocupa toda a capacidade ("
				+ capacidade + (capacidade == 1 ? " espaço" : " espaços")
				+ "); não é possível carregar outros produtos enquanto a missão estiver ativa";
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
