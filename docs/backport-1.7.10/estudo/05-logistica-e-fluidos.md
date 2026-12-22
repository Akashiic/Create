# 05 — Logística e fluidos

Fonte: Create 6.0.11 para Minecraft 1.21.1 (NeoForge). Os caminhos de classe são relativos a `com/simibubi/create`, salvo indicação.
Este documento descreve o que existe e o que falta no 1.7.10. Ele não contém plano de execução.
Convenção: "não verificado" marca o que não foi confirmado no código ou no bytecode.

## 1. Visão geral e mapa das classes principais

A área tem três blocos que compartilham a mesma fundação de inventário, fluido e filtro:

1. **Fluidos** (`content/fluids`): rede de canos por pressão, tanques multibloco com caldeira, spout, drain, polia de mangueira, extremidade aberta e fluidos próprios.
2. **Logística física** (`content/logistics/{chute,depot,funnel,tunnel,vault,crate,itemHatch}`): movimento de itens entre blocos, esteiras e mundo.
3. **Logística de alto nível** (`content/logistics/{box,packager,packagerLink,stockTicker,factoryBoard,packagePort,redstoneRequester,tableCloth}`): pacotes, rede de estoque por UUID, pedidos, promessas e lojas.

| Grupo | Classes centrais | Papel |
|---|---|---|
| Canos | `content/fluids/FluidTransportBehaviour`, `PipeConnection`, `FluidNetwork`, `FluidPropagator`, `FlowSource` | Estado por face, propagação de pressão, transferência |
| Bomba | `content/fluids/pump/PumpBlockEntity` | Origem da pressão |
| Boca aberta | `content/fluids/OpenEndedPipe`, `content/fluids/pipes/VanillaFluidTargets`, `impl/effect/*` | Mundo como fonte ou destino |
| Tanque | `content/fluids/tank/FluidTankBlockEntity`, `BoilerData` | Multibloco e caldeira |
| Processamento | `content/fluids/spout/*`, `content/fluids/drain/*`, `content/fluids/transfer/Generic*` | Encher e esvaziar itens |
| Polia | `content/fluids/hosePulley/*`, `content/fluids/transfer/Fluid{Draining,Filling,Manipulation}Behaviour` | Drenar e encher volumes do mundo |
| Multibloco | `api/connectivity/ConnectivityHandler` | Formação e divisão de tanque e cofre |
| Inventário | `foundation/item/{ItemHelper,SmartInventory}`, `foundation/blockEntity/behaviour/inventory/*` | Extração, inserção, versão de inventário |
| Filtro | `foundation/blockEntity/behaviour/filtering/*`, `content/logistics/filter/*`, `content/logistics/item/filter/attribute/*` | Slot de filtro no bloco e itens de filtro |
| Pacote | `content/logistics/box/{PackageItem,PackageEntity,PackageStyles}` | Item e entidade |
| Empacotador | `content/logistics/packager/*`, `api/packager/*` | Inventário para pacote e o inverso |
| Rede | `content/logistics/packagerLink/{LogisticallyLinkedBehaviour,LogisticsManager,LogisticsNetwork}` | Descoberta, resumo e despacho |
| Medidor | `content/logistics/factoryBoard/*` | Reposição e receita automática |

Relações de fluxo:

- `LogisticsManager` agrega resumos dos `PackagerLinkBlockEntity`; cada link aponta para um `PackagerBlockEntity`, que lê o inventário à sua frente.
- Um pedido vira uma lista de `PackagingRequest`, que cada empacotador converte em itens-pacote endereçados.
- O pacote viaja por esteira, funil, chute, corrente ou trem até um porto ou empacotador cujo endereço casa por glob.

## 2. Sistemas

### 2.1 Rede de canos e propagação de pressão

**Conteúdo.** Cano de fluido, cano de vidro, cano encapsulado em cobre, cano inteligente, válvula e bomba mecânica (`content/fluids/pipes/*`, `content/fluids/pump/*`).

**Modelo.** Não existe entidade global de rede persistida. Cada cano tem um `FluidTransportBehaviour` com um mapa Direção → `PipeConnection`.
Cada conexão guarda um par de pressões (entrada, saída), uma fonte (`FlowSource`), a fonte anterior, um fluxo opcional e uma `FluidNetwork` opcional.

**Fases do comportamento** (`FluidTransportBehaviour`), uma por tick: `WAIT_FOR_PUMPS` → `FLIP_FLOWS` → `IDLE`. A ordem importa: ela dá às bombas um tick para reaplicar pressão depois de uma limpeza.

**Tick no servidor:**
1. Cada conexão inverte o fluxo se a diferença de pressão mudou de sinal e reavalia sua fonte.
2. O cano procura o fluido disponível entre os fluxos de entrada completos.
3. Se há exatamente uma face de origem, o fluido não é devolvido por essa face.
4. Se chegam fluidos diferentes, `FluidReactions.handlePipeFlowCollision` destrói o cano e pode gerar um bloco.
5. Cada conexão inicia, mantém ou encerra seu fluxo; só há sincronização se algo mudou.
6. O progresso visual avança nos dois lados, cliente e servidor.

**Velocidade do fluxo visual** (`PipeConnection`): `1/32 + clamp(pressão/128, 0, 1) * 31/32` por tick. O fluxo é completo ao atingir 1.
Esse progresso não é só visual: a rede de transferência só atravessa fluxos completos, portanto o tempo de enchimento do cano atrasa a chegada real.

**Tipo de fonte** (`PipeConnection.determineSource`, `FlowSource`):
- Face aberta → `OpenEndedPipe`, reaproveitando a instância anterior quando possível.
- Vizinho com capability de fluido → `FlowSource.FluidHandler`.
- Vizinho cano → `OtherPipe`.
- Caso contrário → `Blocked`.

**Transferência** (`FluidNetwork`):
- A rede nasce apenas em uma conexão de entrada cuja fonte é um endpoint.
- `CYCLES_PER_TICK = 16` limita quantos passos de busca em largura ocorrem por tick; após reinício há uma pausa de 2 ticks.
- A taxa é `max(1, pressão_de_entrada/2)` mB por tick.
- Os destinos são reavaliados a cada 40 ticks de jogo.
- A cada tick há uma passada simulada e outra executada.
- A fonte é drenada tanque a tanque buscando fluido e componentes iguais; se falhar, usa a drenagem genérica.
- O volume é dividido igualmente entre as saídas; o resto de 1 mB vai às primeiras, e a divisão repete até acabar o fluido ou todas encherem.
- `accumulatedFill` é um `IdentityHashMap` por handler. Se o port criar um adaptador novo a cada consulta, essa contabilidade quebra: adaptadores precisam de identidade estável.

**Propagação** (`FluidPropagator`):
- `propagateChangedPipe` percorre os canos conectados, zera pressões e recolhe bombas alinhadas para que recalculem.
- O alcance é a configuração `mechanicalPumpRange` (16).
- `validateNeighbourChange` ignora vizinhos que são cano, bomba ou líquido, para evitar tempestade de atualizações.
- `isOpenEnd`: a face é aberta quando o vizinho não é cano com fluxo nem bomba alinhada, não tem lado sólido, não tem capability de fluido e é substituível ou alagável. A tag `fan_transparent` abre exceção ao teste de lado sólido. Alvos de `VanillaFluidTargets` contam como abertos.

