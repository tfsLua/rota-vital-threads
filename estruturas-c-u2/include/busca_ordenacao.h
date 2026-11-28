#ifndef BUSCA_ORDENACAO_H
#define BUSCA_ORDENACAO_H
#include "rota_vital_u2.h"
#include <stddef.h>

/* Busca e ordenação sobre vetores de Bolsa (Java: BuscaOrdenacao).
   Comparador: negativo se a vem antes de b, zero se empatam, positivo se a vem depois. */
typedef int (*ComparadorBolsa)(const Bolsa *a, const Bolsa *b);

int cmp_bolsa_codigo(const Bolsa *a, const Bolsa *b);   /* Java: BuscaOrdenacao.POR_CODIGO */
int cmp_bolsa_fefo(const Bolsa *a, const Bolsa *b);     /* Java: BuscaOrdenacao.FEFO       */

/* --- busca: devolvem o índice da bolsa ou -1 --- */
long busca_sequencial(const Bolsa *v, size_t n, int codigo);   /* O(n); vetor em qualquer ordem   */
long busca_binaria(const Bolsa *v, size_t n, int codigo);      /* O(log n); vetor ordenado por código */

/* --- ordenação in-place --- */
void ordenar_bolha(Bolsa *v, size_t n, ComparadorBolsa cmp);      /* O(n²), O(n) se já ordenado, estável  */
void ordenar_selecao(Bolsa *v, size_t n, ComparadorBolsa cmp);    /* O(n²) sempre, não estável            */
void ordenar_insercao(Bolsa *v, size_t n, ComparadorBolsa cmp);   /* O(n²), O(n) se já ordenado, estável  */
void ordenar_shell(Bolsa *v, size_t n, ComparadorBolsa cmp);      /* O(n^1,5) com lacunas de Knuth, não estável */
int  ordenar_merge(Bolsa *v, size_t n, ComparadorBolsa cmp);      /* O(n log n), O(n) de memória, estável; 0 = sem memória */
void ordenar_quick(Bolsa *v, size_t n, ComparadorBolsa cmp);      /* O(n log n) médio, O(n²) pior, não estável */

#endif
