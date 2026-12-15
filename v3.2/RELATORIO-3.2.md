# Corrida ao Planalto 3.2

Modelo simplificado inspirado na foto enviada: cabeças dos retratos existentes e corpos pequenos desenhados pelo jogo. Este é um modelo reconstruído a partir da foto; o código da versão 2.3 não foi recuperado.

- Nove corredores usam o mesmo sistema de movimento de braços e pernas.
- 51 combinações de personagem e roupa, quatro direções: 204 verificações de movimento e repouso passaram.
- Cabeças frontais preservam os retratos existentes. Laterais são adaptações da vista frontal, sem perfil facial novo. Costas usam a adaptação já existente.
- Figurinos têm aparência simplificada na corrida; as imagens detalhadas continuam no catálogo da loja. Nem todos os acessórios do catálogo aparecem no corpo simplificado.
- Prévia da loja e corrida usam o mesmo renderizador.
- Os quatro ciclos extraídos de vídeo não são usados no renderizador desta versão. Arquivos anteriores permanecem no pacote como referência.
- JAR recompilado com alvo Java 8, executado e verificado no Java 21 deste ambiente. Não houve teste em uma instalação Java 8.
- Loja: compra, equipamento e persistência verificados.
- Rede TCP: servidor e três clientes em processos separados passaram nas 15 pistas. Falta teste entre computadores físicos na rede do usuário.
- Fontes: src/abc/ClassicRunnerArt.java e RunnerArt.java. Abra JOGAR-TESTE-3.2.bat; servidor: 1-SERVIDOR.bat; clientes: 2-JOGADOR.bat.

Os relatórios 3.1 e anteriores incluídos no pacote são históricos.
