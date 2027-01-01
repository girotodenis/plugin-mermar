package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.awt.Image;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Fornecedor de imagens para a view isométrica, por chave livre, embarcação e
 * nação. O módulo não carrega arquivos diretamente: o {@code plugin-mermar}
 * implementa esta interface adaptando {@code ArtesMermar}; nos testes
 * headless, {@link FornecedorArtesPlaceholder} gera imagens Java2D em memória.
 *
 * <p>Todos os métodos devolvem {@link Optional#empty()} quando a arte não está
 * disponível, permitindo que o chamador use fallback/placeholder. As imagens
 * retornadas são somente-leitura para o consumidor (não devem ser mutadas).
 */
public interface FornecedorArtes {

	/** Chave sugerida para a imagem de fundo do mapa-base isométrico. */
	String CHAVE_MAPA_BASE = "mapa-base";

	/**
	 * Imagem para uma chave livre de arte (ex.: {@link #CHAVE_MAPA_BASE},
	 * {@code "zona.Z01"}, {@code "ui.anel"}).
	 *
	 * @param chave chave de arte
	 * @return imagem, ou vazio se indisponível
	 */
	Optional<Image> imagem(String chave);

	/**
	 * Sprite de embarcação para o tipo, direção e nação informados.
	 *
	 * @param tipo tipo do navio (não nulo)
	 * @param direcao direção isométrica de 0 a 7 (valores fora da faixa são
	 *        normalizados módulo 8)
	 * @param nacao nação/tingimento (nulo ou {@code DESCONHECIDA} para neutro)
	 * @return imagem do sprite, ou vazio se indisponível
	 */
	Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao);

	/**
	 * Imagem de um porto (prédio/ícone isométrico) identificado pelo id canônico
	 * e pela nação.
	 *
	 * @param portoId id canônico do porto ({@code P01..P16})
	 * @param nacao nação do porto (nulo ou {@code DESCONHECIDA} para neutro)
	 * @return imagem do porto, ou vazio se indisponível
	 */
	Optional<Image> porto(String portoId, Nacao nacao);

	/**
	 * Sprite de embarcação de jogador (kit Corsários/embarcações dos jogadores).
	 * Por padrão delega a {@link #embarcacao(TipoNavio, int, Nacao)} com nação
	 * neutra; implementações podem sobrescrever para usar um kit específico.
	 *
	 * @param tipo tipo do navio
	 * @param direcao direção isométrica de 0 a 7
	 * @return imagem do sprite, ou vazio se indisponível
	 */
	default Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
		return embarcacao(tipo, direcao, null);
	}

	/**
	 * Sprite de embarcação NPC (naval, mercante ou pirata). Por padrão delega a
	 * {@link #embarcacao(TipoNavio, int, Nacao)}; implementações podem sobrescrever
	 * para distinguir o kit NPC/pirata do kit de jogador.
	 *
	 * @param tipo tipo do navio
	 * @param direcao direção isométrica de 0 a 7
	 * @param nacao nação do NPC (nulo ou {@code DESCONHECIDA} para neutro)
	 * @param pirata indica se o NPC é pirata
	 * @return imagem do sprite, ou vazio se indisponível
	 */
	default Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
		return embarcacao(tipo, direcao, nacao);
	}

	/**
	 * Sprite estático do mercador/ficha de mercador para a nacionalidade
	 * informada. Por padrão devolve vazio (o painel desenha fallback Java2D).
	 *
	 * @param nacionalidade nação do mercador (pode ser nula/desconhecida)
	 * @return imagem do sprite, ou vazio se indisponível
	 */
	default Optional<Image> mercador(Nacao nacionalidade) {
		return Optional.empty();
	}

	/**
	 * Sprite de cena de naufrágio exibida em {@code desfechosMercador}.
	 * Por padrão devolve vazio (fallback Java2D).
	 *
	 * @return imagem do naufrágio, ou vazio se indisponível
	 */
	default Optional<Image> naufragio() {
		return Optional.empty();
	}

	/**
	 * Sprite de cena de caixas de carga exibida em {@code desfechosMercador}.
	 * Por padrão devolve vazio (fallback Java2D).
	 *
	 * @return imagem das caixas de carga, ou vazio se indisponível
	 */
	default Optional<Image> caixasCarga() {
		return Optional.empty();
	}

	/**
	 * Pivô (em pixels da imagem de origem) para sprites de embarcação. O
	 * padrão é a base centralizada com margem inferior de 16 px:
	 * {@code (largura/2, max(0, altura-16))}, compatível com o pivô na base do
	 * kit Corsários. Implementações podem sobrescrever para kits com pivô
	 * diferente.
	 *
	 * @param tipo tipo do navio
	 * @param direcao direção 0..7 do sprite
	 * @param nacao nação/tingimento (pode ser nulo)
	 * @param largura largura da imagem em pixels (&gt; 0)
	 * @param altura altura da imagem em pixels (&gt; 0)
	 * @return pivô em coordenadas da imagem de origem
	 */
	default Ponto2D pivoEmbarcacao(TipoNavio tipo, int direcao, Nacao nacao, int largura, int altura) {
		return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
	}

	/**
	 * Pivô do sprite de embarcação de jogador; por padrão delega a
	 * {@link #pivoEmbarcacao(TipoNavio, int, Nacao, int, int)} com nação neutra.
	 */
	default Ponto2D pivoEmbarcacaoJogador(TipoNavio tipo, int direcao, int largura, int altura) {
		return pivoEmbarcacao(tipo, direcao, null, largura, altura);
	}

	/**
	 * Pivô do sprite de embarcação NPC/pirata; por padrão delega a
	 * {@link #pivoEmbarcacao(TipoNavio, int, Nacao, int, int)}.
	 */
	default Ponto2D pivoEmbarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata, int largura,
			int altura) {
		return pivoEmbarcacao(tipo, direcao, nacao, largura, altura);
	}

	/**
	 * Pivô (em pixels da imagem de origem) para a imagem do porto. O padrão é a
	 * base centralizada {@code (largura/2, max(0, altura-16))}; implementações
	 * podem sobrescrever conforme a arte do prédio.
	 *
	 * @param portoId id canônico do porto
	 * @param nacao nação do porto (pode ser nula)
	 * @param largura largura da imagem em pixels (&gt; 0)
	 * @param altura altura da imagem em pixels (&gt; 0)
	 * @return pivô em coordenadas da imagem de origem
	 */
	default Ponto2D pivoPorto(String portoId, Nacao nacao, int largura, int altura) {
		return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
	}
}
