# 04. Trens

Estudo da área de trens do Create 6.0.11 (MC 1.21.1) para o backport em 1.7.10 / Forge 10.13.4.1614.
Os caminhos são relativos a `com/simibubi/create`, salvo indicação. Os valores numéricos vêm do código lido; o que não foi confirmado está marcado como "não verificado" ou listado na seção 7. As afirmações sobre mods do pack e sobre o vanilla 1.7.10 vêm de `javap` nos jars. Nada foi executado em jogo.

## 1. Visão geral e mapa das classes principais

`content/trains` tem 30.123 linhas. É uma simulação própria, que usa o mundo só como entrada (blocos de trilho) e saída (entidades visíveis).

A arquitetura tem quatro camadas:

1. **Mundo:** blocos de trilho, estação, sinal, observer e bogey. Existem só em chunks carregados.
2. **Grafo ferroviário:** nós, arestas e pontos de aresta. É global, persistido em SavedData, e independe de chunks.
3. **Trens:** objetos lógicos (`Train`, `Carriage`, `TravellingPoint`) que andam sobre o grafo em todo tick do servidor, mesmo em chunks descarregados.
4. **Entidades:** `CarriageContraptionEntity`, criada e destruída conforme o chunk está ativo. É uma projeção do trem lógico, não a fonte da verdade.

A consequência central para o port: as camadas 2 e 3 são quase Java puro e independem da versão. A dificuldade concentra-se nas camadas 1 e 4, nas telas e na renderização.

| Subsistema | Classes principais | Papel |
|---|---|---|
| Gerente global | `content/trains/GlobalRailwayManager`, `content/trains/RailwaySavedData` | Tick, login, persistência |
| Grafo | `content/trains/graph/TrackGraph`, `TrackNode`, `TrackNodeLocation`, `TrackEdge`, `EdgeData`, `TrackGraphSync`, `TrackGraphHelper` | Topologia e sincronização |
| Propagação | `content/trains/track/TrackPropagator` | Mundo para grafo |
| Trilhos | `content/trains/track/TrackBlock`, `TrackBlockEntity`, `TrackPlacement`, `BezierConnection`, `TrackShape` | Blocos, curvas, colocação |
| Sinais | `content/trains/signal/SignalBoundary`, `SignalPropagator`, `SignalEdgeGroup` | Blocos de sinal |
| Observer | `content/trains/observer/TrackObserver` | Detecção com filtro |
| Trem | `content/trains/entity/Train`, `Carriage`, `CarriageBogey`, `TravellingPoint`, `Navigation` | Simulação |
| Entidade | `content/trains/entity/CarriageContraptionEntity`, `CarriageContraption`, `CarriageSyncData` | Projeção no mundo |
| Bogeys | `AllBogeyStyles`, `content/trains/bogey/*` | Rodas e estilos |
| Estação | `content/trains/station/StationBlockEntity`, `GlobalStation`, `StationScreen`, `AssemblyScreen` | Montagem, parada, correio |
| Horário | `content/trains/schedule/*` | Instruções e condições |
| Displays | `content/trains/display/*` | Painel de flaps e dados de chegada |
| HUD e controle | `content/trains/TrainHUD`, `content/contraptions/actors/trainControls/*` | Condução manual |
| Mapa | `compat/trainmap/*` | Camada sobre JourneyMap, FTB Chunks e Xaero |
| Comandos | `infrastructure/command/*` | `trains`, `train`, `passenger`, `camera` |

## 2. Sistemas

### 2.1 Grafo de trilhos

**Coordenadas de nó.** `content/trains/graph/TrackNodeLocation` estende `Vec3i` e usa meia-unidade: `x = round(x*2)`, `y = floor(y)*2`, `z = round(z*2)`. Leva também a dimensão e `yOffsetPixels` (em 1/16 de bloco), ambos parte de `equals` e `hashCode`. A posição real é `(x/2, y/2 + yOffset/16, z/2)`. Os nós ficam nas bordas dos blocos, não nos centros; dois trilhos vizinhos compartilham o nó por terem a mesma chave. `allAdjacent()` amostra 8 pontos a ±1/8 para saber que blocos tocam o nó.

**Nós e arestas.** Cada conexão física gera duas `TrackEdge` direcionadas; a de volta usa `turn.secondary()`. Uma aresta é reta (`turn == null`) ou curva (`BezierConnection`).

- Se os nós estão em dimensões diferentes, a aresta é interdimensional: comprimento 0 e `canTravelTo` sempre verdadeiro.
- Nas demais, seguir para outra aresta exige produto escalar das direções acima de 7/8. É isto que impede o trem de fazer uma dobra fechada num cruzamento.
- `incrementT` só usa a correção de curva quando `|distance| <= 5`; acima disso é linear.
- `getIntersection` só compara trechos em que os quatro pontos têm a mesma altura e amostra curvas a cada 0,5.

**`EdgeData`** guarda a lista ordenada de pontos (estações, sinais, observers), as interseções com outras arestas e o grupo de sinal. A codificação do grupo tem três estados:

| Estado interno | Significado |
|---|---|
| UUID "passivo" (zero) | Sem limite na aresta; o grupo efetivo é o ID do próprio grafo quando não há sinal na rede |
| UUID normal | Toda a aresta pertence a um grupo |
| `null` | Há um ou mais limites na aresta; o grupo depende da posição |

**`TrackGraph`** contém `nodes`, `nodesById` (pelo `netId`), `connectionsByNode`, os pontos por tipo (`EdgePointStorage`), os limites por dimensão e um checksum igual à soma dos `netId`. Operações relevantes:

- `connectNodes` percorre todas as arestas de todos os grafos em busca de interseções. O custo é O(E) por conexão nova e é canônico.
- `removeNode` solta do grafo os trens que estavam nas arestas e registra pontos para migração.
- `transferAll` junta grafos; `findDisconnectedGraphs` faz uma busca em largura e separa componentes em grafos novos.

**Do mundo para o grafo (`content/trains/track/TrackPropagator`).** O bloco agenda um tick de 1 ao ser colocado e só então propaga:

1. `onRailAdded`, fase 1: a partir do trilho novo, busca em largura pelos trilhos ligados. Remove nós já existentes que podem ter deixado de ser válidos e reúne os grafos encontrados; havendo mais de um, são fundidos.
2. Fase 2: anda até achar o primeiro ponto que mereça ser nó.
3. Fase 3: percorre a partir dele, criando nó em cada ponto válido e ligando-o ao anterior.
4. `onRailRemoved` apaga os nós tocados, repropaga as vizinhanças e separa o grafo se ele se partiu.

