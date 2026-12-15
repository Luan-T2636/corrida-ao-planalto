# Decisões de jogabilidade — Corrida ao Planalto

Registro de 15 de novembro de 2026, atualizado após a autorização de implementação. A discussão inicial preservou a versão 2.8; a implementação autorizada posteriormente gerou a versão 2.9.

## Situação atual conferida

Na versão 2.8 há quatro corredores por partida: um humano e três bots no solo. O código mantém quatro posições de corrida, personagens e poses. A menção do usuário a cinco participantes foi uma dúvida, não uma decisão de ampliar a partida. O elenco selecionável não é a quantidade de corredores simultâneos.

As três primeiras pistas são a base aprovada. As fases atuais a partir da quarta estão previstas para substituição após discussão das novas mecânicas, sem exclusão de arquivos nesta etapa.

## Campo Minado — regras aprovadas pelo usuário

- Continua sendo corrida. Disputa pelas três primeiras colocações, sem limite de três tentativas e sem game over por quantidade de explosões.
- Usar somente bombas ocultas como armadilhas desta fase; retirar buracos, espinhos e perigos de outras fases.
- Há um trajeto inicialmente seguro, sinuoso, com escolhas de direção e bifurcações. Não indicar a solução visualmente.
- Quando uma bomba é acionada, ela explode e deixa de existir naquele caminho até reiniciar a partida. A passagem fica liberada para todos os corredores.
- Abrir atalhos ao morrer faz parte da estratégia: quem acionou a bomba retorna e perde tempo; os rivais podem usar o trecho liberado para ultrapassá-lo.
- Cada morte retorna ao último checkpoint alcançado.
- A morte deve ser quase instantânea, com explosão/efeito cômico rápido. Não manter o personagem parado numa animação longa.
- Ao reaparecer, há proteção temporária piscando, com movimento disponível. A duração não está fechada; dois segundos foram apenas uma sugestão anterior.
- O visual de vegetação, verdes, flores e acabamento da prévia foi aprovado.
- Aplicar esse visual ao tamanho e à estrutura do labirinto atual, que é maior e possui rolagem. A imagem não autoriza reduzir o mapa ou trocar sua geometria por aquele desenho.
- A imagem é referência estética e não representa um mapa com a unicidade da rota validada.
- Reiniciar a partida restaura as bombas. O usuário ainda não definiu se a semente/layout deve permanecer idêntica ou mudar entre partidas novas.

Referência visual aprovada: Corrida ao Planalto: Campo Minado.png, Library ID libfile_64333f220df88191a3df427ae2a08d9e.

## Corrida no avião — objetivo aprovado pelo usuário

O objetivo é chegar primeiro à cabine do piloto. A intenção narrativa é que o corredor chegue correndo e assuma a pilotagem para impedir a queda do avião. O roteiro será adaptado depois da definição da jogabilidade. Ainda não há autorização para escrever ou implementar essa nova sequência.

Recomendação para a futura ligação com a história, ainda não aprovada: a cena deve respeitar o vencedor real; se um bot chegar primeiro, não fingir que o humano venceu.

## Corrida de eliminação por tempo — ideia apresentada pelo usuário

- Todos correm simultaneamente.
- A fase organiza os intervalos de eliminação.
- Perto do corte, aparece um alerta e uma contagem; cinco segundos foi o exemplo dado.
- O corredor que estiver em último ao final da contagem é eliminado da partida.
- Se for bot, efeito de eliminação rápido e desaparecimento, sem reaparecer.
- Se for o humano controlado pelo jogador, game over dessa disputa; o formato da tela e do reinício ainda será discutido.
- O usuário aprovou o cenário de praça para esta modalidade. O avião mantém a corrida até a cabine do piloto como objetivo aprovado.

## Recomendações para discussão — NÃO são decisões aprovadas

