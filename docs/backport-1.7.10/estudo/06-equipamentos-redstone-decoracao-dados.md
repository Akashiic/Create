# 06. Equipamentos, redstone, decoração, conteúdo de dados e mundo

Fonte: Create 6.0.11 para Minecraft 1.21.1. Caminhos sem raiz são relativos a `src/main/java/com/simibubi/create`. Este documento descreve o que existe e o que falta no 1.7.10; não é plano de execução.

Marcas usadas para dependências vanilla modernas:

- **[EFR]**: não existe no 1.7.10 vanilla, mas o Et Futurum Requiem 2.7.6-GTNH fornece (nome confirmado em `assets/etfuturum/lang/en_US.lang` ou em `ModBlocks`).
- **[EFR-OFF]**: o Et Futurum fornece, mas a configuração do modpack está desligada.
- **[AUSENTE]**: nem o 1.7.10 nem o Et Futurum fornecem.
- **[BACKHAND]**: depende de mão secundária, que no pack vem de `backhand-1.9.2.jar`.

## 1. Visão geral e mapa das classes

### 1.1 Tamanho

| Pacote | Arquivos | Linhas | Conteúdo |
|---|---:|---:|---|
| `content/equipment` | 141 | 17.361 | armaduras, canhão de batata, caixa de ferramentas, varinhas, prancheta, sinos, chave |
| `content/redstone` | 113 | 11.522 | display link, links sem fio, nixie, diodos, observadores |
| `content/decoration` | 66 | 7.280 | copycats, portas, paletas, vigas, apito, placard |
| `content/legacy` | 5 | 395 | composto cromático e derivados |
| `foundation` | 324 | 31.514 | base comum; aqui só advancements e data foram estudados |
| `infrastructure` | 131 | 33.217 | config, comandos, worldgen e, na maior parte, cenas do Ponder |
| `impl` | 19 | 1.297 | registros, regras de movimento, desempacotamento, efeitos de cano |
| `api` | 88 | 5.778 | contratos públicos para addons |

Arquivos de catálogo: `AllBlocks` (2.711 linhas), `AllShapes` (431), `AllItems` (542), `AllTags` (408), `AllDataComponents` (382), `AllCreativeModeTabs` (366), `AllSoundEvents` (771).

### 1.2 Totais do catálogo

| Conteúdo | Quantidade |
|---|---:|
| Blocos com blockstate gerado | 643 (195 declarações `BlockEntry`; o resto sai de laços) |
| Blockstates no formato multipart | 83 |
| Itens próprios em `AllItems` | cerca de 99, mais os pacotes de `PackageStyles` |
| Tipos de BlockEntity / entidades | 115 / 9 |
| Fluidos / menus / pacotes de rede | 9 / 14 / 114 |
| Tipos de receita / partículas | 23 / 14 |
| Data components | 59, dos quais 5 obsoletos |
| Encantamentos / tipos de dano | 2 / 9 |
| Modelos parciais / sprite shifts / sons | 172 / 56 / 69 |
| Advancements próprios | 102 |
| Receitas em JSON | 1.881 |
| Loot tables de bloco | 640 |
| Texturas PNG | 961 de bloco, 122 de item, 37 de GUI, 100 de partícula, 40 de trims, 10 de fluido, 7 de entidade |
| Idiomas | 57 (`en_us` com 3.639 chaves, `pt_br` com 3.619) |

### 1.3 Licença

`LICENSE.md` separa duas coisas. O código Java e tudo o que está fora de `src/main/resources/assets/` é MIT. O conteúdo de `src/main/resources/assets/` (texturas, sons, modelos feitos à mão, arquivos de idioma) é "All Rights Reserved" do time do Create. O port do código é permitido com atribuição; a redistribuição das artes, sons e textos num jar do backport depende de autorização do time. Essa decisão é do dono do fork e afeta todas as áreas.

### 1.4 Mapa por diretório

- `content/equipment`: `armor`, `bell`, `blueprint`, `clipboard`, `extendoGrip`, `goggles`, `hats`, `potatoCannon`, `sandPaper`, `symmetryWand`, `tool`, `toolbox`, `wrench`, `zapper` (com `zapper/terrainzapper`), além de `BuildersTeaItem` e `TreeFertilizerItem`.
- `content/redstone`: `analogLever`, `contact`, `deskBell`, `diodes`, `displayLink` (`source`, `target`), `link` (com `link/controller`), `nixieTube`, `rail`, `smartObserver`, `thresholdSwitch`, `RoseQuartzLampBlock`.
- `content/decoration`: `bracket`, `copycat`, `encasing`, `girder`, `palettes`, `placard`, `slidingDoor`, `steamWhistle`, escadas de mão, andaimes, alçapões e cardboard.

## 2. Catálogo de blocos, itens e estados

### 2.1 Blocos por categoria (643)

| Categoria | Quantidade | Composição |
|---|---:|---|
| Paletas de pedra | 259 | 14 pedras × 18 (6 padrões e 12 parciais) = 252, mais 7 pedras-base próprias |
| Telhas de cobre | 48 | 2 tipos (shingle, tile) × 3 formas × 4 oxidações × com e sem cera |
| Janelas e vidros | 36 | 14 janelas, 18 painéis, 4 vidros emoldurados |
| Séries tingidas | cerca de 102 | postbox 16, vela 16, toolbox 16, assento 16, nixie 16, manivela de válvula 16 + cobre, toalha de mesa 16 + 3 metais |
| Funcionais e simples | cerca de 198 | máquinas, carcaças, portas, barras, escadas, andaimes, minério de zinco, blocos de metal, technical blocks |

A contagem veio de classificação por nome de blockstate, por isso as duas últimas linhas são aproximadas.

Blocos sem item ou puramente técnicos: `belt`, `powered_shaft`, variantes encased, funis de esteira, `rope`, `pulley_magnet`, `steam_whistle_extension`, `minecart_anchor`, `water_wheel_structure`, `crushing_wheel_controller`, `fake_track`, `lectern_controller`, `copycat_base`, `copycat_bars`, `elevator_contact`, bogeys, `glass_fluid_pipe`, `encased_fluid_pipe`, `mechanical_piston_head`, `metal_girder_encased_shaft`, `lit_blaze_burner`.

### 2.2 Estimativa de estados

O cálculo usou as propriedades visíveis nos JSON de blockstate. Propriedades que o gerador omite (como `waterlogged`) ficam fora, portanto o número é um limite inferior.

| Faixa de estados | Blocos | Cabe no metadata de 4 bits |
|---|---:|---|
| 0 a 1 | 184 | sim |
| 2 a 16 | 263 | sim |
| mais de 16 | 196 | não diretamente |

Soma das combinações: 9.782. Os 196 acima de 16 estados se dividem assim:

- 72 escadas (40 combinações no JSON, 80 com `waterlogged`) e 56 muros (32 no JSON). No 1.7.10 a forma da escada e as conexões do muro são calculadas na renderização e na colisão, então esses 128 cabem em metadata.
- 16 nixie tubes (32 combinações cada).
- Cerca de 52 funcionais. Os maiores: `belt` 320, `cart_assembler` 80, `track` 76, `stockpile_switch` 72, portas 64, funis de esteira 64, canos 64, `placard`, funis, `fluid_valve`, `elevator_contact`, `radial_chassis`, `factory_gauge`, `clipboard`, `stock_link`, `steam_whistle`, `adjustable_chain_gearshift` e `gantry_shaft` com 48.

O orçamento de IDs é viável com EndlessIDs. Sem agrupar, são 643 IDs mais os blocos duplos de laje (72 lajes). As paletas se prestam a agrupamento por metadata: 14 pedras cabem em um ID por padrão cúbico. A perda é de paridade de nomes de registro, não de comportamento.

### 2.3 Itens próprios (`AllItems`)

