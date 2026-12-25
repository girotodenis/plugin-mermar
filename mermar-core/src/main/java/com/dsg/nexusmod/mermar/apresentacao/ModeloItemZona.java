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

	public enum Tipo {
		NAVIO, NPC, MERCADOR, DEMANDA, MODIFICACAO, MISSAO, EVENTO
	}

	public ModeloItemZona {
		tipo = tipo == null ? Tipo.MERCADOR : tipo;
		id = id == null ? "" : id;
		titulo = titulo == null ? "" : titulo;
		subtitulo = subtitulo == null ? "" : subtitulo;
		zona = zona == null ? "" : zona;
		dados = dados == null ? ObjetoApresentacao.empty() : dados;
	}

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

	public String dado(String chave) {
		return Objects.requireNonNullElse(dados.getString(chave).orElse(""), "");
	}
}