**Bomba** (`PumpBlockEntity`):
- A pressão é `|velocidade|`. O sinal da rotação não muda o sentido; a chave inglesa inverte a face.
- A frente empurra e o verso puxa.
- `distributePressureTo` faz uma busca em largura até o alcance e depois uma busca recursiva dos caminhos que chegam a um endpoint.
- A pressão por face é `pressão / max(1, faces_naquela_distância − 1)`: ramificar reduz a vazão.
- Uma bomba oposta bloqueia o caminho; bombas alinhadas não deixam a propagação atravessá-las.
- Blockstate: `FACING` + `WATERLOGGED`. A colocação prefere vizinho conectável, salvo agachado.

**Canos e variantes:**

| Bloco | Propriedades | Estados | Observação |
|---|---|---|---|
| `pipes/FluidPipeBlock` | 6 booleanos + alagado | 128 | Núcleo de 4/16; sem vizinhos, fica reto na direção do olhar |
| `pipes/GlassFluidPipeBlock` | eixo + ALT + alagado | 12 | Chave inglesa em cano reto alterna para vidro e volta |
| `pipes/EncasedPipeBlock` | 6 booleanos | 64 | Invólucro de cobre |
| `pipes/SmartFluidPipeBlock` | face + direção + alagado | 24 | Filtro de fluido |
| `pipes/valve/FluidValveBlock` | direção + eixo + habilitado + alagado | 48 | Ponteiro animado |

Um suporte (`bracket`) congela as conexões do cano. `FluidTransportBehaviour.cacheFlows/loadFlows` preserva os fluxos quando o bloco é trocado por variante; sem isso, abrir a janela esvazia o trecho.

**Válvula** (`pipes/valve/FluidValveBlockEntity`): o ponteiro anda `clamp(|velocidade|/16/20, 0, 1)` por tick. Velocidade positiva abre e negativa fecha; só em 1 a propriedade `ENABLED` fica verdadeira. NBT `Pointer`.

**Reações** (`FluidReactions`):

| Situação | Combinação | Resultado |
|---|---|---|
| Colisão no cano | água + lava | pedregulho |
| Colisão no cano | lava + mel | calcário (limestone) |
| Colisão no cano | lava + chocolate | scoria |
| Derrame | água sobre lava fonte | obsidiana |
| Derrame | água sobre lava corrente | pedregulho |
| Derrame | lava sobre água fonte | pedra |
| Derrame | lava sobre água corrente | pedregulho |

Outros mods podem mudar o resultado por `api/event/PipeCollisionEvent.Flow` e `.Spill`.

**Persistência.** NBT por face com `Pressure` (dois floats), `OpenEnd` e `Flow {Fluid, In, Progress}`; `Progress` só é gravado se incompleto. A `FluidNetwork` não é gravada e se reconstrói.

**Renderização.** `PipeAttachmentModel` escolhe peças por face (conexão, aro, aro parcial, dreno) via ModelData. O dreno aparece quando o vizinho tem fluido e não é polia de mangueira. O líquido em cano de vidro usa Flywheel (`FluidMesh`, raio 3/16) ou BER. Partículas usam distância máxima de 20 blocos.

**Configs** (`infrastructure/config/CFluids`): `mechanicalPumpRange` 16.

### 2.2 Extremidade aberta e efeitos

**Regras** (`content/fluids/OpenEndedPipe`):
- Tem tanque interno de 1000 mB. Trocar de fluido descarta o conteúdo anterior.
- Saída: coloca um bloco-fonte ao juntar 1000 mB; fluidos virtuais somem sem bloco.
- Quando existe efeito registrado e o fluido não tem bloco, apenas 1 mB por chamada é consumido.
- Entrada: remove o bloco-fonte e guarda o que sobra até 1000 mB. Fontes infinitas não são removidas; as demais viram fluido corrente de nível 14.
- Blocos alagados são tratados nas duas direções. Em dimensão ultraquente a água evapora.
- A área de efeito é o bloco de saída estendido 1 para baixo, ou 2 quando a boca aponta para baixo.
- Config `pipesPlaceFluidSourceBlocks` = true. NBT: tanque, `Pulling`, `Location`.

**Alvos vanilla** (`VanillaFluidTargets`): colmeia com nível de mel ≥ 5 dá 250 mB de mel; caldeirão de lava dá 1000 mB; caldeirão de água cheio dá 1000 mB.

**Efeitos padrão** (`impl/effect/*`, registro em `api/effect/OpenPipeEffectHandler`):

| Fluido | Intervalo | Efeito |
|---|---|---|
| Água (tag) | 5 ticks | Apaga entidades, fogo, velas e fogueiras |
| Lava (tag) | 5 ticks | Incendeia por 3 s |
| Leite (tag `c:milk`) | 5 ticks | Remove efeitos |
| Chá | 5 ticks | Pressa por 21 ticks, amplificador 0 |
| Poção | toda chamada | Aplica o conteúdo; efeitos instantâneos com multiplicador 0,5 |

No 1.7.10 existe caldeirão de água em metadados; caldeirão de lava, colmeia e magma vêm do Et Futurum (`BlockLavaCauldron`, `BlockBeeHive`, `BlockMagma` foram confirmados no jar 2.7.6).

### 2.3 Fluidos próprios e poções

**Definições** (`AllFluids`):

| Fluido | Tipo | Viscosidade | Densidade | Queda por bloco | Tick | Busca de declive |
|---|---|---|---|---|---|---|
| Mel | com bloco e balde | 2000 | 1400 | 2 | 25 | 3 |
| Chocolate | com bloco e balde | 1500 | 1400 | 2 | 25 | 3 |
| Poção | virtual | padrão | padrão | — | — | — |
| Chá | virtual | padrão | padrão | — | — | — |

Ambos os fluidos com bloco têm resistência a explosão 100. A névoa é 0xEAAE2F (mel, distância 1/8 × config) e 0x622020 (chocolate, 1/32 × config).
`/home/user/work/inventory.json` informa 9 fluidos, contagem feita por script; `AllFluids` define estes 4 tipos.
Contato com lava: lava fonte vira obsidiana; lava corrente vira calcário (mel) ou scoria (chocolate).
`VirtualFluid` não tem bloco nem balde, mas circula em canos e tanques.

**Poção como fluido** (`content/fluids/potion/PotionFluid*`):
- O fluido leva dois componentes: conteúdo da poção e tipo de garrafa (`REGULAR`, `SPLASH`, `LINGERING`).
- Dois fluidos de poção só se misturam se os dois componentes forem iguais.
- Garrafa com água equivale a 250 mB de água comum, não a poção.
- `PotionMixingRecipes` gera em tempo de execução receitas de mistura aquecida, 1000 → 1000 mB, para cada mistura de poção, de recipiente e de receita de fermentação.

No 1.7.10 as poções são valores de dano do item. A identidade do fluido precisa sair desse dano (mais `CustomPotionEffects` em NBT). A tabela de misturas precisa ser deduzida do suporte de poções, porque não existe registro de misturas enumerável. O Et Futurum fornece `ItemLingeringPotion`, que estende `ItemPotion`.

### 2.4 Tanque de fluido

