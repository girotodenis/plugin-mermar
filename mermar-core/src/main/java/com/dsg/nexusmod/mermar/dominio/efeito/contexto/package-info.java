/**
 * Adaptador único entre a camada de efeitos e o agregado
 * {@link com.dsg.nexusmod.mermar.dominio.Partida}.
 *
 * <p>{@link com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida}
 * implementa simultaneamente os contextos de todas as famílias
 * ({@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor},
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria},
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento} e
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao}) e
 * encaminha cada operação ao acesso interno de efeitos de {@code Partida}
 * ({@code Partida.AcessoEfeitos}) ou aos métodos públicos do próprio agregado
 * (recompensas, glória pública, eventos, NPCs e combate de tripulação).</p>
 *
 * <h2>Regras técnicas</h2>
 * <ul>
 *   <li>Esta classe é o único ponto de {@code dominio.efeito} autorizado a
 *   importar {@code Partida}; estratégias e demais tipos da camada só enxergam
 *   as interfaces de contexto.</li>
 *   <li>O adaptador não guarda estado próprio: mantém apenas as referências à
 *   partida e ao seu acesso de efeitos; toda a mutação e validação continuam
 *   sob responsabilidade do agregado.</li>
 *   <li>As sobrecargas tipadas (D-022) herdadas de mais de um contexto são
 *   reimplementadas aqui apenas para desambiguar e delegar às mesmas operações
 *   {@code String} (D-011), sem mudar comportamento.</li>
 * </ul>
 */
package com.dsg.nexusmod.mermar.dominio.efeito.contexto;
