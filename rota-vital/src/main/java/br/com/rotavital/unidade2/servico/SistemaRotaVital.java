package br.com.rotavital.unidade2.servico;

import br.com.rotavital.unidade2.algoritmos.EstoqueSangueHash;
import br.com.rotavital.unidade2.algoritmos.RoteirizadorVizinhoMaisProximo;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Atendimento;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Bolsa;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Pedido;
import br.com.rotavital.unidade2.dominio.EntidadesSangue.Ponto;

/** Fachada POO: uma chamada executa as quatro decisões da Unidade 2. */
public final class SistemaRotaVital {
    private final EstoqueSangueHash estoque;
    public SistemaRotaVital(EstoqueSangueHash estoque) {
        if (estoque == null) throw new IllegalArgumentException("estoque obrigatório");
        this.estoque = estoque;
    }

    /**
     * 1) retirarCompativel consulta o índice hash e escolhe a menor validade;
     * 2) a bolsa sai do estoque, evitando dupla alocação;
     * 3) o vizinho mais próximo calcula a sequência de deslocamentos.
     * Falha de alocação retorna null, sem criar rota falsa.
     */
    public Atendimento atender(Pedido pedido, Ponto partida) {
        Bolsa bolsa = estoque.retirarCompativel(pedido.receptor());
        if (bolsa == null) return null;
        Ponto[] paradas = { bolsa.origem(), pedido.destino() };
        Ponto[] rota = RoteirizadorVizinhoMaisProximo.calcular(partida, paradas);
        return new Atendimento(pedido, bolsa, rota);
    }
}
