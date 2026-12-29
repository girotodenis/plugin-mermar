package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.Navio;

/** Capacidade de modificação alterar os atributos gerais da embarcação. */
public interface AplicacaoNavioModificacao extends EstrategiaModificacao {

	Navio aplicar(Navio navio);
}