Há um limite de emergência de 1000 passos nos laços.

`isValidGraphNodeLocation` define o que vira nó: número de saídas diferente de 1, nó forçado, troca de material, direção não alinhada, ou coordenada múltipla de 16. A última regra faz trilhos retos longos terem um nó a cada 16 blocos, o que limita o raio de reconstrução.

**Conversão de bloco em posição no grafo.** `TrackGraphHelper.getGraphLocationAt` anda a partir do bloco nas duas direções, no máximo 100 passos ou 32 blocos, até achar nós conhecidos. A tolerância é 1/4096. Para curvas, `getBezierGraphLocationAt` usa `(segmento + 1) / 2`.

**Persistência.** `content/trains/RailwaySavedData` é gravado como `create_tracks` no overworld, com `RailGraphs`, `SignalBlocks`, `Trains` e `DimensionPalette`. O grafo grava `Id`, `Color`, `Nodes[{Location, Normal, Connections[{To, EdgeData}]}]` e `Points`. Os `netId` não persistem: são refeitos a cada carga. As dimensões viram índice em `DimensionPalette`; índice inválido cai no overworld.

Em 1.7.10 o equivalente é `WorldSavedData` no `mapStorage` do mundo 0, e a paleta passa a guardar `int`. Convém manter a paleta: ela isola o formato de rede do ID, e IDs de dimensão são configuráveis entre servidores.

### 2.2 Sincronização do grafo

O cliente mantém uma cópia integral do grafo, porque precisa dela para interpolar vagões, desenhar o mapa e validar relocação.

- `content/trains/graph/TrackGraphSync` acumula mudanças de um grafo por vez. Despacha quando muda de grafo ou quando a carga chega a 1000 itens, e envia para todos os jogadores.
- `TrackGraphSyncPacket` leva UUID do grafo, `netId`, nós removidos e adicionados, arestas, pontos adicionados e removidos, dados de aresta alterados, subgrafos separados e a paleta. O envio completo é fatiado em blocos de 1000, com `fullWipe` no primeiro.
- Três ticks após mudanças, o servidor envia `TrackGraphRollCallPacket` com o checksum de cada grafo. O cliente compara e pede de volta os divergentes (`TrackGraphRequestPacket`). É um mecanismo de autocorreção, não opcional.
- No login (`GlobalRailwayManager.playerLogin`) seguem grafos, grupos de sinal e um `AddTrainPacket` por trem.

Em 1.7.10, o payload servidor-cliente aceita até 1.048.576 bytes (com o suporte do Forge a pacotes longos), então blocos de 1000 cabem. O sentido inverso é limitado a 32.767 bytes, o que só preocupa `ScheduleEditPacket` (seção 2.11). O pack traz PacketUnlimiter 1.1; não dá para supô-lo fora do pack.

### 2.3 Curvas de Bézier

`content/trains/track/BezierConnection` é a geometria de toda curva e rampa. É uma cúbica com dois extremos, dois eixos e duas normais.

**Comprimento dos braços (handles).**

- Eixos paralelos (ângulo 0): projeta o vetor entre extremos nos eixos. Se o menor deslocamento passa de 1,2 e a razão maior/menor está entre 1 e 3, o braço é `max - min`; caso contrário, `distância / 3`.
- Eixos não paralelos: aproxima um arco de círculo. Com `n = 2π / ângulo`, o fator é `4/3 · tan(π / (2n))` e o braço é `raio · fator`. O raio vem da interseção dos dois eixos.

**Parâmetro uniforme.** O `t` de uma Bézier não anda em velocidade constante. A classe mede o comprimento com 16 amostras, define `segments = (int)(length * 2)` e monta `stepLUT`, uma tabela que corrige `t` para passos iguais. `incrementT` usa essa tabela para mover o trem. Se a tabela mudar, mudam a posição das rodas e a sincronização: a fórmula precisa ser copiada literalmente.

**Outros valores.** Trilhos a ±0,965 do centro; caixa de limites expandida em 1,375; custo em itens `(segments + 1) / 2`; vigas (girders) custam o dobro. A curva é gravada nas duas pontas, com `Primary` marcando a que desenha. NBT: `Girder`, `Primary`, `Positions`, `Starts`, `Axes`, `Normals`, `Material`, `Smoothing`.

`rasterise()` produz uma versão em pixels da curva para o mapa (seção 2.18).

**Curvas não são blocos.** Entre as pontas não há trilho no mundo. Seleção, quebra, colisão visual e uso de itens sobre a curva são inteiramente sintéticos. `content/trains/track/FakeTrackBlock` é um bloco invisível espalhado ao longo da curva só para mapas e pathfinding de mobs, e se apaga sozinho se não for mantido por `keepAlive`.

### 2.4 Blocos de trilho

`content/trains/track/TrackShape` tem 19 valores: `NONE`, retos `ZO` e `XO`, diagonais `PD` e `ND`, rampas `AN/AS/AE/AW`, saídas de portal `TN/TS/TE/TW`, e seis cruzamentos `CR_*`. O estado do bloco é forma × `HAS_BE` × waterlogged, ou seja, 76 combinações.

**Impacto:** não cabe nos 4 bits de meta do vanilla. As saídas são EndlessIDs (16 bits de meta, no pack), dividir em mais de um bloco, ou mover a forma para o tile entity. A última opção tira do trilho reto a vantagem canônica de não ter BE, o que pesa em redes com milhares de blocos. `HAS_BE` pode ser derivado de `getTileEntity`, reduzindo o conjunto a 19 formas, e waterlogging é responsabilidade do NeoStates no pack.

**Comportamento de `TrackBlock`:**

- Resistência 0,8. Precisa de suporte: o bloco abaixo não pode ser outro trilho.
- Ao ser colocado, agenda tick 1, que chama `onRailAdded`, desfaz suavização e tenta ligar portal.
- Colisão vazia nas rampas; caixa baixa nas demais formas.
- Clique com bogey ou casing percorre `StationBlockEntity.assemblyAreas` e repassa à estação (seção 2.8).
- `HAS_BE` volta a falso quando o BE perde a última conexão, com `RemoveBlockEntityPacket` para o cliente.

**`TrackBlockEntity`** guarda o mapa de conexões de curva, `boundLocation` (par do outro lado do portal) e a inclinação (`TrackBlockEntityTilt`), que suaviza a transição entre reto e rampa. A inclinação é visual e lógica: o `Smoothing` entra em `yOffsetPixels` do nó. `TrackModel` inclina os quads do modelo por isso; em 1.7.10 será preciso um renderizador de bloco próprio (ISBRH ou o carregador de modelos da GTNHLib).

