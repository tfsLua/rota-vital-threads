package br.com.rotavital.unidade2;

import br.com.rotavital.unidade2.algoritmos.BuscaOrdenacao;
import br.com.rotavital.unidade2.algoritmos.EstoqueSangueHash;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Ponto;
import br.com.rotavital.unidade2.dominio.GrupoSanguineo;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.function.BiConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Mesmos cenários de estruturas-c-u2/tests/test_busca_ordenacao.c. */
class BuscaOrdenacaoTest {
    private static final Ponto ORIGEM = new Ponto("Banco", 0, 0);
    private static final Comparator<Bolsa> SO_VALIDADE = (a, b) -> a.validade().compareTo(b.validade());

    private record Algoritmo(String nome, BiConsumer<Bolsa[], Comparator<Bolsa>> f, boolean estavel) {}
    private static final Algoritmo[] ALGORITMOS = {
        new Algoritmo("bolha", BuscaOrdenacao::ordenarBolha, true),
        new Algoritmo("selecao", BuscaOrdenacao::ordenarSelecao, false),
        new Algoritmo("insercao", BuscaOrdenacao::ordenarInsercao, true),
        new Algoritmo("shell", BuscaOrdenacao::ordenarShell, false),
        new Algoritmo("merge", BuscaOrdenacao::ordenarMerge, true),
        new Algoritmo("quick", BuscaOrdenacao::ordenarQuick, false),
    };

    private static Bolsa bolsa(int codigo, int dias) {
        return new Bolsa(codigo, GrupoSanguineo.values()[codigo % 8], LocalDate.of(2030, 1, 1).plusDays(dias), ORIGEM);
    }
    /** Códigos 1..n embaralhados e validades repetidas (0..4), para forçar empates. */
    private static Bolsa[] gera(int n, Random rnd) {
        Bolsa[] v = new Bolsa[n];
        for (int i = 0; i < n; i++) v[i] = bolsa(i + 1, rnd.nextInt(5));
        for (int i = n; i > 1; i--) { int j = rnd.nextInt(i); Bolsa t = v[i - 1]; v[i - 1] = v[j]; v[j] = t; }
        return v;
    }
    /** Oráculo: Arrays.sort (só no teste). Como FEFO e POR_CODIGO são ordens totais, o resultado é único. */
    private static void confere(String nome, BiConsumer<Bolsa[], Comparator<Bolsa>> f, Bolsa[] v, Comparator<Bolsa> cmp) {
        Bolsa[] esperado = v.clone();
        Arrays.sort(esperado, cmp);
        f.accept(v, cmp);
        assertArrayEquals(esperado, v, nome);
    }

    @Test void todasAsOrdenacoesConferemComOOraculo() {
        Random rnd = new Random(12345);
        for (Algoritmo a : ALGORITMOS)
            for (int n = 0; n <= 60; n += n < 8 ? 1 : 13)
                for (int rodada = 0; rodada < 20; rodada++) {
                    confere(a.nome(), a.f(), gera(n, rnd), BuscaOrdenacao.FEFO);
                    confere(a.nome(), a.f(), gera(n, rnd), BuscaOrdenacao.POR_CODIGO);
                }
    }

    @Test void casosExtremosJaOrdenadoInversoEVazio() {
        for (Algoritmo a : ALGORITMOS) {
            int n = 200;
            Bolsa[] igual = new Bolsa[n], inverso = new Bolsa[n], ordenado = new Bolsa[n];
            for (int i = 0; i < n; i++) {
                igual[i] = bolsa(i + 1, 7);
                inverso[i] = bolsa(n - i, n - i);
                ordenado[i] = bolsa(i + 1, i);
            }
            confere(a.nome(), a.f(), igual, BuscaOrdenacao.FEFO);
            confere(a.nome(), a.f(), inverso, BuscaOrdenacao.FEFO);
            confere(a.nome(), a.f(), ordenado, BuscaOrdenacao.FEFO);
            a.f().accept(new Bolsa[0], BuscaOrdenacao.FEFO);
            a.f().accept(new Bolsa[]{bolsa(1, 0)}, BuscaOrdenacao.FEFO);
        }
    }

