package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.Disponibilidade;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoPorto;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Monta o contexto dos menus flutuantes (ações e zona) a partir de um retrato
 * neutro da partida. Não conhece geometria de renderização: o painel clássico
 * e a view isométrica alimentam o mesmo helper com suas listas de zonas,
 * portos, navios e NPCs, mantendo regras e textos de menu em um único lugar.
 */
final class ContextoMenuTabuleiro {

	record ZonaMenu(String id, String nome, List<String> adjacentes) {

		ZonaMenu {
			id = id == null ? "" : id;
			nome = nome == null ? "" : nome;
			adjacentes = adjacentes == null ? List.of() : List.copyOf(adjacentes);
		}
	}

	record PortoMenu(String id, String nome, String zona, String nacionalidade) {

		PortoMenu {
			id = id == null ? "" : id;
			nome = nome == null ? "" : nome;
			zona = zona == null ? "" : zona;
			nacionalidade = nacionalidade == null ? "" : nacionalidade;
		}
	}

	record NavioMenu(String jogador, String zona, String porto, String local, boolean proprio) {

		NavioMenu {
			jogador = jogador == null ? "" : jogador;
			zona = zona == null ? "" : zona;
			porto = porto == null ? "" : porto;
			local = local == null ? "" : local;
		}

		boolean emPorto() {
			return "PORTO".equalsIgnoreCase(local);
		}
	}

	record NpcMenu(String id, String capitao, String categoria, String embarcacaoRotulo, String zona) {

		NpcMenu {
			id = id == null ? "" : id;
			capitao = capitao == null ? "" : capitao;
			categoria = categoria == null ? "" : categoria;
			embarcacaoRotulo = embarcacaoRotulo == null ? "" : embarcacaoRotulo;
			zona = zona == null ? "" : zona;
		}
	}

	record Visao(ObjetoApresentacao publica, ObjetoApresentacao privada, String meuJogadorId,
			Map<String, String> nomesJogadores, List<ZonaMenu> zonas, List<PortoMenu> portos,
			List<NavioMenu> navios, List<NpcMenu> npcs) {

		Visao {
			publica = publica == null ? ObjetoApresentacao.empty() : publica;
			privada = privada == null ? ObjetoApresentacao.empty() : privada;
			meuJogadorId = meuJogadorId == null ? "" : meuJogadorId;
			nomesJogadores = nomesJogadores == null ? Map.of() : Map.copyOf(nomesJogadores);
			zonas = zonas == null ? List.of() : List.copyOf(zonas);
			portos = portos == null ? List.of() : List.copyOf(portos);
			navios = navios == null ? List.of() : List.copyOf(navios);
			npcs = npcs == null ? List.of() : List.copyOf(npcs);
		}
	}

	record Turno(boolean partidaEncerrada, String jogadorAtivo, String aguardandoJogador, int acoesRestantes,
			boolean modoTeste, boolean sessaoPortoAtiva, Set<String> alvosRastreados,
			Set<String> atividadesPortoUtilizadas) {

		Turno {
			jogadorAtivo = jogadorAtivo == null ? "" : jogadorAtivo;
			aguardandoJogador = aguardandoJogador == null ? "" : aguardandoJogador;
			alvosRastreados = alvosRastreados == null ? Set.of() : Set.copyOf(alvosRastreados);
			atividadesPortoUtilizadas = atividadesPortoUtilizadas == null ? Set.of()
					: Set.copyOf(atividadesPortoUtilizadas);
		}
	}

	record Privado(boolean tripulacaoDisponivel, int tripulacaoAtual, int capacidadeTripulacao,
			boolean temMercadoriaParaVender, ObjetoApresentacao rumorAtivo, ObjetoApresentacao missaoAtiva,
			ObjetoApresentacao decisaoPendente, boolean podeEnterrarOuro, String motivoEnterrarOuro,
			boolean podeDeclararVitoria) {

		Privado {
			rumorAtivo = rumorAtivo == null ? ObjetoApresentacao.empty() : rumorAtivo;
			missaoAtiva = missaoAtiva == null ? ObjetoApresentacao.empty() : missaoAtiva;
			decisaoPendente = decisaoPendente == null ? ObjetoApresentacao.empty() : decisaoPendente;
			motivoEnterrarOuro = motivoEnterrarOuro == null ? "" : motivoEnterrarOuro;
		}
	}

