package com.dsg.nexusmod.mermar.aplicacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoCartaPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoCombatePartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoComandosPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoCriacaoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoDecisaoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoEstadoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoPortoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoPreparacaoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoTurnoPartida;
import com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoVisaoPartida;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PartidaId;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Fachada dos casos de uso autoritativos da partida. Recebe intenções
 * tipadas, aplica-as ao agregado validando identidade e sequência e devolve
 * resultados/snapshots autorizados. É a mesma fachada usada pelo servidor, pelo
 * adaptador local e pela política de jogadores automáticos.
 *
 * <p>Mantém a API pública compatível e delega cada operação ao caso de uso da
 * sua área em {@code aplicacao.caso}; a regra permanece em
 * {@link Partida} e nos handlers tipados.</p>
 *
 * <p>Concorrência: esta fachada não possui lock próprio; toda validação de
 * identidade/sequência, idempotência e mutação ocorre sob o monitor intrínseco
 * de {@link Partida}. As sobrecargas tipadas (D-022) apenas convertem Value
 * Objects ({@code JogadorId}, {@code ZonaId}, etc.) para a representação
 * String e delegam à mesma operação, sem alterar comportamento. Métodos de
 * comando devolvem {@link ResultadoJogo} (inclusive rejeições e duplicados);
 * violações de identidade/sequência e regras fatais propagam
 * {@code RegraJogoException}.</p>
 */
public final class ServicoPartida {

	private final CasoUsoEstadoPartida estado;
	private final CasoUsoComandosPartida comandos;
	private final CasoUsoPreparacaoPartida preparacao;
	private final CasoUsoDecisaoPartida decisoes;
	private final CasoUsoTurnoPartida turno;
	private final CasoUsoCartaPartida cartas;
	private final CasoUsoPortoPartida porto;
	private final CasoUsoCombatePartida combate;
	private final CasoUsoVisaoPartida visoes;

	public ServicoPartida(Partida partida) {
		Objects.requireNonNull(partida, "partida é obrigatória");
		this.estado = new CasoUsoEstadoPartida(partida);
		this.comandos = new CasoUsoComandosPartida(partida);
		this.preparacao = new CasoUsoPreparacaoPartida(comandos);
		this.decisoes = new CasoUsoDecisaoPartida(comandos);
		this.turno = new CasoUsoTurnoPartida(comandos);
		this.cartas = new CasoUsoCartaPartida(comandos);
		this.porto = new CasoUsoPortoPartida(comandos);
		this.combate = new CasoUsoCombatePartida(comandos, decisoes);
		this.visoes = new CasoUsoVisaoPartida(partida);
	}

	/**
	 * Cria uma partida nova com sua preparação inicial e devolve o serviço
	 * autoritativo correspondente.
	 *
	 * @param partidaId identificador da partida
	 * @param jogadores jogadores participantes (ordem preservada)
	 * @param catalogo catálogo de cartas/capitaes/fichas
	 * @param aleatoriedade fonte de sorteio da preparação
	 * @param modoCapitaes modo de escolha inicial de capitães
	 * @param cardDrafting habilita o draft de cartas na preparação
	 * @return serviço que encapsula a partida criada
	 */
	public static ServicoPartida novo(String partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		return new ServicoPartida(CasoUsoCriacaoPartida.criar(partidaId, jogadores, catalogo,
				aleatoriedade, modoCapitaes, cardDrafting));
	}

	/** Sobrecarga tipada (D-022) da criação de serviço. */
	public static ServicoPartida novo(PartidaId partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		Objects.requireNonNull(partidaId, "partida é obrigatória");
		return novo(partidaId.value(), jogadores, catalogo, aleatoriedade, modoCapitaes, cardDrafting);
	}

	/** Envolve uma partida existente (ex.: reconstruída de persistência/teste). */
	public static ServicoPartida de(Partida partida) {
		return new ServicoPartida(partida);
	}

	/** Atalho para o agregado subjacente; uso restrito a composição/testes. */
	public Partida partida() {
		return estado.partida();
	}

	public String id() {
		return estado.id();
	}

	public List<String> jogadores() {
		return estado.jogadores();
	}

	public long versao() {
		return estado.versao();
	}

	public boolean encerrada() {
		return estado.encerrada();
	}

