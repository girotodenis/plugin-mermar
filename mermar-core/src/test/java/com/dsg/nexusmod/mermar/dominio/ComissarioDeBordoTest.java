package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoGloriaNegativoCargaOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ComissarioDeBordo;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoVendaEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeEfeitoEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeGloriaCargaOuroEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeMalandragemEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.MestreCarpinteiro;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Malandragem;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Neblina;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ComissarioDeBordoTest {

	private static final String J1 = "J1";
	private static final String J2 = "J2";
	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final List<String> CARGAS = CATALOGO.cartas(TipoCarta.CARGA).stream()
			.limit(2).map(Carta::id).toList();

	private enum EfeitoNegativoGenerico implements EfeitoGloria, EfeitoGloriaNegativoCargaOuro {
		INSTANCIA;

		@Override
		public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
				Gloria gloria) {
			return new ResultadoEfeitoGloria(false, "efeito negativo fictício", ObjetoJson.empty());
		}
	}

	private static Carta cartaOficial(String id) {
		return CATALOGO.cartas(TipoCarta.GLORIA).stream()
				.filter(carta -> carta.id().equals(id)).findFirst().orElseThrow();
	}

	private static Especialista especialista(String jogador, String cartaId) {
		Carta carta = cartaOficial(cartaId);
		return new Especialista(jogador, carta, carta.detalhes());
	}

	private static Partida cenario() {
		Preparacao preparacao = new Preparacao(CATALOGO, List.of(J1, J2),
				new FixtureFase10.AleatoriedadeNeutra());
		preparacao.escolherNavio(J1, TipoNavio.CARAVELA);
		preparacao.escolherNavio(J2, TipoNavio.ESCUNA);
		Partida partida = new Partida("M-COMISSARIO", List.of(J1, J2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
		partida.rodada();
		partida.registrarMovimento(J1, partida.preparacao().zonaDoPorto("P01"), "P01");
		return partida;
	}

	private static void definirCargaEOuro(Partida partida, List<String> cargas, int ouro) {
		partida.definirEstadoPrivado(J1, ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(cargas))
				.put("ouro", BigDecimal.valueOf(ouro))
				.build());
	}

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static ObjetoJson usarCarta(String id) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_USAR_CARTA_GLORIA)
				.put("carta", id)
				.build();
	}

	private static int numero(ObjetoJson objeto, String chave) {
		return objeto.getNumber(chave).orElse(BigDecimal.ZERO).intValue();
	}

	private static int totalVendaSemComissario() {
		Partida partida = cenario();
		definirCargaEOuro(partida, CARGAS, 100);
		Partida.ResultadoComando venda = enviar(partida, J1, vender(CARGAS.get(0), CARGAS.get(1)));
		assertTrue(venda.aplicado());
		return numero(venda.resultado(), "totalOuros");
	}

	@Test
	void comissarioConcedeDoisOurosPorVendaNasDuasCopiasSemAlterarSemEspecialista() {
		int base = totalVendaSemComissario();
		for (String cartaId : List.of("CARTA-GLORIA-55", "CARTA-GLORIA-56")) {
			Partida com = cenario();
			com.acessoEfeitos().definirEspecialistas(J1, List.of(especialista(J1, cartaId)));
			definirCargaEOuro(com, CARGAS, 100);

			Partida.ResultadoComando venda = enviar(com, J1, vender(CARGAS.get(0), CARGAS.get(1)));

			assertTrue(venda.aplicado(), cartaId);
			assertEquals(base + 2, numero(venda.resultado(), "totalOuros"), cartaId);
			assertEquals(100 + base + 2, com.ouro(J1), cartaId);
			assertEquals(2, numero(venda.resultado(), "bonusComissario"), cartaId);
			assertEquals("COMISSARIO_DE_BORDO",
					venda.resultado().getString("especialistaVenda").orElse(""), cartaId);
			String detalhe = venda.resultado().getString("detalhe").orElse("");
			assertTrue(detalhe.contains("Comissário de bordo"), detalhe);
			assertTrue(detalhe.contains("+2 ouros"), detalhe);
			assertTrue(com.eventos().stream()
					.anyMatch(evento -> evento.detalhePublico().contains("Comissário de bordo")),
					"evento público registra o bônus do Comissário");
		}

		Partida sem = cenario();
		definirCargaEOuro(sem, CARGAS, 100);
		Partida.ResultadoComando vendaSem = enviar(sem, J1, vender(CARGAS.get(0), CARGAS.get(1)));
		assertEquals(base, numero(vendaSem.resultado(), "totalOuros"));
		assertTrue(vendaSem.resultado().getNumber("bonusComissario").isEmpty());
		assertFalse(vendaSem.resultado().getString("detalhe").orElse("").contains("Comissário"));
		assertEquals(100 + base, sem.ouro(J1));
	}

	@Test
	void duasCopiasDoComissarioNaoAcumulamOBonusPorVenda() {
		int base = totalVendaSemComissario();
		Partida partida = cenario();
		partida.acessoEfeitos().definirEspecialistas(J1,
				List.of(especialista(J1, "CARTA-GLORIA-55"), especialista(J1, "CARTA-GLORIA-56")));
		definirCargaEOuro(partida, CARGAS, 100);

		Partida.ResultadoComando venda = enviar(partida, J1, vender(CARGAS.get(0), CARGAS.get(1)));

		assertTrue(venda.aplicado());
		assertEquals(base + 2, numero(venda.resultado(), "totalOuros"), "bônus aplicado uma única vez");
		assertEquals(2, numero(venda.resultado(), "bonusComissario"));
		assertEquals(100 + base + 2, partida.ouro(J1));
	}

	@Test
	void malandragemRespeitaImunidadeDoComissarioNasDuasCopias() {
		for (String cartaId : List.of("CARTA-GLORIA-55", "CARTA-GLORIA-56")) {
			Partida partida = cenario();
			partida.acessoEfeitos().definirEspecialistas(J2, List.of(especialista(J2, cartaId)));
			partida.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-23"));
			int ouroJ1 = partida.ouro(J1);
			int ouroJ2 = partida.ouro(J2);

			RegraJogoException semAlvo = assertThrows(RegraJogoException.class,
					() -> enviar(partida, J1, usarCarta("CARTA-GLORIA-23")), cartaId);

			assertEquals(RegraJogoException.ALVO_INVALIDO, semAlvo.codigo(), cartaId);
			assertTrue(semAlvo.getMessage().contains("comissário"), semAlvo.getMessage());
			assertEquals(ouroJ1, partida.ouro(J1), cartaId);
			assertEquals(ouroJ2, partida.ouro(J2), cartaId);
		}

		Partida semComissario = cenario();
		semComissario.preparacao().adicionarCartaGloria(J1, cartaOficial("CARTA-GLORIA-23"));
		int ouroJ2 = semComissario.ouro(J2);
		assertTrue(enviar(semComissario, J1, usarCarta("CARTA-GLORIA-23")).aplicado());
		assertEquals(ouroJ2 - 5, semComissario.ouro(J2));
	}

	@Test
	void mecanismoGenericoReconheceQualquerCartaDeGloriaNegativaParaCargaOuOuro() {
		assertTrue(ComissarioDeBordo.INSTANCIA instanceof EfeitoVendaEspecialista);
		assertTrue(ComissarioDeBordo.INSTANCIA instanceof ImunidadeGloriaCargaOuroEspecialista);
		assertTrue(ComissarioDeBordo.INSTANCIA instanceof ImunidadeMalandragemEspecialista);
		assertEquals(2, ComissarioDeBordo.INSTANCIA.bonusVenda(null, J1, especialista(J1, "CARTA-GLORIA-55")));
		assertEquals(0, ComissarioDeBordo.INSTANCIA.bonusVenda(null, J1, null));
		assertEquals("Comissário de bordo", ComissarioDeBordo.INSTANCIA.rotuloVenda());
		assertEquals("Comissário de bordo", ComissarioDeBordo.INSTANCIA.rotuloImunidade());
		assertEquals(TipoEspecialista.COMISSARIO_DE_BORDO, ComissarioDeBordo.tipo());

		EfeitoGloria malandragem = Malandragem.INSTANCIA;
		EfeitoGloria neblina = Neblina.INSTANCIA;
		assertTrue(malandragem instanceof EfeitoGloriaNegativoCargaOuro);
		assertFalse(neblina instanceof EfeitoGloriaNegativoCargaOuro);
		assertTrue(ImunidadeGloriaCargaOuroEspecialista.efeitoNegativoCargaOuro(EfeitoCarta.MALANDRAGEM));
		assertFalse(ImunidadeGloriaCargaOuroEspecialista.efeitoNegativoCargaOuro(EfeitoCarta.NEBLINA));

		assertTrue(ImunidadeGloriaCargaOuroEspecialista.protegidoContraEfeito(
				List.of(ComissarioDeBordo.INSTANCIA), EfeitoNegativoGenerico.INSTANCIA),
				"qualquer efeito classificado como negativo herda a imunidade");
		assertFalse(ImunidadeGloriaCargaOuroEspecialista.protegidoContraEfeito(
				List.of(MestreCarpinteiro.INSTANCIA), EfeitoNegativoGenerico.INSTANCIA));
		assertFalse(ImunidadeGloriaCargaOuroEspecialista.protegidoContraEfeito(
				List.of(ComissarioDeBordo.INSTANCIA), Neblina.INSTANCIA),
				"carta que não afeta carga/ouro do alvo não é bloqueada");

		List<Especialista> comissarios = List.of(especialista(J2, "CARTA-GLORIA-55"));
		assertTrue(ImunidadeGloriaCargaOuroEspecialista.jogadorImuneA(comissarios, EfeitoCarta.MALANDRAGEM));
		assertFalse(ImunidadeGloriaCargaOuroEspecialista.jogadorImuneA(comissarios, EfeitoCarta.NEBLINA));
		assertFalse(ImunidadeGloriaCargaOuroEspecialista.jogadorImuneA(
				List.of(especialista(J2, "CARTA-GLORIA-62")), EfeitoCarta.MALANDRAGEM));
		assertEquals("Comissário de bordo",
				ImunidadeGloriaCargaOuroEspecialista.rotuloImunidadeJogador(comissarios,
						EfeitoCarta.MALANDRAGEM));

		assertTrue(ImunidadeEfeitoEspecialista.jogadorImuneA(comissarios, EfeitoCarta.MALANDRAGEM));
		assertTrue(ImunidadeEfeitoEspecialista.algumaImuneA(
				List.of(ComissarioDeBordo.INSTANCIA), EfeitoCarta.MALANDRAGEM));
		assertFalse(ImunidadeEfeitoEspecialista.algumaImuneA(
				List.of(ComissarioDeBordo.INSTANCIA), EfeitoCarta.NEBLINA));
	}
}
