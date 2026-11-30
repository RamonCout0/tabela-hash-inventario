# Roteiro da Apresentação (30 minutos)

> **Tema condutor:** o inventário (mochila) de um personagem de RPG.
> **Regra de ouro:** sempre falar o nome da analogia **e** o nome técnico
> ("o espaço da mochila, que tecnicamente é o *bucket*").

| Parte | Quem | Tempo | Conteúdo | Código mostrado |
|---|---|---|---|---|
| 1 | **Aaron** | ~7 min | O problema e a função hash | `hash()`, classe `No` |
| 2 | **Ramon** | ~7 min | Colisões | `adicionar()`, `consultar()` |
| 3 | **Neemias** | ~7 min | Fator de carga, rehash e remoção | `usar()`, `rehash()`, demo ao vivo |
| 4 | **Thais** | ~7 min | Situação-problema e conclusão | `BauDaGuilda`, corrida de tempo |
| — | todos | ~2 min | Perguntas | — |

> A divisão é uma sugestão: troquem entre vocês como preferirem.
> Mas **todos** precisam saber responder as 3 perguntas básicas do final deste arquivo.

---

## Parte 1 · Aaron: O problema e a função hash

**Estudar:** guia, seções 0, 1, 2 e 3.

**Slides:**
1. **Capa:** nome do grupo, tema, integrantes.
2. **"O herói precisa de uma poção no meio da batalha":** a mochila é uma lista e ele procura item por item. Explicar O(n).
3. **A mochila mágica:** espaços numerados + uma regra que diz onde cada item fica. Tabela "analogia × nome técnico" (guia, seção 2).
4. **A função hash:** a fórmula `h = (h * 31 + letra) % tamanho`.
5. **Conta na mão:** "Pocao" → espaço 2 (tabela da seção 3.3 do guia). Façam a conta passo a passo **na frente da turma**.
6. **Boa função hash:** determinística, rápida, espalhada. Por que 31 e por que multiplicar ("amor" × "roma").

**Código para mostrar:** o método `hash()` em `Inventario.java` (são só 6 linhas).

**Frase de passagem para o Ramon:**
> "Mas e se dois itens caírem no mesmo espaço?"

---

## Parte 2 · Ramon: Colisões

**Estudar:** guia, seção 4 e seções 7.1 a 7.5.

**Slides:**
1. **"Arco" e "Flecha" caem os dois no espaço 5:** isso é uma colisão.
2. **Dá para evitar?** Não totalmente (casa dos pombos: infinitos nomes, poucos espaços).
3. **Encadeamento:** cada espaço tem uma "pilha" (lista ligada). Desenho `[Flecha] → [Arco] → null`.
4. **Como fica a mochila:** o print da demo, parte 2, com `<-- COLISAO!`.
5. **Endereçamento aberto (só para conhecer):** se está ocupado, vai para o próximo. Citar o problema da remoção (marcador "removido").
6. **Tabela comparando os dois** (guia, seção 4.4).

**Código para mostrar:**
- `consultar()`: "vai direto no espaço e percorre **só** a pilha dele".
- `adicionar()`: a linha `espacos[i] = new No(nome, qtd, espacos[i]);` que coloca o item novo no começo da pilha.

**Frase de passagem para o Neemias:**
> "E se a mochila for enchendo cada vez mais?"

---

## Parte 3 · Neemias: Fator de carga, rehash e remoção

**Estudar:** guia, seções 5, 6 e 7.6 a 7.8.

**Slides:**
1. **Fator de carga:** itens ÷ espaços. Exemplo 6/8 = 0,75.
2. **Mochila cheia = pilhas grandes = lento.**
3. **Rehash:** passou de 0,75, cria uma mochila com o dobro e recoloca todos.
4. **Por que os itens mudam de lugar:** tabela Elmo 1 → 9, Escudo 3 → 11 (por causa do `% tamanho`).
5. **Custo amortizado:** "trocar de mochila dá trabalho, mas é raro".
6. **Tabela de complexidade:** O(1) médio, O(n) pior caso.

