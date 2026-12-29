/**
 * Controladores MVC e contratos de ligação entre telas e casos de uso.
 *
 * <p>{@link com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida}
 * traduz eventos tipados ({@code EventoJogo}) em intenções
 * ({@code IntencaoJogo}) pelo canal
 * {@link com.dsg.nexusmod.mermar.apresentacao.controlador.CanalIntencoes},
 * mantém o cache de apresentação ({@code ModeloPartida} e {@code ModeloSala})
 * e notifica os ouvintes registrados via
 * {@link com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida}.
 * A tradução é dividida por área em
 * {@link com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPreparacao}
 * (preparação/draft),
 * {@link com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorTurnoAcoes}
 * (turno/ações/decisões/saque) e
 * {@link com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPorto}
 * (comércio/estaleiro/missões/rumores).</p>
 *
 * <p>Os controladores validam apenas presença e seleção dos dados de
 * apresentação (campos obrigatórios, enums e listas) e levantam
 * {@link java.lang.IllegalArgumentException}; nenhuma regra de negócio é
 * decidida aqui, pois o agregado autoritativo continua no domínio. A entrega
 * de eventos aos ouvintes ocorre na thread chamadora (o adaptador de UI
 * escolhe o executor), em listas copy-on-write, notificando partida antes de
 * sala e conexão antes de sala. A
 * {@link com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura} devolvida por
 * {@code assinar} cancela o ouvinte de forma idempotente.</p>
 */
package com.dsg.nexusmod.mermar.apresentacao.controlador;