**Regras** (`content/fluids/tank/FluidTankBlockEntity`, `api/connectivity/ConnectivityHandler`):
- Base quadrada de 1 a 3 blocos; altura até `fluidTankMaxHeight` (32); 8000 mB por bloco (`fluidTankCapacity` 8, em baldes).
- O controlador é o canto mínimo. As demais partes encaminham a capability para ele.
- `formMulti` testa as larguras possíveis e escolhe a que reúne mais blocos; no empate vence a maior. Os fluidos precisam ser iguais.
- `splitMulti` redistribui o fluido entre as partes ao quebrar.
- `FluidTankItem` coloca uma camada inteira de uma vez.
- O item quebrado guarda no máximo o conteúdo de 1 bloco.
- A troca de fluido com a mão só funciona em criativo.
- A luminosidade acompanha o fluido.

**Estados:** `TOP`, `BOTTOM` e `SHAPE` (6 formas de janela) = 24 estados, acima dos 16 metadados vanilla. A chave inglesa liga e desliga as janelas.

**NBT:** `Uninitialized`, `Boiler`, `LastKnownPos`, `Controller`, `Window`, `TankContent`, `Size`, `Height`, `Luminosity`, `ForceFluidLevel`, `LazySync`.

**Sincronização:** `SYNC_RATE` 8 ticks, com nível interpolado no cliente. Sem esse limite, cada mB transferido geraria um pacote.

**Tanque criativo:** aceita qualquer enchimento e nunca esvazia, pois a drenagem é sempre simulada.

**Renderização:** `FluidTankModel` com textura conectada e ocultação de faces internas; `FluidTankRenderer` desenha o líquido com recuo de casco 1/16 + 1/128, tampa de 1/4 e altura mínima de poça de 1/16.

### 2.5 Caldeira

Um tanque vira caldeira quando recebe motor a vapor ou apito (`content/fluids/tank/BoilerData`). O handler comum é trocado por um que só aceita água, tem capacidade nominal de 10000 mB e não permite drenar.

**Algoritmo:**
- A água recebida é amostrada a cada 5 ticks, com 10 amostras.
- Nível de água = arredondamento para cima do suprimento, dividido por 10 (10 mB por tick por nível).
- Nível de tamanho = blocos / 4.
- Nível de calor = soma dos aquecedores sob a base, até 18.
- Nível efetivo = mínimo entre calor, água e tamanho.
- Eficiência = 1 se motores ≤ nível; caso contrário nível / motores.
- Calor passivo (sem calor ativo) rende 1/8, dividido entre os motores.
- Capacidade = eficiência × 16 × max(nível, motores) × capacidade configurada do motor a vapor.

**Aquecedores** (`api/boiler/BoilerHeater`): queimador superaquecido vale 2; aceso normal ou enfraquecendo vale 1; somente fumegante vale 0 (passivo); apagado vale −1. A tag `passive_boiler_heaters` contém os dois queimadores, bloco de magma, lava, fogueiras e fogo.

**Persistência:** `Supply`, `ActiveHeat`, `PassiveHeat`, `Engines`, `Whistles`, `Update`.
**Interface:** óculos mostram as barras de calor, água e tamanho. O mostrador gira de +90° a −55° (`−145 × progresso + 90`).
Conquistas: nível 18 e apitos em 12 tons.

### 2.6 Spout e drain

**Spout** (`content/fluids/spout/SpoutBlockEntity`): tanque de 1000 mB; ciclo de 20 ticks com ação no tick 5; processa o item 2 blocos abaixo, em esteira ou depot; a capability existe em todas as faces menos a inferior.
A ordem de busca de receita é montagem sequencial → receita de enchimento → enchimento genérico (`FillingBySpout`, `GenericItemFilling`).
`api/behaviour/spouting/BlockSpoutingBehaviour` permite despejar em blocos.
NBT: `ProcessingTicks`, `Splash` e três marcadores de conquista. São 20 partículas de respingo.

**Drain** (`content/fluids/drain/ItemDrainBlockEntity`):
- Tanque de 1500 mB, aberto para extração e fechado para inserção externa.
- O item anda 1/8 por tick. Ao cruzar o centro (0,5), se puder ser esvaziado, para e inicia 20 ticks.
- No tick 5 esvazia. Se o fluido inteiro não cabe, o contador volta a 20 e o item espera.
- Ao chegar em 1, tenta sair por funil de esteira, depois por entrada direta de esteira no vizinho, e por fim cai no mundo se o vizinho não tiver lado sólido.
- Capability de item só nos lados horizontais; de fluido em todas as faces menos a superior.
- NBT: `ProcessingTicks`, `HeldItem`.

**Valores de receita** (`src/generated/resources/data/create/recipe/{filling,emptying}`):

| Quantidade | Exemplos |
|---|---|
| 25 mB de poção + farinha de cinza | pólvora (dano), pedra luminosa (visão noturna), redstone (força) |
| 250 mB | mel → garrafa; mel + maçã; leite + pão; chocolate + frutas; lava + base de bolo; chá |
| 500 mB de água + terra | bloco de grama |
| 250 mB genérico | garrafas de água, poção e chá |
| 1000 mB | baldes |

`FluidBottleItemHook` impede encher garrafas de água com fluidos do Create marcados como água.

### 2.7 Polia de mangueira

**Regras** (`content/fluids/hosePulley/*`, `content/fluids/transfer/*`):
- Tanque interno de 1500 mB, mas o mundo só é alterado em blocos inteiros de 1000 mB.
- Só opera parada. O cano liga de um lado e o eixo do outro.
- A busca examina 1024 blocos por tick, dentro de `hosePulleyRange` (128).
- Acima de `hosePulleyBlockThreshold` (10000) o corpo é tratado como infinito, conforme `bottomlessFluidMode`; −1 desativa.
- No modo padrão `ALLOW_BY_TAG`, só água e lava podem ser infinitas (tag `bottomless/allow`).
- Revalidação a partir de 160 ticks, aumentada para limites grandes.
- Drena do mais alto e distante para o mais próximo; enche do mais baixo e próximo.
- Encher um corpo já infinito só é permitido por `fillInfinite` (false).
- NBT: `Offset`, `Tank`, `Infinite`, `LastPos`, `AffectedAreaFrom`, `AffectedAreaTo`.

No 1.7.10, níveis de líquido são metadados e o Forge tem `IFluidBlock` e `BlockFluidClassic`. Baldes finitos de outros mods podem ter quanta diferente de 8, algo que o algoritmo original não prevê.

### 2.8 Fundação de tanques e troca de fluido

- `foundation/blockEntity/behaviour/fluid/SmartFluidTankBehaviour`: tipos `TYPE`, `INPUT` e `OUTPUT`; sincroniza a cada 8 ticks; nível visual com perseguição exponencial 0,25; NBT `<nome>Tanks`.
- `foundation/fluid/CombinedTankWrapper`: ao encher, tenta primeiro tanques que já contêm o mesmo fluido e pode impor variedade (um fluido por tanque).
- `foundation/fluid/FluidHelper`: conversão entre fonte e corrente, som, troca com item na mão.
- As receitas aceitam fluido, tag ou fluido com componentes (tipo `neoforge:components` nos JSON gerados).

### 2.9 Cofre de itens

**Regras** (`content/logistics/vault/*`):
- Prisma horizontal: seção quadrada de 1 a 3 e comprimento até 3 vezes a seção (3, 6 ou 9).
- `vaultCapacity` = 20 pilhas por bloco (configurável de 1 a 2048). O máximo padrão é 81 blocos × 20 = 1620 pilhas.
- Cada bloco mantém seu próprio inventário; o controlador expõe um combinado na ordem comprimento → x → z.
- O handler combinado vem embrulhado em `VersionedInventoryWrapper`, que fornece identificador e versão. Chutes, funis e empacotadores deixam de reler um cofre inalterado.
- Estados: eixo e `LARGE` = 4; cabe em metadados.
- NBT: `Inventory`, `StorageType`, `Size`, `Length`, `Controller`, `LastKnownPos`, `Uninitialized`.
- O conteúdo não vai ao cliente. O cofre não tem tela.
- Comparador: mudanças notificam as seis faces de todo o multibloco.