**Material.** Só existe `ANDESITE`, com tipo `STANDARD` (`content/trains/track/TrackMaterial`). O sistema é extensível por addons, mas o Create não usa outra variante. Receita: sequenced assembly de um ciclo, a partir da tag `create:sleepers` (laje de pedra, pedra lisa, andesito), dois deploys de nugget de ferro ou zinco e uma prensagem, resultando em 1 trilho. Andesito e laje lisa separada vêm do Et Futurum; na ausência dele a tag precisa de outro conteúdo.

### 2.5 Colocação de trilhos

`content/trains/track/TrackPlacement.tryConnect` recebe o ponto inicial guardado no item (`TRACK_CONNECTING_FROM`) e o bloco mirado. Roda igual no cliente (prévia) e no servidor (execução).

Fluxo: valida extremos, calcula interseção dos eixos, escolhe um dos casos abaixo, prolonga com trilhos retos o que sobra e confere os itens.

| Caso | Regra |
|---|---|
| Distância | Máximo `maxTrackPlacementLength` (32) |
| Eixos paralelos deslocados (curva em S) | Avanço mínimo 3 se o desvio é até 1, senão o dobro do desvio; sem subida |
| Rampa entre trilhos inclinados | Tamanho de curva de ao menos 2 |
| Subida reta | `max(subida < 4 ? subida*4 : subida*3, 6)` dividido pelo comprimento do eixo |
| Curva comum | Ângulo de 60 a 300 graus; `turnSize = min(d1, d2) - 0,1` |
| Mínimo da curva | 7 para 90 graus; 3,25 para 45 graus |
| Curva com subida | 90 graus: soma `max(0, subida-3)*2`; 45 graus: soma `max(0, subida-1,5)*1,5` |

As falhas têm mensagens próprias (`track.too_sharp`, `too_steep`, `slope_turn`, `ascending_s_curve`, `perpendicular`, `turn_90`, `not_enough_tracks` e outras), exibidas junto à mira. A prévia usa verde `95CD41` e vermelho `EA5C2B`.

**Interações:**

- Segurar sprint faz a curva máxima possível (`PlaceExtendedCurvePacket`).
- Um bloco na **mão secundária** pavimenta sob os trilhos; vigas de metal na mão secundária fazem a curva com girder.

A mão secundária não existe no vanilla 1.7.10, mas o pack traz **backhand 1.9.2**, com `BackhandUtils.getOffhandItem` e `setPlayerOffhandItem`. Dentro do pack a mecânica pode ser fiel; fora dele falta uma alternativa.

**Seleção de curvas.** `TrackBlockOutline.pickCurves` roda no fim do cálculo de mira (mixin em `GameRenderer.pick`). Testa o raio do olhar contra a caixa rotacionada de cada segmento das curvas próximas e, se acerta antes do bloco normal, anula o alvo e guarda o segmento. `CurvedTrackInteraction` transforma clique em quebra (`CurvedTrackDestroyPacket`) ou seleção (`CurvedTrackSelectionPacket`). Em 1.7.10, o ponto equivalente é `EntityRenderer.getMouseOver`, por UniMixins, e o destaque padrão sai por `DrawBlockHighlightEvent`.

**Itens apontados para trilhos** (estação, sinal, observer): `TrackTargetingBlockItem` guarda o trilho e a direção no primeiro clique e coloca o bloco no segundo, a até 16 blocos (mais 16 em curvas). Outro ponto a menos de 0,75 bloqueia o local; a coexistência de tipos diferentes usa 0,25. `TrackTargetingBehaviour` cria e mantém o ponto no grafo, tentando de novo enquanto o grafo não está pronto.

### 2.6 Sinais e grupos

**Conceito.** Um sinal divide a rede em grupos de arestas (`SignalEdgeGroup`). O trem ocupa todos os grupos sob suas rodas; o sinal fica vermelho quando o grupo adiante está ocupado por outro trem.

**Propagação (`content/trains/signal/SignalPropagator`).** Ao surgir ou sumir um sinal:

1. A partir de cada lado, uma busca em largura pelas arestas cria um grupo novo e o pinta até encontrar outro sinal.
2. Arestas sem limites recebem o grupo inteiro; arestas com limites ficam com grupo `null` e o grupo é decidido pela posição.
3. Vizinhanças são notificadas, e as cores dos grupos são escolhidas de forma gulosa para adjacentes não coincidirem.

**Interseções.** Trilhos que se cruzam sem nó comum também bloqueiam: cada tick, `EdgeData` registra que os grupos se intersectam, e `isOccupiedUnless` considera essa relação de forma transitiva.

**Sinais encadeados.** `ENTRY_SIGNAL` olha só o próximo grupo. `CROSS_SIGNAL` só abre se os sinais seguintes também abrirem: `resolveSignalChain` devolve verde se todos abrem, vermelho se nenhum, amarelo se há mistura. O trem que atravessa um cross signal reserva a cadeia inteira até um sinal comum.

**Estados do bloco.** RED, YELLOW, GREEN, INVALID (os dois lados no mesmo grupo). Redstone força vermelho. O comparador dá 15 em vermelho. A luz aplica atraso de 15 ticks ao ficar vermelha. A chave alterna o tipo. Um lado do trilho sem bloco de sinal é intransponível: assim se faz via de mão única.

NBT do limite: `Tiles1/2`, `Group1/2`, `Update1/2`, `Type1/2`, `State1/2`. NBT do grupo: `Id`, `Color`, `Connected`, `Fallback`. Grupos têm sincronização própria, `SignalEdgeGroupPacket`, usada pela visualização e pelo modo de depuração.

### 2.7 Observer de trilho

`content/trains/observer/TrackObserver` guarda filtro e trem atual. Quando um trem passa e o filtro aceita algum item da carga (ou o filtro está vazio), `activated` vai a 8 e decai. **`tickPoints` roda duas vezes por tick**, então o pulso mínimo é de cerca de 4 ticks. O bloco emite 15. NBT: `Activated`, `Filter`, `TrainId`.

### 2.8 Bogeys

`AllBogeyStyles` registra um único estilo, `STANDARD`, com dois tamanhos: `SMALL` (raio 6,5/16) e `LARGE` (raio 12,5/16). `BogeyStyle` traz som, partículas e renderizadores por tamanho.

