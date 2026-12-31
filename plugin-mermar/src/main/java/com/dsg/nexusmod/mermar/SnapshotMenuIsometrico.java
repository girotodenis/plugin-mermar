package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Converte as visões públicas/privadas recebidas pela view isométrica em um
 * retrato neutro ({@link ContextoMenuTabuleiro.Estado}) para os menus
 * flutuantes. Espelha a leitura de estado do {@code TabuleiroPanel} sem
 * duplicar regras/textos de menu.
 */
final class SnapshotMenuIsometrico {

	private SnapshotMenuIsometrico() {
	}

	static ContextoMenuTabuleiro.Estado criar(ObjetoApresentacao visaoPublica, ObjetoApresentacao visaoPrivada,
			String meuJogadorId, Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			Catalogo catalogo) {
		ObjetoApresentacao publica = visaoPublica == null ? ObjetoApresentacao.empty() : visaoPublica;
		ObjetoApresentacao privada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		String meuId = meuJogadorId == null ? "" : meuJogadorId;
		Map<String, String> nomes = nomesJogadores == null ? Map.of() : Map.copyOf(nomesJogadores);
		Set<String> atividades = atividadesPortoUtilizadas == null ? Set.of()
				: Set.copyOf(atividadesPortoUtilizadas);
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		List<ContextoMenuTabuleiro.ZonaMenu> zonas = lerZonas(mesa, catalogo);
		List<ContextoMenuTabuleiro.PortoMenu> portos = lerPortos(mesa, catalogo);
		List<ContextoMenuTabuleiro.NavioMenu> navios = lerNavios(publica, mesa, meuId);
		List<ContextoMenuTabuleiro.NpcMenu> npcs = lerNpcs(publica, mesa);

		boolean partidaEncerrada = "ENCERRADA".equalsIgnoreCase(publica.getString("estado").orElse(""));
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		String aguardandoJogador = publica.getString("aguardandoJogador").orElse("");
		int acoesRestantes = publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		boolean modoTeste = publica.getBoolean("modoTeste").orElse(false);
		boolean sessaoPortoAtiva = !privada.getObject("porto")
				.flatMap(porto -> porto.getString("porto"))
				.filter(id -> !id.isBlank()).isEmpty();
		Set<String> alvosRastreados = lerAlvosRastreados(publica);

		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		boolean tripulacaoDisponivel = false;
		int tripulacaoAtual = 0;
		int capacidadeTripulacao = 0;
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		int capacidade = navio.getNumber("tripulacao").map(BigDecimal::intValue).orElse(0);
		Optional<Integer> atual = recursos.getNumber("tripulacaoAtual").map(BigDecimal::intValue);
		if (capacidade > 0 || atual.isPresent()) {
			capacidadeTripulacao = Math.max(0, capacidade);
			tripulacaoAtual = atual.orElse(capacidadeTripulacao);
			tripulacaoDisponivel = true;
		}
		boolean temMercadoriaParaVender = TelaVendaMercadoria.temMercadoriaParaVenderNaVisao(privada);
		ObjetoApresentacao rumor = recursos.getObject("rumor").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao missao = recursos.getObject("missao").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao decisao = privada.getObject("decisaoPendente").orElse(ObjetoApresentacao.empty());
		boolean podeEnterrarOuro = recursos.getBoolean("podeEnterrarOuro").orElse(true);
		String motivoEnterrarOuro = recursos.getString("motivoEnterrarOuro").orElse("");
		boolean podeDeclararVitoria = recursos.getBoolean("podeDeclararVitoria").orElse(false);

		return new ContextoMenuTabuleiro.Estado(
				new ContextoMenuTabuleiro.Visao(publica, privada, meuId, nomes, zonas, portos, navios, npcs),
				new ContextoMenuTabuleiro.Turno(partidaEncerrada, jogadorAtivo, aguardandoJogador,
						acoesRestantes, modoTeste, sessaoPortoAtiva, alvosRastreados, atividades),
				new ContextoMenuTabuleiro.Privado(tripulacaoDisponivel, tripulacaoAtual,
						capacidadeTripulacao, temMercadoriaParaVender, rumor, missao, decisao,
						podeEnterrarOuro, motivoEnterrarOuro, podeDeclararVitoria));
	}

	static ContextoMenuTabuleiro helper(Catalogo catalogo) {
		return new ContextoMenuTabuleiro(catalogo, rotuloZona(catalogo), rotuloPorto(catalogo));
	}

	private static Function<ContextoMenuTabuleiro.ZonaMenu, String> rotuloZona(Catalogo catalogo) {
		return zona -> rotuloZona(catalogo, zona.id(), zona.nome());
	}

	private static Function<ContextoMenuTabuleiro.PortoMenu, String> rotuloPorto(Catalogo catalogo) {
		return porto -> rotuloPorto(catalogo, porto.id(), porto.nome(), porto.zona());
	}

	static String rotuloZona(Catalogo catalogo, String zonaId, String nomeOriginal) {
		String nome = RotulosMapa.nomeZona(catalogo, zonaId, nomeOriginal);
		if (!RotulosMapa.textoInvalido(nome, zonaId)) {
			return nome;
		}
		if (nomeOriginal != null && !nomeOriginal.isBlank()) {
			return nomeOriginal;
		}
		if (catalogo != null && catalogo.mapa() != null) {
			String nomeMapa = catalogo.mapa().zona(zonaId).map(ZonaMapa::nome).orElse("");
			if (!RotulosMapa.textoInvalido(nomeMapa, zonaId)) {
				return nomeMapa;
			}
		}
		return zonaId == null ? "" : zonaId;
	}

