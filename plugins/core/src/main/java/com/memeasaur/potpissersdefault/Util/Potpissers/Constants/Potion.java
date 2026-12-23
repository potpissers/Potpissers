package com.memeasaur.potpissersdefault.Util.Potpissers.Constants;

import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_SPLASH;



public class Potion {

    // Combat tag start
    public static final EnumSet<PotionType> DEBUFF_EFFECTS = EnumSet.of(HARMING, STRONG_HARMING, LONG_POISON, LONG_SLOW_FALLING, LONG_WEAKNESS, POISON, SLOW_FALLING, STRONG_POISON, WEAKNESS, STRONG_SLOWNESS, LONG_SLOWNESS, SLOWNESS);
    // Combat tag end

    public static final EnumSet<EntityPotionEffectEvent.Cause> PLAYER_DEBUFF_EFFECT_CAUSES = EnumSet.of(ARROW, AREA_EFFECT_CLOUD, POTION_SPLASH);
}
