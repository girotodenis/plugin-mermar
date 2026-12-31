# Cartas de glória — catálogo funcional

Resumo, em palavras próprias, das **70 cartas** encontradas no arquivo de cartas de glória: 16 em cada uma das quatro primeiras páginas e 6 na quinta. São 54 cartas de efeito e 16 especialistas. A quantidade coincide com o inventário do jogo base, mas isso não garante a correção da tradução ou autorização de uso.

Os IDs abaixo identificam exemplares na página examinada; não são números originais. A posição é contada da esquerda para a direita e de cima para baixo. Textos narrativos e ilustrações não foram reproduzidos.

## Regras gerais

- Cartas de glória são recebidas e usadas conforme [regras e mecânicas](regras-e-mecanicas.md); normalmente o limite é quatro na mão.
- Uma carta pode especificar quando deve ser jogada, requisitos, alvos e uma alternativa para ataque mercante. O sistema precisa interromper a resolução na janela correta e preservar escolhas dos participantes.
- **Navegação** corresponde a “Náutica”; **Rastrear** corresponde a “Exploração”. Um impacto é um acerto.
- Especialistas são mantidos visíveis depois da contratação; normalmente não se pode empregar dois do mesmo tipo.
- Quando a tradução não determina claramente uma condição ou um efeito, a pendência está registrada. Não inventar regras para completar a implementação.

## Declaração de vitória (regra da partida)

- O total de glória do jogador é **glória pública + pontos secretos**, onde cada 10 de ouro enterrado vale 1 ponto secreto, até o teto de 5 pontos na meta padrão. A meta é a configurada para a partida (padrão 10).
- A opção **Declarar vitória** fica no **menu flutuante do próprio navio** (aberto ao clicar no navio) e também no botão **Declarar vitória** da aba Turno, como alternativa de acessibilidade.
- Ela aparece/habilita somente quando, cumulativamente: a partida está ativa e a preparação já foi revelada; é a vez do jogador; não há decisão nem sucessão pendente; o jogador ainda não declarou vitória nesta partida; e glória pública + pontos secretos >= meta. Fora da vez a opção não aparece no menu flutuante e o botão da aba Turno fica desabilitado. Depois de declarar, ela não aparece mais para aquele jogador.
- Declarar vitória é **ação livre**: não consome ações do turno, não encerra o turno e pode ser usada mesmo com 0 ações restantes. O domínio/servidor é a fonte da verdade e recusa declarações fora da vez ou nas demais condições não atendidas.
- A partida **não encerra no instante da declaração**: continua até todos os jogadores concluírem seus turnos daquela rodada. Quem mais atingir a meta na própria vez também pode declarar, uma única vez. Ao fim da rodada em que houve ao menos uma declaração, a partida encerra e aplica-se o desempate: maior glória pública, depois maior ouro enterrado; persistindo o empate, vencedores conjuntos. Meta, teto de pontos secretos e critérios de desempate permanecem os do manual.
- Na tela de vitória, **apenas o(s) vencedor(es)** têm o detalhamento em `resultado.detalhesVencedores`: rodada da declaração (quando houve), cada glória pública obtida com descrição e rodada, e cada origem de ponto oculto em `ouroEnterradoPorRodada` (rodada, valor com sinal — depósito positivo, retirada/gasto/sucessão negativo — e total acumulado após a rodada), além da pontuação. Os demais jogadores aparecem somente com nome e pontuação (glória pública, ouro enterrado, pontos secretos e total). Sem vencedor, a tela mostra "Sem vencedor" e as pontuações.

## 1. Identificação dos exemplares

### Página 1

| Linha | Coluna 1 | Coluna 2 | Coluna 3 | Coluna 4 |
|---|---|---|---|---|
| 1 | G01 Aprendiz adepto | G02 Sobrevivente | G03 Acumular em qualquer porto | G04 Contrabando |
| 2 | G05 Motim | G06 Exploração hábil | G07 Falsas acusações | G08 Tramar |
| 3 | G09 Motim | G10 O azarado | G11 Traído | G12 Neblina |
| 4 | G13 Escolta | G14 Reparos emergenciais | G15 Brindem rapazes | G16 Presa fácil |

### Página 2

