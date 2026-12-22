# 01. Ambiente alvo: TEOF 7.6 em Minecraft 1.7.10

Fonte: `TEOF-7.6-MANUAL.zip`, configs e bytecode dos jars. Os itens marcados **[testado]** foram executados em um servidor 1.7.10 dedicado, montado só para este estudo com Forge 10.13.4.1614, lwjgl3ify, UniMixins, GTNHLib, FalsePatternLib, ChunkAPI, EndlessIDs e Hodgepodge, todos nas versões e com as configs do pack. O pack completo não foi iniciado e nada foi testado no cliente.

## 1. Base de execução

| Item | Valor | Evidência |
|---|---|---|
| Minecraft / Forge | 1.7.10 / 10.13.4.1614 | `patches/net.minecraftforge.json` |
| Java | 21, obrigatório | `patches/com.akashic.teof.java21.json` e `!AkashicJava21Only-1.0.0.jar` |
| Carregamento | RetroFuturaBootstrap no lugar do LaunchWrapper | `mainClass` em `patches/net.minecraftforge.json` |
| LWJGL | 3.4.3, com a API 2 redirecionada pelo lwjgl3ify 3.1.2 | `patches/org.lwjgl3.json` |
| Mixin | UniMixins 0.3.1 (Mixin 0.8.7 com MixinExtras) | manifesto do jar |
| Jars em `mods/` | 234, dos quais 87 declaram coremod e 56 têm configs de mixin na raiz | varredura dos jars |

O lwjgl3ify exige `-Djava.system.class.loader=com.gtnewhorizons.retrofuturabootstrap.RfbSystemClassLoader`; sem isso o servidor não inicia **[testado]**.

## 2. Java 21 como único alvo

A recomendação é trabalhar **só com Java 21, no cliente e no servidor**. O pack já o exige, e o Create original também é escrito em Java 21.

- Um mod de teste com `record` e record pattern, compilado para bytecode 21, foi carregado pelo FML e rodou no servidor **[testado]**. Não é preciso rebaixar bytecode nem abrir mão da sintaxe usada no original.
- Consequência: o mod não abrirá em instalações 1.7.10 com Java 8 e sem lwjgl3ify.

## 3. Compilação

O mod de teste compilou com Gradle 8.14.3 e RetroFuturaGradle 1.4.6 **[testado]**. O RetroFuturaGradle precisou de JDK 8 (recompilar o Minecraft), JDK 17 (decompilador) e JDK 21 (o mod). GTNHLib 0.12.11, ModularUI2 2.3.85, Angelica 2.2.57, lwjgl3ify 3.1.2 e UniMixins 0.3.1 existem no Maven da GTNH. Os jars próprios (NeoStates e outros `Akashic*`) só estão no pack.

O fork é um projeto NeoForge. O build de 1.7.10 é incompatível com ele e terá de viver separado, em outra branch ou diretório.

## 4. Estados de bloco: o maior limite do 1.7.10 está resolvido

O 1.7.10 guarda 4 bits de metadata por bloco; 196 blocos do Create passam de 16 estados (documento 06). O EndlessIDs do pack amplia para 16 bits e já está ligado (`extendBlockItem=true`).

| Teste **[testado]** | Resultado |
|---|---|
| Gravar e ler metadata 0, 15, 16, 63, 319, 4095, 40000 e 65535 | os oito valores voltaram iguais |
| Gravar 319, salvar, reiniciar o servidor e reler | 319 |
| Mesmo teste sem EndlessIDs e ChunkAPI | falha: só os 4 bits baixos sobrevivem |

- A correia, o pior caso, tem 320 combinações e cabe.
- **EndlessIDs vira dependência obrigatória** se o port usar metadata estendida. Sem ele os estados são truncados em silêncio, sem erro.
- O pack reserva 32 mil IDs de bloco (`extraBlockIDBits=3`) e 64 mil de item. O Create traz 643 blocos. Quantos IDs o pack já consome não foi medido.
- Falta testar no cliente: sincronização do chunk, renderização pela Angelica (que tem uma classe `EndlessIDsCompat`) e a ferramenta de cópia de outros mods, que pode assumir 4 bits.

