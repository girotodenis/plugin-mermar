package com.dsg.nexusmod.mermar;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Recorta retratos, embarcações, ícones de porto, sprites de NPCs e tokens
 * de carga das folhas de arte do plugin ({@code capitaes.jpeg},
 * {@code barcos.jpeg}, {@code porto.jpeg}, {@code arte_npc.jpeg} e
 * {@code carga.jpeg}). Os recortes são cacheados por posição da grade; se a
 * arte não estiver disponível, os chamadores usam seus desenhos vetoriais de
 * reserva.
 */
final class ArtesMermar {

	private static final Logger LOG = LoggerFactory.getLogger(ArtesMermar.class);

	private static final String RECURSO_CAPITAES = "mermar/arte/capitaes.jpeg";
	private static final String RECURSO_BARCOS = "mermar/arte/barcos.jpeg";
	private static final String RECURSO_NPCS = "mermar/arte/arte_npc.jpeg";
	private static final String RECURSO_PORTOS = "mermar/arte/porto.jpeg";
	private static final String RECURSO_CARGA = "mermar/arte/carga.jpeg";
	private static final String RECURSO_ESPECIAIS = "mermar/arte/especiais.jpeg";
	private static final String RECURSO_PIRATAS = "mermar/arte/piratas.jpeg";

	// capitaes.jpeg: grade 4x4; colunas por nação (Inglaterra/Pirata, Espanha,
	// França, Holanda) e linhas por ordem dos capitães da mesma nação.
	private static final int[] CAP_CENTROS_X = { 108, 324, 540, 756 };
	private static final int[] CAP_CENTROS_Y = { 314, 546, 778, 1010 };
	private static final int CAP_RAIO = 52;

	// barcos.jpeg: linhas por cor (Vermelho, Azul, Amarelo, Verde) e colunas por
	// tipo (Escuna, Caravela, Fragata, Galeão).
	private static final int[][] BARCOS_X = { { 60, 215 }, { 235, 400 }, { 415, 610 }, { 615, 815 } };
	private static final int[][] BARCOS_Y0 = {
			{ 205, 205, 190, 165 },
			{ 450, 450, 425, 405 },
			{ 695, 695, 670, 650 },
			{ 935, 935, 910, 892 } };
	private static final int[] BARCOS_Y1 = { 352, 596, 840, 1083 };
	private static final int COMPONENTE_MINIMO = 40;

	// arte_npc.jpeg: folha 2x3 com os navios NPC; cada célula (x0, y0, x1, y1)
	// exclui títulos, legendas e selos ao redor do sticker. Linhas: Espanha/
	// Inglaterra, França/Holanda, pirata escuna/pirata fragata.
	private static final int[][][] NPC_CELULAS = {
			{ { 60, 165, 430, 433 }, { 465, 165, 822, 468 } },
			{ { 60, 505, 425, 766 }, { 465, 520, 822, 795 } },
			{ { 80, 845, 390, 1093 }, { 390, 840, 822, 1095 } } };
	private static final double NPC_LIMIAR_LUMINANCIA = 140;
	private static final int NPC_LIMIAR_SATURACAO = 55;
	private static final int NPC_COMPONENTE_MINIMO = 300;
	private static final int NPC_DISTANCIA_COMPONENTES = 10;

	// porto.jpeg: grade 2x2 de ilhas portuárias por nacionalidade
	// (Espanha/Inglaterra na linha 0; França/Holanda na linha 1) sobre fundo
	// verde-chave removido no recorte. Cada ícone sai com 175x90 px.
	private static final int PORTO_COLUNAS = 2;
	private static final int PORTO_LINHAS = 2;
	private static final int PORTO_LARGURA = 175;
	private static final int PORTO_ALTURA = 90;

	// carga.jpeg: grade 4x5; as três primeiras linhas são tokens de demanda
	// (Cacau, Algodão, Tabaco, Açúcar / Rum, Madeira, Especiarias, Tecido /
	// Cacau, Açúcar, Comida, Tabaco) e as duas últimas são fichas de
	// modificação de embarcação.
	private static final int[] CARGA_TOKENS_X = { 35, 237, 440, 642 };
	private static final int[] CARGA_TOKENS_Y = { 129, 330, 530 };
	private static final int[] CARGA_MODIFICACAO_Y = { 731, 932 };
	private static final int CARGA_TOKEN_LADO = 187;

	// especiais.jpeg: três medalhões circulares com as armas especiais
	// (Ganchos, Tiro de Corrente, Tiro de Estilhaços).
	private static final int[] ESPECIAIS_CENTROS_X = { 232, 672, 1111 };
	private static final int ESPECIAIS_CENTRO_Y = 381;
	private static final int ESPECIAIS_RAIO = 208;

	/** Cores das embarcações na ordem das linhas de {@code barcos.jpeg}. */
	private static final Color[] CORES_BARCOS = {
			new Color(0xE27D7D), new Color(0x6FC3DF), new Color(0xE0B45C), new Color(0x7DD99A) };

	private static final Map<String, BufferedImage> CACHE_RETRATOS = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_NAVIOS = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_SPRITES_NPC = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_PORTOS = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_TOKENS_CARGA = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_TOKENS_MODIFICACAO = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_ARMAS_ESPECIAIS = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> CACHE_ARTES_CARTA = new ConcurrentHashMap<>();
	private static final java.util.Set<String> ARTES_CARTA_TENTADAS = ConcurrentHashMap.newKeySet();