- Blocos `small_bogey` e `large_bogey`, propriedades eixo e waterlogged: cabem em meta.
- Distância entre rodas: 2 blocos. Âncora do acoplamento: `(0, 7/32, 1)`.
- Quebrar ou copiar devolve railway casing.
- Clicar em trilho sob bogey, na área de montagem, alterna o tamanho.
- A chave troca o estilo só quando há mais de um no grupo; no Create puro isso nunca ocorre.
- O BE guarda `BogeyData{BogeyStyle, UpsideDown}`. Invertido existe na API, mas os bogeys padrão retornam `canBeUpsideDown` falso.

O bogey pequeno desenha chassi e dois eixos de rodas. O grande acrescenta eixos, correia com UV animado, pistão com amplitude 1/4 e pino. O ângulo das rodas é `360 * d / (2π * raio)`. O bogey fica fora do render comum da contraption: o vagão o desenha com rotação própria.

### 2.9 Estação e montagem

**Papéis da estação.** O bloco (`content/trains/station/StationBlock`, `StationBlockEntity`) é interface; o ponto no grafo (`GlobalStation`) é o que a navegação enxerga. A estação também é um depot que só aceita horário, e um terminal de correio.

**Entrar em modo de montagem** exige trilho ortogonal. Desmonta o trem presente e recalcula a rota de trens destinados ali. Enquanto monta, a estação bloqueia aproximação e passagem.

**Área de montagem (`refreshAssemblyInfo`).** Anda do trilho da estação na direção marcada enquanto o trilho é igual, até `maxAssemblyLength` (128), anotando bogeys acima (ou invertidos abaixo) até `maxBogeyCount` (20).

**Colocar bogey (`trackClicked`).** O jogador clica num trilho da área com railway casing. O offset precisa ser 0, ou ao menos 3 com um bogey já presente, e distar mais de 2 de qualquer outro. O bloco no lugar é destruído, salvo se indestrutível.

**Montar (`assemble`):**

1. O primeiro bogey precisa estar no offset 0; bogeys a menos de 3 blocos são recusados.
2. Calcula dois pontos de roda por bogey, a ±metade do espaçamento em torno do centro.
3. Percorre o grafo de 0,5 em 0,5, no máximo `assemblyLength*2 + 40` passos, criando um `TravellingPoint` em cada ponto.
4. Para cada bogey ainda livre monta uma `CarriageContraption` a partir dele. Um segundo bogey capturado precisa ser o próximo na ordem; não há terceiro.
5. O bogey isolado sem blocos falha, salvo quando o tipo permite vagão só com bogey.
6. Exige ao menos um controle voltado para a frente. Um controle voltado para trás torna o trem `doubleEnded`.
7. Cria o `Train`, com espaçamento entre vagões pela diferença de posições, e reaproveita nome e cor do trem desmontado ali.

Avanços: `TRAIN`; `LONG_TRAIN` a partir de 6 vagões. Erros ficam em `LastException` com o índice do vagão e aparecem na tela.

**Desmontar** exige `Train.canDisassemble`: uma única dimensão, entidades carregadas, pitch 0 e yaw múltiplo de 90.

**Automação e correio.**

- Horário no slot da estação é aplicado ao trem que chega, se ele tem condutor e não tem horário (`applyAutoSchedule`).
- `GlobalStation.runMailTransfer` roda na chegada e a cada 21 ticks parado. Carrega no trem os pacotes do porto cujo endereço não casa com ele e descarrega no porto os pacotes do trem cujo endereço casa. Porto descarregado usa um buffer offline de 18 slots.
- O comparador dá 15 com trem presente.

**Telas.** `StationScreen` (nome até 25 caracteres, trem até 35, cor no mapa com 16 opções) e `AssemblyScreen` (ícone por scroll: traditional, electric, modern). As edições vão por `StationEditPacket` e `TrainEditPacket`.

**Marcadores no mapa vanilla.** Clicar na estação com um mapa preenchido alterna um marcador, via `MapItemSavedDataMixin` e `StationMarker`. Em 1.7.10, `MapData` só tem jogadores visíveis; é preciso mixin em dados, pacote e render.

### 2.10 Trem: movimento e estresse

**Ordem do tick (`GlobalRailwayManager.tick`, só no overworld):** limpa ocupação dos grupos; `tickPoints(true)` e interseções; `earlyTick` e `tick` dos trens, os que esperam sinal antes dos que andam; `tickPoints(false)`; a cada 100 ticks, dados de displays. A ordem importa para arbitrar quem entra primeiro num cruzamento.

**`TravellingPoint`** é um ponto sobre uma aresta: `node1`, `node2`, `edge`, `position`. Em `travel(graph, distance, selector, ...)`:

1. Soma a distância e, no caminho, avisa os pontos de aresta cruzados (sinais, estações, observers, portais). Um aviso pode interromper o movimento.
2. Passando do fim da aresta, lista as saídas permitidas. Sem saída, para e marca `blocked`.
3. Havendo várias, o `ITrackSelector` decide: rodas da frente seguem rota ou direção do jogador; as demais seguem o ponto à frente (`follow`, até 20 passos), o que mantém o trem coeso nas agulhas.
4. Repete com o excesso.

Há um FIXME no original sobre imprecisão acumulada, absorvida pelo estresse abaixo.

**Estresse.** Cada vagão tem distâncias-alvo entre rodas, bogeys e vagões. A diferença entre alvo e real vira correção de movimento:

- Entre vagões: modificador 0,5 à frente e 0,125 atrás; a menos de 5 blocos do destino, 0,75 e 0.
- Dentro do vagão e do bogey: metade para cada lado.
- Estresse acima de 4 blocos: descarrila com `highStress`.

O sistema funciona como molas, e é o que faz o trem se alongar em curvas sem quebrar.

**Velocidade.** Configs em blocos/s, divididas por 20; aceleração em blocos/s², dividida por 400.

| Config (`infrastructure/config/CTrains`) | Padrão |
|---|---|
| `trainTopSpeed` / `trainTurningTopSpeed` / `trainAcceleration` | 28 / 14 / 3 |
| Mesmas com combustível | 40 / 20 / 3 |
| `manualTrainSpeedModifier` | 0,75 |
| `maxTrackPlacementLength` | 32 (16 a 128) |
| `maxAssemblyLength` | 128 (5 a 512) |
| `maxBogeyCount` | 20 (1 a 200) |
| `trainsCauseDamage` | verdadeiro |

**Combustível.** `burnFuel` consome um item por vez dos inventários de combustível da carga e ativa os valores "powered". Sem combustível o trem ainda anda, com os valores básicos.

