package com.memeasaur.potpissersdefault.Util.Kollusion;

import com.memeasaur.potpissersdefault.Classes.PlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;

import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getShulkerTimer;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SHULKER_BOXES;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.KEY_UNCLICKABLE_ITEM;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.RANDOM;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static org.bukkit.potion.PotionEffectType.*;
import static com.memeasaur.potpissersdefault.KollusionState.*;

public class Methods {
    public static boolean isKollusionShulkerLocked(PlayerData data, boolean isSmallBag) {
        return data.shulkerCd < getShulkerTimer(data) &&
                (!isSmallBag ||
                        (data.shulkerCd < (data.combatTag == 0 ? 0 : 10)));
    }
    public static ItemStack getSmallBagGlass() {
        ItemStack is = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta im = is.getItemMeta();
        im.displayName(Component.text(""));
        im.lore(null);
        im.getPersistentDataContainer().set(KEY_UNCLICKABLE_ITEM, PersistentDataType.BOOLEAN, Boolean.TRUE);
        is.setItemMeta(im);
        return is;
    }
    public static ItemStack getKollusionSmallBag() {
        Material material = SHULKER_BOXES.stream().skip(RANDOM.nextInt(SHULKER_BOXES.size())).findAny().get();
        ItemStack is = new ItemStack(material);
        ItemMeta im = is.getItemMeta();
        StringBuilder nameBuilder = new StringBuilder();
        {
            String[] nameParts = material.name().replace("SHULKER_BOX", "SMALL_BAG").toLowerCase().split("_");
            boolean flag = false;
            for (String part : nameParts) {
                if (flag)
                    nameBuilder.append(" ");
                flag = true;
                nameBuilder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        im.displayName(Component.text(nameBuilder.toString()).decoration(TextDecoration.ITALIC, false));
        im.getPersistentDataContainer().set(KEY_KOLLUSION_SMALL_BAG, PersistentDataType.BOOLEAN, Boolean.TRUE);
        is.setItemMeta(im);
        return is;
    }
    public static ItemStack getKollusionGlassBottle(Material material, String bottleTier) {
        ItemStack is = new ItemStack(material);
        ItemMeta im = is.getItemMeta();
        im.displayName(Component.text((material == Material.GLASS_BOTTLE ? "Glass " : "Water ") + bottleTier).decoration(TextDecoration.ITALIC, false));
        im.lore(null);
        if (im instanceof PotionMeta potionMeta)
            potionMeta.setBasePotionType(PotionType.WATER);
        im.getPersistentDataContainer().set(KEY_KOLLUSION_BOTTLE, PersistentDataType.STRING, bottleTier);
        is.setItemMeta(im);
        return is;
    }
    public static boolean handleIsKollusionPotionCooldown(PlayerData data, Player p, Cancellable e, int cooldown) {
        if (data.speedPotTimer.timer != 0) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (potion cd)"));
            return true;
        } else {
            handleScoreboardTimer(data.speedPotTimer, cooldown, data, data.uuid, data.sqliteId);
            return false;
        }
    }
    public static boolean handleIsKollusionDrinkPotionCancelled(PotionType potionType, Player p, Cancellable e) {
        switch (potionType) {
            case SWIFTNESS, STRONG_SWIFTNESS, STRENGTH, STRONG_STRENGTH, REGENERATION, STRONG_REGENERATION, LONG_FIRE_RESISTANCE, LONG_WATER_BREATHING, STRONG_TURTLE_MASTER, TURTLE_MASTER -> {
                if (handleIsKollusionPotionCooldown(playerDataCache.get(p), p, e, SPEED_POT_CD))
                    return true;
            }
            case LONG_SWIFTNESS, LONG_STRENGTH, LONG_REGENERATION, LONG_INVISIBILITY, LONG_TURTLE_MASTER -> {
                if (handleIsKollusionPotionCooldown(playerDataCache.get(p), p, e, SPEED_POT_CD * 2))
                    return true;
            }
        }
        return false;
    }
    public static boolean handleIsKollusionSplashPotionCancelled(PotionType potionType, Player p, Cancellable e) {
        switch (potionType) {
            case POISON, STRONG_POISON, SLOWNESS, WEAKNESS -> {
                if (handleIsKollusionPotionCooldown(playerDataCache.get(p), p, e, SPEED_POT_CD))
                    return true;
            }
            case LONG_POISON, LONG_SLOWNESS, LONG_WEAKNESS -> {
                if (handleIsKollusionPotionCooldown(playerDataCache.get(p), p, e, SPEED_POT_CD * 2))
                    return true;
            }
        }
        return false;
    }
    public static void handleKollusionHealKitDyes(Cancellable e, PlayerData data, ItemStack itemStack, Player p, @Nullable Player p1) {
        e.setCancelled(true);
        data.currentHealKitBuffs.add(itemStack.getType());
        Component appliedMsg = getNormalComponent("applied: " + itemStack.getType());
        p.sendMessage(appliedMsg);
        if (p1 != null)
            p1.sendMessage(appliedMsg);
        if (data.currentHealKitBuffsTimer == null)
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (data.currentHealKitBuffsTimer > 0)
                        data.currentHealKitBuffsTimer--;
                    else {
                        if (p.isOnline())
                            p.sendMessage("your dyes wore off");
                        data.currentHealKitBuffs.clear();
                        data.currentHealKitBuffsTimer = null;
                        cancel();
                        return;
                    }
                }
            }.runTaskTimer(plugin, 20L, 20L);
        if (data.currentHealKitBuffs.contains(Material.SHEARS))
            handleKollusionHealKitDyeEffect(itemStack.getType(), p, data);
        else
            data.currentHealKitBuffsTimer = 4;
        return;
    }
    public static void handleKollusionHealKitDyeEffect(Material material, Player p1, PlayerData data1) {
        switch (material) {
            case RED_DYE -> {
                if (p1.hasPotionEffect(HEALTH_BOOST)) {
                    p1.removePotionEffect(HEALTH_BOOST);
                    p1.addPotionEffect(new PotionEffect(HEALTH_BOOST, 80, 1));
                }
                else
                    p1.addPotionEffect(new PotionEffect(HEALTH_BOOST, 80, 0));
                p1.heal(3);
                data1.bleedingTimers.clear();
                return;
            }
            case LIME_DYE -> {
                p1.addPotionEffect(new PotionEffect(JUMP_BOOST, 80, 1));
                data1.zombieSicknessTimer = null;
                return;
            }
            case PINK_DYE ->
                    p1.addPotionEffect(new PotionEffect(REGENERATION, 80, 1));
            case YELLOW_DYE ->
                    p1.addPotionEffect(new PotionEffect(STRENGTH, 80, 0));
            case ORANGE_DYE ->
                    p1.addPotionEffect(new PotionEffect(FIRE_RESISTANCE, 600, 1));
            case LIGHT_BLUE_DYE ->
                    p1.addPotionEffect(new PotionEffect(SPEED, 80, 2));
            case LIGHT_GRAY_DYE ->
                    p1.addPotionEffect(new PotionEffect(RESISTANCE, 80, 0));
        }
    }
    public static void doMineZItemStack(ItemStack is, int stackSize) {
        if (is != null) {
            ItemMeta im = is.getItemMeta();
            //im.setfood
            im.setMaxStackSize(stackSize);
            is.setItemMeta(im);
        }
    }
    public static void handleKollusionItemStack(ItemStack is, Player p) {
        switch (is.getType()) {
            case APPLE, BROWN_MUSHROOM, RED_MUSHROOM, BOWL, POTATO, BAKED_POTATO, ROTTEN_FLESH, CARROT, BEEF, PORKCHOP, CHICKEN, COD, RABBIT, MUTTON, SALMON ->
                    doMineZItemStack(is, 2);
            case BREAD, WHEAT, COCOA_BEANS ->
                    doMineZItemStack(is, 3);
            case MELON_SLICE, FIRE_CHARGE ->
                    doMineZItemStack(is, 4);
            case BEETROOT, TROPICAL_FISH, POISONOUS_POTATO, SWEET_BERRIES, GLOW_BERRIES ->
                    doMineZItemStack(is, 6);
            case COOKIE, TIPPED_ARROW ->
                    doMineZItemStack(is, 8);
            case DRIED_KELP, RAW_IRON, RAW_GOLD->
                    doMineZItemStack(is, 9);
            case GLASS_BOTTLE ->
                    doMineZItemStack(is, 64);
            case RED_SHULKER_BOX,
                 SHULKER_BOX,
                 BLUE_SHULKER_BOX,
                 BLACK_SHULKER_BOX,
                 YELLOW_SHULKER_BOX,
                 BROWN_SHULKER_BOX,
                 LIME_SHULKER_BOX,
                 GRAY_SHULKER_BOX,
                 LIGHT_GRAY_SHULKER_BOX,
                 MAGENTA_SHULKER_BOX,
                 GREEN_SHULKER_BOX,
                 WHITE_SHULKER_BOX,
                 ORANGE_SHULKER_BOX,
                 PINK_SHULKER_BOX,
                 PURPLE_SHULKER_BOX,
                 CYAN_SHULKER_BOX,
                 LIGHT_BLUE_SHULKER_BOX ->
                    handleKollusionShulkers(p, playerDataCache.get(p));
            case ARROW, SPECTRAL_ARROW ->
                    doMineZItemStack(is, 16);
            default -> {
                if (!is.getType().isAir()) // this is beyond retarded
                    doMineZItemStack(is, 1);
            }
        }
    }
    public static void handleKollusionShulkers(Player p, PlayerData data) {
        SCHEDULER.runTaskLater(plugin, () -> {
            long shulkerCount = Arrays.stream(p.getInventory().getContents())
                    .filter(item -> item != null && SHULKER_BOXES.contains(item.getType()))
                    .limit(7)
                    .count();
            Collection<PotionEffect> activePotionEffects = p.getActivePotionEffects();
            p.clearActivePotionEffects();
            if (data.shulkerSlowness != null)
                activePotionEffects.remove(data.shulkerSlowness);
            if (shulkerCount > 1) {
                PotionEffect shulkerSlowness = KOLLUSION_SHULKER_SLOWNESS_MAP.get(shulkerCount);
                data.shulkerSlowness = shulkerSlowness;
                activePotionEffects.add(shulkerSlowness);
                p.sendMessage(getDangerComponent("your inventory is over-encumbered"));
            }
            p.addPotionEffects(activePotionEffects);
        }, 1L);
    }
    public static void handleKollusionGiant(Zombie zombie) {
        zombie.setCanPickupItems(false);
        zombie.getPersistentDataContainer().set(KEY_KOLLUSION_GIANT, PersistentDataType.BOOLEAN, Boolean.TRUE);
        zombie.setShouldBurnInDay(false);
        zombie.setAdult();
        zombie.setSilent(true);
        zombie.getEquipment().clear();
        zombie.customName(Component.text("Giant"));

        double giantScale = zombie.getAttribute(Attribute.SCALE).getBaseValue() * 6;
        zombie.getAttribute(Attribute.SCALE).setBaseValue(giantScale);

        double giantHealth = zombie.getAttribute(Attribute.MAX_HEALTH).getBaseValue() * 6;
        zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(giantHealth);
        zombie.setHealth(giantHealth);

//                    double giantSpeed = (zombie.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).getBaseValue() + .345) / 2;
        zombie.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(.345);

        double giantArmor = zombie.getAttribute(Attribute.ARMOR).getBaseValue() * 6;
        zombie.getAttribute(Attribute.ARMOR).setBaseValue(giantArmor);

        double giantJumpStrength = zombie.getAttribute(Attribute.JUMP_STRENGTH).getBaseValue() * 2;
        zombie.getAttribute(Attribute.JUMP_STRENGTH).setBaseValue(giantJumpStrength);

        zombie.getAttribute(Attribute.KNOCKBACK_RESISTANCE).setBaseValue(1);
        zombie.getAttribute(Attribute.STEP_HEIGHT).setBaseValue(3);

        Location giantSpawnLocation = new Location(zombie.getWorld(), zombie.getX(), 384, zombie.getZ());
        zombie.setRemoveWhenFarAway(false);
        zombie.teleport(giantSpawnLocation);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (zombie.isOnGround()) {
                    zombie.setRemoveWhenFarAway(true);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    public static void handleKollusionGiantStomp(Zombie zombie) {
        zombie.setJumping(true);
        new BukkitRunnable() {
            boolean hasJumped = false;
            @Override
            public void run() {
                if (!zombie.isOnGround()) {
                    hasJumped = true;
                    zombie.setJumping(false);
                }
                if (hasJumped && zombie.isOnGround()) {
//                                        zombie.setInvulnerable(true);

                    giantStomp = new HashSet<>();
                    double x = zombie.getBoundingBox().getCenterX();
                    double z = zombie.getBoundingBox().getCenterZ();
                    double y = zombie.getBoundingBox().getMinY();
                    Location explosionLocation = new Location(zombie.getWorld(), x, y, z);
                    zombie.getWorld().createExplosion(explosionLocation, 8, false, true);
                    giantStomp = null;
//                                        zombie.setInvulnerable(false);
                    cancel();
                    return;
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
    public static void handleKollusionSickness(Player player) {
        PlayerData data = playerDataCache.get(player);
        if (data.zombieSicknessTimer == null) {
            player.sendMessage(getDangerComponent("you don't feel so good"));
            data.zombieSicknessTimer = 0;
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (data.zombieSicknessTimer == null) {
                        cancel();
                        return;
                    }
                    data.zombieSicknessTimer++;
//                         TODO   player.spawnParticle(Particle.);
                    if (data.zombieSicknessTimer + RANDOM.nextInt(16) >= 30) {
                        player.damage(RANDOM.nextInt(3));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 80, 0));
                        player.sendMessage(getDangerComponent("your infection is killing you, you need antibiotics"));
                        data.zombieSicknessTimer = 0;
                    }
                }
            }.runTaskTimer(plugin, 20L, 20L);
        }
    }
    public static void handleKollusionHydrationLevelTask(Player p) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!p.isOnline()) {
                    cancel();
                    return;
                }
                else if (p.getLevel() == 0)
                    p.setLevel(20);
                if (p.getLevel() == 20) {
                    cancel();
                    return;
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
