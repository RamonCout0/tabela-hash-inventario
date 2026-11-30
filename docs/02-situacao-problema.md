# Situação-Problema: O Baú da Guilda

> Problema no estilo **maratona de programação**, resolvido em Java com a **nossa própria tabela hash**
> ([`src/Inventario.java`](../src/Inventario.java)).

---

## Enunciado

Na guilda *Lâmina de Cobre*, todos os jogadores compartilham um **baú** de itens.
Durante um evento, o servidor do jogo recebe uma enxurrada de ações dos jogadores, e você foi contratado para escrever o sistema que controla o baú.

Cada ação é uma das quatro abaixo:

| Ação | Significado | Saída |
|---|---|---|
| `ADD item qtd` | Um jogador guarda `qtd` unidades de `item` no baú | nada |
| `USE item qtd` | Um jogador tenta retirar `qtd` unidades de `item`. Se houver o suficiente, a retirada acontece. Se a quantidade chegar a zero, o item deixa de existir no baú. | `OK` se conseguiu, `FALTA` se não havia o suficiente (e nada muda) |
| `QRY item` | Consulta quantas unidades de `item` existem | a quantidade (0 se não existir) |
| `CNT` | Quantos itens **diferentes** existem no baú agora | esse número |

### Entrada

A primeira linha contém um inteiro **Q** (1 ≤ Q ≤ 200.000), o número de ações.
Cada uma das **Q** linhas seguintes contém uma ação no formato acima.

- `item` é uma palavra de 1 a 20 caracteres (letras, dígitos ou `_`).
- `qtd` é um inteiro, 1 ≤ qtd ≤ 10⁹.

### Saída

Para cada ação `USE`, `QRY` e `CNT`, imprima uma linha com a resposta.

### Limite de tempo

1 segundo.

### Exemplo

| Entrada | Saída |
|---|---|
| <pre>10<br>ADD pocao 5<br>ADD espada 1<br>QRY pocao<br>USE pocao 2<br>USE pocao 10<br>QRY pocao<br>CNT<br>USE espada 1<br>CNT<br>QRY machado</pre> | <pre>5<br>OK<br>FALTA<br>3<br>2<br>OK<br>1<br>0</pre> |

**Explicando o exemplo:**
- Guardamos 5 poções e 1 espada.
- `QRY pocao` → **5**.
- `USE pocao 2` → tinha 5, sobram 3 → **OK**.
- `USE pocao 10` → só tem 3 → **FALTA** (nada muda).
- `QRY pocao` → **3**.
- `CNT` → poção e espada → **2**.
- `USE espada 1` → **OK**, e a espada acaba, saindo do baú.
- `CNT` → só a poção → **1**.
- `QRY machado` → nunca existiu → **0**.

---

## Pensando na solução

### Tentativa 1: lista comum (ingênua)

Guardar os itens numa lista e, a cada ação, **procurar o item percorrendo a lista**.

- Cada ação custa O(n), onde n é o número de itens no baú.
- Com Q = 200.000 ações e até ~100.000 itens diferentes, são cerca de **10¹⁰ comparações**.
- Um computador faz por volta de 10⁸ operações simples por segundo, então levaria **minutos**.
- Resultado na maratona: **TLE (Time Limit Exceeded)**. ❌

Código: [`src/InventarioLista.java`](../src/InventarioLista.java)

### Tentativa 2: tabela hash ✅

Toda ação começa com **"achar o item pelo nome"**. É exatamente o que a tabela hash faz em O(1):

| Ação | Operação na tabela hash | Custo médio |
|---|---|---|
| `ADD` | `adicionar(item, qtd)` | O(1) |
| `USE` | `usar(item, qtd)`, que remove o item se zerar | O(1) |
| `QRY` | `consultar(item)` | O(1) |
| `CNT` | `tamanho()` (um contador mantido pela tabela) | O(1) |

**Complexidade total: O(Q).** Para Q = 200.000, isso roda em milissegundos.

Detalhes que fazem diferença em maratona:
- **`long` em vez de `int`:** até 200.000 × 10⁹ unidades podem ser somadas, e um `int` (máx. ~2,1 bilhões) estouraria.
- **`CNT` em O(1):** a tabela mantém `quantidadeDeItens` atualizado em cada inserção e remoção, em vez de contar tudo a cada pergunta.
- **Leitura rápida:** `BufferedReader` em vez de `Scanner`, e a saída acumulada num `StringBuilder` impresso uma vez só.

Código: [`src/BauDaGuilda.java`](../src/BauDaGuilda.java)

---

## Resultado: corrida de tempo

O programa [`src/Comparacao.java`](../src/Comparacao.java) gera ações aleatórias, roda as quatro estruturas e **confere que todas dão as mesmas respostas**:

| Ações | Lista (O(n)) | Hash ruim (tudo no espaço 0) | **Nossa tabela hash** | HashMap do Java |
|---|---|---|---|---|
| 1.000 | 5,2 ms | 5,1 ms | **1,5 ms** | 0,4 ms |
| 10.000 | 44,7 ms | 82,3 ms | **1,8 ms** | 6,8 ms |
| 50.000 | 1.826 ms | 1.778 ms | **7,1 ms** | 7,4 ms |
| 200.000 | pulado (lento demais) | pulado | **69 ms** | 29 ms |

**Conclusões:**
1. A lista estoura o tempo já com 50 mil ações. Com 200 mil, nem vale a pena esperar.
2. Uma tabela hash com **função hash ruim** é tão lenta quanto a lista: a qualidade da função hash é essencial.
3. A nossa tabela, feita do zero, tem desempenho do mesmo nível do `HashMap` da biblioteca do Java.

---

## Como rodar

```bash
javac -d out src/*.java
java -cp out BauDaGuilda < exemplos/entrada1.txt   # resolve o exemplo
java -cp out Comparacao                            # corrida de tempo
```

---

⬅️ Anterior: [Guia de estudo](01-guia-de-estudo.md) · ➡️ Próximo: [Roteiro da apresentação](03-roteiro-apresentacao.md)