**Colisões.** Só a frente do movimento é testada contra os outros trens. A comparação é por segmentos entre rodas, com tolerância vertical de 3 blocos e na mesma dimensão. Se a velocidade somada passa de 0,2, ambos descarrilam com explosão de força `min(3*v, 5)`, sem quebrar blocos. `crash()` inverte a velocidade limitada a ±0,5 e solta o trem do grafo.

**Descarrilado:** perde velocidade por divisão por 3 a cada tick, inclina os bogeys em até 30 graus e espera relocação. Se o grafo sumiu sob o trem mas ele não descarrilou, `reattachToTracks` tenta migrar os pontos para nós a até 32 blocos, com cooldown de 40 ticks (`TrainMigration`).

**NBT do trem:** `Id`, `Owner`, `Graph`, `Carriages`, `CarriageSpacing`, `DoubleEnded`, `Speed`, `Throttle`, `SpeedBeforeStall`, `Fuel`, `TargetSpeed`, `IconType`, `MapColorIndex`, `Name`, `Station`, `Backwards`, `Derailed`, `UpdateSignals`, `SignalBlocks`, `ReservedSignalBlocks`, `OccupiedObservers`, `MigratingPoints`, `Runtime`, `Navigation`.

### 2.11 Navegação e pathfinding

**Busca (`content/trains/entity/Navigation.search`).** Fila de prioridade sobre arestas, em duas direções se o trem é `doubleEnded`. Custo = distância + penalidades + heurística octile 3D: `0,3178·min + 0,4142·médio + max`.

| Penalidade (`content/trains/entity/Train`) | Valor |
|---|---|
| Estação na rota / com trem parado | 50 / 300 |
| Trem manual / parado sem horário | 200 / 700 |
| Trem chegando / esperando / qualquer | 50 / 50 + tempo / 25 |
| Sinal vermelho / vermelho por redstone | 25 / 400 |

Um sinal atravessado do lado errado elimina a rota. O resultado é a lista de decisões nas bifurcações, não o caminho inteiro.

**Seguir a rota (`Navigation.tick`):**

1. Distância de frenagem `v² / (2a)`. Varre à frente essa distância mais 50 blocos, procurando sinais.
2. Sinal fechado vira `waitingForSignal`; o trem freia para parar antes dele. Em sinal encadeado, a passagem só ocorre se a cadeia puder ser reservada.
3. Nos últimos 10 blocos do destino, o teto de velocidade cai proporcionalmente à distância.
4. Curvas adiante impõem a velocidade de curva; trechos quase retos (abaixo de 0,225) são ignorados.
5. Ao chegar, `Train.arriveAt` ocupa a estação, avança o horário e troca correio.

**Recalcular.** Periodicamente, ao cruzar marcos de 100 blocos e ao esperar sinal, o trem refaz a rota, para escapar de congestionamentos ou escolher outra plataforma.

### 2.12 Vagão, entidade e chunks

`content/trains/entity/Carriage` guarda uma `DimensionalCarriageEntity` por dimensão ocupada, com âncoras, pivô e recorte (`cutoff`) para vagões atravessando portal.

- `manageEntities` cria a entidade quando o chunk está ativo e a retira quando deixa de estar, serializando-a na própria `Carriage`. A entidade não é salva com o chunk.
- "Ativo" é `isPositionEntityTicking` (`CarriageEntityHandler`). O conceito não existe em 1.7.10; a aproximação é exigir chunks carregados num raio, coerente com o teste de raio 32 que `World.updateEntityWithOptionalForce` faz antes de atualizar entidades.
- Se um jogador viaja no trem, a simulação olha 16 blocos à frente; chunk não pronto faz o trem parar (`carriageWaitingForChunks`), em vez de andar sem entidade.
- Nenhum código de trem usa ticket de chunk. Trens não carregam chunks, e o port não deve usar `ForgeChunkManager` para isso.
- A orientação vem das âncoras das rodas: yaw por `atan2(dz, dx)`, pitch por `-atan2(dy, horizontal)`.

**Sincronização da entidade.** `CarriageSyncData` leva a posição das quatro rodas como `(netId do nó 1, netId do nó 2, posição na aresta)`, com vetores de reserva. O cliente acha o caminho mais curto no seu grafo (até 32 blocos) e interpola **ao longo do trilho**, não em linha reta. É a razão de o movimento ser suave em curvas. A entidade tem intervalo de atualização 3 e alcance 15 chunks.

Em 1.7.10, `DataWatcher` só aceita tipos fixos. `CarriageSyncData`, o UUID do grafo e a posição do portal precisam de pacotes próprios, com envio também em `PlayerEvent.StartTracking`.

**Condutores.** `CarriageContraption` registra blaze burners e assentos voltados para os controles. Condutor é blaze burner ou mob sentado ali; jogador não conta para horário.

**Carga.** `TrainCargoManager` soma um número de versão a cada mudança e mede ticks desde a última troca; as condições do horário dependem disso.

### 2.13 Portais entre dimensões

**API.** `api/contraption/train/PortalTrackProvider` recebe mundo e face do bloco e devolve `Exit(mundo, face)`, ou nada. `AllPortalTracks` registra o portal do Nether e, por presença de mod, Aether, Aether II e BetterEnd.

**Criação da ligação (`TrackBlock.connectToPortal`):**

1. Trilho recém-colocado de frente para bloco com provider, pelo lado do portal.
2. O provider padrão pede ao próprio portal o destino, usando uma entidade-sonda. Se não há portal do outro lado, ele é criado.
3. Exige o mesmo bloco de portal no destino; ajusta a face se o eixo do portal difere.
4. Coloca o trilho de saída do outro lado, com `boundLocation` recíproco. Falhas geram mensagens a jogadores próximos: `portal_track.failed`, `missing`, `blocked`.
5. Os dois nós recebem aresta interdimensional de comprimento 0.

**Travessia.** Só o ponto de roda troca de dimensão; o vagão existe em duas entidades enquanto atravessa, cada uma recortada no plano do portal. Um vagão que já está em duas dimensões e alcança outro portal bloqueia o trem (`TrainStatus.doublePortal`). Passageiros são teletransportados quando seu assento passa (avanço `TRAIN_PORTAL`).

**Avaliação para 1.7.10:**

