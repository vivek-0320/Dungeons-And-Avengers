package com.avengers.command.service;

import com.avengers.command.dto.PlayerIntent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// PASS 2a of the turn: map the typed intent onto the deterministic engine and return the system
// result text. No model here. A CANT never touches the engine -- it just carries a refusal forward.
@Service
public class IntentResolver {

    private static final Logger log = LoggerFactory.getLogger(HeroService.class);

    private final GameStateService game;

    public IntentResolver(GameStateService game) {
        this.game = game;
    }

    public String resolve(PlayerIntent intent, String playerId, String rawText) {
        if (intent == null) return unclear();
        log.info("Intent: type={} target={} dir={} item={}",
                intent.type(), intent.target(), intent.direction(), intent.item());
        return switch (intent.type()) {
            case ATTACK -> game.performAttack(playerId, intent.target());
            case SPECIAL -> game.useSpecial(playerId);
            case MOVE -> intent.direction() == null
                    ? "INTENT UNCLEAR: a direction is needed (north, south, east, west)."
                    : game.move(playerId, intent.direction());
            case PICK_UP -> intent.item() == null
                    ? "INTENT UNCLEAR: which item should be picked up?"
                    : game.pickUpItem(playerId, intent.item());
            case LOOT -> game.lootRoom(playerId);
            case USE_ITEM -> intent.item() == null
                    ? "INTENT UNCLEAR: which item should be used?"
                    : game.useItem(playerId, intent.item());
            case LOOK -> game.getEnemiesInRoom(playerId) + "\n" + game.lookForLoot(playerId);
            case SAY -> "PLAYER SPEECH: \"" + (rawText == null ? "" : rawText.trim())
                    + "\" (no mechanical effect; respond in-world).";
            case CANT -> "HERO LIMITATION: " + (intent.reason() == null
                    ? "this hero cannot do that." : intent.reason());
            case CLARIFY -> unclear();
        };
    }

    private String unclear() {
        return "INTENT UNCLEAR: the player's request did not map to a clear action.";
    }
}
