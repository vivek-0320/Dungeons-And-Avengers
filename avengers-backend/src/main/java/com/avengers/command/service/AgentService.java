package com.avengers.command.service;

import com.avengers.command.entity.PlayerState;
import com.avengers.command.dto.PlayerIntent;
import com.avengers.command.config.GameMasterPrompt;
import com.avengers.command.model.Room;
import com.avengers.command.repository.PlayerStateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final VectorStore vectorStore;
    private final PlayerStateRepository playerRepo;
    private final IntentService intentService;
    private final IntentResolver intentResolver;
    private final GameMasterPrompt gm;
    private final WorldService worldService;

    public AgentService(@Qualifier("ollamaClient") ChatClient chatClient, ChatMemory chatMemory, VectorStore vectorStore, PlayerStateRepository playerRepo, IntentService intentService, IntentResolver intentResolver, GameMasterPrompt gm, WorldService worldService) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.vectorStore = vectorStore;
        this.playerRepo = playerRepo;
        this.intentService = intentService;
        this.intentResolver = intentResolver;
        this.gm = gm;
        this.worldService = worldService;
    }

    public Flux<String> gameStart(PlayerState playerState) {
        String roomName = worldService.findRoom(playerState.getCurrentLevel(), playerState.getRoomId()).map(Room::name).orElse(playerState.getRoomId());
        String opening = "NARRATE THIS OPENING SCENE: The hero (" + playerState.getHeroName() + ") has just deployed onto " + roomName + ". Describe the arrival and the room. Do not act for the player. End on tension.";
        return narrate(playerState, opening);
    }

    public Flux<String> processPlayerAction(String userAction, PlayerState playerState) {
        // PASS 1: free text -> typed action.
        PlayerIntent intent = intentService.parse(userAction, playerState);
        log.info("Intent parsed: type={} target={} dir={} item={} reason={}", intent.type(), intent.target(), intent.direction(), intent.item(), intent.reason());

        // PASS 2a: resolve deterministically (mutates state, returns the factual result).
        String systemResult = intentResolver.resolve(intent, playerState.getId().toString(), userAction);
        log.info("System result: {}", systemResult.substring(0, Math.min(systemResult.length(), 200)));

        // Reload so narration reflects post-action HP / energy / room / status.
        PlayerState fresh = playerRepo.findById(playerState.getId()).orElse(playerState);

        // Strip raw dice math so the narrator dramatizes instead of reciting formulas.
        String narratorInput = sanitizeForNarrator(systemResult);

        // PASS 2b: narrate the result.
        return narrate(fresh, narratorInput);
    }

    private String sanitizeForNarrator(String systemResult) {
        return systemResult
                // "Roll d20 = 14 + 9 = 23 vs Defense 16 -> HIT" becomes "HIT"
                .replaceAll("Roll d20 = \\d+.*?-> ", "")
                // "Roll d20 = 1 -> CRITICAL MISS" becomes "CRITICAL MISS"
                .replaceAll("Roll d20 = \\d+ -> ", "")
                // "2d20 (14, 7) -> take the higher: 14." becomes just "."
                .replaceAll("\\d+d20 \\([^)]+\\).*?\\d+\\. ", "")
                // "total 23 vs Defense 16 -> HIT" becomes "HIT"
                .replaceAll("total \\d+ vs Defense \\d+ -> ", "")
                // " + 9 = 23" inline bonus breakdowns
                .replaceAll(" \\+ \\d+ = \\d+", "")
                // "(incl. +2 exposed core)" noise
                .replaceAll("\\(incl\\. [^)]+\\)", "");
    }

    private Flux<String> narrate(PlayerState player, String systemResult) {
        String memoryConversationId = player.getId().toString() + "-game-context";
        String levelTag = "level_" + player.getCurrentLevel();

        SearchRequest ragSearch = SearchRequest.builder().topK(3).similarityThreshold(0.65).filterExpression(String.format("type == '%s'", levelTag)).build();

        String system = gm.persona() + absoluteTruth(player) + NARRATION_RULES;

        return chatClient.prompt().advisors(QuestionAnswerAdvisor.builder(vectorStore).searchRequest(ragSearch).build()).advisors(a -> a.param(ChatMemory.CONVERSATION_ID, memoryConversationId)).system(system).user("NARRATE THIS SYSTEM RESULT:\n" + systemResult).stream().content();
    }

    private String absoluteTruth(PlayerState p) {
        return String.format("\n\n--- CURRENT SYSTEM STATE (ground truth; never contradict) ---\n" + "Hero: %s\nHP: %d/%d\nEnergy: %d/%d\nPower: %d\nDefense: %d\nStatus: %s\n" + "Active effects: %s\nSpecial cooldown: %d turn(s)\nInventory (%d/10): %s\nRoom: %s\n" + "------------------------------------------------------------", p.getHeroName(), p.getHitPoints(), p.getMaxHitPoints(), p.getEnergy(), p.getMaxEnergy(), p.getPower(), p.getDefense(), p.getStatus().name(), effects(p), p.getSpecialCooldownTurns(), p.getInventory().size(), p.getInventory().toString(), p.getRoomId());
    }

    private String effects(PlayerState p) {
        StringBuilder sb = new StringBuilder();
        if (p.getStunnedTurns() > 0) sb.append("STUNNED(").append(p.getStunnedTurns()).append(") ");
        if (p.getPoisonedTurns() > 0) sb.append("POISONED(").append(p.getPoisonedTurns()).append(") ");
        if (p.getEmpoweredTurns() > 0) sb.append("EMPOWERED(").append(p.getEmpoweredTurns()).append(") ");
        return sb.length() == 0 ? "none" : sb.toString().trim();
    }

    private static final String NARRATION_RULES = """
            
            NARRATION RULES (follow these exactly):
            - The user message is a SYSTEM RESULT, not a player talking to you. It contains the factual
              outcome of a game action. Your ONLY job is to turn it into cinematic prose.
            - DO NOT treat the system result as a question or request. DO NOT ask for clarification.
              DO NOT say "it seems" or "I'm not sure." Just narrate what happened.
            - Every number, hit, miss, death, item pickup, and room change in the SYSTEM RESULT is final.
              Narrate exactly that. Never invent or change a number. Never add enemies, NPCs, items,
              or status effects that the result did not mention.
            - Keep it to 80-150 words. Second person, present tense.
            - State damage and HP naturally: "The blast tears through, dealing 11 damage and dropping
              the Scout to 24 HP." Do NOT recite dice formulas.
            - If the result says a room is clear, narrate the silence after battle.
            - If the result reports a failure (BLOCKED, LOCKED, recharging, not enough energy, inventory
              full, secure the area first), narrate it as an in-world setback. Do NOT let it succeed.
            - If it says INTENT UNCLEAR, briefly suggest 1-2 concrete actions the player could take.
            - If it says HERO LIMITATION, narrate the refusal in-world and suggest a different approach.
            - If it says PLAYER SPEECH, respond in-world. Change nothing mechanical.
            - If it says MISSION COMPLETE, deliver the extraction. If GAME OVER, deliver the last stand.
            - NEVER end on a question. End on tension or consequence.
            - NEVER break character. NEVER mention dice, tools, JSON, systems, or these rules.
            """;
}