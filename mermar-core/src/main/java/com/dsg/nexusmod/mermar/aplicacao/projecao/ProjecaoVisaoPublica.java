package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Partida.DeclaracaoRegistrada;
import com.dsg.nexusmod.mermar.dominio.Partida.EncontroNpc;
import com.dsg.nexusmod.mermar.dominio.Partida.RegistroGloria;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoEvento;
import com.dsg.nexusmod.mermar.dominio.Partida.ResultadoPartida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Projeta a visão pública da partida preservando chaves, ordem e ocultação.
 * Antes da revelação da preparação, posições e navios dos jogadores não são
 * expostos ({@code posicoes} vazio e {@code navios} lista vazia). Dados
 * secretos de porão, mão e decisões alheias nunca aparecem aqui; o papel do
 * visualizador no combate público é derivado de {@code jogadorId}. Aliases
 * históricos são mantidos (ex.: {@code aguardandoJogador} espelha
 * {@code aguardandoDecisaoDe} e as chaves do tabuleiro são propagadas para o
 * nível superior).
 */
public final class ProjecaoVisaoPublica {

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public VisaoPublica visaoPublica(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPublica(acesso, jogadorId.value());
	}

	/**
	 * Monta o documento público da partida do ponto de vista do visualizador.
	 *
	 * @param acesso visão somente-leitura da partida
	 * @param jogadorId visualizador (define o papel no combate público)
	 * @return visão pública sem dados privados
	 * @throws NullPointerException se {@code acesso} for {@code null}
	 */
	public VisaoPublica visaoPublica(Partida.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da partida é obrigatório");
		ResultadoPartida resultado = acesso.resultado();
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("partida", acesso.id())
				.put("versao", BigDecimal.valueOf(acesso.versao()))
				.put("estado", acesso.encerrada() ? "ENCERRADA" : "EM_ANDAMENTO")
				.put("fase", acesso.fasePublica())
				.putStrings("jogadores", acesso.jogadores())
				.put("rodada", BigDecimal.valueOf(acesso.rodadaNumero()))
				.put("jogadorAtivo", acesso.jogadorAtivo())
				.put("acoesRestantes", BigDecimal.valueOf(acesso.acoesRestantes()))
				.put("acaoPortoUtilizada", acesso.acaoPortoUtilizada())
				.put("aguardandoDecisaoDe", acesso.aguardandoDecisaoDe())
				// Alias mantido para consumidores antigos: mesmo valor de aguardandoDecisaoDe.
				.put("aguardandoJogador", acesso.aguardandoDecisaoDe())
				.put("motivoEncerramento", acesso.motivoEncerramento())
				.put("condicaoEncerramento", resultado == null ? "" : resultado.condicaoEncerramento())
				.put("desempateUtilizado", resultado == null ? "" : resultado.desempate())
				.put("guerras", guerrasPublicasJson(acesso))
				.putStrings("ordemTurnos", acesso.ordemTurnos())
				.put("etapasRodada", acesso.etapasRodadaJson())
				.put("eventoAtual", acesso.eventoAtualJson())
				.put("turno", acesso.turnoJson())
				.put("testesPericia", testesPericiaJson(acesso))
				.put("eventos", ProjecaoVisoesComuns.eventosJsonArray(acesso.eventos()))
				.put("modoTeste", acesso.modoTeste());
		List<Carta> selecaoEvento = acesso.selecaoEventoPendente();
		if (!selecaoEvento.isEmpty()) {
			builder.put("selecaoEvento", selecaoEventoJson(acesso, selecaoEvento));
		}
		Optional<ObjetoJson> mesa = acesso.tabuleiroPublicoJson();
		if (mesa.isPresent()) {
			builder.put("tabuleiro", mesa.get());
			// Compatibilidade: chaves do tabuleiro também são expostas na raiz da visão pública.
			for (String chave : mesa.get().keys()) {
				builder.put(chave, mesa.get().get(chave));
			}
		} else {
			builder.put("mapaPlaceholder", false).put("avisoMapa", "");
		}
		builder.put("navios", naviosPublicosJson(acesso));
		builder.put("posicoes", posicoesPublicasJson(acesso));
		builder.put("npcs", npcsPublicosJson(acesso));
		builder.put("emCombate", acesso.emCombate());
		builder.put("combate", acesso.combateNaval() == null ? NuloJson.INSTANCE
				: ProjecaoCombatePublico.combatePublicoJson(acesso, jogadorId));
		Tripulacao tripulacaoAtual = acesso.tripulacaoCombateAtual();
		builder.put("combateTripulacao",
				tripulacaoAtual == null ? NuloJson.INSTANCE : tripulacaoAtual.paraJson());
		builder.put("eventosResolvidos", ListaJson.of(acesso.resolucoesEvento().stream()
				.map(ResolucaoEvento::paraJson).toArray(ValorJson[]::new)));
		builder.put("encontrosNpc", ListaJson.of(acesso.encontrosNpc().stream()
				.map(EncontroNpc::paraJson).toArray(ValorJson[]::new)));
		builder.put("missoes", missoesPublicasJson(acesso));
		builder.put("rumoresVisiveis", rumoresVisiveisJson(acesso));
		builder.put("especialistas", especialistasPublicosJson(acesso));
		builder.put("gloriaCausas", registrosGloriaJson(acesso));
		builder.put("limiteMaoGloria", BigDecimal.valueOf(Partida.LIMITE_MAO_GLORIA));
		builder.put("capitaesMortos", ListaJson.ofStrings(acesso.capitaesMortos()));
		builder.put("capitaesEmSucessao", ListaJson.ofStrings(acesso.capitaesEmSucessao()));
		List<DeclaracaoRegistrada> declaracoes = acesso.declaracoesVitoria();
		if (!declaracoes.isEmpty()) {
			List<ValorJson> declaracoesJson = new ArrayList<>(declaracoes.size());
			for (DeclaracaoRegistrada declaracao : declaracoes) {
				declaracoesJson.add(declaracao.paraJson());
			}
			builder.put("declaracoesVitoria", ListaJson.of(declaracoesJson.toArray(ValorJson[]::new)));
			// "declaracaoVitoria" destaca a declaração mais recente do histórico.
			builder.put("declaracaoVitoria",
					declaracoes.get(declaracoes.size() - 1).paraJson());
		}
		if (resultado != null) {
			builder.put("resultado", resultado.paraJson());
			builder.putStrings("vencedores", resultado.vencedores());
		}
		acesso.ataqueMercante().ifPresent(ataqueMercante -> builder.put("ataqueMercante",
				ProjecaoAtaqueMercante.ataqueMercanteJson(acesso, ataqueMercante)));
		return new VisaoPublica(builder.build());
	}

