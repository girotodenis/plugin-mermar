package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;

public interface ContextoEfeitoEvento {

	boolean possuiGuerraAtiva();

	void encerrarGuerras();

	void definirGuerra(Nacao primeira, Nacao segunda);

	int proximoInt(int limite);

	int recompensaDe(String jogadorId, Nacao nacao);

	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	int saldoDisponivelNoPorto(String jogadorId);

	int debitarOuroNoPorto(String jogadorId, int custo);

	boolean possuiTabuleiro();

	Optional<Porto> porto(String portoId);

	void definirNacaoPorto(String portoId, Nacao nacao);

	void guardarNacaoPortoAnterior(String eventoId, Nacao nacao);

	boolean zonaNaoConfirmadaNoTabuleiro(String zonaId);

	int rodadaAtual();

	List<String> jogadores();

	boolean possuiPreparacao();

	int cartasRestantes(TipoCarta tipo);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	List<Ficha> retirarFichasDemandaReserva(int quantidade);

	void registrarDemandasPraga(String eventoId, List<Ficha> fichas);

	boolean portaBloqueadaPorPraga(String portoId);

	List<Evento> eventosVigentes();

	List<String> ativarNpcsDoEvento(Evento evento);

	void resolverEventoDaRodada(Evento evento, List<String> ativacoes);

	void registrarResolucaoIgnorada(Evento evento, String detalhe);

	void agendarEntradaNpc(int rodada, EntradaNpc entrada);

	int intensidadeTempestadeAtual();

	boolean ignoraTempestades(String jogadorId);

	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	boolean turnoDe(String jogadorId);

	void reduzirAcoesNoTurno(String jogadorId, int quantidade);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	int danoDe(String jogadorId, LocalImpacto local);

	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	boolean localDestruido(String jogadorId, LocalImpacto local);

	void aplicarUmPontoDanoTripulacao(String jogadorId);

	boolean emCombateOuAtaqueMercante();

	Optional<Evento> eventoClemenciaAtivo();

	boolean perdaoUsado(String eventoId, String jogadorId);

	void registrarPerdaoUsado(String eventoId, String jogadorId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	void registrarMensagemPrivada(String jogadorId, String texto);
}
