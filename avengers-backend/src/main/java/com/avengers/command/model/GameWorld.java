package com.avengers.command.model;

import java.util.List;

public record GameWorld(List<WorldLevel> levels) {
    public GameWorld {
        levels = levels == null ? List.of() : levels;
    }
}
