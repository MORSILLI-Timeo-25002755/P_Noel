package fr.timeoms.characters.humanoids;

/** Les farces que peut faire un lutin farceur, avec leurs effets sur la magie. */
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

    /** @return le nom de la farce affiché dans le journal */
    public String getDisplayName() {
        return displayName;
    }

    /** @return ce que fait la farce, en une phrase */
    public String getDescription() {
        return description;
    }

    /** @return la magie de Noël gagnée par les humanoïdes touchés */
    public int getHumanoidMagicBonus() {
        return humanoidMagicBonus;
    }

    /** @return la magie de Noël perdue par les créatures touchées */
    public int getCreatureMagicPenalty() {
        return creatureMagicPenalty;
    }

    /** @return le nom affiché de la farce */
    @Override
    public String toString() {
        return displayName;
    }
}
