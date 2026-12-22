# Divergências do original

Toda diferença de comportamento entre o port e o Create 6.0.11, com o motivo. O que não está aqui deveria ser igual.

| Onde | No original | No port | Motivo |
|---|---|---|---|
| Desenho das máquinas | Flywheel (instancing) ou desenho comum | Só o desenho comum | O Flywheel não existe no 1.7.10; os dois caminhos mostram a mesma imagem |
| Altura do mundo | −64 a 319 | 0 a 255 | Limite do 1.7.10 |
| Efeitos escondidos (`showIcon` falso) | Não aparecem no canto da tela | O 1.7.10 não mostra efeitos no canto da tela; o inventário mostra todos | O jogo não tem esse desenho |
| Efeito Glowing | Efeito do jogo; o contorno de cada criatura tem a cor do time dela | Efeito do port, no maior número livre até 255, com o mesmo contorno. Criaturas sem dono ficam sempre com o contorno branco | O 1.7.10 não tem o efeito, e só jogadores e animais domados podem ter time |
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
| `/create fixLighting` | Liga o desenho experimental de luz do NeoForge e redesenha o mundo | Só redesenha o mundo, e a resposta diz isso | Esse desenho não existe no 1.7.10 |
| Tamanho de um comando digitado | 256 letras | 100 letras | Limite do chat do 1.7.10. Afeta `/create clone` com números grandes e aspas longas em `replaceInCommandBlocks` |
| Encantamentos Capacity e Potato Recovery | O jogo guarda o nome | Têm número, escolhido na primeira vez e guardado em `config/create-ids.cfg`; precisa ser o mesmo no servidor e nos clientes | O 1.7.10 só conhece encantamentos por número |
| Custo dos encantamentos na bigorna | `anvil_cost` do arquivo de dados | A raridade decide, como em todo encantamento do 1.7.10 | A bigorna do 1.7.10 não consulta o encantamento |
| Quando os arquivos de dados são lidos | Ao abrir cada mundo e com `/reload` | Uma vez, no fim do carregamento do jogo | As receitas e o dicionário de minérios do 1.7.10 também são de antes do mundo |
| Entrada da composteira por máquinas | Inventário do jogo | Inventário do port sobre a composteira do Et Futurum | O do Et Futurum muda o bloco só de alguém perguntar se um item cabe |
| Blocos do Create numa explosão de TNT | Desde a 1.20, a TNT não destrói nenhum item dos blocos que quebra | Cada item sobra com chance de um para a força da explosão, como nos blocos do 1.7.10 | O 1.7.10 não diz ao bloco o que explodiu, e a perda vale para todos os blocos do jogo |
| Sorteio das tabelas de saque | Cada tabela tem uma sequência própria, tirada da semente do mundo | Usa o sorteio comum do mundo, com as mesmas chances | O 1.7.10 não guarda sequências; a chance de cada item é igual |
| Receitas dos outros mods | Cada uma tem nome próprio | As da bancada e da fornalha do 1.7.10 ganham um nome `legacy:` tirado do item que fazem ou gastam | O 1.7.10 não dá nome às receitas. O nome só muda se a lista de mods mudar |
| Experiência na fornalha | É da receita | É do item que sai; se outra receita já dava experiência por ele, esse valor fica | O 1.7.10 guarda a experiência pelo resultado. Os ventiladores e outras máquinas não são afetados |
| Alto-forno e defumador | Têm lista própria de receitas | As do Create entram nos blocos do Et Futurum; as dos outros mods são as que esse mod aproveita da fornalha | O 1.7.10 não tem os dois blocos |
| Equipamento de netherita na ferraria | Pede também o molde de melhoria | Não pede o molde; os outros dois itens são os mesmos | O molde não existe no 1.7.10 |
| Serra com madeiras de outros mods | Reconhece tronco, tábua e o resto pelo nome do item | Além do nome, usa o dicionário de minérios e a bancada: tronco vira 6 tábuas, tábua vira escada ou 2 lajes | No 1.7.10 as madeiras de um mod são metadata de um item só, sem nome próprio |
| Legendas dos sons | Aparecem no canto da tela, se ligadas | Não aparecem | O 1.7.10 não tem legendas |
| Sons do jogo moderno | Vêm com o jogo | O Et Futurum os baixa da Mojang na primeira vez que o jogo abre. Sem ele ou sem internet, toca o som mais parecido do 1.7.10 | O 1.7.10 não os tem e não podem ir no nosso jar |
| Variação de um som sorteado | Todos os jogadores por perto ouvem a mesma | Cada cliente sorteia a sua | O motor de som do 1.7.10 sorteia sozinho |
| Amontoado de entidades vivas do port | Limite pela regra `maxEntityCramming` | Sempre 24, o valor normal da regra | O 1.7.10 não tem a regra |
| Fundo das telas | O mundo aparece borrado atrás | Só escurecido | O 1.7.10 não tem o desfoque |
| Botões e barras das telas do jogo | Aparência do jogo moderno | Aparência do 1.7.10, inclusive nas telas do Create que usam os botões do jogo | Mesma aparência do resto do jogo; as texturas modernas são da Mojang |
| Botão do Create no menu e na pausa | Ao lado de uma linha de botões que o jogador escolhe na configuração | Igual, com as linhas que existem nos menus do 1.7.10 | Os menus têm botões diferentes |
| Cores de texto no chat | Qualquer cor | As 16 cores do 1.7.10, a mais próxima. Nas telas, dicas e no HUD vale qualquer cor | O chat do 1.7.10 guarda a cor como um código |
| Clicar em um texto para copiar | Copia | Põe o texto na linha de digitar do chat | O chat do 1.7.10 não tem essa ação |
| Teclas combinadas com Shift, Ctrl ou Alt | Podem ser escolhidas nos controles | Uma tecla só | Os controles do 1.7.10 não têm combinações |
| Textos em árabe e hebraico nas telas | Reordenados da direita para a esquerda | Na ordem em que foram escritos | O 1.7.10 só reordena no desenho próprio dele |
| Narrador e mão principal esquerda | Existem | Não existem; a mão é sempre a direita | O 1.7.10 não tem |
| Dicas de tecla do NEI | Não existem | Não aparecem nos espaços das telas do Create; o resto do NEI funciona | A dica é desenhada por nós, com o texto que o NEI entrega |
| Desenho das partículas do jogo base | Arquivos do 1.21.1 em `textures/particle` | Recortes da folha de partículas do 1.7.10; as almas vêm do Et Futurum e, sem ele, são recoloridas da chama; a fumaça de fogueira e a bolha estourando têm desenho próprio | O 1.7.10 não tem esses arquivos, e os do Minecraft não podem ir no port. Movimento, cor, tamanho e duração são os do 1.21.1 |
| Partículas criadas pelo jogo 1.7.10 ou por outros mods | Seguem o motor do 1.21.1 | Continuam no motor antigo, ao lado do novo | Trocar o motor quebraria os outros mods; só as que o Create cria usam o comportamento novo |
| Quem vai montado em veículos do jogo base | O veículo grava todos os passageiros | Só os veículos e passageiros do port seguem essa regra; um porco em um carrinho comum continua gravado como o 1.7.10 faz | Mudar os do jogo base mexeria com os outros mods |
| Bichos montados depois de abrir o mundo | Já aparecem montados | Montam no primeiro tick do veículo, antes de alguém ver | O 1.7.10 lê as entidades antes de os blocos em volta existirem |
| Tique do jogador no servidor | Uma vez por tique do servidor | Acompanha os pacotes de movimento do cliente, que manda um por tique | É onde o 1.7.10 atualiza o jogador |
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
| Resistência da armadura (`toughness`) | Reduz o efeito dos golpes fortes | Não existe; o dano segue a conta do 1.7.10, 4% por ponto de armadura | O 1.7.10 não tem esse atributo |
| Enfeites de armadura (`trim`) | Desenhados sobre a armadura | Não aparecem | O 1.7.10 não tem a mesa de ferraria nova nem os enfeites |
| Velocidade de ataque das armas | Tempo de recarga entre golpes | Não há recarga | O combate do 1.7.10 não tem esse atributo |
| Proteção na dica da armadura | "+2 de armadura" na dica | Só aparece na barra de armadura do jogador | A proteção do 1.7.10 não é um atributo |
| Som de vestir armadura | Em qualquer jeito de vestir | Só ao vestir com o botão direito | O inventário do 1.7.10 não avisa quando algo é vestido |
| Encantamentos que só o jogo moderno tem | Maldições, Passos Profundos e outros | Não existem; Remendo e Passos Gélidos funcionam se o Et Futurum estiver instalado | O 1.7.10 não tem esses encantamentos |
| Espinhos e outros na mesa de encantar | A mesa só os oferece a parte dos itens que os aceitam | Igual nos itens do Create; os outros itens seguem o 1.7.10 | A regra do 1.7.10 é por classe de item |
| Brilho de encantado | Desenho e velocidade do jogo moderno | Igual ao de qualquer item encantado do 1.7.10, nos itens e nas armaduras do Create | Um brilho diferente destoaria dos outros itens do modpack |
| Versão dos pacotes | Cliente e servidor comparam a versão da rede de cada mod | Comparam a versão do mod | É o que o FML do 1.7.10 confere ao entrar |
| Pacotes grandes | O jogo aceita até 1 MB do cliente e divide os maiores | Os que passam do limite do 1.7.10 vão em partes e são montados antes de chegar ao Create | O 1.7.10 aceita menos de 32 KB do cliente |
| Objetos de registro nos pacotes | Vão pelo número | Blocos, itens, fluidos, efeitos e encantamentos vão pelo número; os outros vão pelo nome | O 1.7.10 só combina entre cliente e servidor os números de blocos e itens |
| Funis e canos de outros mods | Usam as capabilities do NeoForge | As máquinas também aparecem como inventário e tanque do 1.7.10. O que um cano devolve e não cabe mais na máquina fica guardado nela, sai primeiro na próxima retirada e cai no chão ao quebrar | O inventário do 1.7.10 entrega a pilha de verdade, sem simular antes |
| Altura dos carrinhos | Em cima de um trilho, os pés do carrinho ficam em 0,0625 bloco | Ficam em 0,15, que é a altura do carrinho do 1.7.10; o que o Create monta em cima sobe junto | Mudar a altura quebraria os carrinhos dos outros mods |
| Cavalo assombrado pelo ventilador, com armadura | A armadura cai no chão e uma cópia continua no cavalo-esqueleto | Só cai no chão | A cópia duplicaria o item |
| Fogos soltos de lado por uma geringonça | O desenho do foguete deita na direção do voo, e ele estoura ao bater em algo | Voa igual, mas o desenho fica de frente para quem olha e ele só estoura no fim do tempo | São o desenho e o foguete do 1.7.10 |
| Espada de papelão, golpe no meio da espera entre ataques | Empurra menos | Todo golpe sai inteiro | O 1.7.10 não tem espera entre ataques |
| Fogueira, sino, atril, andaime, para-raios, corais e espeleotema | São do jogo | São do port, registrados como `create:`; o que se faz com eles é igual | Nem o 1.7.10 nem o Et Futurum os têm |
| Textura desses blocos | Vem com o jogo | O Et Futurum baixa o jar da 1.21.1 da Mojang na primeira vez que o jogo abre. Sem ele ou sem internet, ficam sem textura | Não podem ir no nosso jar |
| Alga seca | É do jogo | É a do mod All the Modium do pacote; sem esse mod, o port traz a sua. Um mundo que tinha a do port passa a usar a do mod | Evita duas algas no mesmo jogo |
| Receitas da fogueira | Lista própria | As do Create, mais tudo o que o defumador assa, em 30 segundos | O 1.7.10 não tem fogueira; no jogo moderno as duas listas são iguais |
| Origem do sino | Vilas e troca por 36 esmeraldas | Só a troca, com quatro em cada dez ferreiros | As vilas do 1.7.10 não têm sino |
| Acender e apagar a fogueira | Também funciona agachado | Só em pé | O 1.7.10 não pergunta ao bloco quando se usa um item agachado |
| Água dentro de blocos | É do jogo | Quem guarda é a NeoStates. Sem ela o port abre, mas nenhum bloco fica alagado | O 1.7.10 não tem isso |
| Água que sai de um bloco alagado | A forma dos dois blocos vizinhos é somada para saber se tapa a passagem | Tapa só se um dos dois fecha a face sozinho | É como a NeoStates pergunta; só muda quando dois blocos parciais se completam |
| Portal do outro lado dos trilhos | O jogo procura o portal a até 16 blocos no Nether e 128 no mundo normal | É o mesmo em que um jogador sairia no 1.7.10, que procura a até 128 blocos nos dois | Trem e jogador têm de sair no mesmo lugar |
| Origem dos corais | Recifes do oceano quente | Pequenos grupos no fundo raso dos mares que não congelam, em cerca de um a cada 16 chunks | O 1.7.10 não tem o oceano quente, e o fertilizante de árvore precisa deles |
| Duração e lista das poções | As do 1.21.1 | As do 1.7.10 e dos mods, com a duração que este mundo dá | Poção de item e poção de fluido têm de ser a mesma |
| Receitas do misturador para poções | As do suporte da 1.21.1 | As que o suporte deste mundo aceita, inclusive de mods | Mesma regra do original, com outro suporte |
| Garrafa de água arremessável | É um item próprio | É a poção arremessável comum, sem efeito | O 1.7.10 guarda as duas no mesmo item |
| Placas | Dois lados | Um lado, com 15 letras por linha | É a placa do 1.7.10 |
| Mel nas colmeias | De 0 a 5 | Só vazia ou cheia | É como o Et Futurum guarda |
| Instrumentos do bloco musical | Os 16 e as cabeças | Os que o bloco musical deste mundo toca | O som vem do próprio bloco |
| Nadar deitado nos fluidos | Existe | Quem cai no mel ou no chocolate nada em pé | O 1.7.10 não tem essa pose |
| Ovo de tartaruga, âncora de renascimento, velas, pepino-do-mar, blocos e leques de coral | O Create os cita em listas de blocos | Não existem; nada do Create precisa deles para ser feito | Nem o 1.7.10 nem o Et Futurum os têm |
