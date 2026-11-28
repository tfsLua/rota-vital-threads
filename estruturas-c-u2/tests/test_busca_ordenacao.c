#undef NDEBUG            /* os testes usam assert: nunca podem ser desligados */
#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "busca_ordenacao.h"

#define MAXN 200

typedef struct { const char *nome; void (*f)(Bolsa *, size_t, ComparadorBolsa); } Algoritmo;
static void merge_adaptador(Bolsa *v, size_t n, ComparadorBolsa c) { assert(ordenar_merge(v, n, c)); }
static const Algoritmo ALGORITMOS[] = {
    {"bolha", ordenar_bolha}, {"selecao", ordenar_selecao}, {"insercao", ordenar_insercao}, {"shell", ordenar_shell},
    {"merge", merge_adaptador}, {"quick", ordenar_quick}
};
#define NALG (sizeof ALGORITMOS / sizeof ALGORITMOS[0])

static unsigned semente = 12345u;
static unsigned aleatorio(void) { semente = semente * 1103515245u + 12345u; return (semente >> 16) & 0x7fff; }

/* Gera n bolsas com códigos 1..n embaralhados e validades repetidas (0..4), para forçar empates. */
static void gera(Bolsa *v, size_t n) {
    for (size_t i = 0; i < n; i++) v[i] = (Bolsa){(int)i + 1, (Grupo)(i % 8), (int)(aleatorio() % 5), 0, 0};
    for (size_t i = n; i > 1; i--) { size_t j = aleatorio() % i; Bolsa t = v[i-1]; v[i-1] = v[j]; v[j] = t; }
}
/* Vale: ordenado segundo cmp e é permutação do original (códigos são únicos). */
static void confere(const Bolsa *v, size_t n, ComparadorBolsa cmp) {
    int visto[MAXN + 1] = {0};
    for (size_t i = 0; i < n; i++) {
        assert(v[i].codigo >= 1 && (size_t)v[i].codigo <= n && !visto[v[i].codigo]);
        visto[v[i].codigo] = 1;
        if (i) assert(cmp(&v[i-1], &v[i]) <= 0);
    }
}
static int so_validade(const Bolsa *a, const Bolsa *b) { return (a->validade > b->validade) - (a->validade < b->validade); }

static void testa_ordenacoes_aleatorias(void) {
    for (size_t a = 0; a < NALG; a++)
        for (size_t n = 0; n <= 60; n += (n < 8 ? 1 : 13))
            for (int rodada = 0; rodada < 20; rodada++) {
                Bolsa v[MAXN]; gera(v, n);
                ALGORITMOS[a].f(v, n, cmp_bolsa_fefo); confere(v, n, cmp_bolsa_fefo);
                gera(v, n);
                ALGORITMOS[a].f(v, n, cmp_bolsa_codigo); confere(v, n, cmp_bolsa_codigo);
                for (size_t i = 0; i < n; i++) assert(v[i].codigo == (int)i + 1);
            }
}

static void testa_casos_extremos(void) {
    for (size_t a = 0; a < NALG; a++) {
        Bolsa v[MAXN]; size_t n = MAXN;
        for (size_t i = 0; i < n; i++) v[i] = (Bolsa){(int)i + 1, O_NEG, 7, 0, 0};          /* já ordenado, validade igual */
        ALGORITMOS[a].f(v, n, cmp_bolsa_fefo); confere(v, n, cmp_bolsa_fefo);
        for (size_t i = 0; i < n; i++) v[i] = (Bolsa){(int)(n - i), O_NEG, (int)(n - i), 0, 0};   /* ordem inversa */
        ALGORITMOS[a].f(v, n, cmp_bolsa_fefo); confere(v, n, cmp_bolsa_fefo);
        for (size_t i = 0; i < n; i++) v[i] = (Bolsa){(int)i + 1, O_NEG, (int)i, 0, 0};     /* já ordenado */
        ALGORITMOS[a].f(v, n, cmp_bolsa_fefo); confere(v, n, cmp_bolsa_fefo);
        ALGORITMOS[a].f(NULL, 0, cmp_bolsa_fefo);                                           /* não quebra */
        ALGORITMOS[a].f(v, 0, cmp_bolsa_fefo);
        ALGORITMOS[a].f(v, 1, cmp_bolsa_fefo);
    }
}

