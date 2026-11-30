/**
 * ============================================================================
 *  INVENTARIO = NOSSA PROPRIA TABELA HASH (feita do zero, sem HashMap)
 * ============================================================================
 *
 *  Pense numa MOCHILA com varios ESPACOS numerados (0, 1, 2, ...).
 *
 *    - Cada ESPACO da mochila e um "bucket" (balde) do array.
 *    - A CHAVE e o nome do item ("Espada", "Pocao"...).
 *    - O VALOR e a quantidade daquele item.
 *    - A FUNCAO HASH e a "regra magica" que transforma o nome do item
 *      no numero do espaco onde ele deve ficar.
 *
 *  Quando dois itens caem no MESMO espaco, temos uma COLISAO.
 *  Aqui resolvemos colisoes por ENCADEAMENTO: cada espaco guarda uma
 *  pequena lista ligada (uma "pilha" de itens naquele espaco).
 *
 *  Quando a mochila fica cheia demais (FATOR DE CARGA > 0,75),
 *  fazemos REHASH: trocamos por uma mochila com o dobro de espacos
 *  e recolocamos todos os itens.
 *
 *  Custo medio de adicionar / consultar / usar: O(1).
 *  Pior caso (todos os itens no mesmo espaco):  O(n).
 * ============================================================================
 */
public class Inventario {

    // ------------------------------------------------------------------------
    // 1) O "NO": cada item guardado na mochila
    // ------------------------------------------------------------------------
    // Cada no guarda um item e aponta para o PROXIMO item do mesmo espaco.
    // E isso que forma a lista ligada (o encadeamento) dentro de um espaco.
    protected static class No {
        String nome;      // chave
        long quantidade;  // valor (long porque a soma pode passar de 2 bilhoes)
        No proximo;       // proximo item no MESMO espaco (ou null se for o ultimo)

        No(String nome, long quantidade, No proximo) {
            this.nome = nome;
            this.quantidade = quantidade;
            this.proximo = proximo;
        }
    }

    // ------------------------------------------------------------------------
    // 2) Os dados da tabela
    // ------------------------------------------------------------------------
    private static final double FATOR_DE_CARGA_MAXIMO = 0.75;

    protected No[] espacos;   // o array de buckets (a mochila em si)
    private int quantidadeDeItens; // quantos itens DIFERENTES estao guardados
    private int rehashesFeitos;    // so para curiosidade / apresentacao

    public Inventario() {
        this(8); // mochila comeca com 8 espacos
    }

    public Inventario(int capacidadeInicial) {
        espacos = new No[capacidadeInicial];
        quantidadeDeItens = 0;
    }

    // ------------------------------------------------------------------------
    // 3) A FUNCAO HASH: nome do item -> numero do espaco
    // ------------------------------------------------------------------------
    // Ideia (hash polinomial, a mesma do String.hashCode() do Java):
    //   percorre as letras e faz  h = h * 31 + codigoDaLetra
    //   e no fim pega o resto da divisao pelo numero de espacos.
    //
    // Fazemos o "% capacidade" a cada passo so para o numero nao ficar
    // gigante. O resultado sempre fica entre 0 e capacidade-1.
    //
    // Por que 31? E um numero primo impar: ajuda a ESPALHAR bem os itens.
    // Por que multiplicar? Para a ORDEM das letras importar:
    //   "amor" e "roma" tem as mesmas letras mas devem ir a espacos diferentes.
    protected int hash(String nome) {
        long h = 0;
        for (int i = 0; i < nome.length(); i++) {
            char letra = nome.charAt(i);
            h = (h * 31 + letra) % espacos.length;
        }
        return (int) h;
    }

    // ------------------------------------------------------------------------
    // 4) CONSULTAR: quantos desse item eu tenho?
    // ------------------------------------------------------------------------
    // Passo 1: calcula o espaco com a funcao hash        -> O(1)
    // Passo 2: procura o item SO dentro daquele espaco   -> normalmente 1 ou 2 itens
    public long consultar(String nome) {
        No atual = espacos[hash(nome)];
        while (atual != null) {
            if (atual.nome.equals(nome)) {
                return atual.quantidade; // achou!
            }
            atual = atual.proximo;       // colisao: olha o proximo da pilha
        }
        return 0; // nao tem esse item na mochila
    }

