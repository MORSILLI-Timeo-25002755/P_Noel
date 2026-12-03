package fr.timeoms.buildings;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import fr.timeoms.characters.ICharacter;

public abstract class Building {
    private final int area, capacity;
    private final Set<ICharacter> characters = new HashSet<>();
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

    public boolean addCharacter(ICharacter character) {
        if (!canAccept(character)) {
            return false;
        }
        characters.add(character);
        return true;
    }

    public void removeCharacter(ICharacter character) {
        characters.remove(character);
    }

    public int getArea() {
        return area;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<ICharacter> getCharacters() {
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

    public boolean canAccept(ICharacter character) {
        return getRejectionReason(character) == null;
    }

    public String getRejectionReason(ICharacter c) {
        if (c == null) return "Personnage invalide";
        if (characters.contains(c)) return "Déjà présent";
        if (characters.size() >= capacity) return "Capacité atteinte";
        return getRestrictionReason(c);
    }

    protected String getRestrictionReason(ICharacter c) {
        return null;
    }

    public boolean isMaintainable() {
        return this instanceof IMaintenable;
    }

    // TODO : Methode abstraite à décommenter lorsque SantaVillage sera créé
    //public void performAutomaticActivities(//SantaVillage village) {}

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
