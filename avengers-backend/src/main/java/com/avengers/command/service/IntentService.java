package com.avengers.command.service;

import com.avengers.command.agents.AvengerAgent;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.dto.IntentType;
import com.avengers.command.dto.PlayerIntent;
import com.avengers.command.model.Room;
import com.avengers.command.service.WorldService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class IntentService {

    private static final Logger log = LoggerFactory.getLogger(IntentService.class);

    private final ChatClient chatClient;
    private final ObjectMapper mapper;
    private final WorldService world;
    private final CombatService combatService;
    private final InventoryService inventoryService;
    private final Map<String, AvengerAgent> agentsByName;

    public IntentService(@Qualifier("ollamaClient") ChatClient chatClient, ObjectMapper mapper,
                         WorldService world, CombatService combatService, InventoryService inventoryService,
                         List<AvengerAgent> agents) {
        this.chatClient = chatClient;
        this.mapper = mapper;
        this.world = world;
        this.combatService = combatService;
        this.inventoryService = inventoryService;
        this.agentsByName = agents.stream()
                .collect(Collectors.toMap(a -> a.getRegistryName().trim().toLowerCase(), Function.identity()));
    }

    public PlayerIntent parse(String playerText, PlayerState player) {
        String situation = buildSituation(player);
        String capabilities = capabilitiesFor(player.getHeroName());

        String system = """
                You convert a player's message in a text-adventure into EXACTLY ONE game action,
                and you enforce what the chosen hero is capable of.
                Output ONLY a single JSON object. No prose, no markdown, no code fences.

                Schema:
                {"type": TYPE, "target": string|null, "direction": string|null, "item": string|null, "say": string|null, "reason": string|null}

                TYPE is one of:
                  ATTACK    - the player strikes an enemy. Put the enemy name in "target" if named, else null.
                  SPECIAL   - the player uses THIS hero's own signature super power.
                  MOVE      - the player moves. Put a compass direction in "direction".
                  PICK_UP   - the player takes ONE item. Put its id in "item".
                  LOOT      - the player grabs everything in the room.
                  USE_ITEM  - the player uses/equips an item. Put its id in "item".
                  LOOK      - the player inspects their surroundings.
                  SAY       - the player only speaks or role-plays, no game effect. Put the words in "say".
                  CANT      - the chosen hero CANNOT do what was asked. Put a short in-world reason in "reason".
                  CLARIFY   - the message does not map to any action above.

                CAPABILITY RULE (important):
                Moving, basic melee/ranged attacks, looking around, picking up items, and using items are
                possible for EVERY hero. NEVER block those. Only return CANT when the player asks the hero
                to do something the hero's profile below says they CANNOT do -- for example a non-technical
                hero trying to hack or scan technology, or a hero invoking a signature power that belongs to
                a DIFFERENT hero. When in doubt, allow it.

                THE HERO: %s
                THIS HERO CAN / CANNOT: %s

                Only use directions and item ids that appear in the SITUATION. Return CLARIFY rather than guessing.
                """.formatted(player.getHeroName(), capabilities) + "\n\nSITUATION:\n" + situation + examples();

        String raw;
        try {
            raw = chatClient.prompt().system(system).user(playerText == null ? "" : playerText)
                    .call().content();
        } catch (Exception e) {
            log.warn("Intent model call failed, defaulting to CLARIFY: {}", e.getMessage());
            return PlayerIntent.clarify();
        }
        return parseJson(raw);
    }

    private PlayerIntent parseJson(String raw) {
        String json = extractJson(raw);
        if (json == null) return PlayerIntent.clarify();
        try {
            JsonNode n = mapper.readTree(json);
            IntentType type = toType(text(n, "type"));
            return new PlayerIntent(type, text(n, "target"), normalizeDir(text(n, "direction")),
                    text(n, "item"), text(n, "say"), text(n, "reason"));
        } catch (Exception e) {
            log.warn("Intent JSON did not parse ({}). Raw: {}", e.getMessage(), raw);
            return PlayerIntent.clarify();
        }
    }

    private String extractJson(String raw) {
        if (raw == null) return null;
        String s = raw.trim().replace("```json", "").replace("```", "").trim();
        int start = s.indexOf('{'), end = s.lastIndexOf('}');
        if (start < 0 || end < start) return null;
        return s.substring(start, end + 1);
    }

    private IntentType toType(String s) {
        if (s == null) return IntentType.CLARIFY;
        try { return IntentType.valueOf(s.trim().toUpperCase()); }
        catch (Exception e) { return IntentType.CLARIFY; }
    }

    private String text(JsonNode n, String field) {
        JsonNode v = n.get(field);
        if (v == null || v.isNull()) return null;
        String s = v.asString().trim();
        return s.isEmpty() ? null : s;
    }

    private String normalizeDir(String d) {
        if (d == null) return null;
        return switch (d.toLowerCase()) {
            case "n", "north" -> "north";
            case "s", "south" -> "south";
            case "e", "east"  -> "east";
            case "w", "west"  -> "west";
            default -> d.toLowerCase();
        };
    }

    private String capabilitiesFor(String heroName) {
        if (heroName == null) return "A capable Avenger. No special limitations.";
        AvengerAgent agent = agentsByName.get(heroName.trim().toLowerCase());
        return agent != null ? agent.getCapabilities() : "A capable Avenger. No special limitations.";
    }

    private String buildSituation(PlayerState player) {
        StringBuilder sb = new StringBuilder();
        Room room = world.findRoom(player.getCurrentLevel(), player.getRoomId()).orElse(null);
        if (room != null) {
            sb.append("Room: ").append(room.name()).append(".\n");
            sb.append("Exits: ").append(String.join(", ", room.exits().keySet())).append(".\n");
        }
        combatService.ensureSpawned(player);
        List<String> enemies = combatService.livingEnemies(player).stream()
                .map(e -> e.getName() + " (" + e.getCurrentHp() + " HP)")
                .collect(Collectors.toList());
        sb.append("Enemies present: ").append(enemies.isEmpty() ? "none" : String.join(", ", enemies)).append(".\n");
        List<String> loot = inventoryService.availableLoot(player);
        sb.append("Items in room: ").append(loot.isEmpty() ? "none" : String.join(", ", loot)).append(".\n");
        sb.append("Inventory: ").append(player.getInventory().isEmpty() ? "empty"
                : String.join(", ", player.getInventory())).append(".");
        return sb.toString();
    }

    private String examples() {
        return """

                Examples (hero in parentheses is only context for CANT):
                "smash the soldier"             -> {"type":"ATTACK","target":"soldier","direction":null,"item":null,"say":null,"reason":null}
                "use my special"                -> {"type":"SPECIAL","target":null,"direction":null,"item":null,"say":null,"reason":null}
                "head north"                    -> {"type":"MOVE","target":null,"direction":"north","item":null,"say":null,"reason":null}
                "grab the keycard"              -> {"type":"PICK_UP","target":null,"direction":null,"item":"keycard","say":null,"reason":null}
                "drink the health pack"         -> {"type":"USE_ITEM","target":null,"direction":null,"item":"health_pack","say":null,"reason":null}
                "look around"                   -> {"type":"LOOK","target":null,"direction":null,"item":null,"say":null,"reason":null}
                "(Thor) scan the enemy"         -> {"type":"CANT","target":null,"direction":null,"item":null,"say":null,"reason":"Thor has no way to scan or analyze technology."}
                "(Thor) hack the console"       -> {"type":"CANT","target":null,"direction":null,"item":null,"say":null,"reason":"Thor is a warrior, not a technician; he cannot interface with the console."}
                "(Black Widow) fly up the shaft"-> {"type":"CANT","target":null,"direction":null,"item":null,"say":null,"reason":"Black Widow cannot fly."}
                "ponder the meaning of it"      -> {"type":"CLARIFY","target":null,"direction":null,"item":null,"say":null,"reason":null}
                """;
    }
}
