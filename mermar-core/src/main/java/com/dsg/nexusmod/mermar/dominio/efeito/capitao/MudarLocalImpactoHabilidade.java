package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Capacidade de habilidade de capitão alterar o local de um impacto recebido
 * em combate naval.
 *
 * <p>Marca adicional sobre {@link EfeitoCombateHabilidade}: o limite de usos
 * por batalha vem de {@code usosPorBatalha} e o agregado abre a mudança de
 * local antes de aplicar o impacto (não se aplica a ataques mercantes quando o
 * catálogo marca {@code ataqueMercante=false}).</p>
 */
public interface MudarLocalImpactoHabilidade extends EfeitoCombateHabilidade {
}
