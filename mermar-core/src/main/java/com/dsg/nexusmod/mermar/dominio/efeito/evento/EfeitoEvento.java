package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public interface EfeitoEvento extends RegistroEfeitos.EstrategiaEfeito {

	ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento);
}
