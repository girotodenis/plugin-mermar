package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Partida.AcessoVisao.AcaoPortoVisao;
import com.dsg.nexusmod.mermar.dominio.Partida.AcessoVisao.NavioPreservadoVisao;
import com.dsg.nexusmod.mermar.dominio.Partida.AcessoVisao.PontuacaoVisao;
import com.dsg.nexusmod.mermar.dominio.Partida.AcessoVisao.RetornoPortoOrigemVisao;
import com.dsg.nexusmod.mermar.dominio.Partida.AcessoVisao.SucessaoVisao;
import com.dsg.nexusmod.mermar.dominio.Partida.DecisaoPendente;
import com.dsg.nexusmod.mermar.dominio.Partida.MensagemPrivada;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoGloria;
import com.dsg.nexusmod.mermar.dominio.Partida.ResolucaoRumor;
import com.dsg.nexusmod.mermar.dominio.Partida.ResumoInicioTurno;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Projeta a visão privada do jogador preservando chaves, ordem e sigilo.
 * Contém apenas dados do próprio jogador (recursos, porão, mão, rumores
 * secretos, missão, decisões e pendências); blocos de outros jogadores nunca
 * são incluídos. Chaves ausentes no estado privado recebem defaults estáveis
 * ({@code carga}/{@code cartas}/{@code modificacoes}/{@code armasEspeciais}
 * vazios, {@code missao}/{@code rumor} nulos, danos zerados) para manter o
 * contrato do JSON.
 */
