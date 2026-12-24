package com.dsg.nexusmod.mermar;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;

/**
 * Monta o texto contextual da aba "Ajuda" do painel de ações: primeiro o que o
 * jogador precisa fazer naquele momento e, abaixo, a regra referente.
 */
final class AjudaContextual {

	enum Tela {
		TABULEIRO, SELECAO_CAPITAES, SELECAO_EVENTO, DRAFT, RESUMO_TURNO, COMPRA, VENDA, ESTALEIRO,
		RECRUTAMENTO, OBTER_RUMOR, RESOLUCAO_RUMOR, RESOLUCAO_MISSAO, RELATORIO_MISSAO,
		COMBATE, ATAQUE_MERCANTE
	}

	static final int ABA_PORTO_VENDER = 0;
	static final int ABA_PORTO_COMPRAR = 1;
	static final int ABA_PORTO_ESTALEIRO = 2;
	static final int ABA_PORTO_TRIPULACAO = 3;
	static final int ABA_PORTO_ESPECIALISTA = 4;

	record EstadoPreparacao(boolean presente, boolean revelada, boolean modoLote,
			boolean escolhaCapitaoPendente, boolean escolhaNavioPendente, boolean sucessaoPendente) {

		static EstadoPreparacao nenhuma() {
			return new EstadoPreparacao(false, true, false, false, false, false);
		}
	}

	record EstadoPorto(boolean atracado, boolean acaoAberta, int aba, boolean acaoUtilizada,
			boolean vendasBloqueadas, boolean compraEmAndamento, List<String> atividadesUtilizadas,
			String zona, String porto) {

		EstadoPorto {
			atividadesUtilizadas = atividadesUtilizadas == null ? List.of() : List.copyOf(atividadesUtilizadas);
			zona = zona == null ? "" : zona;
			porto = porto == null ? "" : porto;
		}

		static EstadoPorto mar(String zona) {
			return new EstadoPorto(false, false, -1, false, false, false, List.of(), zona, "");
		}

		static EstadoPorto atracado(String zona, String porto) {
			return new EstadoPorto(true, false, -1, false, false, false, List.of(), zona, porto);
		}

		boolean usou(String chave) {
			if (chave == null) {
				return false;
			}
			for (String atividade : atividadesUtilizadas) {
				if (chave.equalsIgnoreCase(atividade)) {
					return true;
				}
			}
			return false;
		}
	}

	record Contexto(boolean semConexao, boolean semPartida, boolean encerrada, Tela tela,
			EstadoPreparacao preparacao, boolean decisaoMinha, String decisaoId, String decisaoDescricao,
			boolean saqueDisponivel, String aguardandoJogador, boolean meuTurno, boolean turnoAtivo,
			int acoesRestantes, EstadoPorto porto, String jogadorAtivo) {

		Contexto {
			tela = tela == null ? Tela.TABULEIRO : tela;
			preparacao = preparacao == null ? EstadoPreparacao.nenhuma() : preparacao;
			decisaoId = decisaoId == null ? "" : decisaoId;
			decisaoDescricao = decisaoDescricao == null ? "" : decisaoDescricao;
			aguardandoJogador = aguardandoJogador == null ? "" : aguardandoJogador;
			porto = porto == null ? EstadoPorto.mar("") : porto;
			jogadorAtivo = jogadorAtivo == null ? "" : jogadorAtivo;
		}

		boolean emPorto() {
			return porto.atracado();
		}

		boolean portoAberto() {
			return porto.acaoAberta();
		}
	}

	record Conteudo(String topico, String oQueFazer, String regra) {

		Conteudo {
			topico = topico == null ? "" : topico;
			oQueFazer = oQueFazer == null ? "" : oQueFazer;
			regra = regra == null ? "" : regra;
		}
	}

	private static final String REGRA_VENDA = """
			• A venda, quando realizada, deve ser a primeira atividade da ação de porto.
			• Carga da mercadoria em demanda no porto vale 6 ouros por carta; carga fora de demanda vale 3 ouros. Em Havana, a demanda vale 7 para não piratas; em Nassau, carga fora de demanda vale no máximo 2.
			• Vender ao menos uma carga em demanda troca a demanda do porto e bloqueia novas vendas na mesma ação de porto.
			• Vender 3 ou mais cargas em demanda no mesmo turno concede 1 glória e 1 carta de glória.
			• As cargas vendidas saem do porão; bônus de rumor, missão e habilidade podem alterar o total.""";

