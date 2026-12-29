package com.dsg.nexusmod.mermar.aplicacao;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Política testável dos jogadores automáticos do modo teste: escolhe a
 * embarcação, resolve draft e decisões pendentes, seleciona sucessor e navega
 * evitando zonas com piratas. Produz apenas intenções; o serviço autoritativo
 * valida e aplica cada uma.
 *
 * <p>Sem estado mutável próprio além da fonte de aleatoriedade: as decisões
 * são derivadas do estado sincronizado de {@link Partida} a cada chamada.
 * Prioridades: draft → escolha inicial/sucessão → decisão pendente → movimento
 * (evitando zonas com NPCs {@link CategoriaNpc#PIRATA}) ou {@code passar}.
 * Sempre prefere {@link TipoNavio#ESCUNA}, escolhe a primeira carta/opção
 * disponível e, em declaração de combate, tenta {@link Combate.Acao#FUGIR}.</p>
 */
public final class PoliticaJogadorAutomatico {

	/** Limite de comandos automáticos aplicados em uma única chamada. */
	public static final int LIMITE_PASSOS = 64;

	private final Aleatoriedade aleatoriedade;

	/**
	 * @param aleatoriedade fonte de sorteio para escolha de destino; se
	 *        {@code null}, usa {@link Aleatoriedade#deProducao()}
	 */
	public PoliticaJogadorAutomatico(Aleatoriedade aleatoriedade) {
		this.aleatoriedade = aleatoriedade == null ? Aleatoriedade.deProducao() : aleatoriedade;
	}

	/**
	 * Escolhe a próxima intenção automática para o jogador, sem aplicá-la.
	 *
	 * @param partida partida consultada (somente leitura)
	 * @param jogadorId jogador sob controle automático
	 * @return próxima intenção a enviar ao {@link ServicoPartida}, ou vazio
	 *         quando o jogador não precisa (ou não pode) agir agora
	 * @throws IllegalStateException se o draft estiver pendente para o jogador
	 *         mas sua mão de cartas estiver vazia (estado inconsistente)
	 */
	public Optional<IntencaoJogo> proximoComando(Partida partida, String jogadorId) {
		if (partida == null || jogadorId == null || jogadorId.isBlank()) {
			return Optional.empty();
		}
		Preparacao preparacao = partida.preparacao();
		if (preparacao != null && preparacao.draftAtivo()) {
			if (preparacao.draftPendentePara(jogadorId)) {
				Capitao carta = preparacao.primeiraCartaDraft(jogadorId)
						.orElseThrow(() -> new IllegalStateException(
								"Mão de draft vazia para jogador automático " + jogadorId));
				return Optional.of(IntencaoJogo.escolherCapitaoDraft(carta.id()));
			}
			return Optional.empty();
		}
		if (preparacao != null && !preparacao.revelada() && preparacao.aguardandoEscolha(jogadorId)) {
			if (preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
				List<Capitao> lote = preparacao.loteDe(jogadorId);
				if (lote.isEmpty()) {
					return Optional.empty();
				}
				return Optional.of(IntencaoJogo.escolherNavio(lote.get(0).id(), TipoNavio.ESCUNA));
			}
			return Optional.of(IntencaoJogo.escolherNavio(TipoNavio.ESCUNA));
		}
		if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA
				&& partida.capitaoEmSucessao(jogadorId)
				&& partida.capitaoSucessor(jogadorId).isEmpty()) {
			List<Capitao> disponiveis = preparacao.capitaesDisponiveisSucessao(jogadorId);
			if (disponiveis.isEmpty()) {
				return Optional.empty();
			}
			return Optional.of(IntencaoJogo.escolherSucessor(disponiveis.get(0).id(), TipoNavio.ESCUNA));
		}
		Partida.FeedbackEvento feedback = partida.feedbackPendentePara(jogadorId);
		if (feedback != null) {
			return Optional.of(IntencaoJogo.confirmarFeedback(feedback.id()));
		}
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		if (decisao != null) {
			if (!jogadorId.equals(decisao.jogadorId())) {
				return Optional.empty();
			}
			if (decisao.opcoes().isEmpty()) {
				return Optional.of(IntencaoJogo.resolverDecisao(decisao.id(), null));
			}
			// Em declaração de combate da qual participa como declarante, prioriza fugir.
			boolean declaraCombate = decisao.id().startsWith("COMBATE_DECLARACAO_")
					&& partida.combateAtual().filter(combate -> !combate.encerrado()
							&& jogadorId.equals(combate.proximoDeclarante())).isPresent();
			String opcao = declaraCombate && decisao.opcoes().contains(Combate.Acao.FUGIR.name())
					? Combate.Acao.FUGIR.name() : decisao.opcoes().get(0);
			return Optional.of(IntencaoJogo.resolverDecisao(decisao.id(), opcao));
		}
		var turno = partida.turnoAtual();
		if (turno != null && jogadorId.equals(turno.jogadorId()) && turno.possuiAcoes()) {
			Set<String> zonasPiratas = new HashSet<>();
			partida.npcs().stream().filter(npc -> npc.categoria() == CategoriaNpc.PIRATA)
					.forEach(npc -> zonasPiratas.add(npc.zonaId()));
			List<PosicaoNavio> destinos = partida.destinosMovimento(jogadorId).stream()
					.filter(destino -> destino.emPorto() || !zonasPiratas.contains(destino.zonaId()))
					.toList();
			if (!destinos.isEmpty()) {
				PosicaoNavio destino = destinos.get(aleatoriedade.proximoInt(destinos.size()));
				return Optional.of(IntencaoJogo.mover(destino.zonaId(), destino.portoId()));
			}
			return Optional.of(IntencaoJogo.passar());
		}
		return Optional.empty();
	}

	/**
	 * Avança os jogadores passivos enquanto houver intenção pendente. Devolve a
	 * quantidade de comandos aplicados. Falhas de envio/regra são informadas ao
	 * observador com o jogador e a descrição para log ou diagnóstico.
	 *
	 * <p>Cada comando usa {@code ultimaSequencia(jogador)+1}, mantendo a ordem
	 * por jogador; a iteração para no primeiro comando não aplicado, em exceção
	 * de regra ou ao atingir {@link #LIMITE_PASSOS}. Sincronismo é o do
	 * {@link ServicoPartida} autoritativo (não há lock próprio aqui).</p>
	 *
	 * @param jogadoresPassivos identificadores dos jogadores automáticos
	 * @param servico serviço autoritativo usado para aplicar as intenções
	 * @param aoFalhar observador opcional (jogador, mensagem) para falhas e limite
	 * @return número de comandos efetivamente aplicados
	 */
	public int processar(List<String> jogadoresPassivos, ServicoPartida servico,
			BiConsumer<String, String> aoFalhar) {
		if (jogadoresPassivos == null || jogadoresPassivos.isEmpty()) {
			return 0;
		}
		Partida partida = servico.partida();
		int passos = 0;
		for (; passos < LIMITE_PASSOS && !partida.encerrada(); passos++) {
			String jogadorId = null;
			IntencaoJogo intencao = null;
			for (String candidato : jogadoresPassivos) {
				Optional<IntencaoJogo> proximo = proximoComando(partida, candidato);
				if (proximo.isPresent()) {
					jogadorId = candidato;
					intencao = proximo.get();
					break;
				}
			}
			if (intencao == null) {
				return passos;
			}
			long sequencia = partida.ultimaSequencia(jogadorId) + 1;
			try {
				ResultadoJogo resultado = servico.executar(jogadorId, sequencia, intencao);
				if (!resultado.aplicado()) {
					if (aoFalhar != null) {
						aoFalhar.accept(jogadorId, "comando automático não aplicado: " + intencao);
					}
					return passos;
				}
			} catch (RegraJogoException e) {
				if (aoFalhar != null) {
					aoFalhar.accept(jogadorId, "falha ao executar " + intencao + ": " + e.getMessage());
				}
				return passos;
			}
		}
		if (!partida.encerrada() && aoFalhar != null) {
			aoFalhar.accept("", "limite de comandos automáticos atingido");
		}
		return passos;
	}
}
