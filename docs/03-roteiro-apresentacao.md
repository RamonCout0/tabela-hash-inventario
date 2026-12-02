# Roteiro da Apresentação (30 minutos)

> **Slides:** [`slides/apresentacao.pdf`](../slides/apresentacao.pdf) (25 slides)
> **Tema condutor:** a mochila mágica do herói (inventário de RPG).
> **Regra de ouro:** sempre falar o nome da analogia **e** o nome técnico
> ("o espaço da mochila, que tecnicamente é o *bucket*").

| Parte | Quem | Slides | Tempo | Conteúdo |
|---|---|---|---|---|
| 1 | **Tâmara Thais** | 1–8 | ~7 min | Abertura e introdução: o que é tabela hash, analogia, peças, endereçamento direto e a ideia da função hash |
| 2 | **Ramon** | 9–15 | ~8 min | Função hash e colisões: método da divisão, boa função hash, hash de texto, código, colisão, encadeamento e endereçamento aberto |
| 3 | **Neemias** | 16–19 | ~6 min | Desempenho: fator de carga, rehash, Baú da Guilda e comparação de tempo |
| 4 | **Aaron** | 20–25 | ~7 min | Uso, prática e encerramento: HashMap, mundo real, exercício, dinâmica, revisão |
| — | todos | — | ~2 min | Perguntas |

---

## Parte 1 · Tâmara Thais · Slides 1–8: Abertura e introdução

| Slide | O que falar |
|---|---|
| **1. Capa** | Apresentar o grupo e o tema: "vamos mostrar como achar qualquer item da mochila em um único passo". |
| **2. Pergunta para a turma** | Perguntar à sala: "800 itens na mochila, quantas olhadas até achar a Poção?". Item por item: até 800. Em ordem alfabética (busca binária): cerca de 9 ou 10. Com tabela hash: **1 em média**. "Hoje vamos entender por quê." |
| **3. Roteiro** | Mostrar o caminho: introdução, função hash, colisões, desempenho e prática. |
| **4. O que é uma tabela hash?** | Ela **guarda** pares chave → valor, **calcula** a posição da chave com a função hash e **acessa** direto o lugar certo: O(1) em média. Citar os outros nomes: tabela de espalhamento, de dispersão, hash map. |
| **5. A mochila mágica** | A analogia: espaços numerados 0 a 7, uma regra que diz o espaço de cada item. Ler a tabela "na mochila × na tabela hash". |
| **6. Anatomia** | Seguir as setas: chave "Pocao" → função hash → índice 2 → o par fica no bucket 2. |
| **7. Primeira tentativa** | Se o item tem um ID pequeno, o ID já é o espaço (endereçamento direto): O(1). **Mas:** um ID de 10 dígitos pediria 10 bilhões de espaços, e "Pocao" nem é número. |
| **8. A sacada** | A solução é **comprimir**: uma função recebe qualquer chave (infinitas possíveis) e devolve um espaço entre 0 e m − 1. |

**Frase de passagem para o Ramon:**
> "Mas como funciona essa regra mágica? O Ramon vai mostrar."

---

## Parte 2 · Ramon · Slides 9–15: Função hash e colisões

**Estudar:** guia, seções 3, 4 e 7.3 a 7.5.

