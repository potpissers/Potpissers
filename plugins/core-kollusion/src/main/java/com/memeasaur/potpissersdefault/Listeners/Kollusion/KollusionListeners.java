package com.memeasaur.potpissersdefault.Listeners.Kollusion;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.util.Set;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SHULKER_BOXES;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.world.WorldState.spawnCannonChestplates;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.getKollusionGlassBottle;



public class KollusionListeners implements Listener {
    @EventHandler
    void onEntityRegen(EntityRegainHealthEvent e) {
        if (e.getEntity() instanceof Player) {
            switch (e.getRegainReason()) {
                case EATING, SATIATED -> {
                    e.setCancelled(true); // TODO -> this makes saturation go down faster, I think, which is fine for now
                    return;
                }
                case MAGIC ->
                e.setAmount((e.getAmount() / 2) * 3);
//                        e.setAmount(e.getAmount() * 100 / 85);
            }
        }
    }
    public static final Set<Material> KOLLUSION_ARMOR_HELMETS = Set.of(Material.IRON_HELMET, Material.TURTLE_HELMET);
    @EventHandler
    void onArmorEquip(PlayerArmorChangeEvent e) {
        boolean flag1 = KOLLUSION_ARMOR_HELMETS.contains(e.getNewItem().getType());
        boolean flag2 = KOLLUSION_ARMOR_HELMETS.contains(e.getOldItem().getType());
        if (flag1 && !flag2)
            e.getPlayer().getAttribute(Attribute.ARMOR).setBaseValue(1);
        else if (!flag1 && flag2)
            e.getPlayer().getAttribute(Attribute.ARMOR).setBaseValue(0);
    }

    @EventHandler
    void onEntityTargetLivingEntityListener(EntityTargetLivingEntityEvent e) {
        if (e.getTarget() instanceof Player && e.getEntity() instanceof Zombie) {
            e.setCancelled(true);
            return;
        }
    }

    @EventHandler
    void onEntityKnockbackByEntityListener(EntityKnockbackByEntityEvent e) {
        if (e.getEntity() instanceof Player && e.getHitBy() instanceof Zombie zombie) {
            if (zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
                Vector newKnockback = e.getKnockback();
                newKnockback.setX(newKnockback.getX() + 5);
                newKnockback.setZ(newKnockback.getZ() + 5);
                e.setKnockback(newKnockback);
                return;
            }
//            else if (!zombie.getPersistentDataContainer().has(KEY_PLAYER_ZOMBIE_DAMAGE) && Math.random() > .25) {
//                e.setCancelled(true);
//                return;
//            }
        }
    }

