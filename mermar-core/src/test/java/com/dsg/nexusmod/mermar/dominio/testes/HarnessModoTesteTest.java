package com.dsg.nexusmod.mermar.dominio.testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.EncerramentoImediato;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rodada;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class HarnessModoTesteTest {

	@Test
	void negacaoDoModoTestePreservaCodigoMensagemESemEfeitos() {
		PortaFake porta = new PortaFake();
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);

		RegraJogoException carta = assertThrows(RegraJogoException.class,
				() -> harness.adicionarCarta("J1", 1, ObjetoJson.builder().build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, carta.codigo());
		assertEquals("Adicionar cartas ao inventário só está disponível no modo teste", carta.getMessage());

		RegraJogoException recurso = assertThrows(RegraJogoException.class,
				() -> harness.adicionarRecurso("J1", 2, ObjetoJson.builder().build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, recurso.codigo());
		assertEquals("Adicionar recursos só está disponível no modo teste", recurso.getMessage());

		RegraJogoException evento = assertThrows(RegraJogoException.class,
				() -> harness.escolherEvento("J1", 3, ObjetoJson.builder().build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, evento.codigo());
		assertEquals("A escolha manual de evento só está disponível no modo teste", evento.getMessage());

		assertEquals(3, porta.rejeicoes.size());
		assertTrue(porta.eventos.isEmpty());
		assertTrue(porta.mensagens.isEmpty());
		assertTrue(porta.resultados.isEmpty());
		assertEquals(0, porta.versao);
	}

	@Test
	void prepararSelecaoEventoPublicaDisponiveisOuEncerraPorSemEvento() {
		PortaFake porta = new PortaFake();
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);
		Rodada semCarta = new Rodada(1, List.of("J1"));
		semCarta.registrarEtapa(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, "");
		assertTrue(harness.prepararSelecaoEvento(semCarta));
		assertEquals(EncerramentoImediato.SEM_CARTA_EVENTO, porta.motivoEncerramento);
		assertEquals("sem_carta", semCarta.etapas().get(1).detalhe());

		Carta evento = new Carta("EV-1", TipoCarta.EVENTO, "Evento", false, true);
		porta.cartasEvento.add(evento);
		Rodada comCarta = new Rodada(2, List.of("J1"));
		comCarta.registrarEtapa(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, "");
		assertTrue(harness.prepararSelecaoEvento(comCarta));
		assertEquals(List.of(evento), porta.selecao);
	}

	@Test
	void prepararSelecaoEventoIgnoraEscolhaManualSemSelecaoManualDeCapitaes() {
		PortaFake porta = new PortaFake();
		porta.selecaoManualCapitaes = false;
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);
		harness.definir(true);
		porta.cartasEvento.add(new Carta("EV-1", TipoCarta.EVENTO, "Evento", false, true));
		Rodada rodada = new Rodada(1, List.of("J1"));
		rodada.registrarEtapa(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, "");

		assertFalse(harness.prepararSelecaoEvento(rodada));
		assertTrue(porta.selecao.isEmpty());
		assertEquals("", porta.motivoEncerramento);
		assertEquals(1, rodada.etapas().size());
	}

	@Test
	void escolherEventoExigeAnfitriaoEIniciaEventoSelecionado() {
		PortaFake porta = new PortaFake();
		Carta evento = new Carta("EV-1", TipoCarta.EVENTO, "Evento", false, true);
		porta.cartasEvento.add(evento);
		porta.selecao = List.of(evento);
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);
		harness.definir(true);

		RegraJogoException negado = assertThrows(RegraJogoException.class,
				() -> harness.escolherEvento("J2", 1, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ESCOLHER_EVENTO).put("evento", "EV-1").build()));
		assertEquals(RegraJogoException.NAO_ANFITRIAO, negado.codigo());
		assertEquals("Somente o anfitrião escolhe o evento no modo teste", negado.getMessage());

		ObjetoJson resultado = harness.escolherEvento("J1", 1, ObjetoJson.builder()
				.put("acao", AcoesModoTeste.ESCOLHER_EVENTO).put("evento", "EV-1").build());
		assertTrue(porta.selecao.isEmpty());
		assertEquals("EV-1", porta.eventoIniciado.id());
		assertEquals(AcoesModoTeste.ESCOLHER_EVENTO, resultado.getString("acao").orElse(""));
		assertEquals("EV-1", resultado.getString("evento").orElse(""));
		assertTrue(resultado.getBoolean("aplicado").orElse(false));
		assertEquals("Evento escolhido no modo teste: EV-1", resultado.getString("detalhe").orElse(""));
		assertEquals(List.of("ESCOLHER_EVENTO|Evento escolhido no modo teste: EV-1"), porta.eventos);
		assertEquals(1, porta.resultados.size());
		assertEquals(1, porta.versao);
	}

	@Test
	void adicionarRecursoOuroECargaPreservamResultadoEValidacao() {
		PortaFake porta = new PortaFake();
		porta.ouros.put("J1", 10);
		Carta carga = new Carta("CG-1", TipoCarta.CARGA, "Carga", false, true);
		porta.catalogo.add(carga);
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);
		harness.definir(true);

		ObjetoJson ouro = harness.adicionarRecurso("J1", 1, ObjetoJson.builder()
				.put("acao", AcoesModoTeste.ADICIONAR_RECURSO_TESTE)
				.put("tipo", "OURO").put("quantidade", BigDecimal.valueOf(5)).build());
		assertEquals(15, porta.ouros.get("J1"));
		assertEquals("OURO", ouro.getString("tipo").orElse(""));
		assertEquals("5 ouro(s) adicionado(s) ao inventário (modo teste)",
				ouro.getString("detalhe").orElse(""));
		assertEquals(List.of("J1|5 ouro(s) adicionado(s) ao inventário (modo teste)"), porta.mensagens);
		assertEquals(List.of("ADICIONAR_RECURSO_TESTE|Recurso adicionado ao inventário (modo teste)"),
				porta.eventos);

		ObjetoJson cargaResultado = harness.adicionarRecurso("J1", 2, ObjetoJson.builder()
				.put("acao", AcoesModoTeste.ADICIONAR_RECURSO_TESTE)
				.put("tipo", "CARGA").put("carta", "CG-1").put("quantidade", BigDecimal.ONE).build());
		assertEquals("Carga adicionada ao inventário (modo teste): CG-1",
				cargaResultado.getString("detalhe").orElse(""));
		assertEquals("ACUCAR", porta.cargas.get("J1").get(0).mercadoria());

		RegraJogoException quantidade = assertThrows(RegraJogoException.class,
				() -> harness.adicionarRecurso("J1", 3, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ADICIONAR_RECURSO_TESTE)
						.put("tipo", "OURO").put("quantidade", BigDecimal.ZERO).build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, quantidade.codigo());
		assertEquals("Informe uma quantidade válida de ouro", quantidade.getMessage());
		assertEquals(15, porta.ouros.get("J1"));

		porta.capacidade = 1;
		RegraJogoException cheio = assertThrows(RegraJogoException.class,
				() -> harness.adicionarRecurso("J1", 4, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ADICIONAR_RECURSO_TESTE)
						.put("tipo", "CARGA").put("carta", "CG-1").build()));
		assertEquals(RegraJogoException.COMPRA_INVALIDA, cheio.codigo());
		assertEquals("Sem espaço livre no porão", cheio.getMessage());
	}

	@Test
	void adicionarCartaDeTesteDelegarAlvoEExigeAnfitriaoParaOutroJogador() {
		PortaFake porta = new PortaFake();
		Carta gloria = new Carta("GL-1", TipoCarta.GLORIA, "Glória", false, true);
		porta.catalogo.add(gloria);
		HarnessModoTeste harness = new HarnessModoTeste(new ModoTeste(), porta);
		harness.definir(true);

		ObjetoJson resultado = harness.adicionarCarta("J1", 1, ObjetoJson.builder()
				.put("acao", AcoesModoTeste.ADICIONAR_CARTA_TESTE)
				.put("tipo", "GLORIA").put("carta", "GL-1").build());
		assertEquals("J1", resultado.getString("jogadorAlvo").orElse(""));
		assertEquals("GL-1", resultado.getString("carta").orElse(""));
		assertEquals("GLORIA", resultado.getString("tipo").orElse(""));
		assertTrue(resultado.getBoolean("aplicado").orElse(false));
		assertEquals(List.of("GL-1"), porta.gloria.get("J1").stream().map(Carta::id).toList());
		assertEquals(List.of("J1|Carta de glória adicionada ao inventário de J1 (modo teste): GL-1"),
				porta.mensagens);

		RegraJogoException naoAnfitriao = assertThrows(RegraJogoException.class,
				() -> harness.adicionarCarta("J2", 1, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ADICIONAR_CARTA_TESTE)
						.put("tipo", "GLORIA").put("carta", "GL-1").put("jogador", "J1").build()));
		assertEquals(RegraJogoException.NAO_ANFITRIAO, naoAnfitriao.codigo());
		assertEquals("Somente o anfitrião pode adicionar cartas ao inventário de outro jogador",
				naoAnfitriao.getMessage());

		RegraJogoException tipoInvalido = assertThrows(RegraJogoException.class,
				() -> harness.adicionarCarta("J1", 2, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ADICIONAR_CARTA_TESTE)
						.put("tipo", "CARGA").put("carta", "CG-1").build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, tipoInvalido.codigo());
		assertEquals("Tipo de carta não permitido no modo teste: CARGA", tipoInvalido.getMessage());

		RegraJogoException duplicada = assertThrows(RegraJogoException.class,
				() -> harness.adicionarCarta("J1", 3, ObjetoJson.builder()
						.put("acao", AcoesModoTeste.ADICIONAR_CARTA_TESTE)
						.put("tipo", "GLORIA").put("carta", "GL-1").build()));
		assertEquals(RegraJogoException.COMANDO_INVALIDO, duplicada.codigo());
		assertEquals("Carta de glória já está no inventário de J1: GL-1", duplicada.getMessage());
	}

	private static final class PortaFake implements PortaModoTeste {

		final List<String> eventos = new ArrayList<>();
		final List<String> mensagens = new ArrayList<>();
		final List<ObjetoJson> resultados = new ArrayList<>();
		final List<RegraJogoException> rejeicoes = new ArrayList<>();
		final List<Carta> catalogo = new ArrayList<>();
		final List<Carta> cartasEvento = new ArrayList<>();
		final Map<String, List<Carta>> gloria = new HashMap<>();
		final Map<String, List<Carga>> cargas = new HashMap<>();
		final Map<String, Integer> ouros = new HashMap<>();
		List<Carta> selecao = List.of();
		Carta eventoIniciado;
		String motivoEncerramento = "";
		boolean rodadaAguardando = true;
		boolean rebaralharEventos;
		boolean selecaoManualCapitaes = true;
		int capacidade = 2;
		int versao;

		@Override
		public RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem) {
			RegraJogoException erro = new RegraJogoException(codigo, mensagem);
			rejeicoes.add(erro);
			return erro;
		}

		@Override
		public String anfitriaoId() {
			return "J1";
		}

		@Override
		public void validarJogador(String jogadorId) {
			if (!"J1".equals(jogadorId) && !"J2".equals(jogadorId)) {
				throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
						"Jogador não pertence à partida: " + jogadorId);
			}
		}

		@Override
		public boolean partidaEmAndamento() {
			return true;
		}

		@Override
		public boolean selecaoManualCapitaes() {
			return selecaoManualCapitaes;
		}

		@Override
		public List<Carta> cartasEventoDisponiveis() {
			return List.copyOf(cartasEvento);
		}

		@Override
		public boolean rebaralharEventosAoEsgotar() {
			return rebaralharEventos;
		}

		@Override
		public void recomporEventosDescartados() {
		}

		@Override
		public void definirSelecaoEventoPendente(List<Carta> cartas) {
			selecao = List.copyOf(cartas);
		}

		@Override
		public List<Carta> selecaoEventoPendente() {
			return selecao;
		}

		@Override
		public boolean rodadaAguardandoEvento() {
			return rodadaAguardando;
		}

		@Override
		public Optional<Carta> retirarCartaEvento(String cartaId) {
			for (int i = 0; i < cartasEvento.size(); i++) {
				if (cartasEvento.get(i).id().equals(cartaId)) {
					return Optional.of(cartasEvento.remove(i));
				}
			}
			return Optional.empty();
		}

		@Override
		public void iniciarEventoDaRodada(Carta carta) {
			eventoIniciado = carta;
		}

		@Override
		public void finalizarPorEncerramentoImediato(String motivo) {
			motivoEncerramento = motivo;
		}

		@Override
		public int ouroDe(String jogadorId) {
			return ouros.getOrDefault(jogadorId, 0);
		}

		@Override
		public void definirOuro(String jogadorId, int ouro) {
			ouros.put(jogadorId, ouro);
		}

		@Override
		public List<Carga> cargaDe(String jogadorId) {
			return List.copyOf(cargas.getOrDefault(jogadorId, List.of()));
		}

		@Override
		public int capacidadeDeCarga(String jogadorId) {
			return capacidade;
		}

		@Override
		public Optional<Carta> retirarCartaCargaDisponivel(String cartaId) {
			for (int i = 0; i < catalogo.size(); i++) {
				Carta carta = catalogo.get(i);
				if (carta.tipo() == TipoCarta.CARGA && carta.id().equals(cartaId)) {
					catalogo.remove(i);
					return Optional.of(carta);
				}
			}
			return Optional.empty();
		}

		@Override
		public void adicionarCarga(String jogadorId, Carga carga) {
			cargas.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(carga);
		}

		@Override
		public String mercadoriaDaCargaId(String cartaId) {
			return "ACUCAR";
		}

		@Override
		public Optional<Carta> cartaDoCatalogo(TipoCarta tipo, String cartaId) {
			return catalogo.stream()
					.filter(carta -> carta.tipo() == tipo && carta.id().equals(cartaId))
					.findFirst();
		}

		@Override
		public List<Carta> cartasGloria(String jogadorId) {
			return List.copyOf(gloria.getOrDefault(jogadorId, List.of()));
		}

		@Override
		public List<Rumor> rumoresSecretos(String jogadorId) {
			return List.of();
		}

		@Override
		public String adicionarCartaMissaoTeste(String jogadorId, Carta carta) {
			return "Missão adicionada ao inventário de " + jogadorId + " (modo teste): " + carta.id();
		}

		@Override
		public String adicionarCartaGloriaTeste(String jogadorId, Carta carta) {
			gloria.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(carta);
			return "Carta de glória adicionada ao inventário de " + jogadorId + " (modo teste): "
					+ carta.id();
		}

		@Override
		public String adicionarCartaRumorTeste(String jogadorId, Carta carta) {
			return "Rumor adicionado ao inventário de " + jogadorId + " (modo teste): " + carta.id();
		}

		@Override
		public void registrarEvento(long sequencia, String jogadorId, String acao, String detalhe) {
			eventos.add(acao + "|" + detalhe);
		}

		@Override
		public void registrarMensagemPrivada(String jogadorId, String detalhe) {
			mensagens.add(jogadorId + "|" + detalhe);
		}

		@Override
		public void registrarResultado(String jogadorId, long sequencia, ObjetoJson resultado) {
			resultados.add(resultado);
		}

		@Override
		public void incrementarVersao() {
			versao++;
		}

		@Override
		public int rodadaNumero() {
			return 2;
		}

		@Override
		public String jogadorAtivo() {
			return "J1";
		}

		@Override
		public int acoesRestantes() {
			return 3;
		}
	}
}