**Ingredientes**: `wheat_flour`, `dough`, `cinder_flour`, `rose_quartz`, `polished_rose_quartz`, `powdered_obsidian`, `sturdy_sheet`, `propeller`, `whisk`, `brass_hand`, `crafter_slot_cover`, `electron_tube`, `transmitter`, `pulp`, `cardboard`, `precision_mechanism`, `andesite_alloy`, `raw_zinc`, lingotes de zinco e latão, pepitas de cobre, zinco e latão, `experience_nugget`, chapas de cobre, latão, ferro e ouro.

**Intermediários de montagem sequenciada**: `incomplete_precision_mechanism`, `unprocessed_obsidian_sheet`, `incomplete_track`.

**Minérios triturados**: ferro, ouro, cobre e zinco; por compatibilidade, ósmio, platina, prata, estanho, chumbo, mercúrio, alumínio, urânio e níquel, que ficam ocultos quando a tag do metal está vazia. No 1.7.10 o equivalente é testar o dicionário de minérios. O pack tem vários desses metais.

**Combustíveis do queimador**: `blaze_cake_base`, `blaze_cake` (superaquecimento 3.200, queima 6.400), `creative_blaze_cake` (queima máxima, raridade EPIC).

**Alimentos** (nutrição / saturação):

| Item | Valores | Observação |
|---|---|---|
| `bar_of_chocolate` | 6 / 0,3 | |
| `sweet_roll` | 6 / 0,8 | |
| `chocolate_glazed_berries` | 7 / 0,8 | receita usa sweet berries **[EFR]** |
| `honeyed_apple` | 8 / 0,8 | mel **[EFR]** |
| `builders_tea` | 1 / 0,6 | pilha de 16, sempre comestível, Haste I por 3.600 ticks, 42 ticks para beber, devolve a garrafa |

**Ferramentas e equipamentos**: `goggles`, `wrench`, `super_glue` (durabilidade 99), `minecart_coupling`, `crafting_blueprint`, `sand_paper`, `red_sand_paper`, `linked_controller`, `extendo_grip`, `potato_cannon`, `wand_of_symmetry`, `handheld_worldshaper` (EPIC), `tree_fertilizer`, `cardboard_sword`, armaduras (seção 3.1), contraptions em carrinho (3), `empty_blaze_burner`, `belt_connector`, `vertical_gearbox`.

**Logística e esquemas**: `filter`, `attribute_filter`, `package_filter`, `schedule`, `shopping_list`, `empty_schematic`, `schematic_and_quill`, `schematic`.

**Pacotes** (`content/logistics/box/PackageStyles`): quatro caixas comuns (12×12, 10×12, 10×8 e 12×10) e dez raras de 12×10.

### 2.4 Abas do modo criativo (`AllCreativeModeTabs`)

São duas. A aba base usa a engrenagem como ícone e lista primeiro itens com modelo 3D, depois blocos, depois itens planos. A aba de paletas usa a janela de ferro ornamentada e lista só blocos.

- Excluídos: intermediários incompletos, itens e carcaças legados, itens técnicos dos tanques dorsais, contraptions em carrinho, `schematic`, `shopping_list`, eixos encased, `mysterious_cuckoo_clock`, `elevator_contact`, caixas raras e minérios triturados sem metal correspondente.
- Reordenações explícitas: queimador vazio antes do aceso, `schedule` antes da estação, `vertical_gearbox` depois do `gearbox`, pacotes depois do `packager`.
- Tanques dorsais aparecem cheios de ar.
- Alguns itens aparecem só na busca: `blaze_cake_base`, manivelas tingidas, assentos fora o vermelho, toalhas fora a vermelha, postboxes fora o branco, toolboxes fora a marrom. O 1.7.10 não tem esse conceito por item; o NEI é o lugar natural para expor as variantes.

## 3. Equipamentos

### 3.1 Armaduras e mergulho (`content/equipment/armor`)

**Materiais** (`AllArmorMaterials`): cobre com defesa botas 2, calças 4, peitoral 3, capacete 1, encantabilidade 7, reparo com lingote de cobre **[EFR]**; papelão com 1 em cada peça e encantabilidade 4. Os conjuntos netherite dependem de netherite **[EFR]**. Durabilidade: fator 7 no cobre, 37 no netherite, 4 no papelão. O 1.7.10 não tem tenacidade nem resistência a repulsão por material.

**Tanque dorsal** (`BacktankBlockEntity`): bloco cinético com eixo para cima.

- Não enche submerso nem com velocidade zero.
- Incremento por ciclo: `clamp((|rpm| − 100) / 20, 1, 5)`.
- Intervalo: `clamp(128 − |rpm| / 5 − 108, 0, 20)` ticks.
- Capacidade: `airInBacktank` (900) + `enchantedBacktankCapacity` (300) × nível de Capacity.
- Saída de comparador proporcional ao ar.
- NBT: `Air`, `Timer`, `CapacityEnchantment`, `CustomName`, `Components`.
- Clique com a mão livre e o peito vazio veste o tanque.
- Mending **[EFR]** e Unbreaking são recusados.

**Consumo de ar** (`BacktankUtil`): percorre os tanques vestidos e usa o mais vazio primeiro. Há suporte a Curios; no pack o equivalente é o BaublesExpanded. O custo por uso é `max(airInBacktank / usosPorTanque, 1)`. Avisos saem a 10% e a 1 de ar. Com o limite configurado em 0, a ferramenta nunca gasta. A barra de durabilidade do item mostra o ar do tanque.

**Capacete de mergulho** (`DivingHelmetItem`): tem Aqua Affinity implícito e gasta 1 de ar a cada 20 ticks. Funciona em lava só com o conjunto resistente a fogo. A interface (`RemainingAirOverlay`) mostra o tempo e pisca em vermelho abaixo de 60 segundos.

**Botas de mergulho** (`DivingBootsItem`): afundam o jogador 0,05 por tick, dão salto de 0,5 debaixo d'água e multiplicam a velocidade horizontal por 1,3 abaixo de 0,145. Em lava o multiplicador é 1,75, ou 1,85 correndo. A chave persistente é `HeavyBoots`.

**Imunidade a fogo** (`NetheriteDivingHandler`): quatro bits em `CreateNetheriteDivingBits`; completos, ativam `CreateFireImmune`. O tanque também precisa ser netherite.

**Furtividade de papelão** (`CardboardArmorHandler`, `CardboardArmorStealthOverlay`): com as quatro peças e agachado, o jogador assume caixa de colisão 0,6 × 0,8 e altura de olhos 0,6, some para a detecção de criaturas e é desenhado como pacote. A cada 16 ticks as criaturas próximas perdem o alvo. O 1.7.10 não tem evento de tamanho nem poses: exige mixin em `Entity.setSize`, na altura dos olhos e na busca de alvo.

**Trims de armadura** **[AUSENTE]**: há 40 texturas e um advancement (`cardboard_armor_trim`) que dependem do sistema de trims.

### 3.2 Canhão de batata (`content/equipment/potatoCannon`)

O item procura munição no inventário, calcula o projétil pelo registro de tipos e cria `PotatoProjectileEntity`. Durabilidade 100 sem tanque; com tanque, `maxPotatoCannonShots` (200) disparos por tanque.

- Origem do disparo deslocada em (0,75; −0,15; 1,5); velocidade 2 × `velocity`.
- Disparo múltiplo com dispersão de 0,1 e passos de 20 graus; só o primeiro projétil pode ser recuperado.
- Com canhão nas duas mãos **[BACKHAND]**, a recarga é multiplicada por 2/3.
- Entidade: caixa de 0,25, gravidade 0,05 × `gravity_multiplier`, arrasto 0,99.
- NBT da entidade: `Item`, `AdditionalDamage`, `AdditionalKnockback`, `Recovery`.

