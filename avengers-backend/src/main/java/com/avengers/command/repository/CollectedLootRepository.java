package com.avengers.command.repository;

import com.avengers.command.entity.CollectedLoot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CollectedLootRepository extends JpaRepository<CollectedLoot, UUID> {

    boolean existsByPlayerIdAndLevelAndRoomIdAndItemId(UUID playerId, int level, String roomId, String itemId);

    List<CollectedLoot> findByPlayerIdAndLevelAndRoomId(UUID playerId, int level, String roomId);
}
