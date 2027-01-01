package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Menu flutuante de ações do jogador desenhado sobre o tabuleiro: aberto ao
 * clicar no navio, mostra Mover, Atracar/Desatracar, Rastrear, Porto, Missão e
 * Rumor (quando aplicáveis), Declarar vitória (quando o jogador é elegível e
 * está na sua vez) e Passar a vez; ao passar o mouse em Mover lista
 * as zonas adjacentes, em Porto lista as atividades de porto, em Missão lista
 * as ações de obter/resolver missão e em Rumor a ação de investigar o rumor
 * ativo.
 */
final class MenuAcoesFlutuante {

	enum AcaoPrincipal {
		MOVER, ATRACAR, RASTREAR, PORTO, MISSAO, RUMOR, PASSAR, DECISAO, DECLARAR_VITORIA
	}

	enum TipoAlvoRastrear {
		JOGADOR("Outro Jogador"), NPC("NPC"), MERCADOR("Mercador");

		private final String rotulo;

		TipoAlvoRastrear(String rotulo) {
			this.rotulo = rotulo;
		}

		String rotulo() {
			return rotulo;
		}
	}

	record OpcaoMover(String zona, String porto, String rotulo, String detalhe,
			List<String> rota, List<OpcaoMover> proximas) {

		OpcaoMover {
			rota = List.copyOf(rota);
			proximas = List.copyOf(proximas);
		}

		OpcaoMover(String zona, String porto, String rotulo, String detalhe) {
			this(zona, porto, rotulo, detalhe, List.of(zona), List.of());
		}

		String rotuloCompleto() {
			return detalhe == null || detalhe.isBlank() ? rotulo : rotulo + " (" + detalhe + ")";
		}
	}

	record OpcaoMissao(String id, String rotulo, String detalhe) {

		OpcaoMissao {
			id = id == null ? "" : id.trim();
			rotulo = rotulo == null ? "" : rotulo.trim();
			detalhe = detalhe == null ? "" : detalhe.trim();
		}

		String rotuloCompleto() {
			return detalhe.isBlank() ? rotulo : rotulo + " — " + detalhe;
		}
	}

	record OpcaoRastrear(TipoAlvoRastrear tipo, String alvo, String rotulo, String detalhe,
			boolean habilitado) {

		OpcaoRastrear {
			tipo = tipo == null ? TipoAlvoRastrear.MERCADOR : tipo;
			alvo = alvo == null ? "" : alvo.trim();
			rotulo = rotulo == null ? "" : rotulo;
			detalhe = detalhe == null ? "" : detalhe;
		}

		String motivo() {
			if (habilitado) {
				return "";
			}
			return detalhe.isBlank() ? "Já rastreado neste turno" : detalhe;
		}
	}

	/**
	 * Rumor ativo do jogador exposto ao menu: {@code resolvivel} indica que a
	 * condição de local/ação do rumor foi satisfeita; {@code motivoBloqueio}
	 * explica por que ele não pode ser jogado agora (placeholder ou atividade
	 * já usada no turno).
	 */
	record RumorMenu(String id, String nome, String local, String acao, String pericia,
			String motivoBloqueio, boolean resolvivel) {

		RumorMenu {
			id = id == null ? "" : id.trim();
			nome = nome == null ? "" : nome.trim();
			local = local == null ? "" : local.trim();
			acao = acao == null ? "" : acao.trim().toUpperCase(java.util.Locale.ROOT);
			pericia = pericia == null ? "" : pericia.trim();
			motivoBloqueio = motivoBloqueio == null ? "" : motivoBloqueio.trim();
		}

		boolean paraPorto() {
			return "PORTO".equals(acao);
		}

		boolean paraRastrear() {
			return "RASTREAR".equals(acao);
		}
	}

	/**
	 * Missão ativa do jogador exposta ao menu: {@code conclusao} decide se ela
	 * aparece no submenu PORTO ou no submenu RASTREAR; {@code motivoBloqueio}
	 * explica por que não pode ser resolvida agora (local, atividade, postos ou
	 * placeholder).
	 */
	record MissaoMenu(String id, String nome, String conclusao, String localConclusao, String pericia,
			boolean dadosProvisorios, int postos, int postosNecessarios, String motivoBloqueio) {

		MissaoMenu {
			id = id == null ? "" : id.trim();
			nome = nome == null ? "" : nome.trim();
			conclusao = conclusao == null ? "" : conclusao.trim().toUpperCase(java.util.Locale.ROOT);
			localConclusao = localConclusao == null ? "" : localConclusao.trim();
			pericia = pericia == null ? "" : pericia.trim();
			motivoBloqueio = motivoBloqueio == null ? "" : motivoBloqueio.trim();
		}

		boolean paraPorto() {
			return switch (conclusao) {
				case "ACAO_PORTO", "TRANSPORTE_ENTRE_PORTOS", "SEQUENCIA_DE_TESTES", "PROGRESSO_EM_PORTOS" -> true;
				default -> false;
			};
		}

		boolean paraRastrear() {
			return "RASTREAR_NO_MAR".equals(conclusao);
		}
	}

	/**
	 * Decisão pendente do próprio jogador exposta ao menu: enquanto ela existe o
	 * servidor recusa qualquer outra ação, portanto o menu oferece as opções da
	 * decisão no lugar de deixar as ações apenas desabilitadas.
	 */
	record DecisaoMenu(String id, String descricao, List<String> opcoes, List<Integer> dadosSelecionaveis) {

		DecisaoMenu {
			id = id == null ? "" : id.trim();
			descricao = descricao == null ? "" : descricao.trim();
			opcoes = opcoes == null ? List.of() : opcoes.stream()
					.filter(opcao -> opcao != null && !opcao.isBlank())
					.map(String::trim)
					.toList();
			dadosSelecionaveis = dadosSelecionaveis == null ? List.of() : List.copyOf(dadosSelecionaveis);
		}

		boolean resolvivel() {
			return !id.isBlank() && !opcoes.isEmpty();
		}

		boolean selecionaDados() {
			return !dadosSelecionaveis.isEmpty();
		}
	}

