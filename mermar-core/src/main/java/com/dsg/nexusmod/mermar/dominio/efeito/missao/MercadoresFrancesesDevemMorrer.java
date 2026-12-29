package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Mercadores franceses devem morrer"
 * ({@code MERCADORES_FRANCESES_DEVEM_MORRER}): contagem de bônus por eventos
 * contra franceses, reivindicada em Petit-Goâve (P02).
 *
 * <p>Estratégia sem estado, com estado da contagem no agregado
 * ({@code contadorMissao} por missão). Ataques mercantes ou derrotas de
 * franceses rendem {@code bonus-por-evento} ouros (padrão 5) por evento;
 * {@link #contaEventoAtaqueMercante} marca a nacionalidade francesa para o
 * agregado incrementar o contador, e
 * {@link #bonusPorDerrotaMercadorFrances} paga o bônus, incrementa o contador
 * e sinaliza conclusão ao atingir {@code eventos-necessarios} (padrão 3). O
 * ouro de conclusão do catálogo (15) corresponde a 3 eventos × 5 e não é pago
 * novamente ao concluir. A glória de saque não é alterada. Os detalhes
 * privados expõem {@code eventosConcluidos} e {@code eventosNecessarios}.</p>
 */
public enum MercadoresFrancesesDevemMorrer implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Bônus de ataque mercante: {@code bonus-por-evento} (padrão 5) apenas
	 * contra mercadores de nacionalidade {@code FRANCA}.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão com o parâmetro {@code bonus-por-evento}
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return valor do bônus ou 0 para outras nacionalidades
	 */
	@Override
	public int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacionalidade == Nacao.FRANCA ? missao.parametroInteiro("bonus-por-evento", 5) : 0;
	}

	/**
	 * Indica que o evento de ataque mercante conta para a missão somente quando
	 * a nacionalidade atacada é {@code FRANCA}.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return {@code true} quando {@code nacionalidade == Nacao.FRANCA}
	 */
	@Override
	public boolean contaEventoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacionalidade == Nacao.FRANCA;
	}

	/**
	 * Registra um evento contra francês: paga {@code bonus-por-evento} (padrão
	 * 5) ao ouro do jogador quando positivo, incrementa o contador da missão e
	 * sinaliza se o total atingiu {@code eventos-necessarios} (padrão 3).
	 *
	 * <p>Efeitos colaterais: altera ouro do jogador (se bônus positivo), o
	 * contador da missão e registra mensagem privada com o motivo, o bônus e o
	 * total de eventos.</p>
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param motivo descrição do evento para a mensagem privada
	 * @return resultado com bônus, eventos acumulados e indicador de conclusão
	 */
	@Override
	public Optional<ResultadoBonusEvento> bonusPorDerrotaMercadorFrances(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String motivo) {
		int bonus = missao.parametroInteiro("bonus-por-evento", 5);
		int eventos = contexto.incrementarContadorMissao(jogadorId, missao.id());
		if (bonus > 0) {
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + bonus);
		}
		contexto.registrarMensagemPrivada(jogadorId,
				"Missão " + missao.id() + ": bônus de " + bonus + " ouros por " + motivo + " ("
						+ eventos + " evento(s)); glória de saque não é afetada");
		int necessarios = missao.parametroInteiro("eventos-necessarios", 3);
		return Optional.of(new ResultadoBonusEvento(bonus, eventos, eventos >= necessarios));
	}

	/**
	 * Indica que a missão expõe detalhes privados de progresso.
	 *
	 * @return sempre {@code true}
	 */
	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	/**
	 * Adiciona os campos privados {@code eventosConcluidos} e
	 * {@code eventosNecessarios} ao JSON da missão.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao missão ativa
	 * @param builder construtor JSON de saída
	 */
	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		builder.put("eventosConcluidos", BigDecimal.valueOf(contexto.contadorMissao(jogadorId, missao.id())))
				.put("eventosNecessarios",
						BigDecimal.valueOf(missao.parametroInteiro("eventos-necessarios", 3)));
	}
}
