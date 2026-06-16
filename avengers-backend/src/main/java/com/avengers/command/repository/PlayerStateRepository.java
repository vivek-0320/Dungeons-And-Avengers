package com.avengers.command.repository;

import com.avengers.command.entity.PlayerState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PlayerStateRepository extends JpaRepository<PlayerState, UUID> {
}

