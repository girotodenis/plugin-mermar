package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.FichaMercador;
import com.dsg.nexusmod.mermar.dominio.FichaRecompensa;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Projeta o snapshot público do tabuleiro preservando chaves e ordem do JSON.
 * Fichas ocultas (demandas, modificações e nacionalidade de mercadores) são
 * expostas apenas como {@code viradaParaBaixo}/{@code revelada} até o domínio
 * revelá-las. Aliases históricos de chaves são mantidos: {@code trilhaMercadores}
 * e {@code mercadoresPorZona} apontam para o mesmo array, e {@code mapaPlaceholder}
 * espelha {@code placeholder}.
 */
public final class ProjecaoTabuleiro {

	/**
	 * Monta o documento público do tabuleiro a partir do acesso somente-leitura.
	 *
	 * @param acesso visão autorizada do tabuleiro
	 * @return objeto JSON com zonas, portos, trilhas, mercadores, missões e reservas
	 * @throws NullPointerException se {@code acesso} for {@code null}
	 */
	public ObjetoJson tabuleiroPublico(Tabuleiro.AcessoVisao acesso) {
		Objects.requireNonNull(acesso, "acesso à visão do tabuleiro é obrigatório");
		List<ZonaMaritima> zonas = acesso.zonas();
		List<ValorJson> zonasJson = new ArrayList<>(zonas.size());
		for (ZonaMaritima zona : zonas) {
			ZonaMapa zonaCatalogo = acesso.mapaCatalogo().zona(zona.id()).orElse(null);
			ObjetoJson.Builder zonaJson = ObjetoJson.builder()
					.put("id", zona.id())
					.put("nome", zona.nome())
					.putStrings("adjacentes", zona.adjacentes())
					.put("possuiPorto", zona.possuiPorto())
					.put("nacionalidade", acesso.nacaoDaZona(zona.id()).name())
					.put("placeholder", zona.placeholder());
			if (zonaCatalogo != null) {
				if (zonaCatalogo.possuiLayout()) {
					zonaJson.put("x", BigDecimal.valueOf(zonaCatalogo.posicaoX()))
							.put("y", BigDecimal.valueOf(zonaCatalogo.posicaoY()));
				}
				if (zonaCatalogo.possuiLayoutPorto()) {
					zonaJson.put("portoX", BigDecimal.valueOf(zonaCatalogo.portoX()))
							.put("portoY", BigDecimal.valueOf(zonaCatalogo.portoY()));
				}
				zonaJson.put("transparencia", BigDecimal.valueOf(zonaCatalogo.transparencia()))
						.put("efeitoLocal", zonaCatalogo.efeitoLocal())
						.put("efeitoConfirmado", zonaCatalogo.efeitoConfirmado());
			}
			zonasJson.add(zonaJson.build());
		}

		List<Porto> portos = acesso.portos();
		List<ValorJson> portosJson = new ArrayList<>(portos.size());
		for (Porto porto : portos) {
			boolean demandaRevelada = acesso.demandaRevelada(porto.id());
			boolean modificacaoRevelada = acesso.modificacaoRevelada(porto.id());
			ObjetoJson.Builder portoJson = ObjetoJson.builder()
					.put("id", porto.id())
					.put("nome", porto.nome())
					.put("zona", porto.zonaId())
					.put("nacionalidade", porto.nacao().name())
					.put("nacao", porto.nacao().name())
					.put("placeholder", porto.placeholder())
					.put("demanda", fichaOcultaOuRevelada(porto.demanda(), demandaRevelada,
							acesso.mercadoriaDaDemanda(porto.demanda())))
					.put("modificacao", modificacaoOcultaOuRevelada(porto, modificacaoRevelada));
			portosJson.add(portoJson.build());
		}

		Map<String, Ficha> mercadorPorZona = acesso.mercadorPorZona();
		List<ValorJson> mercadoresJson = new ArrayList<>(zonas.size());
		for (ZonaMaritima zona : zonas) {
			Ficha ficha = mercadorPorZona.get(zona.id());
			boolean mercadorPlaceholder = ficha == null || ficha.placeholder() || !ficha.nacionalidadeConhecida();
			Nacao nacionalidadeRevelada = acesso.nacionalidadeMercadorRevelada(zona.id());
			boolean revelado = ficha != null && nacionalidadeRevelada != null;
			ObjetoJson.Builder mercadorJson = ObjetoJson.builder()
					.put("zona", zona.id())
					.put("presente", ficha != null)
					.put("viradaParaBaixo", !revelado)
					.put("revelada", revelado)
					.put("placeholder", mercadorPlaceholder)
					.put("provisoriaAplicavel",
							FichaMercador.efeitoProvisorioAplicavel(ficha, acesso.nacaoDaZona(zona.id())));
			if (revelado) {
				mercadorJson.put("id", ficha.id())
						.put("nacionalidade", nacionalidadeRevelada.name());
			}
			mercadoresJson.add(mercadorJson.build());
		}

		Map<String, Tabuleiro.CenaMercador> cenasMercador = acesso.cenasMercador();
		List<ValorJson> desfechosMercadorJson = new ArrayList<>();
		for (ZonaMaritima zona : zonas) {
			Tabuleiro.CenaMercador cena = cenasMercador.get(zona.id());
			if (cena == null) {
				continue;
			}
			desfechosMercadorJson.add(ObjetoJson.builder()
					.put("zona", zona.id())
					.put("tipo", cena.tipo().name())
					.put("fichaId", cena.fichaId())
					.put("nacionalidade", cena.nacionalidade().name())
					.put("rodadaCriacao", BigDecimal.valueOf(cena.rodadaCriacao()))
					.put("rodadaExpiracao", BigDecimal.valueOf(cena.rodadaCriacao() + 2L))
					.build());
		}

		List<Tabuleiro.MercadorTrilha> mercadoresNaTrilha = acesso.mercadoresNaTrilha();
		List<ValorJson> mercadoresNaTrilhaJson = new ArrayList<>(mercadoresNaTrilha.size());
		for (Tabuleiro.MercadorTrilha entrada : mercadoresNaTrilha) {
			Ficha ficha = entrada.ficha();
			mercadoresNaTrilhaJson.add(ObjetoJson.builder()
					.put("id", ficha.id())
					.put("nacionalidade", entrada.nacionalidadeRevelada().name())
					.put("placeholder", ficha.placeholder())
					.build());
		}

		List<Carta> missoesReveladas = acesso.missoesReveladas();
		List<ValorJson> missoesJson = new ArrayList<>(missoesReveladas.size());
		for (Carta missao : missoesReveladas) {
			missoesJson.add(cartaJson(missao));
		}

		Map<String, Integer> gloriaPorJogador = acesso.gloriaPorJogador();
		ObjetoJson.Builder gloriaValores = ObjetoJson.builder();
		ObjetoJson.Builder recompensasPorJogadorJson = ObjetoJson.builder();
		for (String jogador : gloriaPorJogador.keySet()) {
			gloriaValores.put(jogador, BigDecimal.valueOf(gloriaPorJogador.get(jogador)));
			List<String> linhasRecompensa = new ArrayList<>();
			for (Map.Entry<Nacao, Integer> entrada : acesso.recompensasDe(jogador).entrySet()) {
				if (entrada.getValue() != null && entrada.getValue() > 0) {
					linhasRecompensa.add(entrada.getKey().name() + "=" + entrada.getValue());
				}
			}
			recompensasPorJogadorJson.putStrings(jogador, linhasRecompensa);
		}

		Map<String, Integer> reservas = acesso.reservas();
		ObjetoJson.Builder reservasJson = ObjetoJson.builder();
		for (Map.Entry<String, Integer> entrada : reservas.entrySet()) {
			reservasJson.put(entrada.getKey(), BigDecimal.valueOf(entrada.getValue()));
		}

		ListaJson mercadoresArray = ListaJson.of(mercadoresJson.toArray(ValorJson[]::new));
		return ObjetoJson.builder()
				.put("mapaPlaceholder", acesso.placeholder())
				.put("placeholder", acesso.placeholder())
				.put("avisoMapa", acesso.avisoMapa())
				.put("zonas", ListaJson.of(zonasJson.toArray(ValorJson[]::new)))
				.put("portos", ListaJson.of(portosJson.toArray(ValorJson[]::new)))
				.put("gloriaPublica", gloriaValores.build())
				.put("trilhaGloria", ObjetoJson.builder()
						.put("meta", BigDecimal.valueOf(Tabuleiro.META_GLORIA_PADRAO))
						.put("valores", gloriaValores.build())
						.put("placeholder", false)
						.build())
				.put("trilhaRecompensas", trilhaRecompensasJson(acesso, recompensasPorJogadorJson.build(),
						reservas))
				// Ambos os nomes são aliases do mesmo array (compatibilidade de consumidores).
				.put("trilhaMercadores", mercadoresArray)
				.put("mercadoresPorZona", mercadoresArray)
				.put("fichasNaTrilhaMercadores", BigDecimal.valueOf(mercadoresNaTrilha.size()))
				.put("mercadoresNaTrilha", ListaJson.of(mercadoresNaTrilhaJson.toArray(ValorJson[]::new)))
				.put("desfechosMercador",
						ListaJson.of(desfechosMercadorJson.toArray(ValorJson[]::new)))
				.put("missoesReveladas", ListaJson.of(missoesJson.toArray(ValorJson[]::new)))
				.put("reservas", reservasJson.build())
				.build();
	}