| Slide | O que falar |
|---|---|
| **9. h(k) = k mod m** | A regra mais simples é o **método da divisão**: pega o ID e tira o resto da divisão pelo número de espaços. "mod" é o resto: 23 ÷ 10 = 2, **resto 3**. Ler os exemplos: 41 → 1, 23 → 3, 56 → 6, 78 → 8. O resto **sempre** fica entre 0 e 9, então sempre cabe na mochila. |
| **10. Boa função hash** | Três qualidades, cada uma com um contraexemplo: **determinística** (se usasse a hora atual, a Poção mudaria de lugar e nunca seria achada), **rápida** (se precisasse percorrer a tabela, perderia a vantagem), **uniforme** (separar pela 1ª letra lota o espaço "E" com Espada, Escudo e Elmo). A pior de todas: `return 0`, que põe tudo no mesmo espaço e transforma a mochila numa lista. |
| **11. Chaves de texto** | E se a chave é um nome? Cada letra já é um número (tabela ASCII). Fazer a conta **junto com a turma**, linha por linha, até chegar em **h("Pocao") = 2**. Por que multiplicar por 31 e não só somar? Porque "amor", "roma" e "mora" têm a mesma soma e cairiam no mesmo espaço; multiplicando, a ordem das letras muda o resultado. |
| **12. Código** | Mostrar que o código faz exatamente a conta do slide anterior. Destacar: **31** é primo e espalha bem; **% espacos.length** garante que o resultado cabe na mochila; **long** evita estouro no meio da conta; o `String.hashCode()` do Java usa a mesma base 31. |
| **13. Colisão** | "Arco" e "Flecha" dão os dois 5. Isso é uma **colisão**, e não é erro: é **esperado**. Casa dos pombos: infinitos nomes e só 8 espaços. Paradoxo do aniversário: com só 23 pessoas, a chance de duas fazerem aniversário no mesmo dia já passa de 50%, então colisões aparecem muito antes do que se imagina. Toda tabela hash precisa de um plano B. |
| **14. Encadeamento** | **É a solução do nosso código.** Cada espaço guarda uma lista ligada; no espaço 5 ficam Flecha → Arco → null. Adicionar: o item novo entra **no início** da lista (O(1)), que é a linha `espacos[i] = new No(nome, qtd, espacos[i]);`. Consultar: calcula o espaço e percorre **só** aquela lista. É o que o HashMap do Java faz. |
| **15. Endereçamento aberto** | A outra estratégia: cada espaço guarda **um item só**. A Flecha quer o 5, que está ocupado pelo Arco, então tenta o 6, que está livre (**sondagem linear**: i, i+1, i+2...). Cuidado ao remover: é preciso deixar um marcador de "removido" (lápide). Se o Arco sair e o espaço 5 ficar vazio, quem procura a Flecha para no 5 e acha que ela não existe. |

**Frase de passagem para o Neemias:**
> "E quanto mais itens colocamos, mais colisões aparecem. Como saber se a mochila está cheia demais? O Neemias explica."

---

## Parte 3 · Neemias · Slides 16–19: Desempenho

**Estudar:** guia, seções 5 e 6, e [`02-situacao-problema.md`](02-situacao-problema.md).

| Slide | O que falar |
|---|---|
| **16. Fator de carga** | α = n / m (itens ÷ espaços). Exemplo: 6 itens em 8 espaços = 0,75. No encadeamento, α é o tamanho médio de cada lista. Quanto maior, mais lenta a busca. O nosso Inventario e o HashMap trocam de mochila quando α passa de 0,75. |
| **17. Rehash** | No 7º item, α = 0,875, então cria uma mochila de 16 espaços, **recalcula** o hash de cada item (o tamanho mudou!) e recoloca tudo. Mostrar na tabela que os itens mudam de lugar: Elmo 1 → 9, Bota 2 → 10. Custo O(n), mas raro: na média cada inserção segue O(1). |
| **18. O Baú da Guilda** | A situação-problema do repositório: até 200 mil ações em 1 segundo. Com lista, cada ação procura o item: ~10¹⁰ comparações, estoura o tempo. Com tabela hash, cada ação é O(1): roda em milissegundos. |
| **19. Quanto custa** | Tabela de custos: O(1) no caso médio, O(n) no pior caso (todas as chaves no mesmo bucket). O teste do grupo com 50 mil ações: lista 1.826 ms contra 7,1 ms da nossa tabela. A hash com função ruim é tão lenta quanto a lista. Se rodarem ao vivo (`java -cp out Comparacao`), os números mudam a cada computador, mas a diferença enorme sempre aparece. |

**Frase de passagem para o Aaron:**
> "Tá, funciona. Mas onde a gente usa isso de verdade? O Aaron mostra."

---

## Parte 4 · Aaron · Slides 20–25: Uso, prática e encerramento

**Estudar:** guia, seções 8 e 9.

