package com.dsg.nexusmod.mermar.dominio.testes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.EncerramentoImediato;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rodada;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Harness explícito do modo teste: concentra permissão, validação, efeitos e
 * registro dos comandos de teste (escolha manual de evento, adicionar carta e
 * adicionar recurso ao inventário). Produz os mesmos resultados JSON, eventos,
 * mensagens e rejeições do agregado, sem exigir o modo teste nas regras de
 * produção.
 *
 * <p>A mutação do estado continua em {@code Partida} (D-008), acessada pela
 * {@link PortaModoTeste} implementada pelo agregado.</p>
 */
public final class HarnessModoTeste {

	private final ModoTeste modoTeste;
	private final PortaModoTeste porta;

	/**
	 * Cria o harness ligado à política de modo teste e à porta do agregado.
	 *
	 * @param modoTeste política explícita do modo teste, obrigatória
	 * @param porta ponte de leitura/mutação do agregado, obrigatória
	 * @throws NullPointerException se algum argumento for nulo
	 */
	public HarnessModoTeste(ModoTeste modoTeste, PortaModoTeste porta) {
		this.modoTeste = Objects.requireNonNull(modoTeste, "modo teste é obrigatório");
		this.porta = Objects.requireNonNull(porta, "porta do modo teste é obrigatória");
	}

	/**
	 * Indica se o modo teste está ativo.
	 *
	 * @return {@code true} quando as ações de teste são permitidas
	 */
	public boolean ativo() {
		return modoTeste.ativo();
	}

	/**
	 * Liga ou desliga o modo teste.
	 *
	 * @param ativo novo estado do flag
	 */
	public void definir(boolean ativo) {
		modoTeste.definir(ativo);
	}

	/**
	 * Prepara a seleção manual do evento da rodada quando a escolha manual está
	 * habilitada (seleção manual de capitães ativa); sem carta disponível,
	 * registra a etapa e encerra a partida pelo motivo já usado em produção.
	 *
	 * @return {@code true} quando a escolha manual foi tratada (seleção
	 *         publicada ou partida encerrada por falta de evento); {@code false}
	 *         quando a seleção manual de capitães está desativa e o fluxo
	 *         normal de compra do evento deve seguir
	 */
	public boolean prepararSelecaoEvento(Rodada nova) {
		if (!porta.selecaoManualCapitaes()) {
			return false;
		}
		List<Carta> disponiveis = porta.cartasEventoDisponiveis();
		if (disponiveis.isEmpty()) {
			if (porta.rebaralharEventosAoEsgotar()) {
				porta.recomporEventosDescartados();
				disponiveis = porta.cartasEventoDisponiveis();
			}
		}
		if (disponiveis.isEmpty()) {
			// Baralho de evento esgotado: mantém a etapa "sem_carta" e encerra a
			// partida pelo mesmo motivo do fluxo normal.
			nova.registrarEtapa(Rodada.Etapa.COMPRAR_EVENTO, "sem_carta");
			porta.finalizarPorEncerramentoImediato(EncerramentoImediato.MOTIVO_SEM_EVENTO);
			return true;
		}
		porta.definirSelecaoEventoPendente(disponiveis);
		return true;
	}