### 2.10 Caixa criativa

`content/logistics/crate/CreativeCrateBlockEntity` fornece infinitamente o item do filtro e descarta o que recebe. `BottomlessItemHandler` tem 2 slots, o segundo sempre vazio para aceitar inserção.

### 2.11 Chutes

**Conteúdo** (`content/logistics/chute/*`): chute comum e inteligente. Propriedades: `SHAPE` (4) × `FACING` (5) × alagado = 40 estados.

**Regras:**
- Guarda 1 pilha. A extração padrão é de 16 itens; o inteligente usa a quantidade do filtro, ou 64.
- Movimento por tick: `(clamp((empurrão+puxão)/64, −20, 20) + (−4 se resultado ≤ 0)) / 20`. Sem ventilador o item cai a 0,2 por tick; com ar suficiente sobe.
- Na metade do percurso a saída é simulada; o item só atravessa ao final.
- O alcance de puxão vale 3 com força ≥ 128, 2 com ≥ 64 e 1 com ≥ 32; abaixo disso é interpolado.
- Busca de entidades a cada 5 ticks. O ar é recalculado a cada `fanBlockCheckRate` (30).
- O empurrão é dividido entre ramos de entrada; o puxão é somado.
- A chave inglesa alterna janela; bloco industrial de ferro encapsula. Redstone para o inteligente.
- NBT: `Item`, `ItemPosition`, `Pull`, `Push`, `BottomAirFlowDistance`.

### 2.12 Depot e ejetor

**Depot** (`content/logistics/depot/DepotBehaviour`): um item em foco, uma lista de itens chegando e um buffer de saída de 8 slots; o handler expõe 9 slots. Itens se aproximam do centro em 1/4 da distância por tick e ficam prontos abaixo de 1/16. O processador fica 2 blocos acima. NBT `HeldItem`, `OutputBuffer`, `Incoming`.

**Ejetor** (`EjectorBlockEntity`, `EntityLauncher`):
- Estados `CHARGED`, `LAUNCHING`, `RETRACTING`; limiar de pilha regulável por rolagem.
- Velocidade de recarga: `(|velocidade|/256) / raiz(h² + v²)`.
- Trajetória balística com arrasto vanilla (0,91 e 0,98), tempo mínimo de 3 ticks e constantes próprias em `EntityLauncher`.
- Alcance até `maxEjectorDistance` (32), sempre no mesmo eixo do bloco; varredura de colisão a cada 120 ticks.
- O alvo é escolhido no cliente antes de colocar e enviado por `EjectorPlacementPacket`.
- Lançar jogador depende do cliente (`EjectorTriggerPacket`) e do voo de élitro (`EjectorElytraPacket`).
- NBT: `HorizontalDistance`, `VerticalDistance`, `Powered`, `State`, `Lid`, `LaunchedItems`, `EarlyTarget` e derivados.

O Et Futurum expõe `IElytraPlayer`, cuja interface pública só tem a consulta `etfu$isElytraFlying`; iniciar o voo exige outro caminho, não verificado.

### 2.13 Funis

**Blocos** (`content/logistics/funnel/*`):
- `FunnelBlock`: direção (6) × energizado × alagado × extraindo = 48 estados.
- `BeltFunnelBlock`: direção horizontal (4) × energizado × alagado × forma (4) = 64 estados.
- Formas: `RETRACTED`, `EXTENDED`, `PUSHING`, `PULLING`. Materiais: andesito e latão; só o latão tem filtro e quantidade.

**Modos** (`FunnelBlockEntity`): `INVALID`, `PAUSED`, `COLLECT`, `PUSHING_TO_BELT`, `TAKING_FROM_BELT`, `EXTRACT`.

**Regras:**
- Intervalo de `defaultExtractionTimer` (8) ticks.
- Sem filtro de quantidade, extrai 1 item por vez; quando a quantidade não se aplica, 64.
- Extraindo para o mundo, espera o último item sair da área antes de soltar outro.
- Coloca-se como extrator por padrão; agachado, como coletor.
- Vira funil de esteira automaticamente sobre esteira ou bloco com `DirectBeltInputBehaviour`, e volta ao normal se perder a base.
- A chave inglesa troca extração ou forma. Dois funis estendidos frente a frente rendem conquista.
- Coleta por colisão usa a posição projetada da entidade; pacotes precisam estar centralizados (`PackageEntity.centerPackage`).
- `FunnelItem` sempre tenta colocar, sem abrir a tela do bloco clicado.
- NBT `TransferCooldown`. A aba anima por `FunnelFlapPacket`.
- Em contraptions, `FunnelMovementBehaviour` coleta ou extrai em cada posição visitada.

**Aba** (`FlapStuffs`): 4 segmentos com curvatura por seno e intensidades 1, 2, 3 e 1,5; túneis usam as mesmas peças com outro pivô.

### 2.14 Túneis

**Bloco** (`content/logistics/tunnel/BeltTunnelBlock`): eixo × forma (6) = 12 estados. Exige esteira horizontal encapsulada abaixo; senão se destrói. O item do túnel encapsula a esteira ao colocar. A chave inglesa alterna janela e fechado.

**Túnel de latão** (`BrassTunnelBlockEntity`): filtro por lado e 7 modos: `SPLIT`, `FORCED_SPLIT`, `ROUND_ROBIN`, `FORCED_ROUND_ROBIN`, `PREFER_NEAREST`, `RANDOMIZE`, `SYNCHRONIZE`.

- Túneis de latão vizinhos no mesmo eixo formam um grupo, que compartilha o modo e as saídas.
- A pilha fica retida; a primeira distribuição ocorre após 2 ticks e as demais a cada `brassTunnelTimer` (10).
- Saídas com filtro têm prioridade sobre as sem filtro; o item não volta pela entrada.
- Divisão faz passada simulada antes de executar. Modos forçados não entregam nada se alguma saída estiver cheia.
- `SYNCHRONIZE` libera quando todas as entradas do grupo têm item.
- Mão vazia recolhe as pilhas do grupo.
- NBT: `SyncedOutput`, `ConnectedLeft`, `ConnectedRight`, `StackToDistribute`, `StackEnteredFrom`, `DistributionProgress`, `PreviousIndex`, `DistanceLeft`, `DistanceRight`, `FilteredTargets`, `Targets`.

### 2.15 Filtros e atributos

**Slot de filtro** (`foundation/blockEntity/behaviour/filtering/FilteringBehaviour`): NBT `Filter`, `FilterAmount`, `UpTo`. Quantidade 0 significa máximo; as linhas do seletor são "até" e "exatamente". Itens de filtro são consumidos ao inserir e devolvidos ao remover. `SidedFilteringBehaviour` mantém um por face.

