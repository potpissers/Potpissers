package com.memeasaur.potpissersdefault.player;

import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.*;

// The mode hooks that player data calls, kept below it. Same hiding rule as ModeHooks.
public class PlayerModeHooks extends PlayerModeHookDefaults {
    public static boolean isUnbreakableClaim(Object blockClaim) {
        return !blockClaim.equals(WILDERNESS_CLAIM);
    }
    public static boolean isUnbreakableClaim(Object blockClaim, PlayerData optionalData) {
        return isUnbreakableClaim(blockClaim);
    }
}
