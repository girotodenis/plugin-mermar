package com.dsg.nexusmod.mermar.aplicacao.rota;

import java.util.List;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;

/** Efeitos emitidos pelo coordenador de rota para o adaptador de apresentação. */
public sealed interface EventoRota {

	record EnviarTrecho(int indice, String zona, IntencaoJogo intencao) implements EventoRota {
	}

	record TrechoConfirmado(int indice, String zona) implements EventoRota {
	}

	record RotaConcluida(List<String> zonas) implements EventoRota {
		public RotaConcluida {
			zonas = List.copyOf(zonas == null ? List.of() : zonas);
		}
	}

	record RotaInterrompida(String motivo, TipoInterrupcao tipo, String zonaAtual,
			int trechosPercorridos) implements EventoRota {

		public RotaInterrompida {
			motivo = motivo == null ? "" : motivo;
			tipo = tipo == null ? TipoInterrupcao.FALHA : tipo;
			zonaAtual = zonaAtual == null ? "" : zonaAtual;
		}
	}

	enum TipoInterrupcao {
		/** Falha/recusa/timeout/conexão: deve ser exibida como erro. */
		FALHA,
		/** Interrupção por evento de jogo (combate, decisão, fim de turno): aviso. */
		AVISO
	}
}
