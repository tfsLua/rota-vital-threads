#ifndef ROTA_VITAL_U2_H
#define ROTA_VITAL_U2_H
#include <stddef.h>

typedef enum { O_NEG, O_POS, A_NEG, A_POS, B_NEG, B_POS, AB_NEG, AB_POS } Grupo;
typedef struct { int codigo; Grupo grupo; int validade; double x, y; } Bolsa;
typedef struct NoBolsa NoBolsa;
typedef struct { NoBolsa *grupos[8]; size_t tamanho; } EstoqueHash;
typedef struct { double x, y; } Ponto;

void estoque_u2_iniciar(EstoqueHash *e);
int compatibilidade_u2(Grupo doador, Grupo receptor);
int estoque_u2_inserir(EstoqueHash *e, Bolsa bolsa);
int estoque_u2_retirar_compativel(EstoqueHash *e, Grupo receptor, Bolsa *saida);
size_t rota_vizinho_mais_proximo(Ponto origem, const Ponto *destinos, size_t n, Ponto *rota);
void estoque_u2_liberar(EstoqueHash *e);
#endif
