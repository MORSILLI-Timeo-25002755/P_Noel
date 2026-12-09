package fr.timeoms.characters.creatures;

public enum AgeCategory {
    YOUNG("jeune", 0),
    ADULT("adulte", 20),
    OLD("vieux", 10);

    public static final int ADULT_MIN_AGE = 18;
    public static final int OLD_MIN_AGE = 60;

    private final String displayName;
    private final int levelBonus;

    AgeCategory(String displayName, int levelBonus) {
        this.displayName = displayName;
        this.levelBonus = levelBonus;
    }

    public static AgeCategory fromAge(int age) {
        if (age < ADULT_MIN_AGE) {
            return YOUNG;
        }
        if (age < OLD_MIN_AGE) {
            return ADULT;
        }
        return OLD;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getLevelBonus() {
        return levelBonus;
    }
}
