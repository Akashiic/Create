# 02. Cinética e processamento

Fonte: Create 6.0.11 para Minecraft 1.21.1. Os caminhos de classe são relativos a `com/simibubi/create`. Os números vêm do código, exceto onde está escrito "derivado" (conta feita a partir da fórmula) ou "não verificado".

Convenções usadas abaixo: `rpm` é a velocidade com sinal, `|rpm|` é o módulo, SU é a unidade de stress, `int()` trunca, `ceil()` arredonda para cima, `clamp(x, a, b)` limita x ao intervalo e `lerp(t, a, b)` é a interpolação linear.

## 1. Visão geral e mapa das classes principais

A área tem cerca de 36,4 mil linhas em `content/kinetics`, 5,4 mil em `content/processing`, 100 em `content/materials`, 800 em `foundation/recipe` e 4,9 mil em `foundation/data/recipe`. Ela se divide em quatro camadas:

1. **Rede cinética**: calcula velocidade e stress e os propaga entre block entities vizinhos.
2. **Transporte**: correias e transportadores de corrente, com inventário de posição contínua.
3. **Máquinas**: consomem rotação, aplicam receitas ou agem no mundo.
4. **Receitas**: tipos, formato JSON, busca, montagem sequenciada e dados gerados.

| Papel | Classe |
|---|---|
| Soma de capacidade e consumo | `content/kinetics/KineticNetwork` |
| Registro das redes por mundo | `content/kinetics/TorquePropagator` |
| Regras de conexão e razão de velocidade | `content/kinetics/RotationPropagator` |
| Base de todo bloco cinético | `content/kinetics/base/KineticBlock`, `KineticBlockEntity`, `IRotate` |
| Base das fontes | `content/kinetics/base/GeneratingKineticBlockEntity` |
| Engrenagens (contrato) | `content/kinetics/simpleRelays/ICogWheel` |
| Valores de stress | `api/stress/BlockStressValues`, `infrastructure/config/CStress`, `AllBlocks`, `foundation/data/BuilderTransformers` |
| Correia | `content/kinetics/belt/*`, `belt/transport/BeltInventory` |
| Corrente | `content/kinetics/chainConveyor/*` |
| Bacia e operadores | `content/processing/basin/*` |
| Queimador | `content/processing/burner/*` |
| Receita base | `content/processing/recipe/ProcessingRecipe`, `ProcessingRecipeParams`, `ProcessingOutput` |
| Montagem sequenciada | `content/processing/sequenced/*` |
| Tipos de receita | `AllRecipeTypes` |
| Busca e índice | `foundation/recipe/RecipeFinder`, `foundation/recipe/trie/*` |

Quase todas as máquinas dependem de `SmartBlockEntity` e dos seus behaviours (filtro, valor por scroll, entrada direta de correia, tanque), que pertencem à área de fundação.

## 2. Sistemas

### 2.1 Rede cinética

**Conteúdo.** Não há bloco próprio. O sistema é a lógica compartilhada por todos os blocos cinéticos.

**Soma da rede** (`content/kinetics/KineticNetwork`).
- Cada rede tem um id `long`, um mapa de fontes (capacidade base) e um mapa de membros (impacto base).
- Capacidade real = capacidade base × velocidade gerada em módulo. Consumo real = impacto base × velocidade teórica em módulo.
- A rede está sobrecarregada quando a capacidade é menor que o consumo.
- Membros em chunks não carregados continuam contando: a rede guarda capacidade, consumo e tamanho "não carregados", lidos do NBT de quem carrega primeiro, e os desconta conforme cada membro entra, com piso em 0.
- Com `disableStress` ativo, o conceito inteiro é anulado.

**Velocidade** (`base/KineticBlockEntity`).
- `getTheoreticalSpeed()` devolve a velocidade bruta. `getSpeed()` devolve 0 quando há sobrecarga ou quando o jogo está com ticks congelados. Usar uma no lugar da outra muda o comportamento.
- Conversões: linear = rpm/512 bloco por tick; angular = 0,3 × rpm graus por tick.
- A cada `kineticValidationFrequency` ticks (60) o bloco confere se a sua fonte ainda existe e ainda gira; se não, se desconecta.
- Proteção contra oscilação: cada mudança de ou para zero, ou inversão, soma 5 pontos; cada tick subtrai 1; acima de 128 o bloco quebra.

**Propagação** (`RotationPropagator`), somente no servidor e recursiva.

| Ligação | Condição geométrica | Fator |
|---|---|---|
| Eixo com eixo | faces com eixo voltadas uma para a outra | 1, corrigido pelo modificador de cada face |
| Corrente com corrente | chain drives conectados | razão entre os modificadores dos dois |
| Engrenagem grande com grande | eixos perpendiculares, em diagonal | +1 ou −1, conforme o sinal dos deslocamentos |
| Grande para pequena | mesmo eixo, diagonal no plano | −2 |
| Pequena para grande | mesmo eixo, diagonal no plano | −0,5 |
| Pequena com pequena | adjacentes, mesmo eixo, fora do eixo | −1 |
| Engrenagem grande sobre o controlador de velocidade | exatamente acima, eixo perpendicular | definido pelo controlador |

- A tolerância de comparação é 1e-4.
- Se os sentidos forem opostos, ou se a velocidade resultante passar de `maxRotationSpeed` (256), o bloco recém-ligado é destruído e solta o item.
- Entre duas fontes compatíveis, a mais rápida vence e a rede da mais lenta é absorvida.
- Um ciclo na mesma rede com diferença relativa maior que 1/65536 quebra o bloco.
- Ao remover um bloco, uma busca em largura limpa os dependentes, reúne fontes alternativas possíveis e religa a partir da primeira válida.

