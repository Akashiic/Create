# 03 — Contraptions e Schematics

Estudo do Create 6.0.11 (Minecraft 1.21.1, NeoForge) para o backport 1.7.10. Os caminhos de classe são relativos a `com/simibubi/create`, salvo indicação. Os números foram copiados do código. O que não foi conferido está marcado como "não verificado". Afirmações sobre o Minecraft 1.7.10 puro vêm de conhecimento geral, porque nenhum jar vanilla foi inspecionado; afirmações sobre mods do pack vêm do bytecode dos jars. Este documento só descreve: não propõe fases nem cronograma.

---

## 1. Visão geral e mapa das classes

Uma *contraption* é um conjunto de blocos retirado do mundo, guardado em coordenadas locais relativas a uma âncora e transportado por uma entidade. O ciclo é sempre o mesmo:

1. **Montagem**: uma busca em largura descobre os blocos; cada um é capturado como estado + NBT.
2. **Remoção** do mundo, em duas passadas.
3. **Entidade** nasce com a contraption, colide, carrega passageiros, move atores e sincroniza.
4. **Desmontagem**: a transformação (deslocamento + rotação de 90°) devolve blocos, block entities (BE), itens, fluidos, cola e passageiros.

| Pacote | Arquivos / linhas | Conteúdo |
|---|---|---|
| `content/contraptions` | 185 / 26.598 | Núcleo, entidades, colisão, atores, controladores, render |
| `api/contraption` | 26 / 1.540 | `BlockMovementChecks`, `ContraptionType`, `ContraptionMovementSetting`, armazenamento montado, transformadores |
| `api/behaviour` | 8 / 821 | `MovementBehaviour`, `MovingInteractionBehaviour`, spouting e display (estes dois são de outras áreas) |
| `foundation/collision` | 4 / 597 | `CollisionList`, `ContinuousOBBCollider`, `Matrix3d`, `OrientedBB` |
| `foundation/virtualWorld` | 5 / 912 | `VirtualRenderWorld` e chunk/section/source virtuais |
| `content/schematics` | 45 / 6.966 | Itens, quill, upload, mesa, canhão, impressora, requisitos |

Classes centrais:

- `content/contraptions/Contraption` (1.594 linhas): montagem, captura, NBT, remoção e devolução. Subclasses: `bearing/BearingContraption`, `ClockworkContraption`, `StabilizedContraption`, `piston/PistonContraption`, `pulley/PulleyContraption`, `elevator/ElevatorContraption`, `gantry/GantryContraption`, `mounted/MountedContraption` e `CarriageContraption` (área de trens).
- `TranslatingContraption`: base das que só transladam (pistão, polia, elevador, gantry); guarda os colisores da face dianteira.
- `AbstractContraptionEntity` com quatro tipos concretos: `OrientedContraptionEntity`, `ControlledContraptionEntity`, `GantryContraptionEntity`, `CarriageContraptionEntity`.
- `ContraptionCollider`: colisão entidade × contraption e contraption × terreno.
- `StructureTransform`, `BlockMovementChecks`, `MountedStorageManager`, `render/ClientContraption`, `render/ContraptionVisual`, `render/ContraptionEntityRenderer`.
- `content/schematics/SchematicPrinter`, `cannon/SchematicannonBlockEntity`, `requirement/ItemRequirement`, `ServerSchematicLoader`, `client/SchematicHandler`.

**Tipos registrados** (`AllContraptionTypes`): `piston`, `bearing`, `pulley`, `clockwork`, `mounted`, `stabilized`, `gantry`, `carriage`, `elevator`, todos em `create:`; há mapa de nomes curtos antigos para ler mundos velhos. Tags de tipo: `opens_controls` = [carriage]; `requires_vehicle_for_render` = [mounted].

**Entidades** (`AllEntityTypes`; alcance em chunks, intervalo em ticks, envia velocidade):

| ID | Alcance | Intervalo | Velocidade |
|---|---|---|---|
| `contraption` (orientada) | 5 | 3 | sim |
| `stationary_contraption` (controlada) | 20 | 40 | não |
| `gantry_contraption` | 10 | 40 | não |
| `carriage_contraption` | 15 | 3 | sim |
| `super_glue` | 10 | `Integer.MAX_VALUE` | não |
| `seat` | 5 | `Integer.MAX_VALUE` | não |

As contraptions são imunes a fogo e levam a tag `TELEPORTING_NOT_SUPPORTED`.

---

## 2. Sistemas

### 2.1 Montagem

**Algoritmo** (`Contraption.searchMovedStructure` e `moveBlock`). A fronteira é uma lista encadeada sem repetição. O bloco inicial só entra se não for frágil. O laço tem teto fixo de 100.000 iterações, e a montagem também falha quando o número de blocos passa de `kinetics.maxBlocksMoved` (2048); nos dois casos o erro é `structureTooLarge`.

Cada bloco retirado da fronteira passa por estas etapas, **nesta ordem**:

1. Já visitado: ignora. Fora da altura do mundo: ignora.
2. Chunk não carregado: exceção `chunkNotLoaded`.
3. É o bloco âncora do controlador: ignora.
4. `isMovementNecessary` falso: ignora. `isMovementAllowed` falso: exceção `unmovableBlock`.
5. Regras especiais, que acrescentam vizinhos à fronteira:
   - chassis (2.14) e belt (todos os segmentos ligados);
   - windmill bearing em funcionamento, que é desmontado para o movimento;
   - gantry carriage com o eixo, e gantry shaft com os carriages e segmentos do eixo;
   - sticker estendido (o bloco à frente) e chain conveyor (notificação);
   - baú duplo, laterais pegajosas de bogey;
   - mechanical bearing: se estabilizável, vira subcontraption pendente; senão leva o bloco à frente;
   - assento (registra a posição) e polia (percorre a corda para baixo até `maxRopeLength` e leva cordas e ímã);
   - pistão mecânico: em `MOVING` falha; leva o pole atrás e, se estendido ou pegajoso, a frente; pole e head seguem a cadeia, e a head pegajosa puxa o bloco adiante;
   - cart assembler: trata o trilho abaixo.
6. Seis vizinhos. Um vizinho entra se: há cola na face; ou `isBlockAttachedTowards`; ou os dois lados aceitam grudar (`canStickTo`: slime/honey), respeitando `PUSH_ONLY` e `isNotSupportive`; ou é a direção forçada do movimento. Um vizinho bloqueado na direção forçada lança exceção.

**Captura** (`capture`), com correções de estado antes de guardar: contato de redstone fica `POWERED`; eixo energizado vira eixo comum; controles de trem abrem se o tipo tem `opens_controls`; porta deslizante fica `VISIBLE=false`; botão e placa de pressão são desligados. O NBT da BE é completo, sem `x/y/z`; o painel de fábrica usa a variante segura.

**`addBlock`** une o limite, guarda à parte o *update tag* da BE, oferece o bloco ao armazenamento montado, registra multiblocos, atores e interadores. Um caixote criativo com filtro vazio liga `hasUniversalCreativeCrate`.

**Multiblocos**: as partes guardam o controlador em coordenada local (`Controller`), e `LastKnownPos` recebe uma posição sentinela impossível (`BlockPos.ZERO.below(Integer.MAX_VALUE - 1)`).

#### Regras de movimento — `api/contraption/BlockMovementChecks`, `impl/contraption/BlockMovementChecksImpl`

Verificações registradas por terceiros são consultadas primeiro, da mais recente para a mais antiga, com `SUCCESS`, `FAIL` ou `PASS`. Depois valem os padrões:

- **Movimento necessário**: frágil → sim; tag `movable_empty_collider` → sim; colisão vazia → não; senão, "não substituível".
- **Movimento permitido**: chassis sim; dureza −1 não; tag `relocation_not_supported` não; tag `non_movable` não; `ContraptionMovementSetting.UNMOVABLE` não; pistão só fora de `MOVING`; bearings, relógio e polia só parados; belt e rebolo sim; trilhos do Create e estação não; no resto, `pistonPushReaction != BLOCK`.
- **Frágil**: suspensos, escada, tocha, placa, placa de pressão, blocos presos a face (menos rebolo e packager link), trilhos, diodos, fio de redstone, carpete, apito e extensão, belt funnel e a tag `brittle`. O cart assembler **não** é frágil.
- **Preso em direção a**: regras por bloco (escada, tocha, botão, porta, trilho, sino, funil, sail etc.).
- **Não sustenta**: drill, bearing, serra e interface portátil na face de trabalho; cart assembler para baixo; ator acoplado (exceto roller) na frente; polia para baixo; carpete para cima; sail no próprio eixo; pole/head na perpendicular; sticker recolhido na frente. Porta deslizante sempre "sustenta"; o resto usa a regra de frágil.

**Tags geradas** relevantes:

| Tag | Conteúdo |
|---|---|
| `brittle` | nozzle, manivela, válvulas, corda, ímã, redstone link, peculiar/haunted bell, sino, cacau, vaso, musgo, broto de bambu, dripleaf grande, vinhas, bolo, corais, cave vines, banners, camas, portas |
| `movable_empty_collider` | teia, powder snow, tripwire e hook, broto de bambu, vinhas, corais, portões, banners |
| `non_movable` | apenas conectores do Immersive Engineering |
| `windmill_sails` | sail frame, 16 sails, `#wool` |
| `simple_mounted_storage` | barril e 17 shulkers |
| `chest_mounted_storage` | baú e baú com armadilha |

`AllContraptionMovementSettings`: spawner `NO_PICKUP`, ametista `NO_PICKUP`, obsidiana `UNMOVABLE`, deepslate reforçado `UNMOVABLE`; todos configuráveis.

**Erros** (`AssemblyException`): `unmovableBlock`, `chunkNotLoaded`, `structureTooLarge`, `tooManyPistonPoles`, `noPistonPoles`, `not_enough_sails`, `no_contacts`, `too_many_contacts`, `column_conflict`. A BE guarda `LastException{Component (JSON), Position (long)}` e mostra o texto nos óculos com destaque do bloco culpado.

**No 1.7.10**: `isMovementNecessary` e "colisão vazia" dependem de `getCollisionBoundingBoxFromPool` ou `addCollisionBoxesToList`, que consultam `World`, posição, meta e TE. `pistonPushReaction` equivale a `Material.getMaterialMobility()`/`Block.getMobilityFlag()`. As tags viram listas próprias; dicionário de minérios não cobre blocos.

### 2.2 Remoção e desmontagem

**Remoção** (`removeBlocksFromWorld`): a cola vira caixas locais e as entidades de cola são descartadas. Duas passadas, com **frágeis primeiro**, para que não dropem. Se o bloco no mundo mudou desde a captura, ele sai da contraption. As flags suprimem drops e atualização de forma. Bloco alagado deixa água. Uma segunda passagem notifica vizinhos. As caixas de cola são minimizadas e as de tamanho até 1,01 são descartadas.

**Devolução** (`addBlocksToWorld`, só uma vez):

1. Reposiciona controladores de multibloco (`translateMultiblockControllers`).
2. Duas passadas: **não frágeis primeiro, frágeis depois**.
3. O estado passa por `StructureTransform`; não frágeis recebem `updateShape` nas seis faces.
4. Se o destino é inquebrável, ou se o bloco tem colisão vazia e o destino não, o bloco vira partículas e drops (a menos que `noDropWhenContraptionReplaceBlocks`).
5. Bloco na altura mínima sobe uma posição.
6. O alagamento é recalculado pelo fluido do destino; o destino é destruído.
7. Rotação vertical destrói corda, ímã e portas. Porta deslizante recupera `VISIBLE` e `POWERED`. `Offset`/`InitialOffset` da polia são apagados.
8. O NBT passa por `NBTProcessors`, é carregado, o armazenamento é devolvido (`unmount`) e `transform.apply(BE)` ajusta a BE.
9. Vizinhos são atualizados; a cola renasce como `SuperGlueEntity`.

Multibloco com rotação vertical se refaz sozinho via `LastKnownPos`; com rotação em Y, o novo controlador é o canto mínimo, e os NBTs são trocados.

**Ordem em `AbstractContraptionEntity.disassemble`**: para os atores, envia o pacote de desmontagem, coloca os blocos, solta passageiros, desmonta subcontraptions, descarta a entidade e sobe em 1/16 as entidades que estavam em contato.

### 2.3 Estado persistido da contraption

| Chave | Forma |
|---|---|
| `Type` | id do tipo (nomes curtos antigos aceitos) |
| `Blocks` | `{Palette:[estado], BlockList:[{Pos long, State int, Data, UpdateTag, Legacy}]}`; lista antiga sem paleta também é lida |
| `CapturedMultiblocks` | `[{Controller, Parts:[{Pos}]}]` |
| `items`, `fluids` | `[{pos, storage}]`; o cliente recebe `interactable_positions` |
| `Actors` | `[{Pos, Motion, RelativeMotion, Position, Stall, FirstMovement, Data}]` |
| `DisabledActors`, `Interactors` | filtros desativados; posições |
| `Superglue` | `[{From, To}]`, fora do pacote de spawn |
| `Seats`, `Passengers` | posições; `[{Id, Seat}]` |
| `SubContraptions` | `[{Id, Location}]` |
| `BoundsFront`, `Anchor`, `Stalled`, `BottomlessSupply` | limite, âncora, parada, suprimento infinito |

No pacote de spawn, `Data` é substituído pelo *update tag* (ou pelo NBT inteiro com `Legacy`).

**No 1.7.10**: `State` é índice de paleta de `BlockState`. O equivalente persistente é nome de registro + metadado, nunca o ID numérico, que muda entre mundos. `BlockPos.asLong` não existe no vanilla e seu layout moderno acomoda Y negativo, necessário aqui porque as coordenadas locais são negativas com frequência.

### 2.4 Entidades

**Base** (`AbstractContraptionEntity`): sincroniza `STALLED` e `CONTROLLED_BY`. `setDeltaMovement` não faz nada; o movimento é por `setContraptionMotion`. Entidades em contato ficam em `collidingEntities` e expiram após 3 ticks. Depois de removida, a entidade ainda é desenhada por `staleTicks` = 3, para não piscar enquanto os blocos chegam.

**Vários passageiros por entidade** são requisito: `seatMapping` liga UUID a índice de assento, e o deslocamento do passageiro é −1/8 (0 para subcontraption). No 1.7.10 cada entidade tem um único `riddenByEntity`, portanto o conceito não existe.

**Atores** (`tickActors`): calcula se o ator entrou em nova posição, o movimento relativo, chama `visitNewPosition`, `onSpeedChanged`, `tick`, e agrega a parada. Uma subcontraption parada também para a mãe.

**Rotação** (`ContraptionRotationState`): matriz X·Y·Z de ângulos negativos mais uma segunda rotação em Y.