| Ponto | Situação |
|---|---|
| Dimensão como `int` | Favorável: chave simples. `DimensionManager.getWorld(id)` devolve nulo se não carregada; `initDimension` a carrega. A coordenada de portal na aresta não depende da versão |
| Dimensão descarregada | Forge 1.7.10 descarrega mundos vazios. A simulação do trem não precisa do mundo, mas criar a entidade e ligar o portal precisam |
| Destino do portal | `Teleporter.placeInPortal` move uma entidade e não devolve posição. As opções são sonda falsa, lendo a posição final, ou reimplementar a busca (raio 128) e a criação |
| Netherlicious e Et Futurum | Trocam o `WorldProvider` do Nether, mas mantêm ID -1 e o bloco vanilla |
| ftbchunks do pack | Tem mixin em `Teleporter.makePortal` que pode negar a criação em claims; a sonda precisa tratar a recusa como falha normal |
| Aether | O pack traz `aether-1.7.10-v1.1.2.5` (modid `aether_legacy`), com bloco de portal, teleporter e ID configurável: equivalente direto do provider canônico |
| Aether II e BetterEnd | Ausentes do pack |
| Twilight Forest, Atum e outros | Têm portais próprios, mas não fazem parte do Create canônico |
| Portal horizontal | `End` e Twilight não são atravessáveis pelo lado; também não são no original |

Passageiros trocando de dimensão são o trecho mais arriscado: em 1.7.10 a transferência desmonta o jogador e recria outras entidades, e será preciso remontar após a chegada no cliente.

### 2.14 Horários

**Modelo.** `Schedule` tem uma lista de entradas, cada uma com uma instrução e condições em forma normal disjuntiva: colunas em OU, itens da coluna em E, avaliados em sequência. `cyclic` é verdadeiro por padrão.

**Execução (`ScheduleRuntime`).** `PRE_TRANSIT` tenta iniciar a instrução (nova tentativa após 40 ticks se falhar); `IN_TRANSIT` espera a chegada; `POST_TRANSIT` avalia as condições. Vencida uma coluna, avança. No fim, recomeça ou marca completo e pausado. A média dos tempos de viagem alimenta a previsão de chegada dos displays.

| Instrução | Efeito |
|---|---|
| Destino | Filtro com `*` (até 3); escolhe a melhor entre todas as estações que casam |
| Entregar pacotes | Vai à estação com porto que casa com um pacote a bordo |
| Buscar pacotes | Vai à estação com pacotes esperando que casem com o filtro |
| Renomear | Troca o título exibido nos displays |
| Aceleração | 5 a 100% |

| Condição | Detalhe |
|---|---|
| Atraso | Padrão 5 s; também estima permanência |
| Hora do dia | Padrão 8 h; intervalo de repetição selecionável |
| Fluido / item | Limiar, checado a cada 20 ticks e só se a carga mudou |
| Inatividade de carga | Tempo sem troca |
| Redstone link | Par de frequências, ligado ou desligado |
| Jogadores | Contagem de passageiros |
| Chunk descarregado | Verdadeira quando a estação não está ativa |
| Estação energizada | Sinal de redstone na estação |

**Uso do item.** Clicar no condutor entrega o horário; mão vazia o retira, com o progresso gravado. Só vale para condutor em assento de controle. Em 1.7.10, usa-se `EntityInteractEvent` e NBT no lugar do data component.

**Tela.** `ScheduleScreen` tem 1129 linhas: cartões roláveis, editor modal, slots fantasma e sugestões de estação. Estas últimas reutilizam `CommandSuggestions`, inexistente em 1.7.10. Todo o horário volta em um pacote só, sujeito aos 32.767 bytes cliente-servidor.

**Chapéu do condutor.** `content/trains/schedule/hat` posiciona o chapéu por 58 arquivos JSON que citam nomes de partes do modelo. Os modelos de 1.7.10 não têm partes nomeadas; será preciso um mapa próprio por entidade, e mobs inexistentes na versão são descartados.

### 2.15 Condução manual, HUD, câmera e som

**Controle.** Clicar no bloco de controles inicia `ControlsHandler`: seis teclas (WASD, pulo, agachar), pacote a cada 5 ticks, expiração de 30 ticks no servidor. `CarriageContraptionEntity.control` converte isso em:

- frente e ré, com ré limitada em trens de um só sentido e o dobro de aceleração ao frear;
- esquerda e direita como escolha de saída nas agulhas;
- pulo para alinhar à próxima estação compatível (`findNearestApproachable`);
- sprint para o apito, scroll para o acelerador em passos de 1/18.

**HUD (`content/trains/TrainHUD`).** Barra de velocidade em 18 passos, acelerador, direção e mensagem de contexto. O servidor envia estado a cada 5 ticks. Em 1.7.10 vai em `RenderGameOverlayEvent`, e o scroll em `MouseEvent`, que é cancelável.

**Câmera.** Em trem, o zoom de terceira pessoa é multiplicado por 3 (`mountedZoomMultiplier`), com transição suave.

**Som (`CarriageSounds`, `ArrivalSoundQueue`).** Laços de rodagem por velocidade e distância, vapor, apito, e a fila de chegada: sinos, note blocks e apitos do trem tocam em sequência conforme a posição.

### 2.16 Relocação

`content/trains/entity/TrainRelocator` roda no cliente. Chave no vagão inicia; clicar em trilho a até 24 blocos conclui; agachar cancela.

Uma sonda parte do trilho clicado e recoloca todos os pontos do trem, de trás para a frente. Falha em fim de trilho, portal ou choque com outro trem. O servidor repete a validação, zera a velocidade, cancela a navegação e religa pontos e sinais. É também o único modo de recuperar um trem descarrilado.

### 2.17 Displays

`content/trains/display/FlapDisplayBlockEntity` é um painel cinético multibloco de até 32×32, sem consumo de stress, que exige velocidade média. São duas linhas por bloco e largura útil `(xSize*16 - 2 - 4*gaps) / 3,5` caracteres. Cada caractere gira pelas letras do ciclo até o alvo; acima de 128 rpm a troca é instantânea. Aceita name tag, clipboard, corante e glow ink (este último só existe com Et Futurum).

`GlobalTrainDisplayData` recalcula a cada 100 ticks as próximas chegadas por estação. `StationSummaryDisplaySource` escreve linhas com horário, trem e plataforma, arredondando segundos a 15 e mostrando "agora" abaixo de 200 ticks. A plataforma é o trecho do nome que casou com `*`. As fontes `TrainStatusDisplaySource` e `ObservedTrainNameSource` dependem de Display Link, de outra área.

### 2.18 Mapa de trens

**Como funciona (`compat/trainmap/TrainMapManager`, `TrainMapRenderer`).** O mapa não é vetorial. O grafo do cliente é pintado em texturas de 128×128, com um pixel por bloco:

