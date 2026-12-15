# Fases na edição de teste 3.0

Todos os capítulos podem ser escolhidos diretamente. A ordem existente da campanha foi mantida; o índice do Arcade identifica a mesma mecânica fora do roteiro.

| Capítulo | Capítulo da história | Arcade | Mecânica |
|---|---|---|---|
| 01 | Uma rua cem promessas | 01 | Núcleo giratório |
| 02 | Portas do poder | 03 | Troca de módulos |
| 03 | Embarque sem prioridade | 02 | Faixas deslizantes |
| 04 | Com licença é a copa | 05 | Prensas |
| 05 | Turbulência no corredor | 06 | Vento |
| 06 | Pouso fora da agenda | 14 | Bagagens móveis |
| 07 | Pontes fora do mapa | 04 | Pontes |
| 08 | **Campo Minado** | 07 | Bombas ocultas consumíveis, memória da rota e atalhos compartilhados |
| 09 | O píer do resgate | 10 | Balsas/vagões |
| 10 | **Casa Branca — Acesso vigiado** | 09 | Patrulha, câmeras e perseguição em ciclos de 2 s; sem checkpoints |
| 11 | O jardim do protocolo | 12 | Varredores |
| 12 | Atalhos no protocolo | 08 | Portais |
| 13 | O retorno escorregadio | 11 | Gelo |
| 14 | **Praça da Disputa** | 15 | Eliminação do último por tempo |
| 15 | A última porta do Planalto | 13 | Final com mecanismos combinados |

A versão 3.0 substitui a etapa de chegada à Casa Branca. Campo Minado e Praça da Disputa vieram da 2.9 e foram preservados. As demais aguardam a discussão de novas propostas. Não houve reordenação nem exclusão das três primeiras pistas.

As três variantes (Campo Minado, praça e Casa Branca) usam o grafo da pista inicial ampliada em sua configuração estática: 54 × 11 células. As paredes não mudam durante Campo Minado, para que memorizar bifurcações continue válido. As bombas modificam o risco da passagem; não inventam paredes invisíveis. A praça também mantém suas conexões durante a disputa de eliminação. As três primeiras pistas continuam com seus próprios mecanismos móveis.

Os tempos de 30/25 s, o aviso de 5 s, a proteção de 0,85 s e o efeito de 0,38 s são os valores implementados para este teste. Podem ser ajustados após jogar.

Na Casa Branca, três seguranças patrulham e perseguem os quatro corredores. A detecção inicial é bloqueada por paredes; a renovação por sensor radial ocorre a cada dois segundos, mesmo através de paredes. Os agentes respeitam o grafo ao andar. Captura e buraco retornam à largada, sem checkpoints.
