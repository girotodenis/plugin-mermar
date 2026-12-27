/**
 * Eventos tipados emitidos pela camada de apresentação (telas/controladores).
 *
 * <p>{@link com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo} é a raiz
 * dos eventos: cada record descreve uma interação ou seleção do usuário
 * (preparação, turno, ações de porto, decisões, saque etc.) apenas com dados
 * de apresentação. Um controller traduz o evento em uma intenção de caso de
 * uso; eventos nunca carregam protocolo de rede, JSON do host ou agregados
 * completos do domínio.</p>
 *
 * <p>O método {@code dados()} devolve um documento neutro de diagnóstico com
 * os mesmos nomes de campos usados pelo domínio; campos opcionais nulos ou em
 * branco são omitidos desse documento. A tradução efetiva usa os componentes
 * tipados de cada record, normalizando textos e enums.</p>
 */
package com.dsg.nexusmod.mermar.apresentacao.evento;