**Demo ao vivo (o momento mais legal):**
```bash
javac -d out src/*.java
java -cp out DemoInventario
```
Mostrar as partes 3 (usar item, item sumindo), 4 (rehash acontecendo) e **5 (função hash ruim, tudo no espaço 0)**.

**Código para mostrar:** `rehash()` e o trecho de remoção `anterior.proximo = atual.proximo;`.

**Frase de passagem para a Thais:**
> "Beleza, funciona. Mas faz diferença de verdade num problema grande?"

---

## Parte 4 · Thais: Situação-problema e conclusão

**Estudar:** [`02-situacao-problema.md`](02-situacao-problema.md) inteiro e guia, seções 8 e 9.

**Slides:**
1. **Enunciado do Baú da Guilda:** as 4 ações, Q até 200.000, 1 segundo.
2. **Exemplo de entrada e saída** (explicar linha por linha).
3. **Solução ingênua:** lista, O(Q²), cerca de 10¹⁰ operações, TLE.
4. **Solução com tabela hash:** cada ação vira uma operação O(1), total O(Q).
5. **Corrida de tempo ao vivo:**
   ```bash
   java -cp out Comparacao
   ```
   Destaque: **50 mil ações → lista 1,8 s × nossa hash 7 ms**.
6. **Onde hash aparece no mundo real:** estoque de loja, cache, banco de dados, login/sessões, `dict` do Python.
7. **Quando NÃO usar:** precisa de ordem ou de busca por faixa (usar árvore).
8. **Conclusão + obrigado + link do repositório.**

**Código para mostrar:** o `switch` de `BauDaGuilda.java`, mostrando que cada `case` é uma linha chamando a tabela.

---

## Perguntas que o professor provavelmente vai fazer

### As 3 básicas (TODOS precisam saber)

**1. Por que a busca na tabela hash é O(1)?**
> Porque a função hash calcula direto o índice do array onde a chave está. Acessar uma posição de array é O(1). Como as listas de cada bucket são pequenas (fator de carga ≤ 0,75), olhamos só 1 ou 2 itens em média.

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
> É primo e ímpar, o que ajuda a espalhar os valores. É o mesmo valor do `String.hashCode()` do Java. Multiplicar faz a ordem das letras importar.

**Qual a diferença entre encadeamento e endereçamento aberto?**
> No encadeamento, cada bucket guarda uma lista. No endereçamento aberto, cada bucket guarda um item só e, na colisão, procura-se outro bucket livre (sondagem linear, quadrática ou hash duplo).

**Por que não usaram o `HashMap` do Java direto?**
> Porque o tema é a estrutura e o funcionamento. Construímos a nossa para mostrar como funciona por dentro, e comparamos com o `HashMap` para provar que ela está correta e é eficiente.

**O que acontece se eu usar um objeto meu como chave no `HashMap`?**
> É preciso sobrescrever `equals` e `hashCode`. Objetos iguais precisam ter o mesmo hash, senão o `HashMap` procura no bucket errado.

**Hash de senha é a mesma coisa?**
> É a mesma ideia de transformar dados num número, mas com outro objetivo. Hash criptográfico (SHA-256, bcrypt) busca segurança e ser difícil de reverter. O da tabela hash busca velocidade e espalhamento.

---

## Checklist antes do dia 02/12

- [ ] Cada um leu o guia inteiro pelo menos uma vez (não só a sua parte).
- [ ] Cada um fez na mão o exercício 1 do guia (`hash("Arco")`).
- [ ] Testaram `javac` e `java` **no computador da apresentação** (ou levem prints de reserva).
- [ ] Ensaiaram juntos com cronômetro: **máximo de 30 minutos**.
- [ ] O link do repositório está no último slide e foi entregue.
