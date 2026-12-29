package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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
 * Carta GLÓRIA {@code EXPLORACAO_HABIL} (CARTA-GLORIA-06 e 47).
 *
 * <p>Reage a um teste de Rastrear que falhou: o dono da carta pode considerar
 * que a rolagem teve 1 sucesso, sem nova rolagem. Ao confirmar, a carta é
 * consumida e o rastreio segue o caminho de sucesso do alvo (NPC, jogador ou
 * mercador). O uso direto fora da janela de falha em Rastrear é rejeitado.
 * Estratégia sem estado: a reação é declarada por {@link EfeitoReacaoTeste} e
 * orquestrada pelo fluxo de Rastrear.</p>
 */
public enum ExploracaoHabil implements EfeitoGloria, EfeitoReacaoTeste {
	INSTANCIA;

	private static final String NOME_CARTA_PADRAO = "Exploração hábil";

	@Override
	public Set<Pericia> periciasReagidas() {
		return Set.of(Pericia.RASTREAR);
	}

	@Override
	public String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	/**
	 * Monta a descrição da decisão com a rolagem atual, o resultado de falha e a
	 * prévia de sucesso após usar a carta.
	 */
	@Override
	public String descricaoOferta(Gloria gloria, TestePericia teste) {
		return nomeCarta(gloria) + ": o teste de Rastrear falhou (rolagem: " + descreverRolagem(teste)
				+ "; " + teste.sucessos() + " sucesso(s), resultado FALHA). Usar a carta considera a rolagem "
				+ "com 1 sucesso (resultado SUCESSO) e segue o encontro. Confirme para transformar a falha "
				+ "em sucesso e consumir a carta; recuse para manter a carta e a falha.";
	}

	/**
	 * Converte o teste de Rastrear falho considerando um sucesso, sem nova
	 * rolagem: o primeiro dado passa a ser uma face de sucesso (ou um dado de
	 * sucesso é acrescentado quando o teste não tinha dados).
	 */
	@Override
	public Reacao aplicarReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia original) {
		TestePericia convertido = converterEmUmSucesso(original);
		return new Reacao(convertido, detalheConversao(gloria, original, convertido));
	}

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida quando um teste de
	 * Rastrear falha.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " só pode ser usada depois de falhar em um teste de Rastrear");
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
		return nomeCarta(gloria) + ": considerou a rolagem com 1 sucesso (" + dado + "); "
				+ "teste de Rastrear convertido de FALHA para SUCESSO";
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
}