    // ------------------------------------------------------------------------
    // 5) ADICIONAR: guarda 'qtd' unidades do item
    // ------------------------------------------------------------------------
    public void adicionar(String nome, long qtd) {
        int i = hash(nome);

        // Se o item ja existe no espaco, so soma a quantidade.
        No atual = espacos[i];
        while (atual != null) {
            if (atual.nome.equals(nome)) {
                atual.quantidade += qtd;
                return;
            }
            atual = atual.proximo;
        }

        // Item novo: coloca no INICIO da lista daquele espaco (e O(1)).
        // Se o espaco ja tinha alguem, isso e uma COLISAO resolvida por encadeamento.
        espacos[i] = new No(nome, qtd, espacos[i]);
        quantidadeDeItens++;

        // Mochila cheia demais? Troca por uma maior.
        if (fatorDeCarga() > FATOR_DE_CARGA_MAXIMO) {
            rehash();
        }
    }

    // ------------------------------------------------------------------------
    // 6) USAR: gasta 'qtd' unidades. Retorna false se nao tiver o suficiente.
    //    Se a quantidade chegar a zero, o item SAI da mochila.
    // ------------------------------------------------------------------------
    public boolean usar(String nome, long qtd) {
        int i = hash(nome);
        No anterior = null;
        No atual = espacos[i];

        while (atual != null) {
            if (atual.nome.equals(nome)) {
                if (atual.quantidade < qtd) {
                    return false;          // nao tem o suficiente
                }
                atual.quantidade -= qtd;
                if (atual.quantidade == 0) {
                    removerNo(i, anterior, atual);
                }
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }
        return false; // item nem existe
    }

    // ------------------------------------------------------------------------
    // 7) REMOVER: joga o item inteiro fora
    // ------------------------------------------------------------------------
    public boolean remover(String nome) {
        int i = hash(nome);
        No anterior = null;
        No atual = espacos[i];
        while (atual != null) {
            if (atual.nome.equals(nome)) {
                removerNo(i, anterior, atual);
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }
        return false;
    }

    // Tirar um no de uma lista ligada = fazer quem estava antes "pular" ele.
    private void removerNo(int espaco, No anterior, No atual) {
        if (anterior == null) {
            espacos[espaco] = atual.proximo;   // era o primeiro do espaco
        } else {
            anterior.proximo = atual.proximo;  // estava no meio/fim
        }
        quantidadeDeItens--;
    }

    // ------------------------------------------------------------------------
    // 8) FATOR DE CARGA e REHASH
    // ------------------------------------------------------------------------
    // Fator de carga = itens / espacos. Ex.: 6 itens em 8 espacos = 0,75.
    // Quanto maior, mais colisoes, mais lenta a busca.
    public double fatorDeCarga() {
        return (double) quantidadeDeItens / espacos.length;
    }

    // REHASH: cria uma mochila com o DOBRO de espacos e recoloca tudo.
    // IMPORTANTE: os itens MUDAM de espaco, porque a funcao hash usa
    // "% capacidade" e a capacidade mudou! Por isso nao da para so copiar.
    private void rehash() {
        No[] antigos = espacos;
        espacos = new No[antigos.length * 2];

        for (No primeiro : antigos) {
            No atual = primeiro;
            while (atual != null) {
                No proximo = atual.proximo;      // guarda antes de mexer
                int novoEspaco = hash(atual.nome);
                atual.proximo = espacos[novoEspaco];
                espacos[novoEspaco] = atual;
                atual = proximo;
            }
        }
        rehashesFeitos++;
    }

    // ------------------------------------------------------------------------
    // 9) Utilidades para a apresentacao
    // ------------------------------------------------------------------------
    public int tamanho()        { return quantidadeDeItens; }
    public int capacidade()     { return espacos.length; }
    public int rehashesFeitos() { return rehashesFeitos; }

    /** Mostra a mochila por dentro: cada espaco e a "pilha" de itens nele. */
    public void imprimir() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < espacos.length; i++) {
            sb.append(String.format("  [%2d] ", i));
            No atual = espacos[i];
            if (atual == null) {
                sb.append("(vazio)");
            }
            int nesteEspaco = 0;
            while (atual != null) {
                if (nesteEspaco > 0) sb.append(" -> ");
                sb.append(atual.nome).append(" x").append(atual.quantidade);
                nesteEspaco++;
                atual = atual.proximo;
            }
            if (nesteEspaco > 1) sb.append("   <-- COLISAO!");
            sb.append('\n');
        }
        sb.append(String.format("  Itens: %d | Espacos: %d | Fator de carga: %.2f%n",
                quantidadeDeItens, espacos.length, fatorDeCarga()));
        System.out.print(sb);
    }
}