	/**
	 * Aplica uma intenção tipada como o jogador informado na sequência dada.
	 * A identidade e a ordem/unicidade de sequência são validadas pelo
	 * agregado; reenvio da última sequência é marcado como {@code duplicado}
	 * sem reaplicar efeitos.
	 *
	 * @param jogadorId identidade autenticada que envia o comando
	 * @param sequencia número sequencial positivo do comando do jogador
	 * @param intencao intenção tipada a aplicar
	 * @return resultado tipado da aplicação/rejeição/duplicidade
	 */
	public ResultadoJogo executar(String jogadorId, long sequencia, IntencaoJogo intencao) {
		return comandos.executar(jogadorId, sequencia, intencao);
	}

	/** Sobrecarga tipada (D-022) de execução de intenção. */
	public ResultadoJogo executar(JogadorId jogadorId, long sequencia, IntencaoJogo intencao) {
		return comandos.executar(jogadorId, sequencia, intencao);
	}

	/**
	 * Executa uma ação legada identificada apenas pelo nome da ação, sem
	 * campos extras; atalho de compatibilidade sobre
	 * {@link com.dsg.nexusmod.mermar.dominio.ComandoJogo#deAcao(String)}.
	 */
	public ResultadoJogo executar(String jogadorId, long sequencia, String acao) {
		return comandos.executar(jogadorId, sequencia, acao);
	}

