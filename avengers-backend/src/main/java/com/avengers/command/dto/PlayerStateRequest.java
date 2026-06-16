package com.avengers.command.dto;

import java.util.UUID;

public record PlayerStateRequest(UUID sessionId, String heroName) {}