	private static volatile BufferedImage folhaCapitaes;
	private static volatile boolean folhaCapitaesCarregada;
	private static volatile BufferedImage folhaBarcos;
	private static volatile boolean folhaBarcosCarregada;
	private static volatile BufferedImage folhaNpcs;
	private static volatile boolean folhaNpcsCarregada;
	private static volatile BufferedImage folhaPortos;
	private static volatile boolean folhaPortosCarregada;
	private static volatile BufferedImage folhaCarga;
	private static volatile boolean folhaCargaCarregada;
	private static volatile BufferedImage folhaEspeciais;
	private static volatile boolean folhaEspeciaisCarregada;
	private static volatile BufferedImage folhaPiratas;
	private static volatile boolean folhaPiratasCarregada;

	private ArtesMermar() {
	}

	static BufferedImage retratoCapitao(Catalogo catalogo, String capitaoId, String nome, String nacionalidade) {
		int[] posicao = posicaoRetrato(catalogo, capitaoId, nome, nacionalidade);
		return retratoCapitao(posicao[0], posicao[1]);
	}

	static BufferedImage retratoCapitao(int linha, int coluna) {
		int linhaEfetiva = Math.floorMod(linha, CAP_CENTROS_Y.length);
		int colunaEfetiva = Math.floorMod(coluna, CAP_CENTROS_X.length);
		String chave = linhaEfetiva + ":" + colunaEfetiva;
		BufferedImage cache = CACHE_RETRATOS.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaCapitaes();
		if (folha == null) {
			return null;
		}
		BufferedImage retrato = recortarRetrato(folha, linhaEfetiva, colunaEfetiva);
		CACHE_RETRATOS.put(chave, retrato);
		return retrato;
	}

	static BufferedImage retratoCapitaoPirata(Catalogo catalogo, String capitaoId, String nome,
			String nacionalidade) {
		int[] posicao = posicaoRetrato(catalogo, capitaoId, nome, nacionalidade);
		int linha = Math.floorMod(posicao[0], CAP_CENTROS_Y.length);
		int coluna = Math.floorMod(posicao[1], CAP_CENTROS_X.length);
		String chave = "pirata:" + linha + ":" + coluna;
		BufferedImage cache = CACHE_RETRATOS.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaPiratas();
		if (folha == null) {
			return null;
		}
		BufferedImage retrato = recortarRetrato(folha, linha, coluna);
		CACHE_RETRATOS.put(chave, retrato);
		return retrato;
	}

	static int[] posicaoRetrato(Catalogo catalogo, String capitaoId, String nome, String nacionalidade) {
		String id = capitaoId == null ? "" : capitaoId.trim();
		String nomeNormalizado = normalizar(nome);
		if (catalogo != null) {
			Capitao alvo = null;
			for (Capitao capitao : catalogo.capitaes()) {
				if (!id.isBlank() && capitao.id().equalsIgnoreCase(id)) {
					alvo = capitao;
					break;
				}
			}
			if (alvo == null && !nomeNormalizado.isBlank()) {
				for (Capitao capitao : catalogo.capitaes()) {
					if (normalizar(capitao.nome()).equals(nomeNormalizado)) {
						alvo = capitao;
						break;
					}
				}
			}
			if (alvo != null) {
				int coluna = colunaNacionalidade(alvo.nacionalidade().name());
				int linha = 0;
				for (Capitao capitao : catalogo.capitaes()) {
					if (colunaNacionalidade(capitao.nacionalidade().name()) != coluna) {
						continue;
					}
					if (capitao.id().equalsIgnoreCase(alvo.id())) {
						break;
					}
					linha++;
				}
				return new int[] { linha % CAP_CENTROS_Y.length, coluna };
			}
		}
		int coluna = colunaNacionalidade(nacionalidade);
		int linha = Math.floorMod(numeroId(id) - 1, CAP_CENTROS_Y.length);
		return new int[] { linha, coluna };
	}

	/**
	 * Retorna a ilustração de topo de uma carta do catálogo ({@code evento},
	 * {@code gloria}, {@code carga}, {@code missao}, {@code rumor} ou
	 * {@code barcos}), carregada de {@code cartas_<chave>.jpeg}, ou {@code null}.
	 */
	static BufferedImage arteCarta(String chave) {
		String normalizada = normalizar(chave);
		if (normalizada.isEmpty()) {
			return null;
		}
		if (!ARTES_CARTA_TENTADAS.add(normalizada)) {
			return CACHE_ARTES_CARTA.get(normalizada);
		}
		BufferedImage imagem = carregarFolha("mermar/arte/cartas_" + normalizada + ".jpeg");
		if (imagem != null) {
			CACHE_ARTES_CARTA.put(normalizada, imagem);
		}
		return imagem;
	}

	/** Retorna o token da mercadoria recortado de {@code carga.jpeg}, ou {@code null}. */
	static BufferedImage tokenCarga(String mercadoria) {
		int[] posicao = posicaoTokenCarga(mercadoria);
		return posicao == null ? null : tokenCarga(posicao[0], posicao[1]);
	}

