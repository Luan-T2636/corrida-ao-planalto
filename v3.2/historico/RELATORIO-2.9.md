# Corrida ao Planalto 2.9 — implementação e validação

15 de novembro de 2026. Base: versão 2.8 entregue anteriormente. Esta revisão implementa a autorização posterior à aprovação das imagens da praça e do Campo Minado.

## O que foi entregue

- Campo Minado no capítulo 08 da história, correspondente à pista 07 do Arcade.
- Praça da Disputa no capítulo 14, correspondente à pista 15 do Arcade.
- Seleção direta de todos os 15 capítulos, inclusive num perfil novo, durante os testes. A ordem da campanha não foi alterada.
- JAR compilado, fontes, recursos de cenário e áudio, testes e prévias reais.

As duas variantes usam as conexões da pista inicial ampliada em estado estático: 54 × 11 células. Esse formato substitui os corredores repetitivos que ocupavam as duas posições; não é a geometria menor da imagem conceitual. As três pistas originais continuam com seus mecanismos móveis, os mesmos controles, velocidades e zoom da versão aprovada.

## Coerência visual e jogabilidade

A praça utiliza a própria arte aprovada numa faixa de fundo, com Planalto, fonte, público, bandeiras, bancos, árvores e placas. O percurso adapta peças de pedra, vegetação e mobiliário às paredes reais do grafo. Objetos altos perdem opacidade perto dos corredores. A selva utiliza areia, madeira e vegetação tropical. A imagem conceitual não foi colada sobre o mapa para simular uma partida: os personagens, paredes, checkpoints, classificações e efeitos são desenhados pelo jogo em execução.

A composição adapta a referência à câmera e ao labirinto existente; não reproduz pixel por pixel o enquadramento e as paredes da imagem conceitual. Detalhes decorativos não criam colisões novas. As partidas mantêm a rolagem lateral.

Campo Minado possui uma rota segura sinuosa, bombas escondidas fora dela e ausência dos perigos antigos. Cada bomba é consumida no estado compartilhado, liberando a passagem até reiniciar. Explosão retorna imediatamente ao checkpoint. O efeito dura até 0,38 s, sem travar o movimento; a proteção de respawn dura 0,85 s e pisca. Não há limite de tentativas. Um checkpoint não pode ser salvo sobre uma bomba armada, mesmo durante a proteção.

Na praça, o primeiro corte ocorre aos 30 s e os seguintes a cada 25 s. O aviso dura cinco segundos. A classificação usa distância por conexões válidas e inclui o progresso dentro da célula; andar apenas para a direita não garante posição melhor. A troca de último colocado não reinicia o contador. O eliminado desaparece e não reaparece. O humano eliminado recebe uma tela para repetir. Com dois sobreviventes, a disputa segue até a chegada; quem chegar antes vence. A ordem dos participantes resolve empates de forma determinística. A chegada processada no mesmo passo tem prioridade sobre o corte.

Incluídas duas trilhas instrumentais originais e um alerta curto, sem dependência de internet. M alterna a música; menus e pausa interrompem a reprodução. Os valores de tempo são parâmetros desta edição de teste.

## Correções encontradas durante a validação

A memória dos bots podia considerar explorada uma célula atravessada sob proteção antes de observar as próximas conexões. Isso podia deixá-los sem alvo depois de uma explosão. A correção considera as fronteiras ainda não observadas, permite retomar o trecho liberado e limita a visão antecipada a três células conectadas. Os bots não consultam as posições das bombas ocultas para escolher a rota. Suas velocidades continuam iguais às anteriores.

A volta ao resultado de um jogador eliminado em rede também foi revisada para retornar à sala, sem iniciar por engano uma corrida solo.

## Verificações executadas

| Verificação | Resultado |
|---|---|
| Acceptance29 | 79.781 verificações: grafo, minas, checkpoint, proteção com movimento, cortes, estado compartilhado, escolha de 15 capítulos e repetição |
| RulesCheck | 180.089 verificações das três mecânicas originais |
| StageCheck | 719 verificações dos mecanismos restantes; as duas substituições têm testes próprios |
| StageBotsCheck | Três bots concluíram cada um dos 30 mapas das outras fases |
| VariantBots29 | Oito mapas das novas fases: 12 chegadas no Campo Minado e quatro vencedores na praça |
| StoryCheck | 94 verificações de campanha, cenas, elenco e progresso |
| Acceptance28 | 775 verificações de perfil, menus, 56 figurinos e quatro direções de animação |
| ThemeAudit | 923 verificações de ambiente e migração; 45 vistas reais das 15 fases e cenas renderizadas |
| NetworkCheck | 4.629 verificações de um servidor e três clientes TCP nas 15 pistas |
| NetworkVariants29 | Consumo de bomba, checkpoint e eliminação recebidos pelos três clientes TCP |
| NetworkRosterCheck | Elenco, bot de preenchimento, armadilhas e rejeição de protocolo anterior |
| MenuNetworkCheck | Criar/entrar pela interface, comandos do convidado, prêmio persistido e desconexão |
| CaptionCheck | 201 combinações de texto e tamanho cabem no painel |
| Replay das primeiras três pistas | 60/60 resultados idênticos à versão 2.3 para os mesmos comandos |
| Empacotamento | 47 classes com bytecode Java 8; cenário e três arquivos WAV presentes no JAR |

Medição em renderização automática, após aquecimento: Campo Minado com mediana de 10 ms e p95 de 11 ms; praça com mediana de 8 ms e p95 de 8 ms. Essa medição não equivale a FPS medido no computador do usuário.

## Prévia real e limites

O GIF e o MP4 foram produzidos por `Game.paint` após o controlador executar comandos e avançar a física. Mostram explosões e retornos no Campo Minado, além do aviso, da classificação e de uma eliminação na praça. A demonstração da praça termina com a eliminação do corredor controlado pelo teste: esse é um resultado real das regras, não uma vitória encenada. O vídeo inclui como trilha os mesmos arquivos de áudio distribuídos no jogo.

A validação foi automatizada em Java, com renderização sem janela e conexões TCP locais. Não houve teste manual em Windows nem reprodução por alto-falantes neste ambiente. É necessário conferir os controles, o som e o ritmo no computador de teste. Os bots concluíram os mapas avaliados; isso não prova o balanceamento final de todas as sementes. Em especial, a exploração e as mortes podem alongar o Campo Minado.

Esta é uma versão de teste para computador; o pacote não representa uma publicação ou validação na Play Store. A loja e os figurinos não foram redesenhados nesta revisão.