1. A escolha de estrear a eliminação na praça foi aprovada em 15/11/2026. A configuração exata dos atalhos, intervalos e trechos de ultrapassagem continua em discussão.
2. Dar um período inicial para os participantes avançarem antes do primeiro corte. Os tempos exatos dependem do tamanho e do ritmo real da fase.
3. Usar uma contagem comum a todos. Ao trocar o último colocado, a marca de risco muda de personagem, mas a contagem não recomeça; o ciclo reinicia só após a eliminação.
4. Com quatro corredores, eliminar até restarem dois e então fazer uma disputa até a chegada. Se alguém alcançar a chegada antes dos cortes, a chegada deve ter prioridade. Outra opção a discutir é continuar eliminando até sobrar um vencedor, como no modo clássico de eliminação.
5. Calcular a colocação pelo progresso real no percurso, com checkpoints/setores e distância pelos corredores válidos. Não usar apenas a posição horizontal.
6. Avisar com retrato, nome, contagem e sinal sonoro; identificar tanto o último quanto o próximo rival a alcançar. Eliminação visual curta, sem parar os demais.
7. Uma rota curta arriscada e uma alternativa mais longa podem criar decisões de recuperação. Não conceder velocidade escondida a bots.
8. Empates no corte e a prioridade entre chegada e eliminação no mesmo instante precisam de uma regra determinística antes da implementação.
9. Ampliar de quatro para cinco participantes é uma possibilidade futura, não uma alteração decidida.

## Praça e trilha sonora — aprovações e pedido de prévia, 15/11/2026

- O usuário aprovou a fase de eliminação por tempo no cenário de praça.
- O usuário aprovou a presença de trilha sonora. Ainda não foi escolhida ou produzida uma faixa de áudio.
- Foi solicitado redesenhar o cenário da praça, pesquisando referências, porque o acabamento atual foi considerado feio.
- A praça precisa ser reconhecível como praça brasileira: canteiros, vegetação, flores, bancos, iluminação e pisos de passeio coerentes.
- Incluir eleitores/torcida, bandeiras e placas como “MEU VOTO É SEU!” na ambientação humorística do jogo.
- Manter a jogabilidade legível: passagens desobstruídas, rivais identificáveis, bifurcações fáceis de ler e alerta de eliminação destacado.
- Na futura adaptação, manter a extensão e a estrutura do labirinto existente; a prévia estética não autoriza reduzir o percurso, mudar colisões ou substituir o mapa por outro menor.
- Torcida, bandeiras, bancos e grandes copas de árvores devem ficar fora da área caminhável ou em áreas bloqueadas compatíveis com o mapa. Elementos internos precisam acompanhar as paredes.
- A estética desta praça será urbana e cívica, diferenciada da selva do Campo Minado. Arquitetura de Brasília ao fundo pode reforçar a identidade do jogo.
- Direção sugerida, ainda sujeita à apreciação da prévia: piso de pedra claro, bancos e postes escuros, vegetação verde, flores amarelas e detalhes dourados. Bandeiras e placas para a torcida sem esconder o caminho.
- Direção sonora sugerida, ainda não produzida: instrumental rítmico, intensificação no aviso de corte e alertas audíveis sobre a música; composição, instrumentação e mixagem ainda serão definidas.
- O usuário pediu uma prévia visual. Não foi autorizada implementação, execução do jogo, criação de nova versão ou geração de áudio nesta etapa.
- O desenho solicitado é conceitual. A aceitação da fase na praça não significa aprovação antecipada de qualquer nova imagem.

Referências desta pesquisa:
- Iphan, Praça dos Três Poderes: identidade cívica e arquitetura de Brasília. https://www.gov.br/iphan/pt-br/assuntos/praca-dos-tres-poderes
- ArchDaily, texto de Giovana Martino sobre mobiliário urbano: bancos, canteiros, iluminação e sinalização fora da faixa de circulação. https://www.archdaily.com/pt/984737/como-desenhar-uma-calcada-o-papel-fundamental-do-mobiliario-urbano
- Projeto de requalificação da Praça Marechal Deodoro / Sotero Arquitetos: referência de praça brasileira com vegetação e mobiliário. https://www.archdaily.com.br/br/968646/requalificacao-urbana-da-praca-marechal-deodoro-sotero-arquitetos


## Referências verificadas

