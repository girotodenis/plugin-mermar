package com.dsg.nexusmod.mermar;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Conteúdo textual/visual dos detalhes públicos de um item da zona. É usado
 * pelo submenu flutuante exibido ao passar o mouse sobre o item no menu da
 * zona.
 */
final class DetalheItemZona {

	enum Imagem {
		NENHUMA, RETRATO, ARTE, CARTA_VIRADA, TOKEN_VIRADO, TOKEN
	}

	record Secao(String titulo, List<String> linhas) {

		Secao {
			titulo = titulo == null ? "" : titulo;
			linhas = linhas == null ? List.of() : List.copyOf(linhas);
		}
	}

	record Detalhe(String tipoRotulo, String titulo, String subtitulo, Imagem imagemTipo,
			BufferedImage imagem, List<Secao> secoes) {

		Detalhe {
			tipoRotulo = tipoRotulo == null ? "" : tipoRotulo;
			titulo = titulo == null ? "" : titulo;
			subtitulo = subtitulo == null ? "" : subtitulo;
			imagemTipo = imagemTipo == null ? Imagem.NENHUMA : imagemTipo;
			secoes = secoes == null ? List.of() : List.copyOf(secoes);
		}

		int alturaEstimada(int larguraConteudo) {
			int altura = 58;
			if (imagemTipo != Imagem.NENHUMA) {
				altura += imagemTipo == Imagem.RETRATO ? 104 : 118;
			}
			int caractereLargura = Math.max(12, (int) Math.max(16, (larguraConteudo - 28) / 6.8));
			for (Secao secao : secoes) {
				altura += 22;
				for (String linha : secao.linhas()) {
					int quantidade = Math.max(1, (linha.length() + caractereLargura - 1) / caractereLargura);
					altura += quantidade * 17 + 3;
				}
				altura += 6;
			}
			return altura + 10;
		}

		String textoConteudo() {
			StringBuilder sb = new StringBuilder();
			sb.append(titulo).append('\n');
			if (!subtitulo.isBlank()) {
				sb.append(subtitulo).append('\n');
			}
			for (Secao secao : secoes) {
				if (!secao.titulo().isBlank()) {
					sb.append('[').append(secao.titulo()).append("]\n");
				}
				for (String linha : secao.linhas()) {
					sb.append(linha).append('\n');
				}
			}
			return sb.toString();
		}
	}

	private DetalheItemZona() {
	}

	static Detalhe construir(ModeloItemZona item, Catalogo catalogo) {
		if (item == null) {
			return new Detalhe("", "", "", Imagem.NENHUMA, null, List.of());
		}
		return switch (item.tipo()) {
		case NAVIO -> navio(item, catalogo);
		case NPC -> npc(item, catalogo);
		case EVENTO, MODIFICACAO, MISSAO -> carta(item, catalogo);
		case MERCADOR -> mercador(item, catalogo);
		case DEMANDA -> demanda(item, catalogo);
		};
	}

