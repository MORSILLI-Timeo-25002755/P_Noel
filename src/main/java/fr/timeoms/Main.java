package fr.timeoms;

import fr.timeoms.events.EventType;
import fr.timeoms.events.ISimulationEvent;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import java.time.Instant;

public class Main {
    static void main() {
        SimulationEventBus simulationEventBus = new SimulationEventBus();

        simulationEventBus.subscribe(new ISimulationEvent() {
            @Override
            public void accept(SimulationEvent event) {
                System.out.println(
                        "[" + event.timestamp() + "] "
                                + event.type() + " : "
                                + event.message());
            }
        });
        simulationEventBus.publish(new SimulationEvent(EventType.SIMULATION_STARTED, "Starting...", Instant.now()));
    }
}
