package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão de corso ({@code CARTA_HOLANDESA_DE_CORSO},
 * {@code CARTA_FRANCESA_DE_CORSO}, {@code CARTA_ESPANHOLA_DE_CORSO} e
 * {@code CARTA_INGLESA_DE_CORSO}), parametrizada pela nação corsária.
 *
 * <p>Cada constante representa a nação cujos navios a carta protege; o
 * registro de efeitos aponta cada código para a constante correspondente.
 * Enquanto a missão está ativa:</p>
 * <ul>
 * <li>NPCs navais da nação corsária ignoram o jogador (não o rastreiam nem
 * geram encontro/combate), registrando o evento correspondente;</li>
 * <li>NPCs navais das outras nações tratam o jogador como pirata (alvo
 * elegível mesmo sem recompensa);</li>
 * <li>ataques mercantes bem-sucedidos contra outras nações recebem o bônus de
 * {@code bonus-ouro} (padrão 0) em ouro fixo, uma vez por ataque e fora do
 * saque.</li>
 * </ul>
 *
 * <p>A conclusão usa o fluxo genérico {@code DERROTAR_EMBARCACAO} e receber
 * recompensa da própria nação corsária faz a missão falhar no agregado. Sem
 * estado por constante: todo o efeito deriva da missão ativa.</p>
 */
public enum CartaCorsaria implements EfeitoMissao {
	HOLANDA(Nacao.HOLANDA),
	FRANCA(Nacao.FRANCA),
	ESPANHA(Nacao.ESPANHA),
	INGLATERRA(Nacao.INGLATERRA);

	private final Nacao nacao;

	/**
	 * Cria a variante ligada à nação corsária indicada.
	 *
	 * @param nacao nação corsária da carta
	 */
	CartaCorsaria(Nacao nacao) {
		this.nacao = nacao;
	}

	/**
	 * Nação corsária da carta, usada pelo agregado para conceder bônus em
	 * ataques mercantes e para falhar a missão ao ganhar recompensa dessa nação.
	 *
	 * @return nação corsária configurada
	 */
	@Override
	public Nacao nacaoCorsaria() {
		return nacao;
	}

	/**
	 * Concede {@code bonus-ouro} (padrão 0) quando o alvo do ataque mercante
	 * pertence a outra nação que não a corsária; nacionalidade nula também é
	 * tratada como diferente.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão com o parâmetro {@code bonus-ouro}
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return bônus de ouro ou 0 quando a nacionalidade é a própria nação
	 *         corsária
	 */
	@Override
	public int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacao != null && nacionalidade != nacao ? missao.parametroInteiro("bonus-ouro", 0) : 0;
	}

	/**
	 * NPCs navais da nação corsária ignoram o jogador enquanto a missão está
	 * ativa.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param nacaoNpc nação do NPC naval
	 * @return {@code true} quando a nação do NPC é a corsária
	 */
	@Override
	public boolean npcNavalIgnoraJogador(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacaoNpc) {
		return nacao != null && nacao == nacaoNpc;
	}

	/**
	 * Texto do evento/mensagem quando um navio da nação corsária ignora o
	 * jogador, citando o nome da carta.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param nacaoNpc nação do NPC naval
	 * @return texto legível do evento
	 */
	@Override
	public String textoNpcNavalIgnoraJogador(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacaoNpc) {
		String nacaoNome = nacaoNpc == null ? "" : nacaoNpc.name();
		return "Navio " + nacaoNome + " ignora você (" + nomeMissao(missao) + ")";
	}

	/**
	 * NPCs navais de outras nações tratam o jogador como pirata (alvo elegível
	 * mesmo sem recompensa) enquanto a missão está ativa.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param nacaoNpc nação do NPC naval
	 * @return {@code true} para nações conhecidas diferentes da corsária
	 */
	@Override
	public boolean npcNavalTrataJogadorComoPirata(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, Nacao nacaoNpc) {
		return nacao != null && nacaoNpc != null && nacaoNpc != Nacao.DESCONHECIDA && nacaoNpc != nacao;
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int bonus = missao.parametroInteiro("bonus-ouro", 0);
		String nacaoNome = nacao == null ? "" : nacao.name();
		String nomeCarta = nomeMissao(missao);
		String texto = nomeCarta + " ativo: navios da nação " + nacaoNome
				+ " ignoram você; outras nações tratam você como pirata"
				+ (bonus > 0 ? "; ataque mercante contra outra nação recebe +" + bonus + " ouros" : "")
				+ "; receber recompensa " + nacaoNome + " encerra a missão";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("nacaoCorsaria", nacaoNome)
				.put("bonusAtaqueMercante", BigDecimal.valueOf(bonus));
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
		builder.put("efeitoEncerradoTexto", nomeMissao(missao) + " encerrado: efeito de corso desativado");
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Carta de corso";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Carta de corso" : nome.trim();
	}
}
