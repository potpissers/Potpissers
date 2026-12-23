package com.memeasaur.potpissersdefault.player;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.LogoutTeleport.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.player.Timer.handleTimerCancel;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.serializeBukkitBinary;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataIntVoid;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataVoid;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import java.util.Collection;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.*;
import static com.memeasaur.potpissersdefault.Listeners.PlayerQuitListener.*;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerLoggerCache;


public class LogoutMethods {
    public static void handleLogoutTeleport(Player p, PlayerData data, String logoutTeleportString, Location logoutTeleportLocation) {
        final boolean flag;
        if (data.logoutTeleportTask instanceof BukkitTask task && !task.isCancelled()) {
            if (Objects.equals(data.logoutTeleportLocation, logoutTeleportLocation)) {
                p.sendMessage(Component.text("invalid (active)"));
                return;
            } else if (data.logoutTeleportLocation == null)
                p.sendMessage(Component.text("logout swapped to teleport"));
            else if (logoutTeleportLocation == null)
                p.sendMessage(Component.text("teleport swapped to logout"));
            else
                p.sendMessage(Component.text("teleport location swapped"));
            flag = true;
        }
        else
            flag = false;
        data.logoutTeleportString = logoutTeleportString;
        data.logoutTeleportLocation = logoutTeleportLocation;
        (data.logoutTeleportLocation != null ? serializeBukkitBinary(data.logoutTeleportLocation.clone()) : CompletableFuture.completedFuture(null))
                .thenAccept(locationBytes ->
                        fetchUpdatePlayerDataVoid(new String[]{"logout_teleport_location", "logout_teleport_string"}, new Object[]{locationBytes, data.logoutTeleportString, data.sqliteId}));

        if (!flag) {
            p.sendActionBar(Component.text(data.logoutTeleportString + (getLogoutTeleportTimer(data) - data.logoutTeleportTimer)));
            data.logoutTeleportTask = new BukkitRunnable() {
                CompletableFuture<Void> saveLogoutTimerQuery = fetchUpdatePlayerDataIntVoid("logout_teleport_timer", data.logoutTeleportTimer, data.sqliteId);
                final UUID uuid = data.uuid;
                @Override
                public void run() {
                    LivingEntity playerEntity = Bukkit.getPlayer(uuid) instanceof Player player ? player : playerLoggerCache.get(uuid);
                    data.logoutTeleportTimer++;
                    int currentLogoutTeleportTimer = getLogoutTeleportTimer(data);
                    if (data.logoutTeleportTimer >= currentLogoutTeleportTimer) {
                        if (!(data.logoutTeleportLocation instanceof Location location)) {
                            if (playerEntity instanceof Player p) {
                                p.kick(getNormalComponent("logout successful"));
                                handleTimerCancel(data, playerEntity);
                            }
                        } else {
                            if (PVP_WARPS.contains(data.logoutTeleportString)) {
                                location.setPitch(playerEntity.getPitch());
                                location.setYaw(playerEntity.getYaw());
                                location.setDirection(playerEntity.getLocation().getDirection());
                            }
                            if (playerEntity != null)
                                playerEntity.teleport(location);
//                            else
                                // TODO -> make the logger teleport before it gets away

                            // Claims start
                            if (getClaim(new ClaimCoordinate(location)).equals(SPAWN_CLAIM))
                                data.combatTag = 0;
                            // Claims end
                            handleTimerCancel(data, playerEntity);
                        }
                        playerEntity.sendActionBar(Component.text(""));
                        saveLogoutTimerQuery
                                .thenRun(() -> fetchUpdatePlayerDataIntVoid("logout_teleport_timer", data.logoutTeleportTimer, data.sqliteId));
                        cancel();
                    } else {
                        playerEntity.sendActionBar(Component.text(data.logoutTeleportString + (currentLogoutTeleportTimer - data.logoutTeleportTimer)));
                        if (saveLogoutTimerQuery.isDone())
                            saveLogoutTimerQuery = fetchUpdatePlayerDataIntVoid("logout_teleport_timer", data.logoutTeleportTimer, data.sqliteId);
                    }
                }
            }.runTaskTimer(plugin, 20L, 20L);
        }
    }
    public static int getLogoutTeleportTimer(PlayerData data) {
        if (data.currentClaim.equals(SPAWN_CLAIM))
            return 0;
        else if (data.combatTag == 0)
            return SAFE_LOGOUT_TIMER;
        else
            return TAG_LOGOUT_TIMER;
    }
    public static int getShulkerTimer(PlayerData data) {
        if (data.currentClaim.equals(SPAWN_CLAIM))
            return 0;
        else if (data.combatTag == 0)
            return TAG_LOGOUT_TIMER;
        else
            return LONG_LOGOUT_TIMER;
    }
    public static void getPlayerWeapon(PlayerInventory pi, EntityEquipment ee) {
        ItemStack weapon = pi.getItemInMainHand();
        double highestWeaponDamage = 0;
        double iteratorWeaponDamage = 0;
        for (int i = 0; i <= 8; i++) {
            ItemStack is = pi.getItem(i);
            if (is != null) {
                ItemMeta im = is.getItemMeta();
                if (im != null && im.hasAttributeModifiers()) {
                    Collection<AttributeModifier> damageModifiers = im.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
                    if (damageModifiers != null)
                        for (AttributeModifier modifier : damageModifiers)
                            iteratorWeaponDamage += modifier.getAmount();
                    if (iteratorWeaponDamage > highestWeaponDamage) {
                        weapon = is;
                        highestWeaponDamage = iteratorWeaponDamage;
                    }
                }
            }
        }
        ee.setItemInMainHand(weapon);
    }
    public static void getPlayerEntity(Ageable entity, LivingEntity playerEntity, Collection<EnderPearl> statelessPearls, EntityEquipment entityEquipment) {
        entity.setCanPickupItems(false);
        entity.setCustomNameVisible(true);
        entity.customName(Component.text(playerEntity.getName()));
        entity.setKiller(playerEntity.getKiller()); // TODO unsure if this works
        entity.setFireTicks(playerEntity.getFireTicks());
        entity.setArrowsInBody(playerEntity.getArrowsInBody());
        entity.setFreezeTicks(playerEntity.getFreezeTicks());
        entity.setVelocity(playerEntity.getVelocity());
        entity.setBeeStingersInBody(playerEntity.getBeeStingersInBody());
        entity.setBodyYaw(playerEntity.getBodyYaw());
        entity.setNoDamageTicks(playerEntity.getNoDamageTicks());
        entity.setRemoveWhenFarAway(false);
        entity.setAbsorptionAmount(playerEntity.getAbsorptionAmount());
        entity.setFrictionState(playerEntity.getFrictionState());
        entity.setAbsorptionAmount(playerEntity.getAbsorptionAmount());
        entity.addPotionEffects(playerEntity.getActivePotionEffects());
        entity.setFallDistance(playerEntity.getFallDistance());
        entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
        entity.setAdult();

        for (EnderPearl enderPearl : statelessPearls)
            enderPearl.setShooter(entity);

        EntityEquipment ee = entity.getEquipment();
        ee.setHelmet(entityEquipment.getHelmet());
        ee.setChestplate(entityEquipment.getChestplate());
        ee.setLeggings(entityEquipment.getLeggings());
        ee.setBoots(entityEquipment.getBoots());
        ee.setItemInMainHand(entityEquipment.getItemInMainHand());
        ee.setItemInOffHand(entityEquipment.getItemInOffHand());
        //  TODO SIMULATE/TRACK DURABILITY LOSS

        if (ee.getHelmet() == null && playerEntity instanceof Player player) {
            ItemStack zombieHead = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullMeta = (SkullMeta) zombieHead.getItemMeta();
            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(player.getUniqueId()));
            zombieHead.setItemMeta(skullMeta);
            ee.setHelmet(zombieHead);
        }
    }
}
