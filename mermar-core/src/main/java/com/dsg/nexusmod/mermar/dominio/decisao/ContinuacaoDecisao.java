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
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rodada;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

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
		ContinuacaoDecisao.ContinuacaoRastrearHabilidade, ContinuacaoDecisao.ContinuacaoDonaldoCarga,
		ContinuacaoDecisao.ContinuacaoGloriaRecolha, ContinuacaoDecisao.ContinuacaoDescarteGloria,
		ContinuacaoDecisao.ContinuacaoMissaoEscolha, ContinuacaoDecisao.ContinuacaoRumorHabilidade,
		ContinuacaoDecisao.ContinuacaoRumorEscolhaUnico, ContinuacaoDecisao.ContinuacaoRumorEscolhaMultiplo,
		ContinuacaoDecisao.ContinuacaoEspecialistaPagamento, ContinuacaoDecisao.ContinuacaoNpcEspanhol,
		ContinuacaoDecisao.ContinuacaoMercanteNacionalidade, ContinuacaoDecisao.ContinuacaoMercanteAtaque,
		ContinuacaoDecisao.ContinuacaoMercanteGloriaNavegacao, ContinuacaoDecisao.ContinuacaoMercanteArma,
		ContinuacaoDecisao.ContinuacaoMercanteCarga, ContinuacaoDecisao.ContinuacaoMercanteGloriaIcones,
		ContinuacaoDecisao.ContinuacaoMercanteManterCarga,
		ContinuacaoDecisao.ContinuacaoCombateDeclaracao, ContinuacaoDecisao.ContinuacaoCombatePuas,
		ContinuacaoDecisao.ContinuacaoCombateGloriaNavegacao, ContinuacaoDecisao.ContinuacaoCombateGloriaDados,
		ContinuacaoDecisao.ContinuacaoCombateGanchos, ContinuacaoDecisao.ContinuacaoCombateEvitarImpacto,
		ContinuacaoDecisao.ContinuacaoCombateArmaEspecial, ContinuacaoDecisao.ContinuacaoCombateLocalImpacto,
		ContinuacaoDecisao.ContinuacaoCombateCascoReforcado,
		ContinuacaoDecisao.ContinuacaoCombateHabilidadeMudarLocal {

	record Nenhuma() implements ContinuacaoDecisao {
	}

	record Legada(BiConsumer<String, List<Integer>> callback) implements ContinuacaoDecisao {

		public Legada {
			Objects.requireNonNull(callback, "continuação é obrigatória");
		}
	}

	record ContinuacaoEfeitoRumor(String codigoEfeito, String jogadorId, Rumor rumor, DadosEscolhaRumor dados)
			implements ContinuacaoDecisao {

		public ContinuacaoEfeitoRumor {
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(rumor, "rumor é obrigatório");
			dados = Objects.requireNonNullElse(dados, DadosEscolhaRumor.vazios());
		}
	}

	record ContinuacaoEfeitoGloria(String codigoEfeito, String jogadorId, Gloria gloria,
			DadosEscolhaGloria dados) implements ContinuacaoDecisao {

		public ContinuacaoEfeitoGloria {
			Objects.requireNonNull(codigoEfeito, "código do efeito é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(gloria, "glória é obrigatória");
			dados = Objects.requireNonNullElse(dados, DadosEscolhaGloria.vazios());
		}
	}

	record ContinuacaoRastrearHabilidade(String jogadorId, String alvo, String alvoValidadoTipo,
			String alvoValidadoIdentificador, TestePericia testeOriginal, List<Integer> indicesSucessos)
			implements ContinuacaoDecisao {

		public ContinuacaoRastrearHabilidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
			indicesSucessos = List.copyOf(Objects.requireNonNullElse(indicesSucessos, List.of()));
		}
	}

	record ContinuacaoDonaldoCarga(String jogadorId, String rumorId) implements ContinuacaoDecisao {

		public ContinuacaoDonaldoCarga {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(rumorId, "rumor é obrigatório");
		}
	}

	record ContinuacaoGloriaRecolha(String jogadorId, List<Carta> cartas) implements ContinuacaoDecisao {

		public ContinuacaoGloriaRecolha {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			cartas = List.copyOf(Objects.requireNonNullElse(cartas, List.of()));
		}
	}

	record ContinuacaoDescarteGloria(String jogadorId) implements ContinuacaoDecisao {

		public ContinuacaoDescarteGloria {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

	record ContinuacaoMissaoEscolha(String jogadorId, String missaoAtualId, String novaMissaoId)
			implements ContinuacaoDecisao {

		public ContinuacaoMissaoEscolha {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(missaoAtualId, "missão atual é obrigatória");
			Objects.requireNonNull(novaMissaoId, "nova missão é obrigatória");
		}
	}

	record ContinuacaoRumorHabilidade(String jogadorId, boolean abandonado, boolean visitaMarques,
			boolean muitasBruxas, TestePericia testeOriginal, int custo) implements ContinuacaoDecisao {

		public ContinuacaoRumorHabilidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(testeOriginal, "teste é obrigatório");
		}
	}

	record ContinuacaoRumorEscolhaUnico(String jogadorId, Rumor atual, Rumor novo) implements ContinuacaoDecisao {

		public ContinuacaoRumorEscolhaUnico {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(atual, "rumor atual é obrigatório");
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
		}
	}

	record ContinuacaoRumorEscolhaMultiplo(String jogadorId, List<Rumor> atuais, Rumor novo)
			implements ContinuacaoDecisao {

		public ContinuacaoRumorEscolhaMultiplo {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			atuais = List.copyOf(Objects.requireNonNullElse(atuais, List.of()));
			Objects.requireNonNull(novo, "rumor novo é obrigatório");
		}
	}

	record ContinuacaoEspecialistaPagamento(String jogadorId, Carta carta) implements ContinuacaoDecisao {

		public ContinuacaoEspecialistaPagamento {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(carta, "carta é obrigatória");
		}
	}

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

	record ContinuacaoMercanteNacionalidade(String jogadorId, String zonaId, Ficha ficha, TestePericia teste)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteNacionalidade {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(zonaId, "zona é obrigatória");
			Objects.requireNonNull(ficha, "ficha é obrigatória");
			Objects.requireNonNull(teste, "teste é obrigatório");
		}
	}

	record ContinuacaoMercanteAtaque(String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteAtaque {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(zonaId, "zona é obrigatória");
			Objects.requireNonNull(ficha, "ficha é obrigatória");
			Objects.requireNonNull(nacionalidade, "nacionalidade é obrigatória");
		}
	}

	record ContinuacaoMercanteGloriaNavegacao(String jogadorId, long identidadeAtaque, List<Integer> indices)
			implements ContinuacaoDecisao {

		public ContinuacaoMercanteGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			indices = List.copyOf(Objects.requireNonNullElse(indices, List.of()));
		}
	}

	record ContinuacaoMercanteArma(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	record ContinuacaoMercanteCarga(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	record ContinuacaoMercanteGloriaIcones(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	record ContinuacaoMercanteManterCarga(long identidadeAtaque) implements ContinuacaoDecisao {
	}

	record ContinuacaoCombateDeclaracao(String declarante) implements ContinuacaoDecisao {

		public ContinuacaoCombateDeclaracao {
			Objects.requireNonNull(declarante, "declarante é obrigatório");
		}
	}

	record ContinuacaoCombatePuas(String donoId, String alvoId) implements ContinuacaoDecisao {

		public ContinuacaoCombatePuas {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(alvoId, "alvo é obrigatório");
		}
	}

	record ContinuacaoCombateGloriaNavegacao(String jogadorId) implements ContinuacaoDecisao {

		public ContinuacaoCombateGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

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

	record ContinuacaoCombateGanchos(String participante, String armaId, TestePericia original)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateGanchos {
			Objects.requireNonNull(participante, "participante é obrigatório");
			Objects.requireNonNull(armaId, "arma é obrigatória");
			Objects.requireNonNull(original, "teste é obrigatório");
		}
	}

	record ContinuacaoCombateEvitarImpacto(String participante, boolean participanteAgressor, String oponente,
			HabilidadeCapitao habilidade) implements ContinuacaoDecisao {

		public ContinuacaoCombateEvitarImpacto {
			Objects.requireNonNull(participante, "participante é obrigatório");
			Objects.requireNonNull(oponente, "oponente é obrigatório");
			Objects.requireNonNull(habilidade, "habilidade é obrigatória");
		}
	}

	record ContinuacaoCombateArmaEspecial(String donoId, String armaId, ArmasEspeciais.Tipo tipo)
			implements ContinuacaoDecisao {

		public ContinuacaoCombateArmaEspecial {
			Objects.requireNonNull(donoId, "dono é obrigatório");
			Objects.requireNonNull(armaId, "arma é obrigatória");
			Objects.requireNonNull(tipo, "tipo é obrigatório");
		}
	}

	record ContinuacaoCombateLocalImpacto(int indiceImpacto) implements ContinuacaoDecisao {

		public ContinuacaoCombateLocalImpacto {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
		}
	}

	record ContinuacaoCombateCascoReforcado(int indiceImpacto, LocalImpacto local) implements ContinuacaoDecisao {

		public ContinuacaoCombateCascoReforcado {
			if (indiceImpacto < 0) {
				throw new IllegalArgumentException("Índice de impacto inválido: " + indiceImpacto);
			}
			Objects.requireNonNull(local, "local é obrigatório");
		}
	}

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

	ContinuacaoDecisao NENHUMA = new Nenhuma();
}
