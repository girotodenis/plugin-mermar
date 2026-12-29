package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code ACABAR_COM_O_RUM} (CARTA-GLORIA-44).
 *
 * <p>Reage a um teste de Liderança ou Influência fora de combate que falhou:
 * o dono da carta pode transformar o teste existente em sucesso, sem nova
 * rolagem. Ao converter, a carta é descartada; quando o jogador possui carga
 * de RUM, pode descartá-la para manter a carta na mão. O uso direto fora da
 * janela de falha em teste é rejeitado. Estratégia sem estado: a reação é
 * declarada por {@link EfeitoReacaoTeste} e orquestrada pelo fluxo de testes
 * fora de combate.</p>
 */
public enum AcabarComORum implements EfeitoGloria, EfeitoReacaoTeste {
	INSTANCIA;

	/** Opção para converter o teste descartando 1 carga de RUM e manter a carta na mão. */
	public static final String OPCAO_USAR_MANTER_CARTA = "USAR_MANTER_CARTA";

	private static final String NOME_CARTA_PADRAO = "Acabar com o rum";
	private static final String MERCADORIA_RUM = "RUM";

	@Override
	public Set<Pericia> periciasReagidas() {
		return Set.of(Pericia.LIDERANCA, Pericia.INFLUENCIA);
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	@Override
	public List<String> opcoesReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste) {
		if (cargaRum(contexto, jogadorId) != null) {
			return List.of(OPCAO_NAO_USAR, OPCAO_USAR, OPCAO_USAR_MANTER_CARTA);
		}
		return List.of(OPCAO_NAO_USAR, OPCAO_USAR);
	}

	@Override
	public String descricaoOferta(Gloria gloria, TestePericia teste) {
		return descricaoOferta(gloria, teste, false);
	}

