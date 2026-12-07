package fr.timeoms.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class SimulationEventBusTest {

    @Test
    void subscribeLogAndUnsubscribeWorkAsExpected() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> received = new ArrayList<>();
        ISimulationEvent listener = received::add;

        bus.subscribe(listener);
        bus.log(EventType.INFO, "Premier événement");

        assertEquals(1, received.size());
        assertEquals(EventType.INFO, received.getFirst().type());
        assertEquals("Premier événement", received.getFirst().message());
        assertNotNull(received.getFirst().timestamp());

        bus.unsubscribe(listener);
        bus.log(EventType.WARNING, "Ignoré");
        assertEquals(1, received.size());
    }

    @Test
    void nullListenerAndNullEventAreSafelyIgnored() {
        SimulationEventBus bus = new SimulationEventBus();
        bus.subscribe(null);
        bus.unsubscribe(null);
        bus.publish(null);
    }
}
