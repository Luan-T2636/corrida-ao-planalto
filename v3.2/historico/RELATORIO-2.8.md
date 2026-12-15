# Corrida ao Planalto 2.8

15 de novembro de 2026. Entrega para computador, Java 8 ou superior.

Esta revisão concentra o trabalho na corrida. A loja e suas ações saíram do aplicativo. Foram preservados o perfil, o saldo, as compras antigas, os figurinos equipados, os nove corredores, os 15 capítulos, o Arcade e o multiplayer local.

## Comparação com a 2.3

Foi localizado o ZIP original que se identifica como 2.3 no LEIA-ME e no arquivo NOVIDADES-2.3. Ele foi comparado com o código da 2.7 antes da alteração. As três pistas originais já mantinham a geometria e os parâmetros de velocidade; não seria correto dizer que esses parâmetros foram corrigidos agora.

Na entrega 2.8, 12 combinações de pista/semente, incluindo quatro estados móveis, produziram as mesmas assinaturas de geometria da 2.3. Sessenta simulações, com 3.600 passos de controle cada, também produziram as mesmas posições, tempos, fases móveis, quedas e checkpoints. Os replays isolam o controle humano para evitar que a aleatoriedade dos bots interfira na comparação. Os arquivos de comparação acompanham o jogo.

O enquadramento da câmera voltou aos valores da 2.3: altura completa e rolagem horizontal. As outras 12 pistas não existiam na 2.3; seus desafios foram mantidos.

## Movimento e ambientação

O desenho anterior animava somente pequenos recortes dos pés. Agora as texturas dos figurinos têm braços e pernas separados, com passos opostos, elevação dos pés, balanço dos braços, pequena oscilação da cabeça e indicação de direção. A passada depende da distância percorrida. A sombra do chão fica separada das pernas. Costas e laterais são adaptações 2D da arte frontal, não novos modelos tridimensionais.

| Ambiente | Participação no labirinto |
|---|---|
| Rua de Brasília | Bancos, canteiros e barreiras nas paredes internas. |
| Planalto e espaços de evento | Balustradas claras, detalhes dourados e vegetação. |
| Aeroporto | Bagagens e divisórias, incluindo as paredes das esteiras. |
| Avião | Poltronas e acabamentos da cabine. |
| Floresta | Troncos, folhagem e materiais de madeira. |
| Casa Branca | Materiais claros, balustradas e canteiros. |

O mobiliário acompanha as paredes existentes. Ele não cria obstáculos invisíveis nem altera os caminhos da 2.3. Os objetos grandes continuam nas áreas bloqueadas ou exteriores. O desenho das superfícies estáticas é reaproveitado; os personagens, paredes móveis, armadilhas e efeitos continuam atualizados.

## Referências pesquisadas

A Konami mostra fases com mecanismos integrados e editor em [Super Bomberman R 2](https://www.konami.com/games/bomberman/r2/us/pt/pickup_build/). A Team17 explica que as cozinhas de [Overcooked! 2](https://www.team17.com/news/team17s-100-games-the-final-chapter-2018-overcooked-2-planet-alpha-yokus-island-express-more) partem de uma ideia de jogabilidade, como bancadas móveis e esteiras. O site de [Boomerang Fu](https://www.boomerangfu.com/) apresenta controles simples e arenas com ferramentas e armadilhas.

A aplicação ao nosso jogo é uma decisão de projeto: usar o ambiente nas paredes e mecanismos, manter caminhos e personagens legíveis e evitar decoração que concorra com a leitura da corrida. Essa interpretação não demonstra, por si só, que o acabamento final será mais divertido; isso precisa do teste do jogador.

## Verificação do executável

Os testes foram executados com o JAR da entrega primeiro no caminho de classes, garantindo o uso do código e dos recursos empacotados.

| Verificação | Resultado |
|---|---|
| Geometria, rotas, rotação, esteiras, módulos e sensores | 180.089 verificações. |
| Desafios das fases adicionais | 861 verificações. |
| História, progresso, elenco e finais | 94 verificações. |
| Menus, perfil, 56 roupas em quatro direções e ambiente interno | 775 verificações. |
| TCP, três clientes reais e 15 pistas | 4.519 verificações nesta execução. |
| Ambiente, migração do apresentador e 45 vistas das fases | 1.095 verificações. |
| Legendas | 201 combinações. |
| Bots nas fases adicionais | Três bots concluíram cada um dos 36 mapas: 108 chegadas. |
| Fluxo de conexão pelos menus | Criar, entrar, sala, corrida, prêmio persistido e desconexão passaram. |
| Elenco da rede | Xi, Trump e Renan conectados; quarto bot distinto; apresentador rejeitado como corredor. |

As classes do JAR têm versão 52, compatível com Java 8. O ZIP foi conferido quanto a integridade, nomes dos lançadores e conteúdo.

No benchmark local, com avanço da simulação e desenho do painel, as medianas nas 15 pistas ficaram entre 4 e 11 ms por quadro, e os percentis 95 entre 4 e 12 ms. É uma medição headless neste ambiente, não uma garantia de FPS no computador do jogador. As prévias vêm do mesmo código da entrega; o GIF da corrida usa controle automático apenas para produzir a demonstração.

Não foi aberto um aplicativo no Windows do usuário nem executado um teste manual de diversão. Esta entrega é desktop, não APK ou publicação na Play Store. Não há nova dublagem nesta revisão.

## Como abrir

Extraia o ZIP inteiro em uma pasta nova e abra **JOGAR-VERSAO-2.8.bat**. Para conferir a base conhecida: **JOGAR SOLO → ARCADE LIVRE → uma das três primeiras pistas → JOGAR**. Não é necessário iniciar servidor no solo.
