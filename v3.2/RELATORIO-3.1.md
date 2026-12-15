# Corrida ao Planalto 3.1 — apresentação e teste LAN

17/11/2026. Base: versão 3.0, conservando os labirintos e as regras das 15 pistas.

## Entregue

JAR recompilado, fontes Java, loja restaurada a partir da implementação com a arte aprovada, multiplayer TCP 3.1 e lançadores para Windows. O projeto continua desktop Java/Swing; esta entrega não é APK nem migração para modelos 3D.

Os nove corredores continuam selecionáveis: Lula, Bolsonaro, Augusto Cury, Renan, Trump, Dilma, Flávio, Putin e Xi. Alexandre continua apresentador conforme a base. Personagens sem extração confiável usam o desenho e a animação anteriores.

| Personagem | Roupa com vídeo integrado | Vista realmente extraída |
|---|---|---|
| Dilma | Presidencial | Frente / descendo |
| Xi | Zhongshan | Direita |
| Flávio | Polo | Esquerda |
| Putin | Casual russo | Esquerda |

São quatro ciclos de 14 quadros transparentes. A direção lateral oposta usa espelhamento quando não existe um ciclo específico. As outras direções e roupas usam o rig anterior. Nenhuma roupa equipada é silenciosamente substituída por outra. A animação acompanha a distância percorrida, e não continua correndo quando o personagem está parado.

## Extrações revisadas e rejeitadas

Foram examinados os dois vídeos disponíveis. Trechos de Lula, Bolsonaro, Renan e Trump apresentaram inconsistência de direção, mudanças ou danos na silhueta após recorte. O trecho de Cury mistura elementos de figurinos diferentes. Não foi encontrado ciclo confiável de Alexandre. Esses trechos não foram publicados como animações prontas. Permanecem pequenos defeitos de origem nas animações integradas: não representam aprovação final de todos os personagens ou das 208 combinações anteriormente planejadas.

## Loja

Restaurada a tela baseada na imagem aprovada, com seleção, prévia, compra confirmada, equipamento e guarda-roupa. Os dados existentes de moedas e roupas são preservados no modo normal. `JOGAR-TESTE-3.1.bat` e o cliente LAN usam `--test-mode` e perfil separado: figurinos liberados sem cobrança para a apresentação. Para testar compra com saldo real do protótipo, abra o JAR sem `--test-mode`; não há compra com dinheiro real nesta versão.

## Multiplayer

Até três pessoas e um quarto corredor bot; vagas humanas ausentes também podem ser preenchidas por bots. Mínimo de duas pessoas para iniciar. Servidor autoritativo TCP, porta padrão 12345: clientes enviam comandos; servidor simula e distribui estados. É o modelo servidor/clientes pedido para a apresentação, não uma promessa de código idêntico ao primeiro Pong do professor.

Corrigidos: anfitrião após saída do jogador inicial, pedidos de início antigos, ordenação de novas rodadas, identificação de snapshots e entrega confiável do resultado final. Protocolo `PLANALTO-3.1`: todos precisam do mesmo pacote.

## Validação executada

- Compilação com alvo de bytecode Java 8 usando compilador Java 21 disponível no ambiente.
- RulesCheck: 180089 verificações de geometria, rotas e regras.
- StageCheck: 645 verificações de mecanismos e controles.
- HouseCheck: 88262 verificações da Casa Branca.
- HousePlayCheck: cinco percursos humanos simulados e três de bots concluídos com perseguição ativa.
- Acceptance29: 79781 verificações de regras, campo minado, geometria e seleção livre.
- StoryCheck: 94 verificações de história e progressão.
- Oito testes de rede: escolhas, sala cheia, convidados, desconexão, revanche, efeitos e estado compartilhado. Cobertura das 51 combinações legais de corredor/roupa.
- NetworkProcessCheck executado também contra o JAR recompilado: **um servidor e três clientes em JVMs distintas**, conexões TCP reais de loopback, **15 pistas**, comandos independentes e snapshots finais idênticos.
- AnimationStore31: quatro ciclos carregados; loja acessível, saldo insuficiente, compra confirmada, desconto único, equipamento e persistência verificados.
- Prévia gerada com 84 quadros do renderizador e da simulação reais, controlados por entradas roteirizadas. É uma demonstração automatizada; não é gravação de uma pessoa jogando.

Não foram testados computadores físicos separados, firewall ou Wi-Fi da faculdade, nem execução dos arquivos BAT em Windows. A verificação de rede realizada em processos independentes não substitui esse teste presencial. Consulte MULTIPLAYER-LAN.md.

## Arquivos para explicar ao professor

- `src/abc/GameServer.java`: servidor dedicado e endereços da rede.
- `src/abc/Net.java`: conexão, lobby, comandos, snapshots e resultado.
- `src/abc/Race.java`: simulação que o servidor controla.
- `src/abc/Game.java`: cliente gráfico, entradas e telas.
- `src/abc/VideoSprites.java`: quadros extraídos e fallback sem trocar figurino.
- `src/abc/PhotoWardrobe.java` e `Profile.java`: loja e persistência.

Abra o JAR entregue; o JAR antigo da 3.0 não contém estas mudanças.
