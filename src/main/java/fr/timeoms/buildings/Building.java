package fr.timeoms.buildings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.humanoids.VisitorChild;

public abstract class Building {
    private final int area, capacity;
    private final Set<Character> characters = new HashSet<>();
    private DegreeCleanliness indicator;
    private String name;
    private boolean open;

    public Building(String name, int area, int capacity, DegreeCleanliness indicator, boolean open) {
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.indicator = indicator;
        this.open = open;
    }

    public Building(String name, int area, int capacity, DegreeCleanliness indicator) {
        this(name, area, capacity, indicator, false);
    }

    public boolean addCharacter(Character character) {
        if (!canAccept(character)) {
            return false;
        }
        characters.add(character);
        return true;
    }

    public void removeCharacter(Character character) {
        characters.remove(character);
    }

    public int getArea() {
        return area;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<Character> getCharacters() {
        return Collections.unmodifiableSet(characters);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public DegreeCleanliness getIndicator() {
        return indicator;
    }

    public void setIndicator(DegreeCleanliness indicator) {
        this.indicator = indicator;
    }

    public int numberOfCharacters() {
        return characters.size();
    }

    public boolean canAccept(Character character) {
        return getRejectionReason(character) == null;
    }

    public String getRejectionReason(Character c) {
        if (c == null) return "Personnage invalide";
        if (characters.contains(c)) return "Déjà présent";
        if (characters.size() >= capacity) return "Capacité atteinte";
        return getRestrictionReason(c);
    }

    protected String getRestrictionReason(Character c) {
        return null;
    }

    public boolean isMaintainable() {
        return this instanceof IMaintenable;
    }

    // refuse les activites productives/divertissement si le batiment est en mauvais etat
    public boolean isTooDirtyForActivity() {
        return indicator == DegreeCleanliness.BAD;
    }

    // penalite d'efficacite si la proprete est seulement OK (50%), 0 si BAD
    protected int applyCleanlinessEfficiency(int baseGain) {
        if (indicator == DegreeCleanliness.BAD) return 0;
        if (indicator == DegreeCleanliness.OK) return Math.max(1, baseGain / 2);
        return baseGain;
    }

    // les capacites donnent toujours leur gain complet, on retire ce qui est perdu a cause de la proprete
    protected void applyCleanlinessPenalty(Character c, int baseGain) {
        c.decreaseMagic(baseGain - applyCleanlinessEfficiency(baseGain));
    }

    // un personnage affame ou epuise ne fait plus aucune activite
    protected boolean canCharacterPerformActivity(Character c) {
        if (c == null || !characters.contains(c)) return false;
        return c.getHungriness() < Character.MAX_HUNGRINESS && !c.isExhausted();
    }

    // reveille le personnage avant une activite (evite le warning "deja en activite")
    protected void wakeUp(Character c) {
        if (c.isResting()) {
            c.activate();
        }
    }

    // copie des occupants car une activite peut modifier le set pendant le parcours
    protected List<Character> occupantsSnapshot() {
        return new ArrayList<>(characters);
    }

    // execute automatiquement les activites propres au batiment + regle transversale VisitorChild
    public void performAutomaticActivities() {
        performAutomaticActivities(Collections.emptyList());
    }

    public void performAutomaticActivities(Collection<Storage> storages) {
        if (characters.isEmpty()) return;
        executeBuildingActivities(storages == null ? Collections.emptyList() : storages);
        applyVisitorChildRule();
    }

    // TODO a decommenter lorsque SantaVillage (#16) sera cree
    // public void performAutomaticActivities(SantaVillage village) {
    //     performAutomaticActivities(village == null ? Collections.emptyList() : village.getStorages());
    // }

    // redefini par chaque sous-classe de batiment ayant une activite automatique
    protected void executeBuildingActivities(Collection<Storage> storages) {
    }

    // indique si le batiment divertit deja ses occupants (evite le doublon pour VisitorChild)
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
