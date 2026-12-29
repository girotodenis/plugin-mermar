package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.VisaoFluxo;

/** Adapta o payload autorizado do protocolo para a projeção neutra de fluxo. */
final class AdaptadorVisaoFluxo {

	private AdaptadorVisaoFluxo() {
	}

	static VisaoFluxo converter(ObjetoApresentacao payload, String meuIdInformado) {
		if (payload == null) {
			return VisaoFluxo.builder().jogadorId(meuIdInformado).build();
		}
		ObjetoApresentacao publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		String meuId = meuIdInformado == null ? "" : meuIdInformado;
		if (meuId.isBlank()) {
			meuId = privada.getString("jogador").orElse("");
		}
		String estado = publica.getString("estado").orElse("");
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		int acoesRestantes = inteiro(publica, "acoesRestantes");
		boolean emCombate = publica.getBoolean("emCombate").orElse(false);
		String aguardandoJogador = publica.getString("aguardandoJogador").orElse("");
		String aguardandoDecisaoDe = publica.getString("aguardandoDecisaoDe").orElse("");

		ObjetoApresentacao decisaoJson = payload.getObject("decisaoPendente")
				.or(() -> privada.getObject("decisaoPendente")).orElse(null);
		VisaoFluxo.DecisaoFluxo decisao = null;
		if (decisaoJson != null && !decisaoJson.isEmpty()) {
			decisao = new VisaoFluxo.DecisaoFluxo(
					decisaoJson.getString("id").orElse(""),
					decisaoJson.getString("jogador").orElse(""),
					decisaoJson.getString("descricao").orElse(""),
					textos(decisaoJson.getArray("opcoes").orElse(ListaApresentacao.empty())),
					inteiros(decisaoJson.getArray("dadosSelecionaveis").orElse(ListaApresentacao.empty())));
		}

		VisaoFluxo.PreparacaoFluxo preparacao = VisaoFluxo.PreparacaoFluxo.ausente();
		ObjetoApresentacao prep = payload.getObject("preparacao").orElse(null);
		if (prep != null) {
			ObjetoApresentacao prepPublica = prep.getObject("publica").orElse(ObjetoApresentacao.empty());
			ObjetoApresentacao prepPrivada = prep.getObject("privada").orElse(ObjetoApresentacao.empty());
			boolean draftAtivo = prepPublica.getObject("draft")
					.flatMap(draft -> draft.getBoolean("ativo")).orElse(false);
			String decisaoPrepId = prepPrivada.getObject("decisaoPendente")
					.flatMap(d -> d.getString("id")).orElse("");
			List<String> opcoes = new ArrayList<>();
			if (draftAtivo) {
				prepPrivada.getObject("draft").flatMap(d -> d.getArray("mao"))
						.ifPresent(array -> opcoes.addAll(idsDeObjetos(array)));
			} else {
				prepPrivada.getArray("loteCapitaes")
						.ifPresent(array -> opcoes.addAll(idsDeObjetos(array)));
			}
			preparacao = new VisaoFluxo.PreparacaoFluxo(true,
					prepPublica.getString("modoCapitaes").orElse(""),
					prepPublica.getBoolean("revelada").orElse(false),
					draftAtivo, decisaoPrepId, opcoes);
		}

		VisaoFluxo.SelecaoEventoFluxo selecao = VisaoFluxo.SelecaoEventoFluxo.ausente();
		ObjetoApresentacao selecaoJson = publica.getObject("selecaoEvento").orElse(null);
		if (selecaoJson != null) {
			selecao = new VisaoFluxo.SelecaoEventoFluxo(true,
					selecaoJson.getBoolean("pendente").orElse(false),
					selecaoJson.getString("responsavel").orElse(""),
					idsDeObjetos(selecaoJson.getArray("opcoes").orElse(ListaApresentacao.empty())));
		}

		boolean sucessao = privada.getObject("sucessaoPendente")
				.flatMap(s -> s.getBoolean("escolhaPendente")).orElse(false);

		VisaoFluxo.CombateFluxo combate = VisaoFluxo.CombateFluxo.ausente();
		ObjetoApresentacao combateJson = publica.getObject("combate").orElse(null);
		if (combateJson != null && !combateJson.isEmpty()) {
			String agressor = combateJson.getString("agressor").orElse("");
			String defensor = combateJson.getString("defensor").orElse("");
			String papel = combateJson.getString("papel").orElse("");
			if (papel.isBlank() && !meuId.isBlank()) {
				if (meuId.equals(agressor)) {
					papel = "AGRESSOR";
				} else if (meuId.equals(defensor)) {
					papel = "DEFENSOR";
				}
			}
			combate = new VisaoFluxo.CombateFluxo(true, inteiro(combateJson, "numero"),
					combateJson.getBoolean("encerrado").orElse(false), agressor, defensor, papel,
					combateJson.getString("desfecho").orElse(""),
					combateJson.getString("participanteControlado").orElse(""));
		}

		VisaoFluxo.ResumoFluxo resumo = VisaoFluxo.ResumoFluxo.ausente();
		ObjetoApresentacao resumoJson = privada.getObject("resumoTurno").orElse(null);
		if (resumoJson != null && !resumoJson.isEmpty()) {
			resumo = new VisaoFluxo.ResumoFluxo(true, resumoJson.getString("id").orElse(""),
					resumoJson.getBoolean("lido").orElse(false));
		}

		VisaoFluxo.FeedbackFluxo feedback = VisaoFluxo.FeedbackFluxo.ausente();
		ObjetoApresentacao feedbackJson = privada.getObject("feedbackEvento").orElse(null);
		if (feedbackJson != null && !feedbackJson.isEmpty()) {
			feedback = new VisaoFluxo.FeedbackFluxo(true, feedbackJson.getString("id").orElse(""));
		}

		return VisaoFluxo.builder()
				.jogadorId(meuId)
				.estado(estado)
				.jogadorAtivo(jogadorAtivo)
				.acoesRestantes(acoesRestantes)
				.emCombate(emCombate)
				.aguardandoJogador(aguardandoJogador)
				.aguardandoDecisaoDe(aguardandoDecisaoDe)
				.decisaoPendente(decisao)
				.preparacao(preparacao)
				.selecaoEvento(selecao)
				.combate(combate)
				.resumo(resumo)
				.feedback(feedback)
				.sucessaoEscolhaPendente(sucessao)
				.build();
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(0);
	}

	private static List<String> textos(ListaApresentacao array) {
		List<String> valores = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor != null) {
				String texto = valor instanceof com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao s ? s.value()
						: String.valueOf(valor.toJavaObject());
				if (!texto.isBlank() && !"null".equals(texto)) {
					valores.add(texto);
				}
			}
		}
		return List.copyOf(valores);
	}

	private static List<Integer> inteiros(ListaApresentacao array) {
		List<Integer> valores = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao numero) {
				valores.add(numero.value().intValue());
			}
		}
		return List.copyOf(valores);
	}

	private static List<String> idsDeObjetos(ListaApresentacao array) {
		List<String> ids = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String id = objeto.getString("id").orElse("");
				if (!id.isBlank()) {
					ids.add(id);
				}
			}
		}
		return List.copyOf(ids);
	}
}