**Tipos de projétil** (25 JSON em registro dinâmico). Padrões: recarga 10, dano 1, divisão 1, repulsão 1, arrasto 0,99, velocidade 1, gravidade 1.

| Tipo | Dano | Recarga | Velocidade | Repulsão | Efeito | Origem |
|---|---:|---:|---:|---:|---|---|
| `fallback` | 0 | 10 | 1 | 1 | nenhum | |
| `potato` | 5 | 15 | 1,25 | 1,5 | planta | |
| `baked_potato` | 5 | 15 | 1,25 | 0,5 | fogo 3 s | |
| `carrot` | 4 | 12 | 1,45 | 0,3 | planta | |
| `golden_carrot` | 12 | 15 | 1,45 | 0,5 | | |
| `sweet_berry` | 3 | 10 | 1,05 | 0,1 | divide em 3 | **[EFR]** |
| `glow_berry` | 2 | 10 | 1,05 | 0,05 | divide em 2, brilho 200 t | item **[EFR]**, efeito **[AUSENTE]** |
| `chocolate_berry` | 4 | 10 | 1,05 | 0,2 | divide em 3 | |
| `poison_potato` | 5 | 15 | 1,25 | 0,05 | veneno 160 t | |
| `chorus_fruit` | 3 | 15 | 1,2 | 0,05 | teleporte raio 20 | **[EFR]** |
| `apple` | 5 | 10 | 1,45 | 0,5 | | |
| `honeyed_apple` | 6 | 15 | 1,35 | 0,1 | lentidão II 160 t | |
| `golden_apple` | 1 | 100 | 1,45 | 0,05 | cura aldeão zumbi | |
| `enchanted_golden_apple` | 1 | 100 | 1,45 | 0,05 | efeitos da maçã | |
| `beetroot` | 2 | 5 | 1,6 | 0,1 | | **[EFR]** |
| `melon_slice` | 3 | 8 | 1,45 | 0,1 | | |
| `glistering_melon` | 5 | 8 | 1,45 | 0,1 | brilho 100 t | efeito **[AUSENTE]** |
| `melon_block` | 8 | 20 | 0,95 | 2 | coloca bloco | |
| `pumpkin_block` | 6 | 15 | 0,95 | 2 | coloca bloco | |
| `pumpkin_pie` | 7 | 15 | 1,1 | 0,05 | gruda | |
| `cake` | 8 | 15 | 1,1 | 0,1 | gruda | |
| `blaze_cake` | 15 | 20 | 1,1 | 0,3 | gruda, fogo 12 s | |
| `fish` | 4 | 10 | 1,3 | 0,6 | gruda | |
| `pufferfish` | 4 | 10 | 1,1 | 0,4 | gruda | |
| `suspicious_stew` | 3 | 40 | 0,8 | 0,2 | devolve tigela | **[EFR]** |

O dicionário de comportamentos tem ações ao acertar entidade, antes de acertar, e ao acertar bloco (`api/equipment/potatoCannon`). No 1.7.10 o registro dinâmico vira registro estático, com JSON ou GTNHLib se for desejável manter a edição por dados.

### 3.3 Caixa de ferramentas (`content/equipment/toolbox`)

Oito compartimentos de 4 pilhas, 32 slots. Cada compartimento guarda um filtro de item, por isso só aceita o tipo já definido.

- NBT: `Inventory` com `Compartments`, `UniqueId`, `CustomName`.
- O jogador liga um slot da hotbar a um compartimento; o vínculo fica em `CreateToolboxData`, com `Slot` e `Pos`.
- A reposição mantém o slot em `(maxStack + 1) / 2` e devolve o excedente. Alcance `toolboxRange` (10). A validação roda a cada 20 ticks.
- O menu radial (`RadialToolboxMenu`) usa até as 8 caixas mais próximas.
- Clique esquerdo recolhe a caixa com o conteúdo; corantes mudam a cor.
- Montada em contraption, serve como armazenamento, mas não abre interface (`ToolboxMountedStorage`).

### 3.4 Varinha de simetria (`content/equipment/symmetryWand`)

Espelhos: vazio, plano, dois planos cruzados e três planos. Ao colocar ou quebrar, repete a ação nas posições espelhadas, até `maxSymmetryWandRange` (50), consumindo itens do inventário. A orientação sai de `BlockState.mirror` e `rotate`. **O 1.7.10 não tem equivalente genérico**: `Block.rotateBlock` do Forge cobre rotação, não espelho, e muitos mods não o implementam. É o mesmo problema dos esquemas e contraptions.

### 3.5 Modelador de terreno (`content/equipment/zapper/terrainzapper`)

- Alcance 128, recarga 2.
- Pincéis: cuboide até 32; esfera até 10; cilindro até 8 × 8; superfície e agrupamento até 10.
- Ferramentas: preencher, colocar, substituir, limpar, sobrepor e aplainar. Aplainar usa núcleo gaussiano 5 × 5.
- Seis padrões de colocação (`PlacementPatterns`): sólido, xadrez, xadrez invertido e aleatórios de 25%, 50% e 75%.
- Estado no item: pincel, parâmetros, opções de colocação, ferramenta, bloco usado e dados do bloco.
- Desfazer não existe na prática: `ZapperLog.undo` está vazio e a config `zapperUndoLogLength` (10) está comentada em `CEquipment` como não implementada.

### 3.6 Prancheta (`content/equipment/clipboard`)

Bloco com `FACE`, `FACING`, `WATERLOGGED` e `WRITTEN`. Guarda páginas com até 12 linhas, marcáveis, com ícones. Também copia configurações de blocos que implementam `ClipboardCloneable`. O item pode ser editado na mão ou colocado; alcance do pacote 20. O conteúdo está em um data component único; cinco componentes antigos existem só para migração e não precisam ser portados.

### 3.7 Planta de fabricação (`content/equipment/blueprint`)

Entidade pendurada de 1×1, 2×2 ou 3×3. Cada seção tem 11 slots: 9 de ingrediente, 1 de resultado e 1 de ícone. Os ingredientes aceitam filtros. Clique fabrica uma vez a partir do inventário; agachado, uma pilha. A chave abre a interface. O overlay lista o que falta. `EntityHanging` do 1.7.10 serve de base, com spawn data próprio.

### 3.8 Sinos (`content/equipment/bell`)

Estendem o sino vanilla **[AUSENTE]**. `FACING`, quatro tipos de fixação e `POWERED`. O sino peculiar vira assombrado sobre fogo das almas ou fogueira das almas **[AUSENTE]** (o fogo das almas do Et Futurum é um mixin sobre o fogo vanilla, `ducks/ISoulFireInfo`, não um bloco).

- Assombrado: pulso de almas com raio 10, recarga 65, efeito de 20 ticks. Destaca blocos com luz de bloco abaixo de 1, até 11 camadas, 6 ticks por camada.
- Na mão, toca a cada 8 ticks depois de 10 de aquecimento.

### 3.9 Demais itens

- **Chave** (`content/equipment/wrench`): gira o bloco; agachado, recolhe para o inventário depois de publicar o evento de quebra. A tag `wrench_pickup` estende a coleta a redstone e trilhos vanilla. Causa 100 de dano a carrinhos. Já reconhece chaves de outros mods, útil com BuildCraft e IC2.
- **Óculos** (`goggles`): interfaces `IHaveGoggleInformation` e `IHaveHoveringInformation`; overlay aparece em 24 ticks. No 1.7.10 é `RenderGameOverlayEvent`; o Waila disputa o mesmo papel.
- **Braço extensor** (`extendoGrip`): durabilidade 200, alcance +3 ou +5 com dois **[BACKHAND]**, repulsão +2. O 1.7.10 não tem atributo de alcance: o servidor valida em `NetHandlerPlayServer` e `ItemInWorldManager`, que precisam de mixin.
- **Lixa** (`sandPaper`): durabilidade 8, 32 ticks. Pole o item da outra mão **[BACKHAND]** ou no chão, e raspa cera e oxidação **[EFR]**.
- **Espada de papelão** (`tool/CardboardSwordItem`): sem dano exceto a artrópodes, repulsão adicional, lentidão por 60 ticks, inquebrável.
- **Fertilizante de árvore**: simula o crescimento num mundo falso com muda 3×3 e aplica o resultado.
- **Chapéus** (`hats`): chapéu de condutor e de logística, com posição por entidade lida de resources.

