# Fase 4 — GLORIA (37 códigos) e capacidades passivas

> Corresponde à "Etapa 3" do desenho original. É a maior família e introduz as
> interfaces de capacidade para efeitos usados fora do fluxo "usar carta".

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões, handoff),
  este arquivo, a **seção GLORIA** de `inventario-efeitos.md`,
  `EfeitoGloria`/`RegistroEfeitos`/contexto criados na Fase 2, `Gloria.java`,
  `Preparacao.java` e `CartasCatalogo.java` (somente pontos de consulta) e os
  métodos de GLORIA/capacidades em `Partida.java`.
- Não ler: arquivos das fases 3, 5–7 nem inventário de outras famílias.
- Não incluir as 8 cartas de especialista no registro de efeitos.

## Pré-requisitos

- Fase 3 concluída na memória (piloto validado, registro e adapter estáveis).
- Decidir se interfaces de capacidade ficam na camada de efeitos e como o
  adapter as expõe; registrar em `memoria.md`.

## Objetivo

- Migrar os 37 códigos de `aplicarEfeitoGloria` para
  `dominio.efeito.gloria`.
- Extrair para capacidades os usos passivos/modificadores (ataque mercante,
  combate, teste de perícia, turno/porto).
- Substituir o `switch` e a allow-list `efeitoGloriaImplementado` por registro.
- Manter as 8 cartas de especialista fora do registro e manter
  `Preparacao`/`CartasCatalogo` funcionando sem mudar JSON.

## Escopo detalhado

- Códigos implementados (37): ver allow-list atual de
  `efeitoGloriaImplementado` em `Partida.java` linha 7093 e confirmar com o
  inventário (seção GLORIA). Exemplos: `APRENDIZ_ADEPTO`, `SOBREVIVENTE`,
  `ACUMULAR_EM_QUALQUER_PORTO`, `CONTRABANDO`, `MOTIM`, `EXPLORACAO_HABIL`,
  `FALSAS_ACUSACOES`, `TRAMAR`, `O_AZARADO`, `TRAIDO`, `NEBLINA`, `ESCOLTA`,
  `REPAROS_EMERGENCIAIS`, `BRINDEM_RAPAZES`, `PRESA_FACIL`,
  `RERROLAR_COMBATE_DE_TRIPULACAO`, `PERDOAR`, `MALANDRAGEM`,
  `NAVEGAR_PERFEITAMENTE`, `RERROLAR_CANHAO`, `RECARGA_RAPIDA`,
  `RERROLAR_NAVEGACAO`, `TIRO_FROUXO`, `EVITAR_ABORDAGEM`, `RAJADA_DE_VENTO`,
  `NAVIO_COM_UMA_HISTORIA`, `AMIZADE_CONVENIENTE`, `VITIMA_DE_INFLUENCIA`,
  `DIARIO_DO_CAPITAO`, `SUBORNO_NO_MAR`, `GRANDE_ESCAPADA`,
  `ACABAR_COM_O_RUM`, `SALVE_O_QUE_PUDER`, `NOVOS_TRUQUES`, `INTERROGAR`,
  `ATIVIDADE_NAVAL`, `ELE_FOI_POR_ALI`.
- Capacidades (nomes provisórios):
  - `EfeitoAtaqueMercante`: opções e resolução de ícone/fuga para
    `REPAROS_EMERGENCIAIS`, `RERROLAR_CANHAO`, `TIRO_FROUXO`,
    `EVITAR_ABORDAGEM`, `RAJADA_DE_VENTO` (linhas 2484–2498).
  - `EfeitoCombate`: `RERROLAR_CANHAO`, `RERROLAR_NAVEGACAO`,
    `RERROLAR_COMBATE_DE_TRIPULACAO`, `RECARGA_RAPIDA` (linhas 2239–2241,
    10811, 10853).
  - `EfeitoTurno`/`EfeitoPorto`: efeitos persistentes (`CONTRABANDO`,
    `NEBLINA`, `EXPLORACAO_HABIL`, `SOBREVIVENTE`,
    `ACUMULAR_EM_QUALQUER_PORTO` etc.).
  - `EfeitoTestePericia`: modificadores de teste quando aplicável
    (`NAVEGAR_PERFEITAMENTE`, `NOVOS_TRUQUES`, `ATIVIDADE_NAVAL` etc.).
