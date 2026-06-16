package com.avengers.command.agents;


public interface AvengerAgent {

    // Must match the hero name used at player creation / in heroes.json (case-insensitive).
    String getRegistryName();

    // Return a short bio or "".
    String getSystemPrompt();

    // What this hero can and cannot do, in plain language. Used to gate exotic/signature actions.
    // Default is permissive so existing agents keep compiling and never block anything.
    default String getCapabilities() {
        return "A capable Avenger. No special limitations.";
    }
}
