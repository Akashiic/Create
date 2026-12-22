# 07 - Renderização, GUI, Ponder, rede e fundação

Fontes: Create 6.0.11 (MC 1.21.1), Flywheel 1.0.7, Ponder 1.0.92 com Catnip e bytecode dos mods do pack. Caminhos sem prefixo são relativos a `com/simibubi/create`; `fw:` indica `dev/engine_room/flywheel`; `cat:` e `pon:` indicam `net/createmod/catnip` e `net/createmod/ponder`. Este documento descreve o que existe e o que falta no alvo; não propõe cronograma.

Marcação usada: **[bytecode]** significa conferido com `javap` no jar do pack; **[srg]** significa que a classe existe no mapeamento 1.7.10; **não verificado** significa exatamente isso.

---

## 1. Visão geral e mapa das classes

### 1.1 Achados que condicionam todo o resto

1. **Licença dos assets.** `LICENSE.md` do Create declara que tudo em `src/main/resources/assets/` é *All Rights Reserved*; o restante é MIT. Isso inclui os 1294 PNGs, 39 OBJs, 38 OGGs, 838 JSONs e as traduções de `main`. Os 2625 JSONs de `src/generated/resources` ficam fora desse diretório. Flywheel e Ponder são MIT. Distribuir o port com os assets originais é uma decisão que depende de permissão ou de um esquema em que o usuário forneça o jar original; o código não resolve isso.
2. **O alvo já tem mais do que a 1.7.10 vanilla.** O GTNHLib lê modelos JSON e blockstates `variants`/`multipart`, e a Angelica expõe uma API pública de malhas em cache com instancing para TESR. Ambos estão detalhados na seção 2.15.
3. **O contexto OpenGL pode ser core.** A Angelica usa `glProfile=AUTO`, descrito na própria config como "probes Core first" (`angelica-modules.cfg`), e emula o pipeline fixo com shaders `#version 330 core` **[bytecode]**. Código que chama OpenGL fora do que ela intercepta pode falhar ou corromper o estado que ela mantém em cache.
4. **O Flywheel se desliga com shader pack ativo**, tanto no backend de instancing quanto no indirect. O caminho com `BlockEntityRenderer` precisa estar completo no original e também precisará estar no port.
5. **O Ponder depende dos sistemas reais.** Uma cena é um mundo virtual com os block entities verdadeiros sendo tickados. Só é possível validar cenas quando o conteúdo que elas mostram existe.

### 1.2 Mapa das classes principais

| Sistema | Classes centrais | Tamanho (arquivos / linhas) |
|---|---|---|
| Backend de renderização | `fw:backend/Backends`, `engine/instancing/*`, `engine/indirect/*`, `engine/LightStorage`, `engine/embed/EmbeddedEnvironment` | 161 arquivos em `common/src/backend` |
| Render do Create | `foundation/render/{AllInstanceTypes,SpecialModels,RenderTypes,BlockEntityRenderHelper}` | 8 / 819 |
| Modelos | `foundation/model/{ModelSwapper,BakedModelHelper,BakedModelWrapperWithData}` | 4 / 330 |
| Bloco e texturas conectadas | `foundation/block/connected/*`, `foundation/block/render/*`, `foundation/block/IBE` | 26 / 1927 |
| Block entity | `foundation/blockEntity/{SmartBlockEntity,behaviour/**}` | 45 / 4675 |
| GUI | `foundation/gui/**`, `infrastructure/gui`, `cat:gui/**` | 21 / 2190; 2 / 383 |
| Rede | `AllPackets`, `foundation/networking`, `cat:net` | 262 linhas; 4 / 163 |
| Mixins | `foundation/mixin/**` | 66 / 2174 |
| Eventos | `foundation/events` | 3 / 850 |
| Partículas, som | `foundation/particle`, `foundation/sound`, `AllSoundEvents` | 4 / 273; 4 / 353; 771 linhas |
| Mundo virtual | `foundation/virtualWorld/VirtualRenderWorld`, `cat:levelWrappers` | 5 / 912; 11 arquivos |
| Ponder (motor) | `pon:foundation/**`, `pon:api/**` | cerca de 130 arquivos |
| Ponder (conteúdo) | `infrastructure/ponder/**` | 54 / 25711 |
| Integrações | `compat/**` | jei 47 / 4176; computercraft 39 / 3248; trainmap 10 / 1959 |
| Tabelas | `AllPartialModels` 335, `AllShapes` 431, `AllSpriteShifts` 166, `AllKeys` 131, `AllParticleTypes` 91 | linhas |

---

## 2. Sistemas

### 2.1 Flywheel: backends e requisitos

**Conteúdo.** O Flywheel mantém, para cada mundo cliente, um conjunto de *visuals* (objetos que possuem instâncias de modelos na GPU) para block entities, entidades e efeitos. O `VisualizationManagerImpl` cria e destrói visuals conforme os objetos entram e saem do mundo.

**Backends** (`fw:backend/Backends`):

| Backend | Prioridade | Exigência | Desliga com shader pack |
|---|---|---|---|
| INSTANCING | 500 | OpenGL 3.3, ou `GL_ARB_shader_bit_encoding` | sim |
| INDIRECT | 1000 (1 em Intel) | OpenGL 4.6, ou o conjunto de extensões ARB de compute, DSA, multi-bind, multi-draw indirect, draw parameters e SSBO | sim |
| OFF | - | nenhuma | usa os `BlockEntityRenderer` |

GLSL mínimo 150, escolhendo a maior versão que compila. Depende da LWJGL 3 (`GL.getCapabilities`, `MemoryStack`, `MemoryUtil`).

**Instancing.** Os dados de instância ficam em um VBO lido como *texture buffer*, com stride alinhado a 16 bytes. Há um único VAO e um pool global de malhas com índices inteiros. O desenho usa chamadas instanciadas com *base vertex*. O buffer cresce para o maior valor entre capacidade + 16 strides e capacidade x 1,6. Os draws são ordenados por *bias* do material, índice da malha e material.

**Indirect.** Um compute shader faz o descarte por instância contra o frustum e contra uma pirâmide de profundidade R32F; outro monta os comandos; o desenho é multi-draw indirect.

**Precisão.** Quando a câmera se afasta mais de 256 blocos da origem de renderização, todas as posições são recriadas em torno da nova origem.

**Execução.** Planos de tick e de frame rodam em threads (`FlwTaskExecutor`), com `clamp(max(n/3, n-6), 1, 10)` trabalhadores. O `BandedPrimeLimiter` reduz a taxa de atualização de visuals distantes, com faixa = distância² / 2048 e divisores 1, 2, 3, 5, 7, 11, 13, 17, 19, 23, 29 e 31.

