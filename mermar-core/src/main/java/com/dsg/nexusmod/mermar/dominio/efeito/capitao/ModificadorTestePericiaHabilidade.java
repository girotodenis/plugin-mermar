package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/** Capacidade de habilidade de capitão fornecer modificadores a testes de perícia. */
public interface ModificadorTestePericiaHabilidade extends EstrategiaHabilidadeCapitao {

	boolean ativaEmAtaqueMercante(HabilidadeCapitao habilidade);

	List<TestePericia.Modificador> modificadores(HabilidadeCapitao habilidade);
}
