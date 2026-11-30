/**
 * DEMONSTRACAO PASSO A PASSO (para rodar ao vivo na apresentacao)
 *
 * Mostra:
 *   1. Como a funcao hash calcula o espaco de um item
 *   2. Itens entrando na mochila e uma COLISAO acontecendo
 *   3. Usar itens (e o item sumir quando acaba)
 *   4. O REHASH quando a mochila enche
 *   5. O que acontece com uma funcao hash ruim
 *
 * Como rodar:
 *   javac -d out src/*.java
 *   java -cp out DemoInventario
 */
public class DemoInventario {

    public static void main(String[] args) {
        titulo("1) A FUNCAO HASH: em qual espaco vai a 'Pocao'? (mochila de 8 espacos)");
        explicarHash("Pocao", 8);

        titulo("2) GUARDANDO ITENS NA MOCHILA");
        Inventario mochila = new Inventario(8);
        String[] itens   = {"Espada", "Pocao", "Escudo", "Arco", "Flecha"};
        long[]   qtds    = {1,         5,       1,        1,      20};
        for (int i = 0; i < itens.length; i++) {
            mochila.adicionar(itens[i], qtds[i]);
            System.out.printf("  adicionar(\"%s\", %d)  -> vai para o espaco %d%n",
                    itens[i], qtds[i], mochila.hash(itens[i]));
        }
        System.out.println();
        mochila.imprimir();

        titulo("3) CONSULTANDO E USANDO ITENS");
        System.out.println("  consultar(\"Pocao\")  = " + mochila.consultar("Pocao"));
        System.out.println("  usar(\"Pocao\", 2)    = " + mochila.usar("Pocao", 2) + "  (sobram 3)");
        System.out.println("  usar(\"Pocao\", 10)   = " + mochila.usar("Pocao", 10) + " (nao tem 10!)");
        System.out.println("  usar(\"Espada\", 1)   = " + mochila.usar("Espada", 1) + "  (acabou, sai da mochila)");
        System.out.println("  consultar(\"Machado\")= " + mochila.consultar("Machado") + "  (nunca teve)");
        System.out.println();
        mochila.imprimir();

        titulo("4) ENCHENDO A MOCHILA ATE ACONTECER O REHASH");
        String[] mais = {"Elmo", "Bota", "Anel"};
        for (String item : mais) {
            int capAntes = mochila.capacidade();
            mochila.adicionar(item, 1);
            System.out.printf("  adicionar(\"%s\")  fator de carga agora = %.2f%n",
                    item, mochila.fatorDeCarga());
            if (mochila.capacidade() != capAntes) {
                System.out.printf("  >>> passou de 0,75! REHASH: mochila de %d -> %d espacos%n",
                        capAntes, mochila.capacidade());
            }
        }
        System.out.println();
        mochila.imprimir();
        System.out.println("  Repare: os itens MUDARAM de espaco, porque agora e '% 16' e nao '% 8'.");

        titulo("5) E SE A FUNCAO HASH FOR RUIM? (todo mundo no espaco 0)");
        Inventario ruim = new InventarioHashRuim();
        for (String item : new String[]{"Espada", "Pocao", "Escudo", "Arco", "Flecha"}) {
            ruim.adicionar(item, 1);
        }
        ruim.imprimir();
        System.out.println("  Tudo virou UMA lista so. Para achar a 'Espada' tem que passar por todos: O(n).");
    }

    /** Refaz a conta da funcao hash mostrando cada passo. */
    private static void explicarHash(String nome, int capacidade) {
        long h = 0;
        System.out.println("  Regra: para cada letra, h = (h * 31 + codigo_da_letra) % " + capacidade);
        System.out.println();
        for (char c : nome.toCharArray()) {
            long novo = (h * 31 + c) % capacidade;
            System.out.printf("  letra '%c' (codigo %3d):  (%d * 31 + %d) %% %d = %d%n",
                    c, (int) c, h, (int) c, capacidade, novo);
            h = novo;
        }
        System.out.println();
        System.out.println("  Resultado: \"" + nome + "\" vai para o espaco " + h);
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("==========================================================================");
        System.out.println(texto);
        System.out.println("==========================================================================");
    }
}
