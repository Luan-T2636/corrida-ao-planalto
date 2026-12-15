# Corrida ao Planalto 🎮

Jogo de corrida em labirintos com personagens, armadilhas e modos solo e multiplayer em rede local. Este repositório guarda **duas versões independentes** do projeto, cada uma com seu próprio código, imagens e arquivos para executar no Windows.

| Pasta | Situação | Para que serve |
| --- | --- | --- |
| [`v2.3/`](v2.3/) | Versão anterior, funcional e estável | Primeira base completa para jogar e comparar a evolução do projeto. |
| [`v3.2/`](v3.2/) | Versão atual, em desenvolvimento | Reúne as novidades e os experimentos da nova edição. **Três fases recriadas estão funcionando; as demais ainda estão em desenvolvimento.** |

> As pastas não devem ser misturadas. Abra e execute os arquivos da versão que você quer usar. Quem jogar junto pela rede precisa usar a mesma versão.

## Como jogar

1. Em um computador **Windows**, instale Java 8 ou superior com suporte a interface gráfica.
2. Baixe o repositório pelo botão **Code → Download ZIP** e extraia o ZIP inteiro.
3. Para jogar a base estável, abra `v2.3/JOGAR.bat`. Para conhecer a edição atual, abra `v3.2/JOGAR-TESTE-3.2.bat`.
4. Para compilar o código, instale um JDK e execute `COMPILAR.bat` dentro da pasta da versão escolhida.

Na primeira execução da 3.2, o iniciador reúne automaticamente as três partes do JAR em `v3.2/distribuicao/` e verifica sua integridade. Mantenha as três partes na pasta ao extrair o projeto.

O código Java fica em `src/abc/`, os testes em `tests/abc/`, e as imagens e outros recursos em `resources/`. Cada pasta traz suas próprias instruções (`LEIA-ME.txt` ou `LEIA-ME-3.2.txt`).

### Controles básicos

- **WASD** ou **setas**: movimentar o corredor.
- **Espaço**: sabotar um adversário próximo.
- **P/Esc**: pausa ou opções, conforme o modo.

Consulte o arquivo `LEIA-ME.txt` de cada versão para comandos específicos de fase, loja e multiplayer.

## O que há em cada versão

### 2.3 — primeira base

A 2.3 preserva uma edição jogável e funcional do projeto: corrida solo contra bots, multiplayer na rede local, personagens selecionáveis, loja de roupas, armadilhas e checkpoints. É a referência estável para acompanhar as mudanças da 3.2. Veja [`v2.3/LEIA-ME.txt`](v2.3/LEIA-ME.txt) e [`v2.3/NOVIDADES-2.3.txt`](v2.3/NOVIDADES-2.3.txt).

### 3.2 — edição em evolução

A 3.2 experimenta uma nova apresentação dos corredores, com cabeças dos retratos e corpos simplificados animados pelo código. Inclui mudanças de cenários, regras de fases, loja e multiplayer, além de verificações próprias. A seleção de capítulos e parte do material herdado continuam no projeto, mas **não considere todos os capítulos concluídos**: o foco jogável da recriação está nas três fases prontas, enquanto as outras seguem em desenvolvimento. Veja [`v3.2/LEIA-ME-3.2.txt`](v3.2/LEIA-ME-3.2.txt), [`v3.2/FASES.md`](v3.2/FASES.md) e [`v3.2/RELATORIO-3.2.md`](v3.2/RELATORIO-3.2.md).

## Multiplayer local

Cada versão possui `1-SERVIDOR.bat` e `2-JOGADOR.bat`. No mesmo computador, conecte a `127.0.0.1:12345`; em computadores na mesma rede, informe o IPv4 do servidor com a porta `12345`. Há até três participantes humanos, e as vagas restantes são preenchidas por bots. **Não misture clientes e servidor de versões diferentes.** Os detalhes da 3.2 estão em [`v3.2/MULTIPLAYER-LAN.md`](v3.2/MULTIPLAYER-LAN.md).

## Estado do projeto

Este repositório reúne o código e os recursos das duas edições para estudo e evolução do jogo. A 2.3 é a base anterior funcional; a 3.2 é a versão atual em desenvolvimento. Recursos e fases futuros devem ser avaliados e testados antes de serem apresentados como concluídos.
