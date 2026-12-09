package fr.timeoms;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

// le modele ne doit jamais dependre de JavaFX ni ecrire dans la console, sinon plus de tests headless
class ArchitectureTest {
    private static final Path SOURCES = Path.of("src", "main", "java", "fr", "timeoms");
    private static final List<String> MODEL_PACKAGES =
            List.of("buildings", "characters", "colony", "events", "foods", "santa", "simulation", "util", "village");

    private List<String> filesContaining(String forbidden) throws IOException {
        List<String> offenders = new ArrayList<>();
        for (String pkg : MODEL_PACKAGES) {
            try (Stream<Path> files = Files.walk(SOURCES.resolve(pkg))) {
                for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                    if (Files.readString(file).contains(forbidden)) {
                        offenders.add(file.getFileName().toString());
                    }
                }
            }
        }
        return offenders;
    }

    @Test
    void modelDoesNotDependOnJavaFx() throws IOException {
        List<String> offenders = filesContaining("import javafx");
        assertTrue(offenders.isEmpty(), "Le modèle importe JavaFX : " + offenders);
    }

    @Test
    void modelDoesNotUseConsole() throws IOException {
        List<String> offenders = new ArrayList<>(filesContaining("System.out"));
        offenders.addAll(filesContaining("Scanner"));
        assertTrue(offenders.isEmpty(), "Le modèle utilise la console : " + offenders);
    }
}
