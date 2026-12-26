# Fase 5 — MVC da apresentação

**Agente:** novo, diferente dos anteriores. **Pré-requisito:** fase 4 concluída.
Seguir [controlador](00-controlador-orquestracao.md) e
[estado](estado.md).

## Objetivo

Fazer as telas Swing consumirem models e emitirem eventos, enquanto controllers
traduzem dados da apresentação para entradas dos casos de uso e devolvem
resultados em models. Reutilizar o fluxo neutro e preservar a experiência.

## Tarefas

1. Inventariar todos os fluxos/telas ainda conectados diretamente a protocolo,
   JSON, regras, cálculo ou navegação. Planejar e registrar migração por
   fatias completas, não apenas mover nomes de classes:
   - sala, conexão, preparação, draft e seleção;
   - tabuleiro, menus flutuantes, ações, detalhes de zona e ajuda contextual;
   - compra, venda, estaleiro, recrutamento, rumor e missões;
   - combate, ataque mercante, glória, decisões, saque, sucessão e fim;
   - catálogos, editor de mapa, cabeçalho, notificações e ciclo de vida.
   O editor e ferramentas auxiliares não devem perder funcionalidades.
2. Por fatia, definir model tipado de entrada/saída e controller. O controller
   converte campos/seleções em comandos tipados; entidades e estado da partida
   são criados e validados na camada responsável. Dados da view não devem
   reconstruir agregados completos ou contornar a autorização do servidor.
3. Mover decisões de jogo, previsões e sequência reaproveitável remanescentes
   para os serviços/fluxo neutro da fase 4. A view fica com desenho, ícones,
   layout, interação, seleção visual, animações e formatação tecnológica.
   Política compartilhável de apresentação não deve ficar enterrada em Swing.
4. Adaptar `MermarTelaController`, `MermarAcoesController`,
   `MermarEstadoJogo` e os demais pontos de integração do host, separando
   callbacks de tela, cache/sessão e serviços conforme responsabilidades reais.
   Aplicar atualizações na EDT, cancelar listeners/timers ao ocultar ou descartar
   e preservar notificações, foco, acessibilidade, prioridade e transições.
5. Substituir leitura direta de JSON e assinaturas diretas de rede nas views do
   jogo por models/eventos de controller; limitar protocolo aos adaptadores.
   Revisar `ItensZona`/`DetalheItemZona`: manter imagens, `BufferedImage`,
   dimensionamento e desenho na apresentação; disponibilizar dados
   compartilháveis sem esses tipos no model neutro.
6. Remover adaptadores temporários já sem consumidores, mantendo compatibilidade
   com o protocolo. Não eliminar componentes ou testes existentes apenas para
   satisfazer uma regra de dependências.

## Validação e aceite

- Testes de controllers com models de entrada/saída, fluxo e erros; testes das
  views para renderização, eventos, ações habilitadas e ciclo de vida.
- Comparar cenários de UX com os testes de caracterização: ordem das telas,
  animação e rota, confirmações, ajuda, notificações e reconexão. Testar
  privacidade e evitar que views recebam dados de outros jogadores.
- Verificar busca de dependências e revisar exceções justificadas; Swing pode
  ser usado pelo adapter Swing, não pelo núcleo/fluxo compartilhado.
- `mvn -B clean verify` passa integralmente; comprovar empacotamento e smoke
  test do plugin. Registrar evidências e criar commit local final conforme
  [controlador](00-controlador-orquestracao.md).
