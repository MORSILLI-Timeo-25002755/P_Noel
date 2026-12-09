package fr.timeoms.events;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Bus d'événements : les écouteurs s'abonnent et reçoivent tout ce qui est publié (journal du village). */
public class SimulationEventBus {
    private final List<ISimulationEvent> listeners = new CopyOnWriteArrayList<>();

    /**
     * Abonne un écouteur.
     *
     * @param listener écouteur à ajouter, ignoré si {@code null}
     */
    public void subscribe(ISimulationEvent listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Désabonne un écouteur.
     *
     * @param listener écouteur à retirer, ignoré si {@code null}
     */
    public void unsubscribe(ISimulationEvent listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    /**
     * Envoie un événement à tous les écouteurs.
     *
     * @param event événement à publier, ignoré si {@code null}
     */
    public void publish(SimulationEvent event) {
        if (event == null) {
            return;
        }
        for (var listener : listeners) {
            listener.accept(event);
        }
    }

    /**
     * Crée et publie un événement horodaté à l'instant présent.
     *
     * @param type type de l'événement
     * @param message texte du journal
     */
    public void log(EventType type, String message) {
        publish(new SimulationEvent(type, message, Instant.now()));
    }
}
