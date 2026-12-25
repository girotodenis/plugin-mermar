package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;

/** Conversores de fixtures de teste (JSON do host) para os modelos neutros/eventos. */
final class ModelosTeste {

	private ModelosTeste() {
	}

	static ObjetoApresentacao objeto(JsonObject host) {
		return host == null ? ObjetoApresentacao.empty()
				: ObjetoApresentacao.de(AdaptadorProtocoloJson.paraNucleo(host));
	}

	static ObjetoApresentacao objeto(ObjetoApresentacao objeto) {
		return objeto == null ? ObjetoApresentacao.empty() : objeto;
	}

	static ObjetoApresentacao objeto(ObjetoJson nucleo) {
		return nucleo == null ? ObjetoApresentacao.empty() : ObjetoApresentacao.de(nucleo);
	}

	static ModeloPartida visao(JsonObject host) {
		return host == null ? ModeloPartida.vazia()
				: ModeloPartida.deDocumento(AdaptadorProtocoloJson.paraNucleo(host));
	}

	static ModeloPartida visao(ObjetoApresentacao dados) {
		return dados == null ? ModeloPartida.vazia()
				: ModeloPartida.deDocumento(dados.paraObjetoJson());
	}

	static ModeloPartida visao(ModeloPartida modelo) {
		return modelo == null ? ModeloPartida.vazia() : modelo;
	}

	static ModeloPartida visao(Envelope envelope) {
		if (envelope == null || envelope.payload() == null) {
			return ModeloPartida.vazia();
		}
		return visao(envelope.payload());
	}

	static ModeloResultado resultado(Envelope envelope) {
		if (envelope == null) {
			return new ModeloResultado(false, false, 0, ObjetoApresentacao.empty());
		}
		JsonObject payload = envelope.payload();
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		ObjetoApresentacao dados = payload.getObject("resultado")
				.map(ModelosTeste::objeto).orElse(ObjetoApresentacao.empty());
		return new ModeloResultado(aplicado, duplicado, sequencia, dados);
	}

	static ModeloResultado resultado(JsonObject resposta) {
		if (resposta == null) {
			return new ModeloResultado(false, false, 0, ObjetoApresentacao.empty());
		}
		boolean aplicado = resposta.getBoolean("aplicado").orElse(false);
		boolean duplicado = resposta.getBoolean("duplicado").orElse(false);
		long sequencia = resposta.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		ObjetoApresentacao dados = resposta.getObject("resultado")
				.map(ModelosTeste::objeto).orElse(ObjetoApresentacao.empty());
		return new ModeloResultado(aplicado, duplicado, sequencia, dados);
	}

	static ErroJogo erro(Envelope envelope) {
		if (envelope == null || envelope.payload() == null) {
			return new ErroJogo("ERRO", "");
		}
		return new ErroJogo(envelope.payload().getString("codigo").orElse("ERRO"),
				envelope.payload().getString("mensagem").orElse(""));
	}

	static ErroJogo erro(String codigo, String mensagem) {
		return new ErroJogo(codigo, mensagem);
	}

	static ObjetoApresentacao sala(SalaSnapshot snapshot) {
		return snapshot == null ? null : ObjetoApresentacao.de(snapshot.paraJson());
	}

	static FonteAtualizacoesPartida fonte(BarramentoRede barramento) {
		ControladorPartida controlador = new ControladorPartida(intencao -> 0L);
		new AdaptadorEventosRede(barramento, () -> null, controlador);
		return controlador;
	}
}
