package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CartasJogadorPanelTest {

	private static Component encontrar(Container raiz, String nome) {
		for (Component componente : raiz.getComponents()) {
			if (nome.equals(componente.getName())) {
				return componente;
			}
			if (componente instanceof Container filho) {
				Component encontrado = encontrar(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static boolean linhaTesteVisivel(Component controle) {
		return controle != null && controle.getParent() != null && controle.getParent().isVisible();
	}

	private static ObjetoApresentacao payload(boolean modoTeste) {
		ObjetoApresentacao publica = ObjetoApresentacao.builder().put("modoTeste", modoTeste).build();
		ObjetoApresentacao privada = ObjetoApresentacao.builder().put("jogador", "J1").build();
		return ObjetoApresentacao.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	@Test
	void cardDoCapitaoExibeNomeJogadorERetratoMaior() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		CartasJogadorPanel painel = new CartasJogadorPanel(catalogo);
		ObjetoApresentacao capitao = ObjetoApresentacao.builder()
				.put("id", "CAP-11")
				.put("nome", "Dominique de Richery")
				.put("nacionalidade", "FRANCA")
				.put("portoOrigem", "P06")
				.put("habilidadeEspecial", "Habilidade de teste")
				.put("pericias", ObjetoApresentacao.builder()
						.put("navegacao", BigDecimal.valueOf(2))
						.put("rastrear", BigDecimal.valueOf(3))
						.put("lideranca", BigDecimal.valueOf(2))
						.put("influencia", BigDecimal.valueOf(3))
						.build())
				.build();
		ObjetoApresentacao privada = ObjetoApresentacao.builder()
				.put("jogador", "J1")
				.put("recursos", ObjetoApresentacao.builder()
						.put("ouro", BigDecimal.valueOf(12))
						.put("capitao", capitao)
						.build())
				.build();
		ObjetoApresentacao sala = ObjetoApresentacao.builder()
				.put("participantes", ListaApresentacao.of(ObjetoApresentacao.builder()
						.put("id", "J1")
						.put("nome", "Ana")
						.build()))
				.build();
		ObjetoApresentacao publica = ObjetoApresentacao.builder()
				.put("estado", "EM_ANDAMENTO")
				.build();
		ObjetoApresentacao payload = ObjetoApresentacao.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.put("sala", sala)
				.build();

		SwingUtilities.invokeAndWait(() -> painel.atualizar(publica, privada, payload, "J1"));

		JLabel nome = (JLabel) encontrar(painel, "nomeCapitao");
		JLabel jogador = (JLabel) encontrar(painel, "nomeJogador");
		JLabel origem = (JLabel) encontrar(painel, "origemCapitao");
		Component avatar = encontrar(painel, "avatarCapitao");
		assertNotNull(nome);
		assertNotNull(jogador);
		assertNotNull(origem);
		assertNotNull(avatar);
		assertEquals("Dominique de Richery", nome.getText());
		assertEquals("Ana", jogador.getText());
		assertTrue(jogador.isVisible());
		assertTrue(origem.getText().startsWith("Porto de origem"));
		assertTrue(avatar.getPreferredSize().width >= 72);
		assertTrue(avatar.getPreferredSize().height >= 72);
	}

	@Test
	void modoTestePermiteAdicionarMissaoGloriaERumorAoInventario() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		List<EventoJogo> enviados = new ArrayList<>();
		CartasJogadorPanel painel = new CartasJogadorPanel(catalogo);
		painel.definirAoEnviarTeste(enviados::add);
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao dados = payload(true);
			painel.atualizar(dados.getObject("visaoPublica").orElseThrow(),
					dados.getObject("visaoPrivada").orElseThrow(), dados, "J1");

			JButton missao = (JButton) encontrar(painel, "adicionarMissaoTeste");
			JButton gloria = (JButton) encontrar(painel, "adicionarGloriaTeste");
			JButton rumor = (JButton) encontrar(painel, "adicionarRumorTeste");
			assertNotNull(missao);
			assertNotNull(gloria);
			assertNotNull(rumor);
			assertTrue(linhaTesteVisivel(missao));
			assertTrue(linhaTesteVisivel(gloria));
			assertTrue(linhaTesteVisivel(rumor));

			JComboBox<?> comboMissao = (JComboBox<?>) encontrar(painel, "cartaTeste" + TipoCarta.MISSAO.name());
			assertNotNull(comboMissao);
			assertEquals(catalogo.cartas(TipoCarta.MISSAO).size(), comboMissao.getItemCount());
			missao.doClick(0);
			gloria.doClick(0);
			rumor.doClick(0);
		});
		assertEquals(3, enviados.size());
		assertEquals(Partida.ACAO_ADICIONAR_CARTA_TESTE, enviados.get(0).getString("acao").orElse(""));
		assertEquals(TipoCarta.MISSAO.name(), enviados.get(0).getString("tipo").orElse(""));
		assertEquals(catalogo.cartas(TipoCarta.MISSAO).get(0).id(),
				enviados.get(0).getString("carta").orElse(""));
		assertEquals(TipoCarta.GLORIA.name(), enviados.get(1).getString("tipo").orElse(""));
		assertEquals(TipoCarta.RUMOR.name(), enviados.get(2).getString("tipo").orElse(""));
	}

	@Test
	void foraDoModoTesteNaoExibeControlesDeAdicao() throws Exception {
		CartasJogadorPanel painel = new CartasJogadorPanel(CatalogoXml.carregar());
		painel.definirAoEnviarTeste(comando -> {
		});
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao dados = payload(false);
			painel.atualizar(dados.getObject("visaoPublica").orElseThrow(),
					dados.getObject("visaoPrivada").orElseThrow(), dados, "J1");
			Component missao = encontrar(painel, "adicionarMissaoTeste");
			Component gloria = encontrar(painel, "adicionarGloriaTeste");
			Component rumor = encontrar(painel, "adicionarRumorTeste");
			Component carga = encontrar(painel, "adicionarCargaTeste");
			Component ouro = encontrar(painel, "adicionarOuroTeste");
			assertNotNull(missao);
			assertFalse(linhaTesteVisivel(missao));
			assertFalse(linhaTesteVisivel(gloria));
			assertFalse(linhaTesteVisivel(rumor));
			assertFalse(linhaTesteVisivel(carga));
			assertFalse(linhaTesteVisivel(ouro));
		});
	}

	@Test
	void modoTestePermiteAdicionarCargaEOuro() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		List<EventoJogo> enviados = new ArrayList<>();
		CartasJogadorPanel painel = new CartasJogadorPanel(catalogo);
		painel.definirAoEnviarTeste(enviados::add);
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao dados = payload(true);
			painel.atualizar(dados.getObject("visaoPublica").orElseThrow(),
					dados.getObject("visaoPrivada").orElseThrow(), dados, "J1");
			JButton carga = (JButton) encontrar(painel, "adicionarCargaTeste");
			JButton ouro = (JButton) encontrar(painel, "adicionarOuroTeste");
			assertTrue(linhaTesteVisivel(carga));
			assertTrue(linhaTesteVisivel(ouro));
			((JSpinner) encontrar(painel, "quantidadeOuroTeste")).setValue(12);
			carga.doClick(0);
			ouro.doClick(0);
		});
		assertEquals(2, enviados.size());
		assertEquals("CARGA", enviados.get(0).getString("tipo").orElseThrow());
		assertEquals(catalogo.cartas(TipoCarta.CARGA).get(0).id(),
				enviados.get(0).getString("carta").orElseThrow());
		assertEquals("OURO", enviados.get(1).getString("tipo").orElseThrow());
		assertEquals(12, enviados.get(1).getNumber("quantidade").orElseThrow().intValueExact());
	}

	@Test
	void exibeCargaEspecialDeArmasDaMissaoNoPoraoENaMissao() throws Exception {
		CartasJogadorPanel painel = new CartasJogadorPanel(CatalogoXml.carregar());
		painel.definirAoEnviarTeste(comando -> {
		});
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao publica = ObjetoApresentacao.builder().put("modoTeste", false).build();
			ObjetoApresentacao missao = ObjetoApresentacao.builder()
					.put("id", "CARTA-MISSAO-05")
					.put("nome", "Contrabando de armas")
					.put("texto", "Contrabando de armas — transportar armas a Trinidad")
					.put("efeitoAtivoTexto",
							"Contrabando de armas ativo: Armas da missão ocupa toda a capacidade (2 espaços) e não permite carregar outros produtos.")
					.put("cargaEspecialNome", "Armas da missão")
					.put("cargaEspecialTexto", "Armas da missão: ocupa toda a capacidade (2 espaços)")
					.put("capacidadeCargaOcupada", BigDecimal.valueOf(2))
					.put("cargaEspecialOcupaTodaCapacidade", true)
					.build();
			ObjetoApresentacao recursos = ObjetoApresentacao.builder()
					.put("carga", ListaApresentacao.empty())
					.put("missao", missao)
					.build();
			ObjetoApresentacao privada = ObjetoApresentacao.builder()
					.put("jogador", "J1")
					.put("recursos", recursos)
					.build();
			ObjetoApresentacao payload = ObjetoApresentacao.builder()
					.put("visaoPublica", publica)
					.put("visaoPrivada", privada)
					.build();
			painel.atualizar(publica, privada, payload, "J1");
		});

		assertEquals("Carga 1", painel.abasABordo().getTitleAt(1));
		String carga = painel.textoAbaABordo(1);
		assertTrue(carga.contains("Armas da missão"), carga);
		assertTrue(carga.contains("ocupa toda a capacidade"), carga);
		assertTrue(carga.contains("2 espaços"), carga);
		String missao = painel.textoAbaABordo(3);
		assertTrue(missao.contains("Contrabando de armas ativo"), missao);
		assertTrue(missao.contains("ocupa toda a capacidade"), missao);
		assertFalse(missao.contains("CONTRABANDO_DE_ARMAS"), missao);
		assertFalse(missao.contains("CARTA-MISSAO-05"), missao);
	}

	@Test
	void exibeJoiasDeCargaPreciosaNoPoraoENaMissao() throws Exception {
		CartasJogadorPanel painel = new CartasJogadorPanel(CatalogoXml.carregar());
		painel.definirAoEnviarTeste(comando -> {
		});
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao publica = ObjetoApresentacao.builder().put("modoTeste", false).build();
			ObjetoApresentacao missao = ObjetoApresentacao.builder()
					.put("id", "CARTA-MISSAO-19")
					.put("nome", "Carga preciosa")
					.put("texto", "Carga preciosa — transportar joias a Bridgetown")
					.put("efeitoAtivoTexto",
							"Carga preciosa ativa: as joias da missão ocupam 1 espaço do porão e perdem-se como carga comum.")
					.put("cargaEspecialId", "CARGA_PRECIOSA_JOIAS")
					.put("cargaEspecialNome", "Joias da missão")
					.put("cargaEspecialTexto",
							"Joias da missão (Carga preciosa): ocupa 1 espaço da capacidade do porão; não podem ser vendidas e perdem-se como carga comum")
					.build();
			ObjetoApresentacao joias = ObjetoApresentacao.builder()
					.put("id", "CARGA_PRECIOSA_JOIAS")
					.put("mercadoria", "Joias")
					.build();
			ObjetoApresentacao rum = ObjetoApresentacao.builder()
					.put("id", "CARGA-1")
					.put("mercadoria", "RUM")
					.build();
			ObjetoApresentacao recursos = ObjetoApresentacao.builder()
					.put("carga", ListaApresentacao.of(joias, rum))
					.put("missao", missao)
					.build();
			ObjetoApresentacao privada = ObjetoApresentacao.builder()
					.put("jogador", "J1")
					.put("recursos", recursos)
					.build();
			ObjetoApresentacao payload = ObjetoApresentacao.builder()
					.put("visaoPublica", publica)
					.put("visaoPrivada", privada)
					.build();
			painel.atualizar(publica, privada, payload, "J1");
		});

		assertEquals("Carga 2", painel.abasABordo().getTitleAt(1));
		String carga = painel.textoAbaABordo(1);
		assertTrue(carga.contains("Joias da missão"), carga);
		assertTrue(carga.contains("Carga preciosa"), carga);
		assertTrue(carga.contains("1 espaço"), carga);
		assertTrue(carga.contains("Rum"), carga);
		assertFalse(carga.contains("CARGA_PRECIOSA_JOIAS"), carga);
		assertFalse(carga.contains("CARGA-1"), carga);
		String missao = painel.textoAbaABordo(3);
		assertTrue(missao.contains("Carga preciosa ativa"), missao);
		assertTrue(missao.contains("1 espaço"), missao);
		assertFalse(missao.contains("CARGA_PRECIOSA"), missao);
		assertFalse(missao.contains("CARTA-MISSAO-19"), missao);
	}

	@Test
	void exibeEspecialistaPrisioneiroLibertadoComNomeEPassivo() throws Exception {
		CartasJogadorPanel painel = new CartasJogadorPanel(CatalogoXml.carregar());
		painel.definirAoEnviarTeste(comando -> {
		});
		SwingUtilities.invokeAndWait(() -> {
			ObjetoApresentacao publica = ObjetoApresentacao.builder().put("modoTeste", false).build();
			ObjetoApresentacao especialista = ObjetoApresentacao.builder()
					.put("id", "CARTA-MISSAO-22-ESPECIALISTA")
					.put("tipo", "PRISIONEIRO_LIBERTADO")
					.put("nome", "Prisioneiro libertado")
					.put("texto", "Prisioneiro libertado (Transporte de prisioneiro): anula 1 impacto na "
							+ "tripulação uma vez por batalha/ataque, permanente enquanto contratado.")
					.put("jogador", "J1")
					.put("porto", "P09")
					.put("placeholder", false)
					.put("efeitoConfirmado", true)
					.put("dadosProvisorios", true)
					.put("efeitoCodigo", "TRANSPORTE_DE_PRISIONEIRO")
					.build();
			ObjetoApresentacao recursos = ObjetoApresentacao.builder()
					.put("especialistas", ListaApresentacao.of(especialista))
					.build();
			ObjetoApresentacao privada = ObjetoApresentacao.builder()
					.put("jogador", "J1")
					.put("recursos", recursos)
					.build();
			ObjetoApresentacao payload = ObjetoApresentacao.builder()
					.put("visaoPublica", publica)
					.put("visaoPrivada", privada)
					.build();
			painel.atualizar(publica, privada, payload, "J1");
		});

		assertEquals("Cartas de glória 0", painel.abasABordo().getTitleAt(2));
		String cartas = painel.textoAbaABordo(2);
		assertTrue(cartas.contains("Prisioneiro libertado"), cartas);
		assertTrue(cartas.contains("anula 1 impacto na tripulação"), cartas);
		assertTrue(cartas.contains("combate de tripulação e ataque mercante"), cartas);
		assertFalse(cartas.contains("PRISIONEIRO_LIBERTADO"), cartas);
		assertFalse(cartas.contains("CARTA-MISSAO-22-ESPECIALISTA"), cartas);
	}
}
