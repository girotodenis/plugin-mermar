package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Capacidade de especialista reagir a um teste de perícia fora de combate
 * (ex.: Observador repetindo 1 dado em Rastrear).
 *
 * <p>A estratégia declara as perícias reagidas e quantos dados podem ser
 * repetidos; a execução da repetição permanece no orquestrador.</p>
 */
public interface EfeitoReacaoTesteEspecialista extends EstrategiaEspecialista {

	/**
	 * Perícias cujos testes podem receber a reação do especialista.
	 *
	 * @return conjunto imutável de perícias
	 */
	Set<Pericia> periciasReagidas();

	/**
	 * Quantidade de dados que a reação permite repetir por teste.
	 *
	 * @param contexto    operações de especialista no agregado
	 * @param jogadorId   jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return quantidade de dados repetidos (0 quando indisponível)
	 */
	int dadosRepetidos(ContextoEspecialista contexto, String jogadorId, Especialista especialista);
}
