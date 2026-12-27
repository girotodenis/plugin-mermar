package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

class RegistroHabilidadesCapitaoTest {

	private static final Set<String> CODIGOS_ESPERADOS = Set.of(
			HabilidadeCapitao.MODIFICACOES_POR_UM_OURO,
			HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS,
			HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES,
			HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL,
			HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS,
			HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
			HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA,
			HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
			HabilidadeCapitao.IGNORAR_TEMPESTADES,
			HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS,
			HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL,
			HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA,
			HabilidadeCapitao.ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA,
			HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR,
			HabilidadeCapitao.COMPRAR_CARGA_EXTRA_PORTO_INGLES,
			HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS);

	@Test
	void registroContemExatamenteOsDezesseisCodigosProvisorios() {
		RegistroHabilidadesCapitao registro = RegistroHabilidadesCapitao.PADRAO;
		Set<String> codigosProvisorios = Arrays.stream(HabilidadeCapitao.EfeitoProvisorio.values())
				.map(Enum::name)
				.collect(Collectors.toSet());
		assertEquals(CODIGOS_ESPERADOS, codigosProvisorios);
		assertEquals(CODIGOS_ESPERADOS, registro.codigos());
		for (String codigo : CODIGOS_ESPERADOS) {
			assertTrue(registro.contem(codigo), codigo);
			assertTrue(registro.obter(codigo).isPresent(), codigo);
		}
		for (String ausente : Arrays.asList(null, "", "EFEITO_INEXISTENTE")) {
			assertFalse(registro.contem(ausente));
			assertTrue(registro.obter(ausente).isEmpty());
			assertTrue(registro.capacidade(ausente, CustoModificacaoHabilidade.class).isEmpty());
		}
	}

	@Test
	void cadaCodigoExpoeACapacidadeConsumidaPeloAgregado() {
		Map<String, List<Class<?>>> capacidades = Map.ofEntries(
				Map.entry(HabilidadeCapitao.MODIFICACOES_POR_UM_OURO,
						List.of(CustoModificacaoHabilidade.class)),
				Map.entry(HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS,
						List.of(CargaAdicionalHabilidade.class, EfeitoInicialHabilidade.class)),
				Map.entry(HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES,
						List.of(ReparoGratuitoHabilidade.class)),
				Map.entry(HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL,
						List.of(PortosOuroEnterradoHabilidade.class)),
				Map.entry(HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS,
						List.of(ModificadorTestePericiaHabilidade.class)),
				Map.entry(HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA,
						List.of(MudarLocalImpactoHabilidade.class, EfeitoCombateHabilidade.class)),
				Map.entry(HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA,
						List.of(EvitarImpactoCanhaoPirataHabilidade.class, EfeitoCombateHabilidade.class)),
				Map.entry(HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO,
						List.of(LimiteMaoGloriaHabilidade.class, CartasGloriaIniciaisHabilidade.class)),
				Map.entry(HabilidadeCapitao.IGNORAR_TEMPESTADES,
						List.of(IgnorarTempestadesHabilidade.class)),
				Map.entry(HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS,
						List.of(RastrearPirataHabilidade.class)),
				Map.entry(HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL,
						List.of(ControlarNavioEspanholHabilidade.class)),
				Map.entry(HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA,
						List.of(LimiteRumoresHabilidade.class, RepetirInfluenciaRumorHabilidade.class)),
				Map.entry(HabilidadeCapitao.ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA,
						List.of(EntrarQualquerPortoHabilidade.class)),
				Map.entry(HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR,
						List.of(CargaExtraGratuitaPortoHabilidade.class)),
				Map.entry(HabilidadeCapitao.COMPRAR_CARGA_EXTRA_PORTO_INGLES,
						List.of(CompraCargaExtraPortoHabilidade.class)),
				Map.entry(HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS,
						List.of(RecolhaCartaGloriaHabilidade.class)));
		assertEquals(CODIGOS_ESPERADOS, capacidades.keySet());
		for (Map.Entry<String, List<Class<?>>> entrada : capacidades.entrySet()) {
			for (Class<?> tipo : entrada.getValue()) {
				assertTrue(RegistroHabilidadesCapitao.PADRAO.capacidade(entrada.getKey(), tipo).isPresent(),
						entrada.getKey() + " → " + tipo.getSimpleName());
			}
		}
		assertTrue(RegistroHabilidadesCapitao.PADRAO
				.capacidade(HabilidadeCapitao.MODIFICACOES_POR_UM_OURO, ReparoGratuitoHabilidade.class)
				.isEmpty());
	}
}
