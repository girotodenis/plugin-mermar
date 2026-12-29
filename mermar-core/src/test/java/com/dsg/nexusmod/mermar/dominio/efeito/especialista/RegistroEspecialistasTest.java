package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class RegistroEspecialistasTest {

	private static final Set<TipoEspecialista> TIPOS_COM_COMPORTAMENTO = Set.of(
			TipoEspecialista.MESTRE_CARPINTEIRO,
			TipoEspecialista.COMISSARIO_DE_BORDO,
			TipoEspecialista.DONALDO_DOZE_BOLSOS,
			TipoEspecialista.MESTRE_EM_VELEJAR,
			TipoEspecialista.MESTRE_DAS_ARMAS,
			TipoEspecialista.MESTRE_ATIRADOR,
			TipoEspecialista.CAPITAO_ATIRADOR,
			TipoEspecialista.MEDICO_DO_NAVIO,
			TipoEspecialista.OBSERVADOR,
			TipoEspecialista.PRISIONEIRO_LIBERTADO);

	@Test
	void registroContemSomenteTiposComComportamentoConcreto() {
		RegistroEspecialistas registro = RegistroEspecialistas.PADRAO;
		assertEquals(TIPOS_COM_COMPORTAMENTO, registro.tipos());
		for (TipoEspecialista tipo : TipoEspecialista.values()) {
			assertEquals(TIPOS_COM_COMPORTAMENTO.contains(tipo), registro.contem(tipo), tipo.name());
		}
		assertFalse(registro.contem(null));
		assertTrue(registro.obter(null).isEmpty());
	}

	@Test
	void cadaTipoExpoeACapacidadeConsumidaPeloAgregado() {
		RegistroEspecialistas registro = RegistroEspecialistas.PADRAO;
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_CARPINTEIRO,
				ReparoFimDeTurnoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
				ImunidadeMalandragemEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
				EfeitoVendaEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
				ImunidadeGloriaCargaOuroEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_CARPINTEIRO,
				ImunidadeMalandragemEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_CARPINTEIRO,
				EfeitoVendaEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_CARPINTEIRO,
				ImunidadeGloriaCargaOuroEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
				ReparoFimDeTurnoEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_EM_VELEJAR,
				EfeitoCombateEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_ATIRADOR,
				EfeitoMitigacaoImpactoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_ATIRADOR,
				ImunidadeEfeitoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_ATIRADOR,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS,
				EfeitoCombateTripulacaoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS,
				ImunidadeEfeitoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_DAS_ARMAS,
				EfeitoMitigacaoImpactoEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_ATIRADOR,
				EfeitoCombateTripulacaoEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.CAPITAO_ATIRADOR,
				EfeitoLocalImpactoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.CAPITAO_ATIRADOR,
				EfeitoMitigacaoImpactoEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MEDICO_DO_NAVIO,
				EfeitoPosBatalhaEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MEDICO_DO_NAVIO,
				ImunidadeEfeitoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.MEDICO_DO_NAVIO,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.OBSERVADOR,
				EfeitoReacaoTesteEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.OBSERVADOR,
				ImunidadeEfeitoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.OBSERVADOR,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.PRISIONEIRO_LIBERTADO,
				EfeitoMitigacaoImpactoEspecialista.class).isPresent());
		assertTrue(registro.capacidade(TipoEspecialista.PRISIONEIRO_LIBERTADO,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_ATIRADOR,
				EfeitoLocalImpactoEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(TipoEspecialista.MESTRE_CARPINTEIRO,
				EfeitoCombateEspecialista.class).isEmpty());
		assertTrue(registro.capacidade(null, ReparoFimDeTurnoEspecialista.class).isEmpty());
	}

	@Test
	void carpinteiroReparaPrimeiroLocalDanificadoNaOrdemCascoCargaMastros() {
		Especialista carpinteiro = especialistaOficial("CARTA-GLORIA-62");
		ContextoFalso contexto = new ContextoFalso();
		contexto.danos.put(LocalImpacto.CASCO, 0);
		contexto.danos.put(LocalImpacto.CARGA, 2);
		contexto.danos.put(LocalImpacto.MASTROS, 1);

		assertTrue(MestreCarpinteiro.INSTANCIA.repararFimDeTurno(contexto, "J1", carpinteiro));

		assertEquals(0, contexto.danos.get(LocalImpacto.CASCO));
		assertEquals(1, contexto.danos.get(LocalImpacto.CARGA));
		assertEquals(1, contexto.danos.get(LocalImpacto.MASTROS));
		assertEquals(1, contexto.versao);
		assertEquals("ESPECIALISTA", contexto.eventos.get(0).get(0));
		assertEquals("Carpinteiro CARTA-GLORIA-62 reparou 1 impacto em carga ao fim do turno",
				contexto.eventos.get(0).get(1));
		assertEquals(List.of("Carpinteiro CARTA-GLORIA-62 reparou 1 impacto em carga ao fim do turno"),
				contexto.mensagens);
	}

	@Test
	void carpinteiroAndrewCobbReparaUmImpactoSemBloqueioDePendencia() {
		Especialista andrewCobb = especialistaOficial("CARTA-GLORIA-63");
		ContextoFalso contexto = new ContextoFalso();
		contexto.danos.put(LocalImpacto.CASCO, 1);

		assertTrue(MestreCarpinteiro.INSTANCIA.repararFimDeTurno(contexto, "J1", andrewCobb));

		assertEquals(0, contexto.danos.get(LocalImpacto.CASCO));
		assertEquals(1, contexto.versao);
		assertEquals(1, contexto.mensagens.size());
	}

	@Test
	void carpinteiroSemDadosProvisoriosNaoRepara() {
		ContextoFalso contexto = new ContextoFalso();
		contexto.danos.put(LocalImpacto.CASCO, 1);

		DetalhesCarta semLocal = new DetalhesCarta("", "", null, null, null, 0,
				new EfeitoCarta(EfeitoCarta.MESTRE_CARPINTEIRO, true), false, false, false, false,
				Set.of(ContextoUso.FORA_COMBATE), TipoEspecialista.MESTRE_CARPINTEIRO);
		Carta carta = new Carta("ESPECIALISTA-SEM-LOCAL", TipoCarta.GLORIA, "Carpinteiro sem local", false,
				false, semLocal);
		Especialista semDados = new Especialista("J1", carta, semLocal);
		assertFalse(MestreCarpinteiro.INSTANCIA.repararFimDeTurno(contexto, "J1", semDados));

		assertEquals(1, contexto.danos.get(LocalImpacto.CASCO));
		assertEquals(0, contexto.versao);
		assertTrue(contexto.eventos.isEmpty());
		assertTrue(contexto.mensagens.isEmpty());
	}

	@Test
	void medicoDoNavioTestaLiderancaERecuperaTripulacaoLimitadaAoMaximo() {
		Especialista medico = especialistaOficial("CARTA-GLORIA-57");
		ContextoFalso contexto = new ContextoFalso();
		contexto.tripulacaoAtual = 1;
		contexto.tripulacaoMaxima = 3;

		ResultadoPosBatalhaEspecialista resultado = MedicoDoNavio.INSTANCIA
				.aplicarNoPosBatalha(contexto, "J1", medico);

		assertNotNull(resultado);
		assertEquals("Médico do navio", resultado.nomeEspecialista());
		assertNotNull(resultado.teste());
		assertEquals(Pericia.LIDERANCA, resultado.teste().pericia());
		assertEquals(1, resultado.teste().sucessos());
		assertEquals(1, resultado.recuperados());
		assertEquals(2, contexto.tripulacaoAtual);
		assertEquals(1, contexto.testes.size());
		assertEquals(1, contexto.versao);
		assertEquals(List.of("ESPECIALISTA", resultado.detalhe()), contexto.eventos.get(0));
		assertEquals(List.of(resultado.detalhe()), contexto.mensagens);
		assertEquals(Set.of(EfeitoCarta.PRAGA), MedicoDoNavio.INSTANCIA.efeitosImunizados());
		assertEquals("Médico do navio", MedicoDoNavio.INSTANCIA.rotuloImunidade());
		assertEquals(LocalImpacto.TRIPULACAO, MedicoDoNavio.INSTANCIA.localRecuperado());
		assertEquals(TipoEspecialista.MEDICO_DO_NAVIO, MedicoDoNavio.tipo());
	}

	@Test
	void comissarioConcedeBonusPorVendaEImunidadeGenerica() {
		for (String cartaId : List.of("CARTA-GLORIA-55", "CARTA-GLORIA-56")) {
			Especialista comissario = especialistaOficial(cartaId);
			assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, comissario.tipo());
			assertEquals(2, ComissarioDeBordo.INSTANCIA.bonusVenda(null, "J1", comissario), cartaId);
		}
		assertEquals(0, ComissarioDeBordo.INSTANCIA.bonusVenda(null, "J1", null));
		assertEquals("Comissário de bordo", ComissarioDeBordo.INSTANCIA.rotuloVenda());
		assertEquals("Comissário de bordo", ComissarioDeBordo.INSTANCIA.rotuloImunidade());
		assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, ComissarioDeBordo.tipo());
		assertTrue(RegistroEspecialistas.PADRAO
				.capacidade(TipoEspecialista.COMISSARIO_DE_BORDO,
						ImunidadeGloriaCargaOuroEspecialista.class)
				.isPresent());
	}

	private static Especialista especialistaOficial(String id) {
		Carta carta = CatalogoXml.carregar().cartas(TipoCarta.GLORIA).stream()
				.filter(candidata -> candidata.id().equals(id))
				.findFirst()
				.orElseThrow();
		return new Especialista("J1", carta, carta.detalhes());
	}

	private static final class ContextoFalso implements ContextoEspecialista {

		private final Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		private final List<List<String>> eventos = new ArrayList<>();
		private final List<String> mensagens = new ArrayList<>();
		private final List<TestePericia> testes = new ArrayList<>();
		private int tripulacaoAtual;
		private int tripulacaoMaxima;
		private int versao;

		@Override
		public int dano(String jogadorId, LocalImpacto local) {
			return danos.getOrDefault(local, 0);
		}

		@Override
		public void aplicarDano(String jogadorId, LocalImpacto local, int delta) {
			danos.put(local, danos.getOrDefault(local, 0) + delta);
		}

		@Override
		public int tripulacaoAtual(String jogadorId) {
			return tripulacaoAtual;
		}

		@Override
		public int tripulacaoMaxima(String jogadorId) {
			return tripulacaoMaxima;
		}

		@Override
		public int recuperarTripulacao(String jogadorId, int quantidade) {
			int antes = tripulacaoAtual(jogadorId);
			int depois = Math.min(tripulacaoMaxima, antes + Math.max(0, quantidade));
			tripulacaoAtual = depois;
			return Math.max(0, depois - antes);
		}

		@Override
		public TestePericia executarTesteLideranca(String jogadorId, String contexto) {
			TestePericia teste = TestePericia.executar("T-FAKE", jogadorId, Pericia.LIDERANCA, 2,
					List.of(), TestePericia.Criterio.QUANTIDADE_SUCESSOS, contexto,
					Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.UM));
			testes.add(teste);
			return teste;
		}

		@Override
		public void registrarEventoPublico(String jogadorId, String tipo, String detalhe) {
			eventos.add(List.of(tipo, detalhe));
		}

		@Override
		public void registrarMensagemPrivada(String jogadorId, String detalhe) {
			mensagens.add(detalhe);
		}

		@Override
		public void incrementarVersao() {
			versao++;
		}
	}
}
