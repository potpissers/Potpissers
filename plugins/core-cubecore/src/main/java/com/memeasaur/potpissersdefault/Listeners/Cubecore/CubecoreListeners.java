package com.memeasaur.potpissersdefault.Listeners.Cubecore;

import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import io.papermc.paper.event.player.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import java.util.*;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleTotemCdReturnValid;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.PROTECTED_WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ClassUtils.handleBardEffectHold;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.GRAPPLE_CD;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.getCombatGlow;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.KEY_CUBECORE_SPAWNER;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.PLACEABLE_CLAIMS;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import com.memeasaur.potpissersdefault.player.FactionData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.worldBorderRadius;
import static com.memeasaur.potpissersdefault.world.WorldState.privateWarps;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;



public class CubecoreListeners implements Listener {
    @EventHandler
    void onShootBowCubecore(EntityShootBowEvent e) {
//            if (aa instanceof Arrow arrow
//                    && (!isLowForce || debuffEffects.contains(arrow.getBasePotionType()))) {
//                handleTippedArrow(arrow, data, p, e, plugin);
//            } TODO
//            handleKnockbackArrow(aa, data, e, p, plugin);
    }
    @EventHandler
    void onBeaconChange(PlayerChangeBeaconEffectEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().equals(GameMode.CREATIVE) && isUnbreakableClaim(getClaim(new ClaimCoordinate(e.getBeacon())), playerDataCache.get(p)))
            e.setCancelled(true);
    }
    @EventHandler
    void onReadyArrow (PlayerReadyArrowEvent e) {
        Player p = e.getPlayer();
        if (e.getArrow().getType().equals(Material.TIPPED_ARROW)) {
            PlayerData data = playerDataCache.get(p);
            PotionType potion = ((PotionMeta)e.getArrow().getItemMeta()).getBasePotionType();
            if (data.gappleTimer.timer != 0 && ARROW_BUFF_EFFECTS.contains(potion)) {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("invalid (cooldown)"));
                return;
            }
//            if (data.ha != 0 && DEBUFF_EFFECTS.contains(potion)) {
//                e.setCancelled(true);
//                p.sendMessage(getDangerComponent("invalid (cooldown)"));
//                return;
//            } // TODO -> harming damage cd
        }
    }
    @EventHandler
    void onEntityExitPortal (EntityPortalEvent e) {
        if (e.getPortalType().equals(PortalType.ENDER))
            e.setTo(privateWarps.get("end"));
    }
    @EventHandler
    void onTotemRevive (EntityResurrectEvent e) {
        if (e.getEntity() instanceof Player p && !e.isCancelled() && !handleTotemCdReturnValid(p, e, p.getInventory().getItem(e.getHand())))
            return;
    }
    @EventHandler
    void onSwim (EntityToggleSwimEvent e) {
        if (e.getEntity() instanceof Player p) {
            if (playerDataCache.get(p).combatTag != 0)
                p.setPose(Pose.STANDING);
            else if (e.isSwimming() && p.getPose().equals(Pose.STANDING))
                p.setPose(Pose.SWIMMING);
        }
    }
    @EventHandler
    void onElytraBoost(PlayerElytraBoostEvent e) {
        Player p = e.getPlayer();
        PlayerData data = playerDataCache.get(p);
        if (p.getY() > 128) {
            p.sendMessage(getDangerComponent("cancelled (height)"));
            e.setCancelled(true);
            return;
        }
        if (data.movementTimer.timer > BOOST_CD) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (cooldown)"));
            return;
        }
        else if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
            return;
        else {
            if (data.combatTag != 0) {
                handleScoreboardTimer(data.movementTimer, CHORUS_CD, data, data.uuid, data.sqliteId);
                doClientMovementTimers(p, tickCHORUS_CD);
                p.addPotionEffect(getCombatGlow(tickCHORUS_CD));
                SCHEDULER.runTaskLater(plugin, () ->
                        doElytraDisable(p.getInventory(), p), 1L);
            }
            else {
                p.addPotionEffect(getCombatGlow(tickBOOST_CD));
                handleScoreboardTimer(data.movementTimer, BOOST_CD, data, data.uuid, data.sqliteId);
                doClientMovementTimers(p, tickBOOST_CD);
            }
        }
    }
    @EventHandler
    void onRiptide(PlayerRiptideEvent e) {
        Player p = e.getPlayer();
        if (Objects.equals(p.getPlayerWeather(), WeatherType.DOWNFALL)) {
            PlayerData data = playerDataCache.get(p);
            handleScoreboardTimer(data.movementTimer, GRAPPLE_CD, data, data.uuid, data.sqliteId);
            doClientMovementTimers(p, tickPEARL_CD);
        }
    }
    @EventHandler
    void onInventoryChange (PlayerInventorySlotChangeEvent e) {
        if (e.getSlot() == 40 || e.getSlot() == e.getPlayer().getInventory().getHeldItemSlot()) { // 40 is off-hand
            Player p = e.getPlayer();
            PlayerData data = playerDataCache.get(p);
            if (data == null)
                return; // TODO hate this
            handleBardEffectHold(p, data, e.getNewItemStack().getType());
        }
    }
    @EventHandler
    void onPlayerPortal(PlayerPortalEvent e) {
        Location from = e.getFrom();

        if (from.getWorld().getEnvironment().equals(World.Environment.NETHER)) {

            Location to = e.getTo();
            Object fromClaim = getClaim(new ClaimCoordinate(from));
            Object toClaim = getClaim(new ClaimCoordinate(to));

            if (!fromClaim.equals(SPAWN_CLAIM) && toClaim.equals(SPAWN_CLAIM)) {
                e.setCancelled(true);
                e.getPlayer().teleport(privateWarps.get("endExit"));
                return;
            } else if (fromClaim.equals(PROTECTED_WARZONE_CLAIM)) {
                e.setCancelled(true);
                e.getPlayer().teleport(privateWarps.get("endExit"));
                return;
            }
        }

        Location to = e.getTo();

        boolean isChanged = false;
        if (Math.abs(to.getX()) > worldBorderRadius) {
            if (to.getX() > 0)
                to.setX(worldBorderRadius - 25);
            else
                to.setX(-worldBorderRadius + 25);
            isChanged = true;
        }
        if (Math.abs(to.getZ()) > worldBorderRadius) {
            if (to.getZ() > 0)
                to.setZ(worldBorderRadius - 25);
            else
                to.setZ(-worldBorderRadius + 25);
            isChanged = true;
        }
        if (isChanged)
            e.setTo(to);
    }
    @EventHandler
    void onTradeAcquireVillager(VillagerAcquireTradeEvent e) {
        if (e.getRecipe().getResult().getType().equals(Material.ENCHANTED_BOOK)) {
            MerchantRecipe currentTrade = e.getRecipe();
            ItemStack tradeResult = currentTrade.getResult();
            EnchantmentStorageMeta enchantmentStorageMeta = (EnchantmentStorageMeta) tradeResult.getItemMeta();

            if (enchantmentStorageMeta.hasStoredEnchant(Enchantment.MENDING))
                e.setRecipe(getUpdatedCubecoreEnchantmentTrade(enchantmentStorageMeta, Enchantment.MENDING, 3, tradeResult, currentTrade));
            if (enchantmentStorageMeta.hasStoredEnchant(Enchantment.FIRE_ASPECT))
                e.setRecipe(getUpdatedCubecoreEnchantmentTrade(enchantmentStorageMeta, Enchantment.FIRE_ASPECT, enchantmentStorageMeta.getStoredEnchantLevel(Enchantment.FIRE_ASPECT) + 1, tradeResult, currentTrade));
        }
    }
    MerchantRecipe getUpdatedCubecoreEnchantmentTrade(EnchantmentStorageMeta enchantmentStorageMeta, Enchantment enchantment, int enchantmentLevel, ItemStack tradeResult, MerchantRecipe currentTrade) {
        enchantmentStorageMeta.removeStoredEnchant(enchantment);

        if (Math.random() > .25F) {
            if (new Random().nextBoolean())
                enchantmentStorageMeta.addStoredEnchant(Enchantment.SWIFT_SNEAK, enchantmentLevel, false);
            else
                enchantmentStorageMeta.addStoredEnchant(Enchantment.WIND_BURST, enchantmentLevel, false);
        }
        else
            enchantmentStorageMeta.addStoredEnchant(Enchantment.SOUL_SPEED, enchantmentLevel, false);

        tradeResult.setItemMeta(enchantmentStorageMeta);

        MerchantRecipe newTrade = new MerchantRecipe(tradeResult, currentTrade.getUses(), currentTrade.getMaxUses(), currentTrade.hasExperienceReward(), currentTrade.getVillagerExperience(), currentTrade.getPriceMultiplier(), currentTrade.getDemand(), currentTrade.getSpecialPrice(), currentTrade.shouldIgnoreDiscounts());
        newTrade.setIngredients(currentTrade.getIngredients());

        return newTrade;
    }
    @EventHandler
    void onPlayerTradeVillager(PlayerTradeEvent e) {
        AbstractVillager abstractVillager = e.getVillager();
        if (abstractVillager.getPersistentDataContainer().has(KEY_CUBECORE_VILLAGER)) {
            MerchantRecipe merchantRecipe = e.getTrade();
            merchantRecipe.setUses(0);

            // TODO -> serialize merchantRecipe manually because upstream is fucking lazy
        }
    }
    @EventHandler
    void onPlayerAttemptRepair(PrepareAnvilEvent e) {
        AnvilView anvilView = e.getView();

        AnvilInventory anvilInventory = e.getInventory();
        ItemStack firstItem = anvilInventory.getFirstItem();
        ItemStack secondItem = anvilInventory.getSecondItem();
        if (firstItem != null && secondItem != null && NETHERITE_ITEMS.contains(firstItem.getType()) && secondItem.getPersistentDataContainer().has(KEY_NETHERITE_REPAIR_INGOT)) {
            ItemStack resultItem = firstItem.clone();
            org.bukkit.inventory.meta.Damageable itemMeta = (org.bukkit.inventory.meta.Damageable) resultItem.getItemMeta();
            int maxRepairItemAmount = (int) Math.ceil((double)itemMeta.getDamage() / resultItem.getType().getMaxDurability() * 4);

            int repairItemAmount = Math.min(secondItem.getAmount(), maxRepairItemAmount);
            int repairDurabilityAmount = firstItem.getType().getMaxDurability() / 4 * repairItemAmount;

            itemMeta.setDamage(Math.max(itemMeta.getDamage() - repairDurabilityAmount, 0));
            ((Repairable)itemMeta).setRepairCost(((Repairable) itemMeta).getRepairCost() * 2);
            resultItem.setItemMeta(itemMeta);

            int repairCost = ((Repairable) itemMeta).getRepairCost() + repairItemAmount;
            anvilView.setRepairCost(repairCost);

            e.setResult(resultItem);
        }
        if (firstItem != null && firstItem.getItemMeta().hasDisplayName() && e.getResult() != null) {
            ItemStack newResult = e.getResult();
            int repairCost = ((Repairable)firstItem.getItemMeta()).getRepairCost();
            Repairable itemMeta = (Repairable) newResult.getItemMeta();
            itemMeta.setRepairCost(repairCost);
            newResult.setItemMeta(itemMeta);
            e.setResult(newResult);
        }

        anvilView.setRepairCost(Math.min(anvilView.getRepairCost(), 39)); // this doesn't work
    }
    @EventHandler
    void onEnchantmentTable(EnchantItemEvent e) {
        if (e.getEnchantsToAdd().containsKey(Enchantment.FIRE_ASPECT)) {
            if (e.getItem().getType().equals(Material.BOOK)) {

                Map<Enchantment, Integer> enchants = e.getEnchantsToAdd();

                if (Math.random() > .25) {
                    if (new Random().nextBoolean())
                        enchants.put(Enchantment.SWIFT_SNEAK, enchants.get(Enchantment.FIRE_ASPECT) + 1);
                    else
                        enchants.put(Enchantment.WIND_BURST, enchants.get(Enchantment.FIRE_ASPECT) + 1);
                }
                else
                    enchants.put(Enchantment.SOUL_SPEED, enchants.get(Enchantment.FIRE_ASPECT) + 1);

                enchants.remove(Enchantment.FIRE_ASPECT);
            }
            else {
                Map<Enchantment, Integer> enchants = e.getEnchantsToAdd();
                enchants.remove(Enchantment.FIRE_ASPECT);
                if (enchants.isEmpty())
                    e.setExpLevelCost(0);
            }
        }
    }
    // the server applies the new text after the event, so the sign is marked on the next tick
    private static void registerSubclaimSign(Block block, Player p, FactionData factionData, String type, String message) {
        SCHEDULER.runTask(plugin, () -> {
            if (block.getState() instanceof Sign sign && PlainTextComponentSerializer.plainText().serialize(sign.getSide(Side.FRONT).line(0)).equals(type)) {
                sign.setWaxed(true);
                sign.getPersistentDataContainer().set(KEY_SUBCLAIM, PersistentDataType.STRING, factionData.uuid.toString());
                sign.update();
                p.sendMessage(message);
            }
        });
    }
    @EventHandler(ignoreCancelled = true)
    void onUpdateSignPlayer(SignChangeEvent e) {
        if (e.getSide() != Side.FRONT)
            return;
        Block block = e.getBlock();
        switch (PlainTextComponentSerializer.plainText().serialize(e.line(0))) { // the block's state still has the old text
            case "[Subclaim]" -> {
                Player p = e.getPlayer();
                if (!(playerDataCache.get(p).getNullableFaction() instanceof FactionData factionData)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (faction)");
                    return;
                }
                else if (!getClaim(new ClaimCoordinate(block)).equals(factionData.uuid)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (claim)");
                    return;
                }
                else
                    registerSubclaimSign(block, p, factionData, "[Subclaim]", "subclaim created");
            }
            case "[Officer]" -> {
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                if (!(data.getNullableFaction() instanceof FactionData factionData)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (faction)");
                    return;
                }
                else if (!getClaim(new ClaimCoordinate(block)).equals(factionData.uuid)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (claim)");
                }
                else
                    factionData.fetchIsPlayerOfficer(data.uuid)
                            .thenAccept(isOfficer -> {
                                if (!isOfficer) {
                                    p.sendMessage("invalid (perms)");
                                    if (block.getState() instanceof Sign)
                                        block.breakNaturally();
                                }
                                else
                                    registerSubclaimSign(block, p, factionData, "[Officer]", "officer subclaim created");
                            });
            }
            case "[Leader]" -> { // TODO actually co-leader
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                if (!(data.getNullableFaction() instanceof FactionData factionData)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (faction)");
                    return;
                }
                else if (!getClaim(new ClaimCoordinate(block)).equals(factionData.uuid)) {
                    e.setCancelled(true);
                    p.sendMessage("invalid (claim)");
                }
//                else // TODO -> fetch is player co-leader
//
//                String perms = faction.roster.get(p.getUniqueId());
//                if (PARTY_PERMS_MAP.get(perms) < PARTY_PERMS_MAP.get(COLEADER_STRING)) {
//                    e.setCancelled(true);
//                    p.sendMessage("invalid (perms)");
//                    return;
//                }
//                else {
//                    sign.setWaxed(true);
//                    sign.getPersistentDataContainer().set(KEY_SUBCLAIM, PersistentDataType.STRING, COLEADER_STRING);
//                    sign.update();
//                    p.sendMessage("leader subclaim created");
//                }
            }
        }
    }
    @EventHandler
    void onPlayerGrind(PrepareGrindstoneEvent e) {
        if (e.getResult() instanceof ItemStack result && !result.getPersistentDataContainer().isEmpty())
            e.setResult(null);
    }
    @EventHandler
    void onExperienceBottle(ExpBottleEvent e) {
        e.setExperience(e.getExperience() * getCubecoreLootingModifier(3));
    }
    @EventHandler
    void onAdvancement(PlayerAdvancementDoneEvent e) {
        if (e.message() instanceof Component msg) {
            e.message(null); // TODO this might send a blank msg which I don't want
            Player p = e.getPlayer();
            if (playerDataCache.get(p).getActiveMutableParty()[0] instanceof AbstractPartyData party)
                executeNetworkPartyMessage(party.uuid, fetchNonnullPartyName(party.uuid), msg);
            else
                p.sendMessage(msg);
        }
    }
    @EventHandler
    void onItemMend(PlayerItemMendEvent e) {
        int lootingModifier = getCubecoreLootingModifier(3);
        if (lootingModifier > 0 && Math.random() > (1F / lootingModifier))
            e.setRepairAmount(0);
    }
    // Cubecore start
    @EventHandler // TODO -> cubecorelisteners
    void onSpawnerSpawn(SpawnerSpawnEvent e) {
        if (e.getSpawner() instanceof CreatureSpawner creatureSpawner && PLACEABLE_CLAIMS.contains(getClaim(new ClaimCoordinate(creatureSpawner.getLocation())))
                && creatureSpawner.getPersistentDataContainer().has(KEY_CUBECORE_SPAWNER))
            e.setCancelled(true); // TODO players can just leave faction and temp claim
    }
    // Cubecore end
}
