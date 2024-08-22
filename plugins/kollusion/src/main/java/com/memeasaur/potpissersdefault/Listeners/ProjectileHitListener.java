package com.memeasaur.potpissersdefault.Listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.EnderPearl;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.grappleHooks;

public class ProjectileHitListener implements Listener {
    @EventHandler
    void onProjectileHit(ProjectileHitEvent e) {
        if (e.getEntity().getShooter() instanceof Player p) {
            switch (e.getEntity().getType()) {
                case FISHING_BOBBER -> {
                    FishHook fh = (FishHook) e.getEntity();
                    if (grappleHooks.contains(fh) && e.getHitBlockFace() != null)
                        fh.setNoPhysics(true);
                    // if rogue go through teammate thanks kayla // TODO
                    if (e.getHitEntity() instanceof Player p1 && playerDataCache.get(p1).combatTag != 0) {
                        p1.hideEntity(plugin, fh);
                        p1.sendActionBar(Component.text("hiding fish hook"));
                    }
                }
                case ENDER_PEARL -> {
                    EnderPearl enderPearl = (EnderPearl) e.getEntity();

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
            }
        }
    }
}
