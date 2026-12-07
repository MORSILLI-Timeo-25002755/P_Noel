package fr.timeoms.foods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.Test;

class FoodTest {

    private static class TestCharacter extends Humanoid {
        TestCharacter(String name, Building current, SimulationEventBus eventBus) {
            super(name, Gender.FEMALE, 30, 50, current, eventBus);
        }

        @Override
        public String getSound() {
            return "Tralala";
        }
    }

    @Test
    void allSixExpectedFoodsExist() {
        assertEquals(6, Food.values().length);
        assertNotNull(Food.valueOf("BISCUIT"));
        assertNotNull(Food.valueOf("HOT_CHOCOLATE"));
        assertNotNull(Food.valueOf("MARSHMALLOW"));
        assertNotNull(Food.valueOf("OATMEAL"));
        assertNotNull(Food.valueOf("BARLEY_SUGAR"));
        assertNotNull(Food.valueOf("CANDY"));
    }

    @Test
    void everyFoodHasDistinctBalancedNutritionalValue() {
        Set<Integer> values = new HashSet<>();
        for (Food food : Food.values()) {
            int nutrition = food.getNutritionalValue();
            assertEquals(nutrition, food.getValue());
            assertTrue(nutrition > 0 && nutrition <= 100,
                    "La valeur nutritive doit être comprise dans (0, 100] pour " + food);
            assertTrue(values.add(nutrition),
                    "Valeur nutritive dupliquée (" + nutrition + ") pour " + food);
        }
        assertEquals(Food.values().length, values.size());
    }

    @Test
    void treatsAndStandardFoodsAreProperlyCategorized() {
        assertTrue(Food.BARLEY_SUGAR.isTreat());
        assertEquals(FoodCategory.TREAT, Food.BARLEY_SUGAR.getCategory());

        assertTrue(Food.CANDY.isTreat());
        assertEquals(FoodCategory.TREAT, Food.CANDY.getCategory());

        assertFalse(Food.BISCUIT.isTreat());
        assertFalse(Food.HOT_CHOCOLATE.isTreat());
        assertFalse(Food.MARSHMALLOW.isTreat());
        assertFalse(Food.OATMEAL.isTreat());

        assertEquals(Set.of(Food.BARLEY_SUGAR, Food.CANDY), Set.copyOf(Food.getTreats()));
        assertEquals(4, Food.getByCategory(FoodCategory.STANDARD).size());
        assertTrue(Food.getByCategory(null).isEmpty());
    }

    @Test
    void frenchDisplayNamesAndToStringAreReadableForJavaFx() {
        assertEquals("Biscuit", Food.BISCUIT.getDisplayName());
        assertEquals("Chocolat chaud", Food.HOT_CHOCOLATE.getDisplayName());
        assertEquals("Guimauve", Food.MARSHMALLOW.getDisplayName());
        assertEquals("Gruau d'avoine", Food.OATMEAL.getDisplayName());
        assertEquals("Sucre d'orge", Food.BARLEY_SUGAR.getDisplayName());
        assertEquals("Bonbon", Food.CANDY.getDisplayName());

        for (Food food : Food.values()) {
            assertEquals(food.getDisplayName(), food.toString());
        }

        assertEquals("Nourriture", FoodCategory.STANDARD.getDisplayName());
        assertEquals("Friandise", FoodCategory.TREAT.getDisplayName());
        assertEquals("Friandise", FoodCategory.TREAT.toString());
    }

    @Test
    void characterEatLogsFrenchFoodDisplayName() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestCharacter character = new TestCharacter("Fée", workshop, bus);

        character.eat(Food.HOT_CHOCOLATE);

        assertEquals(1, events.size());
        assertEquals(EventType.INFO, events.getFirst().type());
        assertTrue(events.getFirst().message().contains("Chocolat chaud"));
    }
}
