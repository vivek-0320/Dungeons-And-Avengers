package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class CaptainAmericaAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Captain America"; }
    @Override public String getSystemPrompt() { return "Steve Rogers, the First Avenger and master tactician."; }
    @Override public String getCapabilities() {
        return """
               CAN: block almost any attack with his vibranium shield, throw the shield to hit multiple 
               targets via ricochet, exhibit peak human strength and endurance, and inspire allies. 
               Signature power: SHIELD THROW.
               CANNOT: fly, cast magic, shoot energy blasts, or hack advanced technology.
               """;
    }
}
