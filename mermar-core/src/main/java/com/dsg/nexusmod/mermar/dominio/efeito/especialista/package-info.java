/**
 * Estratégias dos passivos de especialistas contratados.
 *
 * <p>{@link com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas}
 * associa apenas o {@code TipoEspecialista} dos especialistas com comportamento
 * concreto no domínio: {@code MESTRE_CARPINTEIRO} (reparo de um impacto ao fim
 * do turno) e {@code COMISSARIO_DE_BORDO} (bônus de venda no porto e imunidade
 * genérica a cartas de glória que afetam negativamente sua carga ou ouro, como
 * Malandragem). Tipos presentes somente no catálogo não são registrados.</p>
 *
 * <p>As capacidades são interfaces de marca ou contratos mínimos
 * ({@code ReparoFimDeTurnoEspecialista}, {@code EfeitoVendaEspecialista},
 * {@code ImunidadeGloriaCargaOuroEspecialista} e
 * {@code ImunidadeMalandragemEspecialista}) consultadas pelo agregado via
 * {@code RegistroEspecialistas.PADRAO.capacidade(tipo, Capacidade.class)}. As
 * estratégias são enums sem estado; dano do navio, eventos, mensagens e versão
 * da partida são acessados por
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.especialista.ContextoEspecialista}.
 * O passivo de reparo exige dados provisórios aplicáveis do especialista e
 * não atua quando há pendência catalogada
 * {@code efeito-impressao-repeticao-navegacao}.</p>
 *
 * <p>Fronteira arquitetural: este pacote não importa {@code Partida} nem a
 * camada de apresentação; o adaptador do agregado implementa o contexto.</p>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.especialista.EstrategiaEspecialista
 * @see com.dsg.nexusmod.mermar.dominio.efeito.especialista.ContextoEspecialista
 * @see com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas
 */
package com.dsg.nexusmod.mermar.dominio.efeito.especialista;
