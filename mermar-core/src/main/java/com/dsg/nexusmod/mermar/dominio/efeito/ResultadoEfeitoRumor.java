package com.dsg.nexusmod.mermar.dominio.efeito;

/**
 * Resultado da aplicação de um efeito de RUMOR.
 *
 * @param escolhaPendente indica que o efeito abriu uma decisão e aguarda
 * continuação via {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.EfeitoRumor#aplicarEscolha}
 * @param detalhe mensagem de texto do efeito, que pode ser vazia
 * @param ouroRecebido ouro concedido pela própria estratégia (somado ao ouro
 * automático da carta pelo fluxo de resolução)
 */
public record ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe, int ouroRecebido) {

	/**
	 * Cria um resultado sem ouro concedido pela estratégia.
	 *
	 * @param escolhaPendente indica que o efeito aguarda escolha
	 * @param detalhe mensagem de texto do efeito
	 */
	public ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe) {
		this(escolhaPendente, detalhe, 0);
	}
}