| Linha | Coluna 1 | Coluna 2 | Coluna 3 | Coluna 4 |
|---|---|---|---|---|
| 1 | G17 Rerrolar combate de tripulação | G18 Rerrolar combate de tripulação | G19 Escolta | G20 Presa fácil |
| 2 | G21 Rerrolar combate de tripulação | G22 Perdoar | G23 Malandragem | G24 Navegar perfeitamente |
| 3 | G25 Navegar perfeitamente | G26 Perdoar | G27 Rerrolar canhão | G28 Recarga rápida |
| 4 | G29 Rerrolar navegação | G30 Recarga rápida | G31 Tiro frouxo | G32 Evitar abordagem |

### Página 3

| Linha | Coluna 1 | Coluna 2 | Coluna 3 | Coluna 4 |
|---|---|---|---|---|
| 1 | G33 Rerrolar canhão | G34 Rajada de vento | G35 Rerrolar canhão | G36 Neblina |
| 2 | G37 Navio com uma história | G38 Amizade conveniente | G39 Vítima de influência | G40 Navio com uma história |
| 3 | G41 Diário do capitão | G42 Suborno no mar | G43 Grande escapada | G44 Acabar com o rum |
| 4 | G45 Diário do capitão | G46 Salve o que puder | G47 Exploração hábil | G48 Novos truques |

### Página 4

| Linha | Coluna 1 | Coluna 2 | Coluna 3 | Coluna 4 |
|---|---|---|---|---|
| 1 | G49 Interrogar | G50 Atividade naval | G51 Atividade naval | G52 Ele foi por ali |
| 2 | G53 Perdoar | G54 Rerrolar navegação | G55 Comissário: Luis Moreno | G56 Comissário: Adrien van Obdam |
| 3 | G57 Médico: Adrien van Obdam | G58 Mestre em velejar: Floris Maet | G59 Mestre em velejar: François de la Charette | G60 Médico: David Byfield |
| 4 | G61 Mestre das armas: Joseph Hays | G62 Carpinteiro: Diego Pérez | G63 Carpinteiro: Andrew Cobb | G64 Mestre das armas: Jacques Bonnaire |

### Página 5

| Linha | Coluna 1 | Coluna 2 | Coluna 3 | Coluna 4 |
|---|---|---|---|---|
| 1 | G65 Mestre atirador: Ramón de Rojas | G66 Mestre atirador: Jacob Rapenburgh | G67 Observador: Kofi Brunsveldt | G68 Observador: Julien Dubois |
| 2 | G69 Capitão atirador: Raúl de Torres | G70 Capitão atirador: John Mitchell | — | — |

## 2. Cartas de efeito

### Aprendiz adepto — G01

Depois que outro jogador usa uma carta de glória, repetir o efeito textual após a resolução original. Não pode duplicar especialista. **Pendente:** confirmar elegibilidade de efeitos permanentes, custos e escolhas do efeito repetido.

### Sobrevivente — G02

Quando o capitão morrer, pode conservá-lo. No próximo turno, recebe escuna ou caravela e começa no porto de origem; mantém as cartas de glória, rumores, missão e recompensas, sem receber novas cartas de glória. Quem o derrotou ainda recebe o prêmio aplicável. **Pendente:** confirmar o tratamento dos demais bens e do navio perdido.

### Acumular em qualquer porto — G03

Durante ação de porto fora do porto de origem, permite enterrar ouro. **Pendente:** confirmar recuperação posterior e interação com efeitos locais.

### Contrabando — G04

Depois de escolher vender mercadorias, testar Influência. Cada sucesso acrescenta 2 ouros por carta de carga vendida; se falhar, perder uma carta de carga aleatória. **Pendente:** esclarecer o instante da perda e se a venda prossegue na falha.

### Motim — G05 e G09

Após um jogador receber pelo menos 12 ouros por venda ou ataque mercante, ele escolhe pagar 5 ouros ou testar Liderança. No teste bem-sucedido não paga; se falhar, deve pagar 10 ouros ou morrer. **Pendente:** confirmar quais valores entram no limiar e como tratar impossibilidade de pagamento.

### Exploração hábil — G06 e G47

Depois de falhar em teste de Rastrear, considerar que a rolagem teve um sucesso.

### Falsas acusações — G07

Durante ação de porto, testar Influência para atribuir novo crime a um jogador pirata que esteja no mar, envolvendo a nação do porto. **Pendente:** a tradução diz que “você” recebe a recompensa após indicar outro jogador; confirmar o destinatário antes de implementar.

