/*
 * Rota Vital — Unidade 2: busca e ordenação sobre vetores de Bolsa (versão C).
 *
 * TRADUÇÃO COMENTADA C -> JAVA (BuscaOrdenacao.java, mesmo pacote dos demais algoritmos U2):
 *
 *   C                           Java
 *   --------------------------  ------------------------------------------
 *   ComparadorBolsa             Comparator<Bolsa>
 *   cmp_bolsa_codigo / _fefo    BuscaOrdenacao.POR_CODIGO / FEFO
 *   busca_sequencial            buscaSequencial
 *   busca_binaria               buscaBinaria
 *   ordenar_bolha / _selecao /  ordenarBolha / ordenarSelecao /
 *   _insercao / _shell /        ordenarInsercao / ordenarShell /
 *   _merge / _quick             ordenarMerge / ordenarQuick
 *   Bolsa *v, size_t n          Bolsa[] v  (v.length no lugar de n)
 *   retorno -1 = não achou      retorno -1 = não achou
 *   ordenar_merge devolve 0 se  Java não tem esse caso (new lança OutOfMemoryError)
 *   malloc falhar
 */
#include "busca_ordenacao.h"
#include <stdlib.h>
#include <string.h>

/* Java: POR_CODIGO. Evita subtração para não estourar int. */
int cmp_bolsa_codigo(const Bolsa *a, const Bolsa *b) { return (a->codigo > b->codigo) - (a->codigo < b->codigo); }

/* Java: FEFO. Menor validade primeiro; empate pelo menor código (igual a antes() do estoque). */
int cmp_bolsa_fefo(const Bolsa *a, const Bolsa *b) {
    if (a->validade != b->validade) return (a->validade > b->validade) - (a->validade < b->validade);
    return cmp_bolsa_codigo(a, b);
}

static void troca(Bolsa *a, Bolsa *b) { Bolsa t = *a; *a = *b; *b = t; }

/* ---------------------------------------------------------------- busca */

/* Java: buscaSequencial. Compara um a um até achar: O(n) no pior caso, O(1) no melhor. */
long busca_sequencial(const Bolsa *v, size_t n, int codigo) {
    if (!v) return -1;
    for (size_t i = 0; i < n; i++) if (v[i].codigo == codigo) return (long)i;
    return -1;
}

/* Java: buscaBinaria. PRÉ-CONDIÇÃO: v ordenado por código (cmp_bolsa_codigo).
   Cada passo descarta metade do intervalo [lo, hi): O(log n). O meio é calculado como
   lo + (hi-lo)/2 para não estourar size_t. */
long busca_binaria(const Bolsa *v, size_t n, int codigo) {
    if (!v) return -1;
    size_t lo = 0, hi = n;
    while (lo < hi) {
        size_t meio = lo + (hi - lo) / 2;
        if (v[meio].codigo == codigo) return (long)meio;
        if (v[meio].codigo < codigo) lo = meio + 1; else hi = meio;
    }
    return -1;
}

/* ---------------------------------------------------------------- ordenação */

/* Java: ordenarBolha. Compara vizinhos e leva o maior ao fim a cada passada. Para se uma
   passada não trocar nada (melhor caso O(n)). Troca só quando cmp > 0: estável. O(n²). */
void ordenar_bolha(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!v || !cmp) return;
    for (size_t fim = n; fim > 1; fim--) {
        int trocou = 0;
        for (size_t i = 0; i + 1 < fim; i++)
            if (cmp(&v[i], &v[i + 1]) > 0) { troca(&v[i], &v[i + 1]); trocou = 1; }
        if (!trocou) return;
    }
}

/* Java: ordenarSelecao. Escolhe o menor do trecho não ordenado e o põe na frente. Sempre
   n(n-1)/2 comparações: O(n²), mas só n-1 trocas. A troca à distância quebra a estabilidade. */
void ordenar_selecao(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!v || !cmp) return;
    for (size_t i = 0; i + 1 < n; i++) {
        size_t menor = i;
        for (size_t j = i + 1; j < n; j++) if (cmp(&v[j], &v[menor]) < 0) menor = j;
        if (menor != i) troca(&v[i], &v[menor]);
    }
}

/* Java: ordenarInsercao. Mesma ideia da inserção FEFO do estoque: pega o próximo elemento
   e o encaixa no trecho já ordenado, deslocando os maiores. Só desloca se cmp > 0: estável.
   O(n²) no pior caso (ordem inversa), O(n) se já ordenado. */
