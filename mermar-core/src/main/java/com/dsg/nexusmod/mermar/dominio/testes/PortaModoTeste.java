package com.dsg.nexusmod.mermar.dominio.testes;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Ponte interna entre {@link HarnessModoTeste} e o agregado {@code Partida}.
 * O estado permanece na partida (D-008); esta porta apenas expõe as operações
 * de leitura/mutação necessárias, preservando os pontos de validação e registro
 * já usados pelo agregado.
 */
public interface PortaModoTeste {

	RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem);

	String anfitriaoId();

	void validarJogador(String jogadorId);

	boolean partidaEmAndamento();

	// Evento manual da rodada
	List<Carta> cartasEventoDisponiveis();

	void definirSelecaoEventoPendente(List<Carta> cartas);

	List<Carta> selecaoEventoPendente();

	boolean rodadaAguardandoEvento();

	Optional<Carta> retirarCartaEvento(String cartaId);

	void iniciarEventoDaRodada(Carta carta);

	void finalizarPorEncerramentoImediato(String motivo);

	// Recursos e cartas de teste
	int ouroDe(String jogadorId);

	void definirOuro(String jogadorId, int ouro);

	List<Carga> cargaDe(String jogadorId);

	int capacidadeDeCarga(String jogadorId);

	Optional<Carta> retirarCartaCargaDisponivel(String cartaId);

	void adicionarCarga(String jogadorId, Carga carga);

	String mercadoriaDaCargaId(String cartaId);

	Optional<Carta> cartaDoCatalogo(TipoCarta tipo, String cartaId);

	List<Carta> cartasGloria(String jogadorId);

	List<Rumor> rumoresSecretos(String jogadorId);

	String adicionarCartaMissaoTeste(String jogadorId, Carta carta);

	String adicionarCartaGloriaTeste(String jogadorId, Carta carta);

	String adicionarCartaRumorTeste(String jogadorId, Carta carta);

	// Registro e resultado do comando
	void registrarEvento(long sequencia, String jogadorId, String acao, String detalhe);

	void registrarMensagemPrivada(String jogadorId, String detalhe);

	void registrarResultado(String jogadorId, long sequencia, ObjetoJson resultado);

	void incrementarVersao();

	int rodadaNumero();

	String jogadorAtivo();

	int acoesRestantes();
}
