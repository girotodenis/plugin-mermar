package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

public interface ContextoEfeitoGloria {

	record UsoGloriaAnterior(Carta carta, String efeito) {
	}

	int ouroDe(String jogadorId);

	void definirOuro(String jogadorId, int ouro);

	int saldoDisponivelNoPorto(String jogadorId);

	int debitarOuroNoPorto(String jogadorId, int custo);

	int recompensaDe(String jogadorId, Nacao nacao);

	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	TestePericia forcarSucessoUltimoTeste(TestePericia original);

	int proximoInt(int limite);

	Rolagem rolarDados(int quantidade);

	boolean possuiPreparacao();

	List<Carta> cartasGloria(String jogadorId);

	void adicionarCartaGloria(String jogadorId, Carta carta);

	Optional<Carta> removerCartaGloria(String jogadorId, String cartaId);

	void descartarCartaGloria(String donoId, Carta carta);

	int limiteMaoGloria(String jogadorId);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	int embaralharDescarteGloria();

	void descartarCartaRumor(Carta carta);

	void descartarCartaCarga(Carta carta);

	Carta cartaCargaPorId(String cargaId);

	List<Carga> cargaDe(String jogadorId);

	void definirCarga(String jogadorId, List<Carga> cargas);

	Carga descartarCargaAleatoria(String jogadorId);

	int danoDe(String jogadorId, LocalImpacto local);

	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	int repararDanosJogador(String jogadorId, int limite);

	int tripulacaoAtualDe(String jogadorId);

	void definirTripulacaoAtual(String jogadorId, int tripulacao);

	void sincronizarDanoTripulacao(String jogadorId);

	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	boolean removerRumorSecreto(String jogadorId, String rumorId);

	Rumor rumorSecretoPrincipal(String jogadorId);

	List<Especialista> especialistasDe(String jogadorId);

	void definirEspecialistas(String jogadorId, List<Especialista> especialistas);

	boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo);

	List<String> jogadores();

	boolean ehPirata(String jogadorId);

	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	boolean turnoDe(String jogadorId);

	boolean possuiAcoesNoTurno(String jogadorId);

	void consumirAcaoNoTurno(String jogadorId);

	void adicionarAcoesNoTurno(String jogadorId, int quantidade);

	void encerrarTurnoDoJogador(String jogadorId);

	int impactosCombateAtual();

	String oponenteCombate(String jogadorId);

	void aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local);

	int cancelarImpactoPendente(String jogadorId);

	int cancelarImpactoPendenteForaTripulacao(String jogadorId);

	OptionalInt encerrarAtaqueMercante();

	boolean possuiTabuleiro();

	List<Npc> npcs();

	void moverNpc(Npc npc, String zonaId);

	Optional<ZonaMaritima> zona(String zonaId);

	Optional<Porto> porto(String portoId);

	Navio navioDoJogador(String jogadorId);

	void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao, List<String> opcoes,
			DadosEscolhaGloria dados);

	String proximoIdDecisao(String prefixo);

	void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado);

	void registrarUsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra);

	Optional<Carta> ultimaCartaGloriaDeOutroJogador(String jogadorId);

	Optional<UsoGloriaAnterior> ultimoUsoGloriaDeOutroJogador(String jogadorId);

	ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria);

	void incrementarVersao();

	ContextoUso contextoUso();

	void protegerSobrevivente(String jogadorId);

	void permitirAcumularQualquerPorto(String jogadorId);

	void definirBonusContrabando(String jogadorId, int sucessos);

	void ativarExploracaoHabil(String jogadorId);

	void ativarNeblina(String jogadorId);

	void ativarNavioComHistoria(String jogadorId);

	void derrotarCapitao(String jogadorId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	void registrarMensagemPrivada(String jogadorId, String texto);

	RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem);

	// Sobrecargas tipadas (D-022): delegam às assinaturas String já usadas
	// pelas estratégias, preservando o contrato existente.
	default int ouroDe(JogadorId jogadorId) {
		return ouroDe(jogadorId.value());
	}

	default void definirOuro(JogadorId jogadorId, Ouro ouro) {
		definirOuro(jogadorId.value(), ouro.value());
	}

	default int saldoDisponivelNoPorto(JogadorId jogadorId) {
		return saldoDisponivelNoPorto(jogadorId.value());
	}

	default int debitarOuroNoPorto(JogadorId jogadorId, Ouro custo) {
		return debitarOuroNoPorto(jogadorId.value(), custo.value());
	}

	default int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	default int adicionarRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos, String motivo) {
		return adicionarRecompensa(jogadorId.value(), nacao, pontos.value(), motivo);
	}

	default int removerRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos) {
		return removerRecompensa(jogadorId.value(), nacao, pontos.value());
	}

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default List<Carta> cartasGloria(JogadorId jogadorId) {
		return cartasGloria(jogadorId.value());
	}

	default void adicionarCartaGloria(JogadorId jogadorId, Carta carta) {
		adicionarCartaGloria(jogadorId.value(), carta);
	}

	default Optional<Carta> removerCartaGloria(JogadorId jogadorId, CartaId cartaId) {
		return removerCartaGloria(jogadorId.value(), cartaId.value());
	}

	default List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	default void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	default int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	default void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	default int tripulacaoAtualDe(JogadorId jogadorId) {
		return tripulacaoAtualDe(jogadorId.value());
	}

	default void definirTripulacaoAtual(JogadorId jogadorId, int tripulacao) {
		definirTripulacaoAtual(jogadorId.value(), tripulacao);
	}

	default void sincronizarDanoTripulacao(JogadorId jogadorId) {
		sincronizarDanoTripulacao(jogadorId.value());
	}

	default void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	default boolean removerRumorSecreto(JogadorId jogadorId, String rumorId) {
		return removerRumorSecreto(jogadorId.value(), rumorId);
	}

	default List<Especialista> especialistasDe(JogadorId jogadorId) {
		return especialistasDe(jogadorId.value());
	}

	default void definirEspecialistas(JogadorId jogadorId, List<Especialista> especialistas) {
		definirEspecialistas(jogadorId.value(), especialistas);
	}

	default boolean possuiEspecialista(JogadorId jogadorId, TipoEspecialista tipo) {
		return possuiEspecialista(jogadorId.value(), tipo);
	}

	default boolean ehPirata(JogadorId jogadorId) {
		return ehPirata(jogadorId.value());
	}

	default Optional<PosicaoNavio> posicaoDe(JogadorId jogadorId) {
		return posicaoDe(jogadorId.value());
	}

	default boolean turnoDe(JogadorId jogadorId) {
		return turnoDe(jogadorId.value());
	}

	default void moverNpc(Npc npc, ZonaId zonaId) {
		moverNpc(npc, zonaId.value());
	}

	default Optional<ZonaMaritima> zona(ZonaId zonaId) {
		return zona(zonaId.value());
	}

	default Optional<Porto> porto(PortoId portoId) {
		return porto(portoId.value());
	}

	default Navio navioDoJogador(JogadorId jogadorId) {
		return navioDoJogador(jogadorId.value());
	}

	default void solicitarEscolhaGloria(JogadorId jogadorId, Gloria gloria, String descricao,
			List<String> opcoes, DadosEscolhaGloria dados) {
		solicitarEscolhaGloria(jogadorId.value(), gloria, descricao, opcoes, dados);
	}

	default DecisaoId proximoDecisaoId(String prefixo) {
		return DecisaoId.de(proximoIdDecisao(prefixo));
	}

	default void registrarResolucaoGloria(JogadorId jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
		registrarResolucaoGloria(jogadorId.value(), gloria, resultado);
	}

	default void registrarUsoGloria(JogadorId jogadorId, Carta carta, String efeito, String detalhe,
			ObjetoJson extra) {
		registrarUsoGloria(jogadorId.value(), carta, efeito, detalhe, extra);
	}

	default ResultadoEfeitoGloria aplicarEfeitoGloria(JogadorId jogadorId, long sequencia, Gloria gloria) {
		return aplicarEfeitoGloria(jogadorId.value(), sequencia, gloria);
	}

	default void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	default void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}

	default RegraJogoException rejeitar(JogadorId jogadorId, long sequencia, String codigo, String mensagem) {
		return rejeitar(jogadorId.value(), sequencia, codigo, mensagem);
	}
}
