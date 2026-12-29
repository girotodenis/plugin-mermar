package com.dsg.nexusmod.mermar.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.valor.CapitaoId;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

class CodecComandoJogoTest {

	@Test
	void codificaDeVoltaOsDocumentosProduzidosPelasFabricasLegadas() {
		List<IntencaoJogo> intencoes = List.of(
				IntencaoJogo.escolherNavio(" CAP-01 ", TipoNavio.ESCUNA),
				IntencaoJogo.escolherCapitaoDraft("CAP-02"),
				IntencaoJogo.escolherSucessor("CAP-03", TipoNavio.CARAVELA),
				IntencaoJogo.escolherEvento("EV-01"),
				IntencaoJogo.adicionarCartaTeste(TipoCarta.MISSAO, "CARTA-01"),
				IntencaoJogo.adicionarRecursoTeste("OURO", "J1", 15),
				IntencaoJogo.confirmarResumo("RESUMO-01"),
				IntencaoJogo.resolverDecisao("DEC-01", "A", List.of(1, 4)),
				IntencaoJogo.mover("Z01", "P01"),
				IntencaoJogo.rastrear("J2"),
				IntencaoJogo.investigarRumor("RUMOR-01"),
				IntencaoJogo.passar(),
				IntencaoJogo.usarCartaGloria("CARTA-GLORIA-01"),
				IntencaoJogo.aposentar(),
				IntencaoJogo.declararVitoria(),
				IntencaoJogo.aplicarSaque("tudo"),
				IntencaoJogo.aplicarSaque("selecao", 3, List.of("CARGA-01"), List.of("CARTA-01"),
						true, List.of("ARMA-01"), List.of("ESP-01"), true),
				IntencaoJogo.pagarPerdao("EV-02", Nacao.INGLATERRA),
				IntencaoJogo.abrirAcaoPorto(),
				IntencaoJogo.vender(List.of("CARGA-01")),
				IntencaoJogo.consultarOfertaCompra(),
				IntencaoJogo.comprar(List.of("CARGA-02")),
				IntencaoJogo.comprarNavio(TipoNavio.ESCUNA),
				IntencaoJogo.reparar(LocalImpacto.CASCO, 2),
				IntencaoJogo.reparoCompleto(),
				IntencaoJogo.comprarModificacao(),
				IntencaoJogo.reativarCasco(),
				IntencaoJogo.armaEspecial("equipar", "ARMA-01"),
				IntencaoJogo.recrutarTestar(),
				IntencaoJogo.recrutarConfirmar(2),
				IntencaoJogo.recrutarCancelar(),
				IntencaoJogo.obterRumor(),
				IntencaoJogo.investigarRumorNoPorto(),
				IntencaoJogo.investigarRumorDireto(),
				IntencaoJogo.reivindicarMissao("MISSAO-01"),
				IntencaoJogo.progressoMissao("MISSAO-01"),
				IntencaoJogo.concluirMissao("MISSAO-01"),
				IntencaoJogo.contratarEspecialista("ESP-01"),
				IntencaoJogo.enterrarOuro(10));

		for (IntencaoJogo intencao : intencoes) {
			ObjetoJson documento = intencao.documento();
			assertEquals(documento, CodecComandoJogo.codificar(intencao.tipada()));
			assertEquals(documento, intencao.comando().documento());
		}
		assertInstanceOf(ComandoJogo.EscolherNavio.class, intencoes.get(0).tipada());
		ComandoJogo.EscolherNavio navio = (ComandoJogo.EscolherNavio) intencoes.get(0).tipada();
		assertEquals("ESCUNA", navio.navio().orElseThrow());
		assertEquals(CapitaoId.de("CAP-01"), navio.capitao().orElseThrow());
		assertEquals("CAP-01", navio.capitaoTexto().orElseThrow());
		assertInstanceOf(ComandoJogo.ResolverDecisao.class, intencoes.get(7).tipada());
		ComandoJogo.ResolverDecisao decisao = (ComandoJogo.ResolverDecisao) intencoes.get(7).tipada();
		assertEquals(DecisaoId.de("DEC-01"), decisao.decisaoId().orElseThrow());
		assertEquals("DEC-01", decisao.decisaoIdTexto().orElseThrow());
		assertEquals("A", decisao.opcao().orElseThrow());
		assertEquals(2, decisao.dados().orElseThrow().size());
		ComandoJogo.AplicarSaque saque = (ComandoJogo.AplicarSaque) intencoes.get(16).tipada();
		assertEquals("SELECAO", saque.modo().orElseThrow());
		assertEquals(Ouro.de(3), saque.ouro().orElseThrow());
		assertEquals(BigDecimal.valueOf(3), saque.ouroNumero().orElseThrow());
		assertEquals(true, saque.rumor().orElseThrow());
		assertInstanceOf(ComandoJogo.AplicarSaque.class, intencoes.get(15).tipada());
		assertInstanceOf(ComandoJogo.PagarPerdao.class, intencoes.get(17).tipada());
		assertInstanceOf(ComandoJogo.AbrirAcaoPorto.class, intencoes.get(18).tipada());
		assertInstanceOf(ComandoJogo.Vender.class, intencoes.get(19).tipada());
		assertInstanceOf(ComandoJogo.ConsultarOfertaCompra.class, intencoes.get(20).tipada());
		assertInstanceOf(ComandoJogo.Comprar.class, intencoes.get(21).tipada());
		assertInstanceOf(ComandoJogo.ComprarNavio.class, intencoes.get(22).tipada());
		assertInstanceOf(ComandoJogo.Reparar.class, intencoes.get(23).tipada());
		assertInstanceOf(ComandoJogo.ReparoCompleto.class, intencoes.get(24).tipada());
		assertInstanceOf(ComandoJogo.ComprarModificacao.class, intencoes.get(25).tipada());
		assertInstanceOf(ComandoJogo.ReativarCasco.class, intencoes.get(26).tipada());
		assertInstanceOf(ComandoJogo.ArmaEspecial.class, intencoes.get(27).tipada());
		assertInstanceOf(ComandoJogo.RecrutarTestar.class, intencoes.get(28).tipada());
		assertInstanceOf(ComandoJogo.RecrutarConfirmar.class, intencoes.get(29).tipada());
		assertInstanceOf(ComandoJogo.RecrutarCancelar.class, intencoes.get(30).tipada());
		assertInstanceOf(ComandoJogo.ObterRumor.class, intencoes.get(31).tipada());
		assertInstanceOf(ComandoJogo.InvestigarRumorNoPorto.class, intencoes.get(32).tipada());
		assertInstanceOf(ComandoJogo.InvestigarRumorDireto.class, intencoes.get(33).tipada());
		assertInstanceOf(ComandoJogo.ReivindicarMissao.class, intencoes.get(34).tipada());
		assertInstanceOf(ComandoJogo.ProgressoMissao.class, intencoes.get(35).tipada());
		assertInstanceOf(ComandoJogo.ConcluirMissao.class, intencoes.get(36).tipada());
		assertInstanceOf(ComandoJogo.ContratarEspecialista.class, intencoes.get(37).tipada());
		assertInstanceOf(ComandoJogo.EnterrarOuro.class, intencoes.get(38).tipada());
	}

