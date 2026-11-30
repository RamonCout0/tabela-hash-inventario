# Tabela Hash: Estrutura e Funcionamento 🎒

**Grupo:** Grupo 4
**Tema:** 2. Tabela Hash · 2.1 Estrutura e funcionamento
**Integrantes:** Aaron · Ramon · Neemias · Thais

Explicamos tabela hash usando o **inventário (mochila) de um personagem de RPG**: cada espaço da mochila é um *bucket*, e uma "regra mágica" (a **função hash**) diz em que espaço cada item fica.

---

## 📚 Documentação do projeto

| # | Artefato | Arquivo |
|---|---|---|
| 1 | **Guia de estudo** (teoria + prática, do zero) | [`docs/01-guia-de-estudo.md`](docs/01-guia-de-estudo.md) |
| 2 | **Situação-problema e solução** (estilo maratona) | [`docs/02-situacao-problema.md`](docs/02-situacao-problema.md) |
| 3 | **Apresentação** (31 slides) | [`slides/apresentacao.pdf`](slides/apresentacao.pdf) · versão editável com anotações do que falar: [`slides/apresentacao.pptx`](slides/apresentacao.pptx) · roteiro, divisão e perguntas: [`docs/03-roteiro-apresentacao.md`](docs/03-roteiro-apresentacao.md) |

**Comece pelo guia de estudo.** Ele foi escrito para quem nunca viu o assunto.

---

## 💻 Código (Java)

| Arquivo | O que é |
|---|---|
| [`src/Inventario.java`](src/Inventario.java) | **Nossa tabela hash feita do zero:** função hash polinomial, encadeamento, fator de carga e rehash. Comentada linha a linha. |
| [`src/DemoInventario.java`](src/DemoInventario.java) | Demonstração passo a passo: cálculo do hash, colisão, rehash e função hash ruim |
| [`src/BauDaGuilda.java`](src/BauDaGuilda.java) | Solução da situação-problema "O Baú da Guilda" |
| [`src/Comparacao.java`](src/Comparacao.java) | Corrida de tempo: lista × hash ruim × nossa hash × `HashMap`, conferindo que as respostas são iguais |
| [`src/InventarioLista.java`](src/InventarioLista.java) | Versão ingênua com lista (O(n)), para comparação |
| [`src/InventarioHashRuim.java`](src/InventarioHashRuim.java) | Tabela com função hash péssima (tudo no espaço 0), para comparação |

### Como rodar

Precisa do Java 8 ou superior. Na pasta do projeto:

```bash
javac -d out src/*.java

java -cp out DemoInventario                       # demonstração passo a passo
java -cp out BauDaGuilda < exemplos/entrada1.txt  # resolve o exemplo do problema
java -cp out Comparacao                           # corrida de tempo
```

A saída esperada de `BauDaGuilda` para o exemplo está em [`exemplos/saida1.txt`](exemplos/saida1.txt).

> **Deu `UnsupportedClassVersionError`?** O seu `javac` é mais novo que o seu `java`.
> Compile assim: `javac --release 8 -d out src/*.java`

> **No PowerShell**, o `<` não funciona. Use:
> `Get-Content exemplos/entrada1.txt | java -cp out BauDaGuilda`

### Resultado da corrida de tempo

| Operações | Lista | Hash ruim | **Nossa hash** | HashMap Java |
|---|---|---|---|---|
| 10.000 | 44,7 ms | 82,3 ms | **1,8 ms** | 6,8 ms |
| 50.000 | 1.826 ms | 1.778 ms | **7,1 ms** | 7,4 ms |
| 200.000 | lento demais | lento demais | **69 ms** | 29 ms |

---

## 📁 Estrutura

```
├── README.md
├── docs/
│   ├── 01-guia-de-estudo.md
│   ├── 02-situacao-problema.md
│   └── 03-roteiro-apresentacao.md
├── slides/
│   ├── apresentacao.pdf
│   └── apresentacao.pptx
├── src/
│   ├── Inventario.java
│   ├── InventarioHashRuim.java
│   ├── InventarioLista.java
│   ├── DemoInventario.java
│   ├── BauDaGuilda.java
│   └── Comparacao.java
└── exemplos/
    ├── entrada1.txt
    └── saida1.txt
```
