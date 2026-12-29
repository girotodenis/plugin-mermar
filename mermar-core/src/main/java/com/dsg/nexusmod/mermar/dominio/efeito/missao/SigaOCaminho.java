package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Siga o caminho" ({@code SIGA_O_CAMINHO}): rastreio de jogador
 * pirata a partir de Port Royal (P08).
 *
 * <p>Estratégia sem estado. A reivindicação em P08 não testa perícia; a
 * conclusão ocorre no rastreio bem-sucedido quando o alvo é um jogador pirata
 * ({@link #concluiRastreioPirata}) e paga 10 ouros do catálogo. A carta não
 * possui {@code conclusao-zona}:
 * {@link #permiteRastreioSemZonaConclusao} libera a validação de placeholder
 * de {@code Missao} para {@code RASTREAR_NO_MAR}.</p>
 *
 * <p>Efeito adicional (D-52): ao concluir, o primeiro NPC naval espanhol ativo
 * é movido para a zona do pirata encontrado e entra em confronto com ele pelo
 * fluxo padrão de encontro NPC (o pirata controla o próprio navio). Se o navio
 * sobreviver, permanece nessa zona; sem navio naval espanhol em jogo, nada
 * mais acontece além da recompensa da missão.</p>
 */
public enum SigaOCaminho implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Conclui a missão somente quando o rastreio tem sucesso, o alvo é um
	 * jogador e esse alvo é pirata.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que rastreia
	 * @param missao missão ativa
	 * @param sucesso resultado do teste de rastreio
	 * @param alvoJogador se o alvo rastreado é um jogador
	 * @param alvoId identificador do alvo rastreado
	 * @return {@code true} quando as três condições de conclusão se satisfazem
	 */
	@Override
	public boolean concluiRastreioPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, boolean alvoJogador, String alvoId) {
		return sucesso && alvoJogador && contexto.alvoEhPirata(alvoId);
	}

	@Override
	public Optional<DesfechoRastreioPirata> aoConcluirRastreioPirata(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String alvoPirataId, ObjetoJson.Builder builder) {
		String nomeCarta = nomeMissao(missao);
		Npc espanhol = primeiroNavalEspanhol(contexto);
		if (espanhol == null) {
			String aviso = nomeCarta + ": nenhum navio naval espanhol em jogo; nada mais acontece";
			builder.put("navioEspanholConfronto", false)
					.put("navioEspanholAviso", aviso)
					.put("efeitoEncerradoTexto", nomeCarta + " encerrado: sem navio naval espanhol em jogo");
			contexto.registrarMensagemPrivada(jogadorId, aviso);
			contexto.registrarEventoPublico(jogadorId, "MISSAO", aviso);
			return Optional.of(new DesfechoRastreioPirata(aviso, "", ""));
		}
		String zonaPirata = contexto.posicaoDe(alvoPirataId)
				.filter(posicao -> !posicao.emPorto())
				.map(PosicaoNavio::zonaId)
				.filter(zona -> !zona.isBlank())
				.orElse("");
		if (zonaPirata.isEmpty()) {
			String aviso = nomeCarta + ": não foi possível localizar a zona do pirata "
					+ alvoPirataId + "; confronto não agendado";
			builder.put("navioEspanholConfronto", false)
					.put("navioEspanholAviso", aviso)
					.put("efeitoEncerradoTexto", nomeCarta + " encerrado: confronto não agendado");
			contexto.registrarMensagemPrivada(jogadorId, aviso);
			contexto.registrarEventoPublico(jogadorId, "MISSAO", aviso);
			return Optional.of(new DesfechoRastreioPirata(aviso, "", ""));
		}
		contexto.moverNpc(espanhol, zonaPirata);
		String zonaNome = contexto.nomeZona(zonaPirata);
		String detalhe = nomeCarta + ": o navio naval espanhol de " + espanhol.capitao()
				+ " foi para a zona " + zonaNome + " e enfrenta o pirata " + alvoPirataId
				+ "; se sobreviver, permanece na zona";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		builder.put("navioEspanholConfronto", true)
				.put("navioEspanholAviso", detalhe)
				.put("navioEspanholNome", espanhol.capitao())
				.put("navioEspanholZona", zonaNome)
				.put("efeitoEncerradoTexto", nomeCarta
						+ " encerrado: confronto com o navio naval espanhol de " + espanhol.capitao()
						+ " em " + zonaNome);
		return Optional.of(new DesfechoRastreioPirata(detalhe, alvoPirataId, espanhol.id()));
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("efeitoEncerradoTexto", nomeMissao(missao) + " encerrado");
	}

	/**
	 * Dispensa {@code conclusao-zona} no catálogo para esta missão de
	 * rastreio.
	 *
	 * @return sempre {@code true}
	 */
	@Override
	public boolean permiteRastreioSemZonaConclusao() {
		return true;
	}

	private static Npc primeiroNavalEspanhol(ContextoEfeitoMissao contexto) {
		for (Npc npc : contexto.npcsAtivos()) {
			if (npc.categoria() == CategoriaNpc.NAVAL && npc.nacao() == Nacao.ESPANHA) {
				return npc;
			}
		}
		return null;
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Siga o caminho";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Siga o caminho" : nome.trim();
	}
}