**Fontes** (`base/GeneratingKineticBlockEntity`).
- O id da rede é a posição da fonte empacotada em `long`.
- Ao mudar a velocidade gerada: 0 desconecta; sair de 0 cria rede; se já existe fonte mais forte, a menor permanece como contribuinte de capacidade; se a nova for mais forte, vira a fonte. Sinais opostos quebram o bloco.

**Níveis de velocidade** (`base/IRotate`, limites em `CKinetics`).

| Nível | A partir de | Cor | Partículas |
|---|---|---|---|
| NONE | 0 | 000000 | 0 |
| SLOW | 1 | 22FF22 | 10 |
| MEDIUM | 30 | 0084FF | 20 |
| FAST | 100 | FF55FF | 30 |

O nível de stress da rede é médio acima de 50%, alto acima de 75% e sobrecarga acima de 100%.

**Estado persistido.** `Speed`, `NeedsSpeedUpdate`, `Source`, `Sequence{Mode,Value}` e `Network{Id,Stress,Capacity,Size,AddedStress,AddedCapacity}`. Um bloco movido por contraption ignora os dados cinéticos lidos (`wasMoved`).

**Sincronização.** O estado viaja no pacote normal do block entity, só quando muda. O indicador de rotação aparece 2 ticks depois da mudança (`base/KineticEffectHandler`).

**Renderização.** Há dois caminhos: instâncias Flywheel (`base/RotatingInstance`, shader `rotating.vert`) e o renderizador clássico (`base/KineticBlockEntityRenderer`), usado quando não há suporte a visualização.
- O ângulo é função do tempo de render, da velocidade e de uma defasagem por posição, não um acumulador.
- A defasagem é 22,5° quando a soma das duas outras coordenadas é par; senão 11,25° para engrenagem grande e 0 para o resto (`base/KineticBlockEntityVisual`). É isso que encaixa os dentes.
- Em sobrecarga o modelo é tingido de vermelho; na recuperação, de verde.
- O áudio usa tom clamp(|rpm|/256 + 0,45; 0,85; 1).

### 2.2 Tabela completa de stress

Valores por 1 RPM. O total é o valor multiplicado por |rpm|. Fonte: `AllBlocks` e `foundation/data/BuilderTransformers`; a configuração (`CStress`, arquivo `stressValues.v2`) permite trocar cada um.

**Impacto (consumo)**

| Bloco | Impacto | A 256 RPM (derivado) |
|---|---|---|
| shaft, cogwheel, large_cogwheel | 0 | 0 |
| encased shafts e cogwheels (andesite, brass) | 0 | 0 |
| gearbox, clutch, gearshift | 0 | 0 |
| encased_chain_drive, adjustable_chain_gearshift | 0 | 0 |
| belt | 0 | 0 |
| speedometer, stressometer | 0 | 0 |
| gantry_shaft | 0 | 0 |
| sequenced_gearshift, rotation_speed_controller | 0 | 0 |
| flywheel, display_board | 0 | 0 |
| chain_conveyor | 1 | 256 |
| cuckoo_clock, mysterious_cuckoo_clock | 1 | 256 |
| encased_fan | 2 | 512 |
| weighted_ejector | 2 | 512 |
| mechanical_crafter | 2 | 512 |
| mechanical_arm | 2 | 512 |
| turntable | 4 | 1024 |
| millstone | 4 | 1024 |
| mechanical_mixer | 4 | 1024 |
| mechanical_pump | 4 | 1024 |
| hose_pulley | 4 | 1024 |
| mechanical_piston, sticky_mechanical_piston | 4 | 1024 |
| mechanical_bearing, clockwork_bearing | 4 | 1024 |
| rope_pulley, elevator_pulley | 4 | 1024 |
| mechanical_drill, mechanical_saw | 4 | 1024 |
| deployer | 4 | 1024 |
| copper_backtank, netherite_backtank | 4 | 1024 |
| mechanical_press | 8 | 2048 |
| crushing_wheel (cada roda) | 8 | 2048 |

`gantry_carriage` não declara valor em `AllBlocks`, assim como `powered_shaft` e `water_wheel_structural`; sem registro, `BlockStressValues` devolve 0.

**Capacidade (geração)**

| Bloco | Capacidade | RPM de referência | Total (derivado) |
|---|---|---|---|
| hand_crank | 8 | 32 | 256 |
| copper_valve_handle e as 16 tingidas | 8 | 32 | 256 |
| water_wheel | 32 | 8 | 256 |
| large_water_wheel | 128 | 4 | 512 |
| windmill_bearing | 512 | 16, pode gerar menos | 8192 |
| steam_engine | 1024 | 64, pode gerar menos | 16384 por motor com eficiência 1 |
| creative_motor | 16384 | 256, pode gerar menos | 4194304 |

As alavancas tingidas usam a chave da de cobre. O tooltip (`foundation/item/KineticStats`) mostra barras sem óculos e números com óculos. Impacto é "médio" a partir de 4 e "alto" a partir de 8; capacidade, a partir de 256 e 1024.

### 2.3 Transmissões

