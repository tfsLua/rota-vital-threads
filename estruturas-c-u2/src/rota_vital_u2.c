/*
 * Rota Vital — Unidade 2 (versão C).
 *
 * TRADUÇÃO COMENTADA C -> JAVA (Java em src/main/java/br/com/rotavital/unidade2/):
 *
 *   C                                   Java
 *   ----------------------------------  ------------------------------------------------
 *   enum Grupo                          enum GrupoSanguineo (ordinal() = valor inteiro do enum C)
 *   struct Bolsa {validade int, x, y}   record Bolsa (validade -> LocalDate; x,y -> Ponto origem)
 *   struct Ponto {x, y}                 record Ponto (ganha nome; x,y -> latitude,longitude)
 *   MATRIZ[8][8] (const int)            CompatibilidadeAboRh.MATRIZ (boolean[][])
 *   compatibilidade_u2                  CompatibilidadeAboRh.compativel
 *   EstoqueHash / Balde / NoBolsa       EstoqueSangueHash / Balde / NoFefo
 *   estoque_u2_indice                   EstoqueSangueHash.indice
 *   estoque_u2_inserir                  EstoqueSangueHash.inserir
 *   estoque_u2_retirar_compativel       EstoqueSangueHash.retirarCompativel
 *   estoque_u2_quantidade_do_grupo      EstoqueSangueHash.quantidadeDoGrupo
 *   estoque_u2_consultar_grupo          EstoqueSangueHash.consultarGrupo (busca por hash)
 *   estoque_u2_exportar                 EstoqueSangueHash.paraVetor
 *   (busca_ordenacao.c)                 BuscaOrdenacao (tabela de tradução no topo daquele arquivo)
 *   rota_vizinho_mais_proximo           RoteirizadorVizinhoMaisProximo.calcular
 *   rota_com_coleta                     RoteirizadorVizinhoMaisProximo.calcularComColeta
 *   sistema_u2_atender                  SistemaRotaVital.atender
 *
 * Diferenças de linguagem que aparecem em todo o arquivo:
 *   - malloc/free  -> new + coleta de lixo (por isso não existe estoque_u2_liberar em Java);
 *   - retorno 0/1 e ponteiro de saída (Bolsa *saida) -> retorno do objeto ou null / exceção;
 *   - ponteiro para ponteiro (NoBolsa **pos) -> variáveis "anterior" e "atual" no Java;
 *   - validação por "if (!e)" -> IllegalArgumentException no construtor/parâmetros.
 */
#include "rota_vital_u2.h"
#include <stdlib.h>
#include <math.h>

/* Tradução Java: MATRIZ virou boolean[][]; o ordinal do enum é o índice.
   Linha = doador, coluna = receptor, na ordem O-, O+, A-, A+, B-, B+, AB-, AB+. */
static const int MATRIZ[8][8] = {
 {1,1,1,1,1,1,1,1}, {0,1,0,1,0,1,0,1},
 {0,0,1,1,0,0,1,1}, {0,0,0,1,0,0,0,1},
 {0,0,0,0,1,1,1,1}, {0,0,0,0,0,1,0,1},
 {0,0,0,0,0,0,1,1}, {0,0,0,0,0,0,0,1}
};

/* Java: classe interna NoFefo. Lista ligada de bolsas de UM grupo, ordenada por validade. */
struct NoBolsa { Bolsa bolsa; struct NoBolsa *proximo; };
/* Java: classe interna Balde. Cada entrada da tabela é uma cadeia de baldes (um por grupo
   que caiu naquele índice); cada balde aponta para a lista FEFO do seu grupo. */
struct Balde { Grupo grupo; NoBolsa *primeiro; struct Balde *proximo; };

/* ---------------------------------------------------------------- compatibilidade */

/* Java: CompatibilidadeAboRh.compativel. O(1): dois acessos à matriz 8x8. */
int compatibilidade_u2(Grupo doador, Grupo receptor) {
    return doador >= O_NEG && doador <= AB_POS && receptor >= O_NEG && receptor <= AB_POS
        ? MATRIZ[doador][receptor] : 0;
}

