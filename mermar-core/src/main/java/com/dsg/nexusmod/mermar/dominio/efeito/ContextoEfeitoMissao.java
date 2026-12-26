package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.MotivoGloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;

public interface ContextoEfeitoMissao {

	int ouroDe(String jogadorId);

	void definirOuro(String jogadorId, int ouro);

	int saldoDisponivelNoPorto(String jogadorId);

	int debitarOuroNoPorto(String jogadorId, int custo);

	int recompensaDe(String jogadorId, Nacao nacao);

	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	boolean concederGloriaPublica(String jogadorId, MotivoGloria motivo);

	int capacidadeDeCarga(String jogadorId);

	List<Carga> cargaDe(String jogadorId);

	void definirCarga(String jogadorId, List<Carga> cargas);

	List<String> concederCargaMissao(String jogadorId, int quantidade);

	void descartarCartaCarga(String cargaId);

	boolean possuiPreparacao();

	int cartasRestantes(TipoCarta tipo);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	List<Rumor> rumoresSecretos(String jogadorId);

	int limiteRumores(String jogadorId);

	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	void descartarCartaRumor(Carta carta);

	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	Set<String> portosMissao(String jogadorId, String missaoId);

	void adicionarPostoMissao(String jogadorId, String missaoId, String portoId);

	void exigirAtividadeMissaoNaoUsada(String jogadorId, long sequencia);

	void registrarAtividadeMissao(String jogadorId);

	int contadorMissao(String jogadorId, String missaoId);

	int incrementarContadorMissao(String jogadorId, String missaoId);

	int prazoMissao(String jogadorId, String missaoId);

	void definirPrazoMissao(String jogadorId, String missaoId, int prazo);

	boolean possuiBeneficioMissao(String jogadorId, String codigo);

	void ativarBeneficioMissao(String jogadorId, String codigo);

	String origemCarga(String jogadorId, String cargaId);

	void registrarOrigemCarga(String jogadorId, String cargaId, String portoId);

	void removerOrigemCarga(String jogadorId, String cargaId);

	Optional<Missao> missaoAtivaDoJogador(String jogadorId);

	Optional<Missao> missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo);

	boolean falharMissao(Missao missao, String jogadorId, String motivo);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	boolean portoEhFrances(String portoId);

	boolean alvoEhPirata(String alvoId);

	Nacao nacaoDe(String valor);

	boolean possuiTabuleiro();

	Optional<Porto> porto(String portoId);

	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	void registrarMensagemPrivada(String jogadorId, String texto);

	RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem);
}
