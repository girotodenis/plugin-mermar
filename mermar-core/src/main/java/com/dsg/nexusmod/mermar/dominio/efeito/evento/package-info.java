/**
 * Estratégias de resolução das cartas EVENTO e das cartas de entrada de NPC
 * ({@code NPC_ENTRADA}).
 *
 * <h2>Arquitetura</h2>
 * <ul>
 *   <li>{@link com.dsg.nexusmod.mermar.dominio.efeito.evento.EfeitoEvento} é o
 *       contrato comum: estratégias são enums sem estado com instância única
 *       ({@code INSTANCIA}) registradas por código de efeito em
 *       {@code RegistroEfeitos.PADRAO.evento()}.</li>
 *   <li>A resolução recebe
 *       {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento} e a
 *       carta {@link com.dsg.nexusmod.mermar.dominio.Evento}, e devolve
 *       {@code ResultadoEfeito} com {@code aplicado},
 *       {@code placeholderBloqueado} e detalhe.</li>
 *   <li>Os parâmetros específicos de cada carta vêm do catálogo por
 *       {@code Evento.parametro}/{@code Evento.parametroInteiro} (por exemplo
 *       {@code porto}, {@code fichas}, {@code intensidade}), com fallback para o
 *       local da carta quando aplicável. A entrada de NPC vem de
 *       {@code Evento.entradaNpc()}.</li>
 *   <li>Cartas com efeito não confirmado no catálogo são placeholder: permanecem
 *       bloqueadas. Os dados estruturados existentes só permitem aplicação
 *       provisória quando o fluxo externo autoriza; as estratégias aplicam o
 *       efeito sempre que os parâmetros obrigatórios estão presentes e
 *       devolvem {@code placeholderBloqueado=true} quando faltam dados de
 *       entrada (ex.: {@code NPC_ENTRADA} sem {@code EntradaNpc}).</li>
 * </ul>
 *
 * <h2>Regras de negócio principais</h2>
 * <ul>
 *   <li>{@code GUERRA_E_PAZ}: alterna entre encerrar todas as guerras ativas
 *       (navais voltam a fragatas) e sortear duas nações em guerra (fragatas
 *       navais viram Man-o-Wars).</li>
 *   <li>{@code CLEMENCIA}: habilita perdão livre no próximo turno de cada
 *       capitão (5 ouros, máximo 1 recompensa, 1 uso por jogador).</li>
 *   <li>{@code ATAQUE_SAN_JUAN}: troca a nação do porto do evento e guarda a
 *       nação anterior para restauração ao fim da rodada se a carta não for
 *       mantida.</li>
 *   <li>{@code MUITO_QUIETO}: compra até dois eventos do baralho e os resolve
 *       recursivamente; entre duas tempestades, aplica apenas a de maior
 *       intensidade e registra a menor como ignorada.</li>
 *   <li>{@code FORTE_NO_CRIME}: aumenta em 1 as recompensas existentes de
 *       Inglaterra e Holanda dos jogadores; {@code PRAGA} retira fichas de
 *       demanda da reserva e bloqueia os portos correspondentes na rodada;
 *       {@code TEMPESTADE} valida a intensidade (&gt; 0), cuja vigência é o
 *       máximo entre eventos ativos.</li>
 *   <li>{@code NPC_ENTRADA} é assíncrono: agenda a entrada para a rodada
 *       informada ou para o fim da rodada atual quando {@code rodada <= 0}.</li>
 * </ul>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.evento.EfeitoEvento
 * @see com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento
 */
package com.dsg.nexusmod.mermar.dominio.efeito.evento;