	record Estado(Visao visao, Turno turno, Privado privado) {

		Estado {
			visao = visao == null ? new Visao(null, null, null, null, null, null, null, null) : visao;
			turno = turno == null ? new Turno(false, null, null, 0, false, false, null, null) : turno;
			privado = privado == null ? new Privado(false, 0, 0, false, null, null, null, true, null, false)
					: privado;
		}

		static Estado vazio() {
			return new Estado(null, null, null);
		}
	}

	private final Catalogo catalogo;
	private final Function<ZonaMenu, String> rotuloZona;
	private final Function<PortoMenu, String> rotuloPorto;

	ContextoMenuTabuleiro(Catalogo catalogo, Function<ZonaMenu, String> rotuloZona,
			Function<PortoMenu, String> rotuloPorto) {
		this.catalogo = catalogo;
		this.rotuloZona = rotuloZona == null ? ZonaMenu::nome : rotuloZona;
		this.rotuloPorto = rotuloPorto == null ? PortoMenu::nome : rotuloPorto;
	}

	MenuAcoesFlutuante.Contexto contexto(Estado estado, NavioMenu navio) {
		if (navio == null) {
			return MenuAcoesFlutuante.Contexto.vazio();
		}
		Estado atual = estado == null ? Estado.vazio() : estado;
		Visao visao = atual.visao();
		Turno turno = atual.turno();
		Privado privado = atual.privado();
		boolean emPorto = navio.emPorto();
		boolean portoAberto = turno.sessaoPortoAtiva() && emPorto;
		String aviso = null;
		if (turno.partidaEncerrada()) {
			aviso = "Partida encerrada";
		} else if (visao.meuJogadorId().isBlank()) {
			aviso = "Aguardando partida";
		} else if (!turno.aguardandoJogador().isBlank()) {
			aviso = "Decisão pendente";
		} else if (!visao.meuJogadorId().equals(turno.jogadorAtivo())) {
			aviso = "Aguardando sua vez";
		} else if (turno.acoesRestantes() <= 0 && !portoAberto) {
			aviso = "Sem ações restantes";
		}
		boolean podeAgir = !visao.meuJogadorId().isBlank()
				&& !turno.partidaEncerrada()
				&& visao.meuJogadorId().equals(turno.jogadorAtivo())
				&& turno.aguardandoJogador().isBlank();
		String zonaId = navio.zona();
		String portoZonaId = "";
		String nomePortoZona = "";
		if (!emPorto) {
			PortoMenu portoDaZona = portoDaZona(atual, navio, zonaId);
			if (portoDaZona != null) {
				portoZonaId = portoDaZona.id();
				nomePortoZona = rotuloPorto.apply(portoDaZona);
			}
		}
		String portoAtualId = portoAtualId(atual, navio, emPorto);
		List<MenuAcoesFlutuante.OpcaoMissao> missoesPorto = missoesDisponiveisNoPorto(atual, portoAtualId);
		String motivoMissao = motivoMissaoIndisponivel(atual, missoesPorto);
		String motivoRecrutar = motivoRecrutarIndisponivel(atual);
		String motivoVender = motivoVenderIndisponivel(atual);
		MenuAcoesFlutuante.RumorMenu rumorMenu = montarRumorMenu(atual, emPorto, portoAtualId, zonaId);
		MenuAcoesFlutuante.MissaoMenu missaoMenu = montarMissaoMenu(atual, emPorto, portoAtualId, zonaId);
		return new MenuAcoesFlutuante.Contexto(podeAgir, emPorto, aviso, destinosMenu(atual, navio), zonaId,
				portoZonaId, nomePortoZona, alvosRastrearMenu(atual, zonaId), missoesPorto, motivoMissao,
				motivoRecrutar, rumorMenu, missaoMenu, turno.acoesRestantes() > 0,
				montarDecisaoMenu(atual), motivoVender, turno.modoTeste(), privado.podeEnterrarOuro(),
				privado.motivoEnterrarOuro(), privado.podeDeclararVitoria());
	}