**Controlada** (`ControlledContraptionEntity`): bearing, pistão, polia, elevador. A posição vem da BE controladora **também no cliente**; se a BE some, a entidade é descartada. NBT `ControllerRelative`, `Axis`, `Angle`. Atores exatamente no eixo de um bearing usam `StationaryTimer` de 20 ticks e movimento fictício ângulo/360. Um pequeno deslocamento por ID evita z-fighting.

**Orientada** (`OrientedContraptionEntity`): carrinhos e estabilizadas. Sincroniza `COUPLING` e `INITIAL_ORIENTATION`; NBT `InitialOrientation`, `Yaw`, `Pitch`, `Placed`, `ForceYaw`, `CachedMotion`, `OnCoupling`. A aproximação do yaw é limitada a |movimento|·12/max(1, tamanhoX/6), com encaixe abaixo de 1°. Descer do veículo no servidor desmonta. Carrinho-fornalha com combustível menor que 5 consome 1 carvão do armazenamento (+3600).

**Gantry** (`GantryContraptionEntity`): NBT `GantryAxis`, `SequencedOffsetLimit`; anda após 2 ticks; envia pacote quando o movimento muda ou a cada 3 ticks; o erro no cliente decai ×0,75 por tick. Desmonta se o eixo some, é energizado, para ou há bloqueio.

**Registro por mundo** (`ContraptionHandler`): mapa de referências fracas por ID; no tick do mundo, processa novas entidades e chama `ContraptionCollider.collideEntities`.

**Limites de tamanho**:

- `sync/ContraptionSyncLimiting`: 1.048.576 − 20.000 bytes para o spawn. Acima disso escreve NBT nulo e o cliente fica **sem contraption**. O limite sobe ×100 com PacketFixer e vai ao máximo com XLPackets.
- `ContraptionPickupLimiting`: 2.097.152 − 20.000 bytes para virar item.

**No 1.7.10** o spawn com dados extras é `IEntityAdditionalSpawnData`, transportado pelo canal do FML. O limite efetivo do FML e do pacote customizado não foi verificado; os números acima não podem ser presumidos válidos.

### 2.5 Colisão

#### 2.5.1 Dados de entrada

`Contraption.invalidateColliders` percorre os blocos e pede `getCollisionShape` com um `ContraptionWorld` (embrulho que responde só pelos blocos da contraption e ar fora). Cada caixa da forma entra em `foundation/collision/CollisionList`, uma estrutura de vetores `double` separados com centro e meia-extensão (capacidade inicial 16). **O algoritmo não precisa de VoxelShape**: precisa de uma lista plana de caixas em coordenadas locais.

#### 2.5.2 Preparação — `ContraptionCollider.collideEntities`

- Candidatas: entidades no limite da contraption inflado em 2 e expandido 32 em Y.
- `PlayerType`: `NONE`, `CLIENT`, `REMOTE`, `SERVER`. O **servidor não simula jogadores**, só zera o contador de voo. O jogador local é simulado no próprio cliente. Jogador remoto só é protegido de atravessar em contraption que translada.
- A caixa do jogador perde 2/16 de altura quando ela passa de 1.
- O movimento é relativo (movimento da entidade menos o da contraption no ponto) e levado ao espaço local pela matriz de rotação. A entidade vira a OBB; as caixas da contraption continuam alinhadas.
- A passada horizontal só ocorre quando não há rotação vertical.

#### 2.5.3 Núcleo — `foundation/collision/ContinuousOBBCollider.collideMany`

1. **Fase larga**: calcula a AABB da OBB no espaço local (soma dos valores absolutos das linhas da matriz vezes as extensões, com folga de 0,5) no centro deslocado pelo movimento; os sobreviventes são compactados. Sem candidatos, o resultado é resposta temporal 1 e vetores nulos.
2. **SAT em 6 eixos**: três locais e três da OBB. Os **nove produtos entre arestas não são testados**. Um comentário em `OrientedBB` explica que são dispensáveis enquanto a rotação for em torno de um eixo por vez.
3. **Teste por eixo**, com TL a distância projetada e rA, rB os raios:
   - separação = |TL| − (rA + rB);
   - se há folga e o movimento projetado não aproxima, ou é menor que a folga, os corpos estão separados neste tick;
   - entrada = |separação| / |movimento projetado|; saída = (|TL| + rA + rB) / |movimento projetado|;
   - a normal só sai dos **eixos da contraption**, pelo de menor penetração;
   - no eixo vertical da entidade guarda-se a separação de degrau.
4. **Resposta**: contínua, quando o tempo de impacto está em (0, 1), reduz a resposta temporal; discreta, quando já há penetração, soma a separação. Se a separação de degrau não passa do degrau máximo da entidade, empurra para cima; senão, pelo eixo mínimo. A folga assinada é 1E-4.
5. **Acúmulo**: cada caixa usa a posição já corrigida pelas anteriores; a **ordem das caixas influi** no resultado.
6. **Duas passadas**, horizontal e vertical. Se a vertical respondeu, a resposta X/Z é multiplicada por 129/128 e a horizontal é refeita.
7. O ponto de colisão leva desconto de 0,125.

#### 2.5.4 Resolução

- Escaláveis somam 0,1 em Y e contam como superfície.
- Quique com `getBounceMultiplier`: 2·(movimento·normal)·fator, ignorado abaixo de 0,1 de comprimento ao quadrado.
- Escorregamento: max(0, atrito − 0,6); em rampa usa |normal.xz|·1,25.
- Colisão dura zera as componentes opostas à normal, com tolerância horizontal 1/128.
- Contato com a superfície: registra a entidade, zera `fallDistance`, marca no chão, aplica ×0,5 em XZ a itens e **soma o movimento do ponto de contato**; é isso que carrega quem está em cima.
- O cliente envia `ClientMotionPacket` com movimento, "no chão" e balanço de pernas min(1, 4·distância). **O servidor confia nesse valor**, aplica dano de queda e zera o contador de voo.
- `safetyLock` guarda a altura relativa do jogador em contraption que translada e recorre a quatro raios verticais para resgatá-lo; `ColliderLock` é enviado a cada 3 ticks quando há mais de um jogador.
- Trens: `handleDamageFromTrain` só para vagões, com diferença e movimento acima de 0,35; dano = |diferença| × 16 (o dobro em monstros), recuo limitado a 3.

Mixins de apoio (`foundation/mixin/client/EntityContraptionInteractionMixin`, `foundation/mixin/EntityMixin`): sons de passo, balanço da câmera e partículas de corrida sobre contraptions, e quique correto em assento.

#### 2.5.5 Contraption × terreno — `collideBlocks`

Só para as que transladam, exceto elevador, e com **granularidade de bloco inteiro**: não usa o SAT. A posição da grade avança 1 quando a direção é positiva. Testam-se apenas os blocos da face dianteira (`TranslatingContraption`, com cache por direção).

- Chunk não carregado colide.
- Bloco substituível ou de colisão vazia passa; cacau é ignorado.
- Perfuradores e colhedores atravessam o que conseguem quebrar.
- O ímã da polia subindo é ignorado.
- Contraptions também são testadas entre si.

#### 2.5.6 O que muda sem VoxelShape nem blockstate

