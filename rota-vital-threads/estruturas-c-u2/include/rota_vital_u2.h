#ifndef ROTA_VITAL_U2_H
#define ROTA_VITAL_U2_H
#include <stddef.h>

/* Número de baldes da tabela hash (mesmo valor de EstoqueSangueHash.CAPACIDADE_PADRAO, em Java). */
#define HASH_CAPACIDADE_PADRAO 11

typedef enum { O_NEG, O_POS, A_NEG, A_POS, B_NEG, B_POS, AB_NEG, AB_POS } Grupo;
typedef struct { int codigo; Grupo grupo; int validade; double x, y; } Bolsa;
typedef struct NoBolsa NoBolsa;   /* nó da lista FEFO de um grupo   (Java: NoFefo) */
typedef struct Balde Balde;       /* entrada encadeada da tabela    (Java: Balde)  */
typedef struct { Balde **tabela; size_t capacidade; size_t tamanho; } EstoqueHash;
typedef struct { double x, y; } Ponto;

/* --- índice hash + lista FEFO --- */
void   estoque_u2_iniciar(EstoqueHash *e);                                  /* capacidade padrão (11) */
int    estoque_u2_iniciar_capacidade(EstoqueHash *e, size_t capacidade);    /* 1 = ok, 0 = falha      */
size_t estoque_u2_indice(const EstoqueHash *e, Grupo grupo);                /* função de hash         */
int    estoque_u2_inserir(EstoqueHash *e, Bolsa bolsa);
int    estoque_u2_retirar_compativel(EstoqueHash *e, Grupo receptor, Bolsa *saida);
size_t estoque_u2_quantidade_do_grupo(const EstoqueHash *e, Grupo grupo);
void   estoque_u2_liberar(EstoqueHash *e);

/* --- compatibilidade ABO/Rh --- */
int compatibilidade_u2(Grupo doador, Grupo receptor);

/* --- roteirização --- */
size_t rota_vizinho_mais_proximo(Ponto origem, const Ponto *destinos, size_t n, Ponto *rota);
size_t rota_com_coleta(Ponto partida, Ponto coleta, const Ponto *entregas, size_t n, Ponto *rota);

/* --- integração (Java: SistemaRotaVital.atender) ---
   Aloca a bolsa compatível de menor validade e grava em rota[0..2] partida -> coleta -> destino. */
int sistema_u2_atender(EstoqueHash *e, Grupo receptor, Ponto partida, Ponto destino,
                       Bolsa *bolsa, Ponto rota[3]);
#endif
