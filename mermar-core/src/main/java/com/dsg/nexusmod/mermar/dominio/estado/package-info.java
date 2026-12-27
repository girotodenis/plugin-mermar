/**
 * Agrupadores internos do estado operacional do agregado {@code Partida}:
 * frota, guerras, rumores/glória/especialistas, NPCs, eventos, missões,
 * efeitos persistentes e estado da embarcação.
 *
 * <p>Arquitetura: cada holder mutável extrai um conjunto coeso de campos que
 * antes viviam em {@code Partida}; o agregado continua dono do lock e da
 * transação. Quem muta o holder deve estar sob o lock de {@code Partida}; as
 * consultas devolvem cópias imutáveis ({@code List.copyOf},
 * {@code Collections.unmodifiableMap}) e nunca expõem as coleções internas.
 * {@link com.dsg.nexusmod.mermar.dominio.estado.EstadoEmbarcacao} é a exceção de
 * desenho: é imutável e embrulha o documento JSON privado do jogador, devolvendo
 * um novo estado a cada transição.</p>
 *
 * <p>Regras principais: relações de guerra são simétricas; rumores secretos são
 * deduplicados por id e rumores visíveis são consumidos por código de efeito;
 * missões reivindicadas pertencem a um único jogador e o progresso é indexado por
 * {@code jogador|missão}; entradas de NPC agendadas são aplicadas por rodada
 * limite; demandas da Praga são guardadas por evento; danos da embarcação usam
 * chaves de {@code LocalImpacto} em minúsculo com compatibilidade ao nome legado;
 * a tripulação atual é limitada a zero e sincronizada com o dano de tripulação.</p>
 */
package com.dsg.nexusmod.mermar.dominio.estado;
