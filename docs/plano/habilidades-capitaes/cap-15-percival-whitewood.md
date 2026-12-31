# H06 — `CAP-15` Percival Whitewood — `COMPRAR_CARGA_EXTRA_PORTO_INGLES`

| Campo | Valor |
|---|---|
| Tarefa | H06 |
| Capitão | Percival Whitewood (`CAP-15`, porto Old Providence) |
| Código | `COMPRAR_CARGA_EXTRA_PORTO_INGLES` |
| Fonte (leitura) | `docs/capitaes.md` §Percival Whitewood |
| Parâmetros no catálogo | `nacao=INGLATERRA`, `custo=1` |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | confirmar como a carta extra interage com a oferta e com o preço das mercadorias |
| Implementação atual | provisória: item extra no topo da oferta por 1 ouro, sem alterar preços |

## Regra resumida (texto-fonte)

> Em portos ingleses, antes de comprar mercadorias, pode pagar 1 ouro para
> obter uma carta de carga extra. Confirmar como essa carta interage com a
> oferta e com o preço das mercadorias.

## Perguntas para G0 (usar `ask_user`)

1. **Como a carta extra entra na oferta?**
   - (a) como **item separado** no topo da oferta, por custo fixo de 1 ouro
     (comportamento atual: `criarOfertaCargaExtraIngles` devolve
     `ItemOferta` próprio e é inserido em `oferta.add(0, ...)`);
   - (b) aumenta o tamanho da oferta normal (ex.: 6 -> 7 mercadorias no mesmo
     formato/preço);
   - (c) é uma opção à parte, fora da oferta (comando próprio);
   - (d) outra (descrever).
2. **Qual a interação com o preço das mercadorias?**
   - (a) a carta extra custa fixo 1 ouro e **não** altera preços/oferta normal
     (comportamento atual);
   - (b) o custo é o preço de mercado da mercadoria + 1 ouro;
   - (c) a carta extra altera o preço das demais (ex.: desconto/acréscimo);
   - (d) outra.
3. **Quando é oferecida?** — atual: ao abrir a compra (`ATIVIDADE_COMPRAR`, antes
   de escolher cargas) em porto inglês; confirmar se é uma vez por ação/visita
   e se pode ser usada junto com a compra normal.
4. **De onde vem a carta extra?** — atual: uma carta do baralho de carga
   (qualquer mercadoria, não necessariamente da oferta do porto). Confirmar.
5. **Limite de porão:** atual exige espaço livre; se o porão estiver cheio, a
   compra do item extra é rejeitada com `COMPRA_INVALIDA` (não descarta nada).
   Confirmar.
