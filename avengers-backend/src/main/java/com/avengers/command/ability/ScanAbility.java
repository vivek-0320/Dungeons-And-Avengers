package com.avengers.command.ability;

import com.avengers.command.entity.EnemyInstance;
import org.springframework.stereotype.Component;

import java.util.List;

// Iron Man: reveal enemy stats and room loot. Does not skip the enemy turn.
@Component
public class ScanAbility implements SpecialAbility {

    @Override
    public String key() { return "SCAN"; }

    @Override
    public boolean execute(AbilityContext ctx) {
        StringBuilder s = new StringBuilder("SCAN online. ");
        List<EnemyInstance> living = ctx.livingEnemies();
        if (living.isEmpty()) {
            s.append("No hostiles detected. ");
        } else {
            s.append("Hostiles: ");
            for (int i = 0; i < living.size(); i++) {
                EnemyInstance e = living.get(i);
                if (i > 0) s.append(", ");
                s.append(e.getName()).append(" (").append(e.getCurrentHp()).append("/").append(e.getMaxHp())
                        .append(" HP, Def ").append(e.getDefense()).append(")");
            }
            s.append(". ");
        }
        List<String> items = ctx.roomItems();
        if (!items.isEmpty()) s.append("Items here: ").append(String.join(", ", items)).append(".");
        else s.append("No items detected.");
        ctx.log(s.toString());
        return false; // enemies still act
    }
}