- Asphalt 8, suporte oficial da Gameloft: no modo Elimination, o último é eliminado quando o contador zera; o contador reinicia depois de cada eliminação. https://gameloft.helpshift.com/hc/en/24-asphalt-8/faq/1762-what-are-the-rules-of-elimination-mode/
- GRID Legends, comunicado oficial da EA: o modo Elimination remove periodicamente os participantes de trás até sobrar um. https://news.ea.com/press-releases/press-releases-details/2021/Experience-Edge-of-Your-Seat-Gameplay-Create-Spectacular-Multi-class-Cross-Platform-Races-and-Live-Your-Motorsport-Story-in-GRID-Legends--Launching-Feb-25-2022/default.aspx

## Implementação autorizada e concluída — versão 2.9

Depois de aprovar a prévia da praça, o usuário pediu explicitamente implementar e executar as duas fases, preservar o labirinto e o modo de jogar, manter a ordem e liberar todas as fases para teste. Essa autorização substituiu a restrição anterior de trabalhar apenas com prévias.

- Campo Minado: capítulo 08 / pista 07 do Arcade, no lugar do antigo Chão que Cede.
- Praça da Disputa: capítulo 14 / pista 15 do Arcade, no lugar dos antigos Holofotes da praça.
- Ordem `StoryData.LEVELS` preservada. Todos os 15 capítulos selecionáveis, sem adulterar saldo, compras ou figurinos.
- As duas variantes usam o grafo ampliado da pista inicial em estado estático, 54 × 11 células. As três pistas iniciais mantêm seus próprios mecanismos móveis e a física aprovada.
- Praça usa a arte aprovada no fundo e peças de mobiliário/vegetação alinhadas às paredes reais. O enquadramento foi adaptado ao mapa existente; a referência não foi convertida num labirinto menor.
- Campo Minado: bombas ocultas consumíveis e compartilhadas, sem buracos ou espinhos; retorno imediato ao checkpoint; proteção piscando e com movimento de 0,85 s; explosão até 0,38 s; sem limite de tentativas; reiniciar rearma as bombas.
- Praça: primeiro corte em 30 s, depois intervalos de 25 s, aviso final de 5 s. Trocar o último não reinicia a contagem. Dois finalistas disputam a chegada. Chegada tem prioridade no mesmo passo; empates usam a ordem determinística dos participantes.
- Os tempos são escolhas de implementação para teste, e não parâmetros declarados definitivos pelo usuário.
- Trilha instrumental original da praça, trilha da selva e alerta produzidos e incluídos. M liga/desliga.
- Correção de exploração dos bots após explosão; eles observam até três células conectadas e não consultam as bombas ocultas.
- Preservação verificada: 60 replays das três pistas iniciais idênticos à versão 2.3. Novas regras, seleção livre, perfil, renderização e comunicação TCP testados. Oito mapas novos tiveram conclusão dos bots.
- Prévia real em GIF e MP4 gerada pelo controlador, física e renderizador do jogo. Validação automatizada sem janela; teste manual em Windows e audição no dispositivo continuam pendentes.

## Próxima discussão

Receber o teste do usuário sobre legibilidade do cenário, ritmo dos cortes e dificuldade do Campo Minado. Manter as demais propostas em discussão; não expandir o elenco simultâneo nem alterar o roteiro do avião sem novo pedido. A versão 2.9 não declara o jogo pronto para publicação na Play Store.

## Casa Branca — perseguição e câmeras, discussão de 15/11/2026

Status: proposta de fase em discussão. O usuário pediu inicialmente não executar; “pode dar continuidade” acompanha a especificação das regras, sem pedido explícito de gerar uma versão. Este registro não altera nem executa o jogo. Não substituir as regras de outras fases.

### Decisões expressas pelo usuário

