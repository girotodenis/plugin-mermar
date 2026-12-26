package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CapitaesPanelTest {

	private static ObjetoApresentacao sala(String... idsNomes) {
		List<ValorApresentacao> participantes = new ArrayList<>();
		for (int i = 0; i + 1 < idsNomes.length; i += 2) {
			participantes.add(ObjetoApresentacao.builder()
					.put("id", idsNomes[i])
					.put("nome", idsNomes[i + 1])
					.build());
		}
		return ObjetoApresentacao.builder()
				.put("participantes", ListaApresentacao.of(participantes.toArray(ValorApresentacao[]::new)))
				.build();
	}

	private static ObjetoApresentacao capitaesPublicos(String jogador1, String capitao1, String jogador2, String capitao2) {
		return ObjetoApresentacao.builder()
				.put(jogador1, ObjetoApresentacao.builder().put("id", capitao1).build())
				.put(jogador2, ObjetoApresentacao.builder().put("id", capitao2).build())
				.build();
	}

	private static ObjetoApresentacao partidaRevelada(String estado, ObjetoApresentacao sala, ObjetoApresentacao capitaes) {
		return ObjetoApresentacao.builder()
				.put("estado", estado)
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("sala", sala)
				.put("visaoPublica", ObjetoApresentacao.builder()
						.put("estado", estado)
						.putStrings("jogadores", List.of("J1", "J2"))
						.build())
				.put("preparacao", ObjetoApresentacao.builder()
						.put("publica", ObjetoApresentacao.builder()
								.put("revelada", true)
								.put("capitaes", capitaes)
								.build())
						.build())
				.build();
	}

	private static List<String> ordemEsperadaComAtivosPrimeiro(Catalogo catalogo, String... ativos) {
		List<String> ordem = new ArrayList<>(List.of(ativos));
		for (Capitao capitao : catalogo.capitaes()) {
			if (!ordem.contains(capitao.id())) {
				ordem.add(capitao.id());
			}
		}
		return ordem;
	}

	@Test
	void semPartidaExibeTodosOsCartoesNaOrdemDoCatalogo() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);

		assertEquals(catalogo.capitaes().size(), painel.totalCartoes());
		assertEquals(catalogo.capitaes().stream().map(Capitao::id).toList(), painel.ordemCartoes());
		for (Capitao capitao : catalogo.capitaes()) {
			assertFalse(painel.estaEmJogo(capitao.id()));
			assertFalse(painel.estaEsmaecido(capitao.id()));
			assertEquals("", painel.jogadorDoCapitao(capitao.id()));
		}
		assertTrue(painel.textoResumo().contains("nenhuma partida ativa"));
	}

	@Test
	void partidaAtivaColocaCapitaesEmJogoPrimeiroComNomeDoJogadorEEsmaeceOsDemais() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		ObjetoApresentacao payload = partidaRevelada("EM_ANDAMENTO", sala("J1", "Ana", "J2", "Bruno"),
				capitaesPublicos("J1", "CAP-05", "J2", "CAP-02"));

		painel.atualizar(payload, null, "J1", "Ana");

		assertEquals(ordemEsperadaComAtivosPrimeiro(catalogo, "CAP-05", "CAP-02"), painel.ordemCartoes());
		assertTrue(painel.estaEmJogo("CAP-05"));
		assertTrue(painel.estaEmJogo("CAP-02"));
		assertFalse(painel.estaEsmaecido("CAP-05"));
		assertFalse(painel.estaEsmaecido("CAP-02"));
		assertEquals("Ana", painel.jogadorDoCapitao("CAP-05"));
		assertEquals("Bruno", painel.jogadorDoCapitao("CAP-02"));
		assertFalse(painel.estaEmJogo("CAP-01"));
		assertTrue(painel.estaEsmaecido("CAP-01"));
		assertTrue(painel.textoResumo().contains("2 capitães em jogo"));
	}

	@Test
	void capitaesEmJogoExibemPiratariaENacoesQueOsCacam() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		ObjetoApresentacao payload = comRecompensasPublicas(
				partidaRevelada("EM_ANDAMENTO", sala("J1", "Ana", "J2", "Bruno"),
						capitaesPublicos("J1", "CAP-05", "J2", "CAP-02")),
				"J1", "ESPANHA=2", "INGLATERRA=1");

		painel.atualizar(payload, null, "J1", "Ana");

		assertEquals("Pirata", painel.situacaoPirataDoCapitao("CAP-05"));
		assertEquals("Espanha (nível 2), Inglaterra (nível 1)", painel.cacadoPorDoCapitao("CAP-05"));
		assertEquals("Não pirata", painel.situacaoPirataDoCapitao("CAP-02"));
		assertEquals("nenhuma nação", painel.cacadoPorDoCapitao("CAP-02"));
		assertEquals("", painel.situacaoPirataDoCapitao("CAP-01"));
	}

	private static ObjetoApresentacao comRecompensasPublicas(ObjetoApresentacao payload, String jogadorId, String... linhas) {
		ObjetoApresentacao base = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao.Builder publica = ObjetoApresentacao.builder();
		for (String chave : base.keys()) {
			publica.put(chave, base.get(chave));
		}
		publica.put("trilhaRecompensas", ObjetoApresentacao.builder()
				.put("porJogador", ObjetoApresentacao.builder()
						.putStrings(jogadorId, List.of(linhas))
						.build())
				.build());
		ObjetoApresentacao.Builder total = ObjetoApresentacao.builder();
		for (String chave : payload.keys()) {
			total.put(chave, payload.get(chave));
		}
		total.put("visaoPublica", publica.build());
		return total.build();
	}

	@Test
	void capitaoPrivadoEmPreparacaoSecretaAparecePrimeiroSemRevelarOsDemais() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		ObjetoApresentacao payload = ObjetoApresentacao.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("visaoPublica", ObjetoApresentacao.builder().putStrings("jogadores", List.of("J1", "J2")).build())
				.put("visaoPrivada", ObjetoApresentacao.builder()
						.put("jogador", "J1")
						.put("recursos", ObjetoApresentacao.builder()
								.put("capitao", ObjetoApresentacao.builder().put("id", "CAP-07").build())
								.build())
						.build())
				.put("sala", sala("J1", "Ana", "J2", "Bruno"))
				.build();

		painel.atualizar(payload, null, "J1", "Ana");

		assertEquals(ordemEsperadaComAtivosPrimeiro(catalogo, "CAP-07"), painel.ordemCartoes());
		assertTrue(painel.estaEmJogo("CAP-07"));
		assertEquals("Ana", painel.jogadorDoCapitao("CAP-07"));
		assertFalse(painel.estaEmJogo("CAP-05"));
		assertTrue(painel.estaEsmaecido("CAP-05"));
	}

	@Test
	void partidaEncerradaVoltaParaOrdemDoCatalogoSemEsmaecer() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		ObjetoApresentacao payload = partidaRevelada("ENCERRADA", sala("J1", "Ana", "J2", "Bruno"),
				capitaesPublicos("J1", "CAP-05", "J2", "CAP-02"));

		painel.atualizar(payload, null, "J1", "Ana");

		assertEquals(catalogo.capitaes().stream().map(Capitao::id).toList(), painel.ordemCartoes());
		assertFalse(painel.estaEmJogo("CAP-05"));
		assertFalse(painel.estaEsmaecido("CAP-01"));
		assertTrue(painel.textoResumo().contains("nenhuma partida ativa"));
	}

	@Test
	void usaNaviosDaVisaoPublicaQuandoNaoHaPreparacao() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		ObjetoApresentacao payload = ObjetoApresentacao.builder()
				.put("estado", "EM_ANDAMENTO")
				.putStrings("jogadores", List.of("J1", "J2"))
				.put("visaoPublica", ObjetoApresentacao.builder()
						.putStrings("jogadores", List.of("J1", "J2"))
						.put("navios", ListaApresentacao.of(ObjetoApresentacao.builder()
								.put("jogador", "J1")
								.put("capitao", ObjetoApresentacao.builder().put("id", "CAP-01").build())
								.build()))
						.build())
				.build();

		painel.atualizar(payload, sala("J1", "Ana", "J2", "Bruno"), "J1", "Ana");

		assertEquals(ordemEsperadaComAtivosPrimeiro(catalogo, "CAP-01"), painel.ordemCartoes());
		assertTrue(painel.estaEmJogo("CAP-01"));
		assertEquals("Ana", painel.jogadorDoCapitao("CAP-01"));
		assertTrue(painel.estaEsmaecido("CAP-02"));
	}

	@Test
	void cartoesIndicamHabilidadesProvisoriasAplicadas() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);

		for (Capitao capitao : catalogo.capitaes()) {
			assertEquals("Provisória aplicada", painel.statusHabilidadeDoCapitao(capitao.id()),
					capitao.id());
		}
	}

	@Test
	void pintaOsCartoesEmJogoEEsmaecidosSemErro() {
		Catalogo catalogo = CatalogoXml.carregar();
		CapitaesPanel painel = new CapitaesPanel(catalogo);
		painel.atualizar(partidaRevelada("EM_ANDAMENTO", sala("J1", "Ana", "J2", "Bruno"),
				capitaesPublicos("J1", "CAP-05", "J2", "CAP-02")), null, "J1", "Ana");
		painel.setSize(1100, 1400);
		painel.doLayout();

		BufferedImage imagem = new BufferedImage(1100, 1400, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = imagem.createGraphics();
		try {
			painel.paint(g2);
		} finally {
			g2.dispose();
		}
		assertTrue(contarPixelsNaoTransparentes(imagem) > 1000);
	}

	private static int contarPixelsNaoTransparentes(BufferedImage imagem) {
		int total = 0;
		for (int y = 0; y < imagem.getHeight(); y += 4) {
			for (int x = 0; x < imagem.getWidth(); x += 4) {
				if ((imagem.getRGB(x, y) >>> 24) != 0) {
					total++;
				}
			}
		}
		return total;
	}
}
