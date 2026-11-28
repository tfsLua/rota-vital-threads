package br.com.rotavital.unidade2;

import br.com.rotavital.unidade2.algoritmos.CompatibilidadeAboRh;
import br.com.rotavital.unidade2.algoritmos.EstoqueSangueHash;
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

    @Test void matrizCobreCompatibilidadeEIncompatibilidade() {
        assertTrue(CompatibilidadeAboRh.compativel(GrupoSanguineo.O_NEGATIVO, GrupoSanguineo.AB_POSITIVO));
        assertTrue(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, GrupoSanguineo.AB_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.A_POSITIVO, GrupoSanguineo.B_POSITIVO));
        assertFalse(CompatibilidadeAboRh.compativel(GrupoSanguineo.AB_POSITIVO, GrupoSanguineo.O_NEGATIVO));
    }

    @Test void fefoOrdenaEHashLocalizaPorGrupo() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(3, GrupoSanguineo.O_NEGATIVO, 20, 3));
        estoque.inserir(bolsa(1, GrupoSanguineo.O_NEGATIVO, 5, 1));
        estoque.inserir(bolsa(2, GrupoSanguineo.A_POSITIVO, 1, 2));
        assertEquals(3, estoque.tamanho());
        assertEquals(3, estoque.quantidadeDoGrupo(GrupoSanguineo.O_NEGATIVO) + estoque.quantidadeDoGrupo(GrupoSanguineo.A_POSITIVO));
        assertEquals(2, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertEquals(1, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertEquals(3, estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO).codigo());
        assertNull(estoque.retirarCompativel(GrupoSanguineo.A_POSITIVO));
    }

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
        assertEquals(1, estoque.tamanho());
    }

    @Test void pedidoIncompativelNaoAloca() {
        EstoqueSangueHash estoque = new EstoqueSangueHash();
        estoque.inserir(bolsa(1, GrupoSanguineo.AB_POSITIVO, 1, 1));
        Pedido pedido = new Pedido(2, GrupoSanguineo.O_NEGATIVO, new Ponto("Destino", 2, 2));
        assertNull(new SistemaRotaVital(estoque).atender(pedido, ORIGEM));
        assertEquals(1, estoque.tamanho());
    }
}
