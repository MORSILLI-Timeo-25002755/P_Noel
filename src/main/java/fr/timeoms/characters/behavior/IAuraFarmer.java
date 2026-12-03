package fr.timeoms.characters.behavior;

public interface IAuraFarmer {
    String getName();
    void addChristmasMagic(int value);

    default void aura_farming() {
        System.out.println(getName() + " dégage une aura légendaire.");
        addChristmasMagic(10);
    }
}