## 4. Redstone

### 4.1 Componentes simples

| Bloco | Estado e regra | Persistência |
|---|---|---|
| Alavanca analógica | 0 a 15; propaga 15 ticks depois da última mudança | `State`, `ChangeTimer` |
| Contato de redstone | `FACING`, `POWERED`; ativa face a face com outro contato, também em contraptions; vira `elevator_contact` numa coluna de elevador | bloco |
| Sino de mesa | pulso de 20 ticks com força 15 | bloco |
| Lâmpada de quartzo rosa | `POWERED`, `POWERING`, `ACTIVATE`; grupo até distância 16; seleciona uma por vez; comparador 15 − n | bloco |
| Trilho controlador | `SHAPE`, `BACKWARDS`, `POWER`, `WATERLOGGED`; velocidade proporcional ao sinal | bloco |
| Placard | item correto gera sinal 15 por 19 ticks; item errado nega | `PoweredTicks`, `Item` |

### 4.2 Diodos (`content/redstone/diodes`)

Repetidor de pulso, extensor de pulso e temporizador, com valor de 2 a 72.000 ticks (60 minutos). O temporizador começa em 20, os outros em 2. `INVERTED` troca com clique. A trava e a trava alternada têm atraso 1. NBT `State`; a prancheta copia o valor.

### 4.3 Link de redstone e controle remoto (`content/redstone/link`)

`RedstoneLinkNetworkHandler` mantém uma rede por dimensão, indexada por um par de frequências de item. Cada receptor pega a maior força dos transmissores ao alcance `linkRange` (256).

- NBT: `Transmitter`, `Receive`, `ReceivedChanged`, `Transmit`, frequências e última posição.
- **No 1.7.10 a identidade da frequência precisa incluir item, metadata e NBT**, porque subtipos que hoje são itens distintos eram metadata.
- O controle (`LinkedControllerItem`) tem 6 botões com 2 frequências cada, reenvia a cada 5 ticks e expira em 30. Pode ser posto em atril **[EFR]**; ali o alcance de uso é 0,4 do alcance de interação do jogador.

### 4.4 Nixie tube (`content/redstone/nixieTube`)

16 cores, com posição (4), direção e `WATERLOGGED`. Mostra a força do sinal ou dois caracteres por tubo de um texto distribuído pela linha. Recebe etiqueta, prancheta, corante e display link. NBT `CustomText`, `CustomTextIndex`, `RedstoneStrength`, `ComputerSignal`. O texto é componente JSON; no 1.7.10, `IChatComponent`. O brilho aditivo é desenhado por BER.

### 4.5 Observadores

- **Observador inteligente** (`smartObserver`): vê item, fluido ou bloco à frente e compara com filtro. Pulso de 6 ticks. Lê inventários, funis, esteiras e canos.
- **Interruptor de limiar** (`thresholdSwitch`): liga acima de um valor e desliga abaixo de outro (padrões 128 e 64). `LEVEL` 0 a 5 só para o mostrador. Aceita inventário, tanque e `ThresholdSwitchObservable` (vagões, polia).

### 4.6 Display link (`content/redstone/displayLink`)

**Vinculação** (`ClickToLinkBlockItem`): clica no alvo, depois coloca o bloco na fonte, até `displayLinkRange` (64) e na mesma dimensão. Agachado limpa a seleção.

**Ciclo** (`DisplayLinkBlockEntity`): atualização passiva a cada 100 ticks, salvo se a fonte definir outra. Sinal de redstone pausa; ao perder o sinal, a fonte recebe um aviso de reset, usado pelo contador e pelo cronômetro. NBT `TargetOffset`, `TargetLine` e `Source`, com o id e as opções da fonte.

**Reserva de linhas**: o alvo guarda nos dados persistentes qual link ocupa cada linha, para dois links não disputarem a mesma. O 1.7.10 não tem `getPersistentData` em TileEntity; precisa de mapa próprio ou mixin.

**Alvos** (4):

| Alvo | Capacidade | Observação |
|---|---|---|
| Placa | 4 linhas × 15 colunas | canônico escreve frente e verso; 1.7.10 só tem frente |
| Atril | 50 páginas × 256 caracteres | atril **[EFR]**; remove eventos de clique do texto |
| Painel de exibição | 2 linhas por bloco de altura | precisa de rotação |
| Nixie | linha única, 2 caracteres por tubo | |

**Fontes** (26):

| Fonte | Bloco lido | Opções e particularidades |
|---|---|---|
| `death_count` | âncora de renascimento **[AUSENTE]** | total de mortes por objetivo automático |
| `scoreboard` | bloco de comando | objetivo; valor ausente vira 404 |
| `enchant_power` | mesa de encantamento | maior custo possível |
| `redstone_power` | bloco alvo **[EFR]** | número ou barra |
| `nixie_tube` | nixie | sem rótulo quando o alvo também é nixie |
| `item_names` | esteira, depósito, ejetor | até 32 itens |
| `boiler` | tanque com motor a vapor | precisa de mais linhas |
| `accumulate_items` | túneis de andesito e latão | contador; 200 ticks |
| `item_throughput` | túneis de andesito e latão | média de 10 amostras por segundo, minuto ou hora |
| `time_of_day`, `stopwatch` | relógio cuco | 12 ou 24 h; cronômetro a cada 20 ticks |
| `kinetic_speed` | velocímetro | direção opcional |
| `kinetic_stress` | estressômetro | 5 modos |
| `station_summary`, `train_status` | estação | filtro com curinga, colunas 50 e 3 |
| `observed_train_name` | observador de trem | 400 ticks |
| `fill_level` | interruptor de limiar | modo de exibição |
| `count_items`, `list_items`, `count_fluids`, `list_fluids` | observador inteligente | formato; listas sem rótulo |
| `entity_name` | assento | passageiro |
| `current_floor` | contato de elevador | sem rótulo |
| `read_package_address` | observador inteligente | |
| `gauge_status` | medidor de fábrica | |
| `computer` | computadores | só por comando; no pack, OpenComputers |

As demais fontes de valor único aceitam rótulo, menos `current_floor` e `train_status`. O registro é extensível por addon (`api/behaviour/display`).

A interface (`DisplayLinkScreen`) monta controles conforme a fonte e envia um pacote de configuração. O equivalente no pack é ModularUI2 ou `GuiScreen` próprio.

## 5. Decoração

### 5.1 Copycats (`content/decoration/copycat`)

Blocos que assumem a aparência de outro: painel (3 px, 6 direções), degrau (meia altura, 4 direções) e barras (variante interna do painel).

**Aceitação** (`CopycatBlock.getAcceptedBlockState`): bloco sem BlockEntity, que não seja escada, com forma de cubo inteiro. As tags `copycat_allow` e `copycat_deny` passam por cima da regra. O painel também aceita barras e alçapões.

**Interação**: clicar com o material o aplica e consome um. Clicar de novo com o mesmo alterna orientação, eixo ou luz. Vizinhos com o mesmo material copiam a orientação. A chave remove e devolve o item. Com material na outra mão **[BACKHAND]**, já nasce aplicado.

**Delegação**: som, atrito, resistência, dureza, luz, força de encantamento, cor, queda e item do clique do meio seguem o material.

**NBT**: `Material` (BlockState) e `Item`. No 1.7.10 o material é bloco + metadata.