	private static final String REGRA_COMPRA = """
			• A compra exige consultar a oferta secreta antes de escolher as cargas; cada item listado é 1 carta de carga.
			• Preço unitário: 3 ouros por 1 carta da mesma mercadoria, 2 ouros por 2 e 1 ouro por 3 ou mais.
			• A quantidade comprada não pode exceder o porão livre nem o ouro disponível. As cargas não escolhidas saem da oferta.
			• A compra pode ser usada 1 vez por ação de porto. Em Nassau, o preço máximo é 2; em Santo Domingo, é possível rerrolar a oferta uma vez por 1 ouro; em Cartagena, 3 ou mais cargas normais dão desconto na mais cara.""";

	private static final String REGRA_PORTO = """
			• 1 ação de porto por turno: abrir a ação custa 1 das 3 ações e libera as atividades de porto sem custo extra de ação; cada atividade pode ser usada 1 vez por ação de porto.
			• Atividades: Vender (se houver venda, deve ser a primeira), Comprar (consulte a oferta secreta), Estaleiro, Recrutar (teste de Liderança), Missão, Obter rumor (2 ouros + Influência), Investigar rumor (no local do rumor), Especialista (Liderança) e Enterrar ouro (porto de origem ou habilidade).
			• Sair do porto com Desatracar encerra a ação de porto; Rastrear não funciona enquanto estiver atracado.
			• Com Clemência ativa, use o ícone junto à recompensa de nível 1 para confirmar o pagamento de 5 ouros e obter perdão de uma nação.
			• Passar encerra o turno e continua disponível com 0 ações enquanto uma ação de porto estiver aberta.""";

	private static final String REGRA_MAR = """
			• Mover: no mar, só é permitido ir para uma zona adjacente (não a mesma zona), custando 1 ação.
			• Atracar: entra no porto da sua zona atual e custa 1 ação. Só funciona se a zona tiver porto e o porto aceitar seu navio: o porto de origem do capitão e Port Royal sempre aceitam; recompensa ativa ou guerra contra a nação do porto bloqueiam a entrada, salvo habilidade.
			• Desatracar: estando atracado, sai para o mar da mesma zona e custa 1 ação. Para ir a outra zona, primeiro Desatraque e depois use Mover.
			• Rastrear: só no mar e custa 1 ação; escolha outro jogador no mar da zona, um NPC da zona ou a ficha de mercador presente. O resultado depende do teste de Rastrear; cada alvo só pode ser rastreado uma vez por turno. Sucesso contra mercador abre o ataque mercante.
			• Investigar rumor (mar): só na zona do rumor ativo quando o rumor pede RASTREAR.
			• Com Clemência ativa, use o ícone junto à recompensa de nível 1 para confirmar o pagamento de 5 ouros e obter perdão de uma nação.
			• Passar encerra seu turno. Cada turno tem 3 ações, e as demais ações (usar carta de glória, enterrar ouro, declarar vitória, aposentar) ficam na aba Turno.""";

	private AjudaContextual() {
	}

	static Conteudo para(Contexto contexto) {
		Contexto c = contexto == null
				? new Contexto(false, true, false, Tela.TABULEIRO, null, false, "", "", false, "", false,
						false, 0, null, "")
				: contexto;
		if (c.semConexao() || c.semPartida()) {
			return semConexaoOuPartida(c);
		}
		if (c.encerrada()) {
			return encerrada();
		}
		Conteudo porTela = porTela(c);
		if (porTela != null) {
			return porTela;
		}
		if (c.preparacao().sucessaoPendente()) {
			return sucessao();
		}
		if (!c.preparacao().revelada() && c.preparacao().presente()) {
			if (c.preparacao().escolhaCapitaoPendente()) {
				return escolhaCapitaoEmbarcacao();
			}
			if (c.preparacao().escolhaNavioPendente()) {
				return escolhaEmbarcacao();
			}
			return aguardandoRevelacao();
		}
		if (c.decisaoMinha()) {
			return decisao(c);
		}
		if (c.saqueDisponivel()) {
			return saque();
		}
		if (!c.aguardandoJogador().isBlank()) {
			return aguardandoDecisao(c);
		}
		if (c.portoAberto()) {
			return porAbaPorto(c);
		}
		if (c.emPorto()) {
			return noPorto(c);
		}
		return noMar(c);
	}