	@Override
	public String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste) {
		return descricaoOferta(gloria, teste, cargaRum(contexto, jogadorId) != null);
	}

	private String descricaoOferta(Gloria gloria, TestePericia teste, boolean possuiRum) {
		String nome = nomeCarta(gloria);
		if (teste == null) {
			return nome + ": falhou um teste de Liderança ou Influência fora de combate. "
					+ "Confirmar transforma o teste em sucesso; recusar mantém a carta e a falha.";
		}
		String pericia = nomePericia(teste.pericia());
		StringBuilder texto = new StringBuilder();
		texto.append(nome).append(": o teste de ").append(pericia).append(" falhou (rolagem: ")
				.append(descreverRolagem(teste)).append("; ").append(teste.sucessos())
				.append(" sucesso(s), resultado FALHA). Usar a carta transforma o teste existente em SUCESSO ")
				.append("(1 sucesso) sem nova rolagem. ");
		if (possuiRum) {
			texto.append("Você possui carga de RUM: escolher \"Descartar carga de RUM e manter a carta\" ")
					.append("descarta 1 carga de RUM e mantém a carta na mão; escolher \"Usar carta\" ")
					.append("descarta a carta. ");
		} else {
			texto.append("Sem carga de RUM, converter descarta a carta; se possuir carga de RUM, ")
					.append("descartá-la mantém a carta na mão. ");
		}
		texto.append("Recusar mantém a carta e a falha original.");
		return texto.toString();
	}

	/**
	 * Converte o teste falho de Liderança/Influência em sucesso, sem nova
	 * rolagem. Na opção de descarte de RUM, remove uma carga de RUM para manter
	 * a carta na mão; nas demais opções, a carta será descartada pelo fluxo.
	 */
	@Override
	public Reacao aplicarReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia original) {
		return aplicarReacao(contexto, jogadorId, gloria, original, OPCAO_USAR);
	}

	@Override
	public Reacao aplicarReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia original, String opcao) {
		String escolha = opcao == null ? "" : opcao.trim();
		if (!OPCAO_USAR.equals(escolha) && !OPCAO_USAR_MANTER_CARTA.equals(escolha)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nomeCarta(gloria) + ": " + escolha);
		}
		if (original == null || original.sucesso()) {
			return new Reacao(original, "", false, "");
		}
		TestePericia convertido = converterEmUmSucesso(original);
		String detalheBase = detalheConversao(gloria, original, convertido);
		if (OPCAO_USAR_MANTER_CARTA.equals(escolha)) {
			Carga rum = cargaRum(contexto, jogadorId);
			if (rum == null) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						nomeCarta(gloria) + ": não há carga de RUM para descartar");
			}
			List<Carga> atuais = contexto.cargaDe(jogadorId);
			List<Carga> restantes = new ArrayList<>(atuais == null ? List.of() : atuais);
			restantes.removeIf(carga -> carga.id().equals(rum.id()));
			contexto.definirCarga(jogadorId, restantes);
			contexto.descartarCartaCarga(contexto.cartaCargaPorId(rum.id()));
			return new Reacao(convertido,
					detalheBase + "; descartou 1 carga de RUM para manter a carta na mão",
					true, rum.id());
		}
		return new Reacao(convertido, detalheBase, false, "");
	}

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida reativamente quando um
	 * teste de Liderança ou Influência fora de combate falha.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria)
						+ " só pode ser usada depois de falhar em um teste de Liderança ou Influência fora de combate");
	}

	private static Carga cargaRum(ContextoEfeitoGloria contexto, String jogadorId) {
		if (contexto == null || jogadorId == null) {
			return null;
		}
		List<Carga> cargas = contexto.cargaDe(jogadorId);
		if (cargas == null) {
			return null;
		}
		return cargas.stream()
				.filter(carga -> MERCADORIA_RUM.equalsIgnoreCase(carga.mercadoria()))
				.findFirst()
				.orElse(null);
	}

	private static TestePericia converterEmUmSucesso(TestePericia original) {
		if (original == null || original.sucesso()) {
			return original;
		}
		List<FaceDado> faces = new ArrayList<>(original.rolagem().dados());
		if (faces.isEmpty()) {
			faces.add(FaceDado.SUCESSO_1);
		} else {
			faces.set(0, FaceDado.SUCESSO_1);
		}
		return new TestePericia(original.id(), original.jogadorId(), original.pericia(), original.valorPericia(),
				original.modificadores(), original.criterio(), original.contexto(), faces.size(),
				new Rolagem(faces));
	}

	private String detalheConversao(Gloria gloria, TestePericia original, TestePericia convertido) {
		FaceDado antes = original.rolagem().dados().isEmpty() ? null : original.rolagem().dados().get(0);
		FaceDado depois = convertido.rolagem().dados().isEmpty() ? null : convertido.rolagem().dados().get(0);
		String dado = "dado 1 (" + (antes == null ? "sem dado" : rotuloFace(antes)) + " → "
				+ (depois == null ? "sem dado" : rotuloFace(depois)) + ")";
		return nomeCarta(gloria) + ": considerou a rolagem com 1 sucesso (" + dado + "); teste de "
				+ nomePericia(original.pericia()) + " convertido de FALHA para SUCESSO";
	}

	private static String descreverRolagem(TestePericia teste) {
		if (teste == null || teste.quantidadeDados() == 0) {
			return "sem dados";
		}
		List<String> faces = new ArrayList<>();
		for (FaceDado face : teste.rolagem().dados()) {
			faces.add(rotuloFace(face));
		}
		return String.join(", ", faces);
	}

	private static String rotuloFace(FaceDado face) {
		return face.sucesso() ? "caveira" : String.valueOf(face.valorNumerico());
	}

	private static String nomePericia(Pericia pericia) {
		if (pericia == null) {
			return "perícia";
		}
		return switch (pericia) {
			case LIDERANCA -> "Liderança";
			case INFLUENCIA -> "Influência";
			case NAVEGACAO -> "Navegação";
			case RASTREAR -> "Rastrear";
		};
	}
}
