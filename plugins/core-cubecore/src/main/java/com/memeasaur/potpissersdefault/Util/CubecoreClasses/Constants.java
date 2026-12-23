package com.memeasaur.potpissersdefault.Util.CubecoreClasses;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.function.BiConsumer;
import static com.memeasaur.potpissersdefault.world.CubecoreState.CUBECORE_CLASSES_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Sounds.CLASS_ACTIVE_SOUND;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.getBardActiveMaterialMessage;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;



public class Constants {
    public static final BiConsumer<LivingEntity, LivingEntity> BARD_ACTIVE_MELON = (livingEntity, source) -> {
        int currentHealthBoost = livingEntity.getPotionEffect(PotionEffectType.HEALTH_BOOST) instanceof PotionEffect potionEffect ? potionEffect.getAmplifier() + 1 : 0;
        livingEntity.setHealth(Math.min(livingEntity.getHealth() + 2, 20 + currentHealthBoost * 2));
        livingEntity.getWorld().playSound(livingEntity, CLASS_ACTIVE_SOUND, 1F, 1F); // TODO -> attribute max health probably better (?)
        livingEntity.sendActionBar(Component.text(getBardActiveMaterialMessage(source.getName(), Material.GLISTERING_MELON_SLICE.name())));
    };
    public static final BiConsumer<LivingEntity, LivingEntity> BARD_PASSIVE_WHEAT = (livingEntity, source) -> {
        if (livingEntity instanceof Player p)
            p.setExhaustion(p.getExhaustion() / 3);
    };
    public static final BiConsumer<LivingEntity, LivingEntity> CLASS_PASSIVE_WHEAT = (livingEntity, source) -> {
        if (livingEntity instanceof Player p)
            p.setExhaustion(p.getExhaustion() / 2);
    };
//    public static final BiConsumer<LivingEntity, LivingEntity> BARD_ACTIVE_WHEAT = (livingEntity, source) -> {
//        if (livingEntity instanceof Player p) {
//            p.setFoodLevel(Math.min(p.getFoodLevel() + 3, 20));
//            p.setSaturation(Math.min(p.getSaturation() + 3, 20));
//            p.getWorld().playSound(p, Sound.ENTITY_PLAYER_BURP, 1F, 1F);
//            p.sendActionBar(Component.text(getBardActiveMaterialMessage(source.getName(), Material.WHEAT.name())));
//        }
//    };

    static Component getClassLoreComponent(String title) {
        for (Component component : CUBECORE_CLASSES_JOIN_MESSAGES) {
            if (PlainTextComponentSerializer.plainText().serialize(component).contains(title))
                return component;
        }
        // else
        handlePotpissersExceptions(null, null);
        throw new RuntimeException();
    }

    public static final Component ARCHER_LORE_COMPONENT = getClassLoreComponent("tag archer:");
    public static final Component ROGUE_LORE_COMPONENT = getClassLoreComponent("tag rogue:");
//    public static final Component WARRIOR_LORE_COMPONENT = getClassLoreComponent("warrior:"); TODO
    public static final Component BARD_LORE_COMPONENT = getClassLoreComponent("bard:");
//    public static final Component CUBECORE_ARCHER_LORE_COMPONENT = getClassLoreComponent("damage archer:"); // TODO
    public static final Component CUBECORE_ROGUE_LORE_COMPONENT = getClassLoreComponent("damage rogue:");
    public static final Component MINER_LORE_COMPONENT = getClassLoreComponent("miner:");
    public static final Component CLASS_ITEMS_LORE_COMPONENT = getClassLoreComponent("class items:");
}
