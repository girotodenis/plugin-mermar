package com.dsg.nexusmod.mermar.dominio.efeito.contexto;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.MotivoGloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Adaptador de contextos de efeito sobre uma {@link Partida}.
 *
 * <p>É a única classe do pacote {@code dominio.efeito} que importa
 * {@code Partida}. Implementa simultaneamente
 * {@link ContextoEfeitoRumor}, {@link ContextoEfeitoGloria},
 * {@link ContextoEfeitoEvento} e {@link ContextoEfeitoMissao}, encaminhando
 * cada operação ao acesso interno de efeitos ({@link Partida.AcessoEfeitos}) ou
 * aos métodos públicos do agregado (recompensas, glória pública, eventos, NPCs
 * e combate de tripulação).</p>
 *
 * <p>O adaptador não mantém estado próprio além das referências à partida e ao
 * acesso de efeitos; toda validação, mutação e serialização permanecem no
 * agregado. As sobrecargas tipadas (D-022) herdadas de mais de um contexto são
 * reimplementadas neste arquivo apenas para desambiguação, delegando às mesmas
 * operações {@code String} (D-011).</p>
 */
public final class ContextoEfeitoPartida
		implements ContextoEfeitoRumor, ContextoEfeitoGloria, ContextoEfeitoEvento, ContextoEfeitoMissao {

	private final Partida partida;
	private final Partida.AcessoEfeitos acesso;

	/**
	 * Cria o adaptador para a partida informada.
	 *
	 * @param partida partida dona do estado e das regras
	 * @throws NullPointerException se {@code partida} for nula
	 */
	public ContextoEfeitoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
		this.acesso = partida.acessoEfeitos();
	}

	@Override
	public void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao, List<String> opcoes,
			DadosEscolhaGloria dados, List<Integer> dadosSelecionaveis) {
		acesso.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes, dados, dadosSelecionaveis);
	}

	@Override
	public void registrarProtecaoInicioCombate(String jogadorId, String nomeCarta, String acao,
			boolean bloqueiaArmasLongoAlcance) {
		acesso.registrarProtecaoInicioCombate(jogadorId, nomeCarta, acao, bloqueiaArmasLongoAlcance);
	}

	@Override
	public void solicitarEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados) {
		acesso.solicitarEscolhaRumor(jogadorId, rumor, descricao, opcoes, dados);
	}

	@Override
	public void adicionarAcoesNoTurno(String jogadorId, int quantidade) {
		acesso.adicionarAcoesNoTurno(jogadorId, quantidade);
	}

	@Override
	public void adicionarCartaGloria(String jogadorId, Carta carta) {
		acesso.adicionarCartaGloria(jogadorId, carta);
	}

	@Override
	public void adicionarPostoMissao(String jogadorId, String missaoId, String portoId) {
		acesso.adicionarPostoMissao(jogadorId, missaoId, portoId);
	}

	@Override
	public int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo) {
		return partida.adicionarRecompensa(jogadorId, nacao, pontos, motivo);
	}

	@Override
	public void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
		acesso.adicionarRumorSecreto(jogadorId, rumor);
	}

	@Override
	public void adicionarRumorVisivel(String jogadorId, Rumor rumor) {
		acesso.adicionarRumorVisivel(jogadorId, rumor);
	}

	@Override
	public void agendarEntradaNpc(int rodada, EntradaNpc entrada) {
		acesso.agendarEntradaNpc(rodada, entrada);
	}

	@Override
	public ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria) {
		return acesso.aplicarEfeitoGloria(jogadorId, sequencia, gloria);
	}

	@Override
	public void aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local) {
		acesso.aplicarUmPontoDanoParticipante(participanteId, local);
	}

	@Override
	public void aplicarUmPontoDanoTripulacao(String jogadorId) {
		acesso.aplicarUmPontoDanoTripulacao(jogadorId);
	}

	@Override
	public void ativarBeneficioMissao(String jogadorId, String codigo) {
		acesso.ativarBeneficioMissao(jogadorId, codigo);
	}

	@Override
	public List<String> ativarNpcsDoEvento(Evento evento) {
		return acesso.ativarNpcsDoEvento(evento);
	}

	@Override
	public void atualizarDestinoCartaRumor(String jogadorId, boolean cartaMantida, boolean cartaDescartada) {
		acesso.atualizarDestinoCartaRumor(jogadorId, cartaMantida, cartaDescartada);
	}

	@Override
	public int cancelarImpactoPendente(String jogadorId) {
		return acesso.cancelarImpactoPendente(jogadorId);
	}

	@Override
	public int cancelarImpactoPendenteForaTripulacao(String jogadorId) {
		return acesso.cancelarImpactoPendenteForaTripulacao(jogadorId);
	}

	@Override
	public int capacidadeDeCarga(String jogadorId) {
		return acesso.capacidadeDeCarga(jogadorId);
	}

	@Override
	public boolean capitaoMorto(String jogadorId) {
		return partida.capitaoMorto(jogadorId);
	}

	@Override
	public List<Carga> cargaDe(String jogadorId) {
		return acesso.cargaDe(jogadorId);
	}

	@Override
	public Carta cartaCargaPorId(String cargaId) {
		return acesso.cartaCargaPorId(cargaId);
	}

	@Override
	public List<Carta> cartasGloria(String jogadorId) {
		return acesso.cartasGloria(jogadorId);
	}

	@Override
	public int cartasRestantes(TipoCarta tipo) {
		return acesso.cartasRestantes(tipo);
	}

	@Override
	public Optional<Carta> comprarCarta(TipoCarta tipo) {
		return acesso.comprarCarta(tipo);
	}

	@Override
	public List<String> concederCargaMissao(String jogadorId, int quantidade) {
		return acesso.concederCargaMissao(jogadorId, quantidade);
	}

	@Override
	public int concederCargasDoBaralho(String jogadorId, int quantidade) {
		return acesso.concederCargasDoBaralho(jogadorId, quantidade);
	}

	@Override
	public boolean concederGloriaPublica(String jogadorId, MotivoGloria motivo) {
		return partida.concederGloriaPublica(jogadorId, motivo);
	}

	@Override
	public void consumirAcaoNoTurno(String jogadorId) {
		acesso.consumirAcaoNoTurno(jogadorId);
	}

	@Override
	public boolean consumirRumorVisivel(String jogadorId, String codigo) {
		return acesso.consumirRumorVisivel(jogadorId, codigo);
	}

	@Override
	public int contadorMissao(String jogadorId, String missaoId) {
		return acesso.contadorMissao(jogadorId, missaoId);
	}

	@Override
	public ContextoUso contextoUso() {
		return partida.contextoUso();
	}

	@Override
	public int danoDe(String jogadorId, LocalImpacto local) {
		return acesso.danoDe(jogadorId, local);
	}

	@Override
	public int debitarOuroNoPorto(String jogadorId, int custo) {
		return acesso.debitarOuroNoPorto(jogadorId, custo);
	}

	@Override
	public void definirCarga(String jogadorId, List<Carga> cargas) {
		acesso.definirCarga(jogadorId, cargas);
	}

	@Override
	public void definirDano(String jogadorId, LocalImpacto local, int pontos) {
		acesso.definirDano(jogadorId, local, pontos);
	}

	@Override
	public void definirEspecialistas(String jogadorId, List<Especialista> especialistas) {
		acesso.definirEspecialistas(jogadorId, especialistas);
	}

	@Override
	public void definirGuerra(Nacao primeira, Nacao segunda) {
		partida.definirGuerra(primeira, segunda);
	}

	@Override
	public void definirNacaoPorto(String portoId, Nacao nacao) {
		acesso.definirNacaoPorto(portoId, nacao);
	}

	@Override
	public void definirOuro(String jogadorId, int ouro) {
		acesso.definirOuro(jogadorId, ouro);
	}

	@Override
	public void definirPrazoMissao(String jogadorId, String missaoId, int prazo) {
		acesso.definirPrazoMissao(jogadorId, missaoId, prazo);
	}

	@Override
	public int definirRecompensa(String jogadorId, Nacao nacao, int nivel) {
		return acesso.definirRecompensa(jogadorId, nacao, nivel);
	}

	@Override
	public void definirTripulacaoAtual(String jogadorId, int tripulacao) {
		acesso.definirTripulacaoAtual(jogadorId, tripulacao);
	}

	@Override
	public void derrotarCapitao(String jogadorId) {
		acesso.derrotarCapitao(jogadorId);
	}

	@Override
	public Carga descartarCargaAleatoria(String jogadorId) {
		return acesso.descartarCargaAleatoria(jogadorId);
	}

	@Override
	public void descartarCartaCarga(Carta carta) {
		acesso.descartarCartaCarga(carta);
	}

	@Override
	public void descartarCartaCarga(String cargaId) {
		acesso.descartarCartaCarga(cargaId);
	}

	@Override
	public void descartarCartaGloria(String donoId, Carta carta) {
		acesso.descartarCartaGloria(donoId, carta);
	}

	@Override
	public void descartarCartaRumor(Carta carta) {
		acesso.descartarCartaRumor(carta);
	}

	@Override
	public Rumor efeitoRumorAtivo(String jogadorId, String codigo) {
		return acesso.efeitoRumorAtivo(jogadorId, codigo);
	}

	@Override
	public Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId) {
		return acesso.efeitoRumorTurnoNoPorto(jogadorId, codigo, portoId);
	}

	@Override
	public boolean ehPirata(String jogadorId) {
		return partida.ehPirata(jogadorId);
	}

	@Override
	public boolean emCombateOuAtaqueMercante() {
		return acesso.emCombateOuAtaqueMercante();
	}

	@Override
	public int embaralharDescarteGloria() {
		return acesso.embaralharDescarteGloria();
	}

	@Override
	public OptionalInt encerrarAtaqueMercante(String jogadorId) {
		return acesso.encerrarAtaqueMercante(jogadorId);
	}

	@Override
	public void encerrarGuerras() {
		acesso.encerrarGuerras();
	}

	@Override
	public void encerrarTurnoDoJogador(String jogadorId) {
		acesso.encerrarTurnoDoJogador(jogadorId);
	}

	@Override
	public List<Especialista> especialistasDe(String jogadorId) {
		return partida.especialistasDe(jogadorId);
	}

	@Override
	public Optional<Evento> eventoClemenciaAtivo() {
		return acesso.eventoClemenciaAtivo();
	}

	@Override
	public List<Evento> eventosVigentes() {
		return acesso.eventosVigentes();
	}

	@Override
	public TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto) {
		return acesso.executarTestePericia(jogadorId, pericia, contexto);
	}

	@Override
	public void exigirAtividadeMissaoNaoUsada(String jogadorId, long sequencia) {
		acesso.exigirAtividadeMissaoNaoUsada(jogadorId, sequencia);
	}

	@Override
	public boolean falharMissao(Missao missao, String jogadorId, String motivo) {
		return acesso.falharMissao(missao, jogadorId, motivo);
	}

	@Override
	public TestePericia forcarSucessoUltimoTeste(TestePericia original) {
		return acesso.forcarSucessoUltimoTeste(original);
	}

	@Override
	public void guardarNacaoPortoAnterior(String eventoId, Nacao nacao) {
		acesso.guardarNacaoPortoAnterior(eventoId, nacao);
	}

	@Override
	public boolean ignoraTempestades(String jogadorId) {
		return acesso.ignoraTempestades(jogadorId);
	}

	@Override
	public int impactosCombateAtual() {
		return acesso.impactosCombateAtualQuantidade();
	}

	@Override
	public int incrementarContadorMissao(String jogadorId, String missaoId) {
		return acesso.incrementarContadorMissao(jogadorId, missaoId);
	}

	@Override
	public Tripulacao iniciarCombateTripulacao(String jogadorId, String adversarioId, int tripulacaoAdversario,
			int liderancaAdversario) {
		return partida.iniciarCombateTripulacao(jogadorId, adversarioId, tripulacaoAdversario, liderancaAdversario);
	}

	@Override
	public void incrementarVersao() {
		acesso.incrementarVersao();
	}

	@Override
	public void inserirNpc(Npc npc) {
		partida.inserirNpc(npc);
	}

	@Override
	public int intensidadeTempestadeAtual() {
		return acesso.intensidadeTempestadeAtual();
	}

	@Override
	public List<String> jogadores() {
		return partida.jogadores();
	}

	@Override
	public int limiteMaoGloria(String jogadorId) {
		return acesso.limiteMaoGloria(jogadorId);
	}

	@Override
	public int limiteRumores(String jogadorId) {
		return acesso.limiteRumores(jogadorId);
	}

	@Override
	public boolean localDestruido(String jogadorId, LocalImpacto local) {
		return acesso.localDestruido(jogadorId, local);
	}

	@Override
	public Optional<Missao> missaoAtivaDoJogador(String jogadorId) {
		return acesso.missaoAtivaDoJogador(jogadorId);
	}

	@Override
	public Optional<Missao> missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo) {
		return acesso.missaoAtivaDoTipo(jogadorId, tipo);
	}

	@Override
	public void moverNpc(Npc npc, String zonaId) {
		acesso.moverNpc(npc, zonaId);
	}

	@Override
	public Nacao nacaoDe(String valor) {
		return acesso.nacaoDe(valor);
	}

	@Override
	public Navio navioDoJogador(String jogadorId) {
		return acesso.navioDoJogador(jogadorId);
	}

	@Override
	public Optional<Npc> npcPorId(String npcId) {
		return partida.npcPorId(npcId);
	}

	@Override
	public List<Npc> npcs() {
		return partida.npcs();
	}

	@Override
	public List<Npc> npcsAtivos() {
		return partida.npcs();
	}

	@Override
	public void inserirNpcMissao(Npc npc) {
		partida.inserirNpcMissao(npc);
	}

	@Override
	public boolean removerNpc(String npcId) {
		return partida.removerNpc(npcId);
	}

	@Override
	public String nomeZona(String zonaId) {
		return acesso.nomeZona(zonaId);
	}

	@Override
	public Optional<ContextoEfeitoMissao.NpcMissao> npcMissaoDe(String jogadorId) {
		return acesso.npcMissaoDe(jogadorId).map(ContextoEfeitoPartida::npcMissao);
	}

	@Override
	public void agendarNpcMissao(String jogadorId, String missaoId, String npcId) {
		acesso.agendarNpcMissao(jogadorId, missaoId, npcId);
	}

	@Override
	public void marcarNpcMissaoColocada(String jogadorId, String missaoId, String zonaId, String npcId) {
		acesso.marcarNpcMissaoColocada(jogadorId, missaoId, zonaId, npcId);
	}

	@Override
	public Optional<ContextoEfeitoMissao.NpcMissao> removerNpcMissao(String jogadorId) {
		return acesso.removerNpcMissao(jogadorId).map(ContextoEfeitoPartida::npcMissao);
	}

	@Override
	public Set<String> zonasTestadasMissao(String jogadorId, String missaoId) {
		return acesso.zonasTestadasMissao(jogadorId, missaoId);
	}

	@Override
	public boolean registrarZonaTestadaMissao(String jogadorId, String missaoId, String zonaId) {
		return acesso.registrarZonaTestadaMissao(jogadorId, missaoId, zonaId);
	}

	@Override
	public void limparZonasTestadasMissao(String jogadorId, String missaoId) {
		acesso.limparZonasTestadasMissao(jogadorId, missaoId);
	}

	private static ContextoEfeitoMissao.NpcMissao npcMissao(
			com.dsg.nexusmod.mermar.dominio.estado.EfeitosPersistentes.NpcMissao registro) {
		return new ContextoEfeitoMissao.NpcMissao(registro.jogadorId(), registro.missaoId(),
				registro.npcId(), registro.zonaId(), registro.colocado());
	}

	@Override
	public boolean npcEmEscoltaAtiva(String npcId) {
		return partida.npcEmEscoltaAtiva(npcId);
	}

	@Override
	public String oponenteCombate(String jogadorId) {
		return acesso.oponenteCombate(jogadorId);
	}

	@Override
	public String origemCarga(String jogadorId, String cargaId) {
		return acesso.origemCarga(jogadorId, cargaId);
	}

	@Override
	public int ouroDe(String jogadorId) {
		return acesso.ouroDe(jogadorId);
	}

	@Override
	public boolean perdaoUsado(String eventoId, String jogadorId) {
		return acesso.perdaoUsado(eventoId, jogadorId);
	}

	@Override
	public void permitirAcumularQualquerPorto(String jogadorId) {
		acesso.permitirAcumularQualquerPorto(jogadorId);
	}

	@Override
	public boolean portaBloqueadaPorPraga(String portoId) {
		return acesso.portaBloqueadaPorPraga(portoId);
	}

	@Override
	public Optional<Porto> porto(String portoId) {
		return acesso.porto(portoId);
	}

	@Override
	public String portoDoLocal(String local) {
		return acesso.portoDoLocal(local);
	}

	@Override
	public boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId) {
		return acesso.portoEhDoEfeitoVisivel(jogadorId, codigo, portoId);
	}

	@Override
	public boolean portoEhFrances(String portoId) {
		return acesso.portoEhFrances(portoId);
	}

	@Override
	public boolean alvoEhPirata(String alvoId) {
		return acesso.alvoEhPirata(alvoId);
	}

	@Override
	public Set<String> portosMissao(String jogadorId, String missaoId) {
		return acesso.portosMissao(jogadorId, missaoId);
	}

	@Override
	public Optional<PosicaoNavio> posicaoDe(String jogadorId) {
		return acesso.posicaoDe(jogadorId);
	}

	@Override
	public boolean possuiAcoesNoTurno(String jogadorId) {
		return acesso.possuiAcoesNoTurno(jogadorId);
	}

	@Override
	public boolean possuiBeneficioMissao(String jogadorId, String codigo) {
		return acesso.possuiBeneficioMissao(jogadorId, codigo);
	}

	@Override
	public boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo) {
		return acesso.possuiEfeitoRumorVisivel(jogadorId, codigo);
	}

	@Override
	public boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
		return acesso.possuiEspecialista(jogadorId, tipo);
	}

	@Override
	public boolean possuiGuerraAtiva() {
		return acesso.possuiGuerraAtiva();
	}

	@Override
	public boolean possuiPreparacao() {
		return acesso.possuiPreparacao();
	}

	@Override
	public boolean possuiTabuleiro() {
		return acesso.possuiTabuleiro();
	}

	@Override
	public int prazoMissao(String jogadorId, String missaoId) {
		return acesso.prazoMissao(jogadorId, missaoId);
	}

	@Override
	public void protegerSobrevivente(String jogadorId) {
		acesso.protegerSobrevivente(jogadorId);
	}

	@Override
	public String proximoIdDecisao(String prefixo) {
		return acesso.proximoIdDecisao(prefixo);
	}

	@Override
	public int proximoInt(int limite) {
		return acesso.proximoInt(limite);
	}

	@Override
	public int recompensaDe(String jogadorId, Nacao nacao) {
		return acesso.recompensaDe(jogadorId, nacao);
	}

	@Override
	public int limiteRecompensaPorNacao() {
		return Partida.LIMITE_RECOMPENSA_POR_NACAO;
	}

	@Override
	public void reduzirAcoesNoTurno(String jogadorId, int quantidade) {
		acesso.reduzirAcoesNoTurno(jogadorId, quantidade);
	}

	@Override
	public void registrarAtividadeMissao(String jogadorId) {
		acesso.registrarAtividadeMissao(jogadorId);
	}

	@Override
	public void registrarDemandasPraga(String eventoId, List<Ficha> fichas) {
		acesso.registrarDemandasPraga(eventoId, fichas);
	}

	@Override
	public void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor) {
		acesso.registrarEfeitoRumorTurno(jogadorId, rumor);
	}

	@Override
	public void registrarEventoPublico(String jogadorId, String acao, String detalhePublico) {
		partida.registrarEventoPublico(jogadorId, acao, detalhePublico);
	}

	@Override
	public void registrarMensagemPrivada(String jogadorId, String texto) {
		partida.registrarMensagemPrivada(jogadorId, texto);
	}

	@Override
	public void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
		acesso.registrarOrigemCarga(jogadorId, cargaId, portoId);
	}

	@Override
	public void registrarPerdaoUsado(String eventoId, String jogadorId) {
		acesso.registrarPerdaoUsado(eventoId, jogadorId);
	}

	@Override
	public void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
		acesso.registrarResolucaoGloria(jogadorId, gloria, resultado);
	}

	@Override
	public void registrarResolucaoIgnorada(Evento evento, String detalhe) {
		acesso.registrarResolucaoIgnorada(evento, detalhe);
	}

	@Override
	public void registrarUsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra) {
		acesso.registrarUsoGloria(jogadorId, carta, efeito, detalhe, extra);
	}

	@Override
	public RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem) {
		return acesso.rejeitar(jogadorId, sequencia, codigo, mensagem);
	}

	@Override
	public String reivindicarNavio(String jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos) {
		return acesso.reivindicarNavio(jogadorId, tipo, danos);
	}

	@Override
	public Optional<Carta> removerCartaGloria(String jogadorId, String cartaId) {
		return acesso.removerCartaGloria(jogadorId, cartaId);
	}

	@Override
	public void removerOrigemCarga(String jogadorId, String cargaId) {
		acesso.removerOrigemCarga(jogadorId, cargaId);
	}

	@Override
	public int removerRecompensa(String jogadorId, Nacao nacao, int pontos) {
		return partida.removerRecompensa(jogadorId, nacao, pontos);
	}

	@Override
	public boolean removerRumorSecreto(String jogadorId, String rumorId) {
		return acesso.removerRumorSecreto(jogadorId, rumorId);
	}

	@Override
	public int repararDanosJogador(String jogadorId, int limite) {
		return acesso.repararDanosJogador(jogadorId, limite);
	}

	@Override
	public void resolverEventoDaRodada(Evento evento, List<String> ativacoes) {
		acesso.resolverEventoDaRodada(evento, ativacoes);
	}

	@Override
	public List<Ficha> retirarFichasDemandaReserva(int quantidade) {
		return acesso.retirarFichasDemandaReserva(quantidade);
	}

	@Override
	public int rodadaAtual() {
		return acesso.rodadaAtualNumero();
	}

	@Override
	public Rolagem rolarDados(int quantidade) {
		return acesso.rolarDados(quantidade);
	}

	@Override
	public Rumor rumorSecretoPrincipal(String jogadorId) {
		return acesso.rumorSecretoPrincipal(jogadorId);
	}

	@Override
	public Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
		return acesso.rumorVisivelPorEfeito(jogadorId, codigo);
	}

	@Override
	public List<Rumor> rumoresSecretos(String jogadorId) {
		return acesso.rumoresSecretos(jogadorId);
	}

	@Override
	public int saldoDisponivelNoPorto(String jogadorId) {
		return acesso.saldoDisponivelNoPorto(jogadorId);
	}

	@Override
	public void sincronizarDanoTripulacao(String jogadorId) {
		acesso.sincronizarDanoTripulacao(jogadorId);
	}

	@Override
	public int tripulacaoAtualDe(String jogadorId) {
		return acesso.tripulacaoAtualDe(jogadorId);
	}

	@Override
	public boolean turnoDe(String jogadorId) {
		return acesso.turnoDe(jogadorId);
	}

	@Override
	public Optional<Carta> ultimaCartaGloriaDeOutroJogador(String jogadorId) {
		return acesso.ultimaCartaGloriaDeOutroJogador(jogadorId);
	}

	@Override
	public Optional<ContextoEfeitoGloria.UsoGloriaAnterior> ultimoUsoGloriaDeOutroJogador(String jogadorId) {
		return acesso.ultimoUsoGloriaDeOutroJogador(jogadorId);
	}

	@Override
	public int valorInicialNavio(TipoNavio tipo, LocalImpacto local) {
		return acesso.valorInicialNavio(tipo, local);
	}

	@Override
	public Optional<ZonaMaritima> zona(String zonaId) {
		return acesso.zona(zonaId);
	}

	@Override
	public boolean zonaAdjacente(String zonaId, String outraZonaId) {
		if (zonaId == null || outraZonaId == null || zonaId.isBlank() || outraZonaId.isBlank()) {
			return false;
		}
		String alvo = outraZonaId.trim();
		return acesso.zona(zonaId).map(zona -> zona.adjacenteA(alvo)).orElse(false)
				|| acesso.zona(alvo).map(zona -> zona.adjacenteA(zonaId.trim())).orElse(false);
	}

	@Override
	public String zonaDoPorto(String portoId) {
		return acesso.zonaDoPorto(portoId);
	}

	@Override
	public boolean zonaNaoConfirmadaNoTabuleiro(String zonaId) {
		return acesso.zonaNaoConfirmadaNoTabuleiro(zonaId);
	}

	// Resolução das sobrecargas tipadas herdadas de mais de um contexto:
	// delegam às mesmas implementações String, sem mudar comportamento.
	@Override
	public int ouroDe(JogadorId jogadorId) {
		return ouroDe(jogadorId.value());
	}

	@Override
	public void definirOuro(JogadorId jogadorId, Ouro ouro) {
		definirOuro(jogadorId.value(), ouro.value());
	}

	@Override
	public int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	@Override
	public int adicionarRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos, String motivo) {
		return adicionarRecompensa(jogadorId.value(), nacao, pontos.value(), motivo);
	}

	@Override
	public int removerRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos) {
		return removerRecompensa(jogadorId.value(), nacao, pontos.value());
	}

	@Override
	public int saldoDisponivelNoPorto(JogadorId jogadorId) {
		return saldoDisponivelNoPorto(jogadorId.value());
	}

	@Override
	public int debitarOuroNoPorto(JogadorId jogadorId, Ouro custo) {
		return debitarOuroNoPorto(jogadorId.value(), custo.value());
	}

	@Override
	public TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	@Override
	public List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	@Override
	public void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	@Override
	public List<Rumor> rumoresSecretos(JogadorId jogadorId) {
		return rumoresSecretos(jogadorId.value());
	}

	@Override
	public void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	@Override
	public boolean removerRumorSecreto(JogadorId jogadorId, String rumorId) {
		return removerRumorSecreto(jogadorId.value(), rumorId);
	}

	@Override
	public int limiteRumores(JogadorId jogadorId) {
		return limiteRumores(jogadorId.value());
	}

	@Override
	public boolean possuiEfeitoRumorVisivel(JogadorId jogadorId, String codigo) {
		return possuiEfeitoRumorVisivel(jogadorId.value(), codigo);
	}

	@Override
	public DecisaoId proximoDecisaoId(String prefixo) {
		return DecisaoId.de(proximoIdDecisao(prefixo));
	}

	@Override
	public int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	@Override
	public void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	@Override
	public void moverNpc(Npc npc, ZonaId zonaId) {
		moverNpc(npc, zonaId.value());
	}

	@Override
	public Optional<Porto> porto(PortoId portoId) {
		return porto(portoId.value());
	}

	@Override
	public Optional<PosicaoNavio> posicaoDe(JogadorId jogadorId) {
		return posicaoDe(jogadorId.value());
	}

	@Override
	public boolean turnoDe(JogadorId jogadorId) {
		return turnoDe(jogadorId.value());
	}

	@Override
	public void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	@Override
	public void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}

	@Override
	public RegraJogoException rejeitar(JogadorId jogadorId, long sequencia, String codigo, String mensagem) {
		return rejeitar(jogadorId.value(), sequencia, codigo, mensagem);
	}
}
