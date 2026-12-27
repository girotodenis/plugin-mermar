package com.dsg.nexusmod.mermar;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaResolucaoGloriaTest {

	private static JButton botao(Container painel, String nome) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JButton botao && nome.equals(botao.getName())) {
				return botao;
			}
			if (componente instanceof Container filho) {
				JButton encontrado = botao(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JComboBox<?> combo(Container painel) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JComboBox<?> encontrado) {
				return encontrado;
			}
			if (componente instanceof Container filho) {
				JComboBox<?> encontrado = combo(filho);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JCheckBox caixa(Container painel, String nome) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JCheckBox caixa && nome.equals(caixa.getName())) {
				return caixa;
			}
			if (componente instanceof Container filho) {
				JCheckBox encontrado = caixa(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@Test
	void decisaoComDadosSelecionaveisEnviaIndicesMarcados() {
		List<EventoJogo> enviados = new ArrayList<>();
		TelaResolucaoGloria tela = new TelaResolucaoGloria(CatalogoXml.carregar(), "CARTA-GLORIA-22",
				enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(JsonObject.empty()));
		botao(tela, "usarCartaGloria").doClick();
		tela.aoReceberResultado(ModelosTeste.resultado(Envelope.de(TipoMensagem.RESULTADO_COMANDO, "", "", 1,
				JsonObject.builder().put("aplicado", true)
						.put("resultado", JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
								.put("detalhe", "Escolha pendente").build()).build())));
		JsonObject decisao = JsonObject.builder().put("id", "GLORIA_EFEITO_7")
				.put("descricao", "Escolha os dados")
				.putStrings("opcoes", List.of("USAR"))
				.put("dadosSelecionaveis", JsonArray.of(new JsonNumber(BigDecimal.ZERO),
						new JsonNumber(BigDecimal.ONE)))
				.build();
		tela.atualizar(ModelosTeste.visao(JsonObject.builder().put("decisaoPendente", decisao).build()));
		JCheckBox dado = caixa(tela, "dadoSelecionavel_1");
		assertTrue(dado != null);
		dado.setSelected(true);
		botao(tela, "responderEscolhaGloria").doClick();
		assertEquals(1, enviados.get(1).getArray("dados").orElseThrow().size());
		assertEquals(List.of(1), tela.dadosSelecionados());
	}

	@Test
	void enviaUsoEPermiteResolverEscolhaMesmoSeEstadoChegarAntesDoResultado() {
		List<EventoJogo> enviados = new ArrayList<>();
		TelaResolucaoGloria tela = new TelaResolucaoGloria(CatalogoXml.carregar(), "CARTA-GLORIA-22",
				enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(JsonObject.empty()));
		JButton usar = botao(tela, "usarCartaGloria");
		JButton responder = botao(tela, "responderEscolhaGloria");
		usar.doClick();
		assertEquals(Partida.ACAO_USAR_CARTA_GLORIA, enviados.get(0).getString("acao").orElse(""));
		assertEquals("CARTA-GLORIA-22", enviados.get(0).getString("carta").orElse(""));
		assertFalse(usar.isEnabled());
		JsonObject decisao = JsonObject.builder().put("id", "GLORIA_EFEITO_1")
				.put("descricao", "Escolha a nação")
				.putStrings("opcoes", List.of("ESPANHA", "FRANCA")).build();
		tela.atualizar(ModelosTeste.visao(JsonObject.builder().put("decisaoPendente", decisao).build()));
		tela.aoReceberResultado(ModelosTeste.resultado(Envelope.de(TipoMensagem.RESULTADO_COMANDO, "", "", 1,
				JsonObject.builder().put("aplicado", true)
						.put("resultado", JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
								.put("detalhe", "Escolha pendente").build()).build())));
		assertTrue(responder.isEnabled());
		responder.doClick();
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(1).getString("acao").orElse(""));
		assertEquals("GLORIA_EFEITO_1", enviados.get(1).getString("decisaoId").orElse(""));
		assertEquals("ESPANHA", enviados.get(1).getString("opcao").orElse(""));
	}

	@Test
	void erroDeEnvioPermiteTentarNovamente() {
		TelaResolucaoGloria tela = new TelaResolucaoGloria(CatalogoXml.carregar(), "CARTA-GLORIA-24",
				comando -> { throw new java.io.IOException("sem conexão"); }, null, () -> { });
		tela.iniciar(ModelosTeste.visao(JsonObject.empty()));
		JButton usar = botao(tela, "usarCartaGloria");
		usar.doClick();
		assertTrue(usar.isEnabled());
	}

	@Test
	void preservaEscolhaEmAtualizacoesEIgnoraResultadoDeOutraAcao() {
		List<EventoJogo> enviados = new ArrayList<>();
		TelaResolucaoGloria tela = new TelaResolucaoGloria(CatalogoXml.carregar(), "CARTA-GLORIA-22",
				enviados::add, null, () -> { });
		tela.iniciar(ModelosTeste.visao(JsonObject.empty()));
		JButton usar = botao(tela, "usarCartaGloria");
		JButton responder = botao(tela, "responderEscolhaGloria");
		usar.doClick();
		tela.aoReceberResultado(ModelosTeste.resultado(Envelope.de(TipoMensagem.RESULTADO_COMANDO, "", "", 1,
				JsonObject.builder().put("aplicado", true)
						.put("resultado", JsonObject.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO).build())
						.build())));
		assertFalse(usar.isEnabled());
		tela.aoReceberResultado(ModelosTeste.resultado(Envelope.de(TipoMensagem.RESULTADO_COMANDO, "", "", 2,
				JsonObject.builder().put("aplicado", true)
						.put("resultado", JsonObject.builder().put("acao", Partida.ACAO_USAR_CARTA_GLORIA).build())
						.build())));
		JsonObject decisao = JsonObject.builder().put("id", "GLORIA_EFEITO_1")
				.putStrings("opcoes", List.of("ESPANHA", "FRANCA")).build();
		JsonObject estado = JsonObject.builder().put("decisaoPendente", decisao).build();
		tela.atualizar(ModelosTeste.visao(estado));
		combo(tela).setSelectedIndex(1);
		tela.atualizar(ModelosTeste.visao(estado));
		responder.doClick();
		assertEquals("FRANCA", enviados.get(1).getString("opcao").orElse(""));
		tela.atualizar(ModelosTeste.visao(JsonObject.builder().put("decisaoPendente",
				JsonObject.builder().put("id", "OUTRA_DECISAO").build()).build()));
		tela.aoReceberResultado(ModelosTeste.resultado(Envelope.de(TipoMensagem.RESULTADO_COMANDO, "", "", 3,
				JsonObject.builder().put("aplicado", true)
						.put("resultado", JsonObject.builder().put("acao", Partida.ACAO_RESOLVER_DECISAO).build())
						.build())));
		assertFalse(responder.isEnabled());
	}
}
