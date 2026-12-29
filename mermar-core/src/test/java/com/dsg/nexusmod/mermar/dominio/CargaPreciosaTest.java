package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.efeito.missao.CargaPreciosa;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Cobre a CARTA-MISSAO-19 (Carga preciosa) conforme o texto-fonte e a D-65. */
class CargaPreciosaTest {

	private static final String MISSAO = "CARTA-MISSAO-19";

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static RegraJogoException recusar(Partida partida, String jogador, ObjetoJson comando) {
		return assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando));
	}

	private static ObjetoJson missao(String operacao, String id) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", id);
		if (operacao != null) {
			builder.put("operacao", operacao);
		}
		return builder.build();
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson vender(String... ids) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of(ids)))
				.build();
	}

	private static void posicionarNoPorto(Partida partida, String jogador, String porto) {
		partida.registrarMovimento(jogador, partida.preparacao().zonaDoPorto(porto), porto);
	}

	private static void avancarParaProximoTurnoDeJ1(Partida partida) {
		enviar(partida, "J1", passar());
		if (!"J1".equals(partida.jogadorAtivo())) {
			enviar(partida, "J2", passar());
		}
		assertEquals("J1", partida.jogadorAtivo());
	}

	private static Missao.Status status(Partida partida, String missaoId) {
		return partida.missoes().stream().filter(m -> m.id().equals(missaoId)).findFirst().orElseThrow()
				.status();
	}

	private static Aleatoriedade ordenar(List<String> missoesPrimeiro) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)) {
					return;
				}
				List<Carta> originais = new ArrayList<>();
				for (T item : lista) {
					originais.add((Carta) item);
				}
				List<Carta> reordenadas = new ArrayList<>();
				if (primeira.tipo() == TipoCarta.MISSAO) {
					for (String id : missoesPrimeiro) {
						originais.stream().filter(carta -> carta.id().equals(id)).findFirst()
								.ifPresent(reordenadas::add);
					}
				}
				for (Carta carta : originais) {
					if (!reordenadas.contains(carta)) {
						reordenadas.add(carta);
					}
				}
				@SuppressWarnings("unchecked")
				List<Carta> destino = (List<Carta>) lista;
				destino.clear();
				destino.addAll(reordenadas);
			}

			@Override
			public int proximoInt(int limite) {
				return 0;
			}
		};
	}

	private static Preparacao preparacaoOficial() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				ordenar(List.of(MISSAO)));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	private static Partida partida(Dado dado) {
		return new Partida("M-CARGA-PRECIOSA", List.of("J1", "J2"), preparacaoOficial(), dado);
	}

	private static Partida partidaComSucesso() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static Partida partidaComFalhaNoTeste() {
		return partida(Dado.comSorteio(() -> FaceDado.UM));
	}

	private static ObjetoJson recursosMissao(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson().getObject("recursos")
				.flatMap(recursos -> recursos.getObject("missao"))
				.orElse(ObjetoJson.empty());
	}

	private static String mensagensPrivadas(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson().getArray("mensagensPrivadas")
				.map(ListaJson::toString).orElse("");
	}

	private static boolean possuiJoias(Partida partida, String jogador) {
		return partida.carga(jogador).stream()
				.anyMatch(carga -> CargaPreciosa.CARGA_JOIAS_ID.equals(carga.id()));
	}

	@Test
	void reivindicarPagaSeguroAntesDoTesteECriaJoiasOcupandoUmEspaco() {
		AtomicInteger ouroDuranteTeste = new AtomicInteger(-1);
		Partida[] referencia = new Partida[1];
		Dado dado = Dado.comSorteio(() -> {
			if (ouroDuranteTeste.get() < 0 && referencia[0] != null) {
				ouroDuranteTeste.set(referencia[0].ouro("J1"));
			}
			return FaceDado.SUCESSO_1;
		});
		Partida partida = partida(dado);
		referencia[0] = partida;
		partida.acessoEfeitos().definirOuro("J1", 20);

		posicionarNoPorto(partida, "J1", "P01");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", missao(null, MISSAO));

		assertTrue(reivindicou.aplicado());
		assertEquals(5, partida.ouro("J1"), "20 − 15 de seguro");
		assertEquals(5, ouroDuranteTeste.get(), "o seguro de 15 ouros é cobrado antes do teste de Influência");
		assertEquals(15, reivindicou.resultado().getNumber("seguroPago").orElseThrow().intValue());
		assertEquals(MISSAO, partida.missaoDoJogador("J1").orElseThrow().id());
		assertTrue(possuiJoias(partida, "J1"));
		assertEquals(1, partida.carga("J1").size(), "as joias ocupam 1 espaço da capacidade");
		assertEquals(2, partida.capacidadeCarga("J1"), "escuna tem 2 espaços de carga");

		ObjetoJson missaoJson = recursosMissao(partida, "J1");
		assertEquals(CargaPreciosa.CARGA_JOIAS_ID, missaoJson.getString("cargaEspecialId").orElse(""));
		String cargaTexto = missaoJson.getString("cargaEspecialTexto").orElse("");
		assertTrue(cargaTexto.contains("Joias da missão"), cargaTexto);
		assertTrue(cargaTexto.contains("Carga preciosa"), cargaTexto);
		assertTrue(cargaTexto.contains("1 espaço"), cargaTexto);
		String efeito = missaoJson.getString("efeitoAtivoTexto").orElse("");
		assertTrue(efeito.contains("Carga preciosa ativa"), efeito);
		assertTrue(efeito.contains("35 ouros") && efeito.contains("25 ouros"), efeito);
		assertTrue(efeito.contains("INGLATERRA"), efeito);
		assertFalse(efeito.contains("CARGA_PRECIOSA"), efeito);
		assertFalse(efeito.contains(MISSAO), efeito);
		assertTrue(mensagensPrivadas(partida, "J1").contains("Carga preciosa"), mensagensPrivadas(partida, "J1"));
	}

	@Test
	void reivindicarComTesteDeInfluenciaFalhoMantemSeguroPagoESemJoias() {
		Partida partida = partidaComFalhaNoTeste();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");

		Partida.ResultadoComando tentativa = enviar(partida, "J1", missao(null, MISSAO));

		assertTrue(tentativa.aplicado());
		assertFalse(tentativa.resultado().getBoolean("sucesso").orElse(true));
		assertEquals(5, partida.ouro("J1"), "seguro de 15 ouros pago e não reembolsado");
		assertEquals(15, tentativa.resultado().getNumber("seguroPago").orElseThrow().intValue());
		assertEquals(5, tentativa.resultado().getNumber("ouro").orElseThrow().intValue());
		assertEquals(Missao.Status.DISPONIVEL, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertFalse(possuiJoias(partida, "J1"), "joias só são criadas com a reivindicação aceita");
		assertTrue(tentativa.detalhe().contains("não reembolsado"), tentativa.detalhe());
	}

	@Test
	void reivindicarComMenosDe15OurosERejeitadoSemDebito() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 14);
		posicionarNoPorto(partida, "J1", "P01");

		RegraJogoException recusa = recusar(partida, "J1", missao(null, MISSAO));

		assertEquals(RegraJogoException.OURO_INSUFICIENTE, recusa.codigo());
		assertTrue(recusa.getMessage().contains("Carga preciosa"), recusa.getMessage());
		assertTrue(recusa.getMessage().contains("15 ouros"), recusa.getMessage());
		assertEquals(14, partida.ouro("J1"), "rejeição não debita ouro");
		assertEquals(Missao.Status.DISPONIVEL, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.carga("J1").isEmpty());
	}

	@Test
	void concluirEmBridgetownPaga35RemoveJoiasELiberaCapacidade() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		assertTrue(possuiJoias(partida, "J1"));
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P14");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", MISSAO));

		assertTrue(concluiu.aplicado());
		assertEquals(35, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(40, partida.ouro("J1"), "5 restantes + 35 da opção A");
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.carga("J1").isEmpty(), "as joias são removidas ao concluir");
		assertFalse(possuiJoias(partida, "J1"));
		assertEquals(2, partida.capacidadeCarga("J1"), "capacidade liberada");
		assertTrue(concluiu.resultado().getString("destinoJoias").orElse("").contains("Joias da missão"));
		assertTrue(concluiu.resultado().getString("efeitoEncerradoTexto").orElse("").contains("Carga preciosa"));
		assertTrue(mensagensPrivadas(partida, "J1").contains("Carga preciosa"), mensagensPrivadas(partida, "J1"));
	}

	@Test
	void concluirEmPortoFrancesPaga25ERecompensaINGLATERRA() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P06");

		Partida.ResultadoComando concluiu = enviar(partida, "J1", missao("CONCLUIR", MISSAO));

		assertTrue(concluiu.aplicado());
		assertEquals(25, concluiu.resultado().getNumber("ouroRecebido").orElseThrow().intValue());
		assertEquals(30, partida.ouro("J1"), "5 restantes + 25 da opção B");
		assertEquals("INGLATERRA", concluiu.resultado().getString("recompensaNacao").orElse(""));
		assertEquals(1, partida.tabuleiro().recompensa("J1", Nacao.INGLATERRA));
		assertEquals(Missao.Status.CONCLUIDA, status(partida, MISSAO));
		assertTrue(partida.carga("J1").isEmpty(), "as joias são removidas ao devolver");
		assertFalse(possuiJoias(partida, "J1"));
		assertTrue(concluiu.resultado().getString("destinoJoias").orElse("").contains("Joias da missão"));
	}

	@Test
	void perderJoiasComoCargaFracassaMissaoELiberaCapacidade() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		partida.definirAleatoriedade(limite -> 0);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		int ouroAposReivindicar = partida.ouro("J1");
		assertTrue(possuiJoias(partida, "J1"));

		partida.acessoEfeitos().aplicarUmPontoDanoParticipante("J1", LocalImpacto.CARGA);
		partida.acessoEfeitos().aplicarUmPontoDanoParticipante("J1", LocalImpacto.CARGA);

		assertEquals(Missao.Status.DESCARTADA, status(partida, MISSAO));
		assertTrue(partida.missaoDoJogador("J1").isEmpty());
		assertTrue(partida.carga("J1").isEmpty(), "joias descartadas como carga comum");
		assertEquals(ouroAposReivindicar, partida.ouro("J1"), "falha não paga recompensa");
		String privado = mensagensPrivadas(partida, "J1");
		assertTrue(privado.contains("Carga preciosa"), privado);
		assertTrue(privado.contains("joias foram perdidas como carga"), privado);
		assertTrue(partida.eventos().stream().anyMatch(evento -> "MISSAO".equals(evento.acao())
				&& evento.detalhePublico().contains("Carga preciosa")
				&& evento.detalhePublico().contains("joias foram perdidas como carga")),
				"evento público deve registrar a falha com o nome da carta");
		partida.acessoEfeitos().repararDanosJogador("J1", 2);
		assertEquals(2, partida.capacidadeCarga("J1"), "capacidade liberada após a missão fracassar");
	}

	@Test
	void tentativaDeConclusaoEmPortoInvalidoERejeitada() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);
		posicionarNoPorto(partida, "J1", "P02");
		int ouroAntes = partida.ouro("J1");

		RegraJogoException recusa = recusar(partida, "J1", missao("CONCLUIR", MISSAO));

		assertEquals(RegraJogoException.MISSAO_PORTO_INVALIDO, recusa.codigo());
		assertTrue(recusa.getMessage().contains("Carga preciosa"), recusa.getMessage());
		assertEquals(ouroAntes, partida.ouro("J1"));
		assertEquals(Missao.Status.REIVINDICADA, status(partida, MISSAO));
		assertTrue(possuiJoias(partida, "J1"));
	}

	@Test
	void vendaDeJoiasDaMissaoERejeitada() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		avancarParaProximoTurnoDeJ1(partida);

		RegraJogoException recusa = recusar(partida, "J1",
				vender(CargaPreciosa.CARGA_JOIAS_ID));

		assertEquals(RegraJogoException.VENDA_INVALIDA, recusa.codigo());
		assertTrue(recusa.getMessage().contains("Carga preciosa"), recusa.getMessage());
		assertTrue(recusa.getMessage().contains("não podem ser vendidas"), recusa.getMessage());
		assertTrue(possuiJoias(partida, "J1"));
	}

	@Test
	void encerramentoForcadoDaMissaoRemoveJoiasELiberaCapacidade() {
		Partida partida = partidaComSucesso();
		partida.acessoEfeitos().definirOuro("J1", 20);
		posicionarNoPorto(partida, "J1", "P01");
		assertTrue(enviar(partida, "J1", missao(null, MISSAO)).aplicado());
		Missao missao = partida.missaoDoJogador("J1").orElseThrow();
		assertTrue(possuiJoias(partida, "J1"));

		partida.acessoEfeitos().falharMissao(missao, "J1", "teste de falha forçado");

		assertEquals(Missao.Status.DESCARTADA, status(partida, MISSAO));
		assertTrue(partida.carga("J1").isEmpty());
		assertFalse(possuiJoias(partida, "J1"));
		assertTrue(mensagensPrivadas(partida, "J1").contains("capacidade foi liberada"),
				mensagensPrivadas(partida, "J1"));
	}
}
