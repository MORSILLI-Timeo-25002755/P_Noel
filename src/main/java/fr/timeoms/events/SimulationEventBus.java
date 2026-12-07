package fr.timeoms.events;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimulationEventBus {
    private final List<ISimulationEvent> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(ISimulationEvent listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(ISimulationEvent listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public void publish(SimulationEvent event) {
        if (event == null) {
            return;
        }
        for (var listener : listeners) {
            listener.accept(event);
        }
    }

    public void log(EventType type, String message) {
        publish(new SimulationEvent(type, message, Instant.now()));
    }
}
