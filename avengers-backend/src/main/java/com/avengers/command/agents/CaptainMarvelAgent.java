package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class CaptainMarvelAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Captain Marvel"; }
    @Override public String getSystemPrompt() { return "Carol Danvers, cosmically powered warrior."; }
    @Override public String getCapabilities() {
        return """
               CAN: fly at supersonic/faster-than-light speeds, survive in the vacuum of space, absorb 
               massive amounts of energy, and project devastating photon blasts. Possesses immense 
               superhuman strength. Signature power: BINARY BLAST.
               CANNOT: cast spells, perform stealth infiltration (she glows and blasts), or manipulate 
               minds. She is a powerhouse, not subtle.
               """;
    }
}