	private static Conteudo porTela(Contexto c) {
		return switch (c.tela()) {
			case SELECAO_CAPITAES -> selecaoCapitaes(c);
			case SELECAO_EVENTO -> selecaoEvento();
			case DRAFT -> draft();
			case RESUMO_TURNO -> resumoTurno();
			case COMPRA -> compra(c, true);
			case VENDA -> venda(c, true);
			case ESTALEIRO -> estaleiro();
			case RECRUTAMENTO -> recrutamento();
			case OBTER_RUMOR -> obterRumor();
			case RESOLUCAO_RUMOR -> resolucaoRumor();
			case RESOLUCAO_MISSAO -> missao(false);
			case RELATORIO_MISSAO -> missao(true);
			case COMBATE -> combate();
			case ATAQUE_MERCANTE -> ataqueMercante();
			case TABULEIRO -> null;
		};
	}

	private static Conteudo semConexaoOuPartida(Contexto c) {
		String topico = c.semConexao() ? "Sem conexão ativa" : "Antes da partida";
		String oQueFazer = c.semConexao()
				? "Entre em \"Sala em rede\" no menu Mermar, conecte-se a uma sala e aguarde a partida iniciar."
				: "Entre em \"Sala em rede\" no menu Mermar para criar ou entrar em uma sala, monte a partida e aguarde todos os jogadores ficarem prontos. O painel de ações será atualizado quando a partida começar.";
		String regra = """
				• A partida é disputada em turnos, com 3 ações por turno para cada jogador.
				• Ao iniciar, cada jogador recebe 1 capitão e 1 embarcação (Escuna ou Caravela), começa com 10 ouros e é posicionado no porto de origem do seu capitão.
				• O painel de ações só envia comandos e recebe atualizações quando a sessão de rede da sala está ativa.""";
		return new Conteudo(topico, oQueFazer, regra);
	}

	private static Conteudo encerrada() {
		return new Conteudo("Partida encerrada",
				"A partida terminou. Veja o vencedor, o motivo e o resultado final na aba Partida.",
				"""
				• A partida encerra quando um jogador cumpre a condição de vitória ou quando uma regra de encerramento é acionada.
				• Depois de encerrada, nenhuma ação de jogo é aceita; o resultado final fica registrado na aba Partida.""");
	}

	private static Conteudo selecaoEvento() {
		return new Conteudo("Seleção de evento (modo teste)",
				"Escolha a carta de evento da rodada e confirme. Apenas eventos ainda não utilizados aparecem na lista.",
				"""
				• No modo teste os eventos não são sorteados aleatoriamente: o anfitrião escolhe manualmente a carta da rodada.
				• A tela lista somente as cartas de evento que ainda não foram utilizadas na partida.
				• A escolha vale para a rodada atual; os eventos usados ficam fora das próximas seleções.""");
	}

	private static Conteudo draft() {
		return new Conteudo("Card Drafting / Pick and Pass",
				"Escolha uma carta da sua mão atual e confirme. Os restantes serão passados no sentido indicado.",
				"""
				• Cada jogador recebe uma mão de capitães, escolhe 1 carta por turno e confirma simultaneamente.
				• Quando todos confirmam, os capitães restantes passam para o jogador adjacente no sentido da rodada.
				• O sentido pode alternar a cada rodada. Quando sobra 1 carta na mão, ela entra automaticamente na reserva.
				• Ao terminar, o lote reservado de cada jogador será usado na seleção inicial e nas futuras sucessões.""");
	}

	private static Conteudo selecaoCapitaes(Contexto c) {
		if (c.preparacao().sucessaoPendente()) {
			return sucessao();
		}
		if (c.preparacao().escolhaCapitaoPendente() || c.preparacao().modoLote()) {
			return escolhaCapitaoEmbarcacao();
		}
		if (c.preparacao().escolhaNavioPendente()) {
			return escolhaEmbarcacao();
		}
		return aguardandoRevelacao();
	}

	private static Conteudo sucessao() {
		return new Conteudo("Sucessão de capitão",
				"Escolha um novo capitão e uma nova embarcação na tela de seleção de capitães para assumir o lugar do seu capitão.",
				"""
				• Quando o capitão se aposenta ou é perdido, o jogador escolhe um sucessor do lote de sucessão e uma embarcação inicial (Escuna ou Caravela).
				• A escolha fica registrada e a partida continua quando a seleção de sucessão terminar.""");
	}

