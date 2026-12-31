# H05 — `CAP-13` Nicolas Jaurés — `CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR`

| Campo | Valor |
|---|---|
| Tarefa | H05 |
| Capitão | Nicolas Jaurés (`CAP-13`, porto Petite Goave) |
| Código | `CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR` |
| Fonte (leitura) | `docs/capitaes.md` §Nicolas Jaurés |
| Parâmetros no catálogo | `nacao=FRANCA`, `ouroExtraPorAcucar=1` |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | confirmar a janela exata em que a carta extra de carga é obtida |
| Implementação atual | provisória: carta extra ao abrir a compra em porto francês + bônus na venda de açúcar |

## Regra resumida (texto-fonte)

> Recebe uma carta de carga adicional em portos franceses e ganha 1 ouro extra
> por carta de açúcar vendida. Confirmar a janela exata em que a carta extra de
> carga é obtida.

## Perguntas para G0 (usar `ask_user`)

1. **Em que janela a carta extra é obtida?**
   - (a) ao **abrir a compra** no porto francês (comportamento atual:
     `ATIVIDADE_COMPRAR` sem cargas, primeira consulta da ação de porto);
   - (b) ao **atracar** no porto francês / entrar no porto;
   - (c) ao **iniciar a ação de porto** (qualquer atividade);
   - (d) somente ao **concluir uma compra** (ou na primeira compra);
   - (e) outra (descrever).
2. **Quantas vezes?** — atual: uma vez por abertura de compra (não duplica na
   mesma visita/consulta); confirmar se é uma por visita, por turno ou por
   compra.
3. **Depende de espaço no porão?** — atual: só recebe se houver capacidade
   livre; se o porão estiver cheio, não recebe (não descarta carga existente e
   não falha a compra). Confirmar.
4. **De onde vem a carta extra?** — atual: uma carta de carga do baralho de
   carga (qualquer mercadoria), não da oferta do porto. Confirmar.
5. **Bônus de açúcar:** atual `ouroExtraPorAcucar=1` por carta de açúcar
   vendida, em qualquer porto, somado ao total da venda (`bonusAcucar`).
   Confirmar se vale só em porto francês ou qualquer venda; e se é por carta de
   açúcar independentemente do preço/demanda.
6. **Interação com oferta/preço:** atual a carta extra não altera a oferta
   normal do porto nem os preços das mercadorias. Confirmar.

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/CargaAdicionalPortoFrancesEOuroExtraAcucar.java`
  (`CargaExtraGratuitaPortoHabilidade`). `portoElegivel` usa `nacao` (padrão
  `FRANCA`) via `ParametrosHabilidadeCapitao.portoDaNacao`;
  `ouroExtraPorAcucar` padrão 1 (mínimo 0).
- `Partida.executarCompraPorto`: na primeira consulta da compra
  (`!acaoPortoAtual.compraEmAndamento()`), chama `concederCargaExtraFrancesa`:
  - exige habilidade ativa e porto elegível;
  - verifica espaço livre com `capacidadeCargaDisponivel`;
  - compra uma carta de carga do baralho (`preparacao.comprarCartaCarga`) e
    adiciona à carga do jogador;
  - registra evento público/privado; o resultado da consulta inclui
    `cargaExtra` (`id`, `mercadoria`, `habilidade`) e `habilidade`.
- Na venda (`Partida.executarVendaPorto`), `bonusAcucarPorCarta` vem de
  `CargaExtraGratuitaPortoHabilidade.ouroExtraPorAcucar`; cada carta de açúcar
  vendida soma `bonusAcucarTotal`, exposto em `bonusAcucar`.
- Teste atual: `EfeitosHabilidadesCapitaesTest.cap13NicolasRecebeCargaExtraEmPortoFrancesEGanhaOuroExtraPorAcucar`
  (oferta normal intacta, carta extra ao abrir compra, sem duplicação na
  visita, porão cheio, liberar espaço antes, bônus de açúcar).
- Catálogo: `capitaes.xml` item `CAP-13` (`nacao=FRANCA`,
  `ouroExtraPorAcucar=1`); texto ainda diz "janela da carta extra pendente".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar a janela atual** (ao abrir a compra em porto francês,
  uma vez, com espaço livre): registrar evidência, atualizar o texto do catálogo
  e concluir sem mudança de código.
- **Se a janela mudar:**
  - **atracar/entrar no porto:** mover `concederCargaExtraFrancesa` para o
    ponto de entrada no porto (`finalizarMovimento` quando `destino.emPorto()`,
    ou fluxo de aporte) e garantir uma aplicação por entrada, não por consulta;
  - **iniciar ação de porto:** chamar no início de `executarAcaoPorto` quando o
    porto é francês, com controle de uma vez por ação/visita;
  - **concluir compra:** mover a concessão para depois da compra bem-sucedida
    em `executarCompraPorto`, consumindo a carta extra apenas se a compra
    ocorrer.
  - Criar marca de controle na ação de porto/turno se a janela exigir "uma vez
    por visita/turno" diferente do atual.
- **Se a exigência de espaço mudar** (ex.: permite descartar carga ou entra
  mesmo cheio): alterar `concederCargaExtraFrancesa` e o descarte/erro
  correspondente.
- **Se o bônus de açúcar mudar** (só porto francês, outro valor, etc.): ajustar
  a estratégia e o cálculo em `executarVendaPorto`.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-13`: remover "janela da carta
  extra pendente" e descrever a janela decidida no `<habilidade-especial>`;
  ajustar `<parametro>` se necessário.