**Renderização** (`CopycatPanelModel`, `CopycatStepModel`): recortam e movem os quads do modelo do material. O 1.7.10 não tem `BakedQuad`. As alternativas são desenhar com `RenderBlocks` e limites reduzidos, que cobre cubos comuns, ou os quads da GTNHLib. Texturas conectadas do material exigem um `IBlockAccess` que finja o material no lugar do copycat.

### 5.2 Portas deslizantes (`content/decoration/slidingDoor`)

| Porta | Movimento |
|---|---|
| Andesito, cobre | dobra |
| Latão, trem, vidro emoldurado | desliza |

Usam as propriedades da porta vanilla mais `VISIBLE`. Enquanto anima, o bloco fica invisível e o BER desenha as folhas; a animação avança 0,15 por tick. O deslocamento é `valor² × 13/16`, com 1/32 para fora. Portas pareadas abrem juntas.

Em contraptions, abrem ao parar ou quando o elevador chega, conforme `DoorControl` (todas, um lado ou nenhuma) definido na estação ou no contato de elevador; a porta do mundo em frente abre junto.

A colisão durante o movimento muda por quadro. No 1.7.10, `addCollisionBoxesToList` com leitura do TileEntity resolve. A porta vanilla 1.7.10 divide o estado entre as duas metades (aberta e direção embaixo, dobradiça em cima), então o `VISIBLE` precisa ir ao TileEntity.

### 5.3 Vigas, suportes e carcaças

- **Viga de metal** (`girder`): `X`, `Z`, `TOP`, `BOTTOM`, `AXIS`, `WATERLOGGED`. Um eixo clicado vira a versão com eixo embutido. A chave altera conexões por aresta (`GirderWrenchBehavior`). Conecta a trilhos, suportes, nixies, placards, muros, lanternas e correntes.
- **Suportes** (`bracket`): madeira e metal, para eixo, engrenagem e cano. Não são blocos independentes: ficam no BlockEntity hospedeiro, NBT `Bracket`.
- **Carcaças** (`encasing`): `EncasingRegistry` associa bloco, carcaça e versão encased. A carcaça não é consumida. `CasingConnectivity` decide a textura conectada.

### 5.4 Escadas de mão e andaimes

Escadas de andesito, latão e cobre podem ficar penduradas umas nas outras. Andaimes dos mesmos três metais não caem e não têm limite de distância. O andaime vanilla é **[AUSENTE]**: subir, descer agachado e a colisão que depende de quem consulta precisam ser escritos. OpenBlocks e outros mods do pack têm andaimes, mas sem essa semântica.

### 5.5 Paletas (`content/decoration/palettes`)

**Pedras** (`AllPaletteStoneTypes`):

| Pedra | Origem no 1.7.10 |
|---|---|
| granito, diorito, andesito, calcita, dripstone, deepslate, tufo | **[EFR]** |
| asurine, crimsite, limestone, ochrum, scoria, scorchia, veridium | próprias do Create |

As próprias têm dureza 1,25, exceto scoria e scorchia, que herdam da blackstone.

**Padrões por pedra**: cortado, polido cortado, tijolos e tijolos pequenos (os quatro com escada, laje e muro), camadas e pilar. Camadas usa textura conectada horizontal; pilar usa eixo e quatro conexões. Todos os membros de uma pedra são intercambiáveis no cortador de pedra **[EFR]**. O pack tem Chisel, que cobre o mesmo papel.

### 5.6 Janelas, vidros e telhas

Janelas de 11 madeiras e três ferros, cada uma com painel.

| Madeira | Situação |
|---|---|
| carvalho, abeto, bétula, selva, acácia, carvalho escuro | 1.7.10 vanilla |
| mangue, cerejeira, bambu | **[EFR]** |
| carmesim, distorcida | **[EFR-OFF]** (`enableCrimsonBlocks` e `enableWarpedBlocks` = false no pack) |

O ferro envelhecido sorteia entre quatro texturas conectadas. As texturas conectadas usam `CTModel` e `ConnectedTextureBehaviour`; no 1.7.10, `ISimpleBlockRenderingHandler` com IIcon por quadrante ou o renderizador da GTNHLib.

As telhas de cobre oxidam e aceitam cera pelos data maps `oxidizables` (18 pares) e `waxables` (24). O Et Futurum tem a interface `IDegradable` para seus cobres; reaproveitá-la nas telhas não foi verificado.

### 5.7 Apito a vapor (`content/decoration/steamWhistle`)

Fixado em tanque com caldeira. Três tamanhos, trocados com a chave, e até 6 extensões. Cada extensão simples soma 1 semitom e a dupla 2. A frequência é `2^(−semitons/12)`. O som é um laço contínuo por tamanho, com transição de volume de 0,25 por tick e alcance 64. O 1.7.10 suporta com `MovingSound`; a faixa de tom do Paulscode é 0,5 a 2, então a oitava grave completa cai no limite.

### 5.8 Legado (`content/legacy`)

O composto cromático no chão transforma-se de três jeitos: cai no vazio e vira shadow steel; fica sobre feixe de farol e vira refined radiance; ou absorve 10 fontes de luz próximas (raio 3, chance de 50% por tick, com linha de visão livre) e vira refined radiance. Também absorve luzes de esteiras e depósitos. Os três itens ficam fora da aba criativa. Todos os ganchos existem em `Item.onEntityItemUpdate`.

## 6. Dados

### 6.1 Loot tables (640)

| Tipo | Quantidade |
|---|---:|
| Solta a si mesmo | 487 |
| Laje, dupla solta 2 | 72 |
| Copia NBT (16 toolboxes, 2 tanques, canhão de esquemas) | 19 |
| Toque suave e Fortuna (minérios de zinco) | 2 |
| Casos especiais | 58 |

Os casos especiais seguem uma regra: a versão transformada devolve o original. Velas tingidas soltam a branca; nixies tingidos, o laranja; blocos encased, o eixo ou cano sem a carcaça; esteira, o conector; funil de esteira, o funil; bogey, a carcaça ferroviária; queimador aceso, o vazio. No 1.7.10, tudo vira `getDrops` e `getPickBlock`.

### 6.2 Tags

81 do namespace `create` (33 de bloco, 38 de item), 63 do comum e 39 do `minecraft`. As que mudam comportamento:

- **Movimento**: `brittle`, `non_movable`, `movable_empty_collider`, `safe_nbt`.
- **Sopro**: `fan_transparent` e os catalisadores `blasting`, `haunting`, `smoking`, `splashing`.
- **Aquecimento passivo**: queimadores, magma **[EFR]**, lava, fogueiras **[AUSENTE]**, fogo.
- **Armazenamento montado**: `simple_mounted_storage` (barril **[EFR]** e shulkers **[EFR]**), `chest_mounted_storage`.
- **Outras**: `windmill_sails` (velas e lã), `copycat_allow`, `copycat_deny`, `wrench_pickup`, `single_block_inventories`.

O dicionário de minérios cobre itens; tags de bloco precisam de conjuntos próprios com metadata, idealmente configuráveis.

### 6.3 Data components para NBT

Os 59 componentes viram chaves de `NBTTagCompound`. Dois cuidados: o nome do componente de ar é `banktank_air`, com o erro de grafia, e a igualdade de componentes participa do empilhamento, assim como o NBT no 1.7.10. Os principais grupos são filtros, trilhos, esquemas, modelador, pacotes, prancheta, controle e varinha.

### 6.4 Encantamentos e dano

Capacity (tanques) e Potato Recovery (canhão) têm peso 10, nível máximo 3 e custo de 15 por nível. No 1.7.10 cada um ocupa um ID fixo de encantamento; o Et Futurum usa 200 a 202 no pack.

| Tipo de dano | Particularidade |
|---|---|
| `crush`, `cuckoo_surprise` | escala sempre com a dificuldade; o segundo é explosão |
| `fan_fire`, `fan_lava` | fogo |
| `mechanical_drill`, `mechanical_roller`, `mechanical_saw` | |
| `potato_cannon` | projétil |
| `run_over` | trem |

