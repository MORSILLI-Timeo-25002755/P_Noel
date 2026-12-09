package fr.timeoms.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JournalExporterTest {
    private final List<SimulationEvent> events = List.of(
            new SimulationEvent(EventType.NEW_TURN, "Tour 1", Instant.now()),
            new SimulationEvent(EventType.WARNING, "Atelier sale", Instant.now()),
            new SimulationEvent(EventType.NEW_TURN, "Tour 2", Instant.now()));

    @Test
    void countsEventsByType() {
        Map<EventType, Integer> counts = JournalExporter.countByType(events);
        assertEquals(2, counts.get(EventType.NEW_TURN));
        assertEquals(1, counts.get(EventType.WARNING));
    }

    @Test
    void writesSummaryThenEveryEvent(@TempDir Path dir) throws IOException {
        Path file = JournalExporter.export(events, dir.resolve("journal.txt"));
        List<String> lines = Files.readAllLines(file);
        assertTrue(lines.get(0).contains("3 événements"));
        assertTrue(lines.stream().anyMatch(line -> line.endsWith("Atelier sale")));
    }

    @Test
    void missingFolderGivesAnIOException(@TempDir Path dir) {
        Path target = dir.resolve("absent").resolve("journal.txt");
        assertThrows(IOException.class, () -> JournalExporter.export(events, target));
    }
}
