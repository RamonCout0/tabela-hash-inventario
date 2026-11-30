import java.util.ArrayList;
import java.util.List;

/**
 * Inventario do jeito "ingenuo": uma lista simples de itens.
 *
 * Para achar um item, percorre a lista do comeco ao fim comparando nomes.
 * Isso e O(n) por operacao. Existe so para COMPARAR com a tabela hash.
 */
public class InventarioLista {

    private static class Item {
        String nome;
        long quantidade;
        Item(String nome, long quantidade) { this.nome = nome; this.quantidade = quantidade; }
    }

    private final List<Item> itens = new ArrayList<>();

    private int procurar(String nome) {
        for (int i = 0; i < itens.size(); i++) {     // olha um por um...
            if (itens.get(i).nome.equals(nome)) return i;
        }
        return -1;
    }

    public long consultar(String nome) {
        int i = procurar(nome);
        return i < 0 ? 0 : itens.get(i).quantidade;
    }

    public void adicionar(String nome, long qtd) {
        int i = procurar(nome);
        if (i >= 0) itens.get(i).quantidade += qtd;
        else itens.add(new Item(nome, qtd));
    }

    public boolean usar(String nome, long qtd) {
        int i = procurar(nome);
        if (i < 0 || itens.get(i).quantidade < qtd) return false;
        itens.get(i).quantidade -= qtd;
        if (itens.get(i).quantidade == 0) {
            // troca com o ultimo e remove o ultimo (evita deslocar a lista toda)
            itens.set(i, itens.get(itens.size() - 1));
            itens.remove(itens.size() - 1);
        }
        return true;
    }

    public int tamanho() { return itens.size(); }
}
