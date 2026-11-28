package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import java.util.Comparator;

/**
 * Busca e ordenação sobre vetores de {@link Bolsa}, escritas à mão (sem Arrays.sort nem
 * Collections.sort) para deixar o algoritmo visível.
 *
 * Tradução C → Java (estruturas-c-u2/src/busca_ordenacao.c):
 * <pre>
 * C                           Java
 * ComparadorBolsa             Comparator&lt;Bolsa&gt;
 * cmp_bolsa_codigo / _fefo    POR_CODIGO / FEFO
 * busca_sequencial            buscaSequencial
 * busca_binaria               buscaBinaria
 * ordenar_bolha / _selecao    ordenarBolha / ordenarSelecao
 * ordenar_insercao            ordenarInsercao
 * ordenar_shell               ordenarShell
 * ordenar_merge / _quick      ordenarMerge / ordenarQuick
 * Bolsa *v, size_t n          Bolsa[] v (n = v.length)
 * ordenar_merge devolve 0     (não existe: new só falha com OutOfMemoryError)
 * se malloc falhar
 * </pre>
 */
public final class BuscaOrdenacao {
    private BuscaOrdenacao() {}

    /** C: cmp_bolsa_codigo. Ordem crescente de código. */
    public static final Comparator<Bolsa> POR_CODIGO = (a, b) -> Integer.compare(a.codigo(), b.codigo());

    /** C: cmp_bolsa_fefo. Menor validade primeiro; empate pelo menor código. */
    public static final Comparator<Bolsa> FEFO = (a, b) -> {
        int data = a.validade().compareTo(b.validade());
        return data != 0 ? data : Integer.compare(a.codigo(), b.codigo());
    };

    // ---------------------------------------------------------------- busca

    /** C: busca_sequencial. Compara um a um: O(n) no pior caso, O(1) no melhor. -1 se não achar. */
    public static int buscaSequencial(Bolsa[] v, int codigo) {
        if (v == null) return -1;
        for (int i = 0; i < v.length; i++) if (v[i].codigo() == codigo) return i;
        return -1;
    }

    /**
     * C: busca_binaria. PRÉ-CONDIÇÃO: v ordenado por código ({@link #POR_CODIGO}). Cada passo
     * descarta metade do intervalo [lo, hi): O(log n). Meio = lo + (hi-lo)/2, sem overflow.
     */
    public static int buscaBinaria(Bolsa[] v, int codigo) {
        if (v == null) return -1;
        int lo = 0, hi = v.length;
        while (lo < hi) {
            int meio = lo + (hi - lo) / 2;
            if (v[meio].codigo() == codigo) return meio;
            if (v[meio].codigo() < codigo) lo = meio + 1; else hi = meio;
        }
        return -1;
    }

    // ---------------------------------------------------------------- ordenação

    private static void troca(Bolsa[] v, int i, int j) { Bolsa t = v[i]; v[i] = v[j]; v[j] = t; }

    /** C: ordenar_bolha. Leva o maior ao fim a cada passada; para se não houver troca (O(n) no melhor caso). Estável. O(n²). */
    public static void ordenarBolha(Bolsa[] v, Comparator<Bolsa> cmp) {
        for (int fim = v.length; fim > 1; fim--) {
            boolean trocou = false;
            for (int i = 0; i + 1 < fim; i++)
                if (cmp.compare(v[i], v[i + 1]) > 0) { troca(v, i, i + 1); trocou = true; }
            if (!trocou) return;
        }
    }

    /** C: ordenar_selecao. Sempre n(n-1)/2 comparações e no máximo n-1 trocas: O(n²). Não estável. */
    public static void ordenarSelecao(Bolsa[] v, Comparator<Bolsa> cmp) {
        for (int i = 0; i + 1 < v.length; i++) {
            int menor = i;
            for (int j = i + 1; j < v.length; j++) if (cmp.compare(v[j], v[menor]) < 0) menor = j;
            if (menor != i) troca(v, i, menor);
        }
    }

    /** C: ordenar_insercao. Encaixa cada elemento no trecho ordenado. Estável. O(n²); O(n) se já ordenado. */
    public static void ordenarInsercao(Bolsa[] v, Comparator<Bolsa> cmp) {
        for (int i = 1; i < v.length; i++) {
            Bolsa chave = v[i];
            int j = i;
            while (j > 0 && cmp.compare(v[j - 1], chave) > 0) { v[j] = v[j - 1]; j--; }
            v[j] = chave;
        }
    }

    /**
     * C: ordenar_shell. Inserção com saltos h decrescentes (Knuth: 1, 4, 13, 40...), terminando em h = 1.
     * Pior caso O(n^1,5), melhor O(n log n), O(1) de memória. Não estável.
     */
    public static void ordenarShell(Bolsa[] v, Comparator<Bolsa> cmp) {
        int h = 1;
        while (h < v.length / 3) h = 3 * h + 1;
        for (; h >= 1; h /= 3)
            for (int i = h; i < v.length; i++) {
                Bolsa chave = v[i];
                int j = i;
                while (j >= h && cmp.compare(v[j - h], chave) > 0) { v[j] = v[j - h]; j -= h; }
                v[j] = chave;
            }
    }

    /** C: ordenar_merge. T(n) = 2T(n/2) + O(n) = O(n log n) sempre; memória auxiliar O(n). Estável. */
    public static void ordenarMerge(Bolsa[] v, Comparator<Bolsa> cmp) {
        if (v.length < 2) return;
        mergeRec(v, new Bolsa[v.length], 0, v.length, cmp);
    }
    private static void mergeRec(Bolsa[] v, Bolsa[] aux, int lo, int hi, Comparator<Bolsa> cmp) {
        if (hi - lo < 2) return;
        int meio = lo + (hi - lo) / 2;
        mergeRec(v, aux, lo, meio, cmp);
        mergeRec(v, aux, meio, hi, cmp);
        int i = lo, j = meio, k = lo;
        while (i < meio && j < hi) aux[k++] = cmp.compare(v[i], v[j]) <= 0 ? v[i++] : v[j++];  // <= : estabilidade
        while (i < meio) aux[k++] = v[i++];
        while (j < hi) aux[k++] = v[j++];
        System.arraycopy(aux, lo, v, lo, hi - lo);
    }

    /** C: ordenar_quick. O(n log n) médio, O(n²) no pior caso; pivô no meio; pilha O(log n); não estável. */
    public static void ordenarQuick(Bolsa[] v, Comparator<Bolsa> cmp) {
        if (v.length < 2) return;
        quickRec(v, 0, v.length - 1, cmp);
    }
    private static int particiona(Bolsa[] v, int lo, int hi, Comparator<Bolsa> cmp) {
        troca(v, lo + (hi - lo) / 2, hi);                 // pivô do meio vai para o fim (Lomuto)
        int fronteira = lo;
        for (int i = lo; i < hi; i++) if (cmp.compare(v[i], v[hi]) < 0) troca(v, i, fronteira++);
        troca(v, fronteira, hi);
        return fronteira;
    }
    private static void quickRec(Bolsa[] v, int lo, int hi, Comparator<Bolsa> cmp) {
        while (lo < hi) {
            int p = particiona(v, lo, hi, cmp);
            if (p - lo < hi - p) { quickRec(v, lo, p - 1, cmp); lo = p + 1; }   // recursão só na metade menor
            else                 { quickRec(v, p + 1, hi, cmp); hi = p - 1; }
        }
    }
}
