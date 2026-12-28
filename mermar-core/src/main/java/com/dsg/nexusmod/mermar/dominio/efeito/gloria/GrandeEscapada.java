package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaEncontro;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code GRANDE_ESCAPADA} (CARTA-GLORIA-43).
 *
 * <p>Duas janelas reativas: ao ser encontrado por um teste de Rastrear
 * (jogador ou NPC hostil), o dono da carta pode fugir antes do combate; no
 * ataque mercante, o jogador pode descartar todas as cartas compradas e
 * encerrar o ataque sem resolver o saque. A fuga não gera recompensa e mantém
 * os efeitos já disparados. O consumo da carta e a interrupção do fluxo são
 * orquestrados pelo agregado; a estratégia é sem estado.</p>
 */
public enum GrandeEscapada implements EfeitoGloria, EfeitoFugaEncontro, EfeitoFugaAtaqueMercante {
	INSTANCIA;

	private static final String NOME_CARTA_PADRAO = "Grande escapada";

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	/**
	 * Uso direto da carta: somente no ataque mercante com ataque ativo do
	 * jogador, descartando todas as cartas compradas e encerrando o ataque. Uso
	 * fora da janela ou sem ataque ativo é rejeitado.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (contexto.contextoUso() != ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					nomeCarta(gloria)
							+ " só pode ser usada no ataque mercante ou ao ser encontrado por Rastrear");
		}
		return aplicarFuga(contexto, jogadorId, gloria)
				.orElseThrow(() -> contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
						nomeCarta(gloria) + " exige um ataque mercante ativo do jogador"));
	}

	@Override
	public String descricaoOferta(Gloria gloria, String rastreador, boolean rastreadorNpc) {
		String quem = rastreadorNpc ? "o NPC hostil " + rastreador : "o jogador " + rastreador;
		return nomeCarta(gloria) + ": você foi encontrado por Rastrear por " + quem
				+ ". Fugir antes do combate? Confirme para consumir a carta, evitar o combate e permanecer na zona; "
				+ "recuse para manter a carta e o combate ocorrer.";
	}

	@Override
	public String detalheFuga(Gloria gloria, String fugitivo, String rastreador, boolean rastreadorNpc) {
		String quem = rastreadorNpc ? "o NPC hostil " + rastreador : "o jogador " + rastreador;
		return nomeCarta(gloria) + ": " + fugitivo + " fugiu antes do combate contra " + quem
				+ "; o rastreador perdeu o encontro, " + fugitivo + " permanece na zona e a fuga não gera recompensa";
	}

	@Override
	public String descricaoOferta(Gloria gloria, int cartasCompradas) {
		return nomeCarta(gloria) + ": descartar todas as " + cartasCompradas
				+ " carta(s) comprada(s) no ataque mercante e encerrar o ataque? Confirme para consumir a carta, "
				+ "descartar as cartas compradas e encerrar o ataque sem resolver o saque; recuse para continuar o "
				+ "ataque. Os efeitos já disparados são mantidos.";
	}

	@Override
	public String detalheFuga(Gloria gloria, int cartasDescartadas) {
		return nomeCarta(gloria) + ": ataque mercante encerrado; " + cartasDescartadas
				+ " carta(s) descartada(s)";
	}
}