**Itens** (`content/logistics/filter/*`):
- **Filtro de lista:** 18 slots, lista branca ou negra, com ou sem comparação de dados. Aceita filtros aninhados.
- **Filtro de atributos:** `WHITELIST_DISJ` (qualquer, padrão), `WHITELIST_CONJ` (todos) e `BLACKLIST`.
- **Filtro de pacote:** casa somente pacotes, por endereço.
- Um item comum no slot compara só o tipo, sem os dados.
- Teste de fluido: o item do filtro é esvaziado virtualmente e o fluido resultante é comparado com componentes. Filtros de atributo e de pacote rejeitam fluidos.
- Dados gravados: itens, respeitar dados, lista negra, modo, atributos `{attribute, inverted}` e endereço.
- Pacote `FilterScreenPacket` com 9 opções, da troca de modo à edição do endereço.

**Atributos** (`content/logistics/item/filter/attribute/*`) e viabilidade no 1.7.10:

| Atributos | Situação no 1.7.10 |
|---|---|
| encantado, encantamento máximo, renomeado, danificado, muito danificado (> 3/4), não empilhável, equipável, combustível, fundível, colocável, consumível, recipiente de fluido | Consulta direta, com API antiga |
| lavável, assombrável, triturável | Dependem das receitas do próprio port |
| defumável, alto-forno, compostável, nível de caixa shulker | Só com Et Futurum (`CompostingRegistry` confirmado) |
| em tag | Dicionário de minérios, com cobertura menor |
| em aba criativa, adicionado por mod | Possível; abas têm conteúdo diferente |
| tem encantamento, cor, fluido, nome, autor de livro | Possível via NBT e dano |
| geração de cópia de livro | Não existe no vanilla 1.7.10 |

### 2.16 Pacotes

**Item** (`content/logistics/box/PackageItem`):
- 9 slots internos. Componentes: conteúdo, endereço, dados de pedido e contexto de pedido.
- Dados de pedido: identificador, índice do link, se é o último link, índice do fragmento, se é o último fragmento e contexto opcional.
- Pacotes não entram em outros pacotes.
- Usar agachado abre; usar em bloco coloca a entidade; segurar e soltar arremessa com curva de arco.

**Casamento de endereço** (`PackageItem.matchAddress`, com cache em `foundation/utility/GlobCache`): vazio só casa com vazio; `*` casa com tudo; depois igualdade; por fim glob nos dois sentidos.

**Estilos** (`PackageStyles`): 4 de papelão (12×12, 10×12, 10×8, 12×10) e 10 raros, com chance de 1/7500.

**Entidade** (`PackageEntity`), que estende `LivingEntity`:
- Vida 5. Imune a queda; destruída por água, explosão e fogo.
- `insertionDelay` começa em 30 e precisa chegar a 0 para o pacote ser aceito por funis; enquanto é centralizado, cai 3 por tick.
- O deslocamento de centralização é 0,2 da distância; a rotação se ajusta a múltiplos de 90°.
- Mão vazia recolhe. Ao destruir, larga o conteúdo e envia `PackageDestroyPacket` com partículas.
- Registro: alcance de rastreamento 10 e atualização a cada 3 ticks (`AllEntityTypes`), com atualização de velocidade.
- NBT `Box`. O pacote de criação leva caixa e movimento.

### 2.17 Empacotador e reempacotador

**Bloco** (`content/logistics/packager/PackagerBlock`): direção (6) × energizado × ligado = 24 estados; o reempacotador tem 12.

**Regras** (`PackagerBlockEntity`):
- Animação de 20 ticks por caixa; um pacote na bandeja e uma fila de saída.
- Lê o inventário do lado oposto à sua face. Interfaces portáteis são recusadas.
- Borda de subida de redstone empacota; mantido energizado, repete no tick lento, exceto se ligado a link.
- O endereço vem de placa adjacente ou de computador; a última placa não vazia vence.
- `attemptToSend` enche até 9 slots, no máximo 64 por slot. Um pacote já existente passa intacto e itens que não cabem em recipientes vão sozinhos.
- Limites de fila por tipo de pedido: jogador 50, redstone 20, reposição 10.
- Desempacotar chama `api/packager/unpacking/UnpackingHandler`: simula tudo e só executa se couber por inteiro. Há tratadores próprios para bacia, montador mecânico e caixa criativa.
- O resumo do inventário só é refeito quando a versão muda. Caixa criativa conta como infinito (1.000.000.000).
- Diferenças entre resumos geram "chegadas", que quitam promessas.
- Comparador 15 enquanto há caixa.
- NBT: `Active`, `AnimationInward`, `AnimationTicks`, `SignAddress`, `ComputerAddress`, `HasComputerAddress`, `HeldBox`, `InsertedBox`, `QueuedExitingPackages`, `LastSummary`.

**Reempacotador** (`repackager/*`, `PackageRepackageHelper`): retém fragmentos até ter todos os índices de link e de fragmento, reordena conforme o contexto e, em pedidos de fabricação, emite uma caixa por receita com identificador novo.

**Identidade de inventário** (`api/packager/InventoryIdentifier`): `Single`, `Pair` (baú duplo), `Bounds` (cofre) e `MultiFace`. Serve para não contar o mesmo inventário duas vezes quando há vários links. No 1.7.10 a tag de inventários de bloco único precisa virar lista ou registro.

### 2.18 Rede logística, links e promessas

**Identidade** (`content/logistics/packagerLink/LogisticallyLinkedBehaviour`): cada bloco tem um UUID de frequência, gerado ao colocar e copiado para o item ao clicar em bloco ligado. Usar o item no ar limpa. NBT `Freq`, `Power`, `Added`.
Os links ativos vivem em cache com expiração de 20 ticks e são renovados no tick lento: só chunks carregados participam.
Redstone 15 desativa o link; potências menores têm prioridade.

**Persistência global** (`LogisticsNetwork`, `GlobalLogisticsManager`): `SavedData` `create_logistics` do overworld, com `Id`, `Promises`, `Links`, `Owner` e `Locked`. Uma rede trancada só aceita o dono. A diferença entre links totais e carregados aparece na interface.

**Resumo** (`LogisticsManager`, `InventorySummary`): dois caches, um exato de 1 tick e um de 20 ticks. O resumo é um mapa por identidade de `Item` para lista de `BigItemStack`, ordenada por quantidade decrescente. Respostas de rede vão em blocos de 100 pilhas.

**Despacho** (`broadcastPackageRequest`):
1. Escolhe um link por inventário identificado e segue a ordem de prioridade.
2. Reserva quantidades do resumo exato e gera um identificador aleatório de pedido.
3. O primeiro link recebe o contexto; o último recebe a marca de final.
4. Se qualquer empacotador estiver ocupado, nada é enviado.
5. Cada empacotador processa até 100 iterações por chamada.

**Promessas** (`RequestPromiseQueue`): itens a caminho, com idade em ticks. Uma chegada abate as mais antigas primeiro; vencidas são removidas na consulta.

**Bloco do link** (`PackagerLinkBlock`): face × direção × energizado × alagado = 48 estados.

### 2.19 Stock ticker e atendente

**Regras** (`content/logistics/stockTicker/*`):
- O atendente é uma entidade sentada ao lado (mesmo nível ou 1 abaixo) ou um queimador de blaze ao lado. É preciso haver exatamente um ticker adjacente.
- Clicar no atendente abre a tela de pedido; clicar no ticker devolve pagamentos ou abre a tela de categorias.
- NBT: `PreviousAddress`, `ReceivedPayments` (27 slots), `Categories`, `HiddenCategories`.
- O cliente pede atualização quando o último resumo tem mais de 15 ticks.

