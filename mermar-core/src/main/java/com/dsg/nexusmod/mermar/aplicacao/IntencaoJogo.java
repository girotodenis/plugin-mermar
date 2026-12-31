package com.dsg.nexusmod.mermar.aplicacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Fachada compatível para intenções de casos de uso do jogo. Mantém o comando
 * tipado e sua projeção neutra de JSON; nenhuma regra é decidida aqui — o
 * agregado autoritativo valida as invariantes e produz o resultado/visão.
 *
 * <p>É imutável e serve como linguagem de entrada dos casos de uso: cada
 * fábrica monta o documento JSON canônico (com os aliases aceitos pelo
 * protocolo) e o decodifica via {@link CodecComandoJogo}, de modo que o
 * comando legado ({@link #comando()}) e a intenção tipada ({@link #tipada()})
 * permanecem sempre sincronizados. Validações aqui são apenas estruturais
 * (campos obrigatórios, quantidade positiva, normalização de caixa/trim) e
 * lançam {@link IllegalArgumentException}/{@link NullPointerException}; toda
 * rejeição de regra ocorre no agregado.</p>
 */
public final class IntencaoJogo {

	private final com.dsg.nexusmod.mermar.dominio.ComandoJogo comando;
	private final ComandoJogo tipada;

	private IntencaoJogo(com.dsg.nexusmod.mermar.dominio.ComandoJogo comando) {
		this.comando = Objects.requireNonNull(comando, "comando é obrigatório");
		this.tipada = CodecComandoJogo.decodificar(comando.documento());
	}

	private IntencaoJogo(ComandoJogo tipada) {
		this.tipada = Objects.requireNonNull(tipada, "intenção é obrigatória");
		this.comando = com.dsg.nexusmod.mermar.dominio.ComandoJogo.de(
				CodecComandoJogo.codificar(tipada));
	}

	/** Envolve um comando legado já construído, decodificando sua versão tipada. */
	public static IntencaoJogo de(com.dsg.nexusmod.mermar.dominio.ComandoJogo comando) {
		return new IntencaoJogo(Objects.requireNonNull(comando, "comando é obrigatório"));
	}

	/**
	 * Cria a intenção a partir do documento JSON recebido na borda.
	 *
	 * @param documento documento de comando; não pode ser {@code null}
	 * @return intenção tipada correspondente
	 * @throws NullPointerException se {@code documento} for {@code null}
	 */
	public static IntencaoJogo deDocumento(ObjetoJson documento) {
		return new IntencaoJogo(CodecComandoJogo.decodificar(
				Objects.requireNonNull(documento, "documento do comando é obrigatório")));
	}

	/** Comando legado (documento JSON + ação) preservado para transporte. */
	public com.dsg.nexusmod.mermar.dominio.ComandoJogo comando() {
		return comando;
	}

	/** Intenção tipada usada pela fronteira do agregado. */
	public ComandoJogo tipada() {
		return tipada;
	}

	/** Documento JSON original da intenção, em cópia defensiva. */
	public ObjetoJson documento() {
		return CodecComandoJogo.codificar(tipada);
	}

	/** Nome da ação decodificada; vazio quando ausente. */
	public String acao() {
		return comando.acao().orElse("");
	}

	private static ObjetoJson.Builder base(String acao) {
		return ObjetoJson.builder().put("acao", acao);
	}

	private static void colocarLista(ObjetoJson.Builder builder, String chave, List<String> valores) {
		if (valores != null && !valores.isEmpty()) {
			builder.put(chave, ListaJson.ofStrings(valores));
		}
	}

	private static void colocarDados(ObjetoJson.Builder builder, List<Integer> dados) {
		if (dados != null && !dados.isEmpty()) {
			ListaJson lista = ListaJson.of(dados.stream()
					.map(indice -> (ValorJson) new NumeroJson(BigDecimal.valueOf(indice)))
					.toArray(ValorJson[]::new));
			builder.put("dados", lista);
		}
	}

	// Preparação, draft e sucessão
	/** Escolhe a embarcação inicial sem capitão explícito (modo secreto/lote). */
	public static IntencaoJogo escolherNavio(TipoNavio navio) {
		return escolherNavio((String) null, navio);
	}

	/**
	 * Escolhe embarcação inicial; {@code capitaoId} é opcional e, quando
	 * informado, indica o capitão do lote (modo {@code LOTE_ESCOLHA}).
	 */
	public static IntencaoJogo escolherNavio(String capitaoId, TipoNavio navio) {
		Objects.requireNonNull(navio, "embarcação é obrigatória");
		ObjetoJson.Builder builder = base(Preparacao.ACAO_ESCOLHER_NAVIO).put("navio", navio.name());
		if (capitaoId != null && !capitaoId.isBlank()) {
			builder.put("capitao", capitaoId.trim());
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de escolha de embarcação. */
	public static IntencaoJogo escolherNavio(CapitaoId capitaoId, TipoNavio navio) {
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherNavio(capitaoId.value(), navio);
	}

	/** Escolhe um capitão da mão atual do Card Drafting. */
	public static IntencaoJogo escolherCapitaoDraft(String capitaoId) {
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
				.put("capitao", capitaoId.trim()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de escolha de capitão no draft. */
	public static IntencaoJogo escolherCapitaoDraft(CapitaoId capitaoId) {
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherCapitaoDraft(capitaoId.value());
	}

	/** Escolhe capitão e embarcação de sucessão após a morte do capitão atual. */
	public static IntencaoJogo escolherSucessor(String capitaoId, TipoNavio navio) {
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		Objects.requireNonNull(navio, "embarcação é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_ESCOLHER_SUCESSOR)
				.put("capitao", capitaoId.trim()).put("navio", navio.name()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de escolha de sucessor. */
	public static IntencaoJogo escolherSucessor(CapitaoId capitaoId, TipoNavio navio) {
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherSucessor(capitaoId.value(), navio);
	}

	/** Escolhe o evento da rodada (responsável definido pelo domínio). */
	public static IntencaoJogo escolherEvento(String eventoId) {
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_ESCOLHER_EVENTO)
				.put("evento", eventoId.trim()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de escolha de evento. */
	public static IntencaoJogo escolherEvento(EventoId eventoId) {
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return escolherEvento(eventoId.value());
	}

	/** Ação de modo teste: adiciona carta ao inventário do próprio jogador. */
	public static IntencaoJogo adicionarCartaTeste(TipoCarta tipo, String cartaId) {
		Objects.requireNonNull(tipo, "tipo é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_ADICIONAR_CARTA_TESTE)
				.put("tipo", tipo.name()).put("carta", cartaId.trim()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de carta de teste. */
	public static IntencaoJogo adicionarCartaTeste(TipoCarta tipo, CartaId cartaId) {
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return adicionarCartaTeste(tipo, cartaId.value());
	}

	/** Ação de modo teste: adiciona recurso (ouro/cartas/etc.) ao próprio jogador. */
	public static IntencaoJogo adicionarRecursoTeste(String tipo, String cartaId, int quantidade) {
		Objects.requireNonNull(tipo, "tipo é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_ADICIONAR_RECURSO_TESTE)
				.put("tipo", tipo).put("carta", cartaId)
				.put("quantidade", BigDecimal.valueOf(quantidade)).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de recurso de teste. */
	public static IntencaoJogo adicionarRecursoTeste(String tipo, CartaId cartaId, int quantidade) {
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return adicionarRecursoTeste(tipo, cartaId.value(), quantidade);
	}

	/** Adiciona carta ao inventário de outro jogador (somente anfitrião no modo teste). */
	public static IntencaoJogo adicionarCartaTeste(String jogadorAlvo, TipoCarta tipo, String cartaId) {
		IntencaoJogo base = adicionarCartaTeste(tipo, cartaId);
		if (jogadorAlvo == null || jogadorAlvo.isBlank()) {
			return base;
		}
		return base.comTexto("jogador", jogadorAlvo.trim());
	}

	/** Sobrecarga tipada (D-022) da fábrica de carta de teste para outro jogador. */
	/**
	 * Sobrecarga de {@link #adicionarCartaTeste(String, TipoCarta, String)}
	 * com identidade tipada do jogador alvo.
	 */
	public static IntencaoJogo adicionarCartaTeste(JogadorId jogadorAlvo, TipoCarta tipo, CartaId cartaId) {
		Objects.requireNonNull(jogadorAlvo, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return adicionarCartaTeste(jogadorAlvo.value(), tipo, cartaId.value());
	}

	// Decisões, turno, movimento e encerramento
	/** Confirma o resumo de início de turno (identificador opcional para o domínio validar). */
	public static IntencaoJogo confirmarResumo(String resumoId) {
		ObjetoJson.Builder builder = base(Partida.ACAO_CONFIRMAR_RESUMO);
		if (resumoId != null && !resumoId.isBlank()) {
			builder.put("resumoId", resumoId.trim());
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Confirma o feedback de evento (rolagem/dano) exibido a todos. */
	public static IntencaoJogo confirmarFeedback(String feedbackId) {
		ObjetoJson.Builder builder = base(Partida.ACAO_CONFIRMAR_FEEDBACK);
		if (feedbackId != null && !feedbackId.isBlank()) {
			builder.put("feedbackId", feedbackId.trim());
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Confirma o relatório final de uma batalha antes de continuar o turno. */
	public static IntencaoJogo confirmarRelatorioBatalha() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(
				base(Partida.ACAO_CONFIRMAR_RELATORIO_BATALHA).build()));
	}

	/** Resolve a decisão pendente sem dados adicionais de seleção. */
	public static IntencaoJogo resolverDecisao(String decisaoId, String opcao) {
		return resolverDecisao(decisaoId, opcao, List.of());
	}

	/**
	 * Resolve a decisão pendente; {@code dados} carrega índices de dados
	 * escolhidos (rolagens) quando a decisão exige seleção.
	 */
	public static IntencaoJogo resolverDecisao(String decisaoId, String opcao, List<Integer> dados) {
		Objects.requireNonNull(decisaoId, "decisão é obrigatória");
		ObjetoJson.Builder builder = base(Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisaoId.trim());
		if (opcao != null && !opcao.isBlank()) {
			builder.put("opcao", opcao.trim());
		}
		colocarDados(builder, dados);
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de resolução de decisão. */
	public static IntencaoJogo resolverDecisao(DecisaoId decisaoId, String opcao) {
		return resolverDecisao(decisaoId, opcao, List.of());
	}

	/** Sobrecarga tipada (D-022) da fábrica de resolução de decisão. */
	public static IntencaoJogo resolverDecisao(DecisaoId decisaoId, String opcao, List<Integer> dados) {
		Objects.requireNonNull(decisaoId, "decisão é obrigatória");
		return resolverDecisao(decisaoId.value(), opcao, dados);
	}

	/** Movimenta para uma zona sem porto (campo {@code porto} vazio). */
	public static IntencaoJogo mover(String zonaId) {
		return mover(zonaId, null);
	}

	/**
	 * Movimenta para a zona/porto de destino; {@code portoId} vazio indica
	 * apenas zona marítima.
	 *
	 * @throws IllegalArgumentException se {@code zonaId} for vazio
	 */
	public static IntencaoJogo mover(String zonaId, String portoId) {
		if (zonaId == null || zonaId.isBlank()) {
			throw new IllegalArgumentException("Zona de destino é obrigatória");
		}
		ObjetoJson.Builder builder = base(Partida.ACAO_MOVER).put("zona", zonaId.trim())
				.put("porto", portoId == null ? "" : portoId.trim());
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de movimento. */
	public static IntencaoJogo mover(ZonaId zonaId) {
		Objects.requireNonNull(zonaId, "zona é obrigatória");
		return mover(zonaId.value(), null);
	}

	/** Sobrecarga tipada (D-022) da fábrica de movimento com porto opcional. */
	public static IntencaoJogo mover(ZonaId zonaId, PortoId portoId) {
		Objects.requireNonNull(zonaId, "zona é obrigatória");
		return mover(zonaId.value(), portoId == null ? null : portoId.value());
	}

	/** Rastreia um alvo (ou nada, quando {@code alvo} ausente). */
	public static IntencaoJogo rastrear(String alvo) {
		ObjetoJson.Builder builder = base(Partida.ACAO_RASTREAR);
		if (alvo != null && !alvo.isBlank()) {
			builder.put("alvo", alvo.trim());
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/**
	 * Investiga um rumor reutilizando a ação {@code RASTREAR} com a flag
	 * {@code investigarRumor=true}; o identificador do rumor é opcional.
	 */
	public static IntencaoJogo investigarRumor(String rumorId) {
		ObjetoJson.Builder builder = base(Partida.ACAO_RASTREAR).put("investigarRumor", true);
		if (rumorId != null && !rumorId.isBlank()) {
			builder.put("rumor", rumorId.trim());
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Encerra a ação do jogador no turno (sem consumir ativos). */
	public static IntencaoJogo passar() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PASSAR).build()));
	}

	/** Usa uma carta de glória da mão do jogador. */
	public static IntencaoJogo usarCartaGloria(String cartaId) {
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", cartaId.trim()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de uso de carta de glória. */
	public static IntencaoJogo usarCartaGloria(CartaId cartaId) {
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return usarCartaGloria(cartaId.value());
	}

	/** Aposenta o capitão atual (dispara sucessão/saída conforme regra). */
	public static IntencaoJogo aposentar() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_APOSENTAR).build()));
	}

	/** Declara vitória; o domínio valida a condição/meta declarada. */
	public static IntencaoJogo declararVitoria() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_DECLARAR_VITORIA).build()));
	}

	/** Aplica saque com modo pré-definido (vazio vira {@code TUDO}). */
	public static IntencaoJogo aplicarSaque(String modo) {
		String modoLimpo = modo == null || modo.isBlank() ? "TUDO"
				: modo.trim().toUpperCase(Locale.ROOT);
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_APLICAR_SAQUE)
				.put("modo", modoLimpo).build()));
	}

	/** Saque com seleção explícita de itens usando valor tipado de ouro (D-022). */
	public static IntencaoJogo aplicarSaque(String modo, Ouro ouro, List<String> cargas, List<String> cartas,
			boolean rumor, List<String> armas, List<String> especialistas, boolean capturarNavio) {
		Objects.requireNonNull(ouro, "ouro é obrigatório");
		return aplicarSaque(modo, ouro.value(), cargas, cartas, rumor, armas, especialistas, capturarNavio);
	}

	/**
	 * Saque com seleção explícita de itens; modo vazio assume {@code SELECAO}.
	 * Ouro negativo é normalizado para zero; listas vazias são omitidas.
	 */
	public static IntencaoJogo aplicarSaque(String modo, int ouro, List<String> cargas, List<String> cartas,
			boolean rumor, List<String> armas, List<String> especialistas, boolean capturarNavio) {
		ObjetoJson.Builder builder = base(Partida.ACAO_APLICAR_SAQUE)
				.put("modo", modo == null || modo.isBlank() ? "SELECAO" : modo.trim().toUpperCase(Locale.ROOT));
		builder.put("ouro", BigDecimal.valueOf(Math.max(0, ouro)));
		colocarLista(builder, "cargas", cargas);
		colocarLista(builder, "cartas", cartas);
		builder.put("rumor", rumor);
		colocarLista(builder, "armas", armas);
		colocarLista(builder, "especialistas", especialistas);
		builder.put("capturarNavio", capturarNavio);
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Paga perdão (clemência) para a nação indicada no evento ativo. */
	public static IntencaoJogo pagarPerdao(String eventoId, Nacao nacao) {
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		Objects.requireNonNull(nacao, "nação é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PAGAR_PERDAO)
				.put("evento", eventoId.trim()).put("nacao", nacao.name()).build()));
	}

	/** Sobrecarga tipada (D-022) da fábrica de pagamento de perdão. */
	public static IntencaoJogo pagarPerdao(EventoId eventoId, Nacao nacao) {
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return pagarPerdao(eventoId.value(), nacao);
	}

	/**
	 * Enterra ouro no porto atual.
	 *
	 * @throws IllegalArgumentException se a quantidade não for positiva
	 */
	public static IntencaoJogo enterrarOuro(int quantidade) {
		if (quantidade <= 0) {
			throw new IllegalArgumentException("Quantidade a enterrar deve ser positiva");
		}
		return acaoPorto(AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.com("quantidade", new NumeroJson(BigDecimal.valueOf(quantidade)));
	}

	/** Sobrecarga tipada (D-022) da fábrica de enterro de ouro. */
	public static IntencaoJogo enterrarOuro(Ouro quantidade) {
		Objects.requireNonNull(quantidade, "quantidade é obrigatória");
		return enterrarOuro(quantidade.value());
	}

	// Porto, comércio, estaleiro, rumores e missões
	/** Abre a ação de porto sem atividade definida (consulta inicial). */
	public static IntencaoJogo abrirAcaoPorto() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO).build()));
	}

	/** Atividade genérica de porto (caixa normalizada para maiúsculas). */
	public static IntencaoJogo acaoPorto(String atividade) {
		Objects.requireNonNull(atividade, "atividade é obrigatória");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", atividade.trim().toUpperCase(Locale.ROOT)).build()));
	}

	/** Vende as cargas listadas no porto atual. */
	public static IntencaoJogo vender(List<String> cargas) {
		Objects.requireNonNull(cargas, "cargas são obrigatórias");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(cargas)).build()));
	}

	/** Consulta a oferta de compra (atividade COMPRAR sem {@code cargas}). */
	public static IntencaoJogo consultarOfertaCompra() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR).build()));
	}

	/** Confirma a compra das cargas ofertadas (presença de {@code cargas} distingue da consulta). */
	public static IntencaoJogo comprar(List<String> cargas) {
		Objects.requireNonNull(cargas, "cargas são obrigatórias");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.ofStrings(cargas)).build()));
	}

	/** Compra uma embarcação no estaleiro. */
	public static IntencaoJogo comprarNavio(TipoNavio tipo) {
		Objects.requireNonNull(tipo, "navio é obrigatório");
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name()).build()));
	}

	/**
	 * Reparo pontual de um local de impacto.
	 *
	 * @throws IllegalArgumentException se {@code pontos} não for positivo
	 */
	public static IntencaoJogo reparar(LocalImpacto local, int pontos) {
		Objects.requireNonNull(local, "local é obrigatório");
		if (pontos <= 0) {
			throw new IllegalArgumentException("Pontos a reparar devem ser positivos");
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local.name())
				.put("pontos", BigDecimal.valueOf(pontos)).build()));
	}

	/** Reparo completo (serviço REPARAR sem {@code local}). */
	public static IntencaoJogo reparoCompleto() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR).build()));
	}

	/** Compra a modificação revelada pelo porto atual. */
	public static IntencaoJogo comprarModificacao() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO).build()));
	}

	/** Reativa casco destruído (quando permitido pelo estaleiro). */
	public static IntencaoJogo reativarCasco() {
		return new IntencaoJogo(CodecComandoJogo.decodificar(base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REATIVAR_CASCO).build()));
	}

	/** Operação sobre arma especial (compra/instalação/etc., conforme {@code operacao}). */
	public static IntencaoJogo armaEspecial(String operacao, String armaId) {
		Objects.requireNonNull(armaId, "arma é obrigatória");
		ObjetoJson.Builder builder = base(Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
				.put("arma", armaId.trim());
		if (operacao != null && !operacao.isBlank()) {
			builder.put("operacao", operacao.trim().toUpperCase(Locale.ROOT));
		}
		return new IntencaoJogo(CodecComandoJogo.decodificar(builder.build()));
	}

	/** Testa (pré-visualiza) o recrutamento antes de confirmar. */
	public static IntencaoJogo recrutarTestar() {
		return acaoPorto(AcaoPorto.ATIVIDADE_RECRUTAR).comTexto("operacao", AcaoPorto.RECRUTAMENTO_TESTAR);
	}

	/**
	 * Confirma o recrutamento de tripulantes.
	 *
	 * @throws IllegalArgumentException se {@code tripulantes} for negativo
	 */
	public static IntencaoJogo recrutarConfirmar(int tripulantes) {
		if (tripulantes < 0) {
			throw new IllegalArgumentException("Tripulantes não podem ser negativos");
		}
		return acaoPorto(AcaoPorto.ATIVIDADE_RECRUTAR)
				.comTexto("operacao", AcaoPorto.RECRUTAMENTO_CONFIRMAR)
				.com("tripulantes", new NumeroJson(BigDecimal.valueOf(tripulantes)));
	}

	/** Cancela o recrutamento em andamento. */
	public static IntencaoJogo recrutarCancelar() {
		return acaoPorto(AcaoPorto.ATIVIDADE_RECRUTAR)
				.comTexto("operacao", AcaoPorto.RECRUTAMENTO_CANCELAR);
	}

	/** Obtém um rumor pagando o custo vigente no porto. */
	public static IntencaoJogo obterRumor() {
		return acaoPorto(AcaoPorto.ATIVIDADE_RUMOR).comTexto("operacao", "OBTER");
	}

	/** Investiga rumor disponível no porto (operação INVESTIGAR). */
	public static IntencaoJogo investigarRumorNoPorto() {
		return acaoPorto(AcaoPorto.ATIVIDADE_RUMOR).comTexto("operacao", "INVESTIGAR");
	}

	/** Investiga rumor diretamente pela atividade dedicada. */
	public static IntencaoJogo investigarRumorDireto() {
		return acaoPorto(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
	}

	/** Reivindica uma missão disponível no porto. */
	public static IntencaoJogo reivindicarMissao(String missaoId) {
		return acaoPorto(AcaoPorto.ATIVIDADE_MISSAO)
				.comTexto("operacao", "REIVINDICAR")
				.comTexto("missao", Objects.requireNonNull(missaoId, "missão é obrigatória"));
	}

	/** Registra progresso de missão em andamento. */
	public static IntencaoJogo progressoMissao(String missaoId) {
		return acaoPorto(AcaoPorto.ATIVIDADE_MISSAO)
				.comTexto("operacao", "PROGRESSO")
				.comTexto("missao", Objects.requireNonNull(missaoId, "missão é obrigatória"));
	}

	/** Conclui uma missão em andamento. */
	public static IntencaoJogo concluirMissao(String missaoId) {
		return acaoPorto(AcaoPorto.ATIVIDADE_MISSAO)
				.comTexto("operacao", "CONCLUIR")
				.comTexto("missao", Objects.requireNonNull(missaoId, "missão é obrigatória"));
	}

	/** Contrata um especialista a partir da carta informada. */
	public static IntencaoJogo contratarEspecialista(String cartaId) {
		return acaoPorto(AcaoPorto.ATIVIDADE_ESPECIALISTA)
				.comTexto("carta", Objects.requireNonNull(cartaId, "carta é obrigatória"));
	}

	/** Sobrecarga tipada (D-022) da fábrica de contratação de especialista. */
	public static IntencaoJogo contratarEspecialista(CartaId cartaId) {
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return contratarEspecialista(cartaId.value());
	}

	/** Alias de {@link #enterrarOuro(int)} para a ação no porto. */
	public static IntencaoJogo enterrarOuroNoPorto(int quantidade) {
		return enterrarOuro(quantidade);
	}

	/** Retorna cópia imutável da intenção acrescentando campo textual. */
	public IntencaoJogo comTexto(String chave, String valor) {
		return new IntencaoJogo(comando.comTexto(chave, valor));
	}

	/** Retorna cópia imutável da intenção acrescentando campo JSON tipado. */
	public IntencaoJogo com(String chave, ValorJson valor) {
		return new IntencaoJogo(comando.com(chave, valor));
	}

	/** Retorna cópia imutável da intenção com a atividade de porto ajustada. */
	public IntencaoJogo comAtividade(String atividade) {
		return new IntencaoJogo(comando.comAtividade(atividade));
	}

	@Override
	public String toString() {
		return comando.documento().toString();
	}
}
