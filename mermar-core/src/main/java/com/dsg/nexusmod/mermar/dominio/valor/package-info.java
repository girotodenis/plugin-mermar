/**
 * Objetos de valor e identificadores tipados do domínio.
 *
 * <p>Arquitetura: todos são records imutáveis com igualdade por valor. Os IDs
 * ({@link com.dsg.nexusmod.mermar.dominio.valor.CapitaoId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.CartaId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.DecisaoId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.EventoId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.JogadorId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.NpcId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.PartidaId},
 * {@link com.dsg.nexusmod.mermar.dominio.valor.PortoId} e
 * {@link com.dsg.nexusmod.mermar.dominio.valor.ZonaId}) evitam o uso de
 * {@code String} solta e preservam o texto original sem normalizar espaços. Os
 * valores numéricos ({@link com.dsg.nexusmod.mermar.dominio.valor.Ouro} e
 * {@link com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa}) são não
 * negativos e retornam novos objetos nas operações de soma e subtração.</p>
 *
 * <p>Regras principais: identificadores nulos ou em branco lançam
 * {@code IllegalArgumentException} com mensagem padronizada; valores negativos
 * também são rejeitados; a aritmética usa {@code Math.addExact} /
 * {@code Math.subtractExact}, propagando {@code ArithmeticException} em estouro e
 * rejeitando subtração que resultaria em negativo. Limites de jogo (como os 5
 * níveis de recompensa por nação) pertencem ao agregado, não a estes valores.</p>
 */
package com.dsg.nexusmod.mermar.dominio.valor;