	@Test
	void mantemAliasesERepresentacoesVariaveisSemNormalizarDocumento() {
		ObjetoJson decisao = ObjetoJson.builder()
				.put("acao", " declarar_meta ")
				.put("extensao", ObjetoJson.builder()
						.put("lista", ListaJson.of(new TextoJson("x"), new NumeroJson(BigDecimal.TEN)))
						.build())
				.build();
		ObjetoJson enterrar = ObjetoJson.builder()
				.put("acao", "ENTERRAR")
				.put("quantidade", BigDecimal.valueOf(7))
				.build();
		ObjetoJson acaoPorto = ObjetoJson.builder()
				.put("acao", "acao_porto")
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("cargas", ListaJson.empty())
				.put("payloadOpcional", new TextoJson("preservado"))
				.build();

		assertCodecRoundTrip(decisao, ComandoJogo.DeclararVitoria.class);
		assertCodecRoundTrip(enterrar, ComandoJogo.EnterrarOuroDireto.class);
		assertCodecRoundTrip(ObjetoJson.builder().put("acao", "ENTERRAR_OURO").build(),
				ComandoJogo.EnterrarOuroDireto.class);
		assertCodecRoundTrip(acaoPorto, ComandoJogo.Comprar.class);
		assertCodecRoundTrip(ObjetoJson.builder().put("acao", "DECLARAR").build(),
				ComandoJogo.DeclararVitoria.class);
		assertCodecRoundTrip(ObjetoJson.builder().put("acao", "DECLARAR_META").build(),
				ComandoJogo.DeclararVitoria.class);
	}

