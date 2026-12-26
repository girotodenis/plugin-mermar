package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.JanelaSuspensao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;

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

	void abrirEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			Function<String, String> continuacao);

	void atualizarDestinoCartaRumor(String jogadorId, boolean cartaMantida, boolean cartaDescartada);

	String proximoIdDecisao(String prefixo);

	void abrirJanelaSuspensao(JanelaSuspensao janela, Runnable aposResolver);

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
}
