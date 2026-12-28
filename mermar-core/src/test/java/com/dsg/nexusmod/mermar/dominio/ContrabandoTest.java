package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoVenda;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Contrabando;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ContrabandoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final String CARTA = "CARTA-GLORIA-04";
	private static final String CAPITAO_INFLUENCIA_2 = "CAP-03";
	private static final String CAPITAO_INFLUENCIA_1 = "CAP-01";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Capitao capitao(String id) {
		return CATALOGO.capitaes().stream()
				.filter(capitao -> capitao.id().equals(id)).findFirst().orElseThrow();
	}

	private static Partida partida(Dado dado) {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		return new Partida("M-CONTRABANDO", List.of(J1, J2), preparacao, dado);
	}

	private static Partida cenario(Dado dado, String capitaoId) {
		Partida partida = partida(dado);
		partida.preparacao().definirCapitao(J1, capitao(capitaoId));
		partida.rodada();
		posicionar(partida, J1, "P01");
		return partida;
	}

	private static void posicionar(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void darCartaAoJogador(Partida partida) {
		partida.preparacao().adicionarCartaGloria(J1, cartaOficial(CARTA));
	}

	private static void definirCargaEOuro(Partida partida, List<String> cargas, int ouro) {
		partida.definirEstadoPrivado(J1, ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(cargas))
				.put("ouro", BigDecimal.valueOf(ouro))
				.build());
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static Partida.ResultadoComando resolver(Partida partida, String opcao) {
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao, "esperava decisão pendente");
		assertEquals(J1, decisao.jogadorId());
		assertTrue(decisao.opcoes().contains(opcao),
				"opção indisponível: " + opcao + " em " + decisao.opcoes());
		return enviar(partida, J1, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisao.id())
				.put("opcao", opcao)
				.build());
	}

	private static boolean cartaNaMao(Partida partida, String jogador) {
		return partida.preparacao().cartasGloria(jogador).stream()
				.anyMatch(carta -> carta.id().equals(CARTA));
	}

	private static List<String> cargasDaMercadoria(String mercadoria, int quantidade) {
		List<String> ids = new ArrayList<>();
		for (Carta carta : CATALOGO.cartas(TipoCarta.CARGA)) {
			if (ids.size() >= quantidade) {
				break;
			}
			if (mercadoria.equalsIgnoreCase(CATALOGO.mercadoriaDaCarta(carta.id()).orElse(""))) {
				ids.add(carta.id());
			}
		}
		assertTrue(ids.size() >= quantidade, "cargas suficientes para " + mercadoria);
		return ids;
	}

	private static String mercadoriaDemanda(Partida partida) {
		return CATALOGO.mercadoriaDaFicha(partida.tabuleiro().demandaDe("P01").id()).orElse("");
	}

	private static String mercadoriaForaDemanda(Partida partida) {
		String demanda = mercadoriaDemanda(partida);
		return CATALOGO.cartas(TipoCarta.CARGA).stream()
				.map(carta -> CATALOGO.mercadoriaDaCarta(carta.id()).orElse(""))
				.filter(mercadoria -> !mercadoria.isBlank() && !mercadoria.equalsIgnoreCase(demanda))
				.findFirst().orElseThrow();
	}

	private static List<ObjetoJson> detalhesVenda(Partida.ResultadoComando venda) {
		List<ObjetoJson> itens = new ArrayList<>();
		for (ValorJson valor : venda.resultado().getArray("cargasVendidas").orElseThrow().values()) {
			if (valor instanceof ObjetoJson objeto) {
				itens.add(objeto);
			}
		}
		return itens;
	}

	private static int numero(ObjetoJson objeto, String chave) {
		return objeto.getNumber(chave).orElse(BigDecimal.ZERO).intValue();
	}

	@Test
	void capacidadeRegistradaNoRegistroDeGloria() {
		EfeitoVenda capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(EfeitoCarta.CONTRABANDO, EfeitoVenda.class).orElseThrow();
		assertTrue(capacidade == Contrabando.INSTANCIA);
	}

	@Test
	void vendaComSucessosSomaDoisOurosPorSucessoPorCargaEDescartaCarta() {
		Partida partida = cenario(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CAPITAO_INFLUENCIA_2);
		darCartaAoJogador(partida);
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 100);

		Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));

		assertTrue(venda.aplicado());
		assertTrue(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		int totalVenda = numero(venda.resultado(), "totalOuros");
		assertEquals(100 + totalVenda, partida.ouro(J1), "a venda em si credita o total normal");
		assertTrue(cartaNaMao(partida, J1), "a carta só é consumida ao confirmar o uso");
		Partida.DecisaoPendente oferta = partida.decisaoPendente();
		assertNotNull(oferta);
		assertTrue(oferta.id().startsWith(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA), oferta.id());
		assertEquals(J1, oferta.jogadorId());
		assertEquals(List.of(EfeitoVenda.OPCAO_NAO_USAR, EfeitoVenda.OPCAO_USAR), oferta.opcoes());
		assertTrue(oferta.descricao().contains("Contrabando"), oferta.descricao());
		assertTrue(oferta.descricao().contains("Influência"), oferta.descricao());
		assertTrue(oferta.descricao().contains("2 ouros por carga"), oferta.descricao());
		assertFalse(oferta.descricao().contains(CARTA), "descrição não mostra código cru da carta");
		assertTrue(partida.testesPericia().isEmpty(), "o teste ocorre só quando o jogador usa a carta");

		Partida.ResultadoComando usou = resolver(partida, EfeitoVenda.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertNull(partida.decisaoPendente());
		assertFalse(cartaNaMao(partida, J1), "usar a carta descarta a carta");
		assertEquals(1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(J1, teste.jogadorId());
		assertEquals(Pericia.INFLUENCIA, teste.pericia());
		assertTrue(teste.sucesso());
		assertEquals(2, teste.sucessos(), "capitão com Influência 2 rola 2 dados de sucesso");
		int bonusEsperado = 2 * teste.sucessos() * 2;
		assertEquals(8, bonusEsperado);
		assertEquals(100 + totalVenda + bonusEsperado, partida.ouro(J1));

		Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
		assertNotNull(resolucao);
		assertTrue(resolucao.detalhe().contains("Contrabando"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("aprovado"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("2 sucesso(s)"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("+8 ouros"), resolucao.detalhe());
		assertEquals(bonusEsperado, numero(resolucao.extra(), "bonusContrabando"));
		assertEquals(0, numero(resolucao.extra(), "ouroPerdido"));
		assertEquals(teste.sucessos(), numero(resolucao.extra(), "sucessos"));
		assertNotNull(resolucao.extra().getObject("teste").orElse(null));
		assertTrue(partida.acessoEfeitos().ultimoUsoGloriaDeOutroJogador(J2).isPresent(),
				"uso da carta é registrado para reações");

		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.ACAO_USAR_CARTA_GLORIA.equals(evento.acao())
						&& evento.detalhePublico().contains("Contrabando")
						&& evento.detalhePublico().contains("+8 ouros")),
				"evento público registra o resultado");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("Contrabando")
						&& mensagem.texto().contains("+8 ouros")),
				"mensagem privada registra o resultado");

		ObjetoJson privado = partida.visaoPrivadaPara(J1).paraJson();
		ObjetoJson resolucaoProjetada = privado.getObject("recursos").orElseThrow()
				.getObject("resolucaoGloria").orElseThrow();
		assertEquals(bonusEsperado, numero(resolucaoProjetada, "bonusContrabando"));
		assertEquals(2, numero(resolucaoProjetada, "sucessos"));
		assertEquals(0, numero(resolucaoProjetada, "ouroPerdido"));
		assertNotNull(resolucaoProjetada.getObject("teste").orElse(null));
		assertEquals(partida.visaoPublicaPara(J1).paraJson(), partida.visaoPublicaPara(J2).paraJson(),
				"visão pública permanece igual entre jogadores");
	}

	@Test
	void falhaNoTesteVendaProssegueEPerderOuroDeUmaCartaVendida() {
		Partida partida = cenario(Dado.comSorteio(() -> FaceDado.UM), CAPITAO_INFLUENCIA_1);
		darCartaAoJogador(partida);
		String demanda = mercadoriaDemanda(partida);
		String foraDemanda = mercadoriaForaDemanda(partida);
		List<String> cargas = new ArrayList<>();
		cargas.addAll(cargasDaMercadoria(foraDemanda, 1));
		cargas.addAll(cargasDaMercadoria(demanda, 1));
		definirCargaEOuro(partida, cargas, 100);

		Partida.ResultadoComando venda = enviar(partida, J1,
				vender(cargas.get(0), cargas.get(1)));

		assertTrue(venda.aplicado());
		List<ObjetoJson> detalhes = detalhesVenda(venda);
		assertEquals(2, detalhes.size());
		int totalVenda = numero(venda.resultado(), "totalOuros");
		int valorPrimeiraCarga = numero(detalhes.get(0), "preco");
		assertEquals(100 + totalVenda, partida.ouro(J1), "a venda prossegue normalmente");
		assertEquals(totalVenda, valorPrimeiraCarga + numero(detalhes.get(1), "preco"));

		Partida.ResultadoComando usou = resolver(partida, EfeitoVenda.OPCAO_USAR);

		assertTrue(usou.aplicado());
		assertNull(partida.decisaoPendente());
		assertFalse(cartaNaMao(partida, J1), "falha também consome a carta ao usar");
		assertEquals(1, partida.testesPericia().size());
		TestePericia teste = partida.testesPericia().get(0);
		assertEquals(Pericia.INFLUENCIA, teste.pericia());
		assertFalse(teste.sucesso());
		assertEquals(0, teste.sucessos());
		assertEquals(100 + totalVenda - valorPrimeiraCarga, partida.ouro(J1),
				"o total recebido é reduzido pelo valor da venda da carga sorteada (índice 0)");
		assertTrue(partida.carga(J1).isEmpty(),
				"cargas vendidas saem do porão; nenhuma carga extra é perdida");

		Partida.ResolucaoGloria resolucao = partida.acessoVisao().resolucaoGloria(J1);
		assertNotNull(resolucao);
		assertTrue(resolucao.detalhe().contains("falhou"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("sem bônus"), resolucao.detalhe());
		assertTrue(resolucao.detalhe().contains("perdeu " + valorPrimeiraCarga + " ouros"),
				resolucao.detalhe());
		assertEquals(0, numero(resolucao.extra(), "bonusContrabando"));
		assertEquals(valorPrimeiraCarga, numero(resolucao.extra(), "ouroPerdido"));
		assertEquals(detalhes.get(0).getString("id").orElse(""),
				resolucao.extra().getString("cargaPerdida").orElse(""));
		assertEquals(100 + totalVenda - valorPrimeiraCarga, partida.ouro(J1));

		ObjetoJson privado = partida.visaoPrivadaPara(J1).paraJson();
		ObjetoJson resolucaoProjetada = privado.getObject("recursos").orElseThrow()
				.getObject("resolucaoGloria").orElseThrow();
		assertEquals(valorPrimeiraCarga, numero(resolucaoProjetada, "ouroPerdido"));
		assertEquals(0, numero(resolucaoProjetada, "bonusContrabando"));
		assertTrue(privado.toString().contains("Contrabando"), privado.toString());
	}

	@Test
	void recusaMantemCartaEVendaSemEfeito() {
		Partida partida = cenario(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CAPITAO_INFLUENCIA_2);
		darCartaAoJogador(partida);
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 100);

		Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));
		int totalVenda = numero(venda.resultado(), "totalOuros");
		assertNotNull(partida.decisaoPendente());

		Partida.ResultadoComando recusou = resolver(partida, EfeitoVenda.OPCAO_NAO_USAR);

		assertTrue(recusou.aplicado());
		assertNull(partida.decisaoPendente());
		assertTrue(cartaNaMao(partida, J1), "recusar mantém a carta na mão");
		assertTrue(partida.testesPericia().isEmpty(), "recusar não executa teste de Influência");
		assertEquals(100 + totalVenda, partida.ouro(J1), "venda e total permanecem inalterados");
		assertTrue(partida.mensagensPrivadas().stream()
				.anyMatch(mensagem -> J1.equals(mensagem.destinatarioId())
						&& mensagem.texto().contains("recusada")),
				"recusa registrada em mensagem privada");
	}

	@Test
	void semCartaNaMaoVendaNormalSemDecisao() {
		Partida partida = cenario(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CAPITAO_INFLUENCIA_2);
		List<String> cargas = cargasDaMercadoria(mercadoriaDemanda(partida), 2);
		definirCargaEOuro(partida, cargas, 100);

		Partida.ResultadoComando venda = enviar(partida, J1, vender(cargas.get(0), cargas.get(1)));

		assertTrue(venda.aplicado());
		assertNull(partida.decisaoPendente(), "sem a carta nada é oferecido");
		assertFalse(venda.resultado().getBoolean("escolhaPendente").orElse(false));
		int totalVenda = numero(venda.resultado(), "totalOuros");
		assertEquals(100 + totalVenda, partida.ouro(J1));
		assertTrue(partida.testesPericia().isEmpty());
	}

	@Test
	void usoDiretoForaDaJanelaRejeitadoComMensagemClaraEMantemCarta() {
		Partida partida = cenario(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CAPITAO_INFLUENCIA_2);
		darCartaAoJogador(partida);

		RegraJogoException erro = assertThrows(RegraJogoException.class,
				() -> enviar(partida, J1, ObjetoJson.builder()
						.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
						.put("carta", CARTA)
						.build()));

		assertEquals(RegraJogoException.JANELA_INVALIDA, erro.codigo());
		assertTrue(erro.getMessage().contains("Contrabando"), erro.getMessage());
		assertTrue(erro.getMessage().contains("vender mercadorias"), erro.getMessage());
		assertFalse(erro.getMessage().contains(CARTA), erro.getMessage());
		assertTrue(cartaNaMao(partida, J1), "uso direto rejeitado mantém a carta");
		assertNull(partida.decisaoPendente());
		assertTrue(partida.testesPericia().isEmpty());
	}

	@Test
	void estrategiaSemCargasNaoQuebraNemPerdeOuro() {
		Partida sucesso = cenario(Dado.comSorteio(() -> FaceDado.SUCESSO_1), CAPITAO_INFLUENCIA_2);
		definirCargaEOuro(sucesso, List.of(), 100);
		Gloria gloria = new Gloria(cartaOficial(CARTA));
		EfeitoVenda.Venda vendaVazia = new EfeitoVenda.Venda("P01", List.of());
		EfeitoVenda.Resultado aprovado = Contrabando.INSTANCIA.aplicar(
				new ContextoEfeitoPartida(sucesso), J1, gloria, vendaVazia);
		assertEquals(0, numero(aprovado.extra(), "bonusContrabando"));
		assertEquals(0, numero(aprovado.extra(), "ouroPerdido"));
		assertEquals(100, sucesso.ouro(J1));

		Partida falha = cenario(Dado.comSorteio(() -> FaceDado.UM), CAPITAO_INFLUENCIA_1);
		definirCargaEOuro(falha, List.of(), 100);
		EfeitoVenda.Resultado rejeitado = Contrabando.INSTANCIA.aplicar(
				new ContextoEfeitoPartida(falha), J1, gloria, vendaVazia);
		assertEquals(0, numero(rejeitado.extra(), "bonusContrabando"));
		assertEquals(0, numero(rejeitado.extra(), "ouroPerdido"));
		assertEquals("", rejeitado.extra().getString("cargaPerdida").orElse(""));
		assertEquals(100, falha.ouro(J1));
	}
}
