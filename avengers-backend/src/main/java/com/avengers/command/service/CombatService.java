package com.avengers.command.service;

import com.avengers.command.model.CombatOutcome;
import com.avengers.command.model.StatusEffect;
import com.avengers.command.ability.AbilityContext;
import com.avengers.command.ability.SpecialAbility;
import com.avengers.command.entity.EnemyInstance;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.entity.PlayerStatus;
import com.avengers.command.model.HeroDefinition;
import com.avengers.command.service.HeroService;
import com.avengers.command.repository.EnemyInstanceRepository;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.model.Room;
import com.avengers.command.model.RoomEnemy;
import com.avengers.command.model.WorldLevel;
import com.avengers.command.service.WorldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CombatService {

    private static final int POISON_TICK = 5;
    private static final int POISON_DURATION = 3;
    private static final int EMPOWER_BONUS = 3;
    private static final int STUN_DURATION = 1;
    private static final int STEALTH_WEAKNESS_BONUS = 2;

    private final WorldService world;
    private final DiceService dice;
    private final HeroService heroService;
    private final EnemyInstanceRepository enemyRepo;
    private final PlayerStateRepository playerRepo;
    private final Map<String, SpecialAbility> abilities;

    public CombatService(WorldService world, DiceService dice, HeroService heroService,
                         EnemyInstanceRepository enemyRepo, PlayerStateRepository playerRepo,
                         List<SpecialAbility> abilityBeans) {
        this.world = world;
        this.dice = dice;
        this.heroService = heroService;
        this.enemyRepo = enemyRepo;
        this.playerRepo = playerRepo;
        this.abilities = abilityBeans.stream()
                .collect(Collectors.toMap(a -> a.key().toUpperCase(), Function.identity()));
    }

    @Transactional
    public void ensureSpawned(PlayerState player) {
        int level = player.getCurrentLevel();
        String roomId = player.getRoomId();
        if (enemyRepo.existsByPlayerIdAndLevelAndRoomId(player.getId(), level, roomId)) return;

        Room room = world.findRoom(level, roomId).orElse(null);
        if (room == null) return;

        for (RoomEnemy t : room.enemies()) {
            EnemyInstance e = new EnemyInstance(player, level, roomId, t.id(), t.name(),
                    t.hp(), t.power(), t.defense(), t.onHitStatus(), t.onHitThreshold());
            e.setDropItem(t.dropItem());
            e.setEnrageBelowHp(t.enrageBelowHp());
            e.setEnragedPower(t.enragedPower());
            e.setEnragedAttacks(t.enragedAttacks());
            e.setBlastThreshold(t.blastThreshold());
            e.setBlastDamage(t.blastDamage());
            e.setStealthVulnerable(t.stealthVulnerable());
            enemyRepo.save(e);
        }
    }

    @Transactional(readOnly = true)
    public List<EnemyInstance> livingEnemies(PlayerState player) {
        return enemyRepo.findByPlayerIdAndLevelAndRoomIdAndDefeatedFalse(
                player.getId(), player.getCurrentLevel(), player.getRoomId());
    }

    // ===== NORMAL ATTACK =====
    @Transactional
    public CombatOutcome attack(UUID playerId, String targetText) {
        PlayerState p = playerRepo.findById(playerId).orElse(null);
        if (p == null) return new CombatOutcome(false, "System Result: Player not found.", 0, false, false, false);
        if (isDown(p)) return downOutcome(p);

        ensureSpawned(p);
        List<EnemyInstance> living = livingEnemies(p);
        if (living.isEmpty())
            return new CombatOutcome(false, "System Result: There are no enemies here to attack.", p.getHitPoints(), false, true, false);

        StringBuilder sb = new StringBuilder("System Result:\n");

        TurnStart ts = beginPlayerTurn(p, sb);
        if (ts == TurnStart.DEAD) { playerRepo.save(p); return new CombatOutcome(true, sb.toString(), 0, true, false, false); }
        if (ts == TurnStart.CAN_ACT) {
            EnemyInstance target = pickTarget(living, targetText);
            resolveNormalAttack(p, target, sb);
        }
        endPlayerTurn(p);

        return finishRound(p, sb, false);
    }

    // ===== SPECIAL ABILITY (Strategy dispatch) =====
    @Transactional
    public CombatOutcome useSpecial(UUID playerId) {
        PlayerState p = playerRepo.findById(playerId).orElse(null);
        if (p == null) return new CombatOutcome(false, "System Result: Player not found.", 0, false, false, false);
        if (isDown(p)) return downOutcome(p);

        HeroDefinition hero = heroService.find(p.getHeroName()).orElse(null);
        if (hero == null || hero.special() == null || hero.special().isBlank())
            return new CombatOutcome(false, "System Result: This hero has no special ability.", p.getHitPoints(), false, false, false);

        // Resolve the ability bean BEFORE spending anything, so an unknown special never burns energy.
        SpecialAbility ability = abilities.get(hero.special().toUpperCase());
        if (ability == null)
            return new CombatOutcome(false, "System Result: " + hero.special() + " is not implemented.", p.getHitPoints(), false, false, false);

        ensureSpawned(p);

        if (p.getSpecialCooldownTurns() > 0)
            return new CombatOutcome(false, "System Result: " + hero.special() + " is recharging ("
                    + p.getSpecialCooldownTurns() + " turn(s) left).", p.getHitPoints(), false, false, false);
        if (p.getEnergy() < hero.specialCost())
            return new CombatOutcome(false, "System Result: Not enough energy for " + hero.special()
                    + " (need " + hero.specialCost() + ", have " + p.getEnergy() + ").", p.getHitPoints(), false, false, false);

        StringBuilder sb = new StringBuilder("System Result:\n");

        TurnStart ts = beginPlayerTurn(p, sb);
        if (ts == TurnStart.DEAD) { playerRepo.save(p); return new CombatOutcome(true, sb.toString(), 0, true, false, false); }
        if (ts == TurnStart.STUNNED) {
            endPlayerTurn(p);
            return finishRound(p, sb, false);
        }

        p.setEnergy(p.getEnergy() - hero.specialCost());
        boolean skipEnemyTurn = ability.execute(buildContext(p, hero, sb));

        endPlayerTurn(p);
        p.setSpecialCooldownTurns(hero.specialCooldown());

        return finishRound(p, sb, skipEnemyTurn);
    }

    // The narrow engine slice handed to abilities. Closes over the current player and narration buffer.
    private AbilityContext buildContext(PlayerState p, HeroDefinition hero, StringBuilder sb) {
        return new AbilityContext() {
            @Override public PlayerState player() { return p; }
            @Override public HeroDefinition hero() { return hero; }
            @Override public List<EnemyInstance> livingEnemies() { return CombatService.this.livingEnemies(p); }
            @Override public List<String> roomItems() {
                Room room = world.findRoom(p.getCurrentLevel(), p.getRoomId()).orElse(null);
                return room == null ? List.of() : room.items();
            }
            @Override public int rollD20() { return dice.roll(20); }
            @Override public int toHitScore(EnemyInstance target, int roll) { return playerToHit(p, target, roll); }
            @Override public int hitThreshold(EnemyInstance target) { return enemyHitThreshold(p, target); }
            @Override public int standardDamage(int roll) { return playerDamage(p, roll); }
            @Override public void damageEnemy(EnemyInstance target, int amount) { applyDamageToEnemy(p, target, amount, sb); }
            @Override public void log(String text) { sb.append(text); }
        };
    }

    // ===== round plumbing =====

    private CombatOutcome finishRound(PlayerState p, StringBuilder sb, boolean skipEnemyTurn) {
        if (livingEnemies(p).isEmpty()) {
            sb.append("\nThe room is clear.");
            playerRepo.save(p);
            return new CombatOutcome(true, sb.toString(), p.getHitPoints(), false, true, p.getStatus() == PlayerStatus.WON);
        }
        if (skipEnemyTurn) {
            playerRepo.save(p);
            return new CombatOutcome(true, sb.toString(), p.getHitPoints(), false, false, p.getStatus() == PlayerStatus.WON);
        }
        boolean dead = runEnemyTurn(p, sb);
        playerRepo.save(p);
        if (dead) return new CombatOutcome(true, sb.toString(), 0, true, false, false);
        boolean cleared = livingEnemies(p).isEmpty();
        return new CombatOutcome(true, sb.toString(), p.getHitPoints(), false, cleared, p.getStatus() == PlayerStatus.WON);
    }

    private enum TurnStart { DEAD, STUNNED, CAN_ACT }

    private TurnStart beginPlayerTurn(PlayerState p, StringBuilder sb) {
        if (p.getPoisonedTurns() > 0) {
            p.setHitPoints(Math.max(0, p.getHitPoints() - POISON_TICK));
            p.setPoisonedTurns(p.getPoisonedTurns() - 1);
            sb.append("Chitauri toxin burns: -").append(POISON_TICK).append(" HP. You are at ")
                    .append(p.getHitPoints()).append("/").append(p.getMaxHitPoints()).append(" HP.\n");
            if (p.getHitPoints() <= 0) {
                p.setStatus(PlayerStatus.DEAD);
                sb.append("The poison takes you. GAME OVER.");
                return TurnStart.DEAD;
            }
        }
        if (p.getStunnedTurns() > 0) {
            p.setStunnedTurns(p.getStunnedTurns() - 1);
            sb.append("You are dazed and lose your turn.");
            return TurnStart.STUNNED;
        }
        return TurnStart.CAN_ACT;
    }

    private void endPlayerTurn(PlayerState p) {
        if (p.getEmpoweredTurns() > 0) p.setEmpoweredTurns(p.getEmpoweredTurns() - 1);
        if (p.getSpecialCooldownTurns() > 0) p.setSpecialCooldownTurns(p.getSpecialCooldownTurns() - 1);
    }

    private void resolveNormalAttack(PlayerState p, EnemyInstance target, StringBuilder sb) {
        HeroDefinition hero = heroService.find(p.getHeroName()).orElse(null);
        int roll = dice.roll(20);
        boolean critFail = roll == 1, crit = roll == 20;
        int score = playerToHit(p, target, roll);
        int threshold = enemyHitThreshold(p, target);
        boolean hit = !critFail && (crit || score > threshold);

        if (critFail) {
            p.setStunnedTurns(STUN_DURATION);
            sb.append("You attack ").append(target.getName())
                    .append(". Roll d20 = 1 -> CRITICAL MISS. You stumble and lose your next turn.");
            return;
        }
        if (!hit) {
            sb.append("You attack ").append(target.getName())
                    .append(". Roll d20 = ").append(roll).append(" total ").append(score)
                    .append(" vs Defense ").append(threshold).append(" -> MISS.");
            return;
        }

        int dmg = playerDamage(p, roll);
        if (crit) dmg *= 2;
        int after = Math.max(0, target.getCurrentHp() - dmg);

        sb.append("You attack ").append(target.getName()).append(". ");
        if (crit) sb.append("Roll d20 = 20 -> CRITICAL HIT (double damage). ");
        else sb.append("Roll d20 = ").append(roll).append(" total ").append(score)
                .append(" vs Defense ").append(threshold).append(" -> HIT. ");
        sb.append("Damage ").append(dmg).append(". ").append(target.getName())
                .append(" is at ").append(after).append("/").append(target.getMaxHp())
                .append(after <= 0 ? " HP -- DOWN." : " HP.");

        // On-hit weapon status proc, only on a non-lethal blow.
        if (after > 0 && hero != null && hero.onHitThreshold() > 0 && roll >= hero.onHitThreshold()) {
            applyStatusToEnemy(target, hero.onHitStatus(), sb);
        }
        applyDamageToEnemy(p, target, dmg, sb);
    }

    // ===== shared player formulas (single source of truth for normal attacks AND abilities) =====

    private int weaponAttackBonus(PlayerState p) {
        return heroService.find(p.getHeroName()).map(HeroDefinition::attackBonus).orElse(0);
    }

    private int weaponDefensePierce(PlayerState p) {
        return heroService.find(p.getHeroName()).map(HeroDefinition::defensePierce).orElse(0);
    }

    private int playerToHit(PlayerState p, EnemyInstance target, int roll) {
        int empower = p.getEmpoweredTurns() > 0 ? EMPOWER_BONUS : 0;
        int weakness = (target.isStealthVulnerable() && p.isUsedStealth()) ? STEALTH_WEAKNESS_BONUS : 0;
        return roll + p.getPower() + weaponAttackBonus(p) + empower + weakness;
    }

    private int enemyHitThreshold(PlayerState p, EnemyInstance target) {
        return Math.max(0, target.getDefense() - weaponDefensePierce(p)) * 2;
    }

    private int playerDamage(PlayerState p, int roll) {
        return (roll / 4) + p.getPower() + weaponAttackBonus(p);
    }

    // Centralized damage application: floor HP, mark defeat once, run drop + victory.
    private void applyDamageToEnemy(PlayerState p, EnemyInstance e, int amount, StringBuilder sb) {
        e.setCurrentHp(Math.max(0, e.getCurrentHp() - amount));
        if (e.getCurrentHp() <= 0 && !e.isDefeated()) {
            e.setDefeated(true);
            enemyRepo.save(e);
            onEnemyDefeated(p, e, sb);
        } else {
            enemyRepo.save(e);
        }
    }

    private boolean runEnemyTurn(PlayerState p, StringBuilder sb) {
        List<EnemyInstance> attackers = livingEnemies(p);
        if (attackers.isEmpty()) return false;
        sb.append("\nEnemy turn:");
        for (EnemyInstance e : attackers) {
            if (e.getPoisonedTurns() > 0) {
                e.setCurrentHp(Math.max(0, e.getCurrentHp() - POISON_TICK));
                e.setPoisonedTurns(e.getPoisonedTurns() - 1);
                if (e.getCurrentHp() <= 0) {
                    e.setDefeated(true);
                    enemyRepo.save(e);
                    sb.append("\n- ").append(e.getName()).append(" succumbs to toxin and falls.");
                    onEnemyDefeated(p, e, sb);
                    continue;
                }
                enemyRepo.save(e);
            }
            if (e.getStunnedTurns() > 0) {
                e.setStunnedTurns(e.getStunnedTurns() - 1);
                enemyRepo.save(e);
                sb.append("\n- ").append(e.getName()).append(" is stunned and cannot act.");
                continue;
            }

            boolean enraged = e.getEnrageBelowHp() > 0 && e.getCurrentHp() <= e.getEnrageBelowHp();
            int atkPower = (enraged && e.getEnragedPower() > 0) ? e.getEnragedPower() : e.getPower();
            int attacks = enraged ? Math.max(1, e.getEnragedAttacks()) : 1;
            if (enraged) sb.append("\n- ").append(e.getName()).append(" is ENRAGED!");

            for (int a = 0; a < attacks; a++) {
                int roll = dice.roll(20);

                if (e.getBlastThreshold() > 0 && roll >= e.getBlastThreshold()) {
                    int blast = e.getBlastDamage();
                    p.setHitPoints(Math.max(0, p.getHitPoints() - blast));
                    sb.append("\n- ").append(e.getName()).append(" unleashes a QUANTUM BLAST! Roll ").append(roll)
                            .append(" -> ").append(blast).append(" damage, ignoring defense. You are at ")
                            .append(p.getHitPoints()).append("/").append(p.getMaxHitPoints()).append(" HP.");
                } else {
                    boolean critFail = roll == 1, crit = roll == 20;
                    boolean hit = !critFail && (crit || (roll + atkPower) > (p.getDefense() * 2));
                    int dmg = 0;
                    if (hit) {
                        dmg = (roll / 4) + atkPower;
                        if (crit) dmg *= 2;
                        p.setHitPoints(Math.max(0, p.getHitPoints() - dmg));
                    }
                    sb.append("\n- ").append(e.getName());
                    if (critFail) {
                        sb.append(" rolls 1 -> CRITICAL MISS.");
                    } else if (!hit) {
                        sb.append(" rolls ").append(roll).append(" + ").append(atkPower)
                                .append(" = ").append(roll + atkPower).append(" vs your Defense ")
                                .append(p.getDefense() * 2).append(" -> MISS.");
                    } else {
                        if (crit) sb.append(" rolls 20 -> CRITICAL HIT.");
                        else sb.append(" rolls ").append(roll).append(" + ").append(atkPower)
                                .append(" = ").append(roll + atkPower).append(" vs your Defense ")
                                .append(p.getDefense() * 2).append(" -> HIT.");
                        sb.append(" Damage ").append(dmg).append(". You are at ")
                                .append(p.getHitPoints()).append("/").append(p.getMaxHitPoints()).append(" HP.");
                        if (e.getOnHitThreshold() > 0 && roll >= e.getOnHitThreshold()) {
                            applyStatusToPlayer(p, e.getOnHitStatus(), sb);
                        }
                    }
                }

                if (p.getHitPoints() <= 0) {
                    p.setStatus(PlayerStatus.DEAD);
                    sb.append("\nYou have fallen. GAME OVER.");
                    return true;
                }
            }
        }
        return false;
    }

    private void onEnemyDefeated(PlayerState p, EnemyInstance e, StringBuilder sb) {
        if (e.getDropItem() != null && !e.getDropItem().isBlank()) {
            p.getInventory().add(e.getDropItem());
            sb.append(" ").append(e.getName()).append(" drops ").append(e.getDropItem()).append(".");
        }
        WorldLevel lvl = world.getLevel(p.getCurrentLevel());
        if (lvl != null && lvl.objectiveItem() != null && p.getInventory().contains(lvl.objectiveItem())
                && p.getStatus() != PlayerStatus.WON) {
            p.setStatus(PlayerStatus.WON);
            sb.append("\nMISSION COMPLETE -- the objective is secured. Extraction inbound.");
        }
    }

    private EnemyInstance pickTarget(List<EnemyInstance> living, String targetText) {
        if (targetText != null && !targetText.isBlank()) {
            String q = targetText.trim().toLowerCase();
            for (EnemyInstance e : living) {
                if (e.getName().toLowerCase().contains(q) || e.getTemplateId().toLowerCase().contains(q)) return e;
            }
        }
        return living.get(0);
    }

    private void applyStatusToEnemy(EnemyInstance e, String status, StringBuilder sb) {
        StatusEffect eff = parse(status);
        if (eff == null) return;
        switch (eff) {
            case STUNNED -> { e.setStunnedTurns(STUN_DURATION); sb.append(" ").append(e.getName()).append(" is STUNNED!"); }
            case POISONED -> { e.setPoisonedTurns(POISON_DURATION); sb.append(" ").append(e.getName()).append(" is POISONED!"); }
            case EMPOWERED -> { }
        }
    }

    private void applyStatusToPlayer(PlayerState p, String status, StringBuilder sb) {
        StatusEffect eff = parse(status);
        if (eff == null) return;
        switch (eff) {
            case STUNNED -> { p.setStunnedTurns(STUN_DURATION); sb.append(" You are STUNNED!"); }
            case POISONED -> { p.setPoisonedTurns(POISON_DURATION); sb.append(" You are POISONED!"); }
            case EMPOWERED -> { p.setEmpoweredTurns(3); sb.append(" You are EMPOWERED!"); }
        }
    }

    private StatusEffect parse(String s) {
        if (s == null || s.isBlank()) return null;
        try { return StatusEffect.valueOf(s.trim().toUpperCase()); } catch (Exception ex) { return null; }
    }

    private boolean isDown(PlayerState p) {
        return p.getStatus() == PlayerStatus.DEAD || p.getHitPoints() <= 0;
    }

    private CombatOutcome downOutcome(PlayerState p) {
        return new CombatOutcome(false, "System Result: The player is down and cannot act.", p.getHitPoints(), true, false, false);
    }
}
