package com.avengers.command.repository;

import com.avengers.command.entity.EnemyInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnemyInstanceRepository extends JpaRepository<EnemyInstance, UUID> {

    boolean existsByPlayerIdAndLevelAndRoomId(UUID playerId, int level, String roomId);

    List<EnemyInstance> findByPlayerIdAndLevelAndRoomIdAndDefeatedFalse(UUID playerId, int level, String roomId);
}
