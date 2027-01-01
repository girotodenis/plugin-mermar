/**
 * Modo teste explícito do agregado: política de permissão, harness dos comandos
 * exclusivos e porta de acesso ao estado mantido em {@code Partida}.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.testes.ModoTeste} guarda
 * o flag e a regra de permissão;
 * {@link com.dsg.nexusmod.mermar.dominio.testes.HarnessModoTeste} concentra
 * validação, efeitos e registro dos comandos de teste; e
 * {@link com.dsg.nexusmod.mermar.dominio.testes.PortaModoTeste} é a ponte pela
 * qual o harness lê e muta o estado, sem tirar o estado do agregado (D-008).
 * {@link com.dsg.nexusmod.mermar.dominio.testes.AcoesModoTeste} define os nomes
 * canônicos das ações.</p>
 *
 * <p>Regras principais: as três ações ({@code ESCOLHER_EVENTO},
 * {@code ADICIONAR_CARTA_TESTE} e {@code ADICIONAR_RECURSO_TESTE}) só funcionam
 * com o modo teste ativo; escolha de evento é exclusiva do anfitrião, exige
 * seleção pendente e só é preparada com a seleção manual de capitães ativa
 * (caso contrário o evento é sorteado normalmente); adicionar cartas/recurso
 * exige partida em andamento; cartas
 * de teste aceitam apenas {@code MISSAO}, {@code GLORIA} e {@code RUMOR} do
 * catálogo, rejeitando duplicatas no inventário do alvo; adicionar cartas ao
 * inventário de outro jogador exige ser anfitrião; recurso {@code OURO} exige
 * quantidade positiva e sem estouro, e {@code CARGA} exige espaço no porão e carta
 * disponível. O harness registra evento, mensagem privada, resultado JSON e
 * incrementa a versão, reproduzindo o comportamento de produção.</p>
 */
package com.dsg.nexusmod.mermar.dominio.testes;