	private static Conteudo escolhaCapitaoEmbarcacao() {
		return new Conteudo("Preparação — capitão e embarcação",
				"A tela de seleção abre no lugar do tabuleiro. Escolha 1 capitão do seu lote e 1 embarcação (Escuna ou Caravela) e confirme.",
				"""
				• Os capitães são divididos em lotes: você só pode escolher um capitão do seu lote.
				• A escolha da embarcação é secreta; os outros jogadores só veem seu capitão e seu navio quando todos confirmarem.
				• O capitão define nacionalidade, porto de origem, perícias e habilidade especial; a embarcação define casco, mastros, carga, tripulação, canhões e manobrabilidade.
				• Você começa com 10 ouros no porto de origem do capitão.""");
	}

	private static Conteudo escolhaEmbarcacao() {
		return new Conteudo("Preparação — escolha da embarcação",
				"Seu capitão já foi sorteado. Escolha sua embarcação no cartão \"Sua embarcação\" (aba Jogador): Escuna ou Caravela.",
				"""
				• A escolha da embarcação é secreta; os demais jogadores só veem o navio escolhido após todos confirmarem.
				• Escuna e Caravela têm rigidez, carga, tripulação, canhões e manobrabilidade diferentes.
				• Você começa com 10 ouros no porto de origem do seu capitão.""");
	}

	private static Conteudo aguardandoRevelacao() {
		return new Conteudo("Preparação — aguardando revelação",
				"Escolha registrada. Aguarde os outros jogadores confirmarem a escolha de capitão/embarcação — a partida começa quando a preparação for revelada.",
				"""
				• Enquanto a preparação não é revelada, os capitães e embarcações dos outros jogadores ficam ocultos.
				• Ao revelar, cada jogador começa em seu porto de origem com 10 ouros e 3 ações no primeiro turno.""");
	}

	private static Conteudo decisao(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder("Resolva a decisão pendente.");
		if (!c.decisaoDescricao().isBlank()) {
			oQueFazer.append(' ').append(c.decisaoDescricao());
		}
		oQueFazer.append("\nAbra a aba Decisão (ou o item DECISÃO PENDENTE no menu do navio), escolha uma opção e clique em \"Responder decisão\".");
		return new Conteudo("Decisão pendente", oQueFazer.toString(), regraDecisao(c.decisaoId()));
	}

	private static String regraDecisao(String decisaoId) {
		String id = decisaoId == null ? "" : decisaoId.toUpperCase(java.util.Locale.ROOT);
		if (id.startsWith("COMBATE_")) {
			return """
					• Combate naval: escolha uma das opções legais da rodada/fase (atirar, abordar, fugir, puas, ganchos, habilidade, local do impacto, arma especial etc.).
					• Quando a decisão aceitar dados específicos, selecione os dados que quer repetir; a decisão não avança até você responder.
					• A tela dedicada de combate mostra o estado dos navios, as fases e o resultado ao final.""";
		}
		if (id.startsWith("MERCANTE_")) {
			return """
					• Ataque mercante: o encontro acontece após um Rastrear bem-sucedido contra a ficha de mercador.
					• Resolva as opções na ordem (atacar/desistir, arma especial, descartar/trocar/adicionar carga) até o desfecho.
					• Em caso de derrota, o relatório fica na tela até você confirmar.""";
		}
		if (id.contains("RUMOR")) {
			return """
					• Você atingiu o limite de rumores: escolha entre manter o rumor atual ou trocar pelo novo.
					• O rumor descartado volta para o baralho de rumores; a decisão não avança sozinha.""";
		}
		if (id.startsWith("GLORIA_")) {
			return """
					• Carta de glória: escolha como aplicar o efeito da carta na janela/momento indicado.
					• A decisão não avança sozinha e o servidor recusa outras ações enquanto ela está pendente.""";
		}
		return """
				• Enquanto houver uma decisão pendente sua, o servidor recusa outras ações.
				• Escolha uma das opções legais e confirme; quando a decisão aceitar dados específicos, marque os dados que quer repetir.
				• A decisão não avança sozinha.""";
	}

	private static Conteudo saque() {
		return new Conteudo("Saque pendente",
				"Há um espólio de combate esperando decisão. Abra a aba Saque e escolha \"Saquear tudo\", \"Capturar navio\" (se disponível), \"Ignorar saque\" ou selecione ouro, cargas, cartas, armas, especialistas e rumor e clique em \"Aplicar seleção\".",
				"""
				• O saque aparece após vencer um combate/abordagem. Você pode pegar todo o espólio, capturar o navio quando permitido, ignorar tudo ou escolher item a item.
				• No modo de seleção, o ouro não pode passar do disponível e a captura só vale se estiver habilitada.
				• O espólio fica visível somente para o vencedor até a decisão ser concluída.""");
	}

