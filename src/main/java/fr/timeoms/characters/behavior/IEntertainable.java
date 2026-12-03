package fr.timeoms.characters.behavior;

public interface IEntertainable {

    // Import
    String getName();
    void addChristmasMagic(int value);

    // Méthode par défaut
    default void enternain() {
        System.out.println( getName() + " se divertit.");
        addChristmasMagic(5);
    }
}
