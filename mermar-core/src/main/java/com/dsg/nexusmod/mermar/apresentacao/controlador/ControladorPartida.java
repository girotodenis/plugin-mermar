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

	public ControladorPartida(CanalIntencoes canal) {
		this.canal = Objects.requireNonNull(canal, "canal de intenções é obrigatório");
	}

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

	public long despachar(EventoJogo evento) throws IOException {
		return canal.enviar(traduzir(evento));
	}

	public long enviarIntencao(IntencaoJogo intencao) throws IOException {
		Objects.requireNonNull(intencao, "intenção é obrigatória");
		return canal.enviar(intencao);
	}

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

	public ModeloPartida modeloAtual() {
		return modeloAtual;
	}

	public ModeloSala salaAtual() {
		return salaAtual;
	}

	public int quantidadeOuvintes() {
		return ouvintes.size();
	}

	public void registrarNomeJogador(String jogadorId, String nome) {
		if (jogadorId == null || jogadorId.isBlank() || nome == null || nome.isBlank()) {
			return;
		}
		synchronized (nomesJogadores) {
			nomesJogadores.put(jogadorId, nome);
		}
	}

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

	public void atualizarSala(SalaSnapshot sala) {
		atualizarSala(sala, true);
	}

	private void atualizarSala(SalaSnapshot sala, boolean notificar) {
		if (sala == null) {
			return;
		}
		synchronized (nomesJogadores) {
			for (SalaSnapshot.Participante participante : sala.participantes()) {
				if (participante.id() != null && !participante.id().isBlank() && participante.nome() != null
						&& !participante.nome().isBlank()) {
					nomesJogadores.put(participante.id(), participante.nome());
				}
			}
		}
		ModeloPartida modelo = modeloAtual;
		boolean iniciada = sala.estado() != com.dsg.nexusmod.mermar.dominio.Sala.Estado.AGUARDANDO
				|| modelo != null;
		salaAtual = new ModeloSala(sala, salaAtual.conexao(), salaAtual.detalhe(), iniciada, modelo);
		if (notificar) {
			for (OuvinteTelaPartida ouvinte : ouvintes) {
				ouvinte.aoAtualizarSala(salaAtual);
			}
		}
	}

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

	public void receberResultado(ResultadoJogo resultado) {
		if (resultado == null) {
			return;
		}
		ModeloResultado modelo = ModeloResultado.de(resultado);
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoReceberResultado(modelo);
		}
	}

	public void receberErro(ErroJogo erro) {
		ErroJogo efetivo = erro == null ? new ErroJogo("ERRO", "Falha no comando") : erro;
		for (OuvinteTelaPartida ouvinte : ouvintes) {
			ouvinte.aoReceberErro(efetivo);
		}
	}

	public void receberErro(String codigo, String mensagem) {
		receberErro(new ErroJogo(codigo, mensagem));
	}

	public void limparCache() {
		modeloAtual = null;
		salaAtual = ModeloSala.vazia();
		synchronized (nomesJogadores) {
			nomesJogadores.clear();
		}
	}
}
