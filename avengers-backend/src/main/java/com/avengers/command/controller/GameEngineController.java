package com.avengers.command.controller;

import com.avengers.command.dto.GameSessionResponse;
import com.avengers.command.dto.PlayerStateRequest;
import com.avengers.command.dto.PlayerStateResponse;
import com.avengers.command.dto.PlayerStatusResponse;
import com.avengers.command.entity.GameSession;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.exception.ResourceNotFoundException;
import com.avengers.command.repository.GameSessionRepository;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.service.GameEngineService;
import com.avengers.command.service.CombatService;
import com.avengers.command.service.InventoryService;
import com.avengers.command.service.WorldService;
import com.avengers.command.model.Room;
import com.avengers.command.service.HeroService;
import com.avengers.command.model.HeroDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.Map;
import java.util.List;@RestController
@RequestMapping("/api/game")
@Tag(name = "Game Engine", description = "Endpoints for managing game sessions and player initialization")
public class GameEngineController {

    private final GameEngineService gameEngineService;
    private final GameSessionRepository gameSessionRepository;
    private final PlayerStateRepository playerStateRepository;
    private final HeroService heroService;
    private final CombatService combatService;
    private final InventoryService inventoryService;
    private final WorldService worldService;

    public GameEngineController(GameEngineService gameEngineService, GameSessionRepository gameSessionRepository, PlayerStateRepository playerStateRepository, HeroService heroService, CombatService combatService, InventoryService inventoryService, WorldService worldService) {
        this.gameEngineService = gameEngineService;
        this.gameSessionRepository = gameSessionRepository;
        this.playerStateRepository = playerStateRepository;
        this.heroService = heroService;
        this.combatService = combatService;
        this.inventoryService = inventoryService;
        this.worldService = worldService;
    }

    @Operation(summary = "Create a new game session", description = "Initializes and returns a new game session.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Session created successfully")
    })
    @PostMapping("/create-session")
    public ResponseEntity<GameSessionResponse> createSession() {
        GameSessionResponse gameSessionResponse = gameEngineService.createSession();
        return ResponseEntity.status(HttpStatus.CREATED).body(gameSessionResponse);
    }

    @Operation(summary = "Create player state", description = "Initializes a player within a session. Stats are assigned from the hero catalog by hero name.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Player created successfully"),
            @ApiResponse(responseCode = "404", description = "Game session or hero not found", content = @Content(schema = @Schema(implementation = com.avengers.command.dto.ApiError.class)))
    })
    @PostMapping("/create-player")
    public ResponseEntity<PlayerStateResponse> createPlayerState(@RequestBody PlayerStateRequest request) {
        GameSession currentSession = gameSessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Game Session Not Found with ID: " + request.sessionId()));

        PlayerStateResponse response = gameEngineService.createPlayerState(currentSession, request.heroName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/player/{playerId}/status")
    public ResponseEntity<PlayerStatusResponse> getPlayerStatus(@PathVariable UUID playerId) {
        PlayerState player = playerStateRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + playerId));

        combatService.ensureSpawned(player);
        List<Map<String, Object>> livingEnemies = combatService.livingEnemies(player).stream()
                .map(e -> Map.<String, Object>of(
                        "name", e.getName(),
                        "templateId", e.getTemplateId(),
                        "hp", e.getCurrentHp(),
                        "maxHp", e.getMaxHp()))
                .toList();

        List<String> availableLoot = inventoryService.availableLoot(player);
        Room room = worldService.findRoom(player.getCurrentLevel(), player.getRoomId()).orElse(null);
        String roomName = room != null ? room.name() : "Unknown";
        String roomSummary = room != null ? room.summary() : "";
        Map<String, String> exits = room != null ? room.exits() : Map.of();

        return ResponseEntity.ok(new PlayerStatusResponse(
                player.getHitPoints(),
                player.getMaxHitPoints(),
                player.getEnergy(),
                player.getMaxEnergy(),
                player.getPower(),
                player.getDefense(),
                player.getAgility(),
                player.getStatus().name(),
                player.getSpecialAbilities(),
                player.getRoomId(),
                roomName,
                roomSummary,
                exits,
                livingEnemies,
                availableLoot,
                player.getInventory()
        ));
    }

    @GetMapping("/heroes")
    public ResponseEntity<java.util.Collection<HeroDefinition>> getHeroes() {
        return ResponseEntity.ok(heroService.getAllHeroes());
    }

    @GetMapping("/objectives")
    public ResponseEntity<List<String>> getObjectives(@RequestParam(defaultValue = "1") int level) {
        return ResponseEntity.ok(gameEngineService.getObjectives(level));
    }

    @GetMapping("/hero-description")
    public ResponseEntity<Map<String, String>> getHeroDescription(@RequestParam String name) {
        HeroDefinition hero = heroService.find(name)
                .orElseThrow(() -> new ResourceNotFoundException("Hero not found: " + name));
        String description = heroService.getDescription(name);
        return ResponseEntity.ok(Map.of(
                "name", hero.name(),
                "description", description,
                "special", hero.special(),
                "specialDescription", hero.specialDescription()
        ));
    }
}