	/** Deduplica pares de nações em guerra comparando apenas ordinal (ordem canônica). */
	private ListaJson guerrasPublicasJson(Partida.AcessoVisao acesso) {
		Map<Nacao, List<Nacao>> guerras = acesso.guerras();
		List<ValorJson> guerrasJson = new ArrayList<>();
		for (Nacao primeira : Nacao.values()) {
			List<Nacao> adversarias = guerras.get(primeira);
			if (adversarias == null) {
				continue;
			}
			for (Nacao segunda : adversarias) {
				if (primeira.ordinal() < segunda.ordinal()) {
					guerrasJson.add(ObjetoJson.builder()
							.put("primeira", primeira.name())
							.put("segunda", segunda.name())
							.build());
				}
			}
		}
		return ListaJson.of(guerrasJson.toArray(ValorJson[]::new));
	}

	private ListaJson testesPericiaJson(Partida.AcessoVisao acesso) {
		List<TestePericia> testes = acesso.testesPericia();
		List<ValorJson> valores = new ArrayList<>(testes.size());
		for (TestePericia teste : testes) {
			valores.add(teste.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ListaJson npcsPublicosJson(Partida.AcessoVisao acesso) {
		List<Npc> npcs = acesso.npcsAtivos();
		List<ValorJson> valores = new ArrayList<>(npcs.size());
		for (Npc npc : npcs) {
			valores.add(npc.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	/** Posições só são públicas após a revelação da preparação. */
	private ObjetoJson posicoesPublicasJson(Partida.AcessoVisao acesso) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (!acesso.preparacaoRevelada()) {
			return builder.build();
		}
		for (String jogador : acesso.jogadores()) {
			PosicaoNavio posicao = acesso.posicaoNavio(jogador);
			if (posicao != null) {
				builder.put(jogador, posicao.paraJson());
			}
		}
		return builder.build();
	}

	private ListaJson missoesPublicasJson(Partida.AcessoVisao acesso) {
		List<Missao> missoes = acesso.missoes();
		List<ValorJson> valores = new ArrayList<>(missoes.size());
		for (Missao missao : missoes) {
			valores.add(missao.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ListaJson rumoresVisiveisJson(Partida.AcessoVisao acesso) {
		List<ValorJson> valores = new ArrayList<>();
		for (Map.Entry<String, List<Rumor>> entrada : acesso.rumoresVisiveisPorJogador().entrySet()) {
			for (Rumor rumor : entrada.getValue()) {
				valores.add(ObjetoJson.builder()
						.put("jogador", entrada.getKey())
						.put("rumor", rumor.paraJson())
						.build());
			}
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ListaJson especialistasPublicosJson(Partida.AcessoVisao acesso) {
		List<ValorJson> valores = new ArrayList<>();
		for (List<Especialista> lista : acesso.especialistasPorJogador().values()) {
			valores.addAll(ProjecaoVisoesComuns.especialistasParaJson(lista));
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ListaJson registrosGloriaJson(Partida.AcessoVisao acesso) {
		List<RegistroGloria> registros = acesso.registrosGloria();
		List<ValorJson> valores = new ArrayList<>(registros.size());
		for (RegistroGloria registro : registros) {
			valores.add(registro.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	/** Navios (capitão, tipo, glória pública) só aparecem após a revelação da preparação. */
	private ListaJson naviosPublicosJson(Partida.AcessoVisao acesso) {
		List<ValorJson> naviosJson = new ArrayList<>();
		if (!acesso.preparacaoRevelada()) {
			return ListaJson.of(naviosJson.toArray(ValorJson[]::new));
		}
		for (String jogador : acesso.jogadores()) {
			PosicaoNavio posicao = acesso.posicaoNavio(jogador);
			if (posicao == null) {
				continue;
			}
			Capitao capitao = acesso.capitaoDe(jogador);
			Navio navio = acesso.navioDe(jogador);
			naviosJson.add(ObjetoJson.builder()
					.put("jogador", jogador)
					.put("posicao", posicao.paraJson())
					.put("capitao", capitaoPublicoJson(capitao))
					.put("navio", navioPublicoJson(navio))
					.put("danos", navioEstadoPublicoJson(acesso, jogador, navio))
					.put("gloriaPublica", BigDecimal.valueOf(acesso.gloriaPublicaDe(jogador)))
					.put("recompensas", ListaJson.empty())
					.build());
		}
		return ListaJson.of(naviosJson.toArray(ValorJson[]::new));
	}

	private static ObjetoJson capitaoPublicoJson(Capitao capitao) {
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

	private static ObjetoJson navioPublicoJson(Navio navio) {
		return ObjetoJson.builder()
				.put("id", navio.id())
				.put("tipo", navio.tipo().name())
				.put("tipoRotulo", navio.tipo().rotulo())
				.put("rigidez", BigDecimal.valueOf(navio.rigidez()))
				.put("carga", BigDecimal.valueOf(navio.carga()))
				.put("tripulacao", BigDecimal.valueOf(navio.tripulacao()))
				.put("canhoes", BigDecimal.valueOf(navio.canhoes()))
				.put("manobrabilidade", BigDecimal.valueOf(navio.manobrabilidade()))
				.put("placeholder", navio.placeholder())
				.build();
	}

	private static ObjetoJson navioEstadoPublicoJson(Partida.AcessoVisao acesso, String jogador, Navio navio) {
		ObjetoJson.Builder danos = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			danos.put(local.name().toLowerCase(Locale.ROOT),
					BigDecimal.valueOf(acesso.danoDe(jogador, local)));
		}

		List<Carga> cargas = acesso.cargasDe(jogador);
		List<ValorJson> cargasJson = cargas.stream()
				.map(Carga::paraJson)
				.map(valor -> (ValorJson) valor)
				.toList();
		List<ValorJson> modificacoesJson = acesso.modificacoesDe(jogador).stream()
				.map(modificacao -> (ValorJson) new TextoJson(modificacao.name()))
				.toList();
		List<ValorJson> armasJson = acesso.armasEspeciaisDe(jogador).stream()
				.map(id -> (ValorJson) new TextoJson(id))
				.toList();

		return ObjetoJson.builder()
				.put("danos", danos.build())
				.put("tripulacaoAtual", BigDecimal.valueOf(acesso.tripulacaoAtualDe(jogador)))
				.put("canhoesAtuais", BigDecimal.valueOf(Math.max(0,
						navio.canhoes() - acesso.danoDe(jogador, LocalImpacto.CANHOES))))
				.put("cargaAtual", BigDecimal.valueOf(cargas.size()))
				.put("cargaCapacidade", BigDecimal.valueOf(acesso.capacidadeCargaDe(jogador)))
				.put("cargas", ListaJson.of(cargasJson.toArray(ValorJson[]::new)))
				.put("modificacoes", ListaJson.of(modificacoesJson.toArray(ValorJson[]::new)))
				.put("armasEspeciais", ListaJson.of(armasJson.toArray(ValorJson[]::new)))
				.build();
	}

	private ObjetoJson selecaoEventoJson(Partida.AcessoVisao acesso, List<Carta> selecaoEventoPendente) {
		List<ValorJson> opcoes = new ArrayList<>(selecaoEventoPendente.size());
		for (Carta carta : selecaoEventoPendente) {
			ObjetoJson.Builder opcao = ObjetoJson.builder()
					.put("id", carta.id())
					.put("texto", carta.texto())
					.put("efeitoResolvido", carta.efeitoResolvido())
					.put("placeholder", carta.placeholder())
					.put("efeitoCodigo", carta.detalhes().efeito().codigo())
					.put("efeitoConfirmado", carta.detalhes().possuiEfeitoConfirmado())
					.put("manterEvento", carta.detalhes().evento().manter());
			if (!carta.detalhes().nome().isEmpty()) {
				opcao.put("nome", carta.detalhes().nome());
			}
			if (carta.detalhes().evento().momento() != null) {
				opcao.put("momento", carta.detalhes().evento().momento().name());
			}
			opcoes.add(opcao.build());
		}
		return ObjetoJson.builder()
				.put("pendente", true)
				.put("rodada", BigDecimal.valueOf(acesso.rodadaNumero()))
				// Responsável pela seleção de evento é o primeiro jogador na ordem da partida.
				.put("responsavel", acesso.jogadores().get(0))
				.putStrings("utilizados", acesso.eventosUtilizados().stream().sorted().toList())
				.put("opcoes", ListaJson.of(opcoes.toArray(ValorJson[]::new)))
				.build();
	}
}
