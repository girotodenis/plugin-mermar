package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Saque;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

public enum PirataNpc implements ComportamentoAlvoNpc, EncontroRastreioNpc, DerrotaNpc, PresencaNpc {
	INSTANCIA;

	public static final int VALOR_PREMIO_ESCUNA = 5;
	public static final int VALOR_PREMIO_FRAGATA = 15;

	@Override
	public boolean elegivel(ContextoNpc contexto, Npc npc, String jogadorId) {
		if (RegrasNpc.NPC_ALERTA_PIRATA.equals(npc.id())) {
			return true;
		}
		if (contexto.prioridadeEncontroPirata(jogadorId) > 0) {
			return true;
		}
		return !contexto.jogadorEhPirata(jogadorId);
	}

	@Override
	public int[] prioridade(ContextoNpc contexto, Npc npc, String jogadorId) {
		return new int[] { contexto.ouroDe(jogadorId), contexto.tamanhoCarga(jogadorId), 0 };
	}

	@Override
	public int valorRastreio(ContextoNpc contexto, Npc npc, String jogadorAlvo) {
		return npc.pericias().rastrear();
	}

	@Override
	public boolean podeRastrear(ContextoNpc contexto, Npc npc, String jogadorId) {
		for (Npc outro : contexto.npcsAtivos()) {
			if (outro != npc && outro.categoria() == CategoriaNpc.NAVAL
					&& outro.zonaId().equals(npc.zonaId())) {
				return false;
			}
		}
		if (RegrasNpc.manOWarBloqueiaRastreio(contexto, npc)) {
			return false;
		}
		return !(contexto.jogadorNaZona(jogadorId, RegrasNpc.ZONA_TORTUGA)
				&& contexto.nacionalidadeDoCapitao(jogadorId) == Nacao.FRANCA);
	}

	@Override
	public boolean coresFalsasAplicavel(ContextoNpc contexto, Npc npc, String jogadorId) {
		return false;
	}

	@Override
	public boolean exigeDoisSucessos(ContextoNpc contexto, Npc npc, String jogadorId) {
		return false;
	}

	@Override
	public boolean permiteRerrolagemBasseTerre(ContextoNpc contexto, Npc npc, String jogadorId) {
		return false;
	}

	@Override
	public boolean consumirNobresEspanhois(ContextoNpc contexto, Npc npc, String jogadorId) {
		return false;
	}

	@Override
	public void aoDerrotar(ContextoNpc contexto, String vencedorId, Npc npc) {
		contexto.concederPremioDerrotaNpcPirata(vencedorId, npc.embarcacao());
	}

	@Override
	public Saque.Oportunidade criarOportunidadeSaque(ContextoNpc contexto, String vencedorId, Npc npc) {
		return RegrasNpc.oportunidadeSaque(contexto, npc, vencedorId, Saque.TipoAlvo.NPC_PIRATA, 0,
				List.of(), 0);
	}

	@Override
	public int premioDerrota(TipoNavio embarcacao) {
		if (embarcacao == TipoNavio.ESCUNA) {
			return VALOR_PREMIO_ESCUNA;
		}
		if (embarcacao == TipoNavio.FRAGATA) {
			return VALOR_PREMIO_FRAGATA;
		}
		return 0;
	}

	@Override
	public boolean bloqueiaOrigemCapitao(ContextoNpc contexto, String zonaId) {
		for (Npc npc : contexto.npcsAtivos()) {
			if (npc.categoria() == CategoriaNpc.PIRATA && zonaId.equals(npc.zonaId())) {
				return true;
			}
		}
		return false;
	}
}
