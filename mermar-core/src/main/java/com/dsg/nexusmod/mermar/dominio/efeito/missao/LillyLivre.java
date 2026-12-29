package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Lilly livre" ({@code LILLY_LIVRE}): resgate em St. John (P15) por
 * combate de tripulação contra um almirante escolhido.
 *
 * <p>Estratégia sem estado. Na conclusão em P15 o jogador escolhe em decisão
 * tipada qual NPC naval ativo será o almirante adversário; o combate de
 * tripulação usa a tripulação e a Liderança desse NPC. Após sobreviver a 1
 * rodada (em qualquer rodada em que o jogador siga de pé) é oferecida a escolha
 * entre interromper e continuar: interromper encerra o combate sem vencedor e
 * conclui a missão pagando 15 ouros (a pessoa é resgatada). Vencer também
 * conclui com 15 ouros; a derrota segue o fluxo de morte do capitão. Sem NPC
 * naval ativo, a conclusão é recusada com motivo legível.</p>
 */
public enum LillyLivre implements EfeitoMissao {
	INSTANCIA;

	/** Rodadas mínimas sobrevividas para poder interromper o combate. */
	public static final int RODADAS_PARA_INTERROMPER = 1;

	private static final String PORTO_NOME_PADRAO = "St. John";

	@Override
	public Optional<EscolhaAdversarioCombateTripulacao> escolhaAdversarioCombateTripulacao(
			ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String portoId) {
		List<AdversarioCombateTripulacao> adversarios = new ArrayList<>();
		Set<String> usados = new LinkedHashSet<>();
		if (contexto != null) {
			for (Npc npc : contexto.npcsAtivos()) {
				if (npc == null || npc.categoria() != CategoriaNpc.NAVAL) {
					continue;
				}
				String nome = nomeAdversario(npc);
				String id = idAdversario(nome, usados);
				adversarios.add(new AdversarioCombateTripulacao(id, nome, npc.tripulacaoAtual(),
						npc.pericias().lideranca()));
			}
		}
		return Optional.of(new EscolhaAdversarioCombateTripulacao(descricaoEscolha(contexto, missao, adversarios),
				adversarios, textoIndisponivel(missao)));
	}

