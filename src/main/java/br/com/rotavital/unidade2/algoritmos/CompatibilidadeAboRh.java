package br.com.rotavital.unidade2.algoritmos;

import br.com.rotavital.unidade2.dominio.GrupoSanguineo;

/**
 * Matriz[grupo doador][grupo receptor]. A tabela é inicializada com as
 * regras clínicas de hemácias: O- doa para todos e AB+ recebe de todos.
 * Complexidade da consulta: O(1); a matriz tem 8 x 8 posições constantes.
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
