package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "O pai da desculpa" ({@code O_PAI_DA_DESCULPA}): sequência de testes
 * em Curaçao (P12).
 *
 * <p>Estratégia sem estado. Define a ordem dos testes de conclusão via
 * {@link #testesSequenciaConclusao()}: primeiro {@code RASTREAR} (chave JSON
 * {@code testeRastrear}) e depois {@code INFLUENCIA} (chave
 * {@code testeInfluencia}). O agregado executa os dois testes em sequência;
 * ambos precisam ter sucesso para concluir e pagar 10 ouros; qualquer falha
 * descarta a missão (salvo {@code mantem-em-falha}).</p>
 */
public enum OPaiDaDesculpa implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Define a sequência ordenada de testes de conclusão: Rastrear e depois
	 * Influência.
	 *
	 * @return lista imutável com os dois testes na ordem de execução
	 */
	@Override
	public List<TesteSequenciaConclusao> testesSequenciaConclusao() {
		return List.of(
				new TesteSequenciaConclusao(Pericia.RASTREAR, "testeRastrear"),
				new TesteSequenciaConclusao(Pericia.INFLUENCIA, "testeInfluencia"));
	}
}
