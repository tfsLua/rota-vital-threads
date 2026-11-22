package br.com.rotavital.unidade2.dominio;

import java.time.LocalDate;

/**
 * Tradução comentada: as structs C da U2 viram records Java imutáveis.
 * A imutabilidade permite que os algoritmos leiam os dados sem efeitos colaterais.
 */
public final class EntidadesSangue {
    private EntidadesSangue() {}

    public record Ponto(String nome, double latitude, double longitude) {
        public Ponto {
            if (nome == null || nome.isBlank()) throw new IllegalArgumentException("nome obrigatório");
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