	// Preparação, draft e sucessão
	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, TipoNavio navio) {
		return preparacao.escolherNavio(jogadorId, sequencia, navio);
	}

	/** Sobrecarga tipada (D-022) de escolha de embarcação. */
	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, TipoNavio navio) {
		return preparacao.escolherNavio(jogadorId, sequencia, navio);
	}

	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return preparacao.escolherNavio(jogadorId, sequencia, capitaoId, navio);
	}

	/** Sobrecarga tipada (D-022) de escolha de embarcação com capitão. */
	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		return preparacao.escolherNavio(jogadorId, sequencia, capitaoId, navio);
	}

	public ResultadoJogo escolherCapitaoDraft(String jogadorId, long sequencia, String capitaoId) {
		return preparacao.escolherCapitaoDraft(jogadorId, sequencia, capitaoId);
	}

	/** Sobrecarga tipada (D-022) de escolha de capitão no draft. */
	public ResultadoJogo escolherCapitaoDraft(JogadorId jogadorId, long sequencia, CapitaoId capitaoId) {
		return preparacao.escolherCapitaoDraft(jogadorId, sequencia, capitaoId);
	}

	public ResultadoJogo escolherSucessor(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return preparacao.escolherSucessor(jogadorId, sequencia, capitaoId, navio);
	}

	/** Sobrecarga tipada (D-022) de escolha de sucessor. */
	public ResultadoJogo escolherSucessor(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		return preparacao.escolherSucessor(jogadorId, sequencia, capitaoId, navio);
	}

	public ResultadoJogo escolherEvento(String jogadorId, long sequencia, String eventoId) {
		return preparacao.escolherEvento(jogadorId, sequencia, eventoId);
	}

	/** Sobrecarga tipada (D-022) de escolha de evento. */
	public ResultadoJogo escolherEvento(JogadorId jogadorId, long sequencia, EventoId eventoId) {
		return preparacao.escolherEvento(jogadorId, sequencia, eventoId);
	}

	// Decisões, turno, movimento e encerramento
	public ResultadoJogo confirmarResumo(String jogadorId, long sequencia, String resumoId) {
		return decisoes.confirmarResumo(jogadorId, sequencia, resumoId);
	}

	public ResultadoJogo confirmarRelatorioBatalha(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia,
				IntencaoJogo.confirmarRelatorioBatalha());
	}

	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao);
	}

	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	/** Sobrecarga tipada (D-022) de resolução de decisão. */
	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao);
	}

	/** Sobrecarga tipada (D-022) de resolução de decisão. */
	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao,
			List<Integer> dados) {
		return decisoes.resolverDecisao(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId) {
		return turno.mover(jogadorId, sequencia, zonaId);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId, String portoId) {
		return turno.mover(jogadorId, sequencia, zonaId, portoId);
	}

	/** Sobrecarga tipada (D-022) de movimento. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId) {
		return turno.mover(jogadorId, sequencia, zonaId);
	}

	/** Sobrecarga tipada (D-022) de movimento com porto opcional. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId, PortoId portoId) {
		return turno.mover(jogadorId, sequencia, zonaId, portoId);
	}

	public ResultadoJogo rastrear(String jogadorId, long sequencia, String alvo) {
		return turno.rastrear(jogadorId, sequencia, alvo);
	}

	public ResultadoJogo investigarRumor(String jogadorId, long sequencia, String rumorId) {
		return turno.investigarRumor(jogadorId, sequencia, rumorId);
	}

	public ResultadoJogo passar(String jogadorId, long sequencia) {
		return turno.passar(jogadorId, sequencia);
	}

	public ResultadoJogo usarCartaGloria(String jogadorId, long sequencia, String cartaId) {
		return cartas.usarCartaGloria(jogadorId, sequencia, cartaId);
	}

	/** Sobrecarga tipada (D-022) de uso de carta de glória. */
	public ResultadoJogo usarCartaGloria(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		return cartas.usarCartaGloria(jogadorId, sequencia, cartaId);
	}

	public ResultadoJogo aposentar(String jogadorId, long sequencia) {
		return turno.aposentar(jogadorId, sequencia);
	}

	public ResultadoJogo declararVitoria(String jogadorId, long sequencia) {
		return turno.declararVitoria(jogadorId, sequencia);
	}

	public ResultadoJogo aplicarSaque(String jogadorId, long sequencia, String modo) {
		return turno.aplicarSaque(jogadorId, sequencia, modo);
	}

	public ResultadoJogo pagarPerdao(String jogadorId, long sequencia, String eventoId, Nacao nacao) {
		return turno.pagarPerdao(jogadorId, sequencia, eventoId, nacao);
	}

	/** Sobrecarga tipada (D-022) de pagamento de perdão. */
	public ResultadoJogo pagarPerdao(JogadorId jogadorId, long sequencia, EventoId eventoId, Nacao nacao) {
		return turno.pagarPerdao(jogadorId, sequencia, eventoId, nacao);
	}

	public ResultadoJogo enterrarOuro(String jogadorId, long sequencia, int quantidade) {
		return turno.enterrarOuro(jogadorId, sequencia, quantidade);
	}

	/** Sobrecarga tipada (D-022) de enterro de ouro. */
	public ResultadoJogo enterrarOuro(JogadorId jogadorId, long sequencia, Ouro quantidade) {
		return turno.enterrarOuro(jogadorId, sequencia, quantidade);
	}

	// Porto, comércio, estaleiro, rumores e missões
	public ResultadoJogo abrirAcaoPorto(String jogadorId, long sequencia) {
		return porto.abrirAcaoPorto(jogadorId, sequencia);
	}

	public ResultadoJogo vender(String jogadorId, long sequencia, List<String> cargas) {
		return porto.vender(jogadorId, sequencia, cargas);
	}

	public ResultadoJogo consultarOfertaCompra(String jogadorId, long sequencia) {
		return porto.consultarOfertaCompra(jogadorId, sequencia);
	}

	public ResultadoJogo comprar(String jogadorId, long sequencia, List<String> cargas) {
		return porto.comprar(jogadorId, sequencia, cargas);
	}

	public ResultadoJogo comprarNavio(String jogadorId, long sequencia, TipoNavio tipo) {
		return porto.comprarNavio(jogadorId, sequencia, tipo);
	}

	public ResultadoJogo reparar(String jogadorId, long sequencia, LocalImpacto local, int pontos) {
		return porto.reparar(jogadorId, sequencia, local, pontos);
	}

	public ResultadoJogo comprarModificacao(String jogadorId, long sequencia) {
		return porto.comprarModificacao(jogadorId, sequencia);
	}

	public ResultadoJogo reativarCasco(String jogadorId, long sequencia) {
		return porto.reativarCasco(jogadorId, sequencia);
	}

	public ResultadoJogo armaEspecial(String jogadorId, long sequencia, String operacao, String armaId) {
		return porto.armaEspecial(jogadorId, sequencia, operacao, armaId);
	}

	public ResultadoJogo recrutarTestar(String jogadorId, long sequencia) {
		return porto.recrutarTestar(jogadorId, sequencia);
	}

	public ResultadoJogo recrutarConfirmar(String jogadorId, long sequencia, int tripulantes) {
		return porto.recrutarConfirmar(jogadorId, sequencia, tripulantes);
	}

	public ResultadoJogo recrutarCancelar(String jogadorId, long sequencia) {
		return porto.recrutarCancelar(jogadorId, sequencia);
	}

	public ResultadoJogo obterRumor(String jogadorId, long sequencia) {
		return porto.obterRumor(jogadorId, sequencia);
	}

	public ResultadoJogo investigarRumorNoPorto(String jogadorId, long sequencia) {
		return porto.investigarRumorNoPorto(jogadorId, sequencia);
	}

	public ResultadoJogo reivindicarMissao(String jogadorId, long sequencia, String missaoId) {
		return porto.reivindicarMissao(jogadorId, sequencia, missaoId);
	}

	public ResultadoJogo progressoMissao(String jogadorId, long sequencia, String missaoId) {
		return porto.progressoMissao(jogadorId, sequencia, missaoId);
	}

	public ResultadoJogo concluirMissao(String jogadorId, long sequencia, String missaoId) {
		return porto.concluirMissao(jogadorId, sequencia, missaoId);
	}

	public ResultadoJogo contratarEspecialista(String jogadorId, long sequencia, String cartaId) {
		return porto.contratarEspecialista(jogadorId, sequencia, cartaId);
	}

	/** Sobrecarga tipada (D-022) de contratação de especialista. */
	public ResultadoJogo contratarEspecialista(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		return porto.contratarEspecialista(jogadorId, sequencia, cartaId);
	}

	// Combate (decisões e disponibilidade autoritativa)
	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return combate.declararCombate(jogadorId, sequencia, decisaoId, opcao);
	}

	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return combate.declararCombate(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	public Combate iniciarCombateNaval(String agressorId, String defensorId) {
		return combate.iniciarCombateNaval(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022) de início de combate naval entre jogadores. */
	public Combate iniciarCombateNaval(JogadorId agressorId, JogadorId defensorId) {
		return combate.iniciarCombateNaval(agressorId, defensorId);
	}

	public Combate iniciarCombate(String agressorId, String defensorId) {
		return combate.iniciarCombate(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022) de início de combate entre jogadores. */
	public Combate iniciarCombate(JogadorId agressorId, JogadorId defensorId) {
		return combate.iniciarCombate(agressorId, defensorId);
	}

	// Consultas autorizadas
	/**
	 * Retorna a visão completa autorizada para o jogador (pública + privada do
	 * próprio jogador + preparação/decisão pendente), sem revelar dados de
	 * outros participantes.
	 */
	public VisaoJogador visaoPara(String jogadorId) {
		return visoes.visaoPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoJogador visaoPara(JogadorId jogadorId) {
		return visoes.visaoPara(jogadorId);
	}

	/** Visão pública da partida (sem dados secretos do porão/objetivos). */
	public VisaoPublica visaoPublicaPara(String jogadorId) {
		return visoes.visaoPublicaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPublica visaoPublicaPara(JogadorId jogadorId) {
		return visoes.visaoPublicaPara(jogadorId);
	}

	/** Visão privada exclusiva do jogador informado. */
	public VisaoPrivada visaoPrivadaPara(String jogadorId) {
		return visoes.visaoPrivadaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPrivada visaoPrivadaPara(JogadorId jogadorId) {
		return visoes.visaoPrivadaPara(jogadorId);
	}

	/** Visão de preparação do jogador; vazia quando não há preparação. */
	public Optional<VisaoPreparacao> preparacaoPara(String jogadorId) {
		return visoes.preparacaoPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<VisaoPreparacao> preparacaoPara(JogadorId jogadorId) {
		return visoes.preparacaoPara(jogadorId);
	}

	/** Decisão pendente atual (global da partida), se houver. */
	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return visoes.decisaoPendente();
	}

	/** Resumo de início de turno não lido do jogador, se pendente. */
	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return visoes.resumoInicioTurno(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(JogadorId jogadorId) {
		return visoes.resumoInicioTurno(jogadorId);
	}

	/** Zonas/portos alcançáveis pelo jogador no turno atual. */
	public List<PosicaoNavio> destinosMovimento(String jogadorId) {
		return visoes.destinosMovimento(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public List<PosicaoNavio> destinosMovimento(JogadorId jogadorId) {
		return visoes.destinosMovimento(jogadorId);
	}

	public int acoesRestantes() {
		return visoes.acoesRestantes();
	}

	public String jogadorAtivo() {
		return visoes.jogadorAtivo();
	}

	/** Última sequência aplicada pelo jogador; base para o próximo comando. */
	public long ultimaSequencia(String jogadorId) {
		return visoes.ultimaSequencia(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public long ultimaSequencia(JogadorId jogadorId) {
		return visoes.ultimaSequencia(jogadorId);
	}
}
