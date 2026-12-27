package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Regras de saque após combate (seções 14.1–14.3): vitória por abordagem
 * contra jogador, espólio de embarcação naval e NPC pirata.
 */
public final class Saque {

	public static final int LIMITE_MAO_GLORIA = 4;

	/** Natureza do alvo derrotado, que define as regras de espólio aplicáveis. */
	public enum TipoAlvo {
		/** Outro jogador (saque após vitória por abordagem). */
		JOGADOR,
		/** Embarcação naval (espólio limitado). */
		EMBARCACAO_NAVAL,
		/** NPC pirata (sem ouro ou carga). */
		NPC_PIRATA
	}

	/** Escolha do vencedor sobre o que transferir do alvo derrotado. */
	public record Escolha(int ouro, List<String> cargas, List<String> cartas, boolean rumor,
			List<String> armas, List<String> especialistas, boolean capturarNavio) {

		public Escolha {
			if (ouro < 0) {
				throw new IllegalArgumentException("Ouro do saque não pode ser negativo: " + ouro);
			}
			cargas = List.copyOf(cargas == null ? List.of() : cargas);
			cartas = List.copyOf(cartas == null ? List.of() : cartas);
			armas = List.copyOf(armas == null ? List.of() : armas);
			especialistas = List.copyOf(especialistas == null ? List.of() : especialistas);
		}

		/** Escolha vazia (nada saqueado). */
		public static Escolha nenhuma() {
			return new Escolha(0, List.of(), List.of(), false, List.of(), List.of(), false);
		}

		/** Escolha que apenas captura o navio (sem itens). */
		public static Escolha apenasNavio() {
			return new Escolha(0, List.of(), List.of(), false, List.of(), List.of(), true);
		}
	}

