package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Passo tipado retornado pela máquina do combate naval quando precisa que o
 * anfitrião abra uma decisão tipada, finalize o combate ou aplique uma
 * transição externa antes de continuar.
 */
public sealed interface PassoCombate {

	record FinalizarCombate() implements PassoCombate {
	}

	record PedidoDecisaoDeclaracao(String declarante) implements PassoCombate {
	}

	record PedidoDecisaoPuas(String donoId, String alvoId) implements PassoCombate {
	}

	record PedidoDecisaoGloriaNavegacao(String jogadorId, List<String> opcoes) implements PassoCombate {
	}

	record PedidoDecisaoGanchos(String participante, String armaId, TestePericia original,
			List<Integer> dadosSelecionaveis) implements PassoCombate {
	}

	record PedidoDecisaoEvitarImpacto(String participante, boolean participanteAgressor, String oponente,
			HabilidadeCapitao habilidade) implements PassoCombate {
	}

	record PedidoDecisaoArmaEspecial(String donoId, String armaId, ArmasEspeciais.Tipo tipo)
			implements PassoCombate {
	}

	record PedidoDecisaoLocalImpacto(int indiceImpacto, ImpactoPendente impacto) implements PassoCombate {
	}

	/**
	 * Pedido de decisão de repetição do dado de localização de impacto pelo
	 * especialista do atacante (ex.: Capitão atirador) após um acerto com
	 * canhão, Armas de longo alcance ou Puas. O anfitrião abre a decisão quando a
	 * capacidade está presente e o acerto ainda não consumiu a repetição.
	 */
	record PedidoDecisaoRepeticaoLocalImpactoEspecialista(int indiceImpacto, ImpactoPendente impacto)
			implements PassoCombate {
	}

	/**
	 * Pedido de decisão de recarga rápida após impactos de canhão recém-causados
	 * por um participante (ex.: Recarga rápida). O anfitrião consulta as cartas
	 * em mão elegíveis e só abre a decisão quando houver alguma recarga possível;
	 * sem carta, consome a pendência e retoma o fluxo.
	 */
	record PedidoDecisaoRecargaRapida(RecargaPendente recarga) implements PassoCombate {
	}

	record PedidoDecisaoCascoReforcado(int indiceImpacto, ImpactoPendente impacto, LocalImpacto local)
			implements PassoCombate {
	}

	record PedidoDecisaoHabilidadeMudarLocal(int indiceImpacto, ImpactoPendente impacto,
			HabilidadeCapitao habilidade, LocalImpacto atual, List<String> opcoes) implements PassoCombate {
	}

	/**
	 * Pedido de reação ao impacto de canhão prestes a ser aplicado a um jogador
	 * (ex.: Tiro frouxo). O anfitrião consulta as cartas em mão elegíveis e só
	 * abre a decisão quando houver alguma reação possível.
	 */
	record PedidoDecisaoReacaoImpacto(int indiceImpacto, ImpactoPendente impacto, LocalImpacto local)
			implements PassoCombate {
	}

	/**
	 * Pedido de decisão de cancelamento de impacto por especialista (ex.: Mestre
	 * atirador em {@code CANHOES}). O anfitrião abre a decisão já validada pela
	 * capacidade e pelo uso único da batalha.
	 */
	record PedidoDecisaoMitigacaoImpactoEspecialista(int indiceImpacto, ImpactoPendente impacto,
			LocalImpacto local) implements PassoCombate {
	}

	/**
	 * Pedido de reação à abordagem bem-sucedida do oponente ao fim da rodada
	 * naval (ex.: Evitar abordagem). O anfitrião consulta as cartas em mão do
	 * alvo e só abre a decisão quando houver alguma reação possível e o abordador
	 * não tiver usado Ganchos na rodada.
	 */
	record PedidoDecisaoEvitarAbordagem(String abordadorId, String alvoId, boolean abordadorUsouGanchos)
			implements PassoCombate {
	}

	/**
	 * Pedido de decisão de rerrolagem de dados de Liderança no combate de
	 * tripulação (ex.: Rerrolar combate de tripulação e Mestre das armas). O
	 * anfitrião consulta as cartas em mão do jogador e a disponibilidade do
	 * especialista de repetição de Liderança, abre a escolha do teste próprio ou
	 * do oponente (ou de 1 dado próprio do especialista) e depois a seleção de
	 * dados, consumindo a carta/uso ao confirmar.
	 */
	record PedidoDecisaoGloriaTripulacao(String jogadorId, String primeiroId, String segundoId,
			TestePericia testePrimeiro, TestePericia testeSegundo, List<String> cartas,
			boolean especialistaDisponivel) implements PassoCombate {
	}

	/**
	 * Pedido de decisão de interromper ou continuar o combate de tripulação de
	 * missão após sobreviver a uma rodada (ex.: Lilly livre). O anfitrião abre a
	 * decisão tipada com o adversário, as rodadas sobrevividas e as opções.
	 */
	record PedidoDecisaoInterrupcaoMissao(String jogadorId, String adversarioId, int rodada,
			int tripulacaoJogador, int tripulacaoAdversario) implements PassoCombate {
	}

	/**
	 * Indica que o combate aguarda uma decisão externa já aberta pelo anfitrião
	 * (ex.: combate de tripulação pausado por uma carta de glória). O anfitrião
	 * não abre nova decisão ao receber este passo.
	 */
	record AguardandoDecisaoExterna() implements PassoCombate {
	}

	/**
	 * Pedido de decisão de ajuste de sucessos após a disputa de Navegação em que
	 * alguém declarou fuga (ex.: Rajada de vento). O anfitrião consulta as cartas
	 * informadas, monta as opções {@code CARTA@TIPO} e {@code NAO_USAR},
	 * revalida a carta e aplica o ajuste antes da resolução da rodada.
	 */
	record PedidoDecisaoAjusteSucessosNavegacao(String jogadorId, String oponenteId, List<String> cartas)
			implements PassoCombate {
	}
}