	private ObjetoJson trilhaRecompensasJson(Tabuleiro.AcessoVisao acesso, ObjetoJson porJogador,
			Map<String, Integer> reservas) {
		// Enquanto as fichas oficiais forem placeholder, expõe aviso/motivo em vez de fichas brutas.
		boolean placeholder = acesso.trilhaRecompensasPlaceholder();
		List<Ficha> fichasRecompensa = acesso.fichasRecompensa();
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("placeholder", placeholder)
				.put("implementado", true)
				.put("maximoPorNacao", BigDecimal.valueOf(5))
				.put("fichasOficiais", BigDecimal.valueOf(reservas.getOrDefault("recompensas", 0)))
				.put("porJogador", porJogador);
		if (placeholder) {
			builder.put("aviso", "Mecânica de recompensa implementada; fichas oficiais de valores/posições "
					+ "pendentes de confirmação (seção 19)");
			builder.put("motivoPlaceholder", motivoRecompensasPendentes(fichasRecompensa));
			return builder.build();
		}
		List<ValorJson> fichasJson = new ArrayList<>(fichasRecompensa.size());
		for (Ficha ficha : fichasRecompensa) {
			ObjetoJson.Builder fichaJson = ObjetoJson.builder()
					.put("id", ficha.id())
					.put("descricao", ficha.descricao())
					.put("placeholder", ficha.placeholder());
			FichaRecompensa.nacao(ficha)
					.filter(nacao -> nacao != Nacao.DESCONHECIDA)
					.ifPresent(nacao -> fichaJson.put("nacionalidade", nacao.name()));
			if (!ficha.posicao().isEmpty()) {
				fichaJson.put("posicao", ficha.posicao());
			}
			if (ficha.valor() != null) {
				fichaJson.put("valor", BigDecimal.valueOf(ficha.valor()));
			}
			fichasJson.add(fichaJson.build());
		}
		builder.put("fichas", ListaJson.of(fichasJson.toArray(ValorJson[]::new)));
		return builder.build();
	}