6. **Custo fixo 1 ouro mesmo sem demanda/desconto?** — confirmar se o custo é
   sempre 1 ouro e não recebe descontos de zona/rumores.

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/ComprarCargaExtraPortoIngles.java`
  (`CompraCargaExtraPortoHabilidade`). `portoElegivel` usa `nacao` (padrão
  `INGLATERRA`) via `ParametrosHabilidadeCapitao.portoDaNacao`; `custo` padrão
  1 (mínimo 0).
- `Partida.executarCompraPorto`: na primeira consulta da compra, chama
  `criarOfertaCargaExtraIngles`:
  - exige habilidade ativa e porto elegível;
  - compra uma carta do baralho de carga (`preparacao.comprarCartaCarga`);
  - cria `AcaoPorto.ItemOferta(carta.id(), mercadoria, custo, codigo)` e a
    oferta é montada com esse item em primeiro lugar (`oferta.add(0, ...)`);
  - registra mensagem privada "oferta de carga extra por N ouro(s) antes das
    compras normais".
- A compra soma o custo extra ao total (`totalOuros`), expõe `custoExtra` e
  `habilidade`; os preços normais da oferta não mudam. Porão cheio ao comprar o
  item extra resulta em `COMPRA_INVALIDA`.
- Teste atual: `EfeitosHabilidadesCapitaesTest.cap15PercivalOfertaCargaExtraPorUmOuroNoTopoSemAlterarMercado`
  (7 itens na oferta, extra no índice 0 custo 1, preço total +1, porão cheio
  rejeita, porto não inglês sem extra).
- Catálogo: `capitaes.xml` item `CAP-15` (`nacao=INGLATERRA`, `custo=1`); texto
  ainda diz "interação com a oferta pendente".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar o comportamento atual** (item extra no topo por 1
  ouro fixo, sem alterar preços, uma vez por abertura de compra em porto
  inglês): registrar evidência, atualizar o texto do catálogo e concluir sem
  mudança de código.
- **Se a interação com a oferta mudar** (ex.: aumentar oferta normal, opção
  fora da oferta, outro preço):
  - ajustar `criarOfertaCargaExtraIngles` e o ponto de inserção em
    `executarCompraPorto`;
  - se virar item da oferta normal, rever `AcaoPorto.ItemOferta` (campo
    `habilidade`) e o cálculo em `executarCompraPorto` para não cobrar o custo
    errado;
  - se virar comando/opção própria, definir o comando/atividade e a validação.
- **Se o preço mudar** (custo = preço de mercado + 1, desconto etc.): ajustar o
  cálculo do item extra e o total, mantendo o preço normal das outras cargas
  conforme a decisão.
- **Se a janela mudar** (ex.: só após comprar, ou uma vez por turno): mover a
  criação da oferta extra ou adicionar marca de controle na ação de porto.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-15`: remover "interação com a
  oferta pendente" e descrever a decisão no `<habilidade-especial>`; ajustar
  `<parametro>` se necessário.
- Atualizar ajuda/UI apenas se o texto mudar (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- formato da oferta conforme decisão (item separado vs oferta ampliada);
- custo/preço conforme decisão (fixo 1, preço + 1 etc.) e total da compra;
- oferta normal sem alteração de preços (se mantido);
- porto não inglês sem oferta extra;
- porão cheio conforme decisão;
- baralho de carga esgotado não quebra;
- visão pública/privada e eventos/mensagens.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H06: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-78) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-15`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado (3 falhas herdadas);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-78 (2026-12-30, G0 respondido pelo usuário):**
  - **Oferta:** em porto inglês, ao abrir a compra, a oferta normal é
    ampliada em **+1 carta** do baralho (6 → 7; 8 → 9), como no `CAP-13`.
  - **Preço:** a carta adicional é comprada pelo **preço normal de mercado**
    — o custo fixo de 1 ouro foi removido (G0 desambiguado: "oferta normal + 1
    carta, todas pelo preço normal").
  - **Janela:** ao abrir a compra (uma vez por turno pela regra de atividade).
  - **Origem:** baralho de carga.
  - **Porão cheio:** segue a regra normal de compra (`COMPRA_INVALIDA` ao
    exceder a capacidade); nada é descartado.
  - **Descontos:** regras normais de zona/rumor, sem custo fixo próprio.
- **Implementação aplicada:** `habilidadeOfertaCompraAdicional` passou a
  considerar `COMPRAR_CARGA_EXTRA_PORTO_INGLES` (porto inglês) além de
  `CAP-13`; removidos `criarOfertaCargaExtraIngles`, o suporte a item de
  oferta com custo fixo (`AcaoPorto.ItemOferta.custoFixo/habilidade`,
  `custoExtra`/`habilidadeExtra` no JSON de compra), o método `custo` da
  estratégia/interface e o parâmetro `custo` obrigatório em
  `HabilidadeCapitao.EfeitoProvisorio` e no catálogo. Catálogo `CAP-15`
  atualizado.
- **Evidência:** `EfeitosHabilidadesCapitaesTest`
  `cap15PercivalAmpliaOfertaDeCompraEmPortoInglesComPrecoNormal`.
