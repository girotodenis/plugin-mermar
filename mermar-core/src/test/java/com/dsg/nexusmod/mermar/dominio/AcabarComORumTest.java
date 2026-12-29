package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcabarComORum;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class AcabarComORumTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String CARTA = "CARTA-GLORIA-44";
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

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static String cargaRum() {
		return CATALOGO.cartas(TipoCarta.CARGA).stream()
				.map(Carta::id)
				.filter(id -> "RUM".equalsIgnoreCase(CATALOGO.mercadoriaDaCarta(id).orElse("")))
				.findFirst().orElseThrow();
	}

	private static Partida partida(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2), new AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-ACABAR-COM-O-RUM", List.of(J1, J2), preparacao, dado);
	}

	private static Partida partidaComCarta(Dado dado) {
		Partida partida = partida(dado);
		for (Carta carta : CATALOGO.cartas(TipoCarta.GLORIA)) {
			partida.preparacao().retirarCarta(TipoCarta.GLORIA, carta.id());
		}
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA));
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

	private static void posicionarNoPorto(Partida partida, String porto) {
		partida.registrarMovimento(J1, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void definirEstado(Partida partida, List<String> cargas, Integer tripulacaoAtual) {
		ObjetoJson.Builder builder = ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10));
		if (cargas != null) {
			builder.put("carga", ListaJson.ofStrings(cargas));
		}
		if (tripulacaoAtual != null) {
			builder.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoAtual));
		}
		partida.definirEstadoPrivado(J1, builder.build());
	}

	private static ObjetoJson recrutar() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build();
	}

	private static ObjetoJson obterRumor() {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", "OBTER")
				.build();
	}

	private static boolean cartaNaMao(Partida partida) {
		return partida.preparacao().cartasGloria(J1).stream()
				.anyMatch(carta -> carta.id().equals(CARTA));
	}

	@Test
	void capacidadeRegistradaReageAFalhasDeLiderancaEInfluencia() {
		EfeitoReacaoTeste capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.ACABAR_COM_O_RUM, EfeitoReacaoTeste.class).orElseThrow();
		assertTrue(capacidade == AcabarComORum.INSTANCIA);
		assertEquals(Set.of(Pericia.LIDERANCA, Pericia.INFLUENCIA), capacidade.periciasReagidas());
		assertTrue(capacidade.somenteEmFalha());
	}

	@Test
	void falhaDeLiderancaNoRecrutamentoConverteEmSucessoEConsomeCartaSemRum() {
		Partida partida = partidaComCarta(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		posicionarNoPorto(partida, "P01");
		int capacidade = partida.preparacao().navio(J1).tripulacao();
		definirEstado(partida, null, Math.max(0, capacidade - 1));
		int descarteAntes = partida.preparacao().cartasGloriaNoDescarte();

		Partida.ResultadoComando recrutou = enviar(partida, J1, recrutar());

		assertTrue(recrutou.aplicado());
		assertTrue(recrutou.resultado().getBoolean("escolhaPendente").orElse(false));
		assertEquals(1, partida.testesPericia().size());
		TestePericia original = partida.testesPericia().get(0);
		assertFalse(original.sucesso(), "rolagem inicial deve falhar");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertTrue(decisao.id().startsWith(Partida.DECISAO_GLORIA_REACAO_TESTE), decisao.id());
		assertEquals(J1, decisao.jogadorId());
		assertEquals(List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR),
				decisao.opcoes());
		assertTrue(decisao.descricao().contains("Acabar com o rum"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Liderança"), decisao.descricao());
		assertTrue(decisao.descricao().contains("resultado FALHA"), decisao.descricao());
		assertTrue(decisao.descricao().contains("SUCESSO"), decisao.descricao());
		assertTrue(decisao.descricao().contains("Sem carga de RUM"), decisao.descricao());

		resolver(partida, EfeitoReacaoTeste.OPCAO_USAR);

		assertNull(partida.decisaoPendente());
		assertEquals(1, partida.testesPericia().size(), "não deve criar nova rolagem/teste");
		TestePericia convertido = partida.testesPericia().get(0);
		assertEquals(original.id(), convertido.id(), "deve converter o teste existente");
		assertTrue(convertido.sucesso());
		assertEquals(1, convertido.sucessos());
		assertFalse(cartaNaMao(partida), "sem RUM, usar descarta a carta");
		assertEquals(descarteAntes + 1, partida.preparacao().cartasGloriaNoDescarte());
		assertEquals(capacidade, partida.tripulacaoAtual(J1), "sucesso no recrutamento completa a tripulação");
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Acabar com o rum")
						&& evento.detalhePublico().contains("FALHA para SUCESSO")),
				"evento público deve registrar a conversão");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Acabar com o rum")),
				"mensagem privada deve registrar a conversão");
		String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privada.contains("resolucaoGloria"), "projeção privada deve expor a resolução");
		assertTrue(privada.contains("Acabar com o rum"), "projeção privada deve trazer o detalhe");
		assertEquals(partida.visaoPublicaPara(J1).paraJson().get("eventos"),
				partida.visaoPublicaPara(J2).paraJson().get("eventos"),
				"eventos públicos devem ser iguais entre jogadores");
	}

	@Test
	void recusaMantemCartaEFalhaOriginal() {
		Partida partida = partidaComCarta(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		posicionarNoPorto(partida, "P01");
		int capacidade = partida.preparacao().navio(J1).tripulacao();
		definirEstado(partida, null, Math.max(0, capacidade - 1));
		enviar(partida, J1, recrutar());
		assertNotNull(partida.decisaoPendente());

		resolver(partida, EfeitoReacaoTeste.OPCAO_NAO_USAR);

		assertNull(partida.decisaoPendente());
		assertTrue(cartaNaMao(partida), "recusa mantém a carta na mão");
		TestePericia teste = partida.testesPericia().get(0);
		assertFalse(teste.sucesso(), "falha original deve ser mantida");
		assertEquals(0, teste.sucessos());
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())),
				"recusa não usa a carta");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Acabar com o rum")
						&& mensagem.texto().contains("recusada")),
				"recusa deve ser registrada em mensagem privada");
	}

	@Test
	void falhaDeInfluenciaComRumOfereceManterCartaEDescartarCarga() {
		Partida partida = partidaComCarta(Dado.comSorteio(() -> FaceDado.UM));
		partida.rodada();
		posicionarNoPorto(partida, "P01");
		String rum = cargaRum();
		definirEstado(partida, List.of(rum), null);

		Partida.ResultadoComando obteve = enviar(partida, J1, obterRumor());

		assertTrue(obteve.aplicado());
		assertTrue(obteve.resultado().getBoolean("escolhaPendente").orElse(false));
		TestePericia original = partida.testesPericia().get(partida.testesPericia().size() - 1);
		assertEquals(Pericia.INFLUENCIA, original.pericia());
		assertFalse(original.sucesso());
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals(List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR,
				AcabarComORum.OPCAO_USAR_MANTER_CARTA), decisao.opcoes());
		assertTrue(decisao.descricao().contains("Influência"), decisao.descricao());
		assertTrue(decisao.descricao().contains("carga de RUM"), decisao.descricao());
		assertTrue(decisao.descricao().contains("manter a carta"), decisao.descricao());

		resolver(partida, AcabarComORum.OPCAO_USAR_MANTER_CARTA);

		assertNull(partida.decisaoPendente());
		assertTrue(cartaNaMao(partida), "descartar RUM mantém a carta na mão");
		assertTrue(partida.carga(J1).isEmpty(), "carga de RUM deve ser descartada");
		assertTrue(partida.testesPericia().get(partida.testesPericia().size() - 1).sucesso());
		assertNotNull(partida.rumorDe(J1), "sucesso no teste obtém o rumor");
		String privada = partida.visaoPrivadaPara(J1).paraJson().toString();
		assertTrue(privada.contains("descartou 1 carga de RUM"), "resolução deve registrar o descarte do RUM");
	}

	@Test
	void falhaEmTesteDeCombateNaoOfereceCarta() {
		AtomicInteger rolagens = new AtomicInteger();
		Dado dado = Dado.comSorteio(() -> rolagens.getAndIncrement() < 6
				? FaceDado.UM
				: FaceDado.SUCESSO_1);
		Partida partida = partidaComCarta(dado);
		partida.rodada();

		partida.iniciarCombateTripulacao(J1, "ADVERSARIO", 1, 0);

		assertNull(partida.decisaoPendente(), "combate não deve oferecer a carta");
		assertTrue(cartaNaMao(partida), "carta permanece após teste de combate");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())),
				"combate não usa a carta");
	}

	@Test
	void testeBemSucedidoNaoOfereceNemConsomeCarta() {
		Partida partida = partidaComCarta(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		posicionarNoPorto(partida, "P01");
		int capacidade = partida.preparacao().navio(J1).tripulacao();
		definirEstado(partida, null, Math.max(0, capacidade - 1));

		Partida.ResultadoComando recrutou = enviar(partida, J1, recrutar());

		assertTrue(recrutou.aplicado());
		assertNull(partida.decisaoPendente(), "sucesso não oferece reação");
		assertTrue(partida.testesPericia().get(0).sucesso());
		assertTrue(cartaNaMao(partida), "carta deve permanecer na mão");
		assertFalse(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())));
	}
}
