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

	public HarnessModoTeste(ModoTeste modoTeste, PortaModoTeste porta) {
		this.modoTeste = Objects.requireNonNull(modoTeste, "modo teste é obrigatório");
		this.porta = Objects.requireNonNull(porta, "porta do modo teste é obrigatória");
	}

	public boolean ativo() {
		return modoTeste.ativo();
	}

	public void definir(boolean ativo) {
		modoTeste.definir(ativo);
	}

	/**
	 * Prepara a seleção manual do evento da rodada; sem carta disponível,
	 * registra a etapa e encerra a partida pelo motivo já usado em produção.
	 */
	public void prepararSelecaoEvento(Rodada nova) {
		List<Carta> disponiveis = porta.cartasEventoDisponiveis();
		if (disponiveis.isEmpty()) {
			nova.registrarEtapa(Rodada.Etapa.COMPRAR_EVENTO, "sem_carta");
			porta.finalizarPorEncerramentoImediato(EncerramentoImediato.MOTIVO_SEM_EVENTO);
			return;
		}
		porta.definirSelecaoEventoPendente(disponiveis);
	}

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
		if (tipo != TipoCarta.MISSAO && tipo != TipoCarta.GLORIA && tipo != TipoCarta.RUMOR) {
			throw porta.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de carta não permitido no modo teste: " + tipo.name());
		}
		String cartaId = textoObrigatorio(comando, "carta");
		if (cartaId == null) {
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

	private static String textoObrigatorio(ObjetoJson objeto, String chave) {
		if (objeto == null) {
			return null;
		}
		return objeto.getString(chave).map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
	}
}
