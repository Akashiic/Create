# Plano de execução do backport

**Alvo:** Create 6.0.11 inteiro no Minecraft 1.7.10 (TEOF 7.6, Java 21), com o comportamento do original.
**Branch de base:** `claude/project-thread-9lams0`. Tudo mora em `backport-1.7.10/`.

## Como o port é feito

O Create não é reescrito à mão. Um conversor (`dev/port.py`) leva os 2.024 arquivos originais (Create, Ponder/Catnip e a parte de transformações do Flywheel) para o 1.7.10 trocando só nomes. O que o Minecraft moderno oferece e o 1.7.10 não tem fica numa camada de compatibilidade, `com.akashic.modern`, com a mesma API. Assim as fórmulas e regras do original são o próprio original.

| Pasta | Conteúdo | Quem muda |
|---|---|---|
| `src/modern/java` | Camada de compatibilidade sem dependência de Angelica ou GTNHLib | a frente dona do pacote |
| `src/main/java` | Mixins, desenho, registro, parte da camada que usa Angelica ou GTNHLib | a frente dona do pacote |
| `src/create/java` | Create convertido. **Gerado, nunca editado à mão** | só o conversor |
| `src/create/manual` | Substitutos escritos à mão para arquivos que não convertem | a frente dona do pacote |

Escreve-se a camada antes de recorrer a um substituto manual: cada arquivo em `manual` é um lugar onde o port pode divergir do original. Todo substituto começa com um comentário dizendo por que existe e o que muda.

## Situação

Provado em jogo, no cliente e no servidor dedicado: registro, metadata de 16 bits, modelos e texturas do jar oficial, famílias de blocos com conexões, itens na mão e no inventário.

O código convertido tem **15.272 erros de compilação; 894 dos 2.024 arquivos já compilam**. O número era 25.225 no começo. Ele mede o que falta na camada, mas não mede fidelidade: um arquivo só está pronto depois de provado em jogo.

Ainda não provado: peças girando, block entities no mundo, interação do jogador, rede de pacotes, componentes de item.

## Etapa 1: a camada (frentes paralelas, sem dependência entre si)

| Frente | Entrega | Pacotes da camada |
|---|---|---|
| **1. Eventos, capacidades, configuração e rede** | Barramento de eventos e ciclo de vida, `Capabilities` e a ponte com `IInventory`/`IFluidHandler` do 1.7.10, `ModConfigSpec`, attachments, registros, canal de pacotes | `neoforged.*`, `neoforge.{event,capabilities,common,registries,attachment,network}` |
| **2. Telas** | `GuiGraphics`, `Screen`, widgets, menus e slots, textos formatados, camera, camadas de HUD; Catnip `gui` e `config/ui` | `client.gui.*`, `world.inventory`, `blaze3d.platform` |
| **3. Itens e receitas** | Componentes, `Ingredient`, receitas e o carregador dos JSON, tags por JSON, dicionário de minérios para as tags `c:`, armaduras, comida, encantamentos, abas, ícones `item/generated`, tabelas de drop | `core.component`, `world.item.*`, `tags`, `world.level.storage.loot` |
| **4. Entidades e efeitos** | `EntityType`, dados sincronizados, atributos, efeitos, dano, modelos e desenho de entidades, partículas, sons, `FakePlayer`, vários passageiros por entidade | `world.entity.*`, `network.syncher`, `world.effect`, `world.damagesource`, `client.{model,particle,sounds}`, `core.particles` |
| **5. Fluidos, água em blocos e blocos vanilla ausentes** | `FluidType`, fluidos do Create, poções como fluido, NeoStates para água dentro de blocos, alga seca, fogueira, sino, andaime e o mínimo que o Create usa | `world.level.material`, `neoforge.fluids`, `world.item.alchemy`, blocos vanilla em `world.level.block` |
| **6. Estruturas, comandos e geração de mundo** | `StructureTemplate` e leitura de `.nbt`, comandos Brigadier no 1.7.10, minério de zinco e camadas de pedra em 0–255, `infrastructure/worldgen` e `infrastructure/command` | `world.level.levelgen`, `commands`, `nbt.NbtIo` |
| **0. Integração e cinética** (esta thread) | `AllBlocks` carregando de verdade, block entities e desenho animado, eixo, engrenagens e motor criativo girando; junta as outras frentes e reconverte | `foundation/{block,blockEntity,data}`, `content/kinetics/{base,simpleRelays,motor}`, `Create`, `All*` |

A frente 0 é a única que mexe em `dev/port.py`, `build.gradle` e nas classes `All*`. As outras pedem por mensagem ou usam `dev/regras/<frente>.txt`.

