package fr.timeoms.characters.humanoids;

public enum Prank {
    MAGIC_MILK("Lait magique", "verse du lait coloré magique dans les bols", 4, 4),
    SOCK_SOUP("Soupe au bas", "remplace le bouillon par une soupe aux chaussettes", 5, 5),
    ROLLED_TOILET_PAPER("Papier toilette roulé", "déroule du papier toilette partout dans la pièce", 3, 4),
    GOOGLY_EYES("Yeux remuants", "colle des yeux remuants sur tous les objets", 4, 3),
    ZIPLINE("Tyrolienne", "traverse la pièce en tyrolienne improvisée", 6, 5);

    private final String displayName;
    private final String description;
    private final int humanoidMagicBonus;
    private final int creatureMagicPenalty;

    Prank(String displayName, String description, int humanoidMagicBonus, int creatureMagicPenalty) {
        this.displayName = displayName;
        this.description = description;
        this.humanoidMagicBonus = humanoidMagicBonus;
        this.creatureMagicPenalty = creatureMagicPenalty;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getHumanoidMagicBonus() {
        return humanoidMagicBonus;
    }

    public int getCreatureMagicPenalty() {
        return creatureMagicPenalty;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