**Configs:** `backend` DEFAULT, `limitUpdates` true, `workerThreads` -1, `lightSmoothness` SMOOTH. A enum `LightSmoothness` tem FLAT, TRI_LINEAR, SMOOTH e SMOOTH_INNER_FACE_CORRECTED.

**Persistência e rede:** nenhuma.

### 2.2 Flywheel: materiais, shaders e luz

**Material** (`fw:lib/material`): blur, mipmap, descarte de faces traseiras, deslocamento de polígono, teste de profundidade, transparência, máscara de escrita, overlay, luz, modo de iluminação cardinal e oclusão ambiente. O recorte por alfa tem OFF, EPSILON, ONE_TENTH e HALF. A névoa tem NONE, LINEAR e LINEAR_FADE.

**Shaders.** São montados em Java a partir de componentes: o layout da instância, o backend, os *uber shaders* de névoa e recorte. Blocos uniformes: frame, névoa, opções, jogador e nível.

**Transparência independente de ordem.** A técnica usa coeficientes de wavelet em um array RGBA16F de 4 camadas, com limites de profundidade em RG32F, três passes e composição, mais ruído azul com fator 0,07. Os materiais translúcidos de bloco e de tripwire usam esse modo.

**Luz.** `LightStorage` envia seções de 18x18x18 (a seção mais uma borda) com 5832 bytes de luz, 1 byte por bloco, e um bitmap de blocos sólidos. O shader interpola a luz e calcula a oclusão ambiente. A iluminação direcional pondera os eixos com 0,6 em X, 0,5/1,0 em Y e 0,8 em Z; no Nether os pesos são 0,6, 0,9 e 0,8.

**Embeddings.** `EmbeddedEnvironment` compõe hierarquicamente uma matriz de pose e uma de normais. É a base de renderização das contraptions: os blocos internos são instâncias comuns dentro de um ambiente que se move.

**Rachadura.** Instâncias de blocos em quebra são redesenhadas com a textura de quebra projetada pela face dominante da normal.

### 2.3 Tipos de instância e render do Create

`foundation/render/AllInstanceTypes`:

| Tipo | Dados próprios | Efeito na GPU |
|---|---|---|
| ROTATING | posição, eixo, velocidade, offset, rotação de base | ângulo em graus = offset + segundos de render x velocidade |
| SCROLLING | velocidade, offset, diferença e escala de UV | deslocamento de V repetido na faixa do sprite |
| SCROLLING_TRANSFORMED | idem, com matriz | usado nas correias de bogey |
| FLUID | progresso, escala e base de V | altura e V da coluna de fluido proporcionais ao progresso |

O ponto crítico é que ROTATING **não exige trabalho de CPU por frame**: o servidor informa a velocidade e a GPU anima. Uma base grande do Create tem milhares de eixos e engrenagens girando.

- `SpecialModels` guarda variações de luz plana e suave de partial models.
- `RenderTypes` define camadas de bloco com luz de entidade, camadas aditivas, itens brilhantes (com o único core shader próprio do Create), a corrente do chain conveyor e o mapa de trens.
- `BlockEntityRenderHelper` desenha block entities dentro de contraptions. Pula os que têm visual, usa a luz do mundo real e marca os que lançam exceção para não tentar de novo; `explainRenderErrors` (padrão false) controla o detalhamento do log.
- `PlayerSkyhookRenderer` posiciona o jogador pendurado no chain conveyor.
- `foundation/block/render`: `MultiPosDestructionHandler` faz blocos de várias posições racharem juntos; `ReducedDestroyEffects` diminui partículas de blocos com muitas caixas.

### 2.4 Partial models e modelos trocados

`AllPartialModels` contém **225 chamadas de carga** (217 em `block/` e 8 em `entity/`). O inventário do projeto registrou 172; a diferença vem do método de contagem, e o número a usar é o de chamadas. Além das constantes há mapas gerados: anexos de cano (componente x 6 direções), setas e linhas do factory panel, tampas de toolbox (16 cores), válvulas tingidas, portas dobráveis, eixos do gantry e pacotes por estilo.

Um partial model é uma peça de bloco que **não pertence a nenhum blockstate**: é carregada à parte, assada uma vez e desenhada com transformação arbitrária. O 1.7.10 não tem esse conceito.

`ModelSwapper` substitui modelos assados de blocos e itens. Em cima dele ficam as texturas conectadas, os copycats e os itens com renderizador próprio. `BakedModelWrapperWithData` encadeia `ModelData`, ou seja, dados do block entity que chegam ao modelo durante a montagem do chunk. `BakedModelHelper` recorta e move quads, e os copycats dependem disso.

### 2.5 Texturas conectadas

**Tipos** (`foundation/block/connected/AllCTTypes`) e lado da folha em tiles:

| Tipo | Folha | Critério |
|---|---|---|
| HORIZONTAL, HORIZONTAL_KRYPPERS | 2 | vizinhos à esquerda e à direita |
| VERTICAL | 2 | vizinhos acima e abaixo |
| CROSS | 4 | quatro vizinhos ortogonais |
| RECTANGLE | 4 | coluna por esquerda/direita, linha por cima/baixo |
| ROOF, ROOF_STAIR | 4 | inclinação do telhado |
| OMNIDIRECTIONAL | 8 | oito vizinhos |

**Algoritmo.** Para cada face, o behaviour do bloco decide o tipo e consulta os vizinhos no plano da face. Uma diagonal só conta se os dois ortogonais adjacentes também conectam. O índice resultante remapeia o UV do quad dentro da folha, e **somente se o sprite do quad for o sprite original registrado**. Blocos na frente da face podem bloquear a conexão. A consulta usa a aparência do vizinho, o que permite conectar através de copycats e fachadas.

**Valores.** `AllSpriteShifts` registra casings, chassis, fluid tank, vault (pequeno, médio, grande), andaimes, janelas de 11 madeiras, telhas de cobre por estado de oxidação e as faixas de rolagem de correias em 16 cores, com versões normal, deslocada e diagonal.

**No alvo.** A Angelica traz o CTM do MCPatcher (mixins em `mcpatcherforge/ctm` **[bytecode]**), configurado por resource pack. Ele não oferece as regras por block entity do Create (vault, tank, chassis com cola), portanto serve no máximo a blocos decorativos.

### 2.6 SmartBlockEntity e behaviours

**Ciclo de vida** (`foundation/blockEntity/SmartBlockEntity`). O construtor chama `addBehaviours()` **antes de os campos da subclasse serem inicializados**. O primeiro tick executa `initialize()` e um lazy tick. A taxa padrão do lazy tick é 10, mas o contador é comparado e depois decrementado, então **o período real é 11 ticks**; o mesmo vale para qualquer taxa N, que resulta em N+1.

**Persistência.** `write` e `read` recebem uma flag que indica pacote para o cliente. `writeSafe` serve a schematics e grava só os behaviours declarados seguros. A remoção distingue descarregamento de chunk de destruição real; `destroy()` ocorre apenas na segunda.

