package com.avengers.command.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class EnemyInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private PlayerState player;

    private int level;
    private String roomId;
    private String templateId;
    private String name;
    private int currentHp;
    private int maxHp;
    private int power;
    private int defense;
    private boolean defeated;

    // ---- 3b status ----
    private int stunnedTurns;
    private int poisonedTurns;
    private String onHitStatus;
    private int onHitThreshold;

    // ---- 3c boss kit + loot ----
    private String dropItem;
    private int enrageBelowHp;
    private int enragedPower;
    private int enragedAttacks = 1;
    private int blastThreshold;
    private int blastDamage;
    private boolean stealthVulnerable;

    public EnemyInstance() {}

    public EnemyInstance(PlayerState player, int level, String roomId, String templateId,
                         String name, int hp, int power, int defense,
                         String onHitStatus, int onHitThreshold) {
        this.player = player;
        this.level = level;
        this.roomId = roomId;
        this.templateId = templateId;
        this.name = name;
        this.currentHp = hp;
        this.maxHp = hp;
        this.power = power;
        this.defense = defense;
        this.defeated = false;
        this.onHitStatus = onHitStatus;
        this.onHitThreshold = onHitThreshold;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        else if (!(o instanceof EnemyInstance)) return false;
        return id != null && id.equals(((EnemyInstance) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
