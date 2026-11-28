package br.com.rotavital.unidade2;

import br.com.rotavital.unidade2.algoritmos.CompatibilidadeAboRh;
import br.com.rotavital.unidade2.algoritmos.EstoqueSangueHash;
import br.com.rotavital.unidade2.algoritmos.RoteirizadorVizinhoMaisProximo;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.*;
import br.com.rotavital.unidade2.dominio.GrupoSanguineo;
import br.com.rotavital.unidade2.servico.SistemaRotaVital;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Unidade2AlgoritmosTest {
    private static final Ponto ORIGEM = new Ponto("Centro", 0, 0);
    private static Bolsa bolsa(int id, GrupoSanguineo grupo, int dias, double x) {
        return new Bolsa(id, grupo, LocalDate.of(2030, 1, 1).plusDays(dias), new Ponto("H" + id, x, x));
    }
    private static Ponto p(String nome, double x, double y) { return new Ponto(nome, x, y); }

    /** Oráculo independente da matriz: antígenos {A, B, Rh} de cada grupo. */
    private static boolean[] antigenos(GrupoSanguineo g) {
        return switch (g) {
            case O_NEGATIVO -> new boolean[]{false, false, false};
            case O_POSITIVO -> new boolean[]{false, false, true};
            case A_NEGATIVO -> new boolean[]{true, false, false};
            case A_POSITIVO -> new boolean[]{true, false, true};
            case B_NEGATIVO -> new boolean[]{false, true, false};
            case B_POSITIVO -> new boolean[]{false, true, true};
            case AB_NEGATIVO -> new boolean[]{true, true, false};
            case AB_POSITIVO -> new boolean[]{true, true, true};
        };
    }

    // ---------------------------------------------------------------- compatibilidade ABO/Rh

    @Test void matrizCobreCompatibilidadeEIncompatibilidade() {
        assertTrue(CompatibilidadeAboRh.compativel(GrupoSanguineo.O_NEGATIVO, GrupoSanguineo.AB_POSITIVO));
        assertTrue(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, GrupoSanguineo.AB_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, GrupoSanguineo.B_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.AB_POSITIVO, GrupoSanguineo.O_NEGATIVO));
    }

    @Test void matrizCompletaConfereComARegraDosAntigenos() {
        int verdadeiras = 0;
        for (GrupoSanguineo d : GrupoSanguineo.values()) {
            for (GrupoSanguineo r : GrupoSanguineo.values()) {
                boolean[] a = antigenos(d), b = antigenos(r);
                boolean esperado = (!a[0] || b[0]) && (!a[1] || b[1]) && (!a[2] || b[2]);
                assertEquals(esperado, CompatibilidadeAboRh.compativel(d, r), d + " -> " + r);
                if (esperado) verdadeiras++;
            }
        }
        assertEquals(27, verdadeiras);
    }

    @Test void incompatibilidadeSoDeRhENulos() {
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, GrupoSanguineo.A_NEGATIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.O_POSITIVO, GrupoSanguineo.O_NEGATIVO));
        assertTrue(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_NEGATIVO, GrupoSanguineo.A_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(null, GrupoSanguineo.A_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, null));
    }

    // ---------------------------------------------------------------- hash + FEFO

    @Test void fefoOrdenaEHashLocalizaPorGrupo() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(3, GrupoSanguineo.O_NEGATIVO, 20, 3));
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 5, 1));
        estoque.inserir(bolsa(2, GrupoSanguineo.A_POSITIVO, 1, 2));
        assertEquals(3, estoque.tamanho());
        assertEquals(1, estoque.consultarGrupo(GrupoSanguineo.O_NEGATIVO).codigo());   // busca por hash, sem remover
        assertEquals(2, estoque.consultarGrupo(GrupoSanguineo.A_POSITIVO).codigo());
        assertNull(estoque.consultarGrupo(GrupoSanguineo.B_POSITIVO));
        assertNull(estoque.consultarGrupo(null));
        assertEquals(3, estoque.tamanho());
        assertEquals(3, estoque.quantidadeDoGrupo(GrupoSanguineo.O_NEGATIVO) + estoque.quantidadeDoGrupo(GrupoSanguineo.A_POSITIVO));
        assertEquals(2, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertEquals(1, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertEquals(3, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertNull(estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO));
    }

    @Test void capacidadePadraoNaoTemColisaoEntreOsOitoGrupos() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        GrupoSanguineo[] gs = GrupoSanguineo.values();
        for (int i = 0; i < gs.length; i++)
            for (int j = i + 1; j < gs.length; j++)
                assertTrue(estoque.indice(gs[i]) != estoque.indice(gs[j]), gs[i] + " x " + gs[j]);
    }

    @Test void encadeamentoComColisaoMantemBuscaEFefo() {
        EstoqueSangueHash estoque = new EstoqueSangueHash(3);          // O- e A+ caem no mesmo índice
        assertEquals(estoque.indice(GrupoSanguineo.O_NEGATIVO), estoque.indice(GrupoSanguineo.A_POSITIVO));
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 5, 1));
        estoque.inserir(bolsa(2, GrupoSanguineo.A_POSITIVO, 10, 2));   // vira a cabeça da cadeia
        assertNotNull(estoque.buscarCodigo(1));                        // está atrás da cabeça
        assertEquals(1, estoque.consultarGrupo(GrupoSanguineo.O_NEGATIVO).codigo());   // hash acha o balde atrás da cabeça
        assertEquals(2, estoque.consultarGrupo(GrupoSanguineo.A_POSITIVO).codigo());
        assertEquals(1, estoque.quantidadeDoGrupo(GrupoSanguineo.O_NEGATIVO));
        assertEquals(1, estoque.quantidadeDoGrupo(GrupoSanguineo.A_POSITIVO));
        assertEquals(1, estoque.retirarCompativel(GrupoSanguineo.AB_POSITIVO).codigo());
        assertEquals(2, estoque.retirarCompativel(GrupoSanguineo.AB_POSITIVO).codigo());
        assertNull(estoque.retirarCompativel(GrupoSanguineo.AB_POSITIVO));
    }

    @Test void codigoRepetidoERejeitadoMesmoEmOutroGrupo() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        assertTrue(estoque.inserir(bolsa(7, GrupoSanguineo.A_POSITIVO, 5, 1)));
        assertFalse(estoque.inserir(bolsa(7, GrupoSanguineo.B_POSITIVO, 1, 2)));
        assertEquals(1, estoque.tamanho());
        assertThrows(IllegalArgumentException.class, () -> new EstoqueSangueHash(0));
    }

    // ---------------------------------------------------------------- roteirização

    @Test void vizinhoMaisProximoOrdenaPelaDistanciaAPartirDoPontoAtual() {
        Ponto a = p("A", 5, 5), b = p("B", 1, 1), c = p("C", 3, 3);
        assertArrayEquals(new Ponto[]{ORIGEM, b, c, a},
                RoteirizadorVizinhoMaisProximo.calcular(ORIGEM, new Ponto[]{a, b, c}));
        assertArrayEquals(new Ponto[]{ORIGEM}, RoteirizadorVizinhoMaisProximo.calcular(ORIGEM, new Ponto[]{}));
    }

    @Test void empateDeDistanciaPreservaOMenorIndice() {
        Ponto p1 = p("P1", 0, 1), p2 = p("P2", 1, 0);
        assertArrayEquals(new Ponto[]{ORIGEM, p1, p2},
                RoteirizadorVizinhoMaisProximo.calcular(ORIGEM, new Ponto[]{p1, p2}));
    }

    @Test void coletaVemAntesDaEntregaMesmoComHospitalMaisPerto() {
        Ponto coleta = p("Banco", 10, 10), hospital = p("Hospital", 1, 1);
        assertArrayEquals(new Ponto[]{ORIGEM, coleta, hospital},
                RoteirizadorVizinhoMaisProximo.calcularComColeta(ORIGEM, coleta, new Ponto[]{hospital}));
    }

    @Test void pontoRejeitaCoordenadaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Ponto("X", Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Ponto("X", 0, Double.POSITIVE_INFINITY));
    }

    // ---------------------------------------------------------------- integração

    @Test void integracaoAlocaCompatibilidadeFefoECalculaRota() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(10, GrupoSanguineo.A_POSITIVO, 30, 5));
        estoque.inserir(bolsa(11, GrupoSanguineo.O_NEGATIVO, 10, 2));
        Pedido pedido = new Pedido(99, GrupoSanguineo.A_POSITIVO, new Ponto("Hospital", 9, 9));
        Atendimento atendimento = new SistemaRotaVital(estoque).atender(pedido, ORIGEM);
        assertNotNull(atendimento);
        assertEquals(11, atendimento.bolsa().codigo());
        assertEquals(3, atendimento.rota().length);
        assertEquals("Centro", atendimento.rota()[0].nome());
        assertEquals("H11", atendimento.rota()[1].nome());
        assertEquals("Hospital", atendimento.rota()[2].nome());
        assertEquals(1, estoque.tamanho());
    }

    @Test void rotaBuscaABolsaAntesDeEntregarMesmoComHospitalPertoDoCentro() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 1, 10));
        Atendimento at = new SistemaRotaVital(estoque).atender(
                new Pedido(1, GrupoSanguineo.A_POSITIVO, new Ponto("Hospital", 1, 1)), ORIGEM);
        assertEquals("H1", at.rota()[1].nome());
        assertEquals("Hospital", at.rota()[2].nome());
    }

    @Test void segundoPedidoNaoReutilizaABolsaJaAlocada() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 1, 1));
        SistemaRotaVital sistema = new SistemaRotaVital(estoque);
        Pedido pedido = new Pedido(1, GrupoSanguineo.A_POSITIVO, new Ponto("Hospital", 9, 9));
        assertNotNull(sistema.atender(pedido, ORIGEM));
        assertNull(sistema.atender(pedido, ORIGEM));
        assertEquals(0, estoque.tamanho());
    }

    @Test void pedidoIncompativelNaoAloca() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(1, GrupoSanguineo.AB_POSITIVO, 1, 1));
        Pedido pedido = new Pedido(2, GrupoSanguineo.O_NEGATIVO, new Ponto("Destino", 2, 2));
        assertNull(new SistemaRotaVital(estoque).atender(pedido, ORIGEM));
        assertEquals(1, estoque.tamanho());
    }

    @Test void entradaInvalidaNaoConsomeBolsaDoEstoque() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 1, 1));
        SistemaRotaVital sistema = new SistemaRotaVital(estoque);
        Pedido pedido = new Pedido(1, GrupoSanguineo.A_POSITIVO, new Ponto("Hospital", 9, 9));
        assertThrows(IllegalArgumentException.class, () -> sistema.atender(pedido, null));
        assertThrows(IllegalArgumentException.class, () -> sistema.atender(null, ORIGEM));
        assertEquals(1, estoque.tamanho());
    }
}
