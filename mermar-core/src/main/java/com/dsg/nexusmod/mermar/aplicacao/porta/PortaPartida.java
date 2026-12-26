package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Optional;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Porta de acesso de uma partida para um jogador autenticado. A autoridade
 * permanece no servidor/agregado: o cliente envia intenções tipadas e recebe
 * apenas resultados e visões autorizadas para a própria identidade. O método
 * {@link #executar(IntencaoJogo)} pode bloquear aguardando resposta remota e
 * não deve ser chamado na thread de interface.
 */
public interface PortaPartida extends AutoCloseable {

	String jogadorId();

	Optional<VisaoJogador> visao();

	Optional<SalaSnapshot> sala();

	ResultadoJogo executar(IntencaoJogo intencao);

	Assinatura assinar(OuvintePartida ouvinte);

	boolean fechada();

	@Override
	void close();

	default void fechar() {
		close();
	}
}