	private static Conteudo aguardandoDecisao(Contexto c) {
		String quem = c.aguardandoJogador().isBlank() ? "outro jogador" : c.aguardandoJogador();
		return new Conteudo("Aguardando decisão de " + quem,
				"Aguarde " + quem + " resolver a decisão pendente. Suas ações ficam bloqueadas até lá.",
				"""
				• O servidor mantém a decisão pendente sem avançar automaticamente.
				• Enquanto a decisão for de outro jogador, seus comandos de jogo não são aceitos.""");
	}

	private static Conteudo noMar(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder(localizacao(c)).append('\n');
		String vez = situacaoVez(c);
		if (!vez.isBlank()) {
			oQueFazer.append(vez).append('\n');
		}
		oQueFazer.append("Clique no seu navio (ou na imagem do capitão) para abrir o menu: Mover para uma zona adjacente, Atracar no porto da zona, Rastrear um alvo, Porto e Passar. Na aba Turno ficam também Investigar rumor (mar), Declarar vitória, Aposentar, Usar carta de glória e Enterrar ouro.");
		return new Conteudo("No mapa (mar)", oQueFazer.toString(), REGRA_MAR);
	}

	private static Conteudo noPorto(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder(localizacao(c)).append(".\n");
		String vez = situacaoVez(c);
		if (!vez.isBlank()) {
			oQueFazer.append(vez).append('\n');
		}
		if (c.porto().acaoUtilizada()) {
			oQueFazer.append("A ação de porto deste turno já foi usada. Você pode Desatracar (1 ação, se ainda tiver ações) ou Passar para encerrar o turno.");
		} else if (!c.turnoAtivo()) {
			oQueFazer.append("Quando for sua vez, clique em \"Abrir ação de porto\" (aba Porto) ou no menu do navio → Porto para iniciar a ação de porto.");
		} else {
			oQueFazer.append("Clique em \"Abrir ação de porto\" (aba Porto) ou no menu do navio → Porto para iniciar. Atividades: Vender, Comprar, Estaleiro, Recrutar, Missão, Obter/Investigar rumor, Especialista e Enterrar ouro. Para sair do porto, use Desatracar (1 ação) ou Passar.");
		}
		return new Conteudo("No porto", oQueFazer.toString(), REGRA_PORTO);
	}

	private static Conteudo porAbaPorto(Contexto c) {
		return switch (c.porto().aba()) {
			case ABA_PORTO_VENDER -> venda(c, false);
			case ABA_PORTO_COMPRAR -> compra(c, false);
			case ABA_PORTO_ESTALEIRO -> estaleiro();
			case ABA_PORTO_TRIPULACAO -> tripulacaoMissaoRumor(c);
			case ABA_PORTO_ESPECIALISTA -> especialistaOuro(c);
			default -> new Conteudo("Ação de porto aberta", localizacao(c)
					+ ". Escolha uma atividade na aba Porto ou saia do porto com Desatracar.",
					REGRA_PORTO);
		};
	}

	private static Conteudo venda(Contexto c, boolean telaDedicada) {
		if (c.porto().vendasBloqueadas()) {
			return new Conteudo("Vender mercadoria",
					"As vendas estão bloqueadas nesta ação de porto porque a demanda já foi trocada. Escolha outra atividade ou saia do porto.",
					REGRA_VENDA);
		}
		if (c.porto().usou(AcaoPorto.ATIVIDADE_VENDER)) {
			return new Conteudo("Vender mercadoria",
					"A venda já foi usada nesta ação de porto. Escolha outra atividade ou saia do porto.",
					REGRA_VENDA);
		}
		String oQueFazer = telaDedicada
				? "A tela de venda destaca as mercadorias em demanda local. Ajuste as quantidades, confira o total e clique em \"CONFIRMAR VENDA\". \"VOLTAR AO PORTO\" (ou Esc) cancela sem aplicar."
				: "Na aba Porto → Vender, selecione as cargas na lista \"Carga\" e clique em \"Vender selecionadas\". A venda deve ser a primeira atividade da ação de porto.";
		return new Conteudo("Vender mercadoria", oQueFazer, REGRA_VENDA);
	}

