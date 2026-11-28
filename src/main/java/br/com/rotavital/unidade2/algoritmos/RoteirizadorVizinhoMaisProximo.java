package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.EntidadesSangue.Ponto;

/**
 * A cada passo escolhe o ponto não visitado mais próximo do ponto atual.
 * O empate é resolvido pelo índice original, deixando a rota determinística.
 * Complexidade real: o laço externo executa n vezes e o interno até n vezes:
 * O(n²) tempo e O(n) para visitados + resultado.
 */
public final class RoteirizadorVizinhoMaisProximo {
    private RoteirizadorVizinhoMaisProximo() {}

    public static Ponto[] calcular(Ponto origem, Ponto[] destinos) {
        if (origem == null || destinos == null) throw new IllegalArgumentException("rota inválida");
        Ponto[] todos = new Ponto[destinos.length + 1];
        todos[0] = origem;
        System.arraycopy(destinos, 0, todos, 1, destinos.length);
        boolean[] visitado = new boolean[todos.length];
        Ponto[] rota = new Ponto[todos.length];
        rota[0] = origem; visitado[0] = true;
        int atual = 0;
        for (int passo = 1; passo < todos.length; passo++) {
            int escolhido = -1; double menor = Double.POSITIVE_INFINITY;
            for (int candidato = 1; candidato < todos.length; candidato++) {
                if (!visitado[candidato]) {
                    double d = distancia(todos[atual], todos[candidato]);
                    if (d < menor) { menor = d; escolhido = candidato; }
                }
            }
            atual = escolhido; visitado[atual] = true; rota[passo] = todos[atual];
        }
        return rota;
    }

    static double distancia(Ponto a, Ponto b) {
        double dx = a.latitude() - b.latitude();
        double dy = a.longitude() - b.longitude();
        return Math.sqrt(dx * dx + dy * dy);
    }
}
