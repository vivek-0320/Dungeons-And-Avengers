package com.avengers.command.model;

import java.util.List;

public record HeroCatalog(List<HeroDefinition> heroes) {
    public HeroCatalog {
        heroes = heroes == null ? List.of() : heroes;
    }
}