	List<ModeloItemZona> itensZona(Estado estado, String zonaId) {
		Visao visao = estado == null ? Estado.vazio().visao() : estado.visao();
		return ItensZona.coletar(visao.publica(), zonaId, visao.nomesJogadores(), catalogo,
				visao.privada(), visao.meuJogadorId());
	}

	List<MenuZonaFlutuante.Rota> rotasParaZona(Estado estado, MenuAcoesFlutuante.Contexto contexto,
			String zonaId, boolean movimentoEmAndamento) {
		if (contexto == null || movimentoEmAndamento || !contexto.podeConsumirAcao() || contexto.emPorto()) {
			return List.of();
		}
		Estado atual = estado == null ? Estado.vazio() : estado;
		List<MenuZonaFlutuante.Rota> rotas = new ArrayList<>();
		coletarRotas(atual, contexto.destinos(), zonaId, rotas);
		rotas.sort(Comparator.comparingInt((MenuZonaFlutuante.Rota rota) -> rota.destino().rota().size())
				.thenComparing(rota -> String.join("/", rota.destino().rota())));
		return List.copyOf(rotas);
	}

	private PortoMenu portoDaZona(Estado estado, NavioMenu navio, String zonaId) {
		String portoAtual = navio.porto();
		for (PortoMenu porto : estado.visao().portos()) {
			if ((!portoAtual.isBlank() && porto.id().equals(portoAtual))
					|| (!zonaId.isBlank() && porto.zona().equals(zonaId))) {
				return porto;
			}
		}
		return null;
	}

