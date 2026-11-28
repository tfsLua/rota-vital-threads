package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.EntidadesSangue.Ponto;

/**
 * A cada passo escolhe o ponto não visitado mais próximo do ponto atual. O empate é resolvido
 * pelo índice original, deixando a rota determinística.
 *
 * Tradução C → Java:
 *  - {@code rota_vizinho_mais_proximo(origem, destinos, n, rota)} vira {@link #calcular}; o vetor
 *    de saída {@code rota} (alocado pelo chamador em C) é devolvido como retorno em Java;
 *  - {@code rota_com_coleta} vira {@link #calcularComColeta};
 *  - {@code calloc/free} do vetor visitado viram {@code new boolean[]} + coletor de lixo;
 *  - em C coordenada inválida faz a função retornar menos pontos; em Java lança exceção.
 *
 * Complexidade real: o laço externo executa n vezes e o interno até n vezes: O(n²) tempo e
 * O(n) memória (visitado + resultado). É uma heurística: não garante a rota ótima.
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
            if (escolhido < 0) throw new IllegalArgumentException("destino inalcançável");
            atual = escolhido; visitado[atual] = true; rota[passo] = todos[atual];
        }
        return rota;
    }

    /**
     * Rota com coleta obrigatória: partida → coleta → entregas. A coleta vem sempre antes das
     * entregas (não se entrega sangue que ainda não foi buscado); o vizinho mais próximo decide
     * só a ordem das entregas, a partir da coleta. O(m²) para m entregas.
     */
    public static Ponto[] calcularComColeta(Ponto partida, Ponto coleta, Ponto[] entregas) {
        if (partida == null || coleta == null) throw new IllegalArgumentException("rota inválida");
        Ponto[] aposColeta = calcular(coleta, entregas);
        Ponto[] rota = new Ponto[aposColeta.length + 1];
        rota[0] = partida;
        System.arraycopy(aposColeta, 0, rota, 1, aposColeta.length);
        return rota;
    }

    static double distancia(Ponto a, Ponto b) {
        double dx = a.latitude() - b.latitude();
        double dy = a.longitude() - b.longitude();
        return Math.sqrt(dx * dx + dy * dy);
    }
}
