#include <assert.h>
#include <stdio.h>
#include "rota_vital_u2.h"
int main(void) {
    EstoqueHash e; estoque_u2_iniciar(&e);
    assert(compatibilidade_u2(O_NEG, AB_POS));
    assert(compatibilidade_u2(A_POS, AB_POS));
    assert(!compatibilidade_u2(A_POS, B_POS));
    assert(estoque_u2_inserir(&e, (Bolsa){3,O_NEG,20,3,3}));
    assert(estoque_u2_inserir(&e, (Bolsa){1,O_NEG,5,1,1}));
    assert(estoque_u2_inserir(&e, (Bolsa){2,A_POS,10,2,2}));
    Bolsa retirada;
    assert(estoque_u2_retirar_compativel(&e,A_POS,&retirada) && retirada.codigo == 1);
    assert(estoque_u2_retirar_compativel(&e,A_POS,&retirada) && retirada.codigo == 2);
    assert(estoque_u2_retirar_compativel(&e,A_POS,&retirada) && retirada.codigo == 3);
    assert(estoque_u2_retirar_compativel(&e,A_POS,&retirada) == 0);
    Ponto destinos[2]={{5,5},{1,1}}, rota[3];
    assert(rota_vizinho_mais_proximo((Ponto){0,0},destinos,2,rota)==3);
    estoque_u2_liberar(&e);
    puts("U2 C: todos os testes passaram."); return 0;
}