	static String rotuloPorto(Catalogo catalogo, String portoId, String nomeOriginal, String zonaId) {
		String nomeZona = catalogo == null || catalogo.mapa() == null ? nomeOriginal
				: catalogo.mapa().zona(zonaId).map(ZonaMapa::nome).orElse(nomeOriginal);
		String nome = RotulosMapa.nomeZona(catalogo, zonaId, nomeZona);
		if (!RotulosMapa.textoInvalido(nome, zonaId)) {
			return nome;
		}
		return nomeOriginal == null || nomeOriginal.isBlank() ? (portoId == null ? "" : portoId) : nomeOriginal;
	}

	private static List<ContextoMenuTabuleiro.ZonaMenu> lerZonas(ObjetoApresentacao mesa, Catalogo catalogo) {
		List<ContextoMenuTabuleiro.ZonaMenu> zonas = new ArrayList<>();
		for (ValorApresentacao valor : mesa.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao zona) || zona.getString("id").orElse("").isBlank()) {
				continue;
			}
			List<String> adjacentes = new ArrayList<>();
			zona.getArray("adjacentes").ifPresent(lista -> lista.values().forEach(item -> {
				if (item instanceof TextoApresentacao texto) {
					adjacentes.add(texto.value());
				} else if (item != null) {
					String id = String.valueOf(item.toJavaObject());
					if (!id.isBlank() && !"null".equals(id)) {
						adjacentes.add(id);
					}
				}
			}));
			zonas.add(new ContextoMenuTabuleiro.ZonaMenu(zona.getString("id").orElse(""),
					zona.getString("nome").orElse(""), adjacentes));
		}
		if (zonas.isEmpty() && catalogo != null && catalogo.mapa() != null) {
			for (ZonaMapa zona : catalogo.mapa().zonas()) {
				zonas.add(new ContextoMenuTabuleiro.ZonaMenu(zona.id(), zona.nome(), zona.zonasVizinhas()));
			}
		}
		return List.copyOf(zonas);
	}

	private static List<ContextoMenuTabuleiro.PortoMenu> lerPortos(ObjetoApresentacao mesa, Catalogo catalogo) {
		List<ContextoMenuTabuleiro.PortoMenu> portos = new ArrayList<>();
		for (ValorApresentacao valor : mesa.getArray("portos").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao porto) || porto.getString("id").orElse("").isBlank()) {
				continue;
			}
			portos.add(new ContextoMenuTabuleiro.PortoMenu(porto.getString("id").orElse(""),
					porto.getString("nome").orElse(""), porto.getString("zona").orElse(""),
					porto.getString("nacionalidade").or(() -> porto.getString("nacao"))
							.orElse("DESCONHECIDA")));
		}
		if (portos.isEmpty() && catalogo != null && catalogo.mapa() != null) {
			for (Map.Entry<String, ZonaMapa> entrada : catalogo.mapa().portosPorId().entrySet()) {
				ZonaMapa zona = entrada.getValue();
				portos.add(new ContextoMenuTabuleiro.PortoMenu(entrada.getKey(), zona.porto(), zona.id(),
						zona.nacao().name()));
			}
		}
		return List.copyOf(portos);
	}

	private static List<ContextoMenuTabuleiro.NavioMenu> lerNavios(ObjetoApresentacao publica,
			ObjetoApresentacao mesa, String meuJogadorId) {
		ObjetoApresentacao origem = publica.getArray("navios").isPresent() ? publica : mesa;
		List<ContextoMenuTabuleiro.NavioMenu> navios = new ArrayList<>();
		origem.getArray("navios").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (!(valor instanceof ObjetoApresentacao navio)) {
					continue;
				}
				String jogador = navio.getString("jogador").orElse("");
				if (jogador.isBlank()) {
					continue;
				}
				ObjetoApresentacao posicao = navio.getObject("posicao").orElse(ObjetoApresentacao.empty());
				navios.add(new ContextoMenuTabuleiro.NavioMenu(jogador,
						posicao.getString("zona").orElse(""),
						posicao.getString("porto").orElse(""),
						posicao.getString("local").orElse("PORTO"),
						jogador.equals(meuJogadorId)));
			}
		});
		return List.copyOf(navios);
	}

	private static List<ContextoMenuTabuleiro.NpcMenu> lerNpcs(ObjetoApresentacao publica,
			ObjetoApresentacao mesa) {
		ObjetoApresentacao origem = publica.getArray("npcs").isPresent() ? publica : mesa;
		List<ContextoMenuTabuleiro.NpcMenu> npcs = new ArrayList<>();
		origem.getArray("npcs").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (!(valor instanceof ObjetoApresentacao npc)) {
					continue;
				}
				String id = npc.getString("id").orElse("");
				if (id.isBlank()) {
					continue;
				}
				String embarcacao = npc.getString("embarcacao").orElse("");
				npcs.add(new ContextoMenuTabuleiro.NpcMenu(id, npc.getString("capitao").orElse(""),
						npc.getString("categoria").orElse(""),
						npc.getString("embarcacaoRotulo").orElse(embarcacao),
						npc.getString("zona").orElse("")));
			}
		});
		return List.copyOf(npcs);
	}

	private static Set<String> lerAlvosRastreados(ObjetoApresentacao visaoPublica) {
		ObjetoApresentacao turno = visaoPublica.getObject("turno").orElse(ObjetoApresentacao.empty());
		ListaApresentacao array = turno.getArray("alvosRastreados").orElse(ListaApresentacao.empty());
		Set<String> alvos = new LinkedHashSet<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
				alvos.add(texto.value().trim());
			} else if (valor != null) {
				String alvo = String.valueOf(valor.toJavaObject()).trim();
				if (!alvo.isBlank() && !"null".equals(alvo)) {
					alvos.add(alvo);
				}
			}
		}
		return Set.copyOf(alvos);
	}
}
