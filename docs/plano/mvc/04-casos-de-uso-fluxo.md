# Fase 4 — Casos de uso e fluxo reutilizável

**Agente:** novo, diferente dos anteriores. **Pré-requisito:** fase 3 concluída.
Seguir [controlador](00-controlador-orquestracao.md) e
[estado](estado.md).

## Objetivo

Oferecer serviços e casos de uso tipados para o jogo e uma coordenação de fluxo
reutilizável por apresentações diferentes, sem transferir autoridade do
servidor para o cliente. Um mesmo artefato de núcleo pode conter domínio e
aplicação; separar pacotes/responsabilidades não exige criar outro JAR.

## Tarefas

1. Criar apenas as fachadas, serviços e casos de uso necessários para
   preparação, turnos, decisões, movimento, combate, porto/comércio, rumores,
   missões, saque, sucessão e encerramento. Os comandos representam intenções;
   o agregado autoritativo valida invariantes e produz resultados/visões.
2. Definir porta de acesso de partida com adaptador local para testes/uso
   independente e adaptador remoto para o protocolo existente. O servidor usa
   os mesmos casos de uso autoritativos, sem permitir ao cliente executar sobre
   uma cópia local como se fosse autoridade. Adaptar o jogador passivo que
   hoje está em `ServidorPartida` para uma política apropriada e testável.
3. Extrair a sequência de jogo e decisões pendentes do código de interface.
   Criar estado de fluxo neutro que expresse etapa, opções disponíveis,
   razões de bloqueio e efeitos de transição sem depender de Swing ou JSON.
   A decisão compartilhável de qual etapa apresentar pode viver na aplicação/
   coordenador neutro; criação de componentes e layout continuam na tecnologia.
4. Tratar a rota de movimento por etapas: correlação de respostas por sequência,
   chegada do estado e resposta em qualquer ordem, eventos de interrupção,
   falha/desconexão, timeout, decisões/combate, fim de turno e reconexão.
   O fluxo cliente decide quando enviar o próximo trecho; o servidor valida
   cada comando. A animação permanece na view: usar um sinal explícito de
   conclusão quando necessário para preservar o comportamento atual, sem
   colocar temporizador Swing no núcleo. Injetar agenda/relógio quando necessário.
5. Centralizar regras de disponibilidade e previsão compartilháveis hoje nas
   telas (rumor, compra, estaleiro, combate e outras identificadas), reaproveitando
   as regras autoritativas e distinguindo previsão de validação final. Não
   duplicar fórmulas ou permitir que uma previsão altere o resultado do jogo.
6. Definir contratos para atualização, identidade, erros e ciclo de vida dos
   listeners, inclusive entrega na thread da UI por adaptador. Assegurar que
   nenhuma assinatura receba dados privados de outro jogador.

## Validação e aceite

- Testes headless de fluxo e casos de uso: preparação, decisões, resumo,
  movimento com eventos fora de ordem/timeout/interrupção, combate, porto e
  fim de partida, com aleatoriedade e tempo controlados quando aplicável.
- Testes de contrato local/remoto e de autorização comprovam resultados
  equivalentes sem substituir a autoridade do servidor; sem dependência de UI.
- `mvn -B clean verify` passa integralmente; registrar evidências, pendências
  explícitas de adaptação visual para a fase 5 e criar commit local final
  conforme [controlador](00-controlador-orquestracao.md).