	private static Conteudo compra(Contexto c, boolean telaDedicada) {
		if (c.porto().usou(AcaoPorto.ATIVIDADE_COMPRAR)) {
			return new Conteudo("Comprar mercadoria",
					"A compra já foi usada nesta ação de porto. Escolha outra atividade ou saia do porto.",
					REGRA_COMPRA);
		}
		String oQueFazer;
		if (telaDedicada) {
			oQueFazer = "A tela de compra já consultou a oferta secreta. Ajuste as quantidades, confira o porão, o ouro e o preço, e clique em \"CONFIRMAR COMPRA\". \"VOLTAR AO PORTO\" (ou Esc) cancela sem aplicar.";
		} else if (c.porto().compraEmAndamento()) {
			oQueFazer = "A oferta já está aberta. Selecione na lista \"Oferta\" as cargas que quer comprar e clique em \"Comprar selecionadas\".";
		} else {
			oQueFazer = "Clique em \"Consultar oferta\" para abrir a oferta secreta do porto. Depois selecione na lista \"Oferta\" as cargas que quer comprar e clique em \"Comprar selecionadas\".";
		}
		return new Conteudo("Comprar mercadoria", oQueFazer, REGRA_COMPRA);
	}

	private static Conteudo estaleiro() {
		return new Conteudo("Estaleiro",
				"Escolha o serviço (Comprar navio, Reparar, Comprar modificação, Reativar casco ou Arma especial), preencha os campos necessários e clique em \"Executar estaleiro\" / confirme na tela do estaleiro.",
				"""
				• Cada serviço de estaleiro pode ser usado 1 vez por ação de porto e custa conforme o tipo de navio/catálogo.
				• Reparar: 2 ouros por ponto de dano, descontados eventuais pontos gratuitos de porto/habilidade.
				• Comprar navio troca a embarcação atual (o valor do navio antigo é descontado); Comprar modificação instala uma melhoria do porto; Reativar casco recupera o casco destruído.
				• Arma especial: compra uma arma do catálogo ou vende uma arma da sua posse.""");
	}

	private static Conteudo recrutamento() {
		return new Conteudo("Recrutar tripulação",
				"Role o teste de Liderança na tela de recrutamento. Em sucesso a tripulação é completada sem custo; em falha, escolha quantos marinheiros contratar por 2 ouros cada (respeitando as vagas e o ouro) e confirme. \"CANCELAR / VOLTAR\" desiste do recrutamento.",
				"""
				• Recrutar exige teste de Liderança e só pode ser feito 1 vez por ação de porto, até a capacidade do navio.
				• Em sucesso, a tripulação é completada até a capacidade sem custo. Em falha, você pode contratar tripulantes pagando 2 ouros por marinheiro, até o ouro disponível.
				• Portos/efeitos que permitem recrutamento gratuito dispensam o teste e o custo. Piratas não podem recrutar em Petite Goave.""");
	}

	private static Conteudo tripulacaoMissaoRumor(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder("""
				Na aba Porto → Tripulação/Missão/Rumor:
				• Recrutar: informe os tripulantes e clique em "Recrutar".
				• Missão: selecione a missão e clique em "Executar missão".
				• Rumor: clique em "Obter rumor" para abrir a taverna, ou em "Investigar rumor (porto)" quando estiver no porto do seu rumor ativo.""");
		if (c.porto().usou(AcaoPorto.ATIVIDADE_RECRUTAR)) {
			oQueFazer.append("\nRecrutar já foi usado nesta ação de porto.");
		}
		if (c.porto().usou(AcaoPorto.ATIVIDADE_MISSAO)) {
			oQueFazer.append("\nA atividade de missão já foi usada nesta ação de porto.");
		}
		if (c.porto().usou(AcaoPorto.ATIVIDADE_RUMOR)) {
			oQueFazer.append("\nObter rumor já foi usado nesta ação de porto.");
		}
		if (c.porto().usou(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)) {
			oQueFazer.append("\nInvestigar rumor já foi usado neste turno.");
		}
		return new Conteudo("Tripulação, missão e rumor", oQueFazer.toString(), """
				• Recrutar: exige teste de Liderança. Em sucesso a tripulação é completada até a capacidade; em falha você pode contratar até o ouro disponível pagando 2 ouros por tripulante. Não é possível passar da capacidade do navio; piratas não recrutam em Petite Goave.
				• Missão: a conclusão acontece no local indicado pela carta e exige o teste da perícia dela; a atividade MISSAO pode ser usada 1 vez por ação de porto. Em falha a missão é descartada, salvo quando a carta indicar que permanece.
				• Obter rumor: custa 2 ouros e exige teste de Influência (alguns portos/efeitos/habilidades reduzem ou dispensam o custo/teste). Em sucesso você recebe uma carta de rumor; em falha o ouro pago é perdido. O limite é de 1 rumor ativo (2 com a habilidade específica); ao exceder, escolha qual manter e o descartado volta ao baralho.
				• Investigar rumor: só no porto indicado pelo rumor ativo, usa a atividade INVESTIGAR_RUMOR uma vez por turno e revela se o rumor é verdadeiro ou falso, com a recompensa/desfecho.""");
	}

