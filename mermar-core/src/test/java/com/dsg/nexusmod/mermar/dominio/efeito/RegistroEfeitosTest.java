package com.dsg.nexusmod.mermar.dominio.efeito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RegistroEfeitosTest {

	private static final Set<String> RUMOR_ESPERADOS = Set.of(
			EfeitoCarta.RUMOR_PADRAO,
			EfeitoCarta.RUMOR_TESTE,
			EfeitoCarta.O_COVARDE,
			EfeitoCarta.ILHA_DO_TESOURO,
			EfeitoCarta.MUITAS_BRUXAS,
			EfeitoCarta.O_NAVIO_DE_ESCRAVOS,
			EfeitoCarta.POSTO_COMERCIAL_HOLANDES,
			EfeitoCarta.LAS_TRES_TORRES,
			EfeitoCarta.CAVERNAS_COSTEIRAS,
			EfeitoCarta.PERDIDO_NO_MAR,
			EfeitoCarta.NOBRES_ESPANHOIS,
			EfeitoCarta.CORES_FALSAS,
			EfeitoCarta.CASAMENTO,
			EfeitoCarta.NAVIOS_BARATOS_E_REPAROS,
			EfeitoCarta.ALAN_MACCALL,
			EfeitoCarta.ABANDONADO,
			EfeitoCarta.VISITA_AO_MARQUES,
			EfeitoCarta.GRANDE_SUPRIMENTO,
			EfeitoCarta.MILHARES_DE_PRODUTOS,
			EfeitoCarta.UM_EMPREGADOR_DESESPERADO,
			EfeitoCarta.TESOURO_INDIANO,
			EfeitoCarta.A_DAMA_DE_BRANCO,
			EfeitoCarta.O_ESTOQUE_PIRATA,
			EfeitoCarta.FILHA_TAGARELA,
			EfeitoCarta.DONALDO_DOZE_BOLSOS,
			EfeitoCarta.NAVIO_FANTASMA);

	private static final Set<String> GLORIA_ESPERADOS = Set.of(
			EfeitoCarta.APRENDIZ_ADEPTO,
			EfeitoCarta.SOBREVIVENTE,
			EfeitoCarta.ACUMULAR_EM_QUALQUER_PORTO,
			EfeitoCarta.CONTRABANDO,
			EfeitoCarta.MOTIM,
			EfeitoCarta.EXPLORACAO_HABIL,
			EfeitoCarta.FALSAS_ACUSACOES,
			EfeitoCarta.TRAMAR,
			EfeitoCarta.O_AZARADO,
			EfeitoCarta.TRAIDO,
			EfeitoCarta.NEBLINA,
			EfeitoCarta.ESCOLTA,
			EfeitoCarta.REPAROS_EMERGENCIAIS,
			EfeitoCarta.BRINDEM_RAPAZES,
			EfeitoCarta.PRESA_FACIL,
			EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO,
			EfeitoCarta.PERDOAR,
			EfeitoCarta.MALANDRAGEM,
			EfeitoCarta.NAVEGAR_PERFEITAMENTE,
			EfeitoCarta.RERROLAR_CANHAO,
			EfeitoCarta.RECARGA_RAPIDA,
			EfeitoCarta.RERROLAR_NAVEGACAO,
			EfeitoCarta.TIRO_FROUXO,
			EfeitoCarta.EVITAR_ABORDAGEM,
			EfeitoCarta.RAJADA_DE_VENTO,
			EfeitoCarta.NAVIO_COM_UMA_HISTORIA,
			EfeitoCarta.AMIZADE_CONVENIENTE,
			EfeitoCarta.VITIMA_DE_INFLUENCIA,
			EfeitoCarta.DIARIO_DO_CAPITAO,
			EfeitoCarta.SUBORNO_NO_MAR,
			EfeitoCarta.GRANDE_ESCAPADA,
			EfeitoCarta.ACABAR_COM_O_RUM,
			EfeitoCarta.SALVE_O_QUE_PUDER,
			EfeitoCarta.NOVOS_TRUQUES,
			EfeitoCarta.INTERROGAR,
			EfeitoCarta.ATIVIDADE_NAVAL,
			EfeitoCarta.ELE_FOI_POR_ALI);

	private static final Set<String> GLORIA_ESPECIALISTAS = Set.of(
			EfeitoCarta.COMISSARIO_DE_BORDO,
			EfeitoCarta.MEDICO_DO_NAVIO,
			EfeitoCarta.MESTRE_EM_VELEJAR,
			EfeitoCarta.MESTRE_DAS_ARMAS,
			EfeitoCarta.MESTRE_CARPINTEIRO,
			EfeitoCarta.MESTRE_ATIRADOR,
			EfeitoCarta.OBSERVADOR,
			EfeitoCarta.CAPITAO_ATIRADOR);

	private static final Set<String> EVENTO_ESPERADOS = Set.of(
			EfeitoCarta.GUERRA_E_PAZ,
			EfeitoCarta.CLEMENCIA,
			EfeitoCarta.ATAQUE_SAN_JUAN,
			EfeitoCarta.MUITO_QUIETO,
			EfeitoCarta.FORTE_NO_CRIME,
			EfeitoCarta.PRAGA,
			EfeitoCarta.TEMPESTADE,
			EfeitoCarta.NPC_ENTRADA);

	private static final Set<String> MISSAO_ESPERADOS = Set.of(
			EfeitoCarta.CACADO,
			EfeitoCarta.FLORA_DE_FAUNA,
			EfeitoCarta.CARTA_HOLANDESA_DE_CORSO,
			EfeitoCarta.O_PAI_DA_DESCULPA,
			EfeitoCarta.CONTRABANDO_DE_ARMAS,
			EfeitoCarta.MAGIA_NEGRA,
			EfeitoCarta.CARTA_FRANCESA_DE_CORSO,
			EfeitoCarta.DATA_PROIBIDA,
			EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER,
			EfeitoCarta.REUNIR_PODER,
			EfeitoCarta.CARTA_ESPANHOLA_DE_CORSO,
			EfeitoCarta.MATE_A_ESCORIA_PIRATA,
			EfeitoCarta.REUNIR_INFORMACAO,
			EfeitoCarta.SIGA_O_CAMINHO,
			EfeitoCarta.CARTA_INGLESA_DE_CORSO,
			EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES,
			EfeitoCarta.FRAUDE_SUJA,
			EfeitoCarta.COLONOS_EM_PERIGO,
			EfeitoCarta.CARGA_PRECIOSA,
			EfeitoCarta.LILLY_LIVRE,
			EfeitoCarta.CONTRATADOR_DE_NAVIO,
			EfeitoCarta.TRANSPORTE_DE_PRISIONEIRO,
			EfeitoCarta.ESCOLTA_REAL,
			EfeitoCarta.INTIMIDAR_ESTALEIRO,
			EfeitoCarta.O_PERITO);

	@Test
	void registroRumorContemExatamenteOsCodigosDaAllowListAtual() {
		var rumor = RegistroEfeitos.PADRAO.rumor();
		assertEquals(26, rumor.codigos().size());
		assertEquals(RUMOR_ESPERADOS, rumor.codigos());
		for (String codigo : RUMOR_ESPERADOS) {
			assertTrue(rumor.contem(codigo), codigo);
			assertTrue(rumor.obter(codigo).isPresent(), codigo);
		}
	}

	@Test
	void registroGloriaContemExatamenteOsImplementadosENaoOsEspecialistas() {
		var gloria = RegistroEfeitos.PADRAO.gloria();
		assertEquals(37, gloria.codigos().size());
		assertEquals(GLORIA_ESPERADOS, gloria.codigos());
		for (String codigo : GLORIA_ESPERADOS) {
			assertTrue(gloria.contem(codigo), codigo);
			assertTrue(gloria.obter(codigo).isPresent(), codigo);
		}
		for (String codigo : GLORIA_ESPECIALISTAS) {
			assertFalse(gloria.contem(codigo), codigo);
			assertTrue(gloria.obter(codigo).isEmpty(), codigo);
		}
	}

	@Test
	void codigoNuloVazioOuDesconhecidoNaoEstaContidoEmNenhumaFamilia() {
		for (var registro : List.of(RegistroEfeitos.PADRAO.rumor(), RegistroEfeitos.PADRAO.gloria(),
				RegistroEfeitos.PADRAO.evento(), RegistroEfeitos.PADRAO.missao())) {
			assertFalse(registro.contem(null));
			assertFalse(registro.contem(""));
			assertFalse(registro.contem("EFEITO_INEXISTENTE"));
			assertTrue(registro.obter(null).isEmpty());
			assertTrue(registro.obter("").isEmpty());
			assertTrue(registro.obter("EFEITO_INEXISTENTE").isEmpty());
		}
	}

	@Test
	void registroMissaoContemExatamenteOs25CodigosDoCatalogo() {
		var missao = RegistroEfeitos.PADRAO.missao();
		assertEquals(25, missao.codigos().size());
		assertEquals(MISSAO_ESPERADOS, missao.codigos());
		for (String codigo : MISSAO_ESPERADOS) {
			assertTrue(missao.contem(codigo), codigo);
			assertTrue(missao.obter(codigo).isPresent(), codigo);
		}
		for (String codigo : List.of(EfeitoCarta.MISSAO_PADRAO, "MISSAO_TESTE")) {
			assertFalse(missao.contem(codigo), codigo);
			assertTrue(missao.obter(codigo).isEmpty(), codigo);
		}

		List<Carta> cartasMissao = CatalogoXml.carregar().cartas(TipoCarta.MISSAO);
		Set<String> codigosCatalogo = new HashSet<>();
		for (Carta carta : cartasMissao) {
			codigosCatalogo.add(carta.detalhes().efeito().codigo());
		}
		assertEquals(25, cartasMissao.size());
		assertEquals(MISSAO_ESPERADOS, codigosCatalogo);
	}

	@Test
	void registrosRumorGloriaEventoPermanecemIntactos() {
		assertEquals(RUMOR_ESPERADOS, RegistroEfeitos.PADRAO.rumor().codigos());
		assertEquals(GLORIA_ESPERADOS, RegistroEfeitos.PADRAO.gloria().codigos());
		assertEquals(EVENTO_ESPERADOS, RegistroEfeitos.PADRAO.evento().codigos());
	}

	@Test
	void allowListsDePartidaConcordamComORegistro() {
		var rumor = RegistroEfeitos.PADRAO.rumor();
		var gloria = RegistroEfeitos.PADRAO.gloria();
		for (String codigo : RUMOR_ESPERADOS) {
			assertEquals(rumor.contem(codigo), Partida.efeitoRumorImplementado(codigo), codigo);
			assertFalse(Partida.efeitoGloriaImplementado(codigo), "rumor não é glória: " + codigo);
		}
		for (String codigo : GLORIA_ESPERADOS) {
			assertEquals(gloria.contem(codigo), Partida.efeitoGloriaImplementado(codigo), codigo);
			assertFalse(Partida.efeitoRumorImplementado(codigo), "glória não é rumor: " + codigo);
		}
		for (String codigo : GLORIA_ESPECIALISTAS) {
			assertFalse(Partida.efeitoGloriaImplementado(codigo), codigo);
			assertFalse(Partida.efeitoRumorImplementado(codigo), codigo);
		}
		for (String codigo : List.of("", "EFEITO_INEXISTENTE")) {
			assertFalse(Partida.efeitoRumorImplementado(codigo), codigo);
			assertFalse(Partida.efeitoGloriaImplementado(codigo), codigo);
		}
		assertFalse(Partida.efeitoRumorImplementado(null));
		assertFalse(Partida.efeitoGloriaImplementado(null));
	}

	@Test
	void consultaGenericaRefleteORegistroDeCadaFamilia() {
		RegistroEfeitos registro = RegistroEfeitos.PADRAO;
		for (String codigo : RUMOR_ESPERADOS) {
			assertTrue(registro.contem(TipoCarta.RUMOR, codigo), "RUMOR: " + codigo);
			assertTrue(Partida.efeitoImplementado(TipoCarta.RUMOR, codigo), "RUMOR: " + codigo);
		}
		for (String codigo : GLORIA_ESPERADOS) {
			assertTrue(registro.contem(TipoCarta.GLORIA, codigo), "GLORIA: " + codigo);
			assertTrue(Partida.efeitoImplementado(TipoCarta.GLORIA, codigo), "GLORIA: " + codigo);
		}
		for (String codigo : GLORIA_ESPECIALISTAS) {
			assertFalse(registro.contem(TipoCarta.GLORIA, codigo), "especialista: " + codigo);
			assertFalse(Partida.efeitoImplementado(TipoCarta.GLORIA, codigo), "especialista: " + codigo);
		}
		for (String codigo : EVENTO_ESPERADOS) {
			assertTrue(registro.contem(TipoCarta.EVENTO, codigo), "EVENTO: " + codigo);
			assertTrue(Partida.efeitoImplementado(TipoCarta.EVENTO, codigo), "EVENTO: " + codigo);
		}
		for (String codigo : MISSAO_ESPERADOS) {
			assertTrue(registro.contem(TipoCarta.MISSAO, codigo), "MISSAO: " + codigo);
			assertTrue(Partida.efeitoImplementado(TipoCarta.MISSAO, codigo), "MISSAO: " + codigo);
		}
	}

	@Test
	void consultaGenericaIsolaFamiliasRejeitaTiposDataDrivenENulos() {
		RegistroEfeitos registro = RegistroEfeitos.PADRAO;
		String rumor = RUMOR_ESPERADOS.iterator().next();
		String gloria = GLORIA_ESPERADOS.iterator().next();
		String evento = EVENTO_ESPERADOS.iterator().next();
		String missao = MISSAO_ESPERADOS.iterator().next();

		for (TipoCarta tipo : List.of(TipoCarta.GLORIA, TipoCarta.EVENTO, TipoCarta.MISSAO)) {
			assertFalse(registro.contem(tipo, rumor), tipo + " não contém RUMOR " + rumor);
			assertFalse(Partida.efeitoImplementado(tipo, rumor), tipo.name());
		}
		assertFalse(registro.contem(TipoCarta.RUMOR, gloria));
		assertFalse(Partida.efeitoImplementado(TipoCarta.RUMOR, gloria));
		assertFalse(registro.contem(TipoCarta.GLORIA, evento));
		assertFalse(Partida.efeitoImplementado(TipoCarta.GLORIA, evento));
		assertFalse(registro.contem(TipoCarta.EVENTO, missao));
		assertFalse(Partida.efeitoImplementado(TipoCarta.EVENTO, missao));

		for (TipoCarta tipo : List.of(TipoCarta.CARGA, TipoCarta.MODIFICACAO, TipoCarta.ARMA_ESPECIAL)) {
			for (String codigo : List.of(rumor, gloria, evento, missao)) {
				assertFalse(registro.contem(tipo, codigo), tipo + ": " + codigo);
				assertFalse(Partida.efeitoImplementado(tipo, codigo), tipo + ": " + codigo);
			}
		}

		assertFalse(registro.contem(null, rumor));
		assertFalse(registro.contem(null, null));
		assertFalse(Partida.efeitoImplementado(null, rumor));
		for (TipoCarta tipo : List.of(TipoCarta.RUMOR, TipoCarta.GLORIA, TipoCarta.EVENTO, TipoCarta.MISSAO)) {
			assertFalse(registro.contem(tipo, null), tipo.name());
			assertFalse(registro.contem(tipo, ""), tipo.name());
			assertFalse(registro.contem(tipo, "EFEITO_INEXISTENTE"), tipo.name());
			assertFalse(Partida.efeitoImplementado(tipo, null), tipo.name());
			assertFalse(Partida.efeitoImplementado(tipo, ""), tipo.name());
			assertFalse(Partida.efeitoImplementado(tipo, "EFEITO_INEXISTENTE"), tipo.name());
		}
	}

	@Test
	void consultasPorFamiliaDelegamAoMesmoRegistroGenerico() {
		for (String codigo : RUMOR_ESPERADOS) {
			assertEquals(RegistroEfeitos.PADRAO.contem(TipoCarta.RUMOR, codigo),
					Partida.efeitoRumorImplementado(codigo), codigo);
		}
		for (String codigo : GLORIA_ESPERADOS) {
			assertEquals(RegistroEfeitos.PADRAO.contem(TipoCarta.GLORIA, codigo),
					Partida.efeitoGloriaImplementado(codigo), codigo);
		}
		for (String codigo : GLORIA_ESPECIALISTAS) {
			assertFalse(RegistroEfeitos.PADRAO.contem(TipoCarta.GLORIA, codigo), codigo);
			assertFalse(Partida.efeitoGloriaImplementado(codigo), codigo);
		}
		for (String codigo : List.of("", "EFEITO_INEXISTENTE")) {
			assertFalse(RegistroEfeitos.PADRAO.contem(TipoCarta.RUMOR, codigo), codigo);
			assertFalse(RegistroEfeitos.PADRAO.contem(TipoCarta.GLORIA, codigo), codigo);
			assertFalse(Partida.efeitoRumorImplementado(codigo), codigo);
			assertFalse(Partida.efeitoGloriaImplementado(codigo), codigo);
		}
	}

	@Test
	void catalogoConcordaComRegistroEAllowLists() {
		Catalogo catalogo = CatalogoXml.carregar();
		var rumor = RegistroEfeitos.PADRAO.rumor();
		var gloria = RegistroEfeitos.PADRAO.gloria();

		List<Carta> cartasRumor = catalogo.cartas(TipoCarta.RUMOR);
		Set<String> codigosRumorCatalogo = new HashSet<>();
		for (Carta carta : cartasRumor) {
			String codigo = carta.detalhes().efeito().codigo();
			assertTrue(carta.detalhes().possuiEfeitoConfirmado(), carta.id());
			codigosRumorCatalogo.add(codigo);
			assertTrue(rumor.contem(codigo), carta.id() + " → " + codigo);
			assertTrue(Partida.efeitoRumorImplementado(codigo), carta.id() + " → " + codigo);
		}
		assertEquals(25, cartasRumor.size());
		assertEquals(24, codigosRumorCatalogo.size());
		Set<String> esperadosDoCatalogo = new HashSet<>(RUMOR_ESPERADOS);
		esperadosDoCatalogo.remove(EfeitoCarta.RUMOR_PADRAO);
		esperadosDoCatalogo.remove(EfeitoCarta.RUMOR_TESTE);
		assertEquals(esperadosDoCatalogo, codigosRumorCatalogo);

		List<Carta> cartasGloria = catalogo.cartas(TipoCarta.GLORIA);
		Set<String> codigosGloriaCatalogo = new HashSet<>();
		for (Carta carta : cartasGloria) {
			String codigo = carta.detalhes().efeito().codigo();
			codigosGloriaCatalogo.add(codigo);
			boolean especialista = carta.detalhes().especialista() != null;
			assertEquals(!especialista, gloria.contem(codigo), carta.id() + " → " + codigo);
			assertEquals(!especialista, Partida.efeitoGloriaImplementado(codigo), carta.id() + " → " + codigo);
		}
		assertEquals(70, cartasGloria.size());
		Set<String> todosCodigosGloria = new HashSet<>(GLORIA_ESPERADOS);
		todosCodigosGloria.addAll(GLORIA_ESPECIALISTAS);
		assertEquals(todosCodigosGloria, codigosGloriaCatalogo);
	}
}