## Etapa 2: o conteúdo

Cada frente começa quando as da coluna "Depende de" entrarem na base.

| Frente | Pacotes do Create | Depende de |
|---|---|---|
| **A. Cinética e processamento** | `content/{kinetics,processing}` | 0, 1, 3 |
| **B. Fluidos e canos** | `content/fluids` | 0, 1, 5 |
| **C. Logística** | `content/logistics` | 0, 1, 2, 3 |
| **D. Contraptions** | `content/contraptions` | 0, 1, 4, 6 |
| **E. Trens** | `content/trains` | D, 2 |
| **F. Equipamento, redstone e decoração** | `content/{equipment,redstone,decoration}` | 0, 2, 3, 4 |
| **G. Schematics** | `content/schematics` | 0, 2, 6 |
| **H. Ponder** | `ponder`, `infrastructure/ponder` | 2, 6; validação final depois de A–F |
| **I. Integrações** | `compat`: NEI no lugar do JEI, OpenComputers no lugar do ComputerCraft, JourneyMap, Waila | 3; depois A e E |

A, B, C, D, F e G podem correr juntas.

## Etapa 3: fidelidade

1. Comparar as propriedades de todos os blocos e itens com as do Create oficial: dureza, som, ferramenta, luz, estados, drops, receitas, stress, geração. Os valores de referência saem de um servidor 1.21.1 com o jar oficial.
2. Percorrer os documentos 02 a 07 do estudo, regra por regra, e marcar cada uma como provada em jogo, divergente ou impossível no 1.7.10.
3. Rodar o TEOF completo, cliente e servidor, com fábricas, trens e contraptions funcionando por horas. Procurar duplicação de itens, travamento, perda ao salvar e queda de desempenho.

## Regras das frentes paralelas

1. Partir da branch de base e trabalhar em branch própria. **Pull requests, só dentro do fork.** Nunca ao repositório oficial.
2. Não enviar mudanças em `src/create/java`. Reconverta à vontade para medir, e antes do commit rode `git checkout backport-1.7.10/src/create/java`. A integração reconverte e envia.
3. Ficar nos pacotes da própria frente. Método novo numa classe do 1.7.10 entra pela interface `*Ext`, no fim do arquivo.
4. Não copiar código da Mojang. Ler o comportamento e escrever a própria implementação. Não incluir arquivo de `assets/` do Create.
5. Commits em nome do Gabriel, em português, pequenos e com o jar compilando.
6. Trazer a base (`git merge`) ao menos uma vez por entrega. Entregar cedo e em partes.
7. Uma entrega diz: erros da própria parte antes e depois, o que foi provado em jogo, com foto, e o que ficou sem teste.

## O que conta como pronto

Uma parte está pronta quando:

- compila sem erros e sem substituto manual desnecessário;
- funciona no cliente e no servidor dedicado, com foto ou registro;
- sobrevive a salvar, sair e voltar, e a descarregar e recarregar o chunk;
- foi comparada com o original, lendo o código, nas regras do documento do estudo;
- não duplica nem perde itens ou fluidos com inventário cheio, quebra do bloco e queda do servidor.

Manias do original são mantidas, exceto quando duplicam itens, travam o jogo ou abrem falha de segurança. Toda exceção vai para `docs/backport-1.7.10/divergencias.md`.

## Riscos

| Risco | Tratamento |
|---|---|
| O registro de erros do Forge trava ao descrever pilhas com classes do port e esconde o erro real | O ponto de entrada já imprime a pilha sozinho. Corrigir de vez é da frente 0 |
| Alguns blocos sumiram do desenho uma vez, em uma de três execuções iguais; suspeita de corrida na montagem de malhas em paralelo | Não resolvido. Repetir a cena muitas vezes na frente 0 |
| 1.7.10 aceita um passageiro por entidade | Sistema próprio de assentos, frente 4, antes de contraptions |
| Vagonetes do 1.7.10 só reconhecem os trilhos vanilla | Mixins no movimento do vagonete, frente D |
| Desempenho sem o Flywheel | O port usa o desenho comum das máquinas, que o original também tem. Medir ao fim de A e de D antes de otimizar |
| Mundo de 0 a 255 e itens vanilla que não existem | Divergência inevitável, registrada em `divergencias.md` |

## Para começar uma frente

    git switch -c <sua-branch> origin/claude/project-thread-9lams0
    cd backport-1.7.10 && dev/ambiente.sh
    ./gradlew createClasspath && dev/erros.py --classes

Leia `dev/README.md`, este plano e o documento do estudo da sua área (`estudo/01` a `07`).
