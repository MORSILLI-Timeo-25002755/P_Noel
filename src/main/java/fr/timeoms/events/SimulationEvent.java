package fr.timeoms.events;

import java.time.Instant;

public record SimulationEvent(EventType type, String message, Instant timestamp) {}