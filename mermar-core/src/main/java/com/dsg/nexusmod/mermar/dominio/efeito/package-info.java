/**
 * Camada de efeitos das cartas do jogo, separada por família (RUMOR, GLORIA,
 * EVENTO e MISSAO).
 *
 * <h2>Arquitetura</h2>
 * <ul>
 *   <li>{@link com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos} é a fonte
 *   única dos códigos de efeito implementados: mapeia cada código
 *   {@link com.dsg.nexusmod.mermar.dominio.EfeitoCarta} para uma estratégia
 *   sem estado da família correspondente.</li>
 *   <li>Cada família possui um contrato de estratégia
 *   ({@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.EfeitoRumor},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.evento.EfeitoEvento} e
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao}) e um contexto
 *   mínimo de operações ({@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento} e
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao}).</li>
 *   <li>Os contextos são implementados por um único adaptador,
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida},
 *   que delega ao agregado {@link com.dsg.nexusmod.mermar.dominio.Partida}.</li>
 *   <li>As estratégias devolvem resultados tipados
 *   ({@link com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria} ou
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito}) e podem
 *   declarar capacidades opcionais por meio de
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante} e
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.EfeitoGloriaNegativoCargaOuro}.</li>
 * </ul>
 *
 * <h2>Regras de negócio e restrições técnicas</h2>
 * <ul>
 *   <li>As estratégias são enumerações singleton sem estado mutável: o estado
 *   permanece em {@code Partida} e é acessado exclusivamente pelo contexto.</li>
 *   <li>Nenhuma classe de {@code dominio.efeito} importa
 *   {@link com.dsg.nexusmod.mermar.dominio.Partida}, exceto o adaptador
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida}.</li>
 *   <li>O despacho é feito por código de efeito via
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos}, sem
 *   {@code switch} por código nas estratégias; códigos ausentes do registro
 *   significam efeito não implementado/bloqueado.</li>
 *   <li>Os contratos primários usam {@code String jogadorId} (decisão D-011);
 *   as sobrecargas com {@link com.dsg.nexusmod.mermar.dominio.valor.JogadorId}
 *   são adaptadores tipados que apenas delegam (decisão D-022).</li>
 *   <li>Mensagens de texto (detalhes de resultado, mensagens privadas e eventos
 *   públicos) fazem parte do comportamento observável e não devem ser alteradas
 *   por refatorações.</li>
 * </ul>
 */
package com.dsg.nexusmod.mermar.dominio.efeito;