1. Contorno escuro; 2. trechos retos; 3. curvas, por `BezierConnection.rasterise`, com suavização.
4. A altura vai no canal alfa durante a pintura, para decidir quem passa por cima; cruzamentos em alturas diferentes recebem sombra.
5. Só repinta quando mudam versão do grafo, dimensão ou tema.

Por cima vão trens (sprites 16×16 com 8 rotações e 16 cores), estações e dicas com nome, estado, destino e motivo da parada.

**Sincronização (`TrainMapSync`).** O cliente pede a cada 5 ticks com o mapa aberto; o servidor responde só a quem pediu, leve a cada 5 ticks e completo a cada 10.

**JourneyMap 6.0.2 do pack: suporta bem.**

- O jar traz a **API v2** (`journeymap.api.v2`, "v1.7.10-2.0.0"), a mesma geração usada por `compat/trainmap/JourneyTrainMap`: `@JourneyMapPlugin`, `IClientPlugin`, `FullscreenEventRegistry.FULLSCREEN_RENDER_EVENT`, `IFullscreen.getCenterBlockX/Z` e `UIState.blockSize`.
- Diferenças: o evento não tem `getGraphics()`, então o desenho é GL e Tessellator diretos; `UIState.dimension` é `int`; a tela é `GuiScreen`.
- O evento dispara depois do mapa e antes de logo e botões: a camada fica sob os controles, como desejado.
- A API oferece também polígonos, imagens e marcadores, e evento de botões próprio. Usá-los no lugar da pintura mudaria o visual canônico.

**ftbchunks do pack: suporta, com ressalvas.**

- É um port próprio (`0.1.0-dev-5a618f1`), com a mesma estrutura do original: `LargeMapScreen.regionPanel` privado e `RegionMapPanel.regionMinX/Z` não públicos. A técnica de reflexão de `compat/trainmap/FTBChunksTrainMap` continua válida.
- Traz `GuiGraphics` e `ResourceKey` emulados em `dev.ftb.mods.ftblibrary.modern`; o Create não deve expor esses tipos fora da camada de compatibilidade.
- Como o port é do dono do fork, um evento público de render evitaria reflexão. A decisão é dele.
- É versão dev e privada: a compatibilidade precisa ser opcional e tolerar mudança de assinatura.

**Xaero** está ausente do pack.

O gargalo real não é a integração: é `NativeImage` e `DynamicTexture`. Em 1.7.10, `DynamicTexture` expõe um `int[]` ARGB, e as cores do original em ABGR precisam ser reordenadas.

### 2.19 Comandos, receitas e periféricos

- `/create trains`: resumo, cinco grafos e cinco trens mais próximos, com botões clicáveis.
- `/create train remove|tp <uuid>`: permissão 2; `tp` só para criativo ou espectador.
- `/create passenger`: permissão 2. `/create camera`: cliente.
- 1.7.10 não tem Brigadier: vira `CommandBase` com parsing manual. O texto clicável existe.
- Receitas: horário 4x (placa de obsidiana e papel); estação 2x (casing e bússola); sinal 4x (casing e electron tube); observer 2x (casing e placa de pressão). O railway casing sai de placa de obsidiana sobre brass casing.
- Os periféricos de estação, sinal e observer são para ComputerCraft. O pack traz OpenComputers, cujo modelo de componentes é outro.

## 3. Dependências modernas

| Recurso moderno | Onde é usado | Equivalente em 1.7.10 |
|---|---|---|
| `ResourceKey<Level>` | `TrackNodeLocation`, `DimensionPalette`, entidades | `int` de dimensão |
| `SavedData` | `RailwaySavedData` | `WorldSavedData` |
| Blockstates com mais de 16 estados | `TrackBlock` | Não existe; EndlessIDs no pack, ou dividir |
| Waterlogging | trilho, bogey, estação, controles, display | Não existe; NeoStates no pack |
| Scheduled tick com `TickPriority` | `TrackBlock`, `SignalBlock` | `scheduleBlockUpdateWithPriority` (não verificado em uso) |
| `VoxelShape` | trilho, bogey, controles | Não existe; `addCollisionBoxesToList` e raytrace próprio |
| Data components | item de trilho, horário, itens apontadores | `NBTTagCompound` |
| `StreamCodec` e payloads | todos os pacotes | `SimpleNetworkWrapper` com `ByteBuf` |
| `EntityDataSerializer` próprio | `CarriageContraptionEntity` | Não existe; pacote próprio |
| Vários passageiros por entidade | assentos do vagão | Não existe; um único `riddenByEntity` |
| `isPositionEntityTicking` | `CarriageEntityHandler`, condições | Não existe; teste de chunks em raio |
| `Portal.getPortalDestination` | `AllPortalTracks` | Não existe; `Teleporter` move entidade |
| Mão secundária | pavimentação, girders | backhand no pack; vanilla não tem |
| Tags | `sleepers`, trilhos, pacotes | Ore dictionary ou listas próprias |
| Modelos JSON e `BakedModel` | `TrackModel`, bogeys, displays | GTNHLib, a confirmar na área de render |
| Flywheel (`TrackVisual`, `BogeyVisual`) | instâncias de trilho e rodas | Não existe; VBO e shader da GTNHLib |
| `NativeImage`, `DynamicTexture` | `TrainMapRenderer` | `DynamicTexture` com `int[]` |
| `GuiGraphics` | telas, HUD, mapa | `Gui` e Tessellator |
| `CommandSuggestions` | `DestinationSuggestions` | Não existe; lista própria |
| Brigadier | `infrastructure/command` | `CommandBase` |
| Componentes de texto em JSON | nomes de trem | `IChatComponent` |
| Recipe `sequenced_assembly` | trilho | Registro próprio |
| Capability de item e fluido | carga, estação, porto | `IInventory`, `IFluidHandler`, GTNHLib |
| Avanços | `AllAdvancements` | `Achievement` |
| Recurso recarregável | `TrainHatInfoReloadListener` | `IResourceManagerReloadListener` |
| Mixin em `GameRenderer.pick` | seleção de curvas | Mixin em `EntityRenderer.getMouseOver` |

## 4. Armadilhas de fidelidade

