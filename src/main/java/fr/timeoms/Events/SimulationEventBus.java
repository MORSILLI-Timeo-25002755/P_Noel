package fr.timeoms.Events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimulationEventBus {
    private final List<ISimulationEvent> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(ISimulationEvent listener) {
        listeners.add(listener);
    }

    public void unsubscribe(ISimulationEvent listener) {
        listeners.remove(listener);
    }

    public void publish(SimulationEvent event) {
        for (var listener : listeners) {
            listener.accept(event);
        }
    }
}