	@Test
	void preservaAcaoPortoGenericaEAcoesDesconhecidas() {
		ObjetoJson portoGenerico = ObjetoJson.builder()
				.put("acao", "ACAO_PORTO")
				.put("atividade", "EXTENSAO_FUTURA")
				.put("qualquerPayload", true)
				.build();
		ObjetoJson acaoDesconhecida = ObjetoJson.builder()
				.put("acao", "ACAO_FUTURA")
				.put("campo", "valor")
				.build();
		ObjetoJson semAcao = ObjetoJson.builder().put("campo", "valor").build();

		assertCodecRoundTrip(portoGenerico, ComandoJogo.AcaoPortoDesconhecida.class);
		assertCodecRoundTrip(acaoDesconhecida, ComandoJogo.Desconhecida.class);
		assertCodecRoundTrip(semAcao, ComandoJogo.Desconhecida.class);
	}

	@Test
	void acessoresTipadosConvertemCamposValidosEMantemInvalidosComoVazios() {
		ObjetoJson moverDoc = ObjetoJson.builder()
				.put("acao", "MOVER")
				.put("zona", " Z01 ")
				.put("porto", "P01")
				.put("extra", "preservado")
				.build();
		ComandoJogo.Mover mover = (ComandoJogo.Mover) CodecComandoJogo.decodificar(moverDoc);
		assertEquals(ZonaId.de(" Z01 "), mover.zona().orElseThrow());
		assertEquals(" Z01 ", mover.zonaTexto().orElseThrow());
		assertEquals(PortoId.de("P01"), mover.porto().orElseThrow());
		assertEquals(moverDoc, CodecComandoJogo.codificar(mover));

		ObjetoJson moverSemPortoDoc = ObjetoJson.builder()
				.put("acao", "MOVER")
				.put("zona", "Z01")
				.put("porto", "")
				.build();
		ComandoJogo.Mover semPorto = (ComandoJogo.Mover) CodecComandoJogo.decodificar(moverSemPortoDoc);
		assertEquals(ZonaId.de("Z01"), semPorto.zona().orElseThrow());
		assertTrue(semPorto.porto().isEmpty());
		assertEquals("", semPorto.portoTexto().orElseThrow());
		assertEquals(moverSemPortoDoc, CodecComandoJogo.codificar(semPorto));

		ObjetoJson decisaoVazia = ObjetoJson.builder()
				.put("acao", "RESOLVER_DECISAO")
				.put("decisaoId", "   ")
				.build();
		ComandoJogo.ResolverDecisao decisao = (ComandoJogo.ResolverDecisao) CodecComandoJogo
				.decodificar(decisaoVazia);
		assertTrue(decisao.decisaoId().isEmpty());
		assertEquals("   ", decisao.decisaoIdTexto().orElseThrow());
		assertEquals(decisaoVazia, CodecComandoJogo.codificar(decisao));

		ComandoJogo.AplicarSaque saqueNegativo = (ComandoJogo.AplicarSaque) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "APLICAR_SAQUE")
						.put("ouro", BigDecimal.valueOf(-1)).build());
		assertTrue(saqueNegativo.ouro().isEmpty());
		assertEquals(BigDecimal.valueOf(-1), saqueNegativo.ouroNumero().orElseThrow());

		ComandoJogo.AplicarSaque saqueFracionado = (ComandoJogo.AplicarSaque) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "APLICAR_SAQUE")
						.put("ouro", new BigDecimal("1.5")).build());
		assertTrue(saqueFracionado.ouro().isEmpty());

		ComandoJogo.EnterrarOuroDireto enterro = (ComandoJogo.EnterrarOuroDireto) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "ENTERRAR_OURO")
						.put("quantidade", BigDecimal.valueOf(7)).build());
		assertEquals(Ouro.de(7), enterro.quantidade().orElseThrow());

		ComandoJogo.EscolherEvento evento = (ComandoJogo.EscolherEvento) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "ESCOLHER_EVENTO").put("evento", "EV-01").build());
		assertEquals(EventoId.de("EV-01"), evento.evento().orElseThrow());

		ComandoJogo.UsarCartaGloria carta = (ComandoJogo.UsarCartaGloria) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "USAR_CARTA_GLORIA").put("carta", "CARTA-01").build());
		assertEquals(CartaId.de("CARTA-01"), carta.carta().orElseThrow());

		ComandoJogo.AdicionarCartaTeste teste = (ComandoJogo.AdicionarCartaTeste) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "ADICIONAR_CARTA_TESTE")
						.put("tipo", "MISSAO").put("carta", "CARTA-01").put("jogador", "J2").build());
		assertEquals(JogadorId.de("J2"), teste.jogador().orElseThrow());
		assertEquals(CartaId.de("CARTA-01"), teste.carta().orElseThrow());

		ComandoJogo.PagarPerdao perdao = (ComandoJogo.PagarPerdao) CodecComandoJogo.decodificar(
				ObjetoJson.builder().put("acao", "PAGAR_PERDAO").put("evento", "EV-02").build());
		assertEquals(EventoId.de("EV-02"), perdao.evento().orElseThrow());

		ComandoJogo.ContratarEspecialista especialista = (ComandoJogo.ContratarEspecialista) CodecComandoJogo
				.decodificar(ObjetoJson.builder().put("acao", "ACAO_PORTO")
						.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
						.put("carta", "ESP-01").build());
		assertEquals(CartaId.de("ESP-01"), especialista.carta().orElseThrow());
	}

	@Test
	void fabricaDeCompatibilidadeMantemComandoDeDominioEStringBruta() {
		ObjetoJson documento = ObjetoJson.builder().put("acao", " declarar_meta ").put("campo", "extra").build();
		com.dsg.nexusmod.mermar.dominio.ComandoJogo comandoLegado =
				com.dsg.nexusmod.mermar.dominio.ComandoJogo.de(documento);

		IntencaoJogo intencao = IntencaoJogo.de(comandoLegado);

		assertSame(comandoLegado, intencao.comando());
		assertEquals(documento, intencao.documento());
		assertInstanceOf(ComandoJogo.DeclararVitoria.class, intencao.tipada());
	}

	private static void assertCodecRoundTrip(ObjetoJson documento,
			Class<? extends ComandoJogo> tipoEsperado) {
		ComandoJogo comando = CodecComandoJogo.decodificar(documento);
		assertInstanceOf(tipoEsperado, comando);
		assertEquals(documento, CodecComandoJogo.codificar(comando));
		assertEquals(documento, IntencaoJogo.deDocumento(documento).documento());
	}
}
