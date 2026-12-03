package fr.timeoms;

import fr.timeoms.Events.EventType;
import fr.timeoms.Events.ISimulationEvent;
import fr.timeoms.Events.SimulationEvent;
import fr.timeoms.Events.SimulationEventBus;
import java.time.Instant;

public class Main {
    static void main() {
        SimulationEventBus simulationEventBus = new SimulationEventBus();

        ISimulationEvent event = new ISimulationEvent() {
            @Override
            public void accept(SimulationEvent event) {
                System.out.println(
                        "[" + event.timestamp() + "] "
                                + event.type() + " : "
                                + event.message());
            }
        };

        simulationEventBus.subscribe(event);
        simulationEventBus.publish(new SimulationEvent(EventType.SIMULATION_STARTED, "Starting...", Instant.now()));
    }
}
