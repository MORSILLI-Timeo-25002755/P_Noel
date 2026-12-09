package fr.timeoms.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

class TurnHistoryTest {

    @Test
    void oldestValueLeavesWhenFull() {
        TurnHistory<Integer> history = new TurnHistory<>(3);
        for (int magic = 1; magic <= 5; magic++) {
            history.record(magic);
        }
        List<Integer> seen = new ArrayList<>();
        for (int magic : history) {
            seen.add(magic);
        }
        assertEquals(List.of(3, 4, 5), seen);
        assertEquals(5, history.latest());
        assertEquals(4, history.previous());
    }

    @Test
    void emptyHistory() {
        TurnHistory<String> history = new TurnHistory<>(2);
        assertThrows(NoSuchElementException.class, history::latest);
        assertNull(history.previous());
        assertFalse(history.iterator().hasNext());
    }

    @Test
    void iteratorIsReadOnly() {
        TurnHistory<Integer> history = new TurnHistory<>(2);
        history.record(1);
        Iterator<Integer> it = history.iterator();
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertEquals(1, history.size());
    }

    @Test
    void refusesInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new TurnHistory<Integer>(0));
        assertThrows(IllegalArgumentException.class, () -> new TurnHistory<Integer>(1).record(null));
    }
}
