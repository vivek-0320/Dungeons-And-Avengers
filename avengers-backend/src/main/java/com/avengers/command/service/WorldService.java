package com.avengers.command.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.avengers.command.model.GameWorld;
import com.avengers.command.model.Room;
import com.avengers.command.model.WorldLevel;

@Service
public class WorldService {

    private static final Logger log = LoggerFactory.getLogger(WorldService.class);
    private static final String WORLD_FILE = "json/world.json";

    private final GameWorld world;
    private final Map<Integer, WorldLevel> levelsByNumber = new HashMap<>();
    private final Map<String, Room> roomIndex = new HashMap<>();

    public WorldService(ObjectMapper objectMapper) {
        this.world = load(objectMapper);
        index();
        validate();
        log.info("World loaded: {} level(s), {} room(s) total.", levelsByNumber.size(), roomIndex.size());
    }

    private GameWorld load(ObjectMapper objectMapper) {
        try (InputStream is = new ClassPathResource(WORLD_FILE).getInputStream()) {
            return objectMapper.readValue(is, GameWorld.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load world data from classpath:" + WORLD_FILE, e);
        }
    }

    private void index() {
        for (WorldLevel level : world.levels()) {
            levelsByNumber.put(level.level(), level);
            for (Room room : level.rooms()) {
                roomIndex.put(key(level.level(), room.id()), room);
            }
        }
    }

    private void validate() {
        if (world.levels().isEmpty()) {
            throw new IllegalStateException("World has no levels defined.");
        }
        for (WorldLevel level : world.levels()) {
            if (findRoom(level.level(), level.entryRoom()).isEmpty()) {
                throw new IllegalStateException(
                        "Level " + level.level() + " entryRoom '" + level.entryRoom() + "' does not exist.");
            }
            for (Room room : level.rooms()) {
                for (Map.Entry<String, String> exit : room.exits().entrySet()) {
                    if (findRoom(level.level(), exit.getValue()).isEmpty()) {
                        throw new IllegalStateException("Level " + level.level() + " room '" + room.id()
                                + "' has exit '" + exit.getKey() + "' to unknown room '" + exit.getValue() + "'.");
                    }
                }
                for (String lockedDir : room.lockedExits().keySet()) {
                    if (!room.exits().containsKey(lockedDir)) {
                        throw new IllegalStateException("Level " + level.level() + " room '" + room.id()
                                + "' locks direction '" + lockedDir + "' that has no matching exit.");
                    }
                }
            }
        }
    }

    public Optional<Room> findRoom(int level, String roomId) {
        return Optional.ofNullable(roomIndex.get(key(level, roomId)));
    }

    public WorldLevel getLevel(int level) {
        return levelsByNumber.get(level);
    }

    public String entryRoomOf(int level) {
        WorldLevel l = levelsByNumber.get(level);
        if (l == null) throw new IllegalStateException("No level " + level + " defined.");
        return l.entryRoom();
    }

    public boolean hasNextLevel(int level) {
        return levelsByNumber.containsKey(level + 1);
    }

    private String key(int level, String roomId) {
        return level + ":" + roomId;
    }
}