| Hoje | 1.7.10 | Consequência |
|---|---|---|
| `getCollisionShape(BlockGetter, pos)` | `addCollisionBoxesToList(World, x, y, z, máscara, lista, entidade)` | Exige `World`, não `IBlockAccess`; devolve caixas em coordenadas do mundo |
| Forma imutável e cacheada por estado | `setBlockBounds*` altera o próprio bloco | Resultado depende do estado mutável do objeto; muitos blocos leem o vizinho ou a TE antes de responder |
| `shape.isEmpty()` | caixa nula ou lista vazia | Duas consultas com semânticas distintas; blocos de mods podem implementar só uma |
| `CollisionContext` da entidade | parâmetro `Entity` | Assento distingue jogador (3/16) de outras entidades (6/16), `AllShapes` |
| Forma maior que a célula (cerca, 1,5 de altura) | caixa também pode exceder a célula | Sem diferença para a lista plana de caixas |
| `maxUpStep` | `stepHeight` | Direto |
| `move` com eventos modernos | `moveEntity` | A resposta de colisão não é a mesma; o Create reimplementa a parte que usa em `ContraptionCollider.collide` |

O núcleo matemático é portátil quase sem mudança. A fidelidade depende da **obtenção das caixas** e da integração com `Entity.moveEntity`, com o jogador local e com o anti-voo de `NetHandlerPlayServer`.

### 2.6 Atores — `api/behaviour/movement/MovementBehaviour`

A interface oferece: ativação, área ativa, parada, mudança de velocidade, visita de nova posição, tick, salvar dados, início e fim do movimento, som, luz e três caminhos de desenho (BER padrão, `renderInContraption`, `createVisual`). `MovementContext` guarda movimento, movimento relativo, rotação, posição, estado, NBT da BE, dados próprios, armazenamento e filtro. `getAnimationSpeed`: 0 se desativado, 700 se parado, 0 abaixo de 1/512, senão arredonda a centenas de comprimento·1000 + 100.

**Registro**: `AllMovementBehaviours` (sino, fogueiras, dispenser, dropper) e, por `AllBlocks`, os demais. Interações em `AllInteractionBehaviours`: alavanca, portas, alçapões e portões de madeira. Os **portões usam `TrapdoorMovingInteraction`**, não `FenceGateMovingInteraction`, que existe sem uso no registro; é peculiaridade canônica.

| Ator | Regras e valores |
|---|---|
| Quebra-blocos (`actors/BlockBreakingMovementBehaviour`) | Dano clamp(6·v^0,4 + 1, 2, 10); velocidade clamp(anim/500, 1/128 ou 1 em carrinho ou 2 em trem, 16); progresso até 10; quebra primeiro o bloco que cai mais alto; `WaitingTicks` 10. NBT `Progress`, `TicksUntilNextProgress`, `BreakingPos`, `WaitingTicks`, `LastPos` |
| Drill | Deslocamento 0,65; não quebra trilhos do Create |
| Serra | Deslocamento 0,65; derruba árvores; vertical não quebra |
| Colhedor | Deslocamento 0,45; colhe por idade; replanta se `harvesterReplants`, gastando uma semente; folhas com tesoura |
| Arado | Deslocamento 0,45; ara abaixo com jogador falso; quebra blocos sem colisão |
| Roller | Deslocamento 0,45 e −2 em Y; velocidade ×1,5; modos `TUNNEL_PAVE`, `STRAIGHT_FILL`, `WIDE_FILL`; enche até `rollerFillDepth` 12; drops perto de 50%; em trem segue o perfil do trilho; não funciona em polia |
| Interface portátil | Deslocamento 1,85, animação 4, `psiTimeout` 60, alcance 2; comparador 15 conectado; redstone desativa; NBT `Timer`, `Distance`, `Powered` |
| Deployer | Atua em cada bloco; `USE`/`PUNCH`; imprime schematic se o filtro for um schematic posicionado |
| Funil | Solta ou recolhe itens, 0,15/0,65 na saída |
| Dispenser/dropper | Agem ao visitar bloco; velocidade 6; projétil 1,1 com incerteza 6; não gastam o último item, reabastecem do armazenamento |
| Bacia | Despeja o conteúdo uma vez de cabeça para baixo |
| Contato de redstone | Energiza contatos e informa o andar |
| Controles de contraption | Ligam/desligam atores por filtro (vazio = todos); no elevador escolhem o andar |
| Assento (`actors/seat`) | Entidade 0,25 × 0,35; quique 0,66; queda ×0,5; mobs sentam sozinhos (`seatHostileMobs` true); solta o passageiro ao entrar em bloco sólido |
| Controles de trem | Teclas a cada 5 ticks, expiração 30, alcance 16 |

`collectOrDropItem` guarda no armazenamento se `moveItemsToStorage`; senão solta no mundo.

**Animações**: a lâmina do colhedor gira em torno do pivô (0, 6, 9)/16, com raio 6,5 no visual; o roller usa raio 16,5 (`actors/roller/RollerActorVisual`). O caminho BER calcula o ângulo por tempo × velocidade, e o Flywheel integra a distância percorrida: os dois dão animações ligeiramente diferentes.

**No 1.7.10**: idade de cultura vira metadado por classe (cultura comum 0–7, fungo do Nether 0–3, bits de cacau); quebra progressiva usa `destroyBlockInWorldPartially`; jogador falso é o `FakePlayer` do Forge. Não há mão secundária, fogueira nem barril fora do Et Futurum.

### 2.7 Armazenamento montado — `MountedStorageManager`, `api/contraption/storage`

Na montagem há construtores; depois o conjunto é imutável. Há três visões combinadas: itens, itens de combustível (tags `internal` e `fuel_blacklist` excluem) e fluidos. Armazenamentos sincronizáveis são enviados quando mudam, com intervalo de 8 ticks. Cada tipo é serializado por codec com despacho por `type`.

| Tipo | Comportamento |
|---|---|
| `fallback` | Só se o handler for **exatamente** `ItemStackHandler` e o bloco não estiver na lista negra |
| `simple` | Copia pela capability; devolve só se o número de slots for igual |
| `chest` | `Container`; baú duplo junta as metades no menu |
| `dispenser` | 9 slots, menu próprio |
| `vault`, `toolbox` | Sem GUI em movimento |
| `depot` | Clique troca o item, só mão principal |
| `creative_crate` | 2 slots: infinito e descarte |
| `fluid_tank` | Só o controlador; sincronizado |
| `creative_fluid_tank` | Infinito |

O menu genérico vai de 9×1 a 9×6 quando os slots são múltiplos de 9 e vale até 8 blocos.

**No 1.7.10** não há capability: o acesso é `IInventory`/`ISidedInventory`, com TE viva, e `IFluidHandler` por lado. O critério do `fallback` não tem equivalente direto. Baú duplo se reconhece por adjacência, não por propriedade. O GTNHLib oferece `capability/item` (`ItemIO`, `ItemSink`, `ItemSource`), que só ajuda em blocos que as implementem.

### 2.8 Transformações — `StructureTransform`

Deslocamento + ângulo arredondado a 90° em um eixo, ou rotação e espelho. Ordem: espelho, depois rotação. Para cada bloco:

1. transformador registrado (`api/contraption/transformable/MovedBlockTransformerRegistries`);
2. interface `TransformableBlock`;
3. regras genéricas: sino, blocos presos a face, escadas, `FACING`, `AXIS`, meia-volta de laje.

BEs passam pelo registro correspondente ou por `TransformableBlockEntity`.

**No 1.7.10** não existe `rotate(Rotation)` nem `mirror(Mirror)`. `Block.rotateBlock` do Forge age no mundo e gira 90° por vez. O GTNHLib 0.12.11 traz `blockstate/core/TransformableProperty.transform(valor, DirectionTransform)` e `VanillaBlockProperties`: é a peça existente mais próxima. Blocos de mods sem propriedade registrada não têm rotação conhecida, e **cada um precisa de regra** ou ficará com a orientação errada. Os blocos girados verticalmente são o caso mais exposto.

### 2.9 Rolamentos — `content/contraptions/bearing`

