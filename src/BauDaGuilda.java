import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

/**
 * ============================================================================
 *  SOLUCAO DA SITUACAO-PROBLEMA: "O Bau da Guilda"
 *  (enunciado completo em docs/02-situacao-problema.md)
 * ============================================================================
 *
 *  Entrada:
 *    Q                 (numero de operacoes, ate 200.000)
 *    Q linhas, cada uma sendo:
 *      ADD item qtd    -> guarda qtd unidades do item       (nao imprime nada)
 *      USE item qtd    -> retira qtd unidades: imprime OK ou FALTA
 *      QRY item        -> imprime quantas unidades do item existem
 *      CNT             -> imprime quantos itens DIFERENTES ha no bau
 *
 *  Ideia da solucao:
 *    O bau e a nossa tabela hash (classe Inventario).
 *    Cada operacao e O(1) em media, entao o total e O(Q).
 *    Com uma lista comum, cada operacao seria O(n) e o total O(Q^2),
 *    o que estoura o limite de tempo.
 *
 *  Como rodar:
 *    javac -d out src/*.java
 *    java -cp out BauDaGuilda < exemplos/entrada1.txt
 * ============================================================================
 */
public class BauDaGuilda {

    public static void main(String[] args) throws IOException {
        // Leitura rapida: em maratona, Scanner e lento demais para 200.000 linhas.
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder saida = new StringBuilder();

        // O PowerShell pode colocar caracteres invisiveis (BOM) no inicio da entrada:
        // ficamos so com os digitos da primeira linha.
        String primeiraLinha = in.readLine().replaceAll("[^0-9]", "");
        int q = Integer.parseInt(primeiraLinha);
        Inventario bau = new Inventario();

        for (int i = 0; i < q; i++) {
            StringTokenizer st = new StringTokenizer(in.readLine());
            String operacao = st.nextToken();

            switch (operacao) {
                case "ADD": {
                    String item = st.nextToken();
                    long qtd = Long.parseLong(st.nextToken());
                    bau.adicionar(item, qtd);
                    break;
                }
                case "USE": {
                    String item = st.nextToken();
                    long qtd = Long.parseLong(st.nextToken());
                    saida.append(bau.usar(item, qtd) ? "OK" : "FALTA").append('\n');
                    break;
                }
                case "QRY": {
                    String item = st.nextToken();
                    saida.append(bau.consultar(item)).append('\n');
                    break;
                }
                case "CNT": {
                    saida.append(bau.tamanho()).append('\n');
                    break;
                }
                default:
                    throw new IllegalArgumentException("Operacao desconhecida: " + operacao);
            }
        }

        // Imprime tudo de uma vez (muito mais rapido do que varios println).
        System.out.print(saida);
    }
}
