package com.memeasaur.potpissersdefault.Util.Cubecore.Methods;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import java.sql.Types;
import java.util.Collection;
import java.util.Objects;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.BardEffect.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.CubecoreClass.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.PotionEffects.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Constants.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgCallOptionalT;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import com.memeasaur.potpissersdefault.Util.Constants.Cubecore.CubecoreClass;
import com.memeasaur.potpissersdefault.player.PlayerData;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;



public class ClassUtils {
    public static void handleBardEffectHold(Player p, PlayerData data, Material isType) {
        switch (isType) {
            case SUGAR ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_SUGAR, p, data);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                () -> p.addPotionEffect(classHoldSpeed);
                        case MINER ->
                                data.diamondsMinedCache >= MINER_SPEED
                                        ? () -> p.addPotionEffect(classHoldSpeed)
                                        : null;
                        default -> null;
                    }, data.sugarTimer, data, p);
            case FEATHER ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_FEATHER, p, data);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                () -> p.addPotionEffect(classHoldJump);
                        case MINER ->
                                data.diamondsMinedCache >= MINER_FEATHER
                                        ? () -> p.addPotionEffect(classHoldJump)
                                        : null;
                        default -> null;
                    }, data.featherTimer, data, p);
            case PHANTOM_MEMBRANE ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_MEMBRANE, p, data);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                () -> p.addPotionEffect(classHoldMembrane);
                        case MINER ->
                                data.diamondsMinedCache >= MINER_FEATHER
                                        ? () -> p.addPotionEffect(classHoldMembrane)
                                        : null;
                        default -> null;
                    }, data.membraneTimer, data, p);
            case MAGMA_CREAM ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_FRES, p, data);
                        case WARRIOR, MINER ->
                                () -> p.addPotionEffect(classHoldFres);
                        default -> null; // TODO -> miner only works below y 16 until threshold is passed
                    }, data.fresTimer, data, p);
            case ENDER_EYE ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_INVIS, p, data);
                        case WARRIOR, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE, MINER ->
                                () -> p.addPotionEffect(classHoldInvis);
                        default -> null; // TODO -> this only works below y 16 until threshold is passed
                    }, data.invisTimer, data, p);
            case PUFFERFISH ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_PUFFERFISH, p, data);
                        case WARRIOR, MINER ->
                                () -> p.addPotionEffect(classHoldWater);
                        default -> null; // TODO -> this only works below y 16 until threshold is passed
                    }, data.waterTimer, data, p);
            case GOLD_INGOT ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_HASTE, p, data);
                        case WARRIOR ->
                                () -> p.addPotionEffect(classHoldHaste);
                        case MINER ->
                                () -> p.addPotionEffect(data.diamondsMinedCache < MINER_HASTE ? MINER_HOLD_HASTE : MINER_HOLD_HASTE_UPGRADED);
                        default -> null;
                    }, data.hasteTimer, data, p);
            case RAW_GOLD -> {
                if (Objects.equals(data.currentCubecoreClass, MINER)) // TODO -> method-ize this and gold_ingot miner case
                    handleHoldEffect(() -> p.addPotionEffect(data.diamondsMinedCache < MINER_HASTE ? MINER_HOLD_HASTE : MINER_HOLD_HASTE_UPGRADED), data.hasteTimer, data, p);
            }
            case WHEAT ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_WHEAT, p, data);
                        case WARRIOR ->
                                () -> CLASS_PASSIVE_WHEAT.accept(p, p);
                        case MINER ->
                                data.diamondsMinedCache >= MINER_WHEAT
                                        ? () -> CLASS_PASSIVE_WHEAT.accept(p, p)
                                        : null;
                        default -> null;
                    }, data.wheatTimer, data, p);
            case GLISTERING_MELON_SLICE ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                () -> doBardEffect(PASSIVE_MELON, p, data);
                        case WARRIOR ->
                                () -> p.addPotionEffect(classHoldHealth);
                        default -> null;
                    }, data.melonTimer, data, p);

            case IRON_INGOT ->
                    handleHoldEffect(null, data.resistanceTimer, data, p);

            case GHAST_TEAR ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                bardRegenLevel == 0
                                        ? null
                                        : () -> doBardEffect(bardRegenLevel == 1 ? PASSIVE_REGEN1 : PASSIVE_REGEN2, p, data);
                        case WARRIOR ->
                                bardRegenLevel == 0
                                        ? null
                                        : () -> p.addPotionEffect(bardRegenLevel == 1 ? classHoldRegen1 : classHoldRegen2);
                        default -> null;
                    }, data.regenTimer, data, p);
            case BLAZE_POWDER ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD ->
                                bardStrengthLevel == 0
                                        ? null
                                        : () -> doBardEffect(bardStrengthLevel == 1 ? PASSIVE_STRENGTH1 : PASSIVE_STRENGTH2, p, data);
                        case WARRIOR ->
                                bardStrengthLevel == 0 ? null : () -> p.addPotionEffect(bardStrengthLevel == 1 ? classHoldStrength1 : classHoldStrength2);
                        default -> null;
                    }, data.strengthTimer, data, p);

            case INK_SAC ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD, WARRIOR ->
                                !isBardPassiveDebuffingEnabled
                                        ? null :
                                        () -> doBardEffect(PASSIVE_BARD_ENABLED_WEAKNESS, p, data);
                        case ARCHER ->
                                () -> doBardEffect(!isBardPassiveDebuffingEnabled
                                        ? PASSIVE_BARD_ENABLED_WEAKNESS
                                        : PASSIVE_ARCHER_ENABLED_WEAKNESS, p, data);
                        default -> null;
                    }, data.weaknessTimer, data, p);
            case FERMENTED_SPIDER_EYE ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case BARD, WARRIOR ->
                                !isBardPassiveDebuffingEnabled
                                        ? null :
                                        () -> doBardEffect(PASSIVE_BARD_ENABLED_SLOWNESS, p, data);
                        case ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                () -> doBardEffect(!isBardPassiveDebuffingEnabled
                                        ? PASSIVE_ARCHER_DISABLED_SLOWNESS
                                        : PASSIVE_ARCHER_ENABLED_SLOWNESS, p, data);
                        default -> null;
                    }, data.slownessTimer, data, p);
            case SPIDER_EYE ->
                    handleHoldEffect(data.currentCubecoreClass == null ? null : switch (data.currentCubecoreClass) {
                        case WARRIOR ->
                                !isBardPassiveDebuffingEnabled
                                        ? null
                                        : () -> doBardEffect(PASSIVE_BARD_ENABLED_WEAKNESS, p, data);
                        case ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                () -> doBardEffect(!isBardPassiveDebuffingEnabled
                                        ? PASSIVE_ROGUE_DISABLED_POISON
                                        : PASSIVE_ROGUE_ENABLED_POISON, p, data);
                        default -> null;
                    }, data.poisonTimer, data, p);
            case RABBIT_FOOT -> // TODO -> if slow falling enabled + extended de-buffing enabled, apply
                    handleHoldEffect(null, data.fallTimer, data, p);
            case BOWL ->
                    handleHoldEffect(null, data.hungerTimer, data, p);
            case CHARCOAL ->
                    handleHoldEffect(null, data.fatigueTimer, data, p);
            case COAL ->
                    handleHoldEffect(null, data.witherTimer, data, p);