| Slide | O que falar |
|---|---|
| **20. HashMap e HashSet** | No dia a dia ninguém escreve a própria tabela: o Java já tem. `HashMap` guarda chave → valor; `HashSet` guarda só chaves, sem repetição. Por dentro é igual ao nosso Inventario. Desde o Java 8, um bucket muito cheio vira árvore. Se a chave for um objeto seu, sobrescrever `equals` e `hashCode` juntos. |
| **21. Mundo real** | Onde aparece: bancos de dados, cache, jogos, detectar duplicados, compiladores. Quando evitar: precisa de ordem, busca por faixa ou por prefixo (usar árvore). Não confundir com hash de senha, que busca segurança e não velocidade. |
| **22. Exercício (2 min)** | Dar 2 minutos para a turma calcular ID mod 7 para 10, 18, 25 e 31. Depois mostrar a resposta: 10 → 3, 18 → 4, 25 → 4, 31 → 3. No encadeamento, o mais novo fica na frente da lista. Na sondagem linear, 25 vai para o 5 e 31 vai para o 6. |
| **23. Hash humano** | Dinâmica: os cantos da sala são os espaços 0 a 4. Cada pessoa calcula (dia do aniversário) mod 5 e vai para o seu canto. Mostrar as colisões e o fator de carga. Depois: "a mochila cresceu, agora é mod 10", e todo mundo muda de lugar (rehash). |
| **24. Revisão** | Perguntar à turma as três perguntas antes de mostrar as respostas. |
| **25. Encerramento** | "Tabela hash troca procura por cálculo." Agradecer, abrir para perguntas e mostrar o link do repositório. |

---

## Perguntas que o professor provavelmente vai fazer

### As 3 básicas (TODOS precisam saber)

**1. Por que a busca na tabela hash é O(1)?**
> Porque a função hash calcula direto o índice do array onde a chave está, e acessar uma posição de array é O(1). Como as listas de cada bucket são curtas (fator de carga ≤ 0,75), olhamos só 1 ou 2 itens em média.

**2. O que é colisão e como vocês trataram?**
> É quando duas chaves diferentes caem no mesmo bucket. Usamos encadeamento: cada bucket tem uma lista ligada, e os itens que colidem ficam nessa lista.

**3. Qual o pior caso e quando acontece?**
> O(n), quando todas as chaves caem no mesmo bucket (função hash ruim ou muito azar). Mostramos isso com o `InventarioHashRuim`.

### Outras prováveis

**Por que fazer rehash quando passa de 0,75?**
> Acima disso as listas começam a crescer e a busca fica lenta. 0,75 é um equilíbrio entre memória gasta e velocidade, e é o mesmo valor do `HashMap` do Java.

**Por que os itens mudam de posição no rehash?**
> Porque a função hash termina com `% tamanho`. Mudou o tamanho, mudou o resultado.

**O rehash não deixa a inserção O(n)?**
> Aquela inserção específica, sim. Mas como o tamanho dobra, ele acontece raramente. Na média (custo amortizado), cada inserção continua O(1).

**Por que 31 na função hash?**
> É primo e ímpar, o que ajuda a espalhar os valores, e é o mesmo valor do `String.hashCode()` do Java. Multiplicar faz a ordem das letras importar.

**Qual a diferença entre encadeamento e endereçamento aberto?**
> No encadeamento, cada bucket guarda uma lista. No endereçamento aberto, cada bucket guarda um item só e, na colisão, procura-se outro bucket livre (sondagem linear, quadrática ou hash duplo).

**Por que não usaram o `HashMap` do Java direto?**
> Porque o tema é a estrutura e o funcionamento. Construímos a nossa para mostrar como funciona por dentro, e comparamos com o `HashMap` para provar que ela está correta e é eficiente.

**O que acontece se eu usar um objeto meu como chave no `HashMap`?**
> É preciso sobrescrever `equals` e `hashCode`. Objetos iguais precisam ter o mesmo hash, senão o `HashMap` procura no bucket errado.

**Hash de senha é a mesma coisa?**
> É a mesma ideia de transformar dados num número, mas com outro objetivo. Hash criptográfico (SHA-256, bcrypt) busca segurança e ser difícil de reverter. O da tabela hash busca velocidade e espalhamento.

---

## Checklist antes da apresentação

- [ ] Cada um leu o guia inteiro pelo menos uma vez (não só a sua parte).
- [ ] Cada um fez na mão o exercício 1 do guia (`hash("Arco")`) e o exercício do slide 22.
- [ ] Testaram `javac` e `java` **no computador da apresentação** (se der erro de versão: `javac --release 8 -d out src/*.java`).
- [ ] Levaram o PDF dos slides no pendrive ou no celular.
- [ ] Ensaiaram juntos com cronômetro: **máximo de 30 minutos**.
