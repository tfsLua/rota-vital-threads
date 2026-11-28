package br.com.rotavital.unidade2.dominio;

/**
 * Grupos ABO/Rh usados como índices da matriz de compatibilidade.
 *
 * Tradução C → Java: {@code typedef enum { O_NEG, ..., AB_POS } Grupo;} vira este {@code enum}.
 * Em C o enum é um inteiro (0..7) e indexa MATRIZ[8][8] diretamente; em Java o mesmo papel é
 * feito por {@link #ordinal()}, que segue exatamente a mesma ordem declarada aqui.
 */
public enum GrupoSanguineo {
    O_NEGATIVO, O_POSITIVO, A_NEGATIVO, A_POSITIVO,
    B_NEGATIVO, B_POSITIVO, AB_NEGATIVO, AB_POSITIVO
}
