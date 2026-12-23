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
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import java.util.function.Supplier;
import java.util.List;
import com.memeasaur.potpissersdefault.Commands.Party.PartyTabCompleter;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.entity.FishHook;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.entity.Entity;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import com.memeasaur.potpissersdefault.Classes.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getShulkerTimer;
import org.bukkit.entity.HumanEntity;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.block.Sign;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.Material;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import com.memeasaur.potpissersdefault.Classes.LoggerData;
import org.bukkit.Bukkit;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;
import io.papermc.paper.event.player.AsyncChatEvent;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionType;
import org.bukkit.*;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDeathEvent;
import java.util.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.*;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Piglin;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Methods.*;
import org.bukkit.enchantments.Enchantment;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.ModeConstants.KNOCKBACK_CD;
import org.bukkit.event.Cancellable;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import org.bukkit.attribute.Attribute;
import static com.memeasaur.potpissersdefault.Classes.LoggerData.KEY_PIGLIN_LOGGER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import com.memeasaur.potpissersdefault.Commands.Claims.ClaimsOpCommands;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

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
        return false;
    }
    public static BlockFace getLootChestDirection(Block block) {
        return block.getBlockData() instanceof Directional directional ? directional.getFacing() : null;
    }
    public static void handleModeScoreboardTimerTick(ScoreboardTimer scoreboardTimer) {
    }
    public static boolean isUnbreakableClaim(Object blockClaim) {
        return !blockClaim.equals(WILDERNESS_CLAIM);
    }
    public static CompletableFuture<Optional<UUID>> handleModeMainPartyUUID(UUID playerUUID, CompletableFuture<Optional<UUID>> futureOptionalNetworkPartyUUID) {
        return futureOptionalNetworkPartyUUID;
    }
    public static CompletableFuture<String> handleModePartyName(UUID partyUuid, Supplier<CompletableFuture<String>> futureName) {
        return futureName.get();
    }
    public static String getModeKitName(Player p, String[] strings, String defaultKitName) {
        return strings.length > 0 ? strings[0] : defaultKitName;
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
    }
    public static boolean handleModeReelIn(FishHook hook, PlayerFishEvent e, Player p) {
        return false;
    }
    public static void handleModeEntityLoad(Entity entity) {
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
    }
    public static void handleModeJoined(Player p) {
    }
    public static void handleModeBlockDamage(BlockDamageEvent e, Block block) {
    }
    public static void handleModeRepair(CraftingInventory inventory, ItemStack result) {
    }
    public static CompletableFuture<Component> fetchModeClaimComponent(Object claim) {
        return null;
    }
    public static void handleModeClaimMove(Player p, PlayerData data, Location location) {
    }
    public static void handleModeMoveEnd(Player p, PlayerData data) {
    }
    public static void handleModeProjectile(EntityShootBowEvent e) {
    }
    public static void handleModeShootBow(EntityShootBowEvent e, Player p) {
    }
    public static void handleModeExhaustion(EntityExhaustionEvent e, Player p, PlayerData data) {
    }
    public static boolean handleModePotionEffect(EntityPotionEffectEvent e, Player p, PotionEffect potionEffect, PotionEffectType potionEffectType, EntityPotionEffectEvent.Cause cause) {
        return false;
    }
    public static boolean isUnbreakableClaim(Object blockClaim, PlayerData optionalData) {
        return isUnbreakableClaim(blockClaim);
    }
    public static void handleModePlayerInventoryClick(InventoryClickEvent e, ItemStack is) {
    }
    public static boolean isModeShulkerLocked(PlayerData data, Inventory clickInv) {
        return data.shulkerCd < getShulkerTimer(data);
    }
    public static void handleModeInventoryType(InventoryClickEvent e, Inventory clickInv, ItemStack is) {
    }
    public static void handleModeClickedItem(InventoryClickEvent e, HumanEntity p) {
    }
    public static void handleModeCursorItem(InventoryClickEvent e, Inventory clickInv, HumanEntity p) {
    }
    public static boolean handleModeSignInteract(PlayerOpenSignEvent e, Player p, Sign sign) {
        return false;
    }
    public static boolean isModeEntityChangeAllowed(Entity entity, Object blockClaim) {
        return false;
    }
    public static void handleModeEntityUnload(Entity entity) {
    }
    public static void handleModeDropItem(PlayerDropItemEvent e) {
    }
    public static void handleModeLingering(AreaEffectCloudApplyEvent e, Player p) {
    }
    public static boolean handleModeBlockPlaceDenied(BlockPlaceEvent e, Block block, Object blockClaim) {
        return false;
    }
    public static int getModeClaimTimer(Material blockType) {
        return CLAIM_BLOCK_TIMER;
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
    }
    public static void handleModeRoadDrops(BlockBreakEvent e, Object blockClaim) {
    }
    public static boolean handleModeClaimBreakDenied(BlockBreakEvent e, Player p, Block block, Material blockType) {
        e.setCancelled(true);
        return true;
    }
    public static void handleModeClaimRebreak(BlockBreakEvent e, Block block) {
    }
    public static void handleModeBlockBroken(BlockBreakEvent e, Player p, Block block, Object blockClaim) {
    }
    public static void handleModeStomp(EntityDamageEvent e) {
    }
    public static void handleModePlayerDamaged(EntityDamageEvent e, Player p, PlayerData data) {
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
    }
    public static void sendModeServerChat(PlayerData data, Component prefixedColoredName, Component publicMessageBody) {
        Component message = prefixedColoredName.append(publicMessageBody);
        for (Player player : Bukkit.getOnlinePlayers())
            player.sendMessage(message);
    }
    public static void handleModeChatType(AsyncChatEvent e, Player p, PlayerData data, Component coloredName, String chatType) {
    }
    public static void handleModeLaunch(PlayerLaunchProjectileEvent e) {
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
        return false;
    }
    public static boolean isModeLoggerTotemReady(LoggerData loggerData) {
        return true;
    }
    public static void handleModeEntityDeath(EntityDeathEvent e) {
    }
    public static void handleModeCreatureSpawn(CreatureSpawnEvent e) {
    }
    public static void handleModeDeathStart(PlayerData data, LivingEntity playerEntity) {
    }
    public static void handleModeKillStreak(PlayerData data, LivingEntity playerEntity, Player p1, Integer killStreak, CompletableFuture<Integer> futureDeathId, Location deathLocation) {
    }
    public static void handleModeDtrDeath(PlayerData data, Player killer) {
    }
    public static void handleModeDeathEnd(EntityDeathEvent e, PlayerData data, LivingEntity playerEntity, ItemStack[] playerInventory) {
    }
    public static void handleModePearlHit(ProjectileHitEvent e, Player p, EnderPearl enderPearl) {
        if (enderPearl.getShooter() instanceof Piglin piglin && loggerDataCache.containsKey(piglin))
            piglin.damage(5);
    }
    public static void handleModeProjectileHit(ProjectileHitEvent e, Player p) {
    }
    public static boolean handleModeClaimClick(PlayerInteractEvent e, Player p, Block block, Material blockType, Object blockClaim) {
        return false;
    }
    public static boolean isModeSmallBag(Block block) {
        return false;
    }
    public static boolean isModeShulkerUseLocked(PlayerData data, boolean isSmallBag) {
        return data.shulkerCd < getShulkerTimer(data);
    }
    public static String getModeShulkerCancelMessage(boolean isSmallBag) {
        return "cancelled (shulker timer)";
    }
    public static void doModeShulkerActionBarMsg(Player p, boolean isSmallBag, PlayerData data) {
        p.sendActionBar(Component.text("shulker (" + (int) p.getLocation().distance(data.shulkerLocation.toLocation()) + ") access in " + (getShulkerTimer(data) - data.shulkerCd)));
    }
    public static boolean isModeBowSpamBufferClear(Player p) {
        return true;
    }
    public static boolean handleModeItemUse(PlayerInteractEvent e, Player p, ItemStack is, Block block) {
        return false;
    }
    public static void handleModeClassItem(Player p, ItemStack is) {
    }
    public static void handleModeLootChestOpened(Block block) {
    }
    public static void handleModePhysicalInteract(PlayerInteractEvent e, Block block) {
    }
    public static boolean handleModeFriendlyFire(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean isSelfInflicted) {
        return false;
    }
    public static void handleModeAttackStart(EntityDamageByEntityEvent e) {
    }
    public static boolean handleModeKnockbackAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, ItemStack weapon) {
        if (weapon.getEnchantmentLevel(Enchantment.KNOCKBACK) > 0) {
            ScoreboardTimer movementTimer = data.movementTimer;
            if (movementTimer.timer == 0) {
                handleScoreboardTimer(movementTimer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.KNOCKBACK), data, data.uuid, data.sqliteId);
            }
            else {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("cancelled (movement cd)"));
                return true;
            }

        }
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
            if (timer.timer != 0) {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("punch arrow cancelled (movement cd)"));
                return;
            } else {
                handleScoreboardTimer(timer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.PUNCH), data, data.uuid, data.sqliteId);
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
    }
    public static void handleModeEntityHit(EntityDamageByEntityEvent e, Player p, Entity hitEntity) {
        if (e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)
                && !hitEntity.getPersistentDataContainer().has(KEY_PIGLIN_LOGGER)) {
            if (!ATTACK_SPEED_VANILLA_VALUES.contains(p.getAttribute(Attribute.ATTACK_SPEED).getBaseValue())) {
                p.getAttribute(Attribute.ATTACK_SPEED).setBaseValue(ATTACK_SPEED_VALUES.get(REVERTED_VANILLA));
                p.sendMessage(getFocusComponent("attack speed: vanilla"));
            }
        }
    }
    public static boolean handleModePiglinHit(EntityDamageByEntityEvent e, Piglin piglin) {
        return false;
    }
    public static void handleModePlayerVictim(EntityDamageByEntityEvent e) {
    }
    public static void handleModeDamageEnd(EntityDamageByEntityEvent e) {
    }
    public static void onEnableModeExtras(JavaPlugin plugin, PluginManager pm, PotpissersOpCommands potpissersOpCommands, ClaimsOpCommands claimsOpCommands, PartyCommands partyCommands, PartyTabCompleter partyTabCompleter) {
    }
}