**Sincronização.** `sendData()` envia o NBT de cliente completo; `notifyUpdate()` também marca o chunk como sujo. A distância de uso do jogador é 8 blocos.

**Behaviours principais:**

| Behaviour | NBT | Valores canônicos |
|---|---|---|
| Filtering | `Filter`, `FilterAmount`, `UpTo` | marcos a cada 16; linhas "até" e "exatamente" |
| SidedFiltering | `Filters` com `Side` | um filtro por face |
| ScrollValue | `ScrollValue` | marcos a cada 10; opção por enum a cada 1 |
| SmartFluidTank | `<nome>Tanks` com `TankContent`, `Level` | sincroniza a cada 8 ticks; nível persegue a 0,25 exponencial |
| Deferral | `NeedsUpdate` | adia trabalho para o próximo tick |
| AnimatedContainer | `OpenCount` | recontagem em raio 8 |
| CapManipulation | - | reprocura o alvo a cada 64 ticks de jogo |
| EdgeInteraction | - | margem de 10/16 na borda |

`ComparatorUtil` devolve 0 se vazio e, para fração f > 0, `floor(14f + 1)` limitado a 15.

**No alvo.** O 1.7.10 usa `updateEntity` e `getDescriptionPacket`, com `invalidate` e `onChunkUnload` separados. Isso é suficiente para a distinção entre descarregar e destruir, desde que a destruição real seja ligada a `breakBlock`.

### 2.7 Value boxes e tela de valores

**Fluxo.** O jogador mira na caixa projetada sobre a face. Um clique curto aplica a interação simples, como colocar um item no filtro. Segurar o botão de uso por **5 ticks** abre a `ValueSettingsScreen`; soltar confirma. Ctrl aplica em massa e shift anda só pelos marcos.

**Restrições.** Não funciona para espectadores, jogadores agachados ou em modo aventura. FakePlayers vão direto para a interação curta. O clipboard é ignorado pelo handler.

**Geometria.** A caixa tem escala 0,5 e o acerto exige distância menor que metade da escala; a versão dupla usa escala / 3,5. O texto usa 1/64 de bloco por pixel.

**Tela.** Cada linha tem 11 px, cada marco 4 px (8 com ícones), e a escala é 2, ou 1 quando o máximo passa de 128. O cursor é movido por GLFW ao rolar. O som é `SCROLL_VALUE` com volume 0,25 e tom entre 1,15 e 1,5.

**Rede.** `ValueSettingsPacket` leva posição, linha, valor, mão, resultado do raio, lado e ctrl; o servidor valida como os demais pacotes de configuração (alcance 20).

### 2.8 Catnip: utilitários visuais

**SuperByteBuffer** (`cat:render/ShadeSeparatingSuperByteBuffer`). É uma malha imutável que o caminho sem Flywheel redesenha na CPU, aplicando matriz, cor, overlay, luz e deslocamento de UV em cada vértice. Separa trechos com e sem sombreamento. O difuso é `min(1, (l0 + l1) x 0,6 + 0,4)` e **não é aplicado quando há shader pack**. O modo de luz do mundo amostra a luz em cada vértice, recuado a 15/16 em direção ao centro, e fica com o maior valor. O estado é zerado após cada desenho, então toda chamada precisa reaplicar as transformações.

`SuperByteBufferCache` divide a memória em compartimentos, alguns com expiração por tempo sem acesso. `CachedBuffers` oferece bloco, partial e partial orientado.

**Outliner** (`cat:outliner`). Cada contorno tem uma chave e precisa ser renovado todo tick; sem renovação, desaparece em **8 ticks** com alfa ao cubo, e deixa de ser desenhado abaixo de 1/8. Há linha, linha perseguidora, caixa, caixa perseguidora, agrupamento de blocos e item. As linhas são **cuboides com espessura em blocos**, não `GL_LINES`.

**GhostBlocks.** Bloco fantasma com escala 0,85 e alfa pulsante em período de 2500 ms, variando entre 0,35 e 0,75 antes do fator 0,75.

**LerpedFloat.** Valor com valor anterior e função de perseguição (linear, exponencial ou nenhuma). Grava `Speed`, `Target`, `Value` e, na primeira sincronização, `Force`. O cliente só salta para o valor recebido se `Force` estiver presente. Esse detalhe evita trancos visuais.

**AnimationTickHolder.** Contador de ticks do cliente que volta a zero em 1.728.000 e que o Ponder substitui pelo próprio relógio.

**PlacementHelper** (`cat:placement`). Auxílio de colocação com indicador na mira; config `indicatorType` TEXTURE, TRIANGLE ou NONE e escala 1,0.

**ConfigBase e telas de config.** Árvore de grupos sobre a config do NeoForge, com telas próprias (`cat:config/ui`, 11 arquivos) que incluem busca, edição e envio de valores ao servidor (`ServerboundConfigPacket`).

### 2.9 GUI

**Contêineres** (`foundation/gui/menu`). `MenuBase` guarda o objeto dono e coloca **os 36 slots do jogador antes dos slots próprios**. `GhostItemMenu` trata os slots a partir do índice 36 como fantasmas: um clique copia o item com quantidade 1 sem consumi-lo, e shift-clique preenche o primeiro slot livre. `HeldItemGhostItemMenu` bloqueia o slot do item que está sendo editado. `ClearMenuPacket` e `GhostItemSubmitPacket` completam o fluxo.

**Widgets.** `ScrollInput` altera o valor pela roda do mouse, com passo 1 ou 5 com shift, máximo **exclusivo** e alinhamento ao múltiplo de 5. O som toca no máximo uma vez por tick. `SelectionScrollInput` mostra opções no tooltip. Há ainda `IconButton`, `Indicator`, `Label` e `TooltipArea`.

**Atlas.** `AllIcons` tem 122 ícones de 16x16 em uma folha de 256x256. `AllGuiTextures` descreve recortes de folhas de GUI. Há 37 PNGs em `textures/gui`.

**Elementos 3D.** `cat:gui/element/GuiGameElement` desenha blocos, partial models e itens com rotação e iluminação customizada. As categorias do visualizador de receitas e muitas telas dependem dele.

**Efeitos.** `UIRenderHelper` usa um framebuffer próprio para transições entre telas (`NavigatableSimiScreen`) e stencil para textos e ícones com gradiente.

**Menu.** `CreateMainMenuScreen` e `OpenCreateMenuButton` adicionam o botão do Create aos menus principal e de pausa, com posição configurável (linhas 2 e 3, deslocamento -4).

**HUD.** São nove camadas: ar restante, HUD do trem, configuração de valores, colocação de trilho, óculos, blueprint, linked controller, schematic e toolbox. Os óculos têm deslocamento padrão 20, 0 e cores configuráveis.