- **Mecânico**: ângulo soma a velocidade angular; modos `ROTATE_PLACE`, `ROTATE_PLACE_RETURNED` (menos de 22,5° ou mais de 337,5°), `ROTATE_NEVER_PLACE`; sincroniza a cada 3 ticks; o erro no cliente é aplicado em um terço. NBT `Running`, `Angle`, `SequencedAngleLimit`, `LastException`.
- **Moinho**: RPM = clamp(sails / `windmillSailsPerRPM` 8, 1, 16) × direção; mínimo de 8 sails. NBT `LastGenerated`, `QueueAssembly`.
- **Relógio**: ponteiro das horas e, opcionalmente, dos minutos; modos `HOUR_FIRST`, `MINUTE_FIRST`, `HOUR_FIRST_24`; hora (tempo/1000 + 6) % 24. NBT `Running`, `HourAngle`, `MinuteAngle`.
- **Estabilizado**: um bearing dentro de outra contraption mantém a orientação como subcontraption. Montadas sempre podem; as que transladam dependem de `stabiliseStableContraptions` (falso).
- **Sail**: quique 0,26 fora da moldura; 16 cores; tingimento propagado.

### 2.10 Pistão — `content/contraptions/piston`

`LinearActuatorBlockEntity` é comum a pistão, polia e elevador. Velocidade limitada a ±0,49 bloco/tick; modos `MOVE_PLACE`, `MOVE_PLACE_RETURNED`, `MOVE_NEVER_PLACE`; inversão arredonda a 1/16; colisão encaixa na grade e tenta desmontar. NBT `Running`, `Waiting`, `Offset`, `SequencedOffsetLimit`, `ForceMovement`.

O bloco tem `STATE` × `FACING` × `AXIS_ALONG_FIRST` = 36 estados. `maxPistonPoles` 64. Slime torna pegajoso. O não pegajoso, ao recolher, leva só a cabeça. NBT da contraption: `InitialLength`, `ExtensionLength`, `Orientation`.

### 2.11 Polia — `content/contraptions/pulley`

Alcance: min(`maxRopeLength` 384, y − 1 − altura mínima). Polias vizinhas podem espelhar (`MirrorParent`, `MirrorChildren`). Corda e ímã viram blocos na desmontagem. O avanço é concedido com deslocamento 200. O desenho emenda ímã, meia corda e cordas inteiras com luz por posição e bobina com UV rolante. NBT `InitialOffset`; `NeedsContraption` é lido, mas não escrito.

### 2.12 Elevador — `content/contraptions/elevator`

- Velocidade ±1,99, dobro da polia; aceleração entre 0,0075 e 0,0175; frenagem raiz de 2·distância·aceleração; chega a menos de 0,5 e assenta a 1/128.
- Exige exatamente **um** contato de redstone na horizontal.
- `ElevatorColumn` identifica a coluna por X, Z e lado, converte os contatos de redstone da coluna em contatos de elevador e os nomeia.
- `moveAndCollide` devolve sempre falso: **não colide com terreno**. Nunca desmonta sozinho (`MOVE_NEVER_PLACE`).
- Contato: 48 estados (3 booleanos × 6 faces), luz 10, sinal 15; nome curto ≤ 4 e longo ≤ 90. Pacote de destino até 50 blocos. A lista de andares é sincronizada a cada 10 ticks quando muda.
- NBT `Arrived`, `Column`, `ContactY`, `MaxContactY`, `MinContactY`, `ClientTarget`.

### 2.13 Gantry e carrinhos

**Gantry** (`content/contraptions/gantry`): o carriage encosta em um gantry shaft perpendicular e monta com o eixo sem energia; o sinal da engrenagem depende da combinação de faces.

**Cart assembler** (`mounted`): trilho comum, energizado, detector, ativador ou controlador, com ação por energia; 40 estados sem água; espera 8 ticks; modos `ROTATE`, `ROTATE_PAUSED`, `ROTATION_LOCKED`. Com a chave, o carrinho vira item (`survivalContraptionPickup`), salvo bloco `NO_PICKUP` ou tamanho excessivo.

**Acoplamentos** (`minecart`): anexo `minecart_controller` por carrinho; até 2 acoplamentos; comprimento de 2 a `maxCartCouplingLength` 32; sem laços (até 1000 passos). A física tem um passo suave nos dois lados, que reparte a tensão futura, e um rígido só no servidor: três iterações, tolerância 1/8, correção máxima 1,75, ×0,95 fora do trilho (`CouplingPhysics`). NBT `StallData`, `InternalStallData`, `MainCoupling`, `ConnectedCoupling{Main, Connected, Length, Contraption}`. `forEachLoadedCoupling` encerra a varredura inteira, e não só a iteração, ao topar com um controlador ausente ou não líder; ver 2.13.1.

**No 1.7.10**: o anexo equivale a `IExtendedEntityProperties`. A física de `MinecartSim2020` replica a do trilho moderno, e a do 1.7.10 (`func_145821_a`) difere em detalhes. Não encontrei jar do Railcraft no pack.

#### 2.13.1 Peculiaridade da varredura de acoplamentos

O corpo do laço usa `return` onde se esperaria `continue`. O conjunto só recebe carrinhos líderes na entrada (`minecart/capability/CapabilityMinecartController.tick`), mas o par de um líder pode estar em chunk descarregado; nesse caso, os acoplamentos seguintes do conjunto ficam sem física naquele tick. Como o conjunto é um `HashSet`, quais são afetados depende da ordem dos UUIDs. É comportamento canônico provavelmente acidental.

### 2.14 Chassis, sticker e cola

- **Chassis** (`chassis`): alcance 1 a `maxChassisRange` 16, padrão 8. O linear segue a face pegajosa e para em bloco desnecessário, frágil ou depois de um que não sustenta. O radial espalha dentro de alcance + 0,5, a partir de cada lado com cola. 48 e 12 estados. Ctrl aplica ao grupo.
- **Sticker**: a borda de subida da redstone alterna `EXTENDED`; 24 estados; quica como slime virado para cima.
- **Super cola** (`glue`): a entidade é uma caixa (NBT `From`, `To`). Seleção de 24 blocos no cliente e 25 no servidor; custa 1 de durabilidade por uso; remoção até 32. Com a cola na **mão secundária**, colocar bloco cola sozinho. `collectGlueFromInventory` ignora `simulate` e sempre gasta durabilidade: peculiaridade canônica.

### 2.15 Menu radial da chave — `content/contraptions/wrench`

Gira propriedades de eixo, direção, alvo e vertical por menu circular com raios 50–110. Ignora roda d'água grande e blocos estruturais. O servidor confere apenas se o bloco é o mesmo, sem validar o novo estado. Depende de enumerar propriedades do `BlockState`; no 1.7.10 só o registro de propriedades do GTNHLib se aproxima.

### 2.16 Pacotes

| Pacote | Conteúdo | Sentido |
|---|---|---|
| `sync/ClientMotionPacket` | movimento, no chão, balanço | C→S |
| `sync/LimbSwingUpdatePacket` | animação de terceiros | S→C |
| `sync/ContraptionInteractionPacket` | mão, alvo, posição local, face | C→S |
| `sync/ContraptionSeatMappingPacket` | mapa de assentos, quem desceu | S→C |
| `ContraptionBlockChangedPacket` | posição local, novo estado | S→C |
| `ContraptionColliderLockPacket` | trava de altura (pedido e resposta) | ambos |
| `ContraptionDisassemblyPacket`, `ContraptionRelocationPacket`, `ContraptionStallPacket` | transformação; ID; posição e ângulo | S→C |
| `MountedStorageSyncPacket` | itens e fluidos | S→C |
| `TrainCollisionPacket` | dano, ID | C→S |
| `elevator/*`, `gantry/GantryContraptionUpdatePacket`, `glue/*`, `minecart/*` | específicos | — |

