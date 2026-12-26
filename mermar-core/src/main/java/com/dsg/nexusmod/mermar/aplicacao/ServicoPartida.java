package com.dsg.nexusmod.mermar.aplicacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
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
		return ResultadoJogo.de(partida.aplicarComando(jogadorId, sequencia, intencao.comando()));
	}

	public ResultadoJogo executar(String jogadorId, long sequencia, String acao) {
		return executar(jogadorId, sequencia, IntencaoJogo.de(ComandoJogo.deAcao(acao)));
	}

	// Preparação, draft e sucessão
	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(navio));
	}

	public ResultadoJogo escolherNavio(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherNavio(capitaoId, navio));
	}

	public ResultadoJogo escolherCapitaoDraft(String jogadorId, long sequencia, String capitaoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherCapitaoDraft(capitaoId));
	}

	public ResultadoJogo escolherSucessor(String jogadorId, long sequencia, String capitaoId, TipoNavio navio) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherSucessor(capitaoId, navio));
	}

	public ResultadoJogo escolherEvento(String jogadorId, long sequencia, String eventoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.escolherEvento(eventoId));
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

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId) {
		return mover(jogadorId, sequencia, zonaId, null);
	}

	public ResultadoJogo mover(String jogadorId, long sequencia, String zonaId, String portoId) {
		return executar(jogadorId, sequencia, IntencaoJogo.mover(zonaId, portoId));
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

	public ResultadoJogo enterrarOuro(String jogadorId, long sequencia, int quantidade) {
		return executar(jogadorId, sequencia, IntencaoJogo.enterrarOuro(quantidade));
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

	public Combate iniciarCombate(String agressorId, String defensorId) {
		return partida.iniciarCombate(agressorId, defensorId);
	}

	// Consultas autorizadas
	public VisaoJogador visaoPara(String jogadorId) {
		return partida.visaoPara(jogadorId);
	}

	public VisaoPublica visaoPublicaPara(String jogadorId) {
		return partida.visaoPublicaPara(jogadorId);
	}

	public VisaoPrivada visaoPrivadaPara(String jogadorId) {
		return partida.visaoPrivadaPara(jogadorId);
	}

	public Optional<VisaoPreparacao> preparacaoPara(String jogadorId) {
		return partida.preparacao() == null ? Optional.empty()
				: Optional.of(partida.preparacao().visaoPara(jogadorId));
	}

	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(partida.decisaoPendente());
	}

	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return partida.resumoInicioTurno(jogadorId);
	}

	public List<PosicaoNavio> destinosMovimento(String jogadorId) {
		return partida.destinosMovimento(jogadorId);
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
}