	private static String motivoRecompensasPendentes(List<Ficha> fichasRecompensa) {
		if (fichasRecompensa.isEmpty()) {
			return "nenhuma ficha de recompensa no catálogo";
		}
		List<String> pendentes = new ArrayList<>();
		for (Ficha ficha : fichasRecompensa) {
			List<String> faltantes = FichaRecompensa.dadosFaltantes(ficha);
			if (!faltantes.isEmpty()) {
				pendentes.add(ficha.id() + " (" + String.join(", ", faltantes) + ")");
			}
		}
		return "fichas sem dados mínimos: " + String.join("; ", pendentes);
	}

	private static ObjetoJson fichaOcultaOuRevelada(Ficha ficha, boolean revelada, String mercadoria) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("viradaParaBaixo", !revelada)
				.put("revelada", revelada);
		if (revelada && ficha != null) {
			builder.put("id", ficha.id())
					.put("tipo", ficha.tipo().name())
					.put("descricao", ficha.descricao())
					.put("mercadoria", mercadoria == null ? "" : mercadoria)
					.put("placeholder", ficha.placeholder());
		}
		return builder.build();
	}

	private static ObjetoJson modificacaoOcultaOuRevelada(Porto porto, boolean revelada) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("viradaParaBaixo", !revelada)
				.put("revelada", revelada);
		if (revelada) {
			Carta carta = porto.modificacao();
			if (carta != null) {
				builder.put("id", carta.id())
						.put("tipo", carta.tipo().name())
						.put("texto", carta.texto())
						.put("efeitoResolvido", carta.efeitoResolvido())
						.put("placeholder", carta.placeholder())
						.put("provisorio", carta.placeholder());
				String nome = carta.detalhes().nome();
				if (nome.isBlank() && porto.tipoModificacao() != null) {
					nome = porto.tipoModificacao().rotulo();
				}
				if (!nome.isBlank()) {
					builder.put("nome", nome);
				}
			}
			if (porto.tipoModificacao() != null) {
				builder.put("modificacao", porto.tipoModificacao().name())
						.put("rotulo", porto.tipoModificacao().rotulo())
						.put("efeito", porto.tipoModificacao().efeito());
			}
		}
		return builder.build();
	}

	private static ObjetoJson cartaJson(Carta carta) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", carta.id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("efeitoResolvido", carta.efeitoResolvido())
				.put("placeholder", carta.placeholder());
		if (carta.detalhes().temDados()) {
			builder.put("detalhes", carta.detalhes().paraJson());
		}
		return builder.build();
	}
}
