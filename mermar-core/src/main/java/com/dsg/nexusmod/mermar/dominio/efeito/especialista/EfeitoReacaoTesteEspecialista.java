package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Capacidade de especialista reagir a um teste de perícia fora de combate
 * (ex.: Observador repetindo 1 dado em Rastrear).
 *
 * <p>A estratégia declara as perícias reagidas e quantos dados podem ser
 * repetidos; a execução da repetição permanece no orquestrador, que abre a
 * decisão tipada, aplica sobre o teste existente e recalcula o resultado sem
 * novo teste nem estado temporário.</p>
 */
public interface EfeitoReacaoTesteEspecialista extends EstrategiaEspecialista {

	/** Opção para recusar a oferta e manter o resultado do teste. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Prefixo da opção de repetir um dado do teste de Rastrear. */
	String OPCAO_REPETIR_DADO = "ESPECIALISTA_RASTREAR";

	/**
	 * Perícias cujos testes podem receber a reação do especialista.
	 *
	 * @return conjunto imutável de perícias
	 */
	Set<Pericia> periciasReagidas();

	/**
	 * Quantidade de dados que a reação permite repetir por teste.
	 *
	 * @param contexto    operações de especialista no agregado
	 * @param jogadorId   jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return quantidade de dados repetidos (0 quando indisponível)
	 */
	int dadosRepetidos(ContextoEspecialista contexto, String jogadorId, Especialista especialista);

	/**
	 * Rótulo curto do especialista exibido nas opções, descrições e mensagens.
	 *
	 * @return rótulo legível do especialista
	 */
	default String rotuloReacao() {
		return "Especialista";
	}

	/**
	 * Monta a opção identificando o especialista e o índice do dado a repetir.
	 *
	 * @param rotulo rótulo legível do especialista
	 * @param indice índice do dado no teste
	 * @return opção serializável
	 */
	static String opcaoRepetirDado(String rotulo, int indice) {
		return OPCAO_REPETIR_DADO + "@" + (rotulo == null ? "" : rotulo.trim()) + "@" + indice;
	}

	/**
	 * Indica se a opção corresponde a repetir um dado pelo especialista.
	 *
	 * @param opcao opção recebida
	 * @return {@code true} quando é uma opção de repetição de dado
	 */
	static boolean ehOpcaoRepetirDado(String opcao) {
		return opcao != null && opcao.trim().startsWith(OPCAO_REPETIR_DADO + "@");
	}

	/**
	 * Extrai o rótulo do especialista incluído na opção de repetição.
	 *
	 * @param opcao opção recebida
	 * @return rótulo legível, ou string vazia quando ausente
	 */
	static String rotuloOpcaoRepetirDado(String opcao) {
		if (!ehOpcaoRepetirDado(opcao)) {
			return "";
		}
		String limpa = opcao.trim();
		String[] partes = limpa.split("@", -1);
		return partes.length >= 2 ? partes[1].trim() : "";
	}

	/**
	 * Extrai o índice do dado da opção de repetição.
	 *
	 * @param opcao opção recebida
	 * @return índice do dado, ou {@code -1} quando inválido
	 */
	static int indiceOpcaoRepetirDado(String opcao) {
		if (!ehOpcaoRepetirDado(opcao)) {
			return -1;
		}
		String limpa = opcao.trim();
		int corte = limpa.lastIndexOf('@');
		if (corte < 0 || corte >= limpa.length() - 1) {
			return -1;
		}
		try {
			return Integer.parseInt(limpa.substring(corte + 1).trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/**
	 * Monta a descrição legível da oferta com a rolagem atual do teste.
	 *
	 * @param teste teste que disparou a reação
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(TestePericia teste) {
		String pericia = nomePericia(teste == null ? null : teste.pericia());
		int sucessos = teste == null ? 0 : teste.sucessos();
		String resultado = teste != null && teste.sucesso() ? "SUCESSO" : "FALHA";
		int dados = teste == null ? 0 : teste.quantidadeDados();
		return rotuloReacao() + ": repetir 1 dado do teste de " + pericia + " (rolagem: "
				+ descreverDados(teste) + "; " + sucessos + " sucesso(s), resultado " + resultado
				+ "). Escolha \"Repetir 1 dado (" + rotuloReacao() + ")\" e o dado a repetir ("
				+ dados + " dado(s) no teste; 1 dado por teste); o teste existente é recalculado. "
				+ "Recuse para manter o resultado atual.";
	}

	/**
	 * Monta o detalhe legível da repetição aplicada ao teste existente.
	 *
	 * @param original teste original
	 * @param repetido teste com o dado repetido
	 * @param indice   índice do dado repetido
	 * @return detalhe para evento e mensagem privada
	 */
	default String detalheReacao(TestePericia original, TestePericia repetido, int indice) {
		FaceDado antes = faceNoIndice(original, indice);
		FaceDado depois = faceNoIndice(repetido, indice);
		String resultadoAntes = original != null && original.sucesso() ? "SUCESSO" : "FALHA";
		String resultadoDepois = repetido != null && repetido.sucesso() ? "SUCESSO" : "FALHA";
		int sucessosAntes = original == null ? 0 : original.sucessos();
		int sucessosDepois = repetido == null ? 0 : repetido.sucessos();
		String pericia = nomePericia(original == null ? null : original.pericia());
		return rotuloReacao() + ": repetiu 1 dado do teste de " + pericia + " — dado " + (indice + 1)
				+ " (" + rotuloFace(antes) + " → " + rotuloFace(depois) + "); " + sucessosAntes + "→"
				+ sucessosDepois + " sucesso(s); resultado " + resultadoAntes + " → " + resultadoDepois
				+ "; rolagem [" + descreverDados(repetido) + "]";
	}

	private static String nomePericia(Pericia pericia) {
		if (pericia == null) {
			return "perícia";
		}
		return switch (pericia) {
			case RASTREAR -> "Rastrear";
			case NAVEGACAO -> "Navegação";
			case LIDERANCA -> "Liderança";
			case INFLUENCIA -> "Influência";
		};
	}

	private static FaceDado faceNoIndice(TestePericia teste, int indice) {
		if (teste == null || indice < 0 || indice >= teste.rolagem().dados().size()) {
			return null;
		}
		return teste.rolagem().dados().get(indice);
	}

	private static String descreverDados(TestePericia teste) {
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
		if (face == null) {
			return "sem dado";
		}
		return face.sucesso() ? "caveira" : String.valueOf(face.valorNumerico());
	}
}
