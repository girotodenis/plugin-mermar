package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoInicioCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NEBLINA} (CARTA-GLORIA-12/36).
 *
 * <p>No início de um combate naval, antes da declaração da primeira rodada,
 * escolhe uma ação de combate a proteger; enquanto a proteção estiver ativa,
 * armas de longo alcance não podem ser usadas contra o portador. No ataque
 * mercante, a janela de ícones permite ignorar qualquer ícone disponível
 * (impacto por local ou fuga). Estratégia sem estado: a proteção escolhida é
 * guardada no estado do combate e o cancelamento no estado do ataque.</p>
 */
public enum Neblina implements EfeitoGloria, EfeitoInicioCombate, EfeitoAtaqueMercante {
	INSTANCIA;

	@Override
	public boolean atuaEm(Momento momento, ContextoUso contexto) {
		return momento == Momento.ANTES_PRIMEIRA_RODADA_NAVAL && contexto == ContextoUso.COMBATE_NAVAL;
	}

	@Override
	public boolean bloqueiaArmasLongoAlcance() {
		return true;
	}

	@Override
	public Set<Protecao> protecoes() {
		return Set.of(Protecao.ARMAS_LONGO_ALCANCE, Protecao.ACAO_COMBATE);
	}

	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.ICONE_LIVRE;
	}

	/**
	 * Inicia a escolha da ação de combate a proteger na primeira rodada quando a
	 * carta é usada diretamente no contexto de combate naval. No ataque mercante
	 * o uso ocorre pela janela de ícones.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado com {@code escolhaPendente=true} no combate naval
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		ContextoUso uso = contexto.contextoUso();
		if (uso == ContextoUso.COMBATE_NAVAL) {
			String impedimento = impedimentoImunidade(contexto, jogadorId);
			if (!impedimento.isEmpty()) {
				throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO, impedimento);
			}
			List<String> opcoes = new ArrayList<>();
			for (Combate.Acao acao : Combate.Acao.values()) {
				opcoes.add(acao.name());
			}
			String descricao = descricaoEscolha(gloria);
			contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes,
					DadosEscolhaGloria.vazios());
			return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Neblina deve ser usada na janela de ícones do ataque mercante");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Neblina só pode ser usada em combate naval ou ataque mercante");
	}

	/**
	 * Registra a ação protegida escolhida pelo jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que resolve a escolha
	 * @param gloria    carta de glória em resolução
	 * @param opcao     ação de combate escolhida
	 * @param dados     dados auxiliares da escolha
	 * @return detalhe textual da proteção ativa
	 */
	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		String impedimento = impedimentoImunidade(contexto, jogadorId);
		if (!impedimento.isEmpty()) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO, impedimento);
		}
		Combate.Acao acao = Combate.Acao.interpretar(opcao).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.DECISAO_INVALIDA, "Ação de combate inválida para Neblina: " + opcao));
		String nome = nomeCarta(gloria);
		contexto.registrarProtecaoInicioCombate(jogadorId, nome, acao.name(), bloqueiaArmasLongoAlcance());
		return protecaoAtivaDetalhe(nome, acao);
	}

	/**
	 * Motivo legível de bloqueio quando o oponente do combatente é imune a
	 * Neblina (ex.: Observador). Fora de combate contra jogador, retorna vazio.
	 */
	private static String impedimentoImunidade(ContextoEfeitoGloria contexto, String jogadorId) {
		String oponente = contexto.oponenteCombate(jogadorId);
		if (oponente == null || !contexto.jogadores().contains(oponente)) {
			return "";
		}
		if (!ImunidadeEfeitoEspecialista.jogadorImuneA(contexto.especialistasDe(oponente), EfeitoCarta.NEBLINA)) {
			return "";
		}
		String rotulo = ImunidadeEfeitoEspecialista.rotuloImunidadeJogador(contexto.especialistasDe(oponente),
				EfeitoCarta.NEBLINA);
		return "Neblina bloqueada: " + oponente + " é imune a Neblina"
				+ (rotulo.isBlank() ? "" : " (" + rotulo + ")");
	}

	private static String descricaoEscolha(Gloria gloria) {
		return "Usar " + nomeCarta(gloria)
				+ ": escolha a ação de combate para proteger na primeira rodada "
				+ "(impede armas de longo alcance contra você)";
	}

	private static String nomeCarta(Gloria gloria) {
		String nome = gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? "Neblina" : nome;
	}

	private static String protecaoAtivaDetalhe(String nome, Combate.Acao acao) {
		return nome + ": proteção ativa na primeira rodada — ação protegida " + acao.name()
				+ " (armas de longo alcance contra você bloqueadas)";
	}
}
