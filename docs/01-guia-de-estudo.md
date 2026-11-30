# Guia de Estudo: Tabela Hash — Estrutura e Funcionamento

> **Para quem é este guia:** para quem **nunca viu** tabela hash na vida.
> Vamos explicar tudo usando o **inventário (mochila) de um personagem de RPG**.
> Leia na ordem. Cada parte depende da anterior.

---

## Sumário

0. [Antes de começar: o que é O(1) e O(n)?](#0-antes-de-começar-o-que-é-o1-e-on)
1. [O problema: achar um item rápido](#1-o-problema-achar-um-item-rápido)
2. [A ideia: a mochila mágica](#2-a-ideia-a-mochila-mágica)
3. [A função hash](#3-a-função-hash)
4. [Colisões](#4-colisões)
5. [Fator de carga e rehash](#5-fator-de-carga-e-rehash)
6. [Quanto custa cada operação](#6-quanto-custa-cada-operação)
7. [Lendo o nosso código, parte por parte](#7-lendo-o-nosso-código-parte-por-parte)
8. [Tabela hash no Java "de verdade"](#8-tabela-hash-no-java-de-verdade)
9. [Quando NÃO usar tabela hash](#9-quando-não-usar-tabela-hash)
10. [Glossário rápido](#10-glossário-rápido)
11. [Exercícios (com respostas)](#11-exercícios-com-respostas)

---

## 0. Antes de começar: o que é O(1) e O(n)?

A notação **O(...)** ("Big O") diz **como o tempo cresce** quando a quantidade de dados cresce.
Chamamos a quantidade de dados de **n**.

| Notação | Nome | Exemplo do dia a dia | Se n dobrar... |
|---|---|---|---|
| **O(1)** | constante | Abrir o armário nº 7 sabendo que é o nº 7 | o tempo **não muda** |
| **O(log n)** | logarítmico | Procurar uma palavra no dicionário abrindo no meio | o tempo aumenta **um pouquinho** |
| **O(n)** | linear | Procurar uma chave olhando bolso por bolso | o tempo **dobra** |
| **O(n²)** | quadrático | Para cada pessoa da sala, comparar com todas as outras | o tempo **quadruplica** |

**Guarde isto:** a tabela hash é famosa porque busca, insere e remove em **O(1) em média**.

---

## 1. O problema: achar um item rápido

Nosso herói carrega 500 itens. No meio da batalha ele precisa de uma **Poção**.

Se a mochila for uma **lista comum**, ele precisa olhar item por item:

```
Espada? não.  Escudo? não.  Arco? não.  Flecha? não. ... Poção? ACHEI!
```

No pior caso ele olha **todos os 500 itens**. Isso é **O(n)**.
Com 1 milhão de itens, seriam até 1 milhão de comparações **para cada busca**.

> **Pergunta que move todo este guia:**
> *Dá para ir direto no lugar certo, sem procurar?*

---

## 2. A ideia: a mochila mágica

Imagine uma mochila com **espaços numerados**: 0, 1, 2, ..., 7.

E uma **regra mágica**: você fala o nome do item e a regra responde o número do espaço.

```
regra("Pocao")  -> 2
regra("Espada") -> 4
regra("Escudo") -> 3
```

- Para **guardar** a Poção: calcula `regra("Pocao") = 2` e coloca no espaço 2.
- Para **achar** a Poção: calcula `regra("Pocao") = 2` e olha **só** o espaço 2.

Não importa se a mochila tem 8 ou 8 milhões de espaços: é **uma conta e uma olhada**. Isso é **O(1)**.

Isso **é** uma tabela hash. Com os nomes técnicos:

| Na mochila | Nome técnico |
|---|---|
| A mochila inteira | **tabela hash** (um array) |
| Cada espaço numerado | **bucket** (balde) ou posição do array |
| O nome do item ("Pocao") | **chave** (key) |
| A quantidade (5 poções) | **valor** (value) |
| A regra mágica | **função hash** |
| O número que a regra devolve | **índice** ou **código hash** |

> 💡 **Na apresentação, falem sempre os dois nomes:**
> "o espaço da mochila, que tecnicamente é o *bucket*".

---

## 3. A função hash

### 3.1 O que ela precisa fazer

A função hash recebe uma **chave** e devolve um **número entre 0 e (tamanho − 1)**.

Uma boa função hash é:

1. **Determinística:** o mesmo nome sempre dá o mesmo número. Se "Pocao" desse 2 hoje e 5 amanhã, nunca acharíamos a poção.
2. **Rápida:** se a regra demorar, perdemos a vantagem.
3. **Espalhada:** itens diferentes devem cair em espaços diferentes o máximo possível.

### 3.2 A nossa função (hash polinomial)

Todo caractere tem um código numérico (tabela ASCII/Unicode): `'P' = 80`, `'o' = 111`, `'c' = 99`, `'a' = 97`...

A regra é:

```
h = 0
para cada letra do nome:
    h = (h * 31 + código_da_letra) % tamanho_da_mochila
o espaço é h
```

O `%` é o **resto da divisão**. Exemplo: `23 % 8 = 7`, porque 23 = 2×8 + **7**.
Ele garante que o resultado fica sempre entre 0 e 7 numa mochila de 8 espaços.

### 3.3 Fazendo na mão: em que espaço vai a "Pocao"? (mochila de 8)

| Letra | Código | Conta | h |
|---|---|---|---|
| P | 80 | (0 × 31 + 80) % 8 | **0** |
| o | 111 | (0 × 31 + 111) % 8 | **7** |
| c | 99 | (7 × 31 + 99) % 8 = 316 % 8 | **4** |
| a | 97 | (4 × 31 + 97) % 8 = 221 % 8 | **5** |
| o | 111 | (5 × 31 + 111) % 8 = 266 % 8 | **2** |

**"Pocao" vai para o espaço 2.** ✅ (É exatamente o que o programa `DemoInventario` imprime.)

### 3.4 Por que multiplicar por 31?

- **Por que multiplicar?** Para a **ordem das letras importar**. Se só somássemos os códigos, "amor", "roma" e "mora" dariam o mesmo número e cairiam todos no mesmo espaço.
- **Por que 31?** É um número **primo** e ímpar, que ajuda a espalhar bem os resultados. É o mesmo número que o `String.hashCode()` do Java usa.

### 3.5 Exemplo de função hash RUIM

```java
int hash(String nome) { return 0; }   // todo mundo no espaço 0
```

Ela é determinística e rápida, mas **não espalha nada**. Todos os itens vão para o espaço 0, e a mochila vira uma lista comum de novo (O(n)). Na seção 6 mostramos o tempo disso.

---

## 4. Colisões

### 4.1 O que é

Calculando os espaços na mochila de 8:

```
Espada -> 4      Pocao  -> 2      Escudo -> 3
Arco   -> 5      Flecha -> 5   ← mesmo espaço do Arco!
```

Quando **dois itens diferentes caem no mesmo espaço**, temos uma **colisão**.

### 4.2 Dá para evitar?

**Não totalmente.** Existem infinitos nomes possíveis e só 8 espaços. Se você tem mais itens do que espaços, pelo menos dois dividem um espaço (o **princípio da casa dos pombos**). E mesmo com poucos itens, colisões acontecem por acaso.

Então toda tabela hash precisa de um **plano para colisões**. Os dois mais famosos:

### 4.3 Solução 1: Encadeamento (é a que o nosso código usa)

Cada espaço guarda uma **pequena lista ligada**: os itens ficam "empilhados" no mesmo espaço.

```
  [ 0] (vazio)
  [ 1] (vazio)
  [ 2] Pocao x5
  [ 3] Escudo x1
  [ 4] Espada x1
  [ 5] Flecha x20 -> Arco x1   <-- COLISÃO!
  [ 6] (vazio)
  [ 7] (vazio)
```

Para achar o **Arco**: calcula `hash("Arco") = 5`, vai ao espaço 5, olha a Flecha (não é) e depois o Arco (achou!).
Ainda é rápido, porque a "pilha" de cada espaço costuma ter só 1 ou 2 itens.

**Lista ligada em 10 segundos:** cada item (chamado de **nó**) guarda seus dados e uma **seta** (referência) para o próximo item. O último aponta para `null`.

```
[Flecha | x20 | ●]──►[Arco | x1 | null]
```

### 4.4 Solução 2: Endereçamento aberto (para conhecer)

Aqui **não** existe pilha: cada espaço guarda **um item só**. Se o espaço está ocupado, procura o próximo livre.

- **Sondagem linear:** tenta 5, depois 6, depois 7, depois 0...
- **Sondagem quadrática:** tenta 5, 5+1, 5+4, 5+9... (pula cada vez mais)
- **Hash duplo:** uma segunda função hash diz o tamanho do pulo.

```
Flecha queria o 5, que já tinha o Arco, então foi para o 6:
  [5] Arco   [6] Flecha
```

**Cuidado com a remoção:** se o Arco for apagado do espaço 5 e deixarmos o espaço vazio, quem procurar a Flecha vai parar no 5 e pensar que ela não existe. Por isso se usa um marcador especial de **"removido"** (chamado *tombstone*, "lápide").

| | Encadeamento | Endereçamento aberto |
|---|---|---|
| Cada espaço guarda | uma lista de itens | um único item |
| Colisão | entra na lista do espaço | procura o próximo espaço livre |
| Pode ter mais itens que espaços? | sim | não |
| Remoção | simples | precisa de marcador "removido" |
| Quem usa | `HashMap` do Java | `dict` do Python |

---

## 5. Fator de carga e rehash

### 5.1 Fator de carga

```
fator de carga (α) = número de itens / número de espaços
```

Exemplo: 6 itens numa mochila de 8 espaços → α = 6/8 = **0,75**.

Quanto mais cheia a mochila, mais colisões e mais longas as pilhas. **A busca vai ficando lenta.**

### 5.2 Rehash: trocar por uma mochila maior

Quando o fator de carga passa de um limite (no nosso código e no `HashMap` do Java, **0,75**):

1. Cria uma mochila com o **dobro** de espaços (8 → 16).
2. **Recalcula o espaço de cada item** e coloca na mochila nova.

**Por que não dá para só copiar?** Porque a função hash termina com `% tamanho`. O tamanho mudou de 8 para 16, então o espaço de cada item **muda**:

| Item | Mochila de 8 (`% 8`) | Mochila de 16 (`% 16`) |
|---|---|---|
| Elmo | 1 | 9 |
| Escudo | 3 | 11 |
| Arco | 5 | 13 |
| Pocao | 2 | 2 |

O resultado no programa `DemoInventario`: depois de adicionar Elmo, Bota e Anel, o fator chega a 7/8 = 0,875, acontece o rehash, e o fator cai para 7/16 = **0,44**.

### 5.3 O rehash não deixa tudo lento?

O rehash custa O(n), mas acontece **raramente**: só quando o tamanho dobra. Dividindo esse custo entre todas as inserções, cada inserção continua custando **O(1) em média**. Isso se chama **custo amortizado**.

> Analogia: trocar de mochila dá trabalho, mas você só troca de vez em quando. Na média, guardar um item continua rápido.

---

## 6. Quanto custa cada operação

| Operação | Caso médio | Pior caso | Lista comum |
|---|---|---|---|
| Consultar | **O(1)** | O(n) | O(n) |
| Adicionar | **O(1)** amortizado | O(n) | O(n)* |
| Remover / usar | **O(1)** | O(n) | O(n) |

\* Para adicionar sem duplicar, a lista precisa primeiro procurar se o item já existe.

**Quando acontece o pior caso?** Quando todos os itens caem no **mesmo espaço** (função hash ruim, ou muito azar). A tabela vira uma lista.

### 6.1 Medindo de verdade (programa `Comparacao`)

Tempo para processar operações aleatórias de inventário:

| Operações | Lista (O(n)) | Hash ruim | **Nossa hash** | HashMap do Java |
|---|---|---|---|---|
| 1.000 | 5,2 ms | 5,1 ms | **1,5 ms** | 0,4 ms |
| 10.000 | 44,7 ms | 82,3 ms | **1,8 ms** | 6,8 ms |
| 50.000 | 1.826 ms | 1.778 ms | **7,1 ms** | 7,4 ms |
| 200.000 | muito lento | muito lento | **69 ms** | 29 ms |

> Os números variam de computador para computador, mas a **diferença de ordem de grandeza** sempre aparece.

**O que observar:**
- Com 5 vezes mais operações (10 mil → 50 mil), a **lista** ficou cerca de **40 vezes** mais lenta. Esse é o comportamento quadrático.
- A **hash ruim** se comporta igual à lista. **A função hash importa!**
- A **nossa hash** fica no mesmo nível do `HashMap` profissional do Java.

---

## 7. Lendo o nosso código, parte por parte

O arquivo é [`src/Inventario.java`](../src/Inventario.java). Abra-o ao lado deste guia.

### 7.1 O nó (um item guardado)

```java
protected static class No {
    String nome;      // chave
    long quantidade;  // valor
    No proximo;       // próximo item no MESMO espaço (ou null)
}
```

### 7.2 Os dados da tabela

```java
protected No[] espacos;        // a mochila: um array de listas ligadas
private int quantidadeDeItens; // quantos itens diferentes existem
```

`espacos[3]` é o **primeiro item** da pilha do espaço 3 (ou `null` se estiver vazio).

### 7.3 Função hash

```java
protected int hash(String nome) {
    long h = 0;
    for (int i = 0; i < nome.length(); i++) {
        h = (h * 31 + nome.charAt(i)) % espacos.length;
    }
    return (int) h;
}
```

É exatamente a conta da seção 3.3.

### 7.4 Consultar

```java
public long consultar(String nome) {
    No atual = espacos[hash(nome)];   // 1. vai direto no espaço certo
    while (atual != null) {           // 2. percorre SÓ a pilha desse espaço
        if (atual.nome.equals(nome)) return atual.quantidade;
        atual = atual.proximo;
    }
    return 0;                         // 3. não achou: não tem o item
}
```

### 7.5 Adicionar

1. Calcula o espaço.
2. Se o item **já existe** naquele espaço, só soma a quantidade.
3. Se é **novo**, cria um nó e coloca **no começo** da pilha (é O(1)).
4. Se o fator de carga passou de 0,75, faz **rehash**.

```java
espacos[i] = new No(nome, qtd, espacos[i]);  // o novo aponta para o antigo primeiro
```

### 7.6 Usar / remover

Procura o item guardando também o nó **anterior**. Para tirar um nó de uma lista ligada, basta fazer o anterior "pular" ele:

```java
anterior.proximo = atual.proximo;   // ninguém mais aponta para 'atual'
```

Se ele era o primeiro do espaço: `espacos[i] = atual.proximo;`

### 7.7 Rehash

```java
No[] antigos = espacos;
espacos = new No[antigos.length * 2];   // mochila nova com o dobro
// para cada item da mochila antiga: recalcula hash() e coloca na nova
```

### 7.8 Imprimir

`imprimir()` mostra a mochila por dentro, com as colisões marcadas. É ótimo para a apresentação.

---

## 8. Tabela hash no Java "de verdade"

No dia a dia, ninguém escreve a própria tabela. O Java já tem:

```java
import java.util.*;

// HashMap: chave -> valor
Map<String, Integer> inventario = new HashMap<>();
inventario.put("Pocao", 5);
inventario.merge("Pocao", 3, Integer::sum);   // soma: agora 8
int qtd = inventario.getOrDefault("Espada", 0);
inventario.remove("Pocao");

// HashSet: só chaves, sem repetição ("já vi isso?")
Set<String> conquistas = new HashSet<>();
conquistas.add("Primeiro Boss");
boolean temConquista = conquistas.contains("Primeiro Boss");   // true
```

**Por dentro**, o `HashMap` faz o mesmo que o nosso `Inventario`: array de buckets, encadeamento, fator de carga 0,75 e rehash dobrando o tamanho. Um detalhe extra: desde o Java 8, quando a lista de um bucket fica grande demais (8 itens), ela vira uma **árvore**, e o pior caso cai de O(n) para O(log n).

### 8.1 Pegadinha: `equals` e `hashCode`

Se você usar **um objeto seu** como chave, precisa ensinar ao Java como calcular o hash dele e como comparar dois objetos:

```java
class Item {
    String nome;
    int nivel;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Item)) return false;
        Item outro = (Item) o;
        return nome.equals(outro.nome) && nivel == outro.nivel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome, nivel);
    }
}
```

**Regra de ouro:** se dois objetos são `equals`, eles **precisam** ter o mesmo `hashCode`.
Sem isso, o `HashMap` procura no espaço errado e diz que o item não existe.

---

## 9. Quando NÃO usar tabela hash

| Você precisa de... | Problema da hash | Use |
|---|---|---|
| Itens **em ordem** (alfabética, por preço) | A hash espalha, não ordena | `TreeMap` (árvore) ou ordenar |
| Busca por **faixa** ("itens com nível 10 a 20") | A hash só acha a chave **exata** | árvore, ou ordenação + busca binária |
| Busca por **parte do nome** ("Poç...") | O hash de "Poç" não tem relação com o de "Poção" | percorrer, ou índices de texto |
| Garantia de tempo no **pior caso** | O pior caso é O(n) | árvore balanceada: O(log n) sempre |

---

## 10. Glossário rápido

- **Tabela hash:** estrutura que guarda pares chave → valor e acha qualquer chave em O(1) médio.
- **Chave:** o que identifica o dado ("Pocao").
- **Valor:** o dado guardado (a quantidade 5).
- **Função hash:** regra que transforma a chave em um índice do array.
- **Bucket:** cada posição do array (cada espaço da mochila).
- **Colisão:** duas chaves diferentes no mesmo bucket.
- **Encadeamento:** resolver colisões com uma lista ligada em cada bucket.
- **Endereçamento aberto:** resolver colisões procurando outro bucket livre.
- **Fator de carga (α):** itens ÷ buckets.
- **Rehash:** aumentar o array e recolocar todos os itens.
- **Custo amortizado:** custo médio por operação considerando que as operações caras são raras.

---

## 11. Exercícios (com respostas)

**1.** Calcule à mão `hash("Arco")` numa mochila de 8 espaços.

<details><summary>Resposta</summary>

A=65 → 65 % 8 = **1** · r=114 → (1·31+114) = 145 % 8 = **1** · c=99 → (1·31+99) = 130 % 8 = **2** · o=111 → (2·31+111) = 173 % 8 = **5**.
**Espaço 5.**
</details>

**2.** "Arco" e "Flecha" caem no espaço 5. Isso é um erro do programa?

<details><summary>Resposta</summary>
Não. É uma <b>colisão</b>, que é normal e inevitável. O encadeamento guarda os dois na lista do espaço 5.
</details>

**3.** Uma mochila tem 16 espaços e 10 itens. Qual é o fator de carga? Vai acontecer rehash ao adicionar mais 3 itens?

<details><summary>Resposta</summary>
10/16 = 0,625. Com 13 itens: 13/16 = 0,8125 > 0,75, então <b>sim</b>: no 13º item a mochila vai para 32 espaços.
</details>

**4.** Por que, depois do rehash, o "Elmo" saiu do espaço 1 e foi para o 9?

<details><summary>Resposta</summary>
Porque a função hash termina com <code>% tamanho</code>. Com tamanho 8 o resultado era 1. Com tamanho 16, a mesma conta dá 9.
</details>

**5.** Se todos os itens caírem no mesmo espaço, qual é o custo de consultar? Por quê?

<details><summary>Resposta</summary>
O(n): a tabela vira uma única lista ligada, e é preciso percorrê-la item por item.
</details>

**6.** Você precisa listar o inventário em ordem alfabética toda hora. Tabela hash é a melhor escolha?

<details><summary>Resposta</summary>
Não é a ideal: a hash não mantém ordem. Um <code>TreeMap</code> (árvore) já mantém os itens ordenados.
</details>

---

➡️ Próximo: [Situação-problema: O Baú da Guilda](02-situacao-problema.md)