/* Estáveis (bolha, inserção, merge) mantêm a ordem original entre validades iguais;
   o código cresce na ordem original, então basta checar que ele cresce dentro de cada empate. */
static void testa_estabilidade(void) {
    const size_t estaveis[] = {0, 2, 4};   /* bolha, inserção, merge */
    for (size_t k = 0; k < 3; k++)
        for (int rodada = 0; rodada < 30; rodada++) {
            Bolsa v[MAXN]; size_t n = 150;
            for (size_t i = 0; i < n; i++) v[i] = (Bolsa){(int)i + 1, O_NEG, (int)(aleatorio() % 6), 0, 0};
            ALGORITMOS[estaveis[k]].f(v, n, so_validade);
            for (size_t i = 1; i < n; i++) {
                assert(v[i-1].validade <= v[i].validade);
                if (v[i-1].validade == v[i].validade) assert(v[i-1].codigo < v[i].codigo);
            }
        }
}

static void testa_buscas(void) {
    Bolsa v[MAXN]; size_t n = 101;
    gera(v, n);
    for (size_t i = 0; i < n; i++) assert(busca_sequencial(v, n, v[i].codigo) == (long)i);   /* desordenado */
    assert(busca_sequencial(v, n, 0) == -1 && busca_sequencial(v, n, 102) == -1);
    assert(busca_sequencial(NULL, 0, 1) == -1 && busca_sequencial(v, 0, 1) == -1);
    ordenar_quick(v, n, cmp_bolsa_codigo);
    for (size_t i = 0; i < n; i++) assert(busca_binaria(v, n, (int)i + 1) == (long)i);
    assert(busca_binaria(v, n, 0) == -1 && busca_binaria(v, n, 102) == -1 && busca_binaria(v, n, -5) == -1);
    assert(busca_binaria(v, 0, 1) == -1 && busca_binaria(NULL, 0, 1) == -1);
    assert(busca_binaria(v, 1, 1) == 0 && busca_binaria(v, 1, 2) == -1);
    /* tamanhos pares e ímpares, com lacunas nos códigos */
    for (size_t m = 1; m <= 20; m++) {
        Bolsa w[20];
        for (size_t i = 0; i < m; i++) w[i] = (Bolsa){(int)(i * 3 + 2), O_NEG, 0, 0, 0};
        for (size_t i = 0; i < m; i++) assert(busca_binaria(w, m, (int)(i * 3 + 2)) == (long)i);
        for (int c = 0; c < (int)(m * 3 + 4); c++) if (c % 3 != 2) assert(busca_binaria(w, m, c) == -1);
    }
}

/* Integração: estoque (hash + FEFO) -> vetor -> ordenação global FEFO -> busca binária por código. */
static void testa_integracao_com_estoque(void) {
    EstoqueHash e; estoque_u2_iniciar(&e);
    for (int c = 1; c <= 40; c++)
        assert(estoque_u2_inserir(&e, (Bolsa){c * 7 % 41, (Grupo)(c % 8), (int)(aleatorio() % 30), 0, 0}));
    Bolsa v[64];
    size_t n = estoque_u2_exportar(&e, v, 64);
    assert(n == 40 && n == e.tamanho);
    assert(estoque_u2_exportar(&e, v, 10) == 10);                    /* respeita o limite */
    assert(estoque_u2_exportar(&e, v, 64) == 40);
    ordenar_merge(v, n, cmp_bolsa_fefo);
    for (size_t i = 1; i < n; i++) assert(cmp_bolsa_fefo(&v[i-1], &v[i]) < 0);
    /* a primeira bolsa FEFO global é a que o estoque devolve a um receptor universal AB+ */
    Bolsa r; assert(estoque_u2_retirar_compativel(&e, AB_POS, &r));
    assert(r.codigo == v[0].codigo);
    ordenar_insercao(v, n, cmp_bolsa_codigo);
    for (size_t i = 0; i < n; i++) assert(busca_binaria(v, n, v[i].codigo) == (long)i);
    estoque_u2_liberar(&e);
}

int main(void) {
    testa_ordenacoes_aleatorias(); testa_casos_extremos(); testa_estabilidade();
    testa_buscas(); testa_integracao_com_estoque();
    puts("Busca e ordenação C: todos os testes passaram.");
    return 0;
}
