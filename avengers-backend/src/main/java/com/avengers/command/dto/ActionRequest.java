package com.avengers.command.dto;

import java.util.UUID;

public record ActionRequest(UUID playerId, String action) {}