1. **Ordem do tick.** Trens em espera antes dos que andam, e pontos processados duas vezes por tick. Mudar isso altera a prioridade em cruzamentos e a duração do pulso do observer.
2. **Aritmética da Bézier.** `segments`, `stepLUT` e o limite de 5 em `incrementT` afetam jogo e rede. Copiar, não "melhorar".
3. **Precisão.** O nó arredonda X e Z, mas usa piso em Y. Posições negativas precisam de `Math.floor`; truncar com `(int)` quebra abaixo de zero.
4. **`netId` não persiste.** Cliente e servidor precisam do roll call desde o início, ou os vagões somem em silêncio.
5. **Entidade não é a verdade.** Se o chunk salvar o vagão, ele duplica ao recarregar. `writeToNBTOptional` deve devolver falso.
6. **Trem sem chunk loading.** Usar tickets "para facilitar" mudaria o desempenho e a condição "chunk descarregado".
7. **Condutor não é jogador.** Horário exige blaze burner ou mob no assento de controle.
8. **Interpolação pelo trilho.** A interpolação padrão de entidades de 1.7.10 corta curvas. É preciso anular `setPositionAndRotation2`.
9. **Tracker de entidades.** Contraptions grandes somem antes do alcance canônico se o `EntityTrackerEntry` limitar pela distância de visão. O registro precisa ser conferido.
10. **Lado de sinal ausente bloqueia.** É recurso, não erro: gera mão única.
11. **Caractere `*`.** Máximo de três por filtro, com o restante literal. O texto capturado alimenta a coluna de plataforma.
12. **Defeitos canônicos.** `Train.forEachTravellingPointBackwards` usa a roda dianteira do bogey traseiro no fecho; `CarriageCouplingRenderer` consulta o vagão errado num ponto. Preservar ou corrigir deve ser escolha registrada.
13. **Dano decidido no cliente.** `TrainCollisionPacket` é cliente-servidor; o servidor precisa manter as validações do original.
14. **Dimensão removida.** A paleta cai no overworld quando o índice é inválido; com IDs inteiros, um mod removido pode deixar o ID apontando para outra dimensão.
15. **Altura 256.** O grafo não depende da altura do mundo, mas o pacote de `TrackNodeLocation` usa `short` para Y em meia-unidade: há folga.
16. **Claims.** A criação de portal pode ser negada pelo ftbchunks.

## 5. Acoplamentos com outras áreas

- **Contraptions:** `CarriageContraption` estende a contraption comum. Captura de blocos, colisão, assentos, atores e armazenamento montado precisam existir antes de qualquer vagão.
- **Cinética:** só o display board usa rotação.
- **Logística:** porto de pacotes, postbox e correio (`GlobalStation`, instruções de pacote); filtros do observer e das condições.
- **Redstone link:** condição por frequência.
- **Display Link:** fontes de resumo, status e trem observado.
- **Blaze burner:** condutor e chapéu.
- **Decoração:** girders, railway casing, portas de trem com controle por estação.
- **Fluidos e itens:** limiares, combustível.
- **Biblioteca comum:** `SmartBlockEntity`, behaviours, Ponder, Catnip (`Couple`, `LerpedFloat`, outliner), telas.
- **Render:** Flywheel substituído, recorte de portal, partial models.
- **Pack:** EndlessIDs, NeoStates, backhand, JourneyMap, ftbchunks, Et Futurum. Todos deveriam ser opcionais, salvo decisão em contrário.

## 6. Complexidade relativa

| Sistema | Complexidade | Motivo |
|---|---|---|
| Grafo e propagação | Média | Java puro, mas extenso e sensível a detalhe |
| Sincronização do grafo | Média | Protocolo claro; exige roll call e fatiamento |
| Bézier | Média | Matemática portável; valores não podem mudar |
| Bloco de trilho e modelo | Alta | 76 estados, inclinação, waterlogging, sem voxel shapes |
| Colocação e seleção de curvas | Alta | Muitos casos, prévia, raytrace por mixin, mão secundária |
| Render de trilhos | Muito alta | Volume grande de instâncias sem Flywheel |
| Sinais e grupos | Média | Lógica pura; ordem de atualização delicada |
| Observer | Baixa | Pequeno |
| Bogeys | Média | Poucos estados; render animado |
| Estação e montagem | Alta | Depende de contraptions, telas e grafo |
| Física do trem | Média | Java puro, bem isolado |
| Navegação | Média | Busca contida; muitos casos de sinal |
| Entidade de vagão | Muito alta | Passageiros, tracker, chunks e interpolação próprios |
| Portais | Muito alta | `Teleporter` inadequado, vagão duplo, recorte, passageiros |
| Horário, execução | Baixa a média | Máquina de estados pura |
| Horário, tela | Alta | Maior tela da área; sugestões próprias |
| Displays | Média | Render de texto denso |
| HUD, controle e câmera | Média | Eventos existem; câmera pede mixin |
| Relocação | Média | Reusa `TravellingPoint` |
| Mapa, núcleo | Média | Pintura de textura portável |
| JourneyMap | Baixa | API v2 já presente em 1.7.10 |
| ftbchunks | Baixa a média | Reflexão ou evento próprio; versão dev |
| Comandos | Baixa | Parsing manual |

## 7. O que não foi lido ou verificado

- **Nada foi executado em jogo.** As conclusões sobre o pack vêm de assinaturas e bytecode.
- Lidos só em parte: `content/trains/schedule/ScheduleScreen` (por busca), `AbstractStationScreen`, `BogeyVisual` e `StandardBogeyVisual`, `FlapDisplayRenderer`, `TrackVoxelShapes`, `TrackBlockStateGenerator`, `compat/trainmap/XaeroTrainMap`, portas e `DoorControl`, `PostboxBlockEntity`.
- Cenas de Ponder de trens não foram lidas.
- Assinaturas de `canTrainReach` e `distanceTo` no periférico de estação não foram conferidas.
- Aether: o ID padrão parece ser 127 no bytecode, não confirmado; o ID em uso está na config do pack.
- Não foi confirmado se `transferEntityToWorld` usa o fator de movimento do provider no Forge 1.7.10. Isso afeta a escala 8:1 com provedores substituídos.
- O campo de distância da câmera em terceira pessoa e `EntityRenderer.getMouseOver` são indicados por conhecimento da versão, não por leitura do bytecode; o mesmo vale para `setPositionAndRotation2`, `EntityTrackerEntry`, `scheduleBlockUpdateWithPriority` e o descarregamento de mundos vazios.
- Não foi medido o custo de `connectNodes` e do render em redes grandes.
- A convivência de EndlessIDs, NeoStates e Angelica com um bloco de 16 bits de meta não foi testada.
- O comportamento da sonda de portal com Netherlicious, ftbchunks e Hodgepodge juntos não foi testado.
