# Validação TCP 3.1 — 17/11/2026

**Resultado: oito testes de rede passaram**, mais uma verificação do lançador
`GameServer`. As 15 pistas existentes foram cobertas, incluindo as duas além
das 13 inicialmente mencionadas. Não foi criado pacote de lançamento nem
reconstruído o JAR nesta tarefa. O responsável pela entrega recompila o JAR
com todos os fontes/recursos atualizados; os testes abaixo usaram fontes.

## Correções

- O anfitrião deixou de ser obrigatoriamente a vaga zero. O servidor e o menu
  usam o anfitrião anunciado no lobby: menor vaga humana conectada. Reproduzido
  antes da correção: jogador zero sai, ficam duas pessoas, nenhuma inicia.
- Pedidos de início guardam a identidade da conexão e são revalidados quando
  consumidos. Uma conexão antiga não controla a vaga que outra pessoa ocupar.
- Seleção da fila de saída e início de rodada são coordenados para o snapshot
  da nova partida não ultrapassar a descrição do mapa/personagens.
- Snapshots levam o identificador da partida. Um estado de outra rodada não
  altera a corrida atual.
- Estado final usa um frame de controle preservado na fila, em vez do snapshot
  descartável. O cliente devolve esse resultado ao Game antes de consumir uma
  revanche já recebida, permitindo ao fluxo existente processar o resultado.
- **Protocolo coordenado `PLANALTO-3.1`** no cliente e servidor. 3.0 é recusado;
  não misturar JARs antigos com novos. Não alterados os IDs do perfil/roupas.
- `GameServer` anuncia protocolo, porta e todos os IPv4 ativos não locais,
  explica LAN/loopback e apresenta mensagens para porta inválida/ocupada.
- `1-SERVIDOR.bat` e `2-JOGADOR.bat` executam o JAR pronto. O segundo usa
  `--test-mode` e perfil separado `perfil-teste.properties`. O ensaio de três
  janelas também usa JAR e perfis próprios. Compilação opcional em script separado.

A loja `PhotoWardrobe`, página WARDROBE, campos e ações restaurados em paralelo
foram preservados. Em Game.java, a alteração desta tarefa foi a autorização de
início/seleção no lobby por `net.isHost()`. Em MenuScreens, apenas as condições
relacionadas ao anfitrião; o cabeçalho 3.1 do outro trabalho foi preservado.
Nenhuma alteração em RunnerArt, artes ou recursos foi feita nesta tarefa.

## Evidência

Logs completos estão em `build-network/qa/`, usando classes compiladas antes
de `resources`, sem um JAR antigo a esconder os fontes novos.

| Teste | Resultado observado |
|---|---|
| NetworkCheck | 4.610 verificações: três clientes TCP, 15 pistas, snapshots iguais em instantes iguais, comandos do convidado e saída/entrada tardia |
| NetworkProcessCheck | Servidor e três clientes em **quatro JVMs separadas**, sockets TCP reais em loopback; movimento dos três clientes e SHA-256 idêntico do estado final completo em cada uma das **15 pistas**; partidas consecutivas |
| NetworkSelectionsCheck | **51** combinações válidas de personagem/roupa preservadas no lobby; seleções inválidas, candidato repetido/roupa original, sala cheia, convidado sem poder iniciar, saída com bot, entrada tardia, desligamento e limites de frame |
| NetworkLifecycleCheck | Saída do anfitrião, outro jogador inicia, mínimo de dois humanos, estado final e revanche; cliente atrasado processa o resultado anterior antes da rodada seguinte |
| HouseNetworkCheck | Guardas, dois perseguidores, câmera, captura e retorno à largada iguais em três clientes |
| NetworkVariants29 | Minas consumidas, checkpoint e eliminação sincronizados |
| NetworkRosterCheck | Elenco ampliado, bot distinto, armadilhas reveladas/ocultas e versão antiga recusada |
| MenuNetworkCheck | Menu → Criar/Entrar → sala → corrida; comandos locais; prêmio persistido, sem duplicação; encerramento do anfitrião tratado |
| GameServer | Processo dedicado acessível por socket; IP/porta anunciados; porta ocupada e 70000 recusadas com saída 1; encerramento sem processo remanescente |

O teste entre JVMs prepara posições e remove a contagem inicial para observar
movimento rapidamente. Encerra cada rodada pelo limite de tempo do servidor,
adiantando seu relógio, e compara a serialização completa do estado terminal,
mapa, partida, personagens e roupas. Não simula uma pessoa completando cada
labirinto. A primeira versão dessa preparação colocou um corredor numa mina;
o teste parou no Campo Minado. A preparação foi corrigida para célula sem
armadilha/mina e proteção curta; somente esse teste foi repetido. A suíte
inteira não foi executada duas vezes. O teste de ciclo de vida foi reforçado
para incluir uma revanche enfileirada e repetido isoladamente.

## Ambiente e reprodução

Linux, OpenJDK **21.0.13**, `/usr/bin/java`. `javac` não existe no PATH, mas o
compilador instalado está disponível pelo módulo:

```sh
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 \
  -encoding UTF-8 -d build-network src/abc/*.java tests/abc/*.java
java -Djava.awt.headless=true -cp build-network:resources abc.NetworkProcessCheck
java -Djava.awt.headless=true -cp build-network:resources abc.NetworkSelectionsCheck
java -Djava.awt.headless=true -cp build-network:resources abc.NetworkLifecycleCheck
java -Djava.awt.headless=true -cp build-network:resources abc.MenuNetworkCheck build-network/qa/menu
```

Em Windows, `TESTAR-REDE.bat` executa os oito testes de rede, compilando em
`build-network`; `COMPILAR-REDE.bat` é opcional e não altera o JAR.
A compilação Java 8 produziu apenas avisos de opções antigas/bootstrap classpath.
`--release 8` não está disponível neste runtime reduzido, que não fornece ct.sym.

## Limitações explícitas

- **Não testado em computadores físicos distintos**, Wi-Fi/cabo real, firewall
  Windows ou rede do local da apresentação. Os sockets/JVMs foram reais,
  mas todos no mesmo computador Linux, usando 127.0.0.1.
- Os `.bat` foram revistos, não executados num Windows. A listagem de IPs e
  os diagnósticos do servidor foram executados em Linux.
- O fluxo do menu foi executado em modo headless; não é teste manual de teclado,
  vídeo ou som em três monitores. O teste não comprova compatibilidade em um
  runtime Java 8 real; só compila bytecode com alvo 8.
- Não houve ensaio de longa duração, Internet/NAT ou falhas de rede induzidas.
- O JAR final recompilado pelo responsável pela entrega não foi validado aqui.
  Para a apresentação, use o mesmo JAR 3.1 em todas as máquinas e faça o ensaio
  LAN indicado em `MULTIPLAYER-LAN.md`.
