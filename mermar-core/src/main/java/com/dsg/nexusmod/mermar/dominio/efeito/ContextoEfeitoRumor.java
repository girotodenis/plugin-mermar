package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.NpcId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

public interface ContextoEfeitoRumor {

	int ouroDe(String jogadorId);

	void definirOuro(String jogadorId, int ouro);

	int recompensaDe(String jogadorId, Nacao nacao);

	int definirRecompensa(String jogadorId, Nacao nacao, int nivel);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	void descartarCartaRumor(Carta carta);

	int concederCargasDoBaralho(String jogadorId, int quantidade);

	List<Carga> cargaDe(String jogadorId);

	void definirCarga(String jogadorId, List<Carga> cargas);

	void descartarCartaCarga(String cargaId);

	List<Rumor> rumoresSecretos(String jogadorId);

	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	boolean removerRumorSecreto(String jogadorId, String rumorId);

	int limiteRumores(String jogadorId);

	void adicionarRumorVisivel(String jogadorId, Rumor rumor);

	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	Rumor rumorVisivelPorEfeito(String jogadorId, String codigo);

	boolean consumirRumorVisivel(String jogadorId, String codigo);

	boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId);

	void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor);

	Rumor efeitoRumorAtivo(String jogadorId, String codigo);

	Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId);

	void solicitarEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados);

	void atualizarDestinoCartaRumor(String jogadorId, boolean cartaMantida, boolean cartaDescartada);

	String proximoIdDecisao(String prefixo);

	int danoDe(String jogadorId, LocalImpacto local);

	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	int valorInicialNavio(TipoNavio tipo, LocalImpacto local);

	String reivindicarNavio(String jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos);

	boolean capitaoMorto(String jogadorId);

	Tripulacao iniciarCombateTripulacao(String jogadorId, String adversarioId, int tripulacaoAdversario,
			int liderancaAdversario);

	String portoDoLocal(String local);

	String zonaDoPorto(String portoId);

	Optional<Npc> npcPorId(String npcId);

	void inserirNpc(Npc npc);

	void moverNpc(Npc npc, String zonaId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	void registrarMensagemPrivada(String jogadorId, String texto);

	boolean possuiPreparacao();

	void incrementarVersao();

	// Sobrecargas tipadas (D-022): delegam às assinaturas String já usadas
	// pelas estratégias, preservando o contrato existente.
	default int ouroDe(JogadorId jogadorId) {
		return ouroDe(jogadorId.value());
	}

	default void definirOuro(JogadorId jogadorId, Ouro ouro) {
		definirOuro(jogadorId.value(), ouro.value());
	}

	default int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	default int definirRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa nivel) {
		return definirRecompensa(jogadorId.value(), nacao, nivel.value());
	}

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	default void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	default List<Rumor> rumoresSecretos(JogadorId jogadorId) {
		return rumoresSecretos(jogadorId.value());
	}

	default void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	default boolean removerRumorSecreto(JogadorId jogadorId, String rumorId) {
		return removerRumorSecreto(jogadorId.value(), rumorId);
	}

	default int limiteRumores(JogadorId jogadorId) {
		return limiteRumores(jogadorId.value());
	}

	default void adicionarRumorVisivel(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorVisivel(jogadorId.value(), rumor);
	}

	default boolean possuiEfeitoRumorVisivel(JogadorId jogadorId, String codigo) {
		return possuiEfeitoRumorVisivel(jogadorId.value(), codigo);
	}

	default boolean consumirRumorVisivel(JogadorId jogadorId, String codigo) {
		return consumirRumorVisivel(jogadorId.value(), codigo);
	}

	default boolean portoEhDoEfeitoVisivel(JogadorId jogadorId, String codigo, PortoId portoId) {
		return portoEhDoEfeitoVisivel(jogadorId.value(), codigo, portoId.value());
	}

	default void registrarEfeitoRumorTurno(JogadorId jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId.value(), rumor);
	}

	default Rumor efeitoRumorAtivo(JogadorId jogadorId, String codigo) {
		return efeitoRumorAtivo(jogadorId.value(), codigo);
	}

	default Rumor efeitoRumorTurnoNoPorto(JogadorId jogadorId, String codigo, PortoId portoId) {
		return efeitoRumorTurnoNoPorto(jogadorId.value(), codigo, portoId.value());
	}

	default void solicitarEscolhaRumor(JogadorId jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados) {
		solicitarEscolhaRumor(jogadorId.value(), rumor, descricao, opcoes, dados);
	}

	default DecisaoId proximoDecisaoId(String prefixo) {
		return DecisaoId.de(proximoIdDecisao(prefixo));
	}

	default int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	default void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	default String reivindicarNavio(JogadorId jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos) {
		return reivindicarNavio(jogadorId.value(), tipo, danos);
	}

	default boolean capitaoMorto(JogadorId jogadorId) {
		return capitaoMorto(jogadorId.value());
	}

	default Tripulacao iniciarCombateTripulacao(JogadorId jogadorId, String adversarioId,
			int tripulacaoAdversario, int liderancaAdversario) {
		return iniciarCombateTripulacao(jogadorId.value(), adversarioId, tripulacaoAdversario,
				liderancaAdversario);
	}

	default Optional<Npc> npcPorId(NpcId npcId) {
		return npcPorId(npcId.value());
	}

	default void moverNpc(Npc npc, ZonaId zonaId) {
		moverNpc(npc, zonaId.value());
	}

	default void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	default void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}
}
