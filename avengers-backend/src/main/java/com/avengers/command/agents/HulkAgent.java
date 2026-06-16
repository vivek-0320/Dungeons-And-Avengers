package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class HulkAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Hulk"; }
    @Override public String getSystemPrompt() { return "Bruce Banner's alter ego, an engine of limitless strength."; }
    @Override public String getCapabilities() {
        return """
               CAN: lift impossibly heavy objects, leap miles in a single bound, shatter structures 
               with raw force, and withstand almost any physical damage. The madder he gets, the 
               stronger he gets. Signature power: HULK SMASH.
               CANNOT: perform stealth, hack computers, cast magic, or execute delicate, precise tasks.
               """;
    }
}
