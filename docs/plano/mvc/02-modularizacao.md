# Fase 2 — Modularização incremental

**Agente:** novo, diferente do anterior. **Pré-requisito:** fase 1 concluída.
Seguir [controlador](00-controlador-orquestracao.md) e
[estado](estado.md); inspecionar o commit e os contratos anteriores.

## Objetivo

Criar fronteiras de build graduais mantendo o plugin executável e todos os
testes. Não declarar o núcleo independente antes de remover o JSON do host:
essa remoção pertence à fase 3.

## Tarefas

1. Definir um reator Maven mínimo: módulo de núcleo de jogo, módulo do plugin
   e outros módulos somente quando exigidos por dependências reais. Planejar o
   artefato público final do núcleo com aplicação/fluxo reutilizável. Não impor
   uma separação física `infra`/`swing` que cause ciclos ou aumente o build sem
   necessidade.
2. Mover código, testes e recursos coerentemente. Resolver acessos
   package-private, fixtures e referências de maneira segura, sem ampliar API
   pública indiscriminadamente. O núcleo pode depender temporariamente da API
   JSON do host; registrar exatamente a dívida para a fase 3.
3. Preservar carregamento de catálogos e binários, filtragem de recursos,
   descriptor/extensões PF4J, `provided` do host e versão Java. Adaptar scripts,
   README e CI que esperam `target/plugin-mermar-*.jar` e
   `target/classes/plugin.properties`; manter seus contratos ou alterar todos
   os consumidores conjuntamente.
4. Verificar como o NexusMod carrega dependências do plugin. Produzir um
   artefato realmente carregável com as classes necessárias sem duplicar APIs
   do host incompatíveis com o classloader. Verificar o JAR e metadados; quando
   o ambiente permitir, executar o smoke test apropriado no host. Se não for
   possível comprovar carregamento, registrar bloqueio em vez de presumir.
5. Ajustar invocações de build e execução do editor de mapa. Preservar rede,
   estado de sessão, ordem de eventos e UI. Alterações apenas estruturais devem
   passar pelos mesmos testes e fixtures.

## Validação e aceite

- `mvn -B clean verify` na raiz executa **todos** os testes dos módulos, com
  relatórios e contagens comparáveis à fase 1; investigar testes não descobertos.
- Inspecionar o artefato do plugin, recursos XML/imagens, binário bore e
  descritores; comprovar integração de carregamento e scripts afetados.
- Documentar comandos de build, dívidas temporárias e próximos arquivos na
  transferência. Criar commit local final após testes verdes, conforme
  [controlador](00-controlador-orquestracao.md).