/* ---------------------------------------------------------------- índice hash */

/* Java: construtor EstoqueSangueHash(int capacidade). O vetor de baldes é alocado com calloc
   (tudo NULL); em Java, "new Balde[capacidade]" já nasce com null. */
int estoque_u2_iniciar_capacidade(EstoqueHash *e, size_t capacidade) {
    if (!e) return 0;
    e->tabela = NULL; e->capacidade = 0; e->tamanho = 0;
    if (capacidade == 0) return 0;
    e->tabela = calloc(capacidade, sizeof *e->tabela);
    if (!e->tabela) return 0;
    e->capacidade = capacidade;
    return 1;
}
/* Java: construtor padrão EstoqueSangueHash(), com CAPACIDADE_PADRAO = 11. */
void estoque_u2_iniciar(EstoqueHash *e) { estoque_u2_iniciar_capacidade(e, HASH_CAPACIDADE_PADRAO); }

/* Java: EstoqueSangueHash.indice. Função de hash: (ordinal * 31) mod capacidade.
   Com 11 baldes e 8 grupos não há colisão; o encadeamento existe para qualquer capacidade. */
size_t estoque_u2_indice(const EstoqueHash *e, Grupo grupo) {
    return ((size_t)grupo * 31u) % e->capacidade;
}

/* Java: EstoqueSangueHash.balde(grupo, criar). Percorre a cadeia do índice; se não achar e
   "criar" for verdadeiro, liga um novo balde na cabeça da cadeia. */
static Balde *balde(EstoqueHash *e, Grupo grupo, int criar) {
    size_t i = estoque_u2_indice(e, grupo);
    for (Balde *b = e->tabela[i]; b; b = b->proximo)
        if (b->grupo == grupo) return b;
    if (!criar) return NULL;
    Balde *novo = malloc(sizeof *novo);
    if (!novo) return NULL;
    novo->grupo = grupo; novo->primeiro = NULL; novo->proximo = e->tabela[i];
    e->tabela[i] = novo;
    return novo;
}

/* Java: EstoqueSangueHash.buscarCodigo (usada só para impedir código duplicado). O(n). */
static int existe_codigo(const EstoqueHash *e, int codigo) {
    for (size_t i = 0; i < e->capacidade; i++)
        for (const Balde *b = e->tabela[i]; b; b = b->proximo)
            for (const NoBolsa *n = b->primeiro; n; n = n->proximo)
                if (n->bolsa.codigo == codigo) return 1;
    return 0;
}

/* Critério FEFO: menor validade primeiro; empate resolvido pelo menor código.
   Java: EstoqueSangueHash.comparar(a, b) < 0. */
static int antes(const Bolsa *a, const Bolsa *b) {
    return a->validade < b->validade || (a->validade == b->validade && a->codigo < b->codigo);
}

/* Java: EstoqueSangueHash.inserir.
   Passo 1: rejeita código repetido em qualquer grupo -> O(n) (varre o estoque inteiro).
   Passo 2: acha o balde do grupo -> O(1) médio.
   Passo 3: inserção ordenada na lista FEFO do grupo -> O(n_g).
   Total: O(n). NoBolsa **pos (ponteiro para ponteiro) equivale a "anterior/atual" do Java. */
int estoque_u2_inserir(EstoqueHash *e, Bolsa bolsa) {
    if (!e || !e->tabela || bolsa.codigo <= 0) return 0;
    if (!(bolsa.grupo >= O_NEG && bolsa.grupo <= AB_POS)) return 0;
    if (existe_codigo(e, bolsa.codigo)) return 0;
    Balde *b = balde(e, bolsa.grupo, 1);
    if (!b) return 0;
    NoBolsa **pos = &b->primeiro;
    while (*pos && antes(&(*pos)->bolsa, &bolsa)) pos = &(*pos)->proximo;
    NoBolsa *novo = malloc(sizeof *novo);
    if (!novo) return 0;
    novo->bolsa = bolsa; novo->proximo = *pos; *pos = novo; e->tamanho++;
    return 1;
}

