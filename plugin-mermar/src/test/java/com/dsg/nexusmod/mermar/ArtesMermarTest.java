package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.Icon;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ArtesMermarTest {

	@Test
	void posicoesDosRetratosSeguemNacaoEOrdemDoCatalogo() {
		Catalogo catalogo = CatalogoXml.carregar();
		assertArrayEquals(new int[] { 0, 0 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-01", "Yu Quan", "INGLATERRA"));
		assertArrayEquals(new int[] { 1, 0 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-03", "Frances Wright", "INGLATERRA"));
		assertArrayEquals(new int[] { 0, 3 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-02", "Pepijn van Avezaath", "HOLANDA"));
		assertArrayEquals(new int[] { 1, 1 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-06", "Felipe de los Reyes", "ESPANHA"));
		assertArrayEquals(new int[] { 0, 2 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-11", "Dominique de Richery", "FRANCA"));
		assertArrayEquals(new int[] { 3, 0 },
				ArtesMermar.posicaoRetrato(catalogo, "CAP-16", "Thomas Nelson", "INGLATERRA"));
	}

	@Test
	void retratoDoCapitaoRecortaCirculoDaFolhaDeArte() {
		BufferedImage retrato = ArtesMermar.retratoCapitao(1, 0);
		assertNotNull(retrato);
		assertEquals(104, retrato.getWidth());
		assertEquals(104, retrato.getHeight());
		assertEquals(0, retrato.getRGB(0, 0) >>> 24, "canto do círculo deve ser transparente");
		assertTrue((retrato.getRGB(52, 52) >>> 24) > 0, "centro do retrato deve ser opaco");

		BufferedImage outro = ArtesMermar.retratoCapitao(2, 1);
		assertNotNull(outro);
		assertTrue(diferentes(retrato, outro), "posições distintas devem gerar retratos distintos");
	}

	@Test
	void retratoPirataRecortaAmesmaPosicaoDaFolhaPirata() {
		Catalogo catalogo = CatalogoXml.carregar();
		BufferedImage retrato = ArtesMermar.retratoCapitaoPirata(catalogo, "CAP-01",
				"Edward Drummond", "INGLATERRA");
		assertNotNull(retrato);
		assertEquals(104, retrato.getWidth());
		assertEquals(104, retrato.getHeight());
		assertEquals(0, retrato.getRGB(0, 0) >>> 24, "canto do retrato pirata deve ser transparente");
		assertTrue((retrato.getRGB(52, 52) >>> 24) > 0, "centro do retrato pirata deve ser opaco");
		BufferedImage normal = ArtesMermar.retratoCapitao(catalogo, "CAP-01",
				"Edward Drummond", "INGLATERRA");
		assertTrue(diferentes(normal, retrato),
				"o retrato pirata deve ser diferente da versão normal do mesmo capitão");
	}

	@Test
	void spriteDoNavioRecortaPorCorETipo() {
		BufferedImage escunaVermelha = ArtesMermar.navio(0, "Escuna");
		BufferedImage escunaAzul = ArtesMermar.navio(1, "ESCUNA");
		BufferedImage galeaoVermelho = ArtesMermar.navio(0, "Galeão");
		assertNotNull(escunaVermelha);
		assertNotNull(escunaAzul);
		assertNotNull(galeaoVermelho);
		assertEquals(escunaVermelha.getWidth(), escunaAzul.getWidth());
		assertTrue(Math.abs(escunaVermelha.getHeight() - escunaAzul.getHeight()) <= 4,
				"recortes da mesma classe devem ter alturas próximas");
		assertTrue(contarOpacos(escunaVermelha) > 1000, "sprite não deve ser vazio");
		assertTrue(diferentes(escunaVermelha, escunaAzul), "cores distintas devem gerar sprites distintos");
		assertTrue(galeaoVermelho.getWidth() > escunaVermelha.getWidth(),
				"Galeão deve ser maior que Escuna no recorte");
		assertNull(ArtesMermar.navio(0, "Man-o-War"));
	}

	@Test
	void tokenDeCargaRecortaCirculoDaFolhaDeArte() {
		assertArrayEquals(new int[] { 0, 3 }, ArtesMermar.posicaoTokenCarga("AÇÚCAR"));
		assertArrayEquals(new int[] { 1, 3 }, ArtesMermar.posicaoTokenCarga("Tecidos"));
		assertArrayEquals(new int[] { 1, 0 }, ArtesMermar.posicaoTokenCarga("run"));
		assertArrayEquals(new int[] { 2, 2 }, ArtesMermar.posicaoTokenCarga("COMIDA"));
		assertNull(ArtesMermar.posicaoTokenCarga("PIMENTA"));

		BufferedImage acucar = ArtesMermar.tokenCarga("ACUCAR");
		BufferedImage rum = ArtesMermar.tokenCarga("RUM");
		BufferedImage comida = ArtesMermar.tokenCarga("COMIDA");
		assertNotNull(acucar);
		assertNotNull(rum);
		assertNotNull(comida);
		assertEquals(187, acucar.getWidth());
		assertEquals(187, acucar.getHeight());
		assertEquals(0, acucar.getRGB(0, 0) >>> 24, "canto do token deve ser transparente");
		assertTrue((acucar.getRGB(93, 93) >>> 24) > 0, "centro do token deve ser opaco");
		assertTrue((comida.getRGB(93, 93) >>> 24) > 0, "centro do token de comida deve ser opaco");
		assertTrue(diferentes(acucar, rum), "mercadorias distintas devem gerar tokens distintos");
		assertTrue(diferentes(rum, comida), "comida não deve repetir o token de rum");
		assertNull(ArtesMermar.tokenCarga("PIMENTA"));
	}

	@Test
	void nomeEIcioneDaCargaUsamTokenOuReserva() {
		assertEquals("Açúcar", TokensCarga.nome("ACUCAR"));
		assertEquals("Tecidos", TokensCarga.nome("TECIDOS"));
		assertEquals("Rum", TokensCarga.nome("Rum"));
		assertNotNull(TokensCarga.icone("ACUCAR", 22));
		assertEquals(22, TokensCarga.icone("ACUCAR", 22).getIconWidth());
		assertNotNull(TokensCarga.icone("COMIDA", 22), "comida usa token da folha de carga");
		assertNotNull(TokensCarga.icone("PIMENTA", 22), "mercadoria sem token usa selo de reserva");
		Icon desconhecida = TokensCarga.icone("", 22);
		assertNotNull(desconhecida, "carga sem mercadoria conhecida ainda exibe selo de reserva");
		assertEquals(22, desconhecida.getIconWidth());
	}

	@Test
	void fichasDeModificacaoRecortamAsDuasUltimasLinhasDeCarga() {
		assertArrayEquals(new int[] { 0, 0 },
				ArtesMermar.posicaoTokenModificacao(TipoModificacao.DORMITORIOS_EXTRAS));
		assertArrayEquals(new int[] { 0, 3 },
				ArtesMermar.posicaoTokenModificacao(TipoModificacao.PORAO_ESTENDIDO));
		assertArrayEquals(new int[] { 1, 0 }, ArtesMermar.posicaoTokenModificacao(TipoModificacao.PUAS));
		assertArrayEquals(new int[] { 1, 3 },
				ArtesMermar.posicaoTokenModificacao(TipoModificacao.ARMAS_DE_LONGO_ALCANCE));
		assertNull(ArtesMermar.posicaoTokenModificacao(null));

		List<BufferedImage> fichas = new java.util.ArrayList<>();
		for (TipoModificacao tipo : TipoModificacao.values()) {
			BufferedImage ficha = ArtesMermar.tokenModificacao(tipo);
			assertNotNull(ficha, "ficha de " + tipo);
			assertEquals(187, ficha.getWidth());
			assertEquals(187, ficha.getHeight());
			assertEquals(0, ficha.getRGB(0, 0) >>> 24, "canto da ficha deve ser transparente");
			assertTrue((ficha.getRGB(93, 93) >>> 24) > 0, "centro da ficha deve ser opaco");
			fichas.add(ficha);
		}
		for (int i = 0; i < fichas.size(); i++) {
			for (int j = i + 1; j < fichas.size(); j++) {
				assertTrue(diferentes(fichas.get(i), fichas.get(j)),
						"fichas de modificação distintas devem usar artes distintas");
			}
		}
	}

	@Test
	void armasEspeciaisRecortamOsTresMedalhoesDeEspeciais() {
		assertEquals(0, ArtesMermar.colunaArmaEspecial(ArmasEspeciais.Tipo.GANCHOS));
		assertEquals(1, ArtesMermar.colunaArmaEspecial(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE));
		assertEquals(2, ArtesMermar.colunaArmaEspecial(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS));
		assertEquals(-1, ArtesMermar.colunaArmaEspecial(null));
		assertNull(ArtesMermar.tokenArmaEspecial(-1));
		assertNull(ArtesMermar.tokenArmaEspecial(3));

		List<BufferedImage> medalhoes = new java.util.ArrayList<>();
		for (ArmasEspeciais.Tipo tipo : ArmasEspeciais.Tipo.values()) {
			BufferedImage medalhao = ArtesMermar.tokenArmaEspecial(tipo);
			assertNotNull(medalhao, "medalhão de " + tipo);
			assertEquals(416, medalhao.getWidth());
			assertEquals(416, medalhao.getHeight());
			assertEquals(0, medalhao.getRGB(0, 0) >>> 24, "canto do medalhão deve ser transparente");
			assertTrue((medalhao.getRGB(208, 208) >>> 24) > 0, "centro do medalhão deve ser opaco");
			medalhoes.add(medalhao);
		}
		for (int i = 0; i < medalhoes.size(); i++) {
			for (int j = i + 1; j < medalhoes.size(); j++) {
				assertTrue(diferentes(medalhoes.get(i), medalhoes.get(j)),
						"armas especiais distintas devem gerar medalhões distintos");
			}
		}
	}

	@Test
	void corDoJogadorUsaOrdemDaVisaoPublica() {
		ObjetoApresentacao publica = ObjetoApresentacao.builder()
				.putStrings("jogadores", List.of("J1", "J2", "J3"))
				.build();
		assertEquals(0, ArtesMermar.corJogador(publica, "J1"));
		assertEquals(1, ArtesMermar.corJogador(publica, "J2"));
		assertEquals(2, ArtesMermar.corJogador(publica, "J3"));
		assertEquals(0, ArtesMermar.corJogador(ObjetoApresentacao.empty(), "J1"));
		assertEquals(1, ArtesMermar.corJogador(ObjetoApresentacao.empty(), "J2"));
	}

	@Test
	void arteDeCartaCarregaAsSeisIlustracoesDoCatalogo() {
		for (String chave : List.of("evento", "gloria", "carga", "missao", "rumor", "barcos")) {
			BufferedImage imagem = ArtesMermar.arteCarta(chave);
			assertNotNull(imagem, "arte da família " + chave);
			assertEquals(512, imagem.getWidth());
			assertEquals(512, imagem.getHeight());
		}
		assertNull(ArtesMermar.arteCarta("inexistente"));
		assertNull(ArtesMermar.arteCarta(""));
	}

	@Test
	void colunaDoNavioAceitaRotuloOuTipo() {
		assertEquals(0, ArtesMermar.colunaNavio("Escuna"));
		assertEquals(0, ArtesMermar.colunaNavio("ESCUNA"));
		assertEquals(1, ArtesMermar.colunaNavio("Caravela"));
		assertEquals(2, ArtesMermar.colunaNavio("Fragata"));
		assertEquals(3, ArtesMermar.colunaNavio("Galeão"));
		assertEquals(3, ArtesMermar.colunaNavio("GALEAO"));
		assertEquals(-1, ArtesMermar.colunaNavio("Man-o-War"));
	}

	@Test
	void spriteDoNpcMapeiaNacoesEPiratasERecortaSemRotulos() {
		assertArrayEquals(new int[] { 0, 0 }, ArtesMermar.posicaoSpriteNpc("NAVAL", "ESPANHA", "FRAGATA"));
		assertArrayEquals(new int[] { 0, 1 }, ArtesMermar.posicaoSpriteNpc("NAVAL", "INGLATERRA", "FRAGATA"));
		assertArrayEquals(new int[] { 1, 0 }, ArtesMermar.posicaoSpriteNpc("NAVAL", "FRANCA", "GALEÃO"));
		assertArrayEquals(new int[] { 1, 1 }, ArtesMermar.posicaoSpriteNpc("NAVAL", "HOLANDA", "FRAGATA"));
		assertArrayEquals(new int[] { 2, 0 }, ArtesMermar.posicaoSpriteNpc("PIRATA", "DESCONHECIDA", "ESCUNA"));
		assertArrayEquals(new int[] { 2, 0 }, ArtesMermar.posicaoSpriteNpc("PIRATA", "DESCONHECIDA", "Chalupa"));
		assertArrayEquals(new int[] { 2, 1 }, ArtesMermar.posicaoSpriteNpc("PIRATA", "DESCONHECIDA", "FRAGATA"));
		assertNull(ArtesMermar.posicaoSpriteNpc("NAVAL", "DESCONHECIDA", "FRAGATA"));
		assertNull(ArtesMermar.posicaoSpriteNpc("PIRATA", "DESCONHECIDA", "CARAVELA"));
		assertNull(ArtesMermar.posicaoSpriteNpc("", "", ""));

		List<BufferedImage> sprites = List.of(
				ArtesMermar.spriteNpc("NAVAL", "ESPANHA", "FRAGATA"),
				ArtesMermar.spriteNpc("NAVAL", "INGLATERRA", "FRAGATA"),
				ArtesMermar.spriteNpc("NAVAL", "FRANCA", "FRAGATA"),
				ArtesMermar.spriteNpc("NAVAL", "HOLANDA", "FRAGATA"),
				ArtesMermar.spriteNpc("PIRATA", "DESCONHECIDA", "ESCUNA"),
				ArtesMermar.spriteNpc("PIRATA", "DESCONHECIDA", "FRAGATA"));
		for (BufferedImage sprite : sprites) {
			assertNotNull(sprite);
			assertEquals(0, sprite.getRGB(0, 0) >>> 24, "canto do recorte NPC deve ser transparente");
			assertEquals(0, sprite.getRGB(sprite.getWidth() - 1, sprite.getHeight() - 1) >>> 24,
					"canto oposto do recorte NPC deve ser transparente");
			assertTrue(contarOpacos(sprite) > 10000, "sprite NPC não deve ser vazio");
			assertTrue(sprite.getWidth() < 360 && sprite.getHeight() < 268,
					"recorte NPC não deve incluir títulos, legendas ou selos");
		}
		for (int i = 0; i < sprites.size(); i++) {
			for (int j = i + 1; j < sprites.size(); j++) {
				assertTrue(diferentes(sprites.get(i), sprites.get(j)),
						"células distintas devem gerar sprites NPC distintos");
			}
		}
		assertNull(ArtesMermar.spriteNpc("NAVAL", "DESCONHECIDA", "FRAGATA"));
		assertNull(ArtesMermar.spriteNpc(3, 0));
	}

	@Test
	void portoPorNacionalidadeRecortaMedalhaoDaFolha() {
		assertArrayEquals(new int[] { 0, 0 }, ArtesMermar.posicaoPorto("ESPANHA"));
		assertArrayEquals(new int[] { 0, 1 }, ArtesMermar.posicaoPorto("inglaterra"));
		assertArrayEquals(new int[] { 1, 0 }, ArtesMermar.posicaoPorto("França"));
		assertArrayEquals(new int[] { 1, 1 }, ArtesMermar.posicaoPorto("HOLANDA"));
		assertNull(ArtesMermar.posicaoPorto("DESCONHECIDA"));
		assertNull(ArtesMermar.porto("PIRATA"));
		assertNull(ArtesMermar.porto(2, 0));

		List<BufferedImage> medalhoes = List.of(
				ArtesMermar.porto("ESPANHA"),
				ArtesMermar.porto("INGLATERRA"),
				ArtesMermar.porto("FRANCA"),
				ArtesMermar.porto("HOLANDA"));
		for (BufferedImage medalhao : medalhoes) {
			assertNotNull(medalhao);
			assertEquals(175, medalhao.getWidth());
			assertEquals(90, medalhao.getHeight());
			assertEquals(0, medalhao.getRGB(0, 0) >>> 24, "canto do porto deve ser transparente");
			assertTrue((medalhao.getRGB(87, 45) >>> 24) > 0, "centro do porto deve ser opaco");
			assertTrue(contarOpacos(medalhao) > 5000, "imagem do porto não deve ser vazia");
		}
		for (int i = 0; i < medalhoes.size(); i++) {
			for (int j = i + 1; j < medalhoes.size(); j++) {
				assertTrue(diferentes(medalhoes.get(i), medalhoes.get(j)),
						"nações distintas devem gerar medalhões distintos");
			}
		}
	}

	private static int contarOpacos(BufferedImage imagem) {
		int total = 0;
		for (int y = 0; y < imagem.getHeight(); y++) {
			for (int x = 0; x < imagem.getWidth(); x++) {
				if ((imagem.getRGB(x, y) >>> 24) != 0) {
					total++;
				}
			}
		}
		return total;
	}

	private static boolean diferentes(BufferedImage a, BufferedImage b) {
		if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
			return true;
		}
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					return true;
				}
			}
		}
		return false;
	}
}