	private static Detalhe navio(ModeloItemZona item, Catalogo catalogo) {
		ObjetoApresentacao dados = item.dados();
		ObjetoApresentacao capitao = dados.getObject("capitao").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao navio = dados.getObject("navio").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao posicao = dados.getObject("posicao").orElse(ObjetoApresentacao.empty());
		String capitaoId = capitao.getString("id").orElse("");
		String capitaoNome = capitao.getString("nome").orElse("—");
		String nacionalidade = capitao.getString("nacionalidade").orElse("");
		String jogadorId = dados.getString("jogador").orElse("");
		String jogadorNome = dados.getString("jogadorNome").orElse(jogadorId.isBlank() ? "—" : jogadorId);

		List<Secao> secoes = new ArrayList<>();
		List<String> linhasCapitao = new ArrayList<>();
		linhasCapitao.add("Capitão: " + capitaoNome + (capitaoId.isBlank() ? "" : " (" + capitaoId + ")"));
		linhasCapitao.add("Jogador: " + jogadorNome + (jogadorId.isBlank() ? "" : " (" + jogadorId + ")"));
		linhasCapitao.add("Nacionalidade: " + rotuloNacionalidade(nacionalidade));
		linhasCapitao.add("Porto de origem: " + nomePorto(catalogo, capitao.getString("portoOrigem").orElse("")));
		linhasCapitao.add("Perícias: " + formatarPericias(capitao.getObject("pericias").orElse(ObjetoApresentacao.empty())));
		linhasCapitao.add("Habilidade especial: "
				+ capitao.getString("habilidadeEspecial").orElse("—"));
		if (capitao.getBoolean("placeholder").orElse(false)) {
			linhasCapitao.add("Conferência: capitão em placeholder (conteúdo provisório)");
		}
		secoes.add(new Secao("Capitão", linhasCapitao));

		List<String> linhasNavio = new ArrayList<>();
		String tipoRotulo = navio.getString("tipoRotulo").or(() -> navio.getString("tipo")).orElse("—");
		linhasNavio.add("Tipo: " + tipoRotulo);
		linhasNavio.add("Atributos: Rigidez " + inteiro(navio, "rigidez")
				+ " · Carga " + inteiro(navio, "carga")
				+ " · Tripulação " + inteiro(navio, "tripulacao")
				+ " · Canhões " + inteiro(navio, "canhoes")
				+ " · Manobrabilidade " + inteiro(navio, "manobrabilidade"));
		if (navio.getBoolean("placeholder").orElse(false)) {
			linhasNavio.add("Conferência: embarcação em placeholder (conteúdo provisório)");
		}
		secoes.add(new Secao("Embarcação", linhasNavio));

		List<String> linhasPosicao = new ArrayList<>();
		String local = posicao.getString("local").orElse("MAR");
		String portoId = posicao.getString("porto").orElse("");
		String zonaId = posicao.getString("zona").orElse(item.zona());
		String nomeZonaPosicao = nomeZona(catalogo, zonaId);
		String posicaoTexto;
		if ("MAR".equalsIgnoreCase(local)) {
			posicaoTexto = "No mar" + (RotulosMapa.textoInvalido(nomeZonaPosicao, zonaId) ? ""
					: " · " + nomeZonaPosicao);
		} else {
			String portoTexto = portoId.isBlank() ? "" : nomePorto(catalogo, portoId);
			posicaoTexto = portoTexto.isBlank() || "—".equals(portoTexto) ? "No porto" : portoTexto;
			if (!RotulosMapa.textoInvalido(nomeZonaPosicao, zonaId) && !posicaoTexto.contains(nomeZonaPosicao)) {
				posicaoTexto += " · " + nomeZonaPosicao;
			}
		}
		linhasPosicao.add("Local: " + posicaoTexto);
		linhasPosicao.add("Glória pública: "
				+ dados.getNumber("gloriaPublica").map(valor -> valor.intValue() + "").orElse("0"));
		linhasPosicao.add("Pirataria: " + dados.getString("situacaoPirata").orElse("Não pirata"));
		linhasPosicao.add("Recompensas: " + dados.getString("recompensasTexto").orElse("nenhuma nação"));
		secoes.add(new Secao("Posição e glória", linhasPosicao));

		BufferedImage retrato = ArtesMermar.retratoCapitao(catalogo, capitaoId, capitaoNome, nacionalidade);
		return new Detalhe("Navio do jogador", item.titulo(), item.subtitulo(), Imagem.RETRATO, retrato,
				secoes);
	}