public final class ProjecaoVisaoPrivada {

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPrivada(acesso, jogadorId.value());
	}

	/**
	 * Monta a visão privada do jogador informado.
	 *
	 * @param acesso visão somente-leitura da partida
	 * @param jogadorId destinatário autorizado
	 * @return visão privada contendo apenas dados do destinatário
	 * @throws NullPointerException se {@code acesso} for {@code null}
	 */
	public VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da partida é obrigatório");
		ObjetoJson estadoPrivado = acesso.estadoPrivado(jogadorId);
		ObjetoJson preparacaoPrivada = acesso.visaoPreparacao(jogadorId)
				.map(VisaoPreparacao::privada)
				.orElse(ObjetoJson.empty());
		ObjetoJson recursos = montarRecursos(acesso, jogadorId, preparacaoPrivada, estadoPrivado);
		ObjetoJson.Builder builder = ObjetoJson.builder().put("jogador", jogadorId);
		ResumoInicioTurno resumo = acesso.resumoTurno(jogadorId);
		if (resumo != null && !resumo.lido()) {
			builder.put("resumoTurno", resumo.paraJson());
		}
		builder.put("recursos", recursos)
				.put("dados", estadoPrivado)
				.put("mensagensPrivadas", mensagensPrivadasJson(acesso, jogadorId));
		Evento clemencia = acesso.eventoClemenciaAtivo().orElse(null);
		if (clemencia != null) {
			boolean usado = acesso.perdaoUsado(clemencia.id(), jogadorId);
			boolean disponivel = acesso.perdaoDisponivel(clemencia.id(), jogadorId);
			builder.put("clemencia", ObjetoJson.builder()
					.put("evento", clemencia.id())
					.put("custo", BigDecimal.valueOf(acesso.custoPerdao()))
					.put("usado", usado)
					.put("disponivel", disponivel)
					.put("saldoSuficiente", acesso.saldoSuficientePerdao(jogadorId))
					.build());
		}
		DecisaoPendente decisaoAtual = acesso.decisaoPendente();
		// Só o próprio responsável recebe o conteúdo da decisão neste bloco privado.
		if (decisaoAtual != null && decisaoAtual.jogadorId().equals(jogadorId)) {
			builder.put("decisaoPendente", decisaoAtual.paraJson());
		}
		acesso.ataqueMercante()
				.filter(ataque -> ataque.jogadorId().equals(jogadorId))
				.ifPresent(ataque -> builder.put("ataqueMercante",
						ProjecaoAtaqueMercante.ataqueMercanteJson(acesso, ataque)));
		acesso.mitigacaoAtaqueMercante()
				.filter(mitigacao -> mitigacao.jogadorId().equals(jogadorId))
				.ifPresent(mitigacao -> builder.put("mitigacaoAtaqueMercante",
						mitigacaoAtaqueMercanteJson(mitigacao)));
		acesso.relatorioAtaqueMercante(jogadorId)
				.ifPresent(relatorio -> builder.put("relatorioAtaqueMercante", relatorio));
		acesso.acaoPortoAtual(jogadorId)
				.ifPresent(porto -> builder.put("porto", acaoPortoPrivadoJson(acesso, porto)));
		acesso.saquePendente(jogadorId)
				.ifPresent(saque -> builder.put("saquePendente", saque.paraJson()));
		acesso.sucessaoPendente(jogadorId)
				.ifPresent(sucessao -> builder.put("sucessaoPendente",
						sucessaoPendenteJson(acesso, jogadorId, sucessao)));
		acesso.retornoPortoOrigem(jogadorId)
				.ifPresent(retorno -> builder.put("retornoPortoOrigem",
						retornoPortoOrigemJson(retorno)));
		acesso.navioPreservado(jogadorId)
				.ifPresent(navio -> builder.put("navioPreservado", navioPreservadoJson(navio)));
		acesso.feedbackEventoPara(jogadorId)
				.ifPresent(feedback -> builder.put("feedbackEvento", feedback));
		if (!preparacaoPrivada.isEmpty()) {
			builder.put("preparacao", preparacaoPrivada);
		}
		return new VisaoPrivada(jogadorId, builder.build());
	}

	private ObjetoJson mitigacaoAtaqueMercanteJson(
			Partida.AcessoVisao.MitigacaoAtaqueMercanteVisao mitigacao) {
		List<ValorJson> faces = new ArrayList<>();
		for (FaceDado face : mitigacao.rolagem().dados()) {
			faces.add(ObjetoJson.builder()
					.put("face", face.name())
					.put("sucesso", face.sucesso())
					.put("valorNumerico", BigDecimal.valueOf(face.valorNumerico()))
					.build());
		}
		return ObjetoJson.builder()
				.put("jogador", mitigacao.jogadorId())
				.put("carta", mitigacao.cartaId())
				.put("nome", mitigacao.nome() == null ? "" : mitigacao.nome())
				.put("dadosRolados", BigDecimal.valueOf(mitigacao.rolagem().quantidade()))
				.put("sucessos", BigDecimal.valueOf(mitigacao.sucessos()))
				.put("faces", ListaJson.of(faces.toArray(ValorJson[]::new)))
				.build();
	}

	private ListaJson mensagensPrivadasJson(Partida.AcessoVisao acesso, String jogadorId) {
		List<ValorJson> mensagens = new ArrayList<>();
		for (MensagemPrivada mensagem : acesso.mensagensPrivadasDe(jogadorId)) {
			mensagens.add(mensagem.paraJson());
		}
		return ListaJson.of(mensagens.toArray(ValorJson[]::new));
	}

	private ObjetoJson missaoPrivadaJson(Partida.AcessoVisao acesso, Missao missao, String jogadorId) {
		ObjetoJson base = missao.paraJson();
		String conclusaoZona = missao.metadado("conclusao-zona");
		Optional<ObjetoJson> detalhes = acesso.detalhesPrivadosMissao(missao, jogadorId);
		if (conclusaoZona.isBlank() && detalhes.isEmpty()) {
			return base;
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		if (!conclusaoZona.isBlank()) {
			builder.put("conclusaoZona", conclusaoZona);
		}
		detalhes.ifPresent(objeto -> {
			for (String chave : objeto.keys()) {
				builder.put(chave, objeto.get(chave));
			}
		});
		return builder.build();
	}

	private ObjetoJson montarRecursos(Partida.AcessoVisao acesso, String jogadorId,
			ObjetoJson preparacaoPrivada, ObjetoJson estadoPrivado) {
		// Ordem de precedência: campos da preparação privada, depois estadoPrivado
		// (sobrescrevendo os mesmos nomes), depois derivações/defaults.
		Map<String, ValorJson> valores = new LinkedHashMap<>();
		for (String chave : List.of("capitao", "navio", "posicao", "locaisImpacto", "tripulacao", "ouro",
				"cartasGloria")) {
			ValorJson valor = preparacaoPrivada.get(chave);
			if (valor != null) {
				valores.put(chave, valor);
			}
		}
		for (String chave : estadoPrivado.keys()) {
			valores.put(chave, estadoPrivado.get(chave));
		}
		valores.putIfAbsent("carga", ListaJson.empty());
		if (!valores.containsKey("cartas")) {
			// Alias: "cartas" espelha "cartasGloria" quando o estado não traz "cartas".
			ValorJson cartasGloria = valores.get("cartasGloria");
			valores.put("cartas", cartasGloria == null ? ListaJson.empty() : cartasGloria);
		}
		Missao missao = acesso.missaoAtivaDoJogador(jogadorId).orElse(null);
		if (missao != null) {
			valores.put("missao", missaoPrivadaJson(acesso, missao, jogadorId));
		} else {
			valores.putIfAbsent("missao", NuloJson.INSTANCE);
		}
		// "rumor" mantém o primeiro rumor secreto (compatibilidade) e "rumores" lista todos.
		List<Rumor> rumoresSecretosJogador = acesso.rumoresSecretos(jogadorId);
		Rumor rumor = rumoresSecretosJogador.isEmpty() ? null : rumoresSecretosJogador.get(0);
		if (rumor != null) {
			valores.put("rumor", rumor.paraJson());
			valores.put("rumores", ListaJson.of(rumoresSecretosJogador.stream().map(Rumor::paraJson)
					.toArray(ValorJson[]::new)));
		} else {
			valores.putIfAbsent("rumor", NuloJson.INSTANCE);
		}
		valores.putIfAbsent("modificacoes", ListaJson.empty());
		valores.putIfAbsent("armasEspeciais", ListaJson.empty());
		valores.put("armasEspeciaisDisponiveis", ListaJson.ofStrings(
				acesso.catalogoCartasArmaEspecialDisponiveis()));
		List<Especialista> especialistas = acesso.especialistasPorJogador()
				.getOrDefault(jogadorId, List.of());
		if (!especialistas.isEmpty()) {
			valores.put("especialistas", ListaJson.of(ProjecaoVisoesComuns.especialistasParaJson(especialistas)
					.toArray(ValorJson[]::new)));
		} else {
			valores.putIfAbsent("especialistas", ListaJson.empty());
		}
		List<Carta> gloriaDescartada = acesso.cartasGloriaDescartadas(jogadorId);
		if (!gloriaDescartada.isEmpty()) {
			valores.put("cartasGloriaDescartadas", ListaJson.ofStrings(
					gloriaDescartada.stream().map(Carta::id).toList()));
		}
		List<Rumor> visiveis = acesso.rumoresVisiveisPorJogador().getOrDefault(jogadorId, List.of());
		if (!visiveis.isEmpty()) {
			valores.put("rumoresVisiveis", ListaJson.of(visiveis.stream().map(Rumor::paraJson)
					.toArray(ValorJson[]::new)));
		}
		ResolucaoRumor resolucaoRumor = acesso.resolucaoRumor(jogadorId);
		if (resolucaoRumor != null) {
			valores.put("resolucaoRumor", resolucaoRumor.paraJson());
		}
		ResolucaoGloria resolucaoGloria = acesso.resolucaoGloria(jogadorId);
		if (resolucaoGloria != null) {
			valores.put("resolucaoGloria", resolucaoGloria.paraJson());
		}
		if (!valores.containsKey("tripulacaoAtual")) {
			// Alias "tripulacaoAtual" espelha "tripulacao" para consumidores mais antigos.
			ValorJson tripulacao = valores.get("tripulacao");
			valores.put("tripulacaoAtual", tripulacao == null ? new NumeroJson(BigDecimal.ZERO) : tripulacao);
		}
		if (!valores.containsKey("danos")) {
			valores.put("danos", acesso.danosZeradosJson());
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		PontuacaoVisao pontuacao = acesso.pontuacaoVisao(jogadorId);
		builder.put("ouroEnterrado", BigDecimal.valueOf(pontuacao.ouroEnterrado()));
		builder.put("pontosSecretos", BigDecimal.valueOf(pontuacao.pontosSecretos()));
		builder.put("pontuacaoTotal", BigDecimal.valueOf(pontuacao.pontuacaoTotal()));
		String motivoEnterro = acesso.motivoEnterrarOuroIndisponivel(jogadorId);
		builder.put("podeEnterrarOuro", motivoEnterro.isEmpty());
		if (!motivoEnterro.isEmpty()) {
			builder.put("motivoEnterrarOuro", motivoEnterro);
		}
		builder.put("podeDeclararVitoria", acesso.podeDeclararVitoria(jogadorId));
		return builder.build();
	}

	private ObjetoJson acaoPortoPrivadoJson(Partida.AcessoVisao acesso, AcaoPortoVisao porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("porto", porto.portoId())
				.put("zona", porto.zonaId())
				.putStrings("atividadesUtilizadas", porto.atividadesUtilizadas())
				.put("pontosReparoGratuitosUtilizados",
						BigDecimal.valueOf(porto.pontosReparoGratuitosUtilizados()))
				.put("vendasBloqueadas", porto.vendasBloqueadas())
				.put("compraEmAndamento", porto.compraEmAndamento())
				.put("interpretacaoPreco", porto.interpretacaoPreco().name());
		if (porto.compraEmAndamento()) {
			builder.put("oferta", acesso.ofertaJson(porto.oferta()));
		}
		return builder.build();
	}

	private ObjetoJson retornoPortoOrigemJson(RetornoPortoOrigemVisao retorno) {
		String porto = retorno.portoOrigem() == null ? "" : retorno.portoOrigem();
		return ObjetoJson.builder()
				.put("jogador", retorno.jogadorId())
				.put("portoOrigem", porto)
				.put("navio", "")
				.put("escolhaPendente", true)
				.build();
	}

	private ObjetoJson navioPreservadoJson(NavioPreservadoVisao navio) {
		int danoTotal = navio.danos().values().stream().mapToInt(Integer::intValue).sum();
		return ObjetoJson.builder()
				.put("jogador", navio.jogadorId())
				.put("carta", navio.cartaId())
				.put("cartaNome", navio.cartaNome())
				.put("navio", navio.tipo() == null ? "" : navio.tipo().name())
				.put("navioRotulo", navio.tipo() == null ? "" : navio.tipo().rotulo())
				.put("zona", navio.zonaId())
				.put("zonaNome", navio.zonaNome())
				.put("danos", danosJson(navio.danos()))
				.put("danoTotal", BigDecimal.valueOf(danoTotal))
				.put("escolhaPendente", navio.escolhaPendente())
				.put("tripulacaoRecuperada", true)
				.build();
	}

	private static ObjetoJson danosJson(Map<?, ?> danos) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<?, ?> entrada : danos == null ? Map.<Object, Object>of().entrySet() : danos.entrySet()) {
			if (entrada.getKey() == null || entrada.getValue() == null) {
				continue;
			}
			int valor = ((Number) entrada.getValue()).intValue();
			builder.put(String.valueOf(entrada.getKey()).toLowerCase(java.util.Locale.ROOT),
					BigDecimal.valueOf(valor));
		}
		return builder.build();
	}

	private ObjetoJson sucessaoPendenteJson(Partida.AcessoVisao acesso, String jogadorId,
			SucessaoVisao sucessao) {
		ObjetoJson.Builder sucessaoBuilder = ObjetoJson.builder()
				.put("motivo", sucessao.motivo().name())
				.put("escolhaPendente", sucessao.escolhaPendente())
				.put("capitao", sucessao.capitaoId() == null ? "" : sucessao.capitaoId())
				.put("portoOrigem", sucessao.portoOrigem() == null ? "" : sucessao.portoOrigem())
				.put("navio", sucessao.navioEscolhido() == null ? "" : sucessao.navioEscolhido().name());
		// No modo de lote, a escolha de sucessor expõe apenas os capitães disponíveis ao jogador.
		if (acesso.modoCapitaes() == ModoCapitaes.LOTE_ESCOLHA && sucessao.escolhaPendente()) {
			sucessaoBuilder
					.put("lote", acesso.capitaesDisponiveisSucessaoJson(jogadorId))
					.put("capitaesRestantesNoLote",
							BigDecimal.valueOf(acesso.capitaesRestantesNoLote(jogadorId)));
		}
		return sucessaoBuilder.build();
	}
}
