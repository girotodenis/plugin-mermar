package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Registro das estratégias de habilidade de capitão por código. "Estar no
 * registro" define os 16 códigos com efeito provisório implementado.
 */
public final class RegistroHabilidadesCapitao {

	public static final RegistroHabilidadesCapitao PADRAO = new RegistroHabilidadesCapitao();

	private final Map<String, EstrategiaHabilidadeCapitao> estrategias;

	private RegistroHabilidadesCapitao() {
		this.estrategias = Map.ofEntries(
				entrada(HabilidadeCapitao.MODIFICACOES_POR_UM_OURO, ModificacoesPorUmOuro.INSTANCIA),
				entrada(HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS,
						CargaAdicionalEMunicoesIniciais.INSTANCIA),
				entrada(HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES, ReparoGratuitoPortoIngles.INSTANCIA),
				entrada(HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL, OuroEnterradoPortoAdicional.INSTANCIA),
				entrada(HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS,
						DadoAdicionalNavegacaoNaoPiratas.INSTANCIA),
				entrada(HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
						MudarLocalImpactoUmaVezPorBatalha.INSTANCIA),
				entrada(HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA,
						EvitarImpactoCanhaoPirataUmaVezPorBatalha.INSTANCIA),
				entrada(HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
						DuasCartasGloriaSemLimiteMao.INSTANCIA),
				entrada(HabilidadeCapitao.IGNORAR_TEMPESTADES, IgnorarTempestades.INSTANCIA),
				entrada(HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS,
						RepetirSucessosRastrearPiratas.INSTANCIA),
				entrada(HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL,
						ControlarMovimentoNavioEspanhol.INSTANCIA),
				entrada(HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA,
						DoisRumoresERepetirInfluencia.INSTANCIA),
				entrada(HabilidadeCapitao.ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA,
						EntrarEmQualquerPortoComTesteInfluencia.INSTANCIA),
				entrada(HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR,
						CargaAdicionalPortoFrancesEOuroExtraAcucar.INSTANCIA),
				entrada(HabilidadeCapitao.COMPRAR_CARGA_EXTRA_PORTO_INGLES,
						ComprarCargaExtraPortoIngles.INSTANCIA),
				entrada(HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS,
						PegarCartasGloriaDescartadas.INSTANCIA));
	}

	private static Map.Entry<String, EstrategiaHabilidadeCapitao> entrada(String codigo,
			EstrategiaHabilidadeCapitao estrategia) {
		return Map.entry(codigo, estrategia);
	}

	public boolean contem(String codigo) {
		return normalizar(codigo).map(estrategias::containsKey).orElse(false);
	}

	public Optional<EstrategiaHabilidadeCapitao> obter(String codigo) {
		return normalizar(codigo).map(estrategias::get);
	}

	private static Optional<String> normalizar(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			return Optional.empty();
		}
		return Optional.of(codigo.trim().toUpperCase(Locale.ROOT));
	}

	public <T> Optional<T> capacidade(String codigo, Class<T> tipo) {
		return obter(codigo).filter(tipo::isInstance).map(tipo::cast);
	}

	public Set<String> codigos() {
		return estrategias.keySet();
	}
}