	record Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
			String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
			List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar,
			RumorMenu rumorMenu, MissaoMenu missaoMenu, boolean acoesDisponiveis, DecisaoMenu decisaoMenu,
			String motivoVender, boolean modoTeste, boolean podeEnterrarOuro, String motivoEnterrarOuro,
			boolean podeDeclararVitoria) {

		Contexto {
			aviso = aviso == null ? "" : aviso;
			destinos = destinos == null ? List.of() : List.copyOf(destinos);
			zona = zona == null ? "" : zona;
			portoZona = portoZona == null ? "" : portoZona;
			nomePortoZona = nomePortoZona == null ? "" : nomePortoZona;
			alvosRastrear = alvosRastrear == null ? List.of() : List.copyOf(alvosRastrear);
			missoesPorto = missoesPorto == null ? List.of() : List.copyOf(missoesPorto);
			motivoMissao = motivoMissao == null ? "" : motivoMissao;
			motivoRecrutar = motivoRecrutar == null ? "" : motivoRecrutar;
			motivoVender = motivoVender == null ? "" : motivoVender;
			motivoEnterrarOuro = motivoEnterrarOuro == null ? "" : motivoEnterrarOuro;
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar,
				RumorMenu rumorMenu, MissaoMenu missaoMenu, boolean acoesDisponiveis, DecisaoMenu decisaoMenu,
				String motivoVender, boolean modoTeste) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, motivoRecrutar, rumorMenu, missaoMenu, acoesDisponiveis,
					decisaoMenu, motivoVender, modoTeste, true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar,
				RumorMenu rumorMenu, MissaoMenu missaoMenu, boolean acoesDisponiveis) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, motivoRecrutar, rumorMenu, missaoMenu, acoesDisponiveis,
					null, "", false, true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar,
				RumorMenu rumorMenu, MissaoMenu missaoMenu) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, motivoRecrutar, rumorMenu, missaoMenu, true, null, "", false,
					true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar,
				RumorMenu rumorMenu) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, motivoRecrutar, rumorMenu, null, true, null, "", false,
					true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao, String motivoRecrutar) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, motivoRecrutar, null, null, true, null, "", false,
					true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear,
				List<OpcaoMissao> missoesPorto, String motivoMissao) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					missoesPorto, motivoMissao, "", null, null, true, null, "", false, true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona, List<OpcaoRastrear> alvosRastrear) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, alvosRastrear,
					List.of(), "", "", null, null, true, null, "", false, true, "", false);
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos,
				String zona, String portoZona, String nomePortoZona) {
			this(podeAgir, emPorto, aviso, destinos, zona, portoZona, nomePortoZona, List.of());
		}

		Contexto(boolean podeAgir, boolean emPorto, String aviso, List<OpcaoMover> destinos) {
			this(podeAgir, emPorto, aviso, destinos, "", "", "", List.of());
		}

		static Contexto vazio() {
			return new Contexto(false, false, "Aguardando partida", List.of(), "", "", "", List.of());
		}

		boolean mostrarDecisao() {
			return decisaoMenu != null && !decisaoMenu.id().isBlank();
		}

		boolean podeResolverDecisao() {
			return decisaoMenu != null && decisaoMenu.resolvivel();
		}

		String motivoDecisao() {
			if (decisaoMenu == null) {
				return "";
			}
			if (decisaoMenu.id().isBlank()) {
				return "Decisão pendente sem identificação";
			}
			if (!decisaoMenu.resolvivel()) {
				return "Use a aba Decisão do painel de ações";
			}
			if (decisaoMenu.selecionaDados()) {
				return "Vazio repete todos os dados; use a aba Decisão para escolher dados";
			}
			return "";
		}

		boolean temPortoNaZona() {
			return !portoZona.isBlank();
		}

		boolean podeAtracar() {
			return !emPorto && !zona.isBlank() && temPortoNaZona();
		}

		boolean podeDesatracar() {
			return emPorto && !zona.isBlank();
		}

		boolean temAlvoRastrearHabilitado() {
			return alvosRastrear.stream().anyMatch(OpcaoRastrear::habilitado);
		}

		boolean todosAlvosRastreados() {
			return !alvosRastrear.isEmpty() && !temAlvoRastrearHabilitado();
		}

		boolean temRumorAtivo() {
			return rumorMenu != null && rumorMenu.resolvivel();
		}

		boolean mostrarRumor() {
			return temRumorAtivo();
		}

		boolean podeResolverRumor() {
			if (!temRumorAtivo()) {
				return false;
			}
			if (rumorMenu.paraPorto()) {
				return podeAgir() && emPorto() && motivoResolverRumor().isBlank();
			}
			return podeConsumirAcao() && !emPorto() && motivoResolverRumor().isBlank();
		}

		String motivoRumorPrincipal() {
			if (!temRumorAtivo()) {
				return "";
			}
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			return motivoResolverRumor();
		}

		boolean podeConsumirAcao() {
			return podeAgir() && acoesDisponiveis;
		}

		boolean podeEnterrarOuroPorto() {
			return podeAgir() && emPorto() && podeEnterrarOuro;
		}

		String motivoEnterrarOuroIndisponivel() {
			if (!podeEnterrarOuro) {
				return motivoEnterrarOuro.isBlank()
						? "Não é possível enterrar ouro neste local" : motivoEnterrarOuro;
			}
			return "";
		}

		boolean podePassar() {
			if (modoTeste) {
				return podeAgir();
			}
			if (acoesDisponiveis) {
				return false;
			}
			return podeAgir()
					|| "Sem ações restantes".equals(aviso);
		}

		String motivoPassarIndisponivel() {
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			return podePassar() ? "" : "Disponível após usar todas as ações";
		}

		String rotuloResolverRumor() {
			return "RESOLVER RUMOR";
		}

		String motivoResolverRumor() {
			if (rumorMenu == null) {
				return "";
			}
			if (!rumorMenu.motivoBloqueio().isBlank()) {
				return rumorMenu.motivoBloqueio();
			}
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (rumorMenu.paraPorto() && !emPorto()) {
				return "Investigar exige atracar no porto do rumor";
			}
			if (rumorMenu.paraRastrear() && emPorto()) {
				return "Investigar exige estar no mar da zona do rumor";
			}
			if (rumorMenu.paraRastrear() && !acoesDisponiveis) {
				return "Sem ações disponíveis";
			}
			return "";
		}

		boolean temMissaoNoPorto() {
			return emPorto && missaoMenu != null && missaoMenu.paraPorto();
		}

		boolean temMissaoNoMar() {
			return !emPorto && missaoMenu != null && missaoMenu.paraRastrear();
		}

		boolean temMissaoAtiva() {
			return missaoMenu != null && (missaoMenu.paraPorto() || missaoMenu.paraRastrear());
		}

		boolean mostrarMissao() {
			return emPorto || temMissaoAtiva();
		}

		boolean podeResolverMissaoAtiva() {
			if (missaoMenu == null) {
				return false;
			}
			return missaoMenu.paraPorto() ? podeResolverMissaoNoPorto() : podeResolverMissaoNoMar();
		}

		boolean podeAcaoDeMissao() {
			return podeReivindicarMissao() || podeResolverMissaoAtiva();
		}

		String motivoMissaoPrincipal() {
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (temMissaoAtiva()) {
				String motivo = motivoResolverMissao();
				if (!motivo.isBlank()) {
					return motivo;
				}
			}
			if (emPorto()) {
				String motivo = motivoMissaoIndisponivel();
				if (!motivo.isBlank()) {
					return motivo;
				}
			}
			return "";
		}

		String rotuloResolverMissaoAtual() {
			if (missaoMenu != null && missaoMenu.paraRastrear()) {
				return rotuloResolverMissaoMar();
			}
			return rotuloResolverMissao();
		}

		boolean podeResolverMissaoNoPorto() {
			return podeAgir() && temMissaoNoPorto() && motivoResolverMissao().isBlank();
		}

		boolean podeResolverMissaoNoMar() {
			return podeConsumirAcao() && temMissaoNoMar() && motivoResolverMissao().isBlank();
		}

		String rotuloResolverMissao() {
			if (missaoMenu != null && "PROGRESSO_EM_PORTOS".equals(missaoMenu.conclusao())
					&& missaoMenu.postosNecessarios() > 0
					&& missaoMenu.postos() < missaoMenu.postosNecessarios()) {
				return "ESTABELECER POSTO";
			}
			return "RESOLVER MISSÃO";
		}

		String rotuloResolverMissaoMar() {
			return "RESOLVER MISSÃO — RASTREAR";
		}

		String motivoResolverMissao() {
			if (missaoMenu == null) {
				return "";
			}
			if (!missaoMenu.motivoBloqueio().isBlank()) {
				return missaoMenu.motivoBloqueio();
			}
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (missaoMenu.paraPorto() && !emPorto()) {
				return "Resolução exige estar atracado no porto "
						+ (missaoMenu.localConclusao().isBlank() ? "de conclusão" : missaoMenu.localConclusao());
			}
			if (missaoMenu.paraRastrear() && emPorto()) {
				return "Resolução exige estar no mar da zona da missão";
			}
			if (missaoMenu.paraRastrear() && !acoesDisponiveis) {
				return "Sem ações disponíveis";
			}
			return "";
		}

		String motivoRastrear() {
			if (!podeConsumirAcao()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (emPorto) {
				return "Indisponível enquanto atracado no porto";
			}
			if (alvosRastrear.isEmpty()) {
				return "Nenhum alvo disponível nesta zona";
			}
			if (!temAlvoRastrearHabilitado()) {
				return "Todos os alvos já foram rastreados neste turno";
			}
			return "Jogadores, NPCs ou Mercador na mesma zona";
		}

		boolean podeReivindicarMissao() {
			return podeAgir() && emPorto() && motivoMissao.isBlank() && !missoesPorto.isEmpty();
		}

		String motivoMissaoIndisponivel() {
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (!emPorto()) {
				return "Indisponível fora do porto";
			}
			if (!motivoMissao.isBlank()) {
				return motivoMissao;
			}
			if (missoesPorto.isEmpty()) {
				return "Nenhuma missão disponível neste porto";
			}
			return "";
		}

		boolean podeRecrutar() {
			return podeAgir() && emPorto() && motivoRecrutar.isBlank();
		}

		String motivoRecrutarIndisponivel() {
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (!emPorto()) {
				return "Indisponível fora do porto";
			}
			return motivoRecrutar;
		}

		boolean podeVender() {
			return podeAgir() && emPorto() && motivoVender.isBlank();
		}

		String motivoVenderIndisponivel() {
			if (!podeAgir()) {
				return aviso.isBlank() ? "Sem ações disponíveis" : aviso;
			}
			if (!emPorto()) {
				return "Indisponível fora do porto";
			}
			return motivoVender;
		}
	}

	interface Ouvinte {
		void aoMover(OpcaoMover destino);

		void aoRastrear();

		default void aoRastrear(String alvo) {
			aoRastrear();
		}

		void aoPorto(String atividade);

		default void aoPortoMissao(String missaoId) {
			aoPorto(AcaoPorto.ATIVIDADE_MISSAO);
		}

		default void aoResolverRumor() {
		}

		default void aoResolverMissao() {
		}

		default void aoAtracar(String zona, String porto) {
		}

		default void aoDesatracar(String zona) {
		}

		default void aoPassar() {
		}

		default void aoResolverDecisao(String decisaoId, String opcao) {
		}

		default void aoDeclararVitoria() {
		}
	}

	record Retangulo(double x, double y, double largura, double altura) {

		boolean contem(double px, double py) {
			return px >= x && px <= x + largura && py >= y && py <= y + altura;
		}

		double centroX() {
			return x + largura / 2.0;
		}

		double centroY() {
			return y + altura / 2.0;
		}
	}

	record ItemPrincipal(AcaoPrincipal acao, String titulo, String subtitulo, Retangulo area, boolean habilitado,
			String dica) {

		ItemPrincipal(AcaoPrincipal acao, String titulo, String subtitulo, Retangulo area, boolean habilitado) {
			this(acao, titulo, subtitulo, area, habilitado, "");
		}
	}

	record ItemSubmenu(String atividade, OpcaoMover destino, OpcaoRastrear alvo, String rotulo,
			String detalhe, Retangulo area, boolean habilitado, boolean cabecalho, String missaoId,
			String opcaoDecisao) {

		ItemSubmenu(String atividade, OpcaoMover destino, OpcaoRastrear alvo, String rotulo, String detalhe,
				Retangulo area, boolean habilitado, boolean cabecalho, String missaoId) {
			this(atividade, destino, alvo, rotulo, detalhe, area, habilitado, cabecalho, missaoId, null);
		}

		ItemSubmenu(String atividade, OpcaoMover destino, String rotulo, Retangulo area, boolean habilitado) {
			this(atividade, destino, null, rotulo, "", area, habilitado, false, null, null);
		}

		static ItemSubmenu decisao(String opcao, String rotulo, boolean habilitado) {
			return new ItemSubmenu(null, null, null, rotulo, "", null, habilitado, false, null, opcao);
		}

		static ItemSubmenu atividade(String atividade, String rotulo, String detalhe, boolean habilitado) {
			return new ItemSubmenu(atividade, null, null, rotulo, detalhe, null, habilitado, false, null);
		}

		static ItemSubmenu rastrear(OpcaoRastrear alvo, String rotulo, String detalhe, boolean habilitado) {
			return new ItemSubmenu(null, null, alvo, rotulo, detalhe, null, habilitado, false, null);
		}

		static ItemSubmenu missao(String atividade, String missaoId, String rotulo, String detalhe,
				Retangulo area, boolean habilitado) {
			return new ItemSubmenu(atividade, null, null, rotulo, detalhe, area, habilitado, false, missaoId);
		}

		static ItemSubmenu resolverRumor(String rotulo, String detalhe, boolean habilitado) {
			return new ItemSubmenu(ATIVIDADE_RESOLVER_RUMOR, null, null, rotulo, detalhe, null, habilitado,
					false, null);
		}

		static ItemSubmenu resolverMissao(String rotulo, String detalhe, boolean habilitado) {
			return new ItemSubmenu(ATIVIDADE_RESOLVER_MISSAO, null, null, rotulo, detalhe, null, habilitado,
					false, null);
		}

		static ItemSubmenu cabecalho(String rotulo, Retangulo area) {
			return new ItemSubmenu(null, null, null, rotulo, "", area, false, true, null);
		}
	}

	record PainelMover(Retangulo caixa, List<ItemSubmenu> itens) {
	}

	record Layout(Retangulo caixaPrincipal, List<ItemPrincipal> itens, Retangulo caixaSubmenu,
			List<ItemSubmenu> submenus, AcaoPrincipal submenu, List<PainelMover> niveisMover) {

		Layout(Retangulo caixaPrincipal, List<ItemPrincipal> itens, Retangulo caixaSubmenu,
				List<ItemSubmenu> submenus, AcaoPrincipal submenu) {
			this(caixaPrincipal, itens, caixaSubmenu, submenus, submenu, List.of());
		}

		boolean dentroDePainel(double x, double y) {
			return caixaPrincipal.contem(x, y) || (caixaSubmenu != null && caixaSubmenu.contem(x, y))
					|| niveisMover.stream().anyMatch(painel -> painel.caixa().contem(x, y));
		}

		int indicePrincipal(double x, double y) {
			for (int i = 0; i < itens.size(); i++) {
				if (itens.get(i).area().contem(x, y)) {
					return i;
				}
			}
			return -1;
		}

		int indiceSubmenu(double x, double y) {
			for (int i = 0; i < submenus.size(); i++) {
				if (submenus.get(i).area().contem(x, y)) {
					return i;
				}
			}
			return -1;
		}
	}

	private record DefinicaoPorto(String atividade, String rotulo, int icone) {
	}

	static final String ATIVIDADE_RESOLVER_RUMOR = "RESOLVER_RUMOR";
	static final String ATIVIDADE_RESOLVER_MISSAO = "RESOLVER_MISSAO";

	private static final List<DefinicaoPorto> ACOES_PORTO = List.of(
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_VENDER, "VENDER MERCADORIA", 0),
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_COMPRAR, "COMPRAR MERCADORIA", 1),
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_ESTALEIRO, "VISITAR O ESTALEIRO", 2),
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_RECRUTAR, "RECRUTAR", 3),
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_RUMOR, "OBTER UM RUMOR", 4),
			new DefinicaoPorto(AcaoPorto.ATIVIDADE_ENTERRAR_OURO, "ENTERRAR OURO", 6));

	private static final double LARGURA_PRINCIPAL = 236;
	private static final double ALTURA_ITEM_PRINCIPAL = 56;
	private static final double ESPACO_PRINCIPAL = 6;
	private static final double PADDING_PRINCIPAL = 9;
	private static final double LARGURA_SUBMENU = 278;
	private static final double ALTURA_ITEM_SUBMENU = 34;
	private static final double ESPACO_SUBMENU = 4;
	private static final double PADDING_SUBMENU = 9;
	private static final double MARGEM_TELA = 8;
	private static final double DISTANCIA_ANCORA = 64;

	private static final Color COR_PAINEL = new Color(8, 20, 32, 235);
	private static final Color COR_BORDA = new Color(0xF2D08A);
	private static final Color COR_TEXTO = new Color(0xF4EAD2);
	private static final Color COR_TEXTO_SECUNDARIO = new Color(0xB9C9D6);
	private static final Color COR_DESABILITADO = new Color(0x7D8B98);
	private static final Color COR_DESTAQUE = new Color(242, 208, 138, 55);
	private static final Color COR_ITEM_FUNDO = new Color(255, 255, 255, 14);
	private static final Color COR_ICONE_FUNDO = new Color(0x0F3A4F);
	private static final Color COR_ICONE_FUNDO_HOVER = new Color(0x1D5A72);

	private static final int ATRASO_RECOLHER_SUBMENU_MS = 180;

	private boolean aberto;
	private Catalogo catalogo;
	private volatile AcaoPrincipal submenuAtivo;
	private AcaoPrincipal principalSobMouse;
	private int submenuSobMouse = -1;
	private final List<Integer> caminhoHoverMover = new ArrayList<>();
	private int nivelHoverMover;
	private AjudaContextual.FocoMenu focoAjuda = AjudaContextual.FocoMenu.nenhum();
	private javax.swing.Timer timerRecolher;
	private Runnable aoMudarMenu = () -> {
	};
	private Consumer<AjudaContextual.FocoMenu> aoMudarFocoAjuda = foco -> {
	};

	void definirCatalogo(Catalogo catalogo) {
		this.catalogo = catalogo;
	}

	void definirAoMudar(Runnable aoMudar) {
		aoMudarMenu = aoMudar == null ? () -> {
		} : aoMudar;
	}

	void definirAoMudarFocoAjuda(Consumer<AjudaContextual.FocoMenu> aoMudar) {
		aoMudarFocoAjuda = aoMudar == null ? foco -> {
		} : aoMudar;
	}

	private void definirFocoAjuda(AjudaContextual.FocoMenu novo) {
		AjudaContextual.FocoMenu normalizado = novo == null ? AjudaContextual.FocoMenu.nenhum() : novo;
		if (normalizado.equals(focoAjuda)) {
			return;
		}
		focoAjuda = normalizado;
		aoMudarFocoAjuda.accept(focoAjuda);
	}

	private void agendarRecolherSubmenu() {
		if (timerRecolher == null) {
			timerRecolher = new javax.swing.Timer(ATRASO_RECOLHER_SUBMENU_MS, evento -> {
				timerRecolher.stop();
				submenuAtivo = null;
				principalSobMouse = null;
				submenuSobMouse = -1;
				caminhoHoverMover.clear();
				definirFocoAjuda(AjudaContextual.FocoMenu.nenhum());
				aoMudarMenu.run();
			});
			timerRecolher.setRepeats(false);
		}
		if (!timerRecolher.isRunning()) {
			timerRecolher.start();
		}
	}

	private void cancelarRecolherSubmenu() {
		if (timerRecolher != null && timerRecolher.isRunning()) {
			timerRecolher.stop();
		}
	}

	boolean isAberto() {
		return aberto;
	}

	AcaoPrincipal submenuAtivo() {
		return submenuAtivo;
	}

	AcaoPrincipal principalSobMouse() {
		return principalSobMouse;
	}

	int submenuSobMouse() {
		return submenuSobMouse;
	}

	void abrir() {
		cancelarRecolherSubmenu();
		aberto = true;
		submenuAtivo = null;
		principalSobMouse = null;
		submenuSobMouse = -1;
		caminhoHoverMover.clear();
		nivelHoverMover = 0;
		definirFocoAjuda(AjudaContextual.FocoMenu.nenhum());
	}

	void fechar() {
		cancelarRecolherSubmenu();
		aberto = false;
		submenuAtivo = null;
		principalSobMouse = null;
		submenuSobMouse = -1;
		caminhoHoverMover.clear();
		nivelHoverMover = 0;
		definirFocoAjuda(AjudaContextual.FocoMenu.nenhum());
	}

	void limparHover() {
		cancelarRecolherSubmenu();
		principalSobMouse = null;
		submenuSobMouse = -1;
		definirFocoAjuda(AjudaContextual.FocoMenu.nenhum());
	}

	boolean clicar(int x, int y, int largura, int altura, int anchorX, int anchorY, Contexto contexto, Ouvinte ouvinte) {
		if (!aberto) {
			return false;
		}
		Contexto ctx = contexto == null ? Contexto.vazio() : contexto;
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY, ctx);
		for (int nivel = layout.niveisMover().size() - 1; nivel >= 0; nivel--) {
			for (ItemSubmenu item : layout.niveisMover().get(nivel).itens()) {
				if (item.area().contem(x, y)) {
					if (item.habilitado() && ouvinte != null) {
						ouvinte.aoMover(item.destino());
					}
					fechar();
					return true;
				}
			}
		}
		int indiceSub = layout.indiceSubmenu(x, y);
		if (indiceSub >= 0) {
			ItemSubmenu item = layout.submenus().get(indiceSub);
			if (item.cabecalho() || !item.habilitado()) {
				return true;
			}
			if (ouvinte != null) {
				if (item.opcaoDecisao() != null && !item.opcaoDecisao().isBlank()) {
					ouvinte.aoResolverDecisao(ctx.decisaoMenu() == null ? "" : ctx.decisaoMenu().id(),
							item.opcaoDecisao());
				} else if (ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade())) {
					ouvinte.aoResolverRumor();
				} else if (ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())) {
					ouvinte.aoResolverMissao();
				} else if (item.missaoId() != null && !item.missaoId().isBlank()) {
					ouvinte.aoPortoMissao(item.missaoId());
				} else if (item.destino() != null) {
					ouvinte.aoMover(item.destino());
				} else if (item.atividade() != null) {
					ouvinte.aoPorto(item.atividade());
				} else if (item.alvo() != null) {
					ouvinte.aoRastrear(item.alvo().alvo());
				}
			}
			fechar();
			return true;
		}
		int indicePrincipal = layout.indicePrincipal(x, y);
		if (indicePrincipal >= 0) {
			ItemPrincipal item = layout.itens().get(indicePrincipal);
			switch (item.acao()) {
			case PASSAR -> {
				if (item.habilitado() && ouvinte != null) {
					ouvinte.aoPassar();
				}
				fechar();
			}
			case DECLARAR_VITORIA -> {
				if (item.habilitado() && ouvinte != null) {
					ouvinte.aoDeclararVitoria();
				}
				fechar();
			}
			case ATRACAR -> {
				if (item.habilitado() && ouvinte != null) {
					if (ctx.emPorto()) {
						ouvinte.aoDesatracar(ctx.zona());
					} else {
						ouvinte.aoAtracar(ctx.zona(), ctx.portoZona());
					}
				}
				fechar();
			}
			default -> {
				if (item.habilitado()) {
					submenuAtivo = item.acao();
					submenuSobMouse = -1;
				}
			}
			}
			return true;
		}
		if (layout.dentroDePainel(x, y)) {
			return true;
		}
		fechar();
		return true;
	}

	boolean moverMouse(int x, int y, int largura, int altura, int anchorX, int anchorY, Contexto contexto) {
		if (!aberto) {
			return false;
		}
		Contexto ctx = contexto == null ? Contexto.vazio() : contexto;
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY, ctx);
		AcaoPrincipal principalAnterior = principalSobMouse;
		AcaoPrincipal submenuAnterior = submenuAtivo;
		int submenuIndiceAnterior = submenuSobMouse;
		List<Integer> caminhoAnterior = List.copyOf(caminhoHoverMover);
		int nivelAnterior = nivelHoverMover;

		int indiceSub = layout.indiceSubmenu(x, y);
		boolean dentroDoPainel = layout.dentroDePainel(x, y);
		if (dentroDoPainel) {
			cancelarRecolherSubmenu();
		}
		int nivelExtra = -1;
		int indiceExtra = -1;
		for (int nivel = layout.niveisMover().size() - 1; nivel >= 0; nivel--) {
			List<ItemSubmenu> itens = layout.niveisMover().get(nivel).itens();
			for (int i = 0; i < itens.size(); i++) {
				if (itens.get(i).area().contem(x, y)) {
					nivelExtra = nivel + 1;
					indiceExtra = i;
					break;
				}
			}
			if (nivelExtra >= 0) {
				break;
			}
		}
		if (nivelExtra >= 0) {
			while (caminhoHoverMover.size() > nivelExtra) {
				caminhoHoverMover.remove(caminhoHoverMover.size() - 1);
			}
			caminhoHoverMover.add(indiceExtra);
			nivelHoverMover = nivelExtra;
			submenuSobMouse = -1;
			principalSobMouse = submenuAtivo;
		} else if (indiceSub >= 0 && submenuAtivo != null) {
			submenuSobMouse = indiceSub;
			principalSobMouse = submenuAtivo;
			if (submenuAtivo == AcaoPrincipal.MOVER) {
				if (caminhoHoverMover.isEmpty() || caminhoHoverMover.get(0) != indiceSub) {
					caminhoHoverMover.clear();
					caminhoHoverMover.add(indiceSub);
				}
				nivelHoverMover = 0;
			}
		} else {
			int indicePrincipal = layout.indicePrincipal(x, y);
			submenuSobMouse = -1;
			if (indicePrincipal >= 0) {
				ItemPrincipal item = layout.itens().get(indicePrincipal);
				AcaoPrincipal acao = item.acao();
				principalSobMouse = acao;
				boolean abreSubmenu = acao == AcaoPrincipal.MOVER || acao == AcaoPrincipal.PORTO
						|| acao == AcaoPrincipal.MISSAO || acao == AcaoPrincipal.RUMOR
						|| (acao == AcaoPrincipal.RASTREAR && item.habilitado())
						|| (acao == AcaoPrincipal.DECISAO && item.habilitado());
				submenuAtivo = abreSubmenu ? acao : null;
				if (acao != AcaoPrincipal.MOVER) {
					caminhoHoverMover.clear();
				}
			} else {
				principalSobMouse = null;
				if (!dentroDoPainel) {
					if (submenuAtivo != null) {
						agendarRecolherSubmenu();
					} else {
						submenuAtivo = null;
					}
				}
			}
		}
		definirFocoAjuda(calcularFocoAjuda(layout, ctx));
		return principalAnterior != principalSobMouse || submenuAnterior != submenuAtivo
				|| submenuIndiceAnterior != submenuSobMouse || nivelAnterior != nivelHoverMover
				|| !caminhoAnterior.equals(caminhoHoverMover);
	}

	private AjudaContextual.FocoMenu calcularFocoAjuda(Layout layout, Contexto ctx) {
		if (submenuSobMouse >= 0 && submenuAtivo != null && submenuSobMouse < layout.submenus().size()) {
			return focoSubmenu(layout.submenus().get(submenuSobMouse), ctx);
		}
		if (principalSobMouse != null) {
			for (ItemPrincipal item : layout.itens()) {
				if (item.acao() == principalSobMouse) {
					return focoPrincipal(item, ctx);
				}
			}
			return focoPrincipalSemItem(principalSobMouse, ctx);
		}
		return AjudaContextual.FocoMenu.nenhum();
	}

	private static AjudaContextual.FocoMenu focoPrincipal(ItemPrincipal item, Contexto ctx) {
		AjudaContextual.TopicoMenu topico = topicoPrincipal(item.acao(), ctx);
		String detalhe = item.habilitado() ? "" : (item.dica().isBlank() ? item.subtitulo() : item.dica());
		return new AjudaContextual.FocoMenu(topico, item.titulo(), detalhe, item.habilitado());
	}

	private static AjudaContextual.FocoMenu focoPrincipalSemItem(AcaoPrincipal acao, Contexto ctx) {
		return new AjudaContextual.FocoMenu(topicoPrincipal(acao, ctx), "", "", true);
	}

	private AjudaContextual.FocoMenu focoSubmenu(ItemSubmenu item, Contexto ctx) {
		if (!item.cabecalho()) {
			if (item.opcaoDecisao() != null && !item.opcaoDecisao().isBlank()) {
				return new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.DECISAO_OPCAO, item.rotulo(),
						item.detalhe(), item.habilitado());
			}
			if (item.destino() != null) {
				return new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.MOVER_DESTINO,
						item.destino().rotuloCompleto(), item.detalhe(), item.habilitado());
			}
			if (ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade())) {
				return new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.INVESTIGAR_RUMOR, item.rotulo(),
						item.detalhe(), item.habilitado());
			}
			if (ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())) {
				return new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.RESOLVER_MISSAO, item.rotulo(),
						item.detalhe(), item.habilitado());
			}
			if (item.missaoId() != null && !item.missaoId().isBlank()) {
				return new AjudaContextual.FocoMenu(AjudaContextual.TopicoMenu.PORTO_REIVINDICAR_MISSAO,
						item.rotulo(), item.detalhe(), item.habilitado());
			}
			AjudaContextual.TopicoMenu atividade = topicoAtividade(item.atividade());
			if (atividade != null) {
				return new AjudaContextual.FocoMenu(atividade, item.rotulo(), item.detalhe(),
						item.habilitado());
			}
			if (item.alvo() != null) {
				AjudaContextual.TopicoMenu topico = switch (item.alvo().tipo()) {
				case JOGADOR -> AjudaContextual.TopicoMenu.RASTREAR_JOGADOR;
				case NPC -> AjudaContextual.TopicoMenu.RASTREAR_NPC;
				case MERCADOR -> AjudaContextual.TopicoMenu.RASTREAR_MERCADOR;
				};
				return new AjudaContextual.FocoMenu(topico, item.rotulo(), item.detalhe(),
						item.habilitado());
			}
		}
		return focoPrincipalSemItem(submenuAtivo, ctx);
	}

	private static AjudaContextual.TopicoMenu topicoPrincipal(AcaoPrincipal acao, Contexto ctx) {
		if (acao == null) {
			return null;
		}
		return switch (acao) {
		case MOVER -> AjudaContextual.TopicoMenu.MOVER;
		case ATRACAR -> ctx.emPorto() ? AjudaContextual.TopicoMenu.DESATRACAR
				: AjudaContextual.TopicoMenu.ATRACAR;
		case RASTREAR -> AjudaContextual.TopicoMenu.RASTREAR;
		case PORTO -> AjudaContextual.TopicoMenu.PORTO;
		case MISSAO -> AjudaContextual.TopicoMenu.MISSAO;
		case RUMOR -> AjudaContextual.TopicoMenu.RUMOR;
		case PASSAR -> AjudaContextual.TopicoMenu.PASSAR;
		case DECISAO -> AjudaContextual.TopicoMenu.DECISAO;
		case DECLARAR_VITORIA -> AjudaContextual.TopicoMenu.DECLARAR_VITORIA;
		};
	}

	private static AjudaContextual.TopicoMenu topicoAtividade(String atividade) {
		if (atividade == null) {
			return null;
		}
		return switch (atividade) {
		case AcaoPorto.ATIVIDADE_VENDER -> AjudaContextual.TopicoMenu.PORTO_VENDER;
		case AcaoPorto.ATIVIDADE_COMPRAR -> AjudaContextual.TopicoMenu.PORTO_COMPRAR;
		case AcaoPorto.ATIVIDADE_ESTALEIRO -> AjudaContextual.TopicoMenu.PORTO_ESTALEIRO;
		case AcaoPorto.ATIVIDADE_RECRUTAR -> AjudaContextual.TopicoMenu.PORTO_RECRUTAR;
		case AcaoPorto.ATIVIDADE_RUMOR -> AjudaContextual.TopicoMenu.PORTO_OBTER_RUMOR;
		case AcaoPorto.ATIVIDADE_MISSAO -> AjudaContextual.TopicoMenu.PORTO_REIVINDICAR_MISSAO;
		case AcaoPorto.ATIVIDADE_ENTERRAR_OURO -> AjudaContextual.TopicoMenu.PORTO_ENTERRAR_OURO;
		default -> null;
		};
	}

	Layout calcularLayout(int largura, int altura, int anchorX, int anchorY, Contexto contexto) {
		Contexto ctx = contexto == null ? Contexto.vazio() : contexto;
		boolean mostrarDecisao = ctx.mostrarDecisao();
		boolean mostrarMissao = ctx.mostrarMissao();
		boolean mostrarRumor = ctx.mostrarRumor();
		boolean mostrarDeclararVitoria = ctx.podeDeclararVitoria();
		int quantidadeItens = 5 + (mostrarMissao ? 1 : 0) + (mostrarRumor ? 1 : 0)
				+ (mostrarDecisao ? 1 : 0) + (mostrarDeclararVitoria ? 1 : 0);
		double alturaPrincipal = PADDING_PRINCIPAL * 2 + quantidadeItens * ALTURA_ITEM_PRINCIPAL
				+ (quantidadeItens - 1) * ESPACO_PRINCIPAL;
		double larguraPainel = Math.max(1, largura);
		double alturaPainel = Math.max(1, altura);
		int profundidadeMover = profundidadeMover(ctx.destinos());
		double larguraColunaMover = Math.min(LARGURA_SUBMENU,
				Math.max(1, (larguraPainel - 2 * MARGEM_TELA - LARGURA_PRINCIPAL) / profundidadeMover));
		double x = anchorX + DISTANCIA_ANCORA;
		if (x + LARGURA_PRINCIPAL > larguraPainel - MARGEM_TELA) {
			x = anchorX - DISTANCIA_ANCORA - LARGURA_PRINCIPAL;
		}
		x = Math.max(MARGEM_TELA, Math.min(x, Math.max(MARGEM_TELA, larguraPainel - LARGURA_PRINCIPAL - MARGEM_TELA)));
		if (profundidadeMover > 1) {
			x = Math.max(MARGEM_TELA, Math.min(x,
					larguraPainel - MARGEM_TELA - LARGURA_PRINCIPAL - larguraColunaMover * profundidadeMover));
		}
		double y = anchorY - alturaPrincipal / 2.0;
		y = Math.max(MARGEM_TELA, Math.min(y, Math.max(MARGEM_TELA, alturaPainel - alturaPrincipal - MARGEM_TELA)));
		Retangulo caixaPrincipal = new Retangulo(x, y, LARGURA_PRINCIPAL, alturaPrincipal);

		String rotuloAncoragem = ctx.emPorto() ? "DESATRACAR" : "ATRACAR";
		String subtituloAncoragem;
		boolean ancoragemHabilitada;
		if (ctx.emPorto()) {
			subtituloAncoragem = "Voltar ao mar";
			ancoragemHabilitada = ctx.podeConsumirAcao() && ctx.podeDesatracar();
		} else if (ctx.temPortoNaZona()) {
			String nomePorto = ctx.nomePortoZona().isBlank() ? ctx.portoZona() : ctx.nomePortoZona();
			subtituloAncoragem = "Entrar em " + nomePorto;
			ancoragemHabilitada = ctx.podeConsumirAcao() && ctx.podeAtracar();
		} else {
			subtituloAncoragem = "Sem porto na zona";
			ancoragemHabilitada = false;
		}

		List<ItemPrincipal> itens = new ArrayList<>(quantidadeItens);
		int indiceItem = 0;
		if (mostrarDecisao) {
			String descricaoDecisao = ctx.decisaoMenu().descricao().isBlank() ? "Escolha uma opção"
					: ctx.decisaoMenu().descricao();
			itens.add(new ItemPrincipal(AcaoPrincipal.DECISAO, "DECISÃO PENDENTE", descricaoDecisao,
					areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL),
					ctx.podeResolverDecisao(), ctx.motivoDecisao()));
		}
		itens.add(new ItemPrincipal(AcaoPrincipal.MOVER, "MOVER", "Zonas adjacentes",
				areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL),
				ctx.podeConsumirAcao() && !ctx.emPorto() && !ctx.destinos().isEmpty()));
		itens.add(new ItemPrincipal(AcaoPrincipal.ATRACAR, rotuloAncoragem, subtituloAncoragem,
				areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), ancoragemHabilitada));
		String dicaRastrear = ctx.motivoRastrear();
		boolean rastrearHabilitado = ctx.podeConsumirAcao() && !ctx.emPorto()
				&& ctx.temAlvoRastrearHabilitado();
		itens.add(new ItemPrincipal(AcaoPrincipal.RASTREAR, "RASTREAR", dicaRastrear,
				areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), rastrearHabilitado,
				dicaRastrear));
		itens.add(new ItemPrincipal(AcaoPrincipal.PORTO, "PORTO", "Ações do porto",
				areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), ctx.podeAgir()));
		if (mostrarMissao) {
			boolean missaoHabilitada = ctx.podeAcaoDeMissao();
			String dicaMissao = missaoHabilitada ? "" : ctx.motivoMissaoPrincipal();
			itens.add(new ItemPrincipal(AcaoPrincipal.MISSAO, "MISSÃO", "Obter ou resolver missão",
					areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), missaoHabilitada,
					dicaMissao));
		}
		if (mostrarRumor) {
			boolean rumorHabilitado = ctx.podeResolverRumor();
			String dicaRumor = rumorHabilitado ? "" : ctx.motivoRumorPrincipal();
			itens.add(new ItemPrincipal(AcaoPrincipal.RUMOR, "RUMOR", "Investigar rumor ativo",
					areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), rumorHabilitado,
					dicaRumor));
		}
		if (mostrarDeclararVitoria) {
			itens.add(new ItemPrincipal(AcaoPrincipal.DECLARAR_VITORIA, "DECLARAR VITÓRIA",
					"Declarar vitória (ação livre)",
					areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), true));
		}
		String dicaPassar = ctx.motivoPassarIndisponivel();
		itens.add(new ItemPrincipal(AcaoPrincipal.PASSAR, "PASSAR A VEZ", "Encerrar o turno",
				areaItem(x, y, indiceItem++, LARGURA_PRINCIPAL, ALTURA_ITEM_PRINCIPAL), ctx.podePassar(),
				dicaPassar));

		if (submenuAtivo == null) {
			return new Layout(caixaPrincipal, List.copyOf(itens), null, List.of(), null);
		}

		List<ItemSubmenu> submenus = itensSubmenu(submenuAtivo, ctx);

		double alturaSubmenu = PADDING_SUBMENU * 2 + submenus.size() * ALTURA_ITEM_SUBMENU
				+ Math.max(0, submenus.size() - 1) * ESPACO_SUBMENU;
		double larguraSub = submenuAtivo == AcaoPrincipal.MOVER && profundidadeMover > 1
				? larguraColunaMover : LARGURA_SUBMENU;
		double xSub = x + LARGURA_PRINCIPAL;
		if (xSub + larguraSub > larguraPainel - MARGEM_TELA) {
			xSub = x - larguraSub;
		}
		xSub = Math.max(MARGEM_TELA, Math.min(xSub, Math.max(MARGEM_TELA, larguraPainel - larguraSub - MARGEM_TELA)));
		double yReferencia = y;
		for (ItemPrincipal item : itens) {
			if (item.acao() == submenuAtivo) {
				yReferencia = item.area().y() - PADDING_SUBMENU;
				break;
			}
		}
		double ySub = Math.max(MARGEM_TELA,
				Math.min(yReferencia, Math.max(MARGEM_TELA, alturaPainel - alturaSubmenu - MARGEM_TELA)));
		Retangulo caixaSubmenu = new Retangulo(xSub, ySub, larguraSub, alturaSubmenu);
		List<ItemSubmenu> submenusComArea = new ArrayList<>(submenus.size());
		for (int i = 0; i < submenus.size(); i++) {
			ItemSubmenu item = submenus.get(i);
			Retangulo area = new Retangulo(xSub + PADDING_SUBMENU,
					ySub + PADDING_SUBMENU + i * (ALTURA_ITEM_SUBMENU + ESPACO_SUBMENU),
					larguraSub - PADDING_SUBMENU * 2, ALTURA_ITEM_SUBMENU);
			submenusComArea.add(new ItemSubmenu(item.atividade(), item.destino(), item.alvo(), item.rotulo(),
					item.detalhe(), area, item.habilitado(), item.cabecalho(), item.missaoId(),
					item.opcaoDecisao()));
		}
		List<PainelMover> niveisMover = new ArrayList<>();
		if (submenuAtivo == AcaoPrincipal.MOVER) {
			List<ItemSubmenu> nivelAtual = submenusComArea;
			Retangulo caixaAtual = caixaSubmenu;
			for (int indice : caminhoHoverMover) {
				if (indice < 0 || indice >= nivelAtual.size()) {
					break;
				}
				ItemSubmenu pai = nivelAtual.get(indice);
				if (pai.destino() == null || pai.destino().proximas().isEmpty()) {
					break;
				}
				List<OpcaoMover> proximas = pai.destino().proximas();
				double alturaNivel = PADDING_SUBMENU * 2 + proximas.size() * ALTURA_ITEM_SUBMENU
						+ Math.max(0, proximas.size() - 1) * ESPACO_SUBMENU;
				double xNivel = caixaAtual.x() + caixaAtual.largura();
				double yNivel = Math.max(MARGEM_TELA,
						Math.min(pai.area().y() - PADDING_SUBMENU,
								Math.max(MARGEM_TELA, alturaPainel - alturaNivel - MARGEM_TELA)));
				Retangulo caixaNivel = new Retangulo(xNivel, yNivel, larguraSub, alturaNivel);
				List<ItemSubmenu> itensNivel = new ArrayList<>();
				for (int i = 0; i < proximas.size(); i++) {
					OpcaoMover destino = proximas.get(i);
					Retangulo area = new Retangulo(xNivel + PADDING_SUBMENU,
							yNivel + PADDING_SUBMENU + i * (ALTURA_ITEM_SUBMENU + ESPACO_SUBMENU),
							larguraSub - PADDING_SUBMENU * 2, ALTURA_ITEM_SUBMENU);
					itensNivel.add(new ItemSubmenu(null, destino, destino.rotuloCompleto(), area,
							ctx.podeConsumirAcao()));
				}
				nivelAtual = List.copyOf(itensNivel);
				caixaAtual = caixaNivel;
				niveisMover.add(new PainelMover(caixaNivel, nivelAtual));
			}
		}
		return new Layout(caixaPrincipal, List.copyOf(itens), caixaSubmenu, List.copyOf(submenusComArea),
				submenuAtivo, List.copyOf(niveisMover));
	}

	/**
	 * Monta a lista de itens do submenu da ação informada, sem área de desenho.
	 * Compartilhada entre o menu flutuante vertical e a barra de ações do
	 * rodapé para manter textos e regras de disponibilidade em um único lugar.
	 */
	List<ItemSubmenu> itensSubmenu(AcaoPrincipal acao, Contexto contexto) {
		Contexto ctx = contexto == null ? Contexto.vazio() : contexto;
		List<ItemSubmenu> submenus = new ArrayList<>();
		if (acao == null) {
			return submenus;
		}
		if (acao == AcaoPrincipal.DECISAO) {
			if (ctx.decisaoMenu() != null) {
				boolean habilitado = ctx.podeResolverDecisao();
				for (String opcao : ctx.decisaoMenu().opcoes()) {
					submenus.add(ItemSubmenu.decisao(opcao, rotuloOpcao(opcao), habilitado));
				}
				if (!habilitado) {
					submenus.add(new ItemSubmenu(null, null, ctx.motivoDecisao(), null, false));
				}
			}
		} else if (acao == AcaoPrincipal.MOVER) {
			if (ctx.destinos().isEmpty()) {
				submenus.add(new ItemSubmenu(null, null, "Sem destinos disponíveis", null, false));
			} else {
				for (OpcaoMover destino : ctx.destinos()) {
					submenus.add(new ItemSubmenu(null, destino, destino.rotuloCompleto(), null,
							ctx.podeConsumirAcao()));
				}
			}
		} else if (acao == AcaoPrincipal.RASTREAR) {
			if (ctx.alvosRastrear().isEmpty()) {
				submenus.add(new ItemSubmenu(null, null, ctx.motivoRastrear(), null, false));
			} else {
				for (TipoAlvoRastrear tipo : TipoAlvoRastrear.values()) {
					List<OpcaoRastrear> doTipo = ctx.alvosRastrear().stream()
							.filter(opcao -> opcao.tipo() == tipo).toList();
					if (doTipo.isEmpty()) {
						continue;
					}
					submenus.add(ItemSubmenu.cabecalho(tipo.rotulo(), null));
					for (OpcaoRastrear opcao : doTipo) {
						submenus.add(ItemSubmenu.rastrear(opcao, opcao.rotulo(),
								opcao.habilitado() ? opcao.detalhe() : opcao.motivo(),
								opcao.habilitado() && ctx.podeConsumirAcao()));
					}
				}
			}
		} else if (acao == AcaoPrincipal.MISSAO) {
			adicionarSubmenuMissao(submenus, ctx);
		} else if (acao == AcaoPrincipal.RUMOR) {
			adicionarSubmenuRumor(submenus, ctx);
		} else {
			boolean habilitado = ctx.podeAgir() && ctx.emPorto();
			for (DefinicaoPorto definicao : ACOES_PORTO) {
				if (AcaoPorto.ATIVIDADE_RECRUTAR.equals(definicao.atividade())) {
					submenus.add(ItemSubmenu.atividade(definicao.atividade(), definicao.rotulo(),
							ctx.motivoRecrutarIndisponivel(), ctx.podeRecrutar()));
				} else if (AcaoPorto.ATIVIDADE_VENDER.equals(definicao.atividade())) {
					submenus.add(ItemSubmenu.atividade(definicao.atividade(), definicao.rotulo(),
							ctx.motivoVenderIndisponivel(), ctx.podeVender()));
				} else if (AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(definicao.atividade())) {
					submenus.add(ItemSubmenu.atividade(definicao.atividade(), definicao.rotulo(),
							ctx.motivoEnterrarOuroIndisponivel(), ctx.podeEnterrarOuroPorto()));
				} else {
					submenus.add(new ItemSubmenu(definicao.atividade(), null, definicao.rotulo(), null, habilitado));
				}
			}
		}
		return List.copyOf(submenus);
	}

	private static int profundidadeMover(List<OpcaoMover> opcoes) {
		int profundidade = 1;
		for (OpcaoMover opcao : opcoes) {
			if (!opcao.proximas().isEmpty()) {
				profundidade = Math.max(profundidade, 1 + profundidadeMover(opcao.proximas()));
			}
		}
		return profundidade;
	}

	private static ItemSubmenu itemResolverRumor(Contexto ctx, boolean habilitado) {
		RumorMenu rumor = ctx.rumorMenu();
		String detalhe = habilitado ? (rumor == null ? "" : rumor.nome()) : ctx.motivoResolverRumor();
		return ItemSubmenu.resolverRumor(ctx.rotuloResolverRumor(), detalhe, habilitado);
	}

	private static ItemSubmenu itemResolverMissao(Contexto ctx, boolean habilitado, String rotulo) {
		MissaoMenu missao = ctx.missaoMenu();
		String detalhe = habilitado ? (missao == null ? "" : missao.nome()) : ctx.motivoResolverMissao();
		return ItemSubmenu.resolverMissao(rotulo, detalhe, habilitado);
	}

	private static void adicionarSubmenuMissao(List<ItemSubmenu> submenus, Contexto ctx) {
		boolean emPorto = ctx.emPorto();
		if (emPorto) {
			if (!ctx.podeReivindicarMissao()) {
				submenus.add(ItemSubmenu.atividade(AcaoPorto.ATIVIDADE_MISSAO, "REIVINDICAR MISSÃO",
						ctx.motivoMissaoIndisponivel(), false));
			} else if (ctx.missoesPorto().size() == 1) {
				submenus.add(ItemSubmenu.atividade(AcaoPorto.ATIVIDADE_MISSAO, "REIVINDICAR MISSÃO", "", true));
			} else {
				submenus.add(ItemSubmenu.atividade(AcaoPorto.ATIVIDADE_MISSAO, "REIVINDICAR MISSÃO",
						"Escolha a missão abaixo", false));
				for (OpcaoMissao missao : ctx.missoesPorto()) {
					submenus.add(ItemSubmenu.missao(AcaoPorto.ATIVIDADE_MISSAO, missao.id(),
							missao.rotuloCompleto(), "", null, true));
				}
			}
		}
		if (ctx.temMissaoAtiva()) {
			boolean habilitado = ctx.podeResolverMissaoAtiva();
			submenus.add(itemResolverMissao(ctx, habilitado, ctx.rotuloResolverMissaoAtual()));
		}
		if (submenus.isEmpty()) {
			submenus.add(ItemSubmenu.atividade(null, "Sem ação de missão disponível",
					ctx.motivoMissaoPrincipal(), false));
		}
	}

	private static void adicionarSubmenuRumor(List<ItemSubmenu> submenus, Contexto ctx) {
		if (!ctx.temRumorAtivo()) {
			submenus.add(ItemSubmenu.atividade(null, "Nenhum rumor ativo", "", false));
			return;
		}
		submenus.add(itemResolverRumor(ctx, ctx.podeResolverRumor()));
	}

	String rotuloOpcao(String opcao) {
		return RotulosMapa.rotuloOpcaoDecisao(catalogo, opcao);
	}

	private static Retangulo areaItem(double x, double y, int indice, double largura, double alturaItem) {
		return new Retangulo(x + PADDING_PRINCIPAL,
				y + PADDING_PRINCIPAL + indice * (alturaItem + ESPACO_PRINCIPAL),
				largura - PADDING_PRINCIPAL * 2, alturaItem);
	}

	void desenhar(Graphics2D g2, int largura, int altura, int anchorX, int anchorY, Contexto contexto) {
		if (!aberto) {
			return;
		}
		Contexto ctx = contexto == null ? Contexto.vazio() : contexto;
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY, ctx);
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			desenharConexao(g, anchorX, anchorY, layout.caixaPrincipal());
			desenharPainelPrincipal(g, layout, ctx);
			if (layout.caixaSubmenu() != null) {
				desenharSubmenu(g, layout);
			}
			for (int i = 0; i < layout.niveisMover().size(); i++) {
				PainelMover nivel = layout.niveisMover().get(i);
				int hoverAnterior = submenuSobMouse;
				submenuSobMouse = nivelHoverMover == i + 1 && caminhoHoverMover.size() > i + 1
						? caminhoHoverMover.get(i + 1) : -1;
				desenharSubmenu(g, new Layout(layout.caixaPrincipal(), layout.itens(), nivel.caixa(),
						nivel.itens(), AcaoPrincipal.MOVER));
				submenuSobMouse = hoverAnterior;
			}
			desenharAviso(g, layout.caixaPrincipal(), ctx.aviso(), largura, altura);
			desenharTooltip(g, layout, largura, altura);
		} finally {
			g.dispose();
		}
	}

	private void desenharConexao(Graphics2D g, int anchorX, int anchorY, Retangulo caixa) {
		g.setColor(new Color(242, 208, 138, 55));
		g.fill(new Ellipse2D.Double(anchorX - 36, anchorY - 36, 72, 72));
		g.setColor(new Color(242, 208, 138, 190));
		g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Ellipse2D.Double(anchorX - 30, anchorY - 30, 60, 60));
		boolean paraDireita = caixa.x() >= anchorX;
		double alvoX = paraDireita ? caixa.x() : caixa.x() + caixa.largura();
		double alvoY = Math.max(caixa.y() + 16, Math.min(anchorY, caixa.y() + caixa.altura() - 16));
		Path2D.Double curva = new Path2D.Double();
		curva.moveTo(anchorX, anchorY);
		double controleX = (anchorX + alvoX) / 2.0;
		curva.quadTo(controleX, anchorY + (alvoY - anchorY) * 0.15, alvoX, alvoY);
		g.setColor(new Color(242, 208, 138, 135));
		g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(curva);
	}

	private void desenharPainelPrincipal(Graphics2D g, Layout layout, Contexto ctx) {
		desenharFundoPainel(g, layout.caixaPrincipal());
		for (ItemPrincipal item : layout.itens()) {
			desenharItemPrincipal(g, item, item.acao() == principalSobMouse || item.acao() == submenuAtivo);
		}
	}

	static void desenharFundoPainel(Graphics2D g, Retangulo caixa) {
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(caixa.x(), caixa.y(), caixa.largura(),
				caixa.altura(), 16, 16);
		g.setColor(new Color(0, 0, 0, 110));
		g.fill(new RoundRectangle2D.Double(caixa.x() + 3, caixa.y() + 4, caixa.largura(), caixa.altura(), 16, 16));
		g.setColor(COR_PAINEL);
		g.fill(forma);
		g.setColor(COR_BORDA);
		g.setStroke(new BasicStroke(2f));
		g.draw(forma);
		g.setColor(new Color(74, 50, 26, 210));
		g.setStroke(new BasicStroke(1f));
		g.draw(new RoundRectangle2D.Double(caixa.x() + 3, caixa.y() + 3, caixa.largura() - 6,
				caixa.altura() - 6, 12, 12));
	}

	private void desenharItemPrincipal(Graphics2D g, ItemPrincipal item, boolean destacado) {
		Retangulo area = item.area();
		if (destacado) {
			RoundRectangle2D.Double forma = new RoundRectangle2D.Double(area.x(), area.y(), area.largura(),
					area.altura(), 12, 12);
			g.setColor(COR_DESTAQUE);
			g.fill(forma);
			g.setColor(new Color(242, 208, 138, 170));
			g.setStroke(new BasicStroke(1.4f));
			g.draw(forma);
		} else {
			g.setColor(COR_ITEM_FUNDO);
			g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura(), 12, 12));
		}

		double iconeX = area.x() + 31;
		double iconeY = area.centroY();
		double raio = 21;
		Color corIcone = item.habilitado() ? COR_BORDA : COR_DESABILITADO;
		g.setColor(destacado ? COR_ICONE_FUNDO_HOVER : COR_ICONE_FUNDO);
		g.fill(new Ellipse2D.Double(iconeX - raio, iconeY - raio, raio * 2, raio * 2));
		g.setColor(corIcone);
		g.setStroke(new BasicStroke(2f));
		g.draw(new Ellipse2D.Double(iconeX - raio, iconeY - raio, raio * 2, raio * 2));
		desenharIconePrincipal(g, item.acao(), iconeX, iconeY, raio * 0.62, corIcone);

		double textoX = area.x() + 62;
		int larguraTexto = (int) Math.max(10, area.largura() - 68);
		Font fonteTitulo = new Font(Font.SANS_SERIF, Font.BOLD, 15);
		g.setFont(fonteTitulo);
		FontMetrics fmTitulo = g.getFontMetrics();
		boolean decisaoAtiva = item.acao() == AcaoPrincipal.DECISAO && item.habilitado();
		g.setColor(decisaoAtiva ? COR_BORDA : item.habilitado() ? COR_TEXTO : COR_DESABILITADO);
		g.drawString(limitar(g, item.titulo(), larguraTexto), (float) textoX,
				(float) (area.centroY() - 4));
		Font fonteSubtitulo = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
		g.setFont(fonteSubtitulo);
		g.setColor(item.habilitado() ? COR_TEXTO_SECUNDARIO : COR_DESABILITADO);
		g.drawString(limitar(g, item.subtitulo(), larguraTexto), (float) textoX,
				(float) (area.centroY() + fmTitulo.getAscent() * 0.2 + 12));
		if (item.acao() == AcaoPrincipal.MOVER || item.acao() == AcaoPrincipal.PORTO
				|| item.acao() == AcaoPrincipal.MISSAO || item.acao() == AcaoPrincipal.RUMOR
				|| item.acao() == AcaoPrincipal.RASTREAR
				|| (item.acao() == AcaoPrincipal.DECISAO && item.habilitado())) {
			g.setColor(new Color(242, 208, 138, 200));
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
			g.drawString("›", (float) (area.x() + area.largura() - 17), (float) (area.centroY() + 5));
		}
	}

	private void desenharSubmenu(Graphics2D g, Layout layout) {
		desenharFundoPainel(g, layout.caixaSubmenu());
		boolean porto = layout.submenu() == AcaoPrincipal.PORTO;
		boolean rastrear = layout.submenu() == AcaoPrincipal.RASTREAR;
		boolean missao = layout.submenu() == AcaoPrincipal.MISSAO;
		boolean rumor = layout.submenu() == AcaoPrincipal.RUMOR;
		for (int i = 0; i < layout.submenus().size(); i++) {
			ItemSubmenu item = layout.submenus().get(i);
			Retangulo area = item.area();
			boolean sobMouse = i == submenuSobMouse;
			if (item.cabecalho()) {
				g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
				g.setColor(new Color(242, 208, 138, 190));
				g.drawString(item.rotulo().toUpperCase(), (float) (area.x() + 4),
						(float) (area.centroY() + 4));
				continue;
			}
			if (sobMouse && item.habilitado()) {
				RoundRectangle2D.Double forma = new RoundRectangle2D.Double(area.x(), area.y(), area.largura(),
						area.altura(), 10, 10);
				g.setColor(COR_DESTAQUE);
				g.fill(forma);
				g.setColor(new Color(242, 208, 138, 180));
				g.setStroke(new BasicStroke(1.2f));
				g.draw(forma);
			} else {
				g.setColor(new Color(255, 255, 255, 10));
				g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura(), 10, 10));
			}
			Color corTexto = item.habilitado() ? (sobMouse ? Color.WHITE : COR_TEXTO) : COR_DESABILITADO;
			if (rastrear) {
				Color corIcone = item.habilitado() ? COR_BORDA : COR_DESABILITADO;
				if (ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())) {
					desenharIconePorto(g, 5, area.x() + 18, area.centroY(), 9, corIcone);
				} else {
					TipoAlvoRastrear tipo = item.alvo() == null ? TipoAlvoRastrear.MERCADOR : item.alvo().tipo();
					desenharIconeAlvo(g, tipo, area.x() + 18, area.centroY(), corIcone);
				}
				String texto = item.rotulo();
				if (!item.detalhe().isBlank()) {
					texto = texto + " — " + item.detalhe();
				}
				g.setFont(new Font(Font.SANS_SERIF, item.habilitado() ? Font.BOLD : Font.PLAIN, 12));
				g.setColor(corTexto);
				g.drawString(limitar(g, texto, (int) (area.largura() - 32)),
						(float) (area.x() + 32), (float) (area.centroY() + 4));
			} else if (porto || missao || rumor) {
				if (item.missaoId() != null && !item.missaoId().isBlank()) {
					g.setColor(item.habilitado() ? COR_BORDA : COR_DESABILITADO);
					g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
					g.drawString("•", (float) (area.x() + 32), (float) (area.centroY() + 4));
					g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
					g.setColor(corTexto);
					g.drawString(limitar(g, item.rotulo(), (int) (area.largura() - 58)),
							(float) (area.x() + 46), (float) (area.centroY() + 4));
				} else {
					int indiceIcone = ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade()) ? 7
							: ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())
									|| AcaoPorto.ATIVIDADE_MISSAO.equals(item.atividade()) ? 5
											: localizarIconePorto(item.atividade());
					desenharIconePorto(g, indiceIcone, area.x() + 22, area.centroY(), 9,
							item.habilitado() ? COR_BORDA : COR_DESABILITADO);
					g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
					g.setColor(corTexto);
					g.drawString(limitar(g, item.rotulo(), (int) (area.largura() - 48)),
							(float) (area.x() + 42), (float) (area.centroY() + 4));
				}
			} else {
				g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
				g.setColor(item.habilitado() ? COR_BORDA : COR_DESABILITADO);
				g.drawString("→", (float) (area.x() + 10), (float) (area.centroY() + 5));
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
				g.setColor(corTexto);
				g.drawString(limitar(g, item.rotulo(), (int) (area.largura() - 38)),
						(float) (area.x() + 32), (float) (area.centroY() + 5));
				if (item.destino() != null && !item.destino().proximas().isEmpty()) {
					g.drawString("›", (float) (area.x() + area.largura() - 14),
							(float) (area.centroY() + 5));
				}
			}
		}
	}

	static int localizarIconePorto(String atividade) {
		for (DefinicaoPorto definicao : ACOES_PORTO) {
			if (definicao.atividade().equals(atividade)) {
				return definicao.icone();
			}
		}
		return 0;
	}

	private void desenharTooltip(Graphics2D g, Layout layout, int largura, int altura) {
		String dica = "";
		double ancoraX = 0;
		double ancoraY = 0;
		if (submenuSobMouse >= 0 && submenuSobMouse < layout.submenus().size()) {
			ItemSubmenu item = layout.submenus().get(submenuSobMouse);
			if (!item.habilitado() && !item.detalhe().isBlank()) {
				dica = item.detalhe();
				Retangulo area = item.area();
				ancoraX = area.x();
				ancoraY = area.y() - 28;
			}
		} else if (principalSobMouse != null) {
			for (ItemPrincipal item : layout.itens()) {
				if (item.acao() == principalSobMouse && !item.habilitado()) {
					dica = item.dica().isBlank() ? item.subtitulo() : item.dica();
					if (!dica.isBlank()) {
						ancoraX = item.area().x();
						ancoraY = item.area().y() - 28;
					}
					break;
				}
			}
		}
		if (dica.isBlank()) {
			return;
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		FontMetrics fm = g.getFontMetrics();
		double larguraDica = fm.stringWidth(dica) + 20;
		double alturaDica = 24;
		double x = Math.max(MARGEM_TELA, Math.min(ancoraX, Math.max(MARGEM_TELA, largura - larguraDica - MARGEM_TELA)));
		double y = Math.max(MARGEM_TELA, Math.min(ancoraY, altura - alturaDica - MARGEM_TELA));
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(x, y, larguraDica, alturaDica, 10, 10);
		g.setColor(new Color(8, 20, 32, 240));
		g.fill(forma);
		g.setColor(new Color(242, 208, 138, 200));
		g.setStroke(new BasicStroke(1.2f));
		g.draw(forma);
		g.setColor(COR_TEXTO);
		g.drawString(dica, (float) (x + 10), (float) (y + fm.getAscent() + (alturaDica - fm.getHeight()) / 2.0));
	}

	static void desenharIconeAlvo(Graphics2D g2, TipoAlvoRastrear tipo, double cx, double cy, Color cor) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			g.setColor(cor);
			g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			switch (tipo) {
			case JOGADOR -> {
				g.draw(new Ellipse2D.Double(cx - 3.5, cy - 6.5, 7, 7));
				Path2D.Double ombros = new Path2D.Double();
				ombros.moveTo(cx - 6.5, cy + 6);
				ombros.quadTo(cx, cy - 0.5, cx + 6.5, cy + 6);
				g.draw(ombros);
			}
			case NPC -> {
				Path2D.Double losango = new Path2D.Double();
				losango.moveTo(cx, cy - 7);
				losango.lineTo(cx + 6, cy);
				losango.lineTo(cx, cy + 7);
				losango.lineTo(cx - 6, cy);
				losango.closePath();
				g.draw(losango);
			}
			case MERCADOR -> {
				g.draw(new RoundRectangle2D.Double(cx - 6, cy - 4, 12, 10, 3, 3));
				Path2D.Double alca = new Path2D.Double();
				alca.moveTo(cx - 3, cy - 4);
				alca.quadTo(cx, cy - 9, cx + 3, cy - 4);
				g.draw(alca);
			}
			}
		} finally {
			g.dispose();
		}
	}

	private void desenharAviso(Graphics2D g, Retangulo caixaPrincipal, String aviso, int largura, int altura) {
		if (aviso == null || aviso.isBlank()) {
			return;
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		FontMetrics fm = g.getFontMetrics();
		double larguraAviso = fm.stringWidth(aviso) + 20;
		double alturaAviso = 24;
		double x = caixaPrincipal.x() + (caixaPrincipal.largura() - larguraAviso) / 2.0;
		x = Math.max(MARGEM_TELA, Math.min(x, Math.max(MARGEM_TELA, largura - larguraAviso - MARGEM_TELA)));
		double y = caixaPrincipal.y() + caixaPrincipal.altura() + 6;
		if (y + alturaAviso > altura - MARGEM_TELA) {
			y = caixaPrincipal.y() - alturaAviso - 6;
		}
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(x, y, larguraAviso, alturaAviso, 12, 12);
		g.setColor(new Color(8, 20, 32, 225));
		g.fill(forma);
		g.setColor(new Color(242, 208, 138, 190));
		g.setStroke(new BasicStroke(1.2f));
		g.draw(forma);
		g.setColor(COR_BORDA);
		g.drawString(aviso, (float) (x + 10), (float) (y + fm.getAscent() + (alturaAviso - fm.getHeight()) / 2.0));
	}

	static String limitar(Graphics2D g, String texto, int larguraMax) {
		String valor = texto == null ? "" : texto;
		FontMetrics fm = g.getFontMetrics();
		if (fm.stringWidth(valor) <= larguraMax) {
			return valor;
		}
		String sufixo = "...";
		while (valor.length() > 3 && fm.stringWidth(valor + sufixo) > larguraMax) {
			valor = valor.substring(0, valor.length() - 1);
		}
		return valor.trim() + sufixo;
	}

	static void desenharIconePrincipal(Graphics2D g2, AcaoPrincipal acao, double cx, double cy, double r,
			Color cor) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			g.setColor(cor);
			g.setStroke(new BasicStroke((float) Math.max(1.5, r * 0.22), BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));
			switch (acao) {
			case MOVER -> {
				g.draw(new Ellipse2D.Double(cx - r * 0.88, cy - r * 0.88, r * 1.76, r * 1.76));
				Path2D.Double estrela = new Path2D.Double();
				estrela.moveTo(cx, cy - r);
				estrela.lineTo(cx + r * 0.22, cy - r * 0.22);
				estrela.lineTo(cx + r, cy);
				estrela.lineTo(cx + r * 0.22, cy + r * 0.22);
				estrela.lineTo(cx, cy + r);
				estrela.lineTo(cx - r * 0.22, cy + r * 0.22);
				estrela.lineTo(cx - r, cy);
				estrela.lineTo(cx - r * 0.22, cy - r * 0.22);
				estrela.closePath();
				g.draw(estrela);
				g.fill(new Ellipse2D.Double(cx - r * 0.16, cy - r * 0.16, r * 0.32, r * 0.32));
			}
			case RASTREAR -> {
				double lente = r * 0.46;
				g.draw(new Ellipse2D.Double(cx - r * 0.5 - lente, cy - lente + r * 0.1, lente * 2, lente * 2));
				g.draw(new Ellipse2D.Double(cx + r * 0.5 - lente, cy - lente + r * 0.1, lente * 2, lente * 2));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.12, cy - r * 0.05, cx + r * 0.12,
						cy - r * 0.05));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.28, cy + r * 0.52, cx - r * 0.46,
						cy + r * 0.95));
				g.draw(new java.awt.geom.Line2D.Double(cx + r * 0.28, cy + r * 0.52, cx + r * 0.46,
						cy + r * 0.95));
			}
			case PORTO -> {
				g.draw(new Ellipse2D.Double(cx - r * 0.24, cy - r * 1.02, r * 0.48, r * 0.48));
				g.draw(new java.awt.geom.Line2D.Double(cx, cy - r * 0.54, cx, cy + r * 0.95));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.5, cy - r * 0.2, cx + r * 0.5, cy - r * 0.2));
				Path2D.Double arco = new Path2D.Double();
				arco.moveTo(cx - r * 0.75, cy + r * 0.28);
				arco.quadTo(cx - r * 0.62, cy + r * 0.98, cx, cy + r * 0.98);
				arco.quadTo(cx + r * 0.62, cy + r * 0.98, cx + r * 0.75, cy + r * 0.28);
				g.draw(arco);
			}
			case ATRACAR -> {
				g.draw(new Ellipse2D.Double(cx - r * 0.26, cy - r, r * 0.52, r * 0.52));
				g.draw(new java.awt.geom.Line2D.Double(cx, cy - r * 0.48, cx, cy + r * 0.95));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.55, cy - r * 0.1, cx + r * 0.55, cy - r * 0.1));
				Path2D.Double arco = new Path2D.Double();
				arco.moveTo(cx - r * 0.8, cy + r * 0.35);
				arco.quadTo(cx - r * 0.62, cy + r * 0.98, cx, cy + r * 0.98);
				arco.quadTo(cx + r * 0.62, cy + r * 0.98, cx + r * 0.8, cy + r * 0.35);
				g.draw(arco);
			}
			case PASSAR -> {
				Path2D.Double triangulo = new Path2D.Double();
				triangulo.moveTo(cx - r * 0.85, cy - r * 0.7);
				triangulo.lineTo(cx + r * 0.05, cy);
				triangulo.lineTo(cx - r * 0.85, cy + r * 0.7);
				triangulo.closePath();
				g.draw(triangulo);
				g.draw(new java.awt.geom.Line2D.Double(cx + r * 0.4, cy - r * 0.7, cx + r * 0.4,
						cy + r * 0.7));
				g.draw(new java.awt.geom.Line2D.Double(cx + r * 0.85, cy - r * 0.7, cx + r * 0.85,
						cy + r * 0.7));
			}
			case MISSAO -> {
				g.draw(new RoundRectangle2D.Double(cx - r * 0.8, cy - r * 0.9, r * 1.6, r * 1.8, 3, 3));
				for (int i = -1; i <= 1; i++) {
					g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.45, cy + i * r * 0.4,
							cx + r * 0.15, cy + i * r * 0.4));
				}
				Path2D.Double selo = new Path2D.Double();
				selo.moveTo(cx + r * 0.35, cy + r * 0.15);
				selo.lineTo(cx + r * 0.55, cy - r * 0.05);
				selo.lineTo(cx + r * 0.95, cy + r * 0.35);
				g.draw(selo);
			}
			case RUMOR -> {
				g.draw(new RoundRectangle2D.Double(cx - r * 0.78, cy - r * 0.92, r * 1.56, r * 1.84, 4, 4));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.42, cy - r * 0.45, cx + r * 0.42,
						cy - r * 0.45));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.42, cy - r * 0.05, cx + r * 0.42,
						cy - r * 0.05));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.42, cy + r * 0.35, cx + r * 0.1,
						cy + r * 0.35));
				g.draw(new Ellipse2D.Double(cx + r * 0.25, cy + r * 0.18, r * 0.42, r * 0.42));
			}
			case DECISAO -> {
				Path2D.Double losango = new Path2D.Double();
				losango.moveTo(cx, cy - r);
				losango.lineTo(cx + r * 0.85, cy);
				losango.lineTo(cx, cy + r);
				losango.lineTo(cx - r * 0.85, cy);
				losango.closePath();
				g.draw(losango);
				g.draw(new java.awt.geom.Line2D.Double(cx, cy - r * 0.45, cx, cy + r * 0.15));
				g.fill(new Ellipse2D.Double(cx - r * 0.13, cy + r * 0.36, r * 0.26, r * 0.26));
			}
			case DECLARAR_VITORIA -> {
				Path2D.Double taca = new Path2D.Double();
				taca.moveTo(cx - r * 0.62, cy - r * 0.85);
				taca.lineTo(cx + r * 0.62, cy - r * 0.85);
				taca.lineTo(cx + r * 0.42, cy - r * 0.08);
				taca.quadTo(cx, cy + r * 0.22, cx - r * 0.42, cy - r * 0.08);
				taca.closePath();
				g.draw(taca);
				g.draw(new java.awt.geom.Line2D.Double(cx, cy + r * 0.22, cx, cy + r * 0.62));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.45, cy + r * 0.85, cx + r * 0.45,
						cy + r * 0.85));
				g.draw(new java.awt.geom.Line2D.Double(cx, cy + r * 0.62, cx, cy + r * 0.85));
			}
			}
		} finally {
			g.dispose();
		}
	}

	static void desenharIconePorto(Graphics2D g2, int tipo, double cx, double cy, double r, Color cor) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			g.setColor(cor);
			g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			switch (tipo) {
			case 0 -> {
				g.draw(new RoundRectangle2D.Double(cx - r, cy - r * 0.8, r * 2, r * 1.6, 3, 3));
				g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.3, cy - r * 0.8, cx - r * 0.3,
						cy + r * 0.8));
				g.draw(new java.awt.geom.Line2D.Double(cx - r, cy, cx + r, cy));
			}
			case 1 -> {
				g.draw(new Ellipse2D.Double(cx - r * 0.8, cy - r * 0.3, r * 1.6, r * 1.4));
				Path2D.Double topo = new Path2D.Double();
				topo.moveTo(cx - r * 0.35, cy - r * 0.4);
				topo.lineTo(cx, cy - r);
				topo.lineTo(cx + r * 0.35, cy - r * 0.4);
				g.draw(topo);
			}
			case 2 -> {
				Path2D.Double casco = new Path2D.Double();
				casco.moveTo(cx - r, cy + r * 0.15);
				casco.lineTo(cx + r, cy + r * 0.15);
				casco.lineTo(cx + r * 0.65, cy + r * 0.75);
				casco.lineTo(cx - r * 0.65, cy + r * 0.75);
				casco.closePath();
				g.draw(casco);
				g.draw(new java.awt.geom.Line2D.Double(cx, cy + r * 0.15, cx, cy - r));
				Path2D.Double vela = new Path2D.Double();
				vela.moveTo(cx + r * 0.08, cy - r * 0.9);
				vela.lineTo(cx + r * 0.75, cy - r * 0.1);
				vela.lineTo(cx + r * 0.08, cy - r * 0.1);
				g.draw(vela);
			}
			case 3 -> {
				g.draw(new Ellipse2D.Double(cx - r * 0.75, cy - r * 0.8, r * 0.62, r * 0.62));
				g.draw(new Ellipse2D.Double(cx + r * 0.13, cy - r * 0.8, r * 0.62, r * 0.62));
				Path2D.Double ombros = new Path2D.Double();
				ombros.moveTo(cx - r, cy + r * 0.85);
				ombros.quadTo(cx - r * 0.72, cy + r * 0.1, cx - r * 0.44, cy + r * 0.85);
				g.draw(ombros);
				Path2D.Double ombros2 = new Path2D.Double();
				ombros2.moveTo(cx - r * 0.1, cy + r * 0.85);
				ombros2.quadTo(cx + r * 0.18, cy + r * 0.1, cx + r * 0.46, cy + r * 0.85);
				g.draw(ombros2);
			}
			case 4 -> {
				g.draw(new RoundRectangle2D.Double(cx - r * 0.8, cy - r * 0.9, r * 1.6, r * 1.8, 4, 4));
				for (int i = -1; i <= 1; i++) {
					g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.4, cy + i * r * 0.42, cx + r * 0.4,
							cy + i * r * 0.42));
				}
			}
			case 5 -> {
				g.draw(new RoundRectangle2D.Double(cx - r, cy - r * 0.75, r * 2, r * 1.5, 2, 2));
				Path2D.Double dobra = new Path2D.Double();
				dobra.moveTo(cx - r, cy - r * 0.7);
				dobra.lineTo(cx, cy + r * 0.15);
				dobra.lineTo(cx + r, cy - r * 0.7);
				g.draw(dobra);
			}
			case 7 -> {
				g.draw(new RoundRectangle2D.Double(cx - r * 0.8, cy - r * 0.9, r * 1.6, r * 1.8, 4, 4));
				Path2D.Double check = new Path2D.Double();
				check.moveTo(cx - r * 0.38, cy);
				check.lineTo(cx - r * 0.06, cy + r * 0.36);
				check.lineTo(cx + r * 0.42, cy - r * 0.36);
				g.draw(check);
			}
			default -> {
				g.draw(new RoundRectangle2D.Double(cx - r, cy - r * 0.55, r * 2, r * 1.3, 3, 3));
				g.draw(new java.awt.geom.Line2D.Double(cx - r, cy - r * 0.1, cx + r, cy - r * 0.1));
				g.fill(new Ellipse2D.Double(cx - r * 0.2, cy - r * 0.15, r * 0.4, r * 0.4));
			}
			}
		} finally {
			g.dispose();
		}
	}

	static void aplicarHints(Graphics2D g) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	}
}
