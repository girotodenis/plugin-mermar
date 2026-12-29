package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Map;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.EventoDetalhes;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista da missão "Transporte de prisioneiro" ({@code PRISIONEIRO_LIBERTADO}):
 * o prisioneiro libertado ao sair de Port Royal anula 1 impacto na tripulação
 * uma vez por batalha/ataque, tanto em combate de tripulação quanto em ataque
 * mercante, enquanto estiver contratado (D-66).
 *
 * <p>Estratégia sem estado; o limite de uso por batalha fica em
 * {@code EstadoCombateTripulacao} e o do ataque mercante em
 * {@code Partida.AtaqueMercante}, limpos ao final de cada combate/ataque.</p>
 */
public enum PrisioneiroLibertado implements EfeitoMitigacaoImpactoEspecialista {
	INSTANCIA;

	/** Identificador da carta sintética do especialista da missão. */
	public static final String CARTA_ID = "CARTA-MISSAO-22-ESPECIALISTA";

	/** Nome exibível do especialista da missão. */
	public static final String NOME = "Prisioneiro libertado";

	/** Texto exibido no inventário de especialistas do jogador. */
	public static final String TEXTO = "Prisioneiro libertado (Transporte de prisioneiro): anula 1 impacto na "
			+ "tripulação uma vez por batalha/ataque (combate de tripulação e ataque mercante), permanente "
			+ "enquanto contratado.";

	@Override
	public boolean podeMitigarImpactoEm(LocalImpacto local, ContextoUso contexto) {
		return local == LocalImpacto.TRIPULACAO
				&& (contexto == ContextoUso.COMBATE_TRIPULACAO || contexto == ContextoUso.ATAQUE_MERCANTE);
	}

	@Override
	public String rotuloMitigacaoImpacto() {
		return NOME;
	}

	/**
	 * Carta sintética do especialista concedido pela missão (não pertence ao
	 * catálogo de cartas; usada apenas para representar o especialista no estado).
	 *
	 * @return carta do especialista da missão
	 */
	public static Carta cartaMissao() {
		DetalhesCarta detalhes = new DetalhesCarta("P09", "", null, null, null, 0,
				new EfeitoCarta(EfeitoCarta.TRANSPORTE_DE_PRISIONEIRO, true), false, false, false, false,
				Set.of(), TipoEspecialista.PRISIONEIRO_LIBERTADO, Map.of(), 0, 0, EventoDetalhes.vazio(),
				"", "", "", Map.of(), NOME);
		return new Carta(CARTA_ID, TipoCarta.MISSAO, TEXTO, true, false, detalhes);
	}

	/**
	 * Indica se a capacidade está registrada para o tipo de especialista.
	 *
	 * @return tipo de especialista desta estratégia
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.PRISIONEIRO_LIBERTADO;
	}
}
