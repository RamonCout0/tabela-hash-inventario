/**
 * Uma mochila com uma FUNCAO HASH PESSIMA: manda TODO item para o espaco 0.
 *
 * Serve para mostrar na apresentacao que a funcao hash importa:
 * com ela, tudo vira uma unica lista ligada no espaco 0, e a busca
 * passa a ser O(n), igual a procurar item por item numa lista comum.
 */
public class InventarioHashRuim extends Inventario {

    public InventarioHashRuim() {
        super(8);
    }

    @Override
    protected int hash(String nome) {
        return 0; // "regra magica" burra: todo mundo no espaco 0
    }
}
