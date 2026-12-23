package com.memeasaur.potpissersdefault;

import com.memeasaur.potpissersdefault.Commands.Party.PartyCommands;
import com.memeasaur.potpissersdefault.Classes.AbstractPartyData;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import com.memeasaur.potpissersdefault.Commands.PotpissersOpCommands;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import static com.memeasaur.potpissersdefault.PotpissersDefault.MINEZ_SERVER_ID;
import java.sql.*;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Crypto.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import java.util.function.Supplier;
import java.util.List;
import com.memeasaur.potpissersdefault.Commands.Party.PartyTabCompleter;
import org.bukkit.event.player.PlayerRespawnEvent;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.handleKollusionHydrationLevelTask;
import org.bukkit.entity.FishHook;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.entity.Entity;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KEY_KOLLUSION_ANIMAL;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KOLLUSION_PASSIVE_MOBS;
import org.bukkit.event.player.PlayerQuitEvent;
import com.memeasaur.potpissersdefault.Classes.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import static com.memeasaur.potpissersdefault.Listeners.KollusionListeners.KOLLUSION_ARMOR_HELMETS;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.CraftingInventory;
import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.FireworkEffect;
import org.bukkit.entity.Firework;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KOLLUSION_EXHAUSTION_NOISE_EXEMPT_REASONS;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.block.BrewingStand;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KOLLUSION_FREE_BREWING_MATERIALS;
import org.bukkit.block.ShulkerBox;
import org.bukkit.inventory.Inventory;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KEY_KOLLUSION_SMALL_BAG;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.isKollusionShulkerLocked;
import org.bukkit.entity.HumanEntity;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.handleKollusionItemStack;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.block.Sign;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.*;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerDropItemEvent;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.handleKollusionShulkers;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.persistence.PersistentDataType;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.getSmallBagGlass;
import org.bukkit.event.block.BlockBreakEvent;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.*;
import org.bukkit.event.entity.EntityDamageEvent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.RANDOM;
import com.memeasaur.potpissersdefault.Classes.LoggerData;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KEY_KOLLUSION_GIANT;
import org.bukkit.Bukkit;
import io.papermc.paper.event.player.AsyncChatEvent;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionType;
import org.bukkit.*;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import static org.bukkit.potion.PotionEffectType.*;

