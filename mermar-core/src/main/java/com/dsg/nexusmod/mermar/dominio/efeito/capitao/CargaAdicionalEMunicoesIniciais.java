package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

public enum CargaAdicionalEMunicoesIniciais
		implements CargaAdicionalHabilidade, EfeitoInicialHabilidade {
	INSTANCIA;

	@Override
	public int cargaAdicional(HabilidadeCapitao habilidade) {
		return Math.max(0, habilidade.parametroInteiro("cargaAdicional", 1));
	}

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
