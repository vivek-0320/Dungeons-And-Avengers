package com.avengers.command.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper; // Jackson 3 (Spring Boot 4 default). Swap to com.fasterxml... if needed.

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.avengers.command.model.ItemCatalog;
import com.avengers.command.model.ItemDefinition;

@Service
public class ItemService {

    private static final Logger log = LoggerFactory.getLogger(ItemService.class);
    private static final String ITEMS_FILE = "json/items.json";

    private final Map<String, ItemDefinition> itemsById = new HashMap<>();

    public ItemService(ObjectMapper objectMapper) {
        ItemCatalog catalog = load(objectMapper);
        for (ItemDefinition item : catalog.items()) {
            itemsById.put(item.id().toLowerCase(), item);
        }
        log.info("Item catalog loaded: {}", itemsById.keySet());
    }

    private ItemCatalog load(ObjectMapper objectMapper) {
        try (InputStream is = new ClassPathResource(ITEMS_FILE).getInputStream()) {
            return objectMapper.readValue(is, ItemCatalog.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load item catalog from classpath:" + ITEMS_FILE, e);
        }
    }

    public Optional<ItemDefinition> find(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(itemsById.get(id.trim().toLowerCase()));
    }

    public String displayName(String id) {
        return find(id).map(ItemDefinition::name).orElse(id);
    }
}
