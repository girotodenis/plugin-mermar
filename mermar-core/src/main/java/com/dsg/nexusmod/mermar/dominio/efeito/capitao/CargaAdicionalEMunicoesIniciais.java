package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Habilidade do capitão Pepijn van Avezaath
 * ({@code CARGA_ADICIONAL_E_MUNICOES_INICIAIS}): concede carga adicional e
 * munições iniciais.
 *
 * <p>Capacidades: {@link CargaAdicionalHabilidade} lê {@code cargaAdicional}
 * (padrão 1, nunca negativo); {@link EfeitoInicialHabilidade} concede uma
 * arma de {@code TIROS_DE_CORRENTE} se {@code municaoCorrente > 0} e uma de
 * {@code TIROS_DE_ESTILHACOS} se {@code municaoEstilhacos > 0}, apenas quando
 * o tipo ainda não existe no arsenal. O estado de armas mantém no máximo um
 * exemplar por tipo (a multiplicidade do parâmetro não duplica a arma); o
 * agregado garante aplicação inicial única. Estratégia sem estado.</p>
 */
public enum CargaAdicionalEMunicoesIniciais
		implements CargaAdicionalHabilidade, EfeitoInicialHabilidade {
	INSTANCIA;

	/**
	 * Espaços adicionais de carga: {@code cargaAdicional} (padrão 1) limitado
	 * a zero quando negativo.
	 *
	 * @param habilidade habilidade com o parâmetro {@code cargaAdicional}
	 * @return espaços adicionais de carga
	 */
	@Override
	public int cargaAdicional(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("cargaAdicional", 1));
	}

	/**
	 * Concede as munições iniciais configuradas que ainda não estejam no
	 * arsenal e registra mensagem privada apenas quando algo foi adicionado.
	 *
	 * <p>Efeitos colaterais: pode substituir a lista de armas do jogador
	 * ({@code definirArmas}) e registrar mensagem privada.</p>
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param jogadorId jogador dono do capitão
	 * @param habilidade habilidade com os parâmetros de munição
	 */
	@Override
	public void aplicarInicial(ContextoHabilidadeCapitao contexto, String jogadorId,
			HabilidadeCapitao habilidade) {
		List<String> armas = new ArrayList<>(contexto.armasDe(jogadorId));
		List<String> adicionadas = new ArrayList<>();
		int correntes = Math.max(0, habilidade.parametroInteiro("municaoCorrente", 0));
		int estilhacos = Math.max(0, habilidade.parametroInteiro("municaoEstilhacos", 0));
		if (correntes > 0 && !armas.contains(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name())) {
			armas.add(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name());
			adicionadas.add(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name());
		}
		if (estilhacos > 0 && !armas.contains(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name())) {
			armas.add(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name());
			adicionadas.add(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name());
		}
		// Mesmo com multiplicidade maior no parâmetro, o estado de armas mantém um
		// exemplar por tipo (a compra também bloqueia duplicidade por tipo).
		if (adicionadas.isEmpty()) {
			return;
		}
		contexto.definirArmas(jogadorId, armas);
		String detalhe = "Habilidade do capitão " + habilidade.codigo() + ": munições iniciais "
				+ String.join(", ", adicionadas);
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
	}
}
