package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Estratégia de NPC naval ({@code CategoriaNpc.NAVAL}), com capacidades de
 * alvo, encontro/rastreio, embarcação e derrota.
 *
 * <p>Regras principais:</p>
 * <ul>
 * <li>Elegibilidade: o NPC é invisível à Marinha quando o jogador está em
 * Trinidad (Z16), ou em Tortuga (Z04) sendo pirata, com tabuleiro e sem
 * recompensa francesa, para NPC francês; fora isso é elegível com recompensa
 * da própria nação, de outras nações ou capitão em guerra com a nação do
 * NPC, ou quando uma missão de corso do jogador o trata como pirata. Um NPC
 * naval da nação corsária ignora o jogador (não elegível) enquanto a missão
 * de corso correspondente estiver ativa.</li>
 * <li>Prioridade: vetor {@code [recompensa própria, outras recompensas, guerra
 * (1/0), tratado como pirata por missão (1/0)]}, comparado em ordem decrescente
 * pelo agregado.</li>
 * <li>Rastreio: valor máximo entre a perícia Rastrear do NPC e a recompensa do
 * alvo contra a nação do NPC (com tabuleiro); bloqueado com dois ou mais
 * Man-o-War na zona; exige dois sucessos em Nassau oficial (Z01) ou com Cores
 * Falsas; permite rerrolagem em Basse-Terre oficial (Z06) quando o NPC é
 * francês; Nobres Espanhóis evita o encontro com NPC espanhol.</li>
 * <li>Embarcação: Man-o-War se a nação está em guerra; fragata caso
 * contrário.</li>
 * <li>Derrota: registra {@code +1} recompensa da nação naval quando conhecida;
 * no saque por abordagem compra até 3 cartas de carga, soma o ouro de saque
 * delas e descarta aleatoriamente uma carta por impacto em {@code CARGA},
 * entregando as restantes como carga.</li>
 * </ul>
 * <p>Estratégia sem estado.</p>
 */
public enum NavalNpc implements ComportamentoAlvoNpc, EncontroRastreioNpc, EmbarcacaoNpc, DerrotaNpc {
	INSTANCIA;

	/**
	 * Elegibilidade do jogador como alvo: exige não ser ignorado por uma missão
	 * de corso da nação do NPC nem invisível à Marinha, e ter recompensa contra
	 * a nação do NPC, recompensa contra outras nações, capitão em guerra com a
	 * nação do NPC ou ser tratado como pirata por missão de corso ativa.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador candidato
	 * @return {@code true} quando o jogador pode ser alvo
	 */
	@Override
	public boolean elegivel(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (contexto.npcNavalIgnoraJogador(jogadorId, npc.nacao())) {
			return false;
		}
		if (invisivelParaMarinha(contexto, npc, jogadorId)) {
			return false;
		}
		int propria = contexto.recompensa(jogadorId, npc.nacao());
		int outras = contexto.recompensasDeOutrasNacoes(jogadorId, npc.nacao());
		return propria > 0 || outras > 0 || contexto.capitaoEmGuerraCom(jogadorId, npc.nacao())
				|| contexto.jogadorTratadoComoPirataPelaMissao(jogadorId, npc.nacao());
	}

	/**
	 * Regras de invisibilidade à Marinha: o jogador em Trinidad não é visto;
	 * em Tortuga, apenas NPCs franceses deixam de ver jogadores piratas quando
	 * há tabuleiro e a recompensa francesa do jogador é zero.
	 */
	private static boolean invisivelParaMarinha(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (contexto.jogadorNaZona(jogadorId, RegrasNpc.ZONA_TRINIDAD)) {
			return true;
		}
		return contexto.jogadorNaZona(jogadorId, RegrasNpc.ZONA_TORTUGA)
				&& npc.nacao() == Nacao.FRANCA && contexto.jogadorEhPirata(jogadorId)
				&& contexto.temTabuleiro() && contexto.recompensa(jogadorId, Nacao.FRANCA) == 0;
	}

	/**
	 * Vetor de prioridade {@code [recompensa própria, recompensas de outras
	 * nações, guerra (1/0), tratado como pirata por missão (1/0)]}.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador candidato
	 * @return vetor de quatro critérios
	 */
	@Override
	public int[] prioridade(ContextoNpc contexto, Npc npc, String jogadorId) {
		int propria = contexto.recompensa(jogadorId, npc.nacao());
		int outras = contexto.recompensasDeOutrasNacoes(jogadorId, npc.nacao());
		int guerra = contexto.capitaoEmGuerraCom(jogadorId, npc.nacao()) ? 1 : 0;
		int pirataMissao = contexto.jogadorTratadoComoPirataPelaMissao(jogadorId, npc.nacao()) ? 1 : 0;
		return new int[] { propria, outras, guerra, pirataMissao };
	}

	/**
	 * Valor de rastreio: a perícia Rastrear do NPC; com tabuleiro, usa o maior
	 * entre ela e a recompensa do jogador-alvo contra a nação do NPC.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorAlvo jogador que está sendo rastreado
	 * @return valor do teste de Rastrear do NPC
	 */
	@Override
	public int valorRastreio(ContextoNpc contexto, Npc npc, String jogadorAlvo) {
		int pericia = npc.pericias().rastrear();
		if (!contexto.temTabuleiro()) {
			return pericia;
		}
		return Math.max(pericia, contexto.recompensa(jogadorAlvo, npc.nacao()));
	}

	/**
	 * O NPC naval pode rastrear salvo quando há bloqueio por dois ou mais
	 * Man-o-War na mesma zona.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador na zona
	 * @return {@code true} quando o rastreio é permitido
	 */
	@Override
	public boolean podeRastrear(ContextoNpc contexto, Npc npc, String jogadorId) {
		return !RegrasNpc.manOWarBloqueiaRastreio(contexto, npc);
	}