	static BufferedImage tokenCarga(int linha, int coluna) {
		int linhaEfetiva = Math.floorMod(linha, CARGA_TOKENS_Y.length);
		int colunaEfetiva = Math.floorMod(coluna, CARGA_TOKENS_X.length);
		String chave = linhaEfetiva + ":" + colunaEfetiva;
		BufferedImage cache = CACHE_TOKENS_CARGA.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaCarga();
		if (folha == null) {
			return null;
		}
		BufferedImage token = recortarTokenCarga(folha, linhaEfetiva, colunaEfetiva);
		CACHE_TOKENS_CARGA.put(chave, token);
		return token;
	}

	static int[] posicaoTokenCarga(String mercadoria) {
		String chave = normalizar(mercadoria);
		return switch (chave) {
			case "cacau" -> new int[] { 0, 0 };
			case "algodao" -> new int[] { 0, 1 };
			case "tabaco" -> new int[] { 0, 2 };
			case "acucar" -> new int[] { 0, 3 };
			case "rum", "run" -> new int[] { 1, 0 };
			case "madeira" -> new int[] { 1, 1 };
			case "especiarias" -> new int[] { 1, 2 };
			case "tecido", "tecidos" -> new int[] { 1, 3 };
			case "comida" -> new int[] { 2, 2 };
			default -> null;
		};
	}

	/** Retorna a ficha de modificação recortada de {@code carga.jpeg}, ou {@code null}. */
	static BufferedImage tokenModificacao(TipoModificacao tipo) {
		int[] posicao = posicaoTokenModificacao(tipo);
		return posicao == null ? null : tokenModificacao(posicao[0], posicao[1]);
	}

	static int[] posicaoTokenModificacao(TipoModificacao tipo) {
		if (tipo == null) {
			return null;
		}
		return switch (tipo) {
			case DORMITORIOS_EXTRAS -> new int[] { 0, 0 };
			case VELAS_E_AMARRACOES_AVANCADAS -> new int[] { 0, 1 };
			case CASCO_REFORCADO -> new int[] { 0, 2 };
			case PORAO_ESTENDIDO -> new int[] { 0, 3 };
			case PUAS -> new int[] { 1, 0 };
			case ABERTURA_PARA_CANHAO_EXTRA -> new int[] { 1, 1 };
			case CANHOES_GIRATORIOS -> new int[] { 1, 2 };
			case ARMAS_DE_LONGO_ALCANCE -> new int[] { 1, 3 };
		};
	}

	static BufferedImage tokenModificacao(int linha, int coluna) {
		int linhaEfetiva = Math.floorMod(linha, CARGA_MODIFICACAO_Y.length);
		int colunaEfetiva = Math.floorMod(coluna, CARGA_TOKENS_X.length);
		String chave = linhaEfetiva + ":" + colunaEfetiva;
		BufferedImage cache = CACHE_TOKENS_MODIFICACAO.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaCarga();
		if (folha == null) {
			return null;
		}
		BufferedImage token = recortarTokenCarga(folha, CARGA_TOKENS_X[colunaEfetiva],
				CARGA_MODIFICACAO_Y[linhaEfetiva], CARGA_TOKEN_LADO);
		CACHE_TOKENS_MODIFICACAO.put(chave, token);
		return token;
	}

	/** Retorna o medalhão de arma especial recortado de {@code especiais.jpeg}, ou {@code null}. */
	static BufferedImage tokenArmaEspecial(ArmasEspeciais.Tipo tipo) {
		int coluna = colunaArmaEspecial(tipo);
		return coluna < 0 ? null : tokenArmaEspecial(coluna);
	}

	static int colunaArmaEspecial(ArmasEspeciais.Tipo tipo) {
		if (tipo == null) {
			return -1;
		}
		return switch (tipo) {
			case GANCHOS -> 0;
			case TIROS_DE_CORRENTE -> 1;
			case TIROS_DE_ESTILHACOS -> 2;
		};
	}

	static BufferedImage tokenArmaEspecial(int coluna) {
		if (coluna < 0 || coluna >= ESPECIAIS_CENTROS_X.length) {
			return null;
		}
		String chave = String.valueOf(coluna);
		BufferedImage cache = CACHE_ARMAS_ESPECIAIS.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaEspeciais();
		if (folha == null) {
			return null;
		}
		BufferedImage token = recortarArmaEspecial(folha, coluna);
		if (token != null) {
			CACHE_ARMAS_ESPECIAIS.put(chave, token);
		}
		return token;
	}

	/** Retorna o sprite do navio (linha de cor e coluna de tipo) ou {@code null}. */
	static BufferedImage navio(int corJogador, String tipo) {
		int coluna = colunaNavio(tipo);
		if (coluna < 0) {
			return null;
		}
		int cor = Math.floorMod(corJogador, CORES_BARCOS.length);
		String chave = cor + ":" + coluna;
		BufferedImage cache = CACHE_NAVIOS.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaBarcos();
		if (folha == null) {
			return null;
		}
		BufferedImage sprite = recortarNavio(folha, cor, coluna);
		if (sprite != null) {
			CACHE_NAVIOS.put(chave, sprite);
		}
		return sprite;
	}

	static Color corNavio(int corJogador) {
		return CORES_BARCOS[Math.floorMod(corJogador, CORES_BARCOS.length)];
	}

