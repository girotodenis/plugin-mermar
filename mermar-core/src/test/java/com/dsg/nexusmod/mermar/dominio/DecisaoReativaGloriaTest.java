package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.decisao.AposResolver;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class DecisaoReativaGloriaTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaOficial() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		Partida partida = new Partida("M-DECISAO-REATIVA", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		return partida;
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	@Test
	void escolhaDeGloriaComDadosSelecionaveisExpoeIndicesNaVisaoPrivada() {
		Partida partida = partidaOficial();
		Gloria gloria = new Gloria(cartaOficial("CARTA-GLORIA-22"));
		new ContextoEfeitoPartida(partida).solicitarEscolhaGloria(J1, gloria,
				"Perdão: escolher nação", List.of("ESPANHA", "FRANCA"), DadosEscolhaGloria.vazios(),
				List.of(0, 1));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals(List.of(0, 1), decisao.dadosSelecionaveis());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString().contains("dadosSelecionaveis"),
				"a projeção privada deve expor os dados selecionáveis");

		ObjetoJson resolver = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", "FRANCA")
				.put("dados", ListaJson.of(new NumeroJson(BigDecimal.ONE)))
				.build();
		assertTrue(enviar(partida, J1, resolver).aplicado());
		assertNull(partida.decisaoPendente());
	}

	@Test
	void reacaoDeGloriaAbreDecisaoTipadaERegistraMensagemPrivada() {
		Partida partida = partidaOficial();
		Gloria gloria = new Gloria(cartaOficial("CARTA-GLORIA-22"));
		partida.acessoEfeitos().abrirGloriaReativa("FALHA_RASTREAR", J1, gloria,
				"Transformar a falha em sucesso?", List.of("USAR", "NAO_USAR"), List.of(),
				DadosEscolhaGloria.vazios(), AposResolver.NENHUM);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("GLORIA_REATIVA_"), decisao.id());
		assertEquals("GLORIA_REATIVA", decisao.tipo());

		ObjetoJson resolver = ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", "USAR")
				.build();
		assertTrue(enviar(partida, J1, resolver).aplicado());
		assertNull(partida.decisaoPendente());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Reação de glória (FALHA_RASTREAR)"));
	}

	@Test
	void dadosEscolhaGloriaCopiaIndicesSelecionados() {
		DadosEscolhaGloria dados = DadosEscolhaGloria.vazios().comDadosSelecionados(List.of(2, 0));
		assertEquals(List.of(2, 0), dados.dadosSelecionados());
		assertEquals(List.of(), DadosEscolhaGloria.vazios().dadosSelecionados());
	}
}