/* Java: EstoqueSangueHash.paraVetor. Percorre baldes e listas copiando as bolsas: O(n).
   A ordem é a de percurso da tabela (não é ordem global); quem precisa de ordem global usa
   ordenar_* de busca_ordenacao.h. Em Java o vetor é criado com o tamanho exato; em C o
   chamador informa o espaço disponível (max). */
size_t estoque_u2_exportar(const EstoqueHash *e, Bolsa *saida, size_t max) {
    if (!e || !e->tabela || !saida) return 0;
    size_t k = 0;
    for (size_t i = 0; i < e->capacidade; i++)
        for (const Balde *b = e->tabela[i]; b; b = b->proximo)
            for (const NoBolsa *n = b->primeiro; n && k < max; n = n->proximo) saida[k++] = n->bolsa;
    return k;
}

/* Java: EstoqueSangueHash.quantidadeDoGrupo. O(n_g). */
size_t estoque_u2_quantidade_do_grupo(const EstoqueHash *e, Grupo grupo) {
    if (!e || !e->tabela || !(grupo >= O_NEG && grupo <= AB_POS)) return 0;
    size_t total = 0;
    for (const Balde *b = e->tabela[estoque_u2_indice(e, grupo)]; b; b = b->proximo)
        if (b->grupo == grupo)
            for (const NoBolsa *n = b->primeiro; n; n = n->proximo) total++;
    return total;
}

/* Java: EstoqueSangueHash.consultarGrupo. BUSCA POR HASH: calcula o índice do grupo e percorre
   só a cadeia daquele índice. O(1) em média (cadeia curta); devolve a bolsa de menor validade
   do grupo (cabeça da lista FEFO) sem removê-la. 1 = achou, 0 = grupo vazio ou inválido. */
int estoque_u2_consultar_grupo(const EstoqueHash *e, Grupo grupo, Bolsa *saida) {
    if (!e || !e->tabela || !(grupo >= O_NEG && grupo <= AB_POS)) return 0;
    for (const Balde *b = e->tabela[estoque_u2_indice(e, grupo)]; b; b = b->proximo)
        if (b->grupo == grupo) {
            if (!b->primeiro) return 0;
            if (saida) *saida = b->primeiro->bolsa;
            return 1;
        }
    return 0;
}

/* Java: EstoqueSangueHash.retirarCompativel.
   Para cada um dos 8 grupos, a matriz diz se ele pode doar ao receptor; se pode, a CONSULTA POR
   HASH (balde()) localiza o balde do grupo e só a CABEÇA da lista FEFO é comparada (a cabeça é a
   menor validade do grupo). Retira a menor cabeça entre os compatíveis.
   Custo: 8 grupos x (1 acesso à matriz + 1 consulta hash O(1) médio) -> O(1), pois 8 é constante.
   Remover a cabeça: O(1). Não varre mais a tabela inteira nem as listas.
   Em Java a bolsa é o valor de retorno (null = nenhuma); em C ela vai para *saida e retorna 0/1. */
int estoque_u2_retirar_compativel(EstoqueHash *e, Grupo receptor, Bolsa *saida) {
    Balde *melhor = NULL;
    if (!e || !e->tabela) return 0;
    for (int g = O_NEG; g <= AB_POS; g++) {
        if (!compatibilidade_u2((Grupo)g, receptor)) continue;
        Balde *b = balde(e, (Grupo)g, 0);                       /* consulta por hash */
        if (b && b->primeiro && (!melhor || antes(&b->primeiro->bolsa, &melhor->primeiro->bolsa)))
            melhor = b;
    }
    if (!melhor) return 0;
    NoBolsa *remover = melhor->primeiro;
    melhor->primeiro = remover->proximo;
    if (saida) *saida = remover->bolsa;
    free(remover);          /* Java: o nó removido vira lixo e é coletado pelo GC */
    e->tamanho--;
    return 1;
}

