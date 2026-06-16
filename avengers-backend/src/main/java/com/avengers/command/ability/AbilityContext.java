package com.avengers.command.ability;

import com.avengers.command.entity.EnemyInstance;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.model.HeroDefinition;

import java.util.List;

public interface AbilityContext {

    PlayerState player();
    HeroDefinition hero();

    List<EnemyInstance> livingEnemies();
    List<String> roomItems();

    int rollD20();

    int toHitScore(EnemyInstance target, int roll); // roll + power + weapon + empower + stealth-weakness
    int hitThreshold(EnemyInstance target);         // (defense - pierce) * 2
    int standardDamage(int roll);                   // (roll / 4) + power + weapon bonus

    // Applies damage, floors HP at 0, marks defeat, and handles drops + victory centrally.
    void damageEnemy(EnemyInstance target, int amount);

    // Append narration text the GM will dramatize.
    void log(String text);
}