public class ModeHooks {
    public static void handleModeCommand(String commandName, Player p, PlayerData data) {
    }
    public static AbstractPartyData[] getModePartyData(String commandName, PlayerData data) {
        return null;
    }
    public static boolean handleModeCreateCommand(Command command, String[] args, AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p) {
        return false;
    }
    public static CompletableFuture<? extends Optional<? extends AbstractPartyData>> fetchModeExistingParty(AbstractPartyData[] mutableAbstractPartyData, OfflinePlayer offlinePlayerArg) {
        return null;
    }
    public static boolean handleModeJoinedParty(AbstractPartyData abstractPartyData, PlayerData data, Player p) {
        return false;
    }
    public static void handleModeWhoCommand(PartyCommands commands, String[] args, PlayerData data, Player p) {
    }
    public static boolean handleModeSubcommand(PartyCommands commands, Command command, String[] args, AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p) {
        return false;
    }
    public static void handleSoloFocus(OfflinePlayer offlinePlayerArg, Player p, String commandName) {
        p.sendMessage(getFocusComponent(p.getName() + " has /" + commandName + "'d " + offlinePlayerArg.getName()));
    }
    public static void handlePartyFocus(AbstractPartyData abstractPartyData, OfflinePlayer offlinePlayerArg, Player p, String commandName) {
        executeNetworkPartyMessage(abstractPartyData.uuid, fetchNonnullPartyName(abstractPartyData.uuid), getFocusComponent(p.getName() + " has /" + commandName + "'d " + offlinePlayerArg.getName()));
    }
    public static CompletableFuture<Boolean> fetchIsUserOnModeRoster(AbstractPartyData partyData, OfflinePlayer offlinePlayerArg, UUID partyUuid) {
        return null;
    }
    public static boolean createModePartyForInvite(AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p, CompletableFuture<AbstractPartyData> futureParty) {
        return false;
    }
    public static boolean handleModePlayerCommand(PotpissersOpCommands commands, String commandName, Player p, String[] args) {
        switch (commandName) {
            case "setmzchest" -> {
                commands.handleUpsertLootTableChestCommand(p, args[0], MINEZ_SERVER_ID);
                return true;
            }
            case "unsetmzchest" -> {
                commands.handleDeleteLootTableChestCommand(p, MINEZ_SERVER_ID);
                return true;
            }
        }
        return false;
    }
    public static BlockFace getLootChestDirection(Block block) {
        return block.getBlockData() instanceof Directional directional ? directional.getFacing() : null;
    }
    public static CompletableFuture<Boolean> fetchUserIsBandit(UUID uuid, String address) {
        return fetchPgCallNonnullT("{? = CALL get_user_is_bandit(?, ?, ?)}", Types.BOOLEAN, new Object[]{uuid, POSTGRESQL_SERVER_ID, getHmacBytes(CURRENT_BANDITS_IP_HMAC_KEY, address)}, Boolean.class);
    }
    public static void handleModeScoreboardTimerTick(ScoreboardTimer scoreboardTimer) {
    }
    public static boolean isUnbreakableClaim(Object blockClaim) {
        return true;// Kollusion !blockClaim.equals(WILDERNESS_CLAIM);
    }
    public static CompletableFuture<Optional<UUID>> handleModeMainPartyUUID(UUID playerUUID, CompletableFuture<Optional<UUID>> futureOptionalNetworkPartyUUID) {
        return futureOptionalNetworkPartyUUID;
    }
    public static CompletableFuture<String> handleModePartyName(UUID partyUuid, Supplier<CompletableFuture<String>> futureName) {
        return futureName.get();
    }
    public static String getModeKitName(Player p, String[] strings, String defaultKitName) {
        // Kollusion start
        if (strings.length > 0)
            p.sendMessage("?");
        // Kollusion end
        String kitName = defaultKitName; // Kollusion strings.length > 0 ? strings[0] : defaultKitName;
        return kitName;
    }
    public static boolean handleModeClaimCommand(String commandName, Player p) {
        return false;
    }
    public static List<String> handleModeTabComplete(PartyTabCompleter commands, String commandName, String[] strings) {
        return null;
    }
    public static void handleModeUnallied(AbstractPartyData party, UUID uuid) {
    }
    public static void handleModeUnenemied(AbstractPartyData party, UUID uuid) {
    }
    public static void handleModeAllied(AbstractPartyData party, UUID uuid) {
    }
    public static void handleModeEnemied(AbstractPartyData party, UUID uuid) {
    }
    public static void handleModeRespawn(PlayerRespawnEvent e) {
        // Kollusion start
        handleKollusionHydrationLevelTask(e.getPlayer());
        // Kollusion end
    }
    public static boolean handleModeReelIn(FishHook hook, PlayerFishEvent e, Player p) {
        return false;
    }
    public static void handleModeEntityLoad(Entity entity) {
        // Kollusion start
        if (KOLLUSION_PASSIVE_MOBS.contains(entity.getType()) && !entity.getPersistentDataContainer().has(KEY_KOLLUSION_ANIMAL))
            entity.remove();
        // Kollusion end
    }
    public static void handleModeQuitMessage(PlayerQuitEvent e, Player p, PlayerData data) {
    }
    public static void handleModeJoinArmor(Player p) {
        // Kollusion start
        if (p.getInventory().getHelmet() instanceof ItemStack itemStack && KOLLUSION_ARMOR_HELMETS.contains(itemStack.getType()))
            p.getAttribute(Attribute.ARMOR).setBaseValue(1);
        // Kollusion end
    }
    public static void handleModeJoined(Player p) {
        // Kollusion start
        p.setPlayerTime(6000, false);

        if (!p.hasPlayedBefore())
            handleKollusionHydrationLevelTask(p);
        // Kollusion end
    }
    public static void handleModeBlockDamage(BlockDamageEvent e, Block block) {
    }
    public static void handleModeRepair(CraftingInventory inventory, ItemStack result) {
        // Kollusion start
        HashMap<Enchantment, Integer> kollusionRepairEnchants = null;
        for (ItemStack itemStack : inventory.getMatrix()) {
            if (itemStack != null) {
                if (kollusionRepairEnchants == null)
                    kollusionRepairEnchants = new HashMap<>(itemStack.getEnchantments());
                else {
                    Map<Enchantment, Integer> iterationEnchants = itemStack.getEnchantments();

                    kollusionRepairEnchants.entrySet().removeIf(entry -> {
                        Enchantment enchantment = entry.getKey();
                        Integer iterationEnchantmentLevel = iterationEnchants.getOrDefault(enchantment, 0);
                        if (iterationEnchantmentLevel == 0)
                            return true;
                        else {
                            entry.setValue(Math.min(iterationEnchantmentLevel, entry.getValue()));
                            return false;
                        }
                    });
                }
            }
        }

        if (kollusionRepairEnchants != null)
            result.addEnchantments(kollusionRepairEnchants);
        // Kollusion end
    }
    public static CompletableFuture<Component> fetchModeClaimComponent(Object claim) {
        return null;
    }
    public static void handleModeClaimMove(Player p, PlayerData data, Location location) {
    }
    public static void handleModeMoveEnd(Player p, PlayerData data) {
    }
    public static void handleModeProjectile(EntityShootBowEvent e) {
        switch (e.getProjectile().getType()) {
            // Kollusion start
            case FIREWORK_ROCKET -> {
                Firework firework = (Firework) e.getProjectile();
                FireworkMeta fireworkMeta = firework.getFireworkMeta();
                fireworkMeta.addEffects(List.of(
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build(),
                        FireworkEffect.builder().build()
                ));
                firework.setFireworkMeta(fireworkMeta);
            }
            // Kollusion end
        }
    }
    public static void handleModeShootBow(EntityShootBowEvent e, Player p) {
    }
    public static void handleModeExhaustion(EntityExhaustionEvent e, Player p, PlayerData data) {
        // Kollusion start
        if (e.getExhaustionReason().equals(EntityExhaustionEvent.ExhaustionReason.REGEN)) {
            e.setCancelled(true);
            return;
        }
        float exhaustion = e.getExhaustion();
        if (data.hydrationExhaustion > exhaustion)
            data.hydrationExhaustion -= exhaustion;
        else if (p.getLevel() > 0) {
            data.hydrationExhaustion = data.hydrationExhaustion - exhaustion + 10;
            p.setLevel(p.getLevel() - 1);
        } else {
            if (!data.currentClaim.equals(SPAWN_CLAIM)) {
                p.damage(1);
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 3));
                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 80, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 80, 0));
            }
            p.sendMessage(getDangerComponent("your thirst is killing you, you need water"));
        }

        if (!KOLLUSION_EXHAUSTION_NOISE_EXEMPT_REASONS.contains(e.getExhaustionReason())) {
            p.setExp(e.getExhaustion());
            for (LivingEntity entity : p.getLocation().getNearbyLivingEntities(35)) {
                if (entity instanceof Mob mob && mob.getTarget() == null)
                    mob.setTarget(p);
            }
        }
        // Kollusion end
    }
    public static boolean handleModePotionEffect(EntityPotionEffectEvent e, Player p, PotionEffect potionEffect, PotionEffectType potionEffectType, EntityPotionEffectEvent.Cause cause) {
        return false;
    }
    public static boolean isUnbreakableClaim(Object blockClaim, PlayerData optionalData) {
        return isUnbreakableClaim(blockClaim);
    }
    public static void handleModePlayerInventoryClick(InventoryClickEvent e, ItemStack is) {
        // Kollusion start
        if (e.getAction().equals(InventoryAction.MOVE_TO_OTHER_INVENTORY) && e.getInventory().getHolder() instanceof BrewingStand brewingStand) {
            if (KOLLUSION_FREE_BREWING_MATERIALS.contains(is.getType())) {
                brewingStand.setFuelLevel(brewingStand.getFuelLevel() + 1);
                brewingStand.update();
            }
        }
        // Kollusion end
    }
    public static boolean isModeShulkerLocked(PlayerData data, Inventory clickInv) {
        return isKollusionShulkerLocked(data, clickInv.getHolder() instanceof ShulkerBox shulkerBox && shulkerBox.getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)); // Kollusion
    }
    public static void handleModeInventoryType(InventoryClickEvent e, Inventory clickInv, ItemStack is) {
        switch (clickInv.getType()) {
            // Kollusion start
            case BREWING -> {
                if (KOLLUSION_FREE_BREWING_MATERIALS.contains(is.getType())) {
                    BrewingStand brewingStand = (BrewingStand) clickInv.getHolder();
                    brewingStand.setFuelLevel(Math.max(brewingStand.getFuelLevel() - 1, 0));
                    brewingStand.update();
                }
            }
            // Kollusion end
        }
    }
    public static void handleModeClickedItem(InventoryClickEvent e, HumanEntity p) {
        // Kollusion start
        handleKollusionItemStack(e.getCurrentItem(), (Player) p);
        // Kollusion end
    }
    public static void handleModeCursorItem(InventoryClickEvent e, Inventory clickInv, HumanEntity p) {
        // Kollusion start
        ItemStack cursorItem = e.getCursor();
        if (clickInv.getHolder() instanceof BrewingStand brewingStand && KOLLUSION_FREE_BREWING_MATERIALS.contains(cursorItem.getType())) {
            brewingStand.setFuelLevel(brewingStand.getFuelLevel() + 1);
            brewingStand.update();
        }
        handleKollusionItemStack(cursorItem, (Player) p);
        // Kollusion end
    }
    public static boolean handleModeSignInteract(PlayerOpenSignEvent e, Player p, Sign sign) {
        return false;
    }
    public static void handleModeEntityUnload(Entity entity) {
        // Kollusion start
        if (entity instanceof Item && entity.getTicksLived() > 0) {
            entity.setTicksLived(entity.getTicksLived() * 2);
        } // TODO this double ticks sometimes for some reason, no clue why. I can't even reproduce it
        // Kollusion end
    }
    public static void handleModeDropItem(PlayerDropItemEvent e) {
        // Kollusion start
        if (e.getItemDrop().getItemStack().getType().equals(Material.SHULKER_BOX)) {
            Player player = e.getPlayer();
            handleKollusionShulkers(player, playerDataCache.get(player));
        }
        // Kollusion end
    }
    public static void handleModeLingering(AreaEffectCloudApplyEvent e, Player p) {
    }
    public static boolean handleModeBlockPlaceDenied(BlockPlaceEvent e, Block block, Object blockClaim) {
        return false;
    }
    public static int getModeClaimTimer(Material blockType) {
        return blockType.equals(Material.OAK_BUTTON) ? 30 : CLAIM_BLOCK_TIMER; // Kollusion
    }
    public static boolean isModePlacelessClaim(Object blockClaim) {
        return blockClaim.equals(SPAWN_CLAIM);
    }
    public static boolean handleModeForeignClaimPlace(BlockPlaceEvent e, Player p, Object blockClaim) {
        return false;
    }
    public static void handleModeSurvivalPlaced(Block block) {
    }
    public static void handleModeBlockPlaced(BlockPlaceEvent e) {
        // Kollusion start
        if (e.getItemInHand().getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)) {
            ShulkerBox shulkerBox = (ShulkerBox) e.getBlockPlaced().getState();
            shulkerBox.getPersistentDataContainer().set(KEY_KOLLUSION_SMALL_BAG, PersistentDataType.BOOLEAN, Boolean.TRUE);
            shulkerBox.update();

            Inventory inventory = shulkerBox.getInventory();
//            inventory.setContents();
            for (int i = 0 ; i < 9 ; i++)
                inventory.setItem(i, getSmallBagGlass());
            for (int i = 18; i < 27; i++)
                inventory.setItem(i, getSmallBagGlass());
        }
        // Kollusion end
    }
    public static void handleModeRoadDrops(BlockBreakEvent e, Object blockClaim) {
    }
    public static boolean handleModeClaimBreakDenied(BlockBreakEvent e, Player p, Block block, Material blockType) {
        // Kollusion start
        if (KOLLUSION_HOE_NON_GROWING_BLOCKS.contains(blockType) && p.getInventory().getItemInMainHand().getType().name().contains("HOE")) {
            handleClaimBlockTask(block, CLAIM_BLOCK_TIMER, blockType);
        }
        // Kollusion end
        else if (!KOLLUSION_HOE_GROWING_BLOCKS.contains(blockType) || !p.getInventory().getItemInMainHand().getType().name().contains("HOE")) { // Kollusion
            e.setCancelled(true);
            return true;
        }
        return false;
    }
    public static void handleModeClaimRebreak(BlockBreakEvent e, Block block) {
        // Kollusion start
        if (block.getType().equals(Material.OAK_BUTTON))
            e.setDropItems(false);
        // Kollusion end
    }
    public static void handleModeBlockBroken(BlockBreakEvent e, Player p, Block block, Object blockClaim) {
        // Kollusion start
        if (block.getState() instanceof ShulkerBox shulkerBox && shulkerBox.getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)) {
            Inventory inventory = shulkerBox.getInventory();
//            inventory.setContents();
            for (int i = 0; i < 9; i++)
                inventory.setItem(i, null);
            for (int i = 18; i < 27; i++)
                inventory.setItem(i, null); // TODO math instead
        }
        // Kollusion end
    }
    public static void handleModeStomp(EntityDamageEvent e) {
        // Kollusion start
        if (giantStomp != null) {
            if (e.getEntity() instanceof Player p) {
                if (!giantStomp.contains(p)) {
                    double originalDamage = e.getDamage();
                    double stompDamage = Math.min(originalDamage / 2.25F, 10 + RANDOM.nextInt(3));
                    p.setHealth(Math.max(p.getHealth() - stompDamage, 0));
                    giantStomp.add(p);
                }
            }
            e.setDamage(0);
        }
        // Kollusion end
    }
    public static void handleModePlayerDamaged(EntityDamageEvent e, Player p, PlayerData data) {
        // Kollusion start
        if (grenadeExplosion != null) {
            p.setHealth(Math.max(p.getHealth() - Math.min(e.getDamage() / 2.25F, 5), 0));
            e.setDamage(0);
            p.setKiller(grenadeExplosion);
        }
        // Kollusion end
    }
    public static boolean isModeLoggerGappleReady(LoggerData piglinData) {
        return true;
    }
    public static void handleModeLoggerGapple(LoggerData piglinData) {
    }
    public static boolean isModeLoggerOppleReady(LoggerData piglinData) {
        return true;
    }
    public static void handleModeLoggerOpple(LoggerData piglinData) {
    }
    public static void handleModeEntityDamage(EntityDamageEvent e) {
        switch (e.getEntity().getType()) {
            // Kollusion start
            case ZOMBIE -> {
                if (e.getEntity().getPersistentDataContainer().has(KEY_KOLLUSION_GIANT))
                    if (!(e.getDamageSource().getCausingEntity() instanceof Player)) {
                    e.setCancelled(true);
                    return;
                }
            }
            // Kollusion end
        }
    }
    public static void sendModeServerChat(PlayerData data, Component prefixedColoredName, Component publicMessageBody) {
        Component message = prefixedColoredName.append(publicMessageBody);
        for (Player player : Bukkit.getOnlinePlayers())
            player.sendMessage(message);
    }
    public static void handleModeChatType(AsyncChatEvent e, Player p, PlayerData data, Component coloredName, String chatType) {
    }
    public static void handleModeLaunch(PlayerLaunchProjectileEvent e) {
        // Kollusion start
//            case ENDER_PEARL -> {
////                Player p = e.getPlayer();
////                PlayerData data = playerDataCache.get(p);
////                if (data[0] == 0) {
////                    p.setCooldown(Material.ENDER_PEARL, GRENADE_CD_TICKS);
////                    handleScoreboardTimer(data.grenadeCd, GRENADE_CD, data, SCOREBOARD_GRENADE, SCORE_GRENADE, "grenade_cd", null);
////                }
////                else {
////                    e.setCancelled(true);
////                    p.sendMessage("cancelled (cooldown)");
////                }
//            }
        // Kollusion end
    }
    public static void handleModeSplash(PotionSplashEvent e, Player p, PotionType potionType) {
    }
    public static void handleModeConsume(PlayerItemConsumeEvent e, Player p) {
    }
}
