package com.avengers.command.service;

import com.avengers.command.entity.EnemyInstance;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.model.MoveOutcome;
import com.avengers.command.model.MoveStatus;
import com.avengers.command.model.Room;
import com.avengers.command.model.WorldLevel;
import com.avengers.command.service.WorldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MovementService {

    private final WorldService world;
    private final PlayerStateRepository playerRepo;
    private final CombatService combatService;

    public MovementService(WorldService world, PlayerStateRepository playerRepo, CombatService combatService) {
        this.world = world;
        this.playerRepo = playerRepo;
        this.combatService = combatService;
    }

    @Transactional
    public MoveOutcome move(UUID playerId, String rawDirection) {
        PlayerState player = playerRepo.findById(playerId).orElse(null);
        if (player == null) {
            return new MoveOutcome(MoveStatus.ERROR, null, null, 0, "System Result: Player not found.");
        }

        String dir = normalize(rawDirection);
        int level = player.getCurrentLevel();
        String fromRoom = player.getRoomId();

        Room current = world.findRoom(level, fromRoom).orElse(null);
        if (current == null) {
            return new MoveOutcome(MoveStatus.ERROR, fromRoom, fromRoom, level,
                    "System Result: Current room '" + fromRoom + "' is not defined in level " + level + ".");
        }

        if (!current.exits().containsKey(dir)) {
            return new MoveOutcome(MoveStatus.BLOCKED, fromRoom, fromRoom, level,
                    "System Result: There is no exit to the " + dir + ". Available exits: "
                            + current.exits().keySet() + ".");
        }

        if (current.lockedExits().containsKey(dir)) {
            String required = current.lockedExits().get(dir);
            if (!player.getInventory().contains(required)) {
                return new MoveOutcome(MoveStatus.LOCKED, fromRoom, fromRoom, level,
                        "System Result: The " + dir + " exit is locked. It requires '" + required
                                + "', which the player does not have.");
            }
        }

        String targetId = current.exits().get(dir);
        Room target = world.findRoom(level, targetId).orElse(null);
        if (target == null) {
            return new MoveOutcome(MoveStatus.ERROR, fromRoom, fromRoom, level,
                    "System Result: Destination room '" + targetId + "' is missing from the world data.");
        }

        player.setRoomId(targetId);

        if (target.levelExit()) {
            if (world.hasNextLevel(level)) {
                int nextLevel = level + 1;
                String nextEntry = world.entryRoomOf(nextLevel);
                player.setCurrentLevel(nextLevel);
                player.setRoomId(nextEntry);
                playerRepo.save(player);
                combatService.ensureSpawned(player);

                WorldLevel lvl = world.getLevel(nextLevel);
                Room entryRoom = world.findRoom(nextLevel, nextEntry).orElse(null);
                String desc = entryRoom == null ? "" : " " + entryRoom.name() + ": " + entryRoom.summary();
                return new MoveOutcome(MoveStatus.LEVEL_UP, fromRoom, nextEntry, nextLevel,
                        "System Result: Objective cleared. Advancing to Level " + nextLevel
                                + (lvl != null ? " (" + lvl.name() + ")" : "") + "." + desc + threats(player));
            }
            playerRepo.save(player);
            return new MoveOutcome(MoveStatus.VICTORY, fromRoom, targetId, level,
                    "System Result: Final objective reached. The player has completed the game.");
        }

        playerRepo.save(player);
        combatService.ensureSpawned(player);
        return new MoveOutcome(MoveStatus.MOVED, fromRoom, targetId, level,
                "System Result: Moved " + dir + " into " + target.name() + ". " + target.summary() + threats(player));
    }

    private String threats(PlayerState player) {
        List<EnemyInstance> living = combatService.livingEnemies(player);
        if (living.isEmpty()) return "";
        return " Threats: " + living.stream().map(EnemyInstance::getName).collect(Collectors.joining(", ")) + ".";
    }

    private String normalize(String d) {
        if (d == null) return "";
        String s = d.trim().toLowerCase();
        return switch (s) {
            case "n" -> "north";
            case "s" -> "south";
            case "e" -> "east";
            case "w" -> "west";
            case "u" -> "up";
            case "d" -> "down";
            default -> s;
        };
    }
}
