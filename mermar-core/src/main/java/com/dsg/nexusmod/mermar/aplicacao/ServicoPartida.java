package com.dsg.nexusmod.mermar.aplicacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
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
 */
public final class ServicoPartida {

	private final Partida partida;

	public ServicoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	public static ServicoPartida novo(String partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		Preparacao preparacao = new Preparacao(catalogo, jogadores, aleatoriedade, modoCapitaes, cardDrafting);
		return new ServicoPartida(new Partida(partidaId, jogadores, preparacao));
	}

	/** Sobrecarga tipada (D-022) da criação de serviço. */
	public static ServicoPartida novo(PartidaId partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		Objects.requireNonNull(partidaId, "partida é obrigatória");
		return novo(partidaId.value(), jogadores, catalogo, aleatoriedade, modoCapitaes, cardDrafting);
	}

	public static ServicoPartida de(Partida partida) {
		return new ServicoPartida(partida);
	}

	public Partida partida() {
		return partida;
	}

	public String id() {
		return partida.id();
	}

	public List<String> jogadores() {
		return partida.jogadores();
	}

	public long versao() {
		return partida.versao();
	}

	public boolean encerrada() {
		return partida.encerrada();
	}

	public ResultadoJogo executar(String jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		return ResultadoJogo.de(partida.aplicarComandoTipado(jogadorId, sequencia, intencao.tipada()));
	}

	/** Sobrecarga tipada (D-022) de execução de intenção. */
	public ResultadoJogo executar(JogadorId jogadorId, long sequencia, IntencaoJogo intencao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return executar(jogadorId.value(), sequencia, intencao);
	}

	public ResultadoJogo executar(String jogadorId, long sequencia, String acao) {
		return executar(jogadorId, sequencia, IntencaoJogo.de(
				com.dsg.nexusmod.mermar.dominio.ComandoJogo.deAcao(acao)));
	}

