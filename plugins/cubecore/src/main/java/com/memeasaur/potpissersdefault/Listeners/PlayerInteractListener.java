package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import org.bukkit.Material;
import com.memeasaur.potpissersdefault.Classes.*;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import net.kyori.adventure.text.Component;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.*;
import org.bukkit.block.data.Attachable;
import org.bukkit.block.sign.Side;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getShulkerTimer;
import static com.memeasaur.potpissersdefault.Classes.BardEffect.*;
import static com.memeasaur.potpissersdefault.Classes.CubecoreClass.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Sounds.CLASS_ACTIVE_SOUND;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Item.Constants.KEY_SERVER_COMPASS;
import static com.memeasaur.potpissersdefault.Util.Item.Constants.SERVER_COMPASS_INVENTORY;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.PHANTOM_BLADE_CD;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Methods.doLoneSwordEffects;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Methods.doPluviasStormEffects;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.handleLootChestBreak;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.KEY_CUBECORE_CHEST;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataIntVoid;
import java.util.List;
import java.util.stream.Stream;

import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handleIsRestrictedMovementKothCheck;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.PotionEffects.*;
import static com.memeasaur.potpissersdefault.ModeConstants.CLAIM_UN_CLICKABLE_BLOCKS;

public class PlayerInteractListener implements Listener {
    @EventHandler
    void onPlayerInteract(PlayerInteractEvent e) {
        Block block = e.getClickedBlock();
        if (e.getAction().isRightClick()) {
            Player p = e.getPlayer();
            if (!p.getGameMode().isInvulnerable() && block != null && e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                Object blockClaim = getClaim(new ClaimCoordinate(block));
                Material blockType = block.getType();

                // Cubecore start
                if (CLAIM_UN_CLICKABLE_BLOCKS.contains(blockType) && blockClaim instanceof UUID factionUUID) {
                    if (!raidableFactionsCacheContains(factionUUID)) {
                        if (!(playerDataCache.get(p).getNullableFaction() instanceof FactionData factionData) || !factionData.uuid.equals(factionUUID)) { // TODO blockMaturation meme. ie newly placed doors etc can be opened
                            e.setCancelled(true);
                            return;
                        }
                        else {
                            BlockState blockState = block.getState();
                            if (blockState instanceof DoubleChest doubleChest) {
                                if (doubleChest.getLeftSide() instanceof InventoryHolder inventoryHolder && inventoryHolder.getInventory().getLocation() instanceof Location location && handleSubclaimSignCheck(location.getBlock(), p, e))
                                    return;
                                else if (doubleChest.getRightSide() instanceof InventoryHolder inventoryHolder && inventoryHolder.getInventory().getLocation() instanceof Location location && handleSubclaimSignCheck(location.getBlock(), p, e))
                                    return;
                            }
                            else if (blockState instanceof InventoryHolder) {
                                if (handleSubclaimSignCheck(block, p, e))
                                    return;
                            }
                        }
                    }
                }
                // Cubecore end
                switch (blockType) {
                    case CHEST -> {
                        Chest chest = (Chest) block.getState();
                        PersistentDataContainer persistentDataContainer = chest.getPersistentDataContainer();
                        if ((persistentDataContainer.has(KEY_CUBECORE_CHEST) && !blockClaim.equals(WILDERNESS_CLAIM) && !playerDataCache.get(p).currentClaim.equals(SPAWN_CLAIM))
                                || persistentDataContainer.has(KEY_SUPPLY_DROP_LOCKED_CHEST)) {
                            e.setCancelled(true);
                            return;
                        }
                    }
                    // Shulker cd start
                    case SHULKER_BOX, ENDER_CHEST, RED_SHULKER_BOX,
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
                         LIGHT_BLUE_SHULKER_BOX -> {
                        PlayerData data = playerDataCache.get(p);
                        data.shulkerLocation = new LocationCoordinate(block);
                        if (data.shulkerCd < getShulkerTimer(data)) {
                            e.setCancelled(true);
                            if (data.shulkerTimerTask instanceof BukkitTask task && !task.isCancelled()) {
                                p.sendMessage(getDangerComponent("cancelled (shulker timer)"));
                                return;
                            }
                            else {
                                data.shulkerCd = Math.max(data.shulkerCd, data.logoutTeleportTimer);
                                doShulkerActionBarMsg(p, data);
                                data.shulkerTimerTask = new BukkitRunnable() {
                                    CompletableFuture<Void> saveTimerQuery = fetchUpdatePlayerDataIntVoid("shulker_cd", data.shulkerCd, data.sqliteId);
                                    @Override
                                    public void run() {
                                        data.shulkerCd++;
                                        if (data.shulkerCd >= getShulkerTimer(data)) {
                                            p.sendActionBar(Component.text(""));
                                            saveTimerQuery
                                                    .thenRun(() -> fetchUpdatePlayerDataIntVoid("shulker_cd", data.shulkerCd, data.sqliteId));
                                            cancel();
                                        }
                                        else {
                                            doShulkerActionBarMsg(p, data);
                                            if (saveTimerQuery.isDone())
                                                saveTimerQuery = fetchUpdatePlayerDataIntVoid("shulker_cd", data.shulkerCd, data.sqliteId);
                                        }
                                    }
                                }.runTaskTimer(plugin, 20L, 20L);
                            }
                        }
                    }
                    // Shulker cd end
                }
            }
            else {
                // Grapple start
                ItemStack is = e.getItem();
                if (is != null) { // TODO instanceof
                    switch (is.getType()) {
                        // Movement cooldown start
                        case BOW -> {
                            if (is.getEnchantmentLevel(Enchantment.PUNCH) > 0 && playerDataCache.get(p).movementTimer.timer != 0) {
                                e.setCancelled(true);
                                p.sendActionBar(getDangerComponent("movement cd active"));
                                return;
                            }
                        }
                        // Movement cooldown end

                        // Server switcher start
                        case COMPASS, RECOVERY_COMPASS -> {
                            if (is.getPersistentDataContainer().has(KEY_SERVER_COMPASS))
                                p.openInventory(SERVER_COMPASS_INVENTORY);
                        }
                        // Server switcher end

                        // Cubecore start
                        case GOLDEN_APPLE -> {
                            PlayerData data = playerDataCache.get(p);
                            ScoreboardTimer gappleTimer = data.gappleTimer;
                            if (gappleTimer.timer > 2 && gappleTimer.optionalSpamBuffer < 2) {
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                            }
                        }
                        case ENCHANTED_GOLDEN_APPLE -> {
                            PlayerData data = playerDataCache.get(p);
                            ScoreboardTimer scoreboardTimer = data.oppleTimer;
                            if (scoreboardTimer.timer > 2 && scoreboardTimer.optionalSpamBuffer < 2) {
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                            }
                        }
                        case TRIDENT -> {
                            PlayerData data = playerDataCache.get(p);
                            if (is.containsEnchantment(Enchantment.RIPTIDE)) {
                                if (data.movementTimer.timer > 2) {
                                    e.setCancelled(true);
                                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                                    return;
                                }
                                else if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
                                    return;
                            }
                        }
                        case SHIELD -> {
                            PlayerData data = playerDataCache.get(p);
                            if (data.movementTimer.timer != 0) {
                                e.setCancelled(true);
                                e.getPlayer().sendMessage(getDangerComponent("shield disabled (movement cd)"));
                                return;
                            }
                        }
                        case CHORUS_FRUIT -> {
                            PlayerData data = playerDataCache.get(p);
                            if (data.movementTimer.timer > 2 && data.movementTimer.optionalSpamBuffer < 2) {
                                if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
                                    return;
                                // TODO toClaim ?
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("movement cd active"));
                                return;
                            }
                        }
                        case HONEY_BOTTLE -> {
                            PlayerData data = playerDataCache.get(p);
                            if (data.gappleTimer.timer > 2 && data.gappleTimer.optionalSpamBuffer < 2) {
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (crapple cd)"));
                                return;
                            }
                        }
                        case MILK_BUCKET -> {
                            PlayerData data = playerDataCache.get(p);
                            if (is.getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE) && data.antidoteMilkTimer.timer > 2) { // TODO milkcdbuffer
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (antidoteMilk cd"));
                                return;
                            }
                        }
                        case TOTEM_OF_UNDYING -> {
//                            if (!is.getItemMeta().getFood().equals(totemFoodComponent)) {
//                                ItemMeta im = is.getItemMeta();
//                                im.setFood(totemFoodComponent); TODO (?)
//                                is.setItemMeta(im);
//                            }
                        }
                        case ELYTRA -> {
                            if (playerDataCache.get(p).movementTimer.timer != 0) {
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (movementCd)"));
                                return;
                            }
                        }
                        case COW_SPAWN_EGG -> {
                            if (block != null && block.getType().equals(Material.SPAWNER) && is.getPersistentDataContainer().has(KEY_STARTER_COW_EGG)) {
                                e.setCancelled(true);
                                p.sendMessage(getDangerComponent("cancelled (starter cow egg)"));
                                return;
                            }
                        }
                        // Cubecore end
                    }

                    // Cubecore start
                    PlayerData data = playerDataCache.get(p);
                    if (data.currentCubecoreClass != null)
                        switch (is.getType()) {
                            case SUGAR -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.sugarTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_SUGAR, is);
                                    case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                            handleClassActive(data.sugarTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, classActiveSpeed), is);
                                    case MINER -> {
                                        if (data.diamondsMinedCache >= MINER_SPEED)
                                            handleClassActive(data.sugarTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveSpeed), is);
                                    }
                                }
                            }
                            case FEATHER -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.featherTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_FEATHER, is);
                                    case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                            handleClassActive(data.featherTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveJump)), is);
                                    case MINER -> {
                                        if (data.diamondsMinedCache >= MINER_FEATHER)
                                            handleClassActive(data.featherTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveJump)), is);
                                    }
                                }
                            }
                            case PHANTOM_MEMBRANE -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.membraneTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_MEMBRANE, is);
                                    case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                            handleClassActive(data.membraneTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveMembrane)), is);
                                    case MINER -> {
                                        if (data.diamondsMinedCache >= MINER_FEATHER)
                                            handleClassActive(data.membraneTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveMembrane)), is);
                                    }
                                }
                            }
                            case GHAST_TEAR -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.regenTimer, data, BARD_ACTIVE_CD * 3, p, bardRegenLevel == 0
                                                    ? ACTIVE_REGEN0
                                                    : bardRegenLevel == 1
                                                    ? ACTIVE_REGEN1
                                                    : ACTIVE_REGEN2, is);
                                    case WARRIOR ->
                                            handleClassActive(data.regenTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, bardRegenLevel == 0
                                                    ? classActiveRegen0
                                                    : bardRegenLevel == 1
                                                    ? classActiveRegen1
                                                    : classActiveRegen2), is);
                                }
                            }
                            case MAGMA_CREAM -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.fresTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_FRES, is);
                                    case WARRIOR, MINER ->
                                            handleClassActive(data.fresTimer, data, CLASS_EXTENDED_ACTIVE_DURATION, p, () -> handleActivePotionEffect(p, classActiveFres), is);
                                }
                            }
                            case ENDER_EYE -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.invisTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_INVIS, is);
                                    case WARRIOR, ROGUE, ARCHER, CUBECORE_ROGUE, MINER ->
                                            handleClassActive(data.invisTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveInvis), is);
                                }
                            }
                            case PUFFERFISH -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.waterTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_PUFFERFISH, is);
                                    case WARRIOR, MINER ->
                                            handleClassActive(data.waterTimer, data, CLASS_EXTENDED_ACTIVE_DURATION, p, () -> handleActivePotionEffect(p, classActiveWater), is);
                                }
                            }
                            case GOLD_INGOT -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.hasteTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_HASTE, is);
                                    case WARRIOR ->
                                            handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveHaste), is);
                                    case MINER ->
                                            handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, data.diamondsMinedCache > MINER_HASTE ? MINER_ACTIVE_HASTE_UPGRADED : MINER_ACTIVE_HASTE), is);
                                }
                            }
                            case RAW_GOLD -> {
                                if (Objects.equals(data.currentCubecoreClass, MINER))
                                    handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, data.diamondsMinedCache > MINER_HASTE ? MINER_ACTIVE_HASTE_UPGRADED : MINER_ACTIVE_HASTE), is);
                            }
                            case IRON_INGOT -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.resistanceTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_RESISTANCE, is);
                                    case WARRIOR ->
                                            handleClassActive(data.resistanceTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, classActiveResistance), is);
                                }
                            }
                            case BLAZE_POWDER -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.strengthTimer, data, BARD_ACTIVE_CD * 2, p, bardStrengthLevel == 0
                                                    ? ACTIVE_STRENGTH0
                                                    : bardStrengthLevel == 1
                                                    ? ACTIVE_STRENGTH1
                                                    : ACTIVE_STRENGTH2, is);
                                    case WARRIOR ->
                                            handleClassActive(data.strengthTimer, data, BARD_ACTIVE_CD * 4, p, () -> handleActivePotionEffect(p, bardStrengthLevel == 0
                                                    ? classActiveStrength0
                                                    : bardStrengthLevel == 1
                                                    ? classActiveStrength1
                                                    : classActiveStrength2), is);
                                }
                            }
                            case WHEAT -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.wheatTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_WHEAT, is);
                                    case WARRIOR ->
                                            handleClassActive(data.wheatTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveWheat), is);
                                    case MINER -> {
                                        if (data.diamondsMinedCache >= MINER_WHEAT)
                                            handleClassActive(data.wheatTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveWheat), is);
                                    }
                                }
                            }
                            case GLISTERING_MELON_SLICE -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.melonTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_MELON, is);
                                    case WARRIOR ->
                                            handleClassActive(data.melonTimer, data, CLASS_ACTIVE_CD * 3, p, () -> {
                                                int currentHealthBoost = p.getPotionEffect(PotionEffectType.HEALTH_BOOST) instanceof PotionEffect potionEffect ? potionEffect.getAmplifier() + 1 : 0;
                                                p.setHealth(Math.min(p.getHealth() + 4, 20 + currentHealthBoost * 2));
                                                p.getWorld().playSound(p, CLASS_ACTIVE_SOUND, 1F, 1F);
                                            }, is);
                                }
                            }
                            case INK_SAC -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD, WARRIOR ->
                                            handleBardActive(data.weaknessTimer, data, BARD_ACTIVE_CD * 3, p, !isWeaknessEnabled
                                                    ? ACTIVE_BARD_WEAKNESS0
                                                    : ACTIVE_BARD_WEAKNESS1, is);
                                }
                            }
                            case FERMENTED_SPIDER_EYE -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD, WARRIOR ->
                                            handleBardActive(data.slownessTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_BARD_SLOWNESS, is);
                                    case ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                            handleBardActive(data.slownessTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ARCHER_SLOWNESS, is);
                                }
                            }
                            case BOWL -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD ->
                                            handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_BARD_HUNGER, is);
                                    case WARRIOR ->
                                            handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_BARD_HUNGER, is);
                                    case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER, ARCHER ->
                                            handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_ROGUE_HUNGER, is);
                                }
                            }
                            case CHARCOAL -> {
                                switch (data.currentCubecoreClass) {
                                    case BARD, WARRIOR ->
                                            handleBardActive(data.fatigueTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_BARD_FATIGUE, is);
                                    case MINER -> {} // TODO impl
                                }
                            }
                            case SPIDER_EYE -> {
                                switch (data.currentCubecoreClass) {
                                    case WARRIOR ->
                                            handleBardActive(data.poisonTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_POISON, is);
                                    case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER -> // TODO -> cubecoreArcher diff cooldown ?
                                            handleBardActive(data.poisonTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_POISON, is);
                                }
                            }
                            case COAL -> {
                                switch (data.currentCubecoreClass) {
                                    case WARRIOR ->
                                            handleBardActive(data.witherTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_WITHER, is);
                                    case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER ->
                                            handleBardActive(data.witherTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_WITHER, is);
                                }
                            }
                            case RABBIT_FOOT -> {
                                switch (data.currentCubecoreClass) {
                                    case WARRIOR ->
                                            handleBardActive(data.fallTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_SLOW_FALLING, is);
                                    case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER ->
                                            handleBardActive(data.fallTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_SLOW_FALLING, is);
                                }
                            }
