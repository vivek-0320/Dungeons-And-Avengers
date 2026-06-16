package com.avengers.command.service;

import com.avengers.command.entity.CollectedLoot;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.model.ItemDefinition;
import com.avengers.command.service.ItemService;
import com.avengers.command.model.ItemType;
import com.avengers.command.repository.CollectedLootRepository;
import com.avengers.command.repository.EnemyInstanceRepository;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.model.Room;
import com.avengers.command.service.WorldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryService {

    private static final int INVENTORY_LIMIT = 10;

    private final WorldService world;
    private final ItemService itemService;
    private final PlayerStateRepository playerRepo;
    private final CollectedLootRepository lootRepo;
    private final EnemyInstanceRepository enemyRepo;

    public InventoryService(WorldService world, ItemService itemService, PlayerStateRepository playerRepo,
                            CollectedLootRepository lootRepo, EnemyInstanceRepository enemyRepo) {
        this.world = world;
        this.itemService = itemService;
        this.playerRepo = playerRepo;
        this.lootRepo = lootRepo;
        this.enemyRepo = enemyRepo;
    }

    /** Floor items in the current room that this player has not yet collected. */
    @Transactional(readOnly = true)
    public List<String> availableLoot(PlayerState player) {
        Room room = world.findRoom(player.getCurrentLevel(), player.getRoomId()).orElse(null);
        if (room == null) return List.of();
        List<String> available = new ArrayList<>();
        for (String itemId : room.items()) {
            if (!lootRepo.existsByPlayerIdAndLevelAndRoomIdAndItemId(
                    player.getId(), player.getCurrentLevel(), player.getRoomId(), itemId)) {
                available.add(itemId);
            }
        }
        return available;
    }

    @Transactional
    public String pickUp(UUID playerId, String itemId) {
        PlayerState p = playerRepo.findById(playerId).orElse(null);
        if (p == null) return "System Result: Player not found.";
        Room room = world.findRoom(p.getCurrentLevel(), p.getRoomId()).orElse(null);
        if (room == null) return "System Result: Current room is undefined.";

        String id = itemId == null ? "" : itemId.trim().toLowerCase();
        if (!room.items().contains(id))
            return "System Result: There is no '" + itemId + "' to take here.";
        if (lootRepo.existsByPlayerIdAndLevelAndRoomIdAndItemId(p.getId(), p.getCurrentLevel(), p.getRoomId(), id))
            return "System Result: The " + itemService.displayName(id) + " has already been taken.";
        if (!roomIsClear(p))
            return "System Result: Secure the area first -- enemies are still active.";
        if (p.getInventory().size() >= INVENTORY_LIMIT)
            return "System Result: Inventory full (" + INVENTORY_LIMIT + "/" + INVENTORY_LIMIT + "). Use or drop something first.";

        p.getInventory().add(id);
        playerRepo.save(p);
        lootRepo.save(new CollectedLoot(p.getId(), p.getCurrentLevel(), p.getRoomId(), id));
        return "System Result: Picked up " + itemService.displayName(id) + ". Inventory "
                + p.getInventory().size() + "/" + INVENTORY_LIMIT + ".";
    }

    @Transactional
    public String lootRoom(UUID playerId) {
        PlayerState p = playerRepo.findById(playerId).orElse(null);
        if (p == null) return "System Result: Player not found.";
        if (!roomIsClear(p)) return "System Result: Secure the area first -- enemies are still active.";

        List<String> available = availableLoot(p);
        if (available.isEmpty()) return "System Result: Nothing here to pick up.";

        StringBuilder sb = new StringBuilder("System Result: ");
        boolean took = false;
        for (String id : available) {
            if (p.getInventory().size() >= INVENTORY_LIMIT) {
                sb.append("Inventory full; left ").append(itemService.displayName(id)).append(" behind. ");
                continue;
            }
            p.getInventory().add(id);
            lootRepo.save(new CollectedLoot(p.getId(), p.getCurrentLevel(), p.getRoomId(), id));
            sb.append("Picked up ").append(itemService.displayName(id)).append(". ");
            took = true;
        }
        if (took) playerRepo.save(p);
        sb.append("Inventory ").append(p.getInventory().size()).append("/").append(INVENTORY_LIMIT).append(".");
        return sb.toString();
    }

    @Transactional
    public String useItem(UUID playerId, String itemId) {
        PlayerState p = playerRepo.findById(playerId).orElse(null);
        if (p == null) return "System Result: Player not found.";

        String id = itemId == null ? "" : itemId.trim().toLowerCase();
        if (!p.getInventory().contains(id))
            return "System Result: " + itemService.displayName(id) + " is not in your inventory.";

        ItemDefinition def = itemService.find(id).orElse(null);
        if (def == null) return "System Result: Unknown item '" + itemId + "'.";

        if (def.type() == ItemType.QUEST)
            return "System Result: " + def.name() + " is a mission item and cannot be used.";

        if (def.type() == ItemType.WEAPON) {
            if (id.equals(p.getEquippedWeapon()))
                return "System Result: " + def.name() + " is already equipped.";
            p.setPower(p.getPower() + def.powerBonus());
            p.setEquippedWeapon(id);
            playerRepo.save(p);
            return "System Result: Equipped " + def.name() + ". Power is now " + p.getPower() + ".";
        }

        // CONSUMABLE
        int hpBefore = p.getHitPoints(), enBefore = p.getEnergy();
        p.setHitPoints(Math.min(p.getMaxHitPoints(), p.getHitPoints() + def.hpRestore()));
        p.setEnergy(Math.min(p.getMaxEnergy(), p.getEnergy() + def.energyRestore()));
        p.getInventory().remove(id);
        playerRepo.save(p);
        return "System Result: Used " + def.name() + ". HP " + hpBefore + " -> " + p.getHitPoints()
                + "/" + p.getMaxHitPoints() + ", Energy " + enBefore + " -> " + p.getEnergy()
                + "/" + p.getMaxEnergy() + ".";
    }

    private boolean roomIsClear(PlayerState p) {
        return enemyRepo.findByPlayerIdAndLevelAndRoomIdAndDefeatedFalse(
                p.getId(), p.getCurrentLevel(), p.getRoomId()).isEmpty();
    }
}
