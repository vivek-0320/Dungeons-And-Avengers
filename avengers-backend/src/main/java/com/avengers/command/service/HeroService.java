package com.avengers.command.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.avengers.command.model.HeroCatalog;
import com.avengers.command.model.HeroDefinition;

@Service
public class HeroService {

    private static final Logger log = LoggerFactory.getLogger(HeroService.class);
    private static final String HEROES_FILE = "json/heroes.json";
    private static final String DESCRIPTIONS_FILE = "json/hero_descriptions.json";

    private final Map<String, HeroDefinition> heroesByName = new HashMap<>();
    private final Map<String, String> descriptionsByName = new HashMap<>();

    public HeroService(ObjectMapper objectMapper) {
        HeroCatalog catalog = load(objectMapper);
        for (HeroDefinition hero : catalog.heroes()) {
            heroesByName.put(hero.name().toLowerCase(), hero);
        }
        if (heroesByName.isEmpty()) {
            throw new IllegalStateException("No heroes defined in classpath:" + HEROES_FILE);
        }
        log.info("Hero catalog loaded: {}", heroesByName.keySet());

        // Load hero descriptions
        try (InputStream is = new ClassPathResource(DESCRIPTIONS_FILE).getInputStream()) {
            Map<String, String> raw = objectMapper.readValue(is, new TypeReference<Map<String, String>>() {});
            for (Map.Entry<String, String> entry : raw.entrySet()) {
                descriptionsByName.put(entry.getKey().toLowerCase(), entry.getValue());
            }
            log.info("Hero descriptions loaded: {}", descriptionsByName.keySet());
        } catch (Exception e) {
            log.warn("Failed to load hero descriptions from classpath:" + DESCRIPTIONS_FILE, e);
        }
    }

    private HeroCatalog load(ObjectMapper objectMapper) {
        try (InputStream is = new ClassPathResource(HEROES_FILE).getInputStream()) {
            return objectMapper.readValue(is, HeroCatalog.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load hero catalog from classpath:" + HEROES_FILE, e);
        }
    }

    public Optional<HeroDefinition> find(String name) {
        if (name == null) return Optional.empty();
        return Optional.ofNullable(heroesByName.get(name.trim().toLowerCase()));
    }

    public java.util.Set<String> heroNames() {
        return heroesByName.keySet();
    }

    public java.util.Collection<HeroDefinition> getAllHeroes() {
        return heroesByName.values();
    }

    public String getDescription(String heroName) {
        if (heroName == null) return "No description available.";
        return descriptionsByName.getOrDefault(heroName.trim().toLowerCase(), "No description available for this hero.");
    }
}
