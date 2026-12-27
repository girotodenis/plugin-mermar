package com.dsg.nexusmod.mermar.dominio.erro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class ErroDominioTest {

	@Test
	void codigosMigradosReutilizamConstantesDeRegraJogoException() {
		assertEquals(RegraJogoException.PARTIDA_JA_INICIADA, CodigoErro.PARTIDA_JA_INICIADA.codigo());
		assertEquals(RegraJogoException.SALA_CHEIA, CodigoErro.SALA_CHEIA.codigo());
		assertEquals(RegraJogoException.NAO_ANFITRIAO, CodigoErro.NAO_ANFITRIAO.codigo());
		assertEquals(RegraJogoException.INICIO_INVALIDO, CodigoErro.INICIO_INVALIDO.codigo());
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, CodigoErro.JOGADOR_DESCONHECIDO.codigo());
		assertEquals(RegraJogoException.IDENTIDADE_INVALIDA, CodigoErro.IDENTIDADE_INVALIDA.codigo());
		assertEquals(RegraJogoException.NOME_INVALIDO, CodigoErro.NOME_INVALIDO.codigo());
		assertEquals(RegraJogoException.JOGADOR_DUPLICADO, CodigoErro.JOGADOR_DUPLICADO.codigo());
		assertEquals(RegraJogoException.FORA_DE_ORDEM, CodigoErro.FORA_DE_ORDEM.codigo());
		assertEquals(RegraJogoException.COMANDO_INVALIDO, CodigoErro.COMANDO_INVALIDO.codigo());
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, CodigoErro.PARTIDA_ENCERRADA.codigo());
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, CodigoErro.OURO_INSUFICIENTE.codigo());
		assertEquals(RegraJogoException.CARTA_NAO_POSSIDA, CodigoErro.CARTA_NAO_POSSIDA.codigo());
	}

	@Test
	void mapeamentoParaRegraJogoPreservaCodigoMensagemEContexto() {
		ErroDominio erro = ErroDominio.de(CodigoErro.OURO_INSUFICIENTE, "Ouro insuficiente para a compra")
				.comContexto("jogador", "J1")
				.comContexto("custo", "10");

		RegraJogoException excecao = erro.paraRegraJogoException();

		assertEquals(RegraJogoException.OURO_INSUFICIENTE, excecao.codigo());
		assertEquals("Ouro insuficiente para a compra", excecao.getMessage());
		assertEquals(Map.of("jogador", "J1", "custo", "10"), excecao.contexto());
		assertEquals(Optional.of("J1"), excecao.contexto("jogador"));
		assertEquals(Optional.empty(), excecao.contexto("ausente"));
	}

	@Test
	void contextoNaoAlteraMensagemNemJsonDeErro() {
		RegraJogoException semContexto = ErroDominio.de(CodigoErro.SALA_CHEIA, "Sala cheia")
				.paraRegraJogoException();
		RegraJogoException comContexto = ErroDominio.de(CodigoErro.SALA_CHEIA, "Sala cheia")
				.comContexto("limiteMaximo", "2")
				.paraRegraJogoException();

		assertEquals(semContexto.codigo(), comContexto.codigo());
		assertEquals(semContexto.getMessage(), comContexto.getMessage());
		assertEquals(ErroJogo.de(semContexto), ErroJogo.de(comContexto));
		assertEquals(new ErroJogo(RegraJogoException.SALA_CHEIA, "Sala cheia"), ErroJogo.de(comContexto));
	}

	@Test
	void contextoOpcionalEImutavel() {
		ErroDominio base = ErroDominio.de(CodigoErro.NAO_ANFITRIAO, "Somente o anfitrião");
		ErroDominio comContexto = base.comContexto("solicitante", "J2");

		assertTrue(base.contexto().isEmpty());
		assertEquals(Map.of("solicitante", "J2"), comContexto.contexto());
		assertThrows(UnsupportedOperationException.class, () -> comContexto.contexto().put("x", "y"));
		assertFalse(comContexto.contexto("solicitante").isEmpty());
	}

	@Test
	void salaMantemCodigoMensagemEContextoNosLancamentosMigrados() {
		RegraJogoException nomeInvalido = assertThrows(RegraJogoException.class,
				() -> new Sala("M-1", " ", "J1", "Anfitriao", "token", 2, 2, false));
		assertEquals(RegraJogoException.NOME_INVALIDO, nomeInvalido.codigo());
		assertEquals("nome da sala é obrigatório", nomeInvalido.getMessage());
		assertEquals(Optional.of("nome da sala"), nomeInvalido.contexto("campo"));

		Sala sala = new Sala("M-1", "Sala Teste", "J1", "Anfitriao", "token-anfitriao", 2, 2, false);
		sala.definirConectado("J1", true);
		RegraJogoException desconhecido = assertThrows(RegraJogoException.class,
				() -> sala.definirPronto("J9", true));
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, desconhecido.codigo());
		assertEquals("Jogador não pertence à sala: J9", desconhecido.getMessage());
		assertEquals(Optional.of("J9"), desconhecido.contexto("jogador"));

		sala.entrarNovo("Convidado", "J2", "token-2");
		RegraJogoException cheia = assertThrows(RegraJogoException.class,
				() -> sala.entrarNovo("Terceiro", "J3", "token-3"));
		assertEquals(RegraJogoException.SALA_CHEIA, cheia.codigo());
		assertEquals("Sala cheia: máximo de 2 participantes (intervalo provisório a confirmar)",
				cheia.getMessage());
		assertEquals(Optional.of("2"), cheia.contexto("limiteMaximo"));
	}

	@Test
	void partidaMantemCodigoMensagemEContextoNasValidacoesDeComandoMigradas() {
		Partida partida = new Partida("M-1", List.of("J1", "J2"));
		ComandoJogo comando = ComandoJogo.de(ObjetoJson.builder().put("acao", "MOVER").build());

		RegraJogoException jogador = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J9", 1, comando));
		assertEquals(RegraJogoException.JOGADOR_DESCONHECIDO, jogador.codigo());
		assertEquals("Jogador não pertence à partida: J9", jogador.getMessage());
		assertEquals(Optional.of("J9"), jogador.contexto("jogador"));

		RegraJogoException sequencia = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 0, comando));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, sequencia.codigo());
		assertEquals("Sequência de comando deve ser maior que zero", sequencia.getMessage());
		assertEquals(Optional.of("0"), sequencia.contexto("sequencia"));

		assertTrue(partida.aplicarComando("J1", 1, comando).aplicado());
		RegraJogoException foraDeOrdem = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 3, comando));
		assertEquals(RegraJogoException.FORA_DE_ORDEM, foraDeOrdem.codigo());
		assertEquals("Sequência fora de ordem para J1: esperada 2, recebida 3", foraDeOrdem.getMessage());
		assertEquals(Optional.of("J1"), foraDeOrdem.contexto("jogador"));
		assertEquals(Optional.of("2"), foraDeOrdem.contexto("esperada"));
		assertEquals(Optional.of("3"), foraDeOrdem.contexto("recebida"));
	}
}
