package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import br.com.rotavital.unidade2.dominio.GrupoSanguineo;

/**
 * Índice hash próprio: a chave é o grupo sanguíneo e cada entrada aponta para uma lista FEFO
 * (menor validade primeiro). Colisões entre grupos são resolvidas por encadeamento de baldes.
 * Não usa Collections, para deixar visível a estrutura da disciplina.
 *
 * Tradução C → Java (estruturas-c-u2/src/rota_vital_u2.c):
 * <pre>
 * C                                   Java
 * EstoqueHash {Balde **tabela,...}    EstoqueSangueHash {Balde[] tabela, tamanho}
 * struct Balde / struct NoBolsa       classes internas Balde / NoFefo
 * estoque_u2_iniciar[_capacidade]     construtores EstoqueSangueHash() / EstoqueSangueHash(int)
 * estoque_u2_indice                   indice
 * estoque_u2_inserir                  inserir
 * estoque_u2_retirar_compativel       retirarCompativel   (C: Bolsa *saida; Java: retorna a Bolsa)
 * estoque_u2_quantidade_do_grupo      quantidadeDoGrupo
 * estoque_u2_liberar                  (não existe: o coletor de lixo libera)
 * </pre>
 *
 * Com a capacidade padrão (11) e os 8 grupos, a função de hash gera 8 índices distintos, então
 * na prática não há colisão. O encadeamento é mantido e testado com uma capacidade menor (3).
 */
public final class EstoqueSangueHash {
    public static final int CAPACIDADE_PADRAO = 11;
    private final Balde[] tabela;
    private int tamanho;

    private static final class NoFefo {
        Bolsa bolsa; NoFefo proximo;
        NoFefo(Bolsa b, NoFefo p) { bolsa = b; proximo = p; }
    }
    private static final class Balde {
        GrupoSanguineo grupo; NoFefo primeiro; Balde proximo;
        Balde(GrupoSanguineo g, Balde p) { grupo = g; proximo = p; }
    }

    public EstoqueSangueHash() { this(CAPACIDADE_PADRAO); }

    public EstoqueSangueHash(int capacidade) {
        if (capacidade <= 0) throw new IllegalArgumentException("capacidade deve ser positiva");
        this.tabela = new Balde[capacidade];
    }

    /** Função de hash: (ordinal * 31) mod capacidade. O(1). C: estoque_u2_indice. */
    public int indice(GrupoSanguineo grupo) {
        return (grupo.ordinal() * 31 & 0x7fffffff) % tabela.length;
    }

    /** Percorre a cadeia do índice; se faltar e "criar", liga novo balde na cabeça. C: balde(). */
    private Balde balde(GrupoSanguineo grupo, boolean criar) {
        int i = indice(grupo);
        for (Balde b = tabela[i]; b != null; b = b.proximo) if (b.grupo == grupo) return b;
        if (!criar) return null;
        tabela[i] = new Balde(grupo, tabela[i]);
        return tabela[i];
    }

    /**
     * Inserção FEFO. C: estoque_u2_inserir.
     * (1) rejeita código repetido em qualquer grupo, varrendo o estoque: O(n);
     * (2) localiza o balde do grupo: O(1) médio;
     * (3) percorre a lista do grupo até a validade posterior e insere antes dela: O(n_g).
     * Total: O(n), dominado pela checagem de duplicidade.
     */
    public boolean inserir(Bolsa bolsa) {
        if (bolsa == null || buscarCodigo(bolsa.codigo()) != null) return false;
        Balde b = balde(bolsa.grupo(), true);
        NoFefo anterior = null, atual = b.primeiro;
        while (atual != null && comparar(atual.bolsa, bolsa) <= 0) {
            anterior = atual; atual = atual.proximo;
        }
        NoFefo novo = new NoFefo(bolsa, atual);
        if (anterior == null) b.primeiro = novo; else anterior.proximo = novo;
        tamanho++;
        return true;
    }

    /** FEFO: menor validade primeiro; empate pelo menor código. C: antes(). */
    private static int comparar(Bolsa a, Bolsa b) {
        int data = a.validade().compareTo(b.validade());
        return data != 0 ? data : Integer.compare(a.codigo(), b.codigo());
    }

    /** Busca por código: percorre todas as cadeias de baldes e todas as listas, O(n). C: existe_codigo(). */
    public Bolsa buscarCodigo(int codigo) {
        for (Balde cabeca : tabela)
            for (Balde b = cabeca; b != null; b = b.proximo)
                for (NoFefo n = b.primeiro; n != null; n = n.proximo)
                    if (n.bolsa.codigo() == codigo) return n.bolsa;
        return null;
    }

    /**
     * Remove e devolve a bolsa compatível de menor validade, ou null se não houver. C:
     * estoque_u2_retirar_compativel. Compara apenas as CABEÇAS das listas FEFO dos grupos
     * compatíveis (a cabeça é a menor validade do grupo). Visita as 11 posições da tabela e,
     * no total, no máximo 8 baldes: custo constante, O(1). Remover a cabeça: O(1).
     */
    public Bolsa retirarCompativel(GrupoSanguineo receptor) {
        Bolsa melhor = null;
        Balde melhorBalde = null;
        for (Balde cabeca : tabela) {
            for (Balde b = cabeca; b != null; b = b.proximo) {
                if (b.primeiro != null
                        && CompatibilidadeAboRh.compativel(b.grupo, receptor)
                        && (melhor == null || comparar(b.primeiro.bolsa, melhor) < 0)) {
                    melhor = b.primeiro.bolsa;
                    melhorBalde = b;
                }
            }
        }
        if (melhorBalde == null) return null;
        melhorBalde.primeiro = melhorBalde.primeiro.proximo;
        tamanho--;
        return melhor;
    }

    public int tamanho() { return tamanho; }

    /** Quantidade de bolsas do grupo: balde em O(1) médio + percurso da lista, O(n_g). */
    public int quantidadeDoGrupo(GrupoSanguineo grupo) {
        Balde b = balde(grupo, false); int total = 0;
        for (NoFefo n = b == null ? null : b.primeiro; n != null; n = n.proximo) total++;
        return total;
    }
}