- **Eixos e engrenagens** (`simpleRelays/*`): propriedades de eixo e água. Uma engrenagem não sobrevive ao lado de outra grande que não seja de eixo compatível (`CogWheelBlock.isValidCogwheelPosition`). Há assistentes de colocação para par pequeno, par grande e engrenagem integrada (`CogwheelBlockItem`). As versões encapsuladas guardam ainda `top_shaft` e `bottom_shaft`.
- **Suporte (bracket)**: `BracketedKineticBlockEntity` acrescenta um bloco decorativo ao mesmo espaço.
- **Gearbox**: a face da fonte vale 1, a oposta −1; nas perpendiculares, −1 se o sentido do eixo for igual ao da fonte, senão 1. Existe um item separado para a versão vertical.
- **Clutch** (`transmission/*`): com redstone, as faces que não são a da fonte passam a valer 0. **Gearshift**: passam a valer −1. A religação é feita por tick agendado de 1 tick, com prioridade máxima.
- **Chain drive** (`chainDrive/*`): partes START, MIDDLE, END e NONE. **Câmbio ajustável**: fator 1 sem sinal; com sinal s, 1 + (s + 1)/16, chegando a 2 com 15.
- **Controlador de velocidade** (`speedController/*`): alvo de −256 a 256, padrão 16. Exige engrenagem grande logo acima e entrega exatamente o alvo.
- **Câmbio sequenciado** (`transmission/sequencer/*`): até 5 instruções.

| Instrução | Máximo | Passo com shift | Padrão | Duração em ticks |
|---|---|---|---|---|
| Girar por ângulo | 360° | 45 | 90 | ceil(alvo / (0,3 × \|rpm × mod\|)) + 2 |
| Girar por distância | 128 | 5 | 5 | ceil(alvo / (\|rpm × mod\| / 512)) + 2 |
| Esperar | 600 | 20 | 10 | o próprio valor |
| Aguardar pulso | n/a | n/a | n/a | até a próxima borda |
| Fim | n/a | n/a | n/a | encerra |

Os modificadores são 2, 1, −1 e −2. O programa padrão é "90 graus, fim". Parado, a saída vale 0. Dispara na borda de subida da redstone, e velocidade 0 cancela. O comparador lê a etapa. A rede leva junto um contexto (tipo e valor) para que rolamentos, pistões e polias parem no ponto exato. NBT: `InstructionIndex`, `InstructionDuration`, `InstructionProgress`, `Timer`, `PrevPowered`, `Instructions`. Pacote: `ConfigureSequencedGearshiftPacket`.

- **Medidores** (`gauge/*`): o ponteiro se aproxima do alvo em 12,5% por tick e treme acima de 1. No velocímetro, 0 a 30 RPM ocupa até 0,45, 30 a 100 até 0,75 e 100 a 256 até 1,125. No de stress, é a fração usada, ou 1,125 em sobrecarga. O de stress envia `GaugeObservedPacket` ao ser olhado, só para conquistas.
- **Eixo de gantry** (`gantry/GantryShaftBlockEntity`): partes SINGLE, START, MIDDLE, END. Sem energia, move o carro a clamp(−rpm/512; −0,49; 0,49) bloco por tick; energizado, passa a rotação para ele com fator 1 ou −1.
- **Volante** (`flywheel/*`): decorativo. A velocidade visual persegue a real de forma exponencial (1/64).

### 2.4 Geradores

- **Motor criativo** (`motor/*`): −256 a 256, padrão 16.
- **Manivela** (`crank/HandCrankBlockEntity`): 32 RPM por 10 ticks a cada clique; agachado inverte; exaustão de 32 × 0,01 por uso.
- **Alavanca de válvula** (`crank/ValveHandleBlockEntity`): ângulo de −180 a 180, padrão 45; dura ceil(ângulo/9,6) + 2 ticks, com espera de 4.
- **Roda d'água** (`waterwheel/*`): rpm = clamp(fluxo, −1, 1) × 8 / tamanho, ou seja, 8 na pequena e 4 na grande. A pequena olha 4 vizinhos; a grande, 12 posições a 2 blocos. Cada posição soma o sinal quando a projeção do fluxo passa de 0,5. Coluna de bolhas conta como fluxo vertical. Reavalia a cada 60 ticks. Aceita troca de madeira, guardada em `Material`; o padrão é spruce. A grande ocupa 3×3 com blocos estruturais que apontam para o centro.
- **Moinho** (`content/contraptions/bearing/WindmillBearingBlockEntity`): rpm = clamp(velas/8, 1, 16), com mínimo de 8 velas, vezes o sentido escolhido.
- **Motor a vapor** (`steamEngine/*`, `content/fluids/tank/BoilerData`):
  - Fica a 2 blocos do eixo, que vira `powered_shaft`.
  - rpm = sentido × 16 × mod. Com eficiência 1 ou mais, mod = 4 (64 RPM); abaixo disso, mod = 1 + min(2, piso(eficiência × 4)), o que dá 16, 32 ou 48.
  - Capacidade base = eficiência × 1024 / mod, de modo que o total é 16384 × eficiência.
  - Nível da caldeira = o menor entre tamanho (blocos/4), água (10 mB por tick por nível) e calor, cada um com teto 18.
  - Calor por bloco abaixo (`content/fluids/tank/BoilerHeaters`): superaquecido 2, aceso ou enfraquecendo 1, latente apenas calor passivo.
  - Eficiência = 1 se os motores não passam do nível; senão nível/motores. Só com calor passivo, 1/8 dividido pelos motores.

### 2.5 Correias

**Propriedades** (`belt/BeltBlock`): inclinação (5), parte (4), capa (2), água (2) e direção horizontal (4), o que dá 320 combinações. Não cabe em 4 bits.

**Montagem** (`belt/item/BeltConnectorItem`).
- Dois cliques em eixos comuns. O primeiro fica guardado no item; agachar apaga. Espera de 5 ticks.
- Os eixos devem ser paralelos, a menos de `maxBeltLength` (20) blocos, alinhados em reta ou diagonal exata, sem deslocamento ao longo do próprio eixo.
- Rotações opostas não ligam. O caminho deve ser substituível ou conter eixo na mesma orientação, que vira polia.
- Correia de eixo vertical (SIDEWAYS) não aceita diagonal.

