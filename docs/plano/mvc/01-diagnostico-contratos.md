# Fase 1 — Diagnóstico e contratos

**Agente:** novo, exclusivo desta fase. **Pré-requisito:** nenhum.
Seguir [controlador](00-controlador-orquestracao.md) e atualizar
[estado](estado.md). Esta fase estabelece a linha de base; não reescreve o
jogo nem implementa as fases posteriores.

## Tarefas

1. Conferir estado do Git, JDK 25, Maven e dependência local `nexusmod-api`;
   executar `mvn -B clean verify`. Registrar testes executados, falhas e
   ignorados a partir dos relatórios; não usar contagens antigas como meta.
   Se a linha de base falhar, seguir o tratamento de bloqueio do controlador.
2. Inventariar as fronteiras reais e seus consumidores:
   - `dominio/Partida`, `Preparacao`, `VisaoPublica`/`VisaoPrivada`,
     `Catalogo`, catálogos XML e os demais tipos que usam JSON do host;
   - `rede/ServidorPartida`, `ClientePartida`, `SessaoRede`, protocolo,
     sequência, reconexão, respostas, jogador passivo e `BarramentoRede`.
     Atenção: o executor padrão deste último usa Swing/EDT.
   - controllers, estado compartilhado e telas; incluir `TabuleiroPanel`,
     `ItensZona` e `DetalheItemZona`, que misturam dados/formatos e desenho.
   Identificar também testes, fixtures, recursos, scripts, CI e PF4J afetados.
3. Registrar contratos observáveis atuais: comandos, erros, ordem e formatos
   de mensagens, efeitos de comandos duplicados/rejeitados, visões de cada
   jogador, fases/decisões, prioridade de apresentação e fechamento de telas.
   Distinguir fluxo autoritativo, fluxo compartilhável do cliente e animação.
4. Definir no registro da fase os contratos-alvo iniciais, sem prometer formato
   definitivo não validado:
   - comando de caso de uso, resultado, erro e consulta/visão autorizada;
   - model de tela -> controller MVC -> entrada tipada -> caso de uso;
   - estado de fluxo compartilhável e disponibilidades/motivos, sem objetos
     Swing nem dados privados de terceiros;
   - adaptadores locais e de rede, mantendo servidor autoritativo.
   Especificar o dono das decisões, como modelos são atualizados e como
   incompatibilidades do protocolo são evitadas.
5. Escolher e justificar uma extração gradual dos módulos para a fase 2,
   inclusive como manter temporariamente JSON do host sem afirmar que o
   domínio já é independente. Planejar como conservar o caminho do JAR,
   `plugin.properties`, recursos, processador PF4J, scripts e CI.
6. Identificar testes de caracterização faltantes para regras, UX, isolamento
   privado e protocolo. Adicionar somente os necessários para cobrir os primeiros
   fluxos que serão migrados; não modificar o comportamento.

## Saída e aceite

Registro de contratos e dependências na transferência em `estado.md`, com
decisões comprovadas e pendências para a fase 2. Executar novamente todos os
testes e verificações comuns após eventuais alterações, registrar resultados e
criar o commit local final conforme o controlador. Não iniciar a fase 2 se a
linha de base estiver bloqueada.
