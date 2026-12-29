package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/** Serializa entidades compartilhadas entre a visão pública e as visões do jogador. */
final class ProjecaoVisoesComuns {

	private ProjecaoVisoesComuns() {
	}

	/** Converte a linha do tempo de eventos usando o JSON canônico de cada evento. */
	static ListaJson eventosJsonArray(List<Partida.Evento> eventos) {
		List<ValorJson> eventosJson = new ArrayList<>(eventos.size());
		for (Partida.Evento evento : eventos) {
			eventosJson.add(evento.paraJson());
		}
		return ListaJson.of(eventosJson.toArray(ValorJson[]::new));
	}

	/** Converte especialistas para o array JSON preservando a ordem da lista. */
	static List<ValorJson> especialistasParaJson(List<Especialista> especialistas) {
		List<ValorJson> valores = new ArrayList<>(especialistas.size());
		for (Especialista especialista : especialistas) {
			valores.add(especialista.paraJson());
		}
		return valores;
	}
}