	private static Conteudo especialistaOuro(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder(
				"Para contratar um especialista, selecione-o na lista (apenas especialistas do porto atual aparecem) e clique em \"Contratar especialista\". Para enterrar ouro, informe a quantidade e clique em \"Enterrar no porto\".");
		if (c.porto().usou(AcaoPorto.ATIVIDADE_ESPECIALISTA)) {
			oQueFazer.append("\nA contratação de especialista já foi usada nesta ação de porto.");
		}
		if (c.porto().usou(AcaoPorto.ATIVIDADE_ENTERRAR_OURO)) {
			oQueFazer.append("\nEnterrar ouro já foi usado nesta ação de porto.");
		}
		return new Conteudo("Especialista e ouro", oQueFazer.toString(), """
				• Especialista: só pode ser contratado no porto indicado pela carta e exige teste de Liderança. Em sucesso a contratação é gratuita; em falha você paga 2 ouros para contratar ou desiste. Não é possível ter dois especialistas do mesmo tipo.
				• Enterrar ouro: só é permitido no porto de origem do capitão (ou em portos adicionais liberados por habilidade). O ouro enterrado é secreto, sai do ouro a bordo e rende pontos de ouro escondido; em St. Maarten há taxa de 5 ouros.""");
	}

	private static Conteudo obterRumor() {
		return new Conteudo("Obter rumor",
				"A tela da taverna executou o teste de Influência. Em sucesso, veja a carta do novo rumor; se você já tiver o limite de rumores, escolha \"MANTER RUMOR ATUAL\" ou \"TROCAR PELO NOVO RUMOR\". Depois clique em \"CONFIRMAR DECISÃO & VOLTAR AO MAPA\" (ou Esc).",
				"""
				• Obter rumor custa 2 ouros e exige teste de Influência (portos/efeitos/habilidades podem reduzir ou dispensar custo/teste). Em falha, o ouro pago é perdido e nenhum rumor é obtido.
				• A atividade pode ser usada 1 vez por ação de porto. O limite é de 1 rumor ativo (2 com a habilidade específica); ao exceder, você escolhe qual manter e o descartado volta ao baralho de rumores.
				• O rumor obtido fica no seu Tabuleiro do Jogador e indica o local/ação para investigá-lo depois.""");
	}

	private static Conteudo resolucaoRumor() {
		return new Conteudo("Resolução de rumor",
				"A tela mostra o rumor revelado, o teste de perícia e o veredito (RUMOR VERDADEIRO/FALSO). Confira a glória, as recompensas e o destino da carta e clique em \"CONFIRMAR E RETORNAR AO MAPA\" (ou Esc).",
				"""
				• Investigar um rumor só é possível no local indicado (porto do rumor ou zona marítima do rumor) e usa a atividade INVESTIGAR_RUMOR uma vez por turno.
				• O teste usa a perícia indicada na carta. O resultado revela se o rumor é verdadeiro ou falso e aplica o desfecho/recompensa descritos na carta.
				• A carta de rumor é descartada ao final da investigação.""");
	}