**ModularUI2 no alvo [bytecode].** Cobre painéis, slots, valores sincronizados, menus suspensos, stencil, viewport com transformações, integração com NEI e um visualizador de estruturas (`utils/fakeworld`, `SchemaWidget`). Não cobre o visual pixel a pixel do Create, a tela de valores por segurar botão nem as transições. É útil como infraestrutura, e a fidelidade visual exige desenhar os fundos e widgets do Create.

### 2.10 Rede

`AllPackets` tem **114 entradas: 66 do cliente para o servidor e 48 do servidor para o cliente**. Cada uma tem codec próprio e registro versionado pelo Catnip.

**Validação.** `BlockEntityConfigurationPacket` recusa espectador, modo aventura e chunk não carregado, e exige distância até 20. Exceções:

| Pacote | Alcance |
|---|---|
| Trilho curvo (destruir, selecionar) | comprimento máximo de colocação + 16 |
| Conexão de factory panel | 40 |
| Conexão de chain conveyor e interação com pacote | comprimento máximo + 16 |
| Andar no chain conveyor | comprimento máximo x 2 |
| Pedido de estoque logístico | 4096 |

**Grupos por área:** schematics, contraptions, trens e grafo de trilhos, logística e factory panel, toolbox, linked controller, braço mecânico e ejector, elevador, valores e clipboard, efeitos visuais (feixe, cola, splash, wifi, pulso de alma).

**Riscos no alvo.** O `SimpleNetworkWrapper` executa o handler na thread do Netty; o original executa na thread principal, então cada handler precisa ser reenfileirado. O tamanho máximo é uma preocupação real para grafo de trilhos, contraption e resposta de estoque. O pack traz `PacketUnlimiter-1.7.10-1.1.jar`; o efeito dele e a conveniência de depender dele não foram avaliados. Itens com NBT são enviados pelo `ByteBufUtils` do FML.

### 2.11 Mixins do Create

`create.mixins.json` declara **44 mixins comuns e 21 de cliente**. A coluna "alvo no 1.7.10" foi conferida no mapeamento para as classes marcadas **[srg]**.

**Comuns com lógica (17):**

| Mixin | Propósito | Alvo no 1.7.10 |
|---|---|---|
| ArmorTrim | textura de trim no papelão | não existe (sem trims) |
| BeehiveBlock | deployer não irrita abelhas | não existe no vanilla; Et Futurum não verificado |
| BlockItem | deployer respeita bloco não substituível | `ItemBlock` [srg] |
| Block | captura drops do deployer | `Block.dropBlockAsItem`; `captureDrops` do Forge serve |
| BuiltInRegistries | registros próprios | não existe; usar registros em Java |
| CustomItemUseEffects | partículas e sons de uso | `EntityPlayer`, uso de item |
| EnchantedCountIncreaseFunction | rodas trituradoras valem looting 2 | `EnchantmentHelper` [srg] e `LivingDropsEvent` |
| Entity | imunidade a fogo; assento sem quique | `Entity` [srg] |
| Ingredient$Value | geração de dados | desnecessário |
| ItemStack | migração de clipboard antigo | desnecessário |
| LavaSwimming | botas de netherite na lava | `EntityLivingBase` [srg] |
| MapItemSavedData | marcadores de estação no mapa | `MapData` [srg] |
| Mob | alcance de ataque montado em contraption | `EntityMob` [srg]; algoritmo diferente |
| Player | furtividade e hitbox de coleta | `EntityPlayer` |
| ProjectileUtil | acerto em entidades na contraption | não existe; lógica em `EntityArrow` e `EntityThrowable` |
| SmithingMenu | trim e encantamentos do backtank | não existe; bigorna em `ContainerRepair` [srg] |
| WaterWheelFluidSpread | água não atravessa o eixo da roda | `BlockDynamicLiquid` [srg]; avaliar NeoStates |

**Acessores comuns (24):**

| Acessor | Alvo no 1.7.10 |
|---|---|
| BlockBehaviour, StateHolder, FluidInteractionRegistry, MappedRegistry | conceito não existe |
| BlockLootSubProvider, ItemModelGenerators, GameTestHelper | ferramentas de desenvolvimento, sem alvo |
| ConcretePowderBlock | sem alvo no vanilla |
| CropBlock | `BlockCrops` [srg], metadado 0 a 7 |
| DispenserBlock, ProjectileDispenseBehavior | `BlockDispenser` e `BehaviorProjectileDispense` [srg] |
| FallingBlockEntity | `EntityFallingBlock` [srg] |
| FlowingFluid | `BlockDynamicLiquid` [srg] |
| ItemFrame | `EntityItemFrame` |
| ItemStackHandler | não existe; inventário próprio |
| LivingEntity | `EntityLivingBase` [srg] |
| MinecartFurnace | `EntityMinecartFurnace` [srg] |
| MobEffectInstance | `PotionEffect` [srg]; não há efeito oculto |
| NbtAccounter | `NBTSizeTracker` [srg] |
| PotionBrewing | `PotionHelper`; receitas por bits, modelo diferente |
| ServerLevel | `WorldServer`, lista de entidades |
| ShapedRecipe | `ShapedRecipes` [srg] |
| SystemReport | `CrashReport` [srg] |
| UseOnContext | não existe |

**Datafixers (3):** `BlockPosFormatAndRenamesFix`, `ItemStackComponentizationFix` e `V1460` só migram mundos modernos. Não há o que portar.

**Cliente com lógica (9):**

| Mixin | Propósito | Alvo no 1.7.10 |
|---|---|---|
| BlockDestructionProgress, LevelRenderer | rachadura em várias posições | `DestroyBlockProgress` e `RenderGlobal` [srg]; a Angelica também altera `RenderGlobal` |
| Camera | zoom montado em trem (multiplicador 3) | `EntityRenderer` [srg] |
| EntityContraptionInteraction | passos, chão e partículas na contraption | `Entity.moveEntity` |
| GameRenderer | seleção de blocos grandes e trilhos curvos | `EntityRenderer` [srg] |
| HeavyBootsOnPlayer | andar no fundo da água | `EntityClientPlayerMP` [srg] |
| HumanoidArmorLayer | armadura com render próprio | `RenderBiped`, `RenderPlayer` [srg] |
| HumanoidModel | pose pendurada | `ModelBiped.setRotationAngles` [srg] |
| PlayerRenderer | pose de braço por item | `RenderPlayer` [srg] |

**Acessores de cliente (9):** AgeableListModel, EntityRenderDispatcher, Font, Gui, HumanoidArmorLayer, LevelRenderer, Minecraft, MouseHandler e Timer. Todos têm classe equivalente (`RenderManager`, `FontRenderer`, `GuiIngame`, `Timer`, `MouseHelper` [srg]) ou perdem o sentido.

