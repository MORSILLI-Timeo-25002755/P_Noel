package fr.timeoms.characters.creatures;

public enum DominationRank {
    ALPHA('α'), BETA('β'), GAMMA('γ'), DELTA('δ'), EPSILON('ε'), ZETA('ζ'),
    ETA('η'), THETA('θ'), IOTA('ι'), KAPPA('κ'), LAMBDA('λ'), MU('μ'),
    NU('ν'), XI('ξ'), OMICRON('ο'), PI('π'), RHO('ρ'), SIGMA('σ'),
    TAU('τ'), UPSILON('υ'), PHI('φ'), CHI('χ'), PSI('ψ'), OMEGA('ω');

    public static final int LEVEL_BONUS_PER_RANK = 2;

    private final char symbol;

    DominationRank(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean dominates(DominationRank other) {
        return other != null && ordinal() < other.ordinal();
    }

    public DominationRank nextLowerRank() {
        DominationRank next = values()[Math.min(ordinal() + 1, OMEGA.ordinal())];
        return next == OMEGA ? this : next;
    }

    public int getLevelBonus() {
        return (OMEGA.ordinal() - ordinal()) * LEVEL_BONUS_PER_RANK;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
