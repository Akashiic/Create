# Divergências do original

Toda diferença de comportamento entre o port e o Create 6.0.11, com o motivo. O que não está aqui deveria ser igual.

| Onde | No original | No port | Motivo |
|---|---|---|---|
| Desenho das máquinas | Flywheel (instancing) ou desenho comum | Só o desenho comum | O Flywheel não existe no 1.7.10; os dois caminhos mostram a mesma imagem |
| Altura do mundo | −64 a 319 | 0 a 255 | Limite do 1.7.10 |
| Efeitos escondidos (`showIcon` falso) | Não aparecem no canto da tela | O 1.7.10 não mostra efeitos no canto da tela; o inventário mostra todos | O jogo não tem esse desenho |
| Efeito Glowing | Efeito do jogo | Efeito do port, no maior número livre; o contorno ainda não é desenhado | O 1.7.10 não tem o efeito |
| Zinco e camadas de pedra, altura | Sorteados entre −64 e 319 | O trecho de −64 a 63 é comprimido em 0 a 63 no mundo normal; acima do mar e no Nether nada muda | Limite do 1.7.10. Mantém a quantidade por chunk e a ordem de profundidade |
| Zinco e camadas de pedra, mundos antigos | Só chunks novos recebem | Igual; os chunks de antes do mod são reconhecidos pela falta da marca `create:features` | O 1.7.10 não guarda a etapa de geração de um chunk |
| Zinco e camadas de pedra, onde | Biomas das tags `is_overworld` e `is_nether` | Dimensões 0 e −1; nada em mundo plano | O 1.7.10 não tem essas tags; no moderno o mundo plano não gera minérios |
| Arquivos `.nbt` de estruturas | Nome e propriedades de cada bloco | O mesmo formato, com `LegacyName` e `LegacyMeta` a mais | Um bloco do 1.7.10 sem equivalente moderno se perderia ao salvar |
| Propriedades dos blocos do jogo | O bloco guarda todas | São lidas do metadata. O que o 1.7.10 descobre pelos vizinhos ou não tem lê sempre o mesmo valor: forma da escada reta, baú simples, repetidor destravado, alçapão e portão sem energia | O metadata tem 4 bits |
| Portas em arquivos `.nbt` | Cada metade guarda lado, aberta, dobradiça e energia | Ler funciona. Um arquivo salvo aqui e aberto no jogo moderno traz a metade de cima sem o lado, e a de baixo sem a dobradiça | No 1.7.10 cada metade guarda só uma parte |
| Crânios em arquivos `.nbt` do jogo moderno | Um bloco para cada tipo | Ainda viram ar; os salvos no 1.7.10 funcionam e giram | O tipo e a direção ficam no bloco de entidade |
| Alavanca no chão ou no teto | Guarda para qual dos quatro lados aponta | Guarda só o eixo: leste vira oeste e sul vira norte. Só muda o lado da haste | O metadata do 1.7.10 não tem espaço |
| Botões no chão e no teto em arquivos `.nbt` | Existem | Viram botão de parede e caem se não houver parede. Acontece em 9 cenas do Ponder e em nenhuma estrutura de teste | O 1.7.10 só tem botão de parede |
| Seletores de comando (`@e[...]`) | Todas as opções | Sem `tag`, `advancements` e `predicate`; `gamemode=spectator` só encontra alguém se outro mod criar esse modo | O 1.7.10 não tem esses sistemas |
| Tab nos comandos | O cliente completa várias palavras | O servidor completa uma palavra por vez, incluindo o bloco e a entidade mirados | É como o chat do 1.7.10 funciona |
| Tamanho de um comando digitado | 256 letras | 100 letras | Limite do chat do 1.7.10. Afeta `/create clone` com números grandes e aspas longas em `replaceInCommandBlocks` |
| Encantamentos Capacity e Potato Recovery | O jogo guarda o nome | Têm número, escolhido na primeira vez e guardado em `config/create-ids.cfg`; precisa ser o mesmo no servidor e nos clientes | O 1.7.10 só conhece encantamentos por número |
| Custo dos encantamentos na bigorna | `anvil_cost` do arquivo de dados | A raridade decide, como em todo encantamento do 1.7.10 | A bigorna do 1.7.10 não consulta o encantamento |
| Quando os arquivos de dados são lidos | Ao abrir cada mundo e com `/reload` | Uma vez, no fim do carregamento do jogo | As receitas e o dicionário de minérios do 1.7.10 também são de antes do mundo |
| Entrada da composteira por máquinas | Inventário do jogo | Inventário do port sobre a composteira do Et Futurum | O do Et Futurum muda o bloco só de alguém perguntar se um item cabe |
| Blocos do Create numa explosão de TNT | Desde a 1.20, a TNT não destrói nenhum item dos blocos que quebra | Cada item sobra com chance de um para a força da explosão, como nos blocos do 1.7.10 | O 1.7.10 não diz ao bloco o que explodiu, e a perda vale para todos os blocos do jogo |
| Sorteio das tabelas de saque | Cada tabela tem uma sequência própria, tirada da semente do mundo | Usa o sorteio comum do mundo, com as mesmas chances | O 1.7.10 não guarda sequências; a chance de cada item é igual |
| Tique do jogador no servidor | Uma vez por tique do servidor | Acompanha os pacotes de movimento do cliente, que manda um por tique | É onde o 1.7.10 atualiza o jogador |
| `/create fixLighting` | Recalcula a luz dos chunks | Só redesenha os chunks no cliente | A luz do 1.7.10 é outra |
| Evento de chunk carregado, `isNewChunk` | O jogo sabe se o chunk acabou de ser gerado | Deduzido pelo terreno ainda não povoado | O 1.7.10 não diz |
| Clique em bloco vindo de outro mod | Traz o ponto exato | Centro da face, quando o clique não veio da mira do jogador | O evento do Forge do 1.7.10 não tem o ponto |
| Jogador dentro da caixa de papelão | Levanta quando cabe | Continua baixo sob um teto de um bloco | O 1.7.10 não tem a pose agachada forçada |
| Ar ao sair da água | Volta aos poucos | Volta de uma vez | Igual a todo o 1.7.10 |
| Experiência de quem morre | Cai no fim da animação da morte, por outro caminho | Cai no tique 20 da morte | Momento em que o 1.7.10 a solta |
| Neblina mudada por um mod | Vale sempre que um valor muda | Vale só quando o ouvinte cancela o evento, como pede a documentação do NeoForge | O evento do 1.7.10 não separa os dois casos |
| Formato da neblina | Esfera ou cilindro | Um formato só | A placa de vídeo decide no 1.7.10 |
| Etapas do desenho do mundo | Avisa em cada etapa | Só depois das partículas, que é a única usada pelo Create; a chuva já foi desenhada | O 1.7.10 desenha em outra ordem |
| Roda do mouse na horizontal | Existe | Não existe | O mouse do 1.7.10 não a informa |
| Braço ao atacar | Balança depois da ação | Balança antes | Ordem do 1.7.10 |
