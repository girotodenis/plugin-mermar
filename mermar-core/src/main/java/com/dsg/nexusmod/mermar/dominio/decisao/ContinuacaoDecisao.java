package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.LocalizacaoDano;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Rodada;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoVenda;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecompensaVitoriaGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Continuação tipada de uma decisão pendente. As variantes de efeito e de
 * combate carregam apenas dados imutáveis (ids, índices e snapshots). A
 * variante {@link Legada} é a exceção documentada ao contrato externo
 * {@code GanchosPartida}, que ainda devolve {@code JanelaSuspensao}: nenhum
 * fluxo interno usa esta variante, e tipar os ganchos é pendência residual
 * para a fase que definir suas continuações de combate/evento.
 */
public sealed interface ContinuacaoDecisao
		permits ContinuacaoDecisao.Nenhuma, ContinuacaoDecisao.Legada,
		ContinuacaoDecisao.ContinuacaoEfeitoRumor, ContinuacaoDecisao.ContinuacaoEfeitoGloria,
		ContinuacaoDecisao.ContinuacaoGloriaReativa,
		ContinuacaoDecisao.ContinuacaoRastrearPirataHabilidade, ContinuacaoDecisao.ContinuacaoDonaldoCarga,
		ContinuacaoDecisao.ContinuacaoGloriaRecolha, ContinuacaoDecisao.ContinuacaoDescarteGloria,
		ContinuacaoDecisao.ContinuacaoMissaoEscolha,
		ContinuacaoDecisao.ContinuacaoSaidaPortoMissao,
		ContinuacaoDecisao.ContinuacaoMissaoConcluirVenda, ContinuacaoDecisao.ContinuacaoRumorHabilidade,
		ContinuacaoDecisao.ContinuacaoRumorEscolhaUnico, ContinuacaoDecisao.ContinuacaoRumorEscolhaMultiplo,
		ContinuacaoDecisao.ContinuacaoEspecialistaPagamento, ContinuacaoDecisao.ContinuacaoNpcEspanhol,
		ContinuacaoDecisao.ContinuacaoNpcEspanholMovimento,
		ContinuacaoDecisao.ContinuacaoMercanteNacionalidade, ContinuacaoDecisao.ContinuacaoMercanteAtaque,
		ContinuacaoDecisao.ContinuacaoMercanteGloriaNavegacao, ContinuacaoDecisao.ContinuacaoMercanteArma,
		ContinuacaoDecisao.ContinuacaoMercanteCarga, ContinuacaoDecisao.ContinuacaoMercanteGloriaIcones,
		ContinuacaoDecisao.ContinuacaoMercanteMitigacaoGloria, ContinuacaoDecisao.ContinuacaoMercanteManterCarga,
		ContinuacaoDecisao.ContinuacaoMercanteMitigacaoImpactoEspecialista,
		ContinuacaoDecisao.ContinuacaoMercanteFugaGloria,
		ContinuacaoDecisao.ContinuacaoCombateInicioGloria,
		ContinuacaoDecisao.ContinuacaoCombateEscolta, ContinuacaoDecisao.ContinuacaoCombateNavioMissao,
		ContinuacaoDecisao.ContinuacaoCombateDeclaracao, ContinuacaoDecisao.ContinuacaoCombatePuas,
		ContinuacaoDecisao.ContinuacaoCombateGloriaNavegacao, ContinuacaoDecisao.ContinuacaoCombateGloriaDados,
		ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria,
		ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloriaDados,
		ContinuacaoDecisao.ContinuacaoCombateEspecialistaNavegacao,
		ContinuacaoDecisao.ContinuacaoCombateGanchos, ContinuacaoDecisao.ContinuacaoCombateEvitarImpacto,
		ContinuacaoDecisao.ContinuacaoCombateArmaEspecial, ContinuacaoDecisao.ContinuacaoCombateLocalImpacto,
		ContinuacaoDecisao.ContinuacaoCombateRepeticaoLocalImpacto,
		ContinuacaoDecisao.ContinuacaoCombateCascoReforcado,
		ContinuacaoDecisao.ContinuacaoCombateHabilidadeMudarLocal,
		ContinuacaoDecisao.ContinuacaoCombateReacaoImpacto,
		ContinuacaoDecisao.ContinuacaoCombateRecargaRapida,
		ContinuacaoDecisao.ContinuacaoCombateMitigacaoImpactoEspecialista,
		ContinuacaoDecisao.ContinuacaoCombateEvitarAbordagem,
		ContinuacaoDecisao.ContinuacaoCombateAjusteSucessosNavegacao,
		ContinuacaoDecisao.ContinuacaoGloriaReparo,
		ContinuacaoDecisao.ContinuacaoGloriaInterrogar,
		ContinuacaoDecisao.ContinuacaoGloriaInterrogarEscolha,
		ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc,
		ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoRastreio,
		ContinuacaoDecisao.ContinuacaoEspecialistaReacaoRastreio,
		ContinuacaoDecisao.ContinuacaoGloriaFugaRastreio,
		ContinuacaoDecisao.ContinuacaoGloriaFugaNpc,
		ContinuacaoDecisao.ContinuacaoGloriaSubornoNpc,
		ContinuacaoDecisao.ContinuacaoGloriaSubornoRastreio,
		ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliNpc,
		ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliRastreio,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoRumorPorto,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoEspecialista,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoReivindicar,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoConcluir,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoSequencia,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoVendaDonaldo,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPorto,
		ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPortoEscolha,
		ContinuacaoDecisao.ContinuacaoRetornoSobrevivente,
		ContinuacaoDecisao.ContinuacaoGloriaNavioHistoria,
		ContinuacaoDecisao.ContinuacaoGloriaMotim,
		ContinuacaoDecisao.ContinuacaoGloriaContrabandoVenda,
		ContinuacaoDecisao.ContinuacaoMissaoAdversarioCombateTripulacao,
		ContinuacaoDecisao.ContinuacaoMissaoCombateTripulacaoInterromper {

	/**
	 * Continua a decisão de retorno de {@code SOBREVIVENTE} no início do turno
	 * seguinte à derrota: a opção escolhida (escuna ou caravela) define a
	 * embarcação com que o capitão conservado retorna ao porto de origem.
	 */
	record ContinuacaoRetornoSobrevivente(String jogadorId, String portoOrigem) implements ContinuacaoDecisao {

		public ContinuacaoRetornoSobrevivente {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			portoOrigem = portoOrigem == null ? "" : portoOrigem.trim();
		}
	}

	/**
	 * Continua a oferta de {@code NAVIO_COM_UMA_HISTORIA} logo após a derrota em
	 * combate de tripulação sem reivindicação do navio: confirmar preserva a
	 * embarcação para o novo capitão na mesma zona do combate, com a tripulação
	 * recuperada, e descarta a carta; recusar mantém o fluxo normal.
	 */
	record ContinuacaoGloriaNavioHistoria(String jogadorId, String cartaId, Gloria gloria)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaNavioHistoria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
		}
	}

	/**
	 * Continua a oferta de {@code MOTIM} ao receber ao menos 12 ouros de ouro
	 * base por venda ou ataque mercante: pagar 5 encerra; testar Liderança em
	 * sucesso não paga e em falha paga 10 ou mata o capitão. A carta é consumida
	 * ao confirmar. A nação e os momentos pós-ataque (quando houver) são
	 * reoferecidos depois da resolução.
	 */
	record ContinuacaoGloriaMotim(String jogadorId, String cartaId, Gloria gloria,
			EfeitoRecebimentoOuro.Origem origem, int ouroBase, String nacaoVitoria,
			List<EfeitoPosBatalha.Momento> momentosVencedor) implements ContinuacaoDecisao {

		public ContinuacaoGloriaMotim {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(origem, "origem é obrigatória");
			if (ouroBase < 0) {
				throw new IllegalArgumentException("Ouro base negativo: " + ouroBase);
			}
			nacaoVitoria = Objects.requireNonNullElse(nacaoVitoria, "");
			momentosVencedor = List.copyOf(Objects.requireNonNullElse(momentosVencedor, List.of()));
		}
	}

	/**
	 * Continua a oferta de {@code CONTRABANDO} após a venda de mercadorias no
	 * porto: confirmar consome a carta, testa Influência e aplica o bônus por
	 * sucesso ou, em falha, perde o ouro ganho na venda de uma das cartas
	 * vendidas; recusar mantém a carta e a venda como está. O ouro base da venda
	 * é preservado para reoferecer gatilhos de recebimento (ex.: Motim).
	 */
	record ContinuacaoGloriaContrabandoVenda(String jogadorId, String cartaId, Gloria gloria,
			EfeitoVenda.Venda venda, int ouroBaseVenda) implements ContinuacaoDecisao {

		public ContinuacaoGloriaContrabandoVenda {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(venda, "venda é obrigatória");
			if (ouroBaseVenda < 0) {
				throw new IllegalArgumentException("Ouro base da venda negativo: " + ouroBaseVenda);
			}
		}
	}

	/**
	 * Continua a oferta de reação a uma ação de porto escolhida por outro
	 * jogador (ex.: Traído): o dono da carta decide usar ou recusar; confirmar
	 * consome a carta, executa o teste de Liderança no alvo e pode abrir uma
	 * nova decisão. A atividade originalmente escolhida é retomada depois da
	 * reação.
	 */
	record ContinuacaoGloriaReacaoAcaoPorto(String donoId, String alvoId, String cartaId, Gloria gloria,
			String portoId, String atividade, long sequenciaComando, ObjetoJson comando)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoAcaoPorto {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			portoId = Objects.requireNonNullElse(portoId, "");
			atividade = Objects.requireNonNullElse(atividade, "");
			comando = comando == null ? ObjetoJson.empty() : comando.copia();
		}
	}

	/**
	 * Continua a escolha do jogador alvo de uma reação à ação de porto (ex.:
	 * Traído: pagar 5 ouros e continuar ou escapar pelo restante do turno).
	 */
	record ContinuacaoGloriaReacaoAcaoPortoEscolha(String donoId, String alvoId, String cartaId,
			Gloria gloria, String portoId, String atividade, long sequenciaComando, ObjetoJson comando,
			String detalheReacao, ObjetoJson extraReacao) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoAcaoPortoEscolha {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			portoId = Objects.requireNonNullElse(portoId, "");
			atividade = Objects.requireNonNullElse(atividade, "");
			comando = comando == null ? ObjetoJson.empty() : comando.copia();
			detalheReacao = Objects.requireNonNullElse(detalheReacao, "");
			extraReacao = extraReacao == null ? ObjetoJson.empty() : extraReacao;
		}
	}

	/**
	 * Continua a janela de reparo de uma carta de glória (ex.: Salve o que
	 * puder) distribuindo até o limite de pontos entre os locais danificados.
	 * Cada passo é uma nova decisão encadeada; a carta só é consumida no
	 * encerramento.
	 */
	record ContinuacaoGloriaReparo(String jogadorId, String cartaId, Gloria gloria,
			int restantes, int reparados, List<String> locaisReparados, AposResolver aposResolver)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReparo {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			if (restantes < 0) {
				throw new IllegalArgumentException("Pontos restantes inválidos: " + restantes);
			}
			if (reparados < 0) {
				throw new IllegalArgumentException("Pontos reparados inválidos: " + reparados);
			}
			locaisReparados = List.copyOf(Objects.requireNonNullElse(locaisReparados, List.of()));
			aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
		}
	}

	/**
	 * Continua a oferta de compra de rumor de uma carta de glória (ex.:
	 * Interrogar): recusar mantém a carta, confirmar executa a compra e, se
	 * houver conflito de limite, abre a escolha de rumor.
	 */
	record ContinuacaoGloriaInterrogar(String jogadorId, String cartaId, Gloria gloria,
			AposResolver aposResolver) implements ContinuacaoDecisao {

		public ContinuacaoGloriaInterrogar {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
		}
	}

	/**
	 * Continua a escolha entre o rumor atual e o novo comprado por uma carta de
	 * glória (ex.: Interrogar). O rumor não conservado é descartado.
	 */
	record ContinuacaoGloriaInterrogarEscolha(String jogadorId, String cartaId, Gloria gloria,
			List<Rumor> atuais, Rumor novo, boolean conservarEscolhido, AposResolver aposResolver)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaInterrogarEscolha {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			atuais = List.copyOf(Objects.requireNonNullElse(atuais, List.of()));
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
			aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
		}
	}

	/**
	 * Continua a oferta de movimento de um navio naval por uma carta de glória
	 * (ex.: Diário do capitão): recusar mantém a carta; confirmar move o NPC
	 * informado exatamente uma zona para um dos destinos adjacentes.
	 */
	record ContinuacaoGloriaEscolhaNpc(String jogadorId, String cartaId, Gloria gloria, String npcId,
			List<String> destinos, AposResolver aposResolver) implements ContinuacaoDecisao {

		public ContinuacaoGloriaEscolhaNpc {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			destinos = List.copyOf(Objects.requireNonNullElse(destinos, List.of()));
			aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
		}
	}

	/**
	 * Continua a oferta de Vítima de influência quando outro jogador derrota um
	 * navio naval NPC ou conclui um ataque mercante: recusar mantém a carta;
	 * confirmar atribui +1 nível de recompensa da nação da embarcação ao
	 * vencedor e consome a carta. Os momentos pós-batalha guardam as ofertas
	 * adiadas do próprio vencedor para depois da resolução.
	 */
	record ContinuacaoGloriaVitimaInfluencia(String jogadorId, String cartaId, Gloria gloria,
			String vencedorId, Nacao nacao, EfeitoRecompensaVitoriaGloria.Origem origem,
			List<EfeitoPosBatalha.Momento> momentosVencedor, AposResolver aposResolver)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaVitimaInfluencia {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(vencedorId, "vencedor é obrigatório");
			Objects.requireNonNull(nacao, "nação é obrigatória");
			Objects.requireNonNull(origem, "origem é obrigatória");
			momentosVencedor = List.copyOf(Objects.requireNonNullElse(momentosVencedor, List.of()));
			aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Rastrear falho
	 * (ex.: Exploração hábil): recusar mantém a carta e a falha original;
	 * confirmar aplica a reação sobre o teste existente (sem nova rolagem),
	 * consome a carta e retoma o fluxo de conclusão do rastreio com o alvo
	 * validado. Os campos de alvo podem ser nulos quando o rastreio não tinha
	 * alvo.
	 */
	record ContinuacaoGloriaReacaoRastreio(String jogadorId, String cartaId, Gloria gloria, String alvo,
			String alvoValidadoTipo, String alvoValidadoIdentificador, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoRastreio {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a oferta de reação de especialista a um teste de Rastrear (ex.:
	 * Observador repetindo 1 dado): recusar mantém o resultado do teste;
	 * escolher um dado o repete sobre o teste existente, recalcula o sucesso e
	 * segue o fluxo de Rastrear (antes de Exploração hábil).
	 */
	record ContinuacaoEspecialistaReacaoRastreio(String jogadorId, String alvo, String alvoValidadoTipo,
			String alvoValidadoIdentificador, TestePericia testeOriginal, TipoEspecialista tipoEspecialista)
			implements ContinuacaoDecisao {

		public ContinuacaoEspecialistaReacaoRastreio {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
			Objects.requireNonNull(tipoEspecialista, "especialista é obrigatório");
		}
	}

	/**
	 * Continua a oferta de fuga de uma carta de glória quando o jogador é
	 * encontrado por Rastrear de outro jogador (ex.: Grande escapada): recusar
	 * mantém a carta e inicia o encontro; confirmar consome a carta e evita o
	 * combate, mantendo o jogador na zona.
	 */
	record ContinuacaoGloriaFugaRastreio(String jogadorId, String rastreadorId, String cartaId, Gloria gloria,
			String alvo, String alvoValidadoTipo, String alvoValidadoIdentificador, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaFugaRastreio {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(rastreadorId, "rastreador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a oferta de fuga de uma carta de glória quando o jogador é
	 * encontrado por Rastrear de um NPC hostil (ex.: Grande escapada): recusar
	 * mantém a carta e inicia o encontro; confirmar consome a carta, evita o
	 * combate e mantém o jogador na zona.
	 */
	record ContinuacaoGloriaFugaNpc(String jogadorId, String npcId, int ordem, String cartaId, Gloria gloria)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaFugaNpc {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
		}
	}

	/**
	 * Continua a oferta de suborno de uma carta de glória antes do combate
	 * contra um NPC hostil encontrado (ex.: Suborno no mar): recusar ou não ter
	 * saldo mantém a carta e inicia o encontro; confirmar debita 5 ouros,
	 * consome a carta e evita o combate, mantendo o NPC na zona.
	 */
	record ContinuacaoGloriaSubornoNpc(String jogadorId, String npcId, int ordem, String cartaId,
			Gloria gloria) implements ContinuacaoDecisao {

		public ContinuacaoGloriaSubornoNpc {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
		}
	}

	/**
	 * Continua a oferta de suborno de uma carta de glória quando o dono rastreou
	 * um NPC hostil (ex.: Suborno no mar): recusar mantém a carta e segue o
	 * encontro; confirmar debita 5 ouros, consome a carta e evita o combate,
	 * mantendo o NPC na zona.
	 */
	record ContinuacaoGloriaSubornoRastreio(String jogadorId, String alvoValidadoTipo,
			String alvoValidadoIdentificador, TestePericia testeOriginal, String cartaId, Gloria gloria)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaSubornoRastreio {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a oferta de evitação de batalha (e movimento opcional do NPC) de
	 * uma carta de glória antes do combate contra um NPC encontrado (ex.: Ele foi
	 * por ali): recusar mantém a carta e inicia o encontro; confirmar evita a
	 * batalha, consome a carta e move o NPC apenas quando uma zona adjacente é
	 * escolhida.
	 */
	record ContinuacaoGloriaEleFoiPorAliNpc(String jogadorId, String npcId, int ordem, String cartaId,
			Gloria gloria) implements ContinuacaoDecisao {

		public ContinuacaoGloriaEleFoiPorAliNpc {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
		}
	}

	/**
	 * Continua a oferta de evitação de batalha (e movimento opcional do NPC) de
	 * uma carta de glória quando o dono rastreou um NPC (ex.: Ele foi por ali):
	 * recusar mantém a carta e segue o encontro; confirmar evita a batalha,
	 * consome a carta e move o NPC apenas quando uma zona adjacente é escolhida.
	 */
	record ContinuacaoGloriaEleFoiPorAliRastreio(String jogadorId, String alvoValidadoTipo,
			String alvoValidadoIdentificador, TestePericia testeOriginal, String cartaId, Gloria gloria)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaEleFoiPorAliRastreio {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Influência que
	 * falhou na obtenção de rumor no porto (ex.: Acabar com o rum): recusar
	 * mantém a carta e a falha; confirmar converte o teste, aplica o custo
	 * eventual (descarte de RUM/carta) e conclui a obtenção do rumor.
	 */
	record ContinuacaoGloriaReacaoRumorPorto(String jogadorId, String cartaId, Gloria gloria,
			boolean abandonado, boolean visitaMarques, boolean muitasBruxas, TestePericia testeOriginal,
			int custo, boolean habilidadeAplicada) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoRumorPorto {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de rumo que falhou ao
	 * investigar um rumor (no porto ou no mar): recusar mantém a carta e a
	 * falha; confirmar converte o teste e conclui a resolução do rumor.
	 */
	record ContinuacaoGloriaReacaoInvestigarRumor(String jogadorId, String cartaId, Gloria gloria,
			Rumor rumor, boolean noMar, TestePericia testeOriginal) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoInvestigarRumor {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(rumor, "rumor é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Liderança que
	 * falhou no recrutamento (direto ou na etapa de teste do recrutamento):
	 * recusar mantém a carta e a falha; confirmar converte o teste e conclui a
	 * atividade de recrutamento correspondente.
	 */
	record ContinuacaoGloriaReacaoRecrutamento(String jogadorId, String cartaId, Gloria gloria,
			String portoId, int solicitados, boolean testarApenas, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoRecrutamento {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(portoId, "porto é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Liderança que
	 * falhou ao contratar um especialista: recusar mantém a carta e a falha;
	 * confirmar converte o teste e conclui a contratação sem custo.
	 */
	record ContinuacaoGloriaReacaoEspecialista(String jogadorId, String cartaId, Gloria gloria,
			String especialistaCartaId, TestePericia testeOriginal) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoEspecialista {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(especialistaCartaId, "especialista é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de requisito que
	 * falhou na reivindicação de missão: recusar mantém a carta e a falha;
	 * confirmar converte o teste e conclui a reivindicação.
	 */
	record ContinuacaoGloriaReacaoMissaoReivindicar(String jogadorId, String cartaId, Gloria gloria,
			String missaoId, TestePericia testeOriginal) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoMissaoReivindicar {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de conclusão de
	 * missão fora do porto: recusar mantém a carta e a falha; confirmar converte
	 * o teste e conclui (ou falha) a missão conforme o resultado.
	 */
	record ContinuacaoGloriaReacaoMissaoConcluir(String jogadorId, String cartaId, Gloria gloria,
			String missaoId, Pericia pericia, String zonaId, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoMissaoConcluir {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			Objects.requireNonNull(pericia, "perícia é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de uma sequência de
	 * conclusão de missão: recusar mantém a carta e a falha; confirmar converte
	 * o teste e retoma a sequência no próximo teste.
	 */
	record ContinuacaoGloriaReacaoMissaoSequencia(String jogadorId, String cartaId, Gloria gloria,
			String missaoId, int indice, List<TestePericia> testesAcumulados, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoMissaoSequencia {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			if (indice < 0) {
				throw new IllegalArgumentException("Índice de teste inválido: " + indice);
			}
			testesAcumulados = List.copyOf(Objects.requireNonNullElse(testesAcumulados, List.of()));
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Influência que
	 * falhou no efeito de Donaldo Doze Bolsos durante a venda: recusar mantém
	 * a carta e aplica a consequência da falha; confirmar converte o teste e
	 * aplica o bônus da venda.
	 */
	record ContinuacaoGloriaReacaoVendaDonaldo(String jogadorId, String cartaId, Gloria gloria,
			String donaldoId, TestePericia testeOriginal) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoVendaDonaldo {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/**
	 * Continua a reação de uma carta de glória a um teste de Liderança ou
	 * Influência que falhou no movimento (navio fantasma ou aporte por
	 * habilidade): recusar mantém a carta e a falha; confirmar converte o teste
	 * e retoma o movimento a partir da etapa correspondente.
	 */
	record ContinuacaoGloriaReacaoMovimento(String jogadorId, String cartaId, Gloria gloria,
			PosicaoNavio origem, PosicaoNavio destino, boolean exigeTesteAporte, boolean etapaAporte,
			TestePericia testeNavioFantasma, String habilidadeAporte, TestePericia testeOriginal)
			implements ContinuacaoDecisao {

		public ContinuacaoGloriaReacaoMovimento {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(origem, "origem é obrigatória");
			Objects.requireNonNull(destino, "destino é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
			habilidadeAporte = Objects.requireNonNullElse(habilidadeAporte, "");
		}
	}

	/**
	 * Continua a oferta de fuga de uma carta de glória no ataque mercante (ex.:
	 * Grande escapada): recusar mantém a carta e o ataque; confirmar consome a
	 * carta, descarta todas as cartas compradas e encerra o ataque.
	 */
	record ContinuacaoMercanteFugaGloria(long identidadeAtaque, String jogadorId, String cartaId, Gloria gloria)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteFugaGloria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
		}
	}

	/** Sem continuação após a resolução da decisão. */
	record Nenhuma() implements ContinuacaoDecisao {
	}

	/**
	 * Continuação legada via callback, restrita às janelas externas de
	 * {@code GanchosPartida}; não deve ser usada em fluxos internos novos.
	 */
	record Legada(BiConsumer<String, List<Integer>> callback) implements ContinuacaoDecisao {

		public Legada {
			Objects.requireNonNull(callback, "continuação é obrigatória");
		}
	}

	/** Continua um efeito de rumor com os dados de cartas desenhadas. */
	record ContinuacaoEfeitoRumor(String codigoEfeito, String jogadorId, Rumor rumor, DadosEscolhaRumor dados)
			implements ContinuacaoDecisao {

		public ContinuacaoEfeitoRumor {
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(rumor, "rumor é obrigatório");
			dados = Objects.requireNonNullElse(dados, DadosEscolhaRumor.vazios());
		}
	}

	/** Continua um efeito de glória com os dados de escolha de rumor. */
	record ContinuacaoEfeitoGloria(String codigoEfeito, String jogadorId, Gloria gloria,
			DadosEscolhaGloria dados) implements ContinuacaoDecisao {

		public ContinuacaoEfeitoGloria {
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			dados = Objects.requireNonNullElse(dados, DadosEscolhaGloria.vazios());
		}
	}

	/**
	 * Continua a rerrolagem de Navegação do especialista Mestre em velejar no
	 * combate naval (escolha dos dados e confirmação de uso).
	 */
	record ContinuacaoCombateEspecialistaNavegacao(String jogadorId, String alvo, TestePericia original,
			List<Integer> indices) implements ContinuacaoDecisao {

		public ContinuacaoCombateEspecialistaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(alvo, "alvo é obrigatório");
			Objects.requireNonNull(original, "teste é obrigatório");
			indices = List.copyOf(Objects.requireNonNullElse(indices, List.of()));
		}
	}

	/**
	 * Continua uma decisão reativa de glória aberta fora da resolução regular
	 * da carta (ex.: falha de Rastrear, pós-venda, saída de porto). O
	 * {@code gatilho} identifica o fluxo que originou a oferta; a opção e os
	 * dados escolhidos chegam ao efeito em {@code EfeitoGloria.aplicarEscolha}.
	 */
	record ContinuacaoGloriaReativa(String gatilho, String codigoEfeito, String jogadorId, Gloria gloria,
			DadosEscolhaGloria dados) implements ContinuacaoDecisao {

		public ContinuacaoGloriaReativa {
			Objects.requireNonNull(gatilho, "gatilho é obrigatório");
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			dados = Objects.requireNonNullElse(dados, DadosEscolhaGloria.vazios());
		}
	}

	/**
	 * Continua a verificação de rastreio dos NPCs após a decisão do dono da
	 * habilidade {@code REPETIR_SUCESSOS_RASTREAR_PIRATAS} sobre o teste do NPC
	 * pirata: o teste original (e os índices de sucessos), os candidatos a
	 * partir do próximo índice e os encontros já confirmados (listas imutáveis).
	 */
	record ContinuacaoRastrearPirataHabilidade(String jogadorId, String jogadorRastreadoId, String contexto,
			String npcId, List<Npc> candidatos, int proximoIndice, List<Npc> encontraram,
			TestePericia testeOriginal, List<Integer> indicesSucessos) implements ContinuacaoDecisao {

		public ContinuacaoRastrearPirataHabilidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(jogadorRastreadoId, "jogador rastreado é obrigatório");
			Objects.requireNonNull(contexto, "contexto é obrigatório");
			Objects.requireNonNull(npcId, "NPC é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
			if (proximoIndice < 0) {
				throw new IllegalArgumentException("Índice de rastreio inválido: " + proximoIndice);
			}
			candidatos = List.copyOf(Objects.requireNonNullElse(candidatos, List.of()));
			encontraram = List.copyOf(Objects.requireNonNullElse(encontraram, List.of()));
			indicesSucessos = List.copyOf(Objects.requireNonNullElse(indicesSucessos, List.of()));
		}
	}

	/** Continua o efeito do rumor de Donaldo Doze Bolsos sobre a carga. */
	record ContinuacaoDonaldoCarga(String jogadorId, String rumorId) implements ContinuacaoDecisao {

		public ContinuacaoDonaldoCarga {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(rumorId, "rumor é obrigatório");
		}
	}

	/** Continua a recolha de cartas de glória do descarte para o jogador. */
	record ContinuacaoGloriaRecolha(String jogadorId, List<Carta> cartas) implements ContinuacaoDecisao {

		public ContinuacaoGloriaRecolha {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			cartas = List.copyOf(Objects.requireNonNullElse(cartas, List.of()));
		}
	}

	/** Continua o descarte de carta de glória pelo jogador. */
	record ContinuacaoDescarteGloria(String jogadorId) implements ContinuacaoDecisao {

		public ContinuacaoDescarteGloria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

	/** Continua a escolha entre a missão atual do jogador e a nova missão. */
	record ContinuacaoMissaoEscolha(String jogadorId, String missaoAtualId, String novaMissaoId)
			implements ContinuacaoDecisao {

		public ContinuacaoMissaoEscolha {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoAtualId, "missão atual é obrigatória");
			Objects.requireNonNull(novaMissaoId, "nova missão é obrigatória");
		}
	}

	/**
	 * Continua a oferta de decisão ao sair do porto de origem da missão (ex.:
	 * Transporte de prisioneiro): aceitar concede o especialista da missão, a
	 * recompensa de nação e encerra a missão como concluída; recusar mantém a
	 * missão ativa para conclusão normal.
	 */
	record ContinuacaoSaidaPortoMissao(String jogadorId, String missaoId, String portoId,
			EfeitoMissao.OfertaSaidaPorto oferta) implements ContinuacaoDecisao {

		public ContinuacaoSaidaPortoMissao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			portoId = portoId == null ? "" : portoId.trim();
			Objects.requireNonNull(oferta, "oferta é obrigatória");
		}
	}

	/**
	 * Continua a oferta de decisão após venda elegível que pode concluir a
	 * missão (ex.: Contratador de navio): a opção de conclusão aplica a
	 * recompensa e encerra a missão; as demais mantêm a missão ativa.
	 */
	record ContinuacaoMissaoConcluirVenda(String jogadorId, String missaoId, String portoId,
			EfeitoMissao.OfertaConclusaoVenda oferta) implements ContinuacaoDecisao {

		public ContinuacaoMissaoConcluirVenda {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			portoId = portoId == null ? "" : portoId.trim();
			Objects.requireNonNull(oferta, "oferta é obrigatória");
		}
	}

	/**
	 * Continua habilidades ligadas a rumores (Abandonado, Visita ao Marquês,
	 * Muitas Bruxas) com o teste original e o custo aplicado.
	 */
	record ContinuacaoRumorHabilidade(String jogadorId, boolean abandonado, boolean visitaMarques,
			boolean muitasBruxas, TestePericia testeOriginal, int custo) implements ContinuacaoDecisao {

		public ContinuacaoRumorHabilidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	/** Continua a troca entre o rumor atual único do jogador e um novo rumor. */
	record ContinuacaoRumorEscolhaUnico(String jogadorId, Rumor atual, Rumor novo) implements ContinuacaoDecisao {

		public ContinuacaoRumorEscolhaUnico {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(atual, "rumor atual é obrigatório");
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
		}
	}

	/** Continua a troca entre os rumores atuais do jogador e um novo rumor. */
	record ContinuacaoRumorEscolhaMultiplo(String jogadorId, List<Rumor> atuais, Rumor novo)
			implements ContinuacaoDecisao {

		public ContinuacaoRumorEscolhaMultiplo {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			atuais = List.copyOf(Objects.requireNonNullElse(atuais, List.of()));
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
		}
	}

	/** Continua o pagamento de especialista associado à carta escolhida. */
	record ContinuacaoEspecialistaPagamento(String jogadorId, Carta carta) implements ContinuacaoDecisao {

		public ContinuacaoEspecialistaPagamento {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(carta, "carta é obrigatória");
		}
	}

	/**
	 * Continua a ativação de NPC espanhol no índice informado (não negativo),
	 * com o evento, as ativações já registradas e a rodada corrente.
	 */
	record ContinuacaoNpcEspanhol(String jogadorId, String npcId, String origem, Evento evento, int indice,
			List<String> ativacoes, Rodada rodada) implements ContinuacaoDecisao {

		public ContinuacaoNpcEspanhol {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			Objects.requireNonNull(origem, "origem é obrigatória");
			Objects.requireNonNull(evento, "evento é obrigatório");
			Objects.requireNonNull(rodada, "rodada é obrigatória");
			if (indice < 0) {
				throw new IllegalArgumentException("Índice de ativação inválido: " + indice);
			}
			ativacoes = List.copyOf(Objects.requireNonNullElse(ativacoes, List.of()));
		}
	}

	/**
	 * Continua a ativação avulsa de NPC ({@code ativarNpc}/{@code ativarNpcPorChave})
	 * após a decisão do dono da habilidade {@code CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL}:
	 * aplica a direção escolhida ou cancela o movimento do navio espanhol.
	 */
	record ContinuacaoNpcEspanholMovimento(String jogadorId, String npcId, String origem)
			implements ContinuacaoDecisao {

		public ContinuacaoNpcEspanholMovimento {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(npcId, "NPC é obrigatório");
			Objects.requireNonNull(origem, "origem é obrigatória");
		}
	}

	/** Continua a verificação de nacionalidade do mercante atacado na zona. */
	record ContinuacaoMercanteNacionalidade(String jogadorId, String zonaId, Ficha ficha, TestePericia teste)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteNacionalidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(zonaId, "zona é obrigatória");
			Objects.requireNonNull(ficha, "ficha é obrigatória");
			Objects.requireNonNull(teste, "teste é obrigatório");
		}
	}

	/** Continua o ataque ao mercante com a nacionalidade declarada/identificada. */
	record ContinuacaoMercanteAtaque(String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteAtaque {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(zonaId, "zona é obrigatória");
			Objects.requireNonNull(ficha, "ficha é obrigatória");
			Objects.requireNonNull(nacionalidade, "nacionalidade é obrigatória");
		}
	}

	/** Continua a glória de navegação no ataque a mercante com os índices selecionados. */
	record ContinuacaoMercanteGloriaNavegacao(String jogadorId, long identidadeAtaque, List<Integer> indices)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			indices = List.copyOf(Objects.requireNonNullElse(indices, List.of()));
		}
	}

	/** Continua a escolha de arma no ataque ao mercante identificado pelo ataque. */
	record ContinuacaoMercanteArma(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	/** Continua a escolha de carga a saquear do mercante identificado pelo ataque. */
	record ContinuacaoMercanteCarga(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	/** Continua a escolha de ícones de glória no ataque ao mercante identificado. */
	record ContinuacaoMercanteGloriaIcones(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	/** Continua a escolha de ícones da mitigação de glória no ataque identificado. */
	record ContinuacaoMercanteMitigacaoGloria(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	/** Continua a decisão de manter a carga no ataque ao mercante identificado. */
	record ContinuacaoMercanteManterCarga(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	/**
	 * Continua a decisão de cancelamento de impacto do especialista no ataque
	 * mercante identificado (ex.: Mestre atirador em {@code CANHOES}).
	 */
	record ContinuacaoMercanteMitigacaoImpactoEspecialista(long identidadeAtaque, String jogadorId,
			LocalImpacto local, String nomeEspecialista) implements ContinuacaoDecisao {

		public ContinuacaoMercanteMitigacaoImpactoEspecialista {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(local, "local é obrigatório");
			nomeEspecialista = Objects.requireNonNullElse(nomeEspecialista, "");
		}
	}

	/**
	 * Continua a escolha de início do combate naval de uma carta de glória
	 * (ex.: Neblina): a opção escolhida é a ação de combate protegida ou
	 * {@code NAO_USAR}.
	 */
	record ContinuacaoCombateInicioGloria(String jogadorId, String cartaId, String codigoEfeito,
			String nomeCarta) implements ContinuacaoDecisao {

		public ContinuacaoCombateInicioGloria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			nomeCarta = Objects.requireNonNullElse(nomeCarta, "");
		}
	}

	/**
	 * Continua a oferta de uso da carta Escolta no início do combate naval: a
	 * opção escolhida é a carta no formato {@code carta@acao@npc}, a opção
	 * desabilitada {@code carta@INDISPONIVEL} ou {@code NAO_USAR}.
	 */
	record ContinuacaoCombateEscolta(String jogadorId, String cartaId, Gloria gloria,
			EfeitoEscoltaGloria.Acao acao, List<String> opcoesValidas, String oponente)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateEscolta {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			Objects.requireNonNull(acao, "ação é obrigatória");
			opcoesValidas = List.copyOf(Objects.requireNonNullElse(opcoesValidas, List.of()));
			oponente = Objects.requireNonNullElse(oponente, "");
		}
	}

	/**
	 * Continua a oferta do navio alternativo de missão no início do combate
	 * naval (ex.: Alerta Pirata de Reunir poder): a opção escolhida é a opção de
	 * uso do NPC ou {@code NAO_USAR} para lutar com o navio próprio.
	 *
	 * @param jogadorId  jogador dono da missão
	 * @param missaoId   id da missão ativa ofertada
	 * @param npcId      NPC pirata oferecido como navio alternativo
	 * @param opcaoUsar  opção que confirma o uso do NPC
	 */
	record ContinuacaoCombateNavioMissao(String jogadorId, String missaoId, String npcId, String opcaoUsar)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateNavioMissao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			Objects.requireNonNull(npcId, "npc é obrigatório");
			opcaoUsar = Objects.requireNonNullElse(opcaoUsar, "");
		}
	}

	/** Continua a declaração de ação de combate naval do declarante. */
	record ContinuacaoCombateDeclaracao(String declarante) implements ContinuacaoDecisao {

		public ContinuacaoCombateDeclaracao {
			Objects.requireNonNull(declarante, "declarante é obrigatório");
		}
	}

	/** Continua a decisão de usar puas do dono contra o alvo. */
	record ContinuacaoCombatePuas(String donoId, String alvoId) implements ContinuacaoDecisao {

		public ContinuacaoCombatePuas {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
		}
	}

	/** Continua a decisão de glória de navegação no combate naval. */
	record ContinuacaoCombateGloriaNavegacao(String jogadorId) implements ContinuacaoDecisao {

		public ContinuacaoCombateGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

	/** Continua a rerrolagem de dados com carta de glória no combate. */
	record ContinuacaoCombateGloriaDados(String jogadorId, String cartaId, String alvo, TestePericia original,
			List<Integer> indices) implements ContinuacaoDecisao {

		public ContinuacaoCombateGloriaDados {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(alvo, "alvo é obrigatório");
			Objects.requireNonNull(original, "teste é obrigatório");
			indices = List.copyOf(Objects.requireNonNullElse(indices, List.of()));
		}
	}

	/**
	 * Continua a rerrolagem de dados de Liderança no combate de tripulação. A
	 * opção escolhida é a carta com o alvo relativo ao dono
	 * ({@code CARTA@PROPRIO} ou {@code CARTA@OPONENTE}), a opção do especialista
	 * de repetição de Liderança com o índice do dado próprio
	 * ({@code ESPECIALISTA_LIDERANCA@<índice>}) ou {@code NAO_USAR}.
	 */
	record ContinuacaoCombateTripulacaoGloria(String jogadorId, String primeiroId, String segundoId,
			TestePericia testePrimeiro, TestePericia testeSegundo) implements ContinuacaoDecisao {

		public ContinuacaoCombateTripulacaoGloria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(primeiroId, "primeiro é obrigatório");
			Objects.requireNonNull(segundoId, "segundo é obrigatório");
			Objects.requireNonNull(testePrimeiro, "teste do primeiro é obrigatório");
			Objects.requireNonNull(testeSegundo, "teste do segundo é obrigatório");
		}
	}

	/**
	 * Continua a seleção de dados para repetir no teste de Liderança do combate
	 * de tripulação. {@code alvo} é {@code PROPRIO} ou {@code OPONENTE} em
	 * relação ao dono da decisão.
	 */
	record ContinuacaoCombateTripulacaoGloriaDados(String jogadorId, String cartaId, String alvo,
			TestePericia original, List<Integer> indices) implements ContinuacaoDecisao {

		public ContinuacaoCombateTripulacaoGloriaDados {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
			Objects.requireNonNull(alvo, "alvo é obrigatório");
			Objects.requireNonNull(original, "teste é obrigatório");
			indices = List.copyOf(Objects.requireNonNullElse(indices, List.of()));
		}
	}

	/** Continua a rerrolagem por ganchos do participante com a arma informada. */
	record ContinuacaoCombateGanchos(String participante, String armaId, TestePericia original)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateGanchos {
			Objects.requireNonNull(participante, "participante é obrigatório");
			Objects.requireNonNull(armaId, "arma é obrigatória");
			Objects.requireNonNull(original, "teste é obrigatório");
		}
	}

	/** Continua a decisão de evitar impacto de canhão pirata com a habilidade. */
	record ContinuacaoCombateEvitarImpacto(String participante, boolean participanteAgressor, String oponente,
			HabilidadeCapitao habilidade) implements ContinuacaoDecisao {

		public ContinuacaoCombateEvitarImpacto {
			Objects.requireNonNull(participante, "participante é obrigatório");
			Objects.requireNonNull(oponente, "oponente é obrigatório");
			Objects.requireNonNull(habilidade, "habilidade é obrigatória");
		}
	}

	/** Continua o redirecionamento de impacto por arma especial. */
	record ContinuacaoCombateArmaEspecial(String donoId, String armaId, ArmasEspeciais.Tipo tipo)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateArmaEspecial {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(armaId, "arma é obrigatória");
			Objects.requireNonNull(tipo, "tipo é obrigatório");
		}
	}

	/** Continua a escolha do local do impacto pendente no índice informado. */
	record ContinuacaoCombateLocalImpacto(int indiceImpacto) implements ContinuacaoDecisao {

		public ContinuacaoCombateLocalImpacto {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
		}
	}

	/**
	 * Continua a decisão de repetição do dado de localização de impacto pelo
	 * especialista do atacante (ex.: Capitão atirador). A opção escolhida é
	 * {@code REPETIR_LOCALIZACAO} ou {@code NAO_USAR}; a rolagem original é
	 * mantida para registrar a mudança de localização no histórico.
	 */
	record ContinuacaoCombateRepeticaoLocalImpacto(int indiceImpacto, String origemId, String alvoId,
			boolean origemPuas, LocalizacaoDano.RolagemLocal rolagemOriginal, String nomeEspecialista)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateRepeticaoLocalImpacto {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(origemId, "origem é obrigatória");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
			Objects.requireNonNull(rolagemOriginal, "rolagem original é obrigatória");
			nomeEspecialista = Objects.requireNonNullElse(nomeEspecialista, "");
		}
	}

	/** Continua a decisão de absorver o impacto com o casco reforçado. */
	record ContinuacaoCombateCascoReforcado(int indiceImpacto, LocalImpacto local) implements ContinuacaoDecisao {

		public ContinuacaoCombateCascoReforcado {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(local, "local é obrigatório");
		}
	}

	/** Continua a mudança de local do impacto por habilidade do capitão. */
	record ContinuacaoCombateHabilidadeMudarLocal(int indiceImpacto, HabilidadeCapitao habilidade,
			LocalImpacto atual) implements ContinuacaoDecisao {

		public ContinuacaoCombateHabilidadeMudarLocal {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(habilidade, "habilidade é obrigatória");
			Objects.requireNonNull(atual, "local é obrigatório");
		}
	}

	/**
	 * Continua a reação de glória a um impacto de canhão no índice informado. A
	 * opção escolhida é a carta com o tipo de reação (ex.: {@code CARTA@REFLETIR})
	 * ou {@code NAO_USAR}.
	 */
	record ContinuacaoCombateReacaoImpacto(int indiceImpacto, String alvoId, String origemId,
			LocalImpacto local) implements ContinuacaoDecisao {

		public ContinuacaoCombateReacaoImpacto {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
			Objects.requireNonNull(origemId, "origem é obrigatória");
			Objects.requireNonNull(local, "local é obrigatório");
		}
	}

	/**
	 * Continua a decisão de recarga rápida após impactos de canhão recém-causados
	 * (ex.: Recarga rápida). A opção escolhida é a carta com o tipo de geração
	 * ({@code CARTA@GERAR_IMPACTOS}) ou {@code NAO_USAR}.
	 */
	record ContinuacaoCombateRecargaRapida(String origemId, String alvoId, int impactosCausados)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateRecargaRapida {
			Objects.requireNonNull(origemId, "origem é obrigatória");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
			if (impactosCausados <= 0) {
				throw new IllegalArgumentException("Impactos causados deve ser positivo: " + impactosCausados);
			}
		}
	}

	/**
	 * Continua a decisão de cancelamento de impacto do especialista no combate
	 * naval no índice informado (ex.: Mestre atirador em {@code CANHOES}).
	 */
	record ContinuacaoCombateMitigacaoImpactoEspecialista(int indiceImpacto, String jogadorId,
			LocalImpacto local, String nomeEspecialista) implements ContinuacaoDecisao {

		public ContinuacaoCombateMitigacaoImpactoEspecialista {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(local, "local é obrigatório");
			nomeEspecialista = Objects.requireNonNullElse(nomeEspecialista, "");
		}
	}

	/**
	 * Continua a reação de glória à abordagem bem-sucedida do oponente ao fim da
	 * rodada naval. A opção escolhida é a carta no formato
	 * {@code CARTA@CANCELAR_ABORDAGEM} ou {@code NAO_USAR}; o registro guarda se
	 * o abordador usou Ganchos na tentativa para revalidar a exceção.
	 */
	record ContinuacaoCombateEvitarAbordagem(String abordadorId, String alvoId,
			boolean abordadorUsouGanchos) implements ContinuacaoDecisao {

		public ContinuacaoCombateEvitarAbordagem {
			Objects.requireNonNull(abordadorId, "abordador é obrigatório");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
		}
	}

	/**
	 * Continua a decisão de ajuste de sucessos após a disputa de Navegação em que
	 * alguém declarou fuga. A opção escolhida é a carta no formato
	 * {@code CARTA@ADICIONAR_SUCESSO_PROPRIO} ou
	 * {@code CARTA@REMOVER_SUCESSO_OPONENTE}, além de {@code NAO_USAR}.
	 */
	record ContinuacaoCombateAjusteSucessosNavegacao(String jogadorId, String oponenteId)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateAjusteSucessosNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(oponenteId, "oponente é obrigatório");
		}
	}

	/** Instância compartilhada de {@link Nenhuma}. */
	ContinuacaoDecisao NENHUMA = new Nenhuma();
	/**
	 * Continua a escolha do almirante/adversário do combate de tripulação da
	 * missão em porto: a opção escolhida é o identificador exibível de um
	 * adversário disponível (ex.: Lilly livre entre os NPCs navais ativos).
	 *
	 * @param jogadorId  jogador dono da missão
	 * @param missaoId   missão em conclusão
	 * @param adversarios adversários disponíveis na abertura da decisão
	 */
	record ContinuacaoMissaoAdversarioCombateTripulacao(String jogadorId, String missaoId,
			List<EfeitoMissao.AdversarioCombateTripulacao> adversarios) implements ContinuacaoDecisao {

		public ContinuacaoMissaoAdversarioCombateTripulacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			adversarios = List.copyOf(Objects.requireNonNullElse(adversarios, List.of()));
		}
	}

	/**
	 * Continua a oferta de interromper ou continuar após sobreviver a uma rodada
	 * do combate de tripulação da missão (ex.: Lilly livre): a opção escolhida é
	 * {@code INTERROMPER} ou {@code CONTINUAR}.
	 *
	 * @param jogadorId  jogador dono da missão
	 * @param missaoId   missão ativa
	 * @param adversario adversário do combate
	 * @param rodada     rodada sobrevivida em que a oferta foi feita
	 */
	record ContinuacaoMissaoCombateTripulacaoInterromper(String jogadorId, String missaoId,
			EfeitoMissao.AdversarioCombateTripulacao adversario, int rodada) implements ContinuacaoDecisao {

		public ContinuacaoMissaoCombateTripulacaoInterromper {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoId, "missão é obrigatória");
			Objects.requireNonNull(adversario, "adversário é obrigatório");
			if (rodada < 1) {
				throw new IllegalArgumentException("Rodada da oferta deve ser positiva: " + rodada);
			}
		}
	}
}
