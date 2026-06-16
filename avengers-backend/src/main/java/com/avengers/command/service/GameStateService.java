package com.avengers.command.service;

import com.avengers.command.model.CombatOutcome;
import com.avengers.command.entity.EnemyInstance;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.model.MoveOutcome;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GameStateService {

    private final PlayerStateRepository playerRepo;
    private final MovementService movementService;
    private final CombatService combatService;
    private final InventoryService inventoryService;

    public GameStateService(PlayerStateRepository playerRepo, MovementService movementService,
                            CombatService combatService, InventoryService inventoryService) {
        this.playerRepo = playerRepo;
        this.movementService = movementService;
        this.combatService = combatService;
        this.inventoryService = inventoryService;
    }

    @Tool(description = "Resolves one round of combat: the player attacks the named enemy, then every surviving enemy attacks back. The system rolls all dice, applies stats and status effects, and computes all damage. Pass the enemy name, or leave target empty to hit the nearest one. Use this for any attack the player attempts.")
    public String performAttack(String playerId, String target) {
        CombatOutcome outcome = combatService.attack(UUID.fromString(playerId), target);
        return outcome.message();
    }

    @Tool(description = "Uses the hero's signature special ability (Iron Man = SCAN, Thor = LIGHTNING STRIKE, Black Widow = STEALTH). The system enforces energy cost and cooldown, applies the effect, and runs the enemy turn unless the ability skips it. Call this when the player invokes their special power.")
    public String useSpecial(String playerId) {
        CombatOutcome outcome = combatService.useSpecial(UUID.fromString(playerId));
        return outcome.message();
    }

    @Tool(description = "Lists the living enemies in the player's current room with their current HP. Call this before narrating threats or choosing an attack target.")
    public String getEnemiesInRoom(String playerId) {
        PlayerState player = playerRepo.findById(UUID.fromString(playerId)).orElse(null);
        if (player == null) return "Error: Player not found.";

        combatService.ensureSpawned(player);

        List<EnemyInstance> living = combatService.livingEnemies(player);
        if (living.isEmpty()) return "System Result: No living enemies in this room.";
        StringBuilder sb = new StringBuilder("System Result: Enemies present -- ");
        for (int i = 0; i < living.size(); i++) {
            EnemyInstance e = living.get(i);
            if (i > 0) sb.append(", ");
            sb.append(e.getName()).append(" (").append(e.getCurrentHp()).append("/").append(e.getMaxHp()).append(" HP)");
        }
        return sb.toString();
    }

    @Tool(description = "Lists the items lying in the player's current room that have not been picked up yet. Items can only be taken once the room is clear of enemies.")
    public String lookForLoot(String playerId) {
        PlayerState player = playerRepo.findById(UUID.fromString(playerId)).orElse(null);
        if (player == null) return "Error: Player not found.";
        List<String> available = inventoryService.availableLoot(player);
        if (available.isEmpty()) return "System Result: No loose items here.";
        return "System Result: Items here -- " + String.join(", ", available) + ".";
    }

    @Tool(description = "Picks up a specific floor item by id (e.g. keycard, health_pack). Only works when the room is clear and there is space (10-slot limit). Use when the player takes a single item.")
    public String pickUpItem(String playerId, String itemId) {
        return inventoryService.pickUp(UUID.fromString(playerId), itemId);
    }

    @Tool(description = "Picks up every available floor item in the current room at once, respecting the 10-slot limit. Only works when the room is clear of enemies.")
    public String lootRoom(String playerId) {
        return inventoryService.lootRoom(UUID.fromString(playerId));
    }

    @Tool(description = "Uses or equips an item from the inventory by id. Consumables (health_pack, energy_pack, asgardian_mead) restore HP/energy and are consumed; weapons (chitauri_weapon) are equipped for a stat bonus; quest items cannot be used. Use when the player consumes or equips something.")
    public String useItem(String playerId, String itemId) {
        return inventoryService.useItem(UUID.fromString(playerId), itemId);
    }

    @Tool(description = "Moves the player one step in a compass direction (north, south, east, west). The system validates the doorway, enforces locked doors, and handles level transitions. Do not invent room names; just pass the direction.")
    public String move(String playerId, String direction) {
        MoveOutcome outcome = movementService.move(UUID.fromString(playerId), direction);
        return outcome.message();
    }
}
