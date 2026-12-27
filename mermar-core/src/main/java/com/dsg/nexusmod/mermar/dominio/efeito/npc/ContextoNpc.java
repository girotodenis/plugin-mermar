package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/** Operações mínimas das regras de NPC e encontro sobre o estado da partida. */
public interface ContextoNpc {

	boolean temTabuleiro();

	int recompensa(String jogadorId, Nacao nacao);

	int recompensasDeOutrasNacoes(String jogadorId, Nacao nacaoIgnorada);

	boolean capitaoEmGuerraCom(String jogadorId, Nacao nacaoNpc);

	boolean jogadorEhPirata(String jogadorId);

	boolean jogadorNaZona(String jogadorId, String zonaId);

	boolean zonaOficial(String zonaId);

	String zonaDoJogador(String jogadorId);

	Nacao nacionalidadeDoCapitao(String jogadorId);

	int ouroDe(String jogadorId);

	int tamanhoCarga(String jogadorId);

	List<Npc> npcsAtivos();

	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	boolean consumirRumorVisivel(String jogadorId, String codigo);

	int definirRecompensaRumor(String jogadorId, Nacao nacao, int nivel);

	void registrarEventoPublico(String jogadorId, String tipo, String detalhe);

	boolean nacaoEmGuerra(Nacao nacao);

	void registrarRecompensaPorDerrotaNaval(String vencedorId, Nacao nacao);

	void concederPremioDerrotaNpcPirata(String vencedorId, TipoNavio tipo);

	boolean localDestruido(String npcId, LocalImpacto local);

	boolean temPreparacao();

	Optional<Carta> comprarCartaCarga();

	void descartarCartaCarga(Carta carta);

	int proximoInt(int limite);

	String mercadoriaDaCargaId(String cartaId);
}