**Xaero (3):** FullscreenMap, seu acessor e PauseScreenOverride. O pack usa JourneyMap 6.0.2 e não traz Xaero.

O `accesstransformer.cfg` do Create tem cerca de 40 entradas. Várias já são públicas ou não existem no 1.7.10; a conferência item a item não foi feita.

### 2.12 Eventos, partículas e som

**Eventos de cliente.** O tick chama cerca de 48 handlers em ordem fixa. O desenho no mundo acontece **depois das partículas**. A névoa muda com o capacete de mergulho (alcance x 6,25 na água) e com equipamento de netherite na lava (início -4, fim 20). `CommonEvents` registra as capabilities de cerca de 41 block entities, substituídas no alvo por `ISidedInventory` e `IFluidHandler`.

**Partículas.** `AllParticleTypes` tem **13 constantes** (o inventário contou 14): indicador de rotação, fluxo de ar, ar, jato de vapor, cubo, três de fluido, wifi e quatro de alma. Partículas de fluido carregam o fluido como dado. No alvo são subclasses de `EntityFX` criadas no cliente, com pacote próprio quando a origem é o servidor. As texturas de partícula (100 PNGs) precisam entrar em um atlas; o 1.7.10 só registra os atlas de blocos e itens.

**Sons.** `AllSoundEvents` tem de 67 a 69 eventos, conforme a contagem; o `sounds.json` gerado tem 79 entradas e referencia 38 arquivos e 48 eventos vanilla. Os eventos vanilla modernos precisam de equivalente no 1.7.10 ou de um arquivo próprio.

**Paisagem sonora** (`foundation/sound/SoundScapes`):

| Parâmetro | Valor |
|---|---|
| Raio | 16 blocos |
| Intervalo de atualização | 5 ticks |
| Fontes para volume cheio | 15 |
| Volume | limitado entre 0,025 e `ambientVolumeCap` (padrão 0,1), vezes atenuação por distância |
| Limites de tom | 0,70, 0,90, 1,10 e 1,30 |
| Grupos | KINETIC, COG, CRUSHING, MILLING |

### 2.13 Ponder

**Registro.** Cada mod entrega um `PonderPlugin` com cenas, tags e textos compartilhados. O índice ordena o plugin do Create primeiro.

**Conteúdo do Create** (`infrastructure/ponder`), contado por expressão regular:

| Item | Quantidade |
|---|---|
| Chamadas de registro de storyboard | 179 |
| Títulos de cena | 165 |
| Grupos de componentes | 91 |
| Estruturas distintas referenciadas | 150 |
| Arquivos de estrutura `.nbt` | 178 |
| Textos em cena | cerca de 830 |
| Tags | 19 |

A diferença entre registros e títulos indica cenas reutilizadas em mais de um componente. Parte dos 28 arquivos não referenciados pode ser usada por registro indireto ou ser sobra; não foi investigado.

**Compilação.** O motor carrega a estrutura, coloca-a em um `PonderLevel`, guarda uma cópia e executa o storyboard, que apenas **enfileira instruções**. Abrir a cena reinicia o mundo e toca a fila.

**Execução.** A cada tick, cada instrução ativa avança; uma instrução bloqueante impede as seguintes de começar. Avançar na barra simula todos os ticks até o ponto, e voltar exige recomeçar do zero.

**API de cena.** São oito grupos: mundo, overlay, efeitos, especiais, depuração, seleção, vetor e posição. O Create acrescenta em `foundation/ponder/CreateSceneBuilder` itens na correia, velocidade cinética, braço, funil, crafter, estação, sinal, display e ângulo de rolamento. Boa parte dessas instruções **escreve NBT diretamente** nos block entities (`Speed`, `Phase`, `HeldItem`, `Filter`, `ForceFlag`, `TrainHat`, `State`), o que torna os nomes dessas chaves parte do contrato.

**Câmera.** Rotação inicial -35 em X e 145 em Y, com 30 pixels por bloco. A projeção é ortográfica, sem perspectiva.

**Interface.** `PonderUI` tem identificar bloco, cena anterior, próxima, fechar, repetir e leitura lenta. Aponta o item no tooltip e segura a tecla para abrir, com barra de progresso no próprio tooltip. O brilho de fim aparece 30 ticks após o término e a sugestão da próxima cena em 50. Há ainda telas de índice, de tags e de cada tag.

**Texto.** As chaves seguem o formato `create.ponder.<cena>.text_<n>`, numeradas **pela ordem de criação no código**. Alterar a ordem dos textos quebra as traduções.

**Configs e comando.** `comfyReading` false, `editingMode` false. O comando `/ponder` aceita `index`, `tags`, `reload` ou uma cena.

**Estruturas no alvo.** Os `.nbt` usam paleta de blockstates modernos. Cada estado precisa ser convertido para bloco, metadado e NBT, e o NBT dos block entities internos precisa bater com o formato do port. Blocos vanilla posteriores à 1.7.10 exigem substituto.

**Mundo falso no alvo.** O `World` da 1.7.10 é uma classe concreta com provider e chunks. O `DummyWorld` do ModularUI2 mostra que instanciar um é viável **[bytecode]**, mas não cobre entidades, partículas, restauração nem luz falsa.

### 2.14 Integrações

**JEI** (`compat/jei/CreateJEI`): **23 categorias**.

| Grupo | Categorias |
|---|---|
| Trituração | milling, crushing |
| Prensa e bacia | pressing, mixing, packing, automatic_shapeless, automatic_brewing, automatic_packing |
| Ventilador | fan_washing, fan_smoking, fan_blasting, fan_haunting |
| Serra | sawing, block_cutting |
| Aplicação | sandpaper_polishing, item_application, deploying |
| Fluidos | spout_filling, draining |
| Montagem | automatic_shaped, mechanical_crafting, sequenced_assembly, mystery_conversion |

As telas mostram máquinas 3D animadas (`category/animations`), arrastar item fantasma, transferência de receita e sincronização da busca. No alvo o equivalente é o NEI 2.9.17-GTNH, com `TemplateRecipeHandler`, catalisadores e abas. Smoking, blasting, stonecutting e trims não existem no vanilla 1.7.10; o Et Futurum fornece parte disso e não foi conferido aqui.

**ComputerCraft** (`compat/computercraft`): **18 periféricos** (controlador de velocidade, motor criativo, display link, frogport, postbox, nixie tube, sequenced gearshift, sinal, medidores de velocidade e estresse, stock ticker, packager, repackager, requisitor, estação, loja, sticker e observador de trilho). Há eventos como mudança de velocidade, sobrecarga, sinal e trem passando. O pack **não traz ComputerCraft**; traz OpenComputers 1.12.61, cuja API tem `SimpleComponent` e `ManagedPeripheral` **[bytecode]**. As tabelas Lua, os objetos de pacote e pedido e os eventos precisam ser traduzidos para o modelo de sinais do OpenComputers.

