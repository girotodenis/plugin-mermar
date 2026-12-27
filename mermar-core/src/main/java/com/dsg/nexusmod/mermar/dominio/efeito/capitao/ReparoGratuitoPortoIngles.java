package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

/**
 * Habilidade do capitão Frances Wright ({@code REPARO_GRATUITO_PORTO_INGLES}):
 * repara gratuitamente {@code pontos} (padrão 1) pontos de dano em uma ação
 * de porto cuja nação coincida com o parâmetro {@code nacao}.
 *
 * <p>O parâmetro {@code nacao} é obrigatório para elegibilidade: ausente ou
 * inválido resulta em zero gratuitos. Os pontos gratuitos respeitam o total
 * pedido a reparar e o que já foi utilizado na ação de porto. Estratégia sem
 * estado.</p>
 */
public enum ReparoGratuitoPortoIngles implements ReparoGratuitoHabilidade {
	INSTANCIA;

	/**
	 * Calcula os pontos gratuitos aplicáveis: exige porto existente na nação do
	 * parâmetro, {@code pontos} gratuito disponível (padrão 1, mínimo 0) e
	 * desconta os já utilizados na ação. Retorna no máximo o total de pontos a
	 * reparar.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com parâmetros {@code nacao} e {@code pontos}
	 * @param portoId porto da ação de reparo
	 * @param pontos quantidade total de pontos a reparar
	 * @param gratuitosJaUtilizados gratuitos já consumidos na ação
	 * @return pontos gratuitos aplicáveis ou 0 quando o porto/nação/limite não
	 *         se qualificam
	 */
	@Override
	public int pontosGratuitos(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId,
			int pontos, int gratuitosJaUtilizados) {
		Porto porto = contexto.porto(portoId).orElse(null);
		Nacao nacaoAlvo = ParametrosHabilidadeCapitao.nacao(habilidade.parametro("nacao"));
		int gratuitos = Math.max(0, habilidade.parametroInteiro("pontos", 1));
		int gratuitosRestantes = Math.max(0, gratuitos - gratuitosJaUtilizados);
		if (porto != null && nacaoAlvo != null && porto.nacao() == nacaoAlvo && gratuitosRestantes > 0) {
			return Math.min(pontos, gratuitosRestantes);
		}
		return 0;
	}
}
