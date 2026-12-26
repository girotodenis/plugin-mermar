package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.JanelaSuspensao;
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
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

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

	void abrirEscolhaGloria(String jogadorId, Gloria gloria, String descricao, List<String> opcoes,
			Function<String, String> continuacao);

	String proximoIdDecisao(String prefixo);

	void abrirJanelaSuspensao(JanelaSuspensao janela, Runnable aposResolver);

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
}
