package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.GrupoSanguineo;

/**
 * Matriz[grupo doador][grupo receptor]. A tabela é inicializada com as regras clínicas de
 * hemácias: O- doa para todos e AB+ recebe de todos.
 *
 * Tradução C → Java:
 *  - {@code static const int MATRIZ[8][8]} vira {@code boolean[][]} (1/0 viram true/false);
 *  - {@code compatibilidade_u2(doador, receptor)} vira {@link #compativel};
 *  - em C o teste de domínio é {@code doador >= O_NEG && doador <= AB_POS}; em Java o enum não
 *    admite valor fora do domínio, então só resta o teste de {@code null}.
 *
 * Complexidade da consulta: O(1) tempo e memória; são dois acessos a uma matriz 8 x 8 fixa.
 */
public final class CompatibilidadeAboRh {
    private static final boolean[][] MATRIZ = {
        // receptor:       O-     O+     A-     A+     B-     B+     AB-    AB+
        /* O- */           { true, true, true, true, true, true, true, true },
        /* O+ */           { false,true, false,true, false,true, false,true },
        /* A- */           { false,false,true, true, false,false,true, true },
        /* A+ */           { false,false,false,true, false,false,false,true },
        /* B- */           { false,false,false,false,true, true, true, true },
        /* B+ */           { false,false,false,false,false,true, false,true },
        /* AB-*/           { false,false,false,false,false,false,true, true },
        /* AB+*/           { false,false,false,false,false,false,false,true }
    };

    private CompatibilidadeAboRh() {}

    public static boolean compativel(GrupoSanguineo doador, GrupoSanguineo receptor) {
        if (doador == null || receptor == null) return false;
        return MATRIZ[doador.ordinal()][receptor.ordinal()];
    }

    public static boolean[][] matrizCopia() {
        boolean[][] copia = new boolean[MATRIZ.length][];
        for (int i = 0; i < MATRIZ.length; i++) copia[i] = MATRIZ[i].clone();
        return copia;
    }
}
