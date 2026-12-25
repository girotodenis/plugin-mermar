package com.dsg.nexusmod.mermar;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.Supplier;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.rede.AdaptadorPartidaRemota;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Adaptador de borda entre o barramento de rede (protocolo do host) e o
 * controller de apresentação tipado. Valida identidade/destinatário e converte
 * envelopes em modelos neutros; nenhuma tela conhece protocolo/JSON.
 */
final class AdaptadorEventosRede implements BarramentoRede.Ouvinte {

	private final BarramentoRede barramento;
	private final Supplier<ClientePartida> cliente;
	private final ControladorPartida controlador;
	private final BarramentoRede.Assinatura assinatura;

	AdaptadorEventosRede(BarramentoRede barramento, Supplier<ClientePartida> cliente,
			ControladorPartida controlador) {
		this.barramento = Objects.requireNonNull(barramento, "barramento é obrigatório");
		this.cliente = cliente == null ? () -> null : cliente;
		this.controlador = Objects.requireNonNull(controlador, "controlador é obrigatório");
		this.assinatura = barramento.assinar(this);
	}

	void cancelar() {
		assinatura.cancelar();
	}

	boolean ativo() {
		return assinatura.ativa();
	}

	@Override
	public void aoReceber(Envelope envelope) {
		if (envelope == null) {
			return;
		}
		ClientePartida atual = cliente.get();
		String identidade = atual == null ? null : atual.idJogador();
		String destinatario = envelope.jogador();
		if (identidade != null && !identidade.isBlank() && destinatario != null && !destinatario.isBlank()
				&& !identidade.equals(destinatario)) {
			return;
		}
		try {
			switch (envelope.tipo()) {
			case ESTADO_PARTIDA -> tratarPartida(envelope, identidade, destinatario);
			case ESTADO_SALA -> tratarSala(envelope);
			case RESULTADO_COMANDO -> tratarResultado(envelope);
			case ERRO -> tratarErro(envelope);
			default -> {
			}
			}
		} catch (RuntimeException e) {
			controlador.receberErro(FalhaPorta.CODIGO_PROTOCOLO,
					"Mensagem inválida do servidor: " + e.getMessage());
		}
	}

	private void tratarPartida(Envelope envelope, String identidade, String destinatario) {
		JsonObject payload = envelope.payload();
		ObjetoJson nucleo = AdaptadorProtocoloJson.paraNucleo(payload);
		String dono = nucleo.getObject("visaoPrivada")
				.flatMap(privada -> privada.getString("jogador"))
				.orElse("");
		String id = identidade != null && !identidade.isBlank() ? identidade
				: destinatario != null && !destinatario.isBlank() ? destinatario : dono;
		if (id == null || id.isBlank()) {
			controlador.receberErro(FalhaPorta.CODIGO_IDENTIDADE, "Visão sem identidade autorizada");
			return;
		}
		if (!dono.isBlank() && !id.equals(dono)) {
			// Nunca entrega visão privada de outro jogador à tela.
			return;
		}
		VisaoJogador visao = VisaoJogador.deDocumento(id, nucleo);
		SalaSnapshot sala = nucleo.getObject("sala").map(SalaSnapshot::deJson).orElse(null);
		controlador.atualizarVisao(visao, sala);
	}

	private void tratarSala(Envelope envelope) {
		ObjetoJson nucleo = AdaptadorProtocoloJson.paraNucleo(envelope.payload());
		controlador.atualizarSala(SalaSnapshot.deJson(nucleo));
	}

	private void tratarResultado(Envelope envelope) {
		JsonObject payload = envelope.payload();
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		ObjetoJson resultado = AdaptadorProtocoloJson.paraNucleo(
				payload.getObject("resultado").orElse(JsonObject.empty()));
		controlador.receberResultado(new ResultadoJogo(aplicado, duplicado, sequencia, resultado));
	}

	private void tratarErro(Envelope envelope) {
		JsonObject payload = envelope.payload();
		controlador.receberErro(new ErroJogo(payload.getString("codigo").orElse("ERRO"),
				payload.getString("mensagem").orElse("")));
	}

	@Override
	public void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
		controlador.atualizarConexao(AdaptadorPartidaRemota.traduzirEstado(estado), detalhe);
	}

	/** Códigos de falha de borda usados quando o payload não pode ser interpretado. */
	private static final class FalhaPorta {
		static final String CODIGO_PROTOCOLO = "PROTOCOLO";
		static final String CODIGO_IDENTIDADE = "IDENTIDADE";
	}

	/** Sessão de rede adapter para o canal de intenções tipadas. */
	static final class CanalRede implements com.dsg.nexusmod.mermar.apresentacao.controlador.CanalIntencoes {

		private final SessaoRede sessao;

		CanalRede(SessaoRede sessao) {
			this.sessao = Objects.requireNonNull(sessao, "sessão é obrigatória");
		}

		@Override
		public long enviar(com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo intencao) throws IOException {
			if (intencao == null) {
				throw new IOException("Intenção ausente");
			}
			if (!sessao.ativa()) {
				throw new IOException("Sem conexão ativa para enviar comandos.");
			}
			return sessao.enviarComando(AdaptadorProtocoloJson.paraHost(intencao.documento())).sequencia();
		}
	}
}