- Objetivo: atravessar o labirinto no pátio e alcançar a entrada da Casa Branca antes dos rivais. A adaptação da história será discutida depois.
- Seguranças são agentes de terno controlados por IA, separados dos corredores que disputam a corrida.
- Os seguranças devem circular bastante pelo labirinto, procurando e patrulhando, em vez de permanecerem em posições fixas.
- Ao avistar um corredor, o agente inicia perseguição. O alerta visual foi aprovado e seu alcance precisa ser definido.
- Perseguição em ciclos de dois segundos, na mesma velocidade de corrida do personagem. O agente acompanha o alvo mesmo se ele dobrar uma esquina ou ficar atrás de uma parede durante o ciclo. Continua usando os corredores e respeitando colisões; não atravessa paredes.
- No fim de cada ciclo, o agente verifica um sensor radial invisível ao jogador. Se o alvo continuar no raio, renova imediatamente a perseguição por mais dois segundos. Se estiver fora, volta à patrulha.
- O usuário citou três a cinco metros, usando cinco metros como exemplo final. O raio definitivo e a conversão de metros para unidades do mapa ainda precisam de calibração.
- Um segundo segurança que aviste o mesmo corredor também pode persegui-lo. O usuário quer agentes tomando rotas diferentes para gerar tensão e possibilidade de cercar.
- A captura deve ocorrer principalmente quando o jogador hesitar, errar ou atrasar uma curva, pois as velocidades de corrida são iguais.
- Esta fase não terá checkpoints. Ser capturado devolve o corredor à linha de largada para recomeçar.
- Manter poucos buracos no percurso, para punir distração durante a perseguição. Como não há checkpoints, cair também devolve à largada. Espinhos não são necessários nesta proposta.
- A dificuldade maior é intencional por se tratar de uma etapa avançada.
- O usuário aprovou continuar a ideia de câmeras que detectam o corredor, alertam e chamam um segurança próximo. A câmera não provoca captura instantânea.

### Detalhamento proposto pelo assistente — ainda não aprovado como parâmetro final

- Separar a detecção inicial por visão do sensor usado para renovar uma perseguição. Na patrulha, paredes bloqueiam visão. Durante a perseguição, a parede não encerra o ciclo nem impede a checagem radial.
- Sugestão inicial de visão dos agentes: cone frontal visível de até cinco metros. Sugestão para câmeras: cone visível de até seis metros, varredura lenta e alerta curto. Formato, abertura e distâncias são propostas para teste.
- Sensor de renovação com raio inicial sugerido de cinco metros, invisível, medindo a distância radial ao alvo perseguido mesmo através de paredes. As colisões físicas continuam independentes dessa detecção.
- Câmeras indicam seu alcance no chão e acionam investigação por um agente próximo; ao localizar o corredor, ele entra nos ciclos de perseguição. A renovação desses ciclos usa o sensor do próprio agente.
- Rotas diferentes exigem conexões diferentes no labirinto. Um agente pode seguir a rota direta e outro uma alternativa/interceptação existente; quando só houver uma passagem válida, ambos usam a passagem disponível. Não inventar atalhos, atravessar paredes ou alterar a geometria só para forçar cercos.
- Contato de captura exige contato válido pelo corredor: proximidade através de uma parede não captura.
- Captura e respawn rápidos. Proteção curta na largada e patrulhas posicionadas para evitar captura imediata repetida são propostas; duração não foi definida.
- Aplicar a perseguição aos corredores humanos e bots pelas mesmas regras.
- Definir futuramente como itens temporários de velocidade interagem com a velocidade do agente. “Mesma velocidade” não autoriza silenciosamente copiar todos os bônus e penalidades do alvo.
- A decoração precisa estar integrada ao percurso, respeitando a orientação posterior do usuário sobre árvores, arbustos, fontes e bancos dentro do labirinto; não apenas uma faixa decorativa acima dele.

### Consequência lógica a apresentar antes da implementação

Com velocidades iguais, em uma reta e sem pausas ou bônus, a distância entre perseguidor e alvo permanece constante. Se continuar menor que o raio, o ciclo será renovado indefinidamente, inclusive até a chegada. Dois segundos são o intervalo de reavaliação, não a duração máxima da perseguição. Uma oportunidade garantida de despistar exigiria discutir outra condição, como tempo de decisão em curvas ou um recurso de fuga; isso não foi acrescentado automaticamente à regra do usuário.

