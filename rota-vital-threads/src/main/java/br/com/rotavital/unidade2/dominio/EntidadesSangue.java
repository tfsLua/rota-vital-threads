package br.com.rotavital.unidade2.dominio;

import java.time.LocalDate;

/**
 * Tradução comentada C → Java das structs da Unidade 2 (estruturas-c-u2/include/rota_vital_u2.h).
 * As structs viram records imutáveis: os algoritmos leem os dados sem efeitos colaterais, e o
 * construtor compacto faz a validação que em C seria um {@code if} em cada função.
 *
 * <pre>
 * C                                   Java
 * struct Ponto {double x, y;}         record Ponto(nome, latitude, longitude)   x,y -> latitude,longitude
 * struct Bolsa {codigo, grupo,        record Bolsa(codigo, grupo, validade, origem)
 *               int validade,                      validade int -> LocalDate; x,y -> Ponto origem
 *               double x, y;}
 * (parâmetros soltos do atender)      record Pedido(codigo, receptor, destino)
 * (rota[3] + Bolsa de saída)          record Atendimento(pedido, bolsa, rota)
 * </pre>
 */
public final class EntidadesSangue {
    private EntidadesSangue() {}

    public record Ponto(String nome, double latitude, double longitude) {
        public Ponto {
            if (nome == null || nome.isBlank()) throw new IllegalArgumentException("nome obrigatório");
            if (!Double.isFinite(latitude) || !Double.isFinite(longitude))
                throw new IllegalArgumentException("coordenadas devem ser números finitos");
        }
    }

    public record Bolsa(int codigo, GrupoSanguineo grupo, LocalDate validade, Ponto origem) {
        public Bolsa {
            if (codigo <= 0 || grupo == null || validade == null || origem == null)
                throw new IllegalArgumentException("dados da bolsa inválidos");
        }
    }

    public record Pedido(int codigo, GrupoSanguineo receptor, Ponto destino) {
        public Pedido {
            if (codigo <= 0 || receptor == null || destino == null)
                throw new IllegalArgumentException("dados do pedido inválidos");
        }
    }

    public record Atendimento(Pedido pedido, Bolsa bolsa, Ponto[] rota) {
        public Atendimento {
            if (pedido == null || bolsa == null || rota == null) throw new IllegalArgumentException("atendimento inválido");
        }
    }
}
