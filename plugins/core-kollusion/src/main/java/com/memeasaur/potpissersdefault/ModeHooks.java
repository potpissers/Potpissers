package com.memeasaur.potpissersdefault;

import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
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
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.damage.DamageType;
import static com.memeasaur.potpissersdefault.Classes.LootTableType.GIANT;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.getLootTableLoot;
import org.bukkit.event.entity.CreatureSpawnEvent;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.*;
import org.bukkit.scoreboard.Scoreboard;
import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.ModeHooks.fetchUserIsBandit;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataVoid;
import org.bukkit.inventory.MainHand;
import static com.memeasaur.potpissersdefault.Listeners.PlayerQuitListener.getPlayerEntity;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KEY_PLAYER_ZOMBIE_DAMAGE;
import static com.memeasaur.potpissersdefault.ModeConstants.RETURN_PLAYER_IS_POTENTIAL_BANDIT;
import java.time.OffsetDateTime;
import org.bukkit.entity.EnderPearl;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.*;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getLogoutTeleportTimer;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getShulkerTimer;
import org.bukkit.Sound;
import org.bukkit.FluidCollisionMode;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.Particle;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.LogoutTeleport.LONG_LOGOUT_TIMER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.ModeConstants.KNOCKBACK_CD;
import org.bukkit.event.Cancellable;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import org.bukkit.util.BoundingBox;
import static com.memeasaur.potpissersdefault.Classes.LoggerData.KEY_PIGLIN_LOGGER;
import com.memeasaur.potpissersdefault.Commands.*;
import com.memeasaur.potpissersdefault.Commands.Claims.ClaimsOpCommands;
import com.memeasaur.potpissersdefault.Commands.Kollusion.KollusionCommands;
import com.memeasaur.potpissersdefault.Commands.Kollusion.KollusionOpCommands;
import com.memeasaur.potpissersdefault.Listeners.*;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Constants.*;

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
    public static void handleModeQuit(PlayerData data) {
    }
    public static void handleModeLoggerRejoin(PlayerData data) {
    }
    public static void handleModeDisable() {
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
    public static boolean isModeEntityChangeAllowed(Entity entity, Object blockClaim) {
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
    public static boolean handleModeEntityDeathStart(EntityDeathEvent e) {
        return false;
    }
    public static boolean handleModeAttackProtected(EntityDamageByEntityEvent e, Player p, PlayerData data, PlayerData data1) {
        return false;
    }
    public static void handleModePickup(PlayerAttemptPickupItemEvent e) {
    }
    public static boolean isModeWarpsDisabled() {
        return VariantHooks.isVariantWarpsDisabled();
    }
    public static boolean isModeLoggerTotemReady(LoggerData loggerData) {
        return true;
    }
    public static void handleModeEntityDeath(EntityDeathEvent e) {
        // Kollusion start
        if (e.getEntity() instanceof Zombie zombie) {
            if (playerZombiesMap.containsKey(zombie.getUniqueId())) {
                e.setDroppedExp(0);
                e.getDrops().clear(); // simulate zombie drop
                Collections.addAll(e.getDrops(), playerZombiesMap.get(zombie.getUniqueId()));
            }
            else if (zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
                ArrayList<ItemStack> giantBaseDrops = new ArrayList<>();
                for (int i = 0; i < 5; i++)
                    giantBaseDrops.addAll(e.getDrops());
                e.getDrops().addAll(giantBaseDrops); // should be 6x vanilla drops

                e.getDrops().addAll(getLootTableLoot(0, 2, GIANT));
                e.setDeathSound(Sound.ENTITY_ENDER_DRAGON_AMBIENT);
            }
            else if (e.getEntity() instanceof PigZombie) {
                LivingEntity entity = e.getEntity();
                World world = entity.getWorld();
                Location location = entity.getLocation();
                Zombie zombieAdd = (Zombie) world.spawnEntity(location, EntityType.ZOMBIE);
                zombieAdd.setInvulnerable(true);
                entity.getWorld().createExplosion(entity, 2, true, true);
                zombieAdd.setInvulnerable(false);
            }
            else {
                if (e.getDamageSource().getDamageType().equals(DamageType.FALL)) {
                    e.setCancelled(true);
                    e.setReviveHealth(Math.min(zombie.getLastDamage(), zombie.getAttribute(Attribute.MAX_HEALTH).getValue()));
                    zombie.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(DEFAULT_ZOMBIE_MOVEMENT_ATTRIBUTE); // ?
                }
            }
        }
        // Kollusion end
    }
    public static void handleModeCreatureSpawn(CreatureSpawnEvent e) {
        // Kollusion start
        LivingEntity entity = e.getEntity();
        if (!e.getSpawnReason().equals(CreatureSpawnEvent.SpawnReason.CUSTOM)) {
            if (!KOLLUSION_ALLOWED_MOBS.contains(entity.getType())) {
                e.setCancelled(true);
                return;
            }
            else if (e.getSpawnReason().equals(CreatureSpawnEvent.SpawnReason.NATURAL)) {
                if (KOLLUSION_PASSIVE_MOBS.contains(entity.getType())) {
                    if (Math.random() < .875) {
                        e.setCancelled(true);
                        return;
                    } else
                        entity.getPersistentDataContainer().set(KEY_KOLLUSION_ANIMAL, PersistentDataType.BOOLEAN, true);
                } else if (Math.random() < .925) {
                    e.setCancelled(true);
                    return;
                }
            }
            switch (entity.getType()) {
                case ZOMBIE, DROWNED, HUSK, ZOMBIE_VILLAGER -> {
//                    if (!claims.getWorld(entity.getWorld().getName()).containsKey(new ClaimCoordinate(entity.getLocation())) && Math.random() < .5) {
//                        e.setCancelled(true);
//                        return;
//                    }
                    Location location = e.getLocation();
                    int z = location.getBlockZ();
                    if (z < -2000 && z > -6000 && Math.random() > .975) {
                        e.setCancelled(true);
                        entity.getWorld().spawnEntity(entity.getLocation(), EntityType.ZOMBIFIED_PIGLIN, CreatureSpawnEvent.SpawnReason.SPAWNER);
                        return;
                    } else {
                        entity.setCanPickupItems(false);
                        ((Zombie) entity).setShouldBurnInDay(false);
                        entity.getEquipment().clear();
                        if (DEFAULT_ZOMBIE_MOVEMENT_ATTRIBUTE == 0)
                            DEFAULT_ZOMBIE_MOVEMENT_ATTRIBUTE = entity.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
                        if (((Ageable) entity).isAdult())
                            entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.345);
                        entity.getAttribute(Attribute.SPAWN_REINFORCEMENTS).setBaseValue(0);
                    }
                }
                case ZOMBIFIED_PIGLIN -> {
                    entity.setCanPickupItems(false);
                    entity.setHealth(.05);
                    entity.addPotionEffect(new PotionEffect(STRENGTH, PotionEffect.INFINITE_DURATION, 2, false, true));
                }
                case PHANTOM -> {
                }
                case SPIDER -> {
                    if (entity.getPassengers().isEmpty() && entity.getActivePotionEffects().isEmpty()) {
                        e.setCancelled(true);
                        return;
                    } else {
//                    if (random.nextBoolean())
//                        // make cave spider
                        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(.345);
                    }
                }
                case SKELETON -> {
                    if (entity.getVehicle() == null) {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }
        // Kollusion end
    }
    public static void handleModeDeathStart(PlayerData data, LivingEntity playerEntity) {
    }
    public static void handleModeKillStreak(PlayerData data, LivingEntity playerEntity, Player p1, Integer killStreak, CompletableFuture<Integer> futureDeathId, Location deathLocation) {
        // Kollusion start
        CompletableFuture<Boolean> futureIsVictimPotentialBandit = fetchUserIsPotentialBandit(data.sqliteId);
        futureIsVictimPotentialBandit
                .thenRun(() ->
                        fetchUpdatePlayerDataVoid(new String[]{"is_potential_bandit"}, new Object[]{Boolean.FALSE, data.sqliteId}));

        PlayerData data1 = playerDataCache.get(p1);
        UUID uuid1 = data1.uuid;
        String address1 = p1.getAddress().getAddress().getHostAddress();
        CompletableFuture<Boolean> futureIsVictimBandit = fetchUserIsBandit(data.uuid, playerEntity instanceof Player player ? player.getAddress().getAddress().getHostAddress() : data.hostAddress);
        CompletableFuture<Boolean> futureIsKillerPotentialBandit = fetchUserIsPotentialBandit(data1.sqliteId);

        fetchUserIsBandit(uuid1, address1)
                .thenAccept(isKillerBandit -> {
                    Bukkit.broadcast(Component.text(isKillerBandit));
                    if (isKillerBandit) {
                        handleBanditKill(futureDeathId, uuid1, deathLocation, address1);

                        if (killStreak == 5) {
                            Scoreboard scoreboard1 = p1.getScoreboard();
                            String currentTeamString = scoreboard1.getPlayerTeam(p1).getName();
                            handleBanditNameTag(scoreboard1, currentTeamString.substring(0, currentTeamString.length() - 6) + "RED_BANDIT", p1);
                        }
                    }
                    else
                        futureIsVictimBandit
                                .thenAccept(isVictimBandit -> futureIsVictimPotentialBandit
                                        .thenAccept(isVictimPotentialBandit -> {
                                            if (!isVictimBandit && !isVictimPotentialBandit)
                                                futureIsKillerPotentialBandit
                                                        .thenAccept(isKillerPotentialBandit -> {
                                                            if (!isKillerPotentialBandit)
                                                                fetchUpdatePlayerDataVoid(new String[]{"is_potential_bandit"}, new Object[]{Boolean.TRUE, data1.sqliteId});
                                                            else {
                                                                handleBanditKill(futureDeathId, uuid1, deathLocation, address1);

                                                                Scoreboard scoreboard1 = p1.getScoreboard();
                                                                handleBanditNameTag(scoreboard1, scoreboard1.getPlayerTeam(p1).getName() + (killStreak > 5 ? "RED_BANDIT" : "BANDIT"), p1);
                                                            }
                                                        });
                                        }));
                });
        // Kollusion end
    }
    public static void handleModeDtrDeath(PlayerData data, Player killer) {
    }
    public static void handleModeDeathEnd(EntityDeathEvent e, PlayerData data, LivingEntity playerEntity, ItemStack[] playerInventory) {
        // Kollusion start
        data.sugarSlownessTimers.clear();
        data.currentHealKitBuffs.clear();
        data.bleedingTimers.clear();
        data.hydrationExhaustion = 5F;
        data.zombieSicknessTimer = null;
//        data.isPotentialBandit = false; // TODO -> only do this if not bandit

        e.setDroppedExp(0);
        e.getDrops().clear();

        Zombie zombie = (Zombie) playerEntity.getWorld().spawnEntity(playerEntity.getLocation(), EntityType.ZOMBIE, CreatureSpawnEvent.SpawnReason.CUSTOM);

        getPlayerEntity(zombie, playerEntity, playerEntity instanceof Player player ? player.getEnderPearls() : List.of(), playerEntity.getEquipment());

        zombie.setLeftHanded(playerEntity instanceof Player player
                ? player.getMainHand().equals(MainHand.LEFT)
                : ((Piglin)playerEntity).isLeftHanded());
        zombie.setAdult();
        zombie.setPersistent(true);
        zombie.getPersistentDataContainer().set(KEY_PLAYER_ZOMBIE_DAMAGE, PersistentDataType.DOUBLE, playerEntity.getAttribute(Attribute.ATTACK_DAMAGE).getValue());
        // TODO this doesn't take strength into account at all

        playerZombiesMap.put(zombie.getUniqueId(), playerInventory);
        // TODO -> serialize
        // Kollusion end
    }
    private static CompletableFuture<Boolean> fetchUserIsPotentialBandit(Integer sqliteId) {
        return fetchSqliteNonnullT(RETURN_PLAYER_IS_POTENTIAL_BANDIT, new Object[]{sqliteId}, "is_potential_bandit", Integer.class)
                .thenCompose(booleanInt ->
                        CompletableFuture.completedFuture(!booleanInt.equals(0)));
    }
    private static void handleBanditKill(CompletableFuture<Integer> futureDeathId, UUID uuid, Location location, String address) {
        String banditMessage = "x bandit(s?) spotted at " + location.getBlockX() + ", " + location.getBlockZ();
        futureDeathId
                .thenAccept(deathId -> fetchQueryVoid(POSTGRES_POOL, "CALL handle_insert_bandit(?, ?, ?, ?, ?, ?)", new Object[]{uuid, POSTGRESQL_SERVER_ID, deathId, OffsetDateTime.now().plusHours(24), banditMessage, getHmacBytes(CURRENT_BANDITS_IP_HMAC_KEY, address)})); // TODO magic number!!!?!?!?!?

        Bukkit.broadcast(getDangerComponent(banditMessage));
    }
    private static void handleBanditNameTag(Scoreboard scoreboard1, String nameTagTeam, Player p1) {
        scoreboard1.getTeam(nameTagTeam).addPlayer(p1);
        Bukkit.getOnlinePlayers()
                .forEach(player ->
                        player.getScoreboard().getTeam(nameTagTeam).addPlayer(p1));
    }
    public static void handleModePearlHit(ProjectileHitEvent e, Player p, EnderPearl enderPearl) {
        // Kollusion start
//                    if (enderPearl.getShooter() instanceof Piglin piglin && loggerDataCache.containsKey(piglin))
//                        piglin.damage(5);
        // Kollusion end

        // Kollusion start
        Location location = enderPearl.getLocation();
        if (e.getHitEntity() instanceof LivingEntity entity)
            location.setY(entity.getY());
        enderPearl.remove();
        grenadeExplosion = p;
        location.getWorld().createExplosion(location, 2, true, true);
        grenadeExplosion = null;
        // Kollusion end
    }
    public static void handleModeProjectileHit(ProjectileHitEvent e, Player p) {
    }
    public static boolean handleModeClaimClick(PlayerInteractEvent e, Player p, Block block, Material blockType, Object blockClaim) {
        return false;
    }
    public static boolean isModeSmallBag(Block block) {
        return block.getState() instanceof ShulkerBox shulkerBox && shulkerBox.getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG);
    }
    public static boolean isModeShulkerUseLocked(PlayerData data, boolean isSmallBag) {
        return isKollusionShulkerLocked(data, isSmallBag); // Kollusion
    }
    public static String getModeShulkerCancelMessage(boolean isSmallBag) {
        return !isSmallBag ? "cancelled (shulker timer)" : "cancelled (small bag timer)"; // Kollusion
    }
    public static void doModeShulkerActionBarMsg(Player p, boolean isSmallBag, PlayerData data) {
        p.sendActionBar(Component.text((isSmallBag ? "small bag" : "shulker") + " (" + (int) p.getLocation().distance(data.shulkerLocation.toLocation()) + ") access in " + ((isSmallBag ? getLogoutTeleportTimer(data) : getShulkerTimer(data)) - data.shulkerCd))); // Kollusion
    }
    public static boolean isModeBowSpamBufferClear(Player p) {
        return playerDataCache.get(p).movementTimer.optionalSpamBuffer == 0; // Kollusion
    }
    public static boolean handleModeItemUse(PlayerInteractEvent e, Player p, ItemStack is, Block block) {
        switch (is.getType()) {
            // Kollusion start
            case POTION -> {
                PotionType basePotionType = ((PotionMeta)is.getItemMeta()).getBasePotionType();
                if (basePotionType != null && KOLLUSION_DRINKABLE_COOLDOWN_POTION_TYPES.contains(basePotionType) && playerDataCache.get(p).speedPotTimer.timer != 0) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                    return true;
                }
            }
            case SPLASH_POTION -> {
                PotionType pt = ((PotionMeta) is.getItemMeta()).getBasePotionType();
                if (pt != null &&
                        (handleIsKollusionDrinkPotionCancelled(pt, p, e) || handleIsKollusionSplashPotionCancelled(pt, p, e)))
                    return true;
            }
            case SUGAR -> {
                PlayerData data = playerDataCache.get(p);
                p.addPotionEffect(new PotionEffect(SPEED, 900, 1));

                int currentSlownessDuration = 0;
                int currentSlownessAmplifier = -1;
                PotionEffect currentSlowness = p.getPotionEffect(SLOWNESS);
                if (currentSlowness != null) {
                    currentSlownessDuration = currentSlowness.getDuration();
                    currentSlownessAmplifier = currentSlowness.getAmplifier();
                }
                PotionEffect slownessEffect = new PotionEffect(SLOWNESS, currentSlownessDuration + 300, currentSlownessAmplifier + 1);

                data.sugarSlownessTimers.add(getSugarSlownessTaskTimer(p, data, slownessEffect));
                is.setAmount(is.getAmount() - 1);
                p.getWorld().playSound(p, Sound.ENTITY_GENERIC_EAT, 1F, 1F);
                p.getWorld().playSound(p, Sound.ENTITY_PLAYER_BURP, 1F, 1F);
            }
            case PAPER -> {
                p.addPotionEffect(new PotionEffect(HEALTH_BOOST, 80, 0));
                p.heal(3);
                is.setAmount(is.getAmount() - 1);
                playerDataCache.get(p).bleedingTimers.clear();
            }
            case RED_DYE, PINK_DYE, YELLOW_DYE, ORANGE_DYE, LIGHT_BLUE_DYE, LIME_DYE, LIGHT_GRAY_DYE ->
                    handleKollusionHealKitDyes(e, playerDataCache.get(p), is, p, null);
            case SHEARS -> {

            }
            case GLASS_BOTTLE -> {
                Block rayTraceClickedBlock = p.getTargetBlockExact(5, FluidCollisionMode.SOURCE_ONLY);
                if (rayTraceClickedBlock != null && KOLLUSION_WATER_SOURCES.contains(rayTraceClickedBlock.getType()) && is.getPersistentDataContainer().has(KEY_KOLLUSION_BOTTLE)) {
                    String bottleTier = is.getPersistentDataContainer().get(KEY_KOLLUSION_BOTTLE, PersistentDataType.STRING);
                    SCHEDULER.runTaskLater(plugin, () -> { // TODO this shit sucks
                        ItemStack itemStack = p.getInventory().getItem(e.getHand());
                        if (itemStack.getType().equals(Material.POTION) && ((PotionMeta)itemStack.getItemMeta()).getBasePotionType().equals(PotionType.WATER)) {
                            p.getInventory().setItem(e.getHand(), getKollusionGlassBottle(Material.POTION, bottleTier));
                        }
                    }, 1L);
                }
            }
            // Kollusion end
        }
        return false;
    }
    private static int[] getSugarSlownessTaskTimer(Player p, PlayerData data, PotionEffect potionEffect) {
        int[] timer = new int[]{0};
        new BukkitRunnable() {
            @Override
            public void run() {
                if (p.isValid() && data.sugarSlownessTimers.contains(timer)) {
                    p.addPotionEffect(potionEffect);
                    p.getWorld().playSound(p, Sound.ENTITY_GENERIC_DEATH, 1F, 1F);
                    p.getWorld().spawnParticle(Particle.SPLASH, p.getLocation(), 10);
                }
            }
        }.runTaskLater(plugin, 900);
        return timer;
    }
    public static void handleModeClassItem(Player p, ItemStack is) {
    }
    public static void handleModeLootChestOpened(Block block) {
        // Kollusion start
        if (Math.random() > .975) {
            if (Math.random() > .95) {
                PigZombie pigZombie = (PigZombie) block.getWorld().spawnEntity(block.getLocation(), EntityType.ZOMBIFIED_PIGLIN, CreatureSpawnEvent.SpawnReason.NATURAL);
                pigZombie.setBaby();
            }
            else {
                Zombie zombie = (Zombie) block.getWorld().spawnEntity(block.getLocation(), EntityType.ZOMBIE, CreatureSpawnEvent.SpawnReason.NATURAL);
                zombie.setBaby();
            }
        }
        // Kollusion end
    }
    public static void handleModePhysicalInteract(PlayerInteractEvent e, Block block) {
    }
    public static boolean handleModeFriendlyFire(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean isSelfInflicted) {
        return false;
    }
    public static void handleModeAttackStart(EntityDamageByEntityEvent e) {
        e.setDamage(Math.max(e.getDamage() - 1, 1));
    }
    public static boolean handleModeKnockbackAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, ItemStack weapon) {
        if (weapon.getEnchantmentLevel(Enchantment.KNOCKBACK) > 0) {
            ScoreboardTimer movementTimer = data.movementTimer;
            if (movementTimer.timer == 0) {
                handleScoreboardTimer(movementTimer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.KNOCKBACK), data, data.uuid, data.sqliteId);

                // Kollusion start
                data.movementTimer.optionalSpamBuffer = KNOCKBACK_BUFFER;
                int cooldown = KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.KNOCKBACK);
                if (data.movementTimer.timer > cooldown)
                    p.addPotionEffect(getCombatGlow(cooldown * 20));
                // Kollusion end
            }
            else {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("cancelled (movement cd)"));
                return true;
            }

        }
        // Movement cd end
        // Kollusion start
        switch (weapon.getType()) {
            case PAPER -> {
                e.setCancelled(true);
                p1.addPotionEffect(new PotionEffect(HEALTH_BOOST, 80, 0));
                p1.heal(3);
                weapon.setAmount(weapon.getAmount() - 1);
                data1.bleedingTimers.clear();
                return true;
            }
            case RED_DYE, PINK_DYE, YELLOW_DYE, ORANGE_DYE, LIGHT_BLUE_DYE, LIME_DYE, LIGHT_GRAY_DYE -> {
                handleKollusionHealKitDyes(e, data1, weapon, p1, p);
                return true;
            }
            case SHEARS -> {
                e.setCancelled(true);
                if (!data1.currentHealKitBuffs.isEmpty()) {
                    if (data1.shearTimer.timer != 0)
                        p.sendMessage(getDangerComponent("cancelled (cooldown): " + data1.shearTimer.timer));
                    else {
                        for (Material material : data1.currentHealKitBuffs)
                            handleKollusionHealKitDyeEffect(material, p1, data1);
                        handleScoreboardTimer(data1.shearTimer, LONG_LOGOUT_TIMER, data1, data1.uuid, data1.sqliteId);
                        data1.currentHealKitBuffs.add(weapon.getType());
                        data1.currentHealKitBuffsTimer = 4;
                    }
                }
                p.sendMessage(getNormalComponent(p1.getName() + " health: " + p1.getHealth()));
                return true;
            }
        }
        // Kollusion end
        return false;
    }
    public static int getModeImpaling(ItemStack weapon) {
        return weapon.getEnchantmentLevel(Enchantment.IMPALING);
    }
    public static float getModeBreach(ItemStack weapon) {
        return (float) weapon.getEnchantmentLevel(Enchantment.BREACH);
    }
    public static void handleModeClassAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean shouldTotemDisable) {
    }
    private static void handleKnockbackArrow(AbstractArrow aa, PlayerData data, Cancellable e, Player p) {
        ItemStack weapon = aa.getWeapon();
        if (weapon != null && weapon.getEnchantmentLevel(Enchantment.PUNCH) > 0) {
            ScoreboardTimer timer = data.movementTimer;
            if (timer.timer != 0 && timer.optionalSpamBuffer == 0) { // Kollusion
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("punch arrow cancelled (movement cd)"));
                return;
            } else {
                handleScoreboardTimer(timer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.PUNCH), data, data.uuid, data.sqliteId);

                // Kollusion start
                data.movementTimer.optionalSpamBuffer = KNOCKBACK_BUFFER;
                int cooldown = KNOCKBACK_CD * aa.getWeapon().getEnchantmentLevel(Enchantment.PUNCH);
                if (data.movementTimer.timer > cooldown)
                    p.addPotionEffect(getCombatGlow(cooldown * 20));
                // Kollusion end
            }
        }
    }
    public static void handleModeArrowHit(AbstractArrow aa, PlayerData data, EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data1, boolean isSelfInflicted) {
        handleKnockbackArrow(aa, data, e, p);
    }
    public static void handleModeProjectileAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean isSelfInflicted) {
    }
    public static boolean handleModeDamageCause(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, boolean isSelfInflicted) {
        return false;
    }
    public static void handleModeBardHit(Player p, PlayerData data, boolean isSelfInflicted) {
    }
    public static void handleModeCombatTag(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1) {
        if (p1.isBlocking()) {
            handleCombatTag(data1, COMBAT_TAG);
        }
        if (!e.isCancelled())
            handleCombatTag(data, COMBAT_TAG);
    }
    public static void handleModePlayerHitEffects(Player p1) {
        // Kollusion start
        BoundingBox boundingBox = p1.getBoundingBox();
        p1.getWorld().spawnParticle(Particle.BLOCK, boundingBox.getCenterX(), boundingBox.getCenterY(), boundingBox.getCenterZ(), 3, REDSTONE_WIRE_BLOCK_DATA);
        // Kollusion end
    }
    public static void handleModeEntityHit(EntityDamageByEntityEvent e, Player p, Entity hitEntity) {
        if (e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)
                && !hitEntity.getPersistentDataContainer().has(KEY_PIGLIN_LOGGER) && !hitEntity.getPersistentDataContainer().has(KEY_PLAYER_ZOMBIE_DAMAGE)) { // Kollusion) {
            if (!ATTACK_SPEED_VANILLA_VALUES.contains(p.getAttribute(Attribute.ATTACK_SPEED).getBaseValue())) {
                p.getAttribute(Attribute.ATTACK_SPEED).setBaseValue(ATTACK_SPEED_VALUES.get(REVERTED_VANILLA));
                p.sendMessage(getFocusComponent("attack speed: vanilla"));
            }
        }

        // Kollusion start
        if (hitEntity instanceof Zombie zombie && zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
            if (zombie.getVelocity().isZero()) {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (zombie.getVelocity().isZero()) {
                            handleKollusionGiantStomp(zombie);
                        }
                    }
                }.runTaskLater(plugin, 1L);
            }
            if (e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) {
                if (Math.random() > .85)
                    handleKollusionGiantStomp(zombie);
                // else
            }
            else {
                zombie.setRemoveWhenFarAway(false);
                zombie.addPotionEffect(SPAWN_CANNON_LEVITATION);
                new BukkitRunnable() {
                    boolean hasTeleported = false;
                    @Override
                    public void run() {
                        if (!hasTeleported && zombie.getY() >= 384) {
                            zombie.removePotionEffect(LEVITATION);
                            Location playerLocation = p.getLocation();
                            playerLocation.setY(384);
                            zombie.teleport(playerLocation);
                            hasTeleported = true;
                        }
                        if (hasTeleported && zombie.isOnGround()) {
                            zombie.setInvulnerable(true);
                            zombie.getWorld().createExplosion(zombie, 4, false, true);
                            zombie.setInvulnerable(false);
                            zombie.setRemoveWhenFarAway(true);
                            cancel();
                            return;
                        }
                    }
                }.runTaskTimer(plugin, 1L, 1L);
            }
        }
        BoundingBox boundingBox = hitEntity.getBoundingBox();
        hitEntity.getWorld().spawnParticle(Particle.BLOCK, boundingBox.getCenterX(), boundingBox.getCenterY(), boundingBox.getCenterZ(), 3, END_STONE_BLOCK_DATA);
        // Kollusion end
    }
    public static boolean handleModePiglinHit(EntityDamageByEntityEvent e, Piglin piglin) {
        return false;
    }
    public static void handleModePlayerVictim(EntityDamageByEntityEvent e) {
        // Kollusion start
        Player player = (Player) e.getEntity();
        if (e.getDamager() instanceof Zombie zombie) {
            double damage = zombie.getPersistentDataContainer().getOrDefault(KEY_PLAYER_ZOMBIE_DAMAGE, PersistentDataType.DOUBLE, 0D);
            if (damage != 0)
                e.setDamage(damage);

            else if (zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
                for (int i = 0; i < 5; i++) {
                    player.damage(e.getDamage());
                }
            }

            else
                e.setDamage(2.5);

            if (Math.random() > KOLLUSION_SICKNESS_CHANCE)
                handleKollusionSickness(player);
        }
        if (Math.random() > .99) {
            int[] timer = new int[]{0};
            PlayerData data = playerDataCache.get(player);
            player.sendMessage(getDangerComponent("you started bleeding"));
            data.bleedingTimers.add(timer);
            new BukkitRunnable() {;
                @Override
                public void run() {
                    if (!data.bleedingTimers.contains(timer) || !((player.isOnline() ? player : playerLoggerCache.getOrDefault(data.uuid, null)) instanceof LivingEntity entity)) {
                        cancel();
                        return;
                    }
                    timer[0]++;
//                            TODO player.spawnParticle(Particle.);
                    if (timer[0] + RANDOM.nextInt(16) >= 30) {
                        entity.damage(RANDOM.nextInt(3));
                        entity.sendMessage(getDangerComponent("your bleeding is killing you, you need a bandage or a medic"));
                        timer[0] = 0;
                    }
                    // TODO -> serialize bleedingTimers
                }
            }.runTaskTimer(plugin, 20L, 20L);
        }
        // Kollusion end
    }
    public static void handleModeDamageEnd(EntityDamageByEntityEvent e) {
        // Kollusion start
        switch (e.getDamager().getType()) {
            case ZOMBIE -> {
                Zombie zombie = (Zombie) e.getDamager();
                if (zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT) && !(e.getEntity() instanceof Player)) {
                    e.setCancelled(true);
                    return;
                }
            }
            case ZOMBIFIED_PIGLIN -> {
                if (e.getEntity() instanceof Player player) {
                    player.setHealth(Math.max(player.getHealth() - e.getDamage(), 0));
                    e.setDamage(0);
                }
//                int strengthLevel = ((PigZombie) e.getDamager()).getPotionEffect(STRENGTH).getAmplifier() + 1;
//                double damageMinusStrength = e.getDamage() - (3 * strengthLevel);
////                e.setDamage(damageMinusStrength * (1 + .3 * strengthLevel));
//                e.setDamage(damageMinusStrength + (damageMinusStrength * (strengthLevel * 1.3)));
            }
        }
        // Kollusion end
    }
    public static void onEnableModeExtras(JavaPlugin plugin, PluginManager pm, PotpissersOpCommands potpissersOpCommands, ClaimsOpCommands claimsOpCommands, PartyCommands partyCommands, PartyTabCompleter partyTabCompleter) {
        // Kollusion start
        KollusionOpCommands kollusionOpCommands = new KollusionOpCommands();
        for (String commandName : List.of("getminezitems", "getminezgiant", "setmzrandomspawn", "setmzgiantspawner"))
            plugin.getCommand(commandName).setExecutor(kollusionOpCommands);
        KollusionCommands kollusionCommands = new KollusionCommands();
        for (String commandName : List.of("mz", "mzspawn", "mzkill", "mzstuck"))
            plugin.getCommand(commandName).setExecutor(kollusionCommands);

        pm.registerEvents(new KollusionListeners(), plugin);

        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            world.setGameRule(GameRule.SPAWN_RADIUS, 0);
            world.setTime(18000);
        }

        for (String commandName : List.of("setmzchest", "unsetmzchest"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        // Kollusion end
    }
}