**Mapa de trens** (`compat/trainmap`). Blocos de textura de 128x128 por seção, trens interpolados entre sincronizações de 5 ticks (leve) e 10 ticks (completa), estações com 8 orientações e tooltip de estado. Suporta FTB Chunks, JourneyMap e Xaero. O JourneyMap 6.0.2 do pack tem API de overlays **[bytecode]**; se ela aceita desenho livre não foi verificado.

**Demais:**

| Integração | Função | No pack |
|---|---|---|
| Curios | óculos e backtank em slot extra | Baubles Expanded é o equivalente |
| Threshold switch | Functional Storage, Sophisticated Storage, Storage Drawers | há Storage Drawers |
| Tinkers | spout enche moldes | há TConstruct 1.14.102 |
| Dynamic Trees | sempre devolve "não é galho" | código inerte no original |
| FramedBlocks | custo e NBT em schematics | análogos: Carpenter's Blocks, ForgeMultipart |
| Farmer's Delight | não colher cogumelo em solo rico | sem equivalente |
| Inventory Sorter | bloquear ordenação em slots | sem equivalente direto |
| FTB | esconder botões em telas do Create | há ftblibrary |
| Sodium | manter animados dois sprites | Angelica tem API equivalente (2.15) |
| Pojav | aviso no Android | irrelevante no alvo |

### 2.15 O que as bibliotecas do pack oferecem de fato

#### GTNHLib 0.12.11 [bytecode]

**Cobre:**

| Recurso | Evidência |
|---|---|
| Blockstate `variants` com pesos, x, y e `uvlock` | `StateDeserializer`, `JSONVariant` |
| `multipart` com `when`, `AND`, `OR` e alternativas por barra vertical | `MultipartState` |
| Elementos com rotação, `rescale`, `shade`, `cullface`, `tintindex`, `light_emission` | `ModelDeserializer` |
| Rotação e bloqueio de UV | `JSONModel` (UV com transformação local e global) |
| Oito posições de `display` | `ModelDeserializer.Position` |
| Propriedades de bloco por metadado ou por posição, incluindo tile entity | `BlockProperty.appliesTo` e `getValue` |
| Cor por bloco | `BlockColor`, `IBlockColor` |
| Modelo dinâmico por contexto de mundo | `BakedModel.getQuads` com `BakedModelQuadContext` |
| VAO, VBO, captura de Tessellator, programa de shader, leitor de OBJ para VBO | `renderer/vao`, `TessellatorManager`, `ShaderProgram`, `wavefront` |

A leitura de JSON fora de blockstate é pública (`ModelRegistry.getJSONModel`), o que serve de base para partial models.

**Não cobre:**

| Lacuna | Impacto no Create |
|---|---|
| Campo `loader` (OBJ e composite): a palavra não aparece no leitor | 43 modelos `neoforge:obj` e 7 `neoforge:composite` |
| `neoforge_data.calculate_normals` | 267 elementos |
| `overrides` de item | 5 modelos (clipboard e trims de papelão) |
| Camada além de "translúcido ou não" | 22 modelos com `render_type`; recorte mipmapeado não é distinguido |
| Texturas geradas por paleta (atlas de trims) | 40 PNGs de trim |
| Modelos de **itens que não são blocos**: o renderizador obtém o estado a partir do bloco | itens com modelo 3D, como as ferramentas |
| Oclusão ambiente sem Angelica: calcula uma única luz por quad | luz plana nesse caso |
| Mão esquerda e posição de cabeça: só usa terceira pessoa direita, primeira pessoa direita, GUI e chão | `fixed` (112 modelos) e mão esquerda ficam sem uso |

Com a Angelica presente, o quad informa se usa oclusão e sombreamento e a Angelica ilumina. As coordenadas fora de 0 a 16, presentes em 762 elementos, não encontram validação de limite no leitor; a renderização correta delas **não foi testada**.

O leitor de OBJ do GTNHLib (`wavefront`) gera VBO próprio e não um `BakedModel`, portanto não entra na malha do chunk sem código adicional.

#### Angelica 2.2.57 [bytecode]

**API pública de TESR** (`com/gtnewhorizons/angelica/api/tesr`):

- `TesrMeshCache.renderCached(chave, construtor)` e `invalidate(chave)`.
- `TesrMeshProvider`, implementado por um renderizador, com chave da malha, indicação de sujeira, transformação por objeto e construção.
- `TesrMaterial`: cor, lightmap, descarte de faces, sem luz, recorte alfa, translúcido, aditivo, brilho, profundidade.
- `TesrShaders.register`: shader próprio com vértice, fragmento e uniformes.

Por dentro, instâncias com a mesma malha e o mesmo material são desenhadas com `glDrawArraysInstanced`. Cada uma leva matriz, luz, cor e overlay. O instancing funciona sem shader pack; com shader pack, depende de o pipeline oferecer a variante instanciada (`hasInstancedVariant`), e o critério completo não foi rastreado.

**Diferença para o Flywheel.** A matriz é calculada na CPU a cada frame para cada tile entity. O Flywheel escreve a instância uma vez e a GPU gira. A API reduz draw calls, mas **não elimina o custo de percorrer todos os TESRs por frame**. Não há descarte por instância, embeddings nem ordem independente nessa API.

**Blocos.** A Angelica monta chunks em várias threads e só chama em paralelo os renderizadores marcados com `ThreadSafeISBRH`. `ModelISBRH` do GTNHLib é por thread.

**Outros pontos úteis:** `WorldDrawStage` registra desenho em etapas do mundo; `TextureServices.updateTextureAnimation` mantém sprites animados ativos (a opção de animar só o visível vem ligada no pack); `GLState` lê matrizes e névoa; `IrisApi.isShaderPackInUse` e `isRenderingShadowPass` equivalem ao que o Flywheel consulta.

**Riscos.** O cache de estado exige que chamadas OpenGL passem pelas classes que a Angelica redireciona. O backend experimental SDL_GPU não é OpenGL; um backend próprio com compute não funcionaria nele. O pack usa `renderBackend=OPENGL`.

#### ModularUI2 2.3.85

Ver 2.9. Os valores sincronizados substituem vários pacotes de configuração, mas o comportamento de alcance e permissão do Create precisa ser mantido.

#### GeckoLib unofficial 1.0.4 [bytecode]

Lê modelos e animações no formato Bedrock, por `Tessellator` e pilha de matrizes em CPU, para blocos, entidades, itens e armaduras. **Não lê JSON de bloco nem OBJ.** O Create anima por código, não por arquivos de keyframe. Convertê-lo ao GeckoLib exigiria refazer modelos e perderia as fórmulas originais. Não há uso evidente nesta área.

#### Outros