//                                case PRISMARINE_CRYSTALS -> {} // TODO
//                                case PRISMARINE_SHARD -> {} // TODO
                            //                    case GLOW_INK_SAC -> {
                            //                    case GLOW_INK_SAC -> {
                            //                                        if (data.diamondOresMined >= MINER_INK_SAC) {
                            //                                            p.sendMessage("damn");
                            //                                        }
                            //                                    }} TODO invis reveal
//                    case FIREWORK_STAR -> {} elytra counter
                        }
                    // Cubecore end
                    // Cubecore swords start
                    if (is.getPersistentDataContainer().has(KEY_EVENT_SWORD)) {
                        String eventSwordType = is.getPersistentDataContainer().getOrDefault(KEY_EVENT_SWORD, PersistentDataType.STRING, "null");
                        switch (eventSwordType) {
                            case LEGENDARY_SWORD_PHANTOM_BLADE ->
                                    handlePhantomBladeEffect(p, e, is);
                            case LEGENDARY_SWORD_AGNIS_RAGE -> {
                                // applies agni's rage effect on next attack
                            }
                            case LEGENDARY_SWORD_LONE_SWORD -> {
                                String eventSwordCooldownString = is.getPersistentDataContainer().get(KEY_EVENT_SWORD_COOLDOWN, PersistentDataType.STRING);
                                if (eventSwordCooldownString != null && LocalDateTime.now().isBefore(LocalDateTime.parse(eventSwordCooldownString))) {
                                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                                    return;
                                }
                                else {
                                    ItemMeta itemMeta = is.getItemMeta();
                                    itemMeta.getPersistentDataContainer().set(KEY_EVENT_SWORD_COOLDOWN, PersistentDataType.STRING, LocalDateTime.now().plusMinutes(3).toString());
                                    is.setItemMeta(itemMeta);

                                    p.addPotionEffect(LONE_SWORD_HEALTH_BOOST);
                                    p.addPotionEffect(LONE_SWORD_REGENERATION);
                                    doLoneSwordEffects(p);
                                }
                            }
                            case LEGENDARY_SWORD_PLUVIAS_STORM -> {
                                String eventSwordCooldownString = is.getPersistentDataContainer().get(KEY_EVENT_SWORD_COOLDOWN, PersistentDataType.STRING);
                                if (eventSwordCooldownString != null && LocalDateTime.now().isBefore(LocalDateTime.parse(eventSwordCooldownString))) {
                                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                                    return;
                                }
                                else {
                                    ItemMeta itemMeta = is.getItemMeta();
                                    itemMeta.getPersistentDataContainer().set(KEY_EVENT_SWORD_COOLDOWN, PersistentDataType.STRING, LocalDateTime.now().plusMinutes(3).toString());
                                    is.setItemMeta(itemMeta);

                                    p.setFoodLevel(Math.min(p.getFoodLevel() + 5, 20));
                                    p.setSaturation(Math.min(p.getSaturation() + 6, 20));
                                    doPluviasStormEffects(p, 11);
                                }
                            }
                        }
                    }
                    // Cubecore swords end
                }
                // Grapple end
            }
        }
        // LootChest start
        else {
            // LootChest start
            if (block != null && block.getState() instanceof Chest chest) {
                if (lootChestsCache.containsKey(new LocationCoordinate(block)))
                    handleLootChestBreak(block, chest, null);
                else {
                    PersistentDataContainer persistentDataContainer = chest.getPersistentDataContainer();
                    if (persistentDataContainer.get(KEY_SUPPLY_DROP_CHEST, PersistentDataType.INTEGER) instanceof Integer id)
                        handleLootChestBreak(block, chest, Map.entry(id, playerDataCache.get(e.getPlayer())));
                }
            }
            // LootChest end
            // Cubecore swords start
            if (e.getItem() instanceof ItemStack is) {
                Player p = e.getPlayer();
                if (is.getPersistentDataContainer().has(KEY_EVENT_SWORD)) {
                    String eventSwordType = is.getPersistentDataContainer().getOrDefault(KEY_EVENT_SWORD, PersistentDataType.STRING, "null");
                    switch (eventSwordType) {
                        case LEGENDARY_BOW_PHANTOM_BOW ->
                                handlePhantomBladeEffect(p, e, is);
                    }
                }
            }
            // Cubecore swords end
        }
        // LootChest end

        // Cubecore start
        if (e.getAction().equals(Action.PHYSICAL)) {
            if (block != null && isUnbreakableClaim(getClaim(new ClaimCoordinate(block)), playerDataCache.get(e.getPlayer()))) {
                e.setCancelled(true);
                return;
            }
        }
        // Cubecore end
    }
    // Cubecore swords start
    void handlePhantomBladeEffect(Player p, Cancellable e, ItemStack is) {
        PlayerData data = playerDataCache.get(p);
        ScoreboardTimer movementTimer = data.movementTimer;
        if (movementTimer.timer != 0) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (movement cooldown)"));
            return;
        } else {
            handleScoreboardTimer(data.movementTimer, PHANTOM_BLADE_CD, data, data.uuid, data.sqliteId);
            is.damage(8, p);
            p.setVelocity(p.getVelocity().add(p.getLocation().getDirection().multiply(1.3F))); // TODO -> use get-block thing
            p.getWorld().playSound(p, Sound.ENTITY_BREEZE_SLIDE, 1F, 1F);
            p.getWorld().spawnParticle(Particle.SWEEP_ATTACK, p.getLocation(), 3);
        }
    }
    // Cubecore swords end

    void doShulkerActionBarMsg(Player p, PlayerData data) {
        p.sendActionBar(Component.text("shulker (" + (int) p.getLocation().distance(data.shulkerLocation.toLocation()) + ") access in " + (getShulkerTimer(data) - data.shulkerCd)));
    }
    public static void doEnchantmentUpdate(ItemStack is, Enchantment enchantment, int enchantmentMaxLevel, Player p, Cancellable e) {
        if (enchantmentMaxLevel == 0)
            is.removeEnchantment(enchantment);
        else {
            HashMap<Enchantment, Integer> enchantments = new HashMap<>(is.getEnchantments());
            enchantments.put(enchantment, enchantmentMaxLevel);
            is.removeEnchantments();
            is.addEnchantments(enchantments);
        }
        p.sendMessage(getDangerComponent(enchantment.getKey().getKey() + " reduced"));
        p.getWorld().playSound(p, Sound.BLOCK_ANVIL_USE, 1, 1);
        if (e != null)
            e.setCancelled(true);
    }

    // Cubecore start
    boolean handleSubclaimSignCheck(Block block, Player p, Cancellable e) {
        for (Block blockIteration : List.of(block.getRelative(BlockFace.NORTH), block.getRelative(BlockFace.SOUTH), block.getRelative(BlockFace.EAST), block.getRelative(BlockFace.WEST), block.getRelative(BlockFace.UP)))
            if (blockIteration instanceof Sign sign && ((Attachable)sign).isSupported(block) && sign.getPersistentDataContainer().get(KEY_SUBCLAIM, PersistentDataType.STRING) != null && Stream.concat(sign.getSide(Side.BACK).lines().stream(), sign.getSide(Side.FRONT).lines().stream()).noneMatch(line -> PlainTextComponentSerializer.plainText().serialize(line).contains(p.getName()))) {
                e.setCancelled(true);
                return true;
            } // TODO -> officer+
        return false;
    }
    // Cubecore end
}