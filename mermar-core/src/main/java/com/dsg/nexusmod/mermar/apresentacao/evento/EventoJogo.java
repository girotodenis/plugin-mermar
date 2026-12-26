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

	default Optional<String> getString(String chave) {
		return dados().getString(chave);
	}

	default Optional<Boolean> getBoolean(String chave) {
		return dados().getBoolean(chave);
	}

	default Optional<BigDecimal> getNumber(String chave) {
		return dados().getNumber(chave);
	}

	default Optional<ObjetoApresentacao> getObject(String chave) {
		return dados().getObject(chave);
	}

	default Optional<ListaApresentacao> getArray(String chave) {
		return dados().getArray(chave);
	}

	default ValorApresentacao get(String chave) {
		return dados().get(chave);
	}

	default boolean contains(String chave) {
		return dados().contains(chave);
	}

	default boolean isEmpty() {
		return dados().isEmpty();
	}

	default java.util.Set<String> keys() {
		return dados().keys();
	}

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

	record Passar() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PASSAR).build();
		}
	}

	record DeclararVitoria() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_DECLARAR_VITORIA).build();
		}
	}

	record Aposentar() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_APOSENTAR).build();
		}
	}

	record AbrirAcaoPorto() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO).build();
		}
	}

	record ConsultarCompra() implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR).build();
		}
	}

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

	record UsarCartaGloria(String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	record ResolverDecisao(String decisaoId, String opcao, List<Integer> dadosSelecionados) implements EventoJogo {

		public ResolverDecisao(String decisaoId, String opcao) {
			this(decisaoId, opcao, List.of());
		}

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

	record ContratarEspecialista(String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	record EnterrarOuro(int quantidade) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
					.put("quantidade", BigDecimal.valueOf(quantidade)).build();
		}
	}

	record AplicarSaque(String modo) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_APLICAR_SAQUE)
					.put("modo", modo == null ? "" : modo).build();
		}
	}

	record AplicarSaqueSelecao(int ouro, List<String> cargas, List<String> cartas, boolean rumor,
			List<String> armas, List<String> especialistas, boolean capturarNavio) implements EventoJogo {

		public AplicarSaqueSelecao {
			cargas = cargas == null ? List.of() : List.copyOf(cargas);
			cartas = cartas == null ? List.of() : List.copyOf(cartas);
			armas = armas == null ? List.of() : List.copyOf(armas);
			especialistas = especialistas == null ? List.of() : List.copyOf(especialistas);
		}

		@Override
		public ObjetoApresentacao dados() {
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

	record PagarPerdao(String eventoId, String nacao) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_PAGAR_PERDAO)
					.put("evento", eventoId == null ? "" : eventoId)
					.put("nacao", nacao == null ? "" : nacao).build();
		}
	}

	record EscolherEvento(String eventoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ESCOLHER_EVENTO)
					.put("evento", eventoId == null ? "" : eventoId).build();
		}
	}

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

	record EscolherCapitaoDraft(String capitaoId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
					.put("capitao", capitaoId == null ? "" : capitaoId).build();
		}
	}

	record EscolherSucessor(String capitaoId, String navio) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ESCOLHER_SUCESSOR)
					.put("capitao", capitaoId == null ? "" : capitaoId)
					.put("navio", navio == null ? "" : navio).build();
		}
	}

	record AdicionarCartaTeste(String tipo, String cartaId) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ADICIONAR_CARTA_TESTE)
					.put("tipo", tipo == null ? "" : tipo)
					.put("carta", cartaId == null ? "" : cartaId).build();
		}
	}

	record AdicionarRecursoTeste(String tipo, String cartaId, int quantidade) implements EventoJogo {
		@Override
		public ObjetoApresentacao dados() {
			return ObjetoApresentacao.builder().put("acao", Partida.ACAO_ADICIONAR_RECURSO_TESTE)
					.put("tipo", tipo).put("carta", cartaId)
					.put("quantidade", BigDecimal.valueOf(quantidade)).build();
		}
	}

	static ObjetoApresentacao texto(String chave, String valor) {
		return ObjetoApresentacao.builder().put(chave, new TextoApresentacao(valor)).build();
	}
}
