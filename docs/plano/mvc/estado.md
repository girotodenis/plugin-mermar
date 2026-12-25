# Estado da execução

Controlador: [00-controlador-orquestracao.md](00-controlador-orquestracao.md).
Este arquivo registra a execução futura; a criação dos planos não executa
nenhuma fase.

| Fase | Plano | Estado | Agente | Commit | Resultado |
|---|---|---|---|---|---|
| 1 | [Diagnóstico e contratos](01-diagnostico-contratos.md) | pendente | — | — | — |
| 2 | [Modularização](02-modularizacao.md) | pendente | — | — | — |
| 3 | [Fronteira do domínio](03-fronteira-dominio.md) | pendente | — | — | — |
| 4 | [Casos de uso e fluxo](04-casos-de-uso-fluxo.md) | pendente | — | — | — |
| 5 | [MVC da apresentação](05-mvc-apresentacao.md) | pendente | — | — | — |
| 6 | [Validação da biblioteca](06-validacao-biblioteca.md) | pendente | — | — | — |

Preencher o hash de uma fase ao iniciar a seguinte, consultando o Git; o último
hash pode ser obtido no histórico. Não antecipar um hash nem alterar um commit
para gravá-lo nele mesmo.

## Transferências

Adicionar uma seção por fase ao executá-la:

```text
Fase e agente:
Commit anterior:
Entregas e contratos:
Adaptações temporárias / fase responsável pela remoção:
Verificações, quantidade de testes e resultados:
Compatibilidade e limitações:
Bloqueios / decisões:
Próximo passo:
```

Se uma fase estiver bloqueada, anotar o motivo e as evidências aqui sem marcar
conclusão. Respeitar o protocolo de isolamento de alterações e commit do
controlador.
