# Estudo do Create para backport em 1.7.10: resumo

**Versão de referência:** Create 6.0.11 para Minecraft 1.21.1 (NeoForge), commit `37ea4af`, branch `mc1.21.1/dev` do fork.
**Alvo:** Minecraft 1.7.10, Forge 10.13.4.1614, Java 21, modpack TEOF 7.6.

## Conclusão

O port completo é viável no ambiente do TEOF, mas é uma reescrita das bordas em torno de um núcleo reaproveitável. A lógica (rede cinética, grafo de trens, sinais, colisão, promessas logísticas, Bézier) é quase Java puro e pode ser levada com as mesmas fórmulas. Tudo o que toca Minecraft (blocos, inventários, fluidos, entidades, receitas, rede e renderização) precisa de uma camada nova.

Dois resultados reduzem bastante o risco:

- Um mod escrito em Java 21 compila e carrega em 1.7.10 com as bibliotecas do pack.
- Um bloco com qualquer valor de 0 a 65535 de metadata sobrevive a gravação e reinício do servidor com o EndlessIDs do pack. Isso resolve no servidor os 196 blocos do Create com mais de 16 estados.

O maior risco técnico restante está no **cliente**: nada de renderização foi testado.

## Tamanho

| Conteúdo | Quantidade |
|---|---:|
| Java do Create | 2.017 arquivos, 275 mil linhas |
| Bibliotecas de que depende (Ponder com Catnip, Flywheel) | cerca de 30 mil e 35 mil linhas |
| Blocos / itens próprios | 643 / cerca de 99 |
| Block entities / entidades / fluidos | 115 / 9 / 9 |
| Receitas | 1.881 (515 só existem para compatibilidade com outros mods) |
| Pacotes de rede / mixins | 114 / 65 |
| Texturas / modelos OBJ / sons OGG | 1.295 / 39 / 38 |
| Cenas do Ponder | 179 registros, 25,7 mil linhas, 178 estruturas |

## Documentos

| Nº | Assunto |
|---|---|
| [01](01-ambiente-1.7.10.md) | Ambiente do TEOF, Java 21, testes executados |
| [02](02-cinetica-e-processamento.md) | Rotação, stress, máquinas, receitas |
| [03](03-contraptions-e-schematics.md) | Contraptions, colisão, schematics |
| [04](04-trens.md) | Trilhos, trens, sinais, horários |
| [05](05-logistica-e-fluidos.md) | Funis, pacotes, medidor de fábrica, canos |
| [06](06-equipamentos-redstone-decoracao-dados.md) | Equipamentos, redstone, decoração, catálogo, configs, mundo |
| [07](07-renderizacao-ponder-e-fundacao.md) | Flywheel, Ponder, telas, rede, mixins, assets |

## O que é mais difícil

1. **Renderização de peças girando e de contraptions.** O Flywheel não existe no alvo. A Angelica oferece malhas em cache com instancing, mas recalcula a matriz na CPU a cada quadro e não cobre contraptions. (07)
2. **Contraptions.** A matemática da colisão é portátil. Obter as caixas de colisão de blocos de qualquer mod, retirar blocos sem duplicar itens e levar vários passageiros não é. (03)
3. **Inventários e fluidos.** O Create simula toda transferência antes de executá-la; o 1.7.10 não tem esse contrato para itens, e a GTNHLib não o substitui. (05)
4. **Vagões e portais.** O 1.7.10 aceita um passageiro por entidade, e o seu `Teleporter` não serve aos trens. (04)
5. **Ponder.** O volume é grande, e cada cena usa as máquinas reais, então só pode ser validada depois que o conteúdo existir. (07)
6. **Rotação e espelho de blocos.** O 1.7.10 não tem esse conceito; contraptions, schematics e varinha de simetria dependem dele. (03, 06)

## Onde "100% fiel" encontra um limite

| Ponto | Situação |
|---|---|
| Altura do mundo | 0 a 255 no lugar de −64 a 319; minério de zinco e camadas de pedra precisam de novas faixas |
| Corte de árvores | depende da distância da folha ao tronco, que o 1.7.10 não guarda |
| Itens vanilla ausentes | alga seca, fogueiras, sino, andaime, para-raios e âncora de renascimento não existem nem com o Et Futurum. A alga entra em conector de correia, funis, túneis, spout e polias |
| Advancements | viram conquistas do 1.7.10 |
| Integrações | JEI passa a NEI; ComputerCraft não está no pack, o equivalente é OpenComputers |
| Compatibilidade com mods modernos | as 515 receitas condicionais miram mods que, em geral, não existem em 1.7.10 |

Há também defeitos do próprio original (listados nas seções de armadilhas de 02 a 06). Como o pedido é fidelidade total, a leitura adotada é **reproduzir o comportamento observável**, salvo quando causar duplicação de itens, travamento ou falha de segurança.

## Decisões para antes do plano

1. **Assets.** O código é MIT. `src/main/resources/assets/` (texturas, modelos, sons, idiomas) é "All Rights Reserved" da equipe do Create, e o jar do port não pode redistribuí-los sem permissão. Caminhos: ler os arquivos do jar oficial do Create, pedir autorização ou criar arte própria. O jar oficial 6.0.10 no Modrinth contém todos os 2.451 arquivos de assets do fork, e só duas texturas diferem, o que torna o primeiro caminho tecnicamente viável. Isto é uma leitura da licença, não parecer jurídico. **Decidido por Gabriel em 22/12/2026: ler do jar oficial.** O port não inclui esses arquivos no próprio jar.
2. **Dependência do ambiente.** Recomendação: Java 21, com EndlessIDs, GTNHLib, UniMixins e lwjgl3ify obrigatórios. O mod não funcionaria em um 1.7.10 comum.
3. **Itens vanilla ausentes.** Recomendação: o próprio port registrar o mínimo que falta, começando pela alga seca, em vez de trocar as receitas.

## Política do repositório original

O `AGENTS.md` do upstream recusa contribuições e uso de ferramentas de IA. Este trabalho é do fork; nada dele deve ser enviado como pull request ao Create oficial.

## Confiança e limites deste estudo

- **Testado:** compilação em Java 21, inicialização de um servidor dedicado com sete mods do pack e o mod de teste, metadata estendida.
- **Conferido por amostragem:** valores de stress, licença, contagens e alguns defeitos citados foram comparados ao código uma segunda vez.
- **Lido, não executado:** as fórmulas e regras dos documentos 02 a 07.
- **Correção aos documentos 02 a 05:** onde dizem que a metadata estendida do EndlessIDs "não foi testada", vale o teste do documento 01 para o servidor. A parte do cliente continua sem teste.
- **Não coberto:** cenas do Ponder uma a uma, algumas telas e renderizadores (lista na última seção de cada documento), e o pack completo em execução.