### Tramar — G08

No próprio turno, ao receber uma recompensa, testar Influência para transferi-la a outro capitão jogador no mar. Se o alvo não for pirata, ele pode testar Influência; o sucesso anula o efeito. **Pendente:** confirmar ordem da concessão e efeitos de falha do teste inicial.

### O azarado — G10

Escolher jogador que possua especialista; um dos especialistas desse jogador é sorteado. O capitão alvo testa Liderança e, se falhar, descarta o especialista sorteado.

### Traído — G11

Após um jogador pirata escolher ação de porto, ele testa Liderança. Em falha, pode pagar 5 ouros e continuar ou passar o restante do turno tentando escapar. **Pendente:** definir o efeito quando não puder pagar e o tratamento de atividades pendentes.

### Neblina — G12 e G36

- **Combate:** ao começar uma batalha, permitir ao jogador escolher uma ação de combate normalmente disponível já na primeira rodada; armas de longo alcance não podem ser usadas contra ele.
- **Ataque mercante:** jogar antes do ataque para ignorar um ícone escolhido entre as cartas compradas.

### Escolta — G13 e G19

Exige pagar 5 ouros, não ter recompensa e haver navio naval no tabuleiro. Contra outro jogador, mover o navio naval à zona e usá-lo com seu capitão para lutar em seu lugar. Contra NPC pirata, mover o navio naval à zona e evitar a batalha.

**Pendente:** esclarecer controle do naval, resultados, saque e o significado preciso de estar “ocupado” com o alvo.

### Reparos emergenciais — G14

- **Combate:** quando o local do impacto for conhecido, cancelar um impacto em local diferente de tripulação.
- **Ataque mercante:** depois de comprar as cartas, cancelar um ícone de impacto de uma delas.

### Brindem rapazes — G15

Escolher jogador que acabou de selecionar ação de porto. Ele testa Liderança; em falha, a tripulação vai a zero e ele perde uma carta de glória aleatória.

### Presa fácil — G16 e G20

Ao encontrar um mercante, rolar um dado por recompensa existente, até cinco, sem contar a recompensa gerada por esse ataque. Cada sucesso permite ignorar um ícone de impacto escolhido.

### Rerrolar combate de tripulação — G17, G18 e G21

- **Combate de tripulação:** repetir qualquer quantidade de dados de Liderança próprios ou do oponente.
- **Ataque mercante:** depois de comprar as cartas, cancelar impacto na própria tripulação.

**Pendente:** confirmar se a expressão usada no efeito mercante cancela um impacto ou todos os impactos de tripulação.

### Perdoar — G22, G26 e G53

Pagar 3 ouros por nível de recompensa removido, quantos puder pagar. Uma trilha de nação que chegar a zero é removida.

### Malandragem — G23

Enquanto estiver em um porto, roubar 5 ouros de outro jogador escolhido. Jogadores com especialista comissário de bordo são imunes. **Pendente:** definir tratamento se o alvo tiver menos de 5 ouros e quais reservas podem ser afetadas.

### Navegar perfeitamente — G24 e G25

No próprio turno, testar Navegação e ganhar uma ação adicional por sucesso; em falha, ganhar uma ação adicional.

### Rerrolar canhão — G27, G33 e G35

- **Combate naval:** repetir o próprio teste de Navegação se tiver escolhido atirar ou obrigar o oponente a repeti-lo se ele escolheu atirar.
- **Ataque mercante:** após a compra das cartas, cancelar um ícone de impacto escolhido.

### Recarga rápida — G28 e G30

Após causar impactos de canhão, rolar um dado para cada impacto recém-causado. Cada sucesso causa novo impacto com nova localização. A carta também admite canhões giratórios. **Pendente:** confirmar limites e encadeamento com outras cartas.

### Rerrolar navegação — G29 e G54

Depois de um teste de Navegação em combate, repetir qualquer quantidade dos próprios dados ou dos dados do oponente. Em ataque mercante, repetir qualquer quantidade de dados do teste de Navegação.

### Tiro frouxo — G31

Após receber dano de canhão, exceto de canhões giratórios, cancelar um impacto escolhido e aplicá-lo ao atacante com nova localização. Em ataque mercante, cancelar um ícone de impacto depois da compra das cartas.

