package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.RegrasRumor;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCompraRumorGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code INTERROGAR} (CARTA-GLORIA-49).
 *
 * <p>Imediatamente após vencer um combate de tripulação ou ataque mercante,
 * ou ao ser adquirida, a carta permite comprar um rumor (custo normal de
 * {@value RegrasRumor#CUSTO_RUMOR} ouro). Se o jogador ainda não tiver rumor
 * secreto, o novo rumor é adicionado; se já tiver, a escolha entre o atual e o
 * novo é aberta e o não conservado é descartado. Ruídos especiais com
 * {@code permiteOutroRumor} (ex.: Navio fantasma) ficam visíveis sem ocupar o
 * limite. O uso direto fora da janela é rejeitado. Estratégia sem estado.</p>
 */
public enum Interrogar implements EfeitoGloria, EfeitoPosBatalha, EfeitoCompraRumorGloria {
	INSTANCIA;

	@Override
	public Set<Momento> momentosDisponiveis() {
		return Set.of(Momento.APOS_COMBATE_TRIPULACAO, Momento.APOS_ATAQUE_MERCANTE,
				Momento.AO_RECEBER_CARTA);
	}

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida na janela após vencer
	 * combate de tripulação/ataque mercante ou ao ser adquirida.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada após vencer combate de tripulação ou ataque mercante, "
						+ "ou ao ser adquirida");
	}

	@Override
	public int custoCompra(Gloria gloria) {
		return RegrasRumor.CUSTO_RUMOR;
	}

	@Override
	public Impedimento impedimento(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		if (!contexto.possuiPreparacao()) {
			return new Impedimento(RegraJogoException.COMANDO_INVALIDO,
					nomeCarta(gloria) + " exige preparação com baralho de rumor");
		}
		if (contexto.cartasRestantes(TipoCarta.RUMOR) <= 0) {
			return new Impedimento(RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Baralho de rumores esgotado");
		}
		int custo = custoCompra(gloria);
		int ouro = contexto.ouroDe(jogadorId);
		if (ouro < custo) {
			return new Impedimento(RegraJogoException.OURO_INSUFICIENTE,
					"Ouro insuficiente para " + nomeCarta(gloria) + ": custo " + custo + ", disponível "
							+ ouro);
		}
		int limite = contexto.limiteRumores(jogadorId);
		if (limite <= 0) {
			return new Impedimento(RegraJogoException.DECISAO_INVALIDA,
					"Limite de rumores inválido: " + limite);
		}
		return null;
	}

	@Override
	public CompraRumor comprar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		Impedimento impedimento = impedimento(contexto, jogadorId, gloria);
		if (impedimento != null) {
			throw new RegraJogoException(impedimento.codigo(), impedimento.mensagem());
		}
		int custo = custoCompra(gloria);
		if (custo > 0) {
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) - custo);
		}
		Optional<Carta> comprada = contexto.comprarCarta(TipoCarta.RUMOR);
		if (comprada.isEmpty()) {
			throw new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Baralho de rumores esgotado");
		}
		Rumor novo = new Rumor(comprada.get());
		if (novo.permiteOutroRumor()) {
			contexto.adicionarRumorVisivel(jogadorId, novo);
			return new CompraRumor(novo, List.of(), 0, false, false,
					nomeCarta(gloria) + ": rumor especial '" + nomeRumor(novo) + "' mantido visível por "
							+ custo + " ouro(s)");
		}
		List<Rumor> atuais = contexto.rumoresSecretos(jogadorId);
		int limite = contexto.limiteRumores(jogadorId);
		if (atuais.size() < limite) {
			contexto.adicionarRumorSecreto(jogadorId, novo);
			return new CompraRumor(novo, atuais, limite, false, false,
					nomeCarta(gloria) + ": rumor '" + nomeRumor(novo) + "' obtido por " + custo
							+ " ouro(s)");
		}
		boolean conservar = limite <= 1;
		return new CompraRumor(novo, atuais, limite, true, conservar,
				descricaoEscolha(atuais, novo, limite, conservar));
	}

	@Override
	public String resolverEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			List<Rumor> atuais, Rumor novo, boolean conservarEscolhido, String opcao) {
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		List<Rumor> atuaisCopia = atuais == null ? List.of() : atuais;
		if (conservarEscolhido) {
			Rumor escolhido = atuaisCopia.stream().filter(rumor -> rumor.id().equals(opcaoNormalizada))
					.findFirst().orElse(novo.id().equals(opcaoNormalizada) ? novo : null);
			if (escolhido == null) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Rumor inválido para conservar: " + opcaoNormalizada);
			}
			for (Rumor atual : atuaisCopia) {
				contexto.removerRumorSecreto(jogadorId, atual.id());
				if (!atual.id().equals(escolhido.id())) {
					contexto.descartarCartaRumor(atual.carta());
				}
			}
			if (novo.id().equals(escolhido.id())) {
				contexto.adicionarRumorSecreto(jogadorId, novo);
			} else {
				contexto.adicionarRumorSecreto(jogadorId, escolhido);
				contexto.descartarCartaRumor(novo.carta());
			}
			return nomeCarta(gloria) + ": rumor '" + nomeRumor(escolhido) + "' conservado";
		}
		Rumor descartado;
		if (novo.id().equals(opcaoNormalizada)) {
			descartado = novo;
		} else {
			descartado = atuaisCopia.stream().filter(rumor -> rumor.id().equals(opcaoNormalizada))
					.findFirst().orElse(null);
			if (descartado == null) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Rumor inválido para descartar: " + opcaoNormalizada);
			}
			contexto.removerRumorSecreto(jogadorId, descartado.id());
		}
		contexto.descartarCartaRumor(descartado.carta());
		if (!novo.id().equals(descartado.id())) {
			contexto.adicionarRumorSecreto(jogadorId, novo);
		}
		return nomeCarta(gloria) + ": rumor '" + nomeRumor(descartado) + "' descartado";
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		int custo = custoCompra(gloria);
		int limite = contexto.limiteRumores(jogadorId);
		List<Rumor> atuais = contexto.rumoresSecretos(jogadorId);
		StringBuilder texto = new StringBuilder(nomeCarta(gloria))
				.append(": comprar um rumor? Custo: ").append(custo).append(" ouro(s);")
				.append(" Limite de rumores: ").append(limite).append('.');
		if (atuais.isEmpty()) {
			texto.append(" Você não possui rumor atual.");
		} else {
			List<String> nomes = new ArrayList<>();
			for (Rumor rumor : atuais) {
				nomes.add("'" + nomeRumor(rumor) + "'");
			}
			texto.append(" Rumor atual: ").append(String.join(", ", nomes))
					.append("; ao comprar, você escolherá qual conservar.");
		}
		texto.append(" A carta será consumida ao confirmar.");
		return texto.toString();
	}

	@Override
	public String descricaoEscolha(List<Rumor> atuais, Rumor novo, int limite, boolean conservarEscolhido) {
		List<Rumor> atuaisCopia = atuais == null ? List.of() : atuais;
		if (conservarEscolhido) {
			String atualNome = atuaisCopia.isEmpty() ? "" : nomeRumor(atuaisCopia.get(0));
			return nomeCartaPadrao() + ": escolher qual rumor conservar (o não escolhido é descartado)."
					+ " Rumor atual: '" + atualNome + "'. Novo rumor: '" + nomeRumor(novo) + "'.";
		}
		List<String> nomes = new ArrayList<>();
		for (Rumor rumor : atuaisCopia) {
			nomes.add("'" + nomeRumor(rumor) + "'");
		}
		return nomeCartaPadrao() + ": limite de " + limite
				+ " rumor(es) atingido — escolher qual descartar. Atuais: " + String.join(", ", nomes)
				+ ". Novo rumor: '" + nomeRumor(novo) + "'.";
	}

	private static String nomeCarta(Gloria gloria) {
		String nome = gloria == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? nomeCartaPadrao() : nome.trim();
	}

	private static String nomeCartaPadrao() {
		return "Interrogar";
	}

	private static String nomeRumor(Rumor rumor) {
		String nome = rumor == null ? "" : rumor.detalhes().nome();
		return nome == null || nome.isBlank() ? (rumor == null ? "" : rumor.id()) : nome.trim();
	}
}