	/**
	 * Cores Falsas aplica-se quando o jogador possui o efeito de rumor
	 * visível {@code CORES_FALSAS}.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando o rumor visível está ativo
	 */
	@Override
	public boolean coresFalsasAplicavel(ContextoNpc contexto, Npc npc, String jogadorId) {
		return contexto.possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.CORES_FALSAS);
	}

	/**
	 * Exige dois sucessos quando o jogador está na zona oficial de Nassau
	 * (Z01) ou quando Cores Falsas está ativo.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando dois sucessos são necessários
	 */
	@Override
	public boolean exigeDoisSucessos(ContextoNpc contexto, Npc npc, String jogadorId) {
		boolean nassau = contexto.zonaOficial(RegrasNpc.ZONA_NASSAU)
				&& RegrasNpc.ZONA_NASSAU.equals(contexto.zonaDoJogador(jogadorId));
		return nassau || coresFalsasAplicavel(contexto, npc, jogadorId);
	}

	/**
	 * Permite rerrolagem de Basse-Terre quando o NPC é francês e o jogador
	 * está na zona oficial Z06.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando a rerrolagem é permitida
	 */
	@Override
	public boolean permiteRerrolagemBasseTerre(ContextoNpc contexto, Npc npc, String jogadorId) {
		return npc.nacao() == Nacao.FRANCA && contexto.zonaOficial(RegrasNpc.ZONA_BASSE_TERRE)
				&& RegrasNpc.ZONA_BASSE_TERRE.equals(contexto.zonaDoJogador(jogadorId));
	}

	/**
	 * Consome o rumor visível {@code NOBRES_ESPANHOIS} para evitar o encontro
	 * com NPC espanhol.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando o rumor foi consumido; {@code false} para
	 *         outra nação ou sem o efeito visível
	 */
	@Override
	public boolean consumirNobresEspanhois(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (npc.nacao() != Nacao.ESPANHA) {
			return false;
		}
		return contexto.possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS)
				&& contexto.consumirRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS);
	}

	/**
	 * Na entrada, o NPC naval fica em guerra quando a nação da entrada está em
	 * guerra.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param entrada dados da entrada do NPC
	 * @return {@code true} quando a nação da entrada está em guerra
	 */
	@Override
	public boolean emGuerraNaEntrada(ContextoNpc contexto, EntradaNpc entrada) {
		return contexto.nacaoEmGuerra(entrada.nacao());
	}

	/**
	 * Atualiza a embarcação naval: {@code MAN_O_WAR} se a nação está em
	 * guerra; {@code FRAGATA} caso contrário.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC naval a atualizar
	 */
	@Override
	public void atualizarEmbarcacao(ContextoNpc contexto, Npc npc) {
		npc.definirEmbarcacao(contexto.nacaoEmGuerra(npc.nacao()) ? TipoNavio.MAN_O_WAR : TipoNavio.FRAGATA);
	}

	/**
	 * Registra {@code +1} de recompensa da nação naval derrotada quando a
	 * nação do NPC é conhecida.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param vencedorId jogador vencedor
	 * @param npc NPC derrotado
	 */
	@Override
	public void aoDerrotar(ContextoNpc contexto, String vencedorId, Npc npc) {
		if (npc.nacao() != null && npc.nacao() != Nacao.DESCONHECIDA) {
			contexto.registrarRecompensaPorDerrotaNaval(vencedorId, npc.nacao());
		}
	}

	/**
	 * Monta o saque de embarcação naval: compra até 3 cartas de carga do
	 * baralho (enquanto houver preparação), soma o {@code saqueOuro} de cada
	 * uma e descarta aleatoriamente tantas cartas quantos forem os impactos em
	 * {@code CARGA} do NPC; as cartas restantes viram carga do saque.
	 *
	 * <p>Efeitos colaterais: retira cartas do baralho de carga e descarta
	 * cartas via contexto.</p>
	 *
	 * @param contexto operações de NPC no agregado
	 * @param vencedorId jogador vencedor
	 * @param npc NPC naval derrotado
	 * @return oportunidade de saque do tipo {@code EMBARCACAO_NAVAL}
	 */
	@Override
	public Saque.Oportunidade criarOportunidadeSaque(ContextoNpc contexto, String vencedorId, Npc npc) {
		int impactos = npc.dano(LocalImpacto.CARGA);
		List<Carta> compradas = new ArrayList<>();
		int ouro = 0;
		for (int i = 0; i < 3 && contexto.temPreparacao(); i++) {
			Optional<Carta> comprada = contexto.comprarCartaCarga();
			if (comprada.isEmpty()) {
				break;
			}
			compradas.add(comprada.get());
			ouro += comprada.get().detalhes().saqueOuro();
		}
		List<Carta> restantes = new ArrayList<>(compradas);
		for (int i = 0; i < impactos && !restantes.isEmpty(); i++) {
			Carta descartada = restantes.remove(contexto.proximoInt(restantes.size()));
			contexto.descartarCartaCarga(descartada);
		}
		List<Carga> cargas = new ArrayList<>();
		for (Carta carta : restantes) {
			cargas.add(new Carga(carta.id(), contexto.mercadoriaDaCargaId(carta.id())));
		}
		return RegrasNpc.oportunidadeSaque(contexto, npc, vencedorId, Saque.TipoAlvo.EMBARCACAO_NAVAL, ouro,
				cargas, impactos);
	}

	/**
	 * NPC naval não concede prêmio em ouros (apenas recompensa de nação).
	 *
	 * @param embarcacao tipo da embarcação
	 * @return sempre 0
	 */
	@Override
	public int premioDerrota(TipoNavio embarcacao) {
		return 0;
	}
}
