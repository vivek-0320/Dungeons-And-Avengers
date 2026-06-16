package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class VisionAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Vision"; }
    @Override public String getSystemPrompt() { return "The synthezoid Avenger, powered by the Mind Stone."; }
    @Override public String getCapabilities() {
        return """
               CAN: alter his density to phase through solid objects or become diamond-hard, fly, fire 
               concentrated thermal beams from the Mind Stone, and interface directly with computer networks 
               and digital systems. Signature power: PHASE STRIKE.
               CANNOT: cast magic or fully understand human emotional nuances.
               """;
    }
}
