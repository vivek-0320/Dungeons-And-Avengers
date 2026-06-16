package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class SpiderManAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Spider-Man"; }
    @Override public String getSystemPrompt() { return "Peter Parker, the friendly neighborhood web-slinger."; }
    @Override public String getCapabilities() {
        return """
               CAN: swing from structures using web-shooters, stick to walls, sense imminent danger 
               (Spider-Sense), bind enemies with webs, and exhibit superhuman strength and extreme agility. 
               Signature power: WEB BIND.
               CANNOT: fly freely (requires structures to swing from), use magic, or absorb massive 
               energy blasts without dodging.
               """;
    }
}
