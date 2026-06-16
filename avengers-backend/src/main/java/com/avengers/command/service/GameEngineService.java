package com.avengers.command.service;

import com.avengers.command.dto.GameSessionResponse;
import com.avengers.command.dto.PlayerStateResponse;
import com.avengers.command.entity.GameSession;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.exception.ResourceNotFoundException;
import com.avengers.command.model.HeroDefinition;
import com.avengers.command.service.HeroService;
import com.avengers.command.repository.GameSessionRepository;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.service.WorldService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Service
public class GameEngineService {

    private static final int STARTING_LEVEL = 1;
    private static final String OBJECTIVES_FILE = "json/objectives.json";

    private final GameSessionRepository gameSessionRepository;
    private final PlayerStateRepository playerStateRepository;
    private final WorldService worldService;
    private final HeroService heroService;

    private final Map<String, List<String>> objectivesByLevel;

    public GameEngineService(GameSessionRepository gameSessionRepository,
                             PlayerStateRepository playerStateRepository,
                             WorldService worldService,
                             HeroService heroService,
                             ObjectMapper objectMapper) {
        this.gameSessionRepository = gameSessionRepository;
        this.playerStateRepository = playerStateRepository;
        this.worldService = worldService;
        this.heroService = heroService;
        this.objectivesByLevel = loadObjectives(objectMapper);
    }

    private Map<String, List<String>> loadObjectives(ObjectMapper objectMapper) {
        try (InputStream is = new ClassPathResource(OBJECTIVES_FILE).getInputStream()) {
            return objectMapper.readValue(is, new TypeReference<Map<String, List<String>>>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load objectives from classpath:" + OBJECTIVES_FILE, e);
        }
    }

    public GameSessionResponse createSession() {
        GameSession newSession = new GameSession();
        gameSessionRepository.save(newSession);
        return new GameSessionResponse(newSession.getId(), worldService.entryRoomOf(STARTING_LEVEL), STARTING_LEVEL);
    }

    public PlayerStateResponse createPlayerState(GameSession gameSession, String heroName) {
        HeroDefinition hero = heroService.find(heroName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Unknown hero: '" + heroName + "'. Valid heroes: " + heroService.heroNames()));

        String startingRoom = worldService.entryRoomOf(STARTING_LEVEL);

        PlayerState newPlayer = new PlayerState(
                gameSession, hero.name(), startingRoom, STARTING_LEVEL,
                hero.hp(), hero.power(), hero.defense(), hero.agility(), hero.special()
        );
        newPlayer.setMaxHitPoints(hero.hp());
        newPlayer.setEnergy(hero.energy());
        newPlayer.setMaxEnergy(hero.energy());

        playerStateRepository.save(newPlayer);
        return new PlayerStateResponse(
                newPlayer.getId(), newPlayer.getHeroName(), newPlayer.getHitPoints(), newPlayer.getInventory()
        );
    }

    public List<String> getObjectives(int level) {
        List<String> objectives = objectivesByLevel.get(String.valueOf(level));
        return objectives != null ? objectives : List.of("No objectives available for this level.");
    }
}
