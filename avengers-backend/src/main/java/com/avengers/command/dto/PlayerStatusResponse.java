package com.avengers.command.dto;

import java.util.List;
import java.util.Map;

public record PlayerStatusResponse(
        int hp,
        int maxHp,
        int energy,
        int maxEnergy,
        int power,
        int defense,
        int agility,
        String status,
        String specialAbilities,
        String roomId,
        String roomName,
        String roomSummary,
        Map<String, String> exits,
        List<Map<String, Object>> enemies,
        List<String> availableLoot,
        List<String> inventory
) {
}