**Tela** (`StockKeeperRequestScreen`):
- Busca por nome, `@mod` e `#tag`.
- Clique pede 1; Ctrl, 10; Shift, uma pilha.
- Até 9 tipos no pedido. Receitas vindas do JEI viram entradas fabricáveis.
- Lista de materiais em prancheta preenche o pedido.
- Caixa de endereço com 25 caracteres e sugestões lidas de pranchetas (linhas iniciadas por `#`) em até 32 blocos.
- Com toalha de mesa ou requisitador na mão, a tela programa o item em vez de enviar.
- O contexto do pedido (`PackageOrderWithCrafts`) guarda pilhas ordenadas e receitas `{pattern, count}`.

O JEI não existe no 1.7.10; o equivalente é o manipulador de sobreposição do NEI.

### 2.20 Medidor de fábrica

**Bloco** (`content/logistics/factoryBoard/*`): face × direção × alagado × energizado = 48 estados. A block entity tem até 4 painéis, um por quadrante, e cada painel é um `FilteringBehaviour` completo. O item precisa estar sintonizado a uma rede.

**Regras** (`FactoryPanelBehaviour`):
- Intervalo `factoryGaugeTimer` = 100 ticks (mínimo 5); após mudança, metade.
- Meta = contagem em itens ou em pilhas. Satisfeito quando estoque ≥ meta; também soma promessas.
- Links descarregados ou redstone suspendem o pedido.
- **Modo receita:** agrega os ingredientes por rede e item, exige todos no resumo exato, envia ao endereço da receita com contexto de fabricação e cria promessa do produto.
- **Modo reposição** (preso a empacotador): pede `meta − promessas − estoque`, até 9 pilhas, limitado ao disponível.
- Até 9 entradas por painel; conexões em até 16 blocos na mesma superfície. A realocação de um painel aceita até 24.
- Expiração de promessa: −1 nunca, 0 equivale a 30 s, 1 a 31 em minutos.
- Não aceita item de filtro como alvo.
- Pode ligar a link de redstone, display link e outros por `FactoryPanelSupportBehaviour`.

**NBT por painel:** `Filter`, `FilterAmount`, `UpTo`, `Timer`, `LastLevel`, `LastPromised`, `LastUnloadedLinks`, `Satisfied`, `PromisedSatisfied`, `Waiting`, `RedstonePowered`, `Targeting`, `TargetedBy`, `TargetedByLinks`, `RecipeAddress`, `RecipeOutput`, `PromiseClearingInterval`, `Freq`, `Craft`, `Promises`.

**Cores de estado:** 0x888898, 0x5B3B3B, 0x9EFF7F, 0x22AFAF e 0x3D6EBD.
**Setas:** traçado com 4 modos de curva e alternativa automática; desenhadas por BER até 64 blocos.
**Pacotes:** configurar, conectar e efeito visual.

### 2.21 Portos de pacotes

**Base** (`content/logistics/packagePort/PackagePortBlockEntity`): 18 slots só de pacotes, `AddressFilter`, `AcceptsPackages`, `Target`. Automação extrai pacotes cujo endereço casa com o do porto (chegadas) e insere os que não casam (saídas).

**Alvos** (`PackagePortTarget`): transportador de corrente ou estação de trem. Alcance `packagePortRange` 5, com tolerância de 2 no servidor. O alvo é escolhido no cliente antes da colocação.

**Frogport** (`frogport/FrogportBlockEntity`): animação de 10 ticks; solta o pacote na metade; descarrega e puxa do inventário abaixo. NBT `PlacedYaw`, `AnimatedPackage`, `Deposit`, `Anticipate`, `Goggles`.

**Caixa postal** (`postbox/*`): 16 cores; 16 estados cada; usada em estações, com armazenamento global enquanto o chunk está descarregado.

### 2.22 Toalhas de mesa e lojas

**Conteúdo** (`content/logistics/tableCloth/*`): 16 cores e 3 metálicas (andesito, latão, cobre). Só ganha block entity quando recebe itens; o indicador é a propriedade `HAS_BE`.

- Exibe até 4 itens. Vira loja quando colocada com pedido programado (`AutoRequestData`) e atendente a até 128 blocos na mesma dimensão.
- Só o dono altera o preço, de 1 a 100 itens.
- O cliente acumula uma lista de compras com dono e rede, e paga no atendente.
- O checkout valida rede, estoque, espaço de pagamento e saldo; simula, executa e então despacha.
- NBT: `Items`, `Facing`, `RequestData`, `OwnerUUID`.

### 2.23 Requisitador de redstone

`content/logistics/redstoneRequester/*`: eixo × energizado = 4 estados. A borda de subida envia o pedido gravado. `AllowPartial` decide se aceita pedido incompleto. Comparador 15 após sucesso. NBT `Powered`, `Success`, `AllowPartial`, `EncodedRequest`, `EncodedAddress`, `Freq`.

### 2.24 Escotilha de itens

`content/logistics/itemHatch/ItemHatchBlock`: direção × aberta × alagada = 16 estados; prende-se à lateral de um inventário.

- Clique deposita a pilha da mão; agachado deposita o inventário principal, sem a barra rápida.
- Agachado com chave inglesa deixa a ação padrão ocorrer.
- Respeita o filtro; ignora itens que não cabem em recipientes, exceto pacotes.
- Insere o que couber e devolve sobras; fica aberta por 10 ticks. Jogadores falsos são ignorados.

### 2.25 Balanceamento e extração de inventário

- `foundation/item/ItemHelper.extract`: modos `EXACTLY` e `UPTO`. O exato faz uma passada simulada completa antes da real.
- `InvManipulationBehaviour` guarda o alvo, usa tick lento de 5 e revalida a cada 64 ticks ou em mudança de vizinho.
- `VersionedInventoryTrackerBehaviour` evita varrer de novo um inventário com mesma identidade e versão.
- `SmartInventory` controla inserção e extração externas e avisa a block entity.
- A extração teórica máxima por slot é `Item.ABSOLUTE_MAX_STACK_SIZE`, usada em chute, túnel, depot, drain e portos. O valor 99 não foi verificado no jar do Minecraft.

### 2.26 Configurações de logística

`infrastructure/config/CLogistics`: `defaultExtractionTimer` 8, `psiTimeout` 60, `mechanicalArmRange` 5, `packagePortRange` 5, `linkRange` 256, `displayLinkRange` 64, `vaultCapacity` 20, `chainConveyorCapacity` 20, `brassTunnelTimer` 10, `factoryGaugeTimer` 100, `seatHostileMobs` true.
`CFluids`: `fluidTankCapacity` 8, `fluidTankMaxHeight` 32, `mechanicalPumpRange` 16, `hosePulleyRange` 128, `hosePulleyBlockThreshold` 10000, `fillInfinite` false, `bottomlessFluidMode` ALLOW_BY_TAG, `fluidFillPlaceFluidSourceBlocks` true, `pipesPlaceFluidSourceBlocks` true.

## 3. Dependências de recursos modernos

### 3.1 Semântica de itens: IItemHandler versus IInventory

| Aspecto | IItemHandler (origem) | 1.7.10 |
|---|---|---|
| Inserir | Devolve o que sobrou; não altera a entrada | `setInventorySlotContents`, com a conta feita por quem chama |
| Simular | Parâmetro booleano | Não existe em `IInventory` |
| Extrair | Quantidade e simulação | `decrStackSize`, sempre real |
| Restrição por face | Handler diferente por face | `ISidedInventory` (`canInsertItem`, `canExtractItem`) |
| Limite | Por slot e por item | `getInventoryStackLimit` global e `isItemValidForSlot` |
| Vazio | `ItemStack.EMPTY` | `null` |
| Aviso de mudança | Interno ao handler | `markDirty` por quem chama |
| Cache | `BlockCapabilityCache` com invalidação | Revalidar o `TileEntity` |

