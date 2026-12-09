package fr.timeoms.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import fr.timeoms.events.JournalExporter;
import fr.timeoms.events.SimulationEvent;
import javafx.concurrent.Task;

/**
 * Export du journal en tâche de fond : l'écriture disque se fait hors du thread JavaFX,
 * la fenêtre reste utilisable même avec un long journal.
 */
public class JournalExportTask extends Task<Path> {
    private final List<SimulationEvent> events;
    private final Path target;

    /**
     * @param events copie du journal faite sur le thread JavaFX (la liste affichée ne doit pas bouger pendant l'écriture)
     * @param target fichier de sortie
     */
    public JournalExportTask(List<SimulationEvent> events, Path target) {
        this.events = List.copyOf(events);
        this.target = target;
    }

    /**
     * Écrit le journal dans le fichier.
     *
     * @return le chemin du fichier écrit
     * @throws IOException si l'écriture échoue
     */
    @Override
    protected Path call() throws IOException {
        updateMessage("Export de " + events.size() + " événements...");
        return JournalExporter.export(events, target);
    }

    // thread daemon : il ne bloque pas la fermeture de l'appli si l'export traine
    /**
     * Lance l'export dans un thread séparé.
     *
     * @return le thread lancé
     */
    public Thread startInBackground() {
        Thread thread = new Thread(this, "export-journal");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }
}
