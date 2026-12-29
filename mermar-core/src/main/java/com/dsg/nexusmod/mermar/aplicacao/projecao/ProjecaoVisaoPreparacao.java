package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.NaviosIniciais;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Preparacao.Fase;
import com.dsg.nexusmod.mermar.dominio.Preparacao.PosicaoInicial;
import com.dsg.nexusmod.mermar.dominio.Preparacao.Sorteio;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Projeta a visão pública e privada da preparação preservando chaves, ordem e
 * sigilo. A parte pública omite dados secretos (cartas/demandas/modificações
 * são expostas como {@code viradaParaBaixo}) até a preparação ser revelada;
 * iguais lotes e mãos de draft só aparecem na visão privada do próprio
 * jogador. Na revelação, inclui capitães, navios, posições, primeiro jogador e
 * último sorteio.
 */
public final class ProjecaoVisaoPreparacao {

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPreparacao(acesso, jogadorId.value());
	}

	/**
	 * Monta a visão de preparação do jogador (pública + privada própria).
	 *
	 * @param acesso visão somente-leitura da preparação
	 * @param jogadorId destinatário autorizado
	 * @return visão pública/privada da preparação
	 * @throws NullPointerException se {@code acesso} for {@code null}
	 */
	public VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return new VisaoPreparacao(jogadorId, visaoPublicaJson(acesso),
				visaoPrivadaJson(acesso, jogadorId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso,
			JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return decisaoPendentePreparacao(acesso, jogadorId.value());
	}

	/** Decisão de preparação pendente do jogador (draft, lote ou escolha de navio). */
	public Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso,
			String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return decisaoPendenteJson(acesso, jogadorId);
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ListaJson maoDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return maoDraft(acesso, jogadorId.value());
	}

	/** Mão de draft do próprio jogador em JSON. */
	public ListaJson maoDraft(Preparacao.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return capitaesJsonArray(acesso.maoDraft(jogadorId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ListaJson reservaDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return reservaDraft(acesso, jogadorId.value());
	}

	/** Reserva de draft visível ao próprio jogador em JSON. */
	public ListaJson reservaDraft(Preparacao.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return capitaesJsonArray(acesso.reservaDraft(jogadorId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return loteCapitaes(acesso, jogadorId.value());
	}

	/** Lote de capitães disponível ao jogador no modo {@code LOTE_ESCOLHA}. */
	public ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return capitaesJsonArray(acesso.loteDe(jogadorId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return capitaesDisponiveisSucessao(acesso, jogadorId.value());
	}

	/** Capitães disponíveis para escolha de sucessor do jogador. */
	public ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da preparação é obrigatório");
		return capitaesJsonArray(acesso.disponiveisSucessao(jogadorId));
	}

	private ObjetoJson visaoPublicaJson(Preparacao.AcessoVisao acesso) {
		List<String> portos = acesso.portos();
		List<String> zonas = acesso.zonas();
		List<ValorJson> demandas = new ArrayList<>(portos.size());
		List<ValorJson> modificacoes = new ArrayList<>(portos.size());
		// Na fase pública de preparação, fichas/cartas ainda estão viradas para baixo.
		for (String porto : portos) {
			demandas.add(ObjetoJson.builder()
					.put("porto", porto)
					.put("zona", acesso.zonaDoPorto(porto))
					.put("viradaParaBaixo", true)
					.build());
			modificacoes.add(ObjetoJson.builder()
					.put("porto", porto)
					.put("zona", acesso.zonaDoPorto(porto))
					.put("viradaParaBaixo", true)
					.build());
		}
		List<ValorJson> mercadores = new ArrayList<>(zonas.size());
		for (String zona : zonas) {
			mercadores.add(ObjetoJson.builder()
					.put("zona", zona)
					.put("viradaParaBaixo", true)
					.build());
		}
		List<Carta> missoesReveladas = acesso.missoesReveladas();
		List<ValorJson> missoesJson = new ArrayList<>(missoesReveladas.size());
		for (Carta missao : missoesReveladas) {
			missoesJson.add(missaoJson(acesso, missao));
		}
		MapaCatalogo mapa = acesso.catalogo().mapa();
		boolean mapaPlaceholder = mapa == null || !mapa.conferido();
		ObjetoJson reservas = ObjetoJson.builder()
				.put("demandas", BigDecimal.valueOf(acesso.fichasRestantes(TipoFicha.DEMANDA)))
				.put("modificacoes", BigDecimal.valueOf(acesso.cartasRestantes(TipoCarta.MODIFICACAO)))
				.put("mercadores", BigDecimal.valueOf(acesso.fichasRestantes(TipoFicha.MERCADOR)))
				.put("missoes", BigDecimal.valueOf(acesso.cartasRestantes(TipoCarta.MISSAO)))
				.put("gloria", BigDecimal.valueOf(acesso.cartasRestantes(TipoCarta.GLORIA)))
				.build();
		Fase fase = acesso.fase();
		boolean revelada = acesso.revelada();
		ModoCapitaes modo = acesso.modo();
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("fase", fase.name())
				.put("revelada", revelada)
				.put("modoCapitaes", modo.name())
				.put("mapaPlaceholder", mapaPlaceholder)
				.put("avisoMapa", mapaPlaceholder ? Tabuleiro.AVISO_MAPA_PLACEHOLDER : "")
				.put("zonas", ListaJson.ofStrings(zonas))
				.put("portos", ListaJson.ofStrings(portos))
				.putStrings("aguardandoEscolha", acesso.jogadoresAguardando())
				.put("demandasPorPorto", ListaJson.of(demandas.toArray(ValorJson[]::new)))
				.put("modificacoesPorPorto", ListaJson.of(modificacoes.toArray(ValorJson[]::new)))
				.put("mercadoresPorZona", ListaJson.of(mercadores.toArray(ValorJson[]::new)))
				.put("missoesReveladas", ListaJson.of(missoesJson.toArray(ValorJson[]::new)))
				.put("reservas", reservas)
				.put("gloriaPublica", gloriaPublicaJson(acesso));
		if (acesso.draftAtivo()) {
			ObjetoJson.Builder statusDraft = ObjetoJson.builder();
			// O status público revela apenas confirmação; as cartas ficam na visão privada.
			for (String jogador : acesso.jogadores()) {
				statusDraft.put(jogador, acesso.confirmouDraft(jogador) ? "CONFIRMADO" : "...");
			}
			builder.put("draft", ObjetoJson.builder()
					.put("ativo", true)
					.put("rodada", BigDecimal.valueOf(acesso.rodadaDraft()))
					.put("totalRodadas", BigDecimal.valueOf(acesso.totalRodadasDraft()))
					.put("sentido", acesso.sentidoDraft())
					.put("cartasRestantes", BigDecimal.valueOf(acesso.totalCartasDraft()))
					.put("status", statusDraft.build())
					.build());
		} else {
			builder.put("draft", ObjetoJson.builder().put("ativo", false).build());
		}
		if (modo == ModoCapitaes.LOTE_ESCOLHA && !revelada) {
			Map<String, List<Capitao>> lotes = acesso.lotes();
			// Apenas contagens são públicas; os lotes individuais ficam na visão privada.
			int porJogador = lotes.isEmpty() ? 0 : lotes.get(acesso.jogadores().get(0)).size();
			builder.put("capitaesPorJogador", BigDecimal.valueOf(porJogador))
					.put("capitaesNaReserva", BigDecimal.valueOf(acesso.capitaesReservaRestantes()))
					.put("jogadores", BigDecimal.valueOf(acesso.jogadores().size()));
		}
		if (revelada) {
			ObjetoJson.Builder capitaesJson = ObjetoJson.builder();
			ObjetoJson.Builder naviosJson = ObjetoJson.builder();
			ObjetoJson.Builder posicoesJson = ObjetoJson.builder();
			for (String jogador : acesso.jogadores()) {
				capitaesJson.put(jogador, capitaoJson(acesso.capitaoDe(jogador)));
				PosicaoInicial posicao = acesso.posicaoDe(jogador);
				naviosJson.put(jogador, navioJson(acesso.navioDe(jogador), posicao));
				posicoesJson.put(jogador, posicao.paraJson());
			}
			builder.put("capitaes", capitaesJson.build())
					.put("navios", naviosJson.build())
					.put("posicoes", posicoesJson.build())
					.put("primeiroJogador", acesso.primeiroJogador());
			List<Sorteio> sorteios = acesso.sorteios();
			if (!sorteios.isEmpty()) {
				builder.put("sorteioPrimeiroJogador", sorteios.get(sorteios.size() - 1).paraJson());
			}
		}
		return builder.build();
	}

	private ObjetoJson visaoPrivadaJson(Preparacao.AcessoVisao acesso, String jogadorId) {
		// Apenas dados do próprio jogador: capitão/posição, lote, mão/reserva de draft e escolha.
		Capitao capitao = acesso.capitaoDe(jogadorId);
		PosicaoInicial posicao = acesso.posicaoDe(jogadorId);
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("jogador", jogadorId)
				.put("fase", acesso.fase().name())
				.put("modoCapitaes", acesso.modo().name())
				.put("capitao", capitao == null ? null : capitaoJson(capitao))
				.put("posicao", posicao == null ? null : posicao.paraJson());
		if (acesso.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			builder.put("loteCapitaes", loteCapitaesJson(acesso, jogadorId))
					.put("capitaesRestantesNoLote",
							BigDecimal.valueOf(acesso.capitaesRestantesNoLote(jogadorId)));
		}
		if (acesso.draftAtivo()) {
			builder.put("draft", ObjetoJson.builder()
					.put("ativo", true)
					.put("rodada", BigDecimal.valueOf(acesso.rodadaDraft()))
					.put("totalRodadas", BigDecimal.valueOf(acesso.totalRodadasDraft()))
					.put("sentido", acesso.sentidoDraft())
					.put("jaConfirmou", acesso.confirmouDraft(jogadorId))
					.put("mao", maoDraftJson(acesso, jogadorId))
					.put("reserva", reservaDraftJson(acesso, jogadorId))
					.build());
		} else {
			builder.put("draft", ObjetoJson.builder().put("ativo", false).build());
		}
		TipoNavio escolha = acesso.escolhaDe(jogadorId);
		if (!acesso.revelada()) {
			builder.put("aguardandoEscolha", escolha == null)
					.put("escolhaNavio", escolha == null ? null : escolha.name())
					.putStrings("opcoesNavio", List.of(TipoNavio.ESCUNA.name(), TipoNavio.CARAVELA.name()));
			if (escolha != null) {
				Navio navioEscolhido = NaviosIniciais.criar("NAVIO-" + jogadorId, escolha,
						acesso.catalogo());
				builder.put("navio", navioJson(navioEscolhido, posicao));
			}
			decisaoPendenteJson(acesso, jogadorId)
					.ifPresent(decisao -> builder.put("decisaoPendente", decisao));
		} else {
			Navio navio = acesso.navioDe(jogadorId);
			List<ValorJson> cartas = new ArrayList<>();
			for (Carta carta : acesso.cartasGloriaDe(jogadorId)) {
				cartas.add(cartaJson(carta));
			}
			builder.put("aguardandoEscolha", false)
					.put("navio", navioJson(navio, posicao))
					.put("locaisImpacto", locaisImpactoJson(navio))
					.put("tripulacao", BigDecimal.valueOf(navio.tripulacao()))
					.put("ouro", BigDecimal.valueOf(acesso.ouroDe(jogadorId)))
					.put("cartasGloria", ListaJson.of(cartas.toArray(ValorJson[]::new)))
					.put("primeiroJogador", acesso.primeiroJogador());
		}
		return builder.build();
	}

	private Optional<ObjetoJson> decisaoPendenteJson(Preparacao.AcessoVisao acesso, String jogadorId) {
		if (!acesso.aguardandoEscolha(jogadorId)) {
			return Optional.empty();
		}
		if (acesso.draftAtivo()) {
			List<String> opcoes = new ArrayList<>();
			for (Capitao capitao : acesso.maoDraft(jogadorId)) {
				opcoes.add(capitao.id());
			}
			return Optional.of(ObjetoJson.builder()
					.put("id", Preparacao.ID_DECISAO_DRAFT_CAPITAO)
					.put("jogador", jogadorId)
					.put("descricao", "Escolher 1 capitão da mão atual do Card Drafting")
					.putStrings("opcoes", opcoes)
					.build());
		}
		if (acesso.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			List<String> ids = new ArrayList<>();
			for (Capitao capitao : acesso.loteDe(jogadorId)) {
				ids.add(capitao.id());
			}
			return Optional.of(ObjetoJson.builder()
					.put("id", Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO)
					.put("jogador", jogadorId)
					.put("descricao", "Escolher 1 capitão do lote e a embarcação inicial")
					.putStrings("opcoes", List.of(TipoNavio.ESCUNA.name(), TipoNavio.CARAVELA.name()))
					.putStrings("capitaes", ids)
					.build());
		}
		return Optional.of(ObjetoJson.builder()
				.put("id", Preparacao.ID_DECISAO_ESCOLHA_NAVIO)
				.put("jogador", jogadorId)
				.put("descricao", "Escolher secretamente entre escuna e caravela")
				.putStrings("opcoes", List.of(TipoNavio.ESCUNA.name(), TipoNavio.CARAVELA.name()))
				.build());
	}

	private ListaJson maoDraftJson(Preparacao.AcessoVisao acesso, String jogadorId) {
		return capitaesJsonArray(acesso.maoDraft(jogadorId));
	}

	private ListaJson reservaDraftJson(Preparacao.AcessoVisao acesso, String jogadorId) {
		return capitaesJsonArray(acesso.reservaDraft(jogadorId));
	}

	private ListaJson loteCapitaesJson(Preparacao.AcessoVisao acesso, String jogadorId) {
		return capitaesJsonArray(acesso.loteDe(jogadorId));
	}

	private ListaJson capitaesJsonArray(List<Capitao> lista) {
		List<ValorJson> valores = new ArrayList<>(lista.size());
		for (Capitao capitao : lista) {
			valores.add(capitaoJson(capitao));
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ObjetoJson capitaoJson(Capitao capitao) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", capitao.id())
				.put("nome", capitao.nome())
				.put("nacionalidade", capitao.nacionalidade().name())
				.put("portoOrigem", capitao.portoOrigem())
				.put("pericias", ObjetoJson.builder()
						.put("navegacao", BigDecimal.valueOf(capitao.pericias().navegacao()))
						.put("rastrear", BigDecimal.valueOf(capitao.pericias().rastrear()))
						.put("lideranca", BigDecimal.valueOf(capitao.pericias().lideranca()))
						.put("influencia", BigDecimal.valueOf(capitao.pericias().influencia()))
						.build())
				.put("habilidadeEspecial", capitao.habilidadeEspecial())
				.put("placeholder", capitao.placeholder());
		if (capitao.habilidade() != null) {
			builder.put("habilidade", capitao.habilidade().paraJson());
		}
		return builder.build();
	}

	private ObjetoJson navioJson(Navio navio, PosicaoInicial posicao) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", navio.id())
				.put("tipo", navio.tipo().name())
				.put("tipoRotulo", navio.tipo().rotulo())
				.put("rigidez", BigDecimal.valueOf(navio.rigidez()))
				.put("carga", BigDecimal.valueOf(navio.carga()))
				.put("tripulacao", BigDecimal.valueOf(navio.tripulacao()))
				.put("canhoes", BigDecimal.valueOf(navio.canhoes()))
				.put("manobrabilidade", BigDecimal.valueOf(navio.manobrabilidade()))
				.put("placeholder", navio.placeholder())
				.put("locaisImpacto", locaisImpactoJson(navio));
		if (posicao != null) {
			builder.put("posicao", posicao.paraJson());
		}
		return builder.build();
	}

	private static ObjetoJson locaisImpactoJson(Navio navio) {
		Map<LocalImpacto, Integer> locais = NaviosIniciais.locaisImpacto(navio);
		return ObjetoJson.builder()
				.put("casco", BigDecimal.valueOf(locais.get(LocalImpacto.CASCO)))
				.put("carga", BigDecimal.valueOf(locais.get(LocalImpacto.CARGA)))
				.put("mastros", BigDecimal.valueOf(locais.get(LocalImpacto.MASTROS)))
				.put("tripulacao", BigDecimal.valueOf(locais.get(LocalImpacto.TRIPULACAO)))
				.put("canhoes", BigDecimal.valueOf(locais.get(LocalImpacto.CANHOES)))
				.build();
	}

	private static ObjetoJson cartaJson(Carta carta) {
		return preencherCarta(ObjetoJson.builder(), carta).build();
	}

	private ObjetoJson missaoJson(Preparacao.AcessoVisao acesso, Carta missao) {
		return preencherCarta(ObjetoJson.builder(), missao)
				.put("locais", locaisMissaoJson(acesso, missao))
				.build();
	}

	private ObjetoJson locaisMissaoJson(Preparacao.AcessoVisao acesso, Carta missao) {
		String inicio = missao.detalhes().local();
		String conclusao = missao.detalhes().localConclusao();
		// Locais só são confirmados com mapa válido, efeito provisório aplicável e porto informado.
		if (acesso.catalogo() == null || acesso.catalogo().mapa() == null
				|| !acesso.catalogo().mapa().conferido()
				|| !new Missao(missao).efeitoProvisorioAplicavel()
				|| (inicio.isBlank() && conclusao.isBlank())) {
			return ObjetoJson.builder().put("pendente", true).build();
		}
		ObjetoJson.Builder builder = ObjetoJson.builder().put("pendente", false);
		if (!inicio.isBlank()) {
			builder.put("inicio", localMissaoJson(acesso, inicio));
		}
		if (!conclusao.isBlank()) {
			builder.put("conclusao", localMissaoJson(acesso, conclusao));
		}
		return builder.build();
	}

	private ObjetoJson localMissaoJson(Preparacao.AcessoVisao acesso, String portoId) {
		String zona = acesso.zonaDoPorto(portoId);
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("porto", portoId)
				.put("confirmado", !zona.isBlank());
		if (!zona.isBlank()) {
			builder.put("zona", zona);
		}
		return builder.build();
	}

	private static ObjetoJson.Builder preencherCarta(ObjetoJson.Builder builder, Carta carta) {
		builder.put("id", carta.id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("efeitoResolvido", carta.efeitoResolvido())
				.put("placeholder", carta.placeholder());
		if (!carta.detalhes().nome().isBlank()) {
			builder.put("nome", carta.detalhes().nome());
		}
		if (carta.detalhes().temDados()) {
			builder.put("detalhes", carta.detalhes().paraJson());
		}
		if (carta.tipo() == TipoCarta.GLORIA) {
			if (carta.detalhes().especialista() != null) {
				builder.put("especialista", true)
						.put("dadosProvisorios", Especialista.efeitoProvisorioAplicavel(carta.detalhes()));
				String motivo = Especialista.motivoPlaceholder(carta.detalhes());
				if (!motivo.isEmpty()) {
					builder.put("motivoPlaceholder", motivo);
				}
			} else {
				Gloria gloria = new Gloria(carta);
				builder.put("dadosProvisorios", gloria.efeitoProvisorioAplicavel())
						.put("efeitoImplementado", Partida.efeitoGloriaImplementado(gloria.efeitoCodigo()));
				String motivo = gloria.motivoPlaceholder();
				if (!motivo.isEmpty()) {
					builder.put("motivoPlaceholder", motivo);
				}
			}
		}
		return builder;
	}

	private ObjetoJson gloriaPublicaJson(Preparacao.AcessoVisao acesso) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String jogador : acesso.jogadores()) {
			builder.put(jogador, BigDecimal.valueOf(acesso.gloriaPublicaDe(jogador)));
		}
		return builder.build();
	}
}