O GTNHLib 0.12.11 fornece uma base parcial, confirmada por `javap`:

- `capability/Capabilities.getCapability` existe para `TileEntity`, `ItemStack` e `Entity`, com face opcional.
- `ItemSink.store` devolve um inteiro; `simulateStore` devolve `OptionalInt`, e a implementação padrão devolve vazio: a simulação é opcional por implementador.
- `ItemSource.pull` recebe predicado e função de quantidade, mas **não tem parâmetro de simulação**.
- `InventoryIterator.extract(int, boolean)` e `insert(ImmutableItemStack, boolean)` têm um booleano que **não é simulação**: em `item/StandardInventoryIterator.extract`, verdadeiro pula o teste `canExtract` e a retirada é sempre real. Tratá-lo como `simulate` move itens de verdade.
- Não existe acesso por índice de slot equivalente a `getSlots`, nem capability de fluido.

Create depende de índice de slot no empacotador, no depot (slot 0 é especial), na bacia e no montador. As interfaces do GTNHLib servem para conversar com outros mods, não como substituto direto do contrato interno.

### 3.2 Semântica de fluidos

As duas versões usam mB, com 1000 por balde e 250 por garrafa; nenhuma conversão é necessária.

| Aspecto | NeoForge | Forge 1.7.10 |
|---|---|---|
| Ação | `FluidAction.SIMULATE` ou `EXECUTE` | Booleano `doFill`/`doDrain`: **verdadeiro executa** |
| Face | Handler obtido por face | `ForgeDirection` em toda chamada |
| Tanques | `getTanks`, `getFluidInTank(i)` | `getTankInfo(face)` → `FluidTankInfo[]`, que pode ser nulo |
| Permissão | `isFluidValid(tanque, pilha)` | `canFill`/`canDrain` por `Fluid`, sem NBT |
| Vazio | `FluidStack.EMPTY` | `null` |
| Dados | Componentes | `FluidStack.tag` |
| Igualdade | `isSameFluidSameComponents` | `isFluidEqual` compara fluido e tag |
| Recipientes | Capability de item | `FluidContainerRegistry` e `IFluidContainerItem` |

As assinaturas de `fill`, `drain`, `canFill`, `canDrain` e `getTankInfo` foram confirmadas em implementações do BuildCraft 7.1.63 (`TileTank`, `PipeTransportFluids`). Nenhum jar do Forge ou do Minecraft 1.7.10 estava disponível, portanto o corpo de `FluidStack` e a possibilidade de retorno nulo são conhecimento geral, não verificado.

Consequência direta: `FlowSource` e `FluidNetwork` sondam tanque por tanque com drenagem de 1 mB simulada. No 1.7.10 isso vira ler `getTankInfo` e chamar `drain(face, pilha, false)`. Blocos que devolvem informações incompletas parecerão vazios.

### 3.3 Dados de item: componentes versus NBT

- Origem: `isSameItemSameComponents` compara mapas tipados. Destino: item, dano e `NBTTagCompound`.
- **Armadilha do dano:** em 1.7.10 o dano é também subtipo (cores, madeiras, poções). "Mesmo tipo, ignorar dados" precisa considerar dano para itens com subtipos e ignorá-lo para itens danificáveis.
- **Armadilha da tag vazia:** `null` e composto vazio não são iguais em `ItemStack.areItemStackTagsEqual`; dados do Create devem remover chaves vazias e a tag inteira.
- **Armadilha do mapa por identidade:** `InventorySummary` usa `Item` como chave; isso continua válido, mas cada lista crescerá com os subtipos por dano.
- **Quantidade em NBT:** `ItemStack.writeToNBT` grava a contagem como byte. `BigItemStack` já grava a contagem à parte, o que deve ser mantido. A conclusão sobre byte é conhecimento geral, não verificada.
- **Rede:** todo codec de pacote precisa de serialização manual; pilhas e NBT têm limite próprio de tamanho.
- **Numeração:** gravar itens por ID numérico em NBT é instável fora do remapeamento do FML, que cobre os registros do mundo, não caches externos.

Componentes do Create nesta área e formato natural em NBT:

| Componente | Conteúdo | Forma em NBT |
|---|---|---|
| `FILTER_ITEMS` | Lista esparsa de slots | Lista `{Slot, item}` |
| `FILTER_ITEMS_RESPECT_NBT`, `FILTER_ITEMS_BLACKLIST` | Booleanos | Byte |
| `ATTRIBUTE_FILTER_WHITELIST_MODE` | Enumeração | String |
| `ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES` | Lista tipada | Lista de compostos com identificador |
| `PACKAGE_CONTENTS` | 9 slots | Lista `{Slot, item}` |
| `PACKAGE_ADDRESS`, `SHOPPING_LIST_ADDRESS` | Texto | String |
| `PACKAGE_ORDER_DATA`, `PACKAGE_ORDER_CONTEXT` | Registro | Composto |
| `AUTO_REQUEST_DATA`, `SHOPPING_LIST` | Registro | Composto, com posição e dimensão |
| `POTION_CONTENTS`, `POTION_FLUID_BOTTLE_TYPE` | Poção e garrafa | Dano e string em `FluidStack.tag` |

### 3.4 Demais recursos

| Recurso | Onde é usado | Equivalente no 1.7.10 |
|---|---|---|
| Blockstates com mais de 16 combinações | Cano (128), funil (48/64), chute (40), link e medidor (48), tanque (24), empacotador (24) | Metadados estendidos do EndlessIDs, blockstates do GTNHLib ou `TileEntity` |
| Alagamento | Quase todos os blocos da área | NeoStates, **somente água** (`setWaterlogged`, `canHoldWater`, `isWaterlogged`) |
| `FluidState` | `OpenEndedPipe`, polia | `NeoStates.fluidAt` com `FluidView` (água e lava); outros fluidos por `IFluidBlock` |
| Invalidação de capability | Todas as block entities com handler | Não existe |
| Tags | Fluidos, aquecedores, inventários, filtros | Dicionário de minérios só para itens; o resto exige registro próprio |
| Data maps | Combustível do queimador | Não existe |
| Receitas em JSON | Encher, esvaziar, misturar | Não existe |
| `SavedData` | `create_logistics` | `WorldSavedData` |
| `LivingEntity` com dados de criação | `PackageEntity` | `EntityLivingBase` com `IEntityAdditionalSpawnData` |
| `VoxelShape` por estado | Funil, medidor, porto | `addCollisionBoxesToList` e caixa única de seleção; vários quadrantes exigem raycast próprio |
| Forma de colisão por entidade | Funil para itens | A entidade é parâmetro de `addCollisionBoxesToList` |
| Ticks agendados com prioridade | Bomba, escotilha | `scheduleBlockUpdate`; prioridade a confirmar |
| ModelData | Cano, tanque, toalha | Acesso ao mundo no renderizador de blocos |
| Mão secundária | Interações com `InteractionHand` | Só com mod; não deve ser requisito |
| Placa com duas faces | Endereço do empacotador | Placa de face única |
| Transferência de receita JEI/EMI | Tela de pedido | NEI |
| Componentes de texto | Óculos, telas | `IChatComponent` e chaves de idioma |
| Élitro | Ejetor | Et Futurum |
| Menus com `StreamCodec` | Filtros, portos, ticker | `Container` com `IGuiHandler`, ou ModularUI2 |

