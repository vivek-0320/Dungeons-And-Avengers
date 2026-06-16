package com.avengers.command.ability;

import com.avengers.command.entity.EnemyInstance;
import org.springframework.stereotype.Component;

import java.util.List;

// Thor: best of 2d20 on the primary target, then half-damage arc to everyone else. Enemies still retaliate.
@Component
public class LightningStrikeAbility implements SpecialAbility {

    @Override
    public String key() { return "LIGHTNING_STRIKE"; }

    @Override
    public boolean execute(AbilityContext ctx) {
        int r1 = ctx.rollD20(), r2 = ctx.rollD20(), roll = Math.max(r1, r2);
        boolean crit = roll == 20;

        List<EnemyInstance> living = ctx.livingEnemies();
        if (living.isEmpty()) {
            ctx.log("LIGHTNING STRIKE fizzles -- no targets in range.");
            return false;
        }
        EnemyInstance primary = living.get(0);
        ctx.log("LIGHTNING STRIKE! 2d20 (" + r1 + ", " + r2 + ") -> take the higher: " + roll + ". ");

        boolean hit = crit || ctx.toHitScore(primary, roll) > ctx.hitThreshold(primary);
        if (!hit) {
            ctx.log("The bolt goes wide -> MISS on " + primary.getName() + ".");
            return false;
        }

        int dmg = ctx.standardDamage(roll);
        if (crit) dmg *= 2;

        int afterPrimary = Math.max(0, primary.getCurrentHp() - dmg);
        ctx.log("Strikes " + primary.getName() + " for " + dmg + " (" + afterPrimary + "/" + primary.getMaxHp()
                + " HP" + (afterPrimary <= 0 ? ", DOWN" : "") + "). ");
        ctx.damageEnemy(primary, dmg);

        int collateral = dmg / 2;
        if (collateral > 0) {
            for (EnemyInstance e : living) {
                if (e.getId().equals(primary.getId()) || e.isDefeated()) continue;
                int after = Math.max(0, e.getCurrentHp() - collateral);
                ctx.log("Arc hits " + e.getName() + " for " + collateral + " (" + after + "/" + e.getMaxHp()
                        + " HP" + (after <= 0 ? ", DOWN" : "") + "). ");
                ctx.damageEnemy(e, collateral);
            }
        }
        return false;
    }
}