	private static Detalhe npc(ModeloItemZona item, Catalogo catalogo) {
		ObjetoApresentacao dados = item.dados();
		List<Secao> secoes = new ArrayList<>();
		List<String> linhas = new ArrayList<>();
		linhas.add("Capitão: " + dados.getString("capitao").orElse("—"));
		linhas.add("Categoria: " + rotuloCategoria(dados.getString("categoria").orElse("")));
		linhas.add("Nação: " + rotuloNacionalidade(dados.getString("nacao").orElse("")));
		linhas.add("Embarcação: " + dados.getString("embarcacaoRotulo")
				.or(() -> dados.getString("embarcacao")).orElse("—"));
		linhas.add("Zona: " + nomeZona(catalogo, dados.getString("zona").orElse(item.zona())));
		linhas.add("Perícias: Navegação " + inteiro(dados, "navegacao")
				+ " · Rastrear " + inteiro(dados, "rastrear")
				+ " · Liderança " + inteiro(dados, "lideranca"));
		ObjetoApresentacao danos = dados.getObject("danos").orElse(ObjetoApresentacao.empty());
		if (!danos.isEmpty()) {
			List<String> partes = new ArrayList<>();
			for (String chave : danos.keys()) {
				partes.add(rotuloLocalImpacto(chave) + " " + inteiro(danos, chave));
			}
			linhas.add("Danos: " + String.join(" · ", partes));
		}
		if (dados.getBoolean("placeholder").orElse(false)) {
			linhas.add("Conferência: NPC em placeholder (conteúdo provisório)");
		}
		secoes.add(new Secao("Capitão NPC", linhas));
		String embarcacao = dados.getString("embarcacao").or(() -> dados.getString("embarcacaoRotulo")).orElse("");
		BufferedImage sprite = ArtesMermar.spriteNpc(dados.getString("categoria").orElse(""),
				dados.getString("nacao").orElse(""), embarcacao);
		if (sprite == null) {
			sprite = ArtesMermar.navio(item.corIndice(), embarcacao);
		}
		return new Detalhe("Navio NPC", item.titulo(), item.subtitulo(), sprite == null ? Imagem.NENHUMA
				: Imagem.ARTE, sprite, secoes);
	}

	private static Detalhe carta(ModeloItemZona item, Catalogo catalogo) {
		ObjetoApresentacao dados = item.dados();
		Carta carta = buscarCarta(catalogo, dados.getString("id").orElse(""));
		CartasCatalogo.Dados dadosCarta = carta == null ? null : CartasCatalogo.dadoDeCarta(catalogo, carta);
		String tipoRotulo = switch (item.tipo()) {
			case EVENTO -> "Carta de evento";
			case MISSAO -> "Carta de missão";
			default -> "Carta de modificação";
		};

		if (item.oculto()) {
			List<String> linhas = new ArrayList<>();
			linhas.add("Estado: Virada para baixo — conteúdo oculto.");
			linhas.add("Tipo: " + tipoRotulo);
			linhas.add("Zona: " + nomeZona(catalogo, item.zona()));
			return new Detalhe(tipoRotulo, item.titulo(), item.subtitulo(), Imagem.CARTA_VIRADA, null,
					List.of(new Secao("Carta", linhas)));
		}

		List<Secao> secoes = new ArrayList<>();
		String id = dados.getString("id").orElse("");
		String nome = dadosCarta != null && !dadosCarta.titulo().isBlank() ? dadosCarta.titulo()
				: dados.getString("nome").orElse(item.titulo());
		secoes.add(new Secao("Carta", List.of("Carta: " + nome + (id.isBlank() ? "" : " (" + id + ")"))));
		secoes.add(new Secao("Texto", List.of(textoCarta(dadosCarta, dados.getString("texto").orElse("")))));

		List<String> atributos = new ArrayList<>();
		if (dadosCarta != null) {
			if (!dadosCarta.destaques().isEmpty()) {
				List<String> partes = new ArrayList<>();
				for (CartasCatalogo.Atributo atributo : dadosCarta.destaques()) {
					partes.add(atributo.rotulo() + " " + atributo.valor());
				}
				atributos.add("Destaques: " + String.join(" · ", partes));
			}
			for (CartasCatalogo.Atributo atributo : dadosCarta.atributos()) {
				atributos.add(atributo.rotulo() + ": " + atributo.valor());
			}
			if (dadosCarta.placeholder()) {
				atributos.add("Conferência: carta em placeholder (conteúdo provisório)");
			}
			if (!dadosCarta.pendencias().isBlank()) {
				atributos.add("Pendências: " + dadosCarta.pendencias());
			}
		}
		adicionarAtributosCartaJson(dados, atributos);
		secoes.add(new Secao("Atributos", atributos));

		if (item.tipo() == ModeloItemZona.Tipo.MODIFICACAO) {
			TipoModificacao tipoModificacao = ModeloItemZona.tipoModificacao(dados, catalogo);
			BufferedImage token = tipoModificacao == null ? null
					: ArtesMermar.tokenModificacao(tipoModificacao);
			if (token != null) {
				return new Detalhe(tipoRotulo, item.titulo(), item.subtitulo(), Imagem.TOKEN, token, secoes);
			}
		}

		String chaveArte = dadosCarta == null ? "evento" : dadosCarta.arte();
		return new Detalhe(tipoRotulo, item.titulo(), item.subtitulo(), Imagem.ARTE,
				ArtesMermar.arteCarta(chaveArte), secoes);
	}