### Evitar abordagem — G32

Cancelar abordagem bem-sucedida do oponente, salvo se ele usar ganchos. A carta não altera o resultado da própria rolagem e não cancela impactos de canhão devidos. Em ataque mercante, cancelar um ícone de fuga após a compra das cartas.

### Rajada de vento — G34

Depois da disputa de Navegação em que alguém escolheu fugir, adicionar um sucesso próprio ou remover um sucesso do oponente. Em ataque mercante, cancelar um ícone de fuga após comprar as cartas.

### Navio com uma história — G37 e G40

Se perder combate de tripulação e o adversário não reivindicar o navio, usar a carta para o novo capitão iniciar com esse navio, mantendo seu estado de dano e recuperando a tripulação. **Pendente:** confirmar o momento do uso, o porto inicial e a redação contraditória sobre descarte de carta de glória.

### Amizade conveniente — G38

Transformar em sucesso um teste de Influência que falhou.

### Vítima de influência — G39

Após outro jogador derrotar navio naval ou concluir ataque mercante com sucesso, atribuir ao alvo uma recompensa adicional associada à embarcação derrotada.

### Diário do capitão — G41 e G45

Depois de ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida; em empate de distância, escolher um. A carta pode ser usada no momento em que é recebida, se a condição estiver satisfeita.

### Suborno no mar — G42

Antes de combater um NPC, pagar 5 ouros para evitar a batalha. **Pendente:** confirmar qual participante paga e eventuais consequências do encontro.

### Grande escapada — G43

Ao ser encontrado por Rastrear, fugir antes do combate. Em ataque mercante, descartar todas as cartas compradas e encerrar o ataque. **Pendente:** esclarecer a consequência sobre recompensa e outros efeitos já disparados.

### Acabar com o rum — G44

Depois de falhar em teste de Liderança ou Influência fora de combate, transformá-lo em sucesso. Pode descartar uma carga de rum para manter esta carta na mão; caso contrário, descartá-la.

### Salve o que puder — G46

Imediatamente depois de vencer batalha naval ou ataque mercante, reparar até três pontos de dano, incluindo canhões ou tripulação. Pode ser usada no momento em que for adquirida, se aplicável.

### Novos truques — G48

Embaralhar novamente o baralho de glória, incluindo esta carta, e comprar duas cartas de glória. **Pendente:** confirmar se o descarte inteiro também entra no embaralhamento e como tratar o limite da mão.

### Interrogar — G49

Após vencer combate de tripulação ou ataque mercante, comprar um rumor. Se já tiver rumor, escolher qual conservar; o Navio fantasma pode coexistir com outro. Pode ser usada no momento em que for adquirida, se aplicável.

### Atividade naval — G50 e G51

Pagar 5 ouros e gastar uma ação para mover um navio NPC a uma zona marítima adjacente. **Pendente:** confirmar se o NPC precisa ser naval ou pode ser pirata; a tradução usa “navio NPC”.

### Ele foi por ali — G52

Depois de encontrar um NPC, evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente.

## 3. Especialistas

### Contratação comum

Cada especialista listado exige ação de porto no local indicado. O jogador testa Liderança; se falhar, pode pagar 2 ouros. Após contratação, mantém a carta visível e aplica o efeito indicado. Confirmar o destino da carta se não puder pagar e respeitar o limite de um especialista por tipo.

| ID | Tipo | Nome | Porto de contratação |
|---|---|---|---|
| G55 | Comissário de bordo | Luis Moreno | Caracas |
| G56 | Comissário de bordo | Adrien van Obdam | St. Maarten |
| G57 | Médico do navio | Adrien van Obdam | Curaçao |
| G58 | Mestre em velejar | Floris Maet | Curaçao |
| G59 | Mestre em velejar | François de la Charette | Petite Goave |
| G60 | Médico do navio | David Byfield | St. John |
| G61 | Mestre das armas | Joseph Hays | Port Royal |
| G62 | Mestre carpinteiro | Diego Pérez | Santo Domingo |
| G63 | Mestre carpinteiro | Andrew Cobb | Nassau |
| G64 | Mestre das armas | Jacques Bonnaire | Tortuga |
| G65 | Mestre atirador | Ramón de Rojas | San Juan |
| G66 | Mestre atirador | Jacob Rapenburgh | St. Maarten |
| G67 | Observador | Kofi Brunsveldt | Curaçao |
| G68 | Observador | Julien Dubois | Basse-Terre |
| G69 | Capitão atirador | Raúl de Torres | Cartagena |
| G70 | Capitão atirador | John Mitchell | Bridgetown |

