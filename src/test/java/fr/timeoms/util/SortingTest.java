package fr.timeoms.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class SortingTest {

    private record Wolf(String name, int level) {}

    @Test
    void sortsLikeTheJdkOnRandomLists() {
        Random random = new Random(42);
        for (int size = 0; size < 60; size++) {
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                values.add(random.nextInt(20));
            }
            List<Integer> expected = new ArrayList<>(values);
            expected.sort(Comparator.naturalOrder());
            assertEquals(expected, Sorting.mergeSort(values, Comparator.naturalOrder()));
        }
    }

    @Test
    void keepsOriginalOrderOnTies() {
        List<Wolf> wolves = List.of(new Wolf("a", 3), new Wolf("b", 5), new Wolf("c", 3), new Wolf("d", 5));
        List<Wolf> sorted = Sorting.mergeSort(wolves, Comparator.comparingInt(Wolf::level).reversed());
        assertEquals(List.of("b", "d", "a", "c"), sorted.stream().map(Wolf::name).toList());
    }

    @Test
    void doesNotModifyTheSourceList() {
        List<Integer> source = new ArrayList<>(List.of(3, 1, 2));
        Sorting.mergeSort(source, Comparator.naturalOrder());
        assertEquals(List.of(3, 1, 2), source);
    }

    @Test
    void refusesNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> Sorting.mergeSort(null, Comparator.<Integer>naturalOrder()));
        assertThrows(IllegalArgumentException.class, () -> Sorting.mergeSort(List.of(1), null));
        assertTrue(Sorting.mergeSort(List.<Integer>of(), Comparator.naturalOrder()).isEmpty());
    }
}
