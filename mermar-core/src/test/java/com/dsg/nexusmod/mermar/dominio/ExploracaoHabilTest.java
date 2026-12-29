package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.ExploracaoHabil;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ExploracaoHabilTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final String CARTA_06 = "CARTA-GLORIA-06";
	private static final String CARTA_47 = "CARTA-GLORIA-47";

	private static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida partidaOficial(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-EXPLORACAO-HABIL", List.of(J1, J2), preparacao, dado);
	}

	private static void esvaziarBaralhoGloria(Partida partida) {
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
	}

	private static Partida partidaComCarta(String cartaId, Dado dado) {
		Partida partida = partidaOficial(dado);
		esvaziarBaralhoGloria(partida);
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(cartaId));
		partida.rodada();
		partida.registrarMovimento(J1, "Z01", "");
		return partida;
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, decisao.jogadorId(), ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static ObjetoJson rastrear(String alvo) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null) {
			builder.put("alvo", alvo);
		}
		return builder.build();
	}

	private static Dado dadoFalha() {
		return Dado.comSorteio(() -> FaceDado.UM);
	}

	private static Npc npcNaval(String id, String zona) {
		return new Npc(id, "Capitão Naval", CategoriaNpc.NAVAL, Nacao.ESPANHA, TipoNavio.FRAGATA,
				new Pericias(2, 2, 2, 0), zona, false);
	}

	@Test
	void capacidadeRegistradaReageSomenteAFalhaDeRastrear() {
		EfeitoReacaoTeste capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.EXPLORACAO_HABIL, EfeitoReacaoTeste.class).orElseThrow();
		assertTrue(capacidade == ExploracaoHabil.INSTANCIA);
		assertEquals(Set.of(Pericia.RASTREAR), capacidade.periciasReagidas());
		assertTrue(capacidade.somenteEmFalha());
	}

	@Test
	void falhaDeRastreioOfereceDecisaoEUsarConverteTesteSemNovaRolagem() {
		for (String cartaId : List.of(CARTA_06, CARTA_47)) {
			Partida partida = partidaComCarta(cartaId, dadoFalha());
			int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

			Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear(null));

			assertTrue(rastreio.aplicado());
			assertTrue(rastreio.resultado().getBoolean("escolhaPendente").orElse(false));
			assertEquals(1, partida.testesPericia().size());
			TestePericia original = partida.testesPericia().get(0);
			assertFalse(original.sucesso(), "rolagem inicial deve falhar");
			assertEquals(0, original.sucessos());
			Partida.DecisaoPendente decisao = partida.decisaoPendente();
			assertNotNull(decisao, "falha de Rastrear deve oferecer a reação");
			assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), decisao.id());
			assertEquals(J1, decisao.jogadorId());
			assertEquals(List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR),
					decisao.opcoes());
			assertTrue(decisao.dadosSelecionaveis().isEmpty());
			assertTrue(decisao.descricao().contains("Exploração hábil"), decisao.descricao());
			assertTrue(decisao.descricao().contains("Rastrear"), decisao.descricao());
			assertTrue(decisao.descricao().contains("rolagem:"), decisao.descricao());
			assertTrue(decisao.descricao().contains("resultado FALHA"), decisao.descricao());
			assertTrue(decisao.descricao().contains("resultado SUCESSO"), decisao.descricao());
			assertTrue(decisao.descricao().contains("1 sucesso"), decisao.descricao());

			resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

			assertNull(partida.decisaoPendente());
			assertEquals(1, partida.testesPericia().size(), "não deve criar nova rolagem/teste");
			TestePericia convertido = partida.testesPericia().get(0);
			assertEquals(original.id(), convertido.id(), "deve converter o teste existente");
			assertTrue(convertido.sucesso());
			assertEquals(1, convertido.sucessos());
			assertTrue(convertido.quantidadeDados() >= 1);
			assertFalse(partida.preparacao().cartasGloria(J1).stream()
					.anyMatch(carta -> carta.id().equals(cartaId)), "usar descarta a carta");
			assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
			String detalheEsperado = "Exploração hábil: considerou a rolagem com 1 sucesso (dado 1";
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
							&& evento.detalhePublico().contains(detalheEsperado)
							&& evento.detalhePublico().contains("FALHA para SUCESSO")),
					"evento público deve registrar a conversão do dado");
			assertTrue(partida.eventos().stream()
					.anyMatch(evento -> Partida.ACAO_RASTREAR.equals(evento.acao())
							&& evento.detalhePublico().contains("resultado SUCESSO")),
					"evento público deve registrar o rastreio atualizado");
			assertTrue(partida.mensagensPrivadas().stream()
					.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
							&& mensagem.texto().contains(detalheEsperado)),
					"mensagem privada deve registrar a conversão");
			String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
			assertTrue(privada.contains("resolucaoGloria"), "projeção privada deve expor a resolução");
			assertTrue(privada.contains(detalheEsperado), "projeção privada deve trazer o dado convertido");
			assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
					partida.visaoPublicaPara(J2).paraJson().get("eventos"),
					"eventos públicos devem ser iguais entre jogadores");
		}
	}

	@Test
	void recusaMantemCartaEFalhaOriginal() {
		Partida partida = partidaComCarta(CARTA_06, dadoFalha());
		enviar(partida, J1, rastrear(null));
		assertNotNull(partida.decisaoPendente());

		resolver(partida, EfeitoReacaoTeste.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_06)), "recusar mantém a carta na mão");
		TestePericia teste = partida.testesPericia().get(0);
		assertFalse(teste.sucesso(), "falha original deve ser mantida");
		assertEquals(0, teste.sucessos());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_RASTREAR.equals(evento.acao())
						&& evento.detalhePublico().contains("resultado FALHA")),
				"histórico mantém a falha do rastreio");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())),
				"recusa não usa a carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Exploração hábil")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
	}

	@Test
	void rastreioBemSucedidoNaoOfereceNemConsomeCarta() {
		Partida partida = partidaComCarta(CARTA_06, Dado.comSorteio(() -> FaceDado.SUCESSO_1));

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear(null));

		assertTrue(rastreio.aplicado());
		assertNull(partida.decisaoPendente(), "sucesso não oferece reação");
		assertTrue(partida.testesPericia().get(0).sucesso());
		assertTrue(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_06)), "carta deve permanecer na mão");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
	}

	@Test
	void falhaContraJogadorConvertidaAbreCombate() {
		Partida partida = partidaComCarta(CARTA_06, dadoFalha());
		partida.registrarMovimento(J2, "Z01", "");

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear(J2));
		assertTrue(rastreio.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), decisao.id());

		resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

		Combate combate = partida.combateAtual().orElseThrow();
		assertEquals(J2, combate.oponenteDe(J1));
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_06)), "usar descarta a carta");
	}

	@Test
	void falhaContraNpcConvertidaAbreCombate() {
		Partida partida = partidaComCarta(CARTA_47, dadoFalha());
		partida.inserirNpc(npcNaval("NPC-NAV", "Z01"));

		Partida.ResultadoComando rastreio = enviar(partida, J1, rastrear("NPC-NAV"));
		assertTrue(rastreio.aplicado());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_RASTREIO), decisao.id());

		resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

		Combate combate = partida.combateAtual().orElseThrow();
		assertEquals("NPC-NAV", combate.oponenteDe(J1));
		assertFalse(partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA_47)), "usar descarta a carta");
	}
}
