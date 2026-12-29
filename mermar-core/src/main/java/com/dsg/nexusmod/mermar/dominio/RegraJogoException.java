package com.dsg.nexusmod.mermar.dominio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.erro.ErroDominio;

/**
 * Violação de regra de sala ou de partida. O código identifica o motivo para
 * que a camada de rede o converta em resposta de erro sem depender de texto.
 */
public final class RegraJogoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public static final String SALA_CHEIA = "SALA_CHEIA";
	public static final String PARTIDA_JA_INICIADA = "PARTIDA_JA_INICIADA";
	public static final String NAO_ANFITRIAO = "NAO_ANFITRIAO";
	public static final String INICIO_INVALIDO = "INICIO_INVALIDO";
	public static final String JOGADOR_DESCONHECIDO = "JOGADOR_DESCONHECIDO";
	public static final String IDENTIDADE_INVALIDA = "IDENTIDADE_INVALIDA";
	public static final String NOME_INVALIDO = "NOME_INVALIDO";
	public static final String SENHA_INVALIDA = "SENHA_INVALIDA";
	public static final String JOGADOR_DUPLICADO = "JOGADOR_DUPLICADO";
	public static final String FORA_DE_ORDEM = "FORA_DE_ORDEM";
	public static final String COMANDO_INVALIDO = "COMANDO_INVALIDO";
	public static final String AGUARDANDO_DECISAO = "AGUARDANDO_DECISAO";
	public static final String DECISAO_INVALIDA = "DECISAO_INVALIDA";
	public static final String PARTIDA_ENCERRADA = "PARTIDA_ENCERRADA";
	public static final String CONTEUDO_INSUFICIENTE = "CONTEUDO_INSUFICIENTE";
	public static final String FORA_DO_TURNO = "FORA_DO_TURNO";
	public static final String SEM_ACOES = "SEM_ACOES";
	public static final String MOVIMENTO_INVALIDO = "MOVIMENTO_INVALIDO";
	public static final String PORTO_PROIBIDO = "PORTO_PROIBIDO";
	public static final String ACAO_PORTO_INVALIDA = "ACAO_PORTO_INVALIDA";
	public static final String ACAO_PORTO_LIMITE = "ACAO_PORTO_LIMITE";
	public static final String ALVO_REPETIDO = "ALVO_REPETIDO";
	public static final String ATIVIDADE_REPETIDA = "ATIVIDADE_REPETIDA";
	public static final String ATIVIDADE_EM_ANDAMENTO = "ATIVIDADE_EM_ANDAMENTO";
	public static final String VENDA_NAO_PRIMEIRA = "VENDA_NAO_PRIMEIRA";
	public static final String VENDAS_BLOQUEADAS = "VENDAS_BLOQUEADAS";
	public static final String VENDA_INVALIDA = "VENDA_INVALIDA";
	public static final String COMPRA_INVALIDA = "COMPRA_INVALIDA";
	public static final String OURO_INSUFICIENTE = "OURO_INSUFICIENTE";
	public static final String NAVIO_NAO_COMPRAVEL = "NAVIO_NAO_COMPRAVEL";
	public static final String VENDA_AVULSA_PROIBIDA = "VENDA_AVULSA_PROIBIDA";
	public static final String REPARO_INVALIDO = "REPARO_INVALIDO";
	public static final String MODIFICACAO_INDISPONIVEL = "MODIFICACAO_INDISPONIVEL";
	public static final String MODIFICACAO_PENDENTE = "MODIFICACAO_PENDENTE";
	public static final String MODIFICACAO_DUPLICADA = "MODIFICACAO_DUPLICADA";
	public static final String LIMITE_MODIFICACOES = "LIMITE_MODIFICACOES";
	public static final String ARMA_INVALIDA = "ARMA_INVALIDA";
	public static final String ARMA_DUPLICADA = "ARMA_DUPLICADA";
	public static final String ARMA_NAO_POSSIDA = "ARMA_NAO_POSSIDA";
	public static final String LIMITE_TRIPULACAO = "LIMITE_TRIPULACAO";
	public static final String EFEITO_PLACEHOLDER = "EFEITO_PLACEHOLDER";
	public static final String EFEITO_NAO_IMPLEMENTADO = "EFEITO_NAO_IMPLEMENTADO";
	public static final String CARTA_NAO_POSSIDA = "CARTA_NAO_POSSIDA";
	public static final String JANELA_INVALIDA = "JANELA_INVALIDA";
	public static final String DESCARTE_OBRIGATORIO = "DESCARTE_OBRIGATORIO";
	public static final String MISSAO_INVALIDA = "MISSAO_INVALIDA";
	public static final String MISSAO_PORTO_INVALIDO = "MISSAO_PORTO_INVALIDO";
	public static final String MISSAO_TENTATIVA_MESMO_TURNO = "MISSAO_TENTATIVA_MESMO_TURNO";
	public static final String MISSAO_NAO_REIVINDICADA = "MISSAO_NAO_REIVINDICADA";
	public static final String MISSAO_INDISPONIVEL = "MISSAO_INDISPONIVEL";
	public static final String RUMOR_INVALIDO = "RUMOR_INVALIDO";
	public static final String RUMOR_LOCAL_INVALIDO = "RUMOR_LOCAL_INVALIDO";
	public static final String RUMOR_ACAO_INVALIDA = "RUMOR_ACAO_INVALIDA";
	public static final String ESPECIALISTA_INVALIDO = "ESPECIALISTA_INVALIDO";
	public static final String ESPECIALISTA_DUPLICADO = "ESPECIALISTA_DUPLICADO";
	public static final String ESPECIALISTA_PORTO_INVALIDO = "ESPECIALISTA_PORTO_INVALIDO";
	public static final String ALVO_INVALIDO = "ALVO_INVALIDO";
	public static final String LOCAL_DESTRUIDO = "LOCAL_DESTRUIDO";
	public static final String ATAQUE_MERCANTE_INVALIDO = "ATAQUE_MERCANTE_INVALIDO";
	public static final String OPERACAO_CARGA_INVALIDA = "OPERACAO_CARGA_INVALIDA";
	public static final String RECOMPENSA_INVALIDA = "RECOMPENSA_INVALIDA";
	public static final String PORTO_BLOQUEADO = "PORTO_BLOQUEADO";
	public static final String CONTROLADOR_INVALIDO = "CONTROLADOR_INVALIDO";
	public static final String AGUARDANDO_CONTROLADOR = "AGUARDANDO_CONTROLADOR";
	public static final String FUGA_NPC_PROIBIDA = "FUGA_NPC_PROIBIDA";
	public static final String EVENTO_INVALIDO = "EVENTO_INVALIDO";
	public static final String COMBATE_INVALIDO = "COMBATE_INVALIDO";
	public static final String COMBATE_EM_ANDAMENTO = "COMBATE_EM_ANDAMENTO";
	public static final String SEM_COMBATE = "SEM_COMBATE";
	public static final String SAQUE_INVALIDO = "SAQUE_INVALIDO";
	public static final String SEM_SAQUE = "SEM_SAQUE";
	public static final String CAPTURA_INVALIDA = "CAPTURA_INVALIDA";
	public static final String APOSENTADORIA_INVALIDA = "APOSENTADORIA_INVALIDA";
	public static final String SUCESSAO_INVALIDA = "SUCESSAO_INVALIDA";
	public static final String OURO_ENTERRO_INVALIDO = "OURO_ENTERRO_INVALIDO";
	public static final String ENTERRAR_OURO_INVALIDO = OURO_ENTERRO_INVALIDO;
	public static final String DECLARACAO_INVALIDA = "DECLARACAO_INVALIDA";
	public static final String DECLARACAO_VITORIA_INVALIDA = DECLARACAO_INVALIDA;

	private final String codigo;
	private final Map<String, String> contexto;

	/**
	 * Cria a exceção com código de regra e mensagem legível, sem contexto
	 * adicional.
	 *
	 * @param codigo código de erro de domínio (obrigatório)
	 * @param mensagem mensagem para exibição/log
	 */
	public RegraJogoException(String codigo, String mensagem) {
		this(codigo, mensagem, Map.of());
	}

	/**
	 * Tradução do erro de domínio tipado para o contrato público atual.
	 * Preserva código e mensagem; o contexto fica disponível apenas para uso
	 * interno/testes por {@link #contexto()} e não altera a saída pública.
	 */
	public RegraJogoException(ErroDominio erro) {
		this(Objects.requireNonNull(erro, "erro é obrigatório").codigo().codigo(),
				erro.mensagem(), erro.contexto());
	}

	private RegraJogoException(String codigo, String mensagem, Map<String, String> contexto) {
		super(mensagem);
		this.codigo = Objects.requireNonNull(codigo, "código é obrigatório");
		this.contexto = contexto == null || contexto.isEmpty()
				? Map.of()
				: Collections.unmodifiableMap(new LinkedHashMap<>(contexto));
	}

	/** Código estável do erro, usado pela camada de rede sem depender do texto. */
	public String codigo() {
		return codigo;
	}

	/** Contexto adicional (interno/testes) associado ao erro; imutável. */
	public Map<String, String> contexto() {
		return contexto == null ? Map.of() : contexto;
	}

	/** Valor de contexto para a chave informada, se presente. */
	public Optional<String> contexto(String chave) {
		return Optional.ofNullable(contexto().get(chave));
	}
}
