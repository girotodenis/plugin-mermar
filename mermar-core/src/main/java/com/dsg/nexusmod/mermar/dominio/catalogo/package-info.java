/**
 * Porta de obtenção do catálogo do jogo.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo} é
 * uma interface funcional que entrega o modelo imutável
 * {@link com.dsg.nexusmod.mermar.dominio.Catalogo} e emite avisos de carga por um
 * {@code Consumer<String>}. O domínio não conhece recursos, XML, ClassLoader nem
 * validação de arquivos — tudo isso fica na implementação de infraestrutura,
 * enquanto o catálogo entregue é consumido por preparação, partida e
 * apresentação sem expor {@code Catalogo.Dados}.</p>
 *
 * <p>Regras principais: {@code carregar()} usa um consumidor de avisos nulo
 * (descartando os avisos); {@code carregarProvisorio(...)} é um perfil explícito
 * de testes/diagnóstico que mantém todos os itens placeholder e preenche perícias
 * 2/2/2/2 apenas em capitães placeholder ainda sem perícias, avisando a carga;
 * o fluxo padrão de partida nunca aplica esse perfil silenciosamente.</p>
 */
package com.dsg.nexusmod.mermar.dominio.catalogo;
