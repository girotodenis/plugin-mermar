# Avisos de terceiros

## bore v0.6.0

O plugin distribui, embutido no JAR, o binário `bore` v0.6.0 para Linux x86_64
(build musl estático), usado opcionalmente pelo anfitrião para publicar a sala
na internet.

- Projeto: <https://github.com/ekzhang/bore>
- Versão: `v0.6.0`
- Licença: MIT (texto completo em
  `mermar-rede/src/main/resources-bin/mermar/bore/v0.6.0/LICENSE-bore.txt`)
- Arquivo distribuído: `bore-linux-x86_64`
- SHA-256:
  `60548b7a145ba334981b19fda7cd0210d24a108a3d0dc113919b33fd2eaa90ab`

O binário é usado como processo separado pelo plugin; o código-fonte do plugin
não é derivado do `bore` e não há alteração no binário original.