/* Java: não existe equivalente (GC). Libera nós, baldes e a tabela. */
void estoque_u2_liberar(EstoqueHash *e) {
    if (!e) return;
    for (size_t i = 0; e->tabela && i < e->capacidade; i++) {
        Balde *b = e->tabela[i];
        while (b) {
            NoBolsa *n = b->primeiro;
            while (n) { NoBolsa *p = n->proximo; free(n); n = p; }
            Balde *prox = b->proximo; free(b); b = prox;
        }
    }
    free(e->tabela);
    e->tabela = NULL; e->capacidade = 0; e->tamanho = 0;
}

/* ---------------------------------------------------------------- roteirização */

static double distancia(Ponto a, Ponto b) { double x = a.x - b.x, y = a.y - b.y; return sqrt(x*x + y*y); }

/* Java: RoteirizadorVizinhoMaisProximo.calcular.
   rota[0] = origem; a cada passo escolhe o destino NÃO visitado mais próximo do ponto atual.
   Empate: fica o menor índice (comparação estrita "<"). Laço externo n vezes x interno n vezes
   -> O(n^2) tempo, O(n) memória (vetor visitado). Retorna quantos pontos foram escritos em
   rota (n+1 no caso normal; 0 se faltar memória). Em Java, coordenada inválida vira exceção. */
size_t rota_vizinho_mais_proximo(Ponto origem, const Ponto *destinos, size_t n, Ponto *rota) {
    rota[0] = origem;
    if (n == 0) return 1;
    int *visitado = calloc(n, sizeof *visitado);
    if (!visitado) return 0;
    size_t escritos = 1;
    Ponto atual = origem;
    for (size_t passo = 0; passo < n; passo++) {
        size_t escolhido = n; double menor = INFINITY;
        for (size_t i = 0; i < n; i++) {
            if (visitado[i]) continue;
            double d = distancia(atual, destinos[i]);
            if (d < menor) { menor = d; escolhido = i; }
        }
        if (escolhido == n) break;
        visitado[escolhido] = 1;
        rota[escritos++] = destinos[escolhido];
        atual = destinos[escolhido];
    }
    free(visitado);
    return escritos;
}

/* Java: RoteirizadorVizinhoMaisProximo.calcularComColeta.
   A coleta é parada OBRIGATÓRIA e vem logo depois da partida: não se entrega sangue que ainda
   não foi buscado. O vizinho mais próximo decide só a ordem das entregas, a partir da coleta.
   rota[0] = partida, rota[1] = coleta, rota[2..] = entregas. Retorna n + 2 (0 se falhar). */
size_t rota_com_coleta(Ponto partida, Ponto coleta, const Ponto *entregas, size_t n, Ponto *rota) {
    rota[0] = partida;
    size_t k = rota_vizinho_mais_proximo(coleta, entregas, n, rota + 1);
    return k == 0 ? 0 : k + 1;
}

/* ---------------------------------------------------------------- integração */

/* Java: SistemaRotaVital.atender. Fluxo: hash -> compatibilidade -> FEFO -> remoção -> rota.
   Retorna 1 se alocou. Se a rota falhar (sem memória), devolve a bolsa ao estoque. */
int sistema_u2_atender(EstoqueHash *e, Grupo receptor, Ponto partida, Ponto destino,
                       Bolsa *bolsa, Ponto rota[3]) {
    Bolsa retirada;
    if (!estoque_u2_retirar_compativel(e, receptor, &retirada)) return 0;
    Ponto coleta = { retirada.x, retirada.y };
    if (rota_com_coleta(partida, coleta, &destino, 1, rota) != 3) {
        estoque_u2_inserir(e, retirada);
        return 0;
    }
    if (bolsa) *bolsa = retirada;
    return 1;
}
