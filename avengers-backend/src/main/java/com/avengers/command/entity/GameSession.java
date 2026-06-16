package com.avengers.command.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public GameSession() {}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        else if (!(o instanceof GameSession)) return false;
        return id != null && id.equals(((GameSession) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
