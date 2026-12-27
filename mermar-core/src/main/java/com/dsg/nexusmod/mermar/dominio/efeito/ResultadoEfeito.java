package com.dsg.nexusmod.mermar.dominio.efeito;

/**
 * Resultado da aplicação de um efeito de EVENTO.
 *
 * @param aplicado indica se o efeito foi efetivamente aplicado
 * @param placeholderBloqueado indica se o efeito é apenas placeholder ou possuía
 * dados mínimos pendentes e foi bloqueado
 * @param detalhe mensagem de texto do efeito, que pode ser vazia
 */
public record ResultadoEfeito(boolean aplicado, boolean placeholderBloqueado, String detalhe) {
}