	private static Detalhe mercador(ModeloItemZona item, Catalogo catalogo) {
		List<String> linhas = new ArrayList<>();
		linhas.add("Tipo: Ficha de mercador");
		linhas.add("Estado: " + (item.oculto() ? "Virada para baixo (oculta)" : "Revelada na zona"));
		String nacionalidade = item.dados().getString("nacionalidade").orElse("");
		if (!nacionalidade.isBlank()) {
			linhas.add("Nacionalidade: " + rotuloNacionalidade(nacionalidade));
		}
		linhas.add("Zona: " + nomeZona(catalogo, item.zona()));
		if (item.dados().getBoolean("placeholder").orElse(false)) {
			linhas.add(item.dados().getBoolean("provisoriaAplicavel").orElse(false)
					? "Conferência: ficha em placeholder (nacionalidade revelada pela zona no encontro)"
					: "Conferência: ficha em placeholder (sem dados mínimos para o encontro)");
		}
		return new Detalhe("Ficha de mercador", item.titulo(), item.subtitulo(), Imagem.TOKEN_VIRADO, null,
				List.of(new Secao("Ficha de mercador", linhas)));
	}

	private static Detalhe demanda(ModeloItemZona item, Catalogo catalogo) {
		List<String> linhas = new ArrayList<>();
		linhas.add("Tipo: Token de demanda");
		String portoId = item.dados().getString("portoId").orElse("");
		String portoNome = item.dados().getString("portoNome").orElse("");
		if (RotulosMapa.textoInvalido(portoNome, portoId)) {
			portoNome = nomeZona(catalogo, item.zona());
		}
		linhas.add("Porto: " + (portoNome.isBlank() ? "—" : portoNome));
		linhas.add("Zona: " + nomeZona(catalogo, item.zona()));
		String mercadoria = item.dados().getString("mercadoria").orElse("");
		linhas.add("Mercadoria: " + (mercadoria.isBlank() ? "—" : TokensCarga.nome(mercadoria)));
		linhas.add("Estado: " + (item.oculto() ? "Virada para baixo (oculta)" : "Pública"));
		if (item.dados().getBoolean("placeholder").orElse(false)) {
			linhas.add("Conferência: ficha de demanda em placeholder (conteúdo provisório)");
		}
		return new Detalhe("Token de demanda", item.titulo(), item.subtitulo(), Imagem.NENHUMA, null,
				List.of(new Secao("Token de demanda", linhas)));
	}

	private static void adicionarAtributosCartaJson(ObjetoApresentacao dados, List<String> linhas) {
		for (String chave : List.of("efeitoCodigo", "efeito", "momento", "rotulo", "modificacao")) {
			String valor = dados.getString(chave).orElse("").trim();
			if (!valor.isBlank()) {
				linhas.add(rotuloAtributo(chave) + ": " + valor);
			}
		}
		if (dados.getBoolean("efeitoConfirmado").isPresent()) {
			linhas.add("Efeito confirmado: " + (dados.getBoolean("efeitoConfirmado").orElse(false) ? "Sim" : "Não"));
		}
		if (dados.getBoolean("manterEvento").isPresent()) {
			linhas.add("Manter evento: " + (dados.getBoolean("manterEvento").orElse(false) ? "Sim" : "Não"));
		}
		if (dados.getBoolean("placeholder").orElse(false)) {
			linhas.add("Placeholder: Sim");
		}
		ObjetoApresentacao detalhes = dados.getObject("detalhes").orElse(ObjetoApresentacao.empty());
		if (!detalhes.isEmpty()) {
			for (String chave : detalhes.keys()) {
				ValorApresentacao valor = detalhes.get(chave);
				if (valor instanceof ObjetoApresentacao objeto) {
					for (String subChave : objeto.keys()) {
						linhas.add(rotuloAtributo(chave) + " · " + rotuloAtributo(subChave) + ": "
								+ descreverValor(objeto.get(subChave)));
					}
				} else {
					linhas.add(rotuloAtributo(chave) + ": " + descreverValor(valor));
				}
			}
		}
	}