	// Preparação, draft e sucessão
	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(navio));
	}

	/** Sobrecarga tipada (D-022) de escolha de embarcação. */
	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return escolherNavio(jogadorId.value(), sequencia, navio);
	}

	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(capitaoId, navio));
	}

	/** Sobrecarga tipada (D-022) de escolha de embarcação com capitão. */
	public ResultadoJogo escolherNavio(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherNavio(jogadorId.value(), sequencia, capitaoId.value(), navio);
	}

	public ResultadoJogo escolherCapitaoDraft(String jogadorId, long sequencia, String capitaoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherCapitaoDraft(capitaoId));
	}

	/** Sobrecarga tipada (D-022) de escolha de capitão no draft. */
	public ResultadoJogo escolherCapitaoDraft(JogadorId jogadorId, long sequencia, CapitaoId capitaoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherCapitaoDraft(jogadorId.value(), sequencia, capitaoId.value());
	}

	public ResultadoJogo escolherSucessor(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherSucessor(capitaoId, navio));
	}

	/** Sobrecarga tipada (D-022) de escolha de sucessor. */
	public ResultadoJogo escolherSucessor(JogadorId jogadorId, long sequencia, CapitaoId capitaoId,
			TipoNavio navio) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(capitaoId, "capitão é obrigatório");
		return escolherSucessor(jogadorId.value(), sequencia, capitaoId.value(), navio);
	}

	public ResultadoJogo escolherEvento(String jogadorId, long sequencia, String eventoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherEvento(eventoId));
	}

	/** Sobrecarga tipada (D-022) de escolha de evento. */
	public ResultadoJogo escolherEvento(JogadorId jogadorId, long sequencia, EventoId eventoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return escolherEvento(jogadorId.value(), sequencia, eventoId.value());
	}

	// Decisões, turno, movimento e encerramento
	public ResultadoJogo confirmarResumo(String jogadorId, long sequencia, String resumoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.confirmarResumo(resumoId));
	}

	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao, List.of());
	}

	public ResultadoJogo resolverDecisao(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return executar(jogadorId, sequencia, IntencaoJogo.resolverDecisao(decisaoId, opcao, dados));
	}

	/** Sobrecarga tipada (D-022) de resolução de decisão. */
	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao, List.of());
	}

	/** Sobrecarga tipada (D-022) de resolução de decisão. */
	public ResultadoJogo resolverDecisao(JogadorId jogadorId, long sequencia, DecisaoId decisaoId, String opcao,
			List<Integer> dados) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(decisaoId, "decisão é obrigatória");
		return resolverDecisao(jogadorId.value(), sequencia, decisaoId.value(), opcao, dados);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId, String portoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.mover(zonaId, portoId));
	}

	/** Sobrecarga tipada (D-022) de movimento. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	/** Sobrecarga tipada (D-022) de movimento com porto opcional. */
	public ResultadoJogo mover(JogadorId jogadorId, long sequencia, ZonaId zonaId, PortoId portoId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(zonaId, "zona é obrigatória");
		return mover(jogadorId.value(), sequencia, zonaId.value(), portoId == null ? null : portoId.value());
	}

	public ResultadoJogo rastrear(String jogadorId, long sequencia, String alvo) {
		return executar(jogadorId, sequencia, IntencaoJogo.rastrear(alvo));
	}

	public ResultadoJogo investigarRumor(String jogadorId, long sequencia, String rumorId) {
		return executar(jogadorId, sequencia, IntencaoJogo.investigarRumor(rumorId));
	}

	public ResultadoJogo passar(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.passar());
	}

	public ResultadoJogo usarCartaGloria(String jogadorId, long sequencia, String cartaId) {
		return executar(jogadorId, sequencia, IntencaoJogo.usarCartaGloria(cartaId));
	}

	/** Sobrecarga tipada (D-022) de uso de carta de glória. */
	public ResultadoJogo usarCartaGloria(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return usarCartaGloria(jogadorId.value(), sequencia, cartaId.value());
	}

	public ResultadoJogo aposentar(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.aposentar());
	}

	public ResultadoJogo declararVitoria(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.declararVitoria());
	}

	public ResultadoJogo aplicarSaque(String jogadorId, long sequencia, String modo) {
		return executar(jogadorId, sequencia, IntencaoJogo.aplicarSaque(modo));
	}

	public ResultadoJogo pagarPerdao(String jogadorId, long sequencia, String eventoId, Nacao nacao) {
		return executar(jogadorId, sequencia, IntencaoJogo.pagarPerdao(eventoId, nacao));
	}

	/** Sobrecarga tipada (D-022) de pagamento de perdão. */
	public ResultadoJogo pagarPerdao(JogadorId jogadorId, long sequencia, EventoId eventoId, Nacao nacao) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(eventoId, "evento é obrigatório");
		return pagarPerdao(jogadorId.value(), sequencia, eventoId.value(), nacao);
	}

	public ResultadoJogo enterrarOuro(String jogadorId, long sequencia, int quantidade) {
		return executar(jogadorId, sequencia, IntencaoJogo.enterrarOuro(quantidade));
	}

	/** Sobrecarga tipada (D-022) de enterro de ouro. */
	public ResultadoJogo enterrarOuro(JogadorId jogadorId, long sequencia, Ouro quantidade) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(quantidade, "quantidade é obrigatória");
		return enterrarOuro(jogadorId.value(), sequencia, quantidade.value());
	}

	// Porto, comércio, estaleiro, rumores e missões
	public ResultadoJogo abrirAcaoPorto(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.abrirAcaoPorto());
	}

	public ResultadoJogo vender(String jogadorId, long sequencia, List<String> cargas) {
		return executar(jogadorId, sequencia, IntencaoJogo.vender(cargas));
	}

	public ResultadoJogo consultarOfertaCompra(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.consultarOfertaCompra());
	}

	public ResultadoJogo comprar(String jogadorId, long sequencia, List<String> cargas) {
		return executar(jogadorId, sequencia, IntencaoJogo.comprar(cargas));
	}

	public ResultadoJogo comprarNavio(String jogadorId, long sequencia, TipoNavio tipo) {
		return executar(jogadorId, sequencia, IntencaoJogo.comprarNavio(tipo));
	}

	public ResultadoJogo reparar(String jogadorId, long sequencia, LocalImpacto local, int pontos) {
		return executar(jogadorId, sequencia, IntencaoJogo.reparar(local, pontos));
	}

	public ResultadoJogo comprarModificacao(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.comprarModificacao());
	}

	public ResultadoJogo reativarCasco(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.reativarCasco());
	}

	public ResultadoJogo armaEspecial(String jogadorId, long sequencia, String operacao, String armaId) {
		return executar(jogadorId, sequencia, IntencaoJogo.armaEspecial(operacao, armaId));
	}

	public ResultadoJogo recrutarTestar(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.recrutarTestar());
	}

	public ResultadoJogo recrutarConfirmar(String jogadorId, long sequencia, int tripulantes) {
		return executar(jogadorId, sequencia, IntencaoJogo.recrutarConfirmar(tripulantes));
	}

	public ResultadoJogo recrutarCancelar(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.recrutarCancelar());
	}

	public ResultadoJogo obterRumor(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.obterRumor());
	}

	public ResultadoJogo investigarRumorNoPorto(String jogadorId, long sequencia) {
		return executar(jogadorId, sequencia, IntencaoJogo.investigarRumorNoPorto());
	}

	public ResultadoJogo reivindicarMissao(String jogadorId, long sequencia, String missaoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.reivindicarMissao(missaoId));
	}

	public ResultadoJogo progressoMissao(String jogadorId, long sequencia, String missaoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.progressoMissao(missaoId));
	}

	public ResultadoJogo concluirMissao(String jogadorId, long sequencia, String missaoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.concluirMissao(missaoId));
	}

	public ResultadoJogo contratarEspecialista(String jogadorId, long sequencia, String cartaId) {
		return executar(jogadorId, sequencia, IntencaoJogo.contratarEspecialista(cartaId));
	}

	/** Sobrecarga tipada (D-022) de contratação de especialista. */
	public ResultadoJogo contratarEspecialista(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return contratarEspecialista(jogadorId.value(), sequencia, cartaId.value());
	}

	// Combate (decisões e disponibilidade autoritativa)
	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao);
	}

	public ResultadoJogo declararCombate(String jogadorId, long sequencia, String decisaoId, String opcao,
			List<Integer> dados) {
		return resolverDecisao(jogadorId, sequencia, decisaoId, opcao, dados);
	}

	public Combate iniciarCombateNaval(String agressorId, String defensorId) {
		return partida.iniciarCombateNaval(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022) de início de combate naval entre jogadores. */
	public Combate iniciarCombateNaval(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombateNaval(agressorId.value(), defensorId.value());
	}

	public Combate iniciarCombate(String agressorId, String defensorId) {
		return partida.iniciarCombate(agressorId, defensorId);
	}

	/** Sobrecarga tipada (D-022) de início de combate entre jogadores. */
	public Combate iniciarCombate(JogadorId agressorId, JogadorId defensorId) {
		Objects.requireNonNull(agressorId, "agressor é obrigatório");
		Objects.requireNonNull(defensorId, "defensor é obrigatório");
		return iniciarCombate(agressorId.value(), defensorId.value());
	}

	// Consultas autorizadas
	public VisaoJogador visaoPara(String jogadorId) {
		return partida.visaoPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoJogador visaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPara(jogadorId.value());
	}

	public VisaoPublica visaoPublicaPara(String jogadorId) {
		return partida.visaoPublicaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPublica visaoPublicaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPublicaPara(jogadorId.value());
	}

	public VisaoPrivada visaoPrivadaPara(String jogadorId) {
		return partida.visaoPrivadaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPrivada visaoPrivadaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPrivadaPara(jogadorId.value());
	}

	public Optional<VisaoPreparacao> preparacaoPara(String jogadorId) {
		return partida.preparacao() == null ? Optional.empty()
				: Optional.of(partida.preparacao().visaoPara(jogadorId));
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<VisaoPreparacao> preparacaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return preparacaoPara(jogadorId.value());
	}

	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(partida.decisaoPendente());
	}

	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return partida.resumoInicioTurno(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return resumoInicioTurno(jogadorId.value());
	}

	public List<PosicaoNavio> destinosMovimento(String jogadorId) {
		return partida.destinosMovimento(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public List<PosicaoNavio> destinosMovimento(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return destinosMovimento(jogadorId.value());
	}

	public int acoesRestantes() {
		return partida.acoesRestantes();
	}

	public String jogadorAtivo() {
		return partida.jogadorAtivo();
	}

	public long ultimaSequencia(String jogadorId) {
		return partida.ultimaSequencia(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public long ultimaSequencia(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return ultimaSequencia(jogadorId.value());
	}
}