- Estado continua em `Partida` (`usosGloria`, `registrosGloria`,
  `bonusContrabandoPorJogador`, `neblinaCombateAtiva`, etc.); capacidades
  apenas leem/escrevem via contexto.

## Subtarefas sugeridas (delegação)

### 4.1 — Estratégias de uso de carta sem decisão assíncrona

- Migrar os 37 códigos em classes `dominio.efeito.gloria`, começando pelos
  simples (sem `JanelaSuspensao`).
- Preservar `ResultadoEfeitoGloria`, `extra` JSON, `registrarResolucaoGloria`
  e `usosGloria` (inclusive chaves como `efeito`, `ouro`).
- Manter: efeito não implementado/não confirmado não consome carta nem ação.

### 4.2 — Estratégias com decisão/janela

- `ELE_FOI_POR_ALI` e demais fluxos com `abrirJanelaSuspensao`/escolha.
- Preservar opções, textos, continuação e `escolhaPendente`.

### 4.3 — Capacidades de ataque mercante e combate

- Criar/implementar `EfeitoAtaqueMercante` e usar nas linhas 2484–2498.
- Criar/implementar `EfeitoCombate` e usar nas linhas 2239–2241, 10811, 10853.
- Preservar opções (ex.: `cartaId@LOCAL`, `cartaId@FUGA`), contadores de
  impactos/fugas e o JSON de relatório atual.

### 4.4 — Capacidades de turno/porto e teste de perícia

- Expor efeitos persistentes via `EfeitoTurno`/`EfeitoPorto` mantendo os
  campos de estado e os fluxos atuais (início/expiração de turno, porto,
  bônus, proteções).
- Expor modificadores de teste via `EfeitoTestePericia` sem mover a lógica
  geral de `executarTestePericia`.

### 4.5 — Trocar dispatch, allow-list e consumidores

- `aplicarEfeitoGloria` consulta o registro; `efeitoGloriaImplementado` delega
  ao registro mantendo assinatura e resultado (37 `true`, especialistas
  `false`).
- Validar `Preparacao` (linha 1095, JSON `efeitoImplementado`) e
  `CartasCatalogo` (linha 250) sem alterar comportamento.
- Remover métodos privados órfãos de GLORIA em `Partida`.

### 4.6 — Validação ampliada

- `mvn -pl mermar-core test` — incluir:
  `GloriaEspecialistaTest`, `GloriaCartasTest`, `GloriaGanhoTest`,
  `AtaqueMercante*Test`, `Combate*Test`, `EfeitosHabilidadesCapitaesTest`,
  `EfeitosZonasMapaTest`.
- `mvn -pl plugin-mermar -am test` (telas de resolução de glória e combate).
- Atualizar memória e handoff para a Fase 5.

## Fora de escopo

- Migrar as 8 cartas de especialista ou `TipoEspecialista`/`Especialista`.
- Alterar `CASCO_REFORCADO`/`TipoModificacao` (continua data-driven).
- Alterar regras de combate/ataque além de chamar as novas capacidades.
- Mudar nomes de campos JSON ou mensagens.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Teste de arquitetura verde.
- Nenhum `switch` de código de glória restante em `Partida`.

## Critério de aceite

- 37 códigos registrados; especialistas fora do registro.
- Uso de carta, capacidades de ataque/combate/turno/teste mantêm
  comportamento e testes.
- `efeitoGloriaImplementado` e campo `efeitoImplementado` inalterados.
- `Partida` sem dispatch inline por código de glória nos fluxos migrados.

## Registro na memória

- Status da Fase 4 = `concluída`.
- Classes de capacidade e pontos de uso substituídos.
- Códigos/cartas excluídos e motivo.
- Comandos/testes e resultado.
- Handoff para a Fase 5 (inventário EVENTO + arquivo da Fase 5).
