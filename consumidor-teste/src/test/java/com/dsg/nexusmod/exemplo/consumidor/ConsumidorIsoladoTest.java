package com.dsg.nexusmod.exemplo.consumidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.PreparacaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.AcaoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.CoordenadorFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.ContextoTelasFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EstadoFluxoJogo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.EtapaFluxo;
import com.dsg.nexusmod.mermar.aplicacao.fluxo.VisaoFluxo;
import com.dsg.nexusmod.mermar.aplicacao.porta.AdaptadorPartidaLocal;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.aplicacao.porta.OuvintePartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.PortaPartida;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Consumidor isolado da biblioteca {@code mermar-core}. Não possui o plugin,
 * o host NexusMod, Swing ou transporte de rede no classpath; exercita apenas a
 * API pública (casos de uso, modelos/eventos/controllers neutros e fluxo
 * compartilhável) usando o JAR do núcleo e catálogo por contrato documentado.
 */
class ConsumidorIsoladoTest {

	private static final String JOGADOR_1 = "J1";
	private static final String JOGADOR_2 = "J2";

	private static final class AleatoriedadeDeterministica implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// preserva a ordem para tornar a preparação determinística
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static final class ClienteApresentacao implements OuvinteTelaPartida, AutoCloseable {

		private final String jogadorId;
		private final PortaPartida porta;
		private final ControladorPartida controlador;
		private final Assinatura assinaturaPorta;
		private final Assinatura assinaturaController;
		private final List<ModeloResultado> resultados = new ArrayList<>();
		private final List<ErroJogo> erros = new ArrayList<>();
		private final List<ModeloPartida> modelos = new ArrayList<>();
		private ResultadoJogo ultimoResultado;

		ClienteApresentacao(ServicoPartida servico, String jogadorId) {
			this.jogadorId = jogadorId;
			this.porta = new AdaptadorPartidaLocal(servico, jogadorId, Runnable::run);
			this.controlador = new ControladorPartida(intencao -> {
				ultimoResultado = porta.executar(intencao);
				return ultimoResultado.sequencia();
			});
			this.assinaturaController = controlador.assinar(this);
			this.assinaturaPorta = porta.assinar(new OuvintePartida() {
				@Override
				public void aoReceberVisao(VisaoJogador visao,
						com.dsg.nexusmod.mermar.dominio.SalaSnapshot sala) {
					controlador.atualizarVisao(visao, sala);
				}

				@Override
				public void aoReceberResultado(ResultadoJogo resultado) {
					controlador.receberResultado(resultado);
				}

				@Override
				public void aoReceberErro(ErroJogo erro) {
					controlador.receberErro(erro);
				}

				@Override
				public void aoMudarConexao(EstadoConexao estado, String detalhe) {
					controlador.atualizarConexao(estado, detalhe);
				}
			});
			controlador.atualizarVisao(servico.visaoPara(jogadorId), null);
		}

		String jogadorId() {
			return jogadorId;
		}

		ModeloPartida modelo() {
			return controlador.modeloAtual();
		}

		List<ModeloResultado> resultados() {
			return List.copyOf(resultados);
		}

		List<ErroJogo> erros() {
			return List.copyOf(erros);
		}

		List<ModeloPartida> modelos() {
			return List.copyOf(modelos);
		}

		ResultadoJogo despachar(EventoJogo evento) throws IOException {
			ultimoResultado = null;
			controlador.despachar(evento);
			return ultimoResultado;
		}

		void sincronizar(ServicoPartida servico) {
			controlador.atualizarVisao(servico.visaoPara(jogadorId), null);
		}

		@Override
		public void aoAtualizarPartida(ModeloPartida modelo) {
			modelos.add(modelo);
		}

		@Override
		public void aoReceberResultado(ModeloResultado resultado) {
			resultados.add(resultado);
		}

		@Override
		public void aoReceberErro(ErroJogo erro) {
			erros.add(erro);
		}

		@Override
		public void close() {
			assinaturaPorta.cancelar();
			assinaturaController.cancelar();
			porta.close();
		}
	}

