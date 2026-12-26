package com.dsg.nexusmod.network;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Sessão de participação em uma sala (anfitriã ou convidada). Operações
 * concorrentes são serializadas pelo provedor; erros são atribuídos à
 * operação que os originou via {@link FalhaRedeException}.
 */
public interface SessaoRede extends AutoCloseable {

	String id();

	String idJogador();

	String idSala();

	boolean anfitriao();

	boolean conectada();

	EstadoConexaoRede estadoConexao();

	Optional<EstadoSalaRede> sala();

	/** Endereços IPv4 locais do anfitrião; vazio para sessões convidadas. */
	List<String> enderecosLocais();

	/** Porta local efetiva do anfitrião; zero para sessões convidadas. */
	int portaLocal();

	/**
	 * Assina eventos da sessão. Ao assinar, o ouvinte recebe o retrato atual:
	 * {@code aoCriarSala} para a sessão anfitriã (ou {@code aoAtualizarSala}
	 * quando a sala já iniciou) e {@code aoMudarConexao} com o estado atual.
	 * Cancelar interrompe entregas futuras e é idempotente.
	 */
	AssinaturaRede assinar(OuvinteRede ouvinte);

	void marcarPronto(boolean pronto) throws FalhaRedeException;

	void iniciar() throws FalhaRedeException;

	/** Convidado envia ao anfitrião; anfitrião difunde aos convidados conectados. */
	void enviar(MensagemRede mensagem) throws FalhaRedeException;

	/** Anfitrião envia a um convidado específico. */
	default void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
		throw new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
				"Envio direcionado não é suportado por esta sessão");
	}

	/**
	 * Encerra o transporte atual preservando identidade e token para uma
	 * reconexão posterior, sem sair da sala.
	 */
	void desconectar() throws FalhaRedeException;

	void reconectar() throws FalhaRedeException;

	void sair() throws FalhaRedeException;

	void fechar();

	@Override
	default void close() {
		fechar();
	}

	default CompletableFuture<EnderecoPublico> publicar(String token) {
		return CompletableFuture.failedFuture(
				new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
						"Publicação para internet não é suportada"));
	}

	default void pararPublicacao() {
	}

	default EnderecoPublico enderecoPublico() {
		return null;
	}

	default EstadoPublicacao estadoPublicacao() {
		return EstadoPublicacao.PARADO;
	}
}
