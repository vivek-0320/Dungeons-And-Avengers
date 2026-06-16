package com.avengers.command.dto;

import java.util.List;
import java.util.UUID;

public record PlayerStateResponse(UUID playerId, String heroName, int hp, List<String> inventory) {
}