O GTNHLib acrescenta uma camada de propriedades nomeadas sobre metadata ou tile entity (`blockstate.core.BlockProperty`, `BlockPropertyRegistry`), inclusive com transformação geométrica (`TransformableProperty`).

## 5. O que cada biblioteca resolve

| Biblioteca | Resolve | Não resolve |
|---|---|---|
| GTNHLib 0.12.11 | blockstates e modelos JSON (`variants`, `multipart`, `uvlock`), VAO, VBO, shader, eventos, rede básica | OBJ e composite via JSON, itens 3D que não são blocos, simulação completa de inventário, fluidos |
| Angelica 2.2.57 | malhas em cache e instancing para tile entities por API pública, oclusão ambiente | rotação na GPU, luz por seção e malhas aninhadas das contraptions |
| ModularUI2 2.3.85 | sincronização de telas e widgets | o visual das telas do Create |
| GeckoLib 1.0.4 | modelos e animação Bedrock | não lê os modelos do Create, que anima por fórmula; não ajuda neste port |
| UniMixins 0.3.1 | mixins modernos com MixinExtras | |
| EndlessIDs 1.7.4 | metadata de 16 bits, IDs, DataWatcher | |
| NeoStates 0.1.0-alpha.10 | alagamento de blocos: `isWaterlogged`, `setWaterlogged`, `canHoldWater`, `fluidAt` | só expõe água e lava |
| Et Futurum 2.7.6 | cobre, deepslate, ametista, netherite, observador, mel, cortador de pedra | ver seção 6 |
| Backhand 1.9.2 | mão secundária | equivalência dos eventos não verificada |
| Hodgepodge 2.8.10 | limite de NBT e de pacote em 256 MiB (configurado) | |
| JourneyMap 6.0.2 | API v2, a mesma geração usada pelo mapa de trens do Create | |
| NEI 2.9.17 | lugar das 23 categorias JEI | |
| OpenComputers 1.12.61 | lugar do ComputerCraft, que não está no pack | modelo de eventos diferente |

Detalhes no documento 07, seção 2.15.

## 6. Conteúdo vanilla que falta mesmo com o Et Futurum

Sem nome no idioma do Et Futurum: alga seca, fogueira e fogueira das almas, sino, andaime, para-raios e âncora de renascimento. Além disso, madeira carmesim e distorcida existem, mas estão **desligadas** no pack (`experiments.cfg`).

O caso mais grave é a **alga seca**: ela entra nas receitas do conector de correia, dos funis, dos túneis, do spout e das polias. Sem substituto, boa parte da progressão trava.

## 7. Riscos de convivência

1. **Angelica** intercepta OpenGL, monta chunks em threads e pode usar contexto core. Renderização direta ao estilo antigo precisa passar pelas classes que ela cobre.
2. **Servidor híbrido.** O NeoStates tem uma ponte por reflexão para eventos Bukkit (`water/BukkitFlow`) e o pack inclui `cruciblerpf`, do projeto Crucible. Isso sugere, sem confirmar, um servidor Forge com Bukkit. Nesse caso, contraptions e trens que movem blocos precisam respeitar proteção de terreno e o rastreamento de entidades do servidor.
3. **`ThePatcher` duplicado.** O zip traz a beta.58 e a beta.59 com o mesmo modid (`akashicthepatcher`). Isso não tem relação com o Create, mas parece sobra e pode causar conflito; não testei o efeito.
4. **Mods que tomam o mesmo espaço**: RotaryCraft (potência mecânica), BuildCraft e Immersive Engineering convivem sem conflito de nome. Nenhum jar do pack usa os pacotes `com.simibubi` ou `assets/create`.
5. **Distant Horizons** (`Mirai-forge17`) desenha terreno distante; a interação com contraptions não foi avaliada.

## 8. Não verificado

- Cliente: nenhuma renderização, tela ou shader foi executada.
- Pack completo: nem cliente nem servidor foram iniciados com os 234 jars.
- Software usado no servidor de produção e quantidade de IDs já ocupados.
