# Apresentação: servidor TCP + computadores jogadores (3.1)

Use a mesma pasta/JAR **3.1** em todos os computadores. O protocolo é
`PLANALTO-3.1`; clientes 3.0 são recusados com uma mensagem de atualização.
Há **15 pistas**, até três jogadores humanos e quatro corredores no total.
Com dois humanos, entram dois bots; com três humanos, entra um bot.
O servidor dedicado não ocupa uma vaga e não abre janela de jogo.
É necessário pelo menos dois jogadores conectados para iniciar.

## Preparar e jogar

1. Ligue os computadores à mesma rede Wi-Fi ou por cabo. Evite a rede de
   convidados, que pode bloquear a comunicação entre dispositivos.
2. No computador servidor, abra `1-SERVIDOR.bat`. Deixe a consola aberta.
   Ela mostra a versão do protocolo, a porta e os IPv4 das interfaces ativas.
   Escolha o endereço da ligação Wi-Fi/Ethernet que os computadores partilham;
   adaptadores VPN/virtuais também podem aparecer na lista.
3. Em cada computador jogador, abra `2-JOGADOR.bat` e informe o IPv4:porta
   mostrado pelo servidor, por exemplo `192.168.1.20:12345`.
4. Se também jogar no computador servidor, abra nele `2-JOGADOR.bat` e use
   `127.0.0.1:12345`. Esse endereço só funciona no próprio computador.
5. O primeiro jogador conectado é o anfitrião da sala: escolhe uma das 15 pistas
   e inicia quando houver pelo menos dois jogadores. Os outros aguardam.
   **Não use CRIAR SALA quando o servidor dedicado já estiver aberto.**
6. Na partida, use WASD/setas, Espaço para sabotagem e E para interação nas
   pistas que a possuem. O menu de pausa de um jogador não para o servidor.
7. Ao terminar, volte à sala para outra pista. Quando o anfitrião sai, assume
   o jogador conectado de menor número de vaga. Uma entrada numa vaga menor
   também pode mudar quem controla a sala. Uma saída durante a corrida passa
   o corredor ao bot; entradas novas aguardam o fim da corrida.

Os lançadores usam diretamente `Labirinto-ABC-Solo.jar`; não exigem JDK,
compilação nem acesso à Internet. O JAR deve ser reconstruído com os fontes
3.1 antes da apresentação. Para outra porta, abra um terminal nesta pasta:

```bat
1-SERVIDOR.bat 23456
2-JOGADOR.bat --join=192.168.1.20:23456 --character=1
```

`2-JOGADOR.bat` passa `--test-mode` e usa `perfil-teste.properties` nesta pasta:
as roupas ficam disponíveis para a demonstração, sem gastar o saldo do perfil
normal. A loja restaurada continua acessível; escolha/equipe antes de entrar
na sala (se entrou automaticamente, saia da sala e depois entre novamente).
O personagem e a roupa são enviados ao conectar. Personagens repetidos são
substituídos por outro candidato livre com roupa original, com aviso na sala.
Para o jogo normal, utilize o lançador normal; ele mantém o perfil habitual.

`TESTAR-3-JOGADORES.bat` abre um servidor e três janelas locais, com três
perfis de teste separados em `perfis-teste`. Não o execute com outro servidor
já a usar a porta 12345. Serve para ensaio local; não comprova uma LAN física.

## Se não conectar

- Permita Java e a porta TCP escolhida no firewall da rede privada do servidor.
- Confira se o servidor permanece aberto, se IP/porta estão corretos e se todos
  usam o mesmo JAR 3.1. Não use `127.0.0.1` no computador remoto.
- Uma sala cheia aceita três jogadores, não um quarto. Entrada durante corrida
  é recusada até a próxima partida. Se a porta estiver ocupada, feche a outra
  instância de servidor ou escolha outra porta.
- Não é preciso abrir porta no router para computadores na mesma LAN.
- O servidor ligado pelo menu CRIAR SALA fecha quando o dono sai para o menu;
  para a apresentação, prefira o processo separado `1-SERVIDOR.bat`.

## Compilação e verificações opcionais

`COMPILAR-REDE.bat` compila apenas os fontes para `build-network`, sem modificar
ou empacotar o JAR. Exige JDK 8 ou superior e tenta `javac`; se o executável
não estiver no PATH, tenta o módulo `jdk.compiler` de Java 9+.
`TESTAR-REDE.bat` executa somente os testes de rede, usando os fontes compilados
antes de qualquer JAR antigo. Os perfis temporários ficam em `build-network/qa`.
Consulte `VALIDACAO-REDE-3.1.md` para resultados e limitações.