	private static Conteudo missao(boolean relatorio) {
		String oQueFazer = relatorio
				? "A tela de relatório reivindica a missão e mostra o resultado. Confira as recompensas e use o botão/Esc para voltar ao mapa."
				: "A tela de resolução mostra a carta da missão, o teste de perícia e o veredito (MISSÃO CONCLUÍDA/NÃO CONCLUÍDA). Use \"REIVINDICAR RECOMPENSAS & VOLTAR AO MAPA\" (ou Esc) ao terminar.";
		return new Conteudo(relatorio ? "Relatório de missão" : "Resolução de missão", oQueFazer, """
				• A missão só pode ser reivindicada/concluída no local indicado pela carta: conclusões de porto na ação de porto (atividade MISSAO) e conclusões marítimas via Rastrear na zona correta.
				• Postos comerciais holandeses: estabeleça postos em quatro portos não holandeses distintos, recebendo 5 ouros por posto; depois conclua em Curaçao para receber mais 20 ouros.
				• A conclusão exige o teste da perícia da missão; em sucesso são aplicadas as recompensas (ouro, glória, carta de glória, carga, rumor etc.).
				• Em falha a missão é descartada, salvo quando a própria carta indicar que ela permanece. A atividade MISSAO também precisa ainda não ter sido usada no turno.""");
	}

	private static Conteudo combate() {
		return new Conteudo("Combate naval",
				"Resolva a decisão de combate na coluna de opções (ou no menu DECISÃO PENDENTE). Escolha a opção legal da fase/rodada e, quando houver, os dados a repetir. Enquanto a decisão for do adversário, a tela apenas aguarda.",
				"""
				• O combate naval ocorre em rodadas com fases (declaração, ganchos, impactos etc.); cada participante escolhe as ações legais quando for sua vez.
				• Se tiver Rerrolar navegação, escolha a carta e o teste próprio ou do adversário; selecione os dados e confirme. Sem seleção, todos são repetidos.
				• Rerrolar canhão repete todo o teste de quem escolheu atirar.
				• O resultado dos testes é aplicado aos locais de impacto (casco, mastros, canhões, carga e tripulação).
				• Ao encerrar, a tela mostra vitória, derrota, fuga, abordagem ou empate e o seu resultado.""");
	}

	private static Conteudo ataqueMercante() {
		return new Conteudo("Ataque mercante",
				"A tela mostra o plano de ataque e as opções legais da decisão atual. Escolha a opção e clique no botão principal; o botão à direita recusa a opção ou encerra o ataque, conforme a fase.",
				"""
				• O ataque mercante começa após um Rastrear bem-sucedido contra a ficha de mercador.
				• Se tiver Rerrolar navegação, selecione a carta e os dados a repetir antes de usar armas ou alterar a carga. Sem seleção, todos os dados são repetidos.
				• Antes de aplicar os ícones, cartas disponíveis podem cancelar um impacto ou uma fuga: selecione a carta e o ícone, ou continue sem usá-la.
				• Resolva as decisões na ordem (atacar/desistir, arma especial, operações de carga) até o desfecho.
				• Vitória ou desistência voltam ao tabuleiro; derrota mantém o relatório inline até você confirmar.""");
	}

	private static Conteudo resumoTurno() {
		return new Conteudo("Resumo do início do turno",
				"Leia o resumo do início do seu turno e clique em \"OK / VOLTAR AO TABULEIRO\" para começar a agir. Confirmar não consome ação.",
				"""
				• O resumo mostra eventos da mesa, ações públicas dos outros jogadores e o status do seu navio.
				• Confirmar o resumo não custa ação e não substitui a resolução de uma decisão pendente.""");
	}

	private static String localizacao(Contexto c) {
		StringBuilder texto = new StringBuilder();
		if (c.emPorto()) {
			texto.append("Você está atracado no porto ")
					.append(c.porto().porto().isBlank() ? "atual" : c.porto().porto());
			if (!c.porto().zona().isBlank()) {
				texto.append(" (zona ").append(c.porto().zona()).append(')');
			}
		} else {
			texto.append("Você está no mar");
			if (!c.porto().zona().isBlank()) {
				texto.append(" da zona ").append(c.porto().zona());
			}
		}
		return texto.toString();
	}

	private static String situacaoVez(Contexto c) {
		if (c.turnoAtivo()) {
			if (c.acoesRestantes() > 0) {
				return "Sua vez — ações restantes: " + c.acoesRestantes() + ".";
			}
			if (c.portoAberto()) {
				return "Sua vez — ação de porto aberta (ações restantes: 0). Conclua as atividades e use Passar para encerrar o turno.";
			}
			return "Sua vez sem ações restantes. Use Passar para encerrar o turno.";
		}
		if (!c.aguardandoJogador().isBlank()) {
			return "Aguarde a decisão de " + c.aguardandoJogador() + ".";
		}
		if (!c.jogadorAtivo().isBlank()) {
			return "Aguarde a vez de " + c.jogadorAtivo() + ".";
		}
		return "";
	}
}