	/**
	 * Executa o comando de escolha manual do evento da rodada. Exige modo teste
	 * ativo, autoria do anfitrião, seleção pendente e que a carta escolhida
	 * (campo {@code evento}, com alias {@code carta}) ainda esteja disponível;
	 * inicia o evento e registra evento, mensagem/resultado JSON e nova versão.
	 *
	 * @param jogadorId jogador autor do comando
	 * @param sequencia sequência do comando no diário
	 * @param comando documento JSON com o evento escolhido
	 * @return documento JSON de resultado do comando
	 * @throws RegraJogoException quando o modo está inativo, o autor não é o
	 *                             anfitrião, não há seleção pendente ou a carta
	 *                             é inválida/indisponível
	 */
	public ObjetoJson escolherEvento(String jogadorId, long sequencia, ObjetoJson comando) {
		modoTeste.exigirAtivo(() -> porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
				"A escolha manual de evento só está disponível no modo teste"));
		if (!jogadorId.equals(porta.anfitriaoId())) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.NAO_ANFITRIAO,
					"Somente o anfitrião escolhe o evento no modo teste");
		}
		if (porta.selecaoEventoPendente().isEmpty() || !porta.rodadaAguardandoEvento()) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Não há seleção de evento pendente");
		}
		String eventoId = textoObrigatorio(comando, "evento");
		if (eventoId == null) {
			// Alias histórico aceito pela borda: "carta" quando "evento" está ausente.
			eventoId = textoObrigatorio(comando, "carta");
		}
		if (eventoId == null) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Informe o evento escolhido no campo 'evento'");
		}
		String escolhido = eventoId;
		boolean disponivel = porta.selecaoEventoPendente().stream()
				.anyMatch(carta -> carta.id().equals(escolhido));
		if (!disponivel) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Evento indisponível ou já utilizado: " + escolhido);
		}
		Optional<Carta> retirada = porta.retirarCartaEvento(escolhido);
		if (retirada.isEmpty()) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Evento não está mais disponível: " + escolhido);
		}
		porta.definirSelecaoEventoPendente(List.of());
		Carta cartaEvento = retirada.get();
		porta.iniciarEventoDaRodada(cartaEvento);
		String detalhe = "Evento escolhido no modo teste: " + cartaEvento.id();
		porta.registrarEvento(sequencia, jogadorId, AcoesModoTeste.ESCOLHER_EVENTO, detalhe);
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", AcoesModoTeste.ESCOLHER_EVENTO)
				.put("aplicado", true)
				.put("evento", cartaEvento.id())
				.put("detalhe", detalhe)
				.put("rodada", BigDecimal.valueOf(porta.rodadaNumero()))
				.put("jogadorAtivo", porta.jogadorAtivo())
				.put("acoesRestantes", BigDecimal.valueOf(porta.acoesRestantes()))
				.build();
		porta.registrarResultado(jogadorId, sequencia, resultado);
		porta.incrementarVersao();
		return resultado;
	}

	/**
	 * Executa o comando de adicionar recurso ao inventário do jogador. Exige
	 * modo teste ativo e partida em andamento; aceita {@code tipo=OURO} com
	 * {@code quantidade} positiva e sem estouro, ou {@code tipo=CARGA} com
	 * {@code carta} disponível e espaço livre no porão (senão
	 * {@code COMPRA_INVALIDA}). Registra evento, mensagem privada, resultado JSON
	 * e nova versão.
	 *
	 * @param jogadorId jogador autor/destinatário do recurso
	 * @param sequencia sequência do comando no diário
	 * @param comando documento JSON com {@code tipo} e demais campos
	 * @return documento JSON de resultado do comando
	 * @throws RegraJogoException quando o modo está inativo, sem partida em
	 *                             andamento, tipo inválido, quantidade inválida,
	 *                             porão sem espaço ou carta indisponível
	 */
	public ObjetoJson adicionarRecurso(String jogadorId, long sequencia, ObjetoJson comando) {
		modoTeste.exigirAtivo(() -> porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
				"Adicionar recursos só está disponível no modo teste"));
		if (!porta.partidaEmAndamento()) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Adicionar recursos exige uma partida em andamento");
		}
		String tipo = textoObrigatorio(comando, "tipo");
		String detalhe;
		if ("OURO".equals(tipo)) {
			int quantidade;
			try {
				// intValueExact + saldo > 0 + addExact: rejeita fração, zero/negativo e
				// estouro de int como comando inválido, sem alterar o saldo.
				quantidade = comando.getNumber("quantidade").orElse(BigDecimal.ZERO).intValueExact();
				if (quantidade <= 0) {
					throw new ArithmeticException();
				}
				int total = Math.addExact(porta.ouroDe(jogadorId), quantidade);
				porta.definirOuro(jogadorId, total);
			} catch (ArithmeticException e) {
				throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Informe uma quantidade válida de ouro");
			}
			detalhe = quantidade + " ouro(s) adicionado(s) ao inventário (modo teste)";
		} else if ("CARGA".equals(tipo)) {
			String cartaId = textoObrigatorio(comando, "carta");
			if (porta.cargaDe(jogadorId).size() >= porta.capacidadeDeCarga(jogadorId)) {
				throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Sem espaço livre no porão");
			}
			Carta carta = porta.retirarCartaCargaDisponivel(cartaId).orElseThrow(
					() -> porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
							"Carta de carga indisponível: " + cartaId));
			porta.adicionarCarga(jogadorId, new Carga(carta.id(), porta.mercadoriaDaCargaId(carta.id())));
			detalhe = "Carga adicionada ao inventário (modo teste): " + carta.id();
		} else {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de recurso inválido: " + tipo);
		}
		porta.registrarEvento(sequencia, jogadorId, AcoesModoTeste.ADICIONAR_RECURSO_TESTE,
				"Recurso adicionado ao inventário (modo teste)");
		porta.registrarMensagemPrivada(jogadorId, detalhe);
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", AcoesModoTeste.ADICIONAR_RECURSO_TESTE)
				.put("aplicado", true)
				.put("tipo", tipo)
				.put("detalhe", detalhe)
				.build();
		porta.registrarResultado(jogadorId, sequencia, resultado);
		porta.incrementarVersao();
		return resultado;
	}

	/**
	 * Executa o comando de adicionar carta ao inventário de um jogador. Exige
	 * modo teste ativo, partida em andamento e tipo restrito a {@code MISSAO},
	 * {@code GLORIA} ou {@code RUMOR}; a carta (campo {@code carta}, alias
	 * {@code cartaId}) precisa existir no catálogo e o alvo (campo {@code jogador},
	 * padrão é o autor) precisa pertencer à partida. Somente o anfitrião pode
	 * adicionar cartas ao inventário de outro jogador; glória repetida é rejeitada
	 * com {@code COMANDO_INVALIDO} e rumor repetido com {@code RUMOR_INVALIDO}.
	 * Registra evento, mensagem privada para o alvo, resultado JSON e nova versão.
	 *
	 * @param jogadorId jogador autor do comando
	 * @param sequencia sequência do comando no diário
	 * @param comando documento JSON com {@code tipo}, carta e alvo opcional
	 * @return documento JSON de resultado do comando
	 * @throws RegraJogoException quando o modo está inativo, sem partida em
	 *                             andamento, tipo/carta inválidos, autor sem
	 *                             permissão para o alvo ou carta repetida
	 */
	public ObjetoJson adicionarCarta(String jogadorId, long sequencia, ObjetoJson comando) {
		modoTeste.exigirAtivo(() -> porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
				"Adicionar cartas ao inventário só está disponível no modo teste"));
		if (!porta.partidaEmAndamento()) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Adicionar cartas no modo teste exige uma partida em andamento");
		}
		String tipoTexto = textoObrigatorio(comando, "tipo");
		TipoCarta tipo;
		try {
			tipo = TipoCarta.valueOf(tipoTexto == null ? "" : tipoTexto.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de carta inválido para o modo teste: " + tipoTexto);
		}
		// Apenas categorias de inventário do jogador; carga/evento/modificação/navio
		// não podem ser adicionadas por este comando.
		if (tipo != TipoCarta.MISSAO && tipo != TipoCarta.GLORIA && tipo != TipoCarta.RUMOR) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de carta não permitido no modo teste: " + tipo.name());
		}
		String cartaId = textoObrigatorio(comando, "carta");
		if (cartaId == null) {
			// Alias aceito pela borda: "cartaId" quando "carta" está ausente.
			cartaId = textoObrigatorio(comando, "cartaId");
		}
		if (cartaId == null) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe a carta no campo 'carta'");
		}
		String alvo = textoObrigatorio(comando, "jogador");
		if (alvo == null) {
			alvo = jogadorId;
		}
		porta.validarJogador(alvo);
		if (!alvo.equals(jogadorId) && !jogadorId.equals(porta.anfitriaoId())) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.NAO_ANFITRIAO,
					"Somente o anfitrião pode adicionar cartas ao inventário de outro jogador");
		}
		Carta carta = porta.cartaDoCatalogo(tipo, cartaId).orElse(null);
		if (carta == null) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Carta não encontrada no catálogo: " + cartaId);
		}
		String idCarta = cartaId;
		String alvoFinal = alvo;
		if (tipo == TipoCarta.GLORIA
				&& porta.cartasGloria(alvoFinal).stream().anyMatch(item -> item.id().equals(idCarta))) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Carta de glória já está no inventário de " + alvoFinal + ": " + idCarta);
		}
		if (tipo == TipoCarta.RUMOR && porta.rumoresSecretos(alvoFinal).stream()
				.anyMatch(rumor -> rumor.id().equals(idCarta))) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
					"Rumor já está no inventário de " + alvoFinal + ": " + idCarta);
		}
		String detalhe = switch (tipo) {
			case MISSAO -> porta.adicionarCartaMissaoTeste(alvo, carta);
			case GLORIA -> porta.adicionarCartaGloriaTeste(alvo, carta);
			case RUMOR -> porta.adicionarCartaRumorTeste(alvo, carta);
			default -> throw new IllegalStateException("Tipo inesperado: " + tipo);
		};
		porta.registrarEvento(sequencia, jogadorId, AcoesModoTeste.ADICIONAR_CARTA_TESTE, detalhe);
		porta.registrarMensagemPrivada(alvo, detalhe);
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", AcoesModoTeste.ADICIONAR_CARTA_TESTE)
				.put("aplicado", true)
				.put("tipo", tipo.name())
				.put("carta", carta.id())
				.put("jogadorAlvo", alvo)
				.put("detalhe", detalhe)
				.put("rodada", BigDecimal.valueOf(porta.rodadaNumero()))
				.put("jogadorAtivo", porta.jogadorAtivo())
				.put("acoesRestantes", BigDecimal.valueOf(porta.acoesRestantes()))
				.build();
		porta.registrarResultado(jogadorId, sequencia, resultado);
		porta.incrementarVersao();
		return resultado;
	}

	// Leitura tolerante de campo textual obrigatório: documento nulo, ausência,
	// tipo divergente, texto em branco ou só espaços devolvem null.
	private static String textoObrigatorio(ObjetoJson objeto, String chave) {
		if (objeto == null) {
			return null;
		}
		return objeto.getString(chave).map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
	}
}
