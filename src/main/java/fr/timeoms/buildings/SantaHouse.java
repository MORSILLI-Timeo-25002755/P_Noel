package fr.timeoms.buildings;

public class SantaHouse extends Building implements IMaintenable{
    public SantaHouse() {
        super(12000, 0, DegreeCleanliness.GOOD);
    }
}
