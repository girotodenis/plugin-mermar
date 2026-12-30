package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class EstaleiroTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static void definir(Partida partida, String jogador, ObjetoJson estado) {
		partida.definirEstadoPrivado(jogador, estado);
	}

	private static ObjetoJson estaleiro(String servico) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", servico)
				.build();
	}

	private static ObjetoJson comprarNavio(TipoNavio tipo) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name())
				.build();
	}

	private static ObjetoJson reparar(String local, Integer pontos) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local);
		if (pontos != null) {
			builder.put("pontos", BigDecimal.valueOf(pontos));
		}
		return builder.build();
	}

	private static ObjetoJson arma(String operacao, String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
				.put("operacao", operacao)
				.put("arma", id)
				.build();
	}

	private static void passarTurno(Partida partida, String jogador) {
		enviar(partida, jogador, ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build());
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		passarTurno(partida, "J1");
		passarTurno(partida, "J2");
		assertEquals("J1", partida.jogadorAtivo());
	}

	@Test
	void modificacaoSemClassificacaoConfirmadaFicaBloqueadaComoPendente() {
		Partida partida = FixtureFase07.partidaSemClassificacaoModificacao();
		RegraJogoException pendente = recusar(partida, "J1",
				estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertEquals(RegraJogoException.MODIFICACAO_PENDENTE, pendente.codigo());
	}

	@Test
	void manOWarNaoPodeSerComprado() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(100)).build());

		RegraJogoException recusa = recusar(partida, "J1", comprarNavio(TipoNavio.MAN_O_WAR));
		assertEquals(RegraJogoException.NAVIO_NAO_COMPRAVEL, recusa.codigo());
		assertEquals(TipoNavio.ESCUNA, partida.preparacao().navio("J1").tipo());
		assertEquals(100, partida.ouro("J1"));
	}

	@Test
	void comprarFragataVendeAEscunaNaMesmaOperacaoETransfereTripulacao() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(50)).build());
		int cartasGloriaAntes = partida.preparacao().cartasGloria("J1").size();

		Partida.ResultadoComando compra = enviar(partida, "J1", comprarNavio(TipoNavio.FRAGATA));
		assertTrue(compra.aplicado());
		assertEquals(TipoNavio.FRAGATA, partida.preparacao().navio("J1").tipo());
		assertEquals(3, partida.preparacao().navio("J1").tripulacao());
		assertFalse(partida.preparacao().navio("J1").placeholder(),
				"embarcação comprada usa o catálogo consolidado");
		assertNull(partida.preparacao().navio("J1").miniaturas());
		assertEquals(2, partida.tripulacaoAtual("J1"), "tripulação transferida respeitando a capacidade");
		assertEquals(20, partida.ouro("J1"), "35 de compra − 5 de venda da escuna = 30 líquidos");
		assertEquals(35, compra.resultado().getNumber("valorCompra").orElseThrow().intValue());
		assertEquals(5, compra.resultado().getNumber("valorVenda").orElseThrow().intValue());
		assertEquals(30, compra.resultado().getNumber("custoLiquido").orElseThrow().intValue());
		assertTrue(compra.resultado().getBoolean("gloriaGanha").orElse(false));
		assertEquals(1, partida.gloriaPublica("J1"));
		assertEquals(cartasGloriaAntes + 1, partida.preparacao().cartasGloria("J1").size());
		String eventos = partida.visaoPublicaPara("J1").paraJson().getArray("eventos").orElseThrow().toString();
		assertTrue(eventos.contains("Comprou Fragata"));
	}

	@Test
	void gloriaDaPrimeiraFragataOuGaleaoEConcedidaUmaVezPorCapitao() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(300)).build());

		assertTrue(enviar(partida, "J1", comprarNavio(TipoNavio.FRAGATA)).aplicado());
		assertEquals(1, partida.gloriaPublica("J1"));
		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(enviar(partida, "J1", comprarNavio(TipoNavio.GALEAO)).aplicado());
		assertEquals(1, partida.gloriaPublica("J1"),
				"galeão após fragata não concede nova glória: a regra é uma vez por capitão");
		avancarParaProximoTurnoDeJ1(partida);

		assertTrue(enviar(partida, "J1", comprarNavio(TipoNavio.FRAGATA)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", comprarNavio(TipoNavio.FRAGATA)).aplicado());
		assertEquals(1, partida.gloriaPublica("J1"), "compras repetidas não concedem nova glória");
	}

	@Test
	void valorDeVendaAjustaPorModificacaoEDanoSemContarTripulacao() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(50))
				.put("modificacoes", ListaJson.ofStrings(List.of("VELAS_E_AMARRACOES_AVANCADAS",
						"PORAO_ESTENDIDO")))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(1))
						.put("tripulacao", BigDecimal.valueOf(2))
						.build())
				.build());

		Partida.ResultadoComando compra = enviar(partida, "J1", comprarNavio(TipoNavio.CARAVELA));
		assertTrue(compra.aplicado());
		assertEquals(6, compra.resultado().getNumber("valorVenda").orElseThrow().intValue(),
				"5 base + 2 modificações − 1 dano (tripulação não conta)");
		assertEquals(4, compra.resultado().getNumber("custoLiquido").orElseThrow().intValue());
		assertEquals(46, partida.ouro("J1"));
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo());
		assertTrue(partida.modificacoes("J1").isEmpty(), "modificações não são transferidas");
	}

	@Test
	void naoVendeNavioSeNaoForPossivelConcluirACompra() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.ZERO).build());

		RegraJogoException semOuro = recusar(partida, "J1", comprarNavio(TipoNavio.FRAGATA));
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, semOuro.codigo());
		assertEquals(TipoNavio.ESCUNA, partida.preparacao().navio("J1").tipo());
		assertEquals(0, partida.ouro("J1"));
		assertEquals(2, partida.preparacao().navio("J1").tripulacao());

		RegraJogoException avulsa = recusar(partida, "J1", estaleiro("VENDER_NAVIO"));
		assertEquals(RegraJogoException.VENDA_AVULSA_PROIBIDA, avulsa.codigo());
		assertEquals(TipoNavio.ESCUNA, partida.preparacao().navio("J1").tipo());
	}

	@Test
	void comprarNavioComTripulacaoMaiorQueCapacidadeLimitaATripulacaoTransferida() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(100))
				.put("tripulacaoAtual", BigDecimal.valueOf(4))
				.build());

		Partida.ResultadoComando compra = enviar(partida, "J1", comprarNavio(TipoNavio.CARAVELA));
		assertTrue(compra.aplicado());
		assertEquals(1, partida.tripulacaoAtual("J1"),
				"caravela comporta 1 tripulante; transferência não pode exceder a capacidade");
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo());
	}

	@Test
	void reparosCustamDoisPorPontoECobremSomenteLocaisNaoTripulacao() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(2))
						.put("tripulacao", BigDecimal.valueOf(1))
						.build())
				.build());

		Partida.ResultadoComando reparo = enviar(partida, "J1", reparar("CASCO", 1));
		assertTrue(reparo.aplicado());
		assertEquals(8, partida.ouro("J1"));
		assertEquals(1, partida.dano("J1", LocalImpacto.CASCO));
		assertEquals(2, reparo.resultado().getNumber("custo").orElseThrow().intValue());
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO), "tripulação não é reparada");

		Partida tripulacao = FixtureFase07.partida();
		definir(tripulacao, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("tripulacao", BigDecimal.valueOf(1)).build())
				.build());
		RegraJogoException recusaTripulacao = recusar(tripulacao, "J1", reparar("TRIPULACAO", 1));
		assertEquals(RegraJogoException.REPARO_INVALIDO, recusaTripulacao.codigo());
		assertEquals(1, tripulacao.dano("J1", LocalImpacto.TRIPULACAO));

		Partida tudo = FixtureFase07.partida();
		definir(tudo, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(2)).build())
				.build());
		Partida.ResultadoComando reparoTudo = enviar(tudo, "J1", reparar("CASCO", null));
		assertTrue(reparoTudo.aplicado());
		assertEquals(0, tudo.dano("J1", LocalImpacto.CASCO));
		assertEquals(6, tudo.ouro("J1"));

		Partida semOuro = FixtureFase07.partida();
		definir(semOuro, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(1))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(1)).build())
				.build());
		RegraJogoException ouro = recusar(semOuro, "J1", reparar("CASCO", 1));
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, ouro.codigo());

		Partida excesso = FixtureFase07.partida();
		definir(excesso, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("danos", ObjetoJson.builder().put("casco", BigDecimal.valueOf(1)).build())
				.build());
		RegraJogoException pontos = recusar(excesso, "J1", reparar("CASCO", 2));
		assertEquals(RegraJogoException.REPARO_INVALIDO, pontos.codigo());
	}

	@Test
	void permiteRepararVariosLocaisEPontosNaMesmaAcaoDePorto() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("danos", ObjetoJson.builder()
						.put("casco", BigDecimal.valueOf(2))
						.put("mastros", BigDecimal.valueOf(1))
						.put("carga", BigDecimal.valueOf(1))
						.put("tripulacao", BigDecimal.valueOf(1))
						.build())
				.build());

		assertTrue(enviar(partida, "J1", reparar("CASCO", 1)).aplicado());
		assertTrue(enviar(partida, "J1", reparar("CASCO", 1)).aplicado());
		assertTrue(enviar(partida, "J1", reparar("MASTROS", null)).aplicado());
		assertTrue(enviar(partida, "J1", reparar("CARGA", 1)).aplicado());

		assertEquals(0, partida.dano("J1", LocalImpacto.CASCO));
		assertEquals(0, partida.dano("J1", LocalImpacto.MASTROS));
		assertEquals(0, partida.dano("J1", LocalImpacto.CARGA));
		assertEquals(1, partida.dano("J1", LocalImpacto.TRIPULACAO), "tripulação não é reparada");
		assertEquals(12, partida.ouro("J1"), "quatro pontos reparados custam 8 ouros");
		assertEquals(2, partida.acoesRestantes(), "reparos são gratuitos em ação extra");
		assertTrue(partida.acaoPortoAtual().utilizada(
				AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REPARAR)));

		RegraJogoException semDano = recusar(partida, "J1", reparar("CASCO", 1));
		assertEquals(RegraJogoException.REPARO_INVALIDO, semDano.codigo());
	}

	@Test
	void modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		assertEquals(TipoModificacao.PORAO_ESTENDIDO,
				partida.tabuleiro().tipoModificacaoDisponivel("P01"));
		assertEquals(2, partida.preparacao().navio("J1").carga());

		Partida.ResultadoComando compra = enviar(partida, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertTrue(compra.aplicado());
		assertEquals("PORAO_ESTENDIDO", compra.resultado().getString("modificacao").orElse(""));
		assertEquals(17, partida.ouro("J1"));
		assertFalse(partida.preparacao().navio("J1").placeholder(),
				"compra usa o catálogo consolidado");
		assertEquals(3, partida.preparacao().navio("J1").carga(), "porão estendido aumenta a carga");
		assertEquals(3, partida.preparacao().navio("J1").valorInicial(LocalImpacto.CARGA));
		assertEquals(List.of(TipoModificacao.PORAO_ESTENDIDO), partida.modificacoes("J1"));
		assertNull(partida.tabuleiro().tipoModificacaoDisponivel("P01"),
				"após a compra o porto fica sem a modificação");

		RegraJogoException repetida = recusar(partida, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertEquals(RegraJogoException.ATIVIDADE_REPETIDA, repetida.codigo());

		Partida duplicada = FixtureFase07.partida();
		definir(duplicada, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("modificacoes", ListaJson.ofStrings(List.of("PORAO_ESTENDIDO")))
				.build());
		RegraJogoException repetidaTipo = recusar(duplicada, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertEquals(RegraJogoException.MODIFICACAO_DUPLICADA, repetidaTipo.codigo());

		Partida limite = FixtureFase07.partida();
		definir(limite, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("modificacoes", ListaJson.ofStrings(List.of("DORMITORIOS_EXTRAS",
						"VELAS_E_AMARRACOES_AVANCADAS", "CASCO_REFORCADO", "PUAS",
						"ABERTURA_PARA_CANHAO_EXTRA")))
				.build());
		RegraJogoException maximo = recusar(limite, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertEquals(RegraJogoException.LIMITE_MODIFICACOES, maximo.codigo());
		assertEquals(5, limite.modificacoes("J1").size());

		Partida semModificacao = FixtureFase07.partida();
		definir(semModificacao, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		assertTrue(enviar(semModificacao, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO)).aplicado());
		avancarParaProximoTurnoDeJ1(semModificacao);
		RegraJogoException indisponivel = recusar(semModificacao, "J1",
				estaleiro(AcaoPorto.SERVICO_MODIFICACAO));
		assertEquals(RegraJogoException.MODIFICACAO_INDISPONIVEL, indisponivel.codigo());
	}

	@Test
	void cascoReforcadoReativaNoPortoPorTresOuros() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("modificacoes", ListaJson.ofStrings(List.of("CASCO_REFORCADO")))
				.put("cascoReforcadoUsado", true)
				.build());

		Partida.ResultadoComando reativacao = enviar(partida, "J1",
				estaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO));
		assertTrue(reativacao.aplicado());
		assertEquals(7, partida.ouro("J1"));
		assertEquals(3, reativacao.resultado().getNumber("custo").orElseThrow().intValue());
		assertFalse(partida.estadoPrivado("J1").getBoolean("cascoReforcadoUsado").orElse(false),
				"reativação restaura o casco para o próximo combate");

		Partida ativa = FixtureFase07.partida();
		definir(ativa, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("modificacoes", ListaJson.ofStrings(List.of("CASCO_REFORCADO")))
				.build());
		RegraJogoException jaAtivo = recusar(ativa, "J1", estaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO));
		assertEquals(RegraJogoException.MODIFICACAO_INDISPONIVEL, jaAtivo.codigo());

		Partida semCasco = FixtureFase07.partida();
		definir(semCasco, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build());
		RegraJogoException semModificacao = recusar(semCasco, "J1",
				estaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO));
		assertEquals(RegraJogoException.MODIFICACAO_INDISPONIVEL, semModificacao.codigo());

		Partida semRegra = FixtureFase07.partidaSemClassificacaoModificacao();
		definir(semRegra, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(10))
				.put("modificacoes", ListaJson.ofStrings(List.of("CASCO_REFORCADO")))
				.put("cascoReforcadoUsado", true)
				.build());
		RegraJogoException pendente = recusar(semRegra, "J1", estaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO));
		assertEquals(RegraJogoException.MODIFICACAO_PENDENTE, pendente.codigo(),
				"sem metadado de regra, o efeito condicional permanece bloqueado");
	}

	@Test
	void dormitoriosExtrasAumentaCapacidadeSemCompletarTripulacao() {
		Partida partida = FixtureFase07.partida();
		partida.registrarMovimento("J1", "Z02", "P02");
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		assertEquals(TipoModificacao.DORMITORIOS_EXTRAS,
				partida.tabuleiro().tipoModificacaoDisponivel("P02"));

		assertTrue(enviar(partida, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO)).aplicado());
		assertEquals(3, partida.preparacao().navio("J1").tripulacao(), "capacidade aumentou em 1");
		assertEquals(2, partida.tripulacaoAtual("J1"),
				"a tripulação extra precisa ser recrutada");
	}

	@Test
	void efeitosDaTabela84RespeitamLimiteCinco() {
		Navio base = new Navio("N1", TipoNavio.ESCUNA, 2, 2, 2, 1, 4, true);
		Navio dormitorios = TipoModificacao.DORMITORIOS_EXTRAS.aplicar(base);
		assertEquals(3, dormitorios.tripulacao());
		assertEquals(3, dormitorios.valorInicial(LocalImpacto.TRIPULACAO));
		assertEquals(5, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS.aplicar(base).manobrabilidade());
		assertEquals(3, TipoModificacao.PORAO_ESTENDIDO.aplicar(base).carga());
		assertEquals(3, TipoModificacao.PORAO_ESTENDIDO.aplicar(base).valorInicial(LocalImpacto.CARGA));
		assertEquals(2, TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA.aplicar(base).canhoes());
		assertEquals(base, TipoModificacao.CASCO_REFORCADO.aplicar(base));
		assertEquals(base, TipoModificacao.PUAS.aplicar(base));

		Navio noLimite = new Navio("N2", TipoNavio.GALEAO, 4, 5, 5, 5, 5, true);
		assertEquals(5, TipoModificacao.DORMITORIOS_EXTRAS.aplicar(noLimite).tripulacao());
		assertEquals(5, TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS.aplicar(noLimite).manobrabilidade());
		assertEquals(5, TipoModificacao.PORAO_ESTENDIDO.aplicar(noLimite).carga());
		assertEquals(5, TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA.aplicar(noLimite).canhoes());
		for (TipoModificacao tipo : TipoModificacao.values()) {
			assertFalse(tipo.rotulo().isBlank());
			assertFalse(tipo.efeito().isBlank());
		}
	}

	@Test
	void modificacoesPreservamPlaceholderEMiniaturasComSaturacaoNoMaximo() {
		Navio base = new Navio("N-MOD", TipoNavio.FRAGATA, 4, 4, 4, 4, 4, true, 2);
		Map<TipoModificacao, int[]> esperados = Map.of(
				TipoModificacao.DORMITORIOS_EXTRAS, new int[] { 4, 4, 5, 4, 4 },
				TipoModificacao.VELAS_E_AMARRACOES_AVANCADAS, new int[] { 4, 4, 4, 4, 5 },
				TipoModificacao.PORAO_ESTENDIDO, new int[] { 4, 5, 4, 4, 4 },
				TipoModificacao.ABERTURA_PARA_CANHAO_EXTRA, new int[] { 4, 4, 4, 5, 4 });
		for (Map.Entry<TipoModificacao, int[]> entrada : esperados.entrySet()) {
			Navio aplicado = entrada.getKey().aplicar(base);
			assertEquals("N-MOD", aplicado.id());
			assertEquals(TipoNavio.FRAGATA, aplicado.tipo());
			assertTrue(aplicado.placeholder(), "placeholder preservado: " + entrada.getKey());
			assertEquals(Integer.valueOf(2), aplicado.miniaturas(), "miniaturas preservadas");
			int[] valores = entrada.getValue();
			assertEquals(valores[0], aplicado.rigidez());
			assertEquals(valores[1], aplicado.carga());
			assertEquals(valores[2], aplicado.tripulacao());
			assertEquals(valores[3], aplicado.canhoes());
			assertEquals(valores[4], aplicado.manobrabilidade());
		}

		Navio noMaximo = new Navio("N-MAX", TipoNavio.GALEAO, 5, 5, 5, 5, 5, true, 1);
		for (TipoModificacao tipo : esperados.keySet()) {
			Navio aplicado = tipo.aplicar(noMaximo);
			assertEquals(noMaximo, aplicado, "saturação em VALOR_MAXIMO preserva o navio: " + tipo);
		}
	}

	@Test
	void modificacoesSaoRedistribuidasAoVenderNavio() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(100)).build());
		assertTrue(enviar(partida, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO)).aplicado());
		assertEquals(List.of(TipoModificacao.PORAO_ESTENDIDO), partida.modificacoes("J1"));
		assertNull(partida.tabuleiro().tipoModificacaoDisponivel("P01"));

		assertTrue(enviar(partida, "J1", comprarNavio(TipoNavio.CARAVELA)).aplicado());
		assertTrue(partida.modificacoes("J1").isEmpty());
		assertEquals(TipoModificacao.PORAO_ESTENDIDO,
				partida.tabuleiro().tipoModificacaoDisponivel("P01"),
				"modificação da embarcação vendida volta a portos elegíveis");
		assertEquals(TipoNavio.CARAVELA, partida.preparacao().navio("J1").tipo());
		assertEquals(4, partida.preparacao().navio("J1").carga(),
				"a modificação não é transferida para a nova embarcação");
	}

	@Test
	void modificacoesSaoRedistribuidasEmAfundamentoOuAbandono() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		assertTrue(enviar(partida, "J1", estaleiro(AcaoPorto.SERVICO_MODIFICACAO)).aplicado());
		assertNull(partida.tabuleiro().tipoModificacaoDisponivel("P01"));

		partida.redistribuirModificacoesDoNavio("J1");
		assertTrue(partida.modificacoes("J1").isEmpty());
		assertEquals(TipoModificacao.PORAO_ESTENDIDO,
				partida.tabuleiro().tipoModificacaoDisponivel("P01"));
	}

	@Test
	void redistribuicaoEscolheOPrimeiroPortoElegivelEntreVariosPortos() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("modificacoes", ListaJson.ofStrings(List.of("PORAO_ESTENDIDO")))
				.build());
		partida.tabuleiro().removerModificacao("P02");
		partida.tabuleiro().removerModificacao("P03");
		partida.tabuleiro().definirModificacao("P01", TipoModificacao.PUAS);

		partida.redistribuirModificacoesDoNavio("J1");

		assertTrue(partida.modificacoes("J1").isEmpty());
		assertEquals(TipoModificacao.PUAS, partida.tabuleiro().tipoModificacaoDisponivel("P01"));
		assertEquals(TipoModificacao.PORAO_ESTENDIDO,
				partida.tabuleiro().tipoModificacaoDisponivel("P02"),
				"primeiro porto sem ficha recebe a modificação redistribuída");
		assertNull(partida.tabuleiro().tipoModificacaoDisponivel("P03"));
	}

	@Test
	void armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		int armasBaralhoAntes = partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL);

		Partida.ResultadoComando compra = enviar(partida, "J1", arma("COMPRAR", "ARMA-01"));
		assertTrue(compra.aplicado());
		assertEquals(17, partida.ouro("J1"));
		assertEquals(List.of("ARMA-01"), partida.armasEspeciais("J1"));
		assertEquals(armasBaralhoAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL));

		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando venda = enviar(partida, "J1", arma("VENDER", "ARMA-01"));
		assertTrue(venda.aplicado());
		assertEquals(18, partida.ouro("J1"));
		assertTrue(partida.armasEspeciais("J1").isEmpty());
		assertEquals(armasBaralhoAntes, partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL));

		Partida duplicada = FixtureFase07.partida();
		definir(duplicada, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("armasEspeciais", ListaJson.ofStrings(List.of("ARMA-01")))
				.build());
		RegraJogoException repetida = recusar(duplicada, "J1", arma("COMPRAR", "ARMA-01"));
		assertEquals(RegraJogoException.ARMA_DUPLICADA, repetida.codigo());

		Partida semArma = FixtureFase07.partida();
		definir(semArma, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		RegraJogoException naoPossui = recusar(semArma, "J1", arma("VENDER", "ARMA-01"));
		assertEquals(RegraJogoException.ARMA_NAO_POSSIDA, naoPossui.codigo());

		Partida semOuro = FixtureFase07.partida();
		definir(semOuro, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(2)).build());
		RegraJogoException ouro = recusar(semOuro, "J1", arma("COMPRAR", "ARMA-01"));
		assertEquals(RegraJogoException.OURO_INSUFICIENTE, ouro.codigo());
		assertNotNull(semOuro.acaoPortoAtual());
	}

	@Test
	void armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("armasEspeciais", ListaJson.ofStrings(List.of("ARMA-04")))
				.build());
		RegraJogoException mesmoTipo = recusar(partida, "J1", arma("COMPRAR", "ARMA-01"));
		assertEquals(RegraJogoException.ARMA_DUPLICADA, mesmoTipo.codigo(),
				"ARMA-01 e ARMA-04 são ambas GANCHOS no catálogo");

		Partida outroTipo = FixtureFase07.partida();
		definir(outroTipo, "J1", ObjetoJson.builder()
				.put("ouro", BigDecimal.valueOf(20))
				.put("armasEspeciais", ListaJson.ofStrings(List.of("ARMA-04")))
				.build());
		assertTrue(enviar(outroTipo, "J1", arma("COMPRAR", "ARMA-02")).aplicado(),
				"tipo diferente é permitido: ARMA-02 é TIROS_DE_CORRENTE");
		assertEquals(List.of("ARMA-04", "ARMA-02"), outroTipo.armasEspeciais("J1"));
	}

	@Test
	void jogadorPodeTerTresArmasEspeciaisDeTiposDiferentes() {
		Partida partida = FixtureFase07.partida();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());

		assertTrue(enviar(partida, "J1", arma("COMPRAR", "ARMA-01")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", arma("COMPRAR", "ARMA-02")).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		assertTrue(enviar(partida, "J1", arma("COMPRAR", "ARMA-03")).aplicado());

		assertEquals(List.of("ARMA-01", "ARMA-02", "ARMA-03"),
				partida.armasEspeciais("J1"));
		assertEquals(11, partida.ouro("J1"));
	}

	@Test
	void armaSemClassificacaoDeTipoFicaBloqueadaComoInvalida() {
		Partida partida = FixtureFase07.partidaSemClassificacaoArma();
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());

		RegraJogoException recusa = recusar(partida, "J1", arma("COMPRAR", "ARMA-02"));
		assertEquals(RegraJogoException.ARMA_INVALIDA, recusa.codigo());
		assertEquals(20, partida.ouro("J1"));
		assertTrue(partida.armasEspeciais("J1").isEmpty());
		assertEquals(12, partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL));
	}

	@Test
	void armaOficialProvisoriaClassificadaPodeSerCompradaEVendida() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new FixtureFase07.AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-ARMA", List.of("J1", "J2"), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		definir(partida, "J1", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(20)).build());
		int armasBaralhoAntes = partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL);

		Partida.ResultadoComando compra = enviar(partida, "J1", arma("COMPRAR", "CARTA-ARMA_ESPECIAL-01"));
		assertTrue(compra.aplicado());
		assertEquals(17, partida.ouro("J1"));
		assertEquals(List.of("CARTA-ARMA_ESPECIAL-01"), partida.armasEspeciais("J1"));
		assertEquals(armasBaralhoAntes - 1, partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL));

		avancarParaProximoTurnoDeJ1(partida);
		RegraJogoException mesma = recusar(partida, "J1", arma("COMPRAR", "CARTA-ARMA_ESPECIAL-02"));
		assertEquals(RegraJogoException.ARMA_DUPLICADA, mesma.codigo(),
				"as quatro cópias são GANCHOS no catálogo provisório");

		avancarParaProximoTurnoDeJ1(partida);
		Partida.ResultadoComando venda = enviar(partida, "J1", arma("VENDER", "CARTA-ARMA_ESPECIAL-01"));
		assertTrue(venda.aplicado());
		assertEquals(18, partida.ouro("J1"));
		assertTrue(partida.armasEspeciais("J1").isEmpty());
		assertEquals(armasBaralhoAntes, partida.preparacao().cartasRestantes(TipoCarta.ARMA_ESPECIAL));
	}
}
