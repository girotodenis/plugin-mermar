package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMitigacaoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code PRESA_FACIL} (CARTA-GLORIA-16/20).
 *
 * <p>Rola {@code min(5, totalRecompensas)} dados e cada sucesso permite ignorar
 * um ícone de impacto no ataque mercante. A capacidade
 * {@link EfeitoMitigacaoAtaqueMercante} informa o limite e a quantidade de
 * dados; o orquestrador do ataque rola os dados, abre a janela de seleção dos
 * ícones e grava o cancelamento em {@code AtaqueMercante}. A resolução direta
 * da carta continua registrando a rolagem de forma informativa. Estratégia sem
 * estado.</p>
 */
public enum PresaFacil implements EfeitoGloria, EfeitoMitigacaoAtaqueMercante {
	INSTANCIA;

	/** Limite de dados de mitigação por recompensa existente. */
	public static final int LIMITE_DADOS = 5;

	/** Limite de dados rolados pela carta. */
	@Override
	public int limiteDados() {
		return LIMITE_DADOS;
	}

	/**
	 * Rola os dados proporcionais às recompensas do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code dadosRolados},
	 *         {@code sucessos}, {@code impactosIgnorados} e {@code faces}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int recompensas = GloriaApoio.totalRecompensas(contexto, jogadorId);
		int dados = dadosMitigacao(recompensas);
		Rolagem rolagem = contexto.rolarDados(dados);
		int sucessos = rolagem.sucessos();
		return new ResultadoEfeitoGloria(false,
				"Presa fácil: " + dados + " dado(s) rolado(s) [" + faceLabels(rolagem) + "]; " + sucessos
						+ " sucesso(s) para ignorar impactos",
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosIgnorados", BigDecimal.valueOf(sucessos))
						.put("faces", ListaJson.ofStrings(faceNames(rolagem))).build());
	}

	/** Rótulos legíveis das faces roladas (ex.: {@code CAVEIRA}, {@code 3}). */
	public static String faceLabels(Rolagem rolagem) {
		sizeCheck(rolagem);
		StringBuilder texto = new StringBuilder();
		for (FaceDado face : rolagem.dados()) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(face.sucesso() ? "CAVEIRA" : String.valueOf(face.valorNumerico()));
		}
		return texto.toString();
	}

	/** Nomes canônicos das faces roladas, usados em projeções e testes. */
	public static List<String> faceNames(Rolagem rolagem) {
		sizeCheck(rolagem);
		return rolagem.dados().stream().map(FaceDado::name).toList();
	}

	private static void sizeCheck(Rolagem rolagem) {
		if (rolagem == null) {
			throw new IllegalArgumentException("rolagem é obrigatória");
		}
	}
}