    @EventHandler
    void onEntityGlide(EntityToggleGlideEvent e) {
        if (e.getEntity() instanceof Player p && e.isGliding() && !spawnCannonChestplates.containsKey(p.getUniqueId())) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    PlayerInventory pi = p.getInventory();
                    if (pi.getChestplate() != null && pi.getChestplate().getType().equals(Material.ELYTRA)) {
                        org.bukkit.inventory.meta.Damageable itemMeta = (org.bukkit.inventory.meta.Damageable) pi.getChestplate().getItemMeta();
                        if (itemMeta.hasDamage())
                            itemMeta.setDamage(itemMeta.getDamage() + 21);
                        else
                            itemMeta.setDamage(21);
                        pi.getChestplate().setItemMeta(itemMeta);
                        p.setGliding(false);
                    } else for (ItemStack itemStack : pi.getContents()) {
                        if (itemStack != null && itemStack.getType().equals(Material.ELYTRA)) {
                            org.bukkit.inventory.meta.Damageable itemMeta = (org.bukkit.inventory.meta.Damageable) itemStack.getItemMeta();
                            if (!itemMeta.hasDamage()) {
                                itemMeta.setDamage(21);
                                itemStack.setItemMeta(itemMeta);
                                break;
                            } else if (itemMeta.getDamage() < Material.ELYTRA.getMaxDurability()) {
                                itemMeta.setDamage(itemMeta.getDamage() + 21);
                                itemStack.setItemMeta(itemMeta);
                                break;
                            }
                        }
                    }
                    p.getWorld().playSound(p, Sound.ENTITY_ITEM_BREAK, 1L, 1L);
                    cancel();
                }
            }.runTaskLater(plugin, 20L); // 19?
        }
    }

    @EventHandler
    void onPlayerPickupExperienceListener(PlayerPickupExperienceEvent e) {
        e.setCancelled(true);
        e.getExperienceOrb().remove(); // ?
    }

    @EventHandler
    void onPlayerItemConsume(PlayerItemConsumeEvent e) {
        ItemStack is = e.getItem();
        Player p = e.getPlayer();
        if (is.getType().isEdible())
            p.setHealth(Math.min(p.getHealth() + 1, 20));
        switch (e.getItem().getType()) {
            case POTION -> {
                PotionType pt = ((PotionMeta) is.getItemMeta()).getBasePotionType();
                if (pt != null) {
                    if (handleIsKollusionDrinkPotionCancelled(pt, p, e))
                        return;
                    else
                        switch (pt) {
                            case WATER -> {
                                int waterBottleHydration = 10;
                                String bottleTier = is.getPersistentDataContainer().getOrDefault(KEY_KOLLUSION_BOTTLE, PersistentDataType.STRING, "null");
                                switch (bottleTier) {
                                    case KOLLUSION_BOTTLE_MEDIUM -> {
                                        waterBottleHydration = 20;
                                        e.setReplacement(getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_MEDIUM));
                                    }
                                    case KOLLUSION_BOTTLE_LARGE -> {
                                        waterBottleHydration = 25;
                                        e.setReplacement(getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_LARGE));
                                    }
                                }

                                int currentLevel = p.getLevel();
                                int waterBottleHydrationMax = Math.max(waterBottleHydration, 20);
                                if (currentLevel < waterBottleHydrationMax)
                                    p.setLevel(Math.min(currentLevel + waterBottleHydration, waterBottleHydrationMax));
                                else
                                    p.setLevel(Math.min(currentLevel + 1, 25));
                                playerDataCache.get(p).hydrationExhaustion = 10;
                            }
                            default ->
                                    p.setLevel(p.getLevel() + 1);
                        }
                }
            }
            case MILK_BUCKET -> {
                if (playerDataCache.get(p).zombieSicknessTimer != null) {
                    playerDataCache.get(p).zombieSicknessTimer = null;
                    p.sendMessage(getNormalComponent("you feel better"));
                }

                int currentLevel = p.getLevel();
                if (currentLevel < 20)
                    p.setLevel(Math.min(currentLevel + 5, 21));
                else
                    p.setLevel(p.getLevel() + 1);

                SCHEDULER.runTaskLater(plugin, () ->
                        handleKollusionShulkers(p, playerDataCache.get(p)), 1L);

            }
            case APPLE, MELON_SLICE, SWEET_BERRIES, GLOW_BERRIES ->
                    p.setLevel(p.getLevel() + 1);
            case ROTTEN_FLESH -> {
                if (Math.random() < .6)
                    p.addPotionEffect(ROTTEN_FLESH_POISON);
                if (Math.random() > KOLLUSION_SICKNESS_CHANCE)
                    handleKollusionSickness(p);
            }
        }
    }
    @EventHandler
    void onEntityPickupItemListener(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player p)
            handleKollusionItemStack(e.getItem().getItemStack(), p);
    }
    @EventHandler
    void onPlayerTeleport(PlayerTeleportEvent e) {
        if (e.getCause().equals(PlayerTeleportEvent.TeleportCause.ENDER_PEARL))
            e.setCancelled(true);
        if (e.getCause().equals(PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT)) {
            Location to = e.getTo();
            Location from = e.getFrom();
            if (from.getY() - to.getY() >= 4) {
                to.setY(from.getY() - 4);
                if (!to.getBlock().getType().isSolid() && !to.getBlock().getRelative(0, -1, 0).isSolid())
                    e.setTo(to);
            }
            Player p = e.getPlayer();
            float fallDistance = p.getFallDistance();
            SCHEDULER.runTaskLater(plugin, () ->
                    p.setFallDistance(fallDistance), 1);
        }
    }
    @EventHandler
    void onBlockDropItemListener(BlockDropItemEvent e) {
        if (e.getBlockState() instanceof ShulkerBox shulkerBox && shulkerBox.getPersistentDataContainer().has(KEY_KOLLUSION_SMALL_BAG)) {
            for (Item item : e.getItems()) {
                if (SHULKER_BOXES.contains(item.getItemStack().getType())) {
                    ItemStack itemStack = item.getItemStack();
                    ItemMeta itemMeta = itemStack.getItemMeta();
                    itemMeta.getPersistentDataContainer().set(KEY_KOLLUSION_SMALL_BAG, PersistentDataType.BOOLEAN, Boolean.TRUE);
                    itemStack.setItemMeta(itemMeta);
                    item.setItemStack(itemStack);
                }
            }
        }
    }
    @EventHandler
    void onSpawnerSpawnListener(SpawnerSpawnEvent e) {
        if (e.getSpawner().getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
            e.setCancelled(true);
            for (Zombie zombie : e.getSpawner().getLocation().getNearbyEntitiesByType(Zombie.class, 72)) {
                if (zombie.getPersistentDataContainer().has(KEY_KOLLUSION_GIANT)) {
                    return;
                }
            }
            Entity entity = e.getEntity();
            Zombie zombie = (Zombie) entity.getWorld().spawnEntity(entity.getLocation(), EntityType.ZOMBIE, CreatureSpawnEvent.SpawnReason.CUSTOM);
            handleKollusionGiant(zombie);
            return;
        }
    }
}