	@Test
	void artefatoDoNucleoCarregaCatalogoSemPluginHostOuTransporte() {
		String classpath = System.getProperty("java.class.path");
		String nomeJarNucleo = null;
		for (String entrada : classpath.split(File.pathSeparator)) {
			String normalizado = entrada.replace('\\', '/');
			String nome = new File(entrada).getName();
			if (nome.startsWith("mermar-core-") && nome.endsWith(".jar")) {
				nomeJarNucleo = nome;
			}
			assertFalse(normalizado.contains("/plugin-mermar-"),
					"JAR do plugin não pode estar no classpath: " + entrada);
			assertFalse(normalizado.contains("/plugin-mermar/target/"),
					"classes de produção do plugin não podem estar no classpath: " + entrada);
			assertFalse(normalizado.contains("/mermar-rede-"),
					"o núcleo não deve arrastar o adaptador de rede: " + entrada);
			assertFalse(normalizado.contains("/nexusmod-api-"),
					"o núcleo não deve arrastar o host: " + entrada);
			assertFalse(normalizado.contains("/pf4j-"), "PF4J não deve estar no classpath: " + entrada);
		}
		assertNotNull(nomeJarNucleo, "o consumidor deve depender do JAR do núcleo: " + classpath);

		URL mapa = ConsumidorIsoladoTest.class.getClassLoader().getResource("mermar/catalogos/mapa.xml");
		assertNotNull(mapa, "o catálogo deve vir dos recursos declarados do JAR do núcleo");
		assertTrue(mapa.toString().startsWith("jar:") && mapa.toString().contains(nomeJarNucleo),
				"recurso deve ser lido do JAR do núcleo, sem caminho acidental: " + mapa);
		assertTrue(Catalogo.class.getProtectionDomain().getCodeSource().getLocation().toString()
				.endsWith(nomeJarNucleo));

		assertThrows(ClassNotFoundException.class,
				() -> Class.forName("com.dsg.nexusmod.mermar.MermarPlugin"));
		assertThrows(ClassNotFoundException.class,
				() -> Class.forName("com.dsg.nexusmod.mermar.rede.Protocolo"));
		assertThrows(ClassNotFoundException.class,
				() -> Class.forName("com.dsg.nexusmod.json.JsonObject"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.pf4j.Plugin"));

		Catalogo catalogo = CatalogoXml.carregar(ConsumidorIsoladoTest.class.getClassLoader());
		assertTrue(catalogo.totalItens() > 0);
		assertTrue(catalogo.capitaes().size() >= 2);
		assertTrue(catalogo.mapa() != null && catalogo.mapa().zonas().size() == Preparacao.QUANTIDADE_ZONAS);
	}

	@Test
	void partidaRepresentativaComPreparacaoDecisaoTurnoERegraETermino() throws IOException {
		Partida partida = novaPartida();
		ServicoPartida servico = ServicoPartida.de(partida);
		try (ClienteApresentacao j1 = new ClienteApresentacao(servico, JOGADOR_1);
				ClienteApresentacao j2 = new ClienteApresentacao(servico, JOGADOR_2)) {
			assertFalse(partida.preparacao().revelada());

			// Preparação: escolha secreta de embarcação pelo controller neutro.
			assertTrue(j1.despachar(new EventoJogo.EscolherNavio(null, TipoNavio.ESCUNA.name())).aplicado());
			VisaoJogador preparacaoJ1 = servico.visaoPara(JOGADOR_1);
			VisaoJogador preparacaoJ2 = servico.visaoPara(JOGADOR_2);
			assertEquals(preparacaoJ1.visaoPublica().paraJson(), preparacaoJ2.visaoPublica().paraJson());
			String capitaoJ1 = capitaoIdDaPreparacao(preparacaoJ1);
			String capitaoJ2 = capitaoIdDaPreparacao(preparacaoJ2);
			assertFalse(capitaoJ1.isBlank());
			assertFalse(capitaoJ2.isBlank());
			assertNotEquals(capitaoJ1, capitaoJ2);
			assertFalse(preparacaoJ1.paraDocumento().toString().contains(capitaoJ2));
			assertFalse(preparacaoJ2.paraDocumento().toString().contains(capitaoJ1));
			assertFalse(preparacaoJ1.visaoPublica().paraJson().toString().contains(capitaoJ1),
					"antes da revelação a visão pública não expõe capitães secretos");

			assertTrue(j2.despachar(new EventoJogo.EscolherNavio(null, TipoNavio.CARAVELA.name())).aplicado());
			assertTrue(partida.preparacao().revelada());
			sincronizar(j1, j2, servico);

			String ativo = servico.jogadorAtivo();
			assertTrue(ativo.equals(JOGADOR_1) || ativo.equals(JOGADOR_2));
			String outro = ativo.equals(JOGADOR_1) ? JOGADOR_2 : JOGADOR_1;
			ClienteApresentacao clienteAtivo = cliente(j1, j2, ativo);
			ClienteApresentacao clienteOutro = cliente(j1, j2, outro);
			assertTrue(clienteAtivo.modelo().preparacao().revelada());
			assertEquals(3, clienteAtivo.modelo().acoesRestantes());

			// Ação pendente: resumo de início de turno.
			Partida.ResumoInicioTurno resumo = servico.resumoInicioTurno(ativo).orElseThrow();
			assertFalse(resumo.lido());
			CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
			assertEtapa(fluxo, clienteAtivo.modelo(), EtapaFluxo.RESUMO_INICIO_TURNO,
					AcaoFluxo.ABRIR);
			assertTrue(clienteAtivo.despachar(new EventoJogo.ConfirmarResumo(resumo.id())).aplicado());
			sincronizar(j1, j2, servico);
			assertEtapa(fluxo, clienteAtivo.modelo(), EtapaFluxo.TABULEIRO, AcaoFluxo.MANTER);

			// Decisão pendente autorizada (janela do agregado) resolvida pelo controller.
			partida.definirDecisaoPendente("DEC-CONS-1", ativo, "Escolha pendente do turno",
					List.of("A", "B"));
			sincronizar(j1, j2, servico);
			Partida.DecisaoPendente decisao = servico.decisaoPendente().orElseThrow();
			assertEquals(ativo, decisao.jogadorId());
			assertEquals("DEC-CONS-1", decisao.id());
			assertNotNull(clienteAtivo.modelo().decisaoPendente());
			assertEquals(decisao.id(), clienteAtivo.modelo().decisaoPendente().id());
			assertFalse(clienteOutro.modelo().decisaoPendente() != null
					&& decisao.id().equals(clienteOutro.modelo().decisaoPendente().id()));
			EstadoFluxoJogo estadoDecisao = fluxo.avaliar(visaoFluxo(clienteAtivo.modelo()),
					ContextoTelasFluxo.nenhum());
			assertEquals(EtapaFluxo.TABULEIRO, estadoDecisao.etapa());
			assertTrue(estadoDecisao.temOpcaoDisponivel("A"));
			assertTrue(estadoDecisao.codigosBloqueio().contains("DECISAO_PENDENTE"));
			assertTrue(clienteAtivo.despachar(new EventoJogo.ResolverDecisao(decisao.id(), "A")).aplicado());
			sincronizar(j1, j2, servico);
			assertTrue(servico.decisaoPendente().isEmpty());
			assertTrue(clienteAtivo.modelo().decisaoPendente() == null
					|| clienteAtivo.modelo().decisaoPendente().id().isBlank());

			// Erro de regra: comando inválido é rejeitado pelo agregado e chega como erro tipado.
			PosicaoNavio posicaoAntes = partida.posicaoNavio(ativo);
			long sequenciaAntes = servico.ultimaSequencia(ativo);
			RegraJogoException erro = assertThrows(RegraJogoException.class,
					() -> clienteAtivo.despachar(new EventoJogo.Mover("Z99", "")));
			assertEquals(RegraJogoException.MOVIMENTO_INVALIDO, erro.codigo());
			assertEquals(sequenciaAntes + 1, servico.ultimaSequencia(ativo));
			assertEquals(posicaoAntes, partida.posicaoNavio(ativo));
			assertFalse(clienteAtivo.erros().isEmpty());
			assertEquals(RegraJogoException.MOVIMENTO_INVALIDO,
					clienteAtivo.erros().get(clienteAtivo.erros().size() - 1).codigo());
			assertFalse(clienteAtivo.resultados().isEmpty());

			// Ação válida e avanço de turno.
			List<PosicaoNavio> destinos = servico.destinosMovimento(ativo);
			assertFalse(destinos.isEmpty());
			PosicaoNavio destino = destinos.get(0);
			assertTrue(clienteAtivo.despachar(new EventoJogo.Mover(destino.zonaId(), destino.portoId()))
					.aplicado());
			assertEquals(destino, partida.posicaoNavio(ativo));
			assertTrue(clienteAtivo.despachar(new EventoJogo.Passar()).aplicado());
			assertEquals(outro, servico.jogadorAtivo());
			sincronizar(j1, j2, servico);
			Partida.ResumoInicioTurno resumoOutro = servico.resumoInicioTurno(outro).orElseThrow();
			assertFalse(resumoOutro.lido());
			assertTrue(clienteOutro.despachar(new EventoJogo.ConfirmarResumo(resumoOutro.id())).aplicado());
			sincronizar(j1, j2, servico);

			// Conclusão: declaração de vitória por autoridade e fim da rodada.
			// A declaração só é aceita na vez do próprio jogador.
			String declarante = servico.jogadorAtivo();
			partida.tabuleiro().adicionarGloria(declarante, 5);
			partida.anunciarEnterroOuro(declarante, 100);
			sincronizar(j1, j2, servico);
			VisaoJogador visaoDeclarante = servico.visaoPara(declarante);
			String naoDeclarante = declarante.equals(JOGADOR_1) ? JOGADOR_2 : JOGADOR_1;
			VisaoJogador visaoNaoDeclarante = servico.visaoPara(naoDeclarante);
			assertEquals(100, ouroEnterradoPrivado(visaoDeclarante));
			assertEquals(0, ouroEnterradoPrivado(visaoNaoDeclarante));
			assertFalse(visaoNaoDeclarante.visaoPublica().paraJson().toString().contains("quantidadeEnterrada"));
			assertTrue(partida.podeDeclararVitoria(declarante));
			ResultadoJogo declaracao = cliente(j1, j2, declarante)
					.despachar(new EventoJogo.DeclararVitoria());
			assertTrue(declaracao.aplicado());
			assertTrue(declaracao.objeto("declaracaoVitoria").isPresent());
			assertFalse(servico.encerrada());

			int passos = 0;
			while (!servico.encerrada() && passos++ < 4) {
				String quem = servico.jogadorAtivo();
				assertTrue(cliente(j1, j2, quem).despachar(new EventoJogo.Passar()).aplicado());
				sincronizar(j1, j2, servico);
			}
			assertTrue(servico.encerrada());
			assertEquals("ENCERRADA", clienteAtivo.modelo().estado());
			assertTrue(j1.modelo().encerrada());
			assertTrue(j2.modelo().encerrada());
			assertTrue(clienteAtivo.modelo().publica().getObject("resultado").isPresent());
			assertTrue(clienteOutro.modelo().publica().getObject("resultado").isPresent());
			Partida.ResultadoPartida resultado = partida.resultadoFinal().orElseThrow();
			assertEquals(Partida.CONDICAO_DECLARACAO_VITORIA, resultado.condicaoEncerramento());
			assertEquals(List.of(declarante), resultado.vencedores());
			assertEtapaEncerrada(clienteAtivo.modelo());
		}
	}

	@Test
	void vistasAutorizadasDeDoisJogadoresIsolamPreparacaoEDecisao() throws IOException {
		Partida partida = novaPartida();
		ServicoPartida servico = ServicoPartida.de(partida);
		try (ClienteApresentacao j1 = new ClienteApresentacao(servico, JOGADOR_1);
				ClienteApresentacao j2 = new ClienteApresentacao(servico, JOGADOR_2)) {
			j1.despachar(new EventoJogo.EscolherNavio(null, TipoNavio.ESCUNA.name()));
			VisaoJogador visaoJ1 = servico.visaoPara(JOGADOR_1);
			VisaoJogador visaoJ2 = servico.visaoPara(JOGADOR_2);
			assertEquals(visaoJ1.visaoPublica().paraJson(), visaoJ2.visaoPublica().paraJson());
			assertThrows(IllegalArgumentException.class, () -> visaoJ1.paraJogador(JOGADOR_2));
			assertThrows(IllegalArgumentException.class, () -> visaoJ1.visaoPrivada().paraJogador(JOGADOR_2));
			assertThrows(IllegalArgumentException.class,
					() -> visaoJ1.preparacao().orElseThrow().privadaParaJogador(JOGADOR_2));
			assertThrows(IllegalArgumentException.class,
					() -> VisaoJogador.deDocumento(JOGADOR_2, visaoJ1.paraDocumento()));
			ModeloPartida modeloJ1 = ModeloPartida.de(visaoJ1);
			ModeloPartida modeloJ2 = ModeloPartida.de(visaoJ2);
			String capitaoJ1 = capitaoIdDaPreparacao(visaoJ1);
			String capitaoJ2 = capitaoIdDaPreparacao(visaoJ2);
			assertFalse(modeloJ1.privada().toString().contains(capitaoJ2));
			assertFalse(modeloJ2.privada().toString().contains(capitaoJ1));
			assertTrue(modeloJ1.preparacao().presente());
			assertNotNull(ModeloPartida.deDocumento(JOGADOR_1, visaoJ1.paraDocumento()));

			j2.despachar(new EventoJogo.EscolherNavio(null, TipoNavio.CARAVELA.name()));
			sincronizar(j1, j2, servico);
			String donoDecisao = servico.jogadorAtivo();
			String outroJogador = donoDecisao.equals(JOGADOR_1) ? JOGADOR_2 : JOGADOR_1;
			partida.definirDecisaoPendente("DEC-SECRETA-1", donoDecisao,
					"Escolha secreta entre dois jogadores", List.of("A", "B"));
			sincronizar(j1, j2, servico);
			Partida.DecisaoPendente decisao = servico.decisaoPendente().orElseThrow();
			VisaoJogador decisaoDono = servico.visaoPara(donoDecisao);
			VisaoJogador decisaoOutro = servico.visaoPara(outroJogador);
			assertTrue(decisaoDono.decisaoPendente().isPresent());
			assertTrue(decisaoOutro.decisaoPendente().isEmpty());
			assertTrue(decisaoDono.paraDocumento().toString().contains(decisao.descricao()));
			assertFalse(decisaoOutro.paraDocumento().toString().contains(decisao.descricao()));
			assertFalse(decisaoOutro.paraDocumento().toString().contains(decisao.id()));
			assertThrows(IllegalArgumentException.class,
					() -> VisaoJogador.deDocumento(donoDecisao, decisaoOutro.paraDocumento()));
			assertThrows(IllegalArgumentException.class,
					() -> VisaoJogador.deDocumento(outroJogador, decisaoDono.paraDocumento()));
			// O controller também separa a decisão: somente o dono a recebe no model.
			ClienteApresentacao clienteDono = cliente(j1, j2, donoDecisao);
			ClienteApresentacao clienteOutro = cliente(j1, j2, outroJogador);
			assertNotNull(clienteDono.modelo().decisaoPendente());
			assertEquals(decisao.id(), clienteDono.modelo().decisaoPendente().id());
			assertFalse(clienteOutro.modelo().decisaoPendente() != null
					&& !clienteOutro.modelo().decisaoPendente().id().isBlank());
			assertEquals(donoDecisao, clienteOutro.modelo().aguardandoJogador());
		}
	}

	private static Partida novaPartida() {
		Catalogo catalogo = CatalogoXml.carregar(ConsumidorIsoladoTest.class.getClassLoader());
		Preparacao preparacao = new Preparacao(catalogo, List.of(JOGADOR_1, JOGADOR_2),
				new AleatoriedadeDeterministica());
		return new Partida("P-CONS-01", List.of(JOGADOR_1, JOGADOR_2), preparacao,
				Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}

	private static void sincronizar(ClienteApresentacao j1, ClienteApresentacao j2, ServicoPartida servico) {
		j1.sincronizar(servico);
		j2.sincronizar(servico);
	}

	private static ClienteApresentacao cliente(ClienteApresentacao j1, ClienteApresentacao j2, String jogadorId) {
		return j1.jogadorId().equals(jogadorId) ? j1 : j2;
	}

	private static String capitaoIdDaPreparacao(VisaoJogador visao) {
		return visao.preparacao().orElseThrow().privada().getObject("capitao")
				.flatMap(capitao -> capitao.getString("id")).orElse("");
	}

	private static int ouroEnterradoPrivado(VisaoJogador visao) {
		return visao.visaoPrivada().paraJson().getObject("recursos")
				.flatMap(recursos -> recursos.getNumber("ouroEnterrado"))
				.map(BigDecimal::intValue).orElse(0);
	}

	private static void assertEtapa(CoordenadorFluxoJogo fluxo, ModeloPartida modelo, EtapaFluxo esperada,
			AcaoFluxo acaoEsperada) {
		EstadoFluxoJogo estado = fluxo.avaliar(visaoFluxo(modelo), ContextoTelasFluxo.nenhum());
		assertEquals(esperada, estado.etapa());
		assertEquals(acaoEsperada, estado.acao());
	}

	private static void assertEtapaEncerrada(ModeloPartida modelo) {
		CoordenadorFluxoJogo fluxo = new CoordenadorFluxoJogo();
		ObjetoApresentacao combate = modelo.publica().getObject("combate").orElse(null);
		if (combate != null) {
			int numero = combate.getNumber("numero").map(BigDecimal::intValue).orElse(0);
			String agressor = combate.getString("agressor").orElse("");
			String defensor = combate.getString("defensor").orElse("");
			String desfecho = combate.getString("desfecho").orElse("");
			fluxo.ocultarCombate(numero, "", true, CoordenadorFluxoJogo.assinaturaResultadoCombate(
					numero, agressor, defensor, desfecho));
		}
		EstadoFluxoJogo estado = fluxo.avaliar(visaoFluxo(modelo), ContextoTelasFluxo.nenhum());
		assertEquals(EtapaFluxo.ENCERRADA, estado.etapa());
		assertTrue(estado.encerrada());
	}

	/**
	 * Projeção neutra feita pelo próprio consumidor: mostra como outra
	 * apresentação alimenta o coordenador compartilhado sem reimplementar as
	 * regras de fluxo.
	 */
	private static VisaoFluxo visaoFluxo(ModeloPartida modelo) {
		ObjetoApresentacao publica = modelo.publica();
		ObjetoApresentacao privada = modelo.privada();
		DecisaoApresentacao decisao = modelo.decisaoPendente();
		VisaoFluxo.DecisaoFluxo decisaoFluxo = decisao == null || decisao.id().isBlank()
				? null
				: new VisaoFluxo.DecisaoFluxo(decisao.id(), decisao.jogador(), decisao.descricao(),
						decisao.opcoes(), decisao.dadosSelecionaveis());

		PreparacaoApresentacao prep = modelo.preparacao();
		VisaoFluxo.PreparacaoFluxo preparacao = prep.presente()
				? new VisaoFluxo.PreparacaoFluxo(true, prep.modoCapitaes(), prep.revelada(),
						prep.draftAtivo(), prep.decisaoPendenteId(), prep.opcoesSelecao())
				: VisaoFluxo.PreparacaoFluxo.ausente();

		VisaoFluxo.ResumoFluxo resumo = VisaoFluxo.ResumoFluxo.ausente();
		ObjetoApresentacao resumoJson = privada.getObject("resumoTurno").orElse(null);
		if (resumoJson != null) {
			resumo = new VisaoFluxo.ResumoFluxo(true, resumoJson.getString("id").orElse(""),
					resumoJson.getBoolean("lido").orElse(false));
		}

		VisaoFluxo.CombateFluxo combate = VisaoFluxo.CombateFluxo.ausente();
		ObjetoApresentacao combateJson = publica.getObject("combate").orElse(null);
		if (combateJson != null && !combateJson.isEmpty()) {
			String agressor = combateJson.getString("agressor").orElse("");
			String defensor = combateJson.getString("defensor").orElse("");
			String papel = combateJson.getString("papel").orElse("");
			if (papel.isBlank() && !modelo.jogadorId().isBlank()) {
				if (modelo.jogadorId().equals(agressor)) {
					papel = "AGRESSOR";
				} else if (modelo.jogadorId().equals(defensor)) {
					papel = "DEFENSOR";
				}
			}
			combate = new VisaoFluxo.CombateFluxo(true,
					combateJson.getNumber("numero").map(BigDecimal::intValue).orElse(0),
					combateJson.getBoolean("encerrado").orElse(false), agressor, defensor, papel,
					combateJson.getString("desfecho").orElse(""),
					combateJson.getString("participanteControlado").orElse(""));
		}
		boolean sucessao = privada.getObject("sucessaoPendente")
				.flatMap(sucessaoJson -> sucessaoJson.getBoolean("escolhaPendente")).orElse(false);
		return VisaoFluxo.builder()
				.jogadorId(modelo.jogadorId())
				.estado(modelo.estado())
				.jogadorAtivo(modelo.jogadorAtivo())
				.acoesRestantes(modelo.acoesRestantes())
				.emCombate(modelo.emCombate())
				.aguardandoJogador(modelo.aguardandoJogador())
				.aguardandoDecisaoDe(publica.getString("aguardandoDecisaoDe").orElse(""))
				.decisaoPendente(decisaoFluxo)
				.preparacao(preparacao)
				.combate(combate)
				.resumo(resumo)
				.sucessaoEscolhaPendente(sucessao)
				.build();
	}
}
