package com.dsg.nexusmod.mermar.aplicacao.fluxo;

import java.util.List;

/**
 * Estado neutro produzido por uma transição de fluxo: etapa anterior de
 * origem, etapa atual, ação recomendada, opções/bloqueios e efeitos de
 * apresentação. Nulos são normalizados ({@link EtapaFluxo#TABULEIRO},
 * {@link AcaoFluxo#NENHUMA}, listas vazias) e as listas ficam imutáveis.
 */
public record EstadoFluxoJogo(EtapaFluxo origem, EtapaFluxo etapa, AcaoFluxo acao,
		List<OpcaoFluxo> opcoes, List<MotivoBloqueio> bloqueios, List<EfeitoFluxo> efeitos,
		boolean encerrada) {

	public EstadoFluxoJogo {
		origem = origem == null ? EtapaFluxo.TABULEIRO : origem;
		etapa = etapa == null ? EtapaFluxo.TABULEIRO : etapa;
		acao = acao == null ? AcaoFluxo.NENHUMA : acao;
		opcoes = List.copyOf(opcoes == null ? List.of() : opcoes);
		bloqueios = List.copyOf(bloqueios == null ? List.of() : bloqueios);
		efeitos = List.copyOf(efeitos == null ? List.of() : efeitos);
	}

	/** Indica se o efeito solicitado está presente na transição. */
	public boolean contemEfeito(EfeitoFluxo efeito) {
		return efeitos.contains(efeito);
	}

	/** Indica se a opção está presente e disponível. */
	public boolean temOpcaoDisponivel(String id) {
		return opcoes.stream().anyMatch(opcao -> opcao.disponivel() && opcao.id().equals(id));
	}

	/** Identificadores das opções disponíveis, na ordem original. */
	public List<String> opcoesDisponiveis() {
		return opcoes.stream().filter(OpcaoFluxo::disponivel).map(OpcaoFluxo::id).toList();
	}

	/** Códigos dos motivos de bloqueio, na ordem original. */
	public List<String> codigosBloqueio() {
		return bloqueios.stream().map(MotivoBloqueio::codigo).toList();
	}
}
