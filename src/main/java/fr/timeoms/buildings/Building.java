package fr.timeoms.buildings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.village.SantaVillage;

/** Bâtiment du village : il a une superficie, une capacité, un état de propreté et accueille des personnages. */
public abstract class Building {
    private final int area, capacity;
    private final Set<Character> characters = new HashSet<>();
    private DegreeCleanliness indicator;
    private String name;
    private boolean open;

    /**
     * Crée un bâtiment.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     * @param open {@code true} si le bâtiment est ouvert (en extérieur)
     */
    public Building(String name, int area, int capacity, DegreeCleanliness indicator, boolean open) {
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.indicator = indicator;
        this.open = open;
    }

    /**
     * Crée un bâtiment fermé.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public Building(String name, int area, int capacity, DegreeCleanliness indicator) {
        this(name, area, capacity, indicator, false);
    }

    /**
     * Fait entrer un personnage si le bâtiment l'accepte.
     *
     * @param character personnage à faire entrer
     * @return {@code true} si le personnage a été ajouté
     */
    public boolean addCharacter(Character character) {
        if (!canAccept(character)) {
            return false;
        }
        characters.add(character);
        return true;
    }

    /**
     * Fait sortir un personnage du bâtiment.
     *
     * @param character personnage à retirer
     */
    public void removeCharacter(Character character) {
        characters.remove(character);
    }

    /** @return la superficie du bâtiment en m² */
    public int getArea() {
        return area;
    }

    /** @return le nombre maximum d'occupants */
    public int getCapacity() {
        return capacity;
    }

    /** @return les personnages présents (lecture seule) */
    public Set<Character> getCharacters() {
        return Collections.unmodifiableSet(characters);
    }

    /** @return le nom du bâtiment */
    public String getName() {
        return name;
    }

    /** @param name nouveau nom du bâtiment */
    public void setName(String name) {
        this.name = name;
    }

    /** @return {@code true} si le bâtiment est ouvert */
    public boolean isOpen() {
        return open;
    }

    /** @param open {@code true} pour ouvrir le bâtiment */
    public void setOpen(boolean open) {
        this.open = open;
    }

    /** @return l'état de propreté actuel */
    public DegreeCleanliness getIndicator() {
        return indicator;
    }

    /** @param indicator nouvel état de propreté */
    public void setIndicator(DegreeCleanliness indicator) {
        this.indicator = indicator;
    }

    /** @return le nombre de personnages présents */
    public int numberOfCharacters() {
        return characters.size();
    }

    /**
     * @param character personnage à tester
     * @return {@code true} si le personnage peut entrer
     */
    public boolean canAccept(Character character) {
        return getRejectionReason(character) == null;
    }

    /**
     * Donne la raison pour laquelle un personnage ne peut pas entrer.
     *
     * @param c personnage à tester
     * @return la raison du refus, ou {@code null} s'il peut entrer
     */
    public String getRejectionReason(Character c) {
        if (c == null) return "Personnage invalide";
        if (characters.contains(c)) return "Déjà présent";
        if (characters.size() >= capacity) return "Capacité atteinte";
        return getRestrictionReason(c);
    }

    /**
     * Règles d'accès propres au type de bâtiment, redéfinies par les sous-classes.
     *
     * @param c personnage à tester
     * @return la raison du refus, ou {@code null} si aucune restriction
     */
    protected String getRestrictionReason(Character c) {
        return null;
    }

    /** @return {@code true} si le bâtiment peut être nettoyé */
    public boolean isMaintainable() {
        return this instanceof IMaintenable;
    }

    // refuse les activites productives/divertissement si le batiment est en mauvais etat
    /** @return {@code true} si le bâtiment est trop sale pour les activités */
    public boolean isTooDirtyForActivity() {
        return indicator == DegreeCleanliness.BAD;
    }

    // penalite d'efficacite si la proprete est seulement OK (50%), 0 si BAD
    /**
     * Applique la perte d'efficacité due à la propreté.
     *
     * @param baseGain gain de magie sans pénalité
     * @return le gain réellement obtenu
     */
    protected int applyCleanlinessEfficiency(int baseGain) {
        if (indicator == DegreeCleanliness.BAD) return 0;
        if (indicator == DegreeCleanliness.OK) return Math.max(1, baseGain / 2);
        return baseGain;
    }

    // les capacites donnent toujours leur gain complet, on retire ce qui est perdu a cause de la proprete
    /**
     * Retire au personnage la magie perdue à cause de la saleté.
     *
     * @param c personnage concerné
     * @param baseGain gain de magie sans pénalité
     */
    protected void applyCleanlinessPenalty(Character c, int baseGain) {
        c.decreaseMagic(baseGain - applyCleanlinessEfficiency(baseGain));
    }

    // un personnage affame ou epuise ne fait plus aucune activite
    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent, pas affamé et pas épuisé
     */
    protected boolean canCharacterPerformActivity(Character c) {
        if (c == null || !characters.contains(c)) return false;
        return c.getHungriness() < Character.MAX_HUNGRINESS && !c.isExhausted();
    }

    // reveille le personnage avant une activite (evite le warning "deja en activite")
    /**
     * Réveille le personnage s'il se repose.
     *
     * @param c personnage à réveiller
     */
    protected void wakeUp(Character c) {
        if (c.isResting()) {
            c.activate();
        }
    }

    // copie des occupants car une activite peut modifier le set pendant le parcours
    /** @return une copie de la liste des occupants */
    protected List<Character> occupantsSnapshot() {
        return new ArrayList<>(characters);
    }

    // execute automatiquement les activites propres au batiment + regle transversale VisitorChild
    /** Lance les activités automatiques sans réserves. */
    public void performAutomaticActivities() {
        performAutomaticActivities(Collections.emptyList());
    }

    /**
     * Lance les activités automatiques du bâtiment pour ce tour.
     *
     * @param storages réserves utilisables par le bâtiment, ou {@code null}
     */
    public void performAutomaticActivities(Collection<Storage> storages) {
        if (characters.isEmpty()) return;
        executeBuildingActivities(storages == null ? Collections.emptyList() : storages);
        applyVisitorChildRule();
    }

    /**
     * Lance les activités automatiques avec les réserves du village.
     *
     * @param village village dont on prend les réserves, ou {@code null}
     */
    public void performAutomaticActivities(SantaVillage village) {
        performAutomaticActivities(village == null ? Collections.<Storage>emptyList() : village.getStorages());
    }

    // redefini par chaque sous-classe de batiment ayant une activite automatique
    /**
     * Activités propres au bâtiment, rien par défaut.
     *
     * @param storages réserves utilisables
     */
    protected void executeBuildingActivities(Collection<Storage> storages) {
    }

    // indique si le batiment divertit deja ses occupants (evite le doublon pour VisitorChild)
    /** @return {@code true} si le bâtiment divertit déjà ses occupants lui-même */
    protected boolean alreadyEntertainsOccupants() {
        return false;
    }

    // regle transversale : un enfant visiteur eveille se divertit dans n'importe quel batiment propre
    private void applyVisitorChildRule() {
        if (isTooDirtyForActivity() || alreadyEntertainsOccupants()) return;
        for (Character c : occupantsSnapshot()) {
            if (c instanceof VisitorChild child && !child.isResting() && canCharacterPerformActivity(c)) {
                child.entertain();
            }
        }
    }

    /** @return une description courte du bâtiment */
    @Override
    public String toString() {
        return "Building{" +
                "name='" + name + '\'' +
                ", open=" + open +
                ", indicator=" + indicator +
                ", capacity=" + capacity +
                ", area=" + area +
                '}';
    }
}
