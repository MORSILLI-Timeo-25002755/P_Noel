package fr.timeoms.Events;

import java.time.Instant;

public record SimulationEvent(EventType type, String message, Instant timestamp) {}