	@Override
	public Optional<String> ofertaInterrupcaoCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, AdversarioCombateTripulacao adversario, int rodadas, int tripulacaoJogador,
			int tripulacaoAdversario) {
		if (adversario == null || rodadas < RODADAS_PARA_INTERROMPER) {
			return Optional.empty();
		}
		int ouro = ouro(missao);
		String texto = nomeMissao(missao) + ": rodadas sobrevividas: " + rodadas + " — adversário: "
				+ adversarioTexto(adversario) + ". Escolha " + OPCAO_CONTINUAR_COMBATE_TRIPULACAO
				+ " para disputar a próxima rodada ou " + OPCAO_INTERROMPER_COMBATE_TRIPULACAO
				+ " para encerrar o combate sem vencedor, resgatar a pessoa e concluir a missão com +"
				+ ouro + " ouros.";
		return Optional.of(texto);
	}

	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		registrarDesfecho(contexto, jogadorId, missao, null, 0, "combate até o fim",
				"vitória no combate de tripulação");
	}

	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas, String decisao) {
		registrarDesfecho(contexto, jogadorId, missao, adversario, rodadas, decisao,
				"vitória no combate de tripulação");
	}

	@Override
	public void aoInterromperCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas) {
		int ouro = ouro(missao);
		String detalhe = nomeMissao(missao) + ": combate de tripulação contra " + adversarioTexto(adversario)
				+ " interrompido; rodadas sobrevividas: " + rodadas + "; decisão: interromper/fugir; "
				+ "a pessoa foi resgatada e a missão concluída com +" + ouro + " ouros";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public void aoPerderCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		registrarDesfecho(contexto, jogadorId, missao, null, 0, "combate até o fim",
				"derrota no combate de tripulação");
	}

	@Override
	public void aoPerderCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas, String decisao) {
		registrarDesfecho(contexto, jogadorId, missao, adversario, rodadas, decisao,
				"derrota no combate de tripulação");
	}

	private void registrarDesfecho(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas, String decisao, String resultado) {
		int ouro = ouro(missao);
		StringBuilder detalhe = new StringBuilder(nomeMissao(missao)).append(": ");
		if (adversario != null) {
			detalhe.append(resultado).append(" contra ").append(adversarioTexto(adversario));
		} else {
			detalhe.append(resultado);
		}
		if (rodadas > 0) {
			detalhe.append("; rodadas sobrevividas: ").append(rodadas);
		}
		String decisaoTexto = decisao == null || decisao.isBlank() ? "combate até o fim" : decisao.trim();
		detalhe.append("; decisão: ").append(decisaoTexto);
		if (resultado.startsWith("vitória")) {
			detalhe.append("; missão concluída com +").append(ouro).append(" ouros");
		} else {
			detalhe.append("; o capitão morreu");
		}
		contexto.registrarMensagemPrivada(jogadorId, detalhe.toString());
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe.toString());
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int ouro = ouro(missao);
		String portoNome = nomePorto(contexto, missao);
		String texto = nomeMissao(missao) + " ativo: na conclusão em " + portoNome
				+ " (teste de Influência já exigido na reivindicação) escolha em decisão o almirante adversário "
				+ "entre os NPCs navais ativos; o combate de tripulação usa a tripulação e a Liderança do NPC "
				+ "escolhido. Após sobreviver a " + RODADAS_PARA_INTERROMPER
				+ " rodada você pode interromper (encerra o combate sem vencedor, resgata a pessoa e conclui a "
				+ "missão com +" + ouro + " ouros) ou continuar; vencer também conclui com +" + ouro
				+ " ouros; derrota mata o capitão. Sem NPC naval ativo, a conclusão fica indisponível";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("adversarioEscolhaNpcNaval", true)
				.put("rodadasParaInterromper", BigDecimal.valueOf(RODADAS_PARA_INTERROMPER))
				.put("interrupcaoConcluiMissao", true);
	}

	@Override
	public void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		ObjetoJson.Builder detalhes = ObjetoJson.builder();
		detalhesPrivadosMissao(contexto, jogadorId, missao, detalhes);
		ObjetoJson objeto = detalhes.build();
		for (String chave : objeto.keys()) {
			builder.put(chave, objeto.get(chave));
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		int ouro = ouro(missao);
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: +" + ouro
						+ " ouros recebidos pelo resgate no combate de tripulação (interrompido ou vencido)");
	}

	private String descricaoEscolha(ContextoEfeitoMissao contexto, Missao missao,
			List<AdversarioCombateTripulacao> adversarios) {
		StringBuilder descricao = new StringBuilder(nomeMissao(missao))
				.append(": escolha o almirante adversário entre os NPCs navais ativos");
		String portoNome = nomePorto(contexto, missao);
		if (!portoNome.isBlank()) {
			descricao.append(" para o resgate em ").append(portoNome);
		}
		descricao.append(". O combate de tripulação usa a tripulação e a Liderança do NPC escolhido; após sobreviver a ")
				.append(RODADAS_PARA_INTERROMPER).append(" rodada você pode interromper e concluir a missão com +")
				.append(ouro(missao)).append(" ouros.");
		if (!adversarios.isEmpty()) {
			descricao.append(" Adversários disponíveis:");
			for (AdversarioCombateTripulacao adversario : adversarios) {
				descricao.append(' ').append(adversario.nome()).append(" (tripulação ")
						.append(adversario.tripulacao()).append(", Liderança ").append(adversario.lideranca())
						.append(");");
			}
		}
		return descricao.toString().trim();
	}

	private String textoIndisponivel(Missao missao) {
		return nomeMissao(missao)
				+ ": nenhum NPC naval ativo disponível como almirante; a conclusão exige ao menos um NPC naval ativo em jogo";
	}

	private static String nomeAdversario(Npc npc) {
		String nacao = nomeNacao(npc.nacao());
		String embarcacao = npc.embarcacao() == null ? "" : npc.embarcacao().rotulo();
		StringBuilder nome = new StringBuilder(npc.capitao() == null ? "" : npc.capitao().trim());
		if (!embarcacao.isBlank() || !nacao.isBlank()) {
			nome.append(" (");
			if (!embarcacao.isBlank()) {
				nome.append(embarcacao);
				if (!nacao.isBlank()) {
					nome.append(", ");
				}
			}
			if (!nacao.isBlank()) {
				nome.append(nacao);
			}
			nome.append(')');
		}
		return nome.toString();
	}

	private static String idAdversario(String nome, Set<String> usados) {
		String base = "Almirante " + nome;
		String id = base;
		int sufixo = 2;
		while (!usados.add(id)) {
			id = base + " (" + sufixo++ + ")";
		}
		return id;
	}

	private static String nomeNacao(Nacao nacao) {
		if (nacao == null) {
			return "";
		}
		return switch (nacao) {
			case ESPANHA -> "Espanha";
			case INGLATERRA -> "Inglaterra";
			case FRANCA -> "França";
			case HOLANDA -> "Holanda";
			case DESCONHECIDA -> "";
		};
	}

	private static int ouro(Missao missao) {
		return missao == null || missao.detalhes() == null ? 0 : missao.detalhes().recompensaOuro();
	}

	private static String adversarioTexto(AdversarioCombateTripulacao adversario) {
		if (adversario == null) {
			return "adversário";
		}
		return adversario.nome() + " (tripulação " + adversario.tripulacao() + ", Liderança "
				+ adversario.lideranca() + ")";
	}

	private static String nomePorto(ContextoEfeitoMissao contexto, Missao missao) {
		String portoId = missao == null || missao.detalhes() == null ? "" : missao.detalhes().local();
		if (contexto != null && !portoId.isBlank()) {
			String nome = contexto.porto(portoId).map(Porto::nome).orElse("");
			if (!nome.isBlank()) {
				return nome.trim();
			}
		}
		return PORTO_NOME_PADRAO;
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Lilly livre";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Lilly livre" : nome.trim();
	}
}