A interação é traçada no cliente, em espaço local, e validada no servidor: alcance do jogador + 10 + maior lado da caixa, menos 3 sem linha de visão.

### 2.17 Mundo virtual e renderização

#### 2.17.1 Dados

`render/ClientContraption` mantém o lado de desenho:

- um `foundation/virtualWorld/VirtualRenderWorld`, com altura arredondada a múltiplos de 16 e bioma lido na âncora;
- BEs novas, com posição **local**, alimentadas pelo *update tag* (ou NBT completo no caso `Legacy`) e, se cinéticas, com velocidade 0;
- lista de BEs a desenhar, exceto aquelas cujo ator pede `disableBlockEntityRendering`;
- versões da estrutura e dos filhos, para invalidar malhas;
- um `BitSet` que desliga o renderizador de uma BE que lançou erro.

`VirtualRenderWorld` **estende `Level`**. Guarda estados e BEs em mapas, aceita Y negativo, responde sombra 1 e brilho 15, não tem entidades e possui motor próprio só para luz de bloco. O chunk, as seções e a fonte de chunks virtuais delegam a ele.

#### 2.17.2 Dois caminhos de desenho

**Com Flywheel** (`render/ContraptionVisual`): a estrutura é um modelo instanciado dentro de um `VisualEmbedding`; por quadro só mudam as matrizes. BEs e atores têm visuais próprios no mesmo espaço. `ActorInstance` leva posição, luz, eixo, centro, rotação e velocidade: a **GPU anima** a peça. A luz do mundo é amostrada das seções em volta.

**Sem Flywheel** (`render/ContraptionEntityRenderer`): a estrutura vira um `SuperByteBuffer` por camada, com cache por contraption e camada; depois vêm BEs e `renderInContraption`. A luz final combina a luz interna com a do mundo, buscada **por vértice** na posição transformada (`useLevelLight`).

`ContraptionMatrices` separa modelo, visão-projeção, mundo e luz. Tremor e culling: só desenha com contraption não nula, viva ou em `staleTicks`, e pronta; a montada exige veículo presente.

#### 2.17.3 Impacto no 1.7.10

| Necessidade | Situação no 1.7.10 |
|---|---|
| Mundo falso | `RenderBlocks`/ISBRH aceitam `IBlockAccess`; TESR lê `TileEntity.worldObj`, um `World` concreto. São necessárias as duas visões |
| Y negativo | `World` devolve ar fora de 0–255; as coordenadas locais são negativas com frequência |
| Camadas | Dois passes (`canRenderInPass` 0 e 1) em vez de solid/cutout/translucent |
| Malha | Sem `BakedModel`: `Tessellator` + `RenderBlocks`. GTNHLib traz `TessellatorManager` com captura para quads, buffer ou VBO, além de `VertexBuffer`, VAO e `ShaderProgram` |
| Luz por vértice | O brilho do lightmap é gravado na malha; a contraption se move, então a luz do mundo precisa ser aplicada depois, por shader ou reconstrução |
| Sombra de face | Gravada na cor do vértice conforme a normal **antes** da rotação; em bearing a face girada fica com sombra errada se não for recalculada |
| Instanciamento | Não há Flywheel; atores precisam de matriz por quadro ou shader próprio |
| TESR de mods | Podem usar estado GL global, coordenadas do mundo ou `RenderManager`; a falha isolada por BE é mais importante que no original |
| Angelica | Substitui o renderizador de chunks e altera o estado GL; o suporte a shaders de terceiros para geometria própria não foi verificado |

Blocos cuja malha depende da TE ou do vizinho (CTM, tubos, cabos de mods) leem o `IBlockAccess` virtual; quem faz *cast* para `World` falha ou lê o mundo errado.

### 2.18 Schematics — arquivo e item

**Diretórios** (`foundation/utility/CreatePaths`): `schematics/` no cliente e `schematics/uploaded/<jogador>/` no servidor. Só `.nbt` comprimido com gzip (assinatura `1F 8B`), com checagem de travessia de diretório e limite de leitura 0x20000000.

**`SchematicItem`** guarda em componentes: arquivo, dono, posicionado, âncora, rotação, espelho, limites e hash. No 1.7.10 viram NBT do item. `SchematicInstances` mantém o mundo carregado em cache por 5 minutos.

**Salvar** (`SchematicExport`, `client/SchematicAndQuillHandler`): seleção com alcance 10, de 1 a 100 com ctrl + roda; nome até 35 caracteres. Usa `StructureTemplate.fillFromWorld` com entidades e recorta a cola na área. No modo imediato (`packet/InstantSchematicPacket`), o servidor **refaz a captura a partir do próprio mundo**; exige a quill na mão, mas não limita o tamanho.

**Upload** (`client/ClientSchematicLoader`, `ServerSchematicLoader`, `packet/SchematicUploadPacket` com `BEGIN`/`WRITE`/`FINISH`):

| Parâmetro | Valor |
|---|---|
| Intervalo entre pacotes | 10 ticks |
| `maxSchematicPacketSize` | 1024 bytes (256–32767) |
| `maxTotalSchematicSize` | 256 KB (código multiplica por 1000) |
| `maxSchematics` por jogador | 10; apaga o mais antigo |
| `schematicIdleTimeout` | 600 ticks |

**Mesa** (`table`): slot 0 recebe schematic vazio, slot 1 entrega. A tela (`SchematicTableScreen`) tem lista rolável, confirmar, abrir pasta e atualizar; o progresso persegue o valor real em 0,5 por tick.

### 2.19 Schematics — posicionamento no cliente

`client/SchematicHandler` prepara três desenhos (normal e dois espelhados) e sincroniza com atraso de 10 ticks. Ferramentas: `MOVE`, `MOVE_Y`, `DEPLOY`, `ROTATE`, `FLIP`, `PRINT` (só criativo). Animação com perseguição exponencial 0,45; alcance de mira 70–75. Quando X e Z têm paridades diferentes, a rotação compensa 0,5. Dois espelhos equivalem a 180°. No `PRINT`, o cliente envia o item inteiro e o servidor sanitiza o NBT de quem não é operador.

O mundo do schematic é `SchematicLevel` (Ponder/Catnip): blocos relativos à âncora, terra abaixo do limite fora do modo de desenho, brilho 15, bioma planície e lista de entidades. O mesmo requisito de mundo falso de 2.17 reaparece aqui, também no **servidor**, porque a impressora e a lista de materiais o usam.

### 2.20 Impressora e canhão

**`SchematicPrinter`**: estágios `BLOCKS`, `DEFERRED_BLOCKS` (gantry carriage, braço mecânico, frágeis) e `ENTITIES`. Varredura em X, depois Z, depois Y. Pula estado igual, salvo BE mesclável, e recusa bloco inquebrável. NBT `CurrentPos`, `Anchor`, `EntityProgress`, `PrintStage`, `DeferredBlocks`. `markAllEntityRequirements` **encerra** no primeiro requisito vazio ou inválido, então a lista de materiais pode omitir entidades; peculiaridade canônica.

**`cannon/SchematicannonBlockEntity`**:

