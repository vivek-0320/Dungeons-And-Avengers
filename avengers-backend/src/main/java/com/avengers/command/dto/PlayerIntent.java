package com.avengers.command.dto;

// One parsed action. Fields are nullable; which ones matter depends on type:
//   ATTACK -> target   MOVE -> direction   PICK_UP/USE_ITEM -> item   SAY -> say   CANT -> reason
public record PlayerIntent(
        IntentType type,
        String target,
        String direction,
        String item,
        String say,
        String reason
) {
    public static PlayerIntent clarify() {
        return new PlayerIntent(IntentType.CLARIFY, null, null, null, null, null);
    }
}
 