- Atualizar ajuda/UI apenas se o texto mudar (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- janela decidida: a carta é obtida exatamente no momento decidido e não em
  outro;
- não duplica na mesma visita/consulta;
- porto não francês não concede;
- porão cheio conforme decisão (sem carta ou descarte);
- baralho de carga esgotado não quebra;
- bônus de açúcar (porta/valor conforme decisão);
- visão pública/privada e eventos `HABILIDADE_CAPITAO`.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H05: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-77) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-13`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado (3 falhas herdadas);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-77 (2026-12-30, G0 respondido pelo usuário):**
  - **Janela:** ao **abrir a compra** no porto elegível (porto francês).
  - **Efeito da carta adicional:** a "carta de carga adicional" é uma **carta a
    mais na oferta de compra** do porto (6 → 7; 8 → 9), vinda do baralho de
    carga e comprada pelas regras e preços normais — **não** é mais uma carta
    gratuita adicionada ao porão. Confirmado em G0 que vale também quando o
    rumor Milhares de Produtos fixa 5 cartas (→ 6), na oferta reduzida de
    compra consecutiva (3 → 4) e na rerrolagem em Santo Domingo (6 → 7).
  - **Vezes:** uma vez por turno (a abertura de compra já exige atividade não
    usada no turno).
  - **Espaço no porão:** deixa de ser pré-requisito (a carta é item da oferta).
  - **Bônus de açúcar:** mantido (`ouroExtraPorAcucar=1` por carta de açúcar
    vendida, em qualquer porto).
  - **Oferta/preços:** os itens normais permanecem os mesmos, com os mesmos
    preços; a carta adicional é um item normal (sem custo fixo de habilidade).
- **Implementação aplicada:** `executarCompraPorto` calcula
  `tamanho = base + 1` quando `habilidadeOfertaCompraAdicional` aplica (porto
  elegível) e registra evento/mensagem `HABILIDADE_CAPITAO`; a concessão
  gratuita `concederCargaExtraFrancesa` foi removida; `executarRerolarOfertaCompra`
  também soma +1; `consultaAbertaResultado` informa o campo `habilidade`
  (sem `cargaExtra`). Catálogo `CAP-13` atualizado.
- **Evidência:** `EfeitosHabilidadesCapitaesTest`
  `cap13NicolasVeCartaAdicionalNaOfertaDePortoFrancesEGanhaOuroExtraPorAcucar`
  (oferta 7 cartas preservando as 6 normais, compra da 7ª sem custo extra,
  porão sem carta gratuita, porão cheio não impede, porto não francês com 6,
  bônus de açúcar).
