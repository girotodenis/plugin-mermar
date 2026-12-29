package com.dsg.nexusmod.mermar;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoAcaoPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcabarComORum;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Traido;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecompensaVitoriaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoCombateTripulacaoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoReacaoTesteEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ContratadorDeNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.TransporteDePrisioneiro;

/**
 * Resolve os rótulos exibidos no mapa: códigos de zona/porto viram o nome da
 * zona e portos recebem o prefixo "Porto".
 */
final class RotulosMapa {

	private RotulosMapa() {
	}

	static String nomeZona(Catalogo catalogo, String zonaId, String nomeInformado) {
		String nome = limparNome(nomeInformado);
		if (!textoInvalido(nome, zonaId)) {
			return nome;
		}
		MapaCatalogo mapa = mapa(catalogo);
		if (mapa != null && zonaId != null && !zonaId.isBlank()) {
			String id = zonaId.trim();
			ZonaMapa zona = mapa.zona(id).orElse(null);
			if (zona != null && !zona.nome().isBlank()) {
				return zona.nome();
			}
			ZonaMapa porto = mapa.portosPorId().get(id);
			if (porto != null && !porto.nome().isBlank()) {
				return porto.nome();
			}
		}
		return nome;
	}

	static String rotuloPorto(String nomeInformado, String zonaId, String zonaNomeFallback, Catalogo catalogo) {
		String nome = limparNome(nomeInformado);
		if (textoInvalido(nome, zonaId)) {
			nome = nomeZona(catalogo, zonaId, zonaNomeFallback);
		}
		if (textoInvalido(nome, zonaId)) {
			nome = limparNome(zonaNomeFallback);
		}
		return nome;
	}