//                    case GLOW_INK_SAC -> {} TODO invis reveal
//            if (data.diamondsMinedCache >= MINER_INK_SAC) {
//                p.sendMessage("damn");
//            }
//                    case FIREWORK_STAR -> {} TODO elytra counter
//                    case PRISMARINE_SHARD -> {} TODO dolphin's grace
//            case PRISMARINE_CRYSTALS ->
            //        case CUBECORE_BARD -> {} // TODO -> impl
        }
    }
    public static void doClassActivate(Player p, PlayerData data, CubecoreClass cubecoreClass) {
        data.currentCubecoreClass = cubecoreClass;
        if (CHASE_CLASSES.contains(cubecoreClass))
            p.addPotionEffect(CLASS_PASSIVE_SPEED);
        switch (cubecoreClass) {
            case ARCHER -> { // total armor: 7/10
                doClassAttributes(p, 6, 319, 336, 315, 273);
                p.sendMessage(ARCHER_LORE_COMPONENT);
            }
            case BARD -> { // total armor: 7.5/10
                doClassAttributes(p, 4, 275, 400, 375, 325);
                p.sendMessage(BARD_LORE_COMPONENT);
            }
            case ROGUE -> { // total armor: 8/10
                doClassAttributes(p, 4, 319, 464, 435, 377);
                p.sendMessage(ROGUE_LORE_COMPONENT);
            }
            case WARRIOR -> { // total armor: 9/10
                doClassAttributes(p, 3, 319, 464, 435, 377); // this should be higher than rogue
//                p.sendMessage(WARRIOR_LORE_COMPONENT); TODO
            }
            case CUBECORE_ROGUE -> { // total armor: 7/10
                doClassAttributes(p, 2, 319, 464, 435, 377);
                p.sendMessage(CUBECORE_ROGUE_LORE_COMPONENT);
            }
            case CUBECORE_ARCHER -> { // total armor: 6/10
                doClassAttributes(p, 5, 231, 336, 315, 273);
//                p.sendMessage(CUBECORE_ARCHER_LORE_COMPONENT); // TODO
            }
            case MINER ->
                    fetchPgCallOptionalT("{? = call get_user_diamond_ores_mined(?, ?)}", Types.INTEGER, new Object[]{data.uuid, POSTGRESQL_SERVER_ID}, Integer.class)
                            .thenAccept(optionalDiamondsMined -> optionalDiamondsMined
                                    .ifPresent(diamondsMined -> {
                                        new BukkitRunnable() {
                                            @Override
                                            public void run() {
                                                if (!Objects.equals(MINER, data.currentCubecoreClass))
                                                    cancel();
                                                else if (p.getY() <= 16) {
                                                    if (diamondsMined >= MINER_Y16_INVIS)
                                                        p.addPotionEffect(MINER_PASSIVE_INVIS);
                                                    if (diamondsMined >= MINER_Y16_FIRE_RESISTANCE)
                                                        p.addPotionEffect(MINER_PASSIVE_FRES);
                                                    if (diamondsMined >= MINER_WHEAT)
                                                        p.addPotionEffect(MINER_PASSIVE_SATURATION);
                                                }
                                            }
                                        }.runTaskTimer(plugin, 0L, 20L);

                                        if (diamondsMined >= MINER_SPEED)
                                            p.addPotionEffect(CLASS_PASSIVE_SPEED);

                                        if (diamondsMined < MINER_HASTE)
                                            p.addPotionEffect(MINER_PASSIVE_HASTE);
                                        else
                                            p.addPotionEffect(MINER_PASSIVE_HASTE_UPGRADED);

                                        p.addPotionEffect(MINER_PASSIVE_NIGHT_VISION);

                                        p.sendMessage(MINER_LORE_COMPONENT); // TODO only get lore first time meme (?)
                                        p.sendMessage(getConsoleComponent("diamonds mined: " + diamondsMined));
                                    }));
        }
    }
    public static void doClassAttributes(Player p, double armor, int helm, int chest, int leg, int boot) {
        p.getAttribute(Attribute.ARMOR).setBaseValue(armor);
        PlayerInventory pi = p.getInventory();
        ItemStack is;
        Damageable imDamageable;
        is = pi.getHelmet();
        imDamageable = (Damageable) is.getItemMeta();
//                imDamageable.setDamage((int) (((double)imDamageable.getDamage() / 77) * 275));
        imDamageable.setMaxDamage((int)(helm * 1.4F));
        is.setItemMeta(imDamageable);
        is = pi.getChestplate();
        imDamageable = (Damageable) is.getItemMeta();
//                imDamageable.setDamage((int) (((double)imDamageable.getDamage() / 112) * 400));
        imDamageable.setMaxDamage((int) (chest * 1.4F));
        is.setItemMeta(imDamageable);
        is = pi.getLeggings();
        imDamageable = (Damageable) is.getItemMeta();
//                imDamageable.setDamage((int) (((double)imDamageable.getDamage() / 105) * 375));
        imDamageable.setMaxDamage((int) (leg * 1.4F));
        is.setItemMeta(imDamageable);
        is = pi.getBoots();
        imDamageable = (Damageable) is.getItemMeta();
//                imDamageable.setDamage((int) (((double)imDamageable.getDamage() / 91) * 325));
        imDamageable.setMaxDamage((int) (boot * 1.4F));
        is.setItemMeta(imDamageable);
    }
    public static void doClassRemove(LivingEntity p, PlayerData data) {
        Collection<PotionEffect> potionEffects = p.getActivePotionEffects();
        potionEffects.remove(CLASS_PASSIVE_SPEED);
        if (data.currentCubecoreClass.equals(MINER)) {
            potionEffects.remove(MINER_PASSIVE_HASTE);
            potionEffects.remove(MINER_PASSIVE_HASTE_UPGRADED);
            potionEffects.remove(MINER_PASSIVE_NIGHT_VISION);
        }
        p.clearActivePotionEffects();
        p.addPotionEffects(potionEffects);

        p.getAttribute(Attribute.ARMOR).setBaseValue(0);

        p.sendMessage(data.currentCubecoreClass + " deactivated");
        data.currentCubecoreClass = null;
    }
}