	/** Índice de cor (linha de {@code barcos.jpeg}) do jogador na visão pública. */
	static int corJogador(ObjetoApresentacao visaoPublica, String jogadorId) {
		if (visaoPublica != null && jogadorId != null && !jogadorId.isBlank()) {
			ListaApresentacao jogadores = visaoPublica.getArray("jogadores").orElse(ListaApresentacao.empty());
			for (int i = 0; i < jogadores.size(); i++) {
				ValorApresentacao valor = jogadores.get(i);
				String id = valor instanceof TextoApresentacao texto ? texto.value()
						: valor == null ? "" : String.valueOf(valor.toJavaObject());
				if (jogadorId.equals(id)) {
					return i % CORES_BARCOS.length;
				}
			}
		}
		return Math.floorMod(numeroId(jogadorId) - 1, CORES_BARCOS.length);
	}

	static int colunaNavio(String tipo) {
		String normalizado = normalizar(tipo);
		if (normalizado.contains("escuna")) {
			return 0;
		}
		if (normalizado.contains("caravela")) {
			return 1;
		}
		if (normalizado.contains("fragata")) {
			return 2;
		}
		if (normalizado.contains("galeao")) {
			return 3;
		}
		return -1;
	}

	/** Retorna o sprite do navio NPC (linha e coluna da folha) ou {@code null}. */
	static BufferedImage spriteNpc(String categoria, String nacao, String embarcacao) {
		int[] posicao = posicaoSpriteNpc(categoria, nacao, embarcacao);
		return posicao == null ? null : spriteNpc(posicao[0], posicao[1]);
	}

	static int[] posicaoSpriteNpc(String categoria, String nacao, String embarcacao) {
		String cat = normalizar(categoria);
		String nac = normalizar(nacao).toUpperCase(Locale.ROOT);
		String emb = normalizar(embarcacao);
		if (cat.contains("pirata")) {
			if (emb.contains("escuna") || emb.contains("chalupa")) {
				return new int[] { 2, 0 };
			}
			if (emb.contains("fragata")) {
				return new int[] { 2, 1 };
			}
			return null;
		}
		if (cat.contains("naval")) {
			return switch (nac) {
				case "ESPANHA" -> new int[] { 0, 0 };
				case "INGLATERRA" -> new int[] { 0, 1 };
				case "FRANCA" -> new int[] { 1, 0 };
				case "HOLANDA" -> new int[] { 1, 1 };
				default -> null;
			};
		}
		return null;
	}

	static BufferedImage spriteNpc(int linha, int coluna) {
		if (linha < 0 || linha >= NPC_CELULAS.length || coluna < 0 || coluna >= NPC_CELULAS[linha].length) {
			return null;
		}
		String chave = linha + ":" + coluna;
		BufferedImage cache = CACHE_SPRITES_NPC.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaNpcs();
		if (folha == null) {
			return null;
		}
		BufferedImage sprite = recortarNpc(folha, linha, coluna);
		if (sprite != null) {
			CACHE_SPRITES_NPC.put(chave, sprite);
		}
		return sprite;
	}

	/** Retorna a imagem do porto conforme a nacionalidade (175×90 px), ou {@code null}. */
	static BufferedImage porto(String nacionalidade) {
		int[] posicao = posicaoPorto(nacionalidade);
		return posicao == null ? null : porto(posicao[0], posicao[1]);
	}

	static int[] posicaoPorto(String nacionalidade) {
		String nacao = normalizar(nacionalidade).toUpperCase(Locale.ROOT);
		return switch (nacao) {
			case "ESPANHA" -> new int[] { 0, 0 };
			case "INGLATERRA" -> new int[] { 0, 1 };
			case "FRANCA" -> new int[] { 1, 0 };
			case "HOLANDA" -> new int[] { 1, 1 };
			default -> null;
		};
	}

	static BufferedImage porto(int linha, int coluna) {
		if (linha < 0 || linha >= PORTO_LINHAS || coluna < 0 || coluna >= PORTO_COLUNAS) {
			return null;
		}
		String chave = linha + ":" + coluna;
		BufferedImage cache = CACHE_PORTOS.get(chave);
		if (cache != null) {
			return cache;
		}
		BufferedImage folha = obterFolhaPortos();
		if (folha == null) {
			return null;
		}
		BufferedImage sprite = recortarPorto(folha, linha, coluna);
		if (sprite != null) {
			CACHE_PORTOS.put(chave, sprite);
		}
		return sprite;
	}

	private static int colunaNacionalidade(String nacionalidade) {
		String normalizado = normalizar(nacionalidade).toUpperCase(Locale.ROOT);
		return switch (normalizado) {
			case "INGLATERRA", "PIRATA" -> 0;
			case "ESPANHA" -> 1;
			case "FRANCA" -> 2;
			case "HOLANDA" -> 3;
			default -> 0;
		};
	}