| Regra | Valor |
|---|---|
| Distância máxima da âncora | 256 |
| Revisão dos vizinhos | 100 ticks |
| Posições puladas por tick | 1000 |
| `schematicannonDelay` | 10 ticks |
| `schematicannonShotsPerGunpowder` | 400 |
| Zona proibida em torno do canhão | 2 blocos |
| Tempo de voo | max(10, 4·raiz(distância)) ticks |
| Impressão da lista | 0,05 por tick |

- Slots: 0 schematic, 1 saída, 2 livro ou prancheta, 3 lista pronta, 4 pólvora.
- Substituição: 0 não substituir, 1 sólido só troca por bloco cheio, 2 qualquer bloco substitui (padrão), 3 até o ar do schematic apaga o que existe. A decisão usa "condutor de redstone" como critério de sólido, equivalente a `isNormalCube` no 1.7.10.
- Itens vêm de até 6 inventários adjacentes; caixote criativo dá suprimento infinito.
- Belt é lançada como item único com comprimento e revestimentos.
- Estados de texto: ocioso, pronto, rodando, pausado, sem pólvora, alvo não carregado, procurando, pulando, bloco faltando, limpando, terminado e erros do schematic.
- NBT: `Inventory`, `Status`, `Progress`, `PaperProgress`, `RemainingFuel`, `State`, `AmountPlaced`, `AmountToPlace`, `MissingItem`, `Options`, `Printer`, `FlyingBlocks`, `DefaultYaw`.
- O valor inicial de "substituir BEs" é falso, mas o padrão sugerido no item é (2, verdadeiro, falso).
- Desenho: parábola de altura distância·0,6 + diferença de Y, escala 0,3, recuo nos 10 ticks finais.
- Tela: reproduzir, pausar, parar, quatro modos, pular faltantes e proteger BEs.

**`requirement/ItemRequirement`**: consome ou gasta durabilidade, com opção de NBT estrito. Laje dupla 2, neve por camadas, terra arada → terra, planta alta 2. Entidades: só moldura e suporte de armadura; as demais são inválidas. `MaterialChecklist` escreve 5 entradas por página de livro ou 7 na prancheta.

**Segurança de NBT**: a BE recebe o NBT completo só com a tag `safe_nbt`; senão, `SafeNbtWriter` ou `PartialSafeNBT.writeSafe`; senão, nada. `NBTProcessors` (Catnip) remove eventos de clique e BEs restritas a operador. **É a barreira contra duplicação** e precisa cobrir todos os mods do pack.

### 2.21 Formato de schematic: comparação

| | `StructureTemplate` (Create) | `.schematic` clássico (MCEdit) | `NBTStructure` (Et Futurum Requiem 2.7.6) |
|---|---|---|---|
| Compressão | gzip | gzip | recurso do jar |
| Tamanho | `size:[x,y,z]` | `Width`, `Height`, `Length` (short) | `size` |
| Blocos | `palette:[{Name, Properties}]` + `blocks:[{pos, state, nbt}]` | `Blocks`, `Data`, `AddBlocks` em bytes | lê `palette`/`palettes` e `blocks` |
| Identidade | nome + propriedades | ID numérico, depende do mundo | nome + propriedades → bloco + meta |
| BE | `nbt` por bloco | `TileEntities` com x/y/z | por gancho |
| Entidades | `pos` double, `blockPos` int, `nbt` | `Entities` | por gancho |
| Versão | `DataVersion` | não tem | não verificado |
| Escreve | sim | — | não foi vista escrita |

Constatações:

- O vanilla 1.7.10 **não tem** `StructureTemplate`; estruturas são código.
- `.schematic` limita IDs a 12 bits. O EndlessIDs 1.7.4 usa **24 bits de ID e 16 de metadado** (`constants/ExtendedConstants`), portanto o formato clássico não representa o pack. (Descrição do formato: conhecimento geral.)
- No Et Futurum, `core/utils/structurenbt/NBTStructure` lê o formato moderno, gira nas quatro direções e delega a `BlockStateConverter.getMetaFromState`. É precedente útil de leitura, mas sua conversão cobre os blocos das estruturas do mod; o alcance completo não foi verificado.
- Dimensional Doors tem implementação própria de `.schematic`. Não encontrei Schematica, WorldEdit nem StructureLib no pack.
- O nome pode ser igual ao do original (`palette`, `blocks`, `entities`, `size`), mas `Name`/`Properties` precisam de tradução nos dois sentidos. **Um `.nbt` criado no Create moderno só abre com um mapa de nomes e propriedades**, e blocos sem equivalente viram ar ou faltantes.
- NBT de BE moderna (componentes, IDs de item em texto, contagem em `count`) não é compatível com `ItemStack.loadItemStackFromNBT`; schematics externos precisam de conversão também aqui.

### 2.22 Configurações

`infrastructure/config/CKinetics`: `maxBlocksMoved` 2048, `maxChassisRange` 16, `maxPistonPoles` 64, `maxRopeLength` 384, `maxCartCouplingLength` 32, `rollerFillDepth` 12, `survivalContraptionPickup` true, `moveItemsToStorage` true, `harvestPartiallyGrown` false, `harvesterReplants` true, `minecartContraptionInContainers` false, `stabiliseStableContraptions` false, `syncPlayerPickupHitboxWithContraptionHitbox` false, `noDropWhenContraptionReplaceBlocks` false, `minimumWindmillSails` 8, `windmillSailsPerRPM` 8, mais as quatro de movimento (2.1). `CSchematics`: valores de 2.18 e 2.20 e `creativePrintIncludesAir` false. `CLogistics`: `psiTimeout` 60, `seatHostileMobs` true.

---

## 3. Dependências modernas

| Recurso | Onde é usado | Equivalente no 1.7.10 |
|---|---|---|
| `BlockState` imutável e comparável por identidade | tudo | Não existe. ID + meta; GTNHLib `blockstate/core/BlockState` é fachada mutável e reciclável, sem identidade |
| Muitas propriedades por bloco | pistão 36, assembler 40, contato 48, chassis 48 estados | Meta vanilla de 4 bits; EndlessIDs do pack dá 16 bits |
| `VoxelShape` | colisão, contorno, "vazio" | `addCollisionBoxesToList`, `getCollisionBoundingBoxFromPool` |
| `StructureBlockInfo`, `StructureTemplate` | captura, schematics | Não existe |
| `rotate`/`mirror` de estado | `StructureTransform`, schematics | Não existe; `rotateBlock` no mundo; `TransformableProperty` do GTNHLib |
| `updateShape` | desmontagem | Não existe; `onNeighborBlockChange` age no mundo |
| `Level` extensível | mundos virtuais | `World` exige `ISaveHandler`, provider e chunks; `IBlockAccess` cobre só parte |
| Vários passageiros | assentos | Não existe |
| `SynchedEntityData` com tipos próprios | entidades | `DataWatcher`, tipos fixos |
| `IEntityWithComplexSpawn` | spawn | `IEntityAdditionalSpawnData` |
| Anexos (`AttachmentType`) | carrinhos | `IExtendedEntityProperties` |
| Capabilities de item e fluido | armazenamento | `IInventory`, `ISidedInventory`, `IFluidHandler` |
| `Codec`, `StreamCodec` | armazenamento, pacotes | Não existe; NBT e `ByteBuf` manuais |
| Data components | schematic, contraption em item | NBT do item |
| Tags de bloco | regras de movimento | Não existe; listas próprias |
| `BakedModel`, `RenderType` | malhas | `RenderBlocks`, ISBRH, `ModelISBRH` do GTNHLib |
| Flywheel | contraption, atores | Não existe |
| Motor de luz isolável | mundo virtual | Não existe; luz está no chunk |
| Alagamento | captura e devolução | NeoStates: `isWaterlogged`, `setWaterlogged`; mundo virtual precisaria implementar `WaterView` |
| Altura negativa | coordenadas locais, polia | 0–255 |
| Mão secundária | super cola, interações | Não existe |
| `Entity.maxUpStep`, multiplicador de quique, atrito por estado | colisão | `stepHeight`; `slipperiness`; quique por `onFallenUpon`/`onLanded` |
| Access transformers e mixins | anti-voo, `move`, câmera | AT do FML e UniMixins |

