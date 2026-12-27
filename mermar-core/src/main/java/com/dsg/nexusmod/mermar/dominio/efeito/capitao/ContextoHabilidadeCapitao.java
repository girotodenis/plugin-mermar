package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

/** Operações mínimas das habilidades de capitão sobre o estado da partida. */
public interface ContextoHabilidadeCapitao {

	Optional<Porto> porto(String portoId);

	Optional<String> portoIdPorNome(String nome);

	boolean alvoEhPirata(String alvoId);

	int recompensaDe(String jogadorId, Nacao nacao);

	List<String> armasDe(String jogadorId);

	void definirArmas(String jogadorId, List<String> armas);

	void registrarMensagemPrivada(String jogadorId, String detalhe);
}
