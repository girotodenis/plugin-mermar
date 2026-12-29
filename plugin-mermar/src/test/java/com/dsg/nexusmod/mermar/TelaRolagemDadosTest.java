package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class TelaRolagemDadosTest {

	@Test
	void resultadoRealEhExibidoEAberturaDoFeedbackAguardaRolagem() throws Exception {
		ObjetoJson testeJson = ObjetoJson.builder()
				.put("id", "teste-1")
				.put("pericia", "NAVEGACAO")
				.put("quantidadeDados", BigDecimal.valueOf(3))
				.put("sucesso", true)
				.put("sucessos", BigDecimal.valueOf(2))
				.put("dados", ListaJson.of(
						ObjetoJson.builder().put("face", "SUCESSO_1").put("sucesso", true)
								.put("valorNumerico", BigDecimal.ZERO).build(),
						ObjetoJson.builder().put("face", "SUCESSO_2").put("sucesso", true)
								.put("valorNumerico", BigDecimal.ZERO).build(),
						ObjetoJson.builder().put("face", "DOIS").put("sucesso", false)
								.put("valorNumerico", BigDecimal.valueOf(2)).build()))
				.build();
		ObjetoApresentacao teste = ObjetoApresentacao.de(testeJson);

		java.util.concurrent.atomic.AtomicReference<TelaRolagemDados> referencia =
				new java.util.concurrent.atomic.AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			TelaRolagemDados tela = new TelaRolagemDados(teste, "Combate naval");
			referencia.set(tela);
		});

		TelaRolagemDados tela = referencia.get();
		assertEquals(3, tela.dadosReais().size());
		assertTrue(tela.botaoRolar().isEnabled());
		assertFalse(tela.botaoContinuar().isEnabled());

		SwingUtilities.invokeAndWait(tela.botaoRolar()::doClick);
		assertFalse(tela.botaoRolar().isEnabled());
	}

	@Test
	void resultadoAbreAutomaticamenteAposUmSegundoComDadosEsparramados() throws Exception {
		ObjetoJson testeJson = ObjetoJson.builder()
				.put("pericia", "LIDERANCA")
				.put("quantidadeDados", BigDecimal.valueOf(2))
				.put("dados", ListaJson.of(
						ObjetoJson.builder()
								.put("face", "SUCESSO_1")
								.put("sucesso", true)
								.put("valorNumerico", BigDecimal.ZERO)
								.build(),
						ObjetoJson.builder()
								.put("face", "DOIS")
								.put("sucesso", false)
								.put("valorNumerico", BigDecimal.valueOf(2))
								.build()))
				.build();
		ObjetoApresentacao teste = ObjetoApresentacao.de(testeJson);
		CountDownLatch transicao = new CountDownLatch(1);
		java.util.concurrent.atomic.AtomicReference<TelaRolagemDados> referencia =
				new java.util.concurrent.atomic.AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			TelaRolagemDados tela = new TelaRolagemDados(teste, "Recrutamento");
			tela.aoContinuar(transicao::countDown);
			referencia.set(tela);
		});

		TelaRolagemDados tela = referencia.get();
		SwingUtilities.invokeAndWait(tela.botaoRolar()::doClick);
		assertTrue(transicao.await(2, TimeUnit.SECONDS));
	}

	@Test
	void quantidadeInvalidaAindaMantemDadosUtilizaveis() throws Exception {
		ObjetoJson testeJson = ObjetoJson.builder()
				.put("pericia", "LIDERANCA")
				.put("quantidadeDados", BigDecimal.valueOf(1))
				.put("dados", ListaJson.of(
						ObjetoJson.builder().put("face", "UM").put("sucesso", false)
								.put("valorNumerico", BigDecimal.ONE).build()))
				.build();
		ObjetoApresentacao teste = ObjetoApresentacao.de(testeJson);
		java.util.concurrent.atomic.AtomicReference<TelaRolagemDados> referencia =
				new java.util.concurrent.atomic.AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> referencia.set(new TelaRolagemDados(teste, "Recrutamento")));
		assertEquals(1, referencia.get().dadosReais().size());
		assertEquals("Recrutamento — Liderança", referencia.get().contextoLabelText());
	}
}
