package com.avengers.command.controller;

import com.avengers.command.model.CombatOutcome;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.exception.ResourceNotFoundException;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.service.CombatService;
import com.avengers.command.service.InventoryService;
import com.avengers.command.service.MovementService;
import com.avengers.command.model.MoveOutcome;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// Deterministic test surface: exercise movement, combat, specials, and inventory WITHOUT the LLM.
// Remove or secure before production.
@RestController
@RequestMapping("/api/dev")
@Tag(name = "Dev / Test", description = "LLM-free endpoints for verifying the deterministic engine")
public class DevPlayController {

    private final MovementService movementService;
    private final CombatService combatService;
    private final InventoryService inventoryService;
    private final PlayerStateRepository playerRepo;

    public DevPlayController(MovementService movementService, CombatService combatService,
                             InventoryService inventoryService, PlayerStateRepository playerRepo) {
        this.movementService = movementService;
        this.combatService = combatService;
        this.inventoryService = inventoryService;
        this.playerRepo = playerRepo;
    }

    @Operation(summary = "Move the player (no LLM)")
    @PostMapping("/{playerId}/move")
    public ResponseEntity<MoveOutcome> move(@PathVariable UUID playerId, @RequestParam String direction) {
        return ResponseEntity.ok(movementService.move(playerId, direction));
    }

    @Operation(summary = "Resolve a combat round (no LLM)")
    @PostMapping("/{playerId}/attack")
    public ResponseEntity<CombatOutcome> attack(@PathVariable UUID playerId, @RequestParam(required = false) String target) {
        return ResponseEntity.ok(combatService.attack(playerId, target));
    }

    @Operation(summary = "Use the hero's special ability (no LLM)")
    @PostMapping("/{playerId}/special")
    public ResponseEntity<CombatOutcome> special(@PathVariable UUID playerId) {
        return ResponseEntity.ok(combatService.useSpecial(playerId));
    }

    @Operation(summary = "Pick up all available loot in the room")
    @PostMapping("/{playerId}/loot")
    public ResponseEntity<String> loot(@PathVariable UUID playerId) {
        return ResponseEntity.ok(inventoryService.lootRoom(playerId));
    }

    @Operation(summary = "Pick up a single item by id")
    @PostMapping("/{playerId}/pickup")
    public ResponseEntity<String> pickup(@PathVariable UUID playerId, @RequestParam String item) {
        return ResponseEntity.ok(inventoryService.pickUp(playerId, item));
    }

    @Operation(summary = "Use or equip an item by id")
    @PostMapping("/{playerId}/use")
    public ResponseEntity<String> use(@PathVariable UUID playerId, @RequestParam String item) {
        return ResponseEntity.ok(inventoryService.useItem(playerId, item));
    }

    @Operation(summary = "List living enemies in the player's room")
    @GetMapping("/{playerId}/enemies")
    public ResponseEntity<List<Map<String, Object>>> enemies(@PathVariable UUID playerId) {
        PlayerState player = playerRepo.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + playerId));
        combatService.ensureSpawned(player);
        List<Map<String, Object>> living = combatService.livingEnemies(player).stream()
                .map(e -> Map.<String, Object>of(
                        "name", e.getName(),
                        "templateId", e.getTemplateId(),
                        "hp", e.getCurrentHp(),
                        "maxHp", e.getMaxHp()))
                .toList();
        return ResponseEntity.ok(living);
    }

    @Operation(summary = "Show the player's current state (HP, energy, inventory, status)")
    @GetMapping("/{playerId}/state")
    public ResponseEntity<Map<String, Object>> state(@PathVariable UUID playerId) {
        PlayerState p = playerRepo.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + playerId));
        return ResponseEntity.ok(Map.of(
                "hero", p.getHeroName(),
                "hp", p.getHitPoints(),
                "maxHp", p.getMaxHitPoints(),
                "energy", p.getEnergy(),
                "power", p.getPower(),
                "room", p.getRoomId(),
                "status", p.getStatus().name(),
                "inventory", p.getInventory()));
    }
}