- **lwjgl3ify 3.1.2** fornece a LWJGL 3 e redireciona a API antiga; as classes de OpenGL modernas existem.
- **Backhand 1.9.2** fornece mão secundária (`BackhandUtils.getOffhandItem`, `useOffhandItem`, `EnumHand`). Isso cobre a segunda mão usada por deployer, value boxes e linked controller; a equivalência dos eventos de interação não foi verificada.
- **NeoStates** expõe alagamento por posição (`isWaterlogged`, `setWaterlogged`, `canHoldWater`), equivalente a `ProperWaterloggedBlock`.

### 2.16 Assets

**Modelos.** 763 em `main` e 1921 gerados; 657 com elementos próprios; 2731 elementos e 12396 faces.

| Característica | Quantidade |
|---|---|
| Faces com `cullface` | 491 |
| Faces sem UV explícito | 6 |
| Rotação de UV 90 / 180 / 270 | 1617 / 1312 / 936 |
| Rotação de elemento em X / Y / Z | 170 / 79 / 77 (±22,5 e ±45) |
| Elementos com `shade: false` | 33 |
| Modelos sem oclusão ambiente | 58 |
| Faces com `tintindex` | 11 |
| Elementos fora de 0 a 16 | 762 |

**Blockstates.** 643 arquivos: 560 `variants` com 7445 combinações e 83 `multipart` com 786 partes. O `uvlock` aparece 2985 vezes. Há 20 listas ponderadas.

**OBJ.** 39 arquivos. Os maiores são a roda d'água grande (2136 faces), sua extensão (1340) e a roda pequena (1276).

**Texturas.** 961 de bloco, 122 de item, 100 de partícula, 40 de trim, 37 de GUI, 10 de fluido e 7 de entidade. Treze são animadas, duas com interpolação (sino e conexões do factory panel). O 1.7.10 aceita `mcmeta` de animação, mas a interpolação não existe no vanilla.

**Texturas não quadradas sem animação.** As faixas de rolagem de correia, polia e elevador têm 16x32, e uma tampa decorativa tem 64x32. O carregador do 1.7.10 trata textura com altura diferente da largura como tira de animação; as faixas precisam de carregamento próprio ou de preenchimento até o quadrado.

**Idiomas.** 57 traduções; o pt_br tem 3619 das 3639 chaves. O formato no alvo é `.lang`, com convenções próprias de chave para blocos e itens. **Fontes:** nenhuma é incluída.

**Shaders.** Um core shader e oito arquivos GLSL de instância e descarte para o Flywheel.

### 2.17 Formas

`AllShapes` define caixas compostas por união e subtração, com rotação por eixo, direção ou horizontal. O port precisa de três usos separados: colisão (`addCollisionBoxesToList`), raio (`collisionRayTrace`) e contorno. Várias formas saem do bloco: a chain conveyor vai de -10 a 26, a toalha de mesa desce até -9 e os funis de correia chegam a -5.

A seleção vanilla do 1.7.10 desenha uma única AABB. Para formas compostas é preciso desenhar em `DrawBlockHighlightEvent`. `foundation/block/BigOutlines` procura blocos grandes numa vizinhança 3x3x3 ao longo do raio e estende o alcance em 1.

### 2.18 Mundo virtual

`VirtualRenderWorld` guarda blocos e block entities das contraptions, calcula luz própria e combina com a luz externa pelo maior valor. O Flywheel e os renderizadores o tratam como um mundo. No alvo a interface mínima é `IBlockAccess`, mas muitos tile entities exigem um `World` completo em `worldObj`. É dependência direta de contraptions, schematics e Ponder.

---

## 3. Dependências modernas

| Recurso | Onde é usado | Equivalente no 1.7.10 |
|---|---|---|
| Blockstates com propriedades | todo o mod | metadado (16 bits com EndlessIDs, não verificado aqui), tile entity e `BlockProperty` do GTNHLib |
| Modelos JSON, blockstate JSON | assets | GTNHLib, com as lacunas de 2.15 |
| OBJ e composite dentro de modelo | 50 modelos | não existe como `BakedModel` |
| `BakedModel` com `ModelData` | copycats, CT, canos | `BakedModel` do GTNHLib com contexto, ou ISBRH |
| Partial models | renderizadores e visuals | não existe; base em `getJSONModel` |
| Instancing e visuals | cinética, trens, logística | parcial: API de TESR da Angelica |
| `RenderType` e `MultiBufferSource` | todo o render | não existe; `Tessellator` e estado GL |
| `PoseStack` | todo o render | pilha GL ou matrizes JOML |
| `VoxelShape` | `AllShapes`, colisão | listas de AABB |
| Capabilities | inventário, fluido, energia | interfaces do Forge 1.7.10 |
| Data components | itens | NBT |
| StreamCodec e payload | 114 pacotes | `IMessage` do FML |
| `Menu` e `Screen` | GUIs | `Container` e `GuiContainer`, ou ModularUI2 |
| `GuiGraphics` | GUIs, Ponder | `Gui` e `Tessellator` |
| `KeyMapping` com modificador e contexto | `AllKeys` | `KeyBinding`; conflito a tratar |
| Particle types com dados | 13 tipos | `EntityFX` e pacote |
| Atlas de partículas e de paletas | partículas, trims | não existe |
| Camadas de HUD ordenadas | 9 camadas | `RenderGameOverlayEvent` |
| Mão secundária | interações | Backhand |
| StructureTemplate | Ponder, schematics | não existe; leitor próprio |
| Tags | filtros, receitas | OreDictionary; semântica diferente |
| Trims, smithing, componentes de adorno | papelão | não existe |
| JEI | receitas | NEI |
| ComputerCraft | periféricos | OpenComputers no pack |
| Curios | óculos, backtank | Baubles Expanded |
| Config com sincronização | Catnip | `Configuration` do Forge ou GTNHLib, com pacote próprio |

---

## 4. Armadilhas de fidelidade