**Transporte** (`belt/transport/BeltInventory`).
- Velocidade = rpm/480 bloco por tick; 0,533 a 256 RPM (derivado).
- É uma lista ordenada por posição real, com 1 bloco de espaçamento. Cada segmento expõe um slot.
- Pontos de parada no fim, medidos antes da borda: ejetar 0; inserir 0,25; funil 0,5; bloqueado 0,45.
- O item que passa pelo centro do segmento é oferecido à máquina 2 blocos acima. Ela responde passar, segurar ou remover. Só em trechos horizontais e só no servidor.
- Inverter o sentido inverte a lista.
- Ao cair do fim, sai com velocidade mínima de 1/8 e 1/8 para cima.
- Só trechos horizontais e diagonais levam itens.

**Entidades** (`belt/transport/BeltMovementHandler`): exige |rpm| ≥ 1. Mobs recebem lentidão por 10 ticks. Botas de mergulho e agachar anulam o arrasto.

**Interação.** Corante pinta, água limpa, eixo em trecho médio vira polia, casing de andesite ou brass cobre, e a chave desfaz, encurta ou corta. Quebrar um segmento desfaz a correia inteira.

**NBT.** `Controller`, `IsController`, `Length`, `Index`, `Casing`, `Covered`, `Dye` e, só no controlador, `Inventory`. Cada item guarda posição, posição anterior, desvio lateral, segmento de entrada, ângulo, lado de entrada, processamento por ventilador e travas.

**Render.** A textura rola via `scrolling.vert`; os itens são interpolados entre posição anterior e atual.

### 2.6 Transportador de corrente

Classes em `chainConveyor/*`.
- Velocidade na corrente = rpm/360 bloco por tick; no anel, (v / (π × 1,5)) × 360 graus por tick.
- Até 4 conexões, entre 2,5 e 32 blocos, com inclinação de até 45°. Custo: max(round(distância/2,5), 1) correntes.
- A corrente transmite rotação 1:1. Não se coloca outro no entorno 3×3.
- Cada transportador leva até `chainConveyorCapacity` pacotes (20).
- Uma tabela de rotas é trocada entre vizinhos e entradas antigas expiram (100 ticks; 20 para portos). O endereço "*" recebe distância 1000, para ser a última escolha.
- O jogador pode andar pendurado: o cliente conduz o movimento, o servidor valida com prazo de 20 ticks e avisa os demais.
- A mira usa caixas orientadas próprias, porque a corrente não é bloco.
- NBT: `Connections`, `TravellingPackages`, `LoopingPackages`.
- Pacotes: `ChainConveyorConnectionPacket`, `ChainPackageInteractionPacket` e os dois de `ChainConveyorRidingPacket`.

### 2.7 Fórmulas de velocidade e duração das máquinas

| Máquina | Avanço por tick | Trabalho total | Exemplo derivado |
|---|---|---|---|
| Millstone | clamp(int(\|rpm\|/16), 1, 512) | duração da receita | receita 100 a 256 RPM: 7 ticks |
| Crushing wheels | clamp((\|rpm\|/50 × 4) / log2(quantidade), 0,25, 20); sem a divisão depois de aplicar | duração da receita, ou 100; aplica quando restam menos de 20 | depende do tamanho da pilha |
| Mechanical saw | clamp(\|rpm\|/24, 1, 128) | duração (50 padrão) × max(1, quantidade/5); 10 sem receita | aplica com menos de 5 restantes |
| Mechanical press | int(lerp(clamp(\|rpm\|/512, 0, 1), 1, 60)) | ciclo 240, efeito em 120 | 256 RPM: 30 por tick, 8 ticks |
| Mechanical mixer | 1 | desce 20, processa max(log2(int(512/\|rpm\|)) × ceil(duração/100 × 15) + 1, 1), sobe 20 | 256 RPM: 16; 32 RPM: 61 |
| Mechanical crafter | clamp(int(\|rpm\|), 4, 250) | montar 1, exportar 1000 por salto, criar 2000 | 250 RPM ou mais: 4 por salto, 8 para criar |
| Deployer | int(clamp(\|rpm\| × 2, 8, 512)) | estender 1000, recolher 1000, pausa 500 | ver 2.10 |
| Mechanical arm | min(256, \|rpm\|)/1024 da trajetória | 1 por movimento | 256 RPM: 4 ticks; 16 RPM: 64 |
| Encased fan | não depende da rotação | 150 × ((quantidade − 1)/16 inteiro + 1) + 1 | 1 a 16 itens: 151; 64: 601 |
| Broca e serra no mundo | int((\|rpm\|/100)/dureza), entre 1 e 10 | 10 etapas, a cada int(dureza/(\|rpm\|/100)) ticks | n/a |
| Belt | rpm/480 bloco | n/a | 0,533 a 256 RPM |
| Chain conveyor | rpm/360 bloco | n/a | 0,711 a 256 RPM |
| Turntable | 0,3 × rpm graus | n/a | n/a |

Só o misturador declara velocidade mínima, MEDIUM (30 RPM), em `mixer/MechanicalMixerBlock`. Sem duração na receita, o misturador usa fator 1.

### 2.8 Trituração, corte e quebra

