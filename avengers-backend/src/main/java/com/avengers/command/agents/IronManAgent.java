package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class IronManAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Iron Man"; }
    @Override public String getSystemPrompt() { return "Tony Stark, powered-armor genius."; }
    @Override public String getCapabilities() {
        return """
               CAN: fly, fire repulsors, take heavy hits, and above all interface with technology --
               scan and analyze enemies and devices, hack systems, override consoles. Signature power: SCAN.
               CANNOT: wield magic or summon weather.
               """;
    }
}