Referências identificadas na discussão: Bad Ice-Cream (Nitrome, hipótese para a referência do inimigo azul) e Hunter Assassin (Ruby Games, provável jogo mobile descrito). A identificação do jogo e do inimigo exatos ainda não foi confirmada pelo usuário.



## Implementação autorizada e concluída — versão 3.0, Casa Branca

Após as prévias, o usuário autorizou expressamente implementar a fase, executar o jogo e criar a nova versão. Os pedidos seguintes de “Continue” mantêm essa autorização. A restrição anterior de apenas discutir a proposta não se aplica a esta entrega.

- Casa Branca — Acesso vigiado implementada no capítulo 10 / pista 09 do Arcade, substituindo a antiga mecânica de alavancas nessa etapa. Ordem da campanha mantida, 15 capítulos liberados para teste. Campo Minado permanece no capítulo 08 e Praça da Disputa no 14.
- Três agentes de terno, separados dos quatro corredores atuais (um humano e três bots no solo). Não foi ampliado silenciosamente o elenco simultâneo para cinco jogadores.
- Patrulha em setores amplos e sobrepostos. Visão inicial frontal de 5 células, bloqueada por paredes; perseguição física pelos corredores em ciclos de 2 s, na velocidade normal do alvo.
- Ao fim do ciclo, sensor radial invisível de 5 células, inclusive através de paredes, renova mais 2 s se o alvo estiver dentro. Fora do raio, o agente volta a patrulhar. Uma célula equivale a uma unidade/metro de jogo para esses parâmetros.
- Dois ou mais agentes podem perseguir o mesmo corredor. O planejamento favorece trajetos distintos quando o mapa realmente oferece outra conexão. Respeita as paredes e não cria atalhos artificiais.
- Quatro câmeras com varredura lenta, cone visível de 72° e alcance de 6 células. Exposição contínua de 0,25 s chama um agente em patrulha dentro de 8 células para investigar. Câmera não captura diretamente.
- Captura exige contato físico válido. Retorno imediato à largada com efeito curto e proteção piscando de 1 s, permitindo movimento. Não há checkpoints; três buracos visíveis também devolvem à largada. Não há espinhos ou minas nesta fase.
- Velocidade de perseguição usa a velocidade normal do alvo, sem copiar bônus ou penalidades. Itens de foguete/velocidade não aparecem nesta etapa; sabotagem de rivais pelo Espaço permanece.
- Quantidade de agentes/câmeras, abertura dos cones, exposição, chamado e proteção são valores de implementação para teste, não declarações definitivas do usuário. Velocidades iguais não asseguram fuga numa reta: 2 s é o intervalo de reavaliação, não um limite máximo total de perseguição.
- Cenário integrado ao grafo ampliado 54 × 11: jardins, árvores, bancos, fontes, postes, câmeras e entrada da Casa Branca. Arte aprovada ao fundo, sem substituir o percurso por uma imagem. Rolagem, largada/chegada verticais e controles preservados.
- Animação direcional dos agentes, alerta visual, trilha original e alerta curto incluídos. Sensor radial não é desenhado.
- Estado de agentes, câmeras, alvos e capturas sincronizado pelo servidor. Todos os participantes devem usar a versão de rede PLANALTO-3.0.
- 88.262 verificações da fase e servidor com três clientes TCP aprovados. Cinco corridas com controlador do jogador e três com bots concluídas com perseguições/câmeras reais. São testes automáticos, não pessoas jogando.
- 60/60 replays das três pistas iniciais idênticos à 2.3. Campo Minado, praça, perfis, 56 figurinos, loja, compras e moedas preservados e verificados.
- Prévia real de 12 s em GIF e MP4, renderizada pelo próprio jogo em trechos preparados de demonstração: patrulha, perseguição e retorno à largada. Não é uma corrida manual inteira.
- Dificuldade varia entre mapas: o controlador concluiu em 47,91 a 358,87 s, com 2 a 26 retornos. Equilíbrio, legibilidade e repetição de capturas ainda precisam do teste do usuário. Sem teste manual em Windows, audição em dispositivo ou validação Android nesta entrega; não é APK nem versão declarada pronta para Play Store.
