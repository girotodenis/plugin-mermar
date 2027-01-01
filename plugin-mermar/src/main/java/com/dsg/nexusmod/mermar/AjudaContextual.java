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
		RECRUTAMENTO, OBTER_RUMOR, ENTERRAR_OURO, RESOLUCAO_RUMOR, RESOLUCAO_MISSAO, RELATORIO_MISSAO,
		COMBATE, ATAQUE_MERCANTE, FEEDBACK_EVENTO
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

	enum TopicoMenu {
		MOVER, ATRACAR, DESATRACAR, RASTREAR, PORTO, MISSAO, RUMOR, PASSAR, DECISAO, DECLARAR_VITORIA, MOVER_DESTINO,
		PORTO_VENDER, PORTO_COMPRAR, PORTO_ESTALEIRO, PORTO_RECRUTAR, PORTO_OBTER_RUMOR,
		PORTO_REIVINDICAR_MISSAO, PORTO_ENTERRAR_OURO, INVESTIGAR_RUMOR, RESOLVER_MISSAO,
		RASTREAR_JOGADOR, RASTREAR_NPC, RASTREAR_MERCADOR, DECISAO_OPCAO
	}

	record FocoMenu(TopicoMenu topico, String rotulo, String detalhe, boolean habilitado) {

		FocoMenu {
			rotulo = rotulo == null ? "" : rotulo;
			detalhe = detalhe == null ? "" : detalhe;
		}

		static FocoMenu nenhum() {
			return new FocoMenu(null, "", "", true);
		}

		boolean vazio() {
			return topico == null;
		}
	}

	private static final String REGRA_VENDA = """
			• A venda, quando realizada, deve ser a primeira atividade da ação de porto.
			• Carga da mercadoria em demanda no porto vale 6 ouros por carta; carga fora de demanda vale 3 ouros. Em Havana, a demanda vale 7 para não piratas; em Nassau, carga fora de demanda vale no máximo 2.
			• Vender ao menos uma carga em demanda troca a demanda do porto e bloqueia novas vendas na mesma ação de porto.
			• Vender 3 ou mais cargas em demanda no mesmo turno concede 1 glória e 1 carta de glória.
			• As cargas vendidas saem do porão; bônus de rumor, missão e habilidade podem alterar o total.
			• Comissário de bordo: com o especialista a bordo, cada venda no porto recebe +2 ouros extras (uma vez por venda, não por carga); o portador é imune a cartas de glória que afetam negativamente sua carga ou ouro (como Malandragem).
			• Acabar com o rum: depois de falhar em teste de Liderança ou Influência fora de combate (como o teste de Influência de Donaldo Doze Bolsos na venda), a carta pode transformar o teste em sucesso; descartar uma carga de rum mantém a carta na mão e, sem isso, a carta é descartada.
			• Contrabando: ao vender mercadorias, o dono da carta pode testar Influência; cada sucesso soma 2 ouros por carga vendida. Em falha, a venda prossegue sem bônus e o jogador perde o ouro ganho na venda de uma das cartas vendidas (sorteada entre elas); recusar mantém a carta na mão.
			• Carga preciosa: as joias da missão ocupam 1 espaço do porão e não podem ser vendidas; conclua ou devolva a missão para liberar o espaço.
			• Contratador de navio: com a missão ativa em Old Providence, cada Madeira comprada em outro porto recebe +3 ouros por carta; a demanda do porto (atual ou trocada) não altera o bônus nem a elegibilidade. Madeira comprada em Old Providence não é elegível (sem bônus e sem decisão de conclusão); cada venda de madeira elegível oferece concluir a missão agora ou continuar vendendo.
			• O perito: com a missão ativa em Basse-Terre, cada Especiaria comprada em Curaçao vale 9 ouros por carta na venda; a demanda local não altera nem pontua essa venda. Outras cargas na mesma ação vendem ao preço normal e a missão conclui automaticamente após a primeira venda elegível. Especiarias de outra origem, outras mercadorias e vendas em outros portos não recebem o preço especial.
			• Motim: após receber ao menos 12 ouros de ouro base numa venda, o dono da carta escolhe pagar 5 ouros ou testar Liderança; em sucesso não paga, em falha deve pagar 10 ouros ou, sem ouro suficiente, o capitão morre. Sem 5 ouros para a escolha, o capitão também morre; a carta é descartada ao confirmar.""";

	private static final String REGRA_COMPRA = """
			• A compra exige consultar a oferta secreta antes de escolher as cargas; cada item listado é 1 carta de carga.
			• Preço unitário: 3 ouros por 1 carta da mesma mercadoria, 2 ouros por 2 e 1 ouro por 3 ou mais.
			• A quantidade comprada não pode exceder o porão livre nem o ouro disponível. As cargas não escolhidas saem da oferta.
			• A compra pode ser usada 1 vez por ação de porto. Em Nassau, o preço máximo é 2; em Santo Domingo, é possível rerrolar a oferta uma vez por 1 ouro; em Cartagena, 3 ou mais cargas normais dão desconto na mais cara.
			• Carga especial de missão: enquanto as armas de Contrabando de armas ocupam o porão, não é possível comprar outras mercadorias; conclua ou descarte a missão para liberar a capacidade. As joias de Carga preciosa ocupam 1 espaço do porão e não podem ser vendidas; conclua ou devolva a missão para liberar a capacidade.""";

	private static final String REGRA_PORTO = """
			• 1 ação de porto por turno: abrir a ação custa 1 das 3 ações e libera as atividades de porto sem custo extra de ação; cada atividade pode ser usada 1 vez por ação de porto.
			• Atividades: Vender (se houver venda, deve ser a primeira), Comprar (consulte a oferta secreta), Estaleiro, Recrutar (teste de Liderança), Obter rumor (2 ouros + Influência), Investigar rumor (no local do rumor), Especialista (Liderança) e Enterrar ouro (porto de origem ou habilidade). As missões ficam no menu de primeiro nível Missão e a investigação do rumor ativo no menu de primeiro nível Rumor.
			• Acabar com o rum: em falha de teste de Liderança ou Influência fora de combate (recrutar, contratar especialista, obter/investigar rumor), a carta pode transformar o teste em sucesso; descartar uma carga de rum mantém a carta na mão e, sem isso, a carta é descartada.
			• Traído: depois que um jogador pirata escolhe uma ação de porto, o dono da carta pode obrigá-lo a testar Liderança; em falha, o pirata pode pagar 5 ouros e continuar ou escapar pelo restante do turno (sem 5 ouros, pagar fica indisponível com motivo e escapar é obrigatório, consumindo as ações restantes e encerrando o turno).
			• Brindem rapazes: depois que outro jogador escolhe uma ação de porto, o dono da carta pode escolhê-lo como alvo; o alvo testa Liderança e, em falha, sua tripulação vai a zero e ele perde uma carta de glória aleatória (recusar mantém a carta na mão).
			• Contrabando: ao vender mercadorias, o dono da carta pode testar Influência; cada sucesso soma 2 ouros por carga vendida. Em falha, a venda prossegue sem bônus e o jogador perde o ouro ganho na venda de uma das cartas vendidas (sorteada entre elas); recusar mantém a carta na mão.
			• Motim: após receber ao menos 12 ouros de ouro base numa venda, o dono da carta escolhe pagar 5 ouros ou testar Liderança; em sucesso não paga, em falha deve pagar 10 ouros ou, sem ouro suficiente, o capitão morre. Sem 5 ouros para a escolha, o capitão também morre; a carta é descartada ao confirmar.
			• Sair do porto com Desatracar encerra a ação de porto; Rastrear não funciona enquanto estiver atracado.
			• Com Clemência ativa, use o ícone junto à recompensa de nível 1 para confirmar o pagamento de 5 ouros e obter perdão de uma nação.
			• Passar encerra o turno e só fica disponível após usar todas as 3 ações (0 restantes), exceto no modo teste. Com uma ação de porto aberta, use Passar depois de zerar as ações para encerrar o turno.""";

	private static final String REGRA_VISUALIZACAO_ISOMETRICA = """
			• Visualização do tabuleiro: o tabuleiro isométrico é sempre o padrão; o mapa 2D (tabuleiro clássico) só pode ser usado no modo teste, com a opção "Mapa 2D (somente modo teste)" marcada nas configurações do Mermar e jogadores automáticos de teste configurados. No tabuleiro isométrico, a câmera usa fit cover: o mapa cobre toda a tela sem faixas vazias (o fit pode cortar temporariamente as bordas; use pan/arrastar ou as setas para alcançá-las). A roda do mouse dá zoom ancorado no cursor; arrastar ou as setas fazem pan; os botões/atalhos + e - controlam o zoom, 0 ou Home resetam no fit e os botões +, - e fit ficam no canto do painel. Os barcos ficam sempre virados para a esquerda e não se sobrepõem a outros barcos nem a portos alheios (em porto ficam atracados 40% menores, com o anel colorido encostado no porto; separação em zona, ordem de desenho por profundidade e animação também respeitam a separação); cada barco tem um anel colorido: Jogador 1 vermelho, Jogador 2 verde, Jogador 3 amarelo e Jogador 4 azul; NPC pirata preto e NPC não pirata branco, com sombra e mar em aquarela contínuo mais contrastado (zonas e portos seguem a disposição do mapa clássico). Os menus flutuantes continuam ancorados em navios e zonas: clicar em qualquer ponto do anel colorido do próprio barco (não só no casco) abre o menu flutuante do jogador. Após Rastrear e deixar o mercador partir, o mercador revelado aparece na zona com bandeira e um anel vermelho único (#C62828), somente contorno com o mar visível no interior (sem sombra/preenchimento) e sem rótulo adicional, sem sobrepor portos ou outros barcos; o barco do mercador é 40% menor que um navio comum (naufrágio e caixas mantêm o tamanho). Após o ataque mercante, um sucesso deixa uma cena de naufrágio e a fuga do mercador deixa caixas de carga (local destruído não deixa cena); as cenas aparecem em R e R+1 e somem no início de R+2. O tabuleiro clássico é fallback e não desenha mercador nem cenas. Se o layout ou a arte isométrica faltarem/falharem, a tela volta automaticamente ao tabuleiro clássico sem alterar a configuração.""";

	private static final String REGRA_MAR = """
			• Mover: no mar, só é permitido ir para uma zona adjacente (não a mesma zona), custando 1 ação.
			• Atracar: entra no porto da sua zona atual e custa 1 ação. Só funciona se a zona tiver porto e o porto aceitar seu navio: o porto de origem do capitão e Port Royal sempre aceitam; recompensa ativa ou guerra contra a nação do porto bloqueiam a entrada, salvo habilidade.
			• Desatracar: estando atracado, sai para o mar da mesma zona e custa 1 ação. Para ir a outra zona, primeiro Desatraque e depois use Mover.
			• Rastrear: só no mar e custa 1 ação; escolha outro jogador no mar da zona, um NPC da zona ou a ficha de mercador presente. O resultado depende do teste de Rastrear; cada alvo só pode ser rastreado uma vez por turno. Sucesso contra mercador abre o ataque mercante.
			• Exploração hábil: depois de falhar em um teste de Rastrear, a carta permite considerar que a rolagem teve 1 sucesso, consumindo a carta e seguindo o encontro; recusar mantém a carta e a falha.
			• Observador: ao Rastrear, o portador pode repetir 1 dado do teste (1 dado por teste), oferecido antes de Exploração hábil; é imune a Neblina e Escolta de qualquer origem, com o efeito bloqueado por inteiro.
			• Grande escapada: ao ser encontrado por um Rastrear (de jogador ou NPC hostil), a carta permite fugir antes do combate; no ataque mercante, descarta as cartas compradas e encerra o ataque.
			• Suborno no mar: antes de combater um NPC hostil (encontro por movimento, início de turno ou Rastrear), a carta permite pagar 5 ouros para evitar a batalha; confirmar descarta a carta e cancela o combate sem recompensa nem glória extra, com o NPC permanecendo na zona; recusar mantém a carta e o combate ocorre.
			• Ele foi por ali: ao encontrar um NPC (encontro por movimento, início de turno ou Rastrear), a carta permite evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente escolhida; confirmar descarta a carta, e recusar mantém a carta e o combate ocorre.
			• Acabar com o rum: depois de falhar em teste de Liderança ou Influência fora de combate (movimento, aporte, rumor), a carta pode transformar o teste em sucesso; descartar uma carga de rum mantém a carta na mão e, sem isso, a carta é descartada.
			• Investigar rumor (mar): só na zona do rumor ativo quando o rumor pede RASTREAR.
			• Com Clemência ativa, use o ícone junto à recompensa de nível 1 para confirmar o pagamento de 5 ouros e obter perdão de uma nação.
			• Passar encerra seu turno e só fica disponível após usar todas as 3 ações (0 restantes), exceto no modo teste.
			• Declarar vitória fica no menu flutuante do navio (aberto ao clicar no próprio navio); o botão Declarar vitória da aba Turno é apenas uma alternativa de acessibilidade. É ação livre: não consome ação nem encerra o turno. A opção aparece/habilita apenas na sua vez, com a partida ativa e a preparação revelada, sem decisão ou sucessão pendente, ainda não tendo declarado e com glória pública + pontos secretos >= meta. A partida não encerra na declaração: encerra ao fim da rodada em que houve ao menos uma declaração.
			• As demais ações (usar carta de glória, enterrar ouro, aposentar) ficam na aba Turno.""";

	private AjudaContextual() {
	}

	static Conteudo para(Contexto contexto) {
		Contexto c = normalizar(contexto);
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
			case ENTERRAR_OURO -> enterrarOuro();
			case RESOLUCAO_RUMOR -> resolucaoRumor();
			case RESOLUCAO_MISSAO -> missao(false);
			case RELATORIO_MISSAO -> missao(true);
			case COMBATE -> combate();
			case ATAQUE_MERCANTE -> ataqueMercante();
			case FEEDBACK_EVENTO -> feedbackEvento();
			case TABULEIRO -> null;
		};
	}

	private static Conteudo feedbackEvento() {
		return new Conteudo("Feedback de evento ou rastreio",
				"Veja o resultado da rolagem de dados e clique em OK (ou Prosseguir) para continuar. Em tempestades, a partida aguarda a confirmação de todos os jogadores que viram esta tela.",
				"""
				• Eventos como tempestades exigem um teste de perícia no fim do turno para evitar dano; os dados rolados e o resultado aparecem nesta tela.
				• Se o teste de Rastrear falhar contra um mercador, esta tela aparece para o jogador que fez o teste, mostrando a perícia, os dados rolados e a falha.
				• Em caso de dano, os locais de impacto atingidos são informados.
				• O Médico do navio aparece aqui no pós-batalha com o teste de Liderança e a tripulação recuperada; no evento Praga, mostra a imunidade do portador do Médico.
				• Enquanto a tela estiver pendente, o jogador que precisa confirmar não pode enviar novas ações; em tempestades todos os jogadores precisam confirmar para o turno continuar.""");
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
		return new Conteudo("Decisão pendente", oQueFazer.toString(), regraDecisao(c));
	}

	private static String regraDecisao(Contexto c) {
		String decisaoId = c == null ? "" : c.decisaoId();
		String id = decisaoId == null ? "" : decisaoId.toUpperCase(java.util.Locale.ROOT);
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_RETORNO_SOBREVIVENTE)) {
			return """
					• Sobrevivente: o capitão foi conservado após a derrota e retorna no início do próximo turno no porto de origem do capitão.
					• Escolha a embarcação de retorno: Escuna ou Caravela. O jogador volta atracado no porto de origem e perde ouro, cargas, modificações, armas especiais e especialistas do navio perdido.
					• O jogador mantém cartas de glória, rumores, missão e recompensas, sem receber novas cartas de glória por essa morte.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_NAVIO_HISTORIA)) {
			return """
					• Navio com uma história: após perder um combate de tripulação sem que o adversário reivindique o navio, o dono da carta decide se o novo capitão inicia com essa embarcação.
					• Confirmar preserva o mesmo tipo e dano (fora da tripulação), recupera a tripulação, inicia o novo capitão na mesma zona do combate e descarta a carta.
					• Recusar mantém o fluxo normal de sucessão/morte; se o adversário reivindicar/capturar o navio, a carta não é oferecida. O uso direto fora dessa janela é recusado.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE)) {
			return """
					• Lilly livre: escolha o NPC naval ativo que será o almirante adversário do resgate em St. John.
					• O combate de tripulação usará a tripulação e a Liderança do NPC escolhido; após sobreviver a 1 rodada você poderá interromper e concluir com 15 ouros ou continuar.
					• Sem NPC naval ativo em jogo não há almirante disponível e a conclusão é recusada com motivo legível.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_SAIDA_PORTO)) {
			return """
					• Transporte de prisioneiro: ao sair de Port Royal com a missão ativa, você escolhe se liberta o prisioneiro e o contrata como especialista.
					• Libertar não tem custo: concede o especialista Prisioneiro libertado (anula 1 impacto na tripulação uma vez por batalha/ataque, permanente enquanto contratado), +1 recompensa INGLATERRA e encerra a missão como concluída.
					• Recusar mantém a missão ativa para ser concluída em Nassau por 10 ouros.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MISSAO_CONCLUIR_VENDA)) {
			return """
					• Contratador de navio: após vender madeira elegível em Old Providence (comprada em outro porto), o jogador escolhe concluir a missão agora ou continuar vendendo.
					• Concluir aplica a recompensa da carta e encerra a missão; continuar mantém a missão ativa e a próxima venda de madeira elegível oferece a decisão novamente.
					• Madeira comprada em Old Providence não é elegível: não recebe +3 ouros nem oferece a decisão de conclusão. A demanda do porto não altera o bônus.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_COMBATE_TRIPULACAO_MISSAO)) {
			return """
					• Combate de tripulação da missão: após sobreviver a 1 rodada, escolha CONTINUAR para disputar a próxima rodada ou INTERROMPER para encerrar o combate sem vencedor.
					• Interromper resgata a pessoa e conclui a missão com 15 ouros (Lilly livre); vencer também conclui com 15 ouros; derrota mata o capitão.
					• A decisão mostra o adversário (tripulação e Liderança) e o número de rodadas sobrevividas.""";
		}
		if (id.startsWith("COMBATE_INICIO_")) {
			return """
					• Início do combate naval: cartas como Neblina oferecem escolher a ação de combate que você quer proteger na primeira rodada.
					• Enquanto a proteção estiver ativa, armas de longo alcance contra você são bloqueadas; a carta é consumida ao confirmar a ação.
					• Se o oponente for imune à carta (ex.: Observador é imune a Neblina e Escolta), a carta não é oferecida e o bloqueio é registrado com motivo legível.
					• A tela dedicada de combate mostra a proteção ativa no cabeçalho e no registro do combate.""";
		}
		if (id.startsWith("COMBATE_REACAO_IMPACTO_")) {
			return """
					• Reação de carta a impacto de canhão: Tiro frouxo cancela 1 impacto recebido e o reflete ao atacante no mesmo local, respeitando as regras de dano e afundamento do atacante.
					• A reação é oferecida ao alvo do impacto; se o atacante usa Canhões giratórios ou tem Mestre atirador (imune a Tiro frouxo), a reação não aparece e o impacto original permanece.
					• Confirmar o uso consome a carta e registra a reação no registro do combate; recusar mantém o impacto no seu navio.""";
		}
		if (id.startsWith("COMBATE_RECARGA_RAPIDA_")) {
			return """
					• Recarga rápida: após causar impactos de canhão, o dono da carta escolhe usá-la para rolar 1 dado por impacto recém-causado, até o limite de 5 dados.
					• Cada sucesso gera um novo impacto no oponente com nova localização (rolada ou escolhida pelo alvo no sucesso), resolvido como impacto de canhão normal; não aplica dano direto no casco.
					• Os novos impactos gerados não encadeiam nova recarga (não contam como recém-causados para outra recarga ou cópia); a carta é descartada ao confirmar e, sem sucessos, nenhum impacto extra é gerado.
					• O impacto de Canhões giratórios, antes do combate de tripulação, também dispara a recarga (1 dado por impacto).""";
		}
		if (id.startsWith("COMBATE_ESPECIALISTA_IMPACTO_")) {
			return """
					• Mestre atirador: uma vez por batalha, cancela 1 impacto nos próprios canhões (CANHOES) antes de aplicar o dano.
					• A decisão mostra o uso restante e avisa que o portador é imune a Rerrolar canhão e Tiro frouxo.
					• Confirmar o uso marca o recurso como usado na batalha; recusar mantém o impacto no seu navio. O uso é restaurado em uma nova batalha.""";
		}
		if (id.startsWith("COMBATE_ESPECIALISTA_LOCAL_")) {
			return """
					• Capitão atirador: ao acertar com canhões (ATIRAR e Armas de longo alcance) ou com Puas, o dono do especialista pode repetir 1 dado de localização de impacto por acerto.
					• A decisão mostra o dado atual; a nova localização substitui a sorteada e é aplicada ao impacto (se o novo dado der sucesso/caveira, o alvo escolhe o local na janela de local).
					• O limite é 1 repetição por acerto (disparo que causa impacto(s)), não por impacto nem por batalha; recusar mantém a localização sorteada. Impactos da Recarga rápida e de Canhões giratórios não geram nova repetição.""";
		}
		if (id.startsWith("MERCANTE_ESPECIALISTA_IMPACTO_")) {
			return """
					• Mestre atirador no ataque mercante: uma vez por ataque mercante, cancela 1 impacto nos próprios canhões (CANHOES) antes de aplicar o dano.
					• Prisioneiro libertado (missão Transporte de prisioneiro): uma vez por ataque mercante, cancela 1 impacto na tripulação (TRIPULACAO) antes de aplicar o dano, enquanto contratado.
					• A decisão mostra o uso restante e avisa que o portador é imune a Rerrolar canhão e Tiro frouxo (Mestre atirador).
					• Confirmar o uso marca o recurso como usado neste ataque; recusar aplica o impacto normalmente.""";
		}
		if (id.startsWith("COMBATE_EVITAR_ABORDAGEM_")) {
			return """
					• Reação de carta à abordagem: Evitar abordagem cancela a abordagem bem-sucedida do oponente ao fim da rodada naval; o combate de tripulação não começa e o combate naval continua na rodada seguinte.
					• A reação é oferecida ao alvo da abordagem; se o abordador usou Ganchos na tentativa, a opção não é oferecida e o combate de tripulação ocorre normalmente.
					• Confirmar o uso consome a carta e registra a abordagem cancelada no registro do combate; recusar inicia o combate de tripulação.""";
		}
		if (id.startsWith("COMBATE_ESCOLTA_")) {
			return """
					• Escolta: no início do combate contra outro jogador, o navio naval presente na sua zona luta no lugar do jogador (com os valores do navio naval; o jogador não sofre dano); contra NPC pirata, evita a batalha e o encontro é cancelado.
					• Requisitos: pagar 5 ouros, não possuir recompensas e ter um navio naval na mesma zona do jogador. Quando indisponível, a opção da carta aparece desabilitada com o motivo.
					• Se o oponente for imune a Escolta (ex.: Observador), a carta é bloqueada por inteiro e a opção aparece indisponível com o motivo legível.
					• Confirmar debita 5 ouros, consome a carta e registra o resultado; recusar mantém a carta na mão e o combate segue normalmente.""";
		}
		if (id.startsWith("COMBATE_NAVIO_MISSAO_")) {
			return """
					• Reunir poder: no início do combate naval, se houver um NPC pirata ativo na sua zona ou em zona adjacente, você pode lutar com o navio Alerta Pirata (o primeiro NPC pirata na ordem) em vez do seu navio.
					• O Alerta Pirata é movido para a sua zona e luta com os atributos, canhões, tripulação e perícias dele; você não sofre dano no lugar dele.
					• Se o Alerta Pirata for derrotado, o combate continua com o seu próprio navio na mesma batalha, sem morte nem perda do navio.
					• Escolha NAO_USAR para lutar com o seu próprio navio. A oferta só aparece com a missão Reunir poder ativa e um NPC pirata elegível na mesma zona ou adjacente.""";
		}
		if (id.startsWith("COMBATE_AJUSTE_SUCESSOS_")) {
			return """
					• Reação de carta à disputa de Navegação: Rajada de vento é oferecida ao dono da carta quando alguém declarou fugir na rodada.
					• Escolha adicionar 1 sucesso próprio ou remover 1 sucesso do oponente; a disputa é reavaliada e o desfecho (fuga bem-sucedida/bloqueada ou disputa normal) pode mudar.
					• Confirmar o uso consome a carta e registra os sucessos antes/depois no registro do combate; recusar mantém o resultado original.""";
		}
		if (id.startsWith("COMBATE_TRIPULACAO_GLORIA_")) {
			return """
					• Rerrolar combate de tripulação: após a rolagem de Liderança, o dono da carta pode repetir qualquer quantidade de dados do próprio teste ou do teste do oponente.
					• Escolha o teste (Repetir meu teste / Repetir teste do oponente) e selecione os dados; sem seleção, todos os dados do teste escolhido são repetidos e o resultado da rodada é recalculado.
					• Mestre das armas: em cada rodada, o dono pode repetir 1 dado próprio do teste de Liderança escolhendo o dado na opção "Repetir 1 dado (Mestre das armas)"; o uso é limitado a 1 uso por rodada e restaurado na rodada seguinte, com registro no histórico do combate.
					• A carta é consumida ao confirmar; o oponente com Mestre das armas é imune a ser forçado a repetir Liderança e só resta repetir o próprio teste.""";
		}
		if (id.startsWith("COMBATE_GLORIA_NAVEGACAO_") || id.startsWith("COMBATE_GLORIA_DADOS_")) {
			return """
					• Rerrolar canhão: ao declarar ATIRAR, o dono da carta pode repetir todo o próprio teste de Navegação ou obrigar o oponente a repetir o teste dele, recalculando impactos e resultado da rodada.
					• Rerrolar navegação permite escolher os dados próprios ou do oponente; a carta é consumida ao confirmar e não pode ser usada de novo.
					• O oponente com Mestre atirador é imune a Rerrolar canhão: a opção de forçá-lo é bloqueada e só a repetição do próprio teste permanece disponível.""";
		}
		if (id.startsWith("COMBATE_")) {
			return """
					• Combate naval: escolha uma das opções legais da rodada/fase (atirar, abordar, fugir, puas, ganchos, habilidade, local do impacto, arma especial etc.).
					• Quando a decisão aceitar dados específicos, selecione os dados que quer repetir; a decisão não avança até você responder.
					• A tela dedicada de combate mostra o estado dos navios, as fases e o resultado ao final.""";
		}
		if (id.startsWith("MERCANTE_GLORIA_MITIGACAO_")) {
			return """
					• Mitigação de glória no ataque mercante: Presa fácil rola 1 dado por recompensa existente, até o máximo de 5.
					• O jogador escolhe os ícones de impacto a ignorar (um por sucesso) e confirma para consumir a carta; sem sucessos, o ataque segue normal.
					• Um ícone já cancelado por outra carta da janela não pode ser ignorado novamente.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_MERCANTE_FUGA_GLORIA)) {
			return """
					• Grande escapada no ataque mercante: descarta todas as cartas compradas no ataque e encerra o ataque sem resolver saque ou impactos.
					• A decisão mostra quantas cartas serão descartadas; confirmar consome a carta, descarta as cartas compradas e encerra o ataque mantendo os efeitos já disparados (recompensa e teste de Navegação).
					• Recusar mantém a carta na mão e o ataque continua normalmente. A fuga não gera recompensa.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_FUGA_ENCONTRO)) {
			return """
					• Grande escapada: ao ser encontrado por Rastrear (por outro jogador ou por NPC hostil), o dono da carta pode fugir antes do combate.
					• O diálogo mostra quem encontrou o jogador e a opção de fugir antes do combate; confirmar consome a carta, evita o combate e o rastreador perde o encontro, com o jogador permanecendo na zona (a fuga não gera recompensa).
					• Recusar mantém a carta na mão e o combate ocorre normalmente; a ação de Rastrear já gasta permanece gasta. A decisão não avança sozinha.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_SUBORNO)) {
			return """
					• Suborno no mar: antes de combater um NPC hostil (encontro por movimento, início de turno ou Rastrear), o dono da carta pode pagar 5 ouros para evitar a batalha.
					• Confirmar debita 5 ouros, descarta a carta e cancela o combate sem recompensa nem glória extra; o NPC permanece na zona.
					• Sem 5 ouros a opção da carta aparece indisponível com o motivo. Recusar mantém a carta na mão e o combate ocorre normalmente. Ataque mercante não é NPC e não dispara a oferta.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI)) {
			return """
					• Ele foi por ali: ao encontrar um NPC (encontro por movimento, início de turno ou Rastrear), o dono da carta pode evitar a batalha contra esse NPC e, opcionalmente, movê-lo a uma zona marítima adjacente.
					• O diálogo mostra o NPC encontrado, a zona atual e as zonas adjacentes; confirmar "EVITAR" cancela o combate mantendo o NPC na zona, ou escolha a zona adjacente para movê-lo.
					• Confirmar descarta a carta e registra o evento; sem zona adjacente válida a carta apenas evita a batalha. Recusar mantém a carta na mão e o combate ocorre normalmente.""";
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
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_DIARIO)) {
			return """
					• Diário do capitão: depois de ataque mercante ou batalha de abordagem, e também ao ser recebida, a carta move o navio naval mais próximo exatamente 1 zona na direção escolhida.
					• O diálogo mostra o navio naval mais próximo, a zona atual e as zonas adjacentes; escolha a direção (zona de destino) ou recuse para manter a carta.
					• Recusar mantém a carta na mão; confirmar move o navio naval 1 zona, consome a carta e registra o resultado. A decisão não avança sozinha.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_VITIMA)) {
			return """
					• Vítima de influência: quando outro jogador derrota um navio naval NPC ou conclui um ataque mercante com sucesso, o dono da carta pode atribuir +1 nível de recompensa ao vencedor na nação da embarcação derrotada.
					• O diálogo mostra o vencedor, a origem do gatilho, a nação e o nível resultante da recompensa; confirme a atribuição para consumir a carta ou recuse para manter a carta.
					• Confirmar consome a carta e registra o evento público, a resolução e a mensagem privada; o limite de 5 níveis por nação é respeitado e não há oferta se o dono da carta for o vencedor.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO)) {
			return """
					• Observador: depois do teste de Rastrear, o dono do especialista pode repetir 1 dado do teste (1 dado por teste, sem limite por turno).
					• A decisão mostra a rolagem atual e os dados disponíveis; escolher \"Repetir 1 dado (Observador)\" rola novamente apenas 1 dado e recalcula o sucesso do teste existente.
					• A oferta ocorre antes de Exploração hábil, que converte o resultado final; recusar mantém o resultado original e não consome carta nem ação adicional.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_RASTREIO)) {
			return """
					• Exploração hábil: depois de falhar em um teste de Rastrear, a carta permite considerar que a rolagem teve 1 sucesso.
					• O diálogo mostra a rolagem atual, a opção de usar a carta e a prévia do resultado atualizado (SUCESSO com 1 sucesso).
					• Confirmar transforma o teste existente em sucesso sem nova rolagem, descarta a carta e segue o encontro do alvo (NPC, jogador ou mercador); recusar mantém a carta e a falha original. A decisão não avança sozinha.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO)) {
			String descricao = c == null ? "" : c.decisaoDescricao().toLowerCase(java.util.Locale.ROOT);
			if (descricao.contains("brindem rapazes")) {
				return """
						• Brindem rapazes: depois que outro jogador escolhe uma ação de porto, o dono da carta pode escolhê-lo como alvo.
						• Usar a carta descarta-a e obriga o alvo a testar Liderança; em sucesso nada acontece, em falha a tripulação do alvo vai a zero e ele perde uma carta de glória aleatória.
						• Recusar a oferta mantém a carta na mão e a ação de porto continua normalmente.""";
			}
			return """
					• Traído: depois que um jogador pirata escolhe uma ação de porto, o dono da carta pode reagir para obrigá-lo a testar Liderança.
					• Usar a carta descarta-a; em sucesso o pirata continua a ação de porto normalmente; em falha ele escolhe "Pagar 5 ouros e continuar" ou "Escapar pelo restante do turno".
					• Escapar consome as ações restantes e encerra o turno do pirata; sem 5 ouros, a opção de pagar fica indisponível com motivo e o pirata é obrigado a escapar. Recusar a oferta mantém a carta na mão.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_MOTIM)) {
			return """
					• Motim: após receber ao menos 12 ouros de ouro base por venda ou ataque mercante, o dono da carta escolhe pagar 5 ouros para encerrar ou testar Liderança.
					• Pagar 5 debita o valor e encerra o efeito; testar Liderança em sucesso não paga e em falha exige pagar 10 ouros.
					• Sem ouro suficiente para pagar 5 ou 10 ouros, o capitão morre; a carta é descartada ao confirmar a escolha.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_CONTRABANDO_VENDA)) {
			return """
					• Contrabando: ao vender mercadorias, o dono da carta decide se testa Influência; cada sucesso soma 2 ouros por carga vendida.
					• Usar a carta descarta-a e rola Influência; em sucesso o bônus é somado ao total da venda.
					• Em falha, a venda prossegue sem bônus e, depois de concluir a venda, o jogador perde o ouro ganho na venda de uma das cartas vendidas (sorteada entre elas). Recusar mantém a carta na mão e a venda como está.""";
		}
		if (id.startsWith(com.dsg.nexusmod.mermar.dominio.Partida.DECISAO_GLORIA_REACAO_TESTE)) {
			return """
					• Acabar com o rum: depois de falhar em um teste de Liderança ou Influência fora de combate, o dono da carta pode transformar o teste existente em sucesso, sem nova rolagem.
					• O diálogo mostra a rolagem atual, a prévia do resultado (SUCESSO) e o efeito de descartar uma carga de RUM: com RUM, é possível descartá-la para manter a carta na mão; sem RUM ou sem descartar, a carta é descartada ao converter.
					• Confirmar transforma o teste existente em sucesso e retoma o fluxo original (missão, ação de porto, venda, evento etc.); recusar mantém a carta e a falha original. Testes de combate nunca disparam a oferta.""";
		}
		if (id.startsWith("GLORIA_REATIVA_") || id.startsWith("GLORIA_ESCOLHA_NPC_")) {
			return """
					• Reação de carta fora do combate: a janela de decisão abre automaticamente quando o gatilho ocorre (ex.: falha de Rastrear, pós-venda, saída do porto).
					• Escolha a opção (e, quando houver, o alvo/direção ou os dados indicados) e confirme; recusar não consome a carta.
					• A decisão não avança sozinha e o servidor recusa outras ações enquanto ela está pendente.""";
		}
		if (id.startsWith("GLORIA_REPARO_")) {
			return """
					• Salve o que puder: imediatamente após vencer batalha naval ou ataque mercante, e também ao ser adquirida, a carta permite reparar até 3 pontos de dano.
					• Distribua os pontos escolhendo um local por vez (casco, carga, mastros, canhões ou tripulação); cada escolha repara 1 ponto e atualiza as barras do navio. Tripulação recupera 1 tripulante até o máximo do navio.
					• Recusar mantém a carta na mão; concluir o reparo consome e descarta a carta. A decisão não avança sozinha.""";
		}
		if (id.startsWith("GLORIA_INTERROGAR_")) {
			return """
					• Interrogar: após vencer combate de tripulação ou ataque mercante, e também ao ser adquirida, a carta permite comprar um rumor por 2 ouros.
					• Se você já tiver rumor, escolha qual conservar; o outro é descartado. Rumores especiais como Navio fantasma ficam visíveis e não contam no limite.
					• Recusar a oferta mantém a carta na mão; confirmar a compra consome e descarta a carta. A decisão não avança sozinha.""";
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
				• O espólio fica visível somente para o vencedor até a decisão ser concluída.
				• Se o derrotado tiver Navio com uma história, capturar/reivindicar o navio descarta a carta; sem reivindicar o navio, o dono da carta decide se o novo capitão inicia com ele.""");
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
		oQueFazer.append("Clique no seu navio (ou na imagem do capitão) para abrir o menu: Mover para uma zona adjacente, Atracar no porto da zona, Rastrear um alvo, Porto, Missão, Rumor (quando houver rumor ativo), Declarar vitória (quando você é elegível e é a sua vez) e Passar. Na aba Turno ficam também Investigar rumor (mar), Declarar vitória (alternativa), Aposentar, Usar carta de glória e Enterrar ouro.");
		return new Conteudo("No mapa (mar)", oQueFazer.toString(),
				REGRA_MAR + "\n" + REGRA_VISUALIZACAO_ISOMETRICA);
	}

	private static Conteudo noPorto(Contexto c) {
		StringBuilder oQueFazer = new StringBuilder(localizacao(c)).append(".\n");
		String vez = situacaoVez(c);
		if (!vez.isBlank()) {
			oQueFazer.append(vez).append('\n');
		}
		if (c.porto().acaoUtilizada()) {
			oQueFazer.append("A ação de porto deste turno já foi usada. Você pode Desatracar (1 ação, se ainda tiver ações) ou, após usar todas as ações, Passar para encerrar o turno.");
		} else if (!c.turnoAtivo()) {
			oQueFazer.append("Quando for sua vez, clique em \"Abrir ação de porto\" (aba Porto) ou no menu do navio → Porto para iniciar a ação de porto.");
		} else {
			oQueFazer.append("Clique em \"Abrir ação de porto\" (aba Porto) ou no menu do navio → Porto para iniciar. Atividades: Vender, Comprar, Estaleiro, Recrutar, Obter rumor, Especialista e Enterrar ouro. As ações de missão ficam no menu de primeiro nível Missão e a investigação do rumor ativo no menu de primeiro nível Rumor. Para sair do porto, use Desatracar (1 ação) ou Passar após usar todas as ações.");
		}
		return new Conteudo("No porto", oQueFazer.toString(),
				REGRA_PORTO + "\n" + REGRA_VISUALIZACAO_ISOMETRICA);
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
				• Missão: a conclusão acontece no local indicado pela carta e exige o teste da perícia dela; a atividade MISSAO pode ser usada 1 vez por ação de porto (menu Missão do navio ou aba Porto → Tripulação/Missão/Rumor). Em falha a missão é descartada, salvo quando a carta indicar que permanece.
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

	private static Conteudo enterrarOuro() {
		return new Conteudo("Enterrar tesouro",
				"Na tela de Enterrar Tesouro, ajuste a quantia de Ouro com os botões −/+ (ou digite), use \"DEPOSITAR TODO O OURO\" / \"COMPLETAR +1 GLÓRIA\" para atalhos e clique em \"ENTERRAR TESOURO (1 AÇÃO)\". \"SAIR DA ENSEADA\" (ou Esc) volta ao tabuleiro sem enterrar.",
				"""
				• Cada 10 em Ouro enterrado vale 1 Ponto de Glória secreto, até 5 pontos (50 de Ouro enterrado).
				• Os pontos por ouro enterrado não aparecem na trilha pública: os outros jogadores sabem quantas vezes você enterrou, mas não a quantia exata.
				• O enterro só é permitido no porto de origem do capitão (ou em portos liberados pela habilidade); em St. Maarten há uma taxa de 5 Ouros descontada do Ouro a bordo.
				• Enterrar Ouro usa a atividade ENTERRAR_OURO da ação de porto e pode ser feito 1 vez por ação de porto.""");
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
				• O pai da desculpa: na ação de porto em Curaçao, use a atividade de missão para testar Rastrear e depois Influência; se Rastrear falhar, o teste de Influência não ocorre e a missão fracassa. Ambos os sucessos concluem a missão com 10 ouros e você permanece no porto de Curaçao.
				• A conclusão exige o teste da perícia da missão; em sucesso são aplicadas as recompensas (ouro, glória, carta de glória, carga, rumor etc.).
				• Caçado: enquanto ativa, o capitão fica no topo da prioridade de caça de qualquer NPC pirata ativo e um navio pirata Caçador Pirata é colocado na sua zona marítima no início do próximo turno (se ainda não houver um NPC pirata na zona). Ao concluir, falhar ou abandonar, o NPC e a prioridade são removidos.
				• Siga o caminho: conclui no Rastrear bem-sucedido de um jogador pirata, pagando 10 ouros; se houver navio naval espanhol ativo em jogo, o primeiro é movido para a zona do pirata e entra em confronto com ele pelo encontro NPC (o pirata controla o próprio navio) e, se sobreviver, permanece na zona. Sem navio naval espanhol em jogo, nada mais acontece.
				• Reunir poder: exige ao menos uma recompensa de qualquer nação para reivindicar (sem teste de perícia) e conclui ao derrotar uma embarcação naval; no início do combate naval, o primeiro NPC pirata ativo na mesma zona ou em zona adjacente é oferecido como navio Alerta Pirata (se for derrotado, o combate continua com o seu navio).
				• Fraude suja: exige ao menos 12 ouros na reivindicação (os 12 ouros são apenas verificados/exibidos, não debitados) e teste de Influência; na conclusão em Port Royal o combate de tripulação começa direto contra o adversário fixo (tripulação 1, Liderança 2). Vencer paga 10 ouros e remove 1 recompensa inglesa; empate sem vencedor mantém a missão ativa (sem recompensa, sem remoção e sem morte do capitão); derrota mata o capitão.
				• Colonos em perigo: na reivindicação em Santo Domingo (teste de Influência, sem recompensa espanhola) o combate de tripulação começa direto contra o adversário fixo (tripulação 2, Liderança 1). Sobreviver (vitória ou empate sem vencedor) conclui a missão com 10 ouros e mantém você em Santo Domingo, podendo usar as demais atividades de porto no mesmo turno (a atividade MISSAO fica usada); derrota mata o capitão.
				• Lilly livre: na conclusão em St. John (teste de Influência) você escolhe em decisão o NPC naval ativo que será o almirante adversário; o combate de tripulação usa a tripulação e a Liderança desse NPC. Após sobreviver a 1 rodada, você pode interromper (encerra o combate sem vencedor, resgata a pessoa e conclui a missão com 15 ouros) ou continuar; vencer também conclui com 15 ouros; derrota mata o capitão. Sem NPC naval ativo, a conclusão fica indisponível.
				• Cartas de corso (holandesa, francesa, espanhola e inglesa): enquanto ativas, navios navais da nação corsária ignoram você (não o rastreiam nem iniciam combate, registrando o evento); NPCs navais das outras nações passam a perseguir você como pirata (alvo elegível mesmo sem recompensa); ataque mercante bem-sucedido contra outra nação recebe +3 ouros fixos uma vez por ataque, fora do saque; receber recompensa da nação corsária encerra a missão e derrotar uma embarcação conclui.
				• Magia negra: enquanto ativa, ao sair do porto de reivindicação e alcançar cada zona marítima (uma vez por zona) é feito um teste de Liderança; uma falha encerra a missão. Em Petite Goave, a conclusão paga 5 ouros e sorteia 2 cartas de carga e 1 rumor; o que não couber nos limites atuais (capacidade do navio ou limite de rumores) é descartado com aviso e a missão conclui normalmente.
			• Contrabando de armas: ao reivindicar em Bridgetown (porão vazio), as armas da missão ocupam toda a capacidade atual do porão e impedem carregar outras mercadorias. Em Trinidad, a ação de porto testa Influência: sucesso paga 5 ouros por espaço de carga atual (capacidade × 5), entrega as armas e libera o porão; falha descarta a missão e as armas, concede +1 recompensa espanhola e volta ao mar na zona de Trinidad.
				• Carga preciosa: pagar seguro de 15 ouros antes do teste de Influência na reivindicação (em falha o seguro não é reembolsado); as joias ocupam 1 espaço do porão, perdem-se como carga comum (se perdidas, a missão fracassa) e não podem ser vendidas. Conclua em Bridgetown para receber 35 ouros ou devolva as joias em porto francês para receber 25 ouros + recompensa inglesa.
				• Transporte de prisioneiro: reivindique em Port Royal (teste de Influência) e leve o prisioneiro a Nassau para concluir por 10 ouros. Ao sair de Port Royal com a missão ativa, você pode libertar o prisioneiro e contratá-lo como especialista Prisioneiro libertado (sem custo): ele anula 1 impacto na tripulação uma vez por batalha/ataque (combate de tripulação e ataque mercante), é permanente enquanto contratado, concede +1 recompensa INGLATERRA e conclui a missão; recusar mantém a viagem para Nassau.
				• Contratador de navio: em Old Providence, cada Madeira comprada em outro porto recebe +3 ouros por carta; a demanda do porto (atual ou trocada) não altera o bônus nem a elegibilidade. Cada venda de madeira elegível oferece a decisão de concluir a missão agora ou continuar vendendo; madeira comprada em Old Providence não é elegível (sem bônus e sem oferta de conclusão).
				• O perito: em Basse-Terre (P06), cada Especiaria comprada em Curaçao (P12) vale 9 ouros por carta na venda; a demanda local não altera nem pontua essa venda. Especiarias de outra origem, outras mercadorias e vendas em outros portos valem o preço normal; outras cargas na mesma ação também vendem pelo preço normal. A missão conclui automaticamente após a primeira venda elegível.
				• Em falha a missão é descartada, salvo quando a própria carta indicar que ela permanece. A atividade MISSAO também precisa ainda não ter sido usada no turno.
				• Acabar com o rum: em falha de teste de Liderança ou Influência fora de combate na missão (reivindicar ou concluir), a carta pode transformar o teste existente em sucesso; descartar uma carga de rum mantém a carta na mão e, sem isso, a carta é descartada.""");
	}

	private static Conteudo combate() {
		return new Conteudo("Combate naval",
				"Resolva a decisão de combate na coluna de opções (ou no menu DECISÃO PENDENTE). Escolha a opção legal da fase/rodada e, quando houver, os dados a repetir. Enquanto a decisão for do adversário, a tela apenas aguarda.",
				"""
				• O combate naval ocorre em rodadas com fases (declaração, ganchos, impactos etc.); cada participante escolhe as ações legais quando for sua vez.
				• No início do combate, antes da primeira rodada, cartas como Neblina oferecem escolher a ação de combate a proteger; enquanto ativa, armas de longo alcance contra você são bloqueadas.
				• Escolta: no início do combate contra outro jogador ou no encontro contra NPC pirata, com 5 ouros, sem recompensas e um navio naval presente na mesma zona, use o navio naval para lutar no seu lugar contra jogador ou para evitar a batalha contra o pirata; quando indisponível a opção aparece desabilitada com o motivo e recusar mantém a carta na mão.
				• Reunir poder: no início do combate naval do dono da missão, o primeiro NPC pirata ativo na mesma zona ou em zona adjacente é oferecido como navio Alerta Pirata; ele é movido para a sua zona, luta com os atributos dele e, se for derrotado, o combate continua com o seu navio (sem morte nem perda do navio). Escolher NAO_USAR luta com o navio próprio.
				• Ao receber impacto de canhão, Tiro frouxo oferece cancelar o impacto e aplicá-lo ao atacante no mesmo local; o atacante com Canhões giratórios impede a reação, e o atacante com Mestre atirador é imune a Tiro frouxo.
				• Após causar impactos de canhão, Recarga rápida oferece rolar 1 dado por impacto recém-causado (até 5 dados); cada sucesso gera um novo impacto no oponente com nova localização (rolada ou escolhida pelo alvo), sem dano direto no casco.
				• Os impactos gerados pela Recarga rápida não encadeiam nova recarga; o impacto de Canhões giratórios antes do combate de tripulação também dispara a recarga, e a carta é descartada ao confirmar.
				• Mestre atirador cancela 1 impacto nos próprios canhões uma vez por batalha (inclusive ataque mercante) e é imune a Rerrolar canhão e Tiro frouxo; o uso é restaurado em uma nova batalha.
				• Prisioneiro libertado (especialista da missão Transporte de prisioneiro) cancela 1 impacto na tripulação uma vez por batalha/ataque no combate de tripulação e no ataque mercante, enquanto contratado.
				• Observador: o portador é imune a Neblina e Escolta de qualquer origem; Neblina e Escolta contra ele são bloqueadas por inteiro com motivo legível.
				• Capitão atirador: ao acertar com canhões (ATIRAR e Armas de longo alcance) ou com Puas, o dono pode repetir 1 dado de localização de impacto por acerto (1 por disparo que causa impacto(s)), não por impacto nem por batalha; a nova localização substitui a sorteada e, se o novo dado der sucesso/caveira, o alvo escolhe o local. Impactos da Recarga rápida e de Canhões giratórios não geram repetição.
				• Médico do navio: ao fim da batalha (inclusive ataque mercante e combate de tripulação), testa Liderança e recupera 1 tripulação por sucesso, limitado à tripulação máxima do navio; é imune à Praga (não sofre o impacto nem o bloqueio de porto).
				• Salve o que puder: após vencer a batalha naval, oferece reparar até 3 pontos de dano distribuídos entre casco, carga, mastros, canhões e tripulação; recusar mantém a carta e confirmar o reparo consome a carta.
				• Interrogar: após vencer um combate de tripulação (ou ao receber a carta), oferece comprar um rumor por 2 ouros e, se já tiver rumor, escolher qual conservar; recusar mantém a carta.
				• Diário do capitão: depois de ataque mercante ou batalha de abordagem (ou ao receber a carta), oferece mover o navio naval mais próximo 1 zona na direção escolhida; recusar mantém a carta e confirmar consome a carta.
				• Vítima de influência: quando outro jogador derrota um navio naval NPC, o dono da carta pode atribuir +1 nível de recompensa da nação da embarcação ao vencedor; recusar mantém a carta e confirmar consome a carta.
				• Exploração hábil: depois de falhar em um teste de Rastrear contra um alvo, a carta permite considerar a rolagem com 1 sucesso e seguir o encontro; recusar mantém a carta e a falha.
				• Grande escapada: ao ser encontrado por Rastrear (de jogador ou NPC hostil), a carta permite fugir antes do combate, consumindo a carta e mantendo o jogador na zona; recusar mantém a carta e o combate.
				• Suborno no mar: no encontro com NPC hostil (por movimento, início de turno ou Rastrear), antes de abrir o combate a carta permite pagar 5 ouros para evitar a batalha, consumindo a carta e mantendo o NPC na zona; recusar mantém a carta e o combate ocorre.
				• Ele foi por ali: ao encontrar um NPC (por movimento, início de turno ou Rastrear), antes de abrir o combate a carta permite evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente escolhida; confirmar consome a carta e recusar mantém a carta e o combate.
				• Se o oponente obtiver sucesso em abordar, Evitar abordagem oferece cancelar a abordagem e manter o combate naval; se o abordador usou Ganchos, a carta não é oferecida e o combate de tripulação ocorre.
				• Depois da disputa de Navegação em que alguém declarou fugir, Rajada de vento oferece adicionar 1 sucesso próprio ou remover 1 do oponente, reavaliando fuga bem-sucedida/bloqueada; a carta é consumida ao confirmar.
				• Se tiver Rerrolar navegação, escolha a carta e o teste próprio ou do adversário; selecione os dados e confirme. Sem seleção, todos são repetidos.
				• Ao declarar ATIRAR com Rerrolar canhão, escolha repetir todo o seu teste de Navegação (Repetir meu teste) ou obrigar o oponente a repetir o dele (Forçar oponente); a carta é consumida ao confirmar.
				• O oponente com Mestre atirador é imune a Rerrolar canhão: a opção de forçá-lo não aparece e só resta repetir o próprio teste.
				• No combate de tripulação, após rolar Liderança, Rerrolar combate de tripulação permite repetir qualquer quantidade de dados do próprio teste ou do oponente, recalculando os sucessos e o resultado da rodada; a carta é consumida ao confirmar.
				• Mestre das armas: no combate de tripulação, não pode ser forçado a repetir Liderança (imunidade a Rerrolar combate de tripulação) e pode repetir 1 dado próprio em cada rodada (1 uso por rodada, restaurado na rodada seguinte).
				• O resultado dos testes é aplicado aos locais de impacto (casco, mastros, canhões, carga e tripulação).
				• Sobrevivente: ao sofrer a derrota, o capitão é conservado; perde ouro, cargas, modificações, armas especiais e especialistas do navio perdido, mantém cartas de glória, rumores, missão e recompensas e retorna no próximo turno no porto de origem com escuna ou caravela.
				• Navio com uma história: ao perder um combate de tripulação sem que o adversário reivindique o navio, a carta é oferecida em decisão; confirmar preserva a mesma embarcação (mesmo tipo e dano, tripulação recuperada) para o novo capitão na mesma zona do combate e descarta a carta.
				• Ao encerrar, a tela mostra vitória, derrota, fuga, abordagem ou empate e o seu resultado.""");
	}

	private static Conteudo ataqueMercante() {
		return new Conteudo("Ataque mercante",
				"A tela mostra o plano de ataque e as opções legais da decisão atual. Escolha a opção e clique no botão principal; o botão à direita recusa a opção ou encerra o ataque, conforme a fase.",
				"""
				• O ataque mercante começa após um Rastrear bem-sucedido contra a ficha de mercador.
				• Se tiver Rerrolar navegação, selecione a carta e os dados a repetir antes de usar armas ou alterar a carga. Sem seleção, todos os dados são repetidos.
				• Antes de aplicar os ícones, cartas disponíveis podem cancelar um impacto ou uma fuga: selecione a carta e o ícone, ou continue sem usá-la.
				• Neblina permite ignorar qualquer ícone disponível (impacto por local ou fuga), que aparece riscado no resumo do ataque.
				• Presa fácil rola 1 dado por recompensa existente (até 5) e permite ignorar um ícone de impacto por sucesso; a janela mostra os dados e sucessos e você escolhe os ícones. Sem recompensas ou sucessos, o ataque segue normal.
				• Tiro frouxo cancela um ícone de impacto na janela de ícones do ataque mercante.
				• Recarga rápida não se aplica ao ataque mercante: ela exige impactos de canhão causados pelo jogador no combate naval; usar a carta aqui é recusado.
				• Mestre atirador cancela 1 impacto nos canhões uma vez por ataque mercante (e é imune a Rerrolar canhão e Tiro frouxo no combate naval).
				• Prisioneiro libertado (especialista da missão Transporte de prisioneiro) cancela 1 impacto na tripulação uma vez por ataque mercante, enquanto contratado.
				• Capitão atirador não se aplica ao ataque mercante: o ataque não possui dado de localização de impacto; o efeito vale para os acertos com canhões e Puas no combate naval.
				• Médico do navio: ao fim do ataque mercante, testa Liderança e recupera 1 tripulação por sucesso, limitado à tripulação máxima do navio; é imune à Praga.
				• Salve o que puder: após vencer o ataque mercante, oferece reparar até 3 pontos de dano distribuídos entre casco, carga, mastros, canhões e tripulação; recusar mantém a carta.
				• Interrogar: após vencer o ataque mercante, oferece comprar um rumor por 2 ouros e, se já tiver rumor, escolher qual conservar; recusar mantém a carta.
				• Diário do capitão: depois do ataque mercante (ou ao receber a carta), oferece mover o navio naval mais próximo 1 zona na direção escolhida; recusar mantém a carta e confirmar consome a carta.
				• Vítima de influência: quando outro jogador conclui um ataque mercante com sucesso, o dono da carta pode atribuir +1 nível de recompensa da nação da embarcação ao vencedor; recusar mantém a carta e confirmar consome a carta.
				• Motim: ao receber ao menos 12 ouros de ouro base no saque do ataque mercante, o dono da carta escolhe pagar 5 ouros ou testar Liderança; em sucesso não paga, em falha deve pagar 10 ouros ou, sem ouro suficiente, o capitão morre. Sem 5 ouros para a escolha, o capitão também morre; a carta é descartada ao confirmar.
				• Exploração hábil: ao falhar em um Rastrear contra o mercador, a carta permite considerar a rolagem com 1 sucesso e abrir o ataque mercante; recusar mantém a carta e a falha.
				• Grande escapada: no ataque mercante, descarta todas as cartas compradas e encerra o ataque sem resolver saque ou impactos; confirmar consome a carta e recusar mantém a carta e o ataque.
				• Rerrolar canhão cancela um ícone de impacto na janela de ícones do ataque mercante.
				• Rerrolar combate de tripulação cancela 1 impacto de tripulação na janela de ícones do ataque mercante (a carta é consumida e o resumo de dano é atualizado).
				• Evitar abordagem cancela um ícone de fuga na janela de ícones do ataque mercante.
				• Rajada de vento cancela um ícone de fuga na janela de ícones do ataque mercante.
				• Resolva as decisões na ordem (atacar/desistir, arma especial, operações de carga) até o desfecho.
				• Sobrevivente: se o navio for perdido, o capitão é conservado e retorna no próximo turno no porto de origem com escuna ou caravela, mantendo cartas de glória, rumores, missão e recompensas.
				• Vitória ou desistência voltam ao tabuleiro; derrota mantém o relatório inline até você confirmar.""");
	}

	private static Conteudo resumoTurno() {
		return new Conteudo("Resumo do início do turno",
				"Leia o resumo do início do seu turno e clique em \"OK / VOLTAR AO TABULEIRO\" para começar a agir. Confirmar não consome ação.",
				"""
				• O resumo mostra eventos da mesa, ações públicas dos outros jogadores e o status do seu navio.
				• Sobrevivente: após uma derrota com a carta ativa, o resumo destaca o retorno do capitão ao porto de origem com a embarcação escolhida (escuna ou caravela).
				• Navio com uma história: quando o novo capitão inicia com o navio preservado, o resumo mostra o tipo, os danos mantidos e a zona do combate.
				• Confirmar o resumo não custa ação e não substitui a resolução de uma decisão pendente.""");
	}

	static Conteudo paraFocoMenu(FocoMenu foco, Contexto contexto) {
		FocoMenu f = foco == null || foco.vazio() ? null : foco;
		Contexto c = normalizar(contexto);
		if (f == null) {
			return para(c);
		}
		Conteudo conteudo = switch (f.topico()) {
			case MOVER -> moverMenu();
			case ATRACAR -> atracarMenu();
			case DESATRACAR -> desatracarMenu();
			case RASTREAR -> rastrearMenu();
			case PORTO -> portoMenu();
			case MISSAO -> missaoMenu();
			case RUMOR -> rumorMenu();
			case PASSAR -> passarMenu();
			case DECLARAR_VITORIA -> declararVitoriaMenu();
			case DECISAO -> decisaoMenu(c);
			case DECISAO_OPCAO -> decisaoOpcaoMenu(f, c);
			case MOVER_DESTINO -> moverDestinoMenu(f);
			case PORTO_VENDER -> venda(c, false);
			case PORTO_COMPRAR -> compra(c, false);
			case PORTO_ESTALEIRO -> estaleiro();
			case PORTO_RECRUTAR -> recrutamento();
			case PORTO_OBTER_RUMOR -> focoObterRumor();
			case PORTO_REIVINDICAR_MISSAO -> focoMissao(f);
			case PORTO_ENTERRAR_OURO -> focoEnterrarOuro();
			case INVESTIGAR_RUMOR -> focoInvestigarRumor(f);
			case RESOLVER_MISSAO -> focoResolverMissao(f);
			case RASTREAR_JOGADOR -> rastrearJogadorMenu();
			case RASTREAR_NPC -> rastrearNpcMenu();
			case RASTREAR_MERCADOR -> rastrearMercadorMenu();
		};
		if (f.habilitado() || f.detalhe().isBlank()) {
			return conteudo;
		}
		return new Conteudo(conteudo.topico(),
				conteudo.oQueFazer() + "\nSituação agora: " + f.detalhe(), conteudo.regra());
	}

	private static Contexto normalizar(Contexto contexto) {
		return contexto == null
				? new Contexto(false, true, false, Tela.TABULEIRO, null, false, "", "", false, "", false,
						false, 0, null, "")
				: contexto;
	}

	private static final String REGRA_MOVER = """
			• Use a ação "Mover" para movimentar sua embarcação entre Zonas Marítimas adjacentes, de Zonas Marítimas para portos ou de portos para Zonas Marítimas. Cada um destes movimentos equivale a uma ação.
			• A quantidade de movimento é a mesma, independentemente do tipo de embarcação.
			• Com a missão Magia negra ativa, ao sair do porto e alcançar cada zona marítima (uma vez por zona) é feito um teste de Liderança; uma falha encerra a missão.
			• Com a missão Transporte de prisioneiro ativa, ao sair de Port Royal você decide se liberta o prisioneiro e o contrata como especialista (sem custo; +1 recompensa INGLATERRA; anula 1 impacto na tripulação uma vez por batalha/ataque) ou mantém a viagem para Nassau.
			• No mar, só é permitido ir para uma zona adjacente (não a mesma zona), custando 1 ação. Para ir a outra zona estando no porto, primeiro use Desatracar e depois Mover.""";

	private static Conteudo moverMenu() {
		return new Conteudo("Mover",
				"Passe o mouse em Mover para listar as Zonas Marítimas adjacentes e clique em um destino. O deslocamento gasta 1 ação.",
				REGRA_MOVER);
	}

	private static Conteudo moverDestinoMenu(FocoMenu foco) {
		String destino = foco.rotulo().isBlank() ? "o destino escolhido" : foco.rotulo();
		return new Conteudo("Mover para " + destino,
				"Clique no destino para mover sua embarcação. O deslocamento gasta 1 ação.",
				REGRA_MOVER);
	}

	private static Conteudo atracarMenu() {
		return new Conteudo("Atracar",
				"Clique em Atracar para entrar no porto da sua Zona Marítima atual; o movimento gasta 1 ação.",
				"""
				• Mover de uma Zona Marítima para um porto equivale a uma ação; ao chegar ao porto você pode realizar a ação de porto uma vez por turno.
				• A quantidade de movimento é a mesma, independentemente do tipo de embarcação.
				• Você sempre pode entrar em seu Porto de Origem, e em Port Royal é permitido entrar por uma pequena taxa ou um teste de Influência; recompensas ativas ou guerra contra a nação do porto bloqueiam a entrada nos demais portos, salvo habilidade.""");
	}

	private static Conteudo desatracarMenu() {
		return new Conteudo("Desatracar",
				"Clique em Desatracar para sair do porto para o mar da mesma Zona Marítima; o movimento gasta 1 ação.",
				"""
				• Mover de um porto para a Zona Marítima equivale a uma ação.
				• Sair do porto com Desatracar encerra a ação de porto aberta; para ir a outra Zona Marítima, primeiro Desatraque e depois use Mover.
				• A quantidade de movimento é a mesma, independentemente do tipo de embarcação.""");
	}

	private static final String REGRA_RASTREAR = """
			• Escolha a ação "Rastrear" para tentar encontrar e atacar uma embarcação em sua Zona Marítima: um Capitão de jogador na mesma zona (que não esteja no porto), um NPC na mesma zona ou um Mercador na mesma zona (Ficha de Mercador).
			• Faça um teste da perícia Rastrear do seu Capitão. Se bem-sucedido, você encontra a embarcação que tentava rastrear e inicia uma batalha; contra um mercador, abre o Ataque Mercante.
			• Se o teste de Rastrear falhar contra um mercador, uma tela de feedback mostra a perícia testada, os dados rolados e a falha; clique em Prosseguir para continuar.
			• Exploração hábil: depois de falhar em um teste de Rastrear, a carta permite considerar que a rolagem teve 1 sucesso, consumindo a carta e seguindo o encontro; recusar mantém a carta e a falha.
			• Observador: ao Rastrear, o portador pode repetir 1 dado do teste (1 dado por teste), oferecido antes de Exploração hábil; o teste existente é recalculado e a escolha é privada do dono do especialista.
			• Grande escapada: ao ser encontrado por um Rastrear (de jogador ou NPC hostil), a carta permite fugir antes do combate; no ataque mercante, descarta as cartas compradas e encerra o ataque.
			• Suborno no mar: antes de combater um NPC hostil (encontro por movimento, início de turno ou Rastrear), a carta permite pagar 5 ouros para evitar a batalha; o NPC permanece na zona e a carta é descartada. O ataque mercante não é NPC e não dispara a oferta.
			• Ele foi por ali: ao encontrar um NPC (encontro por movimento, início de turno ou Rastrear), a carta permite evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente escolhida; confirmar descarta a carta e recusar mantém a carta e o combate.
			• Acabar com o rum: depois de falhar em teste de Liderança ou Influência fora de combate (movimento, aporte, rumor), a carta pode transformar o teste em sucesso; descartar uma carga de rum mantém a carta na mão e, sem isso, a carta é descartada.
			• Você não pode rastrear o mesmo alvo duas vezes no mesmo turno; pode rastrear outros alvos na mesma zona ou se mover e rastrear se ainda tiver ações.""";

	private static Conteudo rastrearMenu() {
		return new Conteudo("Rastrear",
				"No mar, passe o mouse em Rastrear e escolha outro jogador no mar da zona, um NPC da zona ou a ficha de mercador presente. O rastreamento gasta 1 ação e cada alvo só pode ser rastreado uma vez por turno.",
				REGRA_RASTREAR);
	}

	private static Conteudo rastrearJogadorMenu() {
		return new Conteudo("Rastrear jogador",
				"Clique no Capitão de jogador para tentar rastreá-lo na sua Zona Marítima; o rastreamento gasta 1 ação e, se bem-sucedido, inicia um combate.",
				REGRA_RASTREAR + "\n" + """
						• O alvo precisa estar na mesma Zona Marítima e não pode estar no porto.
						• Se bem-sucedido, você encontra a embarcação e inicia uma batalha; batalhas contra jogadores são resolvidas pelo Combate Naval e, se houver abordagem, pelo Combate de Tripulação.
						• Siga o caminho: rastrear com sucesso um jogador pirata conclui a missão (10 ouros); se houver navio naval espanhol em jogo, o primeiro é movido para a zona do pirata e enfrenta o pirata pelo encontro NPC, permanecendo na zona se sobreviver.""");
	}

	private static Conteudo rastrearNpcMenu() {
		return new Conteudo("Rastrear NPC",
				"Clique no NPC para tentar rastreá-lo na sua Zona Marítima; o rastreamento gasta 1 ação e, se bem-sucedido, inicia uma batalha.",
				REGRA_RASTREAR + "\n" + """
						• NPCs hostis irão imediatamente "rastrear" um jogador alvo se o jogador se mover para uma Zona Marítima de um NPC hostil (inclusive do porto para o mar) ou iniciar o turno na mesma Zona Marítima que um NPC hostil.
						• Suborno no mar: antes de combater um NPC hostil (encontro por movimento, início de turno ou Rastrear), o dono da carta pode pagar 5 ouros para evitar a batalha; o NPC permanece na zona e a carta é descartada. O ataque mercante não é NPC e não dispara a oferta.
						• Ele foi por ali: ao encontrar um NPC (encontro por movimento, início de turno ou Rastrear), o dono da carta pode evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente escolhida; confirmar descarta a carta e recusar mantém a carta e o combate.
						• Se o NPC tiver sucesso em seu teste de Rastrear, uma batalha se inicia; se o NPC sobreviver, todo dano sofrido será reparado para sua próxima batalha.""");
	}

	private static Conteudo rastrearMercadorMenu() {
		return new Conteudo("Rastrear mercador",
				"Clique no mercador para rastreá-lo; em sucesso, a Ficha de Mercador é removida e você decide a nacionalidade e se quer atacá-lo. Em falha, uma tela de feedback mostra o teste, os dados e a falha.",
				"""
				• Depois de declarar que você deseja "rastrear" um mercador, teste a perícia Rastrear. Se bem-sucedido, você remove a Ficha de Mercador da Zona Marítima e revela a nacionalidade da face antes escondida.
				• Se o teste de Rastrear falhar contra um mercador, a ação é consumida e uma tela de feedback mostra o teste de Rastrear, os dados rolados e a falha; clique em Prosseguir para continuar.
				• A nacionalidade do mercador pode ser a da ficha ou a da Zona Marítima onde você está; você decide qual das duas e, por fim, se quer atacar o mercador.
				• Você pode deixá-lo fugir se as nacionalidades presentes pertencerem a nações que você não deseja incomodar; ainda assim a ficha é removida e colocada na trilha de Mercador.
				• Você só poderá efetuar um Ataque Mercante se nenhum dos locais de impacto de sua embarcação estiver destruído.
				• No Ataque Mercante, saque 3 Cartas de Carga, teste Navegação e use cada sucesso para sacar uma carta adicional, descartar uma carta ou trocar uma carta; se o saque bem-sucedido for de 12+ em Ouro, você ganha 1 Ponto de Glória e uma Carta de Glória.""");
	}

	private static Conteudo portoMenu() {
		return new Conteudo("Porto — ação de porto",
				"Estando atracado, passe o mouse em Porto e escolha uma atividade do submenu: Vender, Comprar, Estaleiro, Recrutar, Obter rumor ou Enterrar ouro. As ações de missão ficam no menu de primeiro nível Missão e a investigação do rumor ativo no menu de primeiro nível Rumor.",
				"""
				• Quando você estiver em um porto, você pode (uma vez por turno) realizar a ação "aportar" para fazer, se desejar, as atividades portuárias.
				• Atividades: Vender Mercadorias (deve ser a 1ª atividade portuária), Comprar Mercadorias, Visitar o Estaleiro, Recrutar, Obter um Rumor e Enterrar Ouro (apenas no Porto de Origem). As ações de missão ficam no menu de primeiro nível Missão e a investigação do rumor ativo no menu de primeiro nível Rumor.
				• Se você deseja "Vender Mercadorias", esta deve ser sua primeira atividade. As outras atividades podem ser feitas na ordem que desejar; uma atividade só pode ser feita uma única vez e precisa ser completada antes que outra possa ser feita.
				• Desatracar encerra a ação de porto; Rastrear não funciona enquanto estiver atracado.
				• Traído: depois que um jogador pirata escolhe uma ação de porto, o dono da carta pode obrigá-lo a testar Liderança; em falha, o pirata pode pagar 5 ouros e continuar ou escapar pelo restante do turno (sem 5 ouros, pagar fica indisponível com motivo e escapar é obrigatório, consumindo as ações restantes e encerrando o turno).
				• Brindem rapazes: depois que outro jogador escolhe uma ação de porto, o dono da carta pode escolhê-lo como alvo; o alvo testa Liderança e, em falha, sua tripulação vai a zero e ele perde uma carta de glória aleatória (recusar mantém a carta na mão).""");
	}

	private static Conteudo passarMenu() {
		return new Conteudo("Passar a vez",
				"Clique em Passar a vez para encerrar o seu turno. Passar só fica disponível depois de usar todas as 3 ações (0 restantes); no modo teste fica sempre disponível.",
				"""
				• Toda vez que for a sua vez de jogar, você pode fazer três Ações, escolhendo entre Mover, Rastrear e Ação de Porto (Aportar).
				• Você pode combinar diferentes ações, permitindo, por exemplo, gastar duas ações para "mover" duas vezes e, com a terceira ação, "rastrear" uma embarcação.
				• Passar encerra seu turno e só fica disponível com 0 ações restantes (exceto no modo teste); com uma ação de porto aberta, use Passar para encerrar o turno depois de concluir as atividades.""");
	}


	private static final String REGRA_DECLARAR_VITORIA = """
			• Declarar vitória é uma ação livre: não consome ações do turno, não encerra o turno e pode ser usada mesmo com 0 ações restantes.
			• Fica no menu flutuante do próprio navio e também no botão Declarar vitória da aba Turno, como alternativa de acessibilidade.
			• Aparece/habilita somente quando, cumulativamente: a partida está ativa e a preparação já foi revelada; é a sua vez; não há decisão nem sucessão pendente; você ainda não declarou vitória nesta partida; e glória pública + pontos secretos >= meta de vitória da partida (cada 10 de ouro enterrado vale 1 ponto secreto, até 5 pontos na meta padrão).
			• Fora da sua vez a opção não aparece no menu flutuante e o botão da aba Turno fica desabilitado. Depois de declarar, a opção não aparece mais para você.
			• A partida não encerra no instante da declaração: continua até todos os jogadores concluírem seus turnos naquela rodada; quem mais atingir a meta na própria vez também pode declarar. Ao fim da rodada, aplica-se o desempate (maior glória pública, depois maior ouro enterrado; persistindo, vencedores conjuntos).
			• Na tela final, apenas o(s) vencedor(es) têm o detalhamento das glórias públicas e da origem dos pontos ocultos, com as rodadas; os demais aparecem somente com a pontuação.""";

	private static Conteudo declararVitoriaMenu() {
		return new Conteudo("Declarar vitória",
				"Clique em Declarar vitória para registrar sua declaração. É uma ação livre: não gasta ações e o turno continua; a partida encerra ao fim da rodada em que houve declaração.",
				REGRA_DECLARAR_VITORIA);
	}

	private static Conteudo decisaoMenu(Contexto c) {
		String descricao = c.decisaoDescricao().isBlank() ? "" : " " + c.decisaoDescricao();
		return new Conteudo("Decisão pendente",
				"Passe o mouse em Decisão pendente e escolha uma opção no submenu (ou use a aba Decisão) para responder." + descricao,
				regraDecisao(c));
	}

	private static Conteudo decisaoOpcaoMenu(FocoMenu foco, Contexto c) {
		String rotulo = foco.rotulo().isBlank() ? "opção escolhida" : foco.rotulo();
		return new Conteudo("Decisão — " + rotulo,
				"Clique em \"" + rotulo + "\" para responder a decisão pendente.",
				regraDecisao(c));
	}

	private static Conteudo focoObterRumor() {
		return new Conteudo("Obter rumor",
				"Clique em Obter um rumor no menu do porto (ou na aba Porto → Tripulação/Missão/Rumor, botão \"Obter rumor\") para abrir a taverna.",
				obterRumor().regra());
	}

	private static Conteudo missaoMenu() {
		return new Conteudo("Missão",
				"Passe o mouse em Missão para ver as ações de missão: reivindicar uma missão no porto em que você está atracado ou resolver a missão ativa no local indicado.",
				"""
				• Você só pode ter uma missão por vez e só pode reivindicar missão quando estiver atracado em um porto que a ofereça.
				• A resolução depende da carta: algumas exigem uma ação de porto no local de conclusão, outras exigem Rastrear no mar de uma zona específica.
				• O pai da desculpa: a sequência Rastrear e depois Influência é escolhida como atividade de missão na ação de porto em Curaçao (consome a ação de porto); se Rastrear falhar, o teste de Influência não ocorre e a missão fracassa; ambos os sucessos concluem com 10 ouros e você permanece no porto de Curaçao.
				• Caçado: o dono da missão passa ao topo da prioridade de caça de NPCs piratas e um navio pirata dedicado surge na sua zona no início do próximo turno (sem duplicar se já houver um pirata na zona).
				• Siga o caminho: conclui no Rastrear bem-sucedido de um jogador pirata (10 ouros); se houver navio naval espanhol ativo, o primeiro é movido para a zona do pirata e enfrenta-o pelo encontro NPC (o pirata controla o próprio navio), permanecendo na zona se sobreviver; sem navio espanhol em jogo, nada mais acontece.
				• Reunir poder: exige ao menos uma recompensa de qualquer nação para reivindicar (sem teste de perícia) e conclui ao derrotar uma embarcação naval; no início do combate naval, o primeiro NPC pirata ativo na mesma zona ou em zona adjacente é oferecido como navio Alerta Pirata (se ele for derrotado, o combate continua com o seu navio).
				• Fraude suja: exige ao menos 12 ouros na reivindicação (apenas exigidos/exibidos, não debitados); a conclusão em Port Royal inicia direto o combate de tripulação contra o adversário fixo (tripulação 1, Liderança 2). Vencer paga 10 ouros e remove 1 recompensa inglesa; empate mantém a missão ativa; derrota mata o capitão.
				• Colonos em perigo: na reivindicação em Santo Domingo (Influência, sem recompensa espanhola) o combate de tripulação começa direto contra o adversário fixo (tripulação 2, Liderança 1); sobreviver (vitória ou empate) conclui a missão com 10 ouros e mantém você no porto com as demais atividades de porto liberadas no mesmo turno; derrota mata o capitão.
				• Lilly livre: na conclusão em St. John (Influência) você escolhe em decisão o almirante entre os NPCs navais ativos; o combate de tripulação usa a tripulação e a Liderança dele. Após sobreviver a 1 rodada, escolha interromper (encerra o combate sem vencedor e conclui a missão com 15 ouros, resgatando a pessoa) ou continuar; vencer também conclui com 15 ouros e derrota mata o capitão.
				• Cartas de corso (holandesa, francesa, espanhola e inglesa): com a missão ativa, navios navais da nação corsária ignoram você e não geram combate, outras nações o perseguem como pirata e ataques mercantes a outras nações recebem +3 ouros fixos por ataque (fora do saque); recompensa da nação corsária encerra a missão.
				• Magia negra: ao sair do porto de reivindicação e alcançar cada zona marítima (uma vez por zona), teste Liderança; uma falha encerra a missão. Em Petite Goave, a conclusão paga 5 ouros, 2 cartas de carga e 1 rumor, sorteados das pilhas; o excedente que não couber nos limites atuais é descartado com aviso e a missão conclui.
				• Contrabando de armas: reivindique em Bridgetown com o porão vazio; as armas da missão ocupam toda a capacidade atual do porão e não permitem carregar outras mercadorias. Em Trinidad, a ação de porto testa Influência: sucesso paga 5 ouros por espaço de carga atual e entrega as armas; falha descarta a missão e as armas, concede +1 recompensa espanhola e volta ao mar na zona de Trinidad.
				• Carga preciosa: pagar seguro de 15 ouros antes do teste de Influência na reivindicação (em falha o seguro não é reembolsado); as joias ocupam 1 espaço do porão, perdem-se como carga comum (se perdidas, a missão fracassa) e não podem ser vendidas. Conclua em Bridgetown para receber 35 ouros ou devolva as joias em porto francês para receber 25 ouros + recompensa inglesa.
				• Transporte de prisioneiro: reivindique em Port Royal (teste de Influência); leve o prisioneiro a Nassau para receber 10 ouros ou, ao sair de Port Royal com a missão ativa, liberte-o e contrate-o como especialista Prisioneiro libertado (sem custo; anula 1 impacto na tripulação uma vez por batalha/ataque, permanente enquanto contratado; +1 recompensa INGLATERRA e conclui a missão).
				• Contratador de navio: em Old Providence, cada Madeira comprada em outro porto recebe +3 ouros por carta; a demanda (atual ou trocada) não altera o bônus nem a elegibilidade. A cada venda de madeira elegível você escolhe concluir a missão agora ou continuar vendendo; madeira comprada em Old Providence não é elegível.
				• O perito: em Basse-Terre (P06), cada Especiaria comprada em Curaçao (P12) vale 9 ouros por carta na venda; a demanda local não altera nem pontua a venda. Outras cargas na mesma ação vendem ao preço normal; a missão conclui automaticamente após a primeira venda elegível.
				• Quando a precondição da missão não estiver satisfeita, o item aparece desabilitado e o motivo é mostrado aqui e no tooltip.""");
	}

	private static Conteudo rumorMenu() {
		return new Conteudo("Rumor",
				"Passe o mouse em Rumor para ver a ação de investigar o rumor ativo no local indicado. O item fica habilitado quando a precondição do rumor é atendida.",
				"""
				• Investigar um rumor exige estar no local indicado pela carta: atracado no porto do rumor (ação de porto) ou no mar da zona do rumor (ação de Rastrear).
				• O teste usa a perícia indicada na carta; em sucesso você recebe o que o rumor prometia e, quando verdadeiro, ganha 1 Ponto de Glória e uma Carta de Glória.
				• Quando a precondição do rumor não estiver satisfeita, o item aparece desabilitado e o motivo é mostrado aqui e no tooltip.""");
	}

	private static Conteudo focoMissao(FocoMenu foco) {
		String rotulo = foco.rotulo();
		String oQueFazer = rotulo.isBlank() || "REIVINDICAR MISSÃO".equalsIgnoreCase(rotulo)
				? "Clique em Reivindicar missão no submenu Missão (ou na aba Porto → Tripulação/Missão/Rumor) para tentar reivindicar a missão."
				: "Clique na missão \"" + rotulo + "\" para tentar reivindicá-la.";
		return new Conteudo("Reivindicar missão", oQueFazer,
				"""
				• No topo de cada Carta de Missão você verá: Ganhe (a quantidade em Ouro ou outros benefícios que você poderá ganhar), Req (requerimentos para reivindicar a missão) e Lugar (o porto onde você pode reivindicar a missão).
				• Se você tentar reivindicar uma missão, mas falhar (por exemplo, falha num teste de Influência), então, a não ser que determine o contrário, a missão continua em jogo. Uma nova tentativa de reivindicar a missão (ou outra missão no mesmo porto) só pode ser efetuada no turno seguinte durante uma nova ação de "aportar".
				• Quando você tiver reivindicado uma missão, coloque-a com a face para cima no seu Tabuleiro do Jogador. Você só poderá ter uma missão por vez, mas pode descartar sua missão desde que reivindique uma nova.
				• Ponto de Glória! Completar uma missão lhe confere um Ponto de Glória, assim como uma Carta de Glória.""");
	}

	private static Conteudo focoEnterrarOuro() {
		return new Conteudo("Enterrar ouro",
				"Clique em Enterrar ouro no submenu Porto (ou na aba Porto → Especialista/Ouro, botão \"Enterrar no porto\") para abrir a tela de Enterrar Tesouro. O item só fica habilitado quando o jogador pode enterrar ouro no local.",
				"""
				• Quando estiver em seu Porto de Origem, você pode enterrar todo ou parte do Ouro que você tem em sua embarcação, colocando-o em seu Baú de Tesouro.
				• Você deve declarar aos outros jogadores quando está enterrando o Ouro, mas não precisa declarar quanto em Ouro enterrou; a quantidade total em Ouro que você tem em seu baú é segredo.
				• Cada 10 em Ouro que você secretamente enterra vale 1 Ponto de Glória (até 5 Pontos de Glória em uma partida de 10 pontos).
				• A única vez em que será exigido de você informar aos outros jogadores quanto em Ouro você tem no baú será quando você declarar que tem 10 Pontos de Glória.
				• No seu Porto de Origem, você pode gastar livremente o Ouro de seu baú ou movê-lo para dentro de sua embarcação.
				• No aplicativo, o enterro também é permitido em portos liberados por habilidade; em St. Maarten há uma taxa de 5 ouros descontada do Ouro a bordo.""");
	}

	private static Conteudo focoInvestigarRumor(FocoMenu foco) {
		String rotulo = foco.rotulo().isBlank() ? "Investigar rumor" : foco.rotulo();
		return new Conteudo("Investigar rumor",
				"Clique em \"" + rotulo + "\" no submenu Rumor para investigar o rumor ativo no local indicado e fazer o teste da perícia.",
				"""
				• Rumores tipicamente requerem que você vá a portos específicos ou Zonas Marítimas e teste Influência ou Rastrear durante uma ação de "aportar" ou "rastrear" (indicado com um ícone de perícia).
				• Ao realizar a ação requerida, revele o rumor e teste esta perícia. Se você falhar no teste, o rumor era falso e a carta é descartada.
				• Se bem-sucedido, você obtém o que o rumor prometia. Assim, descarte a carta, a não ser que a mesma determine o contrário.
				• Ponto de Glória! Quando um rumor é verdadeiro, e seus efeitos tiverem sido resolvidos, você ganha um Ponto de Glória, assim como uma Carta de Glória.""");
	}

	private static Conteudo focoResolverMissao(FocoMenu foco) {
		String rotulo = foco.rotulo().isBlank() ? "Resolver missão" : foco.rotulo();
		return new Conteudo("Resolver missão",
				"Clique em \"" + rotulo + "\" para abrir a resolução da missão no local indicado e fazer o teste de perícia.",
				missao(false).regra());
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
