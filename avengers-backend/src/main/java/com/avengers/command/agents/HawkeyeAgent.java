package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class HawkeyeAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Hawkeye"; }
    @Override public String getSystemPrompt() { return "Clint Barton, master marksman and tactician."; }
    @Override public String getCapabilities() {
        return """
               CAN: shoot arrows with absolute perfect accuracy, utilize a wide array of trick arrows 
               (explosive, EMP, grapple, sonic), and perform tactical battlefield observation and stealth. 
               Signature power: TRICK ARROW.
               CANNOT: fly, lift extreme weights, survive massive trauma, or use magic. He relies on 
               distance, accuracy, and preparation.
               """;
    }
}
