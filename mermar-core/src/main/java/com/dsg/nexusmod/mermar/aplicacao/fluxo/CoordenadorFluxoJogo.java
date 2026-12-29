package com.dsg.nexusmod.mermar.aplicacao.fluxo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Decide de forma neutra qual etapa de jogo apresentar a partir de uma visão
 * autorizada e das telas atualmente abertas. Mantém apenas as supressões
 * observáveis do fluxo (decisão mercante/combate dispensada, resultado de
 * combate já mostrado, resumo já confirmado) e não cria componentes, não lê
 * JSON e não acessa o agregado.
 *
 * <p>Precedência de {@link #avaliar(VisaoFluxo, ContextoTelasFluxo)}:
 * seleção de evento → glória aberta → draft → seleção inicial/sucessão de
 * capitães → combate → ataque mercante → resumo de turno → tabuleiro ou
 * encerrada. Efeitos de fechamento ({@code FECHAR_*}) são emitidos quando a
 * tela estava aberta mas a etapa correspondente deixou de ser necessária.</p>
 *
 * <p>Concorrência: todos os métodos mutáveis são {@code synchronized},
 * protegendo as supressões (decisão mercante/combate ignorada, resultado de
 * combate exibido, último resumo mostrado) e a etapa atual. A instância é
 * pensada para uso por sessão de apresentação, não compartilhada entre
 * jogadores.</p>
 */
public final class CoordenadorFluxoJogo {

	private EtapaFluxo etapaAtual = EtapaFluxo.TABULEIRO;
	private String decisaoMercanteIgnorada = "";
	private int combateOcultoNumero;
	private int ultimoNumeroCombateVisto;
	private String decisaoCombateIgnorada = "";
	private String combateResultadoIgnorado = "";
	private String ultimoResumoMostradoId = "";

	/**
	 * Avalia a visão autorizada e o contexto de telas e retorna o estado de
	 * fluxo recomendado, atualizando a etapa atual e as supressões aplicáveis.
	 *
	 * @param visao visão neutra da partida (nula equivale a vazia)
	 * @param contexto telas abertas na apresentação (nulo equivale a nenhuma)
	 * @return estado de fluxo com etapa, ação, opções, bloqueios e efeitos
	 */
	public synchronized EstadoFluxoJogo avaliar(VisaoFluxo visao, ContextoTelasFluxo contexto) {
		VisaoFluxo estado = visao == null ? VisaoFluxo.vazia() : visao;
		ContextoTelasFluxo telas = contexto == null ? ContextoTelasFluxo.nenhum() : contexto;
		boolean encerrada = estado.encerrada();
		List<EfeitoFluxo> efeitos = new ArrayList<>();
		EtapaFluxo origem = etapaAtual;

		// 1) Seleção de evento pendente para este jogador tem prioridade máxima.
		boolean selecaoEventoParaMim = selecaoEventoParaMim(estado);
		if (selecaoEventoParaMim) {
			AcaoFluxo acao = telas.selecaoEventoAberta() ? AcaoFluxo.ATUALIZAR : AcaoFluxo.ABRIR;
			etapaAtual = EtapaFluxo.SELECAO_EVENTO;
			return new EstadoFluxoJogo(origem, EtapaFluxo.SELECAO_EVENTO, acao,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		if (telas.selecaoEventoAberta()) {
			efeitos.add(EfeitoFluxo.FECHAR_SELECAO_EVENTO);
		}
		if (telas.gloriaAberta()) {
			return new EstadoFluxoJogo(origem, EtapaFluxo.RESOLUCAO_GLORIA, AcaoFluxo.ATUALIZAR_GLORIA,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}

		// 2) Draft de cartas e escolha inicial/sucessão de capitães.
		boolean draftAtivo = estado.preparacao().draftAtivo();
		if (draftAtivo) {
			AcaoFluxo acao = telas.draftAberto() ? AcaoFluxo.ATUALIZAR : AcaoFluxo.ABRIR;
			etapaAtual = EtapaFluxo.DRAFT;
			return new EstadoFluxoJogo(origem, EtapaFluxo.DRAFT, acao,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		if (telas.draftAberto()) {
			efeitos.add(EfeitoFluxo.FECHAR_DRAFT);
		}

		boolean selecaoInicial = !encerrada && estado.preparacao().selecaoInicialPendente();
		boolean combateEmAndamentoOuResultado = telas.combateAberto() || deveAbrirCombate(estado);
		boolean sucessao = !encerrada && estado.sucessaoEscolhaPendente()
				&& !combateEmAndamentoOuResultado;
		if (selecaoInicial || sucessao) {
			AcaoFluxo acao = telas.selecaoCapitaesAberta() ? AcaoFluxo.ATUALIZAR : AcaoFluxo.ABRIR;
			etapaAtual = EtapaFluxo.SELECAO_CAPITAES;
			return new EstadoFluxoJogo(origem, EtapaFluxo.SELECAO_CAPITAES, acao,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		if (telas.selecaoCapitaesAberta()) {
			efeitos.add(EfeitoFluxo.FECHAR_SELECAO_CAPITAES);
		}

		// 3) Combate aberto ou que deve abrir para participante/controlador de NPC.
		if (telas.combateAberto()) {
			if (!telas.ataqueAberto()) {
				atualizarSupressaoAtaque(estado);
			}
			etapaAtual = EtapaFluxo.COMBATE;
			return new EstadoFluxoJogo(origem, EtapaFluxo.COMBATE, AcaoFluxo.ATUALIZAR,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		if (deveAbrirCombate(estado)) {
			if (!telas.ataqueAberto()) {
				atualizarSupressaoAtaque(estado);
			}
			etapaAtual = EtapaFluxo.COMBATE;
			return new EstadoFluxoJogo(origem, EtapaFluxo.COMBATE, AcaoFluxo.ABRIR,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}

		// 4) Ataque mercante: tela aberta é mantida; decisão MERCANTE_* nova abre
		//    a tela, salvo se outra tela dedicada/aberta a esconder.
		if (telas.ataqueAberto()) {
			etapaAtual = EtapaFluxo.ATAQUE_MERCANTE;
			return new EstadoFluxoJogo(origem, EtapaFluxo.ATAQUE_MERCANTE, AcaoFluxo.MANTER,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		atualizarSupressaoAtaque(estado);
		VisaoFluxo.DecisaoFluxo decisaoMercante = decisaoMercante(estado);
		boolean bloqueadoPorOutrasTelas = telas.comercioAberto() || telas.combateAberto()
				|| telas.relatorioAberto() || telas.recrutamentoAberto() || telas.resolucaoRumorAberta()
				|| telas.resolucaoMissaoAberta() || telas.resumoAberto();
		if (decisaoMercante != null && !bloqueadoPorOutrasTelas) {
			String id = decisaoMercante.id();
			if (!id.isBlank() && !id.equals(decisaoMercanteIgnorada)) {
				etapaAtual = EtapaFluxo.ATAQUE_MERCANTE;
				return new EstadoFluxoJogo(origem, EtapaFluxo.ATAQUE_MERCANTE, AcaoFluxo.ABRIR,
						opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
			}
		}

		// 5) Feedback de evento com rolagem (fim de turno): bloqueia até todos
		//    os jogadores confirmarem; a tela é mantida aberta enquanto pendente.
		if (telas.feedbackAberto()) {
			if (estado.feedback().presente()) {
				etapaAtual = EtapaFluxo.FEEDBACK_EVENTO;
				return new EstadoFluxoJogo(origem, EtapaFluxo.FEEDBACK_EVENTO, AcaoFluxo.MANTER,
						opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
			}
			efeitos.add(EfeitoFluxo.FECHAR_FEEDBACK_EVENTO);
		}
		if (estado.feedback().presente()) {
			etapaAtual = EtapaFluxo.FEEDBACK_EVENTO;
			return new EstadoFluxoJogo(origem, EtapaFluxo.FEEDBACK_EVENTO, AcaoFluxo.ABRIR,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}

		// 6) Resumo de início de turno (aberto é mantido; pendente/não lido abre).
		if (telas.resumoAberto()) {
			etapaAtual = EtapaFluxo.RESUMO_INICIO_TURNO;
			return new EstadoFluxoJogo(origem, EtapaFluxo.RESUMO_INICIO_TURNO, AcaoFluxo.MANTER,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}
		boolean outrasDedicadas = telas.comercioAberto() || telas.ataqueAberto() || telas.combateAberto()
				|| telas.relatorioAberto() || telas.recrutamentoAberto() || telas.resolucaoRumorAberta()
				|| telas.resolucaoMissaoAberta() || telas.selecaoCapitaesAberta() || telas.resumoAberto();
		if (!outrasDedicadas && deveAbrirResumo(estado)) {
			etapaAtual = EtapaFluxo.RESUMO_INICIO_TURNO;
			return new EstadoFluxoJogo(origem, EtapaFluxo.RESUMO_INICIO_TURNO, AcaoFluxo.ABRIR,
					opcoes(estado, false), bloqueios(estado, telas), efeitos, encerrada);
		}

		// 6) Fallback: tabuleiro ou encerrada; FECHAR quando houve efeito de fechamento.
		EtapaFluxo destino = encerrada ? EtapaFluxo.ENCERRADA : EtapaFluxo.TABULEIRO;
		if (encerrada) {
			efeitos.add(EfeitoFluxo.MARCAR_ENCERRADA);
		}
		AcaoFluxo acao = efeitos.stream().anyMatch(CoordenadorFluxoJogo::efeitoDeFechamento)
				? AcaoFluxo.FECHAR : AcaoFluxo.MANTER;
		etapaAtual = destino;
		return new EstadoFluxoJogo(origem, destino, acao, opcoes(estado, encerrada),
				bloqueios(estado, telas), efeitos, encerrada);
	}

	/** Indica se o resumo de início de turno pode ser apresentado agora. */
	public synchronized boolean deveApresentarResumo(VisaoFluxo visao) {
		return deveAbrirResumo(visao == null ? VisaoFluxo.vazia() : visao);
	}

	/**
	 * Registra que a tela de combate foi fechada manualmente para não reabri-la
	 * imediatamente: em resultado, guarda a assinatura do resultado; em decisão,
	 * guarda o número do combate e a decisão ignorada.
	 */
	public synchronized void ocultarCombate(int numero, String decisaoId, boolean emResultado,
			String assinaturaResultado) {
		if (numero > ultimoNumeroCombateVisto) {
			ultimoNumeroCombateVisto = numero;
		}
		if (emResultado) {
			combateResultadoIgnorado = assinaturaResultado == null ? "" : assinaturaResultado;
		} else {
			combateOcultoNumero = numero;
			decisaoCombateIgnorada = decisaoId == null ? "" : decisaoId;
		}
	}

	/** Registra que a decisão mercante atual foi dispensada pelo jogador. */
	public synchronized void ocultarAtaqueMercante(String decisaoId) {
		decisaoMercanteIgnorada = decisaoId == null ? "" : decisaoId;
	}

	/** Registra que o resumo do turno com esse identificador já foi confirmado. */
	public synchronized void marcarResumoMostrado(String resumoId) {
		if (resumoId != null && !resumoId.isBlank()) {
			ultimoResumoMostradoId = resumoId.trim();
		}
	}

	/** Assinatura estável do resultado de combate para correlacionar supressões. */
	public static String assinaturaResultadoCombate(int numero, String agressor, String defensor,
			String desfecho) {
		return "encerrado:" + numero + ":" + (agressor == null ? "" : agressor) + ":"
				+ (defensor == null ? "" : defensor) + ":" + (desfecho == null ? "" : desfecho);
	}

	/** Etapa atual registrada pela última avaliação. */
	public synchronized EtapaFluxo etapaAtual() {
		return etapaAtual;
	}

	/** Identificador da decisão mercante atualmente dispensada. */
	public synchronized String decisaoMercanteIgnorada() {
		return decisaoMercanteIgnorada;
	}

	/** Identificador da decisão de combate atualmente dispensada. */
	public synchronized String decisaoCombateIgnorada() {
		return decisaoCombateIgnorada;
	}

	/** Identificador do último resumo de turno marcado como mostrado. */
	public synchronized String resumoMostrado() {
		return ultimoResumoMostradoId;
	}

	private static boolean efeitoDeFechamento(EfeitoFluxo efeito) {
		return efeito == EfeitoFluxo.FECHAR_SELECAO_EVENTO || efeito == EfeitoFluxo.FECHAR_DRAFT
				|| efeito == EfeitoFluxo.FECHAR_SELECAO_CAPITAES
				|| efeito == EfeitoFluxo.FECHAR_FEEDBACK_EVENTO;
	}

	private boolean selecaoEventoParaMim(VisaoFluxo visao) {
		VisaoFluxo.SelecaoEventoFluxo selecao = visao.selecaoEvento();
		if (!selecao.presente() || !selecao.pendente()) {
			return false;
		}
		String responsavel = selecao.responsavel();
		return responsavel.isBlank() || visao.jogadorId().isBlank()
				|| responsavel.equals(visao.jogadorId());
	}

	private boolean deveAbrirCombate(VisaoFluxo visao) {
		VisaoFluxo.CombateFluxo combate = visao.combate();
		if (!combate.presente()) {
			return false;
		}
		String papel = combate.papel();
		if (papel.isBlank() && !visao.jogadorId().isBlank()) {
			if (visao.jogadorId().equals(combate.agressor())) {
				papel = "AGRESSOR";
			} else if (visao.jogadorId().equals(combate.defensor())) {
				papel = "DEFENSOR";
			}
		}
		boolean participante = "AGRESSOR".equals(papel) || "DEFENSOR".equals(papel)
				|| "CONTROLADOR_NPC".equals(papel);
		if (!participante) {
			return false;
		}
		if (combate.numero() != ultimoNumeroCombateVisto) {
			ultimoNumeroCombateVisto = combate.numero();
			combateOcultoNumero = 0;
			decisaoCombateIgnorada = "";
			combateResultadoIgnorado = "";
		}
		boolean encerrado = !visao.emCombate() || combate.encerrado();
		if (encerrado) {
			String assinatura = assinaturaResultadoCombate(combate.numero(), combate.agressor(),
					combate.defensor(), combate.desfecho());
			return !assinatura.equals(combateResultadoIgnorado);
		}
		String decisaoCombate = decisaoCombateId(visao);
		if (!decisaoCombate.isBlank() && decisaoCombate.equals(decisaoCombateIgnorada)) {
			return false;
		}
		return !(decisaoCombate.isBlank() && combateOcultoNumero == combate.numero());
	}

	private String decisaoCombateId(VisaoFluxo visao) {
		VisaoFluxo.DecisaoFluxo decisao = visao.decisaoPendente();
		if (decisao == null) {
			return "";
		}
		return decisao.id().startsWith("COMBATE_") ? decisao.id() : "";
	}

	private void atualizarSupressaoAtaque(VisaoFluxo visao) {
		if (decisaoMercante(visao) == null) {
			decisaoMercanteIgnorada = "";
		}
	}

	private VisaoFluxo.DecisaoFluxo decisaoMercante(VisaoFluxo visao) {
		VisaoFluxo.DecisaoFluxo decisao = visao.decisaoPendente();
		if (decisao == null || !decisao.id().startsWith("MERCANTE_")) {
			return null;
		}
		return decisao;
	}

	private boolean deveAbrirResumo(VisaoFluxo visao) {
		if (visao.encerrada()) {
			return false;
		}
		VisaoFluxo.ResumoFluxo resumo = visao.resumo();
		if (!resumo.presente() || resumo.lido() || resumo.id().isBlank()
				|| resumo.id().equals(ultimoResumoMostradoId)) {
			return false;
		}
		String meuId = visao.jogadorId();
		if (meuId.isBlank() || !meuId.equals(visao.jogadorAtivo())) {
			return false;
		}
		if (decisaoPendenteDoJogador(visao, meuId)) {
			return false;
		}
		return true;
	}

	private boolean decisaoPendenteDoJogador(VisaoFluxo visao, String meuId) {
		VisaoFluxo.DecisaoFluxo decisao = visao.decisaoPendente();
		if (decisao != null) {
			String jogador = decisao.jogadorId();
			if (jogador.isBlank() || jogador.equals(meuId)) {
				return true;
			}
		}
		String aguardando = visao.aguardandoDecisaoDe();
		if (aguardando.isBlank()) {
			aguardando = visao.aguardandoJogador();
		}
		return !aguardando.isBlank() && aguardando.equals(meuId);
	}

	private List<OpcaoFluxo> opcoes(VisaoFluxo visao, boolean encerrada) {
		Map<String, OpcaoFluxo> opcoes = new LinkedHashMap<>();
		String meuId = visao.jogadorId();
		VisaoFluxo.DecisaoFluxo decisao = visao.decisaoPendente();
		if (decisao != null) {
			boolean minha = decisao.jogadorId().isBlank() || meuId.isBlank()
					|| decisao.jogadorId().equals(meuId);
			for (String opcao : decisao.opcoes()) {
				OpcaoFluxo item;
				if (!minha) {
					item = OpcaoFluxo.indisponivel(opcao, "NAO_E_MINHA_DECISAO");
				} else if (encerrada) {
					item = OpcaoFluxo.indisponivel(opcao, "PARTIDA_ENCERRADA");
				} else {
					item = OpcaoFluxo.disponivel(opcao);
				}
				opcoes.putIfAbsent(opcao, item);
			}
		}
		VisaoFluxo.SelecaoEventoFluxo selecao = visao.selecaoEvento();
		if (selecao.presente() && selecao.pendente()) {
			boolean paraMim = selecaoEventoParaMim(visao);
			for (String opcao : selecao.opcoes()) {
				opcoes.putIfAbsent(opcao, paraMim && !encerrada ? OpcaoFluxo.disponivel(opcao)
						: OpcaoFluxo.indisponivel(opcao, encerrada ? "PARTIDA_ENCERRADA"
								: "AGUARDANDO_RESPONSAVEL"));
			}
		}
		VisaoFluxo.PreparacaoFluxo preparacao = visao.preparacao();
		if (!preparacao.opcoes().isEmpty()) {
			boolean selecionavel = !encerrada && (preparacao.draftAtivo()
					|| preparacao.selecaoInicialPendente() || visao.sucessaoEscolhaPendente());
			for (String opcao : preparacao.opcoes()) {
				opcoes.putIfAbsent(opcao, selecionavel ? OpcaoFluxo.disponivel(opcao)
						: OpcaoFluxo.indisponivel(opcao, encerrada ? "PARTIDA_ENCERRADA"
								: "PREPARACAO_SEM_ESCOLHA"));
			}
		}
		return List.copyOf(opcoes.values());
	}

	private List<MotivoBloqueio> bloqueios(VisaoFluxo visao, ContextoTelasFluxo telas) {
		List<MotivoBloqueio> motivos = new ArrayList<>();
		if (visao.encerrada()) {
			motivos.add(new MotivoBloqueio("PARTIDA_ENCERRADA", "Partida encerrada"));
		}
		if (visao.combate().presente() && !visao.combate().encerrado() && visao.emCombate()) {
			motivos.add(new MotivoBloqueio("COMBATE_EM_ANDAMENTO", "Combate em andamento"));
		}
		VisaoFluxo.DecisaoFluxo decisao = visao.decisaoPendente();
		if (decisao != null) {
			String meuId = visao.jogadorId();
			boolean minha = decisao.jogadorId().isBlank() || meuId.isBlank()
					|| decisao.jogadorId().equals(meuId);
			if (minha) {
				motivos.add(new MotivoBloqueio("DECISAO_PENDENTE",
						"Decisão pendente: " + decisao.id()));
			} else {
				motivos.add(new MotivoBloqueio("AGUARDANDO_DECISAO_DE",
						"Aguardando decisão de " + decisao.jogadorId()));
			}
		}
		if (!visao.aguardandoJogador().isBlank()) {
			motivos.add(new MotivoBloqueio("AGUARDANDO_JOGADOR",
					"Aguardando " + visao.aguardandoJogador()));
		}
		if (!visao.aguardandoDecisaoDe().isBlank()) {
			motivos.add(new MotivoBloqueio("AGUARDANDO_DECISAO",
					"Aguardando decisão de " + visao.aguardandoDecisaoDe()));
		}
		String meuId = visao.jogadorId();
		if (!meuId.isBlank() && !visao.jogadorAtivo().isBlank()
				&& !meuId.equals(visao.jogadorAtivo())) {
			motivos.add(new MotivoBloqueio("TURNO_ALHEIO",
					"Turno ativo de " + visao.jogadorAtivo()));
		}
		if (!visao.encerrada() && !visao.jogadorAtivo().isBlank() && visao.acoesRestantes() <= 0) {
			motivos.add(new MotivoBloqueio("SEM_ACOES", "Sem ações restantes no turno"));
		}
		if (visao.resumo().presente() && visao.resumo().lido()) {
			motivos.add(new MotivoBloqueio("RESUMO_LIDO", "Resumo de início de turno já lido"));
		}
		if (telas.comercioAberto()) {
			motivos.add(new MotivoBloqueio("TELA_DEDICADA_ABERTA", "Comércio do porto aberto"));
		}
		if (telas.relatorioAberto()) {
			motivos.add(new MotivoBloqueio("TELA_DEDICADA_ABERTA", "Relatório de missão aberto"));
		}
		if (telas.recrutamentoAberto()) {
			motivos.add(new MotivoBloqueio("TELA_DEDICADA_ABERTA", "Recrutamento aberto"));
		}
		if (telas.resolucaoRumorAberta()) {
			motivos.add(new MotivoBloqueio("TELA_DEDICADA_ABERTA", "Resolução de rumor aberta"));
		}
		if (telas.resolucaoMissaoAberta()) {
			motivos.add(new MotivoBloqueio("TELA_DEDICADA_ABERTA", "Resolução de missão aberta"));
		}
		if (telas.ataqueAberto()) {
			motivos.add(new MotivoBloqueio("ATAQUE_MERCANTIL_ABERTO", "Ataque mercante aberto"));
		}
		if (telas.resumoAberto()) {
			motivos.add(new MotivoBloqueio("RESUMO_ABERTO", "Resumo de início de turno aberto"));
		}
		return motivos;
	}
}
