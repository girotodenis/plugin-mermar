# Fase 6 — Validação e extração da biblioteca

**Agente:** novo, diferente dos anteriores. **Pré-requisito:** fase 5 concluída.
Seguir [controlador](00-controlador-orquestracao.md) e
[estado](estado.md).

## Objetivo

Comprovar que outra apresentação pode reutilizar regras, serviços, casos de uso
e lógica compartilhável de fluxo, consumindo o artefato de núcleo sem o plugin.
Não publicar remotamente nem alterar a tecnologia de apresentação nesta fase.

## Tarefas

1. Verificar a API pública da biblioteca, dependências transitivas e artefato:
   ausência de `nexusmod-api`, Swing/AWT, PF4J, sockets e classes do plugin na
   API e no caminho necessário para jogar. Conservar Java e dependências
   documentados. Rede é opcional e fornecida por adaptador externo.
2. Criar um consumidor de teste isolado, sem classes de produção do plugin no
   classpath. Ele depende do artefato do núcleo como consumidor real, carrega
   ou recebe catálogos necessários por contrato documentado e usa
   aleatoriedade controlada. Verificar que não usa caminhos de recursos
   acidentais nem classes de `target/classes` do plugin.
3. No consumidor, exercitar uma partida representativa com preparação,
   ação/decisão pendente, avanço de turno e conclusão, usando casos de uso e
   fluxo compartilhável. Exercitar também erro de regra e vistas autorizadas
   de dois jogadores. Se necessário, empregar cenário/fixture determinístico
   sem introduzir atalhos de teste na API de produção.
4. Validar o caminho remoto existente separadamente: servidor autoritativo,
   compatibilidade de mensagens, isolamento de informações, comandos repetidos,
   desconexão e reconexão. Conferir plugin empacotado, extensões PF4J,
   recursos e integração com os scripts/CI.
5. Atualizar documentação do projeto com arquitetura, dependências, build,
   consumo da biblioteca, exemplo de uso autorizado e como implementar outra
   apresentação sem duplicar o fluxo. Registrar limitações reais; não declarar
   completude de regras do jogo que o projeto não tenha demonstrado.
6. Remover apenas adaptações temporárias desta migração que não tenham mais
   consumidores, com testes. Conferir que mudanças não relacionadas e conteúdo
   do usuário permanecem intactos.

## Validação e aceite

- Teste isolado do consumidor passa usando o JAR e dependências declaradas, sem
  carregar host ou plugin. Registrar comandos exatos e evidências.
- `mvn -B clean verify` na raiz executa todos os testes, sem falhas nem testes
  omitidos inesperadamente; validar também empacotamento e smoke test do host.
- Atualizar [estado](estado.md) com resultados, limitações e conclusão; criar
  commit local final conforme [controlador](00-controlador-orquestracao.md).
  Não fazer push/publicação sem autorização.
