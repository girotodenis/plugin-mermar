package com.dsg.nexusmod.mermar.apresentacao.controlador;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Controller MVC da apresentação: traduz eventos tipados das telas em
 * intenções dos casos de uso, entrega resultados/visões como modelos neutros e
 * mantém o cache de apresentação. Não usa Swing, rede ou JSON do host; o
 * adaptador de tecnologia injeta {@link CanalIntencoes} e entrega os eventos
 * no executor adequado à UI.
 */
public final class ControladorPartida implements FonteAtualizacoesPartida {

	private final CanalIntencoes canal;
	private final ControladorPreparacao preparacao = new ControladorPreparacao();
	private final ControladorTurnoAcoes turnoAcoes = new ControladorTurnoAcoes();
	private final ControladorPorto porto = new ControladorPorto();
	private final List<OuvinteTelaPartida> ouvintes = new CopyOnWriteArrayList<>();
	private final Map<String, String> nomesJogadores = new LinkedHashMap<>();

	private volatile ModeloPartida modeloAtual;
	private volatile ModeloSala salaAtual = ModeloSala.vazia();

	/**
	 * @param canal canal de envio de intenções; não nulo
	 * @throws NullPointerException se {@code canal} for {@code null}
	 */
	public ControladorPartida(CanalIntencoes canal) {
		this.canal = Objects.requireNonNull(canal, "canal de intenções é obrigatório");
	}

	/**
	 * Traduz um evento tipado em intenção de caso de uso, consultando os
	 * controllers de preparação, turno/ações e porto nessa ordem. Eventos não
	 * reconhecidos por nenhum deles são rejeitados.
	 *
	 * @param evento evento emitido pela tela
	 * @return intenção de caso de uso correspondente
	 * @throws IllegalArgumentException se {@code evento} for {@code null} ou não
	 *                                  houver caso de uso associado
	 */
	public IntencaoJogo traduzir(EventoJogo evento) {
		if (evento == null) {
			throw new IllegalArgumentException("evento é obrigatório");
		}
		IntencaoJogo intencao = preparacao.traduzir(evento);
		if (intencao == null) {
			intencao = turnoAcoes.traduzir(evento);
		}
		if (intencao == null) {
			intencao = porto.traduzir(evento);
		}
		if (intencao == null) {
			throw new IllegalArgumentException("Evento sem caso de uso associado: " + evento);
		}
		return intencao;
	}

	/**
	 * Traduz o evento e envia a intenção correspondente pelo canal.
	 *
	 * @param evento evento emitido pela tela
	 * @return sequência devolvida pelo transporte
	 * @throws IOException              em falha de envio
	 * @throws IllegalArgumentException se o evento for nulo ou sem caso de uso
	 */
	public long despachar(EventoJogo evento) throws IOException {
		return canal.enviar(traduzir(evento));
	}

	/**
	 * Envia diretamente uma intenção já montada pelo canal.
	 *
	 * @param intencao intenção a enviar; não nula
	 * @return sequência devolvida pelo transporte
	 * @throws NullPointerException se a intenção for nula
	 * @throws IOException          em falha de envio
	 */
	public long enviarIntencao(IntencaoJogo intencao) throws IOException {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		return canal.enviar(intencao);
	}

	/**
	 * Registra um ouvinte de atualizações da tela. A lista de ouvintes é
	 * copy-on-write, permitindo assinar/cancelar durante notificações.
	 *
	 * @param ouvinte ouvinte a registrar; não nulo
	 * @return assinatura cujo {@code cancelar()} remove o ouvinte no máximo uma
	 *         vez e é idempotente
	 * @throws NullPointerException se o ouvinte for nulo
	 */
	public Assinatura assinar(OuvinteTelaPartida ouvinte) {
		Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
		ouvintes.add(ouvinte);
		AtomicBoolean ativa = new AtomicBoolean(true);
		return new Assinatura() {
			@Override
			public void cancelar() {
				if (ativa.compareAndSet(true, false)) {
					ouvintes.remove(ouvinte);
				}
			}

			@Override
			public boolean ativa() {
				return ativa.get();
			}
		};
	}

	/**
	 * @return último snapshot de partida carregado ou {@code null} se ainda não
	 *         houver visão aplicada
	 */
	public ModeloPartida modeloAtual() {
		return modeloAtual;
	}

	/**
	 * @return snapshot atual de sala/conexão/partida (vazio antes de qualquer
	 *         atualização)
	 */
	public ModeloSala salaAtual() {
		return salaAtual;
	}

	/**
	 * @return quantidade de ouvintes atualmente registrados
	 */
	public int quantidadeOuvintes() {
		return ouvintes.size();
	}

	/**
	 * Memoriza o nome de um jogador para enriquecer os snapshots seguintes.
	 * Entradas nulas/em branco são ignoradas e nomes novos sobrescrevem os
	 * anteriores.
	 *
	 * @param jogadorId id do jogador
	 * @param nome      nome exibível
	 */
	public void registrarNomeJogador(String jogadorId, String nome) {
		if (jogadorId == null || jogadorId.isBlank() || nome == null || nome.isBlank()) {
			return;
		}
		synchronized (nomesJogadores) {
			nomesJogadores.put(jogadorId, nome);
		}
	}