	private static Carta buscarCarta(Catalogo catalogo, String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return null;
		}
		for (Carta carta : catalogo.cartas()) {
			if (carta.id().equalsIgnoreCase(id.trim())) {
				return carta;
			}
		}
		return null;
	}

	private static String textoCarta(CartasCatalogo.Dados dadosCarta, String textoJson) {
		String texto = dadosCarta != null && !dadosCarta.texto().isBlank() ? dadosCarta.texto() : textoJson;
		String limpo = texto == null ? "" : texto.trim();
		if (limpo.startsWith("[placeholder]")) {
			limpo = limpo.substring("[placeholder]".length()).trim();
		}
		return limpo;
	}

	private static String formatarPericias(ObjetoApresentacao pericias) {
		return "Navegação " + inteiro(pericias, "navegacao")
				+ " · Rastrear " + inteiro(pericias, "rastrear")
				+ " · Liderança " + inteiro(pericias, "lideranca")
				+ " · Influência " + inteiro(pericias, "influencia");
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		return objeto == null || objeto.isEmpty() ? 0
				: objeto.getNumber(chave).map(BigDecimal::intValue).orElse(0);
	}

	private static String nomePorto(Catalogo catalogo, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "—";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa porto = catalogo.mapa().portosPorId().get(portoId);
			if (porto != null && !porto.nome().isBlank()) {
				return porto.nome();
			}
		}
		return portoId;
	}

	private static String nomeZona(Catalogo catalogo, String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return "—";
		}
		return RotulosMapa.nomeZona(catalogo, zonaId, zonaId);
	}

	private static String rotuloNacionalidade(String valor) {
		String chave = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
		return switch (chave) {
		case "ESPANHA" -> "Espanha";
		case "INGLATERRA" -> "Inglaterra";
		case "FRANCA" -> "França";
		case "HOLANDA" -> "Holanda";
		case "PIRATA" -> "Pirata";
		case "DESCONHECIDA", "" -> "Desconhecida";
		default -> valor;
		};
	}

	private static String rotuloCategoria(String valor) {
		String chave = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
		return switch (chave) {
		case "NAVAL" -> "Naval";
		case "PIRATA" -> "Pirata";
		default -> valor == null ? "" : valor;
		};
	}

	private static String rotuloLocalImpacto(String chave) {
		String normalizada = chave == null ? "" : chave.trim().toUpperCase(Locale.ROOT);
		return switch (normalizada) {
		case "CASCO" -> "Casco";
		case "MASTROS" -> "Mastros";
		case "CARGA" -> "Carga";
		case "TRIPULACAO" -> "Tripulação";
		case "CANHOES" -> "Canhões";
		default -> chave == null ? "" : chave;
		};
	}

	private static String rotuloAtributo(String chave) {
		if (chave == null || chave.isBlank()) {
			return "";
		}
		return switch (chave) {
		case "efeitoCodigo" -> "Efeito";
		case "efeito" -> "Efeito";
		case "momento" -> "Momento";
		case "rotulo" -> "Rótulo";
		case "modificacao" -> "Modificação";
		case "ativacoes" -> "Ativações";
		case "entradaNpc" -> "Entrada de NPC";
		case "parametros" -> "Parâmetros";
		case "manter" -> "Manter";
		default -> Character.toUpperCase(chave.charAt(0)) + chave.substring(1);
		};
	}

	private static String descreverValor(ValorApresentacao valor) {
		if (valor == null) {
			return "—";
		}
		if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao texto) {
			return texto.value();
		}
		if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.IndicadorApresentacao booleano) {
			return booleano.value() ? "Sim" : "Não";
		}
		if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao numero) {
			return numero.value().stripTrailingZeros().toPlainString();
		}
		if (valor instanceof com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao array) {
			List<String> partes = new ArrayList<>();
			for (ValorApresentacao item : array.values()) {
				partes.add(descreverValor(item));
			}
			return String.join(", ", partes);
		}
		if (valor instanceof ObjetoApresentacao objeto) {
			List<String> partes = new ArrayList<>();
			for (String chave : objeto.keys()) {
				partes.add(chave + "=" + descreverValor(objeto.get(chave)));
			}
			return String.join(", ", partes);
		}
		return String.valueOf(valor.toJavaObject());
	}
}
