package com.dsg.nexusmod.mermar.apresentacao;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Item público presente em uma zona (navio, NPC, mercador, demanda,
 * modificação, missão ou evento). Modelo neutro e compartilhável: imagens,
 * {@code BufferedImage}, dimensionamento e desenho permanecem na apresentação
 * Swing, que consome este modelo.
 */
public record ModeloItemZona(Tipo tipo, String id, String titulo, String subtitulo, String zona,
		boolean oculto, boolean clicavel, int corIndice, ObjetoApresentacao dados) {

	/** Categoria visual do item exibido em uma zona. */
	public enum Tipo {
		ZONA, NAVIO, NPC, MERCADOR, DEMANDA, MODIFICACAO, MISSAO, EVENTO
	}

	/**
	 * Normaliza campos nulos: tipo ausente vira {@link Tipo#MERCADOR}, textos
	 * viram string vazia e dados viram objeto vazio.
	 */
	public ModeloItemZona {
		tipo = tipo == null ? Tipo.MERCADOR : tipo;
		id = id == null ? "" : id;
		titulo = titulo == null ? "" : titulo;
		subtitulo = subtitulo == null ? "" : subtitulo;
		zona = zona == null ? "" : zona;
		dados = dados == null ? ObjetoApresentacao.empty() : dados;
	}

	/**
	 * Resolve o tipo de modificação a partir dos dados do item, nesta ordem:
	 * campo {@code modificacao} interpretado como nome de
	 * {@link TipoModificacao} (sem diferenciar caixa); id consultado no
	 * {@link Catalogo} via {@code tipoModificacaoDaCarta}; rótulo {@code rotulo}
	 * comparado ao rótulo oficial de cada tipo.
	 *
	 * @param dados    dados do item (pode ser {@code null})
	 * @param catalogo catálogo para resolução por id (pode ser {@code null})
	 * @return tipo resolvido ou {@code null} se nenhuma estratégia reconhecer
	 */
	public static TipoModificacao tipoModificacao(ObjetoApresentacao dados, Catalogo catalogo) {
		if (dados == null || dados.isEmpty()) {
			return null;
		}
		String nome = dados.getString("modificacao").orElse("").trim();
		if (!nome.isBlank()) {
			try {
				return TipoModificacao.valueOf(nome.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ignorado) {
				// Tenta resolver pelo catálogo ou pelo rótulo.
			}
		}
		String id = dados.getString("id").orElse("").trim();
		if (catalogo != null && !id.isBlank()) {
			Optional<TipoModificacao> doCatalogo = catalogo.tipoModificacaoDaCarta(id);
			if (doCatalogo.isPresent()) {
				return doCatalogo.get();
			}
		}
		String rotulo = dados.getString("rotulo").orElse("").trim();
		if (!rotulo.isBlank()) {
			for (TipoModificacao tipo : TipoModificacao.values()) {
				if (tipo.rotulo().equalsIgnoreCase(rotulo)) {
					return tipo;
				}
			}
		}
		return null;
	}

	/**
	 * @param chave chave consultada nos dados do item
	 * @return valor textual da chave ou string vazia se ausente/outro tipo
	 */
	public String dado(String chave) {
		return Objects.requireNonNullElse(dados.getString(chave).orElse(""), "");
	}
}
