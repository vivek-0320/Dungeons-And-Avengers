package com.avengers.command.model;

import java.util.List;

public record ItemCatalog(List<ItemDefinition> items) {
    public ItemCatalog {
        items = items == null ? List.of() : items;
    }
}