1. **Lazy tick de N+1.** Copiar a taxa sem o contador muda o ritmo de muitas máquinas.
2. **Behaviours antes dos campos.** Um port que inicializa campos no construtor da subclasse apaga o que `addBehaviours` criou.
3. **Flag `Force` do LerpedFloat.** Ignorá-la faz agulhas e portas saltarem a cada sincronização.
4. **Reset do SuperByteBuffer.** O estado é zerado a cada desenho. Sem isso, uma cor vaza para o próximo objeto.
5. **Difuso duplicado.** Com shader pack o difuso não pode ser aplicado na CPU.
6. **Rotação por tempo contínuo.** O ângulo depende do tempo de render e da posição. Calcular por tick produz tremor, e esquecer o offset desalinha os dentes das engrenagens.
7. **Volta do contador.** O relógio de animação zera em 1.728.000 ticks por precisão de float. Usar o tempo do mundo direto degrada a rotação em servidores antigos.
8. **Origem de renderização.** Coordenadas absolutas em float perdem precisão longe do centro do mundo.
9. **CT só troca o sprite registrado.** Remapear qualquer quad altera faces que deveriam ficar iguais.
10. **Regra das diagonais no CT.** A quina exige os dois ortogonais.
11. **Tecla de uso de 5 ticks.** O 1.7.10 repete o uso do item ao segurar; é preciso suprimir a repetição sobre value boxes.
12. **Máximo exclusivo no `ScrollInput`.** O valor máximo nunca é selecionável.
13. **Ordem dos slots.** Os do jogador vêm primeiro. O padrão do 1.7.10 é o inverso, e pacotes usam 36 + índice.
14. **Filtro com quantidade.** O padrão é o tamanho máximo absoluto de pilha, 99 na 1.21.1. No alvo o limite efetivo é 64, e valores persistidos ou exibidos mudam.
15. **Contornos com espessura.** `GL_LINES` tem espessura limitada em perfil core e fica visualmente errado.
16. **Handler de pacote em outra thread.** Alterar o mundo nela causa corrupção intermitente.
17. **Alcances diferentes por pacote.** Um limite único quebra trilhos e logística, ou abre brecha.
18. **NBT usado pelo Ponder.** Renomear chaves quebra cenas sem erro visível.
19. **Numeração dos textos do Ponder.** A ordem no código é a chave de tradução.
20. **Translucidez.** A Angelica do pack está com `translucency_mode` FAST (`angelica-options.json`); o original usa ordem independente. Vidro, fluidos e telas podem divergir.
21. **Animação de sprite fora da tela.** Serra invertida e linhas do factory panel congelam se o sprite não for marcado como ativo.
22. **Estado GL direto.** Chamadas que escapam da Angelica deixam o cache dela desatualizado.
23. **Item em moldura e na mão esquerda.** As transformações existem nos modelos e o GTNHLib não as aplica.
24. **Rachadura.** Modelos multibloco racham em conjunto no original.
25. **Som limitado.** A paisagem sonora satura em 15 fontes. Um som por máquina seria muito mais alto que o original.

---

## 5. Acoplamentos com outras áreas

- **Cinética:** velocidade e offset alimentam ROTATING; medidores e indicadores usam partículas e cor por faixa de velocidade.
- **Contraptions:** dependem de mundo virtual, embeddings, luz externa, interação de cliente e cerca de dez pacotes.
- **Trens:** curvas com seleção própria, bogeys com correia, HUD, câmera, mapa e sincronização do grafo.
- **Logística:** factory panel, chain conveyor, pacotes por estilo e resposta de estoque de grande volume.
- **Fluidos:** nível animado, tipo FLUID, anexos de cano, partículas por fluido, CT do tanque.
- **Processamento e receitas:** 23 categorias de visualizador com máquinas animadas.
- **Schematics:** `writeSafe`, contornos, ghost blocks, renderização do mundo virtual, upload em partes.
- **Itens e equipamento:** renderizadores próprios, poses, camadas de HUD, névoa, teclas.
- **Blocos decorativos:** CT, copycats, paletas geradas, andaimes, janelas.
- **Todas as áreas:** `SmartBlockEntity`, value boxes, `AllShapes`, `AllPartialModels` e Ponder.

---

## 6. Complexidade relativa

| Sistema | Complexidade | Motivo |
|---|---|---|
| Backend equivalente ao instancing do Flywheel | muito alta | GLSL, threads, luz por seção e convivência com a Angelica |
| Backend indirect | muito alta | compute e SSBO; ganho incerto no alvo |
| Embeddings e render de contraptions | muito alta | depende de mundo virtual, luz e do backend |
| Motor do Ponder | alta | mundo falso com tick, partículas, entidades e retrocesso |
| Cenas do Ponder | muito alta em volume | 25,7 mil linhas e 178 estruturas a converter; lógica repetitiva |
| Partial models | média | GTNHLib resolve a leitura; faltam OBJ, composite e normais |
| Modelos de bloco por JSON | média | infraestrutura existe; falta mapear 7445 combinações a estados |
| Modelos de item 3D | alta | GTNHLib não atende itens sem bloco |
| Texturas conectadas | média | algoritmo pequeno e bem definido |
| Copycats e recorte de quads | alta | modelo dinâmico com material de outro bloco |
| SmartBlockEntity e behaviours | média | lógica pura; o risco está na ordem de ciclo de vida |
| Value boxes e tela de valores | média | interação de cliente cuidadosa |
| SuperByteBuffer, Outliner, GhostBlocks | média | matemática direta sobre `Tessellator` |
| GUI | alta | muitas telas com arte própria e elementos 3D |
| Rede | média | volume de 114 pacotes, com três ou quatro grandes |
| Mixins | média | um terço some; poucos conflitam com a Angelica |
| Partículas | média | atlas próprio e dados por partícula |
| Som | baixa | tabela e um gerente simples |
| Formas | média | três usos distintos e formas fora do bloco |
| NEI | alta | 23 categorias animadas |
| OpenComputers | média | 18 periféricos com modelo de eventos diferente |
| Mapa de trens | alta | depende da API do JourneyMap |
| Config com telas | média | a árvore é simples; as telas são extensas |

---

## 7. O que não foi lido ou verificado

- **Nada foi executado no jogo.** Tudo sobre GTNHLib, Angelica, ModularUI2, GeckoLib, NeoStates, Backhand e JourneyMap vem de assinaturas e constantes de bytecode, não de teste.
- O critério completo do instancing da Angelica com shader pack ativo.
- A renderização, no GTNHLib, de coordenadas fora de 0 a 16 e de rotação x negativa em blockstate (2 ocorrências).
- Se a API de overlay do JourneyMap 6.0.2 aceita desenho livre.
- Quais blocos, sons e receitas do Et Futurum suprem os itens posteriores à 1.7.10.
- O corpo dos 54 arquivos de cena do Ponder: foram contados e classificados, não lidos um a um.
- As telas de `cat:config/ui`, `cat:placement` e `infrastructure/gui`: lidas por estrutura, não linha a linha.
- `foundation/data`, `advancement`, `recipe`, `fluid`, `item`, `infrastructure/command`, `gametest` e `worldgen`: fora desta área ou apenas dimensionados.
- O final de `AllShapes` e os corpos de `ChuteShapes` e `TrackVoxelShapes`.
- O `accesstransformer.cfg` não foi confrontado item a item com o 1.7.10.
- As contagens do Ponder são por expressão regular e podem variar algumas unidades; as divergências com o inventário (partial models 225 x 172, partículas 13 x 14) estão registradas no texto.
- Desempenho: nenhuma medição foi feita. A afirmação de que o custo por frame é maior na API de TESR decorre do desenho dela, não de um teste.