	/**
	 * Traduz o valor cru de uma opção de decisão pendente para exibição. Códigos
	 * de zona/porto (ex.: {@code Z09}, {@code P09} ou {@code NPC-1->Z09}) viram o
	 * nome da zona; os demais códigos mantêm a formatação genérica.
	 */
	static String rotuloOpcaoDecisao(Catalogo catalogo, String opcao) {
		String limpo = opcao == null ? "" : opcao.trim();
		if (limpo.isEmpty()) {
			return "";
		}
		if (EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO.equals(limpo)) {
			return "INTERROMPER (RESGATAR A PESSOA E CONCLUIR A MISSÃO)";
		}
		if (EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO.equals(limpo)) {
			return "CONTINUAR O COMBATE";
		}
		if (TransporteDePrisioneiro.OPCAO_LIBERTAR.equals(limpo)) {
			return "LIBERTAR O PRISIONEIRO E CONTRATÁ-LO COMO ESPECIALISTA";
		}
		if (TransporteDePrisioneiro.OPCAO_RECUSAR.equals(limpo)) {
			return "NÃO LIBERTAR (CONCLUIR EM NASSAU POR 10 OUROS)";
		}
		if (ContratadorDeNavio.OPCAO_CONCLUIR.equals(limpo)) {
			return "CONCLUIR A MISSÃO";
		}
		if (ContratadorDeNavio.OPCAO_CONTINUAR.equals(limpo)) {
			return "CONTINUAR VENDENDO";
		}
		if (limpo.startsWith("Almirante ")) {
			return limpo.toUpperCase(Locale.ROOT);
		}
		if (limpo.contains("->")) {
			String[] partes = limpo.split("->", 2);
			String destino = nomeZonaDaOpcao(catalogo, partes[1]);
			if (!destino.isBlank()) {
				return partes[0].trim() + " → " + destino;
			}
			return limpo.replace("->", " → ");
		}
		String nome = nomeZonaDaOpcao(catalogo, limpo);
		if (!nome.isBlank()) {
			return nome;
		}
		if (limpo.startsWith("CARTA-RUMOR-")) {
			String nomeRumor = nomeCartaRumor(catalogo, limpo);
			if (!nomeRumor.isBlank()) {
				return nomeRumor.toUpperCase(Locale.ROOT);
			}
		}
		if (limpo.startsWith(EfeitoCombateNavioMissao.PREFIXO_OPCAO_USAR)) {
			String npc = limpo.substring(EfeitoCombateNavioMissao.PREFIXO_OPCAO_USAR.length()).trim();
			return "USAR " + EfeitoCombateNavioMissao.NOME_ALERTA_PIRATA.toUpperCase(Locale.ROOT)
					+ (npc.isBlank() ? "" : " (" + npc + ")");
		}
		if (limpo.startsWith("CARTA-GLORIA-")) {
			int separador = limpo.indexOf('@');
			String id = separador < 0 ? limpo : limpo.substring(0, separador);
			String nomeCarta = nomeCartaGloria(catalogo, id);
			if (!nomeCarta.isBlank()) {
				String base = nomeCarta.toUpperCase(Locale.ROOT);
				if (separador < 0) {
					return base;
				}
				String sufixo = limpo.substring(separador + 1).trim();
				if (sufixo.startsWith("MOVER@")) {
					String destino = sufixo.substring("MOVER@".length()).trim();
					String nomeDestino = nomeZonaDaOpcao(catalogo, destino);
					return base + " — MOVER NPC PARA "
							+ (nomeDestino.isBlank() ? destino : nomeDestino).toUpperCase(Locale.ROOT);
				}
				String alvo = sufixo.toUpperCase(Locale.ROOT);
				if ("EVITAR".equals(alvo)) {
					return base + " — EVITAR BATALHA (NPC PERMANECE)";
				}
				if ("CANCELAR_ABORDAGEM".equals(alvo)) {
					return base + " — CANCELAR ABORDAGEM";
				}
				if ("FUGA".equals(alvo)) {
					return base + " — IGNORAR FUGA";
				}
				if ("ATIRAR".equals(alvo) || "ABORDAR".equals(alvo) || "FUGIR".equals(alvo)) {
					return base + " — PROTEGER " + alvo;
				}
				if ("REFLETIR".equals(alvo)) {
					return base + " — REFLETIR IMPACTO";
				}
				if ("GERAR_IMPACTOS".equals(alvo)) {
					return base + " — GERAR NOVOS IMPACTOS";
				}
				if ("CANCELAR".equals(alvo)) {
					return base + " — CANCELAR IMPACTO";
				}
				if ("INDISPONIVEL".equals(alvo)) {
					return base + " — INDISPONÍVEL";
				}
				if (alvo.startsWith("LUTAR@")) {
					return base + " — LUTAR NO LUGAR (" + alvo.substring("LUTAR@".length()) + ")";
				}
				if (alvo.startsWith("EVITAR@")) {
					return base + " — EVITAR BATALHA (" + alvo.substring("EVITAR@".length()) + ")";
				}
				if ("ADICIONAR_SUCESSO_PROPRIO".equals(alvo)) {
					return base + " — +1 SUCESSO PRÓPRIO";
				}
				if ("REMOVER_SUCESSO_OPONENTE".equals(alvo)) {
					return base + " — REMOVER 1 SUCESSO DO OPONENTE";
				}
				if ("AGRESSOR".equals(alvo)) {
					return base + " — REPETIR TESTE DO AGRESSOR";
				}
				if ("DEFENSOR".equals(alvo)) {
					return base + " — REPETIR TESTE DO DEFENSOR";
				}
				if ("PROPRIO".equals(alvo)) {
					return base + " — REPETIR MEU TESTE";
				}
				if ("OPONENTE".equals(alvo)) {
					return base + " — REPETIR TESTE DO OPONENTE";
				}
				if (alvo.contains(",")) {
					return base + " — IGNORAR IMPACTOS EM " + rotuloLocais(alvo);
				}
				return base + " — IGNORAR IMPACTO EM " + rotuloLocal(alvo);
			}
		}
		if (EfeitoReacaoTesteEspecialista.ehOpcaoRepetirDado(limpo)) {
			String rotulo = EfeitoReacaoTesteEspecialista.rotuloOpcaoRepetirDado(limpo);
			int indice = EfeitoReacaoTesteEspecialista.indiceOpcaoRepetirDado(limpo);
			String base = "REPETIR 1 DADO"
					+ (rotulo.isBlank() ? "" : " (" + rotulo.toUpperCase(Locale.ROOT) + ")");
			return base + (indice >= 0 ? " — DADO " + (indice + 1) : "");
		}
		if (limpo.startsWith(EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@")) {
			int indice = indiceDadoEspecialista(limpo);
			return "MESTRE DAS ARMAS — REPETIR DADO" + (indice >= 0 ? " " + (indice + 1) : "");
		}
		if (limpo.startsWith("ESPECIALISTA@")) {
			return "MESTRE EM VELEJAR (RERROLAR)";
		}
		if ("ESPECIALISTA_NAVEGACAO".equals(limpo)) {
			return "MESTRE EM VELEJAR";
		}
		if ("USAR_ESPECIALISTA_IMPACTO".equals(limpo)) {
			return "USAR MESTRE ATIRADOR";
		}
		if (EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR.equals(limpo)) {
			return "ATRIBUIR +1 RECOMPENSA";
		}
		if (EfeitoReacaoTeste.OPCAO_USAR.equals(limpo)) {
			return "USAR CARTA";
		}
		if (AcabarComORum.OPCAO_USAR_MANTER_CARTA.equals(limpo)) {
			return "USAR CARTA — DESCARTAR RUM E MANTER CARTA";
		}
		if ("REPETIR_LOCALIZACAO".equals(limpo)) {
			return "CAPITÃO ATIRADOR — REPETIR LOCALIZAÇÃO";
		}
		if (EfeitoRecebimentoOuro.OPCAO_PAGAR.equals(limpo)) {
			return "PAGAR 5 OUROS";
		}
		if (EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA.equals(limpo)) {
			return "TESTAR LIDERANÇA";
		}
		if (Traido.OPCAO_PAGAR.equals(limpo)) {
			return "PAGAR 5 OUROS E CONTINUAR";
		}
		if (Traido.OPCAO_ESCAPAR.equals(limpo)) {
			return "ESCAPAR (ENCERRA O TURNO)";
		}
		if (EfeitoReacaoAcaoPorto.opcaoIndisponivel(Traido.OPCAO_PAGAR).equals(limpo)) {
			return "PAGAR 5 OUROS — INDISPONÍVEL";
		}
		String local = limpo.toUpperCase(Locale.ROOT);
		if (List.of("CASCO", "CARGA", "MASTROS", "CANHOES", "TRIPULACAO").contains(local)) {
			return rotuloLocal(local);
		}
		if ("ESCUNA".equals(local)) {
			return "Escuna";
		}
		if ("CARAVELA".equals(local)) {
			return "Caravela";
		}
		String chave = limpo.startsWith("OPCAO_") ? limpo.substring("OPCAO_".length()) : limpo;
		return chave.replace('_', ' ').trim().replace("NAO", "NÃO").toUpperCase(Locale.ROOT);
	}

	private static int indiceDadoEspecialista(String opcao) {
		String prefixo = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@";
		if (opcao == null || !opcao.startsWith(prefixo)) {
			return -1;
		}
		try {
			return Integer.parseInt(opcao.substring(prefixo.length()).trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	static String nomeZonaDaOpcao(Catalogo catalogo, String valor) {
		String id = valor == null ? "" : valor.trim();
		if (id.isEmpty()) {
			return "";
		}
		String nome = nomeZona(catalogo, id, "");
		return textoInvalido(nome, id) ? "" : nome;
	}

	static boolean textoInvalido(String valor, String id) {
		String texto = limparNome(valor);
		if (texto.isBlank()) {
			return true;
		}
		if (id != null && !id.isBlank() && texto.equalsIgnoreCase(id.trim())) {
			return true;
		}
		String maiusculo = texto.toUpperCase(Locale.ROOT);
		if (maiusculo.matches("[ZP]\\d{2}")) {
			return true;
		}
		return maiusculo.contains("(PLACEHOLDER)");
	}

	private static MapaCatalogo mapa(Catalogo catalogo) {
		return catalogo == null ? null : catalogo.mapa();
	}

	private static String nomeCartaGloria(Catalogo catalogo, String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return "";
		}
		return catalogo.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equalsIgnoreCase(id.trim()))
				.map(carta -> limparNome(carta.detalhes().nome()))
				.filter(nome -> !nome.isBlank())
				.findFirst().orElse("");
	}

	private static String nomeCartaRumor(Catalogo catalogo, String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return "";
		}
		return catalogo.cartas(TipoCarta.RUMOR).stream()
				.filter(carta -> carta.id().equalsIgnoreCase(id.trim()))
				.map(carta -> limparNome(carta.detalhes().nome()))
				.filter(nome -> !nome.isBlank())
				.findFirst().orElse("");
	}

	private static String rotuloLocais(String locais) {
		Map<String, Integer> contagem = new LinkedHashMap<>();
		for (String parte : locais.split(",")) {
			String rotulo = rotuloLocal(parte);
			if (!rotulo.isBlank()) {
				contagem.merge(rotulo, 1, Integer::sum);
			}
		}
		StringBuilder texto = new StringBuilder();
		for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(entrada.getKey());
			if (entrada.getValue() > 1) {
				texto.append(" x").append(entrada.getValue());
			}
		}
		return texto.toString();
	}

	private static String rotuloLocal(String alvo) {
		if (alvo == null) {
			return "";
		}
		return switch (alvo.trim().toUpperCase(Locale.ROOT)) {
		case "CASCO" -> "CASCO";
		case "MASTROS" -> "MASTROS";
		case "TRIPULACAO" -> "TRIPULAÇÃO";
		case "CANHOES" -> "CANHÕES";
		case "CARGA" -> "CARGA";
		default -> alvo;
		};
	}

	private static String limparNome(String nome) {
		if (nome == null) {
			return "";
		}
		return nome.replace("\\n", " ").replaceAll("\\s+", " ").trim();
	}
}