## 4. Armadilhas de fidelidade

**Comportamentos que é fácil perder:**
1. A pressão da bomba cai com ramificações, e a vazão é metade da pressão. Substituir por rede global instantânea muda tempo e divisão.
2. O líquido precisa percorrer cada cano; o progresso controla a transferência.
3. Inverter o sentido de `doFill` ao portar `simulate` duplica fluido sem erro visível.
4. `accumulatedFill` depende da identidade do handler.
5. O drain espera o volume inteiro caber; não esvazia parcialmente.
6. A polia só mexe no mundo em blocos inteiros.
7. A caldeira usa mínimo de três níveis, e excesso de motores reduz a eficiência em vez de falhar.
8. Desempacotar é tudo ou nada.
9. Um pedido inteiro é abortado se um empacotador estiver ocupado.
10. O endereço casa por glob nos dois sentidos.
11. Um cofre compartilhado por vários links conta uma única vez.
12. O filtro simples ignora dados; o de lista tem opção própria; o de fluido compara dados.
13. O funil solta um item por vez no mundo e espera a área esvaziar.
14. Fluxos precisam sobreviver à troca cano ↔ vidro ↔ encapsulado.

**Peculiaridades observadas no código original.** Convém decidir caso a caso entre reproduzir e corrigir:
- `FluidNetwork.keepPortableFluidInterfaceEngaged` testa o tipo do provedor, e não do handler; aparentemente nunca é verdadeiro.
- `InventoryIdentifier.Bounds` do cofre usa canto final um bloco além do limite, com caixa inclusiva.
- `LogisticsManager` anexa inventários identificados depois dos não identificados, na ordem do mapa, o que perde a prioridade por potência.
- `RedstoneRequesterBlockEntity` registra sucesso mesmo quando os empacotadores estão ocupados.
- `BrassTunnelItemHandler` guarda a pilha recebida sem aparar ao limite.
- `PackagerItemHandler.extractItem` ignora a quantidade pedida.
- `FilterItemStack.testDirect` exclui dados de pedido só depois de já exigir igualdade completa, então a exclusão não tem efeito.
- `StockKeeperCategoryEditPacket` não mostrou verificação de permissão além da classe base.
- `FluidHelper` indexa tanques do item pelo índice do tanque do bloco na troca.

**Riscos próprios do 1.7.10:**
- Um `TileEntity` de vizinho pode forçar carga de chunk; buscas de cano, link e polia precisam testar se o chunk está carregado.
- `getTankInfo` é chamado com frequência; alguns mods alocam objetos a cada chamada.
- Um pacote é `EntityLivingBase`: mods que agem sobre todo ser vivo podem afetá-lo.
- O mundo tem altura 256 e Y não negativo; posições codificadas precisam respeitar isso.
- A polia altera muitos blocos; a ordem e as flags de atualização influenciam o desempenho e o escoamento.

## 5. Acoplamentos com outras áreas

| Área | Pontos de contato |
|---|---|
| Fundação | `SmartBlockEntity`, comportamentos, `LerpedFloat`, caixas de valor, óculos, `SimpleRegistry` |
| Cinética | Bomba, válvula, polia, ejetor, motor a vapor, ventilador para chutes, configuração de estresse |
| Esteiras | `DirectBeltInputBehaviour`, `TransportedItemStackHandlerBehaviour`, `BeltProcessingBehaviour`; funis e túneis dependem do invólucro |
| Processamento | Bacia, misturador, montagem sequencial, receitas de encher e esvaziar, montador mecânico |
| Contraptions | Armazenamento montado de cofre, tanque, depot, caixa criativa e toalha; funil móvel; interface portátil |
| Trens e corrente | Portos, caixa postal, buffer offline da estação, `ChainConveyorBlockEntity` |
| Redstone | Links, observador inteligente, display link, comparador |
| Equipamento | Chave inglesa, prancheta (endereços e materiais), óculos |
| Compatibilidade | JEI → NEI, ComputerCraft → OpenComputers, eventos de pacote |
| Renderização | Visuals do Flywheel, `PartialModel`, texturas conectadas, renderização de fluido |

## 6. Complexidade relativa

| Sistema | Complexidade | Motivo |
|---|---|---|
| Camada de inventário e fluido | Muito alta | Tudo depende dela; simulação e identidade não existem nativamente |
| Rede de canos e bomba | Muito alta | Estado distribuído, ordem de fases, interação com mods |
| Medidor de fábrica | Muito alta | Quatro painéis, grafo, promessas, telas e setas |
| Rede logística e ticker | Muito alta | Cache, prioridade, fragmentação, tela extensa, integração com receitas |
| Empacotador e reempacotador | Alta | Atomicidade, contexto de receita, animação |
| Pacote (entidade) | Alta | Física, previsão no cliente, compatibilidade com mods |
| Tanque e caldeira | Alta | Multibloco, 24 estados, textura conectada, integração cinética |
| Extremidade aberta e polia | Alta | Mundo, alagamento, fluidos de terceiros |
| Funis e túneis | Alta | Muitos estados, colisão, sete modos de distribuição |
| Toalha e loja | Alta | Transação, dono, modelo dinâmico |
| Portos | Alta | Alvo externo e animação; depende de corrente e trem |
| Poções como fluido | Alta | Modelo de poção incompatível |
| Ejetor | Alta | Balística, jogador, élitro |
| Chutes | Média | Lógica contida; muitas formas |
| Filtros e atributos | Média | Regras simples; atributos dependem de outros mods |
| Spout e drain | Média | Ciclo simples; tabela de recipientes |
| Cofre | Média | Multibloco já compartilhado com o tanque |
| Depot | Média | Interpolação e processamento |
| Requisitador, escotilha, caixa criativa | Baixa | Pouco estado e regra local |

## 7. O que não foi lido ou verificado

**Não lido ou lido em parte:**
- Fluidos: `IAxisPipe`, `FluidPipeBlockRotation`, classes de partículas, `FluidTankCTBehaviour`, geradores de estado, visual e renderizador da válvula.
- Telas: `StockKeeperCategoryScreen`, `RedstoneRequesterScreen` e menu, `PackagePortScreen` e menu, `FactoryPanelSetItemScreen`; desenho completo de `StockKeeperRequestScreen` e `FactoryPanelScreen`.
- Renderização: `FrogportRenderer`, `FrogportVisual`, `PostboxRenderer`, `TableClothModel`, `TableClothRenderer`, `FactoryPanelModel`, `PackageRenderer`, `PackageVisual`, `WiFiParticle`.
- Detalhes de cada tipo de armazenamento montado, que pertencem à área de contraptions.

**Não verificado:**
- Corpo das classes do Forge e do Minecraft 1.7.10, pois os jars não estavam na máquina.
- Quais adaptadores concretos do GTNHLib implementam `simulateStore`.
- Como iniciar voo de élitro pelo Et Futurum.
- Capacidade do EndlessIDs para 128 estados por bloco em todos os caminhos de renderização.
- Valor de `Item.ABSOLUTE_MAX_STACK_SIZE`.
- Nada foi executado em jogo: todas as conclusões vêm de leitura de código, recursos gerados e assinaturas de bytecode.