- **Millstone** (`millstone/*`): 1 entrada e 9 saídas. Para se alguma saída estiver cheia. Consome 1 item por vez.
- **Rodas trituradoras** (`crusher/*`): duas rodas a 2 blocos, mesmo eixo e sentidos opostos, criam entre elas um bloco controlador invisível. Ele processa a pilha inteira e sorteia as saídas por item. Usa receita de trituração e, na falta, de moagem. Entidades recebem 4 de dano (`crushingDamage`).
- **Serra** (`saw/*`): só processa itens virada para cima; na horizontal, corta blocos. Aceita receitas de corte e de cortador de pedra (`allowStonecuttingOnSaw`), com filtro.
- **Corte de árvores** (`saw/TreeCutter`): confirma que nada acima do corte ainda está apoiado em outro tronco, sobe pelos troncos, desce por raízes e então recolhe folhas cuja distância ao tronco cresce. Cactos, cana, bambu e kelp são cortados em coluna; chorus, em ramificação. Os valores 1/2 (tronco), 1/8 (folhas) e 1/32 (anexos) são a chance de mostrar o efeito de quebra, não a chance de soltar item; os drops são os normais do bloco (`foundation/utility/BlockHelper`).
- **Dano de broca e serra** (`drill/DrillBlock`): min(|rpm|/16, 2) + min(|rpm|/32, 4) + min(|rpm|/64, 4), entre 1 e 10.
- **Em contraption** (`base/BlockBreakingMovementBehaviour`): velocidade de quebra = clamp(|animação|/500, piso, 16), com piso 1/128, 1 em carrinho e 2 em trem. Trava a contraption enquanto quebra. Espera 10 ticks quando o bloco seguinte é de queda. Dano de clamp(6 × v^0,4 + 1, 2, 10).
- **Gerador de pedra** (`drill/CobbleGenOptimisation`): simula a interação de fluidos para não quebrar e recriar o bloco. É otimização, não regra visível.

### 2.9 Prensa, misturador e bacia

- **Prensa** (`press/PressingBehaviour`): atua no chão, na correia ou depot, ou na bacia. A cabeça desce 1, 19/16 ou 22/16 bloco. Um item por ciclo, salvo `bulkPressing`. Na bacia faz compactação e também receitas de bancada com 4 ou 9 ingredientes iguais (`allowShapedSquareInPress`).
- **Misturador**: receitas de mistura, receitas sem forma com mais de um ingrediente (`allowShapelessInMixer`) e poções (`allowBrewingInMixer`).
- **Bacia** (`content/processing/basin/BasinBlockEntity`):
  - 9 slots de entrada, 9 de saída, 2 tanques de entrada e 2 de saída, de 1000 mB cada.
  - A entrada não aceita o mesmo item em dois slots, exceto pelo empacotador (`BasinInventory`).
  - A saída lateral vai para o bloco abaixo do vizinho. A chave escolhe o lado preferido ou o desativa.
  - Se a saída não aceita, o resultado fica em `Overflow` ou `FluidOverflow`, e a operação para até esvaziar.
  - O operador fica 2 blocos acima. Entre receitas possíveis, vence a de mais ingredientes.
  - Primeiro simula tudo, inclusive a saída; depois executa.
  - NBT: `InputItems`, `OutputItems`, `PreferredSpoutput`, `DisabledSpoutput`, `Overflow`, `FluidOverflow`.
- **Itens de colocação** (`content/processing/AssemblyOperatorBlockItem`): clicar no topo de correia, bacia, depot ou ejetor coloca a máquina 2 blocos acima.

### 2.10 Deployer

Classes em `deployer/*`.
- Alcança o bloco a 2 de distância. Modos usar e socar, trocados com a chave na ponta.
- Age por um jogador falso com o UUID e o nome do dono, sem comida, efeitos ou menus. Mortes não dão XP e os drops vão para o inventário dele.
- Itens fora do filtro ou da mão vão para uma lista de excedente, e o ciclo espera esvaziar.
- Quebra: 16 vezes o progresso normal por batida, acumulado entre ciclos.
- Sobre correia ou depot, aplica receita: lixa com prioridade; depois montagem sequenciada (100), aplicação de deployer e manual (50). O evento `DeployerRecipeSearchEvent` deixa outros mods participarem.
- Dois deployers frente a frente, em modo socar, fazem o "fist bump".
- Em contraption também imprime esquemas (`DeployerMovementBehaviour`).
- `ignoreDeployerAttacks` define quem revida: por padrão, creepers o ignoram.
- NBT: `State`, `Mode`, `Timer`, `Powered`, `Owner`, `Inventory`, `HeldItem`, `Overflow`.

**Aplicação manual** (`deployer/ManualApplicationRecipe`): clicar com o item em um bloco do mundo o transforma, preservando propriedades. É assim que se fazem os casings.

### 2.11 Ventilador

- Alcance = lerp(min(|rpm|/256, 1), 3, 20), com limites separados para empurrar e puxar (`fan/IAirCurrentSource`).
- O fluxo é cortado pela forma de colisão, medida em 5 pontos (`fan/AirCurrent`). Alguns blocos sempre deixam passar, por tag.
- A coluna é dividida em segmentos: cada catalisador define o processamento dali em diante.
- Aceleração = |rpm| / 512 / (distância/alcance), ou /4096 agachado; a correção por eixo é limitada a 5 e aplicada em 1/8. Zera a queda.
- Reconstrói a cada 30 ticks e busca entidades a cada 5.

| Tipo | Prioridade | Catalisador | Efeito em entidade |
|---|---|---|---|
| Lavagem | 400 | água | apaga fogo; 2 de dano em enderman, blaze e golem de neve |
| Assombração | 300 | fogo de alma, fogueira de alma, queimador aceso com alma | cegueira 30, lentidão 20; cavalo vira esqueleto após 100 ticks |
| Defumação | 200 | fogo, fogueira, queimador latente ou aceso sem blaze | 2 de dano, 2 s de fogo |
| Fundição | 100 | lava, queimador a partir de enfraquecendo | 4 de dano, 10 s de fogo |

A fundição destrói o item que não tem receita e não resiste ao fogo. Se o resultado também existe na defumação, ele é destruído, o que impede cozinhar comida com lava.

**Bocal** (`fan/NozzleBlockEntity`): empurra ou puxa em esfera, a partir da linha de visão. Puxando mais de 256 entidades, explode com força 2 e as remove.