---

## 4. Armadilhas de fidelidade

1. **Ordem de remoção e devolução** (frágeis primeiro ao tirar, por último ao pôr). Invertida, tochas, trilhos e portas dropam.
2. **`breakBlock` no 1.7.10 derruba o inventário.** Retirar um baú do mundo exige impedir isso em blocos de qualquer mod; sem isso, há duplicação.
3. **Mudança de meta e TE**: trocar o bloco recria a TE, e o vanilla pode reescrever a meta em `onBlockPlaced`/`onBlockAdded`; meta e NBT precisam ser aplicados depois, com x/y/z corrigidos.
4. **Sem os nove eixos de aresta** no SAT: acrescentá-los "por correção" muda o comportamento em quinas.
5. **Normal só pelos eixos da contraption**, fator 129/128 e folga 1E-4: parecem ruído, mas evitam o jogador preso entre blocos.
6. **Ordem das caixas** afeta o resultado; o mapa de blocos deve ter iteração estável e igual nos dois lados.
7. **Jogador simulado no cliente**, com servidor confiando no pacote. Simular no servidor causa puxões; é também brecha para trapaça, igual à original.
8. **Anti-voo**: sem zerar o contador, o servidor expulsa quem fica parado sobre uma contraption.
9. **Caixas via `setBlockBounds`** são estado global do bloco e o cliente integrado compartilha a instância entre threads.
10. **Contraption grande demais chega vazia ao cliente** sem erro visível; os limites do 1.7.10 são outros.
11. **`maxRopeLength` 384** supera a altura 256: o valor pode ser mantido, mas nunca será atingido.
12. **Elevador sem colisão** e **portões com interação de alçapão** são canônicos.
13. **Quirks canônicos a decidir conscientemente**: `collectGlueFromInventory`, `markAllEntityRequirements`, `return` em `forEachLoadedCoupling`, `NeedsContraption` sem escrita, padrão divergente de "substituir BEs".
14. **IDs numéricos** não podem ir para NBT de contraption nem de schematic.
15. **`updateShape` ausente**: cercas, vidros e redstone calculam conexão ao vivo no 1.7.10, o que simplifica; já escadas de canto e baús duplos dependem do vizinho no momento da colocação.
16. **Portas e camas** ocupam dois blocos com metas complementares; a rotação precisa tratar as metades juntas.
17. **Blocos com TE que se registram em redes** (AE2, IndustrialCraft, cabos): a remoção precisa disparar o ciclo de invalidação normal.
18. **ForgeMultipart e microblocos**: uma TE guarda várias peças; rotação e caixas dependem do mod. Precisam de regra ou de `UNMOVABLE`.
19. **Sombra e luz gravadas** na malha ficam erradas quando a contraption gira.
20. **O schematic dá itens de graça** se o filtro de NBT for permissivo com TEs de mods.

---

## 5. Acoplamentos com outras áreas

- **Trens**: `CarriageContraption`, `CarriageContraptionEntity`, bogeys, controles, `TrackPaverV2` do roller, dano de colisão, portais.
- **Cinética**: bearings, pistão, polia e gantry são BEs cinéticas; `SequencedGearshift` fornece limites de ângulo e deslocamento; moinho gera energia.
- **Logística**: vault, funil, filtros, embalagens, painel de fábrica, links de redstone.
- **Fluidos**: tanques montados, interface portátil de fluido, mangueira.
- **Processamento**: serra, bacia, queimador, deployer (jogador falso compartilhado).
- **Fundação**: `SmartBlockEntity`, comportamentos, `ScrollValueBehaviour`, `SafeNbtWriter`, `IMergeableBE`, `IMultiBlockEntityContainer`.
- **Renderização**: Flywheel, `SuperByteBuffer`, `PartialModel`, contornos do Catnip.
- **Ponder**: usa `SchematicLevel` e lê as cenas no formato `StructureTemplate`; o mesmo leitor atende às duas áreas.
- **Exibição**: nome de andar, relógio e progresso do canhão são fontes do display link.
- **NeoStates**: alagamento na captura, devolução e mundo virtual.

---

## 6. Complexidade relativa

| Sistema | Grau | Motivo |
|---|---|---|
| Colisão entidade × contraption | Muito alta | A matemática é portátil; obter caixas, integrar com `moveEntity`, cliente autoritativo e anti-voo não é |
| Mundo virtual e renderização | Muito alta | Sem Flywheel, sem `BakedModel`, `World` concreto, TESRs de mods, Angelica |
| Captura e devolução de blocos de mods | Muito alta | `breakBlock`, TE, rotação de meta e redes, bloco a bloco |
| Entidades e vários passageiros | Alta | Conceito ausente no motor |
| Rotação de blocos | Alta | Sem `rotate`/`mirror`; exige registro por bloco |
| Schematic: formato e tradução | Alta | Nomes, propriedades e NBT nos dois sentidos |
| Canhão e impressora | Alta | Muitos estados e requisito de item por bloco |
| Roller | Alta | Três modos e perfil de trilho |
| Elevador | Alta | Coluna, contatos, sincronização e telas |
| Armazenamento montado | Média-alta | Sem capability; menus e sincronização |
| Acoplamento de carrinhos | Média-alta | Física sobre trilho antigo |
| Montagem (busca) | Média | Algoritmo direto; o volume está nas regras por bloco |
| Bearings, pistão, polia, gantry | Média | Regras claras sobre a base comum |
| Colisão com terreno | Média | Por bloco, sem SAT |
| Drill, serra, colhedor, arado | Média | Dependem de metas de cultura e jogador falso |
| Upload de schematic | Média-baixa | Protocolo pequeno; atenção à segurança |
| Chassis, sticker, cola | Média-baixa | Lógica curta; mão secundária ausente |
| Mesa de schematic, quill | Baixa | Interface e um formato já definido |

---

## 7. O que não foi lido ou verificado

- **Nada foi executado**: nem Create, nem o pack, nem testes. Tudo vem de leitura de fonte e `javap`.
- **Minecraft 1.7.10**: comportamento citado de conhecimento geral; não conferi fonte nem jar vanilla.
- **Limites de pacote** do FML 1.7.10 e do Hodgepodge: não verificados.
- **EndlessIDs**: as larguras vêm das constantes; a compatibilidade da meta de 16 bits com `RenderBlocks`, Angelica e outros mods não foi verificada, nem se o servidor também o carrega.
- **Et Futurum**: vi assinaturas e textos constantes, não a lógica dos conversores.
- **Angelica**: não analisei threads, shaders nem estado GL.
- **Leitura parcial**: finais de `foundation/collision/Matrix3d` e `OrientedBB`; `SchematicannonScreen` depois do painel de opções; `ToolSelectionScreen`; `ChassisRangeDisplay`; visuais de gantry e bearing; renderizador de controles de contraption.
- **Fora do recorte**: `api/behaviour/spouting` e `api/behaviour/display`; trens, salvo pontos de contato.
- **Interações com mods do pack** (AE2, IndustrialCraft, ForgeMultipart): citadas como risco; não inspecionadas.
