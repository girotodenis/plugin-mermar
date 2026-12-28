package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCompraRumorGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EscolhasEfeitoTipadasTest {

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
		return new Partida("M-ESCOLHAS-TIPADAS", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson usarCarta(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", id)
				.build();
	}

	private static ObjetoJson atividade(String atividade) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", atividade)
				.build();
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static void resolverDecisao(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build()).aplicado());
	}

	private static Partida partidaComRumorInterrogar() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.acessoEfeitos().definirOuro(J1, 10);
		Carta atualCarta = partida.preparacao().comprarCarta(TipoCarta.RUMOR).orElseThrow();
		partida.acessoEfeitos().adicionarRumorSecreto(J1, new Rumor(atualCarta));
		partida.acessoEfeitos().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-49"));
		return partida;
	}

	@Test
	void interrogarComRumorAtualEscolheNovoPelaContinuacaoTipada() {
		Partida partida = partidaComRumorInterrogar();
		String atualId = partida.rumorDe(J1).orElseThrow().id();
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR));
		assertTrue(oferta.opcoes().contains(EfeitoCompraRumorGloria.OPCAO_COMPRAR));
		resolverDecisao(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_INTERROGAR));
		assertTrue(decisao.opcoes().contains(atualId));
		String novoId = decisao.opcoes().stream().filter(opcao -> !opcao.equals(atualId))
				.findFirst().orElseThrow();
		Carta novoCarta = CATALOGO.cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> carta.id().equals(novoId)).findFirst().orElseThrow();

		resolverDecisao(partida, novoId);

		assertEquals(novoId, partida.rumorDe(J1).orElseThrow().id());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Interrogar: rumor '" + novoCarta.detalhes().nome() + "' conservado"));
	}

	@Test
	void interrogarComRumorAtualEscolheAtualEDescartaNovo() {
		Partida partida = partidaComRumorInterrogar();
		String atualId = partida.rumorDe(J1).orElseThrow().id();
		resolverDecisao(partida, EfeitoCompraRumorGloria.OPCAO_COMPRAR);
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.opcoes().stream().anyMatch(opcao -> !opcao.equals(atualId)));
		int descarteAntes = partida.preparacao().rumoresNoDescarte();
		Carta atualCarta = CATALOGO.cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> carta.id().equals(atualId)).findFirst().orElseThrow();

		resolverDecisao(partida, atualId);

		assertEquals(atualId, partida.rumorDe(J1).orElseThrow().id());
		assertTrue(partida.preparacao().rumoresNoDescarte() > descarteAntes,
				"rumor novo não conservado deve ir para o descarte");
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Interrogar: rumor '" + atualCarta.detalhes().nome() + "' conservado"));
		assertNull(partida.decisaoPendente());
	}

	@Test
	void diarioDoCapitaoEscolheDirecaoPelaContinuacaoTipada() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		partida.inserirNpc(new Npc("NPC-NAV", "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA,
				TipoNavio.FRAGATA, new Pericias(2, 2, 2, 0), "Z04", false));
		partida.acessoEfeitos().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-41"));

		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_DIARIO), decisao.id());
		assertTrue(decisao.opcoes().contains("Z02"), decisao.opcoes().toString());

		resolverDecisao(partida, "Z02");

		assertNull(partida.decisaoPendente());
		assertEquals("Z02", partida.npcPorId("NPC-NAV").orElseThrow().zonaId());
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Diário do capitão: o navio naval de Capitão Naval moveu de Tortuga para Havana"));
	}

	@Test
	void aprendizAdeptoRepetePerdoarComEscolhaPendenteEResolvePorContinuacaoTipada() {
		Partida partida = partidaOficial();
		partida.rodada();
		partida.adicionarRecompensa(J2, Nacao.ESPANHA, 1, "teste");
		partida.adicionarRecompensa(J2, Nacao.INGLATERRA, 1, "teste");
		partida.preparacao().adicionarCartaGloria(J2, cartaOficial("CARTA-GLORIA-26"));

		enviar(partida, J1, passar());
		assertEquals(J2, partida.jogadorAtivo());
		Partida.ResultadoComando perdoarJ2 = enviar(partida, J2, usarCarta("CARTA-GLORIA-26"));
		assertTrue(perdoarJ2.resultado().getBoolean("escolhaPendente").orElse(false));
		resolverDecisao(partida, "ESPANHA");
		enviar(partida, J2, passar());
		assertEquals(J1, partida.jogadorAtivo());

		partida.adicionarRecompensa(J1, Nacao.ESPANHA, 1, "teste");
		partida.adicionarRecompensa(J1, Nacao.INGLATERRA, 1, "teste");
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-01"));
		int ouroJ1Antes = partida.ouro(J1);

		Partida.ResultadoComando aprendiz = enviar(partida, J1, usarCarta("CARTA-GLORIA-01"));

		assertTrue(aprendiz.aplicado());
		assertTrue(aprendiz.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals("CARTA-GLORIA-26", aprendiz.resultado().getString("cartaRepetida").orElse(""));
		assertEquals("PERDOAR", aprendiz.resultado().getString("efeitoRepetido").orElse(""));
		assertTrue(aprendiz.resultado().getString("detalheRepetido").orElse("")
				.startsWith("Escolha pendente: Perdão"));
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith("GLORIA_EFEITO_"));
		assertTrue(decisao.opcoes().containsAll(List.of("ESPANHA", "INGLATERRA")));

		resolverDecisao(partida, "INGLATERRA");

		assertEquals(0, partida.tabuleiro().recompensa(J1, Nacao.INGLATERRA));
		assertEquals(1, partida.tabuleiro().recompensa(J1, Nacao.ESPANHA));
		assertEquals(ouroJ1Antes - 3, partida.ouro(J1));
		assertTrue(partida.visaoPrivadaPara(J1).paraJson().toString()
				.contains("Perdão: removeu 1 nível(is) de recompensa INGLATERRA"));
	}
}
