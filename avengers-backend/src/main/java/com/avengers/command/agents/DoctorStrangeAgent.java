package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class DoctorStrangeAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Doctor Strange"; }
    @Override public String getSystemPrompt() { return "Stephen Strange, Master of the Mystic Arts."; }
    @Override public String getCapabilities() {
        return """
               CAN: cast complex spells, open interdimensional portals with a sling ring, project magical 
               shields and bindings (Crimson Bands of Cyttorak), levitate (Cloak of Levitation), and 
               perceive magical threats. Signature power: MYSTIC PORTAL.
               CANNOT: hack computers, rely on brute physical strength, or use high-tech weaponry.
               """;
    }
}