void ordenar_insercao(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!v || !cmp) return;
    for (size_t i = 1; i < n; i++) {
        Bolsa chave = v[i];
        size_t j = i;
        while (j > 0 && cmp(&v[j - 1], &chave) > 0) { v[j] = v[j - 1]; j--; }
        v[j] = chave;
    }
}

/* Java: ordenarShell. Inserção com saltos: ordena os elementos distantes h posições entre si,
   com h decrescendo até 1 (o último passo é a inserção comum, já sobre vetor quase ordenado).
   Lacunas de Knuth: 1, 4, 13, 40... (h = 3h+1); começa na maior lacuna menor que n/3.
   Pior caso O(n^1,5) para essa sequência; melhor caso O(n log n). O(1) de memória. Não estável,
   porque os saltos movem elementos iguais por cima uns dos outros. */
void ordenar_shell(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!v || !cmp) return;
    size_t h = 1;
    while (h < n / 3) h = 3 * h + 1;
    for (; h >= 1; h /= 3)
        for (size_t i = h; i < n; i++) {
            Bolsa chave = v[i];
            size_t j = i;
            while (j >= h && cmp(&v[j - h], &chave) > 0) { v[j] = v[j - h]; j -= h; }
            v[j] = chave;
        }
}

/* Intercala v[lo,meio) e v[meio,hi) (já ordenados) usando aux. Usa "<= 0" para tirar da
   esquerda em caso de empate: é isso que torna o merge sort estável. */
static void intercala(Bolsa *v, Bolsa *aux, size_t lo, size_t meio, size_t hi, ComparadorBolsa cmp) {
    size_t i = lo, j = meio, k = lo;
    while (i < meio && j < hi) aux[k++] = cmp(&v[i], &v[j]) <= 0 ? v[i++] : v[j++];
    while (i < meio) aux[k++] = v[i++];
    while (j < hi)   aux[k++] = v[j++];
    memcpy(v + lo, aux + lo, (hi - lo) * sizeof *v);
}
static void merge_rec(Bolsa *v, Bolsa *aux, size_t lo, size_t hi, ComparadorBolsa cmp) {
    if (hi - lo < 2) return;
    size_t meio = lo + (hi - lo) / 2;
    merge_rec(v, aux, lo, meio, cmp);
    merge_rec(v, aux, meio, hi, cmp);
    intercala(v, aux, lo, meio, hi, cmp);
}

/* Java: ordenarMerge. Divide ao meio, ordena cada metade e intercala. A recorrência
   T(n) = 2T(n/2) + O(n) dá O(n log n) em qualquer caso; memória auxiliar O(n). Estável. */
int ordenar_merge(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!cmp) return 0;
    if (n < 2) return 1;              /* nada a ordenar (inclusive v == NULL com n == 0) */
    if (!v) return 0;
    Bolsa *aux = malloc(n * sizeof *aux);
    if (!aux) return 0;
    merge_rec(v, aux, 0, n, cmp);
    free(aux);
    return 1;
}

/* Particiona v[lo,hi] (hi inclusive) em torno do elemento do MEIO (evita o pior caso em
   vetor já ordenado). Esquema de Lomuto: o pivô vai para o fim, os menores ficam à esquerda. */
static size_t particiona(Bolsa *v, size_t lo, size_t hi, ComparadorBolsa cmp) {
    size_t meio = lo + (hi - lo) / 2;
    troca(&v[meio], &v[hi]);
    size_t fronteira = lo;
    for (size_t i = lo; i < hi; i++)
        if (cmp(&v[i], &v[hi]) < 0) troca(&v[i], &v[fronteira++]);
    troca(&v[fronteira], &v[hi]);
    return fronteira;
}
/* Recursão só na metade MENOR; a maior vira laço. Assim a pilha de chamadas fica em O(log n)
   mesmo no pior caso de tempo. */
static void quick_rec(Bolsa *v, size_t lo, size_t hi, ComparadorBolsa cmp) {
    while (lo < hi) {
        size_t p = particiona(v, lo, hi, cmp);
        if (p - lo < hi - p) { if (p > lo) quick_rec(v, lo, p - 1, cmp); lo = p + 1; }
        else                 { quick_rec(v, p + 1, hi, cmp); if (p == lo) return; hi = p - 1; }
    }
}

/* Java: ordenarQuick. Particiona e ordena as duas partes: O(n log n) médio, O(n²) se a
   partição for sempre desbalanceada. Não estável (a partição troca elementos à distância). */
void ordenar_quick(Bolsa *v, size_t n, ComparadorBolsa cmp) {
    if (!v || !cmp || n < 2) return;
    quick_rec(v, 0, n - 1, cmp);
}
