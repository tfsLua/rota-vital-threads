#undef NDEBUG            /* os testes usam assert: nunca podem ser desligados */
#include <assert.h>
#include <stdio.h>
#include "rota_vital_u2.h"

/* Oráculo independente da matriz: o doador é compatível se cada antígeno dele (A, B, Rh)
   também existe no receptor. Não usa MATRIZ, então serve de conferência cruzada. */
static void antigenos(Grupo g, int *a, int *b, int *rh) {
    static const int T[8][3] = {{0,0,0},{0,0,1},{1,0,0},{1,0,1},{0,1,0},{0,1,1},{1,1,0},{1,1,1}};
    *a = T[g][0]; *b = T[g][1]; *rh = T[g][2];
}
static Bolsa bolsa(int codigo, Grupo g, int validade, double x) { Bolsa b = {codigo, g, validade, x, x}; return b; }

static void testa_matriz_completa(void) {
    int verdadeiras = 0;
    for (int d = 0; d < 8; d++) for (int r = 0; r < 8; r++) {
        int da, db, drh, ra, rb, rrh;
        antigenos((Grupo)d, &da, &db, &drh); antigenos((Grupo)r, &ra, &rb, &rrh);
        int esperado = (!da || ra) && (!db || rb) && (!drh || rrh);
        assert(compatibilidade_u2((Grupo)d, (Grupo)r) == esperado);
        verdadeiras += esperado;
    }
    assert(verdadeiras == 27);
    assert(compatibilidade_u2(O_NEG, AB_POS) && compatibilidade_u2(A_POS, AB_POS));
    assert(!compatibilidade_u2(A_POS, B_POS) && !compatibilidade_u2(AB_POS, O_NEG));
    /* incompatibilidade só de Rh: mesmo ABO, positivo não doa para negativo */
    assert(!compatibilidade_u2(A_POS, A_NEG) && !compatibilidade_u2(O_POS, O_NEG));
    assert(!compatibilidade_u2((Grupo)8, A_POS));   /* fora do domínio */
}

static void testa_hash_e_fefo(void) {
    EstoqueHash e; estoque_u2_iniciar(&e);
    for (int g = 0; g < 8; g++) for (int h = g + 1; h < 8; h++)       /* 8 grupos, 8 índices distintos */
        assert(estoque_u2_indice(&e, (Grupo)g) != estoque_u2_indice(&e, (Grupo)h));
    assert(estoque_u2_inserir(&e, bolsa(3, O_NEG, 20, 3)));
    assert(estoque_u2_inserir(&e, bolsa(1, O_NEG, 5, 1)));
    assert(estoque_u2_inserir(&e, bolsa(2, A_POS, 10, 2)));
    assert(!estoque_u2_inserir(&e, bolsa(2, B_POS, 1, 1)));            /* código repetido, outro grupo */
    assert(e.tamanho == 3 && estoque_u2_quantidade_do_grupo(&e, O_NEG) == 2);
    Bolsa r;
    /* busca por hash: devolve a cabeça FEFO do grupo sem remover */
    assert(estoque_u2_consultar_grupo(&e, O_NEG, &r) && r.codigo == 1 && e.tamanho == 3);
    assert(estoque_u2_consultar_grupo(&e, A_POS, &r) && r.codigo == 2);
    assert(!estoque_u2_consultar_grupo(&e, B_POS, &r) && !estoque_u2_consultar_grupo(&e, (Grupo)8, &r));
    assert(estoque_u2_retirar_compativel(&e, A_POS, &r) && r.codigo == 1);
    assert(estoque_u2_retirar_compativel(&e, A_POS, &r) && r.codigo == 2);
    assert(estoque_u2_retirar_compativel(&e, A_POS, &r) && r.codigo == 3);
    assert(estoque_u2_retirar_compativel(&e, A_POS, &r) == 0);
    estoque_u2_liberar(&e);
}

static void testa_encadeamento_com_colisao(void) {
    EstoqueHash e;
    assert(estoque_u2_iniciar_capacidade(&e, 3));       /* 3 baldes: O_NEG e A_POS caem no índice 0 */
    assert(estoque_u2_indice(&e, O_NEG) == estoque_u2_indice(&e, A_POS));
    assert(estoque_u2_inserir(&e, bolsa(1, O_NEG, 5, 1)));
    assert(estoque_u2_inserir(&e, bolsa(2, A_POS, 10, 2)));  /* vira a cabeça da cadeia */
    assert(estoque_u2_quantidade_do_grupo(&e, O_NEG) == 1 && estoque_u2_quantidade_do_grupo(&e, A_POS) == 1);
    Bolsa r;
    assert(estoque_u2_consultar_grupo(&e, O_NEG, &r) && r.codigo == 1);   /* hash acha o balde atrás da cabeça */
    assert(estoque_u2_consultar_grupo(&e, A_POS, &r) && r.codigo == 2);
    assert(estoque_u2_retirar_compativel(&e, AB_POS, &r) && r.codigo == 1);   /* achou o balde atrás da cabeça */
    estoque_u2_liberar(&e);
}

static void testa_rota(void) {
    Ponto destinos[3] = {{5,5},{1,1},{3,3}}, rota[4];
    assert(rota_vizinho_mais_proximo((Ponto){0,0}, destinos, 3, rota) == 4);
    assert(rota[1].x == 1 && rota[2].x == 3 && rota[3].x == 5);          /* ordem, não só o tamanho */
    Ponto empate[2] = {{0,1},{1,0}}, r2[3];                              /* mesma distância: menor índice */
    assert(rota_vizinho_mais_proximo((Ponto){0,0}, empate, 2, r2) == 3);
    assert(r2[1].y == 1 && r2[2].x == 1);
    /* coleta obrigatória antes da entrega, mesmo com o hospital mais perto da partida */
    Ponto hospital = {1,1}, r3[3];
    assert(rota_com_coleta((Ponto){0,0}, (Ponto){10,10}, &hospital, 1, r3) == 3);
    assert(r3[1].x == 10 && r3[2].x == 1);
}

static void testa_integracao(void) {
    EstoqueHash e; estoque_u2_iniciar(&e);
    assert(estoque_u2_inserir(&e, bolsa(10, A_POS, 30, 5)));
    assert(estoque_u2_inserir(&e, bolsa(11, O_NEG, 10, 2)));
    Bolsa b; Ponto rota[3];
    assert(sistema_u2_atender(&e, A_POS, (Ponto){0,0}, (Ponto){9,9}, &b, rota));
    assert(b.codigo == 11 && e.tamanho == 1);                            /* FEFO: O- vence antes */
    assert(rota[0].x == 0 && rota[1].x == 2 && rota[2].x == 9);          /* partida -> coleta -> destino */
    assert(sistema_u2_atender(&e, A_POS, (Ponto){0,0}, (Ponto){9,9}, &b, rota) && b.codigo == 10);
    assert(!sistema_u2_atender(&e, A_POS, (Ponto){0,0}, (Ponto){9,9}, &b, rota));   /* não reutiliza */
    assert(estoque_u2_inserir(&e, bolsa(1, AB_POS, 1, 1)));
    assert(!sistema_u2_atender(&e, O_NEG, (Ponto){0,0}, (Ponto){2,2}, &b, rota) && e.tamanho == 1);
    estoque_u2_liberar(&e);
}

int main(void) {
    testa_matriz_completa(); testa_hash_e_fefo(); testa_encadeamento_com_colisao();
    testa_rota(); testa_integracao();
    puts("U2 C: todos os testes passaram.");
    return 0;
}
