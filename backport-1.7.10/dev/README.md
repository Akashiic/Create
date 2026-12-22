# Ferramentas do port

Preparar uma máquina nova (Ubuntu, com Java 8, 17 e 21 instalados pelo próprio script):

    dev/ambiente.sh                 # baixa fontes, jar oficial, mods e monta cliente e servidor de teste
    ./gradlew createClasspath       # compila a camada de compatibilidade
    dev/erros.py                    # compila o Create convertido e conta o que falta

| Comando | Para quê |
| --- | --- |
| `dev/portar-tudo.sh` | Reconverte o código original inteiro em `src/create/java`. |
| `dev/erros.py [parte]` | Erros por parte do mod. `--classes`, `--tipos`, `--metodos` e `--resumo` dizem o que falta na camada. |
| `dev/extensao.py` | Acrescenta métodos modernos a uma classe do 1.7.10. |
| `dev/regras/<frente>.txt` | Nomes modernos que já existem no 1.7.10 com outro nome. |
| `./gradlew assemble reobfDevJar` | Gera o mod e o mod de prova. |
| `dev/cena.sh [-Dcreatedev.blocks=...]` | Monta uma cena no cliente, fotografa e mostra os erros. |
| `dev/servidor.sh` | Sobe o servidor dedicado com o mod e mostra os erros. |
| `SEGUNDOS=200 dev/cena.sh -Dcreatedev.models=true` | Troca modelos como o Create faz e compara as fotos de antes e depois; o resultado sai nas linhas `CREATEDEV`. |
| `FICAR=9 dev/servidor.sh -Dcreatedev.provas=true` | Roda também as provas de `src/dev/java/createdev/Prova*.java`; o resultado sai em `run.log` nas linhas `CREATEDEV`. Rode duas vezes: a segunda confere o que voltou do disco. |
| `dev/servidor.sh -Dcreatedev.virtuais=true` | Confere os mundos virtuais (esquemas, geringonças, Ponder). Precisa das classes do Create no jar. |
| `CREATE=1 dev/servidor.sh -Dcreatedev.data=true` | Confere os itens do próprio Create: tanques, caixa de ferramentas, mergulho, armadura e dureza dos blocos. Sem `CREATE=1`, use junto `-Dcreatedev.stubs=true`, e a conferência vale para itens de teste com os mesmos nomes. |
| `CREATE=1 dev/servidor.sh -Dcreatedev.advancements=true` | Compara as 102 conquistas com os arquivos do jar oficial e as dá a um jogador. Rode duas vezes: a segunda confere o que voltou do disco. |
| `dev/cena.sh -Dcreatedev.blocosantigos=true -Dcreatedev.scene=false` | Desenha blocos do próprio 1.7.10 pelos modelos do port, ao lado dos de verdade. |
| `dev/menus.sh` | Entra com um cliente no servidor dedicado e mexe em um baú, conferindo os itens dos dois lados. |
| `dev/entrar.sh` | Sobe o servidor dedicado e um cliente que entra nele, usa a bancada, veste e bebe; os dois lados conferem. Usa a porta 25565 e não pode rodar junto com os outros. |

## Rodar com o Create de verdade

    dev/portar-tudo.sh && dev/erros.py com -n 500   # reconverte e lista o que ainda não compila
    ./gradlew reobfCreateJar                        # monta o jar com a camada e o Create
    CREATE=1 dev/servidor.sh                        # ou CREATE=1 dev/cena.sh no cliente

Sem `CREATE=1` os scripts usam o jar só com a camada e o catálogo de amostra de `src/dev`. O que não compila não impede o
jar: o método com erro só falha quando alguém o chama, com `Unresolved compilation problem` no log. Um import que não
existe, ou um erro em campo ou construtor, derruba a classe inteira; tire-o com `remove` em `dev/regras/<frente>.txt`.

`FICAR` é quantos segundos o servidor fica no ar depois de carregar.

`cena.sh` e `servidor.sh` levam de 30 a 80 segundos e podem rodar juntos.

## Onde cada código mora

- `src/modern/java`: a camada `com.akashic.modern`, que imita as classes do Minecraft 1.21.1. Não conhece o Create.
- `src/main/java`: a parte da camada que depende da Angelica, da GTNHLib ou de mixins, e o Registrate.
- `src/create/java`: **gerado** pelo conversor. Nunca edite à mão.
- `src/create/manual`: arquivos escritos à mão que tomam o lugar do convertido de mesmo caminho.
- `src/dev/java`: o mod de prova. Não vai no jar.
