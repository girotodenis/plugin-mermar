package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

/**
 * Marca comum das estratégias registradas por {@code TipoEspecialista} em
 * {@link RegistroEspecialistas}.
 *
 * <p>As implementações são enums singleton sem estado e expõem capacidades
 * específicas por subinterfaces; o agregado obtém a capacidade desejada via
 * {@code RegistroEspecialistas.PADRAO.capacidade(tipo, Capacidade.class)}.
 * Nenhuma estratégia mantém estado nem importa {@code Partida}.</p>
 */
public interface EstrategiaEspecialista {
}
