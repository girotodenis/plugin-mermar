package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade opcional de cartas de GLÓRIA que permitem distribuir pontos de
 * reparo entre locais danificados do navio (ex.: Salve o que puder).
 *
 * <p>A capacidade declara o limite de pontos, os locais elegíveis e as
 * operações de leitura/mutação de dano; o orquestrador abre a decisão tipada,
 * valida a opção na borda, consome a carta ao encerrar e registra o resultado.
 * Estratégias são sem estado.</p>
 */
public interface EfeitoReparoGloria {

	/** Opção para recusar a oferta e manter a carta. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para encerrar o reparo antes de gastar todos os pontos. */
	String OPCAO_CONCLUIR = "CONCLUIR";

	/**
	 * Limite máximo de pontos de reparo distribuídos por uso.
	 *
	 * @param gloria carta de glória avaliada
	 * @return limite máximo de pontos
	 */
	int limiteReparos(Gloria gloria);

	/**
	 * Locais elegíveis na ordem de exibição.
	 *
	 * @return lista imutável de locais
	 */
	List<LocalImpacto> locais();

	/**
	 * Dano atual reparável no local informado (limitado à tripulação máxima no
	 * caso de {@link LocalImpacto#TRIPULACAO}).
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param local     local de impacto
	 * @return quantidade de pontos reparáveis
	 */
	int danoReparavel(ContextoEfeitoGloria contexto, String jogadorId, LocalImpacto local);

	/**
	 * Mapa ordenado dos locais com dano reparável.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @return mapa local → dano reparável
	 */
	default Map<LocalImpacto, Integer> danosReparaveis(ContextoEfeitoGloria contexto, String jogadorId) {
		Map<LocalImpacto, Integer> danos = new LinkedHashMap<>();
		for (LocalImpacto local : locais()) {
			int dano = danoReparavel(contexto, jogadorId, local);
			if (dano > 0) {
				danos.put(local, dano);
			}
		}
		return danos;
	}

	/**
	 * Repara um ponto de dano no local informado.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param local     local de impacto
	 * @return {@code true} quando um ponto efetivamente foi reparado
	 */
	boolean repararUmPonto(ContextoEfeitoGloria contexto, String jogadorId, LocalImpacto local);

	/**
	 * Monta a descrição da janela de escolha de reparo.
	 *
	 * @param nomeCarta nome legível da carta
	 * @param danos     locais danificados e pontos reparáveis
	 * @param restantes pontos de reparo ainda disponíveis
	 * @param reparados pontos já reparados neste uso
	 * @return descrição legível para a decisão
	 */
	default String descricaoDecisao(String nomeCarta, Map<LocalImpacto, Integer> danos, int restantes,
			int reparados) {
		String nome = nomeCarta == null || nomeCarta.isBlank() ? "Carta de reparo" : nomeCarta.trim();
		StringBuilder texto = new StringBuilder(nome).append(": distribua até ").append(restantes)
				.append(" ponto(s) de reparo entre os locais danificados");
		if (reparados > 0) {
			texto.append(" (já reparado: ").append(reparados).append(')');
		}
		texto.append('.');
		if (danos != null && !danos.isEmpty()) {
			texto.append(" Danos atuais: ");
			boolean primeiro = true;
			for (Map.Entry<LocalImpacto, Integer> entrada : danos.entrySet()) {
				if (!primeiro) {
					texto.append(", ");
				}
				primeiro = false;
				texto.append(rotuloLocal(entrada.getKey())).append(' ').append(entrada.getValue());
			}
			texto.append('.');
		}
		texto.append(" Escolha um local para reparar 1 ponto");
		if (reparados == 0) {
			texto.append(" ou recuse para manter a carta.");
		} else {
			texto.append(" ou conclua o reparo para consumir a carta.");
		}
		return texto.toString();
	}

	private static String rotuloLocal(LocalImpacto local) {
		if (local == null) {
			return "";
		}
		return switch (local) {
		case CASCO -> "CASCO";
		case CARGA -> "CARGA";
		case MASTROS -> "MASTROS";
		case CANHOES -> "CANHÕES";
		case TRIPULACAO -> "TRIPULAÇÃO";
		};
	}
}
