package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.rede.BarramentoRede.EstadoConexao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class SenhaSalaRedeTest {

	private static ServidorPartida servidor(String partidaId, ConfiguracaoRede configuracao, String senha)
			throws IOException {
		return new ServidorPartida(partidaId, "Sala Protegida", "Anfitriao", 0, configuracao,
				new BarramentoRede(Runnable::run), CatalogoXml.carregar(),
				new RedeFase14Fixture.AleatoriedadeNeutra(), 0, ModoCapitaes.SORTEIO_DIRETO, false, senha);
	}

	@Test
	void senhaCorretaEntraESenhaNaoApareceEmSnapshotsNemBemVindo() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		RedeFase14Fixture.Coletor coletorHost = new RedeFase14Fixture.Coletor();
		RedeFase14Fixture.Coletor coletorGuest = new RedeFase14Fixture.Coletor();
		try (ServidorPartida servidor = servidor("P-S1", configuracao, "segredo")) {
			servidor.iniciar();
			ClientePartida host = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, coletorHost);
			host.conectar("Anfitriao", servidor.anfitriaoId(), servidor.anfitriaoToken());
			ClientePartida guest = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao, coletorGuest);
			guest.conectar("Convidado", "segredo");

			assertTrue(guest.conectado());
			assertEquals("J2", guest.idJogador());
			assertEquals(2, servidor.salaSnapshot().participantes().size());

			String snapshot = servidor.salaSnapshot().paraJson().toString().toLowerCase();
			assertFalse(snapshot.contains("senha"));
			assertFalse(snapshot.contains("segredo"));
			assertFalse(snapshot.contains("token"));
			Envelope bemVindo = coletorGuest.aguardar(TipoMensagem.BEM_VINDO, envelope -> true, 2000);
			String textoBemVindo = bemVindo.payload().toString().toLowerCase();
			assertFalse(textoBemVindo.contains("senha"));
			assertFalse(textoBemVindo.contains("segredo"));

			guest.desconectar();
			guest.reconectar();
			assertTrue(guest.conectado(), "reconexão com token não deve exigir senha");
			assertEquals("J2", guest.idJogador());

			host.fechar();
			guest.fechar();
		}
	}

	@Test
	void senhaAusenteVaziaOuErradaERecusadaSemVazarSenha() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		try (ServidorPartida servidor = servidor("P-S2", configuracao, "segredo")) {
			servidor.iniciar();

			ClientePartida semSenha = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao,
					new RedeFase14Fixture.Coletor());
			FalhaConexaoException ausente = assertThrows(FalhaConexaoException.class,
					() -> semSenha.conectar("SemSenha"));
			assertEquals(RegraJogoException.SENHA_INVALIDA, ausente.codigo());
			assertEquals("Senha da sala inválida", ausente.getMessage());
			semSenha.fechar();

			ClientePartida vazia = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao,
					new RedeFase14Fixture.Coletor());
			FalhaConexaoException emBranco = assertThrows(FalhaConexaoException.class,
					() -> vazia.conectar("Vazia", "   "));
			assertEquals(RegraJogoException.SENHA_INVALIDA, emBranco.codigo());
			vazia.fechar();

			List<String> detalhesErro = new CopyOnWriteArrayList<>();
			BarramentoRede barramento = new BarramentoRede(Runnable::run);
			barramento.adicionarOuvinte(new BarramentoRede.Ouvinte() {
				@Override
				public void aoReceber(Envelope envelope) {
				}

				@Override
				public void aoMudarEstado(EstadoConexao estado, String detalhe) {
					if (estado == EstadoConexao.ERRO) {
						detalhesErro.add(detalhe);
					}
				}
			});
			ClientePartida errada = new ClientePartida("127.0.0.1", servidor.portaLocal(), configuracao,
					barramento);
			FalhaConexaoException incorreta = assertThrows(FalhaConexaoException.class,
					() -> errada.conectar("Errada", "tentativa-secreta"));
			assertEquals(RegraJogoException.SENHA_INVALIDA, incorreta.codigo());
			assertTrue(detalhesErro.stream().anyMatch(detalhe -> detalhe.contains("[SENHA_INVALIDA]")));
			assertFalse(detalhesErro.stream().anyMatch(detalhe -> detalhe.contains("tentativa-secreta")),
					"mensagem de erro não deve vazar a senha informada");
			errada.fechar();

			assertEquals(1, servidor.salaSnapshot().participantes().size(),
					"nenhum convidado deve entrar quando a senha é recusada");
		}
	}

	@Test
	void salaSemSenhaAceitaQualquerValor() throws IOException {
		ConfiguracaoRede configuracao = RedeFase14Fixture.configuracao();
		try (ServidorPartida servidor = servidor("P-S3", configuracao, null)) {
			servidor.iniciar();
			ClientePartida convidado = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao,
					new RedeFase14Fixture.Coletor());
			convidado.conectar("Convidado", "qualquer-coisa");
			assertTrue(convidado.conectado());
			convidado.fechar();
		}
		try (ServidorPartida servidor = servidor("P-S4", configuracao, "   ")) {
			servidor.iniciar();
			ClientePartida convidado = RedeFase14Fixture.novoCliente(servidor.portaLocal(), configuracao,
					new RedeFase14Fixture.Coletor());
			convidado.conectar("Convidado");
			assertTrue(convidado.conectado());
			convidado.fechar();
		}
	}

	@Test
	void sessaoRedePropagaSenhaAoHospedarEEntrar() throws Exception {
		int porta = portaDisponivel();
		ConfiguracaoRede configuracao = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
		try (SessaoRede anfitriao = new SessaoRede(configuracao, new BarramentoRede(Runnable::run));
				SessaoRede convidado = new SessaoRede(configuracao, new BarramentoRede(Runnable::run))) {
			anfitriao.hospedar("Sala", "Host", porta, "segredo");
			convidado.entrar("127.0.0.1", porta, "Guest", "segredo");
			assertTrue(convidado.ativa());

			try (SessaoRede errado = new SessaoRede(configuracao, new BarramentoRede(Runnable::run))) {
				FalhaConexaoException falha = assertThrows(FalhaConexaoException.class,
						() -> errado.entrar("127.0.0.1", porta, "Errado", "outra"));
				assertEquals(RegraJogoException.SENHA_INVALIDA, falha.codigo());
			}
		}
	}

	private static int portaDisponivel() throws IOException {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}
}
