package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.PoliticaJogadorAutomatico;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PoliticaJogadorAutomaticoTest {

	private static final class AleatoriedadeNeutra implements Aleatoriedade {
		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Dado dadoSucesso() {
		return Dado.comSorteio(() -> FaceDado.SUCESSO_1);
	}

	@Test
	void completaDraftEscolheNavioEResolveDecisaoPassandoPeloServico() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeNeutra(), ModoCapitaes.LOTE_ESCOLHA, true);
		Partida partida = new Partida("P-AUTO-DRAFT", List.of("J1", "J2"), preparacao, dadoSucesso());
		ServicoPartida servico = ServicoPartida.de(partida);
		PoliticaJogadorAutomatico politica = new PoliticaJogadorAutomatico(new AleatoriedadeNeutra());

		List<String> falhasDraft = new ArrayList<>();
		int passos = politica.processar(List.of("J1", "J2"), servico, (jogador, erro) -> {
			if (!erro.startsWith("limite de comandos automáticos")) {
				falhasDraft.add(jogador + ":" + erro);
			}
		});
		assertTrue(falhasDraft.isEmpty(), "falhas: " + falhasDraft);
		assertTrue(passos > 0);
		assertTrue(passos <= PoliticaJogadorAutomatico.LIMITE_PASSOS);
		assertFalse(preparacao.draftAtivo());
		assertTrue(preparacao.revelada());
		assertEquals(TipoNavio.ESCUNA, preparacao.navio("J1").tipo());
		assertEquals(TipoNavio.ESCUNA, preparacao.navio("J2").tipo());

		Partida decisaoPartida = FixtureFase06.partida();
		ServicoPartida decisaoServico = ServicoPartida.de(decisaoPartida);
		decisaoPartida.definirDecisaoPendente("D-AUTO", "J1", "Escolha", List.of("A", "B"));
		Optional<IntencaoJogo> deJ2 = politica.proximoComando(decisaoPartida, "J2");
		assertFalse(deJ2.isPresent(), "outro jogador não resolve decisão alheia");
		Optional<IntencaoJogo> deJ1 = politica.proximoComando(decisaoPartida, "J1");
		assertTrue(deJ1.isPresent());
		assertEquals("A", deJ1.get().documento().getString("opcao").orElse(""));
		List<String> falhasDecisao = new ArrayList<>();
		int aplicados = politica.processar(List.of("J1"), decisaoServico, (jogador, erro) -> {
			if (!erro.startsWith("limite de comandos automáticos")) {
				falhasDecisao.add(erro);
			}
		});
		assertTrue(falhasDecisao.isEmpty(), "falhas: " + falhasDecisao);
		assertTrue(aplicados > 0);
		assertTrue(decisaoServico.decisaoPendente().isEmpty());
	}

	@Test
	void resolveSucessaoDoLoteEPassaQuandoPirataBloqueiaODestino() {
		Preparacao preparacao = new Preparacao(FixtureFase12.catalogo(5), List.of("J1", "J2"),
				new AleatoriedadeNeutra(), ModoCapitaes.LOTE_ESCOLHA);
		preparacao.escolherInicial("J1", preparacao.loteDe("J1").get(0).id(), TipoNavio.ESCUNA);
		preparacao.escolherInicial("J2", preparacao.loteDe("J2").get(0).id(), TipoNavio.CARAVELA);
		Partida partida = new Partida("P-AUTO-SUCESSAO", List.of("J1", "J2"), preparacao, dadoSucesso());
		partida.iniciarCombateTripulacaoEntreJogadores("J1", "J2");
		ServicoPartida servico = ServicoPartida.de(partida);
		PoliticaJogadorAutomatico politica = new PoliticaJogadorAutomatico(new AleatoriedadeNeutra());
		Optional<IntencaoJogo> sucessao = politica.proximoComando(partida, "J2");
		assertTrue(sucessao.isPresent());
		assertEquals(Partida.ACAO_ESCOLHER_SUCESSOR, sucessao.get().acao());
		assertTrue(servico.executar("J2", servico.ultimaSequencia("J2") + 1, sucessao.get()).aplicado());
		assertTrue(partida.capitaoSucessor("J2").isPresent());

		Partida movimento = FixtureFase06.partida();
		assertTrue(ServicoPartida.de(movimento).passar("J1", 1).aplicado());
		String zona = movimento.posicaoNavio("J2").zonaId();
		movimento.inserirNpc(new Npc("PIRATA-AUTO", "Pirata", CategoriaNpc.PIRATA, Nacao.DESCONHECIDA,
				TipoNavio.ESCUNA, new Pericias(1, 1, 1, 1), zona, false));
		assertEquals(Partida.ACAO_PASSAR,
				politica.proximoComando(movimento, "J2").orElseThrow().acao());
		movimento.removerNpcDerrotado("PIRATA-AUTO");
		IntencaoJogo mover = politica.proximoComando(movimento, "J2").orElseThrow();
		assertEquals(Partida.ACAO_MOVER, mover.acao());
		List<String> falhas = new ArrayList<>();
		int passosMovimento = politica.processar(List.of("J2"), ServicoPartida.de(movimento),
				(jogador, erro) -> {
					if (!erro.startsWith("limite de comandos automáticos")) {
						falhas.add(erro);
					}
				});
		assertTrue(passosMovimento > 0);
		assertTrue(falhas.isEmpty(), "política deve escolher comandos legais: " + falhas);
	}
}
