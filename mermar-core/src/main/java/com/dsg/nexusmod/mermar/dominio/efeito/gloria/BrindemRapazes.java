package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoAcaoPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code BRINDEM_RAPAZES} (CARTA-GLORIA-15).
 *
 * <p>Reage quando outro jogador acabou de escolher uma ação de porto: o dono da
 * carta pode escolhê-lo como alvo; o alvo testa Liderança ({@code CARTA_GLORIA})
 * e, em sucesso, nada acontece. Em falha, a tripulação do alvo vai a zero (com
 * sincronização do dano de tripulação) e uma carta de glória aleatória da mão
 * do alvo é descartada, se houver. Uso direto fora do gatilho é rejeitado com
 * {@code JANELA_INVALIDA}. Estratégia sem estado.</p>
 */
public enum BrindemRapazes implements EfeitoGloria, EfeitoReacaoAcaoPorto {
	INSTANCIA;

	private static final String NOME_CARTA_PADRAO = "Brindem rapazes";

	/**
	 * Rejeita o uso direto da carta fora do gatilho de ação de porto de outro
	 * jogador.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria)
						+ " só pode ser usada reativamente depois que outro jogador escolhe uma ação de porto");
	}

	@Override
	public boolean reageA(ContextoEfeitoGloria contexto, String donoId, String alvoId, Gloria gloria) {
		return contexto != null && alvoId != null && !alvoId.isBlank()
				&& !Objects.equals(donoId, alvoId) && contexto.jogadores().contains(alvoId);
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String donoId, String alvoId,
			String portoId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		String porto = localPorto(contexto, portoId);
		return nome + ": " + alvoId + " acabou de escolher uma ação de porto"
				+ (porto.isBlank() ? "" : " em " + porto) + ". Usar a carta escolhe " + alvoId
				+ " como alvo e descarta a carta; " + alvoId + " testa Liderança e, em falha, sua tripulação "
				+ "vai a zero e ele perde uma carta de glória aleatória. Recusar mantém a carta na mão.";
	}

	/**
	 * Aplica o teste de Liderança no alvo escolhido e, em falha, zera a tripulação
	 * e descarta uma carta de glória aleatória do alvo.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param donoId    jogador dono da carta
	 * @param alvoId    jogador que acabou de escolher a ação de porto
	 * @param sequencia sequência do comando original
	 * @param portoId   porto da ação escolhida
	 * @param gloria    carta de glória avaliada
	 * @return resultado com {@code alvo}, {@code porto}, {@code teste},
	 *         {@code tripulacaoZerada}, {@code cartaPerdida} e
	 *         {@code cartaPerdidaNome}, sem escolha pendente
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se o alvo não for outro jogador elegível
	 */
	@Override
	public Resultado aplicar(ContextoEfeitoGloria contexto, String donoId, String alvoId, long sequencia,
			String portoId, Gloria gloria) {
		String nome = nomeCarta(gloria);
		if (!reageA(contexto, donoId, alvoId, gloria)) {
			throw contexto.rejeitar(donoId, sequencia, RegraJogoException.ALVO_INVALIDO,
					nome + " exige outro jogador que tenha acabado de escolher uma ação de porto");
		}
		String porto = localPorto(contexto, portoId);
		String local = porto.isBlank() ? "" : " na ação de porto em " + porto;
		TestePericia teste = contexto.executarTestePericia(alvoId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson builderBase = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("porto", portoId == null ? "" : portoId)
				.put("teste", teste.paraJson())
				.put("tripulacaoZerada", false)
				.put("cartaPerdida", "")
				.put("cartaPerdidaNome", "")
				.build();
		if (teste.sucesso()) {
			return new Resultado(nome + ": " + alvoId + " passou no teste de Liderança ("
					+ teste.sucessos() + " sucesso(s))" + local + "; nenhum efeito", builderBase, null);
		}
		contexto.definirTripulacaoAtual(alvoId, 0);
		contexto.sincronizarDanoTripulacao(alvoId);
		Carta perdida = descartarCartaGloriaAleatoria(contexto, alvoId);
		String nomePerdida = perdida == null ? "" : nomeCartaPerdida(perdida);
		String consequencia = perdida == null ? ""
				: nomePerdida.isBlank() ? " e perdeu uma carta de glória aleatória"
						: " e perdeu a carta de glória " + nomePerdida;
		String detalhe = nome + ": " + alvoId + " falhou no teste de Liderança ("
				+ teste.sucessos() + " sucesso(s), resultado FALHA)" + local
				+ "; tripulação reduzida a zero" + consequencia;
		ObjetoJson extra = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("porto", portoId == null ? "" : portoId)
				.put("teste", teste.paraJson())
				.put("tripulacaoZerada", true)
				.put("cartaPerdida", perdida == null ? "" : perdida.id())
				.put("cartaPerdidaNome", nomePerdida)
				.build();
		return new Resultado(detalhe, extra, null);
	}

	private static Carta descartarCartaGloriaAleatoria(ContextoEfeitoGloria contexto, String alvoId) {
		List<Carta> mao = new ArrayList<>(contexto.cartasGloria(alvoId));
		if (mao.isEmpty()) {
			return null;
		}
		Carta candidata = mao.get(contexto.proximoInt(mao.size()));
		Optional<Carta> removida = contexto.removerCartaGloria(alvoId, candidata.id());
		removida.ifPresent(carta -> contexto.descartarCartaGloria(alvoId, carta));
		return removida.orElse(null);
	}

	private static String localPorto(ContextoEfeitoGloria contexto, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "";
		}
		return contexto.porto(portoId).map(Porto::nome).map(String::trim)
				.filter(nome -> !nome.isEmpty()).orElse(portoId);
	}

	private static String nomeCartaPerdida(Carta carta) {
		String nome = carta == null || carta.detalhes() == null ? "" : carta.detalhes().nome();
		return nome == null ? "" : nome.trim();
	}
}
