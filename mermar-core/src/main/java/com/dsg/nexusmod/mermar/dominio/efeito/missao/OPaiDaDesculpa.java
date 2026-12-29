package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "O pai da desculpa" ({@code O_PAI_DA_DESCULPA}): sequência de testes
 * em Curaçao (P12).
 *
 * <p>Estratégia sem estado. A sequência Rastrear→Influência é uma atividade de
 * missão escolhida pelo jogador como ação de porto em Curaçao (consome a ação
 * de porto) — não é gatilho automático ao encerrar outra atividade de porto.
 * Define a ordem dos testes de conclusão via {@link #testesSequenciaConclusao()}:
 * primeiro {@code RASTREAR} (chave JSON {@code testeRastrear}) e depois
 * {@code INFLUENCIA} (chave {@code testeInfluencia}). Se Rastrear falhar, o
 * teste de Influência não ocorre ({@link #interrompeSequenciaNaFalha()}) e a
 * missão fracassa. Ambos os sucessos concluem pagando 10 ouros; depois das
 * rolagens (sucesso ou falha) o jogador permanece no porto de Curaçao (D-63).</p>
 */
public enum OPaiDaDesculpa implements EfeitoMissao {
	INSTANCIA;

	private static final String NOME_PADRAO = "O pai da desculpa";
	private static final String PORTO_FINAL = "Curaçao";
	private static final int OURO_PADRAO = 10;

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

	@Override
	public boolean interrompeSequenciaNaFalha() {
		return true;
	}

	@Override
	public void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.registrarMensagemPrivada(jogadorId, nomeMissao(missao)
				+ ": sequência ativa em " + PORTO_FINAL + " — na atividade de missão teste Rastrear e "
				+ "depois Influência; se Rastrear falhar, o teste de Influência não ocorre e a missão "
				+ "fracassa; ambos os sucessos pagam +" + ouro(missao) + " ouros e você permanece no porto");
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		String texto = nomeMissao(missao) + " ativo: na atividade de missão em " + PORTO_FINAL
				+ " teste Rastrear e depois Influência; se Rastrear falhar, o teste de Influência não "
				+ "ocorre e a missão fracassa; ambos os sucessos concluem com +" + ouro(missao)
				+ " ouros e você permanece no porto de " + PORTO_FINAL;
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("permaneceNoPorto", true)
				.put("posicaoFinal", "PORTO");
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
		builder.put("efeitoEncerradoTexto", nomeMissao(missao) + " encerrado: +" + ouro(missao)
				+ " ouros recebidos");
	}

	private static int ouro(Missao missao) {
		return missao == null || missao.detalhes() == null ? OURO_PADRAO
				: missao.detalhes().recompensaOuro();
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
