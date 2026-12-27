package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Localização de dano de um impacto de canhão (seção 13.2). O dado de seis
 * faces produz números 1–4 e resultados de sucesso (cavefas): no sucesso o
 * alvo escolhe entre os cinco locais, incluindo o casco.
 */
public final class LocalizacaoDano {

	public static final int FACE_CARGA = 1;
	public static final int FACE_MASTROS = 2;
	public static final int FACE_TRIPULACAO = 3;
	public static final int FACE_CANHOES = 4;

	/**
	 * Resultado de uma rolagem de localização: ou local fixo determinado pela face
	 * numérica, ou sucesso (caveira) em que o alvo escolhe o local.
	 *
	 * @param ordem ordem do dado no tiro
	 * @param face face obtida
	 * @param local local fixo, ou {@code null} em caso de escolha do alvo
	 * @param escolhaDoAlvo {@code true} quando o alvo escolhe o local
	 */
	public record RolagemLocal(long ordem, FaceDado face, LocalImpacto local, boolean escolhaDoAlvo) {

		public RolagemLocal {
			Objects.requireNonNull(face, "face do dado é obrigatória");
			// Exatamente um dos dois: local fixo OU escolha do alvo.
			if (escolhaDoAlvo == (local != null)) {
				throw new IllegalArgumentException("Rolagem local deve ter local fixo ou escolha do alvo");
			}
		}

		/** Indica se o resultado foi sucesso (escolha do alvo). */
		public boolean sucesso() {
			return escolhaDoAlvo;
		}

		/** Serializa a rolagem de localização em JSON. */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("ordem", java.math.BigDecimal.valueOf(ordem))
					.put("face", face.name())
					.put("sucesso", escolhaDoAlvo);
			if (local != null) {
				builder.put("local", local.name());
			}
			return builder.build();
		}
	}

	private LocalizacaoDano() {
	}

	/** Mapeia o resultado numérico 1–4 do dado de localização. */
	public static LocalImpacto porValorNumerico(int valor) {
		return switch (valor) {
			case FACE_CARGA -> LocalImpacto.CARGA;
			case FACE_MASTROS -> LocalImpacto.MASTROS;
			case FACE_TRIPULACAO -> LocalImpacto.TRIPULACAO;
			case FACE_CANHOES -> LocalImpacto.CANHOES;
			default -> throw new IllegalArgumentException("Valor de localização inválido: " + valor);
		};
	}

	/** Retorna o local fixo; vazio quando a face de sucesso exige escolha do alvo. */
	public static java.util.Optional<LocalImpacto> porFace(FaceDado face) {
		Objects.requireNonNull(face, "face do dado é obrigatória");
		if (face.sucesso()) {
			return java.util.Optional.empty();
		}
		return java.util.Optional.of(porValorNumerico(face.valorNumerico()));
	}

	/** Rola a localização de um impacto como primeiro dado (ordem 1). */
	public static RolagemLocal rolar(Dado dado) {
		return rolar(dado, 1);
	}

	/**
	 * Rola a localização de um impacto na ordem informada.
	 *
	 * @param dado dado de seis faces
	 * @param ordem ordem do dado no tiro
	 * @return a rolagem com local fixo ou pendência de escolha do alvo
	 */
	public static RolagemLocal rolar(Dado dado, long ordem) {
		Objects.requireNonNull(dado, "dado é obrigatório");
		FaceDado face = dado.rolar(1).dados().get(0);
		if (face.sucesso()) {
			return new RolagemLocal(ordem, face, null, true);
		}
		return new RolagemLocal(ordem, face, porValorNumerico(face.valorNumerico()), false);
	}

	/** Todos os locais que o alvo pode escolher após um sucesso no dado de localização. */
	public static List<LocalImpacto> locaisDeEscolha() {
		return List.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS,
				LocalImpacto.TRIPULACAO, LocalImpacto.CANHOES);
	}

	/**
	 * Resolve o local efetivo da rolagem: devolve o local fixo ou, em sucesso,
	 * exige a escolha do alvo.
	 *
	 * @throws IllegalArgumentException quando a rolagem é sucesso e não há local escolhido
	 */
	public static LocalImpacto resolverEscolha(LocalImpacto escolhido, RolagemLocal rolagem) {
		Objects.requireNonNull(rolagem, "rolagem de localização é obrigatória");
		if (!rolagem.escolhaDoAlvo()) {
			return rolagem.local();
		}
		if (escolhido == null) {
			throw new IllegalArgumentException("Resultado de sucesso exige um local escolhido pelo alvo");
		}
		return escolhido;
	}

	/** Indica se o local foi destruído: exige valor inicial positivo e dano >= valor inicial. */
	public static boolean localDestruido(int valorInicial, int danoAtual) {
		return valorInicial > 0 && danoAtual >= valorInicial;
	}

	/**
	 * Destino efetivo de um impacto: local já destruído redireciona ao casco.
	 * Quando {@code impedirTransferenciaCasco} for verdadeiro (exceção das armas
	 * de corrente/estilhaços na rodada de uso), retorna {@code null}, indicando
	 * impacto perdido em vez de transferido.
	 */
	public static LocalImpacto destinoEfetivo(LocalImpacto local, boolean localDestruido,
			boolean impedirTransferenciaCasco) {
		Objects.requireNonNull(local, "local do impacto é obrigatório");
		if (local == LocalImpacto.CASCO || !localDestruido) {
			return local;
		}
		return impedirTransferenciaCasco ? null : LocalImpacto.CASCO;
	}
}
