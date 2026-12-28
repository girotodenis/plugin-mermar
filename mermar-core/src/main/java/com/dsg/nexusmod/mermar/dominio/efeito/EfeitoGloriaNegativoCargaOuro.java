package com.dsg.nexusmod.mermar.dominio.efeito;

/**
 * Capacidade opcional de estratégias de GLÓRIA cujo efeito prejudica
 * negativamente a carga ou o ouro de outro jogador (ex.: {@code Malandragem}).
 *
 * <p>O mecanismo é genérico: qualquer estratégia de glória que declare esta
 * capacidade é reconhecida pelos fluxos de imunidade de especialistas (ex.:
 * Comissário de bordo é imune a todas as cartas de glória que afetam
 * negativamente sua carga ou ouro). A estratégia é sem estado e a
 * classificação fica declarada no próprio efeito, sem listas de códigos no
 * especialista ou no agregado.</p>
 */
public interface EfeitoGloriaNegativoCargaOuro {
}
