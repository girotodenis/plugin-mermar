package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code RERROLAR_CANHAO} com capacidades de combate e ataque
 * mercante.
 *
 * <p>Gatilhos e capacidades passivas:</p>
 * <ul>
 *   <li>ataque mercante: cancela um ícone de impacto
 *       ({@link TipoCancelamento#IMPACTO});</li>
 *   <li>combate: permite rerrolar apenas em {@code COMBATE_NAVAL}, exige que a
 *       ação do turno seja {@code ATIRAR} e repete o teste inteiro — o próprio
 *       teste de Navegação ou, obrigando o oponente, o teste dele (sujeito à
 *       imunidade do alvo, declarada em
 *       {@code ImunidadeEfeitoEspecialista}).</li>
 * </ul>
 * A resolução direta executa um novo teste de Navegação ({@code CARTA_GLORIA}).
 * Estratégia sem estado.</p>
 */
public enum RerrolarCanhao implements EfeitoGloria, EfeitoAtaqueMercante, EfeitoCombate {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de impacto do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	/**
	 * Restringe a rerrolagem ao contexto de combate naval.
	 */
	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL;
	}

	/**
	 * Exige que a ação de combate corrente seja {@code ATIRAR}.
	 */
	@Override
	public boolean exigeAcaoAtirar() {
		return true;
	}

	/**
	 * Repete todo o teste de ataque, não apenas dados individuais.
	 */
	@Override
	public boolean repeteTodoOTeste() {
		return true;
	}

	/**
	 * Ao atirar, o portador pode obrigar o oponente a repetir o teste de
	 * Navegação dele, salvo se o alvo for imune ao efeito.
	 */
	@Override
	public boolean permiteForcarOponente() {
		return true;
	}

	/**
	 * Executa o novo teste de Navegação do canhão.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e
	 *         {@code rerrolado=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar canhão: novo teste de Navegação com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}
}