São `DamageSource` simples no 1.7.10.

### 6.5 Advancements (102)

`foundation/advancement/CreateAdvancement` define cinco classes: silencioso, normal, ruidoso, especialista e secreto, que variam em aviso, chat e ocultação. `AdvancementBehaviour` guarda o UUID de quem colocou o bloco (`Owner`) e premia só essa pessoa, ignorando jogadores falsos.

Ids, na ordem do código (`AllAdvancements`):

- **Início e andesito**: `root`, `andesite_alloy`, `andesite_casing`, `mechanical_press`, `encased_fan`, `fan_processing`, `saw_processing`, `compacting`, `belt`, `funnel`, `chute`, `mechanical_mixer`, `burner`, `water_wheel`, `windmill`, `shifting_gears`, `millstone`, `super_glue`, `contraption_actors`, `portable_storage_interface`, `wrench_goggles`, `stressometer`, `cuckoo_clock`, `windmill_maxed`, `ejector_maxed`, `pulley_maxed`, `cart_pickup`, `anvil_plough`, `lava_wheel_00000`, `hand_crank_000`, `belt_funnel_kiss`, `stressometer_maxed`.
- **Pacotes**: `cardboard`, `packager`, `stock_ticker`, `frogport`, `table_cloth_shop`, `factory_gauge`, `cardboard_armor`, `package_chute_throw`, `cardboard_armor_trim`.
- **Cobre**: `copper`, `copper_casing`, `spout`, `drain`, `steam_engine`, `steam_whistle`, `backtank`, `diving_suit`, `mechanical_pump_0`, `glass_pipe`, `water_supply`, `hose_pulley`, `chocolate_bucket`, `honey_drain`, `hose_pulley_lava`, `steam_engine_maxed`, `foods`, `diving_suit_lava`, `chained_drain`, `cross_streams`, `pipe_organ`.
- **Latão**: `brass`, `brass_casing`, `rose_quartz`, `deployer`, `precision_mechanism`, `speed_controller`, `mechanical_arm`, `mechanical_crafter`, `crushing_wheel`, `haunted_bell`, `clockwork_bearing`, `display_link`, `potato_cannon`, `extendo_grip`, `linked_controller`, `arm_blaze_burner`, `crusher_maxed_0000`, `arm_many_targets`, `potato_cannon_collide`, `self_deploying`, `fist_bump`, `crafter_lazy_000`, `extendo_grip_dual`, `musical_arm`.
- **Trens**: `sturdy_sheet`, `train_casing_00`, `train`, `conductor`, `track_signal`, `display_board_0`, `track_0`, `train_whistle`, `train_portal`, `track_crafting_factory`, `long_train`, `long_travel`, `train_roadkill`, `red_signal`, `train_crash`, `train_crash_backwards`.

Gatilhos com limiar numérico: ejetor acima de 30 blocos; polia acima de 200; carrinho com 200 blocos ou mais; braço com 10 alvos; órgão com 12 tons; mais de 1.000 trilhos fabricados; trem de 6 vagões; viagem acima de 5.000 blocos.

O 1.7.10 tem `Achievement` e `AchievementPage`: árvore com ícone, título e aviso, sem ocultar nem anunciar por classe. O BetterQuesting do pack é alternativa. O advancement de trims é impossível sem trims.

### 6.6 Receitas

| Tipo | Total | Tipo | Total |
|---|---:|---|---:|
| com forma | 375 | corte | 32 |
| cortador de pedra | 327 | alto-forno | 26 |
| sem forma | 274 | assombração | 22 |
| moagem | 246 | enchimento | 19 |
| trituração | 211 | mistura | 14 |
| implantação | 167 | aplicação | 8 |
| lavagem | 51 | compactação | 7 |
| prensagem | 43 | ferraria | 6 |
| fornalha | 36 | outros | 19 |

Grande parte da moagem, trituração e implantação é compatibilidade com outros mods, condicionada a `mod_loaded`. As receitas de ferraria exigem o molde de netherite, que não existe na mesa do Et Futurum: sua API (`recipes/SmithingTableRecipes.addRecipe`) recebe resultado e dois ingredientes. O alto-forno tem `BlastFurnaceRecipes`.

## 7. Configurações

Classes em `infrastructure/config`. Formato: padrão (mínimo–máximo, quando relevante).

- **`CClient`, geral**: `enableTooltips` true; `enableOverstressedTooltip` true; `explainRenderErrors` false; `fanParticleDensity` 0,5 (0–1); `filterItemRenderDistance` 10 (mín. 1); `mainMenuConfigButtonRow` 2 (0–4) e `OffsetX` −4; `ingameMenuConfigButtonRow` 3 (0–5) e `OffsetX` −4; `ignoreFabulousWarning` false; `rotateWhenSeated` true; `syncRecipeViewerSearch` SYNC_BOTH.
- **`CClient`, névoa, óculos, som e trens**: névoa de mel 1 e de chocolate 1 (0,125–256); overlay X 20, Y 0, cores próprias false, fundo `0xf0100010`, borda `0x505000ff` a `0x5028007f`; `enableAmbientSounds` true; `ambientVolumeCap` 0,1 (0–1); `mountedZoomMultiplier` 3; `showTrackGraphOnF3` e `showExtendedTrackGraphOnF3` false; `showTrainMapOverlay` true; `trainMapColorTheme` RED.
- **`CCommon` / `CWorldGen`**: desligar geração, false. **`CServer`**: `tickrateSyncTimer` 20 (mín. 5).
- **`CRecipes`**: `bulkPressing` false; `bulkCutting` false; `allowBrewingInMixer`, `allowShapelessInMixer`, `allowShapedSquareInPress`, `allowRegularCraftingInCrafter`, `allowStonecuttingOnSaw`, `allowCastingBySpout`, `displayLogStrippingRecipes` true; `maxFireworkIngredientsInCrafter` 9; `lightSourceCountForRefinedRadiance` 10; `enableRefinedRadianceRecipe` e `enableShadowSteelRecipe` true.
- **`CKinetics`, geral**: `disableStress` false; `maxBeltLength` 20 (mín. 5); `maxChainConveyorLength` 32 (5); `maxChainConveyorConnections` 4; `crushingDamage` 4; `maxRotationSpeed` 256 (64); `ignoreDeployerAttacks` CREEPERS; `kineticValidationFrequency` 60 (5); `crankHungerMultiplier` 0,01 (0–1); `minimumWindmillSails` 8; `windmillSailsPerRPM` 8; `maxEjectorDistance` 32; `ejectorScanInterval` 120 (10).
- **`CKinetics`, ventilador**: `fanPushDistance` 20 (5); `fanPullDistance` 20 (5); `fanBlockCheckRate` 30 (10); `fanRotationArgmax` 256 (64); `fanProcessingTime` 150.
- **`CKinetics`, limites de contraption**: `maxBlocksMoved` 2.048; `maxChassisRange` 16; `maxPistonPoles` 64; `maxRopeLength` 384; `maxCartCouplingLength` 32; `rollerFillDepth` 12. O 384 é a altura do mundo moderno; no 1.7.10 a altura é 256.
- **`CKinetics`, regras de contraption**: `survivalContraptionPickup` true; spawner e ametista NO_PICKUP; obsidiana e reinforced deepslate UNMOVABLE; `moveItemsToStorage` true; `harvestPartiallyGrown` false; `harvesterReplants` true; `minecartContraptionInContainers`, `stabiliseStableContraptions`, `syncPlayerPickupHitboxWithContraptionHitbox` e `noDropWhenContraptionReplaceBlocks` false.
- **`CKinetics`, faixas de exibição**: `mediumSpeed` 30; `fastSpeed` 100; `mediumStressImpact` 4; `highStressImpact` 8; `mediumCapacity` 256; `highCapacity` 1.024.
- **`CFluids`**: `fluidTankCapacity` 8; `fluidTankMaxHeight` 32; `mechanicalPumpRange` 16; `hosePulleyRange` 128; `hosePulleyBlockThreshold` 10.000 (mín. −1); `fillInfinite` false; `bottomlessFluidMode` ALLOW_BY_TAG; `fluidFillPlaceFluidSourceBlocks` e `pipesPlaceFluidSourceBlocks` true.
- **`CLogistics`**: `defaultExtractionTimer` 8; `psiTimeout` 60; `mechanicalArmRange` 5; `packagePortRange` 5; `linkRange` 256; `displayLinkRange` 64; `vaultCapacity` 20 (1–2.048); `chainConveyorCapacity` 20; `brassTunnelTimer` 10 (1–10); `factoryGaugeTimer` 100 (5); `seatHostileMobs` true.
- **`CSchematics`**: `creativePrintIncludesAir` false; `maxSchematics` 10; `maxTotalSchematicSize` 256 (16); `maxSchematicPacketSize` 1.024 (256–32.767); `schematicIdleTimeout` 600 (100); `schematicannonDelay` 10; `schematicannonShotsPerGunpowder` 400.
- **`CEquipment`**: `maxSymmetryWandRange` 50 (10); `placementAssistRange` 12 (3); `toolboxRange` 10; `airInBacktank` 900; `enchantedBacktankCapacity` 300; `maxExtendoGripActions` 1.000 (0 = inquebrável); `maxPotatoCannonShots` 200 (0 = inquebrável).
- **`CTrains`**: `trainsCauseDamage` true; `maxTrackPlacementLength` 32 (16–128); `maxAssemblyLength` 128 (5–512); `maxBogeyCount` 20 (1–200); `manualTrainSpeedModifier` 0,75; velocidade 28, em curva 14, aceleração 3; com combustível 40, 20 e 3.

