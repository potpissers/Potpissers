package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;

import static com.memeasaur.potpissersdefault.Util.Claim.Constants.MOBLESS_CLAIMS;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.*;
import static org.bukkit.potion.PotionEffectType.*;

public class CreatureSpawnListener implements Listener {
    @EventHandler
    void onCreatureSpawn(CreatureSpawnEvent e) {
        if (e.getSpawnReason().equals(CreatureSpawnEvent.SpawnReason.NATURAL)) {
            Location location = e.getEntity().getLocation();
            if (MOBLESS_CLAIMS.contains(getClaim(new ClaimCoordinate(location)))) {
                e.setCancelled(true);
                return;
            }
        }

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
}
