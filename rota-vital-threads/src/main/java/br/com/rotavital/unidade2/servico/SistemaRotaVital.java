package br.com.rotavital.unidade2.servico;

import br.com.rotavital.unidade2.algoritmos.EstoqueSangueHash;
import br.com.rotavital.unidade2.algoritmos.RoteirizadorVizinhoMaisProximo;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Atendimento;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Pedido;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Ponto;

/**
 * Fachada POO: uma chamada executa as quatro decisões da Unidade 2.
 *
 * Tradução C → Java: {@code sistema_u2_atender(estoque, receptor, partida, destino, &bolsa, rota)}
 * vira {@link #atender}. Em C o estoque é um parâmetro e as saídas vão por ponteiro; em Java o
 * estoque é um atributo do objeto (POO) e o resultado é o record {@link Atendimento}.
 */
public final class SistemaRotaVital {
    private final EstoqueSangueHash estoque;
    public SistemaRotaVital(EstoqueSangueHash estoque) {
        if (estoque == null) throw new IllegalArgumentException("estoque obrigatório");
        this.estoque = estoque;
    }

    /**
     * 1) retirarCompativel consulta o índice hash, aplica a matriz ABO/Rh e escolhe a menor validade;
     * 2) a bolsa sai do estoque, evitando dupla alocação;
     * 3) a rota é partida → origem da bolsa (coleta) → hospital, com o vizinho mais próximo
     *    ordenando as entregas a partir da coleta.
     * Falha de alocação retorna null, sem criar rota falsa. Os parâmetros são validados ANTES de
     * retirar a bolsa, para um erro de entrada nunca fazer o estoque perder uma bolsa.
     */
    public Atendimento atender(Pedido pedido, Ponto partida) {
        if (pedido == null || partida == null) throw new IllegalArgumentException("pedido e partida são obrigatórios");
        Bolsa bolsa = estoque.retirarCompativel(pedido.receptor());
        if (bolsa == null) return null;
        Ponto[] rota = RoteirizadorVizinhoMaisProximo.calcularComColeta(
                partida, bolsa.origem(), new Ponto[]{ pedido.destino() });
        return new Atendimento(pedido, bolsa, rota);
    }
}