**Estresse** (`CStress`): mapas por bloco, versão "v2". Impacto 8: rodas de trituração, prensa. Impacto 4: mó, misturador, plataforma giratória, bomba, polias, rolamentos, furadeira, serra, implantador. Impacto 2: ventilador, ejetor, fabricador, braço. Impacto 1: transportador de corrente. Capacidade: motor criativo 16.384, motor a vapor 1.024, moinho 512, roda grande 128, roda d'água 32, manivela 8.

O 1.7.10 usa `Configuration` do Forge; não há sincronização automática servidor-cliente, e vários desses valores (alcances, capacidades) precisam dela.

## 8. Mundo

**Zinco** (`infrastructure/worldgen`): veios de 12, 8 por chunk, y uniforme de −63 a 70, em todos os biomas do mundo superior. Pedra dá minério comum; deepslate, a versão deepslate.

**Camadas de pedra** (`LayeredOreFeature`): tamanho 32, raridade 1 em 18. No mundo superior, y −30 a 70, com seis padrões; no Nether, y 40 a 90, com dois.

Algoritmo:

1. Esfera de raio 16; desiste se a origem estiver acima da superfície.
2. Sorteia camadas por peso, sem repetir a anterior, até cobrir a espessura.
3. Sorteia a inclinação do plano, com viés para horizontal (`cbrt`).
4. Para cada bloco, projeta a posição na normal do plano, soma ruído simplex e encontra a camada.
5. Aplica um limite radial próprio da camada, perturbado por ruído, para a borda irregular.
6. Troca só pedra, deepslate ou base do Nether.

Cada camada abaixo está no formato peso × blocos (espessura mínima–máxima). A barra indica alternativas sorteadas por camada; o sinal de mais indica mistura bloco a bloco.

| Padrão | Camadas (`AllLayerPatterns`) |
|---|---|
| `CINNABAR` | 2 × crimsite (2–5); 1 × tufo / deepslate (2–3); 1 × deepslate + tufo (2); 1 × limestone (1–2) |
| `MAGNETITE` | 2 × asurine (2–5); 1 × tufo / deepslate (2–3); 1 × deepslate + tufo (2); 1 × calcita (1–2) |
| `OCHRESTONE` | 2 × ochrum (2–5); 2 × tufo / deepslate (2–3); 2 × dripstone (1–2) |
| `MALACHITE` | 4 × veridium (2–5); 2 × tufo / andesito (2–3); 2 × tufo + andesito (2); 3 × basalto liso (1–2) |
| `SCORIA` | 2 × scoria (2–5); 2 × tufo / andesito (2–3); 1 × tufo + andesito (2); 1 × diorito (1–2) |
| `LIMESTONE` | 1 × passiva; 2 × calcita; 1 × diorito; 2 × limestone (2–4) |
| `SCORIA_NETHER` | 1 × passiva; 2 × scoria (2–5); 1 × blackstone (1–2); 1 × basalto / basalto liso (2–3) |
| `SCORCHIA_NETHER` | 4 × passiva; 8 × scorchia (2–5); 4 × soul soil / soul sand (1–3); 1 × magma; 4 × basalto / basalto liso (2–3) |

`passiva` significa manter o bloco original. Dos acompanhantes, soul sand é vanilla no 1.7.10 e limestone é do próprio Create; os demais são **[EFR]** e estão ligados no pack.

**Decisão em aberto**: o 1.7.10 vai de y 0 a 255. As faixas −63 a 70 e −30 a 70 precisam ser comprimidas. O Et Futurum gera deepslate até y 22 no pack (`deepslateMaxY=22`), e as camadas devem rodar depois dele para não serem sobrescritas. No Nether, camadas passivas mantêm a netherrack.

## 9. Comandos

Raiz `/create`, com atalho `/c` e subgrupo `util` (atalho `u`). No 1.7.10, `CommandBase`, sem árvore Brigadier.

| Comando | Permissão | Função |
|---|---:|---|
| `trains` | 2 | lista ferrovias e trens |
| `train remove`, `train tp` | 2 | remove ou visita um trem por UUID |
| `debuginfo` | 0 | dados para relatório de erro |
| `highlight <pos> [jogadores]` | 0 | marca uma posição |
| `passenger`, `coupling add/remove/removeAll` | 2 | montar entidades; ligar carrinhos |
| `clone`, `glue` | 2 | copiar região com cola; aplicar cola |
| `overlay reset`, `fixLighting`, `rainbowDebug`, `dismissFabulousWarning` | cliente | ajustes locais |
| `util replaceInCommandBlocks` | 2 | troca texto em blocos de comando |
| `util clearRenderBuffers`, `util camera`, `util angle` | cliente | buffers e câmera |

`debugValue`, `killtps` e `debugHats` estão comentados no registro. `test` só existe em desenvolvimento.

## 10. API e impl

- `SimpleRegistry` (`impl/registry/SimpleRegistryImpl`): mapa por identidade com provedores consultados do mais recente ao mais antigo e resultado em cache, inclusive o nulo. A chave é o bloco ou item; no 1.7.10 precisa de bloco + metadata em vários usos.
- `BlockMovementChecksImpl`: cinco perguntas (necessário mover, permitido mover, frágil, preso a uma direção, não sustenta), com verificações externas primeiro e regra padrão depois. A regra padrão depende de classes vanilla; cada `instanceof` precisa de tradução para as classes e metadata do 1.7.10.
- `UnpackingHandler`: padrão, bacia, fabricador (respeita a grade do pedido) e destruidor.
- `OpenPipeEffectHandler`: água apaga fogo; lava queima 3 s; leite limpa efeitos; chá dá Haste por 21 ticks; poção aplica o efeito de 250 mB. Os quatro primeiros rodam a cada 5 ticks.
- `DispenserBehaviorConverter`: adapta comportamentos de ejetor para contraptions, com desativação após erro. O 1.7.10 tem `BlockDispenser.dispenseBehaviorRegistry`.
- `ConnectivityHandler`: montagem de tanques e cofres multibloco (área de fluidos e logística).
- Outros contratos: armazenamento montado, comportamento de movimento, `BoilerHeater`, `BlockSpoutingBehaviour`, `PortalTrackProvider`, requisitos de esquema, `BlockStressValues`.