	/**
	 * Aplica uma nova visão autorizada do jogador e, opcionalmente, um snapshot
	 * de sala. Atualiza os nomes conhecidos a partir dos participantes, converte
	 * a visão em {@link ModeloPartida}, atualiza os caches e notifica os
	 * ouvintes primeiro com {@code aoAtualizarPartida} e depois com
	 * {@code aoAtualizarSala}. O snapshot de sala anterior é preservado quando
	 * {@code sala} é nulo, e a partida passa a ser marcada como iniciada.
	 *
	 * @param visao visão autorizada; não nula
	 * @param sala  snapshot de sala a atualizar (pode ser {@code null})
	 * @throws NullPointerException se a visão for nula
	 */
	public void atualizarVisao(VisaoJogador visao, SalaSnapshot sala) {
		Objects.requireNonNull(visao, "visão autorizada é obrigatória");
		if (sala != null) {
			atualizarSala(sala, false);
		}
		Map<String, String> nomes;
		synchronized (nomesJogadores) {
			nomes = new LinkedHashMap<>(nomesJogadores);
		}
		ModeloPartida modelo = ModeloPartida.de(visao, nomes);
		modeloAtual = modelo;
		salaAtual = new ModeloSala(salaAtual.snapshot(), salaAtual.conexao(), salaAtual.detalhe(), true, modelo);
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoAtualizarPartida(modelo);
		}
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoAtualizarSala(salaAtual);
		}
	}

	/**
	 * Atualiza o snapshot de sala e notifica os ouvintes com
	 * {@code aoAtualizarSala}. Entrada nula é ignorada.
	 *
	 * @param sala snapshot público da sala (pode ser {@code null})
	 */
	public void atualizarSala(SalaSnapshot sala) {
		atualizarSala(sala, true);
	}

	private void atualizarSala(SalaSnapshot sala, boolean notificar) {
		if (sala == null) {
			return;
		}
		// Mantém cache de nomes dos participantes para reutilizar nos próximos
		// snapshots de partida.
		synchronized (nomesJogadores) {
			for (SalaSnapshot.Participante participante : sala.participantes()) {
				if (participante.id() != null && !participante.id().isBlank() && participante.nome() != null
						&& !participante.nome().isBlank()) {
					nomesJogadores.put(participante.id(), participante.nome());
				}
			}
		}
		ModeloPartida modelo = modeloAtual;
		// A partida conta como iniciada fora da sala de espera ou quando já há
		// modelo autorizado carregado.
		boolean iniciada = sala.estado() != com.dsg.nexusmod.mermar.dominio.Sala.Estado.AGUARDANDO
				|| modelo != null;
		salaAtual = new ModeloSala(sala, salaAtual.conexao(), salaAtual.detalhe(), iniciada, modelo);
		if (notificar) {
			for (OuvinteTelaPartida ouvinte : ouvintes) {
				ouvinte.aoAtualizarSala(salaAtual);
			}
		}
	}

	/**
	 * Atualiza o estado e o detalhe da conexão no cache de sala e notifica os
	 * ouvintes com {@code aoMudarConexao} e depois com
	 * {@code aoAtualizarSala}. Valores nulos viram desconectado/string vazia.
	 *
	 * @param estado  novo estado de conexão (pode ser {@code null})
	 * @param detalhe detalhe textual (pode ser {@code null})
	 */
	public void atualizarConexao(EstadoConexao estado, String detalhe) {
		EstadoConexao efetivo = estado == null ? EstadoConexao.DESCONECTADO : estado;
		String texto = detalhe == null ? "" : detalhe;
		salaAtual = salaAtual.comConexao(efetivo, texto);
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoMudarConexao(efetivo, texto);
		}
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoAtualizarSala(salaAtual);
		}
	}

	/**
	 * Converte o resultado do caso de uso em {@link ModeloResultado} e notifica
	 * os ouvintes com {@code aoReceberResultado}. Resultado nulo é ignorado.
	 *
	 * @param resultado resultado recebido (pode ser {@code null})
	 */
	public void receberResultado(ResultadoJogo resultado) {
		if (resultado == null) {
			return;
		}
		ModeloResultado modelo = ModeloResultado.de(resultado);
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoReceberResultado(modelo);
		}
	}

	/**
	 * Notifica os ouvintes com um erro. Erro nulo é substituído pelo erro
	 * genérico {@code ERRO/Falha no comando}.
	 *
	 * @param erro erro recebido (pode ser {@code null})
	 */
	public void receberErro(ErroJogo erro) {
		ErroJogo efetivo = erro == null ? new ErroJogo("ERRO", "Falha no comando") : erro;
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoReceberErro(efetivo);
		}
	}

	/**
	 * Atalho para {@link #receberErro(ErroJogo)} com código e mensagem.
	 *
	 * @param codigo   código do erro
	 * @param mensagem mensagem legível
	 */
	public void receberErro(String codigo, String mensagem) {
		receberErro(new ErroJogo(codigo, mensagem));
	}

	/**
	 * Limpa os caches de partida, sala e nomes de jogadores sem notificar os
	 * ouvintes (usado ao trocar de sessão/ambiente).
	 */
	public void limparCache() {
		modeloAtual = null;
		salaAtual = ModeloSala.vazia();
		synchronized (nomesJogadores) {
			nomesJogadores.clear();
		}
	}
}