	private static BufferedImage recortarRetrato(BufferedImage folha, int linha, int coluna) {
		int cx = CAP_CENTROS_X[coluna];
		int cy = CAP_CENTROS_Y[linha];
		int r = CAP_RAIO;
		int tamanho = r * 2;
		BufferedImage retrato = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < tamanho; y++) {
			for (int x = 0; x < tamanho; x++) {
				double dx = x + 0.5 - r;
				double dy = y + 0.5 - r;
				double distancia = Math.sqrt(dx * dx + dy * dy);
				if (distancia > r + 0.5) {
					continue;
				}
				double alpha = distancia <= r - 0.5 ? 255.0 : (r + 0.5 - distancia) * 255.0;
				int a = (int) Math.round(Math.max(0, Math.min(255, alpha)));
				int px = Math.max(0, Math.min(folha.getWidth() - 1, cx - r + x));
				int py = Math.max(0, Math.min(folha.getHeight() - 1, cy - r + y));
				int rgb = folha.getRGB(px, py) & 0xFFFFFF;
				retrato.setRGB(x, y, (a << 24) | rgb);
			}
		}
		return retrato;
	}

	private static BufferedImage recortarNavio(BufferedImage folha, int cor, int coluna) {
		int x0 = BARCOS_X[coluna][0];
		int x1 = BARCOS_X[coluna][1];
		int y0 = BARCOS_Y0[cor][coluna];
		int y1 = BARCOS_Y1[cor];
		int largura = x1 - x0;
		int altura = y1 - y0;
		if (largura <= 0 || altura <= 0) {
			return null;
		}
		int[] pixels = folha.getRGB(x0, y0, largura, altura, null, 0, largura);
		boolean[] mascara = new boolean[pixels.length];
		for (int i = 0; i < pixels.length; i++) {
			int rgb = pixels[i];
			int r = (rgb >> 16) & 0xFF;
			int g = (rgb >> 8) & 0xFF;
			int b = rgb & 0xFF;
			int maximo = Math.max(r, Math.max(g, b));
			int minimo = Math.min(r, Math.min(g, b));
			mascara[i] = ((maximo - minimo) > 55 && maximo > 70) || minimo < 120;
		}
		boolean[] manter = new boolean[pixels.length];
		boolean[] visitado = new boolean[pixels.length];
		int[] fila = new int[pixels.length];
		for (int inicio = 0; inicio < mascara.length; inicio++) {
			if (!mascara[inicio] || visitado[inicio]) {
				continue;
			}
			int cabeca = 0;
			int cauda = 0;
			fila[cauda++] = inicio;
			visitado[inicio] = true;
			while (cabeca < cauda) {
				int atual = fila[cabeca++];
				int y = atual / largura;
				int x = atual % largura;
				if (x > 0) {
					int vizinho = atual - 1;
					if (mascara[vizinho] && !visitado[vizinho]) {
						visitado[vizinho] = true;
						fila[cauda++] = vizinho;
					}
				}
				if (x < largura - 1) {
					int vizinho = atual + 1;
					if (mascara[vizinho] && !visitado[vizinho]) {
						visitado[vizinho] = true;
						fila[cauda++] = vizinho;
					}
				}
				if (y > 0) {
					int vizinho = atual - largura;
					if (mascara[vizinho] && !visitado[vizinho]) {
						visitado[vizinho] = true;
						fila[cauda++] = vizinho;
					}
				}
				if (y < altura - 1) {
					int vizinho = atual + largura;
					if (mascara[vizinho] && !visitado[vizinho]) {
						visitado[vizinho] = true;
						fila[cauda++] = vizinho;
					}
				}
			}
			if (cauda >= COMPONENTE_MINIMO) {
				for (int k = 0; k < cauda; k++) {
					manter[fila[k]] = true;
				}
			}
		}
		int minX = largura;
		int minY = altura;
		int maxX = -1;
		int maxY = -1;
		for (int i = 0; i < manter.length; i++) {
			if (!manter[i]) {
				continue;
			}
			int y = i / largura;
			int x = i % largura;
			if (x < minX) {
				minX = x;
			}
			if (x > maxX) {
				maxX = x;
			}
			if (y < minY) {
				minY = y;
			}
			if (y > maxY) {
				maxY = y;
			}
		}
		if (maxX < minX || maxY < minY) {
			return null;
		}
		int larguraSprite = maxX - minX + 1;
		int alturaSprite = maxY - minY + 1;
		BufferedImage sprite = new BufferedImage(larguraSprite, alturaSprite, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < alturaSprite; y++) {
			for (int x = 0; x < larguraSprite; x++) {
				int indice = (y + minY) * largura + (x + minX);
				if (manter[indice]) {
					sprite.setRGB(x, y, 0xFF000000 | (pixels[indice] & 0xFFFFFF));
				}
			}
		}
		return sprite;
	}

	private static BufferedImage recortarNpc(BufferedImage folha, int linha, int coluna) {
		int[] celula = NPC_CELULAS[linha][coluna];
		int x0 = Math.max(0, Math.min(folha.getWidth() - 1, celula[0]));
		int y0 = Math.max(0, Math.min(folha.getHeight() - 1, celula[1]));
		int x1 = Math.max(x0 + 1, Math.min(folha.getWidth(), celula[2]));
		int y1 = Math.max(y0 + 1, Math.min(folha.getHeight(), celula[3]));
		int largura = x1 - x0;
		int altura = y1 - y0;
		if (largura <= 0 || altura <= 0) {
			return null;
		}
		int[] pixels = folha.getRGB(x0, y0, largura, altura, null, 0, largura);
		boolean[] tinta = new boolean[pixels.length];
		for (int i = 0; i < pixels.length; i++) {
			int rgb = pixels[i];
			int r = (rgb >> 16) & 0xFF;
			int g = (rgb >> 8) & 0xFF;
			int b = rgb & 0xFF;
			int maximo = Math.max(r, Math.max(g, b));
			int minimo = Math.min(r, Math.min(g, b));
			double luminancia = 0.3 * r + 0.59 * g + 0.11 * b;
			tinta[i] = luminancia < NPC_LIMIAR_LUMINANCIA
					|| (maximo - minimo > NPC_LIMIAR_SATURACAO && maximo > 70);
		}
		boolean[] selado = new boolean[pixels.length];
		for (int y = 0; y < altura; y++) {
			for (int x = 0; x < largura; x++) {
				if (!tinta[y * largura + x]) {
					continue;
				}
				for (int dy = -1; dy <= 1; dy++) {
					for (int dx = -1; dx <= 1; dx++) {
						int nx = x + dx;
						int ny = y + dy;
						if (nx >= 0 && nx < largura && ny >= 0 && ny < altura) {
							selado[ny * largura + nx] = true;
						}
					}
				}
			}
		}
		boolean[] fundo = new boolean[pixels.length];
		int[] fila = new int[pixels.length];
		int cabeca = 0;
		int cauda = 0;
		for (int x = 0; x < largura; x++) {
			int inferior = (altura - 1) * largura + x;
			if (!selado[x] && !fundo[x]) {
				fundo[x] = true;
				fila[cauda++] = x;
			}
			if (!selado[inferior] && !fundo[inferior]) {
				fundo[inferior] = true;
				fila[cauda++] = inferior;
			}
		}
		for (int y = 0; y < altura; y++) {
			int esquerdo = y * largura;
			int direito = esquerdo + largura - 1;
			if (!selado[esquerdo] && !fundo[esquerdo]) {
				fundo[esquerdo] = true;
				fila[cauda++] = esquerdo;
			}
			if (!selado[direito] && !fundo[direito]) {
				fundo[direito] = true;
				fila[cauda++] = direito;
			}
		}
		while (cabeca < cauda) {
			int atual = fila[cabeca++];
			int y = atual / largura;
			int x = atual % largura;
			if (x > 0) {
				int vizinho = atual - 1;
				if (!selado[vizinho] && !fundo[vizinho]) {
					fundo[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (x < largura - 1) {
				int vizinho = atual + 1;
				if (!selado[vizinho] && !fundo[vizinho]) {
					fundo[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (y > 0) {
				int vizinho = atual - largura;
				if (!selado[vizinho] && !fundo[vizinho]) {
					fundo[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (y < altura - 1) {
				int vizinho = atual + largura;
				if (!selado[vizinho] && !fundo[vizinho]) {
					fundo[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
		}
		int tamanho = pixels.length;
		boolean[] mantido = new boolean[tamanho];
		for (int i = 0; i < tamanho; i++) {
			mantido[i] = !fundo[i];
		}
		boolean[] visitado = new boolean[tamanho];
		int inicioPrincipal = -1;
		int maiorTamanho = 0;
		for (int inicio = 0; inicio < tamanho; inicio++) {
			if (!mantido[inicio] || visitado[inicio]) {
				continue;
			}
			int quantidade = buscarComponente(inicio, mantido, visitado, fila, largura, altura);
			if (quantidade > maiorTamanho) {
				maiorTamanho = quantidade;
				inicioPrincipal = inicio;
			}
		}
		if (inicioPrincipal < 0) {
			return null;
		}
		boolean[] selecionado = new boolean[tamanho];
		buscarComponente(inicioPrincipal, mantido, selecionado, fila, largura, altura);
		int[] distancia = new int[tamanho];
		for (int i = 0; i < tamanho; i++) {
			distancia[i] = Integer.MAX_VALUE;
		}
		cabeca = 0;
		cauda = 0;
		for (int i = 0; i < tamanho; i++) {
			if (selecionado[i]) {
				distancia[i] = 0;
				fila[cauda++] = i;
			}
		}
		while (cabeca < cauda) {
			int atual = fila[cabeca++];
			int distanciaAtual = distancia[atual];
			if (distanciaAtual >= NPC_DISTANCIA_COMPONENTES) {
				continue;
			}
			int y = atual / largura;
			int x = atual % largura;
			if (x > 0) {
				int vizinho = atual - 1;
				if (distancia[vizinho] == Integer.MAX_VALUE) {
					distancia[vizinho] = distanciaAtual + 1;
					fila[cauda++] = vizinho;
				}
			}
			if (x < largura - 1) {
				int vizinho = atual + 1;
				if (distancia[vizinho] == Integer.MAX_VALUE) {
					distancia[vizinho] = distanciaAtual + 1;
					fila[cauda++] = vizinho;
				}
			}
			if (y > 0) {
				int vizinho = atual - largura;
				if (distancia[vizinho] == Integer.MAX_VALUE) {
					distancia[vizinho] = distanciaAtual + 1;
					fila[cauda++] = vizinho;
				}
			}
			if (y < altura - 1) {
				int vizinho = atual + largura;
				if (distancia[vizinho] == Integer.MAX_VALUE) {
					distancia[vizinho] = distanciaAtual + 1;
					fila[cauda++] = vizinho;
				}
			}
		}
		boolean[] visitadoComponentes = new boolean[tamanho];
		for (int i = 0; i < tamanho; i++) {
			visitadoComponentes[i] = selecionado[i];
		}
		for (int inicio = 0; inicio < tamanho; inicio++) {
			if (!mantido[inicio] || visitadoComponentes[inicio]) {
				continue;
			}
			int quantidade = buscarComponente(inicio, mantido, visitadoComponentes, fila, largura, altura);
			if (quantidade < NPC_COMPONENTE_MINIMO) {
				continue;
			}
			int menorDistancia = Integer.MAX_VALUE;
			for (int k = 0; k < quantidade; k++) {
				menorDistancia = Math.min(menorDistancia, distancia[fila[k]]);
			}
			if (menorDistancia <= NPC_DISTANCIA_COMPONENTES) {
				for (int k = 0; k < quantidade; k++) {
					selecionado[fila[k]] = true;
				}
			}
		}
		int minX = largura;
		int minY = altura;
		int maxX = -1;
		int maxY = -1;
		for (int i = 0; i < tamanho; i++) {
			if (!selecionado[i]) {
				continue;
			}
			int y = i / largura;
			int x = i % largura;
			if (x < minX) {
				minX = x;
			}
			if (x > maxX) {
				maxX = x;
			}
			if (y < minY) {
				minY = y;
			}
			if (y > maxY) {
				maxY = y;
			}
		}
		if (maxX < minX || maxY < minY) {
			return null;
		}
		int larguraSprite = maxX - minX + 1;
		int alturaSprite = maxY - minY + 1;
		BufferedImage sprite = new BufferedImage(larguraSprite, alturaSprite, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < alturaSprite; y++) {
			for (int x = 0; x < larguraSprite; x++) {
				int indice = (y + minY) * largura + (x + minX);
				if (selecionado[indice]) {
					sprite.setRGB(x, y, 0xFF000000 | (pixels[indice] & 0xFFFFFF));
				}
			}
		}
		return sprite;
	}

	private static int buscarComponente(int inicio, boolean[] permitido, boolean[] visitado, int[] fila,
			int largura, int altura) {
		int cabeca = 0;
		int cauda = 0;
		fila[cauda++] = inicio;
		visitado[inicio] = true;
		while (cabeca < cauda) {
			int atual = fila[cabeca++];
			int y = atual / largura;
			int x = atual % largura;
			if (x > 0) {
				int vizinho = atual - 1;
				if (permitido[vizinho] && !visitado[vizinho]) {
					visitado[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (x < largura - 1) {
				int vizinho = atual + 1;
				if (permitido[vizinho] && !visitado[vizinho]) {
					visitado[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (y > 0) {
				int vizinho = atual - largura;
				if (permitido[vizinho] && !visitado[vizinho]) {
					visitado[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
			if (y < altura - 1) {
				int vizinho = atual + largura;
				if (permitido[vizinho] && !visitado[vizinho]) {
					visitado[vizinho] = true;
					fila[cauda++] = vizinho;
				}
			}
		}
		return cauda;
	}

	private static BufferedImage recortarPorto(BufferedImage folha, int linha, int coluna) {
		int celulaLargura = folha.getWidth() / PORTO_COLUNAS;
		int celulaAltura = folha.getHeight() / PORTO_LINHAS;
		int x0 = coluna * celulaLargura;
		int y0 = linha * celulaAltura;
		int largura = Math.min(celulaLargura, folha.getWidth() - x0);
		int altura = Math.min(celulaAltura, folha.getHeight() - y0);
		if (largura <= 0 || altura <= 0) {
			return null;
		}
		int[] pixels = folha.getRGB(x0, y0, largura, altura, null, 0, largura);
		int[] fila = new int[pixels.length];
		boolean[] mantido = new boolean[pixels.length];
		for (int i = 0; i < pixels.length; i++) {
			mantido[i] = !verdeChave(pixels[i]);
		}
		boolean[] visitado = new boolean[pixels.length];
		boolean[] selecionado = new boolean[pixels.length];
		int maiorTamanho = 0;
		for (int inicio = 0; inicio < pixels.length; inicio++) {
			if (!mantido[inicio] || visitado[inicio]) {
				continue;
			}
			int quantidade = buscarComponente(inicio, mantido, visitado, fila, largura, altura);
			if (quantidade > maiorTamanho) {
				maiorTamanho = quantidade;
				java.util.Arrays.fill(selecionado, false);
				for (int k = 0; k < quantidade; k++) {
					selecionado[fila[k]] = true;
				}
			}
		}
		int minX = largura;
		int minY = altura;
		int maxX = -1;
		int maxY = -1;
		for (int i = 0; i < pixels.length; i++) {
			if (!selecionado[i]) {
				continue;
			}
			int x = i % largura;
			int y = i / largura;
			if (x < minX) {
				minX = x;
			}
			if (x > maxX) {
				maxX = x;
			}
			if (y < minY) {
				minY = y;
			}
			if (y > maxY) {
				maxY = y;
			}
		}
		if (maxX < minX || maxY < minY) {
			return null;
		}
		BufferedImage recorte = new BufferedImage(maxX - minX + 1, maxY - minY + 1,
				BufferedImage.TYPE_INT_ARGB);
		for (int y = minY; y <= maxY; y++) {
			for (int x = minX; x <= maxX; x++) {
				int indice = y * largura + x;
				if (selecionado[indice]) {
					recorte.setRGB(x - minX, y - minY, 0xFF000000 | (pixels[indice] & 0xFFFFFF));
				}
			}
		}
		return ajustarParaCaixa(recorte, PORTO_LARGURA, PORTO_ALTURA);
	}

	private static boolean verdeChave(int rgb) {
		int r = (rgb >> 16) & 0xFF;
		int g = (rgb >> 8) & 0xFF;
		int b = rgb & 0xFF;
		return g > 120 && g > r * 1.5 && g > b * 1.5;
	}

	private static BufferedImage ajustarParaCaixa(BufferedImage origem, int largura, int altura) {
		BufferedImage destino = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = destino.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
					RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
			double escala = Math.min(largura / (double) origem.getWidth(), altura / (double) origem.getHeight());
			int larguraDestino = (int) Math.round(origem.getWidth() * escala);
			int alturaDestino = (int) Math.round(origem.getHeight() * escala);
			g.drawImage(origem, (largura - larguraDestino) / 2, (altura - alturaDestino) / 2,
					larguraDestino, alturaDestino, null);
		} finally {
			g.dispose();
		}
		return destino;
	}

	private static BufferedImage obterFolhaCapitaes() {
		if (!folhaCapitaesCarregada) {
			folhaCapitaes = carregarFolha(RECURSO_CAPITAES);
			folhaCapitaesCarregada = true;
		}
		return folhaCapitaes;
	}

	private static BufferedImage obterFolhaBarcos() {
		if (!folhaBarcosCarregada) {
			folhaBarcos = carregarFolha(RECURSO_BARCOS);
			folhaBarcosCarregada = true;
		}
		return folhaBarcos;
	}

	private static BufferedImage obterFolhaNpcs() {
		if (!folhaNpcsCarregada) {
			folhaNpcs = carregarFolha(RECURSO_NPCS);
			folhaNpcsCarregada = true;
		}
		return folhaNpcs;
	}

	private static BufferedImage obterFolhaPortos() {
		if (!folhaPortosCarregada) {
			folhaPortos = carregarFolha(RECURSO_PORTOS);
			folhaPortosCarregada = true;
		}
		return folhaPortos;
	}

	private static BufferedImage obterFolhaCarga() {
		if (!folhaCargaCarregada) {
			folhaCarga = carregarFolha(RECURSO_CARGA);
			folhaCargaCarregada = true;
		}
		return folhaCarga;
	}

	private static BufferedImage obterFolhaEspeciais() {
		if (!folhaEspeciaisCarregada) {
			folhaEspeciais = carregarFolha(RECURSO_ESPECIAIS);
			folhaEspeciaisCarregada = true;
		}
		return folhaEspeciais;
	}

	private static BufferedImage obterFolhaPiratas() {
		if (!folhaPiratasCarregada) {
			folhaPiratas = carregarFolha(RECURSO_PIRATAS);
			folhaPiratasCarregada = true;
		}
		return folhaPiratas;
	}

	private static BufferedImage recortarTokenCarga(BufferedImage folha, int linha, int coluna) {
		return recortarTokenCarga(folha, CARGA_TOKENS_X[coluna], CARGA_TOKENS_Y[linha], CARGA_TOKEN_LADO);
	}

	private static BufferedImage recortarArmaEspecial(BufferedImage folha, int coluna) {
		int cx = ESPECIAIS_CENTROS_X[coluna];
		int cy = ESPECIAIS_CENTRO_Y;
		int r = ESPECIAIS_RAIO;
		int lado = r * 2;
		BufferedImage token = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < lado; y++) {
			for (int x = 0; x < lado; x++) {
				double dx = x + 0.5 - r;
				double dy = y + 0.5 - r;
				double distancia = Math.sqrt(dx * dx + dy * dy);
				if (distancia > r + 0.5) {
					continue;
				}
				double alpha = distancia <= r - 0.5 ? 255.0 : (r + 0.5 - distancia) * 255.0;
				int a = (int) Math.round(Math.max(0, Math.min(255, alpha)));
				int px = Math.max(0, Math.min(folha.getWidth() - 1, cx - r + x));
				int py = Math.max(0, Math.min(folha.getHeight() - 1, cy - r + y));
				int rgb = folha.getRGB(px, py) & 0xFFFFFF;
				token.setRGB(x, y, (a << 24) | rgb);
			}
		}
		return token;
	}

	private static BufferedImage recortarTokenCarga(BufferedImage folha, int x0, int y0, int lado) {
		double raio = lado / 2.0;
		BufferedImage token = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < lado; y++) {
			for (int x = 0; x < lado; x++) {
				double dx = x + 0.5 - raio;
				double dy = y + 0.5 - raio;
				double distancia = Math.sqrt(dx * dx + dy * dy);
				if (distancia > raio - 0.5) {
					continue;
				}
				double alpha = distancia <= raio - 1.5 ? 255.0 : Math.max(0, (raio - 0.5 - distancia) * 255.0);
				int a = (int) Math.round(Math.min(255, alpha));
				int px = Math.max(0, Math.min(folha.getWidth() - 1, x0 + x));
				int py = Math.max(0, Math.min(folha.getHeight() - 1, y0 + y));
				int rgb = folha.getRGB(px, py) & 0xFFFFFF;
				token.setRGB(x, y, (a << 24) | rgb);
			}
		}
		return token;
	}

	private static BufferedImage carregarFolha(String recurso) {
		try (InputStream entrada = ArtesMermar.class.getClassLoader().getResourceAsStream(recurso)) {
			if (entrada != null) {
				return ImageIO.read(entrada);
			}
		} catch (IOException e) {
			LOG.debug("Arte indisponível: {}", recurso, e);
		}
		return null;
	}

	private static int numeroId(String id) {
		if (id == null) {
			return 1;
		}
		int valor = 0;
		boolean achou = false;
		for (int i = 0; i < id.length(); i++) {
			char caractere = id.charAt(i);
			if (Character.isDigit(caractere)) {
				valor = valor * 10 + (caractere - '0');
				achou = true;
			}
		}
		return achou ? Math.max(1, valor) : 1;
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}
}
