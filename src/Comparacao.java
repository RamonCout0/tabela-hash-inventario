import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * ============================================================================
 *  CORRIDA DE TEMPO: lista x hash ruim x nossa tabela hash x HashMap do Java
 * ============================================================================
 *
 *  Gera operacoes aleatorias do problema "Bau da Guilda" e mede quanto
 *  tempo cada estrutura leva para processar todas elas.
 *  Tambem confere se todas deram as MESMAS respostas (prova de que
 *  a nossa tabela hash esta correta).
 *
 *  Como rodar:
 *    javac -d out src/*.java
 *    java -cp out Comparacao
 * ============================================================================
 */
public class Comparacao {

    // Uma "interface" comum para podermos testar as 4 estruturas do mesmo jeito.
    interface Bau {
        void adicionar(String item, long qtd);
        boolean usar(String item, long qtd);
        long consultar(String item);
        int tamanho();
    }

    // Operacoes pre-geradas: tipo (0=ADD 1=USE 2=QRY 3=CNT), item e quantidade.
    static int[] tipos;
    static String[] nomes;
    static long[] qtds;

    public static void main(String[] args) {
        int[] tamanhos = {1_000, 10_000, 50_000, 200_000};
        int limiteLento = 50_000; // acima disso, lista e hash ruim demoram demais

        System.out.println("Operacoes | Lista (O(n)) | Hash ruim  | Nossa hash | HashMap Java");
        System.out.println("----------+--------------+------------+------------+-------------");

        for (int n : tamanhos) {
            gerarOperacoes(n, 42);

            String tLista = "pulado", tRuim = "pulado";
            long somaReferencia = rodar(adaptar(new HashMap<String, Long>()));
            long inicio, soma;

            if (n <= limiteLento) {
                inicio = System.nanoTime();
                soma = rodar(adaptar(new InventarioLista()));
                tLista = ms(inicio);
                conferir(soma, somaReferencia, "Lista");

                inicio = System.nanoTime();
                soma = rodar(adaptar(new InventarioHashRuim()));
                tRuim = ms(inicio);
                conferir(soma, somaReferencia, "Hash ruim");
            }

            inicio = System.nanoTime();
            soma = rodar(adaptar(new Inventario()));
            String tNossa = ms(inicio);
            conferir(soma, somaReferencia, "Nossa hash");

            inicio = System.nanoTime();
            rodar(adaptar(new HashMap<String, Long>()));
            String tJava = ms(inicio);

            System.out.printf("%9d | %12s | %10s | %10s | %11s%n", n, tLista, tRuim, tNossa, tJava);
        }
        System.out.println();
        System.out.println("Todas as estruturas deram as mesmas respostas.");
        System.out.println("'pulado' = demoraria tempo demais (e exatamente o 'Time Limit Exceeded').");
    }

    /** Cria n operacoes aleatorias; cerca de n/4 nomes de itens diferentes. */
    static void gerarOperacoes(int n, long semente) {
        Random r = new Random(semente);
        int itensDiferentes = Math.max(10, n / 4);
        tipos = new int[n];
        nomes = new String[n];
        qtds = new long[n];
        for (int i = 0; i < n; i++) {
            int sorteio = r.nextInt(10);
            tipos[i] = sorteio < 5 ? 0 : sorteio < 7 ? 1 : sorteio < 9 ? 2 : 3; // 50% ADD, 20% USE, 20% QRY, 10% CNT
            nomes[i] = "item_" + r.nextInt(itensDiferentes);
            qtds[i] = 1 + r.nextInt(100);
        }
    }

    /** Executa todas as operacoes e devolve uma "soma de verificacao" das respostas. */
    static long rodar(Bau bau) {
        long verificacao = 0;
        for (int i = 0; i < tipos.length; i++) {
            switch (tipos[i]) {
                case 0: bau.adicionar(nomes[i], qtds[i]); break;
                case 1: verificacao = verificacao * 31 + (bau.usar(nomes[i], qtds[i]) ? 1 : 2); break;
                case 2: verificacao = verificacao * 31 + bau.consultar(nomes[i]); break;
                case 3: verificacao = verificacao * 31 + bau.tamanho(); break;
            }
        }
        return verificacao;
    }

    static void conferir(long obtido, long esperado, String quem) {
        if (obtido != esperado) {
            throw new IllegalStateException(quem + " deu respostas diferentes do HashMap!");
        }
    }

    static String ms(long inicioNanos) {
        return String.format("%.1f ms", (System.nanoTime() - inicioNanos) / 1_000_000.0);
    }

    // ---- adaptadores (so ligam cada estrutura a interface Bau) ----

    static Bau adaptar(final Inventario inv) {
        return new Bau() {
            public void adicionar(String item, long qtd) { inv.adicionar(item, qtd); }
            public boolean usar(String item, long qtd)   { return inv.usar(item, qtd); }
            public long consultar(String item)           { return inv.consultar(item); }
            public int tamanho()                         { return inv.tamanho(); }
        };
    }

    static Bau adaptar(final InventarioLista lista) {
        return new Bau() {
            public void adicionar(String item, long qtd) { lista.adicionar(item, qtd); }
            public boolean usar(String item, long qtd)   { return lista.usar(item, qtd); }
            public long consultar(String item)           { return lista.consultar(item); }
            public int tamanho()                         { return lista.tamanho(); }
        };
    }

    static Bau adaptar(final Map<String, Long> mapa) {
        return new Bau() {
            public void adicionar(String item, long qtd) { mapa.merge(item, qtd, Long::sum); }
            public boolean usar(String item, long qtd) {
                long atual = mapa.getOrDefault(item, 0L);
                if (atual < qtd) return false;
                if (atual == qtd) mapa.remove(item); else mapa.put(item, atual - qtd);
                return true;
            }
            public long consultar(String item) { return mapa.getOrDefault(item, 0L); }
            public int tamanho()               { return mapa.size(); }
        };
    }
}
