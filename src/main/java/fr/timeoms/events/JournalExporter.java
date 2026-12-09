package fr.timeoms.events;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Écrit le journal de la partie dans un fichier texte : un bilan par type d'événement puis tous les événements.
 * Ne touche pas à JavaFX, le contrôleur l'appelle depuis un thread à part pour ne pas figer la fenêtre.
 */
public final class JournalExporter {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private JournalExporter() {
    }

    /**
     * Compte les événements de chaque type, dans l'ordre de l'enum.
     *
     * @param events événements de la partie
     * @return nombre d'événements par type (les types absents ne sont pas dans la map)
     */
    public static Map<EventType, Integer> countByType(List<SimulationEvent> events) {
        Map<EventType, Integer> counts = new EnumMap<>(EventType.class);
        for (SimulationEvent event : events) {
            counts.merge(event.type(), 1, Integer::sum);
        }
        return counts;
    }

    /**
     * @param events événements à écrire (copie faite par l'appelant)
     * @param target fichier de sortie, écrasé s'il existe
     * @return le fichier écrit
     * @throws IOException si le fichier ne peut pas être écrit (dossier absent, droits...)
     */
    public static Path export(List<SimulationEvent> events, Path target) throws IOException {
        if (events == null || target == null) {
            throw new IllegalArgumentException("Événements et fichier obligatoires");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            writer.write("Journal du village du Père Noël - " + events.size() + " événements");
            writer.newLine();
            for (Map.Entry<EventType, Integer> entry : countByType(events).entrySet()) {
                writer.write("  " + entry.getKey().getDisplayName() + " : " + entry.getValue());
                writer.newLine();
            }
            writer.newLine();
            for (SimulationEvent event : events) {
                writer.write("[" + TIME_FORMATTER.format(event.timestamp()) + "] "
                        + event.type().getDisplayName() + " : " + event.message());
                writer.newLine();
            }
        }
        return target;
    }
}
