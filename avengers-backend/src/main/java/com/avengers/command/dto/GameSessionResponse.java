package com.avengers.command.dto;

import java.util.UUID;

public record GameSessionResponse(UUID sessionId,String roomId, int currentLevel) {
}

