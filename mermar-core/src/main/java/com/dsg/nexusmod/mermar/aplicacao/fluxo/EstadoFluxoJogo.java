package com.dsg.nexusmod.mermar.aplicacao.fluxo;

import java.util.List;

/** Estado neutro produzido por uma transição de fluxo. */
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

	public boolean contemEfeito(EfeitoFluxo efeito) {
		return efeitos.contains(efeito);
	}

	public boolean temOpcaoDisponivel(String id) {
		return opcoes.stream().anyMatch(opcao -> opcao.disponivel() && opcao.id().equals(id));
	}

	public List<String> opcoesDisponiveis() {
		return opcoes.stream().filter(OpcaoFluxo::disponivel).map(OpcaoFluxo::id).toList();
	}

	public List<String> codigosBloqueio() {
		return bloqueios.stream().map(MotivoBloqueio::codigo).toList();
	}
}
