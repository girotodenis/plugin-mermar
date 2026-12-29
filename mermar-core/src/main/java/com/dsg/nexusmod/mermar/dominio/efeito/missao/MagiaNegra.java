package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Magia negra" ({@code MAGIA_NEGRA}): transporte de passageira de
 * Petit-Goâve (P02) a Petite Goave (P05).
 *
 * <p>A reivindicação em P02 testa Influência; a conclusão genérica de
 * {@code TRANSPORTE_ENTRE_PORTOS} em P05 paga 5 ouros, concede 2 cartas de
 * carga ({@code recompensa-carga}) e 1 rumor secreto
 * ({@code recompensa-rumor}), sorteados das pilhas; o excedente que não couber
 * nos limites atuais é descartado com aviso e a missão conclui (D-58).</p>
 *
 * <p>Enquanto ativa, ao alcançar cada zona marítima (o primeiro ao sair do
 * porto de reivindicação, na zona de Havana), executa um teste de Liderança
 * uma única vez por zona; a falha encerra a missão pelo fluxo comum de falha.
 * As zonas testadas ficam registradas no estado persistente e são expostas nos
 * detalhes privados da missão e nos eventos/mensagens.</p>
 */
public enum MagiaNegra implements EfeitoMissao {
	INSTANCIA;

	@Override
	public void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.limparZonasTestadasMissao(jogadorId, missao.id());
	}

	@Override
	public void aoEntrarEmZonaMaritima(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return;
		}
		if (!contexto.registrarZonaTestadaMissao(jogadorId, missao.id(), zonaId)) {
			return;
		}
		String nomeCarta = nomeMissao(missao);
		String zonaNome = nomeZona(contexto, zonaId);
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA,
				"MISSAO:" + missao.id() + ":ZONA:" + zonaId);
		String detalhe = nomeCarta + ": teste de Liderança em " + zonaNome + " ("
				+ (teste.sucesso() ? "SUCESSO" : "FALHA") + ")";
		Set<String> testadas = contexto.zonasTestadasMissao(jogadorId, missao.id());
		String detalheProgresso = detalhe + "; zonas testadas: " + testadas.size()
				+ " (" + nomesZonas(contexto, testadas) + ")";
		contexto.registrarMensagemPrivada(jogadorId, detalheProgresso);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		if (!teste.sucesso()) {
			contexto.falharMissao(missao, jogadorId,
					"falha no teste de Liderança em " + zonaNome);
		}
	}

	@Override
	public void aoEncerrarMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean concluida) {
		contexto.limparZonasTestadasMissao(jogadorId, missao.id());
	}

	@Override
	public boolean descartaExcedenteRecompensa() {
		return true;
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		Set<String> testadas = contexto.zonasTestadasMissao(jogadorId, missao.id());
		List<String> nomes = nomesZonasLista(contexto, testadas);
		String nomeCarta = nomeMissao(missao);
		String texto = nomeCarta
				+ " ativo: teste de Liderança em cada zona marítima alcançada (o primeiro ao sair do "
				+ "porto de reivindicação, um por zona)"
				+ (nomes.isEmpty()
						? "; nenhuma zona testada ainda"
						: "; zonas testadas (" + nomes.size() + "): " + String.join(", ", nomes));
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("testesLiderancaFeitos", BigDecimal.valueOf(nomes.size()))
				.put("zonasTestadas", ListaJson.ofStrings(nomes));
	}

	@Override
	public void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		ObjetoJson.Builder detalhes = ObjetoJson.builder();
		detalhesPrivadosMissao(contexto, jogadorId, missao, detalhes);
		ObjetoJson objeto = detalhes.build();
		for (String chave : objeto.keys()) {
			builder.put(chave, objeto.get(chave));
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: testes de Liderança por zona concluídos");
	}

	private static String nomesZonas(ContextoEfeitoMissao contexto, Set<String> zonas) {
		return String.join(", ", nomesZonasLista(contexto, zonas));
	}

	private static List<String> nomesZonasLista(ContextoEfeitoMissao contexto, Set<String> zonas) {
		List<String> nomes = new ArrayList<>();
		if (zonas == null) {
			return nomes;
		}
		for (String zona : zonas) {
			nomes.add(nomeZona(contexto, zona));
		}
		return nomes;
	}

	private static String nomeZona(ContextoEfeitoMissao contexto, String zonaId) {
		String nome = contexto == null ? "" : contexto.nomeZona(zonaId);
		return nome == null || nome.isBlank() ? zonaId : nome;
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Magia negra";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Magia negra" : nome.trim();
	}
}
