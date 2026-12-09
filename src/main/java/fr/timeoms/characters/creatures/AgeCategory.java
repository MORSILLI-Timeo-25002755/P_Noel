package fr.timeoms.characters.creatures;

/** Tranche d'âge d'un lycanthrope (jeune, adulte, vieux), qui donne un bonus de niveau. */
public enum AgeCategory {
    /** Moins de 18 ans, pas de bonus de niveau. */
    YOUNG("jeune", 0),
    /** De 18 à 59 ans, meilleur bonus de niveau. */
    ADULT("adulte", 20),
    /** 60 ans et plus. */
    OLD("vieux", 10);

    /** Âge à partir duquel un lycanthrope est adulte. */
    public static final int ADULT_MIN_AGE = 18;
    /** Âge à partir duquel un lycanthrope est vieux. */
    public static final int OLD_MIN_AGE = 60;

    private final String displayName;
    private final int levelBonus;

    AgeCategory(String displayName, int levelBonus) {
        this.displayName = displayName;
        this.levelBonus = levelBonus;
    }

    /**
     * Donne la tranche d'âge qui correspond à un âge.
     *
     * @param age âge en années
     * @return la catégorie correspondante
     */
    public static AgeCategory fromAge(int age) {
        if (age < ADULT_MIN_AGE) {
            return YOUNG;
        }
        if (age < OLD_MIN_AGE) {
            return ADULT;
        }
        return OLD;
    }

    /** @return le libellé français de la catégorie */
    public String getDisplayName() {
        return displayName;
    }

    /** @return le bonus de niveau donné par cette catégorie */
    public int getLevelBonus() {
        return levelBonus;
    }
}
