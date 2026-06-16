package com.avengers.command.model;

import java.util.List;

public record WorldLevel(int level, String name, String entryRoom, String objectiveItem, List<Room> rooms) {
    public WorldLevel {
        rooms = rooms == null ? List.of() : rooms;
    }
}
