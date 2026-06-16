package com.avengers.command.model;

// message is the human-readable line handed to the narrator.
public record MoveOutcome(MoveStatus status, String fromRoom, String toRoom, int level, String message) {}
