package fr.timeoms.buildings;

import java.util.Collection;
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

    // TODO 5 : ajouter un 2e constructeur avec un paramètre "boolean open"
    //          (celui-ci appelle this(...) avec open = false ; Playground / certains Enclosure passent true)
    public Building(String name, int area, int capacity, DegreeCleanliness indicator, boolean open) {
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.indicator = indicator;
        this.open = open;
    }



    public Building(String name, int area, int capacity, DegreeCleanliness indicator) {
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.indicator = indicator;
        this.open = false;
    }

    // TODO 6 : retourner un boolean et refuser si !canAccept(character) (sinon la capacité n'est jamais vérifiée)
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

    public int getCapacity() {
        return capacity;
    }


    // TODO 8 : retourner Collections.unmodifiableSet(characters) et le type Set<ICharacter>
    //          (penser à adapter IMaintenable.getCharacters() aussi)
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

    // TODO 9 : SUPPRIMER setCharacters (permet de dépasser la capacité / contourner les règles)

    public DegreeCleanliness getIndicator() {
        return indicator;
    }

    public void setIndicator(DegreeCleanliness indicator) {
        this.indicator = indicator;
    }

    public int numberOfCharacters() {
        return characters.size();
    }

    // TODO 10 : SUPPRIMER (System.out.println interdit ; le JavaFX lit getCharacters())

    // TODO 11 : ne compile pas (|| final vide) et les || sont faux : il faut des && (toutes les conditions)
    //   -> remplacer par : return getRejectionReason(character) == null;
    public boolean canAccept(ICharacter character) {
        return getRejectionReason(character) == null;
    }

    // TODO 12 : AJOUTER public String getRejectionReason(ICharacter c) -> null si accepté, sinon message :
    //     1) déjà présent  2) capacité atteinte (size >= capacity)  3) restriction de type (voir TODO 13)
    public String getRejectionReason(ICharacter c) {
        if (characters.contains(c)) return "Déjà présent";
        if (characters.size() >= capacity) return "Capacité atteinte";
        return getRestrictionReason(c);
    }

    // TODO 13 : AJOUTER protected String getRestrictionReason(ICharacter c) { return null; }
    //     (méthode polymorphe à corps de base ; à redéfinir dans DormitoryChalet, Enclosure, PostOffice...)
    protected String getRestrictionReason(ICharacter c) {
        return null;
    }

    // TODO 14 : AJOUTER public boolean isMaintainable() { return this instanceof IMaintenable; }
    //     (pour que le JavaFX sache si c'est une Réserve ou non)
    public boolean isMaintainable() {
        return this instanceof IMaintenable;
    }

    // TODO 15 : AJOUTER public void performAutomaticActivities(SantaVillage village) { } (corps vide de base, redéfini dans les sous-classes)
    //public void performAutomaticActivities(//SantaVillage village) {}

    @Override
    public String toString() {
        return "Building{" +
                "indicator=" + indicator +
                ", capacity=" + capacity +
                ", area=" + area +
                '}';
    }
}
