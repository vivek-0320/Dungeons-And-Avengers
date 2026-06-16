package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class BlackPantherAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Black Panther"; }
    @Override public String getSystemPrompt() { return "T'Challa, King of Wakanda and protector."; }
    @Override public String getCapabilities() {
        return """
               CAN: absorb and redirect kinetic energy using his vibranium habit, slice through metal 
               with anti-metal claws, perform superhuman acrobatics, and utilize advanced Wakandan tech. 
               Signature power: KINETIC BURST.
               CANNOT: fly, use magic, or fire long-range energy beams.
               """;
    }
}
