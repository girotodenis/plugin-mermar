package com.dsg.nexusmod.mermar.apresentacao.evento;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;

/**
 * Evento tipado emitido por uma tela/controller de apresentação. Contém apenas
 * dados da interação/seleção do usuário; um controller traduz o evento em uma
 * intenção tipada de caso de uso. Nunca carrega protocolo, JSON do host ou
 * agregados completos.
 */
public interface EventoJogo {

	/**
	 * Documento neutro de diagnóstico com os mesmos nomes de campos do domínio.
	 * Serve para compatibilidade de inspeção/testes; a tradução para casos de uso
	 * usa os campos tipados de cada evento.
	 */
	ObjetoApresentacao dados();

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return texto da chave, se presente e do tipo texto
	 */
	default Optional<String> getString(String chave) {
		return dados().getString(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return booleano da chave, se presente
	 */
	default Optional<Boolean> getBoolean(String chave) {
		return dados().getBoolean(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return número da chave, se presente
	 */
	default Optional<BigDecimal> getNumber(String chave) {
		return dados().getNumber(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return objeto filho da chave, se presente
	 */
	default Optional<ObjetoApresentacao> getObject(String chave) {
		return dados().getObject(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return lista filha da chave, se presente
	 */
	default Optional<ListaApresentacao> getArray(String chave) {
		return dados().getArray(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return valor bruto da chave ou {@code null} se ausente
	 */
	default ValorApresentacao get(String chave) {
		return dados().get(chave);
	}

	/**
	 * @param chave chave consultada no documento de diagnóstico
	 * @return {@code true} se a chave existir
	 */
	default boolean contains(String chave) {
		return dados().contains(chave);
	}

	/**
	 * @return {@code true} se o documento de diagnóstico não possuir chaves
	 */
	default boolean isEmpty() {
		return dados().isEmpty();
	}

	/**
	 * @return chaves do documento de diagnóstico na ordem de inserção
	 */
	default java.util.Set<String> keys() {
		return dados().keys();
	}

	/**
	 * Converte uma lista de inteiros em lista de {@link NumeroApresentacao},
	 * ignorando nulos e preservando a ordem.
	 *
	 * @param valores inteiros de origem (pode ser {@code null}/vazia)
	 * @return lista imutável de números ou lista vazia
	 */
	static ListaApresentacao listaDeInteiros(List<Integer> valores) {
		if (valores == null || valores.isEmpty()) {
			return ListaApresentacao.empty();
		}
		List<ValorApresentacao> itens = new ArrayList<>(valores.size());
		for (Integer valor : valores) {
			if (valor != null) {
				itens.add(new NumeroApresentacao(BigDecimal.valueOf(valor)));
			}
		}
		return ListaApresentacao.of(itens.toArray(ValorApresentacao[]::new));
	}

	/** Evento de encerramento opcional do turno (passar). */
	record Passar() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PASSAR).build();
		}
	}

	/** Evento de declaração de vitória pelo jogador ativo. */
	record DeclararVitoria() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_DECLARAR_VITORIA).build();
		}
	}

	/** Evento de aposentadoria do jogador ativo. */
	record Aposentar() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_APOSENTAR).build();
		}
	}

	/** Evento que solicita abrir a ação de porto. */
	record AbrirAcaoPorto() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO).build();
		}
	}

	/** Evento de consulta da oferta de compra no porto. */
	record ConsultarCompra() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR).build();
		}
	}

	/**
	 * Evento de deslocamento para uma zona, opcionalmente com porto de destino.
	 *
	 * @param zona  id da zona de destino
	 * @param porto porto de destino, opcional (em branco/omitido quando apenas
	 *              a zona importa)
	 */
	record Mover(String zona, String porto) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_MOVER).put("zona", zona == null ? "" : zona);
			if (porto != null && !porto.isBlank()) {
				builder.put("porto", porto);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de rastreio de um alvo.
	 *
	 * @param alvo id do alvo rastreado, opcional
	 */
	record Rastrear(String alvo) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_RASTREAR);
			if (alvo != null && !alvo.isBlank()) {
				builder.put("alvo", alvo);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de investigação de rumor no tabuleiro.
	 *
	 * @param rumorId id do rumor investigado, opcional
	 */
	record InvestigarRumor(String rumorId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_RASTREAR).put("investigarRumor", true);
			if (rumorId != null && !rumorId.isBlank()) {
				builder.put("rumor", rumorId);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de confirmação do resumo da rodada.
	 *
	 * @param resumoId id do resumo confirmado, opcional
	 */
	record ConfirmarResumo(String resumoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_CONFIRMAR_RESUMO);
			if (resumoId != null && !resumoId.isBlank()) {
				builder.put("resumoId", resumoId);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de confirmação do feedback de evento (rolagem/dano).
	 *
	 * @param feedbackId id do feedback confirmado, opcional
	 */
	record ConfirmarFeedback(String feedbackId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_CONFIRMAR_FEEDBACK);
			if (feedbackId != null && !feedbackId.isBlank()) {
				builder.put("feedbackId", feedbackId);
			}
			return builder.build();
		}
	}

	/** Confirmação do relatório final de combate mercante ou naval. */
	record ConfirmarRelatorioBatalha() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_CONFIRMAR_RELATORIO_BATALHA)
					.build();
		}
	}

	/**
	 * Evento de uso de uma carta de glória.
	 *
	 * @param cartaId id da carta; obrigatório na tradução
	 */
	record UsarCartaGloria(String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	/**
	 * Evento de resolução de uma decisão pendente.
	 *
	 * @param decisaoId         id da decisão; obrigatório na tradução
	 * @param opcao             opção escolhida; obrigatória na tradução
	 * @param dadosSelecionados dados/itens selecionados, opcional
	 */
	record ResolverDecisao(String decisaoId, String opcao, List<Integer> dadosSelecionados) implements EventoJogo {

		/**
		 * Atalho para decisão sem dados selecionados.
		 *
		 * @param decisaoId id da decisão
		 * @param opcao     opção escolhida
		 */
		public ResolverDecisao(String decisaoId, String opcao) {
			this(decisaoId, opcao, List.of());
		}

		/**
		 * Normaliza {@code dadosSelecionados} nulo para lista vazia e copia
		 * defensivamente.
		 */
		public ResolverDecisao {
			dadosSelecionados = dadosSelecionados == null ? List.of() : List.copyOf(dadosSelecionados);
		}

		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_RESOLVER_DECISAO)
					.put("decisaoId", decisaoId == null ? "" : decisaoId);
			if (opcao != null && !opcao.isBlank()) {
				builder.put("opcao", opcao);
			}
			if (!dadosSelecionados.isEmpty()) {
				builder.put("dados", listaDeInteiros(dadosSelecionados));
			}
			return builder.build();
		}
	}

	/**
	 * Evento de venda de cargas no porto.
	 *
	 * @param cargas ids/tipos das cargas a vender
	 */
	record Vender(List<String> cargas) implements EventoJogo {
		public Vender {
			cargas = cargas == null ? List.of() : List.copyOf(cargas);
		}

		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
					.put("cargas", ListaApresentacao.ofStrings(cargas)).build();
		}
	}

	/**
	 * Evento de compra de cargas no porto.
	 *
	 * @param cargas ids/tipos das cargas a comprar
	 */
	record Comprar(List<String> cargas) implements EventoJogo {
		public Comprar {
			cargas = cargas == null ? List.of() : List.copyOf(cargas);
		}

		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
					.put("cargas", ListaApresentacao.ofStrings(cargas)).build();
		}
	}

	/**
	 * Evento de serviço do estaleiro.
	 *
	 * @param servico serviço solicitado; obrigatório na tradução
	 * @param navio   tipo/id de embarcação, opcional conforme o serviço
	 * @param local   local de impacto, opcional
	 * @param pontos  pontos a aplicar, opcional
	 * @param arma    arma especial, opcional (obrigatória para serviço de arma)
	 * @param operacao operação complementar, opcional
	 */
	record Estaleiro(String servico, String navio, String local, Integer pontos, String arma,
			String operacao) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
					.put("servico", servico == null ? "" : servico);
			if (navio != null && !navio.isBlank()) {
				builder.put("navio", navio);
			}
			if (local != null && !local.isBlank()) {
				builder.put("local", local);
			}
			if (pontos != null) {
				builder.put("pontos", BigDecimal.valueOf(pontos));
			}
			if (arma != null && !arma.isBlank()) {
				builder.put("arma", arma);
			}
			if (operacao != null && !operacao.isBlank()) {
				builder.put("operacao", operacao);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de recrutamento de tripulantes no porto.
	 *
	 * @param operacao    operação (testar/confirmar/cancelar ou genérica),
	 *                    opcional
	 * @param tripulantes quantidade selecionada, opcional (obrigatória para
	 *                    confirmar)
	 */
	record Recrutar(String operacao, Integer tripulantes) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR);
			if (operacao != null && !operacao.isBlank()) {
				builder.put("operacao", operacao);
			}
			if (tripulantes != null && tripulantes >= 0) {
				builder.put("tripulantes", BigDecimal.valueOf(tripulantes));
			}
			return builder.build();
		}
	}

	/**
	 * Evento de missão no porto.
	 *
	 * @param operacao operação (reivindicar/progresso/concluir ou genérica),
	 *                 opcional
	 * @param missaoId id da missão, opcional
	 */
	record Missao(String operacao, String missaoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_MISSAO);
			if (operacao != null && !operacao.isBlank()) {
				builder.put("operacao", operacao);
			}
			if (missaoId != null && !missaoId.isBlank()) {
				builder.put("missao", missaoId);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de rumor no porto.
	 *
	 * @param operacao operação (obter/investigar ou genérica), opcional
	 */
	record Rumor(String operacao) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_RUMOR);
			if (operacao != null && !operacao.isBlank()) {
				builder.put("operacao", operacao);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de contratação de especialista no porto.
	 *
	 * @param cartaId id da carta do especialista; obrigatório na tradução
	 */
	record ContratarEspecialista(String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	/**
	 * Evento de enterro de ouro no porto.
	 *
	 * @param quantidade quantidade de ouro a enterrar
	 */
	record EnterrarOuro(int quantidade) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
					.put("quantidade", BigDecimal.valueOf(quantidade)).build();
		}
	}

	/**
	 * Evento de aplicação de saque em modo resumido.
	 *
	 * @param modo modo de saque informado pela tela
	 */
	record AplicarSaque(String modo) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_APLICAR_SAQUE)
					.put("modo", modo == null ? "" : modo).build();
		}
	}

	/**
	 * Evento de aplicação de saque com seleção detalhada dos itens capturados.
	 *
	 * @param ouro            ouro selecionado
	 * @param cargas          ids/tipos de cargas selecionadas
	 * @param cartas          ids de cartas selecionadas
	 * @param rumor           indica inclusão do rumor
	 * @param armas           ids/tipos de armas selecionadas
	 * @param especialistas   ids de especialistas selecionados
	 * @param capturarNavio   indica captura da embarcação
	 */
	record AplicarSaqueSelecao(int ouro, List<String> cargas, List<String> cartas, boolean rumor,
			List<String> armas, List<String> especialistas, boolean capturarNavio) implements EventoJogo {

		/**
		 * Normaliza listas nulas para vazias e copia defensivamente.
		 */
		public AplicarSaqueSelecao {
			cargas = cargas == null ? List.of() : List.copyOf(cargas);
			cartas = cartas == null ? List.of() : List.copyOf(cartas);
			armas = armas == null ? List.of() : List.copyOf(armas);
			especialistas = especialistas == null ? List.of() : List.copyOf(especialistas);
		}

		@Override
		public ObjetoApresentacao dados() {
			// Modo fixo que identifica seleção detalhada de saque no documento.
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_APLICAR_SAQUE)
					.put("modo", "SELECAO")
					.put("ouro", BigDecimal.valueOf(ouro))
					.put("cargas", ListaApresentacao.ofStrings(cargas))
					.put("cartas", ListaApresentacao.ofStrings(cartas))
					.put("rumor", rumor)
					.put("armas", ListaApresentacao.ofStrings(armas))
					.put("especialistas", ListaApresentacao.ofStrings(especialistas))
					.put("capturarNavio", capturarNavio)
					.build();
		}
	}

	/**
	 * Evento de pagamento de perdão.
	 *
	 * @param eventoId id do evento; obrigatório na tradução
	 * @param nacao    nação credora; obrigatória e convertida para {@code Nacao}
	 */
	record PagarPerdao(String eventoId, String nacao) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PAGAR_PERDAO)
					.put("evento", eventoId == null ? "" : eventoId)
					.put("nacao", nacao == null ? "" : nacao).build();
		}
	}

	/**
	 * Evento de escolha de evento da rodada.
	 *
	 * @param eventoId id do evento; obrigatório na tradução
	 */
	record EscolherEvento(String eventoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ESCOLHER_EVENTO)
					.put("evento", eventoId == null ? "" : eventoId).build();
		}
	}

	/**
	 * Evento de escolha de embarcação na preparação.
	 *
	 * @param capitaoId id do capitão, opcional (quando ausente usa a intenção
	 *                  sem capitão)
	 * @param navio     tipo de embarcação; obrigatório na tradução
	 */
	record EscolherNavio(String capitaoId, String navio) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
					.put("acao", Preparacao.ACAO_ESCOLHER_NAVIO)
					.put("navio", navio == null ? "" : navio);
			if (capitaoId != null && !capitaoId.isBlank()) {
				builder.put("capitao", capitaoId);
			}
			return builder.build();
		}
	}

	/**
	 * Evento de escolha de capitão no draft.
	 *
	 * @param capitaoId id do capitão; obrigatório na tradução
	 */
	record EscolherCapitaoDraft(String capitaoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
					.put("capitao", capitaoId == null ? "" : capitaoId).build();
		}
	}

	/**
	 * Evento de escolha de sucessor do capitão.
	 *
	 * @param capitaoId id do sucessor; obrigatório na tradução
	 * @param navio     tipo de embarcação; obrigatório na tradução
	 */
	record EscolherSucessor(String capitaoId, String navio) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ESCOLHER_SUCESSOR)
					.put("capitao", capitaoId == null ? "" : capitaoId)
					.put("navio", navio == null ? "" : navio).build();
		}
	}

	/**
	 * Evento de adição de carta em cenário de teste.
	 *
	 * @param tipo    tipo da carta (nome de {@code TipoCarta}); obrigatório
	 * @param cartaId id da carta; obrigatório na tradução
	 */
	record AdicionarCartaTeste(String tipo, String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
					.put("tipo", tipo == null ? "" : tipo)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	/**
	 * Evento de adição de recurso em cenário de teste.
	 *
	 * @param tipo       tipo textual do recurso; obrigatório
	 * @param cartaId    id da carta associada, opcional
	 * @param quantidade quantidade a adicionar
	 */
	record AdicionarRecursoTeste(String tipo, String cartaId, int quantidade) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ADICIONAR_RECURSO_TESTE)
					.put("tipo", tipo).put("carta", cartaId)
					.put("quantidade", BigDecimal.valueOf(quantidade)).build();
		}
	}

	/**
	 * Cria um documento neutro de diagnóstico com uma única chave textual.
	 *
	 * @param chave nome da chave
	 * @param valor conteúdo textual
	 * @return objeto com a chave definida como {@link TextoApresentacao}
	 */
	static ObjetoApresentacao texto(String chave, String valor) {
		return ObjetoApresentacao.builder().put(chave, new TextoApresentacao(valor)).build();
	}
}
