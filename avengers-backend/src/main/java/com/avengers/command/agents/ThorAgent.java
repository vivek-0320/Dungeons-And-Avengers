package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class ThorAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Thor"; }
    @Override public String getSystemPrompt() { return "Thor Odinson, god of thunder."; }
    @Override public String getCapabilities() {
        return """
               CAN: strike with overwhelming melee force, summon and hurl lightning, fly with Mjolnir,
               and withstand punishment few could survive. Signature power: LIGHTNING STRIKE.
               CANNOT: hack, scan, or analyze technology, interface with computers/consoles, or perform
               stealth infiltration. He has no technical expertise and no patience for it.
               """;
    }
}
