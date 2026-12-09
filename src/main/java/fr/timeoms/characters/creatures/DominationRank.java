package fr.timeoms.characters.creatures;

/** Rang de domination dans la meute, de α (le plus haut) à ω (le plus bas). */
public enum DominationRank {
    ALPHA('α'), BETA('β'), GAMMA('γ'), DELTA('δ'), EPSILON('ε'), ZETA('ζ'),
    ETA('η'), THETA('θ'), IOTA('ι'), KAPPA('κ'), LAMBDA('λ'), MU('μ'),
    NU('ν'), XI('ξ'), OMICRON('ο'), PI('π'), RHO('ρ'), SIGMA('σ'),
    TAU('τ'), UPSILON('υ'), PHI('φ'), CHI('χ'), PSI('ψ'), OMEGA('ω');

    /** Bonus de niveau gagné pour chaque rang au-dessus de ω. */
    public static final int LEVEL_BONUS_PER_RANK = 2;

    private final char symbol;

    DominationRank(char symbol) {
        this.symbol = symbol;
    }

    /** @return la lettre grecque du rang */
    public char getSymbol() {
        return symbol;
    }

    /**
     * @param other l'autre rang
     * @return {@code true} si ce rang est strictement au-dessus de l'autre
     */
    public boolean dominates(DominationRank other) {
        return other != null && ordinal() < other.ordinal();
    }

    /**
     * @return le rang juste en dessous, ou ce rang lui-même si le suivant serait ω (on ne descend jamais à ω par ce biais)
     */
    public DominationRank nextLowerRank() {
        DominationRank next = values()[Math.min(ordinal() + 1, OMEGA.ordinal())];
        return next == OMEGA ? this : next;
    }

    /** @return le bonus de niveau du rang, plus élevé pour α et nul pour ω */
    public int getLevelBonus() {
        return (OMEGA.ordinal() - ordinal()) * LEVEL_BONUS_PER_RANK;
    }

    /** @return le symbole grec du rang */
    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