	/** Espólio disponível ao vencedor, preservado antes de descartar o derrotado. */
	public record Oportunidade(String vencedorId, String alvoId, TipoAlvo tipoAlvo, boolean porAbordagem,
			boolean navioAfundado, int ouroDisponivel, List<Carga> cargas, List<Carta> cartasGloria,
			Rumor rumor, List<String> armas, List<Especialista> especialistas, Navio navio,
			Map<LocalImpacto, Integer> danosNavio, boolean podeCapturarNavio, int impactosCarga) {

		public Oportunidade {
			Objects.requireNonNull(vencedorId, "vencedor do saque é obrigatório");
			Objects.requireNonNull(alvoId, "alvo do saque é obrigatório");
			Objects.requireNonNull(tipoAlvo, "tipo de alvo do saque é obrigatório");
			if (ouroDisponivel < 0) {
				throw new IllegalArgumentException("Ouro disponível não pode ser negativo");
			}
			cargas = List.copyOf(cargas == null ? List.of() : cargas);
			cartasGloria = List.copyOf(cartasGloria == null ? List.of() : cartasGloria);
			armas = List.copyOf(armas == null ? List.of() : armas);
			especialistas = List.copyOf(especialistas == null ? List.of() : especialistas);
			EnumMap<LocalImpacto, Integer> copiaDanos = new EnumMap<>(LocalImpacto.class);
			if (danosNavio != null) {
				for (Map.Entry<LocalImpacto, Integer> entrada : danosNavio.entrySet()) {
					if (entrada.getKey() != null && entrada.getValue() != null && entrada.getValue() > 0) {
						copiaDanos.put(entrada.getKey(), entrada.getValue());
					}
				}
			}
			danosNavio = java.util.Collections.unmodifiableMap(copiaDanos);
			if (impactosCarga < 0) {
				throw new IllegalArgumentException("Impactos em carga não podem ser negativos");
			}
		}

		/** Saque só é permitido quando a vitória foi por abordagem e o navio não afundou. */
		public boolean permiteSaque() {
			return porAbordagem && !navioAfundado;
		}

		/** Indica se há algo disponível para saquear (ouro, itens ou captura). */
		public boolean possuiItens() {
			return ouroDisponivel > 0 || !cargas.isEmpty() || !cartasGloria.isEmpty() || rumor != null
					|| !armas.isEmpty() || !especialistas.isEmpty() || podeCapturarNavio;
		}

		/** Serializa o espólio disponível (inclui atributos do navio quando houver). */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder danosJson = ObjetoJson.builder();
			for (Map.Entry<LocalImpacto, Integer> entrada : danosNavio.entrySet()) {
				danosJson.put(entrada.getKey().name().toLowerCase(java.util.Locale.ROOT),
						BigDecimal.valueOf(entrada.getValue()));
			}
			List<ValorJson> cargasJson = new ArrayList<>();
			for (Carga carga : cargas) {
				cargasJson.add(carga.paraJson());
			}
			List<String> cartasIds = cartasGloria.stream().map(Carta::id).toList();
			List<String> especialistasIds = especialistas.stream().map(Especialista::id).toList();
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("vencedor", vencedorId)
					.put("alvo", alvoId)
					.put("tipoAlvo", tipoAlvo.name())
					.put("porAbordagem", porAbordagem)
					.put("navioAfundado", navioAfundado)
					.put("ouroDisponivel", BigDecimal.valueOf(ouroDisponivel))
					.put("cargas", ListaJson.of(cargasJson.toArray(ValorJson[]::new)))
					.putStrings("cartasGloria", cartasIds)
					.put("rumor", rumor == null ? "" : rumor.id())
					.putStrings("armas", armas)
					.putStrings("especialistas", especialistasIds)
					.put("podeCapturarNavio", podeCapturarNavio)
					.put("impactosCarga", BigDecimal.valueOf(impactosCarga))
					.put("danosNavio", danosJson.build());
			if (navio != null) {
				builder.put("navio", ObjetoJson.builder()
						.put("id", navio.id())
						.put("tipo", navio.tipo().name())
						.put("rigidez", BigDecimal.valueOf(navio.rigidez()))
						.put("carga", BigDecimal.valueOf(navio.carga()))
						.put("tripulacao", BigDecimal.valueOf(navio.tripulacao()))
						.put("canhoes", BigDecimal.valueOf(navio.canhoes()))
						.put("manobrabilidade", BigDecimal.valueOf(navio.manobrabilidade()))
						.build());
			}
			return builder.build();
		}
	}

	/** Resultado aplicado do saque, com itens efetivamente transferidos. */
	public record Resultado(String vencedorId, String alvoId, TipoAlvo tipoAlvo, boolean porAbordagem,
			int ouroRecebido, List<String> cargasRecebidas, List<String> cartasRecebidas, String rumorRecebido,
			List<String> armasRecebidas, List<String> especialistasRecebidos, boolean navioCapturado,
			String navioCapturadoTipo, List<String> descartados) {

		public Resultado {
			cargasRecebidas = List.copyOf(cargasRecebidas == null ? List.of() : cargasRecebidas);
			cartasRecebidas = List.copyOf(cartasRecebidas == null ? List.of() : cartasRecebidas);
			armasRecebidas = List.copyOf(armasRecebidas == null ? List.of() : armasRecebidas);
			especialistasRecebidos = List.copyOf(especialistasRecebidos == null ? List.of()
					: especialistasRecebidos);
			descartados = List.copyOf(descartados == null ? List.of() : descartados);
		}

		/** Serializa o resultado aplicado do saque. */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("vencedor", vencedorId)
					.put("alvo", alvoId)
					.put("tipoAlvo", tipoAlvo.name())
					.put("porAbordagem", porAbordagem)
					.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
					.putStrings("cargasRecebidas", cargasRecebidas)
					.putStrings("cartasRecebidas", cartasRecebidas)
					.put("rumorRecebido", rumorRecebido == null ? "" : rumorRecebido)
					.putStrings("armasRecebidas", armasRecebidas)
					.putStrings("especialistasRecebidos", especialistasRecebidos)
					.put("navioCapturado", navioCapturado)
					.put("navioCapturadoTipo", navioCapturadoTipo == null ? "" : navioCapturadoTipo)
					.putStrings("descartados", descartados);
			return builder.build();
		}
	}

	private Saque() {
	}

	/** Afundar um navio não é vitória por abordagem para fins de saque (seção 14.1). */
	public static boolean afundarPermiteSaque() {
		return false;
	}

	/** Saque permitido apenas por vitória de abordagem com navio não afundado. */
	public static boolean saquePermitidoPorAbordagem(boolean vitoriaPorAbordagem, boolean navioAfundado) {
		return vitoriaPorAbordagem && !navioAfundado;
	}

	/** NPC pirata nunca possui ouro nem carga para saque (regra fixa). */
	public static boolean npcPirataPossuiOuroOuCarga() {
		return false;
	}
}
