package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.EVENT_PLACEABLE_BLOCKS;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import static com.memeasaur.potpissersdefault.world.WorldState.claimsBlocks;

public class BlockPlaceListener implements Listener {
    @EventHandler
    void onBlockPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().isInvulnerable()) {
            Block block = e.getBlockPlaced();
            Object blockClaim = getClaim(new ClaimCoordinate(block));
            if (ModeHooks.handleModeBlockPlaceDenied(e, block, blockClaim))
                return;
            if (isUnbreakableClaim(blockClaim, playerDataCache.get(p))) { // Cubecore
                Material blockType = block.getType();
                int timerDuration = ModeHooks.getModeClaimTimer(blockType);
                if (ModeHooks.isModePlacelessClaim(blockClaim)) {
                    if (!SHULKER_BOXES.contains(blockType)) {
                        e.setCancelled(true);
                        return;
                    } else
                        handleClaimBlockTask(block, timerDuration, Material.AIR);
                } else {
                    if (ModeHooks.handleModeForeignClaimPlace(e, p, blockClaim))
                        return;
                    if (!EVENT_PLACEABLE_BLOCKS.contains(blockType) &&
                            (!EVENT_NON_COMBAT_PLACEABLE_BLOCKS.contains(blockType) || playerDataCache.get(p).combatTag != 0)) {
                        e.setCancelled(true);
                        return;
                    } else if (claimsBlocks.containsKey(new LocationCoordinate(block)))
                        claimsBlocks.get(new LocationCoordinate(block))[0] = timerDuration;
                    else
                        handleClaimBlockTask(block, timerDuration, Material.AIR);
                }
            }
            ModeHooks.handleModeSurvivalPlaced(block);

        }
        ModeHooks.handleModeBlockPlaced(e);
    }
}