## 11. Tabela de dependências modernas

| Recurso | Onde é usado | No 1.7.10 / pack |
|---|---|---|
| Cobre, oxidação, cera | telhas, armadura, receitas, lixa | **[EFR]** |
| Deepslate, tufo, calcita, dripstone, basalto | paletas, worldgen | **[EFR]** |
| Granito, diorito, andesito | liga de andesito, paletas | **[EFR]** |
| Netherite e mesa de ferraria | mergulho, receitas | **[EFR]**, sem molde |
| Ametista | movimento em contraptions | **[EFR]** |
| Pepita de ferro | muitas receitas | **[EFR]** |
| Barril, shulker, atril, cortador, alto-forno, defumador | armazenamento, display, receitas | **[EFR]** |
| Bloco alvo, observador, magma, corrente, lanterna, slime | display, vigas, cola | **[EFR]** |
| Mel e colmeias | comida, fluido, dreno | **[EFR]** |
| Madeiras carmesim e distorcida | janelas | **[EFR-OFF]** |
| Bambu, mangue, cerejeira | janelas, papelão | **[EFR]** |
| Mão secundária | 6 equipamentos | **[BACKHAND]**: `BackhandUtils.getOffhandItem` |
| Sino vanilla | dois sinos | **[AUSENTE]** |
| Andaime vanilla | três andaimes | **[AUSENTE]** |
| Fogueiras | catalisadores, aquecimento | **[AUSENTE]** |
| Fogo das almas como bloco | assombração, sino | parcial: estado do fogo no **[EFR]** |
| Âncora de renascimento | fonte de mortes | **[AUSENTE]** |
| Efeito de brilho | dois projéteis | **[AUSENTE]** |
| Trims | texturas, um advancement | **[AUSENTE]** |
| Reinforced deepslate, coral, estante esculpida, velas | config, casos pontuais | **[AUSENTE]** (sem nome no idioma) |
| BlockState | todo o catálogo | metadata estendido ou TileEntity |
| Waterlogging | dezenas de blocos | NeoStates |
| Data components | itens | NBT |
| Tags | regras e receitas | dicionário de minérios + conjuntos próprios |
| Registro dinâmico | projéteis | registro estático ou JSON próprio |
| Loot tables, data maps | drops, combustível | código |
| Advancements | 102 | `Achievement` |
| Atributo de alcance | braço extensor | mixin |
| Pose e tamanho de entidade | furtividade | mixin |
| VoxelShape | todos os blocos não cúbicos | lista de caixas |
| BakedQuad | copycats, CT | `RenderBlocks` ou GTNHLib |
| Brigadier | comandos | `CommandBase` |

## 12. Armadilhas de fidelidade

1. **Encantamentos do canhão**: a dica mostra bônus de Power e Punch, mas a entidade não os aplica. O efeito em dados de Potato Recovery também está marcado como pendente no código; a recuperação real é `0,125 + 0,125 × nível` na entidade. Corrigir isso seria sair do canônico.
2. **Rotação da viga**: `rotate` grava `Z` a partir do próprio `Z`. É um erro do original e precisa de decisão consciente.
3. **Desfazer do modelador**: não implementado no original; a config correspondente está comentada.
4. **Identidade de item**: toda comparação por item no original é por item + metadata no 1.7.10 (frequências, filtros, toolbox, copycat, projéteis).
5. **Espelhamento**: sem `mirror`, varinha, esquemas e contraptions precisam de uma tabela comum de transformações.
6. **Ordem do consumo de ar**: o tanque mais vazio primeiro, não o mais cheio.
7. **Limiar 0 nas configs de ferramenta** significa inquebrável, não desligado.
8. **Reserva de linhas do display** precisa persistir no alvo, ou dois links se sobrescrevem ao recarregar.
9. **Placas**: 15 caracteres por linha coincidem com o limite do 1.7.10, mas o verso não existe.
10. **Portas**: o estado dividido entre metades muda todas as consultas de aberto e dobradiça.
11. **Barra de durabilidade**: o canônico troca a barra pela quantidade de ar; no 1.7.10 a cor fixa da barra exige mixin ou renderizador.
12. **Faixas de altura** do minério e das camadas mudam a abundância percebida.
13. **IDs de encantamento e efeito** são globais e podem colidir no pack.

## 13. Acoplamentos com outras áreas

- **Cinética**: tanques dorsais, painel de exibição, valores de estresse, extensor e luva com o implantador.
- **Fluidos**: apito e caldeira, efeitos de cano aberto, chá e poções.
- **Logística**: filtros, pacotes, funis, armazenamento montado, medidor de fábrica no display link.
- **Contraptions**: regras de movimento, portas, contatos, sinos, toolbox montada, controle remoto.
- **Trens**: portas, contatos de elevador, chapéus, fontes de estação, vigas sob trilhos.
- **Esquemas**: `safe_nbt`, requisitos de material, prancheta como lista de materiais.
- **Renderização**: texturas conectadas, modelos parciais, copycats, BER de portas e nixies.
- **Ponder**: a maior parte de `infrastructure` são cenas que usam estes blocos.

## 14. Complexidade relativa

| Sistema | Nível | Motivo |
|---|---|---|
| Paletas, telhas, janelas | média | volume alto, lógica simples, CT obrigatório |
| Copycats | muito alta | recorte de modelo de qualquer mod, CT e luz |
| Portas deslizantes | alta | animação, colisão, contraptions |
| Vigas e suportes | média | muitas conexões |
| Andaimes | média | física a escrever do zero |
| Apito | média | som contínuo e caldeira |
| Diodos, alavanca, contato, lâmpada | baixa | equivalentes diretos |
| Link e controle remoto | média | rede e teclas |
| Display link | alta | 26 fontes que tocam quase todas as áreas |
| Nixie tube | média | texto e brilho |
| Armaduras e ar | média | overlay e BER |
| Furtividade de papelão | alta | tamanho, olhos e IA por mixin |
| Canhão de batata | média | 25 tipos, animação na mão |
| Toolbox | média | inventário ligado à hotbar |
| Varinha de simetria | alta | espelhamento genérico |
| Modelador de terreno | média | algoritmos portáveis |
| Prancheta | alta | editor de texto e lista de materiais |
| Planta de fabricação | média | entidade e fabricação |
| Sinos | média | base ausente, efeito visual |
| Configs, comandos | baixa | mecânico; sincronização à parte |
| Receitas, tags, loot | média | volume e tradução de ids |
| Advancements | média | 102 gatilhos |
| Worldgen | média | algoritmo portável, alturas a decidir |

## 15. O que não foi lido ou verificado

- `foundation` foi lido só em advancements e no que os sistemas acima usam.
- `api` e `impl` foram listados; apenas display, óculos, canhão, registro, movimento, desempacotamento, efeitos de cano e ejetor foram lidos.
- As cenas do Ponder e o visual fino das telas (posições de widgets) não foram estudados.
- O conteúdo das 1.881 receitas foi contado por tipo, não conferido uma a uma.
- A contagem de estados é um limite inferior, sem `waterlogged` e outras propriedades omitidas.
- Do Et Futurum, foram conferidos nomes, classes e configuração do pack. Não foram testados em jogo nem lidos em profundidade: cera e oxidação via `IDegradable`, fogo das almas, API do cortador de pedra, atril e efeitos de poção.
- Do Backhand foi lida só a assinatura de `BackhandUtils`; o comportamento de uso simultâneo das mãos não foi testado.
- Nada foi compilado nem executado.
