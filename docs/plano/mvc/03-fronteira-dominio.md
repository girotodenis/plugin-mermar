# Fase 3 — Fronteira tipada e domínio independente

**Agente:** novo, diferente dos anteriores. **Pré-requisito:** fase 2 concluída.
Seguir [controlador](00-controlador-orquestracao.md) e
[estado](estado.md).

## Objetivo

Permitir compilar e consumir o núcleo do jogo sem `nexusmod-api`, Swing ou
transporte de rede. Preservar compatibilidade do protocolo existente por
adaptação nas bordas, não por uma reescrita simultânea do produto.

## Tarefas

1. Identificar todos os tipos JSON do host na API pública, campos, resultados,
   visões, estado privado e testes do núcleo. Substituí-los progressivamente
   por comandos, resultados, eventos e snapshots tipados, com cópias seguras e
   validação equivalente. `VisaoPublica`/`VisaoPrivada` atuais são invólucros
   de JSON; não tratá-los como tipos independentes sem modificá-los.
2. Colocar conversão JSON existente em adaptadores de protocolo externos ao
   núcleo. Durante a migração, versões legadas podem coexistir apenas fora do
   núcleo e com responsabilidade clara; preservar nomes, tipos, valores
   opcionais, erros e sequências observáveis da rede. Não copiar código de
   terceiros nem introduzir dependência do host como solução permanente.
3. Separar o modelo de catálogo de leitura XML/recursos e logging, movendo o
   carregador para adaptador adequado ou outra fronteira explícita. Garantir
   entrega dos catálogos reais ao plugin e, para um consumidor independente,
   documentar e testar como fornecer dados e recursos. Não remover validações.
4. Evitar acesso de uma view ao estado completo: gerar snapshots públicos e
   privados autorizados para cada identidade, inclusive decisões, cartas e
   preparações secretas. Conservar tratamento de comandos duplicados e rejeitados.
5. Evitar uma divisão arriscada e completa de `Partida` nesta fase. Extrair
   internamente apenas o necessário, mantendo invariantes, sincronização,
   ordem das operações e comportamento testado.
6. Tornar a fronteira de notificações/executores neutra: a implementação
   Swing/EDT pertence ao adaptador de apresentação, não à biblioteca. Não
   substituir silenciosamente a política de threads do plugin.

## Validação e aceite

- Compilar e testar o módulo do núcleo isoladamente, com classpath e árvore de
  dependências comprovando ausência de `nexusmod-api`, Swing, PF4J e rede.
  Conferir imports e referências qualificadas além do POM; bibliotecas padrão
  Java que não imponham UI/rede não são proibidas.
- Testar conversão de comandos/resultados, contrato da rede e visões para pelo
  menos dois jogadores, inclusive sigilo, rejeição, duplicata e reconexão.
- `mvn -B clean verify` na raiz passa integralmente e o plugin ainda empacota
  e carrega como na fase 2. Registrar evidências e criar commit local final
  conforme [controlador](00-controlador-orquestracao.md).
