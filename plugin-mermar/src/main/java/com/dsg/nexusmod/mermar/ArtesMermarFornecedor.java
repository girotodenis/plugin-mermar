package com.dsg.nexusmod.mermar;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Adaptador de {@link ArtesMermar} para a view isométrica. Carrega as artes
 * definitivas de {@code mermar/isometrico/} pelo classloader do plugin e
 * devolve {@link Optional#empty()} quando o recurso não existe, permitindo que
 * o chamador aplique fallback ou desenhe placeholder. Para embarcações de
 * jogador, usa o kit Corsários quando presente nos recursos e, na ausência
 * dele, os sprites clássicos já empacotados em {@code mermar/arte/barcos.jpeg}.
 */
final class ArtesMermarFornecedor implements FornecedorArtes {

	private static final Logger LOG = LoggerFactory.getLogger(ArtesMermarFornecedor.class);
	private static final String RECURSO_MAPA_BASE = "mermar/isometrico/mapa_base_iso_2560x1440.png";
	private static final String DIRETORIO_PORTOS = "mermar/isometrico/portos/";
	private static final String DIRETORIO_NPC = "mermar/isometrico/sprites/npc/";
	private static final String DIRETORIO_MERCANTES = "mermar/isometrico/mercantes/";
	private static final String[] DIRETORIOS_EMBARCACAO = {
			"mermar/isometrico/sprites/corsarios/",
			"mermar/isometrico/sprites/embarcacoes/",
			"mermar/isometrico/sprites/" };
	private static final String[] DIRECOES = { "N", "NE", "E", "SE", "S", "SW", "W", "NW" };
	private static final String[] DIRECOES_NPC = { "NE", "NE", "SE", "SE", "SW", "SW", "NW", "NW" };

	private final ClassLoader classLoader;
	private final Map<String, Optional<Image>> cache = new ConcurrentHashMap<>();

	ArtesMermarFornecedor() {
		this(ArtesMermarFornecedor.class.getClassLoader());
	}

	ArtesMermarFornecedor(ClassLoader classLoader) {
		this.classLoader = classLoader == null ? ArtesMermarFornecedor.class.getClassLoader() : classLoader;
	}

	@Override
	public Optional<Image> imagem(String chave) {
		if (chave == null || chave.isBlank()) {
			return Optional.empty();
		}
		if (CHAVE_MAPA_BASE.equalsIgnoreCase(chave.trim())) {
			return carregar(RECURSO_MAPA_BASE);
		}
		return Optional.empty();
	}

	@Override
	public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		if (tipo == TipoNavio.DESCONHECIDO) {
			return Optional.empty();
		}
		int direcaoNormalizada = Math.floorMod(direcao, DIRECOES.length);
		String arquivo = "ship_" + nomeTipo(tipo) + "_corsarios_" + DIRECOES[direcaoNormalizada] + ".png";
		for (String diretorio : DIRETORIOS_EMBARCACAO) {
			Optional<Image> sprite = carregar(diretorio + arquivo);
			if (sprite.isPresent()) {
				return sprite;
			}
		}
		BufferedImage legado = ArtesMermar.navio(corNacao(nacao), nomeTipo(tipo));
		return legado == null ? Optional.empty() : Optional.of(legado);
	}

	@Override
	public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		if (tipo == TipoNavio.DESCONHECIDO) {
			return Optional.empty();
		}
		int direcaoNormalizada = Math.floorMod(direcao, DIRECOES.length);
		String arquivo = "ship_" + nomeTipo(tipo) + "_corsarios_" + DIRECOES[direcaoNormalizada] + ".png";
		for (String diretorio : DIRETORIOS_EMBARCACAO) {
			Optional<Image> sprite = carregar(diretorio + arquivo);
			if (sprite.isPresent()) {
				return sprite;
			}
		}
		BufferedImage legado = ArtesMermar.navio(0, nomeTipo(tipo));
		return legado == null ? Optional.empty() : Optional.of(legado);
	}

	@Override
	public Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
		Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
		if (tipo == TipoNavio.DESCONHECIDO) {
			return Optional.empty();
		}
		int direcaoNormalizada = Math.floorMod(direcao, DIRECOES_NPC.length);
		String direcaoNome = DIRECOES_NPC[direcaoNormalizada];
		String tipoNome = nomeTipo(tipo);
		String faccao = pirata ? "pirata" : "naval";
		return carregar(DIRETORIO_NPC + "ship_" + tipoNome + "_" + faccao + "_" + direcaoNome + ".png");
	}

	@Override
	public Optional<Image> porto(String portoId, Nacao nacao) {
		if (portoId == null || portoId.isBlank() || nacao == null || nacao == Nacao.DESCONHECIDA) {
			return Optional.empty();
		}
		String arquivo = "porto_" + nacao.name().toLowerCase(Locale.ROOT) + "_iso.png";
		return carregar(DIRETORIO_PORTOS + arquivo);
	}

	/**
	 * Sprite do navio mercador revelado por nacionalidade
	 * ({@code ship_mercante_<nacao>_SW.png}, 256×256 RGBA em
	 * {@code mermar/isometrico/mercantes/}); nacionalidade nula ou
	 * {@code DESCONHECIDA} devolve vazio.
	 */
	@Override
	public Optional<Image> mercador(Nacao nacao) {
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			return Optional.empty();
		}
		String arquivo = "ship_mercante_" + nacao.name().toLowerCase(Locale.ROOT) + "_SW.png";
		return carregar(DIRETORIO_MERCANTES + arquivo);
	}

	/** Sprite do desfecho naufrágio ({@code naufragio_SW.png}, 256×256 RGBA). */
	@Override
	public Optional<Image> naufragio() {
		return carregar(DIRETORIO_MERCANTES + "naufragio_SW.png");
	}

	/** Sprite do desfecho caixas de carga flutuantes ({@code carga_flutuante.png}, 224×224 RGBA). */
	@Override
	public Optional<Image> caixasCarga() {
		return carregar(DIRETORIO_MERCANTES + "carga_flutuante.png");
	}

	private Optional<Image> carregar(String recurso) {
		return cache.computeIfAbsent(recurso, caminho -> {
			try (InputStream entrada = classLoader.getResourceAsStream(caminho)) {
				if (entrada == null) {
					return Optional.empty();
				}
				BufferedImage imagem = ImageIO.read(entrada);
				return imagem == null ? Optional.empty() : Optional.of((Image) imagem);
			} catch (IOException e) {
				LOG.debug("Arte isométrica indisponível: {}", caminho, e);
				return Optional.empty();
			}
		});
	}

	private static String nomeTipo(TipoNavio tipo) {
		return switch (tipo) {
			case ESCUNA -> "escuna";
			case CARAVELA -> "caravela";
			case FRAGATA -> "fragata";
			case GALEAO, MAN_O_WAR -> "galeao";
			case DESCONHECIDO -> "desconhecido";
		};
	}

	private static int corNacao(Nacao nacao) {
		if (nacao == null) {
			return 0;
		}
		return switch (nacao) {
			case ESPANHA -> 0;
			case INGLATERRA -> 1;
			case FRANCA -> 2;
			case HOLANDA -> 3;
			case DESCONHECIDA -> 0;
		};
	}
}
