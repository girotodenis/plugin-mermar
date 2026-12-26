package com.dsg.nexusmod.rede.exemplo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.network.VersaoProtocolo;

/**
 * Consumidor independente que compila usando apenas {@code nexusmod-network-api}
 * e troca dois formatos de payload opaco sem compartilhar classes de domínio.
 */
class ConsumidorRedeIsoladoTest {

	private static final VersaoProtocolo PROTOCOLO_JOGO_A = new VersaoProtocolo(1, 0);
	private static final VersaoProtocolo PROTOCOLO_JOGO_B = new VersaoProtocolo(3, 2);

	@Test
	void doisFormatosDePayloadSemClassesDeDominioCompartilhadas() throws Exception {
		ProvedorDeTeste provedor = new ProvedorDeTeste();
		SessaoRede anfitriao = provedor.criarSala(
				OpcoesSala.de("jogo-a", PROTOCOLO_JOGO_A, "Sala A", "Anfitrião", 0, 2, 4));
		List<MensagemRecebida> recebidas = new ArrayList<>();
		anfitriao.assinar(new OuvinteRede() {
			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				recebidas.add(mensagem);
			}
		});
		SessaoRede convidado = provedor.entrar(OpcoesEntrada.de("jogo-a", PROTOCOLO_JOGO_A, "local", 1, "Convidado"));

		convidado.enviar(MensagemRede.de("jogo-a", PROTOCOLO_JOGO_A, "JSON", "{\"x\":1}"));
		convidado.enviar(MensagemRede.de("jogo-a", PROTOCOLO_JOGO_A, "TEXTO", "a=1;b=2"));

		assertEquals(2, recebidas.size());
		assertEquals("{\"x\":1}", recebidas.get(0).mensagem().payload());
		assertEquals("a=1;b=2", recebidas.get(1).mensagem().payload());
		assertEquals("Convidado", anfitriao.sala().orElseThrow().jogadores().get(1).nome());
	}

	@Test
	void outroJogoUsaOutraVersaoSemConhecerODominioAnterior() throws Exception {
		ProvedorDeTeste provedor = new ProvedorDeTeste();
		SessaoRede anfitriao = provedor.criarSala(
				OpcoesSala.de("jogo-b", PROTOCOLO_JOGO_B, "Sala B", "Anfitrião", 0, 2, 4));
		assertEquals(PROTOCOLO_JOGO_B, anfitriao.sala().orElseThrow().versaoProtocolo());
		assertNotNull(EnderecoPublico.deUrl("https://exemplo.test/sala"));
		assertEquals("1.0", PROTOCOLO_JOGO_A.formato());
	}

	/** Provedor mínimo escrito só com tipos da API pública. */
	private static final class ProvedorDeTeste implements ProvedorRede {

		private SessaoDeTeste anfitriao;
		private SessaoDeTeste convidado;

		@Override
		public String idProvedor() {
			return "consumidor-teste";
		}

		@Override
		public Set<CapacidadeRede> capacidades() throws FalhaRedeException {
			return Set.of(CapacidadeRede.SALA_LOCAL);
		}

		@Override
		public SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
			anfitriao = new SessaoDeTeste(opcoes.gameId(), opcoes.versaoProtocolo(), opcoes.nomeSala(), "J1", true);
			anfitriao.sala = anfitriao.estadoCom(List.of(new JogadorRede("J1", "Anfitrião", true, true, true)));
			return anfitriao;
		}

		@Override
		public SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
			if (anfitriao == null) {
				throw new FalhaRedeException(FalhaRedeException.SALA_NAO_ENCONTRADA, "Sem sala");
			}
			convidado = new SessaoDeTeste(opcoes.gameId(), opcoes.versaoProtocolo(), anfitriao.nomeSala, "J2", false);
			convidado.host = anfitriao;
			convidado.sala = anfitriao.estadoCom(List.of(
					new JogadorRede("J1", "Anfitrião", true, true, true),
					new JogadorRede("J2", opcoes.nome(), false, false, true)));
			anfitriao.sala = convidado.sala;
			return convidado;
		}

		@Override
		public void fechar() {
		}
	}

	private static final class SessaoDeTeste implements SessaoRede {

		private final String gameId;
		private final VersaoProtocolo versao;
		private final String nomeSala;
		private final String jogadorId;
		private final boolean anfitriao;
		private EstadoSalaRede sala;
		private SessaoDeTeste host;
		private final List<OuvinteRede> ouvintes = new ArrayList<>();

		private SessaoDeTeste(String gameId, VersaoProtocolo versao, String nomeSala, String jogadorId,
				boolean anfitriao) {
			this.gameId = gameId;
			this.versao = versao;
			this.nomeSala = nomeSala;
			this.jogadorId = jogadorId;
			this.anfitriao = anfitriao;
		}

		private EstadoSalaRede estadoCom(List<JogadorRede> jogadores) {
			return new EstadoSalaRede("S1", gameId, versao, nomeSala, "J1", false, 2, 4, jogadores);
		}

		@Override
		public String id() {
			return "sessao-" + jogadorId;
		}

		@Override
		public String idJogador() {
			return jogadorId;
		}

		@Override
		public String idSala() {
			return "S1";
		}

		@Override
		public boolean anfitriao() {
			return anfitriao;
		}

		@Override
		public boolean conectada() {
			return true;
		}

		@Override
		public EstadoConexaoRede estadoConexao() {
			return EstadoConexaoRede.CONECTADO;
		}

		@Override
		public Optional<EstadoSalaRede> sala() {
			return Optional.ofNullable(sala);
		}

		@Override
		public List<String> enderecosLocais() {
			return List.of("127.0.0.1");
		}

		@Override
		public int portaLocal() {
			return 1;
		}

		@Override
		public AssinaturaRede assinar(OuvinteRede ouvinte) {
			ouvintes.add(ouvinte);
			return new AssinaturaRede() {
				private boolean ativa = true;

				@Override
				public void cancelar() {
					ativa = false;
					ouvintes.remove(ouvinte);
				}

				@Override
				public boolean ativa() {
					return ativa;
				}
			};
		}

		@Override
		public void marcarPronto(boolean pronto) {
		}

		@Override
		public void iniciar() {
		}

		@Override
		public void enviar(MensagemRede mensagem) {
			if (host != null) {
				host.entregar(new MensagemRecebida(jogadorId, mensagem));
			}
		}

		private void entregar(MensagemRecebida recebida) {
			for (OuvinteRede ouvinte : List.copyOf(ouvintes)) {
				ouvinte.aoReceberMensagem(recebida);
			}
		}

		@Override
		public void desconectar() {
		}

		@Override
		public void reconectar() {
		}

		@Override
		public void sair() {
		}

		@Override
		public void fechar() {
		}

		@Override
		public CompletableFuture<EnderecoPublico> publicar(String token) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA, "Sem publicação"));
		}
	}
}