	private String portoAtualId(Estado estado, NavioMenu navio, boolean emPorto) {
		if (!emPorto) {
			return "";
		}
		if (!navio.porto().isBlank()) {
			return navio.porto();
		}
		return estado.visao().publica().getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(estado.visao().meuJogadorId()))
				.flatMap(posicao -> posicao.getString("porto"))
				.orElse("");
	}

	private List<MenuAcoesFlutuante.OpcaoMissao> missoesDisponiveisNoPorto(Estado estado, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return List.of();
		}
		List<MenuAcoesFlutuante.OpcaoMissao> lista = new ArrayList<>();
		for (ValorApresentacao valor : estado.visao().publica().getArray("missoes")
				.orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao missao)) {
				continue;
			}
			if (!"DISPONIVEL".equalsIgnoreCase(missao.getString("status").orElse(""))) {
				continue;
			}
			if (!portoId.equals(missao.getString("porto").orElse(""))) {
				continue;
			}
			if (!missao.getBoolean("dadosProvisorios").orElse(true)) {
				continue;
			}
			String id = missao.getString("id").orElse("");
			if (id.isBlank()) {
				continue;
			}
			String nome = missao.getString("nome").orElse("");
			if (nome.isBlank()) {
				nome = id;
			}
			String pericia = missao.getString("requisitoPericia").orElse("");
			String detalhe = pericia.isBlank() ? "" : "Teste de " + rotuloPericia(pericia);
			lista.add(new MenuAcoesFlutuante.OpcaoMissao(id, nome, detalhe));
		}
		return List.copyOf(lista);
	}

	private String motivoMissaoIndisponivel(Estado estado,
			List<MenuAcoesFlutuante.OpcaoMissao> missoesPorto) {
		Disponibilidade disponibilidade = PrevisaoPorto.reivindicarMissaoNoMenu(
				estado.turno().atividadesPortoUtilizadas().stream()
						.anyMatch(chave -> chave.equalsIgnoreCase("MISSAO")),
				missoesPorto == null ? 0 : missoesPorto.size());
		return disponibilidade.motivoOuVazio();
	}

	private static String rotuloPericia(String pericia) {
		return switch (pericia == null ? "" : pericia.trim().toUpperCase(Locale.ROOT)) {
			case "NAVEGACAO" -> "Navegação";
			case "RASTREAR" -> "Rastrear";
			case "LIDERANCA" -> "Liderança";
			case "INFLUENCIA" -> "Influência";
			default -> pericia == null ? "" : pericia;
		};
	}

	private boolean alvoBloqueado(Estado estado, String alvo, String chave) {
		return estado.turno().alvosRastreados().contains(alvo)
				|| estado.turno().alvosRastreados().contains(chave);
	}

	private List<MenuAcoesFlutuante.OpcaoRastrear> alvosRastrearMenu(Estado estado, String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return List.of();
		}
		Visao visao = estado.visao();
		List<MenuAcoesFlutuante.OpcaoRastrear> alvos = new ArrayList<>();
		for (NavioMenu outro : visao.navios()) {
			if (outro.proprio() || !zonaId.equals(outro.zona())
					|| !"MAR".equalsIgnoreCase(outro.local())) {
				continue;
			}
			String id = outro.jogador();
			if (id.isBlank()) {
				continue;
			}
			boolean bloqueado = alvoBloqueado(estado, id, "JOGADOR:" + id);
			String nome = visao.nomesJogadores().getOrDefault(id, id);
			alvos.add(new MenuAcoesFlutuante.OpcaoRastrear(MenuAcoesFlutuante.TipoAlvoRastrear.JOGADOR, id,
					nome, bloqueado ? "Já rastreado neste turno" : "Em mar", !bloqueado));
		}
		for (NpcMenu npc : visao.npcs()) {
			if (!zonaId.equals(npc.zona()) || npc.id().isBlank()) {
				continue;
			}
			boolean bloqueado = alvoBloqueado(estado, npc.id(), "NPC:" + npc.id());
			String rotulo = npc.capitao().isBlank() ? npc.id() : npc.capitao();
			String detalhe = bloqueado ? "Já rastreado neste turno"
					: (npc.embarcacaoRotulo().isBlank() ? npc.categoria() : npc.embarcacaoRotulo());
			alvos.add(new MenuAcoesFlutuante.OpcaoRastrear(MenuAcoesFlutuante.TipoAlvoRastrear.NPC, npc.id(),
					rotulo, detalhe, !bloqueado));
		}
		ObjetoApresentacao publica = visao.publica();
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		ListaApresentacao mercadores = publica.getArray("mercadoresPorZona").isPresent()
				? publica.getArray("mercadoresPorZona").get()
				: mesa.getArray("mercadoresPorZona").orElse(ListaApresentacao.empty());
		for (ValorApresentacao valor : mercadores.values()) {
			if (!(valor instanceof ObjetoApresentacao mercador)) {
				continue;
			}
			if (!zonaId.equals(mercador.getString("zona").orElse(""))
					|| !mercador.getBoolean("presente").orElse(false)) {
				continue;
			}
			String alvo = "MERCADOR-" + zonaId;
			boolean bloqueado = alvoBloqueado(estado, alvo, "MERCADOR:" + zonaId);
			alvos.add(new MenuAcoesFlutuante.OpcaoRastrear(MenuAcoesFlutuante.TipoAlvoRastrear.MERCADOR,
					alvo, "Ficha de Mercador",
					bloqueado ? "Já rastreado neste turno" : "Carga desconhecida", !bloqueado));
		}
		return List.copyOf(alvos);
	}

	private List<MenuAcoesFlutuante.OpcaoMover> destinosMenu(Estado estado, NavioMenu navio) {
		String zonaId = navio.zona();
		if (navio.emPorto()) {
			return List.of();
		}
		return destinosMenu(estado, zonaId, List.of(zonaId), Math.min(3, estado.turno().acoesRestantes()));
	}

	private List<MenuAcoesFlutuante.OpcaoMover> destinosMenu(Estado estado, String zonaId,
			List<String> visitadas, int restantes) {
		List<MenuAcoesFlutuante.OpcaoMover> destinos = new ArrayList<>();
		if (restantes <= 0) {
			return List.of();
		}
		ZonaMenu zonaAtual = zonaPorId(estado, zonaId);
		if (zonaAtual != null) {
			for (String adjacente : zonaAtual.adjacentes()) {
				ZonaMenu zonaAdjacente = zonaPorId(estado, adjacente);
				if (zonaAdjacente == null || visitadas.contains(adjacente)) {
					continue;
				}
				List<String> caminho = new ArrayList<>(visitadas);
				caminho.add(adjacente);
				destinos.add(new MenuAcoesFlutuante.OpcaoMover(zonaAdjacente.id(), "",
						rotuloZona.apply(zonaAdjacente), "Mar",
						List.copyOf(caminho.subList(1, caminho.size())),
						destinosMenu(estado, adjacente, caminho, restantes - 1)));
			}
		}
		return List.copyOf(destinos);
	}

	private void coletarRotas(Estado estado, List<MenuAcoesFlutuante.OpcaoMover> opcoes, String zonaId,
			List<MenuZonaFlutuante.Rota> rotas) {
		for (MenuAcoesFlutuante.OpcaoMover opcao : opcoes) {
			if (opcao.zona().equals(zonaId)) {
				List<String> etapas = new ArrayList<>();
				for (String id : opcao.rota()) {
					ZonaMenu zona = zonaPorId(estado, id);
					etapas.add(id + " — " + (zona == null ? id : rotuloZona.apply(zona)));
				}
				rotas.add(new MenuZonaFlutuante.Rota(opcao, etapas));
			}
			coletarRotas(estado, opcao.proximas(), zonaId, rotas);
		}
	}

	private static ZonaMenu zonaPorId(Estado estado, String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return null;
		}
		for (ZonaMenu zona : estado.visao().zonas()) {
			if (zona.id().equals(zonaId)) {
				return zona;
			}
		}
		return null;
	}

	private MenuAcoesFlutuante.RumorMenu montarRumorMenu(Estado estado, boolean emPorto,
			String portoAtualId, String zonaId) {
		ObjetoApresentacao rumorAtivo = estado.privado().rumorAtivo();
		if (rumorAtivo.isEmpty()) {
			return null;
		}
		String id = rumorAtivo.getString("id").orElse("");
		if (id.isBlank()) {
			return null;
		}
		String acao = rumorAtivo.getString("acao").orElse("");
		String local = rumorAtivo.getString("local").orElse("");
		boolean paraPorto = "PORTO".equalsIgnoreCase(acao);
		boolean paraRastrear = "RASTREAR".equalsIgnoreCase(acao);
		if (!paraPorto && !paraRastrear) {
			return null;
		}
		String nome = rumorAtivo.getString("nome").orElse("");
		String pericia = rumorAtivo.getString("pericia").orElse("");
		String motivo = motivoRumorBloqueado(estado, paraPorto);
		if (motivo.isBlank()) {
			if (paraPorto) {
				if (local.isBlank()) {
					motivo = "Rumor sem porto informado";
				} else if (!emPorto) {
					motivo = "Investigar exige atracar em " + rotuloPortoMissao(estado, local);
				} else if (!local.equals(portoAtualId)) {
					motivo = "Investigar exige estar no porto " + rotuloPortoMissao(estado, local);
				}
			} else {
				String nomeZona = RotulosMapa.nomeZona(catalogo, local, local);
				if (local.isBlank()) {
					motivo = "Rumor sem zona informada";
				} else if (emPorto || !local.equals(zonaId)) {
					motivo = "Investigar exige estar no mar da zona "
							+ (nomeZona.isBlank() ? local : nomeZona);
				}
			}
		}
		return new MenuAcoesFlutuante.RumorMenu(id, nome, local, acao, pericia, motivo, true);
	}

	private String motivoRumorBloqueado(Estado estado, boolean paraPorto) {
		ObjetoApresentacao rumorAtivo = estado.privado().rumorAtivo();
		if (!rumorAtivo.getBoolean("dadosProvisorios").orElse(true)) {
			String motivo = rumorAtivo.getString("motivoPlaceholder").orElse("");
			return motivo.isBlank() ? "Rumor sem dados estruturados (placeholder)"
					: "Rumor placeholder: " + motivo;
		}
		if (paraPorto && estado.turno().atividadesPortoUtilizadas().stream()
				.anyMatch(chave -> chave.equalsIgnoreCase(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR))) {
			return "Já investigou um rumor neste turno";
		}
		return "";
	}

	private MenuAcoesFlutuante.DecisaoMenu montarDecisaoMenu(Estado estado) {
		ObjetoApresentacao decisaoPendente = estado.privado().decisaoPendente();
		if (decisaoPendente.isEmpty()) {
			return null;
		}
		String id = decisaoPendente.getString("id").orElse("");
		if (id.isBlank()) {
			return null;
		}
		List<String> opcoes = new ArrayList<>();
		for (ValorApresentacao valor : decisaoPendente.getArray("opcoes")
				.orElse(ListaApresentacao.empty()).values()) {
			String opcao = valor instanceof TextoApresentacao texto ? texto.value()
					: valor == null ? "" : String.valueOf(valor.toJavaObject());
			if (!opcao.isBlank()) {
				opcoes.add(opcao.trim());
			}
		}
		List<Integer> dados = new ArrayList<>();
		for (ValorApresentacao valor : decisaoPendente.getArray("dadosSelecionaveis")
				.orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof NumeroApresentacao numero) {
				dados.add(numero.value().intValue());
			} else if (valor != null) {
				try {
					dados.add(Integer.parseInt(String.valueOf(valor.toJavaObject()).trim()));
				} catch (NumberFormatException ignorada) {
					// índice inválido ignorado
				}
			}
		}
		return new MenuAcoesFlutuante.DecisaoMenu(id,
				decisaoPendente.getString("descricao").orElse(""), opcoes, dados);
	}

	private MenuAcoesFlutuante.MissaoMenu montarMissaoMenu(Estado estado, boolean emPorto,
			String portoAtualId, String zonaId) {
		ObjetoApresentacao missaoAtiva = estado.privado().missaoAtiva();
		if (missaoAtiva.isEmpty()) {
			return null;
		}
		String id = missaoAtiva.getString("id").orElse("");
		if (id.isBlank()) {
			return null;
		}
		Carta carta = localizarCartaMissao(id);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		String conclusao = missaoAtiva.getString("conclusao").orElse("");
		if (conclusao.isBlank() && detalhes != null && detalhes.conclusaoMissao() != null) {
			conclusao = detalhes.conclusaoMissao().name();
		}
		boolean paraPorto = switch (conclusao) {
			case "ACAO_PORTO", "TRANSPORTE_ENTRE_PORTOS", "SEQUENCIA_DE_TESTES", "PROGRESSO_EM_PORTOS" -> true;
			default -> false;
		};
		boolean paraRastrear = "RASTREAR_NO_MAR".equals(conclusao);
		if (!paraPorto && !paraRastrear) {
			return null;
		}
		String nome = missaoAtiva.getString("nome").orElse("");
		if (nome.isBlank() && detalhes != null) {
			nome = detalhes.nome();
		}
		if (nome.isBlank()) {
			nome = id;
		}
		String localConclusao = missaoAtiva.getString("localConclusao").orElse("");
		if (localConclusao.isBlank() && detalhes != null) {
			localConclusao = detalhes.localConclusao();
		}
		String pericia = missaoAtiva.getString("requisitoPericia").orElse("");
		if (pericia.isBlank() && detalhes != null && detalhes.pericia() != null) {
			pericia = detalhes.pericia().name();
		}
		boolean dadosProvisorios = missaoAtiva.getBoolean("dadosProvisorios").orElse(true);
		int postos = missaoAtiva.getNumber("postosEstabelecidos").map(BigDecimal::intValue).orElse(0);
		int postosNecessarios = missaoAtiva.getNumber("postosNecessarios").map(BigDecimal::intValue)
				.orElse(detalhes == null ? 0 : inteiroMeta(detalhes, "postos", 0));
		String motivo = "";
		if (!dadosProvisorios) {
			String motivoPlaceholder = missaoAtiva.getString("motivoPlaceholder").orElse("");
			motivo = motivoPlaceholder.isBlank() ? "Missão sem dados para jogar (placeholder)"
					: "Missão placeholder: " + motivoPlaceholder;
		} else if (paraPorto) {
			if (!emPorto) {
				motivo = "Atracar em " + rotuloPortoMissao(estado, localConclusao);
			} else {
				boolean progressoPostos = "PROGRESSO_EM_PORTOS".equals(conclusao)
						&& postosNecessarios > 0 && postos < postosNecessarios;
				if (estado.turno().atividadesPortoUtilizadas().stream()
						.anyMatch(chave -> chave.equalsIgnoreCase(AcaoPorto.ATIVIDADE_MISSAO))) {
					motivo = "Atividade de porto já usada";
				} else if (!estado.turno().sessaoPortoAtiva()
						&& estado.visao().publica().getBoolean("acaoPortoUtilizada").orElse(false)) {
					motivo = "Ação de porto já utilizada neste turno";
				} else if (progressoPostos) {
					ZonaMapa porto = catalogo == null || catalogo.mapa() == null ? null
							: catalogo.mapa().portosPorId().get(portoAtualId);
					if (porto == null || porto.nacao() == Nacao.HOLANDA) {
						motivo = "Estabeleça postos em portos não holandeses";
					} else if (missaoAtiva.getArray("portosComPostos")
							.orElse(ListaApresentacao.empty()).values().stream()
							.anyMatch(valor -> portoAtualId.equals(String.valueOf(valor.toJavaObject())))) {
						motivo = "Já existe um posto neste porto";
					}
				} else if (!portoCasaConclusao(estado, portoAtualId, localConclusao, detalhes)) {
					motivo = "Concluir em " + rotuloPortoMissao(estado, localConclusao);
				}
			}
		} else if (paraRastrear) {
			String zonaConclusao = missaoAtiva.getString("conclusaoZona").orElse("");
			if (zonaConclusao.isBlank() && detalhes != null) {
				zonaConclusao = detalhes.metadado("conclusao-zona");
			}
			zonaConclusao = zonaConclusao == null ? "" : zonaConclusao.trim();
			if (zonaConclusao.isBlank()) {
				return null;
			}
			if (emPorto || zonaId == null || !zonaConclusao.equals(zonaId)) {
				motivo = "Rastrear exige estar no mar da zona "
						+ RotulosMapa.nomeZona(catalogo, zonaConclusao, zonaConclusao);
			}
		}
		return new MenuAcoesFlutuante.MissaoMenu(id, nome, conclusao, localConclusao, pericia,
				dadosProvisorios, postos, postosNecessarios, motivo);
	}

	private boolean portoCasaConclusao(Estado estado, String portoAtualId, String localConclusao,
			DetalhesCarta detalhes) {
		if (localConclusao == null || localConclusao.isBlank()) {
			return portoAtualId != null && !portoAtualId.isBlank();
		}
		if (localConclusao.equals(portoAtualId)) {
			return true;
		}
		return detalhes != null
				&& EfeitoCarta.CARGA_PRECIOSA.equals(detalhes.efeito().codigo())
				&& portoEhFrances(estado, portoAtualId);
	}

	private boolean portoEhFrances(Estado estado, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return false;
		}
		for (PortoMenu porto : estado.visao().portos()) {
			if (porto.id().equals(portoId)) {
				return "FRANCA".equalsIgnoreCase(porto.nacionalidade());
			}
		}
		return false;
	}

	private Carta localizarCartaMissao(String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return null;
		}
		for (Carta carta : catalogo.cartas(TipoCarta.MISSAO)) {
			if (carta.id().equals(id)) {
				return carta;
			}
		}
		return null;
	}

	private String rotuloPortoMissao(Estado estado, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "?";
		}
		for (PortoMenu porto : estado.visao().portos()) {
			if (porto.id().equals(portoId)) {
				return rotuloPorto.apply(porto);
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(portoId);
			if (zona != null) {
				String nome = zona.porto().isBlank() ? zona.nome() : zona.porto();
				return nome.replaceAll("\\s+", " ").trim();
			}
		}
		return portoId;
	}

	private static int inteiroMeta(DetalhesCarta detalhes, String chave, int padrao) {
		String valor = detalhes == null ? null : detalhes.metadado(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	private String motivoVenderIndisponivel(Estado estado) {
		Disponibilidade disponibilidade = PrevisaoPorto.venderNoMenu(
				estado.turno().atividadesPortoUtilizadas().stream()
						.anyMatch(chave -> chave.equalsIgnoreCase("VENDER")),
				estado.privado().temMercadoriaParaVender());
		return disponibilidade.motivoOuVazio();
	}

	private String motivoRecrutarIndisponivel(Estado estado) {
		Disponibilidade disponibilidade = PrevisaoPorto.recrutarNoMenu(
				estado.turno().atividadesPortoUtilizadas().stream()
						.anyMatch(chave -> chave.equalsIgnoreCase("RECRUTAR")),
				estado.privado().tripulacaoDisponivel(), estado.privado().capacidadeTripulacao(),
				estado.privado().tripulacaoAtual());
		return disponibilidade.motivoOuVazio();
	}
}