### 2.12 Braço mecânico

Classes em `mechanicalArm/*`.
- Alcance `mechanicalArmRange` (5). Fases: procurar entrada, ir, procurar saída, ir, dançar.
- Só pega o que cabe em alguma saída. Modos: rodízio, rodízio forçado e preferir o primeiro.
- Os alvos são escolhidos com o item na mão e enviados ao colocar (`ArmPlacementPacket`).
- Tipos de alvo: bacia, correia, queimador, chute, crafter, trituradora, deployer, depot, funil, millstone, empacotador, serra, fogueira, composteira, jukebox e âncora de renascimento.
- A pose é cinemática inversa de dois segmentos, 14/16 e 15/16 (`ArmAngleTarget`).
- Trava o item da correia enquanto se aproxima. Redstone pausa. Jukebox tocando inicia a dança.
- NBT: `InteractionPoints` relativos ao braço, `Phase`, `HeldItem`, `TargetPointIndex`, `MovementProgress`, `Powered`, `Goggles`.

### 2.13 Crafter mecânico

- Cada bloco guarda 1 item e aponta para o próximo. A cadeia começa com todos cheios ou cobertos, ou por pulso.
- A grade é montada pelos saltos e chega à receita com até 9×9 (`AllRecipeTypes.register` amplia o limite).
- Faz receitas comuns se `allowRegularCraftingInCrafter`; foguetes até 9 ingredientes.
- `accept_mirrored` decide se o espelho vale (`crafter/MechanicalCraftingRecipe`).
- Inventários vizinhos podem ser unidos com a chave na aresta (`ConnectedInputHandler`).
- NBT: `Inventory`, `ConnectedInput`, `GroupedItems`, `Phase`, `CountDown`, `Cover`.

### 2.14 Queimador de blaze

| Nível | Quando | Luz | Comparador |
|---|---|---|---|
| NONE | vazio | 0 | 0 |
| SMOULDERING | com blaze, sem combustível | 8 | 0 |
| FADING | menos de 1,25% de 10000, ou seja, menos de 125 ticks | 15 | 1 |
| KINDLED | combustível comum | 15 | 2 |
| SEETHING | combustível especial | 15 | 3 |

- Capacidade 10000 ticks. Reabastece quando restam 500 ou menos; o jogador real pode encher além disso, o jogador falso não.
- Blaze cake dura 3200 no modo especial. Ao acabar, cai para o comum com 5000.
- Combustível comum só entra se não houver especial ativo.
- Ovo arremessado soma 80 ticks. O bolo criativo alterna níveis e fixa.
- Captura clicando em blaze ou em gerador de blaze.
- O queimador vazio aceso com isqueiro é outro bloco, com chama comum (luz 12) ou de alma (luz 9); pá ou água apaga.
- Aquecido aceita de FADING para cima; superaquecido exige SEETHING (`recipe/HeatCondition`).
- NBT: `fuelLevel`, `burnTimeRemaining`, `isCreative`, `Goggles`, `TrainHat`.

### 2.15 Mesa giratória, relógio e materiais

- **Mesa giratória**: gira entidades 0,3 × rpm graus por tick; a câmera do jogador é girada por quadro no cliente (`turntable/TurntableHandler`).
- **Relógio cuco** (`clock/*`): toca às 12h e às 18h30. O misterioso explode com força 3 no meio da animação. Fora de dimensões naturais, os ponteiros correm 24 vezes mais rápido.
- **Pepita de experiência** (`content/materials/ExperienceNuggetItem`): 3 de XP cada; usa a pilha inteira, ou 1 agachado.

### 2.16 Receitas

**Tipos** (`AllRecipeTypes`): 19, sendo 17 próprios e 2 de bancada (tingir toolbox, copiar item).

| Tipo | Entradas | Saídas | Fluidos | Calor | Duração |
|---|---|---|---|---|---|
| crushing | 1 | 7 | não | não | sim |
| milling | 1 | 4 | não | não | sim |
| cutting | 1 | 4 | não | não | sim |
| basin, mixing, compacting | 64 | 4 | 2 e 2 | sim | sim |
| pressing | 1 | 2 | não | não | não |
| splashing, haunting | 1 | 12 | não | não | não |
| deploying, item_application | 2 | 4 | não | não | não |
| filling | 1 | 1 | 1 entrada | não | não |
| emptying | 1 | 1 | 1 saída | não | não |

**Formato.** Campos `ingredients`, `results`, `processing_time` e `heat_requirement`. Itens e fluidos se misturam na mesma lista. Cada resultado tem `id`, `count`, `components` e `chance`; com chance abaixo de 1, o sorteio é por unidade. Aplicação usa ainda `keep_held_item`.

**Regras gerais.** Receitas cujo id termina em `_manual_only` não valem para máquinas. O recipiente do ingrediente (balde, garrafa) volta como sobra.

**Busca.** `RecipeFinder` guarda listas por chave até o recarregamento. A bacia usa um índice em árvore por ingrediente (`trie/RecipeTrie`), com a busca simples como reserva.

**Montagem sequenciada** (`sequenced/SequencedAssemblyRecipe`).
- Uma entrada, um item intermediário, uma sequência de passos e um número de voltas (1 se omitido).
- O progresso (id da receita, passo, fração) fica no próprio item, que não empilha.
- Só o último passo sorteia o resultado, por peso relativo, e não por chance independente.

| Resultado | Entrada | Passos | Voltas | Saída |
|---|---|---|---|---|
| Trilho | dormentes | pepita, pepita, prensar | 1 | certa |
| Mecanismo de precisão | chapa de ouro | engrenagem, engrenagem grande, pepita de ferro | 5 | peso 120 de 150, isto é, 80% (derivado) |
| Chapa resistente | pó de obsidiana | 500 mB de lava, prensar, prensar | 1 | certa |

