package com.dsg.nexusmod.mermar.apresentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class ModelosApresentacaoTest {

	@Test
	void modeloPartidaSeparaVisaoPublicaEPrivadaAutorizada() {
		ObjetoJson documento = ObjetoJson.builder()
				.put("visaoPublica", ObjetoJson.builder()
						.put("estado", "EM_ANDAMENTO")
						.put("jogadorAtivo", "J1")
						.put("acoesRestantes", BigDecimal.valueOf(2))
						.build())
				.put("visaoPrivada", ObjetoJson.builder()
						.put("jogador", "J1")
						.put("recursos", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(17)).build())
						.put("decisaoPendente", ObjetoJson.builder()
								.put("id", "DEC-01").put("jogador", "J1")
								.put("descricao", "Escolher")
								.put("opcoes", com.dsg.nexusmod.mermar.dominio.json.ListaJson.ofStrings(List.of("A", "B")))
								.put("dadosSelecionaveis", com.dsg.nexusmod.mermar.dominio.json.ListaJson.of(
										new com.dsg.nexusmod.mermar.dominio.json.NumeroJson(BigDecimal.ONE)))
								.build())
						.build())
				.put("preparacao", ObjetoJson.builder()
						.put("publica", ObjetoJson.builder().put("revelada", true).build())
						.put("privada", ObjetoJson.builder().put("loteCapitaes",
								com.dsg.nexusmod.mermar.dominio.json.ListaJson.of(
										ObjetoJson.builder().put("id", "CAP-01").build()))
								.build())
						.build())
				.build();

		ModeloPartida modelo = ModeloPartida.deDocumento("J1", documento);

		assertEquals("J1", modelo.jogadorId());
		assertEquals("EM_ANDAMENTO", modelo.publica().getString("estado").orElse(""));
		assertEquals(17, modelo.privada().getObject("recursos").orElseThrow()
				.getNumber("ouro").orElseThrow().intValue());
		assertTrue(modelo.publica().getObject("recursos").isEmpty(),
				"visão pública não deve carregar recursos privados");
		assertNotNull(modelo.decisaoPendente());
		assertEquals("DEC-01", modelo.decisaoPendente().id());
		assertEquals(List.of("A", "B"), modelo.decisaoPendente().opcoes());
		assertEquals(List.of(1), modelo.decisaoPendente().dadosSelecionaveis());
		assertTrue(modelo.preparacao().presente());
		assertTrue(modelo.preparacao().revelada());
		assertEquals(List.of("CAP-01"), modelo.preparacao().opcoesSelecao());
	}

	@Test
	void preparacaoDraftLeOpcoesDaMaoEAusenteQuandoSemPreparacao() {
		PreparacaoApresentacao draft = PreparacaoApresentacao.de(ObjetoApresentacao.builder()
				.put("publica", ObjetoApresentacao.builder()
						.put("draft", ObjetoApresentacao.builder().put("ativo", true).build())
						.build())
				.put("privada", ObjetoApresentacao.builder()
						.put("draft", ObjetoApresentacao.builder()
								.put("ativo", true)
								.put("mao", ListaApresentacao.of(
										ObjetoApresentacao.builder().put("id", "CAP-05").build(),
										ObjetoApresentacao.builder().put("id", "CAP-02").build()))
								.build())
						.build())
				.build());

		assertTrue(draft.presente());
		assertTrue(draft.draftAtivo());
		assertEquals(List.of("CAP-05", "CAP-02"), draft.opcoesSelecao());
		assertFalse(PreparacaoApresentacao.ausente().presente());
		assertTrue(PreparacaoApresentacao.ausente().opcoesSelecao().isEmpty());
		assertNull(DecisaoApresentacao.de(ObjetoApresentacao.empty()));
	}

	@Test
	void resultadoApresentacaoDerivaDeResultadoTipado() {
		ModeloResultado modelo = ModeloResultado.de(new ResultadoJogo(true, false, 4,
				ObjetoJson.builder().put("detalhe", "Venda aplicada")
						.put("ouro", BigDecimal.valueOf(20)).build()));
		assertTrue(modelo.aplicado());
		assertFalse(modelo.duplicado());
		assertEquals(4, modelo.sequencia());
		assertEquals("Venda aplicada", modelo.detalhe());
		assertEquals(20, modelo.getNumber("ouro").orElseThrow().intValue());
		assertEquals("OURO_INSUFICIENTE", ModeloResultado.de(new ResultadoJogo(false, false, 1,
				ObjetoJson.builder().put("rejeitado", true).put("codigo", "OURO_INSUFICIENTE").build()))
				.codigo());
	}

	@Test
	void modeloSalaCarregaSnapshotAutorizadoSemTokens() {
		SalaSnapshot snapshot = new SalaSnapshot("SALA-1", "Sala Teste", Sala.Estado.INICIADA, 2, 5, false, "J1",
				List.of(new SalaSnapshot.Participante("J1", "Ana", true, true, true)));
		ModeloSala modelo = new ModeloSala(snapshot, EstadoConexao.CONECTADO, "Conectado", true,
				ModeloPartida.vazia());
		assertEquals("SALA-1", modelo.snapshot().id());
		assertEquals("Ana", modelo.participante("J1").nome());
		assertTrue(modelo.temSala());
		assertEquals(EstadoConexao.CONECTADO, modelo.conexao());
		assertFalse(Set.of(ModeloSala.class.getRecordComponents()).stream()
				.anyMatch(componente -> componente.getName().toLowerCase().contains("token")));
	}

	@Test
	void modelosNeutrosNaoExpoemImagensSwingJsonDoHostOuRede() {
		for (Class<?> tipo : List.of(ModeloPartida.class, ModeloResultado.class, ModeloSala.class,
				ModeloItemZona.class, DecisaoApresentacao.class, PreparacaoApresentacao.class,
				ObjetoApresentacao.class, ListaApresentacao.class, ValorApresentacao.class)) {
			assertNeutro(tipo);
		}
		for (RecordComponent componente : ModeloItemZona.class.getRecordComponents()) {
			String nome = componente.getType().getName();
			assertFalse(nome.contains("BufferedImage"), "imagem não pertence ao modelo neutro");
			assertFalse(nome.contains("java.awt"), "AWT não pertence ao modelo neutro");
			assertFalse(nome.contains("com.dsg.nexusmod.json"), "JSON do host não pertence ao modelo neutro");
			assertFalse(nome.contains("com.dsg.nexusmod.mermar.rede"), "rede não pertence ao modelo neutro");
		}
	}

	private static void assertNeutro(Class<?> tipo) {
		String nome = tipo.getName();
		assertFalse(nome.contains("java.awt"), tipo.getName());
		assertFalse(nome.contains("javax.swing"), tipo.getName());
		assertFalse(nome.contains("com.dsg.nexusmod.json"), tipo.getName());
		assertFalse(nome.contains("com.dsg.nexusmod.mermar.rede"), tipo.getName());
	}
}
