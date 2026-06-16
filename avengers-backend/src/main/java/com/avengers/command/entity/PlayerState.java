package com.avengers.command.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
public class PlayerState {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session")
    private GameSession session;

    private String heroName;

    private String roomId;

    private int currentLevel;

    private int hitPoints;

    private int maxHitPoints;

    private int energy;

    private int maxEnergy;

    private int power;

    private int defense;

    private int agility;

    private String specialAbilities;

    // ---- 3b combat state ----
    private int stunnedTurns;
    private int poisonedTurns;
    private int empoweredTurns;
    private int specialCooldownTurns;

    // ---- 3c state ----
    private boolean usedStealth;       // unlocks stealth-vulnerable enemy weaknesses
    private String equippedWeapon;     // item id of the equipped weapon (bonus applied once)

    @Enumerated(EnumType.STRING)
    private PlayerStatus status = PlayerStatus.ALIVE;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "player_inventory", joinColumns = @JoinColumn(name = "player_id"))
    @Column(name = "item")
    private List<String> inventory = new ArrayList<>();

    public PlayerState() {}

    public PlayerState(GameSession session, String heroName, String roomId, int currentLevel,
                       int hitPoints, int power, int defense, int agility, String specialAbilities) {
        this.session = session;
        this.heroName = heroName;
        this.roomId = roomId;
        this.currentLevel = currentLevel;
        this.hitPoints = hitPoints;
        this.maxHitPoints = hitPoints;
        this.power = power;
        this.defense = defense;
        this.agility = agility;
        this.specialAbilities = specialAbilities;
        this.status = PlayerStatus.ALIVE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        else if (!(o instanceof PlayerState)) return false;
        return id != null && id.equals(((PlayerState) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