### Comissário de bordo — G55 e G56

Receber 2 ouros extras ao vender mercadorias. A carta também menciona efeitos negativos de cartas de glória sobre carga ou ouro.

**Pendente:** a tradução afirma que essas cartas *podem* afetar negativamente, enquanto a carta Malandragem prevê imunidade ao comissário. Confirmar se há erro de negação e se o bônus é por venda ou por carga; não presumir imunidade geral.

### Médico do navio — G57 e G60

Depois de batalha, inclusive ataque mercante, testar Liderança e recuperar uma tripulação por sucesso. A carta indica imunidade ao evento Praga.

### Mestre em velejar — G58 e G59

Uma vez por batalha, inclusive ataque mercante, repetir qualquer quantidade de dados de um teste de Navegação.

### Mestre das armas — G61 e G64

Em combate de tripulação, o jogador não pode ser forçado a repetir Liderança e pode repetir um dado de seu teste em cada rodada.

### Mestre carpinteiro — G62 e G63

- **G62:** ao fim do turno, reparar gratuitamente um impacto em casco, carga ou mastros.
- **G63:** a tradução impressa descreve uma repetição de dados de Navegação igual à de mestre em velejar, apesar de identificar o personagem como carpinteiro.

**Pendente:** confirmar o efeito correto de G63; não substituí-lo pelo de G62 sem fonte confiável.

### Mestre atirador — G65 e G66

Uma vez por batalha, inclusive ataque mercante, cancelar um impacto nos próprios canhões. A carta também concede imunidade às cartas “Rerrolar canhão” e “Tiro frouxo”.

### Observador — G67 e G68

Repetir um dado ao Rastrear e obter imunidade às cartas “Neblina” e “Escolta”. **Pendente:** confirmar a frequência da repetição e o alcance da imunidade sobre efeitos de terceiros.

### Capitão atirador — G69 e G70

Ao acertar com canhões, pode repetir um dado de localização de impacto; a carta inclui disparos das Puas. **Pendente:** confirmar o significado de “cada vez” para múltiplos impactos simultâneos.

## 4. Pendências gerais

1. Conferir os 70 exemplares, seus efeitos e multiplicidades com uma fonte autorizada do jogo base.
2. Resolver as ambiguidades individuais, especialmente G07, G17/G18/G21, G37/G40, G55/G56 e G63, antes de automatizá-las.
3. O nome Adrien van Obdam aparece tanto no comissário G56 quanto no médico G57. As cartas foram registradas como impressas; confirmar a identidade.
4. Definir regras para baralho e descarte esgotados, simultaneidade e possíveis conflitos de janelas sem inventar resoluções.
5. Confirmar direitos de uso e distribuição dos conteúdos.

## 5. Transcrição provisória (Sessão 04)

As 70 cartas estão em `cartas.xml` como `CARTA-GLORIA-01..70` (`G01..G54` de
efeito e `G55..G70` especialistas), ainda `data-placeholder="true"`. Título,
código de efeito pendente, janelas explícitas, tipo/porto do especialista e
pendências individuais foram transcritos como metadados **não confirmados**
(`efeito-confirmado="false"`); nenhum efeito foi automatizado e nenhuma
ambiguidade desta página foi decidida. Em especial, `CARTA-GLORIA-24/25`
registram `NAVEGAR_PERFEITAMENTE` sem confirmação (a fixture de teste continua
sendo a única confirmada) e G56/G57, G63 e G55/G56 mantêm as pendências
registradas acima.

Os 37 códigos de efeito das 54 cartas de efeito receberam handlers
provisórios, e as 70 cartas (`CARTA-GLORIA-01..70`, incluindo os 16
especialistas) têm cobertura individual em `GloriaCartasTest`. As regras
continuam não confirmadas e devem ser revistas conforme as pendências acima;
detalhes em [plano de glória](../plano-resolucao-placeholders/05-gloria.md).

Consulte [rumores](rumores.md), [missões](missoes.md) e a [etapa de missões, rumores e glória](08-missoes-rumores-gloria.md).
