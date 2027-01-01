package com.dsg.nexusmod.mermar.dominio.testes;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Ponte interna entre {@link HarnessModoTeste} e o agregado {@code Partida}.
 * O estado permanece na partida (D-008); esta porta apenas expõe as operações
 * de leitura/mutação necessárias, preservando os pontos de validação e registro
 * já usados pelo agregado.
 */
public interface PortaModoTeste {

	/**
	 * Constrói (sem lançar) a rejeição padronizada do agregado para um comando
	 * de teste inválido.
	 *
	 * @param jogadorId jogador que enviou o comando
	 * @param sequencia sequência do comando no diário
	 * @param codigo código de erro (constante de {@code RegraJogoException})
	 * @param mensagem mensagem pública da rejeição
	 * @return exceção pronta para ser lançada pelo harness
	 */
	RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem);

	/**
	 * Identificador do anfitrião da sala, único autorizado a escolher o evento
	 * e a adicionar cartas a outros jogadores no modo teste.
	 *
	 * @return identificador do anfitrião
	 */
	String anfitriaoId();

	/**
	 * Valida que o jogador pertence à partida.
	 *
	 * @param jogadorId identificador a validar
	 */
	void validarJogador(String jogadorId);

	/**
	 * Indica se a partida está em andamento (exigido por comandos de teste de
	 * inventário).
	 *
	 * @return {@code true} quando a partida já começou e não foi encerrada
	 */
	boolean partidaEmAndamento();

	// Evento manual da rodada
	/**
	 * Indica se a partida está na seleção manual de capitães (lotes), condição
	 * que habilita a escolha manual do evento da rodada no modo teste.
	 *
	 * @return {@code true} quando a escolha manual do evento é permitida
	 */
	boolean selecaoManualCapitaes();

	/**
	 * Cartas de evento ainda disponíveis no baralho para a escolha manual.
	 *
	 * @return cópia imutável das cartas de evento disponíveis
	 */
	List<Carta> cartasEventoDisponiveis();

	/** Indica se eventos esgotados devem ser recompostos a partir do descarte. */
	boolean rebaralharEventosAoEsgotar();

	/** Recompõe o monte de eventos a partir do descarte para o modo teste. */
	void recomporEventosDescartados();

	/**
	 * Define a seleção de evento pendente do modo teste.
	 *
	 * @param cartas cartas que o anfitrião poderá escolher
	 */
	void definirSelecaoEventoPendente(List<Carta> cartas);

	/**
	 * Consulta a seleção de evento pendente.
	 *
	 * @return cartas pendentes de escolha (cópia imutável)
	 */
	List<Carta> selecaoEventoPendente();

	/**
	 * Indica se a rodada está aguardando a escolha manual do evento.
	 *
	 * @return {@code true} quando a escolha é esperada
	 */
	boolean rodadaAguardandoEvento();

	/**
	 * Retira a carta de evento escolhida do baralho, marcando-a como usada.
	 *
	 * @param cartaId identificador da carta de evento
	 * @return carta retirada, ou vazio se indisponível
	 */
	Optional<Carta> retirarCartaEvento(String cartaId);

	/**
	 * Inicia o evento da rodada com a carta escolhida.
	 *
	 * @param carta carta de evento escolhida
	 */
	void iniciarEventoDaRodada(Carta carta);

	/**
	 * Encerra a partida por encerramento imediato (um evento sem carta, por
	 * exemplo).
	 *
	 * @param motivo descrição textual do motivo
	 */
	void finalizarPorEncerramentoImediato(String motivo);

	// Recursos e cartas de teste
	/**
	 * Ouro atual do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return saldo de ouro
	 */
	int ouroDe(String jogadorId);

	/**
	 * Define o saldo de ouro do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param ouro novo saldo
	 */
	void definirOuro(String jogadorId, int ouro);

	/**
	 * Cargas atualmente no porão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return cópia imutável das cargas
	 */
	List<Carga> cargaDe(String jogadorId);

	/**
	 * Capacidade atual do porão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return número máximo de cargas
	 */
	int capacidadeDeCarga(String jogadorId);

	/**
	 * Retira uma carta de carga disponível (baralho ou descarte).
	 *
	 * @param cartaId identificador da carta de carga
	 * @return carta disponível, ou vazio
	 */
	Optional<Carta> retirarCartaCargaDisponivel(String cartaId);

	/**
	 * Adiciona uma carga ao porão do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @param carga carga a adicionar
	 */
	void adicionarCarga(String jogadorId, Carga carga);

	/**
	 * Resolve a mercadoria associada a uma carta de carga.
	 *
	 * @param cartaId identificador da carta de carga
	 * @return identificador da mercadoria
	 */
	String mercadoriaDaCargaId(String cartaId);

	/**
	 * Busca uma carta no catálogo pelo tipo e identificador.
	 *
	 * @param tipo tipo da carta
	 * @param cartaId identificador da carta
	 * @return carta do catálogo, ou vazio
	 */
	Optional<Carta> cartaDoCatalogo(TipoCarta tipo, String cartaId);

	/**
	 * Cartas de glória atualmente no inventário do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return cartas de glória do jogador
	 */
	List<Carta> cartasGloria(String jogadorId);

	/**
	 * Rumores secretos atualmente no inventário do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return rumores secretos do jogador
	 */
	List<Rumor> rumoresSecretos(String jogadorId);

	/**
	 * Adiciona uma carta de missão ao inventário do jogador no modo teste.
	 *
	 * @param jogadorId jogador alvo
	 * @param carta carta de missão do catálogo
	 * @return detalhe textual registrado para a ação
	 */
	String adicionarCartaMissaoTeste(String jogadorId, Carta carta);

	/**
	 * Adiciona uma carta de glória ao inventário do jogador no modo teste.
	 *
	 * @param jogadorId jogador alvo
	 * @param carta carta de glória do catálogo
	 * @return detalhe textual registrado para a ação
	 */
	String adicionarCartaGloriaTeste(String jogadorId, Carta carta);

	/**
	 * Adiciona uma carta de rumor ao inventário do jogador no modo teste.
	 *
	 * @param jogadorId jogador alvo
	 * @param carta carta de rumor do catálogo
	 * @return detalhe textual registrado para a ação
	 */
	String adicionarCartaRumorTeste(String jogadorId, Carta carta);

	// Registro e resultado do comando
	/**
	 * Registra o evento público da ação no diário da partida.
	 *
	 * @param sequencia sequência do comando
	 * @param jogadorId jogador que executou a ação
	 * @param acao nome canônico da ação
	 * @param detalhe descrição textual
	 */
	void registrarEvento(long sequencia, String jogadorId, String acao, String detalhe);

	/**
	 * Registra uma mensagem privada para o jogador.
	 *
	 * @param jogadorId destinatário
	 * @param detalhe descrição textual
	 */
	void registrarMensagemPrivada(String jogadorId, String detalhe);

	/**
	 * Registra o resultado JSON do comando para o jogador/sequência.
	 *
	 * @param jogadorId jogador autor do comando
	 * @param sequencia sequência do comando
	 * @param resultado documento de resultado
	 */
	void registrarResultado(String jogadorId, long sequencia, ObjetoJson resultado);

	/**
	 * Incrementa a versão do agregado após uma mutação bem-sucedida.
	 */
	void incrementarVersao();

	/**
	 * Número da rodada atual.
	 *
	 * @return rodada corrente
	 */
	int rodadaNumero();

	/**
	 * Identificador do jogador ativo no turno corrente.
	 *
	 * @return jogador ativo
	 */
	String jogadorAtivo();

	/**
	 * Ações restantes do jogador ativo no turno corrente.
	 *
	 * @return quantidade de ações restantes
	 */
	int acoesRestantes();
}
