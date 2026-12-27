/**
 * Comandos de domínio tipados e leitura tolerante de seus campos.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo} é uma
 * interface selada discriminada antes da execução, mantendo em cada variante o
 * documento JSON original ({@code ObjetoJson}) copiado defensivamente. Os
 * acessores tipados convertem IDs e valores para {@code dominio.valor} apenas
 * quando o campo existe e é válido; os acessores {@code *Texto} e
 * {@code *Numero} preservam o valor bruto para adaptadores de borda. Comandos
 * não reconhecidos viram {@code Desconhecida} ou
 * {@code AcaoPortoDesconhecida} sem perder o documento.</p>
 *
 * <p>Regras principais: a leitura é tolerante — ausência, texto em branco ou
 * número inválido/negativo/fora do intervalo de {@code int} produzem
 * {@code Optional.empty()} sem lançar exceção, deixando a validação autoritativa
 * para o agregado {@code Partida}. Campos opcionais e aliases
 * (por exemplo, {@code evento}/{@code carta} em comandos de teste) permanecem no
 * documento original.</p>
 */
package com.dsg.nexusmod.mermar.dominio.comando;