**Contagem do que é gerado** em `src/generated/resources/data/create/recipe`: 1881 arquivos, 1366 incondicionais e 515 condicionados a outros mods. "Pós-1.7.10" conta as incondicionais que citam ao menos um item vanilla posterior; a lista de itens foi montada à mão, então trate como estimativa.

| Tipo | Total | Incondicionais | Citam item pós-1.7.10 |
|---|---|---|---|
| crafting_shaped | 375 | 375 | 37 |
| stonecutting | 327 | 327 | 7 |
| crafting_shapeless | 274 | 273 | 27 |
| milling | 246 | 47 | 12 |
| crushing | 211 | 53 | 22 |
| deploying | 167 | 167 | 123 |
| splashing | 51 | 17 | 3 |
| pressing | 43 | 7 | 1 |
| smelting | 36 | 16 | 1 |
| cutting | 32 | 2 | 1 |
| blasting | 26 | 6 | 1 |
| haunting | 22 | 20 | 13 |
| filling | 19 | 10 | 2 |
| mixing | 14 | 11 | 4 |
| item_application | 8 | 8 | 0 |
| compacting | 7 | 7 | 4 |
| smithing_transform | 6 | 6 | 6 |
| emptying | 5 | 2 | 1 |
| mechanical_crafting | 4 | 4 | 0 |
| sequenced_assembly | 3 | 3 | 0 |
| outras 5 (lixa, cópia, toolbox, smoking, campfire) | 5 | 5 | 0 |
| **Total** | **1881** | **1366** | **265** |

- Os 515 condicionais miram mods modernos. Só alguns têm versão no alvo (Botania, Thermal, AE2), e com ids diferentes.
- Quase todo o `deploying` é raspar ou encerar cobre oxidado.
- Das incondicionais, muitas dependem de cobre, metal bruto e stonecutter por tag, o que esta contagem não pega.

**Faltas que pesam**, conferidas nas chaves de idioma do Et Futurum Requiem 2.7.6:

| Item | Usado em | Et Futurum |
|---|---|---|
| dried kelp e bloco | conector de correia, funis, túneis, spout, polias | não encontrado |
| campfire, soul campfire | catalisadores do ventilador, alvo do braço | não encontrado |
| lightning rod | transmissor | não encontrado |
| glow ink sac, sea pickle, torchflower, pitcher plant | moagem e assombração | não encontrado |
| respawn anchor | alvo do braço | não encontrado |
| fogo de alma | assombração | há classe de suporte; nome do bloco não verificado |
| andesite, diorite, granite, tuff, calcite, deepslate | liga de andesite e pedras | presente |
| cobre, metais brutos, pepita de ferro, corrente, barril | base do progresso | presente |
| smoker, blast furnace, stonecutter | tipos de receita | presente |

## 3. Dependências modernas e o que o alvo oferece

| Recurso | Onde é usado | No 1.7.10 |
|---|---|---|
| Blockstates com muitas propriedades | correia, câmbios, crafter, engrenagens encapsuladas | metadata de 4 bits; EndlessIDs amplia; GTNHLib tem API de propriedades; o resto vai para o tile |
| Estado e água no mesmo bloco | correia, eixo, engrenagem, manivela | não existe; NeoStates cobre parte, integração não verificada |
| Tick agendado com prioridade | clutch, gearshift | há tick agendado por bloco com prioridade; equivalência não verificada |
| Capabilities de item e fluido | todas as máquinas | IInventory, ISidedInventory, IFluidHandler; GTNHLib tem ItemSource e ItemSink, sem slot com simulação igual |
| Data components | conector, montagem, lixa | NBT do item |
| Data packs e codecs | todas as receitas | não existe; exige carregador próprio |
| Tags | receitas, ventilador, serra | Ore Dictionary cobre itens; blocos e fluidos precisam de registro próprio |
| Data maps | combustível do queimador | não existe; tabela própria |
| Fundição, defumação, corte de pedra | ventilador, serra | só fornalha; Et Futurum tem listas próprias |
| VoxelShape | colisão da correia, corte do fluxo | listas de AABB |
| Forma por entidade | bacia, trituradora | `addCollisionBoxesToList` recebe a entidade |
| Segunda mão | colocação e interação | não existe |
| Interação por item | queimador, casings | `PlayerInteractEvent` |
| Coluna de bolhas | roda d'água | não existe na vanilla; Et Futurum tem bloco |
| Distância da folha ao tronco | corte de árvores | não existe |
| Registro de interação de fluidos | gerador de pedra | não existe |
| Captura de drops de entidade | deployer | há `captureDrops` no Forge; não verificado |
| Atributos e recarga de ataque | deployer | sem recarga; atributos simples |
| Modelos JSON e parciais | tudo que gira | GTNHLib tem modelos JSON |
| Instanciamento com shader | Flywheel | não existe; GTNHLib tem VAO, VBO e shader; convivência com Angelica não verificada |
| Ajuste de passo e gravidade por atributo | correia | `stepHeight` direto na entidade |
| Congelamento de ticks | `getSpeed()` | não existe; a condição some |

## 4. Armadilhas de fidelidade

