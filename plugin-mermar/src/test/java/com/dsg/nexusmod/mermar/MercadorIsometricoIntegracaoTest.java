package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MercadorIsometricoIntegracaoTest {

	private static final int COR_ANEL_MERCADOR = 0xC62828;

	private static ObjetoJson mercadorZ01(boolean revelada, boolean viradaParaBaixo) {
		return ObjetoJson.builder()
				.put("zona", "Z01")
				.put("presente", true)
				.put("revelada", revelada)
				.put("viradaParaBaixo", viradaParaBaixo)
				.put("nacionalidade", "ESPANHA")
				.put("id", "FICHA-MERCADOR-01")
				.build();
	}

	private static ObjetoJson desfechoZ01(String tipo) {
		return ObjetoJson.builder()
				.put("zona", "Z01")
				.put("tipo", tipo)
				.put("fichaId", "FICHA-MERCADOR-01")
				.put("nacionalidade", "ESPANHA")
				.put("rodadaCriacao", BigDecimal.valueOf(1))
				.put("rodadaExpiracao", BigDecimal.valueOf(3))
				.build();
	}

	private static ObjetoJson publicaCom(ObjetoJson mercador, ObjetoJson desfecho) {
		ListaJson mercadores = mercador == null ? ListaJson.empty()
				: ListaJson.of(mercador);
		ListaJson desfechos = desfecho == null ? ListaJson.empty()
				: ListaJson.of(desfecho);
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("fase", "TURNOS")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(2))
				.put("rodada", BigDecimal.valueOf(1))
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("navios", ListaJson.empty())
				.put("npcs", ListaJson.empty())
				.put("posicoes", ObjetoJson.builder().build())
				.put("mercadoresPorZona", mercadores)
				.put("desfechosMercador", desfechos);
		// Como na visão pública real, o objeto tabuleiro também contém os campos.
		builder.put("tabuleiro", ObjetoJson.builder()
				.put("mercadoresPorZona", mercadores)
				.put("desfechosMercador", desfechos)
				.build());
		return builder.build();
	}

	private static ObjetoApresentacao publicaViaModelo(ObjetoJson publica) {
		ModeloPartida modelo = ModeloPartida.deDocumento(ObjetoJson.builder()
				.put("visaoPublica", publica).build());
		return modelo.publica();
	}

	private static int contarCor(BufferedImage imagem, int rgb) {
		int contagem = 0;
		for (int y = 0; y < imagem.getHeight(); y++) {
			for (int x = 0; x < imagem.getWidth(); x++) {
				if ((imagem.getRGB(x, y) & 0xFFFFFF) == rgb) {
					contagem++;
				}
			}
		}
		return contagem;
	}

	private static int contarDiferencas(BufferedImage a, BufferedImage b) {
		int diferentes = 0;
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					diferentes++;
				}
			}
		}
		return diferentes;
	}

	private static BufferedImage pintar(SuperficieTabuleiroIsometrica superficie) {
		BufferedImage imagem = new BufferedImage(superficie.getWidth(), superficie.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			superficie.paint(g);
		} finally {
			g.dispose();
		}
		return imagem;
	}

	@Test
	void superficieEReconexaoRepassamMercadorEDesfechosSemFiltrarEPintamOsTresEstados() throws Exception {
		Catalogo catalogo = CatalogoXml.carregar();
		LayoutIsometrico layout = LayoutIsometrico.carregar(catalogo.mapa());
		ArtesMermarFornecedor artes = new ArtesMermarFornecedor();
		Map<String, java.awt.Image> precarregadas = TabuleiroIsometricoPanel.precarregarImagens(layout,
				catalogo.mapa(), artes);
		BufferedImage[] base = new BufferedImage[1];
		BufferedImage[] mercador = new BufferedImage[1];
		BufferedImage[] naufragio = new BufferedImage[1];
		BufferedImage[] caixas = new BufferedImage[1];
		BufferedImage[] oculto = new BufferedImage[1];
		BufferedImage[] expurgado = new BufferedImage[1];

		SwingUtilities.invokeAndWait(() -> {
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, catalogo.mapa(), artes,
					precarregadas);
			SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, catalogo);
			superficie.setSize(1280, 720);
			superficie.doLayout();
			Map<String, String> nomes = Map.of("J1", "Você", "J2", "Ana");

			ObjetoApresentacao vazio = publicaViaModelo(publicaCom(null, null));
			assertEquals(0, vazio.getArray("mercadoresPorZona").orElseThrow().size());
			assertEquals(0, vazio.getArray("desfechosMercador").orElseThrow().size());

			superficie.atualizarVisao(vazio, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			base[0] = pintar(superficie);

			ObjetoApresentacao comMercador = publicaViaModelo(
					publicaCom(mercadorZ01(true, false), null));
			assertEquals(1, comMercador.getArray("mercadoresPorZona").orElseThrow().size());
			assertEquals(0, comMercador.getArray("desfechosMercador").orElseThrow().size(),
					"sem desfechos nesta atualização");
			superficie.atualizarVisao(comMercador, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			mercador[0] = pintar(superficie);

			// Simula reconexão/atualização: o mesmo publico recebido por outra leitura
			// mantém o mercador desenhado e o anel vermelho #C62828.
			ObjetoApresentacao reconectado = publicaViaModelo(
					publicaCom(mercadorZ01(true, false), null));
			superficie.atualizarVisao(reconectado, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			assertEquals(0, contarDiferencas(mercador[0], pintar(superficie)),
					"reconexão mantém a mesma pintura do mercador");

			ObjetoApresentacao comNaufragio = publicaViaModelo(
					publicaCom(null, desfechoZ01("NAUFRAGIO")));
			superficie.atualizarVisao(comNaufragio, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			naufragio[0] = pintar(superficie);

			ObjetoApresentacao comCaixas = publicaViaModelo(
					publicaCom(null, desfechoZ01("CARGAS")));
			superficie.atualizarVisao(comCaixas, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			caixas[0] = pintar(superficie);

			// Mercador oculto/virado não desenha; expurgo remove o desfecho.
			superficie.atualizarVisao(publicaViaModelo(publicaCom(mercadorZ01(false, true), null)),
					"J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			oculto[0] = pintar(superficie);
			superficie.atualizarVisao(vazio, "J1", nomes, Set.of(), ObjetoApresentacao.empty());
			superficie.fecharMenuAcoes();
			expurgado[0] = pintar(superficie);
		});

		assertTrue(contarCor(mercador[0], COR_ANEL_MERCADOR) > 20,
				"mercador revelado deve pintar o anel vermelho #C62828: "
						+ contarCor(mercador[0], COR_ANEL_MERCADOR));
		assertEquals(0, contarCor(base[0], COR_ANEL_MERCADOR));
		assertEquals(0, contarCor(naufragio[0], COR_ANEL_MERCADOR));
		assertEquals(0, contarCor(caixas[0], COR_ANEL_MERCADOR));
		assertEquals(0, contarCor(oculto[0], COR_ANEL_MERCADOR));
		assertTrue(contarDiferencas(base[0], mercador[0]) > 200, "mercador aparece no mapa");
		assertTrue(contarDiferencas(base[0], naufragio[0]) > 200, "naufrágio aparece no mapa");
		assertTrue(contarDiferencas(base[0], caixas[0]) > 200, "caixas aparecem no mapa");
		assertTrue(contarDiferencas(naufragio[0], caixas[0]) > 200, "naufrágio e caixas diferem");
		assertEquals(0, contarDiferencas(base[0], oculto[0]), "mercador oculto/virado não desenha");
		assertEquals(0, contarDiferencas(base[0], expurgado[0]), "expurgo remove a cena");
	}
}
