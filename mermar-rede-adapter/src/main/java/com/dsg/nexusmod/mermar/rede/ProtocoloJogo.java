package com.dsg.nexusmod.mermar.rede;

import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.VersaoProtocolo;

/**
 * Tradução entre o protocolo de mensagens do Mermar (envelope JSON preservado
 * por compatibilidade) e a mensagem opaca da API genérica de rede.
 */
final class ProtocoloJogo {

	static final String GAME_ID = "mermar";
	static final VersaoProtocolo VERSAO = new VersaoProtocolo(1, 0);

	private ProtocoloJogo() {
	}

	static MensagemRede paraMensagem(Envelope envelope) {
		return new MensagemRede(GAME_ID, VERSAO, envelope.tipo().name(),
				JsonTexto.paraTexto(envelope.paraJson()), envelope.sequencia());
	}

	static Envelope deMensagem(MensagemRede mensagem) {
		if (mensagem == null) {
			throw new IllegalArgumentException("mensagem ausente");
		}
		if (!GAME_ID.equals(mensagem.gameId()) || !VERSAO.compativelCom(mensagem.versaoProtocolo())) {
			throw new IllegalArgumentException("mensagem de protocolo incompatível: " + mensagem.gameId() + "/"
					+ mensagem.versaoProtocolo());
		}
		JsonObject json = JsonTexto.lerObjeto(mensagem.payload());
		Envelope envelope = Envelope.deJson(json);
		if (mensagem.sequencia() != 0 && envelope.sequencia() != mensagem.sequencia()) {
			throw new IllegalArgumentException("sequência do envelope diverge da mensagem");
		}
		return envelope;
	}

	static OpcoesSala opcoesSala(String nomeSala, String nomeAnfitriao, int porta, String senha,
			int limiteMinimo, int limiteMaximo, Map<String, String> parametros) {
		OpcoesSala opcoes = new OpcoesSala(GAME_ID, VERSAO, nomeSala, nomeAnfitriao, porta,
				senha, limiteMinimo, limiteMaximo, parametros);
		return opcoes;
	}

	static OpcoesEntrada opcoesEntrada(String host, int porta, String nome, String senha) {
		return new OpcoesEntrada(GAME_ID, VERSAO, host, porta, nome, senha);
	}

	static String codigoMermar(String codigoProvedor) {
		if (codigoProvedor == null) {
			return CodigosErro.CONEXAO_RECUSADA;
		}
		return switch (codigoProvedor) {
		case FalhaRedeException.SENHA_INVALIDA -> RegraJogoException.SENHA_INVALIDA;
		case FalhaRedeException.SALA_CHEIA -> RegraJogoException.SALA_CHEIA;
		case FalhaRedeException.PARTIDA_JA_INICIADA -> RegraJogoException.PARTIDA_JA_INICIADA;
		case FalhaRedeException.NAO_ANFITRIAO -> RegraJogoException.NAO_ANFITRIAO;
		case FalhaRedeException.IDENTIDADE_INVALIDA -> RegraJogoException.IDENTIDADE_INVALIDA;
		default -> CodigosErro.CONEXAO_RECUSADA;
		};
	}

	static FalhaConexaoException falhaConexao(FalhaRedeException falha) {
		return new FalhaConexaoException(falha.getMessage(), codigoMermar(falha.codigo()), falha);
	}

	static String detalheErro(FalhaConexaoException falha) {
		String mensagem = falha.getMessage() == null || falha.getMessage().isBlank()
				? "Falha na conexão"
				: falha.getMessage();
		if (falha.codigo() != null && !falha.codigo().isBlank() && !CodigosErro.CONEXAO_RECUSADA.equals(falha.codigo())) {
			return mensagem + " [" + falha.codigo() + "]";
		}
		return mensagem;
	}

	static Envelope envelopeErro(String partidaId, String jogadorId, String codigo, String mensagem) {
		JsonObject payload = JsonObject.builder()
				.put("codigo", codigo == null ? CodigosErro.MENSAGEM_INVALIDA : codigo)
				.put("mensagem", mensagem == null ? "Erro na sala" : mensagem)
				.build();
		return new Envelope(TipoMensagem.ERRO, partidaId == null ? "" : partidaId,
				jogadorId == null ? "" : jogadorId, 0, payload);
	}

	static Envelope envelopeErro(String partidaId, String jogadorId, ErroRede erro) {
		return envelopeErro(partidaId, jogadorId, codigoMermar(erro.codigo()), erro.mensagem());
	}

	static String textoEndereco(EnderecoPublico endereco) {
		return endereco == null ? null : endereco.texto();
	}

	static List<String> enderecos(List<String> enderecos) {
		return enderecos == null ? List.of() : List.copyOf(enderecos);
	}

	static EstadoPublicacao estadoPublicacao(EstadoPublicacao estado) {
		return estado == null ? EstadoPublicacao.PARADO : estado;
	}
}