1. **Duas velocidades.** Consumo usa a teórica; máquinas usam a efetiva. Trocar faz a rede oscilar na sobrecarga.
2. **Id de rede.** `BlockPos.asLong` não existe no alvo. O empacotamento deve ser único em todo o mundo e estável no NBT.
3. **Membros não carregados.** Sem essa conta, a rede entra em sobrecarga falsa ao carregar chunks.
4. **Quebra com drop** em conflito de sentido faz parte do jogo.
5. **Defasagem por posição.** Sem ela os dentes atravessam uns aos outros.
6. **Consumo 0 na correia.** Versões antigas do mod cobravam; esta não.
7. **Processamento 2 blocos acima**, tanto na correia quanto na bacia.
8. **Trituradora aplica com 20 restantes** e muda de velocidade depois disso. A serra tem lógica parecida com 5.
9. **Logaritmos.** O misturador usa log2 inteiro; a trituradora, contínuo. Com 1 item, o log2 é 0, a divisão dá infinito e o avanço fica no teto de 20 por tick. Em ponto flutuante isso funciona; com inteiros, seria divisão por zero.
10. **Chance por unidade** nas receitas comuns, mas **peso relativo** na montagem sequenciada.
11. **Pilha do ventilador.** O tempo cresce a cada 16 itens, não por item.
12. **Item sem receita na lava** é destruído, e comida também.
13. **Prioridade do ventilador**: água vence alma, que vence fumaça, que vence lava.
14. **Alcance pelo sinal.** O ventilador escolhe o limite de empurrar ou puxar pelo sinal da rotação, não pela direção real. Só aparece se os limites forem diferentes.
15. **Queimador especial** termina em 5000 ticks comuns, não em zero.
16. **Bacia não duplica itens** entre slots; sem isso a automação por funil entope.
17. **Saída bloqueada** guarda o resultado e só então para. Descartar ou repetir a receita seria erro.
18. **Dono do deployer.** O jogador falso assume o UUID do dono, o que importa para proteção de terreno.
19. **Bacia em contraption** lê 8 slots de saída, embora o bloco tenha 9 (`BasinMovementBehaviour`). É peculiaridade do original.
20. **Moinho e vapor** têm degraus. Interpolar suavemente muda o balanceamento.
21. **Corte de árvores** depende da distância das folhas. Sem ela é preciso outra regra, e o resultado não será idêntico.
22. **Direção relativa e simulação** nos inventários: o original sempre simula antes; `ISidedInventory` não tem isso.
23. **Licença.** O código é MIT, mas `LICENSE.md` reserva os direitos dos assets em `src/main/resources/assets`. Texturas, modelos e sons exigem autorização ou arte própria.

## 5. Acoplamentos com outras áreas

- **Fundação**: `SmartBlockEntity`, behaviours, valor por scroll, assistentes de colocação, chave, óculos, `LerpedFloat`.
- **Contraptions**: pistões, rolamentos, polias e gantry leem a rede e o contexto sequenciado; broca, serra, deployer, bacia e queimador têm versão móvel; moinho conta velas.
- **Logística**: funis, túneis, depot, ejetor, chute e empacotador usam a correia; a corrente leva pacotes e fala com frogports; o queimador vira atendente junto do stock ticker.
- **Fluidos**: bacia, bomba, polia de mangueira, spout, caldeira e fluido de poção.
- **Trens**: trilho por montagem sequenciada, queimador como condutor, piso de velocidade de quebra.
- **Esquemas**: deployer como impressora.
- **Integrações**: NEI no lugar do JEI, OpenComputers no lugar do ComputerCraft (motor, controlador, câmbio, medidores), Ponder.
- **Conquistas**: várias máquinas as concedem.

## 6. Complexidade relativa

| Sistema | Complexidade | Motivo |
|---|---|---|
| Rede cinética | muito alta | ordem de propagação, chunks parciais, base de tudo |
| Correias | muito alta | inventário contínuo, 320 estados, colisão, sincronia |
| Transportador de corrente | muito alta | rotas, pacotes, mira própria, passageiro |
| Render instanciado | muito alta | Flywheel não existe no alvo |
| Deployer | alta | jogador falso e muitas regras de interação |
| Receitas e carregador | alta | sem data packs, tags ou codecs |
| Bacia e operadores | alta | itens e fluidos com simulação e saída lateral |
| Crafter mecânico | alta | grade 9×9, inventários unidos, animação |
| Braço mecânico | alta | 16 tipos de alvo e cinemática |
| Ventilador | média a alta | fluxo por forma, catalisadores, entidades |
| Vapor | média a alta | depende da caldeira |
| Trituradora | média | controlador invisível e colisão |
| Serra e árvores | média | falta a distância das folhas |
| Câmbio sequenciado | média | contexto precisa chegar às contraptions |
| Montagem sequenciada | média | estado no item, prioridade entre receitas |
| Queimador | média | muitos usos, regras curtas |
| Roda d'água | média | multibloco e leitura de fluxo |
| Prensa, misturador, millstone | média | fórmulas simples, três contextos na prensa |
| Eixos, engrenagens, gearbox, clutch | baixa a média | regras simples sobre a rede |
| Medidores, volante, mesa, relógio, manivela | baixa | pouco estado |

## 7. O que não foi lido ou verificado

- Nada foi compilado nem executado. Todas as fórmulas vêm de leitura; os exemplos derivados não foram medidos em jogo.
- Renderizadores e visuals específicos de cada máquina foram varridos, não lidos linha a linha; os shaders só foram localizados.
- `EncasedCogwheelBlock`, brackets e geradores de blockstate foram lidos parcialmente.
- O conteúdo das receitas condicionais não foi conferido uma a uma.
- A lista de itens posteriores ao 1.7.10 foi montada à mão e pode errar em poucos casos.
- A presença no Et Futurum foi inferida pelas chaves de idioma, sem conferir se cada bloco está ativo no modpack.
- Não foram testados: EndlessIDs com metadata estendido, NeoStates com blocos de terceiros, VAO e shader da GTNHLib com Angelica, prioridade de tick agendado e captura de drops no Forge 1.7.10.
- A fluidez da corrente com passageiro em servidor não foi avaliada.
