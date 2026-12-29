package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.EnumMap;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Captura;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

final class RegrasNpc {

	static final String NPC_ALERTA_PIRATA = "ALERTA-PIRATA";
	static final String ZONA_NASSAU = "Z01";
	static final String ZONA_TORTUGA = "Z04";
	static final String ZONA_BASSE_TERRE = "Z06";
	static final String ZONA_TRINIDAD = "Z16";

	private RegrasNpc() {
	}

	static boolean manOWarBloqueiaRastreio(ContextoNpc contexto, Npc npc) {
		if (npc.embarcacao() != TipoNavio.MAN_O_WAR) {
			return false;
		}
		long manOWars = contexto.npcsAtivos().stream()
				.filter(outro -> outro.zonaId().equals(npc.zonaId())
						&& outro.embarcacao() == TipoNavio.MAN_O_WAR)
				.count();
		return manOWars >= 2;
	}

	static Saque.Oportunidade oportunidadeSaque(ContextoNpc contexto, Npc npc, String vencedorId,
			Saque.TipoAlvo tipoAlvo, int ouro, List<Carga> cargas, int impactosCarga) {
		boolean afundado = contexto.localDestruido(npc.id(), LocalImpacto.CASCO);
		boolean podeCapturar = Captura.podeReivindicar(true, afundado);
		Navio navio = afundado ? null : npc.navioBase();
		EnumMap<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int valor = npc.dano(local);
			if (valor > 0) {
				danos.put(local, valor);
			}
		}
		return new Saque.Oportunidade(vencedorId, npc.id(), tipoAlvo, true, afundado, ouro, cargas,
				List.of(), null, List.of(), List.of(), navio, danos, podeCapturar, impactosCarga);
	}
}
