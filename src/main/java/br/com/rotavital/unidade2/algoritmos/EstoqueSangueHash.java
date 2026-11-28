package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import br.com.rotavital.unidade2.dominio.GrupoSanguineo;

/**
 * Índice hash próprio: a chave é o grupo sanguíneo e cada entrada aponta para
 * uma lista FEFO. Colisões entre grupos são resolvidas por encadeamento.
 * A lista não usa Collections para deixar visível a estrutura da disciplina.
 */
public final class EstoqueSangueHash {
    private static final int CAPACIDADE = 11;
    private final Balde[] tabela = new Balde[CAPACIDADE];
    private int tamanho;

    private static final class NoFefo {
        Bolsa bolsa; NoFefo proximo;
        NoFefo(Bolsa b, NoFefo p) { bolsa = b; proximo = p; }
    }
    private static final class Balde {
        GrupoSanguineo grupo; NoFefo primeiro; Balde proximo;
        Balde(GrupoSanguineo g, Balde p) { grupo = g; proximo = p; }
    }

    private int indice(GrupoSanguineo grupo) {
        return (grupo.ordinal() * 31 & 0x7fffffff) % CAPACIDADE;
    }
    private Balde balde(GrupoSanguineo grupo, boolean criar) {
        int i = indice(grupo);
        for (Balde b = tabela[i]; b != null; b = b.proximo) if (b.grupo == grupo) return b;
        if (!criar) return null;
        tabela[i] = new Balde(grupo, tabela[i]);
        return tabela[i];
    }

    /** FEFO: percorre até a validade imediatamente posterior e insere antes dela. O(n). */
    public boolean inserir(Bolsa bolsa) {
        if (bolsa == null || buscarCodigo(bolsa.codigo()) != null) return false;
        Balde b = balde(bolsa.grupo(), true);
        NoFefo anterior = null, atual = b.primeiro;
        while (atual != null && comparar(atual.bolsa, bolsa) <= 0) {
            anterior = atual; atual = atual.proximo;
        }
        NoFefo novo = new NoFefo(bolsa, atual);
        if (anterior == null) b.primeiro = novo; else anterior.proximo = novo;
        tamanho++;
        return true;
    }

    private static int comparar(Bolsa a, Bolsa b) {
        int data = a.validade().compareTo(b.validade());
        return data != 0 ? data : Integer.compare(a.codigo(), b.codigo());
    }

    /** Busca por código: percorre os baldes e as listas, portanto O(n) no pior caso. */
    public Bolsa buscarCodigo(int codigo) {
        for (Balde b : tabela) for (NoFefo n = b == null ? null : b.primeiro; n != null; n = n.proximo)
            if (n.bolsa.codigo() == codigo) return n.bolsa;
        return null;
    }

    /** Remove a primeira bolsa compatível, que é a de menor validade (FEFO). O(8). */
    public Bolsa retirarCompativel(GrupoSanguineo receptor) {
        Bolsa melhor = null; Balde melhorBalde = null; NoFefo melhorAnterior = null;
        for (Balde b : tabela) {
            if (b != null && b.primeiro != null
                    && CompatibilidadeAboRh.compativel(b.grupo, receptor)
                    && (melhor == null || comparar(b.primeiro.bolsa, melhor) < 0)) {
                melhor = b.primeiro.bolsa; melhorBalde = b; melhorAnterior = null;
            }
        }
        if (melhor == null) return null;
        NoFefo n = melhorAnterior == null ? melhorBalde.primeiro : melhorAnterior.proximo;
        if (melhorAnterior == null) melhorBalde.primeiro = n.proximo; else melhorAnterior.proximo = n.proximo;
        tamanho--;
        return melhor;
    }

    public int tamanho() { return tamanho; }
    public int quantidadeDoGrupo(GrupoSanguineo grupo) {
        Balde b = balde(grupo, false); int total = 0;
        for (NoFefo n = b == null ? null : b.primeiro; n != null; n = n.proximo) total++;
        return total;
    }
}
