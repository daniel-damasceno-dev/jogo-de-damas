package com.damas;

public enum Peca {
    VAZIO,
    BRANCA,
    PRETA,
    DAMA_BRANCA,
    DAMA_PRETA;

    public boolean isBranca() {
        return this == BRANCA || this == DAMA_BRANCA;
    }

    public boolean isPreta() {
        return this == PRETA || this == DAMA_PRETA;
    }

    public boolean isDama() {
        return this == DAMA_BRANCA || this == DAMA_PRETA;
    }

    public boolean isVazio() {
        return this == VAZIO;
    }
}
