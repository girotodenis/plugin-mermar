package com.dsg.nexusmod.network.rpc;

import com.dsg.nexusmod.network.VersaoApi;

/** Constantes do protocolo JSON da capability genérica de rede sobre o EventBus. */
public final class ProtocoloRpcRede {

	public static final String CAPABILITY = VersaoApi.CAPABILITY;
	public static final String TOPICO_EVENTOS = VersaoApi.TOPICO_EVENTOS;
	public static final String PROVIDER_ID = "nexusmod-network";

	public static final String ACTION_CAPACIDADES = "capacidades";
	public static final String ACTION_CRIAR_SALA = "criarSala";
	public static final String ACTION_ENTRAR = "entrar";
	public static final String ACTION_MARCAR_PRONTO = "marcarPronto";
	public static final String ACTION_INICIAR = "iniciar";
	public static final String ACTION_ENVIAR = "enviar";
	public static final String ACTION_ENVIAR_PARA = "enviarPara";
	public static final String ACTION_DESCONECTAR = "desconectar";
	public static final String ACTION_RECONECTAR = "reconectar";
	public static final String ACTION_SAIR = "sair";
	public static final String ACTION_FECHAR = "fechar";
	public static final String ACTION_PUBLICAR = "publicar";
	public static final String ACTION_PARAR_PUBLICACAO = "pararPublicacao";

	public static final String FIELD_SESSAO_ID = "sessaoId";
	public static final String FIELD_JOGADOR_ID = "jogadorId";
	public static final String FIELD_SALA_ID = "salaId";
	public static final String FIELD_ANFITRIAO = "anfitriao";
	public static final String FIELD_SALA = "sala";
	public static final String FIELD_ENDERECOS = "enderecos";
	public static final String FIELD_PORTA = "porta";
	public static final String FIELD_EVENTO = "evento";
	public static final String FIELD_TIPO = "tipo";
	public static final String FIELD_JOGADOR = "jogador";
	public static final String FIELD_REMETENTE = "remetente";
	public static final String FIELD_MENSAGEM = "mensagem";
	public static final String FIELD_ESTADO = "estado";
	public static final String FIELD_DETALHE = "detalhe";
	public static final String FIELD_ERRO = "erro";
	public static final String FIELD_ENDERECO = "endereco";
	public static final String FIELD_ESTADO_PUBLICACAO = "estadoPublicacao";
	public static final String FIELD_CAPACIDADES = "capacidades";

	public static final String EVENTO_CRIAR_SALA = "salaCriada";
	public static final String EVENTO_ATUALIZAR_SALA = "salaAtualizada";
	public static final String EVENTO_JOGADOR_ENTROU = "jogadorEntrou";
	public static final String EVENTO_JOGADOR_SAIU = "jogadorSaiu";
	public static final String EVENTO_MENSAGEM = "mensagemRecebida";
	public static final String EVENTO_CONEXAO = "conexaoAlterada";
	public static final String EVENTO_FALHA = "falha";

	private ProtocoloRpcRede() {
	}
}
