#include "rota_vital_u2.h"
#include <stdlib.h>
#include <math.h>

/* Tradução Java: MATRIZ virou boolean[][]; ordinal do enum é o índice. */
static const int MATRIZ[8][8] = {
 {1,1,1,1,1,1,1,1}, {0,1,0,1,0,1,0,1},
 {0,0,1,1,0,0,1,1}, {0,0,0,1,0,0,0,1},
 {0,0,0,0,1,1,1,1}, {0,0,0,0,0,1,0,1},
 {0,0,0,0,0,0,1,1}, {0,0,0,0,0,0,0,1}
};

struct NoBolsa { Bolsa bolsa; struct NoBolsa *proximo; };

void estoque_u2_iniciar(EstoqueHash *e) {
    e->tamanho = 0;
    for (int i = 0; i < 8; i++) e->grupos[i] = NULL;
}
int compatibilidade_u2(Grupo doador, Grupo receptor) {
    return doador >= O_NEG && doador <= AB_POS && receptor >= O_NEG && receptor <= AB_POS
        ? MATRIZ[doador][receptor] : 0;
}
/* Hash simples: grupo é uma chave de domínio de 0..7; colisões não existem
   nesta tabela, mas a cadeia NoBolsa implementa a lista de cada balde. */
int estoque_u2_inserir(EstoqueHash *e, Bolsa bolsa) {
    if (!e || bolsa.codigo <= 0) return 0;
    for (NoBolsa *n = e->grupos[bolsa.grupo]; n; n = n->proximo)
        if (n->bolsa.codigo == bolsa.codigo) return 0;
    NoBolsa **pos = &e->grupos[bolsa.grupo];
    while (*pos && ((*pos)->bolsa.validade < bolsa.validade ||
           ((*pos)->bolsa.validade == bolsa.validade && (*pos)->bolsa.codigo < bolsa.codigo)))
        pos = &(*pos)->proximo;
    NoBolsa *novo = malloc(sizeof *novo);
    if (!novo) return 0;
    novo->bolsa = bolsa; novo->proximo = *pos; *pos = novo; e->tamanho++;
    return 1;
}
int estoque_u2_retirar_compativel(EstoqueHash *e, Grupo receptor, Bolsa *saida) {
    NoBolsa **melhor = NULL;
    if (!e) return 0;
    for (int g = 0; g < 8; g++) if (compatibilidade_u2((Grupo)g, receptor)) {
        NoBolsa **p = &e->grupos[g];
        if (*p && (!melhor || (*p)->bolsa.validade < (*melhor)->bolsa.validade ||
          ((*p)->bolsa.validade == (*melhor)->bolsa.validade && (*p)->bolsa.codigo < (*melhor)->bolsa.codigo))) melhor = p;
    }
    if (!melhor) return 0;
    NoBolsa *remover = *melhor; *melhor = remover->proximo;
    if (saida) *saida = remover->bolsa;
    free(remover);
    e->tamanho--;
    return 1;
}
static double distancia(Ponto a, Ponto b) { double x=a.x-b.x, y=a.y-b.y; return sqrt(x*x+y*y); }
size_t rota_vizinho_mais_proximo(Ponto origem, const Ponto *destinos, size_t n, Ponto *rota) {
    int *visitado = calloc(n, sizeof *visitado); if (!visitado) return 0;
    rota[0] = origem; Ponto atual = origem;
    for (size_t passo=0; passo<n; passo++) { size_t escolhido=n; double menor=INFINITY;
        for (size_t i=0; i<n; i++) if (!visitado[i] && distancia(atual,destinos[i])<menor)
            { menor=distancia(atual,destinos[i]); escolhido=i; }
        if (escolhido==n) break;
        visitado[escolhido]=1;
        rota[passo+1]=destinos[escolhido];
        atual=destinos[escolhido];
    }
    free(visitado); return n+1;
}
void estoque_u2_liberar(EstoqueHash *e) {
    if (!e) return;
    for (int g=0; g<8; g++) { NoBolsa *n=e->grupos[g]; while(n) { NoBolsa *p=n->proximo; free(n); n=p; } e->grupos[g]=NULL; }
    e->tamanho=0;
}
