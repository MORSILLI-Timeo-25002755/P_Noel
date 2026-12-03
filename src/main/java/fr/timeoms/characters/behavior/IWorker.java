package fr.timeoms.characters.behavior;

import fr.timeoms.buildings.Building;

public interface IWorker {

    // Import
    String getName();

    // Méthode abstraite d'Interface
    abstract Building getWorkLocation();
    abstract void setWorkLocation(Building workLocation);

    // Méthode par défaut
    default void work() {
        System.out.println(getName() + " part au travail");}
}
