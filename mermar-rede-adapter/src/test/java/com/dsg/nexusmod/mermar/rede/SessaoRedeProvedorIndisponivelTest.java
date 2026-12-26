package com.dsg.nexusmod.mermar.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.provedor.ConfiguracaoProvedorRede;
import com.dsg.nexusmod.network.provedor.ConfiguracaoPublicacao;
import com.dsg.nexusmod.network.provedor.ProvedorRedeTcp;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Diagnóstico explícito quando o provedor falta ou não oferece publicação. */
class SessaoRedeProvedorIndisponivelTest {

	private static final class ProvedorAusente implements ProvedorRede {

		@Override
		public String idProvedor() {
			return "ausente";
		}

		@Override
		public Set<CapacidadeRede> capacidades() throws FalhaRedeException {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor de rede ausente");
		}

		@Override
		public com.dsg.nexusmod.network.SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor de rede ausente");
		}

		@Override
		public com.dsg.nexusmod.network.SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor de rede ausente");
		}

		@Override
		public void fechar() {
		}
	}

	private static ConfiguracaoRede configuracao(int porta) {
		return new ConfiguracaoRede(porta, 2, 2, false, 2000, 10_000, 30_000);
	}

	@Test
	void provedorAusenteProduzDiagnosticoExplicito() {
		int porta = portaDisponivel();
		Catalogo catalogo = CatalogoXml.carregar();
		try (SessaoRede sessao = new SessaoRede(new ProvedorAusente(), configuracao(porta),
				new BarramentoRede(Runnable::run), catalogo, new RedeFase14Fixture.AleatoriedadeNeutra())) {
			FalhaConexaoException hospedar = assertThrows(FalhaConexaoException.class,
					() -> sessao.hospedar("Sala", "Host", porta, 0, ModoCapitaes.SORTEIO_DIRETO, false));
			assertTrue(hospedar.getMessage().contains("Provedor de rede ausente"));
			FalhaConexaoException entrar = assertThrows(FalhaConexaoException.class,
					() -> sessao.entrar("127.0.0.1", porta, "Convidado"));
			assertTrue(entrar.getMessage().contains("Provedor de rede ausente"));
			assertFalse(sessao.ativa());
			assertFalse(sessao.publicacaoHabilitada());
		}
	}

	@Test
	void publicacaoDesabilitadaNoProvedorEhRejeitadaSemSilencio() throws Exception {
		int porta = portaDisponivel();
		Catalogo catalogo = CatalogoXml.carregar();
		ProvedorRedeTcp provedor = new ProvedorRedeTcp(
				new ConfiguracaoProvedorRede(3000, 500, 3000,
						new ConfiguracaoPublicacao(false, "", 2000, "")),
				Runnable::run);
		try (SessaoRede sessao = new SessaoRede(provedor, configuracao(porta),
				new BarramentoRede(Runnable::run), catalogo, new RedeFase14Fixture.AleatoriedadeNeutra())) {
			assertFalse(sessao.publicacaoHabilitada());
			sessao.hospedar("Sala", "Host", porta);
			FalhaConexaoException falha = assertThrows(FalhaConexaoException.class, sessao::publicarSala);
			assertTrue(falha.getMessage().contains("desabilitada"));
		} finally {
			provedor.fechar();
		}
	}

	@Test
	void convidadoNaoPodePublicarSalaPeloAdaptador() throws Exception {
		int porta = portaDisponivel();
		Catalogo catalogo = CatalogoXml.carregar();
		ProvedorRedeTcp provedor = new ProvedorRedeTcp(
				new ConfiguracaoProvedorRede(3000, 500, 3000,
						new ConfiguracaoPublicacao(false, "", 2000, "")),
				Runnable::run);
		try (SessaoRede anfitriao = new SessaoRede(provedor, configuracao(porta),
				new BarramentoRede(Runnable::run), catalogo, new RedeFase14Fixture.AleatoriedadeNeutra());
				SessaoRede convidado = new SessaoRede(provedor, configuracao(porta),
						new BarramentoRede(Runnable::run), catalogo,
						new RedeFase14Fixture.AleatoriedadeNeutra())) {
			anfitriao.hospedar("Sala", "Host", porta);
			convidado.entrar("127.0.0.1", porta, "Convidado");
			FalhaConexaoException falha = assertThrows(FalhaConexaoException.class, convidado::publicarSala);
			assertTrue(falha.getMessage().contains("anfitrião"));
			assertEquals(com.dsg.nexusmod.network.EstadoPublicacao.PARADO, anfitriao.estadoPublicacao());
		} finally {
			provedor.fechar();
		}
	}

	private static int portaDisponivel() {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		} catch (Exception e) {
			throw new AssertionError(e);
		}
	}
}