    @Test void ordenacoesEstaveisMantemAOrdemOriginalNosEmpates() {
        Random rnd = new Random(7);
        for (Algoritmo a : ALGORITMOS) {
            if (!a.estavel()) continue;
            for (int rodada = 0; rodada < 30; rodada++) {
                Bolsa[] v = new Bolsa[150];
                for (int i = 0; i < v.length; i++) v[i] = bolsa(i + 1, rnd.nextInt(6));
                a.f().accept(v, SO_VALIDADE);
                for (int i = 1; i < v.length; i++) {
                    assertTrue(!v[i - 1].validade().isAfter(v[i].validade()), a.nome());
                    if (v[i - 1].validade().equals(v[i].validade())) assertTrue(v[i - 1].codigo() < v[i].codigo(), a.nome());
                }
            }
        }
    }

    @Test void buscaSequencialFuncionaEmVetorDesordenado() {
        Bolsa[] v = gera(101, new Random(1));
        for (int i = 0; i < v.length; i++) assertEquals(i, BuscaOrdenacao.buscaSequencial(v, v[i].codigo()));
        assertEquals(-1, BuscaOrdenacao.buscaSequencial(v, 0));
        assertEquals(-1, BuscaOrdenacao.buscaSequencial(v, 102));
        assertEquals(-1, BuscaOrdenacao.buscaSequencial(new Bolsa[0], 1));
        assertEquals(-1, BuscaOrdenacao.buscaSequencial(null, 1));
    }

    @Test void buscaBinariaAchaTodosEOsAusentes() {
        Bolsa[] v = gera(101, new Random(2));
        BuscaOrdenacao.ordenarQuick(v, BuscaOrdenacao.POR_CODIGO);
        for (int i = 0; i < v.length; i++) assertEquals(i, BuscaOrdenacao.buscaBinaria(v, i + 1));
        for (int ausente : new int[]{0, 102, -5, Integer.MAX_VALUE}) assertEquals(-1, BuscaOrdenacao.buscaBinaria(v, ausente));
        assertEquals(-1, BuscaOrdenacao.buscaBinaria(new Bolsa[0], 1));
        assertEquals(-1, BuscaOrdenacao.buscaBinaria(null, 1));
        assertEquals(0, BuscaOrdenacao.buscaBinaria(new Bolsa[]{bolsa(1, 0)}, 1));
        assertEquals(-1, BuscaOrdenacao.buscaBinaria(new Bolsa[]{bolsa(1, 0)}, 2));
        for (int m = 1; m <= 20; m++) {                    // tamanhos pares e ímpares, com lacunas
            Bolsa[] w = new Bolsa[m];
            for (int i = 0; i < m; i++) w[i] = bolsa(i * 3 + 2, 0);
            for (int i = 0; i < m; i++) assertEquals(i, BuscaOrdenacao.buscaBinaria(w, i * 3 + 2));
            for (int c = 0; c < m * 3 + 4; c++) if (c % 3 != 2) assertEquals(-1, BuscaOrdenacao.buscaBinaria(w, c));
        }
    }

    @Test void integracaoEstoqueVetorOrdenacaoEBusca() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        Random rnd = new Random(3);
        for (int c = 1; c <= 40; c++) assertTrue(estoque.inserir(bolsa(c * 7 % 41, rnd.nextInt(30))));
        Bolsa[] v = estoque.paraVetor();
        assertEquals(40, v.length);
        assertEquals(0, new EstoqueSangueHash().paraVetor().length);
        BuscaOrdenacao.ordenarMerge(v, BuscaOrdenacao.FEFO);
        for (int i = 1; i < v.length; i++) assertTrue(BuscaOrdenacao.FEFO.compare(v[i - 1], v[i]) < 0);
        // a primeira bolsa FEFO global é a que o estoque entrega a um receptor universal (AB+)
        assertEquals(v[0].codigo(), estoque.retirarCompativel(GrupoSanguineo.AB_POSITIVO).codigo());
        BuscaOrdenacao.ordenarInsercao(v, BuscaOrdenacao.POR_CODIGO);
        for (int i = 0; i < v.length; i++) assertEquals(i, BuscaOrdenacao.buscaBinaria(v, v[i].codigo()));
    }
}
